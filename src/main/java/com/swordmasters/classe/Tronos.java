package com.swordmasters.classe;

import com.swordmasters.Agenda;
import com.swordmasters.Combate;
import com.swordmasters.Elemento;
import com.swordmasters.Mana;
import com.swordmasters.Poderes;
import com.swordmasters.rede.Golpes;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static com.swordmasters.Elemento.*;
import static com.swordmasters.Util.*;
import static com.swordmasters.classe.Alvos.*;
import static com.swordmasters.classe.Estados.*;

/** As 16 habilidades dos monarcas da Aurora, das Marés, das Montanhas e do Abismo. */
final class Tronos {
	static final Set<String> DELES = Set.of("aurora", "mares", "montanhas", "abismo");

	private Tronos() {}

	private interface Fazer {
		void em(int i, Vec3d onde);
	}

	/** Uma fila de pontos à frente, um depois do outro, sem atravessar parede. */
	private static void fila(PlayerEntity p, ServerWorld m, int quantos, double passo, int ritmo, Fazer faz) {
		Vec3d o = p.getPos(), f = plana(p);
		double fim = livre(p, o.add(0, 1, 0), f, quantos * passo);
		Agenda.repetir(quantos, ritmo, i -> {
			double r = (i + 1) * passo;
			if (aqui(p, m) && r <= fim + passo) faz.em(i, o.add(f.multiply(r)));
		});
	}

	private static void ferirUmaVez(PlayerEntity p, ServerWorld m, Set<LivingEntity> ja, Vec3d q, double raio, double d, java.util.function.Consumer<LivingEntity> extra) {
		for (LivingEntity e : perto(m, q, raio)) if (ja.add(e)) {
			e.timeUntilRegen = 0;
			ferir(p, e, d);
			extra.accept(e);
		}
	}

	static boolean usar(String qual, PlayerEntity p, ServerWorld m, double d) {
		Vec3d pos = p.getPos(), f = plana(p);
		switch (qual) {
			// ---------- Aurora ----------
			case "aurora0" -> {
				Vec3d o = p.getEyePos().add(0, -0.3, 0), v = p.getRotationVector();
				double fim = livre(p, o, v, 26);
				risco(m, LUZ, o.add(v), o.add(v.multiply(fim)), 0.5);
				Golpes.livre(m, "sopro", LUZ, o, v.multiply(fim), 1.2, 0, 10);
				som(m, "item.trident.throw", pos, 0.7, 2);
				som(m, "block.amethyst_block.chime", pos, 0.8, 2);
				for (LivingEntity e : perto(p, 28)) {
					Vec3d q = peito(e).subtract(o);
					double r = q.dotProduct(v);
					if (r < 0 || r > fim + 1 || q.subtract(v.multiply(r)).length() > 1.7) continue;
					ferir(p, e, d * 2.4);
					queimar(e, 4);
				}
			}
			case "aurora1" -> {
				Combate.proteger(p, 8);
				empurrar(p, 0, 0, 1.1);
				efeito(p, StatusEffects.SLOW_FALLING, 6, 0);
				som(m, "entity.breeze.jump", pos, 0.8, 2);
				Agenda.repetir(10, 10, i -> {
					if (!aqui(p, m)) return;
					Vec3d q = p.getPos();
					roda(m, LUZ, q, 1.2, 8, i * 0.4, 0);
					for (LivingEntity e : primeiros(preferir(perto(m, new Vec3d(q.x, pos.y, q.z), 9)), 5)) {
						risco(m, LUZ, q, peito(e), 0.8);
						ferir(p, e, d * 0.55);
					}
				});
			}
			case "aurora2" -> {
				Golpes.livre(m, "cupula", LUZ, pos, Vec3d.ZERO, 7, 0, 160);
				som(m, "block.beacon.activate", pos, 1.2, 2);
				Agenda.repetir(16, 10, i -> {
					if (!aqui(p, m)) return;
					onda(m, LUZ, pos, i % 2 == 0 ? 7 : 4);
					for (LivingEntity e : perto(m, pos, 7)) {
						ferir(p, e, d * 0.45);
						queimar(e, 2);
					}
					for (PlayerEntity q : m.getEntitiesByClass(PlayerEntity.class, p.getBoundingBox().expand(16), x -> x.getPos().distanceTo(pos) < 7 && aliados(p, 16).contains(x))) q.heal(q.getMaxHealth() * 0.02f);
				});
			}
			case "aurora3" -> {
				som(m, "block.bell.resonate", pos, 0.8, 3);
				for (int k = 0; k < 3; k++) {
					int n = k;
					Agenda.depois(k * 22 + 10, () -> {
						if (!aqui(p, m)) return;
						Vec3d q = p.getPos();
						double r = 7 + n * 5;
						for (int j = 0; j <= n; j++) onda(m, LUZ, q, r - j * 3);
						for (int j = 0; j < 6 + n * 3; j++) Golpes.zona(m, "pilar", LUZ, q.add(Math.cos(j * 6.283 / (6 + n * 3)) * r * 0.7, 0, Math.sin(j * 6.283 / (6 + n * 3)) * r * 0.7), 1.6, 0, q);
						som(m, "entity.generic.explode", q, 1.3 - n * 0.2, 2.5);
						for (LivingEntity e : perto(m, q, r)) {
							e.timeUntilRegen = 0;
							ferir(p, e, d * (1.8 + n * 1.1) * (mortoVivo(e) ? 1.3 : 1));
							queimar(e, 6);
						}
						for (PlayerEntity a : aliados(p, r)) a.heal(a.getMaxHealth() * 0.15f);
					});
				}
			}
			// ---------- Marés ----------
			case "mares0" -> {
				som(m, "item.trident.riptide_2", pos, 1.1, 2);
				Set<LivingEntity> ja = new HashSet<>();
				for (int k = -1; k <= 1; k++) {
					double g = k * 0.42;
					Vec3d v = new Vec3d(f.x * Math.cos(g) - f.z * Math.sin(g), 0, f.x * Math.sin(g) + f.z * Math.cos(g));
					double fim = livre(p, pos.add(0, 1, 0), v, 13);
					Golpes.livre(m, "sopro", AGUA, pos.add(0, 1.1, 0), v.multiply(fim), 1.4, 0, 12);
					Agenda.repetir(7, 1, i -> {
						double r = (i + 1) * 1.85;
						if (!aqui(p, m) || r > fim + 1) return;
						Vec3d q = pos.add(v.multiply(r));
						faisca(m, AGUA, q.add(0, 1, 0));
						ferirUmaVez(p, m, ja, q, 1.6, d * 1.8, e -> empurrarDe(e, pos, 0.9, 0.25));
					});
				}
			}
			case "mares1" -> {
				Vec3d c = ponto(p, 24);
				Golpes.livre(m, "giro", AGUA, c, Vec3d.ZERO, 5, 0, 100);
				som(m, "entity.elder_guardian.ambient", c, 0.7, 2);
				Agenda.repetir(10, 10, i -> {
					for (int k = 0; k < 3; k++) roda(m, AGUA, c, 5 - k * 1.5, 9, i * 0.7 + k, 0.2 + k * 0.5);
					if (vale(p)) for (LivingEntity e : perto(m, c, 6)) {
						empurrarDe(e, c, -0.55, 0.05);
						ferir(p, e, d * 0.5);
						efeito(e, StatusEffects.SLOWNESS, 1.5, 2);
					}
				});
			}
			case "mares2" -> {
				som(m, "entity.glow_squid.squirt", pos, 0.6, 2);
				Agenda.repetir(16, 10, i -> {
					if (!aqui(p, m)) return;
					Vec3d q = p.getPos();
					List<LivingEntity> l = preferir(perto(p, 9));
					for (int k = 0; k < Math.min(2, Math.max(1, l.size())); k++) {
						double g = i * 0.8 + k * Math.PI;
						Vec3d b = l.isEmpty() ? q.add(Math.cos(g) * 4, 0, Math.sin(g) * 4) : l.get((i + k) % l.size()).getPos();
						Golpes.zona(m, "garra", AGUA, b, 1.5, 3, q);
						if (l.isEmpty()) continue;
						LivingEntity e = l.get((i + k) % l.size());
						Agenda.depois(3, () -> {
							if (!vale(e) || !aqui(p, m)) return;
							e.timeUntilRegen = 0;
							ferir(p, e, d * 0.7);
							empurrarDe(e, q, -0.25, 0.3);
						});
					}
				});
			}
			case "mares3" -> {
				som(m, "entity.lightning_bolt.thunder", pos, 0.6, 2);
				som(m, "item.trident.riptide_3", pos, 0.6, 3);
				Set<LivingEntity> ja = new HashSet<>();
				Vec3d lado = new Vec3d(-f.z, 0, f.x);
				Agenda.repetir(20, 2, i -> {
					if (!aqui(p, m)) return;
					Vec3d q = pos.add(f.multiply((i + 1) * 1.5));
					for (int s = -3; s <= 3; s++) for (int h = 0; h < 3; h++) faisca(m, AGUA, q.add(lado.multiply(s * 1.7)).add(0, 0.3 + h * 1.3 - Math.abs(s) * 0.2, 0));
					if (i % 3 == 0) for (int s = -1; s <= 1; s++) Golpes.zona(m, "terremoto", AGUA, q.add(lado.multiply(s * 3.6)), 2.2, 0, pos);
					for (LivingEntity e : perto(m, q, 7)) {
						Vec3d r = e.getPos().subtract(q);
						if (Math.abs(r.dotProduct(f)) > 1.6 || Math.abs(r.dotProduct(lado)) > 6) continue;
						empurrar(e, f.x * 0.9, f.z * 0.9, 0.18);
						if (ja.add(e)) ferir(p, e, d * 7);
					}
				});
			}
			// ---------- Montanhas ----------
			case "montanhas0" -> {
				LivingEntity e = alvo(p, 18, 0.85);
				if (e == null) return semAlvo(p);
				Golpes.zona(m, "espinhos", TERRA, e.getPos(), 1.8, 4, pos);
				som(m, "block.stone.break", e.getPos(), 0.5, 3);
				Agenda.depois(5, () -> {
					if (!vale(e) || !aqui(p, m)) return;
					som(m, "item.mace.smash_ground_heavy", e.getPos(), 0.9, 2);
					for (LivingEntity x : perto(m, e.getPos(), 2.2)) {
						ferir(p, x, d * 2.4);
						empurrarDe(x, pos, 1.3, 0.75);
					}
				});
			}
			case "montanhas1" -> {
				ligar(p, "escudo", 8);
				som(m, "block.anvil.land", pos, 0.6, 1.5);
				Agenda.repetir(16, 10, i -> {
					if (!aqui(p, m)) return;
					for (int k = 0; k < 3; k++) roda(m, TERRA, p.getPos(), 2.6, 6, i * 0.5, 0.3 + k * 0.8);
					for (LivingEntity e : perto(p, 3.2)) {
						ferir(p, e, d * 0.45);
						empurrarDe(e, p.getPos(), 0.6, 0.15);
					}
				});
			}
			case "montanhas2" -> {
				som(m, "entity.warden.dig", pos, 0.7, 3);
				Set<LivingEntity> ja = new HashSet<>();
				fila(p, m, 12, 1.7, 1, (i, q) -> {
					Golpes.zona(m, i % 2 == 0 ? "rachadura" : "espinhos", TERRA, q, 1.7, 0, pos);
					if (i % 3 == 0) som(m, "block.stone.break", q, 0.6, 2);
					ferirUmaVez(p, m, ja, q, 2, d * 3, e -> {
						empurrarDe(e, pos, 0.1, 0.6);
						efeito(e, StatusEffects.SLOWNESS, 3, 4);
					});
				});
			}
			case "montanhas3" -> {
				Vec3d c = ponto(p, 28);
				Combate.proteger(p, 6);
				Golpes.livre(m, "meteoro", TERRA, c, Vec3d.ZERO, 8, 30, 10);
				roda(m, TERRA, c, 8, 28, 0, 0.1);
				som(m, "entity.warden.sonic_charge", c, 0.6, 3);
				Agenda.depois(30, () -> {
					if (!aqui(p, m)) return;
					explosao(m, c);
					for (double r : new double[]{4, 8, 12}) onda(m, TERRA, c, r);
					for (int j = 0; j < 10; j++) Golpes.zona(m, "espinhos", TERRA, c.add(Math.cos(j * 0.628) * 5.5, 0, Math.sin(j * 0.628) * 5.5), 1.9, 1 + j % 3, c);
					som(m, "entity.generic.explode", c, 0.5, 4);
					for (LivingEntity e : perto(m, c, 10)) {
						double longe = e.getPos().distanceTo(c);
						ferir(p, e, d * (longe < 5 ? 8 : 5));
						empurrarDe(e, c, 1.2, 0.7);
						efeito(e, StatusEffects.SLOWNESS, 4, 3);
					}
				});
			}
			// ---------- Abismo ----------
			case "abismo0" -> {
				Vec3d v = p.getRotationVector(), o = p.getEyePos().add(0, -0.3, 0);
				double fim = livre(p, o, v, 18);
				som(m, "entity.warden.sonic_boom", pos, 1.6, 1);
				for (int vez = 0; vez < 2; vez++) {
					boolean volta = vez == 1;
					Set<LivingEntity> ja = new HashSet<>();
					Agenda.depois(vez * 12 + 1, () -> Agenda.repetir(10, 1, i -> {
						if (!aqui(p, m)) return;
						double r = fim * (volta ? 9 - i : i) / 9.0;
						Vec3d q = o.add(v.multiply(r));
						Habilidades.corte(m, VAZIO, q, i * 0.5, 1.3);
						for (LivingEntity e : perto(m, q.add(0, -1, 0), 2.1)) if (ja.add(e)) {
							e.timeUntilRegen = 0;
							ferir(p, e, d * 1.3);
						}
					}));
				}
			}
			case "abismo1" -> {
				LivingEntity e = alvo(p, 22, 0.88);
				if (e == null) return semAlvo(p);
				Vec3d la = e.getPos();
				boolean chefe = com.swordmasters.equipamento.Bonus.chefe(e);
				if (!Poderes.irPara(p, m, chefe ? la.subtract(plana(p).multiply(2.5)) : la)) {
					avisar(p, "sem_espaco");
					return false;
				}
				if (!chefe) e.requestTeleport(pos.x, pos.y, pos.z);
				ligar(p, "intocavel", 0.8);
				Golpes.livre(m, "portal", VAZIO, pos, Vec3d.ZERO, 2, 0, 16);
				som(m, "entity.enderman.teleport", la, 0.7, 2);
				Agenda.depois(6, () -> {
					if (!aqui(p, m)) return;
					Vec3d q = chefe ? la : pos;
					estouro(p, m, VAZIO, q, 4, d * 2.6, x -> efeito(x, StatusEffects.DARKNESS, 3, 0));
					som(m, "entity.generic.explode", q, 1.4, 2);
				});
			}
			case "abismo2" -> {
				som(m, "block.end_portal_frame.fill", pos, 0.6, 3);
				Agenda.repetir(16, 10, i -> {
					if (!aqui(p, m)) return;
					List<LivingEntity> l = preferir(perto(p, 14));
					for (int k = 0; k < 3; k++) {
						double g = k * 2.094 + i * 0.35;
						Vec3d olho = p.getPos().add(Math.cos(g) * 2.2, 2.6 + Math.sin(i * 0.6 + k) * 0.3, Math.sin(g) * 2.2);
						faisca(m, VAZIO, olho);
						if (l.isEmpty()) continue;
						LivingEntity e = l.get((i + k) % l.size());
						risco(m, VAZIO, olho, peito(e), 0.8);
						e.timeUntilRegen = 0;
						ferir(p, e, d * 0.32);
					}
					if (!l.isEmpty() && i % 2 == 0) som(m, "entity.guardian.attack", p.getPos(), 1.7, 0.7);
				});
			}
			case "abismo3" -> {
				Vec3d c = ponto(p, 24).add(0, 1.5, 0);
				Golpes.livre(m, "buraco", VAZIO, c, Vec3d.ZERO, 5, 0, 100);
				som(m, "block.respawn_anchor.ambient", c, 0.5, 4);
				Agenda.repetir(20, 5, i -> {
					for (LivingEntity e : perto(m, c, 13)) {
						empurrarDe(e, c, -0.55, 0.08);
						if (i % 4 == 0 && vale(p)) {
							e.timeUntilRegen = 0;
							ferir(p, e, d * 0.6);
						}
					}
					roda(m, VAZIO, c, 5 - i % 5, 10, i * 0.6, 0);
				});
				Agenda.depois(104, () -> {
					if (!aqui(p, m)) return;
					explosao(m, c);
					for (double r : new double[]{5, 9, 13}) onda(m, VAZIO, c.add(0, -1.3, 0), r);
					som(m, "entity.generic.explode", c, 0.6, 4);
					for (LivingEntity e : perto(m, c, 11)) {
						e.timeUntilRegen = 0;
						ferir(p, e, d * 5.5);
						empurrarDe(e, c, 1.6, 0.6);
					}
				});
			}
			default -> {
				return false;
			}
		}
		return true;
	}
}
