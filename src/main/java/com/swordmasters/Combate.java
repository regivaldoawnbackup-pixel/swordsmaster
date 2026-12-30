package com.swordmasters;

import com.swordmasters.classe.Arsenal;
import com.swordmasters.classe.Passivas;
import com.swordmasters.nivel.Hab;
import com.swordmasters.nivel.Niveis;
import com.swordmasters.rede.Rede;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageTypes;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.Comparator;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static com.swordmasters.Elemento.*;
import static com.swordmasters.Util.*;

/** Golpes, recargas, passivas e bônus: o que acontece em volta dos poderes. */
public final class Combate {
	private static final float[] NIVEL_RECARGA = {1, 0.8f, 0.6f, 0.5f, 0.4f};
	private static final float[] NIVEL_FORCA = {1, 1.15f, 1.35f, 1.6f, 1.9f};
	private static final int[] LUZ_RENASCER = {180, 150, 120, 90, 60};
	private static final float[] SOMBRA_ESQUIVA = {0.15f, 0.22f, 0.3f, 0.36f, 0.42f};
	private static final float[] TERRA_REDUCAO = {0.85f, 0.75f, 0.65f, 0.58f, 0.5f};
	private static final float[] DRAGAO_ESCAMAS = {0.6f, 0.5f, 0.4f, 0.3f, 0.2f};
	private static final float[] ASTRAL_NOITE = {1.2f, 1.3f, 1.4f, 1.5f, 1.6f};
	private static final int[] VAZIO_RETORNO = {240, 180, 120, 90, 60};
	private static final float[] CAOS_ZERAR = {0.1f, 0.15f, 0.2f, 0.25f, 0.3f};
	private static final int GOLPES_ASCENSAO = 6;
	private static final Elemento[] SORTEIO = {FOGO, TERRA, RAIO, VENTO, GELO, AGUA, VENENO, SANGUE, LUZ, SOMBRA, ASTRAL, VAZIO, DRAGAO, WITHER};

	private record Seguro(World mundo, Vec3d pos) {}

	/** Estado de cada jogador; some quando ele sai. */
	private static final class Estado {
		final Map<String, Long> recargas = new HashMap<>();
		float forca = 1;
		long furia, protegido, renasce, retorno;
		int golpes;
		Seguro seguro;
	}

	private static final Map<UUID, Estado> ESTADOS = new HashMap<>();

	private Combate() {}

	private static Estado de(PlayerEntity p) {
		return ESTADOS.computeIfAbsent(p.getUuid(), k -> new Estado());
	}

	static void esquecer(UUID id) {
		ESTADOS.remove(id);
	}

	static void limpar() {
		ESTADOS.clear();
	}

	// ---------- Recargas ----------
	private static String chave(Elemento t, boolean ehSuper) {
		return t.name() + (ehSuper ? ":super" : ":poder");
	}

	public static long falta(PlayerEntity p, Elemento t, boolean ehSuper) {
		return Math.max(0, de(p).recargas.getOrDefault(chave(t, ehSuper), 0L) - Agenda.agora());
	}

	public static int espera(PlayerEntity p, EspadaItem e, boolean ehSuper) {
		return Math.round((ehSuper ? e.tipo.superRecarga : e.tipo.recarga) * NIVEL_RECARGA[e.nivel] * Niveis.de(p).fatorRecarga() * 20);
	}

	private static void adiantar(PlayerEntity p, Elemento t, int ticks) {
		for (boolean s : new boolean[]{false, true}) de(p).recargas.computeIfPresent(chave(t, s), (k, v) -> v - ticks);
	}

	/** Sobrecarga: adianta o poder e o superpoder de todas as espadas. */
	public static void adiantarTudo(PlayerEntity p, int ticks) {
		de(p).recargas.replaceAll((k, v) -> v - ticks);
	}

	// ---------- Dano ----------
	private static float forca(PlayerEntity p, EspadaItem e) {
		float f = e.tipo.forca * NIVEL_FORCA[e.nivel];
		if (e.tipo == ASTRAL) {
			long hora = p.getWorld().getTimeOfDay() % 24000;
			if (p.getWorld().getRegistryKey() == World.END || hora > 13000 && hora < 23000) f *= ASTRAL_NOITE[e.nivel];
		}
		return f;
	}

	static void ferir(PlayerEntity p, LivingEntity alvo, double dano) {
		if (!vale(alvo) || !vale(p)) return;
		alvo.damage(p.getDamageSources().playerAttack(p), Math.max(1, Math.round(dano * de(p).forca)));
	}

	/** Espera passar a invulnerabilidade do golpe anterior. */
	private static void ferirDepois(PlayerEntity p, LivingEntity alvo, double dano, Elemento tipo) {
		Agenda.depois(11, () -> {
			if (!vale(alvo) || !vale(p) || !(alvo.getWorld() instanceof ServerWorld m)) return;
			faisca(m, tipo, alvo.getPos().add(0, 1, 0));
			ferir(p, alvo, dano);
		});
	}

	public static void proteger(PlayerEntity p, int segundos) {
		Estado s = de(p);
		s.protegido = Math.max(s.protegido, Agenda.agora() + segundos * 20L);
	}

	static void enfurecer(PlayerEntity p, int segundos) {
		de(p).furia = Agenda.agora() + segundos * 20L;
	}

	// ---------- Usar a espada ----------
	public static boolean usar(PlayerEntity p, ServerWorld m, EspadaItem e, boolean ehSuper) {
		if (falta(p, e.tipo, ehSuper) > 0) return false;
		int base = e.tipo == SUPREMO ? (ehSuper ? 60 : 25) : (ehSuper ? 50 : 20);
		int custo = p.isCreative() ? 0 : (int) Math.ceil(base * Niveis.de(p).fatorCusto() * com.swordmasters.classe.Maestria.custo(p));
		if (Mana.de(p) < custo) {
			avisar(p, "mana", custo);
			return false;
		}
		de(p).forca = forca(p, e);
		if (!(ehSuper ? Poderes.superpoder(e.tipo, p, m) : Poderes.poder(e.tipo, p, m))) return false;
		proteger(p, 6);
		som(m, "+poder_" + e.tipo.id(), p.getPos(), ehSuper ? 0.85 : 1.1, ehSuper ? 1.6 : 0.9);
		com.swordmasters.rede.Simbolos.lancar(p, e.tipo, ehSuper ? "el_" + e.tipo.id() : "", ehSuper ? 3.4 : 2);
		Mana.somar(p, -custo);
		de(p).recargas.put(chave(e.tipo, ehSuper), Agenda.agora() + espera(p, e, ehSuper));
		if (e.nivel >= 2) Agenda.depois(12, () -> eco(p, e.par));
		com.swordmasters.nivel.Missoes.anotar(p, "poder");
		return true;
	}

	/** Eco (nível III): depois do poder, uma onda do elemento parceiro. */
	private static void eco(PlayerEntity p, Elemento par) {
		if (!vale(p) || !(p.getWorld() instanceof ServerWorld m)) return;
		onda(m, par, p.getPos(), 6);
		circulo(m, par, p.getPos(), 3, 10, 0);
		for (LivingEntity e : primeiros(inimigos(m, p.getPos(), 6), 6)) {
			ferir(p, e, 3);
			golpe(par, p, e);
		}
	}

	// ---------- Acertar um golpe ----------
	public static void aoAcertar(PlayerEntity p, LivingEntity alvo, EspadaItem e) {
		ServerWorld m = (ServerWorld) p.getWorld();
		faisca(m, e.tipo, alvo.getPos().add(0, 1, 0));
		de(p).forca = forca(p, e);
		golpe(e.tipo, p, alvo);
		if (e.nivel >= 2) golpe(e.par, p, alvo);
		estilo(e.tipo, p, alvo, m);
		if (e.nivel >= 4) ascensao(p, alvo, e, m);
		if (e.passivas().contains(RAIO)) adiantar(p, e.tipo, 10 * (e.nivel + 1));
		if (e.tipo == CAOS && p.getRandom().nextFloat() < CAOS_ZERAR[e.nivel]) de(p).recargas.remove(chave(CAOS, false));
	}

	/** O mesmo efeito do golpe da espada, para as magias. */
	public static void golpear(Elemento tipo, PlayerEntity p, LivingEntity alvo) {
		de(p).forca = 1;
		golpe(tipo, p, alvo);
	}

	/** Dano fixo com o efeito do elemento; tipo null só fere. */
	public static void golpear(Elemento tipo, PlayerEntity p, LivingEntity alvo, double dano) {
		if (!vale(alvo) || !vale(p)) return;
		alvo.damage(p.getDamageSources().playerAttack(p), (float) Math.max(1, dano));
		if (tipo != null) golpear(tipo, p, alvo);
	}

	/** Efeitos que caem do céu saem a cada golpe, mas não várias vezes no mesmo segundo. */
	private static boolean pode(PlayerEntity p, String nome, int ticks) {
		var r = de(p).recargas;
		if (r.getOrDefault("golpe:" + nome, 0L) > Agenda.agora()) return false;
		r.put("golpe:" + nome, Agenda.agora() + ticks);
		return true;
	}

	private static void golpe(Elemento tipo, PlayerEntity p, LivingEntity alvo) {
		if (!(p.getWorld() instanceof ServerWorld m)) return;
		float sorte = p.getRandom().nextFloat();
		switch (tipo) {
			case FOGO -> incendiar(m, alvo, 8);
			case GELO -> congelar(m, alvo, 4, 2);
			case RAIO -> {
				if (pode(p, "raio", 20)) Agenda.depois(10, () -> {
					if (alvo.getWorld() == m && vale(p)) relampago(p, m, alvo.getPos());
				});
			}
			case VENENO -> {
				m.spawnParticles(ParticleTypes.ITEM_SLIME, alvo.getX(), alvo.getBodyY(0.6), alvo.getZ(), 10, 0.3, 0.4, 0.3, 0.02);
				if (mortoVivo(alvo)) efeito(alvo, StatusEffects.WITHER, 4, 1);
				else efeito(alvo, StatusEffects.POISON, 5, 1);
			}
			case VENTO -> {
				m.spawnParticles(ParticleTypes.GUST, alvo.getX(), alvo.getBodyY(0.5), alvo.getZ(), 1, 0, 0, 0, 0);
				Agenda.depois(2, () -> empurrar(alvo, 0, 0, 0.75));
			}
			case TERRA -> {
				// o chão racha sempre; o atordoamento continua sendo sorte
				var chao = alvo.getSteppingBlockState();
				if (chao.isAir()) chao = net.minecraft.block.Blocks.STONE.getDefaultState();
				m.spawnParticles(new net.minecraft.particle.BlockStateParticleEffect(ParticleTypes.BLOCK, chao), alvo.getX(), alvo.getY() + 0.2, alvo.getZ(), 26, 0.7, 0.1, 0.7, 0.1);
				som(m, "block.stone.break", alvo.getPos(), 0.6, 1);
				onda(m, TERRA, alvo.getPos(), 2);
				efeito(alvo, StatusEffects.SLOWNESS, 2, 1);
				if (sorte >= 0.35f) return;
				efeito(alvo, StatusEffects.SLOWNESS, 2, 9);
				efeito(alvo, StatusEffects.WEAKNESS, 2, 4);
			}
			case AGUA -> {
				Vec3d d = plana(p);
				m.spawnParticles(ParticleTypes.SPLASH, alvo.getX(), alvo.getBodyY(0.6), alvo.getZ(), 40, 0.5, 0.4, 0.5, 0.2);
				som(m, "entity.generic.splash", alvo.getPos(), 1.3, 0.5);
				alvo.extinguish();
				Agenda.depois(2, () -> empurrar(alvo, d.x * 1.6, d.z * 1.6, 0.3));
				if (alvo.hurtByWater() || alvo instanceof net.minecraft.entity.mob.MagmaCubeEntity) ferirDepois(p, alvo, 8, AGUA);
			}
			case SOMBRA -> {
				m.spawnParticles(ParticleTypes.LARGE_SMOKE, alvo.getX(), alvo.getBodyY(0.7), alvo.getZ(), 10, 0.3, 0.3, 0.3, 0.01);
				efeito(alvo, StatusEffects.WEAKNESS, 3, 0);
				efeito(alvo, StatusEffects.BLINDNESS, 3, 0);
			}
			case LUZ -> {
				m.spawnParticles(ParticleTypes.END_ROD, alvo.getX(), alvo.getBodyY(0.6), alvo.getZ(), 12, 0.3, 0.4, 0.3, 0.06);
				efeito(alvo, StatusEffects.GLOWING, 4, 0);
				if (mortoVivo(alvo)) ferirDepois(p, alvo, 8, LUZ);
			}
			case SANGUE -> {
				m.spawnParticles(ParticleTypes.DAMAGE_INDICATOR, alvo.getX(), alvo.getBodyY(0.6), alvo.getZ(), 4, 0.2, 0.2, 0.2, 0.1);
				p.heal(de(p).furia > Agenda.agora() ? 4 : 2);
			}
			case ASTRAL -> {
				if (pode(p, "estrela", 24)) Poderes.estrela(p, m, alvo.getPos(), 6);
			}
			case VAZIO -> {
				m.spawnParticles(ParticleTypes.REVERSE_PORTAL, alvo.getX(), alvo.getBodyY(0.5), alvo.getZ(), 24, 0.4, 0.6, 0.4, 0.04);
				efeito(alvo, StatusEffects.LEVITATION, 1, 2);
			}
			case DRAGAO -> {
				m.spawnParticles(ParticleTypes.DRAGON_BREATH, alvo.getX(), alvo.getBodyY(0.5), alvo.getZ(), 14, 0.4, 0.5, 0.4, 0.02);
				incendiar(m, alvo, 8);
				efeito(alvo, StatusEffects.WEAKNESS, 3, 1);
			}
			case WITHER -> efeito(alvo, StatusEffects.WITHER, 6, 1);
			case SUPREMO -> {
				efeito(alvo, StatusEffects.WITHER, 4, 2);
				if (sorte >= 0.25f) return;
				Vec3d pos = alvo.getPos();
				Agenda.depois(11, () -> {
					if (!vale(p)) return;
					onda(m, SUPREMO, pos, 4);
					for (LivingEntity e : inimigos(m, pos, 4)) ferir(p, e, 9);
				});
			}
			case TRINDADE -> {
				golpe(FOGO, p, alvo);
				golpe(VENTO, p, alvo);
				golpe(SANGUE, p, alvo);
			}
			case CAOS -> {
				Elemento t = SORTEIO[p.getRandom().nextInt(SORTEIO.length)];
				faisca(m, t, alvo.getPos().add(0, 1.4, 0));
				golpe(t, p, alvo);
			}
		}
	}

	/** Golpe próprio do tipo de arma. */
	private static void estilo(Elemento tipo, PlayerEntity p, LivingEntity alvo, ServerWorld m) {
		Vec3d d = plana(p);
		switch (tipo.estilo) {
			case KATANA -> {
				for (LivingEntity e : inimigos(m, alvo.getPos(), 3)) {
					if (e == alvo) continue;
					ferir(p, e, 4);
					faisca(m, tipo, e.getPos().add(0, 1, 0));
					if (tipo == FOGO || tipo == TRINDADE) incendiar(m, e, 5);
				}
			}
			case MONTANTE -> {
				Vec3d c = p.getPos().add(d.multiply(2.5));
				onda(m, tipo, c, 3);
				som(m, "entity.ender_dragon.flap", c, 0.7, 1);
				Agenda.depois(2, () -> empurrar(alvo, d.x * 2, d.z * 2, 0.45));
				for (LivingEntity e : inimigos(m, c, 3)) {
					if (e == alvo) continue;
					ferir(p, e, 8);
					empurrar(e, d.x * 1.8, d.z * 1.8, 0.4);
				}
			}
			case TRIDENTE -> {
				List<LivingEntity> perto = inimigos(m, alvo.getPos(), 6);
				perto.remove(alvo);
				perto.sort(Comparator.comparingDouble(alvo::squaredDistanceTo));
				for (LivingEntity e : primeiros(perto, 2)) {
					for (double t : new double[]{0.33, 0.66, 1}) faisca(m, tipo, alvo.getPos().lerp(e.getPos(), t).add(0, 1, 0));
					ferir(p, e, 8);
					golpe(tipo, p, e);
				}
			}
			case FOICE -> {
				onda(m, tipo, p.getPos(), 3.5);
				for (LivingEntity e : inimigos(m, p.getPos(), 3.5)) {
					if (e == alvo) continue;
					ferir(p, e, 5);
					empurrarDe(e, p.getPos(), 0.5, 0.2);
				}
			}
			case LANCA -> {
				Set<LivingEntity> feridos = new HashSet<>(Set.of(alvo));
				for (int i = 1; i <= 5; i++) {
					Vec3d c = alvo.getPos().add(d.multiply(i));
					faisca(m, tipo, c.add(0, 1, 0));
					for (LivingEntity e : inimigos(m, c, 1.3)) if (feridos.add(e)) ferir(p, e, 6);
				}
			}
			case ADAGA -> {
				if (plana(alvo).dotProduct(d) > 0.4) ferirDepois(p, alvo, tipo == SOMBRA ? 8 : 6, tipo);
			}
			default -> { }
		}
	}

	/** Ascensão (nível V): a cada 6 golpes, os dois elementos explodem no alvo. */
	private static void ascensao(PlayerEntity p, LivingEntity alvo, EspadaItem e, ServerWorld m) {
		Estado s = de(p);
		if (++s.golpes < GOLPES_ASCENSAO) return;
		s.golpes = 0;
		Vec3d pos = alvo.getPos();
		Agenda.depois(11, () -> {
			if (!vale(p)) return;
			onda(m, e.tipo, pos, 6);
			onda(m, e.par, pos, 4);
			circulo(m, e.tipo, pos, 2.5, 8, 0);
			circulo(m, e.par, pos, 4, 10, 0);
			som(m, "entity.firework_rocket.large_blast", pos, 0.8, 2);
			for (LivingEntity x : inimigos(m, pos, 5)) ferir(p, x, 10);
			avisar(p, "ascensao");
		});
	}

	// ---------- Defesa ----------
	/** Devolve false para cancelar o dano. */
	static boolean podeFerir(LivingEntity vitima, DamageSource fonte, float dano) {
		if (!(vitima instanceof PlayerEntity p) || !(p.getWorld() instanceof ServerWorld m)) return true;
		if (fonte.getAttacker() instanceof PlayerEntity a && !com.swordmasters.vila.Clas.podeFerir(p, a)) return false;
		if (Rolamento.desviar(p, fonte) || Guarda.aparar(p, fonte)) return false;
		if (!Passivas.podeFerir(p, fonte) || !Arsenal.podeFerir(p, fonte, dano)) return false;
		Estado s = de(p);
		EspadaItem espada = EspadaItem.naMao(p);
		boolean protegido = s.protegido > Agenda.agora();
		boolean queda = fonte.isIn(DamageTypeTags.IS_FALL);
		if (fonte.isIn(DamageTypeTags.IS_LIGHTNING) || fonte.isOf(DamageTypes.THORNS)) {
			if (protegido || espada != null) return false;
		} else if (fonte.isIn(DamageTypeTags.IS_FIRE) || queda) {
			if (protegido) return false;
		} else if (fonte.getAttacker() == p && espada != null) return false;
		if (fonte.getAttacker() != null && p.getRandom().nextFloat() < Niveis.de(p).rende(Hab.AGIL) / 100f) {
			avisar(p, "esquiva");
			return false;
		}
		if (!com.swordmasters.equipamento.Bonus.podeFerir(p, fonte)) return false;
		if (espada == null) return true;

		Set<Elemento> tem = espada.passivas();
		if (fonte.isOf(DamageTypes.OUT_OF_WORLD)) {
			if (!tem.contains(VAZIO) || s.seguro == null || s.seguro.mundo != m || s.retorno > Agenda.agora()) return true;
			Vec3d volta = s.seguro.pos;
			s.retorno = Agenda.agora() + VAZIO_RETORNO[espada.nivel] * 20L;
			proteger(p, 8);
			Agenda.depois(1, () -> {
				if (!vale(p)) return;
				p.setVelocity(Vec3d.ZERO);
				p.velocityModified = true;
				p.fallDistance = 0;
				p.requestTeleport(volta.x, volta.y, volta.z);
				efeitoOculto(p, StatusEffects.SLOW_FALLING, 3, 0);
				onda(m, VAZIO, volta, 3);
				som(m, "entity.enderman.teleport", volta, 0.7, 1);
				avisar(p, "retorno");
			});
			return false;
		}
		if (fonte.isIn(DamageTypeTags.BYPASSES_INVULNERABILITY)) return true;
		if (tem.contains(VENTO) && queda) return false;
		if (tem.contains(SOMBRA) && fonte.getAttacker() != null && p.getRandom().nextFloat() < SOMBRA_ESQUIVA[espada.nivel]) {
			faisca(m, SOMBRA, p.getPos().add(0, 1, 0));
			avisar(p, "esquiva");
			return false;
		}
		return true;
	}

	/** Resistência, Agilidade e as passivas Muralha e Escamas. */
	public static float ajustarDano(PlayerEntity p, DamageSource fonte, float dano) {
		if (p.getWorld().isClient() || fonte.isIn(DamageTypeTags.BYPASSES_INVULNERABILITY)) return dano;
		float golpe = dano;
		if (fonte.isIn(DamageTypeTags.IS_FALL)) dano *= Math.max(0, 1 - 0.2f * Niveis.hab(p, Hab.AGIL));
		dano *= com.swordmasters.nivel.Dificuldade.dano(p, fonte.getAttacker()) * (1 - Niveis.de(p).rende(Hab.DEFESA) / 100f);
		float a = Arsenal.danoRecebido(p, fonte, dano), b = com.swordmasters.equipamento.Bonus.danoRecebido(p, fonte, a);
		float segurou = dano <= 0 ? 1 : a / dano;
		dano = Guarda.segurar(p, fonte, Passivas.danoRecebido(p, fonte, b));
		if (p.getVehicle() instanceof com.swordmasters.monstro.Montaria c && c.qual.equals("cavalo")) dano *= 0.75f;
		com.swordmasters.nivel.Dificuldade.anotarGolpe(golpe, b <= 0 ? 0 : segurou * dano / b);
		EspadaItem e = EspadaItem.naMao(p);
		if (e == null) return dano;
		Set<Elemento> tem = e.passivas();
		if (tem.contains(DRAGAO) && (fonte.isIn(DamageTypeTags.IS_EXPLOSION) || fonte.isIn(DamageTypeTags.IS_PROJECTILE))) return dano * DRAGAO_ESCAMAS[e.nivel];
		return tem.contains(TERRA) ? dano * TERRA_REDUCAO[e.nivel] : dano;
	}

	/** Segunda Chance da Luz. Devolve false para impedir a morte. */
	static boolean podeMorrer(LivingEntity vitima, DamageSource fonte) {
		if (!(vitima instanceof PlayerEntity p) || !(p.getWorld() instanceof ServerWorld m)) return true;
		EspadaItem e = EspadaItem.naMao(p);
		Estado s = de(p);
		if (e == null || !e.passivas().contains(LUZ) || fonte.isIn(DamageTypeTags.BYPASSES_INVULNERABILITY) || s.renasce > Agenda.agora()) return true;
		s.renasce = Agenda.agora() + LUZ_RENASCER[e.nivel] * 20L;
		p.setHealth(Math.min(p.getMaxHealth(), 10));
		efeitoOculto(p, StatusEffects.RESISTANCE, 3, 2);
		onda(m, LUZ, p.getPos(), 5);
		som(m, "item.totem.use", p.getPos(), 1, 1);
		avisar(p, "chance");
		return false;
	}

	/** Pele Gélida e Brasa: castigam quem bate em você. */
	static void aoSerFerido(LivingEntity vitima, DamageSource fonte) {
		if (!(vitima instanceof PlayerEntity p) || !(fonte.getAttacker() instanceof LivingEntity a) || a == p) return;
		EspadaItem e = EspadaItem.naMao(p);
		if (e == null) return;
		Set<Elemento> tem = e.passivas();
		if (tem.contains(GELO)) efeito(a, StatusEffects.SLOWNESS, 3, 1 + e.nivel);
		if (tem.contains(FOGO)) queimar(a, 3 + e.nivel * 2);
	}

	/** Passivas ao derrotar um inimigo. */
	static void aoMorrer(LivingEntity morto, DamageSource fonte) {
		Entity autor = fonte.getAttacker();
		if (!(autor instanceof PlayerEntity p) || !(morto.getWorld() instanceof ServerWorld m) || !vale(p)) return;
		Mana.somar(p, Mana.POR_INIMIGO);
		EspadaItem e = EspadaItem.naMao(p);
		if (e == null) return;
		if (e.nivel >= 3) adiantar(p, e.tipo, 40);
		Set<Elemento> tem = e.passivas();
		Vec3d pos = morto.getPos();
		if (tem.contains(WITHER)) {
			p.heal(2 + e.nivel);
			onda(m, WITHER, pos, 4);
			for (LivingEntity x : inimigos(m, pos, 4)) efeito(x, StatusEffects.WITHER, 5, 1);
		} else if (tem.contains(SANGUE)) {
			p.heal(4 + e.nivel * 2);
		} else if (tem.contains(VENENO)) {
			onda(m, VENENO, pos, 4);
			for (LivingEntity x : inimigos(m, pos, 4)) efeito(x, mortoVivo(x) ? StatusEffects.WITHER : StatusEffects.POISON, 5, e.nivel);
		}
	}

	// ---------- A cada tick ----------
	static void cuidar(ServerPlayerEntity p, long tick) {
		if (tick % 10 == 0) Mana.somar(p, Niveis.de(p).manaPorSegundo() / 2);
		if (tick % 4 == 0) Rede.enviarBarra(p);
		EspadaItem e = EspadaItem.naMao(p);
		if (e == null || p.isSpectator()) return;
		if (tick % 10 == 0 && p.isOnGround() && e.passivas().contains(VAZIO)) de(p).seguro = new Seguro(p.getWorld(), p.getPos());
		for (boolean s : new boolean[]{false, true}) {
			Long ate = de(p).recargas.get(chave(e.tipo, s));
			if (ate == null || ate > tick) continue;
			de(p).recargas.remove(chave(e.tipo, s));
			som(p.getServerWorld(), "entity.experience_orb.pickup", p.getPos(), s ? 0.7 : 1.3, 0.5);
		}
		if (tick % 60 == 0) bonusDaEspada(p, e);
	}

	static void bonusDaEspada(PlayerEntity p, EspadaItem e) {
		bonus(e.tipo, p);
		if (e.nivel >= 1) bonus(e.par, p);
		if (e.tipo == AGUA && p.isTouchingWater()) p.heal(1 + e.nivel);
		if (e.tipo.estilo == Elemento.Estilo.ADAGA) efeitoOculto(p, StatusEffects.SPEED, 4, 0);
	}

	private static void bonus(Elemento tipo, PlayerEntity p) {
		switch (tipo) {
			case FOGO -> efeitoOculto(p, StatusEffects.FIRE_RESISTANCE, 4, 0);
			case GELO -> p.removeStatusEffect(StatusEffects.SLOWNESS);
			case RAIO -> efeitoOculto(p, StatusEffects.SPEED, 4, 0);
			case VENENO -> p.removeStatusEffect(StatusEffects.POISON);
			case VENTO -> efeitoOculto(p, StatusEffects.JUMP_BOOST, 4, 1);
			case TERRA -> efeitoOculto(p, StatusEffects.RESISTANCE, 4, 0);
			case AGUA -> efeitoOculto(p, StatusEffects.WATER_BREATHING, 4, 0);
			case SOMBRA -> efeitoOculto(p, StatusEffects.NIGHT_VISION, 15, 0);
			case LUZ -> p.heal(1);
			case SANGUE -> {
				if (p.getHealth() < p.getMaxHealth() / 2) p.heal(1);
			}
			case ASTRAL -> efeitoOculto(p, StatusEffects.HASTE, 4, 0);
			case VAZIO -> p.removeStatusEffect(StatusEffects.LEVITATION);
			case DRAGAO -> {
				efeitoOculto(p, StatusEffects.STRENGTH, 4, 0);
				efeitoOculto(p, StatusEffects.FIRE_RESISTANCE, 4, 0);
			}
			case WITHER -> {
				p.removeStatusEffect(StatusEffects.WITHER);
				bonus(SANGUE, p);
			}
			case SUPREMO -> {
				bonus(VAZIO, p);
				bonus(DRAGAO, p);
				bonus(RAIO, p);
			}
			case TRINDADE -> EnumSet.of(FOGO, VENTO, SANGUE).forEach(t -> bonus(t, p));
			case CAOS -> {
				bonus(FOGO, p);
				bonus(RAIO, p);
			}
		}
	}
}
