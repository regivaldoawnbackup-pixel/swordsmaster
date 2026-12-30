package com.swordmasters.classe;

import com.swordmasters.Agenda;
import com.swordmasters.Elemento;
import com.swordmasters.SwordMasters;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Difficulty;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static com.swordmasters.Util.*;
import static com.swordmasters.classe.Alvos.*;

/** A prova do nível 10: vencer o Eco, uma sombra que luta como a especialização escolhida. */
public final class Prova {
	private static final String MARCA = "swordmasters_eco";
	private static final int TEMPO = 20 * 180, RITMO = 70;

	private record Luta(PlayerEntity quem, MobEntity eco, String classe, long ate) {}

	private static final Map<UUID, Luta> LUTAS = new HashMap<>();

	private Prova() {}

	public static void registrar() {
		// um Eco que ficou salvo no mundo não tem mais com quem lutar
		ServerEntityEvents.ENTITY_LOAD.register((e, m) -> {
			if (e.getCommandTags().contains(MARCA) && LUTAS.values().stream().noneMatch(l -> l.eco == e)) Agenda.depois(1, e::discard);
		});
	}

	public static boolean ehEco(net.minecraft.entity.Entity e) {
		return e.getCommandTags().contains(MARCA);
	}

	/** A prova é só dos dois: ninguém de fora fere o Eco, e o Eco não fere mais ninguém. */
	public static boolean podeFerir(LivingEntity vitima, net.minecraft.entity.damage.DamageSource fonte) {
		if (fonte.isIn(net.minecraft.registry.tag.DamageTypeTags.BYPASSES_INVULNERABILITY)) return true;
		if (ehEco(vitima)) for (Luta l : LUTAS.values()) if (l.eco == vitima) return fonte.getAttacker() == l.quem;
		if (fonte.getAttacker() != null && ehEco(fonte.getAttacker())) for (Luta l : LUTAS.values()) if (l.eco == fonte.getAttacker()) return vitima == l.quem;
		return true;
	}

	public static boolean lutando(PlayerEntity p) {
		return LUTAS.containsKey(p.getUuid());
	}

	/** O Eco deste jogador, ou null. */
	public static MobEntity eco(PlayerEntity p) {
		Luta l = LUTAS.get(p.getUuid());
		return l == null ? null : l.eco;
	}

	private static void atributo(LivingEntity e, RegistryEntry<EntityAttribute> a, double v) {
		var x = e.getAttributeInstance(a);
		if (x != null) x.setBaseValue(v);
	}

	private static ItemStack item(String id) {
		Item i = Registries.ITEM.get(SwordMasters.id(id));
		return new ItemStack(i);
	}

	static void comecar(PlayerEntity p, String classe) {
		if (!(p.getWorld() instanceof ServerWorld m) || !vale(p) || p.isSpectator()) return;
		if (lutando(p)) {
			avisar(p, "eco_ja");
			return;
		}
		if (m.getDifficulty() == Difficulty.PEACEFUL) {
			avisar(p, "selo.agora_nao");
			return;
		}
		MobEntity e = EntityType.SKELETON.create(m);
		if (e == null) return;
		Vec3d onde = lugar(p, m, e);
		e.addCommandTag(MARCA);
		e.setPersistent();
		e.setCustomName(Classes.tr("prova.eco", Classes.nome(classe)).withColor(Classes.cor(classe).cor));
		e.setCustomNameVisible(true);
		boolean longe = classe.equals("arqueira");
		String[] pecas = {"elmo", "peitoral", "calcas", "botas"};
		EquipmentSlot[] lugar = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
		for (int i = 0; i < 4; i++) e.equipStack(lugar[i], item("traje_" + pecas[i] + "_" + classe));
		e.equipStack(EquipmentSlot.MAINHAND, longe ? new ItemStack(Items.BOW) : item(Magia.arma(classe)));
		for (EquipmentSlot s : EquipmentSlot.values()) e.setEquipmentDropChance(s, 0);
		atributo(e, EntityAttributes.GENERIC_MAX_HEALTH, classe.equals("guardiao") ? 130 : 95);
		atributo(e, EntityAttributes.GENERIC_ATTACK_DAMAGE, 3);
		atributo(e, EntityAttributes.GENERIC_MOVEMENT_SPEED, classe.equals("assassino") ? 0.33 : 0.27);
		atributo(e, EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 0.6);
		atributo(e, EntityAttributes.GENERIC_FOLLOW_RANGE, 48);
		e.setHealth(e.getMaxHealth());
		e.refreshPositionAndAngles(onde.x, onde.y, onde.z, p.getYaw() + 180, 0);
		Luta l = new Luta(p, e, classe, Agenda.agora() + TEMPO);
		LUTAS.put(p.getUuid(), l);
		m.spawnEntity(e);
		e.setTarget(p);
		Elemento c = Classes.cor(classe);
		onda(m, c, onde, 7);
		Agenda.repetir(8, 3, i -> roda(m, c, onde, 1.6 - i * 0.12, 8, i * 0.5, i * 0.3));
		som(m, "entity.evoker.prepare_summon", onde, 0.8, 2);
		com.swordmasters.Titulo.mostrar(p, Classes.tr("prova.eco", Classes.nome(classe)).withColor(c.cor), Classes.tr("prova.sub"), 3);
		passo(l, m, 0);
	}

	/** O lugar livre mais longe à frente, até 7 blocos; sem espaço, onde o jogador está. */
	private static Vec3d lugar(PlayerEntity p, ServerWorld m, MobEntity e) {
		Vec3d f = plana(p);
		for (double r = 7; r >= 2; r--) for (double h : new double[]{0.1, 1.1, 2.1, -0.9}) {
			Vec3d q = p.getPos().add(f.x * r, h, f.z * r);
			if (m.isSpaceEmpty(e, e.getDimensions(e.getPose()).getBoxAt(q))) return q;
		}
		return p.getPos();
	}

	/** De 10 em 10 ticks: confere se a luta continua, e solta o golpe da classe no ritmo certo. */
	private static void passo(Luta l, ServerWorld m, int n) {
		Agenda.depois(10, () -> {
			if (LUTAS.get(l.quem.getUuid()) != l) return;
			if (l.eco.isDead()) return; // quem conta a vitória é morreu(); se ele só sumiu, a prova acaba logo abaixo
			PlayerEntity p = l.quem;
			if (!vale(p) || p.getWorld() != m || l.eco.isRemoved() || p.squaredDistanceTo(l.eco) > 56 * 56 || Agenda.agora() > l.ate) {
				fim(p.getUuid());
				if (vale(p)) avisar(p, "eco_fugiu");
				return;
			}
			if (l.eco.getTarget() != p) l.eco.setTarget(p);
			if ((n + 1) * 10 % RITMO == 0) golpe(l, m, p);
			passo(l, m, n + 1);
		});
	}

	private static void ferirJogador(Luta l, ServerWorld m, PlayerEntity p, float n) {
		if (vale(p) && l.eco.isAlive()) p.damage(m.getDamageSources().mobAttack(l.eco), n);
	}

	private static void golpe(Luta l, ServerWorld m, PlayerEntity p) {
		MobEntity e = l.eco;
		Elemento c = Classes.cor(l.classe);
		Vec3d de = e.getPos(), v = p.getPos().subtract(de).multiply(1, 0, 1).normalize();
		som(m, "block.note_block.bell", de, 0.7, 1);
		switch (l.classe) {
			case "guardiao" -> { // avisa o caminho e atropela
				for (int i = 1; i <= 9; i++) faisca(m, c, de.add(v.multiply(i)).add(0, 0.3, 0));
				Agenda.depois(16, () -> {
					if (!e.isAlive()) return;
					empurrar(e, v.x * 1.7, v.z * 1.7, 0.15);
					som(m, "item.shield.block", e.getPos(), 0.7, 2);
					boolean[] ja = {false};
					Agenda.repetir(9, 1, i -> {
						if (ja[0] || !vale(p) || !e.isAlive() || e.squaredDistanceTo(p) > 4.5) return;
						ja[0] = true;
						ferirJogador(l, m, p, 6);
						empurrarDe(p, e.getPos(), 1.1, 0.35);
					});
				});
			}
			case "sanguinario" -> { // onda de sangue em leque, que cura se acertar
				Agenda.repetir(4, 4, i -> roda(m, c, e.getPos(), 0.7 + i * 0.2, 7, i * 0.5, 1));
				Agenda.depois(18, () -> {
					if (!e.isAlive()) return;
					Vec3d o = e.getPos(), w = plana(e);
					for (int i = 1; i <= 7; i++) for (double s = -0.5; s <= 0.5; s += 0.5) faisca(m, c, o.add(w.x * i - w.z * s * i * 0.6, 1, w.z * i + w.x * s * i * 0.6));
					som(m, "entity.wither.shoot", o, 1.5, 0.7);
					Vec3d q = p.getPos().subtract(o).multiply(1, 0, 1);
					if (q.length() < 7.5 && q.normalize().dotProduct(w) > 0.6) {
						ferirJogador(l, m, p, 6);
						e.heal(8);
					}
				});
			}
			case "assassino" -> { // some e aparece atrás
				efeito(e, StatusEffects.INVISIBILITY, 0.8, 0);
				roda(m, c, de, 0.8, 10, 0, 1);
				Agenda.depois(12, () -> {
					if (!e.isAlive() || !vale(p)) return;
					Vec3d q = p.getPos().subtract(plana(p).multiply(1.8));
					if (m.isSpaceEmpty(e, e.getDimensions(e.getPose()).getBoxAt(q))) e.refreshPositionAndAngles(q.x, q.y, q.z, p.getYaw(), 0);
					roda(m, c, e.getPos(), 0.8, 10, 0, 1);
					som(m, "entity.enderman.teleport", e.getPos(), 1.4, 1);
				});
				Agenda.depois(26, () -> {
					if (e.isAlive() && vale(p) && e.squaredDistanceTo(p) < 9) {
						Habilidades.corte(m, c, peito(p), 0.6, 1.8);
						ferirJogador(l, m, p, 7);
					}
				});
			}
			case "arqueira" -> { // leque de cinco flechas
				risco(m, c, e.getEyePos(), peito(p), 0.9);
				Agenda.depois(14, () -> {
					if (!e.isAlive() || !vale(p)) return;
					Vec3d q = peito(p).subtract(e.getEyePos());
					for (int k = -2; k <= 2; k++) {
						ArrowEntity a = new ArrowEntity(m, e, new ItemStack(Items.ARROW), new ItemStack(Items.BOW));
						double g = k * 0.14, x = q.x * Math.cos(g) - q.z * Math.sin(g), z = q.x * Math.sin(g) + q.z * Math.cos(g);
						a.setVelocity(x, q.y + Math.hypot(q.x, q.z) * 0.06, z, 1.7f, 1);
						a.setDamage(1.6);
						a.pickupType = PersistentProjectileEntity.PickupPermission.DISALLOWED;
						m.spawnEntity(a);
					}
					som(m, "entity.arrow.shoot", e.getPos(), 0.8, 1);
				});
			}
			case "arcano" -> Agenda.repetir(3, 9, i -> { // três círculos onde o jogador pisa
				if (!e.isAlive() || !vale(p)) return;
				Vec3d q = p.getPos();
				roda(m, c, q, 2.2, 16, 0, 0.1);
				Agenda.depois(18, () -> {
					explosao(m, q);
					onda(m, c, q, 2.4);
					if (vale(p) && p.getPos().distanceTo(q) < 2.4) ferirJogador(l, m, p, 5);
				});
			});
			default -> Agenda.repetir(3, 7, i -> { // três lâminas, uma de cada lado, caem no jogador
				if (!e.isAlive() || !vale(p)) return;
				Vec3d q = p.getPos(), o = q.add(Math.cos(i * 2.1) * 3, 4, Math.sin(i * 2.1) * 3);
				risco(m, c, o, o.add(0, -1.6, 0), 0.25);
				Agenda.depois(14, () -> {
					risco(m, c, o, q.add(0, 0.3, 0), 0.5);
					som(m, "item.trident.throw", q, 1.6, 0.8);
					if (vale(p) && p.getPos().distanceTo(q) < 1.7) ferirJogador(l, m, p, 5);
				});
			});
		}
	}

	/** Alguém morreu: o Eco dá a especialização; o jogador perde a prova e pode tentar de novo. */
	public static void morreu(LivingEntity morto) {
		if (morto instanceof PlayerEntity p && LUTAS.containsKey(p.getUuid())) {
			fim(p.getUuid());
			avisar(p, "eco_perdeu");
			return;
		}
		if (!morto.getCommandTags().contains(MARCA)) return;
		for (Luta l : LUTAS.values()) if (l.eco == morto) {
			LUTAS.remove(l.quem.getUuid());
			if (morto.getWorld() instanceof ServerWorld m) onda(m, Classes.cor(l.classe), morto.getPos(), 9);
			Caminhos.evoluir(l.quem, l.classe);
			return;
		}
	}

	private static void fim(UUID id) {
		Luta l = LUTAS.remove(id);
		if (l == null) return;
		if (l.eco.isAlive() && l.eco.getWorld() instanceof ServerWorld m) roda(m, Classes.cor(l.classe), l.eco.getPos(), 0.8, 12, 0, 1);
		l.eco.discard();
	}

	public static void esquecer(UUID id) {
		fim(id);
	}

	public static void limpar() {
		LUTAS.clear();
	}
}
