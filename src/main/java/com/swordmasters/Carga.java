package com.swordmasters;

import com.swordmasters.classe.Porte;
import com.swordmasters.monstro.Campeao;
import com.swordmasters.monstro.Monstro;
import com.swordmasters.mundo.Coliseu;
import com.swordmasters.nivel.Niveis;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * O golpe carregado: segurar o ataque junta força e soltar descarrega tudo num golpe só.
 * Contra quem está com o equilíbrio perdido, a carga cheia é o Golpe Final.
 */
public final class Carga {
	/** Tiques para encher; o Olho Firme, do Coliseu, encurta. */
	public static final int CHEIA = 24;
	private static final int VALE = 14;
	private static final float MAIS = 1.3f, FINAL = 3.2f;
	private static final Identifier LENTO = SwordMasters.id("carga");

	private static final class Estado {
		long desde = -1, ate;
		float forca;
	}

	private static final Map<UUID, Estado> QUEM = new HashMap<>();

	private static final Map<UUID, Integer> ECOS = new HashMap<>();

	private Carga() {}

	public static int cheia(boolean olhoFirme) {
		return olhoFirme ? 17 : CHEIA;
	}

	private static void lento(PlayerEntity p, boolean sim) {
		EntityAttributeInstance a = p.getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED);
		if (a == null) return;
		a.removeModifier(LENTO);
		if (sim) a.addTemporaryModifier(new EntityAttributeModifier(LENTO, -0.35, EntityAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
	}

	/** 1 começa a carregar, 2 solta, 0 desiste. */
	public static void pedir(PlayerEntity p, int que) {
		Estado e = QUEM.computeIfAbsent(p.getUuid(), k -> new Estado());
		if (que == 1) {
			if (e.desde >= 0 || !p.isAlive() || p.isSpectator() || Atordoar.tonto(p) || !Guarda.arma(p.getMainHandStack().getItem()) || !Porte.pode(p, p.getMainHandStack())) return;
			Guarda.pedir(p, false);
			e.desde = Agenda.agora();
			lento(p, true);
			Guarda.mostrar(p, Guarda.CARREGOU);
			return;
		}
		if (e.desde < 0) return;
		int foi = (int) (Agenda.agora() - e.desde);
		e.desde = -1;
		lento(p, false);
		if (que == 2 && foi >= 5) {
			// dois tiques de folga para a rede: quem soltou com a barra cheia não perde por pouco
			e.forca = Math.min(1, (foi + 2f) / cheia(Coliseu.sabe(p, "arqueira")));
			e.ate = Agenda.agora() + VALE;
			Guarda.mostrar(p, Guarda.SOLTOU);
			if (p.getWorld() instanceof ServerWorld m) {
				Util.som(m, "item.trident.throw", p.getPos(), 0.6 + 0.3 * (1 - e.forca), 1);
				if (e.forca >= 1 && Coliseu.sabe(p, "arcano")) Agenda.depois(4, () -> onda(p, m));
			}
		} else Guarda.mostrar(p, Guarda.BAIXOU);
	}

	/** O golpe que está saindo agora é um carregado? */
	public static boolean batendo(PlayerEntity p) {
		Estado e = QUEM.get(p.getUuid());
		return e != null && e.forca > 0 && Agenda.agora() <= e.ate;
	}

	static void cuidar(PlayerEntity p) {
		Estado e = QUEM.get(p.getUuid());
		if (e == null) return;
		if (e.desde >= 0 && (!p.isAlive() || Atordoar.tonto(p) || !Guarda.arma(p.getMainHandStack().getItem()) || Agenda.agora() - e.desde > 200)) pedir(p, 0);
		if (e.forca > 0 && Agenda.agora() > e.ate) e.forca = 0;
	}

	/** Pulso: a carga cheia lança uma onda do elemento da arma para a frente. */
	private static void onda(PlayerEntity p, ServerWorld m) {
		if (!p.isAlive() || p.getWorld() != m) return;
		EspadaItem s = EspadaItem.naMao(p);
		Elemento c = s == null ? Elemento.LUZ : s.tipo;
		Vec3d v = Vec3d.fromPolar(0, p.getYaw()), o = p.getPos().add(0, 1, 0);
		float dano = (float) p.getAttributeValue(EntityAttributes.GENERIC_ATTACK_DAMAGE) * 0.8f;
		java.util.Set<LivingEntity> ja = new java.util.HashSet<>();
		Agenda.repetir(7, 1, i -> {
			Vec3d q = o.add(v.multiply(1.5 + i));
			Util.faisca(m, c, q);
			for (LivingEntity x : Util.inimigos(m, q, 1.6)) if (x != p && ja.add(x)) com.swordmasters.classe.Alvos.ferir(p, x, dano);
		});
	}

	/** Investida, carga e golpe final, por cima do dano já calculado. */
	public static float aplicar(PlayerEntity p, LivingEntity alvo, float dano) {
		if (com.swordmasters.classe.Alvos.emHabilidade()) return dano;
		Foice.ceifar(p, alvo);
		if (p.isSprinting() && Coliseu.sabe(p, "guerreiro")) dano *= 1.35f;
		if (Coliseu.sabe(p, "invocador") && ECOS.merge(p.getUuid(), 1, Integer::sum) % 6 == 0) { // Eco da Lâmina
			float de = (float) p.getAttributeValue(EntityAttributes.GENERIC_ATTACK_DAMAGE) * 0.4f;
			Agenda.depois(6, () -> {
				if (!p.isAlive() || !alvo.isAlive() || p.getWorld() != alvo.getWorld() || !(alvo.getWorld() instanceof ServerWorld w)) return;
				com.swordmasters.classe.Habilidades.corte(w, Elemento.ASTRAL, alvo.getPos().add(0, alvo.getHeight() * 0.6, 0), 0.7, 1.4);
				alvo.timeUntilRegen = 0;
				com.swordmasters.classe.Alvos.ferir(p, alvo, de);
			});
		}
		Estado e = QUEM.get(p.getUuid());
		if (e == null || e.forca <= 0 || Agenda.agora() > e.ate || !(p.getWorld() instanceof ServerWorld m)) return dano;
		float f = e.forca;
		e.forca = 0;
		boolean cheia = f >= 1, chefe = alvo instanceof Monstro c && c.especie.chefe(), aberto = cheia && (alvo instanceof Monstro c && c.executar() || Campeao.aberto(alvo) || !chefe && Guarda.abalado(alvo));
		Vec3d c = alvo.getPos().add(0, alvo.getHeight() * 0.55, 0);
		if (!aberto) {
			if (cheia) {
				Util.anel(m, 0xFFB060, alvo.getPos(), 2.2);
				m.spawnParticles(Po.de("faisca", 0xFFC060, 1.4f), c.x, c.y, c.z, 14, 0.2, 0.3, 0.2, 0.3);
				Util.som(m, "entity.player.attack.crit", c, 0.7, 1);
				if (alvo instanceof Monstro x && x.especie.chefe()) x.abalar(0.08f);
				else Util.empurrarDe(alvo, p.getPos(), 0.6, 0.2);
				// a lâmina larga pega quem está colado
				float parte = (float) p.getAttributeValue(EntityAttributes.GENERIC_ATTACK_DAMAGE) * 0.6f;
				Agenda.depois(1, () -> {
					for (LivingEntity x : Util.inimigos(m, c, 2.6)) if (x != alvo && x != p) com.swordmasters.classe.Alvos.ferir(p, x, parte);
				});
			}
			return dano * (1 + MAIS * f);
		}
		// ---- o golpe final
		Numeros.tipo = Numeros.CONTRA;
		Util.som(m, "entity.warden.sonic_boom", c, 1.6, 0.35);
		Util.som(m, "item.trident.thunder", c, 1.5, 0.5);
		Util.som(m, "entity.player.attack.crit", c, 0.5, 1.2);
		Elemento cor = EspadaItem.naMao(p) == null ? Elemento.LUZ : EspadaItem.naMao(p).tipo;
		Util.onda(m, cor, alvo.getPos(), chefe ? 7 : 4);
		m.spawnParticles(net.minecraft.particle.ParticleTypes.FLASH, c.x, c.y, c.z, 1, 0, 0, 0, 0);
		m.spawnParticles(Po.de("faisca", 0xFFE6A0, 1.8f), c.x, c.y, c.z, 40, 0.3, 0.5, 0.3, 0.5);
		Guarda.mostrar(p, Guarda.FINAL);
		p.timeUntilRegen = Math.max(p.timeUntilRegen, 30);
		Mana.somar(p, Niveis.de(p).manaMax() * (Coliseu.sabe(p, "final") ? 0.3f : 0.12f));
		if (Coliseu.sabe(p, "final")) p.heal(p.getMaxHealth() * 0.25f);
		com.swordmasters.nivel.Missoes.anotar(p, "golpe_final");
		return dano * FINAL;
	}

	static void esquecer(UUID id) {
		QUEM.remove(id);
	}

	static void limpar() {
		QUEM.clear();
	}
}
