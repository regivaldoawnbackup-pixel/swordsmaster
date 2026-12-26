package com.swordmasters.nivel;

import com.swordmasters.equipamento.Bonus;
import com.swordmasters.mundo.LuaDeSangue;
import com.swordmasters.monstro.Soldado;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.player.PlayerEntity;

/** Cada jogador escolhe a sua: os monstros crescem com o nível de quem luta. */
public final class Dificuldade {
	public static final int MODOS = 3;
	private static final int COMECA = 10;
	private static final float[] ESCALA = {0, 1, 1}, VIDA = {1, 1, 1.5f}, DANO = {1, 1, 1.3f}, XP = {1, 1, 1.5f};

	private Dificuldade() {}

	/** 0 até o nível 10, 1 no nível 100; depois disso continua subindo devagar. */
	private static float quanto(Ficha f) {
		return Math.max(0, (f.nivel - COMECA) / 90f);
	}

	private static boolean monstro(Entity e) {
		return e instanceof Monster && !(e instanceof Soldado);
	}

	/** Quanto o monstro aguenta a mais contra este jogador. */
	public static float vida(PlayerEntity p, LivingEntity e) {
		if (!monstro(e)) return 1;
		Ficha f = Niveis.de(p);
		return (1 + quanto(f) * ESCALA[f.dif] * (Bonus.chefe(e) ? 1.5f : 1)) * VIDA[f.dif] * LuaDeSangue.vida(e);
	}

	/** Quanto ele bate a mais. */
	public static float dano(PlayerEntity p, Entity e) {
		if (!monstro(e)) return 1;
		Ficha f = Niveis.de(p);
		return (1 + quanto(f) * ESCALA[f.dif] * 0.6f) * DANO[f.dif] * LuaDeSangue.dano(e);
	}

	public static float xp(PlayerEntity p) {
		return XP[Niveis.de(p).dif];
	}
}
