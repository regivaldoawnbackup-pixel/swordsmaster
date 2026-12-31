package com.swordmasters.classe;

import com.swordmasters.Agenda;
import com.swordmasters.Combate;
import com.swordmasters.Elemento;
import com.swordmasters.EspadaItem;
import com.swordmasters.SwordMasters;
import com.swordmasters.nivel.Ficha;
import com.swordmasters.nivel.Niveis;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static com.swordmasters.Util.*;
import static com.swordmasters.classe.Alvos.*;
import static com.swordmasters.classe.Estados.*;

/** Uma arma em cada mão: qualquer classe bate com as duas, desde que saiba usar as duas. O Guerreiro e o Assassino são melhores nisso; duas adagas ou duas luvas somam o dano. */
public final class Duplo {
	private static final Identifier RAPIDO = SwordMasters.id("duas_laminas");
	private static final int CRUZADO = 5;
	private static final Map<UUID, Integer> GOLPES = new HashMap<>();

	private Duplo() {}

	/** Toda arma de perto do mod e toda espada ou machado do jogo. */
	public static boolean lamina(ItemStack s) {
		return !s.isEmpty() && com.swordmasters.Guarda.apara(s) && !(s.getItem() instanceof net.minecraft.item.TridentItem);
	}

	public static boolean sabe(Ficha f) {
		return Classes.tem(f, "guerreiro") || Classes.tem(f, "assassino");
	}

	public static boolean tem(PlayerEntity p) {
		return lamina(p.getMainHandStack()) && lamina(p.getOffHandStack()) && Porte.pode(p, p.getMainHandStack()) && Porte.pode(p, p.getOffHandStack());
	}

	private static boolean adaga(ItemStack s) {
		return s.getItem() instanceof ArmaItem a && !a.martelo && !a.luva || s.isOf(net.minecraft.registry.Registries.ITEM.get(SwordMasters.id("presa_hidra")));
	}

	public static boolean adagas(PlayerEntity p) {
		return adaga(p.getMainHandStack()) && adaga(p.getOffHandStack()) || luvas(p);
	}

	private static boolean luvas(PlayerEntity p) {
		return Lutador.luva(p.getMainHandStack().getItem()) && Lutador.luva(p.getOffHandStack().getItem());
	}

	/** O dano que a arma mostra, seja ela do mod ou do jogo. */
	public static double dano(ItemStack s) {
		double n = 1;
		for (var a : s.getOrDefault(net.minecraft.component.DataComponentTypes.ATTRIBUTE_MODIFIERS, net.minecraft.component.type.AttributeModifiersComponent.DEFAULT).modifiers())
			if (a.attribute().equals(EntityAttributes.GENERIC_ATTACK_DAMAGE) && a.modifier().operation() == EntityAttributeModifier.Operation.ADD_VALUE) n += a.modifier().value();
		return n;
	}

	private static Elemento cor(ItemStack s) {
		return s.getItem() instanceof EspadaItem e ? e.tipo : s.getItem() instanceof ArmaItem a ? a.tipo : s.getItem() instanceof ReliquiaItem r ? r.tipo : s.getItem() instanceof MagicoItem x && !Magia.classeDaArma(x.nome).isEmpty() ? Classes.cor(Magia.classeDaArma(x.nome)) : null;
	}

	/** Quanto a segunda mão fere: cada classe tem a arma em que é melhor. */
	public static float forca(PlayerEntity p) {
		Ficha f = Niveis.de(p);
		boolean espadas = p.getMainHandStack().getItem() instanceof EspadaItem && p.getOffHandStack().getItem() instanceof EspadaItem;
		if (luvas(p)) return 0.6f * Math.max(1, Classes.auge(f, "lutador")); // as luvas já batem com as duas mãos: a segunda soma o elemento dela
		if (adagas(p)) return Classes.tem(f, "assassino") ? Math.max(1, 0.8f * Classes.auge(f, "assassino")) : 1; // o golpe vale a soma das duas
		if (espadas && Classes.tem(f, "guerreiro")) return 0.7f * Classes.auge(f, "guerreiro");
		return sabe(f) ? 0.6f : 0.5f;
	}

	/** Antes de cada golpe carregado: abre a guarda do alvo e marca o golpe da outra mão. */
	public static void acertar(PlayerEntity p, LivingEntity alvo) {
		if (p.getAttackCooldownProgress(0.5f) < 0.85f || !(p.getWorld() instanceof ServerWorld m)) return;
		boolean dois = tem(p);
		// golpes rápidos não podem se perder na invulnerabilidade do golpe anterior
		if (dois || Niveis.hab(p, com.swordmasters.nivel.Hab.VELOCIDADE) > 0 || p.getMainHandStack().getItem() instanceof ArmaItem a && !a.martelo) alvo.timeUntilRegen = 0;
		ItemStack s = p.getOffHandStack();
		if (!dois) {
			if (lamina(s) && lamina(p.getMainHandStack()) && !Porte.pode(p, s) && !ligado(p, "aviso_mao")) { // a outra mão ficou parada: diz por quê
				ligar(p, "aviso_mao", 6);
				com.swordmasters.Util.avisar(p, "outra_mao", Porte.nomes(s.getItem()));
			}
			return;
		}
		Agenda.depois(4, () -> {
			if (!aqui(p, m) || !vale(alvo) || p.getOffHandStack() != s || alvo.squaredDistanceTo(p) > 42) return;
			p.swingHand(Hand.OFF_HAND, true);
			int n = GOLPES.merge(p.getUuid(), 1, Integer::sum);
			boolean cruz = n >= CRUZADO && sabe(Niveis.de(p));
			if (cruz) GOLPES.put(p.getUuid(), 0);
			Vec3d c = peito(alvo);
			som(m, "entity.player.attack.sweep", c, cruz ? 0.8 : 1.4, 0.8);
			alvo.timeUntilRegen = 0;
			Elemento k = cor(s), um = cor(p.getMainHandStack());
			Combate.golpear(k, p, alvo, dano(s) * forca(p) * (cruz ? 2 : 1));
			if (k != null) faisca(m, k, c);
			if (cruz) {
				xis(m, um == null ? Elemento.LUZ : um, k == null ? Elemento.LUZ : k, c, plana(p), 1.6);
				som(m, "+laminas", c, 1.1, 0.6);
				for (LivingEntity e : perto(m, alvo.getPos(), 2.5)) if (e != alvo) ferir(p, e, dano(s) * forca(p));
			}
			if (!p.isCreative() && n % 2 == 0) s.damage(1, p, EquipmentSlot.OFFHAND);
		});
	}

	/** Dois riscos cruzados, um de cada elemento. */
	static void xis(ServerWorld m, Elemento a, Elemento b, Vec3d c, Vec3d frente, double t) {
		Vec3d lado = new Vec3d(-frente.z, 0, frente.x).multiply(t);
		risco(m, a, c.add(lado).add(0, t * 0.8, 0), c.subtract(lado).subtract(0, t * 0.8, 0), 0.35);
		risco(m, b, c.subtract(lado).add(0, t * 0.8, 0), c.add(lado).subtract(0, t * 0.8, 0), 0.35);
	}

	/** Meio segundo: a velocidade extra de quem está com as duas. */
	public static void cuidar(PlayerEntity p) {
		var v = p.getAttributeInstance(EntityAttributes.GENERIC_ATTACK_SPEED);
		if (v == null) return;
		boolean deve = p.isAlive() && tem(p) && sabe(Niveis.de(p)), ja = v.hasModifier(RAPIDO);
		if (deve == ja) return;
		if (deve) v.addTemporaryModifier(new EntityAttributeModifier(RAPIDO, 0.25, EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE));
		else v.removeModifier(RAPIDO);
	}

	public static void esquecer(UUID id) {
		GOLPES.remove(id);
	}

	// ---------- As quatro habilidades ----------
	public static boolean usar(String qual, PlayerEntity p, ServerWorld m, double d) {
		if (!tem(p)) {
			avisar(p, "duas_laminas");
			return false;
		}
		Elemento ca = cor(p.getMainHandStack()), cb = cor(p.getOffHandStack()), a = ca == null ? Elemento.LUZ : ca, b = cb == null ? Elemento.LUZ : cb;
		Vec3d pos = p.getPos(), f = plana(p);
		switch (qual) {
			// gira com as lâminas abertas, puxando quem está perto, e abre os braços no fim
			case "guerreiro4" -> {
				Combate.proteger(p, 3);
				efeitoOculto(p, StatusEffects.RESISTANCE, 2.5, 1);
				Agenda.repetir(15, 3, i -> {
					if (!aqui(p, m)) return;
					Vec3d q = p.getPos();
					for (int k = 0; k < 6; k++) {
						double g = i * 1.1 + k * 0.16, r = 3.6;
						faisca(m, a, q.add(Math.cos(g) * r, 1, Math.sin(g) * r));
						faisca(m, b, q.add(-Math.cos(g) * r, 1.2, -Math.sin(g) * r));
					}
					p.swingHand(i % 2 == 0 ? Hand.MAIN_HAND : Hand.OFF_HAND, true);
					if (i % 2 == 0) som(m, "entity.player.attack.sweep", q, 0.8 + i * 0.04, 1);
					for (LivingEntity e : perto(p, 4.4)) {
						e.timeUntilRegen = 0;
						ferir(p, e, d * 0.45);
						if (e.distanceTo(p) > 2.2) empurrarDe(e, q, -0.25, 0.05);
					}
				});
				Agenda.depois(48, () -> {
					if (!aqui(p, m)) return;
					Vec3d q = p.getPos();
					onda(m, a, q, 6);
					onda(m, b, q, 4);
					som(m, "item.mace.smash_ground_heavy", q, 1.1, 1.5);
					for (LivingEntity e : perto(p, 5.5)) {
						e.timeUntilRegen = 0;
						Combate.golpear(b, p, e, d * 1.4);
						empurrarDe(e, q, 0.9, 0.5);
					}
				});
			}
			// dois cortes que voam para a frente em X
			case "guerreiro5" -> {
				som(m, "entity.player.attack.strong", pos, 0.7, 2);
				for (int k = 0; k < 2; k++) {
					Elemento c = k == 0 ? a : b;
					double lado = k == 0 ? 1 : -1;
					Hand h = k == 0 ? Hand.MAIN_HAND : Hand.OFF_HAND;
					Agenda.depois(1 + k * 6, () -> {
						if (!aqui(p, m)) return;
						p.swingHand(h, true);
						Set<LivingEntity> ja = new HashSet<>();
						Agenda.repetir(12, 1, i -> {
							if (!aqui(p, m)) return;
							Vec3d q = pos.add(f.multiply(1.5 + i * 1.5)).add(0, 1.2, 0);
							Vec3d v = new Vec3d(-f.z, 0, f.x).multiply(2.4 * lado);
							risco(m, c, q.add(v).add(0, 1.5, 0), q.subtract(v).subtract(0, 1, 0), 0.5);
							for (LivingEntity e : perto(m, q.add(0, -1, 0), 2.8)) if (ja.add(e)) {
								e.timeUntilRegen = 0;
								Combate.golpear(c, p, e, d * 2);
							}
						});
						som(m, "entity.player.attack.sweep", pos, 0.6, 1.5);
					});
				}
			}
			// passa por até 7 inimigos, cortando duas vezes cada, e volta
			case "assassino4" -> {
				List<LivingEntity> l = primeiros(preferir(perto(p, 12)), 7);
				if (l.isEmpty()) return semAlvo(p);
				ligar(p, "intocavel", l.size() * 0.3 + 1);
				Combate.proteger(p, 5);
				for (int k = 0; k < l.size(); k++) {
					LivingEntity e = l.get(k);
					Agenda.depois(1 + k * 6, () -> {
						if (!aqui(p, m) || !vale(e)) return;
						Vec3d de = p.getPos().add(0, 1, 0);
						if (atras(p, m, e, "sem_espaco")) risco(m, a, de, peito(e), 0.8);
						som(m, "entity.player.attack.crit", e.getPos(), 1.5, 1);
						xis(m, a, b, peito(e), plana(p), 1.3);
						p.swingHand(Hand.MAIN_HAND, true);
						e.timeUntilRegen = 0;
						Combate.golpear(a, p, e, d * 0.9);
						Agenda.depois(3, () -> {
							if (!aqui(p, m) || !vale(e)) return;
							p.swingHand(Hand.OFF_HAND, true);
							e.timeUntilRegen = 0;
							Combate.golpear(b, p, e, d * 0.9);
						});
					});
				}
				Agenda.depois(4 + l.size() * 6, () -> {
					if (!aqui(p, m)) return;
					com.swordmasters.Poderes.irPara(p, m, pos);
					som(m, "entity.enderman.teleport", pos, 1.5, 0.8);
				});
			}
			// dez lâminas em leque, que vão e voltam para a mão
			case "assassino5" -> {
				som(m, "item.trident.throw", pos, 1.5, 1.5);
				Set<LivingEntity> ida = new HashSet<>(), volta = new HashSet<>();
				Agenda.repetir(24, 1, i -> {
					if (!aqui(p, m)) return;
					boolean vai = i < 12;
					Vec3d o = vai ? pos : p.getPos();
					double r = 1.2 * (vai ? i + 1 : 24 - i);
					for (int k = 0; k < 10; k++) {
						double g = Math.toRadians(-54 + k * 12);
						Vec3d v = new Vec3d(f.x * Math.cos(g) - f.z * Math.sin(g), 0, f.z * Math.cos(g) + f.x * Math.sin(g));
						Vec3d q = o.add(v.multiply(r)).add(0, 1, 0);
						faisca(m, k % 2 == 0 ? a : b, q);
						for (LivingEntity e : perto(m, q.add(0, -1, 0), 1.7)) if ((vai ? ida : volta).add(e)) {
							e.timeUntilRegen = 0;
							Combate.golpear(k % 2 == 0 ? a : b, p, e, d * (vai ? 1.1 : 1.4));
						}
					}
					if (i == 12) som(m, "item.trident.return", p.getPos(), 1.4, 1.5);
				});
			}
			default -> {
				return false;
			}
		}
		return true;
	}
}
