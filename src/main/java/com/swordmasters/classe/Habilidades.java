package com.swordmasters.classe;

import com.swordmasters.Agenda;
import com.swordmasters.Combate;
import com.swordmasters.Elemento;
import com.swordmasters.Mana;
import com.swordmasters.nivel.Ficha;
import com.swordmasters.nivel.Niveis;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static com.swordmasters.classe.Alvos.*;
import static com.swordmasters.classe.Estados.*;
import static com.swordmasters.Elemento.*;
import static com.swordmasters.Util.*;

/** As 24 habilidades das classes e o uso de qualquer uma delas. */
public final class Habilidades {
	private Habilidades() {}

	// ---------- Usar e trocar ----------
	/** Usa a habilidade da vez: 0 classe principal, 1 segunda classe, 2 monarca. */
	public static void usar(PlayerEntity p, int dono) {
		com.swordmasters.vila.Guerra.como(p, () -> soltar(p, dono));
	}

	private static void soltar(PlayerEntity p, int dono) {
		Ficha f = Niveis.de(p);
		if (dono < 0 || dono > 2) return;
		Classes.Ativa a = Classes.escolhida(f, dono);
		if (!vale(p) || p.isSpectator() || !(p.getWorld() instanceof ServerWorld m)) return;
		if (a == null && dono > 0 && !f.classe.isEmpty()) {
			avisar(p, dono == 1 ? "sem_segunda" : "sem_monarca");
			return;
		}
		if (a == null) {
			avisar(p, "sem_classe", net.minecraft.text.Text.keybind("key.swordmasters.painel"));
			return;
		}
		if (f.nivel < a.nivel()) {
			avisar(p, "abre", a.nome(), a.nivel());
			return;
		}
		int falta = falta(p, "r:" + a.chave());
		if (falta > 0) {
			avisar(p, "volta", a.nome(), (falta + 19) / 20);
			return;
		}
		int custo = p.isCreative() || Talentos.deGraca(p, f) ? 0 : (int) Math.ceil(a.gasto().mana() * f.fatorCusto() * Vocacao.custo(f));
		if (Mana.de(p) < custo) {
			avisar(p, "mana", custo);
			return;
		}
		double d = Classes.dano(f);
		Talentos.preparar(p, f);
		if (ligado(p, "eco_arcano") && Classes.passiva(f, "arcano", 3)) d *= 1 + 0.2 * Classes.auge(f, "arcano");
		if (!fazer(p, m, a, d)) return;
		if (Classes.passiva(f, "arcano", 3)) ligar(p, "eco_arcano", 6);
		Mana.somar(p, -custo + (Classes.passiva(f, "mares", 2) ? custo * 0.25f : 0));
		if (Classes.passiva(f, "abismo", 3) && p.getRandom().nextFloat() < 0.2f) Passivas.eco(p, m, a, d);
		com.swordmasters.nivel.Missoes.anotar(p, "habilidade");
		com.swordmasters.nivel.Missoes.anotar(p, "poder"); // quem não usa espada passa pelo começo com a habilidade
		if (!Porte.sabe(f, "cajado")) com.swordmasters.nivel.Missoes.anotar(p, "magia");
		ligar(p, "r:" + a.chave(), espera(f, a) / 20.0 * Talentos.usou(p, f) * Passivas.recarga(p, f));
		som(m, "+poder_" + Classes.cor(a.grupo()).id(), p.getPos(), a.i() == 3 ? 0.75 : 1.25, a.i() == 3 ? 1.6 : 0.8);
		com.swordmasters.rede.Simbolos.lancar(p, Classes.cor(a.grupo()), "hc_" + a.grupo() + "_" + a.i(), a.i() == 3 ? 4 : 2.2);
		avisar(p, "usou", a.nome());
		Combos.depois(p, m, a, d);
	}

	/** Só o efeito, sem gastar nada. */
	static boolean fazer(PlayerEntity p, ServerWorld m, Classes.Ativa a, double d) {
		return a.i() >= Vocacao.HABILIDADE ? Vocacao.usar(Vocacao.da(a.grupo()).get(a.i() - Vocacao.HABILIDADE), p, m, d) : Classes.ehMonarca(a.grupo()) ? Monarcas.usar(a.chave(), p, m, d) : usar(a.chave(), p, m, d);
	}

	/** Recarga da habilidade, em ticks. */
	public static int espera(Ficha f, Classes.Ativa a) {
		return Math.max(1, Math.round(a.gasto().seg() * 20 * Classes.espera(f)));
	}

	/** Pelo painel: i é a tecla direta da habilidade. */
	public static void escolher(PlayerEntity p, int i) {
		Ficha f = Niveis.de(p);
		int[] q = Classes.daTecla(f, i);
		if (q == null) return;
		int dono = q[0], k = q[1];
		List<Classes.Ativa> l = Classes.ativas(f, dono);
		if (f.nivel < l.get(k).nivel()) return;
		f.ativa[dono] = k;
		avisar(p, "trocou", l.get(k).nome());
	}

	/** Tecla direta: escolhe e usa na mesma hora. */
	public static void usarNa(PlayerEntity p, int i) {
		Ficha f = Niveis.de(p);
		int[] q = Classes.daTecla(f, i);
		if (q == null) return;
		int dono = q[0], k = q[1];
		List<Classes.Ativa> l = Classes.ativas(f, dono);
		if (f.nivel < l.get(k).nivel()) {
			avisar(p, "abre", l.get(k).nome(), l.get(k).nivel());
			return;
		}
		if (f.ativa[dono] != k) {
			f.ativa[dono] = k;
			Niveis.salvar(p);
		}
		usar(p, dono);
	}

	/** Passa para a próxima habilidade aberta daquele dono. */
	public static void proxima(PlayerEntity p, int dono) {
		Ficha f = Niveis.de(p);
		if (dono < 0 || dono > 2) return;
		List<Classes.Ativa> l = Classes.ativas(f, dono);
		if (l.isEmpty()) {
			if (dono > 0) avisar(p, dono == 1 ? "sem_segunda" : "sem_monarca");
			return;
		}
		for (int k = 1; k <= l.size(); k++) {
			int i = (Math.max(0, f.ativa[dono]) + k) % l.size();
			if (f.nivel < l.get(i).nivel()) continue;
			escolher(p, Classes.tecla(f, dono, i));
			return;
		}
	}

	// ---------- As habilidades ----------
	static boolean usar(String qual, PlayerEntity p, ServerWorld m, double d) {
		Vec3d pos = p.getPos(), f = plana(p);
		switch (qual) {
			// Guerreiro
			case "guerreiro0" -> {
				Agenda.repetir(6, 1, i -> roda(m, FOGO, p.getPos(), 3.6, 3, i * 0.35, 1));
				onda(m, FOGO, pos, 5);
				som(m, "entity.player.attack.strong", pos, 0.7, 2);
				for (LivingEntity e : perto(p, 5)) {
					ferir(p, e, d);
					empurrarDe(e, pos, 0.9, 0.3);
				}
			}
			case "guerreiro1" -> salto(p, m, d, f);
			case "guerreiro2" -> {
				onda(m, FOGO, pos, 12);
				som(m, "event.raid.horn", pos, 1.2, 3);
				for (PlayerEntity q : aliados(p, 12)) {
					ligar(q, "grito", 10);
					efeito(q, StatusEffects.SPEED, 10, 0);
					if (q != p) avisar(q, "grito");
				}
			}
			case "guerreiro3" -> excalibur(p, m, d, f);
			// Assassino
			case "assassino0" -> {
				LivingEntity e = alvo(p, 20, 0.85);
				if (e == null) return semAlvo(p);
				if (!atras(p, m, e, "sem_espaco")) return false;
				Combate.proteger(p, 3);
				risco(m, SOMBRA, pos.add(0, 1, 0), peito(e), 1.2);
				som(m, "entity.enderman.teleport", e.getPos(), 1.4, 1);
				ferir(p, e, d * 1.5);
			}
			case "assassino1" -> {
				ligar(p, "veu", 6);
				efeito(p, StatusEffects.INVISIBILITY, 6, 0);
				efeito(p, StatusEffects.SPEED, 6, 1);
				for (LivingEntity e : perto(p, 16)) if (e instanceof net.minecraft.entity.mob.MobEntity b && b.getTarget() == p) b.setTarget(null);
				roda(m, SOMBRA, pos, 0.8, 8, 0, 1);
				som(m, "entity.evoker.cast_spell", pos, 1.5, 1);
			}
			case "assassino2" -> {
				if (perto(p, 8).isEmpty()) return semAlvo(p);
				ligar(p, "intocavel", 3.2);
				Agenda.repetir(6, 10, i -> {
					if (!aqui(p, m)) return;
					List<LivingEntity> l = preferir(perto(p, 8));
					if (l.isEmpty()) return;
					LivingEntity e = l.get(i % l.size());
					corte(m, SOMBRA, peito(e), i * 1.1, 2);
					som(m, "entity.player.attack.strong", e.getPos(), 1.5, 1);
					ferir(p, e, d * 1.3);
				});
			}
			case "assassino3" -> {
				if (perto(p, 14).isEmpty()) return semAlvo(p);
				ligar(p, "intocavel", 5.2);
				efeito(p, StatusEffects.SPEED, 5, 2);
				Agenda.repetir(10, 10, i -> {
					if (!aqui(p, m)) return;
					for (LivingEntity e : primeiros(preferir(perto(p, 14)), 8)) {
						corte(m, SOMBRA, peito(e), i * 1.3, 1.6);
						ferir(p, e, d * 0.7);
					}
					som(m, "entity.player.attack.strong", p.getPos(), 1.4 + i % 3 * 0.2, 1);
				});
			}
			case "especialista0", "especialista1", "especialista2", "conjurador0", "conjurador1", "conjurador2" -> {
				return Basicas.usar(qual, p, m, d);
			}
			case "guerreiro4", "guerreiro5", "assassino4", "assassino5" -> {
				return Duplo.usar(qual, p, m, d);
			}
			case "arcano4", "arcano5", "guardiao4", "guardiao5", "sanguinario4", "sanguinario5", "invocador4", "invocador5" -> {
				return Extras.usar(qual, p, m, d);
			}
			// Arcano
			case "arcano0" -> {
				som(m, "entity.evoker.cast_spell", pos, 1.6, 1);
				voar(p, m, ASTRAL, 28, (e, q) -> explodir(p, m, q, d * 1.2));
			}
			case "arcano1" -> {
				onda(m, GELO, pos, 8);
				Agenda.repetir(4, 2, i -> roda(m, GELO, pos, 2 + i * 1.8, 8 + i * 3, 0, 0.5));
				som(m, "block.glass.break", pos, 0.7, 2);
				for (LivingEntity e : perto(p, 8)) {
					ferir(p, e, d);
					efeito(e, StatusEffects.SLOWNESS, 4, 6);
					efeito(e, StatusEffects.WEAKNESS, 4, 1);
				}
			}
			case "arcano2" -> {
				Vec3d c = ponto(p, 28);
				onda(m, ASTRAL, c, 7);
				som(m, "block.beacon.activate", c, 1.4, 2);
				Agenda.repetir(10, 6, i -> {
					// as pares caem no centro; as ímpares se espalham
					double g = p.getRandom().nextDouble() * 6.28, r = i % 2 == 1 ? 1.5 + p.getRandom().nextDouble() * 3.5 : 0;
					Vec3d q = c.add(Math.cos(g) * r, 0, Math.sin(g) * r);
					risco(m, ASTRAL, q.add(2, 9, 1), q, 1.5);
					Agenda.depois(4, () -> explodir(p, m, q, d * 0.9));
				});
			}
			case "arcano3" -> {
				som(m, "block.respawn_anchor.charge", pos, 0.6, 3);
				Agenda.repetir(8, 5, i -> {
					if (!aqui(p, m)) return;
					roda(m, ASTRAL, p.getPos(), 9 - i, 12, i * 0.4, 1);
					for (LivingEntity e : preferir(perto(p, 14))) if (e.distanceTo(p) > 2.5) empurrarDe(e, p.getPos(), -0.7, 0.12);
				});
				Agenda.depois(44, () -> {
					if (!aqui(p, m)) return;
					Vec3d q = p.getPos();
					Combate.proteger(p, 3);
					for (int r : new int[]{6, 10, 14}) onda(m, ASTRAL, q, r);
					explosao(m, q);
					som(m, "entity.generic.explode", q, 0.6, 3);
					for (LivingEntity e : perto(p, 13)) {
						ferir(p, e, d * 7);
						empurrarDe(e, q, 1.4, 0.6);
					}
				});
			}
			// Guardião
			case "guardiao0" -> {
				Set<LivingEntity> ja = new HashSet<>();
				Combate.proteger(p, 3);
				ligar(p, "escudo", 1);
				saltar(p, f.x * 1.9, f.z * 1.9, 0.15);
				som(m, "item.shield.block", pos, 0.7, 2);
				Agenda.repetir(10, 1, i -> {
					if (!aqui(p, m)) return;
					faisca(m, LUZ, p.getPos().add(0, 0.6, 0));
					for (LivingEntity e : perto(p, 2.6)) {
						if (!ja.add(e)) continue;
						ferir(p, e, d * 1.2);
						empurrarDe(e, p.getPos().subtract(f), 1.6, 0.4);
						efeito(e, StatusEffects.SLOWNESS, 2, 3);
					}
				});
			}
			case "guardiao1" -> {
				onda(m, LUZ, pos, 10);
				som(m, "block.conduit.activate", pos, 1.3, 2);
				for (PlayerEntity q : aliados(p, 10)) {
					efeito(q, StatusEffects.ABSORPTION, 10, 1 + Niveis.de(p).nivel / 15);
					roda(m, LUZ, q.getPos(), 1, 8, 0, 1);
				}
			}
			case "guardiao2" -> {
				ligar(p, "fortaleza", 8);
				efeito(p, StatusEffects.REGENERATION, 8, 1);
				som(m, "block.anvil.land", pos, 0.6, 1.5);
				Agenda.repetir(8, 20, i -> {
					if (!aqui(p, m)) return;
					onda(m, LUZ, p.getPos(), i % 2 == 1 ? 4 : 8);
					roda(m, LUZ, p.getPos(), 1.4, 6, i, 1);
					for (LivingEntity e : monstros(p, 10)) if (e.distanceTo(p) > 3) empurrarDe(e, p.getPos(), -0.8, 0.15);
				});
			}
			case "guardiao3" -> {
				onda(m, LUZ, pos, 14);
				som(m, "item.totem.use", pos, 0.8, 2);
				for (PlayerEntity q : aliados(p, 14)) {
					ligar(q, "intocavel", 8);
					q.heal(q.getMaxHealth());
					Agenda.repetir(8, 20, i -> {
						if (aqui(q, m)) roda(m, LUZ, q.getPos(), 1.1, 6, i * 0.5, 1);
					});
					if (q != p) avisar(q, "egide");
				}
			}
			// Sanguinário
			case "sanguinario0" -> {
				if (p.getHealth() <= 5) {
					avisar(p, "pouca_vida");
					return false;
				}
				p.setHealth(p.getHealth() - 4);
				Agenda.repetir(10, 1, i -> {
					double r = i + 1;
					for (double s = -1; s <= 1; s += 0.5) faisca(m, SANGUE, pos.add(f.x * r - f.z * s * r * 0.5, 1, f.z * r + f.x * s * r * 0.5));
				});
				som(m, "entity.wither.shoot", pos, 1.5, 0.8);
				List<LivingEntity> l = naFrente(p, 10, 0.6);
				for (LivingEntity e : l) ferir(p, e, d * 1.5);
				if (!l.isEmpty()) p.heal(Math.min(12, 3 + l.size() * 3));
			}
			case "sanguinario1" -> {
				if (perto(p, 7).isEmpty()) return semAlvo(p);
				Agenda.repetir(4, 20, i -> {
					if (!aqui(p, m)) return;
					List<LivingEntity> l = primeiros(preferir(perto(p, 7)), 6);
					for (LivingEntity e : l) {
						risco(m, SANGUE, peito(e), p.getPos().add(0, 1, 0), 0.9);
						ferir(p, e, d * 0.6);
					}
					p.heal(l.size() * 1.5f);
					som(m, "entity.vex.hurt", p.getPos(), 0.6, 1);
				});
			}
			case "sanguinario2" -> {
				ligar(p, "lua", 10);
				onda(m, SANGUE, pos, 9);
				som(m, "entity.ravager.roar", pos, 0.8, 1.5);
				Agenda.repetir(10, 20, i -> {
					if (aqui(p, m) && ligado(p, "lua")) roda(m, SANGUE, p.getPos(), 1, 6, i * 0.5, 1);
				});
			}
			case "sanguinario3" -> {
				List<LivingEntity> l = perto(p, 12);
				if (l.isEmpty()) return semAlvo(p);
				onda(m, SANGUE, pos, 13);
				som(m, "entity.wither.spawn", pos, 1.5, 1.5);
				for (LivingEntity e : l) {
					risco(m, SANGUE, peito(e), pos.add(0, 1, 0), 0.9);
					ferir(p, e, d * 4);
				}
				p.heal(p.getMaxHealth());
				efeito(p, StatusEffects.ABSORPTION, 20, 4);
			}
			// Invocador
			case "invocador0" -> {
				List<LivingEntity> l = naFrente(p, 20, 0.7);
				if (l.isEmpty()) return semAlvo(p);
				Agenda.repetir(5, l.size() >= 5 ? 3 : (int) Math.ceil(11.0 / l.size()), i -> {
					l.removeIf(e -> !vale(e));
					if (!l.isEmpty() && aqui(p, m)) lamina(p, m, l.get(i % l.size()), d * 0.7, p.getEyePos().add(i % 2 == 1 ? 0.8 : -0.8, 0.6, 0));
				});
			}
			case "invocador1" -> {
				som(m, "item.trident.riptide_1", pos, 1.2, 1);
				Agenda.repetir(80, 2, i -> {
					if (!aqui(p, m)) return;
					roda(m, VAZIO, p.getPos(), 2.8, 4, i * 0.32, 1);
					if (i % 5 == 0) for (LivingEntity e : perto(p, 4)) ferir(p, e, d * 0.35);
				});
			}
			case "invocador2" -> {
				onda(m, VAZIO, pos, 14);
				som(m, "entity.evoker.prepare_summon", pos, 0.8, 2);
				Agenda.repetir(20, 10, i -> {
					if (!aqui(p, m)) return;
					List<LivingEntity> l = monstros(p, 16);
					if (!l.isEmpty()) lamina(p, m, l.get(i % l.size()), d * 0.9, null);
				});
			}
			case "invocador3" -> {
				onda(m, VAZIO, pos, 16);
				som(m, "entity.evoker.prepare_summon", pos, 0.6, 3);
				Agenda.repetir(16, 10, i -> {
					if (!aqui(p, m)) return;
					roda(m, VAZIO, p.getPos(), 2, 4, i * 0.4, 2.6);
					List<LivingEntity> l = monstros(p, 20);
					for (int k = 0; k < Math.min(4, l.size()); k++) lamina(p, m, l.get((i * 4 + k) % l.size()), d * 0.6, null);
				});
			}
			default -> {
				if (qual.startsWith("lutador")) return Lutador.usar(qual.charAt(7) - '0', p, m, d);
				return qual.startsWith("arqueira") && Arqueira.usar(qual.charAt(8) - '0', p, m, d);
			}
		}
		return true;
	}

	public static void corte(ServerWorld m, Elemento c, Vec3d q, double g, double r) {
		risco(m, c, q.add(Math.cos(g) * r, 0.8, Math.sin(g) * r), q.add(-Math.cos(g) * r, -0.7, -Math.sin(g) * r), 0.6);
	}

	private static void explodir(PlayerEntity p, ServerWorld m, Vec3d pos, double d) {
		if (!aqui(p, m)) return;
		onda(m, ASTRAL, pos, 4);
		roda(m, ASTRAL, pos, 1.5, 8, 0, 0.6);
		som(m, "entity.firework_rocket.large_blast", pos, 1.3, 1.5);
		for (LivingEntity e : perto(m, pos, 3.5)) ferir(p, e, d);
	}

	static void lamina(PlayerEntity p, ServerWorld m, LivingEntity e, double d, Vec3d de) {
		if (!vale(e)) return;
		Vec3d c = peito(e);
		risco(m, VAZIO, de == null ? c.add(1, 5, 1) : de, c, 0.7);
		som(m, "item.trident.throw", c, 1.6, 0.7);
		ferir(p, e, d * Passivas.comando(Niveis.de(p)));
	}

	private static void salto(PlayerEntity p, ServerWorld m, double d, Vec3d f) {
		Combate.proteger(p, 5);
		saltar(p, f.x * 1.2, f.z * 1.2, 0.95);
		som(m, "entity.iron_golem.attack", p.getPos(), 0.7, 2);
		boolean[] caiu = {false};
		Agenda.repetir(80, 1, i -> {
			if (caiu[0] || i < 6 || !aqui(p, m) || !p.isOnGround() && !p.isTouchingWater()) return;
			caiu[0] = true;
			Vec3d q = p.getPos();
			onda(m, TERRA, q, 7);
			roda(m, TERRA, q, 3, 10, 0, 0.3);
			explosao(m, q.add(0, -1, 0));
			som(m, "item.mace.smash_ground_heavy", q, 0.9, 2);
			for (LivingEntity e : perto(p, 6)) {
				ferir(p, e, d * 1.6);
				empurrarDe(e, q, 0.6, 0.7);
			}
		});
	}

	/** A lâmina de luz cresce e avança 30 blocos em linha reta. */
	private static void excalibur(PlayerEntity p, ServerWorld m, double d, Vec3d f) {
		Vec3d o = p.getPos();
		som(m, "block.beacon.activate", o, 0.8, 3);
		Agenda.repetir(10, 1, i -> faisca(m, LUZ, o.add(f.x * 0.8, 1 + i * 0.7, f.z * 0.8)));
		for (int k = 0; k < 14; k++) {
			int i = k;
			Agenda.depois(12 + i, () -> {
				if (i == 0) som(m, "entity.warden.sonic_boom", o, 1.4, 3);
				Vec3d c = o.add(f.multiply(2 + i * 2));
				for (int s = -2; s <= 2; s += 2) for (double h : new double[]{0.5, 2.5}) faisca(m, LUZ, c.add(f.z * s, h, -f.x * s));
				if (i % 3 == 0) onda(m, LUZ, c, 4);
			});
		}
		Agenda.depois(14, () -> {
			if (!aqui(p, m)) return;
			for (LivingEntity e : perto(m, o, 32)) {
				double x = e.getX() - o.x, z = e.getZ() - o.z, reto = x * f.x + z * f.z;
				if (reto < -1 || reto > 30 || Math.abs(x * f.z - z * f.x) > 3.5 || Math.abs(e.getY() - o.y) > 6) continue;
				ferir(p, e, d * 8);
				empurrarDe(e, o, 1.5, 0.6);
			}
		});
	}
}
