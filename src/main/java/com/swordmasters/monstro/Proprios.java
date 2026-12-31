package com.swordmasters.monstro;

import com.swordmasters.Agenda;
import com.swordmasters.Elemento;
import com.swordmasters.Util;
import com.swordmasters.rede.Golpes;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

import static com.swordmasters.monstro.Ataques.ATORDOA;
import static com.swordmasters.monstro.Ataques.NADA;
import static com.swordmasters.monstro.Ataques.pode;
import static com.swordmasters.monstro.Ataques.poe;
import static com.swordmasters.monstro.Ataques.zona;

/** O segundo golpe de cada monstro comum: um jeito de atacar que é só dele, sempre com aviso e sempre com uma saída. */
final class Proprios {
	private Proprios() {}

	static void segundo(Monstro c, ServerWorld m, LivingEntity t) {
		float d = c.especie.dano() * 0.8f;
		List<LivingEntity> l = List.of(t);
		Consumer<LivingEntity> fogo = e -> e.setOnFireForTicks(60), lento = poe(StatusEffects.SLOWNESS, 2, 2), veneno = poe(StatusEffects.POISON, 3, 0);
		switch (c.especie.id()) {
			// racham o chão em três linhas: fique entre elas
			case "golem" -> riscos(c, m, t, Elemento.TERRA, 3, 0.5, d, NADA);
			case "carrasco" -> riscos(c, m, t, Elemento.FOGO, 3, 0.42, d, fogo);
			// quatro ou seis braços que saem dele: fique nas diagonais
			case "cervo_lamina" -> estrela(c, m, t, Elemento.LUZ, 4, d, NADA);
			case "rastejante_cristal" -> estrela(c, m, t, Elemento.GELO, 6, d, lento);
			// cercam o alvo: o meio é seguro na primeira vez e perigoso na segunda
			case "golem_cristal" -> cerco(c, m, t, "espinhos", Elemento.GELO, d, NADA);
			case "ent" -> cerco(c, m, t, "espinhos", Elemento.TERRA, d, lento);
			case "medusa" -> cerco(c, m, t, "relampago", Elemento.ASTRAL, d, NADA);
			case "necromante" -> cerco(c, m, t, "espinhos", Elemento.WITHER, d, poe(StatusEffects.WITHER, 2, 0));
			// a cauda ou o pisão corre em volta: pule na hora
			case "basilisco" -> ondas(c, m, Elemento.VENENO, 2, d, veneno);
			case "javali_runico" -> ondas(c, m, Elemento.TERRA, 2, d, NADA);
			case "brasalume" -> ondas(c, m, Elemento.FOGO, 3, d * 0.8f, fogo);
			case "sentinela" -> ondas(c, m, Elemento.ASTRAL, 3, d, NADA);
			// somem no chão e saem embaixo de você
			case "escorpiao" -> mergulho(c, m, t, Elemento.TERRA, d, veneno);
			case "salamandra" -> mergulho(c, m, t, Elemento.FOGO, d, fogo);
			// puxam para perto: saia da linha antes
			case "planta" -> puxao(c, m, t, Elemento.VENENO, d, veneno);
			case "viuva" -> puxao(c, m, t, Elemento.SOMBRA, d, lento);
			case "mimico" -> puxao(c, m, t, Elemento.SANGUE, d, ATORDOA);
			// sequência de cortes, cada um mirado de novo
			case "samurai" -> cortes(c, m, t, Elemento.SANGUE, 3, 13, d, NADA);
			case "armadura_vazia" -> cortes(c, m, t, Elemento.VAZIO, 3, 15, d, NADA);
			case "cavaleiro_veneno" -> cortes(c, m, t, Elemento.VENENO, 2, 16, d, veneno);
			case "reflexo" -> cortes(c, m, t, Elemento.GELO, 4, 11, d * 0.9f, NADA);
			// giram a arma: afaste-se
			case "cavaleiro_fogo" -> giro(c, m, Elemento.FOGO, 2, d, fogo);
			case "enferrujado" -> giro(c, m, Elemento.TERRA, 1, d, NADA);
			case "espantalho" -> giro(c, m, Elemento.SOMBRA, 2, d, poe(StatusEffects.WEAKNESS, 4, 0));
			// espiral que abre a partir dele
			case "mariposa" -> espiral(c, m, Elemento.LUZ, d * 0.7f, poe(StatusEffects.BLINDNESS, 2, 0));
			case "farao" -> espiral(c, m, Elemento.TERRA, d * 0.9f, NADA);
			case "cogumelao" -> espiral(c, m, Elemento.VENENO, d * 0.8f, poe(StatusEffects.NAUSEA, 5, 0));
			// a carapaça fecha e estoura
			case "caranguejo" -> casco(c, m, Elemento.AGUA, d);
			// o feixe varre de um lado ao outro
			case "vigia" -> varredura(c, m, t, Elemento.VAZIO, d);
			case "arraia" -> varredura(c, m, t, Elemento.ASTRAL, d * 0.9f);
			// o uivo chama a matilha e congela quem está na frente
			case "lobo_gelo" -> uivo(c, m, t, Elemento.GELO, d, poe(StatusEffects.SLOWNESS, 3, 1));
			case "cao_infernal" -> botes(c, m, t, Elemento.FOGO, d, fogo);
			case "lamina_viva" -> botes(c, m, t, Elemento.LUZ, d, NADA);
			case "corvo" -> Ataques.salto(c, m, t, Elemento.SOMBRA, d, poe(StatusEffects.BLINDNESS, 2, 0));
			case "cavaleiro_gelo" -> Ataques.salto(c, m, t, Elemento.GELO, d, lento);
			case "colecionador" -> Ataques.salto(c, m, t, Elemento.TERRA, d * 1.1f, NADA);
			case "yeti" -> Ataques.varias(c, m, t, 4, 8, "queda", Elemento.GELO, d * 0.8f, poe(StatusEffects.SLOWNESS, 3, 1));
			case "gargula" -> Ataques.sopro(c, m, t, Elemento.TERRA, d, poe(StatusEffects.SLOWNESS, 2, 3));
			case "fenix" -> Ataques.sopro(c, m, t, Elemento.FOGO, d, fogo);
			case "forjado" -> Ataques.sopro(c, m, t, Elemento.FOGO, d, fogo);
			case "espectro" -> Ataques.explosao(c, m, 4, Elemento.SOMBRA, d, poe(StatusEffects.DARKNESS, 4, 0));
			case "cavaleiro_estelar" -> Ataques.passo(c, m, l, Elemento.ASTRAL, d);
			default -> {
				Ataques.especial(c, m, t);
				return;
			}
		}
		Util.som(m, "entity.evoker.prepare_attack", c.getPos(), 1.1, 0.7);
	}

	private static double rumo(Monstro c, LivingEntity t) {
		return Math.atan2(t.getZ() - c.getZ(), t.getX() - c.getX());
	}

	private static void riscos(Monstro c, ServerWorld m, LivingEntity t, Elemento cor, int n, double abre, float dano, Consumer<LivingEntity> e) {
		c.animar("pisao");
		double r = rumo(c, t);
		Vec3d o = c.getPos();
		for (int i = 0; i < n; i++) Ataques.reta(c, m, "rachadura", cor, o, r + (i - (n - 1) / 2.0) * abre, 6, 1.0, dano, 22, e);
		Agenda.depois(22, () -> Util.som(m, "item.mace.smash_ground", o, 0.8, 1.4));
	}

	private static void estrela(Monstro c, ServerWorld m, LivingEntity t, Elemento cor, int n, float dano, Consumer<LivingEntity> e) {
		c.animar("invocar");
		double r = rumo(c, t);
		Vec3d o = c.getPos();
		for (int i = 0; i < n; i++) Ataques.reta(c, m, Golpes.forma(cor), cor, o, r + i * Math.PI * 2 / n, 5, 0.95, dano, 24, e);
		// a segunda vem no espaço que era seguro
		Agenda.depois(22, () -> {
			if (pode(c)) for (int i = 0; i < n; i++) Ataques.reta(c, m, Golpes.forma(cor), cor, o, r + (i + 0.5) * Math.PI * 2 / n, 5, 0.95, dano, 24, e);
		});
	}

	private static void cerco(Monstro c, ServerWorld m, LivingEntity t, String forma, Elemento cor, float dano, Consumer<LivingEntity> e) {
		c.animar("invocar");
		Golpes.preso(m, "carga", cor, c, null, Vec3d.ZERO, 0.6, 20, 0);
		Vec3d q = t.getPos();
		for (int i = 0; i < 6; i++) zona(c, m, forma, cor, q.add(Math.cos(i * Math.PI / 3) * 3, 0, Math.sin(i * Math.PI / 3) * 3), 1.35, dano, 22, e);
		Agenda.depois(20, () -> zona(c, m, forma, cor, q, 1.7, dano, 24, e));
	}

	private static void ondas(Monstro c, ServerWorld m, Elemento cor, int n, float dano, Consumer<LivingEntity> e) {
		c.animar("pisao");
		Vec3d o = c.getPos();
		Golpes.preso(m, "carga", cor, c, null, Vec3d.ZERO, c.getWidth(), 18, 0);
		for (int i = 0; i < n; i++) Ataques.roda(c, m, cor, o, 2.6 + i * 2.6, dano, 20 + i * 9, p -> {
			Util.empurrarDe(p, o, 0.5, 0.35);
			e.accept(p);
		});
		Agenda.depois(20, () -> Util.som(m, "item.mace.smash_ground", o, 0.6, 1.2));
	}

	private static void mergulho(Monstro c, ServerWorld m, LivingEntity t, Elemento cor, float dano, Consumer<LivingEntity> e) {
		c.animar("salto");
		Vec3d o = c.getPos();
		Util.som(m, "block.sand.break", o, 0.6, 1.5);
		Agenda.repetir(10, 2, i -> {
			if (!pode(c) || !Util.vale(t)) return;
			Vec3d q = o.lerp(t.getPos(), i / 9.0);
			Util.faisca(m, cor, q.add(0, 0.15, 0));
			m.spawnParticles(new net.minecraft.particle.BlockStateParticleEffect(net.minecraft.particle.ParticleTypes.BLOCK, m.getBlockState(net.minecraft.util.math.BlockPos.ofFloored(q).down())), q.x, q.y + 0.1, q.z, 10, 0.4, 0.1, 0.4, 0.1);
		});
		Agenda.depois(8, () -> {
			if (pode(c)) c.addStatusEffect(new StatusEffectInstance(StatusEffects.INVISIBILITY, 34, 0, false, false));
		});
		Agenda.depois(20, () -> {
			if (!pode(c) || !Util.vale(t)) return;
			Vec3d q = t.getPos();
			zona(c, m, "rachadura", cor, q, 2.1, dano, 20, p -> {
				Util.empurrarDe(p, q, 0.4, 0.7);
				e.accept(p);
			});
			Agenda.depois(20, () -> {
				if (!pode(c)) return;
				c.removeStatusEffect(StatusEffects.INVISIBILITY);
				c.teleport(q.x, q.y, q.z, false);
				c.animar("golpe");
				Util.som(m, "item.mace.smash_ground", q, 1, 1.2);
			});
		});
	}

	private static void puxao(Monstro c, ServerWorld m, LivingEntity t, Elemento cor, float dano, Consumer<LivingEntity> e) {
		c.animar("sopro");
		Vec3d o = c.getPos(), v = new Vec3d(t.getX() - o.x, 0, t.getZ() - o.z), dir = v.lengthSquared() < 0.01 ? new Vec3d(0, 0, 1) : v.normalize();
		double longe = 9;
		Golpes.livre(m, "trilha", cor, o, dir.multiply(longe), 0.9, 20, 6);
		Agenda.depois(20, () -> {
			if (!pode(c)) return;
			Util.som(m, "entity.fishing_bobber.retrieve", o, 0.6, 1.6);
			for (LivingEntity p : Ataques.vitimas(c, m, longe + 1)) {
				Vec3d x = new Vec3d(p.getX() - o.x, 0, p.getZ() - o.z);
				double k = x.dotProduct(dir);
				if (k < 0 || k > longe || x.subtract(dir.multiply(k)).length() > 1.1 || Math.abs(p.getY() - o.y) > 2.5) continue;
				Ataques.bater(c, p, dano);
				Vec3d puxa = x.multiply(-Math.min(1.5, k * 0.2) / Math.max(1, x.length()));
				p.setVelocity(puxa.x, 0.3, puxa.z);
				p.velocityModified = true;
				Golpes.preso(m, "corte", cor, c, p, dir, c.getWidth() + 1.4, 0, 8);
				e.accept(p);
			}
		});
	}

	private static void cortes(Monstro c, ServerWorld m, LivingEntity t, Elemento cor, int n, int ritmo, float dano, Consumer<LivingEntity> e) {
		for (int i = 0; i < n; i++) {
			int k = i;
			Agenda.depois(i * ritmo + 1, () -> {
				if (!pode(c) || !Util.vale(t)) return;
				double r = rumo(c, t);
				Vec3d dir = new Vec3d(Math.cos(r), 0, Math.sin(r)), q = c.getPos().add(dir.multiply(c.getWidth() * 0.5 + 1.5));
				c.getLookControl().lookAt(t, 90, 60);
				c.animar(k % 2 == 0 ? "corte" : "golpe");
				zona(c, m, "giro", cor, q, 1.9, dano * 0.75f, k == 0 ? 20 : ritmo + 3, e);
				Agenda.depois(k == 0 ? 16 : ritmo - 1, () -> {
					if (!pode(c)) return;
					c.setVelocity(dir.x * 0.45, 0.08, dir.z * 0.45);
					c.velocityModified = true;
					c.swingHand(net.minecraft.util.Hand.MAIN_HAND);
				});
			});
		}
	}

	private static void giro(Monstro c, ServerWorld m, Elemento cor, int n, float dano, Consumer<LivingEntity> e) {
		for (int i = 0; i < n; i++) {
			int k = i;
			Agenda.depois(i * 22 + 1, () -> {
				if (!pode(c)) return;
				c.animar("giro");
				zona(c, m, "giro", cor, c.getPos(), 3.2 + k * 0.8, dano, 22, p -> {
					Util.empurrarDe(p, c.getPos(), 0.9, 0.35);
					e.accept(p);
				});
			});
		}
	}

	private static void espiral(Monstro c, ServerWorld m, Elemento cor, float dano, Consumer<LivingEntity> e) {
		c.animar("invocar");
		Vec3d o = c.getPos();
		double g = c.getRandom().nextDouble() * Math.PI * 2;
		for (int b = 0; b < 2; b++) for (int i = 0; i < 9; i++) {
			double a = g + b * Math.PI + i * 0.62, r = 1.6 + i * 0.62;
			Vec3d q = o.add(Math.cos(a) * r, 0, Math.sin(a) * r);
			Agenda.depois(i * 3 + 1, () -> zona(c, m, cor == Elemento.LUZ ? "pilar" : "espinhos", cor, q, 1.5, dano, 22, e));
		}
	}

	private static void casco(Monstro c, ServerWorld m, Elemento cor, float dano) {
		c.animar("invocar");
		c.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 40, 2, false, false));
		c.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 36, 6, false, false));
		Golpes.preso(m, "carga", cor, c, null, Vec3d.ZERO, c.getWidth(), 34, 0);
		Util.som(m, "item.armor.equip_turtle", c.getPos(), 0.7, 2);
		Vec3d o = c.getPos();
		zona(c, m, "cupula", cor, o, 3.6, dano, 36, p -> Util.empurrarDe(p, o, 1.3, 0.5));
		Agenda.depois(36, () -> Util.som(m, "entity.generic.splash", o, 0.6, 2));
	}

	private static void varredura(Monstro c, ServerWorld m, LivingEntity t, Elemento cor, float dano) {
		c.animar("feixe");
		double r = rumo(c, t);
		int s = c.getRandom().nextBoolean() ? 1 : -1;
		for (int i = 0; i < 5; i++) {
			double g = r + s * (i - 2) * 0.30;
			Agenda.depois(8 + i * 5, () -> {
				if (!pode(c)) return;
				Vec3d de = c.getPos().add(0, 1.0, 0), v = new Vec3d(Math.cos(g), 0, Math.sin(g));
				Golpes.livre(m, "raio", cor, de, v.multiply(13), 0.4, 14, 6);
				Agenda.depois(14, () -> {
					if (!pode(c)) return;
					Util.som(m, "entity.guardian.attack", de, 1.8, 0.8);
					for (LivingEntity p : Ataques.vitimas(c, m, 14)) {
						Vec3d x = new Vec3d(p.getX() - de.x, 0, p.getZ() - de.z);
						double k = x.dotProduct(v);
						if (k > 0 && k < 13 && x.subtract(v.multiply(k)).length() < 0.9 && p.getY() < de.y + 0.6 && p.getY() + p.getHeight() > de.y - 0.6) Ataques.bater(c, p, dano);
					}
				});
			});
		}
	}

	private static void uivo(Monstro c, ServerWorld m, LivingEntity t, Elemento cor, float dano, Consumer<LivingEntity> e) {
		Util.som(m, "entity.wolf.howl", c.getPos(), 0.7, 2);
		for (Monstro a : m.getEntitiesByClass(Monstro.class, c.getBoundingBox().expand(16), x -> x.especie.id().equals(c.especie.id()) && x.isAlive())) {
			a.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 100, 1, false, true));
			if (a != c && a.getTarget() == null) a.setTarget(t);
			Util.anel(m, cor.cor, a.getPos(), 1.4);
		}
		Agenda.depois(8, () -> {
			if (pode(c) && Util.vale(t)) Ataques.sopro(c, m, t, cor, dano, e);
		});
	}

	/** Duas investidas curtas, a segunda mirada de onde ele parou. */
	private static void botes(Monstro c, ServerWorld m, LivingEntity t, Elemento cor, float dano, Consumer<LivingEntity> e) {
		Set<Integer> feitos = new HashSet<>();
		for (int i = 0; i < 2; i++) {
			int k = i;
			Agenda.depois(1 + i * 34, () -> {
				if (pode(c) && Util.vale(t) && feitos.add(k)) Ataques.investida(c, m, List.of(t), dano * 0.8f, cor, e);
			});
		}
	}
}
