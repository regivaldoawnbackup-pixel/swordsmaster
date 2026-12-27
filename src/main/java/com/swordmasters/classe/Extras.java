package com.swordmasters.classe;

import com.swordmasters.Agenda;
import com.swordmasters.Combate;
import com.swordmasters.nivel.Niveis;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static com.swordmasters.Elemento.*;
import static com.swordmasters.Util.*;
import static com.swordmasters.classe.Alvos.*;
import static com.swordmasters.classe.Estados.*;

/** As duas habilidades a mais do Arcano, do Guardião, do Sanguinário e do Invocador. */
final class Extras {
	private Extras() {}

	static boolean usar(String qual, PlayerEntity p, ServerWorld m, double d) {
		Vec3d pos = p.getPos(), f = plana(p);
		switch (qual) {
			// o raio salta de inimigo em inimigo, cada vez mais forte
			case "arcano4" -> {
				LivingEntity e = alvo(p, 22, 0.8);
				if (e == null) return semAlvo(p);
				som(m, "entity.evoker.cast_spell", pos, 1.8, 1);
				saltar(p, m, e, p.getEyePos().add(f.multiply(0.6)), new HashSet<>(), 0, d);
			}
			// feixe contínuo que acompanha a mira por 2,5 segundos
			case "arcano5" -> {
				som(m, "block.beacon.activate", pos, 1.8, 2);
				Agenda.repetir(25, 2, i -> {
					if (!aqui(p, m)) return;
					Vec3d o = p.getEyePos().add(0, -0.3, 0), v = p.getRotationVector();
					double fim = livre(p, o, v, 24);
					risco(m, i % 3 == 0 ? LUZ : ASTRAL, o.add(v.multiply(1.2)), o.add(v.multiply(fim)), 0.8);
					if (i % 5 == 0) som(m, "entity.guardian.attack", p.getPos(), 1.8, 0.8);
					if (i % 5 != 0) return;
					for (LivingEntity e : perto(p, 25)) {
						Vec3d q = peito(e).subtract(o);
						double k = q.dotProduct(v);
						if (k < 0 || k > fim + 1 || q.subtract(v.multiply(k)).length() > 1.4) continue;
						e.timeUntilRegen = 0;
						ferir(p, e, d * 1.1);
						efeito(e, StatusEffects.GLOWING, 3, 0);
					}
				});
			}
			// uma cruz de pilares: fere os inimigos e cura os aliados
			case "guardiao4" -> {
				som(m, "block.bell.use", pos, 0.8, 2);
				List<Vec3d> l = new ArrayList<>();
				for (int r = 0; r <= 9; r += 3) for (int k = 0; k < (r == 0 ? 1 : 4); k++) l.add(pos.add(Math.cos(k * Math.PI / 2) * r, 0, Math.sin(k * Math.PI / 2) * r));
				for (int n = 0; n < l.size(); n++) {
					Vec3d q = l.get(n);
					Agenda.depois(2 + n * 2, () -> {
						if (!aqui(p, m)) return;
						risco(m, LUZ, q.add(0, 9, 0), q, 0.8);
						onda(m, LUZ, q, 3);
						som(m, "block.amethyst_block.hit", q, 1.4, 1);
						for (LivingEntity e : perto(m, q, 3.2)) {
							e.timeUntilRegen = 0;
							ferir(p, e, d * 0.9);
							efeito(e, StatusEffects.WEAKNESS, 4, 0);
						}
					});
				}
				for (PlayerEntity q : aliados(p, 12)) q.heal(q.getMaxHealth() * 0.15f);
			}
			// cúpula parada por 8 segundos: monstros e flechas ficam de fora
			case "guardiao5" -> {
				som(m, "block.conduit.activate", pos, 0.8, 2);
				Agenda.repetir(40, 4, i -> {
					if (!aqui(p, m)) return;
					if (i % 2 == 0) for (int h = 0; h < 3; h++) roda(m, LUZ, pos, 6 * Math.cos(h * 0.5), 18 - h * 5, i * 0.12, 0.3 + 6 * Math.sin(h * 0.5));
					for (ProjectileEntity x : m.getEntitiesByClass(ProjectileEntity.class, Box.of(pos, 13, 13, 13), x -> !(x.getOwner() instanceof PlayerEntity))) {
						if (x.getPos().distanceTo(pos) > 6.6) continue;
						faisca(m, LUZ, x.getPos());
						x.discard();
					}
					for (LivingEntity e : perto(m, pos, 6.5)) {
						if (i % 5 == 0) ferir(p, e, d * 0.5);
						empurrarDe(e, pos, 0.9, 0.2);
					}
					if (i % 5 == 0) for (PlayerEntity q : aliados(p, 20)) if (q.getPos().distanceTo(pos) < 6.5) {
						q.heal(Math.max(1, q.getMaxHealth() * 0.03f));
						efeitoOculto(q, StatusEffects.RESISTANCE, 1.5, 0);
					}
				});
			}
			// estacas correm pelo chão e erguem quem estiver na linha
			case "sanguinario4" -> {
				som(m, "entity.evoker_fangs.attack", pos, 0.6, 2);
				Set<LivingEntity> ja = new HashSet<>();
				for (int k = 1; k <= 8; k++) {
					Vec3d q = pos.add(f.multiply(k * 1.6));
					Agenda.depois(k * 2, () -> {
						if (!aqui(p, m)) return;
						for (int s = -1; s <= 1; s++) risco(m, SANGUE, q.add(-f.z * s, 0, f.x * s), q.add(-f.z * s * 0.6, 2.2, f.x * s * 0.6), 0.5);
						som(m, "entity.evoker_fangs.attack", q, 0.9, 0.7);
						for (LivingEntity e : perto(m, q, 2.4)) if (ja.add(e)) {
							ferir(p, e, d * 1.7);
							empurrar(e, 0, 0, 0.7);
							efeito(e, StatusEffects.WITHER, 4, 1);
							p.heal(Math.max(2, p.getMaxHealth() * 0.02f));
						}
					});
				}
			}
			// a névoa anda com ele: fere em volta e devolve parte da vida
			case "sanguinario5" -> {
				som(m, "entity.phantom.ambient", pos, 0.5, 2);
				ligar(p, "escudo", 6);
				Agenda.repetir(12, 10, i -> {
					if (!aqui(p, m)) return;
					Vec3d q = p.getPos();
					for (int k = 0; k < 14; k++) {
						double g = p.getRandom().nextDouble() * 6.28, r = Math.sqrt(p.getRandom().nextDouble()) * 5.5;
						faisca(m, SANGUE, q.add(Math.cos(g) * r, 0.3 + p.getRandom().nextDouble() * 1.4, Math.sin(g) * r));
					}
					List<LivingEntity> l = perto(p, 5.5);
					for (LivingEntity e : l) {
						ferir(p, e, d * 0.55);
						efeito(e, StatusEffects.SLOWNESS, 1, 1);
					}
					if (!l.isEmpty()) p.heal(Math.max(1, p.getMaxHealth() * Math.min(0.05f, 0.012f * l.size())));
				});
			}
			// as lâminas se armam em volta e disparam para todos os lados
			case "invocador4" -> {
				som(m, "entity.evoker.prepare_summon", pos, 1.5, 1.5);
				Agenda.repetir(5, 2, i -> roda(m, VAZIO, p.getPos(), 1.6, 12, i * 0.13, 1));
				Agenda.depois(11, () -> {
					if (!aqui(p, m)) return;
					Vec3d o = p.getPos();
					som(m, "item.trident.throw", o, 1.2, 2);
					Set<LivingEntity> ja = new HashSet<>();
					Agenda.repetir(10, 1, i -> {
						if (!aqui(p, m)) return;
						double r = 1.6 + i * 1.1;
						for (int k = 0; k < 16; k++) {
							double g = k * Math.PI / 8;
							faisca(m, VAZIO, o.add(Math.cos(g) * r, 1, Math.sin(g) * r));
						}
						for (LivingEntity e : perto(m, o, r + 0.8)) if (ja.add(e)) {
							ferir(p, e, d * 2);
							empurrarDe(e, o, 0.8, 0.3);
						}
					});
				});
			}
			// três guerreiros do Vazio lutam ao lado dele
			case "invocador5" -> {
				som(m, "entity.evoker.prepare_summon", pos, 0.7, 2);
				onda(m, VAZIO, pos, 6);
				Monarcas.erguer(p, m, 3, null);
				for (LivingEntity e : primeiros(monstros(p, 12), 6)) lamina(p, m, e, d * 0.8);
			}
			default -> {
				return false;
			}
		}
		return true;
	}

	private static void lamina(PlayerEntity p, ServerWorld m, LivingEntity e, double d) {
		Habilidades.lamina(p, m, e, d, null);
	}

	private static void saltar(PlayerEntity p, ServerWorld m, LivingEntity e, Vec3d de, Set<LivingEntity> ja, int n, double d) {
		if (!aqui(p, m) || !vale(e)) return;
		ja.add(e);
		Vec3d c = peito(e);
		risco(m, ASTRAL, de, c, 0.5);
		som(m, "entity.lightning_bolt.impact", c, 1.8, 0.5);
		e.timeUntilRegen = 0;
		ferir(p, e, d * (0.9 + n * 0.12));
		if (n >= 8) return;
		List<LivingEntity> l = preferir(perto(m, e.getPos(), 7));
		l.removeIf(ja::contains);
		// sem mais ninguém por perto, volta para quem ainda está de pé
		LivingEntity x = !l.isEmpty() ? l.get(0) : n < 3 && vale(e) ? e : null;
		if (x != null) Agenda.depois(4, () -> saltar(p, m, x, c, ja, n + 1, d));
	}
}
