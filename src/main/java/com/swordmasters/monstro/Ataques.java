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
		// os golpes grandes desenham o círculo no chão
		if (raio >= 2.8) com.swordmasters.rede.Simbolos.mostrar(m, pos, cor, "", raio);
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

	static int pausa(String id, boolean furia) {
		int t = switch (id) {
			case "conde" -> 65;
			case "mestre" -> 70;
			case "colosso" -> 90;
			case "soberano", "arauto" -> 80;
			case "soberano_2", "guarda_tempestade", "guarda_lua", "devorador" -> 60;
			case "senhor_brasas", "hidra" -> 70;
			case "tita_areia" -> 85;
			default -> 75;
		};
		return Math.round(t * (furia ? 0.65f : 1)) + 30;
	}

	/** Escolhe e solta um ataque, nunca o mesmo duas vezes seguidas. Devolve qual foi. */
	static int atacar(Monstro c, ServerWorld m, boolean furia, int ultimo) {
		List<PlayerEntity> l = alvos(c, m, 48);
		if (l.isEmpty()) return ultimo;
		int total = c.especie.id().equals("soberano_2") ? 6 : 3, qual = c.getRandom().nextInt(total);
		if (qual == ultimo) qual = (qual + 1) % total;
		soltar(c, m, l, furia, qual);
		return qual;
	}

	static void soltar(Monstro c, ServerWorld m, List<PlayerEntity> l, boolean furia, int qual) {
		int n = qual % 3;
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
				if (qual > 2) {
					if (n == 0) cruz(c, m, furia);
					else if (n == 1) eclipse(c, m, l);
					else for (int i = 0; i < 3; i++) Agenda.depois(i * 30 + 1, () -> passo(c, m, l, Elemento.SUPREMO, 24));
				} else if (n == 0) buracoNegro(c, m, furia, 26);
				else if (n == 1) passo(c, m, l, Elemento.ASTRAL, 22);
				else espiral(c, m, furia);
			}
			case "hidra" -> {
				// ácido do céu, jatos das três cabeças ou uma onda que joga longe
				if (n == 0) chuva(c, m, l, furia, Elemento.VENENO, 18, poe(StatusEffects.POISON, 5, 1));
				else if (n == 1) for (int i = 0; i < 3; i++) Agenda.depois(i * 14 + 1, () -> linha(c, m, l, furia, Elemento.VENENO, 18, poe(StatusEffects.POISON, 3, 1)));
				else explosao(c, m, furia ? 9 : 7, Elemento.AGUA, 22, poe(StatusEffects.SLOWNESS, 3, 1));
			}
			case "tita_areia" -> {
				if (n == 0) pisao(c, m, furia);
				else if (n == 1) chuva(c, m, l, furia, Elemento.TERRA, 20, poe(StatusEffects.BLINDNESS, 3, 0));
				else {
					explosao(c, m, furia ? 9 : 7, Elemento.TERRA, 26, poe(StatusEffects.SLOWNESS, 3, 3));
					if (furia) Agenda.depois(34, () -> linha(c, m, l, true, Elemento.LUZ, 20, NADA));
				}
			}
			case "senhor_brasas" -> {
				if (n == 0) meteoros(c, m, l, furia);
				else if (n == 1) for (int i = 0; i < (furia ? 3 : 2); i++) Agenda.depois(i * 18 + 1, () -> linha(c, m, l, furia, Elemento.FOGO, 22, p -> p.setOnFireForTicks(100)));
				else for (int i = 0; i < (furia ? 3 : 2); i++) Agenda.depois(i * 32 + 1, () -> {
					if (Util.vale(c)) investida(c, m, l, 26);
				});
			}
			case "devorador" -> {
				if (n == 0) buracoNegro(c, m, furia, 30);
				else if (n == 1) espiral(c, m, furia);
				else {
					chuva(c, m, l, furia, Elemento.ASTRAL, 22, poe(StatusEffects.LEVITATION, 1, 1));
					if (furia) Agenda.depois(50, () -> passo(c, m, l, Elemento.VAZIO, 26));
				}
			}
			case "arauto" -> {
				if (n == 0) cruzDeLuz(c, m, l, furia);
				else if (n == 1) explosao(c, m, furia ? 7 : 5, Elemento.LUZ, 14, NADA);
				else investida(c, m, l, 14);
			}
			case "carcereiro" -> {
				if (n == 0) correntes(c, m, furia);
				else if (n == 1) cela(c, m, l, furia);
				else aneis(c, m, furia);
			}
			case "conde" -> {
				if (n == 0) enxame(c, m, l, furia);
				else if (n == 1) for (int i = 0; i < (furia ? 2 : 1); i++) Agenda.depois(i * 40 + 1, () -> passo(c, m, l, Elemento.SANGUE, 20, p -> c.heal(25)));
				else gotas(c, m, furia);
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
		passo(c, m, l, cor, dano, NADA);
	}

	private static void passo(Monstro c, ServerWorld m, List<PlayerEntity> l, Elemento cor, float dano, Consumer<PlayerEntity> e) {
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
			zona(c, m, cor, pos, 4.2, dano, 24, q -> {
				Util.empurrarDe(q, pos, 1.4, 0.5);
				e.accept(q);
			});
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

	// ---------- Arauto, Carcereiro e Conde ----------
	/** Braços de luz saem de cada jogador: fique entre eles. */
	private static void cruzDeLuz(Monstro c, ServerWorld m, List<PlayerEntity> l, boolean furia) {
		c.animar(true);
		Util.som(m, "block.beacon.activate", c.getPos(), 1.8, 2);
		for (PlayerEntity p : l) {
			Vec3d o = p.getPos();
			zona(c, m, Elemento.LUZ, o, 2, 10, 24, NADA);
			for (int b = 0; b < (furia ? 8 : 4); b++) {
				double a = b * Math.PI / (furia ? 4 : 2);
				for (int r = 4; r <= 8; r += 4) {
					Vec3d q = o.add(Math.cos(a) * r, 0, Math.sin(a) * r);
					Agenda.depois(r * 2, () -> zona(c, m, Elemento.LUZ, q, 1.7, 10, 24, NADA));
				}
			}
		}
	}

	/** Puxa todos para perto e explode: corra para longe. */
	private static void correntes(Monstro c, ServerWorld m, boolean furia) {
		c.animar(true);
		Vec3d pos = c.getPos();
		Util.som(m, "block.chain.place", pos, 0.6, 3);
		Agenda.repetir(6, 5, i -> {
			for (PlayerEntity p : alvos(c, m, 26)) {
				for (int k = 1; k < 7; k++) Util.faisca(m, Elemento.VAZIO, pos.lerp(p.getPos(), k / 7.0).add(0, 1, 0));
				if (plano(p.getPos(), pos) > 3) Util.empurrarDe(p, pos, -0.7, 0.08);
			}
		});
		zona(c, m, Elemento.VAZIO, pos, furia ? 7 : 5.5, 20, 62, p -> Util.empurrarDe(p, pos, 1.4, 0.4));
		Agenda.depois(62, () -> Util.som(m, "entity.generic.explode", pos, 0.8, 2));
	}

	/** Grades se fecham em volta de cada um: saia do círculo antes. */
	private static void cela(Monstro c, ServerWorld m, List<PlayerEntity> l, boolean furia) {
		c.animar(false);
		for (PlayerEntity p : l)
			for (int i = 0; i < (furia ? 3 : 2); i++) Agenda.depois(i * 26 + 1, () -> {
				if (!Util.vale(p) || !Util.vale(c)) return;
				Vec3d pos = p.getPos();
				Util.som(m, "block.vault.close_shutter", pos, 0.7, 2);
				zona(c, m, Elemento.AGUA, pos, 2.8, 15, 26, poe(StatusEffects.SLOWNESS, 3, 3));
				Agenda.depois(20, () -> {
					for (int g = 0; g < 8; g++) for (int y = 0; y < 4; y++) Util.faisca(m, Elemento.AGUA, pos.add(Math.cos(g * 0.785) * 2.6, y * 0.7, Math.sin(g * 0.785) * 2.6));
				});
			});
	}

	/** Anéis que saem dele: fique entre eles. */
	private static void aneis(Monstro c, ServerWorld m, boolean furia) {
		c.animar(false);
		Vec3d pos = c.getPos();
		Util.som(m, "entity.ravager.roar", pos, 0.8, 2);
		for (int k = 0; k < (furia ? 3 : 2); k++) {
			double r = 3 + k * 5;
			int t = 26 + k * (furia ? 14 : 18), n = (int) Math.round(r * 2.2);
			for (int g = 0; g < n; g++) {
				double a = (double) g / n * Math.PI * 2;
				zona(c, m, Elemento.CAOS, pos.add(Math.cos(a) * r, 0, Math.sin(a) * r), 1.3, 15, t, NADA);
			}
		}
	}

	/** Morcegos perseguem você: não pare de correr. */
	private static void enxame(Monstro c, ServerWorld m, List<PlayerEntity> l, boolean furia) {
		c.animar(true);
		Util.som(m, "entity.bat.takeoff", c.getPos(), 0.7, 3);
		for (PlayerEntity p : l)
			for (int i = 0; i < (furia ? 9 : 6); i++) Agenda.depois(i * 10 + 1, () -> {
				if (!Util.vale(p) || !Util.vale(c)) return;
				zona(c, m, Elemento.SANGUE, p.getPos(), 2, 13, 18, q -> c.heal(25));
				Util.som(m, "entity.bat.ambient", p.getPos(), 0.8, 1);
			});
	}

	private static void gotas(Monstro c, ServerWorld m, boolean furia) {
		c.animar(true);
		Vec3d o = c.getPos();
		Util.som(m, "entity.evoker.prepare_summon", o, 0.6, 3);
		for (int i = 0; i < (furia ? 24 : 16); i++) Agenda.depois(i * 3 + 1, () -> {
			double a = c.getRandom().nextDouble() * Math.PI * 2, r = Math.sqrt(c.getRandom().nextDouble()) * 13;
			zona(c, m, Elemento.SANGUE, o.add(Math.cos(a) * r, 0, Math.sin(a) * r), 2, 15, 22, NADA);
		});
	}

	// ---------- Pesadelo ----------
	/** Basta um jogador do Pesadelo na luta. */
	static boolean querPesadelo(Monstro c, ServerWorld m, PlayerEntity alvo) {
		if (com.swordmasters.nivel.Niveis.de(alvo).dif == 2) return true;
		for (PlayerEntity p : alvos(c, m, 40)) if (com.swordmasters.nivel.Niveis.de(p).dif == 2) return true;
		return false;
	}

	static void anunciarPesadelo(Monstro c, ServerWorld m) {
		Vec3d o = c.getPos();
		Util.onda(m, Elemento.CAOS, o, 10);
		Util.som(m, "entity.warden.emerge", o, 1.2, 2);
		com.swordmasters.rede.Simbolos.mostrar(m, o, Elemento.CAOS, "", 6);
		com.swordmasters.Titulo.perto(m, o, 64, Text.translatable("swordmasters.chefe.pesadelo", nome(c)).formatted(net.minecraft.util.Formatting.LIGHT_PURPLE), Text.translatable("swordmasters.chefe.pesadelo.sub").formatted(net.minecraft.util.Formatting.GRAY), 2.5);
	}

	static void ultimaForca(Monstro c, ServerWorld m) {
		c.animar(true);
		Util.som(m, "+chefe_furia", c.getPos(), 1.2, 3);
		com.swordmasters.Titulo.perto(m, c.getPos(), 64, Text.literal(" "), Text.translatable("swordmasters.chefe.ultima", nome(c)).formatted(net.minecraft.util.Formatting.LIGHT_PURPLE), 2);
		pesadelo(c, m, 1);
		Agenda.depois(70, () -> {
			if (Util.vale(c)) pesadelo(c, m, 0);
		});
	}

	static void pesadelo(Monstro c, ServerWorld m, int qual) {
		switch (qual) {
			case 0 -> feixes(c, m);
			case 1 -> xadrez(c, m);
			default -> refugio(c, m);
		}
	}

	/** Quatro feixes giram em volta dele: corra junto ou pule por cima. */
	private static void feixes(Monstro c, ServerWorld m) {
		c.animar(true);
		Vec3d o = c.getPos();
		double comeca = c.getRandom().nextDouble() * Math.PI, lado = c.getRandom().nextBoolean() ? 1 : -1;
		Util.som(m, "block.beacon.activate", o, 0.5, 3);
		java.util.Map<PlayerEntity, Integer> feridos = new java.util.HashMap<>();
		Agenda.repetir(36, 3, i -> {
			if (!Util.vale(c)) return;
			boolean aviso = i < 8;
			double g = comeca + lado * Math.max(0, i - 8) * 0.075;
			for (int b = 0; b < 4; b++) {
				double a = g + b * Math.PI / 2;
				for (double r = 2; r < 15; r += aviso ? 2.6 : 1.5) Util.faisca(m, aviso ? Elemento.LUZ : Elemento.CAOS, o.add(Math.cos(a) * r, 0.5, Math.sin(a) * r));
			}
			if (aviso) return;
			if (i % 4 == 0) Util.som(m, "entity.guardian.attack", o, 1.4, 1.2);
			for (PlayerEntity p : alvos(c, m, 18)) {
				double x = p.getX() - o.x, z = p.getZ() - o.z, d = Math.hypot(x, z);
				if (d < 1.5 || d > 15 || p.getY() - o.y > 1 || p.getY() - o.y < -3 || i - feridos.getOrDefault(p, -99) < 7) continue;
				for (int b = 0; b < 4; b++) {
					double a = g + b * Math.PI / 2;
					if (x * Math.cos(a) + z * Math.sin(a) < 0 || Math.abs(x * Math.sin(a) - z * Math.cos(a)) > 1) continue;
					feridos.put(p, i);
					bater(c, p, 18);
					break;
				}
			}
		});
	}

	/** O chão explode em xadrez, primeiro umas casas e depois as outras: troque de casa. */
	private static void xadrez(Monstro c, ServerWorld m) {
		c.animar(false);
		Vec3d o = c.getPos();
		Util.som(m, "entity.warden.roar", o, 1.2, 2);
		for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) {
			Vec3d q = o.add(x * 5, 0, z * 5);
			boolean par = (x + z) % 2 == 0;
			Agenda.depois(par ? 1 : 34, () -> zona(c, m, par ? Elemento.CAOS : Elemento.SOMBRA, q, 2.7, 20, 32, NADA));
		}
		for (int t : new int[]{33, 66}) Agenda.depois(t, () -> Util.som(m, "entity.generic.explode", o, 1.1, 2));
	}

	/** Só um círculo de luz é seguro: chegue lá antes da explosão. */
	private static void refugio(Monstro c, ServerWorld m) {
		c.animar(true);
		Vec3d o = c.getPos();
		double a = c.getRandom().nextDouble() * Math.PI * 2;
		Vec3d q = o.add(Math.cos(a) * 7, 0, Math.sin(a) * 7);
		Util.som(m, "block.bell.resonate", o, 0.6, 3);
		for (PlayerEntity p : alvos(c, m, 24)) Barra.avisar(p, Text.translatable("swordmasters.aviso.refugio"));
		com.swordmasters.rede.Simbolos.mostrar(m, q, Elemento.LUZ, "", 3.6f);
		Agenda.repetir(9, 8, i -> {
			Util.circulo(m, Elemento.LUZ, q, 3.6, 16, i * 0.2);
			for (double y = 0; y < 6; y += 1.5) Util.faisca(m, Elemento.LUZ, q.add(0, y, 0));
			Util.circulo(m, Elemento.CAOS, o, 22 - i * 1.8, 26, 0);
		});
		Agenda.depois(74, () -> {
			if (!Util.vale(c)) return;
			Util.onda(m, Elemento.CAOS, o, 22);
			Util.som(m, "entity.warden.sonic_boom", o, 0.5, 3);
			for (PlayerEntity p : alvos(c, m, 40)) if (plano(p.getPos(), o) < 24 && plano(p.getPos(), q) > 3.9) bater(c, p, 34);
		});
	}

	// ---------- Fúria e fim ----------
	private static Text nome(Monstro c) {
		return c.getType().getName();
	}

	/** Na metade da vida: fica mais rápido e chama ajuda. */
	static void enfurecer(Monstro c, ServerWorld m) {
		c.animar(true);
		Util.onda(m, Elemento.SANGUE, c.getPos(), 12);
		m.spawnParticles(com.swordmasters.Po.de("runa", 0xFF4040, 1.5f), c.getX(), c.getBodyY(0.5), c.getZ(), 30, c.getWidth(), c.getHeight() * 0.4, c.getWidth(), 0.08);
		m.spawnParticles(com.swordmasters.Po.de("brasa", 0xFF5030, 1.6f), c.getX(), c.getBodyY(0.4), c.getZ(), 50, c.getWidth() * 0.7, c.getHeight() * 0.4, c.getWidth() * 0.7, 0.2);
		com.swordmasters.rede.Simbolos.mostrar(m, c.getPos(), Elemento.SANGUE, "", 7);
		Util.som(m, "+chefe_furia", c.getPos(), 1, 3);
		c.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 20 * 600, 0, false, false));
		com.swordmasters.Titulo.perto(m, c.getPos(), 48, Text.literal(" "), Text.translatable("swordmasters.chefe.furia", nome(c)).formatted(net.minecraft.util.Formatting.RED), 2);
		String quem = switch (c.especie.id()) {
			case "conde" -> "corvo 4";
			case "carcereiro" -> "cavaleiro_veneno 2";
			case "mestre" -> "cavaleiro_fogo 2";
			case "colosso" -> "golem 2";
			case "soberano" -> "espectro 3";
			case "soberano_2" -> "espectro 4";
			case "hidra" -> "basilisco 2";
			case "tita_areia" -> "farao 3";
			case "senhor_brasas" -> "salamandra 3";
			case "devorador" -> "arraia 3";
			default -> null;
		};
		if (quem == null) return;
		String[] q = quem.split(" ");
		int n = Integer.parseInt(q[1]);
		for (int i = 0; i < n; i++) {
			Monstro a = Monstros.TIPOS.get(q[0]).create(m);
			if (a == null) continue;
			double g = (double) i / n * Math.PI * 2;
			a.refreshPositionAndAngles(c.getX() + Math.cos(g) * 4, c.getY() + 0.5, c.getZ() + Math.sin(g) * 4, 0, 0);
			a.setTarget(c.getTarget());
			m.spawnEntity(a);
			Util.faisca(m, Elemento.CAOS, a.getPos().add(0, 1, 0));
		}
	}

	static void fim(Monstro c, ServerWorld m, net.minecraft.entity.damage.DamageSource f) {
		Vec3d pos = c.getPos();
		if (c.especie.id().equals("soberano")) {
			despertar(m, c.casa());
			return;
		}
		PlayerEntity p = f.getAttacker() instanceof PlayerEntity a ? a : m.getClosestPlayer(c, 80);
		com.swordmasters.Titulo.perto(m, pos, 80, Text.translatable("swordmasters.chefe.vitoria").formatted(net.minecraft.util.Formatting.GOLD), Text.translatable("swordmasters.chefe.derrotado", nome(c)), 3);
		Util.som(m, "+vitoria", pos, 1, 3);
		Util.onda(m, Elemento.LUZ, pos, 14);
		if (p == null || !c.especie.id().equals("mestre") || c.getRandom().nextFloat() >= 0.1f) return;
		c.dropStack(new net.minecraft.item.ItemStack(com.swordmasters.lendario.Trindade.ITENS.get(0)));
		m.getServer().getPlayerManager().broadcast(Text.translatable("swordmasters.chefe.trindade", p.getName()).formatted(net.minecraft.util.Formatting.GOLD), false);
		Util.som(m, "block.beacon.activate", pos, 1.4, 3);
	}

	/** O Soberano cai, o vazio se abre e ele volta na forma verdadeira. */
	private static void despertar(ServerWorld m, Vec3d pos) {
		com.swordmasters.Titulo.perto(m, pos, 80, Text.translatable("swordmasters.chefe.ainda").formatted(net.minecraft.util.Formatting.DARK_PURPLE), Text.translatable("swordmasters.chefe.abrindo").formatted(net.minecraft.util.Formatting.GRAY), 2.5);
		Util.som(m, "entity.wither.break_block", pos, 0.6, 3);
		for (int i = 0; i < 18; i++) {
			int k = i;
			Agenda.depois(1 + i * 5, () -> {
				Util.circulo(m, Elemento.SUPREMO, pos, 9 - k * 0.45, 20, 0);
				Util.circulo(m, Elemento.VAZIO, pos, k * 0.4, 10, 0);
				if (k % 6 == 0) com.swordmasters.rede.Simbolos.mostrar(m, pos, Elemento.SUPREMO, "", 4 + k * 0.4);
			});
		}
		Agenda.depois(95, () -> {
			Monstro n = Monstros.chamar(m, "soberano_2", net.minecraft.util.math.BlockPos.ofFloored(pos), 0);
			if (n == null) return;
			Util.explosao(m, pos.add(0, 2, 0));
			Util.som(m, "entity.ender_dragon.growl", pos, 0.6, 3);
			n.animar(true);
			com.swordmasters.Titulo.perto(m, pos, 80, Text.translatable("swordmasters.chefe.verdadeira").formatted(net.minecraft.util.Formatting.DARK_PURPLE, net.minecraft.util.Formatting.BOLD), Text.translatable("swordmasters.chefe.despertou", nome(n)).formatted(net.minecraft.util.Formatting.GRAY), 2.5);
		});
	}

	static void golpeComum(String id, LivingEntity e) {
		switch (id) {
			case "escorpiao" -> Util.efeito(e, StatusEffects.POISON, 5, 1);
			case "viuva" -> Util.efeito(e, StatusEffects.SLOWNESS, 4, 1);
			case "caranguejo" -> Util.efeito(e, StatusEffects.SLOWNESS, 2, 0);
			case "lobo_gelo", "cavaleiro_gelo" -> Util.efeito(e, StatusEffects.SLOWNESS, 3, 1);
			case "cao_infernal", "fenix", "cavaleiro_fogo" -> Util.queimar(e, 4);
			case "corvo" -> Util.efeito(e, StatusEffects.BLINDNESS, 2, 0);
			case "planta" -> Util.efeito(e, StatusEffects.POISON, 3, 0);
			case "cavaleiro_veneno" -> Util.efeito(e, StatusEffects.POISON, 4, 0);
			case "farao" -> Util.efeito(e, StatusEffects.WEAKNESS, 5, 0);
			case "necromante" -> Util.efeito(e, StatusEffects.WITHER, 4, 1);
			case "basilisco" -> Util.efeito(e, StatusEffects.POISON, 6, 1);
			case "vigia" -> Util.efeito(e, StatusEffects.LEVITATION, 1.5, 1);
			case "gargula" -> Util.efeito(e, StatusEffects.SLOWNESS, 2, 1);
			case "espectro" -> Util.efeito(e, StatusEffects.DARKNESS, 3, 0);
			case "yeti" -> {
				Util.efeito(e, StatusEffects.SLOWNESS, 3, 1);
				if (e.canFreeze()) e.setFrozenTicks(e.getMinFreezeDamageTicks() + 60);
			}
			case "espantalho" -> Util.efeito(e, StatusEffects.WEAKNESS, 5, 0);
			case "cogumelao" -> {
				Util.efeito(e, StatusEffects.POISON, 4, 0);
				Util.efeito(e, StatusEffects.NAUSEA, 5, 0);
			}
			case "mariposa" -> Util.efeito(e, StatusEffects.BLINDNESS, 2, 0);
			case "salamandra", "carrasco", "brasalume", "senhor_brasas" -> Util.queimar(e, 5);
			case "sentinela", "arraia" -> Util.efeito(e, StatusEffects.LEVITATION, 1.2, 1);
			case "cavaleiro_estelar" -> Util.efeito(e, StatusEffects.WEAKNESS, 4, 1);
			case "hidra" -> Util.efeito(e, StatusEffects.POISON, 6, 1);
			case "tita_areia" -> Util.efeito(e, StatusEffects.SLOWNESS, 3, 2);
			case "devorador" -> Util.efeito(e, StatusEffects.WITHER, 4, 1);
			default -> { }
		}
	}
}
