package com.swordmasters.classe;

import com.swordmasters.Agenda;
import com.swordmasters.Combate;
import com.swordmasters.Mana;
import com.swordmasters.nivel.Niveis;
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

/** As habilidades do Especialista e do Conjurador, as classes de antes da prova. As duas primeiras seguem com quem evolui. */
final class Basicas {
	private Basicas() {}

	static boolean usar(String qual, PlayerEntity p, ServerWorld m, double d) {
		Vec3d pos = p.getPos(), f = plana(p);
		switch (qual) {
			// avança cortando quem estiver no caminho
			case "especialista0" -> {
				Set<LivingEntity> ja = new HashSet<>();
				Combate.proteger(p, 2);
				empurrar(p, f.x * 1.7, f.z * 1.7, 0.12);
				som(m, "entity.player.attack.sweep", pos, 1.5, 1.5);
				Agenda.repetir(8, 1, i -> {
					if (!aqui(p, m)) return;
					faisca(m, VENENO, p.getPos().add(0, 0.9, 0));
					for (LivingEntity e : perto(p, 2.4)) if (ja.add(e)) {
						Habilidades.corte(m, VENENO, peito(e), i * 0.9, 1.6);
						e.timeUntilRegen = 0;
						ferir(p, e, d * 1.3);
					}
				});
			}
			// salta para trás e fica pronto para revidar
			case "especialista1" -> {
				ligar(p, "intocavel", 0.7);
				ligar(p, "contra_salto", 4);
				empurrar(p, -f.x * 1.3, -f.z * 1.3, 0.42);
				roda(m, VENTO, pos, 0.9, 10, 0, 0.2);
				som(m, "entity.breeze.jump", pos, 1.3, 1.5);
			}
			// cinco facas em leque
			case "especialista2" -> {
				Vec3d o = p.getEyePos().add(0, -0.3, 0);
				som(m, "item.trident.throw", pos, 1.6, 1.5);
				for (int k = -2; k <= 2; k++) {
					double g = k * 0.17;
					Vec3d v = new Vec3d(f.x * Math.cos(g) - f.z * Math.sin(g), p.getRotationVector().y, f.x * Math.sin(g) + f.z * Math.cos(g)).normalize();
					double r = livre(p, o, v, 13);
					risco(m, VENENO, o.add(v), o.add(v.multiply(r)), 0.6);
					for (LivingEntity e : perto(p, 14)) {
						Vec3d q = peito(e).subtract(o);
						double t = q.dotProduct(v);
						if (t < 0 || t > r + 0.6 || q.subtract(v.multiply(t)).length() > 1) continue;
						e.timeUntilRegen = 0;
						ferir(p, e, d * 0.8);
					}
				}
			}
			// três dardos que procuram os inimigos
			case "conjurador0" -> {
				List<LivingEntity> l = primeiros(preferir(naFrente(p, 20, 0.35)), 3);
				if (l.isEmpty()) return semAlvo(p);
				som(m, "entity.evoker.cast_spell", pos, 1.9, 1);
				Agenda.repetir(3, 4, i -> {
					if (!aqui(p, m)) return;
					LivingEntity e = l.get(i % l.size());
					if (vale(e)) perseguir(p, m, e, AGUA, p.getEyePos().add(f.z * (i - 1) * 0.7, 0.2, -f.x * (i - 1) * 0.7), (x, q) -> {
						if (x == null) return;
						roda(m, AGUA, q.add(0, -0.6, 0), 0.6, 6, 0, 0.6);
						x.timeUntilRegen = 0;
						ferir(p, x, d * 0.6);
					});
				});
			}
			// afasta todos e deixa lentos
			case "conjurador1" -> {
				onda(m, AGUA, pos, 6.5);
				roda(m, AGUA, pos, 2.5, 16, 0, 0.5);
				som(m, "entity.warden.sonic_boom", pos, 1.8, 0.6);
				for (LivingEntity e : perto(p, 6.5)) {
					ferir(p, e, d * 0.9);
					empurrarDe(e, pos, 1.5, 0.35);
					efeito(e, StatusEffects.SLOWNESS, 3, 2);
				}
			}
			// para um instante e recupera mana e vida
			case "conjurador2" -> {
				som(m, "block.beacon.activate", pos, 1.6, 1);
				Agenda.repetir(6, 10, i -> {
					if (!aqui(p, m)) return;
					roda(m, AGUA, p.getPos(), 1.3 - i * 0.15, 9, i * 0.4, 0.2 + i * 0.3);
					Mana.somar(p, 6 + Niveis.de(p).manaMax() * 0.03);
					p.heal(1.5f);
				});
			}
			default -> {
				return false;
			}
		}
		return true;
	}
}
