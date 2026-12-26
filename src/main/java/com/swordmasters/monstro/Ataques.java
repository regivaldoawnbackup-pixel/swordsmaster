package com.swordmasters.monstro;

import com.swordmasters.Agenda;
import com.swordmasters.Barra;
import com.swordmasters.Elemento;
import com.swordmasters.Util;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

/** Ataques especiais dos chefes: avisam no chão e só depois ferem. */
final class Ataques {
	private static final Consumer<PlayerEntity> NADA = p -> {};

	private Ataques() {}

	private static Consumer<PlayerEntity> poe(RegistryEntry<StatusEffect> id, int seg, int n) {
		return p -> p.addStatusEffect(new StatusEffectInstance(id, seg * 20, n));
	}

	private static List<PlayerEntity> alvos(Monstro c, ServerWorld m, double raio) {
		return m.getEntitiesByClass(PlayerEntity.class, c.getBoundingBox().expand(raio), p -> p.isAlive() && !p.isCreative() && !p.isSpectator());
	}

	private static double plano(Vec3d a, Vec3d b) {
		return Math.hypot(a.x - b.x, a.z - b.z);
	}

	private static void bater(Monstro c, PlayerEntity p, float dano) {
		if (Util.vale(c) && Util.vale(p)) p.damage(c.getDamageSources().mobAttack(c), dano);
	}

	private static void zona(Monstro c, ServerWorld m, Elemento cor, Vec3d pos, double raio, float dano, int espera, Consumer<PlayerEntity> extra) {
		for (int i = 0; i < Math.max(1, espera / 8); i++) Agenda.depois(i * 8 + 1, () -> Util.circulo(m, cor, pos, raio, 10 + (int) (raio * 2), 0));
		Agenda.depois(espera, () -> {
			if (!Util.vale(c)) return;
			Util.onda(m, cor, pos, raio * 1.2);
			Util.faisca(m, cor, pos.add(0, 1, 0));
			for (PlayerEntity p : alvos(c, m, 80)) {
				if (plano(p.getPos(), pos) > raio || Math.abs(p.getY() - pos.y) > 4) continue;
				bater(c, p, dano);
				extra.accept(p);
			}
		});
	}

	/** Escolhe e solta um ataque; devolve os ticks até o próximo. */
	static int atacar(Monstro c, ServerWorld m, boolean furia) {
		List<PlayerEntity> l = alvos(c, m, 48);
		if (l.isEmpty()) return 40;
		int n = c.getRandom().nextInt(3);
		switch (c.especie.id()) {
			case "mestre" -> {
				if (n == 0) chuva(c, m, l, furia, Elemento.LUZ, 16, NADA);
				else if (n == 1) explosao(c, m, furia ? 8 : 6, Elemento.SANGUE, 20, NADA);
				else investida(c, m, l, 18);
			}
			case "colosso" -> {
				if (n == 0) pisao(c, m, furia);
				else if (n == 1) meteoros(c, m, l, furia);
				else linha(c, m, l, furia, Elemento.CAOS, 18, NADA);
			}
			case "soberano", "soberano_2" -> {
				if (c.especie.id().equals("soberano_2") && c.getRandom().nextBoolean()) {
					if (n == 0) cruz(c, m, furia);
					else if (n == 1) eclipse(c, m, l);
					else for (int i = 0; i < 3; i++) Agenda.depois(i * 30 + 1, () -> passo(c, m, l, Elemento.SUPREMO, 24));
				} else if (n == 0) buracoNegro(c, m, furia, 26);
				else if (n == 1) passo(c, m, l, Elemento.ASTRAL, 22);
				else espiral(c, m, furia);
			}
			case "arauto" -> {
				if (n == 0) chuva(c, m, l, furia, Elemento.LUZ, 10, NADA);
				else if (n == 1) explosao(c, m, furia ? 7 : 5, Elemento.LUZ, 14, NADA);
				else investida(c, m, l, 14);
			}
			case "carcereiro" -> {
				if (n == 0) buracoNegro(c, m, furia, 20);
				else if (n == 1) chuva(c, m, l, furia, Elemento.AGUA, 15, poe(StatusEffects.SLOWNESS, 3, 3));
				else pisao(c, m, furia);
			}
			case "conde" -> {
				if (n == 0) chuva(c, m, l, furia, Elemento.SANGUE, 14, p -> c.heal(5));
				else if (n == 1) passo(c, m, l, Elemento.SANGUE, 16);
				else linha(c, m, l, furia, Elemento.SOMBRA, 14, p -> c.heal(5));
			}
			default -> {
				Elemento cor = switch (c.especie.id()) {
					case "guarda_inverno" -> Elemento.GELO;
					case "guarda_cinzas" -> Elemento.FOGO;
					case "guarda_tempestade" -> Elemento.RAIO;
					case "guarda_podridao" -> Elemento.VENENO;
					case "guarda_lua" -> Elemento.ASTRAL;
					default -> Elemento.SOMBRA;
				};
				Consumer<PlayerEntity> e = switch (cor) {
					case GELO -> poe(StatusEffects.SLOWNESS, 3, 1);
					case FOGO -> p -> p.setOnFireForTicks(80);
					case VENENO -> poe(StatusEffects.POISON, 4, 1);
					case SOMBRA -> poe(StatusEffects.DARKNESS, 4, 0);
					default -> NADA;
				};
				if (n == 0) chuva(c, m, l, furia, cor, 13, e);
				else if (n == 1) explosao(c, m, furia ? 8 : 6, cor, 18, e);
				else if (cor == Elemento.FOGO) meteoros(c, m, l, furia);
				else if (cor == Elemento.RAIO || cor == Elemento.ASTRAL) investida(c, m, l, 18);
				else linha(c, m, l, furia, cor, 15, e);
			}
		}
		return furia ? 55 : 75;
	}

	private static double acaso(Monstro c, double r) {
		return (c.getRandom().nextDouble() - 0.5) * 2 * r;
	}

	private static void chuva(Monstro c, ServerWorld m, List<PlayerEntity> l, boolean furia, Elemento cor, float dano, Consumer<PlayerEntity> e) {
		c.animar(true);
		Util.som(m, "entity.evoker.cast_spell", c.getPos(), 0.7, 2);
		for (PlayerEntity p : l)
			for (int i = 0; i < (furia ? 7 : 5); i++) {
				double r = i % 2 == 0 ? 0 : 4;
				Agenda.depois(i * 7 + 1, () -> {
					if (Util.vale(p)) zona(c, m, cor, p.getPos().add(acaso(c, r), 0, acaso(c, r)), 2.3, dano, 24, e);
				});
			}
	}

	private static void explosao(Monstro c, ServerWorld m, double raio, Elemento cor, float dano, Consumer<PlayerEntity> e) {
		c.animar(false);
		Vec3d pos = c.getPos();
		zona(c, m, cor, pos, raio, dano, 28, p -> {
			Util.empurrarDe(p, pos, 1.5, 0.5);
			e.accept(p);
		});
		Agenda.depois(28, () -> Util.som(m, "entity.generic.explode", pos, 0.7, 2));
	}

	private static void investida(Monstro c, ServerWorld m, List<PlayerEntity> l, float dano) {
		PlayerEntity p = l.get(c.getRandom().nextInt(l.size()));
		Util.som(m, "entity.ravager.roar", c.getPos(), 1.3, 2);
		Util.circulo(m, Elemento.LUZ, c.getPos(), 2, 12, 0);
		Agenda.depois(16, () -> {
			if (!Util.vale(c) || !Util.vale(p)) return;
			double dx = p.getX() - c.getX(), dz = p.getZ() - c.getZ(), d = Math.max(0.1, Math.hypot(dx, dz)), f = Math.min(2.6, 0.7 + d * 0.13);
			c.setVelocity(dx / d * f, 0.35, dz / d * f);
			c.velocityModified = true;
			Set<PlayerEntity> feridos = new HashSet<>();
			Agenda.repetir(7, 2, i -> {
				if (!Util.vale(c)) return;
				Util.faisca(m, Elemento.LUZ, c.getPos().add(0, 1.5, 0));
				for (PlayerEntity q : alvos(c, m, 1.4)) if (feridos.add(q)) {
					bater(c, q, dano);
					Util.empurrarDe(q, c.getPos(), 1.8, 0.5);
				}
			});
		});
	}

	/** A onda corre pelo chão: pule para escapar. */
	private static void pisao(Monstro c, ServerWorld m, boolean furia) {
		c.animar(false);
		Vec3d pos = c.getPos();
		Util.circulo(m, Elemento.TERRA, pos, 4, 16, 0);
		Set<PlayerEntity> feridos = new HashSet<>();
		Agenda.depois(24, () -> Util.som(m, "entity.generic.explode", pos, 0.5, 3));
		for (int i = 1; i <= (furia ? 9 : 7); i++) {
			double r = i * 2.2;
			Agenda.depois(24 + i * 3, () -> {
				if (!Util.vale(c)) return;
				Util.circulo(m, Elemento.TERRA, pos, r, (int) (r * 4), 0);
				for (PlayerEntity p : alvos(c, m, 30)) {
					if (!p.isOnGround() || Math.abs(plano(p.getPos(), pos) - r) > 1.6 || !feridos.add(p)) continue;
					bater(c, p, 22);
					Util.empurrarDe(p, pos, 0.8, 0.9);
				}
			});
		}
	}

	private static void meteoros(Monstro c, ServerWorld m, List<PlayerEntity> l, boolean furia) {
		c.animar(true);
		Util.som(m, "entity.warden.roar", c.getPos(), 0.7, 2);
		for (PlayerEntity p : l)
			for (int i = 0; i < (furia ? 5 : 3); i++)
				Agenda.depois(i * 14 + 1, () -> {
					if (!Util.vale(p)) return;
					Vec3d pos = p.getPos();
					zona(c, m, Elemento.FOGO, pos, 3, 20, 28, q -> q.setOnFireForTicks(80));
					for (int k = 0; k < 10; k++) {
						int h = 10 - k;
						Agenda.depois(18 + k, () -> Util.faisca(m, Elemento.FOGO, pos.add(h * 0.4, h * 1.4, 0)));
					}
					Agenda.depois(28, () -> {
						Util.explosao(m, pos);
						Util.som(m, "entity.generic.explode", pos, 0.9, 1.5);
					});
				});
	}

	private static void linha(Monstro c, ServerWorld m, List<PlayerEntity> l, boolean furia, Elemento cor, float dano, Consumer<PlayerEntity> e) {
		c.animar(false);
		Vec3d o = c.getPos();
		for (PlayerEntity p : l) {
			Vec3d v = new Vec3d(p.getX() - o.x, 0, p.getZ() - o.z).normalize();
			double y = p.getY();
			for (int i = 1; i <= (furia ? 9 : 7); i++) {
				Vec3d pos = new Vec3d(o.x + v.x * i * 2.4, y, o.z + v.z * i * 2.4);
				Agenda.depois(i * 3, () -> zona(c, m, cor, pos, 1.8, dano, 20, e));
			}
		}
	}

	private static void buracoNegro(Monstro c, ServerWorld m, boolean furia, float dano) {
		c.animar(true);
		Vec3d pos = c.getPos();
		Util.som(m, "block.portal.travel", pos, 1.4, 0.6);
		Agenda.repetir(9, 5, i -> {
			Util.circulo(m, Elemento.VAZIO, pos, 9 - i, 14, 0);
			for (PlayerEntity p : alvos(c, m, 18)) Util.empurrarDe(p, pos, -0.55, 0.05);
		});
		zona(c, m, Elemento.VAZIO, pos, furia ? 7 : 6, dano, 58, NADA);
		Agenda.depois(58, () -> Util.som(m, "entity.warden.sonic_boom", pos, 0.8, 2));
	}

	private static void passo(Monstro c, ServerWorld m, List<PlayerEntity> l, Elemento cor, float dano) {
		if (!Util.vale(c)) return;
		PlayerEntity p = l.get(c.getRandom().nextInt(l.size()));
		Util.onda(m, cor, c.getPos(), 3);
		Util.som(m, "entity.enderman.teleport", c.getPos(), 0.6, 2);
		Agenda.depois(12, () -> {
			if (!Util.vale(c) || !Util.vale(p)) return;
			Vec3d v = Util.plana(p);
			if (!c.teleport(p.getX() - v.x * 3, p.getY(), p.getZ() - v.z * 3, false)) return;
			Vec3d pos = c.getPos();
			Util.som(m, "entity.enderman.teleport", pos, 0.8, 2);
			c.animar(false);
			zona(c, m, cor, pos, 4.2, dano, 24, q -> Util.empurrarDe(q, pos, 1.4, 0.5));
		});
	}

	private static void espiral(Monstro c, ServerWorld m, boolean furia) {
		c.animar(true);
		Vec3d o = c.getPos();
		Util.som(m, "block.beacon.activate", o, 0.8, 2);
		for (int i = 0; i < (furia ? 26 : 18); i++) {
			double a = i * 0.75, r = 2.5 + i * 0.6;
			Agenda.depois(i * 3 + 1, () -> zona(c, m, Elemento.ASTRAL, o.add(Math.cos(a) * r, 0, Math.sin(a) * r), 2.1, 18, 22, NADA));
		}
	}

	/** Linhas saem dele em todas as direções: fique entre elas. */
	private static void cruz(Monstro c, ServerWorld m, boolean furia) {
		c.animar(true);
		Vec3d o = c.getPos();
		double giro = c.getRandom().nextDouble() * Math.PI;
		int linhas = furia ? 8 : 6;
		for (int l = 0; l < linhas; l++) {
			double a = giro + (double) l / linhas * Math.PI * 2;
			for (int i = 1; i <= 8; i++) zona(c, m, Elemento.SUPREMO, o.add(Math.cos(a) * i * 2.6, 0, Math.sin(a) * i * 2.6), 1.5, 26, 30 + i, NADA);
		}
	}

	/** Tudo explode, menos perto dele. */
	private static void eclipse(Monstro c, ServerWorld m, List<PlayerEntity> l) {
		c.animar(true);
		Vec3d o = c.getPos();
		Util.som(m, "block.beacon.activate", o, 0.5, 3);
		for (PlayerEntity p : l) Barra.avisar(p, Text.translatable("swordmasters.aviso.eclipse"));
		Agenda.repetir(8, 8, i -> {
			Util.circulo(m, Elemento.LUZ, o, 5, 18, 0);
			Util.circulo(m, Elemento.SUPREMO, o, 20 - i * 1.6, 26, 0);
		});
		Agenda.depois(66, () -> {
			if (!Util.vale(c)) return;
			Util.onda(m, Elemento.SUPREMO, o, 24);
			Util.som(m, "entity.warden.sonic_boom", o, 0.6, 3);
			for (PlayerEntity p : alvos(c, m, 60)) {
				double d = plano(p.getPos(), o);
				if (d > 5 && d < 24) bater(c, p, 34);
			}
		});
	}
}
