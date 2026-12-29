package com.swordmasters.cliente;

import com.swordmasters.nivel.Ficha;
import com.swordmasters.rede.Rede;

/** Cópia do que o servidor contou, com o relógio local para as recargas andarem suaves. */
public final class Estado {
	public static Ficha ficha = new Ficha();
	static int mana = 100;
	private static long poderAte, superAte;
	private static int poderTotal, superTotal;
	private static final long[] habAte = new long[3];
	private static final int[] habTotal = new int[3];
	/** Céu vermelho, e quanto dele já apareceu. */
	public static boolean lua;
	private static float luaSuave;
	private static long luaAntes;
	/** Sol encoberto, e quanto do escuro já chegou. */
	public static boolean eclipse;
	private static float eclipseSuave;
	private static long eclipseAntes;
	static int xpGanho;
	static long xpQuando;

	private Estado() {}

	/** Vai de 0 a 1 em uns três segundos. */
	public static float lua() {
		long t = agora();
		float dt = Math.min(0.1f, (t - luaAntes) / 1000f);
		luaAntes = t;
		luaSuave += ((lua ? 1 : 0) - luaSuave) * Math.min(1, dt);
		return luaSuave < 0.01f ? 0 : luaSuave;
	}

	public static float eclipse() {
		long t = agora();
		float dt = Math.min(0.1f, (t - eclipseAntes) / 1000f);
		eclipseAntes = t;
		eclipseSuave += ((eclipse ? 1 : 0) - eclipseSuave) * Math.min(1, dt * 0.8f);
		return eclipseSuave < 0.01f ? 0 : eclipseSuave;
	}

	static long agora() {
		return System.nanoTime() / 1_000_000;
	}

	public static void ficha(Ficha nova) {
		int ganho = total(nova) - total(ficha);
		if (ganho > 0 && ficha.nivel > 0 && iniciada) {
			xpGanho = agora() - xpQuando < 1800 ? xpGanho + ganho : ganho;
			xpQuando = agora();
		}
		iniciada = true;
		ficha = nova;
	}

	private static boolean iniciada;

	private static int total(Ficha f) {
		int t = f.xp;
		for (int n = 1; n < f.nivel; n++) t += Ficha.custo(n);
		return t;
	}

	static void barra(Rede.BarraPayload b) {
		mana = b.mana();
		poderAte = agora() + b.poder() * 50L;
		superAte = agora() + b.superp() * 50L;
		poderTotal = b.poderTotal();
		superTotal = b.superTotal();
		for (int d = 0; d < 3; d++) {
			habAte[d] = agora() + b.hab().get(d * 2) * 50L;
			habTotal[d] = b.hab().get(d * 2 + 1);
		}
	}

	static float faltaHab(int dono) {
		return Math.max(0, habAte[dono] - agora()) / 1000f;
	}

	static float totalHab(int dono) {
		return Math.max(1, habTotal[dono]) / 20f;
	}

	/** Segundos que faltam para o poder ou o superpoder voltar. */
	static float falta(boolean ehSuper) {
		return Math.max(0, (ehSuper ? superAte : poderAte) - agora()) / 1000f;
	}

	static float total(boolean ehSuper) {
		return Math.max(1, ehSuper ? superTotal : poderTotal) / 20f;
	}

	static void limpar() {
		ficha = new Ficha();
		iniciada = false;
		mana = 100;
		lua = eclipse = false;
		eclipseSuave = 0;
		luaSuave = 0;
		poderAte = superAte = 0;
		java.util.Arrays.fill(habAte, 0);
		xpQuando = 0;
	}
}
