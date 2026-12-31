package com.swordmasters.classe;

import com.swordmasters.Agenda;
import com.swordmasters.Atordoar;
import com.swordmasters.Combate;
import com.swordmasters.Elemento;
import com.swordmasters.Mana;
import com.swordmasters.monstro.Monstro;
import com.swordmasters.nivel.Ficha;
import com.swordmasters.nivel.Niveis;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static com.swordmasters.Elemento.*;
import static com.swordmasters.Util.*;
import static com.swordmasters.classe.Alvos.*;
import static com.swordmasters.classe.Estados.*;

/** O Lutador: luvas nas duas mãos, sequências de três socos em que o último levanta, e as habilidades de quem briga de perto. */
public final class Lutador {
	public static final String CLASSE = "lutador", ARMA = "punhos_tigre";
	/** Quanto a sequência espera pelo próximo soco. */
	private static final int RITMO = 32, FOLEGO = 60, MAIOR = 10;
	/** O punho do dragão, ponto por ponto: visto de frente. */
	private static final String[] PUNHO = {".xxxxxxx.", "xxxxxxxxx", "x.x.x.x.x", "xxxxxxxxx", "xxxxxxxx.", ".xxxxxxx.", "..xxxxx.."};

	private record Conta(int n, long ate) {}

	private static final Map<UUID, Conta> SEQUENCIA = new HashMap<>(), SEGUIDOS = new HashMap<>();

	private Lutador() {}

	/** Vestem as duas mãos: o item fica na mão principal e os dois punhos batem. */
	public static boolean luva(Item i) {
		return i instanceof ArmaItem a && a.luva || i instanceof MagicoItem m && m.nome.equals(ARMA) || i instanceof ReliquiaItem r && r.luva();
	}

	private static int conta(Map<UUID, Conta> m, PlayerEntity p) {
		Conta c = m.get(p.getUuid());
		return c == null || c.ate <= Agenda.agora() ? 0 : c.n;
	}

	/** Golpes seguidos que contam para o Ritmo de Luta, e até quando. */
	static int[] seguidos(PlayerEntity p) {
		Conta c = SEGUIDOS.get(p.getUuid());
		return new int[]{conta(SEGUIDOS, p), c == null ? 0 : (int) (c.ate - Agenda.agora())};
	}

	public static void esquecer(UUID id) {
		SEQUENCIA.remove(id);
		SEGUIDOS.remove(id);
	}

	public static void limpar() {
		SEQUENCIA.clear();
		SEGUIDOS.clear();
	}

	// ---------- os golpes das luvas ----------
	/** Um soco acertou. O terceiro da sequência é o gancho: bate mais forte e tira o inimigo do chão. */
	static void soco(PlayerEntity p, ServerWorld m, LivingEntity alvo, Elemento c, double forca) {
		int n = conta(SEQUENCIA, p) % 3 + 1;
		SEQUENCIA.put(p.getUuid(), new Conta(n, Agenda.agora() + RITMO));
		faisca(m, c, peito(alvo));
		som(m, "entity.player.attack.knockback", alvo.getPos(), 1.5 + n * 0.1, 0.5);
		if (n < 3) return;
		Ficha f = Niveis.de(p);
		boolean chefe = com.swordmasters.equipamento.Bonus.chefe(alvo), nocaute = Classes.passiva(f, CLASSE, 2);
		double mais = forca * (Talentos.tem(f, "demolidor") ? 1.4 : 0.6);
		Agenda.depois(2, () -> {
			if (!aqui(p, m) || !vale(alvo)) return;
			anel(m, c.cor, alvo.getPos(), 2);
			som(m, "entity.player.attack.crit", alvo.getPos(), 0.7, 1);
			som(m, "item.mace.smash_air", alvo.getPos(), 1.2, 0.8);
			alvo.timeUntilRegen = 0;
			ferir(p, alvo, mais);
			if (!chefe) empurrar(alvo, 0, 0, 0.42);
			if (nocaute) {
				if (alvo instanceof Monstro x && x.especie.chefe()) x.abalar(0.04f);
				else if (!(alvo instanceof PlayerEntity)) Atordoar.aparado(alvo);
			}
		});
	}

	/** O botão direito das luvas: um passo fundo e um soco só, que joga longe. */
	static void avanco(PlayerEntity p, ServerWorld m, Elemento c, double forca) {
		Vec3d d = plana(p);
		saltar(p, d.x * 1.5, d.z * 1.5, 0.12);
		efeitoOculto(p, StatusEffects.RESISTANCE, 0.5, 2);
		som(m, "entity.player.attack.sweep", p.getPos(), 0.7, 1);
		boolean[] ja = {false};
		Agenda.repetir(8, 1, i -> {
			if (ja[0] || !aqui(p, m)) return;
			faisca(m, c, p.getPos().add(0, 1, 0));
			List<LivingEntity> l = perto(m, p.getPos().add(d), 2);
			if (l.isEmpty()) return;
			ja[0] = true;
			LivingEntity e = l.get(0);
			p.swingHand(Hand.MAIN_HAND, true);
			impacto(m, c, peito(e), 2.6);
			for (LivingEntity x : l) {
				x.timeUntilRegen = 0;
				ferir(p, x, forca * (x == e ? 1.7 : 0.7));
				empurrar(x, d.x * 1.6, d.z * 1.6, 0.3);
			}
			Arsenal.acertar(c == CAOS ? Magia.acaso(p) : c, p, e, forca * 0.5);
		});
	}

	private static void impacto(ServerWorld m, Elemento c, Vec3d q, double r) {
		onda(m, c, q.add(0, -0.9, 0), r);
		m.spawnParticles(net.minecraft.particle.ParticleTypes.EXPLOSION, q.x, q.y, q.z, 1, 0, 0, 0, 0);
		som(m, "entity.generic.explode", q, 1.6, 0.6);
		som(m, "entity.player.attack.strong", q, 0.6, 1);
	}

	// ---------- passivas ----------
	static float danoCausado(PlayerEntity p, Ficha f, LivingEntity alvo, float n) {
		if (Classes.passiva(f, CLASSE, 0)) n *= 1 + 0.04f * conta(SEGUIDOS, p) * Classes.auge(f, CLASSE);
		if (ligado(p, "tigre")) n *= 1.3f;
		if (Vocacao.e(f, "pugilista") && (!alvo.isOnGround() || Atordoar.tonto(alvo) || alvo.hasStatusEffect(StatusEffects.SLOWNESS))) n *= 1.25f;
		return n;
	}

	static float danoRecebido(PlayerEntity p, Ficha f, float n) {
		return Classes.passiva(f, CLASSE, 1) ? n * (1 - 0.12f * Classes.auge(f, CLASSE)) : n;
	}

	/** A cada golpe dado com a mão, antes do dano. */
	static void acertar(PlayerEntity p, Ficha f, LivingEntity e) {
		if (!(p.getWorld() instanceof ServerWorld m)) return;
		int n = Math.min(MAIOR, conta(SEGUIDOS, p) + 1);
		SEGUIDOS.put(p.getUuid(), new Conta(n, Agenda.agora() + FOLEGO));
		float parte = p.getHealth() / p.getMaxHealth();
		if ((parte < 0.4f && Classes.passiva(f, CLASSE, 3) || ligado(p, "tigre")) && !ligado(p, "folego")) {
			ligar(p, "folego", 0.35);
			p.heal(p.getMaxHealth() * 0.02f * Classes.auge(f, CLASSE));
		}
		if (Vocacao.e(f, "monge") && n % 5 == 0 && !ligado(p, "palma")) {
			ligar(p, "palma", 1);
			for (PlayerEntity q : aliados(p, 8)) {
				q.heal(q.getMaxHealth() * 0.05f);
				faisca(m, LUZ, q.getPos().add(0, 2.1, 0));
			}
			Mana.somar(p, f.manaMax() * 0.04f);
		}
		// o soco que sai em dobro
		if (Classes.passiva(f, CLASSE, 4) && p.getRandom().nextFloat() < 0.2f * Classes.auge(f, CLASSE)) {
			double d = p.getAttributeValue(EntityAttributes.GENERIC_ATTACK_DAMAGE) * 0.9;
			Agenda.depois(3, () -> {
				if (!aqui(p, m) || !vale(e) || e.squaredDistanceTo(p) > 42) return;
				faisca(m, RAIO, peito(e));
				som(m, "entity.player.attack.knockback", e.getPos(), 1.9, 0.7);
				e.timeUntilRegen = 0;
				ferir(p, e, d);
			});
		}
	}

	// ---------- as habilidades ----------
	static boolean usar(int i, PlayerEntity p, ServerWorld m, double d) {
		Vec3d pos = p.getPos(), f = plana(p);
		switch (i) {
			// doze socos em pouco mais de um segundo, em quem estiver na frente
			case 0 -> {
				if (naFrente(p, 5, 0.2).isEmpty()) return semAlvo(p);
				efeitoOculto(p, StatusEffects.RESISTANCE, 1.5, 1);
				Agenda.repetir(12, 2, k -> {
					if (!aqui(p, m)) return;
					if (k % 3 == 0) p.swingHand(k % 2 == 0 ? Hand.MAIN_HAND : Hand.OFF_HAND, true);
					Vec3d v = p.getRotationVector(), lado = new Vec3d(-v.z, 0, v.x).multiply(k % 2 == 0 ? 0.45 : -0.45), o = p.getEyePos().add(lado).add(0, -0.4 - p.getRandom().nextDouble() * 0.4, 0);
					risco(m, RAIO, o.add(v.multiply(0.8)), o.add(v.multiply(2.6)), 0.5);
					som(m, "entity.player.attack.knockback", p.getPos(), 1.3 + k * 0.05, 0.8);
					for (LivingEntity e : primeiros(naFrente(p, 5, 0.2), 4)) {
						e.timeUntilRegen = 0;
						ferir(p, e, d * 0.24);
						e.setVelocity(e.getVelocity().multiply(0.4));
					}
				});
				Agenda.depois(26, () -> {
					if (!aqui(p, m)) return;
					p.swingHand(Hand.MAIN_HAND, true);
					Vec3d v = plana(p);
					for (LivingEntity e : primeiros(naFrente(p, 5, 0.2), 4)) {
						e.timeUntilRegen = 0;
						ferir(p, e, d * 0.9);
						impacto(m, RAIO, peito(e), 2.2);
						empurrar(e, v.x * 1.5, v.z * 1.5, 0.35);
					}
				});
			}
			// salta e desce com o punho no chão
			case 1 -> {
				Combate.proteger(p, 5);
				saltar(p, f.x * 1.1, f.z * 1.1, 1.0);
				som(m, "entity.goat.long_jump", pos, 0.8, 2);
				boolean[] caiu = {false};
				Agenda.repetir(80, 1, k -> {
					if (caiu[0] || !aqui(p, m)) return;
					faisca(m, FOGO, p.getPos().add(0, 0.4, 0));
					if (k == 9 && !p.isOnGround()) saltar(p, f.x * 0.5, f.z * 0.5, -1.3);
					if (k < 6 || !p.isOnGround() && !p.isTouchingWater()) return;
					caiu[0] = true;
					Vec3d q = p.getPos();
					p.swingHand(Hand.MAIN_HAND, true);
					explosao(m, q.add(0, -1, 0));
					for (int r : new int[]{3, 6}) onda(m, r == 3 ? FOGO : TERRA, q, r);
					som(m, "item.mace.smash_ground_heavy", q, 0.7, 2);
					for (LivingEntity e : perto(p, 6)) {
						ferir(p, e, d * 1.9);
						empurrarDe(e, q, 0.4, 0.85);
					}
				});
			}
			// dez segundos de fúria: mais dano, mais rápido e cada soco cura
			case 2 -> {
				ligar(p, "tigre", 10);
				efeito(p, StatusEffects.HASTE, 10, 2);
				efeito(p, StatusEffects.SPEED, 10, 1);
				onda(m, RAIO, pos, 7);
				som(m, "entity.ravager.roar", pos, 1.2, 2);
				for (LivingEntity e : perto(p, 6)) empurrarDe(e, pos, 0.8, 0.2);
				Agenda.repetir(20, 10, k -> {
					if (aqui(p, m) && ligado(p, "tigre")) roda(m, k % 2 == 0 ? RAIO : FOGO, p.getPos(), 0.9, 6, k * 0.5, 0.3 + k % 4 * 0.4);
				});
			}
			case 3 -> dragao(p, m, d, f);
			// o gancho que levanta, e a pancada que traz de volta ao chão
			case 4 -> {
				List<LivingEntity> l = primeiros(naFrente(p, 4.5, 0.2), 5);
				if (l.isEmpty()) return semAlvo(p);
				p.swingHand(Hand.MAIN_HAND, true);
				Combate.proteger(p, 3);
				saltar(p, f.x * 0.25, f.z * 0.25, 0.62);
				som(m, "entity.breeze.jump", pos, 0.9, 2);
				for (LivingEntity e : l) {
					ferir(p, e, d * 1.2);
					risco(m, RAIO, e.getPos(), e.getPos().add(0, 4, 0), 0.35);
					if (!com.swordmasters.equipamento.Bonus.chefe(e)) empurrar(e, 0, 0, 0.95);
				}
				Agenda.depois(13, () -> {
					if (!aqui(p, m)) return;
					p.swingHand(Hand.MAIN_HAND, true);
					for (LivingEntity e : l) if (vale(e) && e.getWorld() == m && e.squaredDistanceTo(p) < 64) {
						e.timeUntilRegen = 0;
						ferir(p, e, d * 1.1);
						if (!com.swordmasters.equipamento.Bonus.chefe(e)) empurrar(e, f.x * 0.3, f.z * 0.3, -1.2);
						impacto(m, FOGO, peito(e), 2.4);
						efeito(e, StatusEffects.SLOWNESS, 2, 3);
					}
				});
			}
			// puxa um inimigo pelo ar e o arremessa nos outros; com chefe, quem vai é você
			case 5 -> {
				LivingEntity e = alvo(p, 14, 0.75);
				if (e == null) return semAlvo(p);
				boolean chefe = com.swordmasters.equipamento.Bonus.chefe(e);
				risco(m, RAIO, p.getEyePos().add(0, -0.4, 0), peito(e), 0.5);
				som(m, "item.trident.riptide_1", pos, 1.4, 1.2);
				Vec3d v = e.getPos().subtract(pos);
				double k = Math.min(2.2, v.horizontalLength() * 0.22);
				Vec3d r = v.multiply(1, 0, 1).normalize().multiply(k);
				if (chefe) saltar(p, r.x, r.z, 0.25);
				else empurrar(e, -r.x, -r.z, 0.3);
				ligar(p, "intocavel", 0.8);
				Agenda.depois(9, () -> {
					if (!aqui(p, m) || !vale(e) || e.getWorld() != m || e.squaredDistanceTo(p) > 60) return;
					p.swingHand(Hand.MAIN_HAND, true);
					Vec3d w = plana(p);
					impacto(m, RAIO, peito(e), 2.5);
					e.timeUntilRegen = 0;
					ferir(p, e, d * 2);
					if (chefe) {
						if (e instanceof Monstro x) x.abalar(0.08f);
						return;
					}
					empurrar(e, w.x * 2.4, w.z * 2.4, 0.35);
					Set<LivingEntity> ja = new HashSet<>(Set.of(e));
					Agenda.repetir(12, 1, t -> {
						if (!aqui(p, m) || !vale(e)) return;
						faisca(m, RAIO, peito(e));
						for (LivingEntity q : perto(m, e.getPos(), 2)) if (ja.add(q)) {
							ferir(p, q, d * 1.4);
							empurrarDe(q, e.getPos(), 0.7, 0.4);
						}
					});
				});
			}
			default -> {
				return false;
			}
		}
		return true;
	}

	/** O Punho do Dragão: junta força e solta um punho dourado do tamanho de uma casa, que avança 28 blocos. */
	private static void dragao(PlayerEntity p, ServerWorld m, double d, Vec3d f) {
		Vec3d o = p.getPos();
		ligar(p, "intocavel", 1.2);
		som(m, "block.beacon.activate", o, 1.3, 3);
		som(m, "entity.ender_dragon.growl", o, 1.5, 1.5);
		Agenda.repetir(7, 2, i -> roda(m, i % 2 == 0 ? RAIO : FOGO, p.getPos(), 3.2 - i * 0.4, 14, i * 0.4, 0.4 + i * 0.15));
		Vec3d lado = new Vec3d(-f.z, 0, f.x);
		Set<LivingEntity> ja = new HashSet<>();
		Agenda.depois(14, () -> {
			if (!aqui(p, m)) return;
			p.swingHand(Hand.MAIN_HAND, true);
			som(m, "entity.warden.sonic_boom", o, 1.2, 3);
			explosao(m, o.add(f.multiply(2)));
			Agenda.repetir(14, 1, i -> {
				if (!aqui(p, m)) return;
				Vec3d c = o.add(f.multiply(2 + i * 2)).add(0, 2, 0);
				for (int y = 0; y < PUNHO.length; y++) for (int x = 0; x < PUNHO[y].length(); x++) if (PUNHO[y].charAt(x) == 'x' && (x + y + i) % 2 == 0) {
					Vec3d q = c.add(lado.multiply((x - 4) * 0.5)).add(0, (3 - y) * 0.5, 0);
					m.spawnParticles(po(y == 2 ? FOGO : RAIO, 1.7f), q.x, q.y, q.z, 1, 0.05, 0.05, 0.05, 0);
				}
				if (i % 4 == 0) onda(m, RAIO, c.add(0, -2, 0), 4);
				for (LivingEntity e : perto(m, c.add(0, -1.5, 0), 3.6)) if (ja.add(e)) {
					e.timeUntilRegen = 0;
					ferir(p, e, d * 8);
					impacto(m, FOGO, peito(e), 3);
					empurrar(e, f.x * 2, f.z * 2, 0.6);
				}
			});
		});
	}

	// ---------- arma da classe ----------
	/** Garra do Tigre: três rasgos à frente. */
	static boolean garra(PlayerEntity p, ServerWorld m, double d) {
		Vec3d f = plana(p), o = p.getPos().add(f.multiply(2.2)).add(0, 1.1, 0), lado = new Vec3d(-f.z, 0, f.x);
		p.swingHand(Hand.MAIN_HAND, true);
		som(m, "entity.player.attack.sweep", o, 0.8, 1.5);
		for (int k = -1; k <= 1; k++) {
			Vec3d c = o.add(lado.multiply(k * 0.7));
			risco(m, k == 0 ? RAIO : FOGO, c.add(lado.multiply(0.8)).add(0, 1.2, 0), c.subtract(lado.multiply(0.8)).add(0, -0.9, 0), 0.2);
		}
		for (LivingEntity e : naFrente(p, 5, 0.3)) {
			ferir(p, e, d * 1.1);
			Agenda.repetir(3, 12, i -> {
				if (!aqui(p, m) || !vale(e)) return;
				faisca(m, SANGUE, peito(e));
				e.timeUntilRegen = 0;
				ferir(p, e, d * 0.2);
			});
		}
		return true;
	}

	/** Bote do Tigre: pula de inimigo em inimigo, um soco em cada. */
	static boolean bote(PlayerEntity p, ServerWorld m, double d) {
		List<LivingEntity> l = primeiros(preferir(perto(p, 11)), 5);
		if (l.isEmpty()) return semAlvo(p);
		ligar(p, "intocavel", l.size() * 0.35 + 0.5);
		Combate.proteger(p, 4);
		for (int k = 0; k < l.size(); k++) {
			LivingEntity e = l.get(k);
			Agenda.depois(1 + k * 7, () -> {
				if (!aqui(p, m) || !vale(e) || e.getWorld() != m) return;
				Vec3d de = p.getPos().add(0, 1, 0);
				if (e.distanceTo(p) > 2.5 && atras(p, m, e, "sem_espaco")) risco(m, RAIO, de, peito(e), 0.6);
				p.swingHand(Hand.MAIN_HAND, true);
				impacto(m, RAIO, peito(e), 2);
				e.timeUntilRegen = 0;
				ferir(p, e, d * 1.5);
			});
		}
		return true;
	}

	// ---------- vocações ----------
	/** Monge: mil palmas de luz por cinco segundos, que ferem e curam. */
	static boolean palmas(PlayerEntity p, ServerWorld m, double d) {
		som(m, "block.bell.resonate", p.getPos(), 1.2, 3);
		com.swordmasters.rede.Simbolos.lancar(p, LUZ, "voc_monge", 5);
		Agenda.repetir(25, 4, i -> {
			if (!aqui(p, m)) return;
			Vec3d o = p.getPos();
			for (int k = 0; k < 6; k++) {
				double g = i * 0.6 + k * 1.047, r = 1.4 + i % 5 * 1.1;
				Vec3d v = new Vec3d(Math.cos(g), 0, Math.sin(g));
				risco(m, k % 2 == 0 ? LUZ : RAIO, o.add(v.multiply(r)).add(0, 1.2, 0), o.add(v.multiply(r + 0.9)).add(0, 1.2, 0), 0.3);
			}
			if (i % 2 == 0) som(m, "entity.player.attack.knockback", o, 1.5 + i % 4 * 0.12, 0.7);
			for (LivingEntity e : perto(p, 6)) {
				e.timeUntilRegen = 0;
				ferir(p, e, d * 0.32);
				if (i % 5 == 4) empurrarDe(e, o, 0.5, 0.2);
			}
			if (i % 5 == 0) for (PlayerEntity q : aliados(p, 8)) q.heal(q.getMaxHealth() * 0.05f);
		});
		return true;
	}

	/** Pugilista: um soco só, com tudo. */
	static boolean absoluto(PlayerEntity p, ServerWorld m, double d) {
		LivingEntity e = alvo(p, 12, 0.75);
		if (e == null) return semAlvo(p);
		ligar(p, "intocavel", 1.6);
		som(m, "entity.warden.heartbeat", p.getPos(), 1, 3);
		Agenda.repetir(9, 2, i -> {
			if (aqui(p, m)) roda(m, FOGO, p.getPos(), 2.4 - i * 0.22, 10, i * 0.5, 0.8);
		});
		Agenda.depois(18, () -> {
			if (!aqui(p, m) || !vale(e) || e.getWorld() != m) return;
			if (e.distanceTo(p) > 3 && !atras(p, m, e, "sem_espaco")) return;
			Vec3d w = e.getPos().subtract(p.getPos()).multiply(1, 0, 1).normalize();
			p.swingHand(Hand.MAIN_HAND, true);
			for (int r : new int[]{2, 4, 7}) onda(m, FOGO, e.getPos(), r);
			explosao(m, e.getPos());
			som(m, "entity.warden.sonic_boom", e.getPos(), 0.8, 3);
			e.timeUntilRegen = 0;
			ferir(p, e, d * 9);
			if (e instanceof Monstro x && x.especie.chefe()) x.abalar(0.15f);
			else {
				empurrar(e, w.x * 3, w.z * 3, 0.7);
				if (!(e instanceof PlayerEntity)) Atordoar.aparado(e);
			}
			for (LivingEntity q : perto(m, e.getPos(), 5)) if (q != e) {
				ferir(p, q, d * 2);
				empurrarDe(q, e.getPos(), 1.2, 0.5);
			}
		});
		return true;
	}

	// ---------- combos ----------
	static void aereo(PlayerEntity p, ServerWorld m, double d) {
		List<LivingEntity> l = primeiros(preferir(perto(p, 9)), 6);
		for (int k = 0; k < 6 && !l.isEmpty(); k++) {
			LivingEntity e = l.get(k % l.size());
			Agenda.depois(1 + k * 3, () -> {
				if (!aqui(p, m) || !vale(e)) return;
				impacto(m, k(e), peito(e), 2);
				e.timeUntilRegen = 0;
				ferir(p, e, d * 0.8);
				if (!com.swordmasters.equipamento.Bonus.chefe(e)) empurrar(e, 0, 0, 0.45);
			});
		}
	}

	private static Elemento k(LivingEntity e) {
		return e.getId() % 2 == 0 ? RAIO : FOGO;
	}
}
