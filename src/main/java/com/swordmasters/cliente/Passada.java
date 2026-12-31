package com.swordmasters.cliente;

import net.minecraft.util.math.MathHelper;

/**
 * A passada certa para cada velocidade. Enquanto está no chão, o pé anda para trás exatamente na velocidade em que o corpo
 * vai para a frente: por isso ele não escorrega. O ritmo sai dessa conta, e não o contrário.
 * As medidas são em pixels, para uma perna de 12.
 */
record Passada(float chao, float abre, float ritmo) {
	/** Um pixel do jogador, em blocos. */
	static final float PX = 0.9375f / 16;
	private static final float[] VEL = {0, 0.065f, 0.13f, 0.216f, 0.28f, 0.45f, 0.8f};
	private static final float[] NO_CHAO = {0.64f, 0.60f, 0.54f, 0.46f, 0.38f, 0.31f, 0.27f}, ABRE = {2.6f, 4.4f, 5.8f, 7.0f, 7.6f, 8.4f, 9.0f};
	private static final float[] CHAO4 = {0.70f, 0.66f, 0.60f, 0.50f, 0.42f, 0.33f, 0.28f}, ABRE4 = {2, 3.4f, 4.6f, 5.6f, 6.2f, 6.8f, 7.2f};

	private static float em(float[] t, float v) {
		int i = 0;
		while (i < VEL.length - 2 && v > VEL[i + 1]) i++;
		float k = MathHelper.clamp((v - VEL[i]) / (VEL[i + 1] - VEL[i]), 0, 1);
		return t[i] + (t[i + 1] - t[i]) * k;
	}

	/** Duas pernas. vel em blocos por tique, já na medida do jogador; encolhe diminui o passo de quem anda de lado ou agachado. */
	static Passada de(float vel, float encolhe) {
		float c = em(NO_CHAO, vel), a = em(ABRE, vel) * encolhe;
		return new Passada(c, a, Math.min(0.19f, vel * c / (2 * a * PX)));
	}

	/** Quatro patas. */
	static Passada quatro(float vel) {
		float c = em(CHAO4, vel), a = em(ABRE4, vel);
		return new Passada(c, a, Math.min(0.20f, vel * c / (2 * a * PX)));
	}

	/** Onde o pé está na fase f: -abre é o ponto mais à frente. No ar ele sai já indo para trás e volta recolhendo, sem tranco. */
	float z(float f) {
		f = MathHelper.floorMod(f, 1);
		if (f < chao) return -abre + 2 * abre * f / chao;
		float t = (f - chao) / (1 - chao), t2 = t * t, t3 = t2 * t, m = Math.min(2 * abre, 0.9f * abre * (1 - chao) / chao);
		return (4 * t3 - 6 * t2 + 1) * abre + (2 * t3 - 3 * t2 + t) * m;
	}

	/** Quanto o pé está erguido, de 0 a 1: sobe depressa e desce devagar. */
	float sobe(float f) {
		f = MathHelper.floorMod(f, 1);
		return f < chao ? 0 : MathHelper.sin(MathHelper.PI * (float) Math.pow((f - chao) / (1 - chao), 0.8f));
	}

	/** 1 com o pé da fase 0 lá na frente, -1 com ele atrás: os braços e os ombros vão ao contrário dele. */
	float frente(float fase) {
		return MathHelper.cos(MathHelper.TAU * (fase - (chao - 0.5f) / 2));
	}

	/** 1 com o corpo no ponto mais baixo: no meio de cada apoio. */
	float baixo(float fase) {
		return MathHelper.cos(2 * MathHelper.TAU * (fase - chao / 2));
	}

	/** 1 com o peso todo no pé da fase 0, -1 no outro. */
	float peso(float fase) {
		return MathHelper.cos(MathHelper.TAU * (fase - chao / 2));
	}
}
