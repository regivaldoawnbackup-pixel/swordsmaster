package com.swordmasters.classe;

import com.swordmasters.Agenda;
import com.swordmasters.Elemento;
import com.swordmasters.Mana;
import com.swordmasters.equipamento.Bonus;
import com.swordmasters.nivel.Ficha;
import com.swordmasters.nivel.Missoes;
import com.swordmasters.nivel.Niveis;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.item.BowItem;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static com.swordmasters.classe.Alvos.*;
import static com.swordmasters.classe.Estados.*;
import static com.swordmasters.Elemento.*;
import static com.swordmasters.Util.*;

/** A sétima classe: flechas, marca e distância. As habilidades não pedem arco na mão. */
public final class Arqueira {
	private record Marca(UUID dono, long ate) {}

	private static final Map<UUID, Marca> MARCAS = new HashMap<>();
	private static final int MANA_TIRO = 3;
	/** O dano que está saindo já levou todos os bônus. */
	public static boolean seco;

	private Arqueira() {}

	// ---------- marca ----------
	private static void marcar(PlayerEntity p, LivingEntity e, int seg) {
		MARCAS.put(e.getUuid(), new Marca(p.getUuid(), Agenda.agora() + seg * 20L));
		efeito(e, StatusEffects.GLOWING, seg, 0);
	}

	static boolean marcado(PlayerEntity p, LivingEntity e) {
		Marca m = MARCAS.get(e.getUuid());
		return m != null && m.dono.equals(p.getUuid()) && m.ate > Agenda.agora();
	}

	public static void limpar() {
		MARCAS.clear();
	}

	// ---------- flechas ----------
	/** Uma flecha só para os olhos: o dano já saiu pela habilidade. */
	static void mostrar(PlayerEntity p, ServerWorld m, Vec3d de, Vec3d vai, double veloz, int vida) {
		FlechaElemental f = new FlechaElemental(FlechaElemental.TIPO, m);
		f.enfeite(p, VENTO, vida);
		f.setPosition(de.x, de.y, de.z);
		f.setVelocity(vai.x, vai.y, vai.z, (float) veloz, 0);
		m.spawnEntity(f);
	}

	private static Vec3d olhos(PlayerEntity p) {
		return p.getEyePos().add(0, -0.25, 0);
	}

	private static void tiro(PlayerEntity p, ServerWorld m, LivingEntity e, double d) {
		if (!vale(e)) return;
		Vec3d o = olhos(p), c = peito(e);
		mostrar(p, m, o, c.subtract(o), 3, 14);
		e.timeUntilRegen = 0;
		ferir(p, e, d);
	}

	/** O tiro do Arco do Vendaval: não gasta flecha, só um pouco de mana; sem mana, sai mais fraco. */
	static void atirar(PlayerEntity p, ServerWorld m, ItemStack s, MagicoItem x, float puxou) {
		Ficha f = Niveis.de(p);
		int custo = p.isCreative() ? 0 : (int) Math.ceil(MANA_TIRO * f.fatorCusto());
		boolean tem = Mana.de(p) >= custo;
		if (tem) Mana.somar(p, -custo);
		double d = Magia.danoDaArma(f, x) * 0.75 * puxou * (tem ? 1 : 0.5);
		FlechaElemental a = new FlechaElemental(m, p, new ItemStack(net.minecraft.item.Items.ARROW), s, VENTO);
		float v = 3.4f * puxou * Porte.solta(p);
		a.setVelocity(p, p.getPitch(), p.getYaw(), 0, v, 0.4f);
		a.setDamage(d / Math.max(0.5, a.getVelocity().length()));
		a.pickupType = PersistentProjectileEntity.PickupPermission.CREATIVE_ONLY; // não vira flecha de graça
		m.spawnEntity(a);
		som(m, "entity.arrow.shoot", p.getPos(), 0.9 + puxou * 0.4, 1);
		if (puxou >= 1) som(m, "entity.breeze.shoot", p.getPos(), 1.4, 0.5);
		Missoes.anotar(p, "arma_classe");
	}

	/** Pela tecla do poder: um tiro rápido, sem puxar tudo. */
	public static void rapido(PlayerEntity p, ServerWorld m, ItemStack s, MagicoItem x) {
		if (falta(p, "r:vendaval") > 0) return;
		ligar(p, "r:vendaval", 0.6);
		atirar(p, m, s, x, 0.6f);
	}

	static float puxada(int ticks) {
		return BowItem.getPullProgress(ticks);
	}

	// ---------- passivas ----------
	static float danoCausado(PlayerEntity p, Ficha f, LivingEntity alvo, DamageSource fonte, float n) {
		float dela = f.rende(com.swordmasters.nivel.Hab.FLECHA);
		if (!Classes.tem(f, "arqueira") && f.bonus("flecha") == 0 && dela == 0) return n;
		boolean flecha = fonte.getSource() instanceof PersistentProjectileEntity;
		if (flecha) n *= 1 + (f.bonus("flecha") + dela) / 100;
		if (flecha && Classes.passiva(f, "arqueira", 3) && alvo.getHealth() >= alvo.getMaxHealth()) n *= 1 + 0.5f * Classes.auge(f, "arqueira");
		if (flecha && Classes.passiva(f, "arqueira", 4)) n *= 1 + 0.04f * Passivas.sequencia(p) * Classes.auge(f, "arqueira");
		if (flecha && Classes.passiva(f, "arqueira", 0)) n *= 1 + 0.2f * Classes.auge(f, "arqueira");
		if (marcado(p, alvo)) n *= 1.3f;
		if (Vocacao.e(f, "atiradora")) n *= 1 + (float) Math.max(0, Math.min(0.5, (alvo.distanceTo(p) - 8) * 0.025));
		if (Vocacao.e(f, "cacadora") && (marcado(p, alvo) || alvo.hasStatusEffect(StatusEffects.SLOWNESS))) n *= 1.25f;
		if (flecha && Classes.passiva(f, "arqueira", 2) && p.getRandom().nextFloat() < 0.25f * Classes.auge(f, "arqueira") && p.getWorld() instanceof ServerWorld m) {
			float metade = n * 0.5f;
			Agenda.depois(4, () -> {
				if (aqui(p, m) && vale(alvo) && alvo.getWorld() == m) {
					alvo.timeUntilRegen = 0;
					Vec3d o = olhos(p);
					mostrar(p, m, o, peito(alvo).subtract(o), 3.4, 14);
					ferirSeco(p, alvo, metade);
				}
			});
		}
		return n;
	}

	/** Dano já calculado: não passa de novo pelos bônus. */
	private static void ferirSeco(PlayerEntity p, LivingEntity e, float n) {
		seco = true;
		try {
			e.damage(p.getDamageSources().playerAttack(p), n);
		} finally {
			seco = false;
		}
	}

	static float danoRecebido(Ficha f, DamageSource fonte, float n) {
		return fonte.isIn(DamageTypeTags.IS_FALL) && Classes.passiva(f, "arqueira", 1) ? n * 0.5f : n;
	}

	static void cuidar(PlayerEntity p, Ficha f, long tick) {
		if (tick % 20 == 0 && Classes.passiva(f, "arqueira", 1) && !p.isSpectator()) efeitoOculto(p, StatusEffects.SPEED, 2, 0);
	}

	// ---------- habilidades ----------
	static boolean usar(int i, PlayerEntity p, ServerWorld m, double d) {
		Vec3d pos = p.getPos(), f = plana(p);
		switch (i) {
			// uma flecha que atravessa tudo em linha reta
			case 0 -> {
				Vec3d o = olhos(p), v = p.getRotationVector();
				double fim = livre(p, o, v, 34);
				som(m, "item.crossbow.shoot", pos, 0.7, 2);
				som(m, "entity.breeze.shoot", pos, 1.2, 1);
				for (int k = -1; k <= 1; k++) mostrar(p, m, o.add(v.multiply(0.8)).add(0, k * 0.12, 0), v, 3.6, 10);
				risco(m, VENTO, o.add(v.multiply(1.2)), o.add(v.multiply(fim)), 0.7);
				for (LivingEntity e : linha(p, o, v, fim, 1.5)) {
					ferir(p, e, d * 2.2);
					roda(m, VENTO, peito(e).add(0, -0.5, 0), 0.8, 8, 0, 0.5);
				}
			}
			// salta para trás e solta um leque de flechas
			case 1 -> {
				ligar(p, "intocavel", 0.8);
				empurrar(p, -f.x * 1.25, -f.z * 1.25, 0.5);
				p.velocityModified = true;
				onda(m, VENTO, pos, 3);
				som(m, "entity.breeze.jump", pos, 1.1, 2);
				Vec3d o = olhos(p);
				for (int k = -3; k <= 3; k++) mostrar(p, m, o, f.rotateY(k * 0.16f).add(0, 0.02, 0), 2.6, 12);
				for (LivingEntity e : naFrente(p, 16, 0.75)) {
					ferir(p, e, d * 1.4);
					efeito(e, StatusEffects.SLOWNESS, 3, 1);
				}
			}
			// marca até seis: brilham através das paredes e recebem mais dano dela
			case 2 -> {
				List<LivingEntity> l = primeiros(naFrente(p, 32, 0.5), 6);
				if (l.isEmpty()) return semAlvo(p);
				som(m, "item.spyglass.use", pos, 0.8, 2);
				som(m, "entity.ender_eye.launch", pos, 1.6, 1);
				for (LivingEntity e : l) {
					marcar(p, e, 12);
					ferir(p, e, d * 0.6);
					roda(m, VENTO, e.getPos(), 1.1, 12, 0, e.getHeight() + 0.4);
				}
			}
			// a suprema: quatro segundos de flechas caindo onde ela mira
			case 3 -> {
				Vec3d c = ponto(p, 32);
				com.swordmasters.rede.Simbolos.mostrar(m, c, VENTO, "hc_arqueira_3", 8);
				som(m, "event.raid.horn", pos, 1.5, 2);
				for (int k = 0; k < 6; k++) mostrar(p, m, olhos(p), new Vec3d(f.x * 0.3 + (k - 2.5) * 0.06, 1, f.z * 0.3), 2.6, 9);
				Agenda.depois(14, () -> Agenda.repetir(20, 4, n -> {
					if (!aqui(p, m)) return;
					chuva(p, m, c, 8, 6);
					som(m, "entity.arrow.hit", c, 0.8 + n % 4 * 0.1, 1.4);
					for (LivingEntity e : perto(m, c, 8.5)) {
						e.timeUntilRegen = 0;
						ferir(p, e, d * 0.45);
					}
				}));
			}
			// oito flechas que procuram os inimigos à frente
			case 4 -> {
				List<LivingEntity> l = naFrente(p, 26, 0.5);
				if (l.isEmpty()) return semAlvo(p);
				Agenda.repetir(8, 2, n -> {
					l.removeIf(e -> !vale(e));
					if (l.isEmpty() || !aqui(p, m)) return;
					som(m, "entity.arrow.shoot", p.getPos(), 1.3 + n * 0.05, 0.8);
					tiro(p, m, l.get(n % l.size()), d * 0.5);
				});
			}
			// três armadilhas no chão, por quinze segundos
			case 5 -> {
				Vec3d c = ponto(p, 18);
				som(m, "block.tripwire.attach", c, 0.8, 2);
				List<Vec3d> l = new ArrayList<>();
				for (int k = 0; k < 3; k++) l.add(c.add(Math.cos(k * 2.094) * 2.2, 0, Math.sin(k * 2.094) * 2.2));
				l.add(c);
				Agenda.repetir(75, 4, n -> {
					if (l.isEmpty() || !aqui(p, m)) return;
					l.removeIf(q -> {
						if (n % 3 == 0) roda(m, TERRA, q, 1.1, 8, n * 0.1, 0.1);
						List<LivingEntity> v = perto(m, q, 1.9);
						if (v.isEmpty()) return false;
						som(m, "entity.evoker_fangs.attack", q, 0.8, 1.5);
						for (int g = 0; g < 8; g++) risco(m, TERRA, q.add(Math.cos(g * 0.785) * 1.3, 0.1, Math.sin(g * 0.785) * 1.3), q.add(Math.cos(g * 0.785) * 0.3, 1.5, Math.sin(g * 0.785) * 0.3), 0.4);
						for (LivingEntity e : v) {
							e.timeUntilRegen = 0;
							ferir(p, e, d * 1.3);
							efeito(e, StatusEffects.SLOWNESS, 4, Bonus.chefe(e) ? 1 : 6);
						}
						return true;
					});
				});
			}
			default -> {
				return false;
			}
		}
		return true;
	}

	/** Quem está a menos de tanto da linha do tiro. */
	private static List<LivingEntity> linha(PlayerEntity p, Vec3d o, Vec3d v, double fim, double raio) {
		List<LivingEntity> l = perto(p, fim + 2);
		l.removeIf(e -> {
			Vec3d q = peito(e).subtract(o);
			double k = q.dotProduct(v);
			return k < 0 || k > fim + 1 || q.subtract(v.multiply(k)).length() > raio + e.getWidth() / 2;
		});
		return l;
	}

	private static void chuva(PlayerEntity p, ServerWorld m, Vec3d c, double raio, int n) {
		for (int k = 0; k < n; k++) {
			double g = p.getRandom().nextDouble() * 6.283, r = Math.sqrt(p.getRandom().nextDouble()) * raio;
			mostrar(p, m, c.add(Math.cos(g) * r - 1.5, 15, Math.sin(g) * r), new Vec3d(0.1, -1, 0), 2.6, 22);
		}
	}

	// ---------- vocações e combos ----------
	/** Um segundo mirando, e um feixe que atravessa o mundo. */
	static boolean celeste(PlayerEntity p, ServerWorld m, double d) {
		som(m, "block.beacon.power_select", p.getPos(), 1.6, 2);
		efeitoOculto(p, StatusEffects.SLOWNESS, 1.2, 2);
		Agenda.repetir(10, 2, i -> {
			if (aqui(p, m)) roda(m, LUZ, olhos(p).add(p.getRotationVector().multiply(1.4)).add(0, -0.3, 0), 1.3 - i * 0.11, 8, i * 0.5, 0.3);
		});
		Agenda.depois(21, () -> {
			if (!aqui(p, m)) return;
			Vec3d o = olhos(p), v = p.getRotationVector();
			double fim = livre(p, o, v, 70);
			som(m, "entity.warden.sonic_boom", p.getPos(), 1.6, 2);
			som(m, "item.trident.thunder", p.getPos(), 1.7, 1);
			risco(m, LUZ, o.add(v), o.add(v.multiply(fim)), 0.45);
			risco(m, VENTO, o.add(v).add(0, 0.25, 0), o.add(v.multiply(fim)), 0.8);
			mostrar(p, m, o.add(v), v, 4, 18);
			for (LivingEntity e : linha(p, o, v, fim, 2)) {
				e.timeUntilRegen = 0;
				ferir(p, e, d * 5.5);
				onda(m, LUZ, e.getPos(), 3);
				empurrar(e, v.x * 1.2, v.z * 1.2, 0.35);
			}
			empurrar(p, -v.x * 0.5, -v.z * 0.5, 0.1);
			p.velocityModified = true;
		});
		return true;
	}

	/** Falcões de vento mergulham nos inimigos por seis segundos. */
	static boolean revoada(PlayerEntity p, ServerWorld m, double d) {
		som(m, "entity.parrot.fly", p.getPos(), 0.6, 3);
		som(m, "entity.phantom.swoop", p.getPos(), 1.5, 2);
		Agenda.repetir(24, 5, i -> {
			if (!aqui(p, m)) return;
			Vec3d o = p.getPos();
			// o bando gira no alto
			for (int k = 0; k < 6; k++) {
				double g = i * 0.35 + k * 1.047, r = 3.4;
				Vec3d q = o.add(Math.cos(g) * r, 4.2 + Math.sin(i * 0.5 + k) * 0.5, Math.sin(g) * r), asa = new Vec3d(Math.cos(g), 0.25, Math.sin(g)).multiply(0.55);
				risco(m, VENTO, q.subtract(asa.x, -asa.y, asa.z), q, 0.3);
				risco(m, VENTO, q, q.add(asa), 0.3);
			}
			List<LivingEntity> l = preferir(perto(p, 16));
			for (LivingEntity e : primeiros(l, 3)) {
				Vec3d c = peito(e);
				risco(m, VENTO, c.add(o.x - c.x, 0, o.z - c.z).multiply(0.3).add(c.multiply(0.7)).add(0, 4, 0), c, 0.5);
				if (i % 4 == 0) marcar(p, e, 4);
				e.timeUntilRegen = 0;
				ferir(p, e, d * 0.18);
			}
			if (i % 4 == 0) som(m, "entity.phantom.bite", o, 1.6, 1);
		});
		return true;
	}

	/** Combos: Alvo Perfeito estoura as marcas; Ventania solta flechas para todos os lados. */
	static void combo(boolean alvo, PlayerEntity p, ServerWorld m, double d) {
		if (alvo) {
			Set<LivingEntity> l = new HashSet<>(perto(p, 34));
			l.removeIf(e -> !marcado(p, e));
			LivingEntity mira = l.isEmpty() ? alvo(p, 34, 0.7) : null;
			if (mira != null) l.add(mira); // sem marca viva, vale quem estiver na mira
			for (LivingEntity e : l) {
				MARCAS.remove(e.getUuid());
				e.timeUntilRegen = 0;
				ferir(p, e, d * 2.4);
				onda(m, VENTO, e.getPos(), 3);
			}
			som(m, "entity.firework_rocket.large_blast", p.getPos(), 1.2, 2);
			return;
		}
		Vec3d o = olhos(p);
		for (int k = 0; k < 18; k++) mostrar(p, m, o, new Vec3d(Math.cos(k * 0.349), 0.05, Math.sin(k * 0.349)), 2.2, 12);
		som(m, "entity.breeze.wind_burst", p.getPos(), 1, 2);
		for (LivingEntity e : perto(p, 13)) {
			e.timeUntilRegen = 0;
			ferir(p, e, d * 1.8);
			empurrarDe(e, p.getPos(), 0.8, 0.35);
		}
	}

	static void aoDerrotar(PlayerEntity p, Ficha f) {
		if (!Vocacao.e(f, "cacadora")) return;
		efeito(p, StatusEffects.SPEED, 6, 1);
		adiantar(p, 40);
	}

	/** O golpe forte do arco: três flechas de vento que perseguem. */
	static boolean rajada(PlayerEntity p, ServerWorld m, double d) {
		List<LivingEntity> l = naFrente(p, 28, 0.5);
		if (l.isEmpty()) return semAlvo(p);
		som(m, "entity.breeze.shoot", p.getPos(), 0.9, 2);
		Vec3d f = plana(p), lado = new Vec3d(-f.z, 0, f.x);
		for (int k = 0; k < 3; k++) {
			LivingEntity e = l.get(k % l.size());
			perseguir(p, m, e, VENTO, olhos(p).add(lado.multiply((k - 1) * 1.2)).add(0, 0.5, 0), (q, onde) -> {
				if (q == null) return;
				q.timeUntilRegen = 0;
				ferir(p, q, d * 1.1);
				empurrar(q, 0, 0, 0.45);
				roda(m, VENTO, onde.add(0, -0.8, 0), 1.2, 8, 0, 0.6);
			});
		}
		return true;
	}
}
