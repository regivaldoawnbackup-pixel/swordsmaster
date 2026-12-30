package com.swordmasters.classe;

import com.swordmasters.Agenda;
import com.swordmasters.Combate;
import com.swordmasters.Elemento;
import com.swordmasters.Mana;
import com.swordmasters.nivel.Ficha;
import com.swordmasters.nivel.Niveis;
import com.swordmasters.raridade.Infusao;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;

import java.util.List;

import static com.swordmasters.Elemento.*;
import static com.swordmasters.Util.*;
import static com.swordmasters.classe.Alvos.*;
import static com.swordmasters.classe.Estados.*;

/** As runas despertas: da Ultra Rara em diante, cada golpe pode soltar o poder da runa que está na arma. */
public final class Runas {
	public static final int DESPERTA = 4;
	private static final int[] CHANCE = {10, 14, 18, 28};
	private static final double[] FORCA = {0.5, 0.7, 0.95, 1.4};
	private static final Elemento[] OUTRAS = {FOGO, GELO, RAIO, AGUA, VENTO, TERRA, VENENO, SANGUE, LUZ, SOMBRA, ASTRAL, VAZIO};

	private Runas() {}

	/** Em %, por golpe carregado. */
	public static int chance(int r) {
		return r < DESPERTA ? 0 : CHANCE[Math.min(r, 7) - DESPERTA];
	}

	/** A cada golpe com a mão; no máximo um poder por segundo. */
	public static void acertar(PlayerEntity p, LivingEntity e) {
		if (!(p.getWorld() instanceof ServerWorld m) || p.getAttackCooldownProgress(0.5f) < 0.85f || ligado(p, "runa") || Infusao.armadura(p.getMainHandStack())) return;
		for (Infusao.Pedra x : Infusao.de(p.getMainHandStack())) {
			if (p.getRandom().nextInt(100) >= chance(x.r())) continue;
			ligar(p, "runa", 1);
			Agenda.depois(3, () -> { // logo depois do golpe, para os números não se misturarem
				if (aqui(p, m) && vale(e)) soltar(x.elemento(), x.r(), p, m, e);
			});
			return;
		}
	}

	public static void soltar(Elemento c, int r, PlayerEntity p, ServerWorld m, LivingEntity e) {
		Ficha f = Niveis.de(p);
		double d = Classes.dano(f) * FORCA[Math.clamp(r - DESPERTA, 0, 3)];
		Vec3d q = e.getPos(), meio = peito(e);
		e.timeUntilRegen = 0;
		roda(m, c, q, 0.9, 9, p.getRandom().nextFloat() * 6, 0.9);
		switch (c) {
			case FOGO -> estouro(p, m, FOGO, q, 3, d, x -> queimar(x, 5));
			case GELO -> {
				onda(m, GELO, q, 2.5);
				som(m, "block.glass.break", q, 0.8, 1);
				efeito(e, StatusEffects.SLOWNESS, 1.6, 6);
				efeito(e, StatusEffects.WEAKNESS, 1.6, 1);
				ferir(p, e, d * 0.8);
			}
			case RAIO -> {
				som(m, "entity.lightning_bolt.impact", q, 1.5, 0.8);
				ferir(p, e, d * 0.8);
				List<LivingEntity> l = perto(m, q, 7);
				l.remove(e);
				for (LivingEntity x : primeiros(preferir(l), 4)) {
					risco(m, RAIO, meio, peito(x), 0.7);
					x.timeUntilRegen = 0;
					ferir(p, x, d * 0.8);
				}
			}
			case AGUA -> {
				onda(m, AGUA, q, 3.5);
				som(m, "item.trident.riptide_1", q, 1.4, 0.8);
				Mana.somar(p, 10 + r * 3);
				for (LivingEntity x : perto(m, q, 3.2)) {
					ferir(p, x, d * 0.6);
					empurrarDe(x, p.getPos(), 0.8, 0.25);
				}
			}
			case VENTO -> {
				som(m, "entity.breeze.jump", q, 1.2, 1);
				ferir(p, e, d * 0.7);
				empurrarDe(e, p.getPos(), 0.2, 0.7);
				efeito(p, StatusEffects.SPEED, 4, 1);
				efeito(p, StatusEffects.HASTE, 4, 1);
			}
			case TERRA -> {
				onda(m, TERRA, q, 2.5);
				som(m, "block.stone.break", q, 0.6, 1.5);
				ferir(p, e, d * 0.8);
				efeito(e, StatusEffects.SLOWNESS, 1.2, 9);
				efeito(p, StatusEffects.RESISTANCE, 3, 1);
			}
			case VENENO -> {
				onda(m, VENENO, q, 3.5);
				for (LivingEntity x : perto(m, q, 3.5)) {
					efeito(x, mortoVivo(x) ? StatusEffects.WITHER : StatusEffects.POISON, 5, 1);
					ferir(p, x, d * 0.45);
				}
			}
			case SANGUE -> {
				risco(m, SANGUE, meio, p.getPos().add(0, 1, 0), 0.5);
				ferir(p, e, d * 0.7);
				p.heal(p.getMaxHealth() * (0.03f + 0.01f * (r - DESPERTA)));
			}
			case LUZ -> {
				onda(m, LUZ, q, 3.5);
				som(m, "block.amethyst_block.chime", q, 1.2, 1.5);
				ferir(p, e, d * (mortoVivo(e) ? 1.8 : 0.7));
				for (PlayerEntity x : aliados(p, 8)) x.heal(x.getMaxHealth() * 0.03f);
			}
			case SOMBRA -> {
				Habilidades.corte(m, SOMBRA, meio, p.getRandom().nextFloat() * 3, 1.8);
				som(m, "entity.player.attack.sweep", q, 0.7, 1);
				ferir(p, e, d * 1.25);
			}
			case ASTRAL -> {
				Combate.proteger(p, 2);
				risco(m, ASTRAL, q.add(2, 9, 1), q, 1);
				Agenda.depois(5, () -> estouro(p, m, ASTRAL, q, 2.6, d, x -> {}));
			}
			case VAZIO -> {
				som(m, "block.beacon.deactivate", q, 1.6, 1);
				for (int i = 0; i < 3; i++) roda(m, VAZIO, q, 3 - i, 10, i * 0.4, 0.5);
				for (LivingEntity x : perto(m, q, 6)) {
					if (x != e) empurrarDe(x, q, -0.9, 0.15);
					ferir(p, x, d * 0.5);
				}
			}
			default -> soltar(OUTRAS[p.getRandom().nextInt(OUTRAS.length)], Math.min(7, r + 1), p, m, e);
		}
	}
}
