package com.swordmasters.classe;

import com.swordmasters.Agenda;
import com.swordmasters.Combate;
import com.swordmasters.Mana;
import com.swordmasters.Util;
import com.swordmasters.monstro.Soldado;
import com.swordmasters.nivel.Ficha;
import com.swordmasters.nivel.Hab;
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

	private static final Map<UUID, Conta> FURIA = new HashMap<>(), GARRAS = new HashMap<>(), FLECHAS = new HashMap<>(), CONTRA = new HashMap<>(), ONDA = new HashMap<>(), AVALANCHE = new HashMap<>(), FOME = new HashMap<>();
	private static final Map<UUID, Vec3d> PARADO = new HashMap<>();

	private Passivas() {}

	private static boolean golpeDeEspada(DamageSource f) {
		return !habilidade && f.isOf(DamageTypes.PLAYER_ATTACK) && f.getSource() == f.getAttacker();
	}

	// ---------- Atributos de cada classe ----------
	/** O que Fúria, Golpe Sombrio e Magia somam ao dano. */
	public static float atributos(PlayerEntity p, Ficha f, LivingEntity alvo) {
		float n = 1 + f.rende(Hab.FURIA) / 100 * (1 - p.getHealth() / p.getMaxHealth());
		if (f.hab(Hab.SOMBRA) > 0 && pelasCostas(p, alvo)) n *= 1 + f.rende(Hab.SOMBRA) / 100;
		if (habilidade) n *= 1 + f.rende(Hab.MAGIA) / 100;
		return n;
	}

	/** Quanto Comando fortalece lâminas, soldados e companheiros. */
	static double comando(Ficha f) {
		return (1 + f.rende(Hab.COMANDO) / 100) * (passiva(f, "invocador", 4) ? 1 + 0.3 * auge(f, "invocador") : 1);
	}

	private static int conta(Map<UUID, Conta> m, PlayerEntity p) {
		Conta c = m.get(p.getUuid());
		return c == null || c.ate <= Agenda.agora() ? 0 : c.n;
	}

	private static void somar(Map<UUID, Conta> m, PlayerEntity p, int max, int ticks) {
		m.put(p.getUuid(), new Conta(Math.min(max, conta(m, p) + 1), Agenda.agora() + ticks));
	}

	private static void mostra(List<com.swordmasters.rede.Rede.Passiva> l, PlayerEntity p, String nome, Map<UUID, Conta> m, int total) {
		int n = conta(m, p);
		if (n > 0) l.add(new com.swordmasters.rede.Rede.Passiva("pa_" + nome, n, (int) (m.get(p.getUuid()).ate - Agenda.agora()), total, 0));
	}

	/** O que está valendo agora, para o quadro na tela de quem joga. */
	public static List<com.swordmasters.rede.Rede.Passiva> ativas(PlayerEntity p) {
		Ficha f = Niveis.de(p);
		List<com.swordmasters.rede.Rede.Passiva> l = new java.util.ArrayList<>();
		if (f.classe.isEmpty() && f.monarca.isEmpty() || !p.isAlive() || p.isSpectator()) return l;
		boolean fraco = p.getHealth() < p.getMaxHealth() * 0.3f;
		if (passiva(f, "guerreiro", 0)) mostra(l, p, "guerreiro_0", FURIA, 100);
		if (passiva(f, "guerreiro", 1) && fraco) l.add(new com.swordmasters.rede.Rede.Passiva("pa_guerreiro_1", 1, 0, 0, 0));
		if (passiva(f, "guerreiro", 4) && cercado(p)) l.add(new com.swordmasters.rede.Rede.Passiva("pa_guerreiro_4", 1, 0, 0, 0));
		if (passiva(f, "lutador", 0)) {
			int[] s = Lutador.seguidos(p);
			if (s[0] > 0) l.add(new com.swordmasters.rede.Rede.Passiva("pa_lutador_0", s[0], s[1], 60, 0));
		}
		if (ligado(p, "sede")) l.add(new com.swordmasters.rede.Rede.Passiva("pa_assassino_2", 1, falta(p, "sede"), 160, 0));
		if (passiva(f, "arqueira", 4)) mostra(l, p, "arqueira_4", FLECHAS, 160);
		if (passiva(f, "guardiao", 4)) mostra(l, p, "guardiao_4", CONTRA, 160);
		if (passiva(f, "arcano", 4)) espera(l, p, "arcano_4", "runica", 20 / auge(f, "arcano"), true);
		if (passiva(f, "guardiao", 2)) espera(l, p, "guardiao_2", "inabalavel", 180 / auge(f, "guardiao"), false);
		if (passiva(f, "aurora", 2)) espera(l, p, "aurora_2", "renascer", 240, false);
		if (passiva(f, "mares", 0)) mostra(l, p, "mares_0", ONDA, 120);
		if (passiva(f, "lua", 1)) mostra(l, p, "lua_1", GARRAS, 80);
		if (passiva(f, "montanhas", 2)) mostra(l, p, "montanhas_2", AVALANCHE, 70);
		if (passiva(f, "montanhas", 3) && ligado(p, "raiz")) l.add(new com.swordmasters.rede.Rede.Passiva("pa_montanhas_3", 1, 0, 0, 0));
		if (passiva(f, "abismo", 2)) mostra(l, p, "abismo_2", FOME, 600);
		return l;
	}

	/** Passiva que precisa se refazer: aparece escurecida enquanto não volta. */
	private static void espera(List<com.swordmasters.rede.Rede.Passiva> l, PlayerEntity p, String nome, String estado, double seg, boolean pronta) {
		int n = falta(p, estado);
		if (n > 0) l.add(new com.swordmasters.rede.Rede.Passiva("pa_" + nome, 1, n, (int) Math.round(seg * 20), 1));
		else if (pronta) l.add(new com.swordmasters.rede.Rede.Passiva("pa_" + nome, 1, 0, 0, 0));
	}

	/** Flechas seguidas que acertaram, para o Olho do Falcão. */
	static int sequencia(PlayerEntity p) {
		return conta(FLECHAS, p);
	}

	/** Rei do Fundo: as habilidades voltam antes, ainda mais na chuva ou na água. */
	static float recarga(PlayerEntity p, Ficha f) {
		return passiva(f, "mares", 3) ? p.isWet() ? 0.6f : 0.8f : 1;
	}

	/** Além do Véu: a habilidade sai de novo logo depois, de graça. */
	static void eco(PlayerEntity p, ServerWorld m, Classes.Ativa a, double d) {
		Agenda.depois(12, () -> com.swordmasters.vila.Guerra.como(p, () -> {
			if (!aqui(p, m) || !vale(p)) return;
			roda(m, VAZIO, p.getPos(), 1.6, 12, 0, 1);
			som(m, "entity.enderman.teleport", p.getPos(), 0.6, 0.8);
			Habilidades.fazer(p, m, a, d);
		}));
	}

	private static boolean cercado(PlayerEntity p) {
		return monstros(p, 7).size() >= 3;
	}

	// ---------- Dano causado ----------
	public static float danoCausado(PlayerEntity p, LivingEntity alvo, DamageSource fonte, float n) {
		Ficha f = Niveis.de(p);
		if (f.classe.isEmpty() && f.monarca.isEmpty()) return grupo(p, n);
		float parte = p.getHealth() / p.getMaxHealth();
		n = Talentos.danoCausado(p, f, alvo, fonte, Lutador.danoCausado(p, f, alvo, Arqueira.danoCausado(p, f, alvo, fonte, Vocacao.danoCausado(p, f, alvo, grupo(p, n)))));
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
		if (passiva(f, "especialista", 0) && alvo.getHealth() >= alvo.getMaxHealth()) n *= 1 + 0.3f * auge(f, "especialista");
		if (ligado(p, "contra_salto")) {
			n *= 1.5f;
			desligar(p, "contra_salto");
		}
		if (habilidade && passiva(f, "conjurador", 1)) n *= 1.15f;
		if (passiva(f, "guerreiro", 4) && cercado(p)) n *= 1 + 0.2f * auge(f, "guerreiro");
		if (passiva(f, "guardiao", 4)) n *= 1 + 0.06f * conta(CONTRA, p) * auge(f, "guardiao");
		if (passiva(f, "assassino", 4) && alvo.getHealth() < alvo.getMaxHealth() * 0.2f) n *= com.swordmasters.equipamento.Bonus.chefe(alvo) ? 1 + 0.25f * auge(f, "assassino") : 4;
		if (passiva(f, "arqueira", 4) && fonte.getSource() instanceof net.minecraft.entity.projectile.PersistentProjectileEntity) somar(FLECHAS, p, 10, 160);
		if (ligado(p, "eterno")) n *= 1.5f;
		if (ligado(p, "cheia")) n *= 2;
		if (passiva(f, "crepusculo", 1) && (p.getWorld().getRegistryKey() != net.minecraft.world.World.OVERWORLD || noite(p))) n *= 1.25f;
		if (passiva(f, "podridao", 3) && (alvo.hasStatusEffect(StatusEffects.POISON) || alvo.hasStatusEffect(StatusEffects.WITHER))) n *= 1.3f;
		if (passiva(f, "aurora", 0) && mortoVivo(alvo)) n *= 1.5f;
		if (passiva(f, "aurora", 3) && dia(p)) n *= 1.25f;
		if (passiva(f, "montanhas", 2)) n *= 1 + 0.04f * conta(AVALANCHE, p);
		if (passiva(f, "abismo", 2)) n *= 1 + 0.04f * conta(FOME, p);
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

	/** De dia no mundo normal, ou em qualquer dimensão em que a noite não chega. */
	private static boolean dia(PlayerEntity p) {
		return p.getWorld().getDimension().hasFixedTime() || !noite(p);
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
		if (Classes.tem(f, "lutador")) Lutador.acertar(p, f, e);
		if (passiva(f, "guerreiro", 0)) {
			Conta c = FURIA.get(p.getUuid());
			FURIA.put(p.getUuid(), new Conta(Math.min(10, c != null && c.ate > Agenda.agora() ? c.n + 1 : 1), Agenda.agora() + 100));
		}
		if (passiva(f, "lua", 1)) {
			Conta c = GARRAS.get(p.getUuid());
			GARRAS.put(p.getUuid(), new Conta(c != null && c.ate > Agenda.agora() ? c.n % 4 + 1 : 1, Agenda.agora() + 80));
		}
		if (e instanceof PlayerEntity) return;
		if (passiva(f, "sanguinario", 3) && p.getRandom().nextFloat() < 0.35f && !Estados.ligado(p, "sangria") && p.getWorld() instanceof ServerWorld m) { // o corte continua sangrando
			ligar(p, "sangria", 2);
			Agenda.repetir(4, 15, i -> {
				if (!aqui(p, m) || !vale(e)) return;
				faisca(m, SANGUE, peito(e));
				e.timeUntilRegen = 0;
				ferir(p, e, Classes.dano(f) * 0.18 * auge(f, "sanguinario"));
			});
		}
		if (p.getWorld() instanceof ServerWorld m) golpeDeMonarca(p, f, e, m);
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

	private static void golpeDeMonarca(PlayerEntity p, Ficha f, LivingEntity e, ServerWorld m) {
		if (f.monarca.isEmpty() || !Classes.venceu(f)) return;
		float sorte = p.getRandom().nextFloat();
		if (passiva(f, "inverno", 3) && sorte < 0.2f && e.hasStatusEffect(StatusEffects.SLOWNESS)) {
			Monarcas.congelar(e, 3);
			roda(m, GELO, e.getPos(), e.getWidth() * 0.7, 12, 0, 1);
			som(m, "block.glass.break", e.getPos(), 0.8, 1);
		}
		if (passiva(f, "lua", 3) && sorte < 0.25f && noite(p)) Agenda.depois(4, () -> {
			if (!vale(e) || !aqui(p, m)) return;
			Habilidades.corte(m, ASTRAL, peito(e), 1, 1.2);
			som(m, "entity.player.attack.sweep", e.getPos(), 1.4, 0.8);
			e.timeUntilRegen = 0;
			ferir(p, e, p.getAttributeValue(net.minecraft.entity.attribute.EntityAttributes.GENERIC_ATTACK_DAMAGE));
		});
		if (passiva(f, "aurora", 0)) efeito(e, StatusEffects.GLOWING, 4, 0);
		if (passiva(f, "aurora", 3) && dia(p)) p.heal(2);
		if (passiva(f, "mares", 0)) {
			somar(ONDA, p, 4, 120);
			if (conta(ONDA, p) == 4) {
				ONDA.remove(p.getUuid());
				Vec3d v = plana(p);
				for (int i = 1; i <= 3; i++) for (int s = -1; s <= 1; s++) faisca(m, AGUA, p.getPos().add(v.multiply(i * 1.6)).add(-v.z * s * i * 0.6, 0.6, v.x * s * i * 0.6));
				som(m, "entity.player.splash.high_speed", p.getPos(), 1, 0.8);
				for (LivingEntity q : naFrente(p, 5.5, 0.5)) {
					if (q != e) ferir(p, q, Classes.dano(f) * 0.6);
					empurrarDe(q, p.getPos(), 0.9, 0.2);
				}
			}
		}
		if (passiva(f, "montanhas", 0) && sorte < 0.2f) {
			com.swordmasters.rede.Golpes.zona(m, "espinhos", TERRA, e.getPos(), 1.2, 0, p.getPos());
			efeito(e, StatusEffects.SLOWNESS, 2, 6);
			som(m, "block.stone.break", e.getPos(), 0.6, 1.5);
		}
		if (passiva(f, "montanhas", 2)) somar(AVALANCHE, p, 10, 70);
	}

	/** O que cada monarca faz sozinho, uma vez por segundo. */
	private static void porSegundo(PlayerEntity p, Ficha f, ServerWorld m, long tick) {
		if (passiva(f, "cinzas", 3) && p.getHealth() < p.getMaxHealth() * 0.3f) {
			p.setOnFireForTicks(30);
			roda(m, FOGO, p.getPos(), 3.5, 14, tick * 0.05, 0.4);
			for (LivingEntity e : preferir(perto(p, 4))) {
				ferir(p, e, Classes.dano(f) * 0.5);
				queimar(e, 3);
			}
		}
		if (passiva(f, "tempestade", 3) && tick % 100 == 0) {
			List<LivingEntity> l = monstros(p, 12);
			if (!l.isEmpty()) Monarcas.raio(p, m, primeiros(l, 1).get(0), Classes.dano(f) * 1.2);
		}
		if (passiva(f, "aurora", 1)) for (PlayerEntity q : aliados(p, 8)) q.heal(q.getMaxHealth() * 0.01f);
		if (passiva(f, "mares", 1)) {
			efeitoOculto(p, StatusEffects.WATER_BREATHING, 12, 0);
			efeitoOculto(p, StatusEffects.DOLPHINS_GRACE, 4, 0);
		}
		if (passiva(f, "montanhas", 3)) {
			Vec3d antes = PARADO.put(p.getUuid(), p.getPos());
			if (antes != null && antes.squaredDistanceTo(p.getPos()) < 0.04) {
				ligar(p, "raiz", 1.2);
				p.heal(p.getMaxHealth() * 0.02f);
				roda(m, TERRA, p.getPos(), 0.9, 6, tick * 0.03, 0.1);
			}
		}
		if (passiva(f, "abismo", 0)) for (LivingEntity e : monstros(p, 16)) {
			Vec3d v = p.getEyePos().subtract(e.getEyePos());
			if (e.getRotationVector().dotProduct(v.normalize()) < 0.8) continue;
			efeito(e, StatusEffects.WEAKNESS, 2, 0);
			efeito(e, StatusEffects.SLOWNESS, 2, 1);
		}
	}

	private static final net.minecraft.util.Identifier FIRME = com.swordmasters.SwordMasters.id("pele_de_rocha");

	/** Pele de Rocha: nada empurra quem é das Montanhas. */
	private static void firmar(PlayerEntity p, Ficha f) {
		var a = p.getAttributeInstance(net.minecraft.entity.attribute.EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE);
		boolean quer = passiva(f, "montanhas", 1);
		if (a == null || quer == a.hasModifier(FIRME)) return;
		if (quer) a.addTemporaryModifier(new net.minecraft.entity.attribute.EntityAttributeModifier(FIRME, 1, net.minecraft.entity.attribute.EntityAttributeModifier.Operation.ADD_VALUE));
		else a.removeModifier(FIRME);
	}

	/** Os ataques do mod empurram por conta própria; estes também param na rocha. */
	public static boolean firme(LivingEntity e) {
		return e instanceof PlayerEntity p && passiva(Niveis.de(p), "montanhas", 1);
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
		if (fonte.getAttacker() != null && fonte.getAttacker() != p && passiva(f, "abismo", 1) && p.getRandom().nextFloat() < 0.2f) {
			if (p.getWorld() instanceof ServerWorld m) roda(m, VAZIO, p.getPos(), 0.8, 10, 0, 1);
			avisar(p, "esquiva");
			return false;
		}
		if (fonte.getAttacker() != null && fonte.getAttacker() != p && Vocacao.apara(p, f)) {
			avisar(p, "aparou");
			return false;
		}
		if (fonte.getAttacker() != null && fonte.getAttacker() != p && passiva(f, "arcano", 4) && !ligado(p, "runica")) { // a barreira anula um golpe e se refaz
			ligar(p, "runica", 20 / auge(f, "arcano"));
			if (p.getWorld() instanceof ServerWorld m) {
				roda(m, ASTRAL, p.getPos(), 1.1, 12, 0, 1);
				som(m, "block.amethyst_block.break", p.getPos(), 1.2, 1.5);
			}
			avisar(p, "barreira");
			return false;
		}
		return true;
	}

	public static float danoRecebido(PlayerEntity p, DamageSource fonte, float n) {
		Ficha f = Niveis.de(p);
		n = Talentos.danoRecebido(p, f, fonte, Lutador.danoRecebido(p, f, Arqueira.danoRecebido(f, fonte, Vocacao.danoRecebido(p, f, n))));
		if (ligado(p, "fortaleza")) n *= 0.2f;
		if (ligado(p, "escudo")) n *= 0.4f;
		if (ligado(p, "cheia")) n *= 0.6f;
		if (passiva(f, "inverno", 1)) n *= 0.8f;
		if (passiva(f, "mares", 1)) n *= p.isWet() ? 0.7f : 0.85f;
		if (passiva(f, "montanhas", 1)) n *= 0.75f;
		if (passiva(f, "guerreiro", 4) && cercado(p)) n *= 1 - 0.1f * auge(f, "guerreiro");
		for (PlayerEntity q : aliados(p, 8)) if (passiva(Niveis.de(q), "guardiao", 3)) { // vale para ele e para quem luta perto dele
			n *= q == p ? 0.92f : 0.8f;
			break;
		}
		if (passiva(f, "guardiao", 4) && fonte.getAttacker() != null) somar(CONTRA, p, 8, 160);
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
		if (passiva(f, "invocador", 3) && !ligado(p, "escolta") && p.getWorld() instanceof ServerWorld m) {
			ligar(p, "escolta", 1.5);
			Agenda.depois(2, () -> {
				if (aqui(p, m) && vale(a)) Habilidades.lamina(p, m, a, Classes.dano(f) * 0.7 * auge(f, "invocador"), p.getPos().add(0, 3, 0));
			});
		}
		boolean raiz = passiva(f, "montanhas", 3) && ligado(p, "raiz");
		if (!passiva(f, "guardiao", 1) && !raiz) return;
		float volta = Math.max(1, base * 0.3f * ((passiva(f, "guardiao", 1) ? auge(f, "guardiao") : 0) + (raiz ? 1 : 0)));
		Agenda.depois(1, () -> {
			if (vale(p) && vale(a)) a.damage(p.getDamageSources().thorns(p), volta);
		});
	}

	/** Inabalável; false impede a morte. */
	public static boolean podeMorrer(PlayerEntity p, DamageSource fonte) {
		Ficha f = Niveis.de(p);
		if (!Talentos.podeMorrer(p, fonte)) return false;
		if (passiva(f, "aurora", 2) && !ligado(p, "renascer") && !fonte.isIn(DamageTypeTags.BYPASSES_INVULNERABILITY) && p.getWorld() instanceof ServerWorld m) {
			ligar(p, "renascer", 240);
			p.setHealth(p.getMaxHealth() * 0.5f);
			efeito(p, StatusEffects.RESISTANCE, 2, 2);
			for (double r : new double[]{3, 6, 9}) onda(m, LUZ, p.getPos(), r);
			som(m, "item.totem.use", p.getPos(), 1.4, 1);
			for (LivingEntity e : perto(p, 9)) {
				efeito(e, StatusEffects.BLINDNESS, 5, 0);
				efeito(e, StatusEffects.WEAKNESS, 5, 1);
				empurrarDe(e, p.getPos(), 1, 0.3);
			}
			avisar(p, "renasceu");
			return false;
		}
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
		if (passiva(f, "sanguinario", 4) && p.getHealth() < p.getMaxHealth() * 0.35f) {
			p.heal(p.getMaxHealth() * 0.25f * auge(f, "sanguinario"));
			roda(m, SANGUE, p.getPos(), 0.9, 10, 0, 0.8);
		}
		if (passiva(f, "assassino", 2)) {
			ligar(p, "sede", 8);
			efeito(p, StatusEffects.SPEED, 5, 1);
		}
		if (passiva(f, "abismo", 2)) somar(FOME, p, 10, 600);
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
		if (tick % 20 == 0) firmar(p, f);
		if (tick % 20 != 0 || !Classes.venceu(f) || f.nivel < Classes.MONARCA) return;
		if (!p.isSpectator()) porSegundo(p, f, m, tick);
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
		FLECHAS.remove(id);
		CONTRA.remove(id);
		ONDA.remove(id);
		AVALANCHE.remove(id);
		FOME.remove(id);
		PARADO.remove(id);
		GARRAS.remove(id);
		Lutador.esquecer(id);
		Talentos.esquecer(id);
	}
}
