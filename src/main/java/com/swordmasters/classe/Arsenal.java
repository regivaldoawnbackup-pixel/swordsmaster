package com.swordmasters.classe;

import com.swordmasters.Agenda;
import com.swordmasters.Dados;
import com.swordmasters.Elemento;
import com.swordmasters.Mana;
import com.swordmasters.SwordMasters;
import com.swordmasters.equipamento.Bonus;
import com.swordmasters.nivel.Missoes;
import com.swordmasters.nivel.Niveis;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Rarity;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

import static com.swordmasters.classe.Alvos.*;
import static com.swordmasters.Elemento.*;
import static com.swordmasters.Util.*;

/** O que flechas e escudos elementais fazem. */
public final class Arsenal {
	public record Dado(int bloqueia, float forca, int arco, int escudo, Rarity raridade, String reparo) {
		/** Versão II, com ouro e gemas. */
		Dado melhor() {
			return new Dado(Math.min(85, bloqueia + 10), forca * 1.3f, arco * 2, escudo * 2, Rarity.EPIC, reparo);
		}
	}

	private static final int PERFEITO = 8, REAGE = 20, RAJADA = 15;
	private static final Map<Elemento, Dado> DADOS = new EnumMap<>(Elemento.class);
	public static final List<Item> ITENS = new ArrayList<>(), ARCOS = new ArrayList<>();
	private static final Map<Entity, ArcoItem> FLECHAS = new HashMap<>();
	/** Jogador -> tick em que começou a defender. */
	private static final Map<UUID, Long> SUBIU = new HashMap<>(), REAGIU = new HashMap<>(), GASTOU = new HashMap<>();

	private Arsenal() {}

	public static void registrar() {
		for (String l : Dados.linhas("arsenal.txt")) {
			String[] c = l.split(" ");
			Elemento e = Elemento.de(c[0]);
			Dado d = new Dado(Integer.parseInt(c[1]), Float.parseFloat(c[2]), Integer.parseInt(c[3]), Integer.parseInt(c[4]), Rarity.valueOf(c[5].toUpperCase(Locale.ROOT)), c[6]);
			DADOS.put(e, d);
			ARCOS.add(Registry.register(Registries.ITEM, SwordMasters.id("arco_" + c[0]), new ArcoItem(e, d)));
			ARCOS.add(Registry.register(Registries.ITEM, SwordMasters.id("arco_" + c[0] + "_2"), new ArcoItem(e, d.melhor())));
			ITENS.add(Registry.register(Registries.ITEM, SwordMasters.id("escudo_" + c[0]), new EscudoItem(e, d)));
			ITENS.add(Registry.register(Registries.ITEM, SwordMasters.id("escudo_" + c[0] + "_2"), new EscudoItem(e, d.melhor())));
		}
		ITENS.addAll(0, ARCOS);
		for (String l : Dados.linhas("armas.txt")) {
			// id dano durabilidade raridade reparo
			String[] c = l.split(" ");
			ITENS.add(Registry.register(Registries.ITEM, SwordMasters.id(c[0]), new ArmaItem(c[0], Integer.parseInt(c[1]), Integer.parseInt(c[2]), Rarity.valueOf(c[3].toUpperCase(Locale.ROOT)), c[4])));
		}
	}

	public static Dado de(Elemento e) {
		return DADOS.get(e);
	}

	private static Elemento sorteado(Elemento e, PlayerEntity p) {
		return e == CAOS ? Magia.acaso(p) : e;
	}

	private static List<LivingEntity> monstros(ServerWorld m, Vec3d pos, double raio) {
		List<LivingEntity> l = perto(m, pos, raio);
		l.removeIf(e -> !(e instanceof Monster));
		return l;
	}

	// ---------- Escudos ----------
	private static EquipmentSlot lugar(PlayerEntity p) {
		if (p.getOffHandStack().getItem() instanceof EscudoItem && Porte.pode(p, p.getOffHandStack())) return EquipmentSlot.OFFHAND;
		return p.getMainHandStack().getItem() instanceof EscudoItem && Porte.pode(p, p.getMainHandStack()) ? EquipmentSlot.MAINHAND : null;
	}

	/** Serve também para o desenho: escudo na mão e agachado, ou botão direito. */
	public static boolean defendendo(LivingEntity e) {
		return e instanceof PlayerEntity p && lugar(p) != null && !p.isSpectator() && (p.isSneaking() || p.isUsingItem() && p.getActiveItem().getItem() instanceof EscudoItem);
	}

	private static boolean apara(PlayerEntity p, DamageSource f) {
		if (f.isIn(DamageTypeTags.BYPASSES_SHIELD) || f.isIn(DamageTypeTags.BYPASSES_INVULNERABILITY) || !defendendo(p)) return false;
		Entity de = f.getAttacker() != null ? f.getAttacker() : f.getSource();
		if (de == null || de == p) return false;
		return de.getPos().subtract(p.getPos()).multiply(1, 0, 1).normalize().dotProduct(plana(p)) > 0.2;
	}

	/** Devolve false quando o escudo para o golpe inteiro: flecha ou bloqueio perfeito. */
	public static boolean podeFerir(PlayerEntity p, DamageSource f, float dano) {
		if (!apara(p, f)) return true;
		long agora = Agenda.agora();
		boolean perfeito = agora - SUBIU.getOrDefault(p.getUuid(), agora) <= PERFEITO;
		if (agora - GASTOU.getOrDefault(p.getUuid(), -99L) >= 5) {
			GASTOU.put(p.getUuid(), agora);
			EquipmentSlot onde = lugar(p);
			Agenda.depois(1, () -> aparar(p, f.getAttacker() instanceof LivingEntity a ? a : null, onde, dano, perfeito));
		}
		return !perfeito && !f.isIn(DamageTypeTags.IS_PROJECTILE);
	}

	public static float danoRecebido(PlayerEntity p, DamageSource f, float dano) {
		return apara(p, f) ? dano * (1 - ((EscudoItem) p.getEquippedStack(lugar(p)).getItem()).dado.bloqueia / 100f) : dano;
	}

	private static void aparar(PlayerEntity p, LivingEntity autor, EquipmentSlot onde, float veio, boolean perfeito) {
		if (!vale(p) || !(p.getWorld() instanceof ServerWorld m)) return;
		ItemStack s = p.getEquippedStack(onde);
		if (!(s.getItem() instanceof EscudoItem x)) return;
		Vec3d v = p.getPos().add(plana(p).multiply(0.9));
		som(m, "item.shield.block", p.getPos(), perfeito ? 1.4 : 0.9, 1);
		for (int i = 0; i < 3; i++) faisca(m, x.tipo, v.add(m.random.nextDouble() - 0.5, 0.7 + m.random.nextDouble(), m.random.nextDouble() - 0.5));
		if (!p.isCreative()) s.damage(Math.max(1, Math.round(veio / 5)), p, onde);
		if (perfeito) {
			Mana.somar(p, 10);
			avisar(p, "perfeito");
			som(m, "block.anvil.land", p.getPos(), 1.9, 0.4);
			if (autor instanceof com.swordmasters.monstro.Monstro b && b.especie.chefe()) b.abalar(0.15f);
			else if (autor != null && !Bonus.chefe(autor)) efeito(autor, StatusEffects.SLOWNESS, 1.5, 5);
			Missoes.anotar(p, "perfeito");
		}
		if (autor == null || !vale(autor) || autor instanceof PlayerEntity || Agenda.agora() - REAGIU.getOrDefault(p.getUuid(), -99L) < REAGE) return;
		REAGIU.put(p.getUuid(), Agenda.agora());
		reagir(sorteado(x.tipo, p), p, m, autor, perfeito ? 1.5f : 1);
	}

	/** O que cada escudo devolve a quem bateu. */
	private static void reagir(Elemento k, PlayerEntity p, ServerWorld m, LivingEntity a, float f) {
		double dano = (6 + Niveis.de(p).nivel * 0.4) * f;
		boolean grande = Bonus.chefe(a);
		Vec3d pos = p.getPos();
		switch (k) {
			case TERRA -> efeito(p, StatusEffects.ABSORPTION, 8, 1);
			case AGUA -> p.heal(2 * f);
			case VENTO -> empurrarDe(a, pos, 1.6 * f, 0.5);
			case VENENO -> efeito(a, StatusEffects.POISON, 5 * f, 1);
			case GELO -> efeito(a, StatusEffects.SLOWNESS, 3 * f, grande ? 1 : 6);
			case FOGO -> {
				queimar(a, Math.round(5 * f));
				ferir(p, a, dano * 0.6);
			}
			case RAIO -> {
				for (LivingEntity q : primeiros(monstros(m, a.getPos(), 6), 3)) {
					roda(m, RAIO, q.getPos(), 0.6, 6, 0, 0.5);
					ferir(p, q, dano);
				}
			}
			case SANGUE -> {
				ferir(p, a, dano * 0.7);
				p.heal(2.5f * f);
			}
			case LUZ -> {
				efeito(a, StatusEffects.BLINDNESS, 4 * f, 0);
				efeito(a, StatusEffects.WEAKNESS, 4 * f, 1);
			}
			case SOMBRA -> efeito(p, StatusEffects.INVISIBILITY, 3 * f, 0);
			case ASTRAL -> Mana.somar(p, 6 * f);
			case VAZIO -> {
				if (grande) {
					empurrarDe(a, pos, 1.5, 0.3);
					return;
				}
				double g = m.random.nextDouble() * Math.PI * 2;
				a.teleport(pos.x + Math.cos(g) * 9, pos.y + 1, pos.z + Math.sin(g) * 9, true);
				som(m, "entity.enderman.teleport", pos, 1.2, 1);
			}
			case WITHER -> efeito(a, StatusEffects.WITHER, 4 * f, 1);
			case DRAGAO -> {
				roda(m, DRAGAO, pos, 3, 16, 0, 0.5);
				som(m, "entity.generic.explode", pos, 1.4, 0.5);
				for (LivingEntity q : monstros(m, pos, 4)) {
					ferir(p, q, dano * 1.2);
					empurrarDe(q, pos, 1, 0.4);
				}
			}
			case SUPREMO -> {
				reagir(WITHER, p, m, a, f);
				reagir(LUZ, p, m, a, f);
				reagir(DRAGAO, p, m, a, f);
			}
			default -> { }
		}
	}

	// ---------- Flechas ----------
	static void lancar(Entity e, ArcoItem k) {
		if (!e.getWorld().isClient()) FLECHAS.put(e, k);
	}

	static boolean pagarRajada(PlayerEntity p) {
		if (!p.isCreative()) {
			if (Mana.de(p) < RAJADA) {
				avisar(p, "sem_rajada");
				return false;
			}
			Mana.somar(p, -RAJADA);
		}
		p.getWorld().playSound(null, p.getX(), p.getY(), p.getZ(), com.swordmasters.Sons.no(net.minecraft.sound.SoundEvents.ENTITY_ARROW_SHOOT), net.minecraft.sound.SoundCategory.PLAYERS, 1, 1.4f);
		return true;
	}

	/** Dano da flecha elemental; o efeito vem no tick seguinte. */
	public static float flecha(PlayerEntity p, Entity tiro, LivingEntity alvo, float n) {
		ArcoItem arco = tiro == null ? null : FLECHAS.remove(tiro);
		if (arco == null) return n;
		Elemento k = sorteado(arco.tipo, p);
		n *= 1.95f * arco.dado.forca * (1 + 0.01f * Niveis.de(p).nivel);
		if (k == LUZ && mortoVivo(alvo)) n *= 1.6f;
		if (k == SOMBRA && p.getRandom().nextFloat() < 0.3f) n *= 2;
		float fim = n;
		Agenda.depois(1, () -> acertar(k, p, alvo, fim));
		return n;
	}

	private static void area(ServerWorld m, Elemento k, PlayerEntity p, LivingEntity alvo, Vec3d pos, double raio, double dano, java.util.function.Consumer<LivingEntity> faz) {
		roda(m, k, pos, raio * 0.6, 10, 0, 0.5);
		for (LivingEntity q : monstros(m, pos, raio)) {
			if (q != alvo) ferir(p, q, dano);
			if (faz != null) faz.accept(q);
		}
	}

	/** O que cada elemento faz ao acertar de longe; n = dano que a flecha ou a magia causou. */
	static void acertar(Elemento k, PlayerEntity p, LivingEntity a, double n) {
		if (!vale(p) || a.isRemoved() || !(a.getWorld() instanceof ServerWorld m)) return;
		Vec3d pos = a.getPos(), de = p.getPos();
		switch (k) {
			case TERRA -> {
				area(m, k, p, a, pos, 3, n * 0.5, null);
				som(m, "block.stone.break", pos, 0.7, 1);
			}
			case AGUA -> area(m, k, p, a, pos, 3, n * 0.3, q -> {
				empurrarDe(q, de, 1.1, 0.25);
				efeito(q, StatusEffects.SLOWNESS, 3, 1);
			});
			case VENTO -> {
				double longe = Math.min(1, de.distanceTo(pos) / 40); // até +80% de longe
				if (longe > 0.2) Agenda.depois(11, () -> ferir(p, a, n * 0.8 * longe));
				empurrarDe(a, de, 1.2, 0.4);
			}
			case VENENO -> area(m, k, p, a, pos, 3.5, n * 0.2, q -> efeito(q, StatusEffects.POISON, 5, 1));
			case GELO -> {
				congelar(m, a, 3, Bonus.chefe(a) ? 1 : 6);
				roda(m, k, pos, 1, 12, 0, 0.5);
			}
			case FOGO -> {
				area(m, k, p, a, pos, 3, n * 0.5, q -> incendiar(m, q, 5));
				incendiar(m, a, 8);
				som(m, "entity.generic.explode", pos, 1.6, 0.4);
			}
			case RAIO -> {
				// o raio cai no alvo e salta para os vizinhos
				if (Estados.falta(p, "raio_arma") == 0) {
					Estados.ligar(p, "raio_arma", 1);
					relampago(p, m, pos);
				}
				List<LivingEntity> l = monstros(m, pos, 7);
				l.remove(a);
				for (int i = 0; i < Math.min(3, l.size()); i++) {
					LivingEntity q = l.get(i);
					Agenda.depois(3 + i * 3, () -> {
						if (!vale(q)) return;
						risco(m, RAIO, pos.add(0, 1, 0), peito(q), 0.9);
						ferir(p, q, n * 0.6);
					});
				}
			}
			case SANGUE -> p.heal((float) Math.min(6, n * 0.12));
			case LUZ -> {
				efeito(a, StatusEffects.WEAKNESS, 4, 0);
				efeito(a, StatusEffects.GLOWING, 4, 0);
				roda(m, k, pos, 0.8, 10, 0, 0.5);
			}
			case SOMBRA -> efeito(a, StatusEffects.BLINDNESS, 3, 0);
			case ASTRAL -> {
				for (int t : new int[]{12, 24}) Agenda.depois(t, () -> {
					if (!vale(a)) return;
					risco(m, ASTRAL, a.getPos().add(0, 6, 0), a.getPos(), 1);
					som(m, "entity.firework_rocket.twinkle", a.getPos(), 1.3, 1);
					ferir(p, a, n * 0.4);
				});
			}
			case VAZIO -> {
				roda(m, k, pos, 3, 14, 0, 0.5);
				for (LivingEntity q : monstros(m, pos, 6)) if (q != a && !Bonus.chefe(q)) empurrarDe(q, pos, -1.1, 0.2);
				Agenda.depois(12, () -> {
					if (vale(p)) for (LivingEntity q : monstros(m, pos, 2.5)) ferir(p, q, n * 0.4);
				});
			}
			case WITHER -> {
				efeito(a, StatusEffects.WITHER, 5, 1);
				efeito(a, StatusEffects.WEAKNESS, 5, 0);
			}
			case DRAGAO -> {
				area(m, k, p, a, pos, 4.5, n * 0.7, q -> {
					empurrarDe(q, pos, 0.8, 0.35);
					incendiar(m, q, 5);
				});
				som(m, "entity.generic.explode", pos, 1, 0.8);
			}
			case SUPREMO -> {
				acertar(WITHER, p, a, n);
				acertar(DRAGAO, p, a, n * 0.7);
				acertar(VAZIO, p, a, n);
			}
			default -> { }
		}
	}

	/** A flecha bateu no chão: o poder sai ali, mais fraco, em quem estiver a até 3 blocos. */
	static void impacto(Elemento e, PlayerEntity p, ServerWorld m, Vec3d o, double n) {
		Elemento k = sorteado(e, p);
		Dado d = DADOS.get(e);
		double dano = Math.max(4, n) * (d == null ? 1 : d.forca()) * (1 + 0.01 * Niveis.de(p).nivel) * 0.6;
		faisca(m, k, o);
		roda(m, k, o, 1.6, 12, 0, 0.3);
		som(m, "entity.arrow.hit", o, 0.8, 1);
		List<LivingEntity> l = perto(m, o, 3);
		if (k == RAIO && Estados.falta(p, "raio_arma") == 0) {
			Estados.ligar(p, "raio_arma", 1);
			relampago(p, m, o);
		}
		if (k == GELO) m.spawnParticles(net.minecraft.particle.ParticleTypes.SNOWFLAKE, o.x, o.y + 0.3, o.z, 30, 1.2, 0.3, 1.2, 0.05);
		if (k == FOGO || k == DRAGAO) m.spawnParticles(net.minecraft.particle.ParticleTypes.FLAME, o.x, o.y + 0.2, o.z, 30, 1.1, 0.2, 1.1, 0.04);
		for (LivingEntity x : primeiros(l, 5)) {
			ferir(p, x, dano);
			acertar(k, p, x, dano * 0.5);
		}
	}

	// ---------- A cada tick ----------
	public static void cuidar(PlayerEntity p) {
		if (defendendo(p)) SUBIU.putIfAbsent(p.getUuid(), Agenda.agora());
		else SUBIU.remove(p.getUuid());
	}

	/** Rastro das flechas. */
	public static void passar(long tick) {
		if (tick % 2 != 0 || FLECHAS.isEmpty()) return;
		FLECHAS.entrySet().removeIf(f -> {
			Entity e = f.getKey();
			if (e.isRemoved() || e.age > 160 || e.age > 4 && e.getVelocity().lengthSquared() < 0.01) return true;
			if (e.getWorld() instanceof ServerWorld m) faisca(m, f.getValue().tipo, e.getPos());
			return false;
		});
	}

	public static void esquecer(UUID id) {
		SUBIU.remove(id);
		REAGIU.remove(id);
		GASTOU.remove(id);
	}

	public static void limpar() {
		FLECHAS.clear();
	}
}
