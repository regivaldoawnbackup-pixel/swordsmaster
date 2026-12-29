package com.swordmasters.classe;

import com.swordmasters.Agenda;
import com.swordmasters.Combate;
import com.swordmasters.Mana;
import com.swordmasters.Util;
import com.swordmasters.monstro.Soldado;
import com.swordmasters.nivel.Ficha;
import com.swordmasters.nivel.Niveis;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageTypes;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static com.swordmasters.classe.Alvos.*;
import static com.swordmasters.classe.Classes.auge;
import static com.swordmasters.classe.Classes.passiva;
import static com.swordmasters.classe.Estados.*;
import static com.swordmasters.Elemento.*;
import static com.swordmasters.Util.*;

/** O que as classes e os monarcas fazem sozinhos durante a luta. */
public final class Passivas {
	private record Conta(int n, long ate) {}

	private static final Map<UUID, Conta> FURIA = new HashMap<>(), GARRAS = new HashMap<>();

	private Passivas() {}

	private static boolean golpeDeEspada(DamageSource f) {
		return !habilidade && f.isOf(DamageTypes.PLAYER_ATTACK) && f.getSource() == f.getAttacker();
	}

	// ---------- Dano causado ----------
	public static float danoCausado(PlayerEntity p, LivingEntity alvo, DamageSource fonte, float n) {
		Ficha f = Niveis.de(p);
		if (f.classe.isEmpty() && f.monarca.isEmpty()) return grupo(p, n);
		float parte = p.getHealth() / p.getMaxHealth();
		n = Talentos.danoCausado(p, f, alvo, fonte, Arqueira.danoCausado(p, f, alvo, fonte, Vocacao.danoCausado(p, f, alvo, grupo(p, n))));
		if (ligado(p, "lua")) n *= 1.3f;
		Conta c = FURIA.get(p.getUuid());
		if (c != null && c.ate > Agenda.agora() && passiva(f, "guerreiro", 0)) n *= 1 + (Talentos.tem(f, "brasa") ? 0.045f : 0.03f) * c.n * auge(f, "guerreiro");
		if (parte < 0.3f && passiva(f, "guerreiro", 1)) n *= 1 + 0.25f * auge(f, "guerreiro");
		if (passiva(f, "sanguinario", 1)) n *= 1 + 0.35f * (1 - parte) * auge(f, "sanguinario");
		boolean espada = golpeDeEspada(fonte);
		if (espada) {
			if (passiva(f, "assassino", 0) && pelasCostas(p, alvo)) n *= 1 + 0.4f * auge(f, "assassino");
			if (ligado(p, "veu")) {
				n *= 2.5f;
				desligar(p, "veu");
				p.removeStatusEffect(StatusEffects.INVISIBILITY);
			} else if (ligado(p, "sede")) {
				n *= 1 + auge(f, "assassino");
				desligar(p, "sede");
			}
		}
		if (ligado(p, "eterno")) n *= 1.5f;
		if (ligado(p, "cheia")) n *= 2;
		if (passiva(f, "crepusculo", 1) && (p.getWorld().getRegistryKey() != net.minecraft.world.World.OVERWORLD || noite(p))) n *= 1.25f;
		if (passiva(f, "inverno", 2) && alvo.hasStatusEffect(StatusEffects.SLOWNESS)) n *= 1.35f;
		if (passiva(f, "cinzas", 2) && alvo.isOnFire()) n *= 1.3f;
		c = GARRAS.get(p.getUuid());
		if (espada && c != null && c.n == 4 && passiva(f, "lua", 1)) n *= 2;
		if (alvo.timeUntilRegen <= 10) {
			float cura = Math.max(passiva(f, "sanguinario", 0) ? Math.min(4, n * 0.05f) * auge(f, "sanguinario") : 0, ligado(p, "lua") ? Math.min(10, n * 0.2f) : 0);
			if (ligado(p, "cheia")) cura = Math.max(cura, Math.min(6, n * 0.1f));
			if (cura > 0) {
				p.heal(cura);
				Talentos.sobrou(p, f);
			}
		}
		return n;
	}

	/** Bônus que os aliados também recebem. */
	private static float grupo(PlayerEntity p, float n) {
		if (ligado(p, "grito")) n *= 1.4f;
		return ligado(p, "uivo") ? n * 1.5f : n;
	}

	private static boolean noite(PlayerEntity p) {
		long h = p.getWorld().getTimeOfDay() % 24000;
		return h > 13000 && h < 23000;
	}

	private static boolean pelasCostas(PlayerEntity p, LivingEntity alvo) {
		Vec3d v = alvo.getPos().subtract(p.getPos()).multiply(1, 0, 1).normalize();
		return plana(alvo).dotProduct(v) > 0.4;
	}

	/** A cada golpe dado com a mão, antes de o dano ser calculado. */
	public static void acertar(PlayerEntity p, LivingEntity e) {
		Ficha f = Niveis.de(p);
		if (f.classe.isEmpty() && f.monarca.isEmpty() || e instanceof Soldado || p.getAttackCooldownProgress(0.5f) < 0.5f) return;
		Vocacao.acertar(p, f, e);
		if (passiva(f, "guerreiro", 0)) {
			Conta c = FURIA.get(p.getUuid());
			FURIA.put(p.getUuid(), new Conta(Math.min(10, c != null && c.ate > Agenda.agora() ? c.n + 1 : 1), Agenda.agora() + 100));
		}
		if (passiva(f, "lua", 1)) {
			Conta c = GARRAS.get(p.getUuid());
			GARRAS.put(p.getUuid(), new Conta(c != null && c.ate > Agenda.agora() ? c.n % 4 + 1 : 1, Agenda.agora() + 80));
		}
		if (e instanceof PlayerEntity) return;
		if (passiva(f, "inverno", 0)) efeito(e, StatusEffects.SLOWNESS, 3, 2);
		if (passiva(f, "cinzas", 0)) queimar(e, 5);
		if (passiva(f, "podridao", 0)) efeito(e, StatusEffects.WITHER, 4, 2);
		if (passiva(f, "tempestade", 0) && p.getRandom().nextFloat() < 0.25f && p.getWorld() instanceof ServerWorld m) {
			List<LivingEntity> l = perto(m, e.getPos(), 7);
			l.remove(e);
			for (LivingEntity q : primeiros(preferir(l), 3)) {
				risco(m, RAIO, peito(e), peito(q), 0.8);
				Alvos.ferir(p, q, Classes.dano(f) * 0.6);
			}
		}
	}

	// ---------- Dano recebido ----------
	/** Devolve false para cancelar o dano. */
	public static boolean podeFerir(PlayerEntity p, DamageSource fonte) {
		if (fonte.isIn(DamageTypeTags.BYPASSES_INVULNERABILITY)) return true;
		if (ligado(p, "intocavel")) return false;
		Ficha f = Niveis.de(p);
		if (passiva(f, "cinzas", 1) && fonte.isIn(DamageTypeTags.IS_FIRE)) return false;
		if (passiva(f, "tempestade", 1) && fonte.isIn(DamageTypeTags.IS_LIGHTNING)) return false;
		if (passiva(f, "podridao", 1) && (fonte.isOf(DamageTypes.WITHER) || fonte.isOf(DamageTypes.STARVE))) return false;
		if (fonte.getAttacker() != null && fonte.getAttacker() != p && passiva(f, "assassino", 1) && p.getRandom().nextFloat() < 0.15f * auge(f, "assassino")) {
			avisar(p, "esquiva");
			return false;
		}
		if (fonte.getAttacker() != null && fonte.getAttacker() != p && Vocacao.apara(p, f)) {
			avisar(p, "aparou");
			return false;
		}
		return true;
	}

	public static float danoRecebido(PlayerEntity p, DamageSource fonte, float n) {
		Ficha f = Niveis.de(p);
		n = Talentos.danoRecebido(p, f, fonte, Arqueira.danoRecebido(f, fonte, Vocacao.danoRecebido(p, f, n)));
		if (ligado(p, "fortaleza")) n *= 0.2f;
		if (ligado(p, "escudo")) n *= 0.4f;
		if (ligado(p, "cheia")) n *= 0.6f;
		if (passiva(f, "inverno", 1)) n *= 0.8f;
		if (passiva(f, "guardiao", 0)) n *= 1 - 0.15f * auge(f, "guardiao");
		if (p.getHealth() < p.getMaxHealth() * 0.3f && passiva(f, "guerreiro", 1)) n *= 1 - 0.2f * auge(f, "guerreiro");
		if (p.timeUntilRegen <= 10 && passiva(f, "arcano", 1)) {
			float absorve = Math.min(n * 0.3f * auge(f, "arcano"), Mana.de(p));
			n -= absorve;
			Mana.somar(p, -absorve);
		}
		return n;
	}

	/** Espinhos do Guardião: devolvem parte do golpe. */
	public static void aoSerFerido(LivingEntity vitima, DamageSource fonte, float base) {
		if (!(vitima instanceof PlayerEntity p) || !(fonte.getAttacker() instanceof LivingEntity a) || a == p || a instanceof PlayerEntity || fonte.isOf(DamageTypes.THORNS)) return;
		Ficha f = Niveis.de(p);
		Talentos.aoSerFerido(p, a, base);
		if (!passiva(f, "guardiao", 1)) return;
		float volta = Math.max(1, base * 0.3f * auge(f, "guardiao"));
		Agenda.depois(1, () -> {
			if (vale(p) && vale(a)) a.damage(p.getDamageSources().thorns(p), volta);
		});
	}

	/** Inabalável; false impede a morte. */
	public static boolean podeMorrer(PlayerEntity p, DamageSource fonte) {
		Ficha f = Niveis.de(p);
		if (!Talentos.podeMorrer(p, fonte)) return false;
		if (!passiva(f, "guardiao", 2) || ligado(p, "inabalavel") || fonte.isIn(DamageTypeTags.BYPASSES_INVULNERABILITY) || !(p.getWorld() instanceof ServerWorld m)) return true;
		ligar(p, "inabalavel", 180 / auge(f, "guardiao"));
		p.setHealth(p.getMaxHealth() * 0.4f);
		efeito(p, StatusEffects.RESISTANCE, 3, 2);
		onda(m, LUZ, p.getPos(), 6);
		som(m, "item.totem.use", p.getPos(), 1.2, 1);
		avisar(p, "inabalavel");
		return false;
	}

	// ---------- Derrotar ----------
	public static void aoDerrotar(PlayerEntity p, LivingEntity morto) {
		if (!vale(p) || !(morto.getWorld() instanceof ServerWorld m)) return;
		Ficha f = Niveis.de(p);
		Vocacao.aoDerrotar(p, f);
		Talentos.aoDerrotar(p, f, morto, m);
		if (passiva(f, "guerreiro", 2)) p.heal(p.getMaxHealth() * 0.15f * auge(f, "guerreiro"));
		if (passiva(f, "arcano", 2)) Mana.somar(p, 15 * auge(f, "arcano"));
		if (passiva(f, "sanguinario", 2)) efeito(p, StatusEffects.REGENERATION, 4 * auge(f, "sanguinario"), 2);
		if (passiva(f, "assassino", 2)) {
			ligar(p, "sede", 8);
			efeito(p, StatusEffects.SPEED, 5, 1);
		}
		Vec3d pos = morto.getPos();
		if (passiva(f, "crepusculo", 0) && morto instanceof Monster && p.getWorld() == m) Agenda.depois(10, () -> {
			if (aqui(p, m)) Monarcas.erguer(p, m, 1, pos.add(0, 0.2, 0));
		});
		if (passiva(f, "tempestade", 2)) {
			adiantar(p, 40);
			Combate.adiantarTudo(p, 40);
		}
		if (passiva(f, "podridao", 2)) Agenda.depois(6, () -> { // espera um instante para não encadear tudo no mesmo tick
			if (!vale(p)) return;
			onda(m, VENENO, pos, 5);
			for (LivingEntity e : primeiros(preferir(perto(m, pos, 5)), 8)) Alvos.ferir(p, e, Classes.dano(f) * 0.7);
		});
	}

	// ---------- Contínuas ----------
	public static void cuidar(PlayerEntity p, long tick) {
		Ficha f = Niveis.de(p);
		if (f.classe.isEmpty() && f.monarca.isEmpty() || !vale(p) || !(p.getWorld() instanceof ServerWorld m)) return;
		Vocacao.cuidar(p, f, m, tick);
		if (tick % 20 == 0) Talentos.cuidar(p, f, m, tick);
		Arqueira.cuidar(p, f, tick);
		if (tick % 60 == 0 && passiva(f, "invocador", 0) && !p.isSpectator())
			for (LivingEntity e : primeiros(monstros(p, 8), (passiva(f, "invocador", 2) ? Classes.graal(f) && f.classe.equals("invocador") ? 3 : 2 : 1) + (Talentos.tem(f, "fiel") ? 1 : 0)))
				Habilidades.lamina(p, m, e, Classes.dano(f) * 0.4 * auge(f, "invocador") * Vocacao.laminas(f), null);
		if (tick % 8 == 0 && Classes.graal(f) && !ligado(p, "veu") && !p.isSpectator())
			for (double g : new double[]{tick * 0.12, tick * 0.12 + Math.PI})
				m.spawnParticles(Util.po(LUZ, 0.6f), p.getX() + Math.cos(g) * 0.45, p.getY() + 2.4, p.getZ() + Math.sin(g) * 0.45, 1, 0, 0, 0, 0);
		if (tick % 20 != 0 || !Classes.venceu(f) || f.nivel < Classes.MONARCA) return;
		if (passiva(f, "lua", 0)) {
			boolean cheia = ligado(p, "cheia");
			efeitoOculto(p, StatusEffects.SPEED, 4, cheia ? 2 : 1);
			efeitoOculto(p, StatusEffects.JUMP_BOOST, 4, cheia ? 2 : 0);
		}
		if (passiva(f, "lua", 2) && p.getHealth() < p.getMaxHealth() / 2) p.heal(1.5f);
		if (passiva(f, "tempestade", 1)) efeitoOculto(p, StatusEffects.SPEED, 4, 1);
		if (passiva(f, "podridao", 1)) for (var id : List.of(StatusEffects.POISON, StatusEffects.WITHER, StatusEffects.HUNGER)) p.removeStatusEffect(id);
		if (!p.isSpectator() && !ligado(p, "veu")) roda(m, Classes.cor(f.monarca), p.getPos(), 0.7, 2, tick * 0.07, 0.2);
	}

	public static void esquecer(UUID id) {
		FURIA.remove(id);
		GARRAS.remove(id);
		Talentos.esquecer(id);
	}
}
