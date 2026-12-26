package com.swordmasters.cliente;

import com.swordmasters.nivel.Ficha;
import com.swordmasters.rede.Rede;

/** Cópia do que o servidor contou, com o relógio local para as recargas andarem suaves. */
public final class Estado {
	public static Ficha ficha = new Ficha();
	static int mana = 100;
	private static long poderAte, superAte, habAte;
	private static int poderTotal, superTotal, habTotal;
	static int xpGanho;
	static long xpQuando;

	private Estado() {}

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
		habAte = agora() + b.hab() * 50L;
		habTotal = b.habTotal();
	}

	static float faltaHab() {
		return Math.max(0, habAte - agora()) / 1000f;
	}

	static float totalHab() {
		return Math.max(1, habTotal) / 20f;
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
		poderAte = superAte = habAte = 0;
		xpQuando = 0;
	}
}
