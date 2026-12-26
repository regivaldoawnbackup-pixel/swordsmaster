package com.swordmasters;

import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static com.swordmasters.Combate.ferir;
import static com.swordmasters.Combate.proteger;
import static com.swordmasters.Elemento.*;
import static com.swordmasters.Util.*;

/** Os 16 poderes e os 16 superpoderes. Devolvem true quando funcionam (e aí começa a recarga). */
public final class Poderes {
	private Poderes() {}

	private static Vec3d ate(Vec3d p, Vec3d dir, double d) {
		return p.add(dir.multiply(d));
	}

	private static boolean aqui(PlayerEntity p, ServerWorld m) {
		return vale(p) && p.getWorld() == m;
	}

	private static double sorteio(PlayerEntity p, double max) {
		return p.getRandom().nextDouble() * max;
	}

	/** Inimigos num cone à frente dos olhos. */
	private static List<LivingEntity> cone(PlayerEntity p, ServerWorld m, double alcance, double abertura) {
		Vec3d olho = p.getEyePos();
		Vec3d dir = p.getRotationVector();
		List<LivingEntity> l = inimigos(m, p.getPos(), alcance);
		l.removeIf(e -> {
			Vec3d v = e.getPos().add(0, 1, 0).subtract(olho);
			double d = v.length();
			return d > 1.5 && v.dotProduct(dir) / d < abertura;
		});
		return l;
	}

	private static void leque(PlayerEntity p, ServerWorld m, Elemento t, int passos, double abre) {
		Vec3d olho = p.getEyePos();
		Vec3d dir = p.getRotationVector();
		Agenda.repetir(passos, 1, i -> {
			double d = i + 1;
			for (double l : new double[]{-abre, 0, abre}) faisca(m, t, ate(olho, dir, d).add(-dir.z * d * l, -0.3, dir.x * d * l));
		});
	}

	// ---------- Golpes compartilhados ----------
	private static void meteoro(PlayerEntity p, ServerWorld m, Vec3d pos, double dano) {
		Agenda.repetir(12, 1, i -> {
			double h = 14 - i * 1.2;
			faisca(m, FOGO, pos.add(h * 0.4, h, 0));
			faisca(m, FOGO, pos.add(h * 0.4 + 0.5, h + 0.8, 0));
		});
		som(m, "entity.blaze.shoot", pos, 0.5, 2);
		Agenda.depois(13, () -> {
			onda(m, FOGO, pos, 6);
			explosao(m, pos);
			som(m, "entity.generic.explode", pos, 0.8, 2);
			circulo(m, FOGO, pos, 3, 10, 0);
			for (LivingEntity e : inimigos(m, pos, 5)) {
				ferir(p, e, dano);
				queimar(e, 8);
				empurrarDe(e, pos, 1.2, 0.5);
			}
		});
	}

	static void estrela(PlayerEntity p, ServerWorld m, Vec3d pos, double dano) {
		Agenda.repetir(8, 1, i -> {
			double h = 10 - i * 1.25;
			faisca(m, ASTRAL, pos.add(h * 0.35, h, h * 0.2));
		});
		Agenda.depois(9, () -> {
			if (!vale(p)) return;
			onda(m, ASTRAL, pos, 3);
			faisca(m, ASTRAL, pos.add(0, 0.6, 0));
			som(m, "entity.firework_rocket.twinkle", pos, 1.3, 1);
			for (LivingEntity e : inimigos(m, pos, 2.5)) ferir(p, e, dano);
		});
	}

	private static void tremor(PlayerEntity p, ServerWorld m, Vec3d pos, double raio, double dano) {
		onda(m, TERRA, pos, raio);
		circulo(m, TERRA, pos, raio * 0.6, 14, 0);
		som(m, "entity.generic.explode", pos, 0.6, 1);
		for (LivingEntity e : inimigos(m, pos, raio)) {
			ferir(p, e, dano);
			empurrar(e, 0, 0, 0.7);
			efeito(e, StatusEffects.SLOWNESS, 3, 2);
		}
	}

	// ---------- Poder: usar a espada ----------
	static boolean poder(Elemento tipo, PlayerEntity p, ServerWorld m) {
		Vec3d pos = p.getPos();
		Vec3d olho = p.getEyePos();
		Vec3d dir = p.getRotationVector();
		Vec3d plana = plana(p);
		switch (tipo) {
			case FOGO -> {
				leque(p, m, FOGO, 8, 0.3);
				for (LivingEntity e : cone(p, m, 8, 0.7)) {
					ferir(p, e, 7);
					queimar(e, 6);
				}
				som(m, "entity.blaze.shoot", pos, 1, 1);
			}
			case GELO -> {
				onda(m, GELO, pos, 6);
				circulo(m, GELO, pos, 3, 12, 0);
				circulo(m, GELO, pos, 6, 18, 0);
				for (LivingEntity e : inimigos(m, pos, 6)) {
					ferir(p, e, 4);
					efeito(e, StatusEffects.SLOWNESS, 4, 9);
					efeito(e, StatusEffects.WEAKNESS, 4, 4);
					faisca(m, GELO, e.getPos().add(0, 1, 0));
				}
				som(m, "block.glass.break", pos, 1, 1);
			}
			case RAIO -> {
				Vec3d alvo = mirar(p, 32);
				if (alvo == null) return false;
				relampago(p, m, alvo);
			}
			case VENENO -> {
				Vec3d alvo = mirar(p, 20);
				if (alvo == null) return false;
				som(m, "block.fire.extinguish", alvo, 0.6, 1);
				Agenda.repetir(10, 10, i -> {
					if (i % 2 == 0) onda(m, VENENO, alvo, 4);
					circulo(m, VENENO, alvo, 1.5 + i % 3, 8, i);
					if (i % 2 != 0) return;
					for (LivingEntity e : inimigos(m, alvo, 4)) {
						ferir(p, e, 3);
						efeito(e, StatusEffects.POISON, 3, 1);
					}
				});
			}
			case VENTO -> {
				empurrar(p, plana.x * 3.2, plana.z * 3.2, Math.max(0.25, Math.min(0.9, dir.y)));
				efeitoOculto(p, StatusEffects.SLOW_FALLING, 3, 0);
				som(m, "entity.ender_dragon.flap", pos, 1.5, 1);
				Set<LivingEntity> feridos = new HashSet<>();
				Agenda.repetir(8, 2, i -> {
					if (!aqui(p, m)) return;
					Vec3d q = p.getPos();
					faisca(m, VENTO, q.add(0, 0.8, 0));
					for (LivingEntity e : inimigos(m, q, 2.5)) if (feridos.add(e)) {
						ferir(p, e, 6);
						empurrarDe(e, q, 1.2, 0.6);
					}
				});
			}
			case TERRA -> tremor(p, m, pos, 6, 7);
			case AGUA -> {
				Set<LivingEntity> feridos = new HashSet<>();
				som(m, "entity.player.splash.high_speed", pos, 1.2, 1);
				Agenda.repetir(7, 1, i -> {
					Vec3d q = ate(olho, dir, i * 2 + 1);
					faisca(m, AGUA, q);
					faisca(m, AGUA, ate(q, dir, 1));
					for (LivingEntity e : inimigos(m, q.add(0, -1, 0), 2)) if (feridos.add(e)) {
						ferir(p, e, 7);
						empurrar(e, plana.x * 2.5, plana.z * 2.5, 0.4);
					}
				});
			}
			case SOMBRA -> {
				return teleportar(p, m);
			}
			case LUZ -> {
				onda(m, LUZ, pos, 7);
				for (PlayerEntity q : m.getPlayers(x -> x.squaredDistanceTo(pos) <= 49 && !com.swordmasters.vila.Guerra.outroCla(p, x))) curarCom(q, m);
				if (!m.getPlayers().contains(p)) curarCom(p, m);
				for (LivingEntity e : inimigos(m, pos, 7)) if (mortoVivo(e)) ferir(p, e, 8);
				som(m, "entity.player.levelup", pos, 1.4, 1);
			}
			case SANGUE -> {
				List<LivingEntity> alvos = primeiros(inimigos(m, pos, 8), 5);
				if (alvos.isEmpty()) {
					avisar(p, "perto");
					return false;
				}
				onda(m, SANGUE, pos, 8);
				for (LivingEntity e : alvos) {
					Vec3d de = e.getPos().add(0, 1, 0);
					ferir(p, e, 5);
					Agenda.repetir(5, 2, i -> {
						if (aqui(p, m)) faisca(m, SANGUE, de.lerp(p.getPos().add(0, 1, 0), (i + 1) / 5.0));
					});
				}
				p.heal(alvos.size() * 2);
				som(m, "entity.wither.shoot", pos, 1.4, 0.6);
			}
			case ASTRAL -> {
				BlockHitResult b = bloco(p, olho, dir, 40, false);
				double fim = b.getType() == HitResult.Type.MISS ? 40 : Math.max(1, b.getPos().distanceTo(olho));
				int passos = (int) Math.ceil(fim / 3);
				Set<LivingEntity> feridos = new HashSet<>();
				som(m, "entity.shulker.shoot", pos, 1.4, 1);
				Agenda.repetir(passos, 1, i -> {
					Vec3d q = ate(olho, dir, Math.min(fim, i * 3 + 1.5));
					faisca(m, ASTRAL, q);
					faisca(m, ASTRAL, ate(q, dir, -1.5));
					for (LivingEntity e : inimigos(m, q.add(0, -1, 0), 2.3)) if (feridos.add(e)) ferir(p, e, 9);
					if (i < passos - 1) return;
					Vec3d chao = q.add(0, -0.8, 0);
					onda(m, ASTRAL, chao, 4);
					circulo(m, ASTRAL, chao, 2, 8, 0);
					som(m, "entity.firework_rocket.large_blast", q, 1.1, 2);
					for (LivingEntity e : inimigos(m, chao, 4)) if (!feridos.contains(e)) ferir(p, e, 7);
				});
			}
			case VAZIO -> {
				Vec3d alvo = mirar(p, 28);
				if (alvo == null) return false;
				Vec3d c = alvo.add(0, 1.5, 0);
				som(m, "block.portal.travel", c, 1.6, 0.4);
				Agenda.repetir(16, 5, i -> {
					for (int n = 0; n < 8; n++) {
						double a = n / 8.0 * Math.PI * 2 + i * 0.6;
						double r = 3.5 - i % 4 * 0.8;
						faisca(m, VAZIO, c.add(Math.cos(a) * r, Math.sin(a * 2) * 0.6, Math.sin(a) * r));
					}
					for (LivingEntity e : inimigos(m, alvo, 9)) {
						empurrarDe(e, alvo, -0.8, 0.12);
						if (i % 4 == 0) ferir(p, e, 3);
					}
				});
				Agenda.depois(84, () -> {
					onda(m, VAZIO, alvo, 5);
					som(m, "entity.generic.explode", c, 0.5, 1);
					for (LivingEntity e : inimigos(m, alvo, 5)) ferir(p, e, 9);
				});
			}
			case DRAGAO -> {
				som(m, "entity.ender_dragon.growl", pos, 1.3, 1);
				leque(p, m, DRAGAO, 10, 0.35);
				for (LivingEntity e : cone(p, m, 11, 0.68)) {
					ferir(p, e, 10);
					queimar(e, 6);
				}
				Vec3d nuvem = ate(pos, plana, 6);
				Agenda.repetir(5, 20, i -> {
					circulo(m, DRAGAO, nuvem, 2.5, 9, i);
					if (i > 0) for (LivingEntity e : inimigos(m, nuvem, 4)) ferir(p, e, 3);
				});
			}
			case WITHER -> {
				for (double g : new double[]{-0.22, 0, 0.22}) cranio(p, m, olho, dir.rotateY((float) -g));
				som(m, "entity.wither.shoot", pos, 1, 1);
			}
			case SUPREMO -> {
				Set<LivingEntity> feridos = new HashSet<>();
				som(m, "entity.warden.sonic_boom", pos, 1.4, 1);
				Agenda.repetir(14, 1, i -> {
					if (!aqui(p, m)) return;
					Vec3d c = ate(olho, dir, i * 2.3 + 1.5);
					for (int l = -4; l <= 4; l++) {
						double tras = Math.abs(l) * 0.45;
						faisca(m, l % 2 != 0 ? SUPREMO : VAZIO, c.add(-plana.z * l - plana.x * tras, -0.4, plana.x * l - plana.z * tras));
					}
					for (LivingEntity e : inimigos(m, c.add(0, -1, 0), 4.2)) if (feridos.add(e)) {
						ferir(p, e, 22);
						empurrarDe(e, p.getPos(), 1, 0.3);
					}
				});
			}
			case CAOS -> {
				List<Elemento> tipos = new ArrayList<>(List.of(FOGO, GELO, VENENO, TERRA, AGUA, LUZ, RAIO, ASTRAL, VAZIO));
				Collections.shuffle(tipos);
				for (Elemento t : tipos) if (poder(t, p, m)) return true;
				return false;
			}
			default -> {
				return false;
			}
		}
		return true;
	}

	private static void curarCom(PlayerEntity q, ServerWorld m) {
		q.heal(8);
		for (var ruim : List.of(StatusEffects.POISON, StatusEffects.WITHER, StatusEffects.WEAKNESS, StatusEffects.SLOWNESS, StatusEffects.BLINDNESS))
			q.removeStatusEffect(ruim);
		circulo(m, LUZ, q.getPos(), 1, 6, 0);
	}

	private static void cranio(PlayerEntity p, ServerWorld m, Vec3d olho, Vec3d dir) {
		BlockHitResult b = bloco(p, olho, dir, 30, false);
		double fim = b.getType() == HitResult.Type.MISS ? 30 : Math.max(1, b.getPos().distanceTo(olho) - 0.5);
		boolean[] vivo = {true};
		Agenda.repetir((int) Math.ceil(fim / 2), 1, i -> {
			if (!vivo[0] || !aqui(p, m)) return;
			Vec3d q = ate(olho, dir, Math.min(fim, i * 2 + 1));
			faisca(m, WITHER, q);
			if (inimigos(m, q.add(0, -1, 0), 1.6).isEmpty() && i * 2 + 2 < fim) return;
			vivo[0] = false;
			onda(m, WITHER, q.add(0, -0.8, 0), 3);
			som(m, "entity.generic.explode", q, 1.3, 0.8);
			for (LivingEntity e : inimigos(m, q.add(0, -1, 0), 3.2)) {
				ferir(p, e, 9);
				efeito(e, StatusEffects.WITHER, 5, 1);
			}
		});
	}

	// ---------- Teleporte ----------
	public static boolean irPara(PlayerEntity p, ServerWorld m, Vec3d q) {
		if (q.y <= m.getBottomY() || !m.isSpaceEmpty(p, p.getDimensions(EntityPose.STANDING).getBoxAt(q))) return false;
		if (m.getBlockState(BlockPos.ofFloored(q)).isOf(Blocks.LAVA)) return false;
		p.requestTeleport(q.x, q.y, q.z);
		p.fallDistance = 0;
		return true;
	}

	private static boolean chegar(PlayerEntity p, ServerWorld m, Vec3d saida) {
		proteger(p, 10);
		efeitoOculto(p, StatusEffects.SLOW_FALLING, 3, 0);
		faisca(m, SOMBRA, saida.add(0, 1, 0));
		onda(m, SOMBRA, saida, 2);
		som(m, "entity.enderman.teleport", saida, 1, 1);
		Agenda.depois(2, () -> {
			if (!aqui(p, m)) return;
			faisca(m, SOMBRA, p.getPos().add(0, 1, 0));
			onda(m, SOMBRA, p.getPos(), 2);
			som(m, "entity.enderman.teleport", p.getPos(), 1.2, 1);
		});
		return true;
	}

	/** Atrás do mob na mira ou, sem mob, junto do bloco mirado, até onde o terreno está carregado. */
	private static boolean teleportar(PlayerEntity p, ServerWorld m) {
		Vec3d saida = p.getPos();
		Vec3d olho = p.getEyePos();
		Vec3d dir = p.getRotationVector();
		double alcance = Math.min(512, Math.max(2, m.getServer().getPlayerManager().getViewDistance() - 1) * 16);
		LivingEntity alvo = naMira(p, Math.min(128, alcance));
		if (alvo != null) {
			Vec3d v = plana(alvo);
			for (double[] c : new double[][]{{-1.6, 0}, {0, 1.6}, {0, -1.6}, {1.6, 0}})
				if (irPara(p, m, alvo.getPos().add(v.x * c[0] - v.z * c[1], 0.1, v.z * c[0] + v.x * c[1]))) return chegar(p, m, saida);
		}
		BlockHitResult b = bloco(p, olho, dir, alcance, !p.isTouchingWater());
		if (b.getType() == HitResult.Type.MISS) {
			avisar(p, "mira");
			return false;
		}
		if (m.getBlockState(b.getBlockPos()).isOf(Blocks.LAVA)) {
			avisar(p, "lava");
			return false;
		}
		Vec3d c = Vec3d.ofBottomCenter(b.getBlockPos());
		List<Vec3d> lugares = new ArrayList<>();
		if (b.getSide() == Direction.DOWN) Collections.addAll(lugares, c.add(0, -2, 0), c.add(0, -3, 0));
		else for (int h = 1; h <= 3; h++) lugares.add(c.add(0, h, 0));
		if (b.getSide().getAxis().isHorizontal()) for (int h : new int[]{0, -1}) lugares.add(c.add(b.getSide().getOffsetX(), h, b.getSide().getOffsetZ()));
		double d = olho.distanceTo(b.getPos());
		for (int v = 1; v <= 4 && d - v > 1; v++) lugares.add(ate(olho, dir, d - v).add(0, -1, 0));
		for (Vec3d q : lugares) if (irPara(p, m, q)) return chegar(p, m, saida);
		avisar(p, "sem_espaco");
		return false;
	}

	// ---------- Superpoder: agachar e usar ----------
	static boolean superpoder(Elemento tipo, PlayerEntity p, ServerWorld m) {
		Vec3d pos = p.getPos();
		Vec3d plana = plana(p);
		switch (tipo) {
			case FOGO -> {
				Vec3d alvo = mirar(p, 40);
				if (alvo == null) return false;
				meteoro(p, m, alvo, 18);
			}
			case GELO -> {
				som(m, "block.glass.break", pos, 0.5, 2);
				Agenda.repetir(12, 10, i -> {
					if (!aqui(p, m)) return;
					Vec3d q = p.getPos();
					if (i % 2 == 0) onda(m, GELO, q, 8);
					for (int n = 0; n < 12; n++) {
						double a = sorteio(p, Math.PI * 2);
						double r = sorteio(p, 8);
						faisca(m, GELO, q.add(Math.cos(a) * r, 1 + sorteio(p, 3), Math.sin(a) * r));
					}
					if (i % 2 != 0) return;
					for (LivingEntity e : inimigos(m, q, 8)) {
						ferir(p, e, 3);
						efeito(e, StatusEffects.SLOWNESS, 2, 5);
					}
				});
			}
			case RAIO -> {
				List<LivingEntity> alvos = inimigos(m, pos, 16);
				som(m, "entity.lightning_bolt.thunder", pos, 1, 2);
				Agenda.repetir(8, 7, i -> {
					if (!aqui(p, m)) return;
					LivingEntity e = alvos.isEmpty() ? null : alvos.get(i % alvos.size());
					if (vale(e)) {
						relampago(p, m, e.getPos());
						return;
					}
					double a = sorteio(p, Math.PI * 2);
					double r = 5 + sorteio(p, 8);
					relampago(p, m, p.getPos().add(Math.cos(a) * r, 0, Math.sin(a) * r));
				});
			}
			case VENENO -> {
				Agenda.repetir(3, 5, i -> onda(m, VENENO, pos, 4 + i * 4));
				for (LivingEntity e : inimigos(m, pos, 12)) {
					ferir(p, e, 8);
					efeito(e, mortoVivo(e) ? StatusEffects.WITHER : StatusEffects.POISON, 8, 2);
					efeito(e, StatusEffects.WEAKNESS, 8, 1);
					efeito(e, StatusEffects.SLOWNESS, 8, 1);
					circulo(m, VENENO, e.getPos(), 0.8, 4, 0);
				}
				som(m, "entity.wither.shoot", pos, 0.6, 1);
			}
			case VENTO -> {
				Vec3d alvo = mirar(p, 24);
				if (alvo == null) return false;
				Agenda.repetir(20, 5, i -> {
					for (int n = 0; n < 10; n++) {
						double h = n * 0.7;
						double a = n * 0.9 + i * 0.8;
						double r = 0.5 + h * 0.4;
						faisca(m, VENTO, alvo.add(Math.cos(a) * r, h, Math.sin(a) * r));
					}
					if (i % 4 == 0) som(m, "entity.ender_dragon.flap", alvo, 0.8, 1);
					for (LivingEntity e : inimigos(m, alvo, 8)) {
						empurrarDe(e, alvo, -0.6, 0.35);
						if (i % 4 == 0) ferir(p, e, 3);
					}
				});
			}
			case TERRA -> Agenda.repetir(3, 12, i -> tremor(p, m, pos, 5 + i * 4, 8));
			case AGUA -> {
				Set<LivingEntity> feridos = new HashSet<>();
				som(m, "entity.player.splash.high_speed", pos, 0.6, 2);
				Agenda.repetir(12, 2, i -> {
					Vec3d c = ate(pos, plana, i * 1.4 + 1);
					for (int l = -4; l <= 4; l += 2) for (double h : new double[]{0.5, 2}) faisca(m, AGUA, c.add(-plana.z * l, h, plana.x * l));
					for (LivingEntity e : inimigos(m, c, 5)) if (feridos.add(e)) {
						ferir(p, e, 14);
						empurrar(e, plana.x * 4, plana.z * 4, 0.7);
					}
				});
			}
			case SOMBRA -> {
				List<LivingEntity> alvos = primeiros(inimigos(m, pos, 14), 6);
				if (alvos.isEmpty()) {
					avisar(p, "perto");
					return false;
				}
				efeitoOculto(p, StatusEffects.RESISTANCE, alvos.size() * 6 / 20.0 + 1, 4);
				Agenda.repetir(alvos.size() + 1, 6, i -> {
					if (!aqui(p, m)) return;
					faisca(m, SOMBRA, p.getPos().add(0, 1, 0));
					if (i == alvos.size()) {
						p.requestTeleport(pos.x, pos.y, pos.z);
						p.fallDistance = 0;
						faisca(m, SOMBRA, pos.add(0, 1, 0));
						return;
					}
					LivingEntity e = alvos.get(i);
					if (!vale(e)) return;
					irPara(p, m, e.getPos().add(1.2, 0.1, 0));
					faisca(m, SOMBRA, e.getPos().add(0, 1, 0));
					som(m, "entity.enderman.teleport", e.getPos(), 1.5, 1);
					ferir(p, e, 14);
				});
			}
			case LUZ -> {
				onda(m, LUZ, pos, 12);
				p.heal(10);
				efeitoOculto(p, StatusEffects.ABSORPTION, 15, 1);
				for (LivingEntity e : inimigos(m, pos, 12)) {
					for (int h = 0; h < 8; h++) faisca(m, LUZ, e.getPos().add(0, h, 0));
					onda(m, LUZ, e.getPos(), 2);
					ferir(p, e, mortoVivo(e) ? 24 : 12);
				}
				som(m, "block.beacon.activate", pos, 1.3, 2);
			}
			case SANGUE -> {
				Combate.enfurecer(p, 10);
				efeito(p, StatusEffects.STRENGTH, 10, 1);
				efeito(p, StatusEffects.SPEED, 10, 1);
				onda(m, SANGUE, pos, 4);
				som(m, "entity.ravager.roar", pos, 1, 1);
				Agenda.repetir(20, 10, i -> {
					if (aqui(p, m)) faisca(m, SANGUE, p.getPos().add(0, 1, 0));
				});
			}
			case ASTRAL -> {
				Vec3d alvo = mirar(p, 40);
				if (alvo == null) return false;
				List<LivingEntity> alvos = inimigos(m, alvo, 12);
				onda(m, ASTRAL, alvo, 12);
				som(m, "block.beacon.activate", alvo, 1.6, 2);
				Agenda.repetir(18, 4, i -> {
					if (!vale(p)) return;
					LivingEntity e = !alvos.isEmpty() && i % 3 != 0 ? alvos.get(i % alvos.size()) : null;
					double a = sorteio(p, Math.PI * 2);
					double r = sorteio(p, 10);
					estrela(p, m, vale(e) ? e.getPos() : alvo.add(Math.cos(a) * r, 0, Math.sin(a) * r), 5);
				});
			}
			case VAZIO -> {
				som(m, "block.respawn_anchor.deplete", pos, 0.6, 2);
				Agenda.repetir(8, 4, i -> {
					onda(m, VAZIO, pos, 13 - i * 1.5);
					for (LivingEntity e : inimigos(m, pos, 13)) empurrarDe(e, pos, -0.9, 0.15);
				});
				Agenda.depois(36, () -> {
					if (!vale(p)) return;
					onda(m, VAZIO, pos, 10);
					circulo(m, VAZIO, pos, 4, 12, 0);
					explosao(m, pos);
					som(m, "entity.warden.sonic_boom", pos, 0.7, 2);
					for (LivingEntity e : inimigos(m, pos, 9)) {
						ferir(p, e, e.getHealth() < e.getMaxHealth() / 2 ? 36 : 18);
						empurrarDe(e, pos, 1.5, 0.6);
					}
				});
			}
			case DRAGAO -> {
				proteger(p, 12);
				empurrar(p, 0, 0, 1.7);
				som(m, "entity.ender_dragon.growl", pos, 0.9, 2);
				Agenda.depois(18, () -> {
					Vec3d d = plana(p);
					empurrar(p, d.x * 1.2, d.z * 1.2, -2.2);
				});
				boolean[] caiu = {false};
				Agenda.repetir(40, 2, i -> {
					if (caiu[0] || !aqui(p, m)) return;
					faisca(m, DRAGAO, p.getPos().add(0, 0.5, 0));
					if (i < 10 || !p.isOnGround() && i < 39) return;
					caiu[0] = true;
					Vec3d c = p.getPos();
					proteger(p, 4);
					explosao(m, c);
					som(m, "entity.generic.explode", c, 0.5, 2);
					Agenda.repetir(3, 4, o -> onda(m, DRAGAO, c, 5 + o * 3));
					circulo(m, DRAGAO, c, 4, 14, 0);
					for (LivingEntity e : inimigos(m, c, 10)) {
						ferir(p, e, e.getPos().distanceTo(c) < 5 ? 26 : 16);
						queimar(e, 8);
						empurrarDe(e, c, 1.6, 0.8);
					}
				});
			}
			case WITHER -> {
				som(m, "entity.wither.spawn", pos, 1.2, 1);
				Agenda.repetir(17, 12, i -> {
					if (!aqui(p, m)) return;
					Vec3d q = p.getPos();
					circulo(m, WITHER, q, 3 + i % 3 * 2, 10, i * 0.5);
					if (i % 3 == 0) onda(m, WITHER, q, 8);
					List<LivingEntity> alvos = inimigos(m, q, 8);
					for (LivingEntity e : alvos) {
						ferir(p, e, 3);
						efeito(e, StatusEffects.WITHER, 2, 1);
					}
					if (!alvos.isEmpty()) p.heal(Math.min(3, alvos.size()));
				});
			}
			case SUPREMO -> {
				proteger(p, 8);
				som(m, "entity.ender_dragon.growl", pos, 0.6, 3);
				Agenda.repetir(12, 5, i -> {
					onda(m, i % 2 != 0 ? SUPREMO : VAZIO, pos, 15 - i);
					circulo(m, SUPREMO, pos, 14 - i, 18, i * 0.4);
					for (LivingEntity e : inimigos(m, pos, 15)) {
						empurrarDe(e, pos, -0.7, 0.1);
						if (i % 3 == 0) ferir(p, e, 7);
					}
				});
				Agenda.depois(66, () -> {
					if (!vale(p)) return;
					for (int r = 4; r <= 16; r += 4) onda(m, SUPREMO, pos, r);
					explosao(m, pos);
					som(m, "entity.generic.explode", pos, 0.5, 3);
					for (LivingEntity e : inimigos(m, pos, 14)) {
						ferir(p, e, 40);
						empurrarDe(e, pos, 1.8, 0.8);
					}
				});
			}
			case CAOS -> {
				List<LivingEntity> alvos = inimigos(m, pos, 18);
				onda(m, CAOS, pos, 14);
				efeitoOculto(p, StatusEffects.RESISTANCE, 6, 4);
				som(m, "entity.ender_dragon.growl", pos, 0.8, 2);
				Agenda.repetir(9, 10, i -> {
					if (!vale(p)) return;
					LivingEntity e = alvos.isEmpty() ? null : alvos.get(i % alvos.size());
					double a = i * 2.4;
					Vec3d q = vale(e) ? e.getPos() : pos.add(Math.cos(a) * (6 + i), 0, Math.sin(a) * (6 + i));
					circulo(m, CAOS, q, 1.5, 6, 0);
					if (i % 3 == 0) meteoro(p, m, q, 16);
					else if (i % 3 == 1) relampago(p, m, q);
					else tremor(p, m, q, 6, 8);
				});
			}
			default -> {
				return false;
			}
		}
		return true;
	}
}
