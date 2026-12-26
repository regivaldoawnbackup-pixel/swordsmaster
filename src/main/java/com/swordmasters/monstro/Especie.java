package com.swordmasters.monstro;

import java.util.ArrayList;
import java.util.List;

/** Uma linha de monstros.txt. */
public record Especie(String id, float vida, float dano, double velocidade, float largura, float altura, float escala, boolean semFogo, boolean mortoVivo, boolean chefe,
		double firmeza, int xp, int xpHabilidade, int cor1, int cor2, List<String> animacoes, List<Saque> saque) {
	public record Saque(List<String> itens, int min, int max) {}

	/** O jogo não aceita mais de 1024 de vida: acima disso, o dano recebido diminui na mesma proporção. */
	public static final float VIDA_MAX = 1000;

	public float vidaNoJogo() {
		return Math.min(vida, VIDA_MAX);
	}

	public float fatorDano() {
		return vidaNoJogo() / vida;
	}

	static Especie ler(String l) {
		String[] c = l.split(" ");
		List<Saque> s = new ArrayList<>();
		if (!c[16].equals("-")) for (String x : c[16].split(",")) {
			String[] q = x.split("\\*");
			s.add(new Saque(List.of(q[0].split("/")), Integer.parseInt(q[1]), Integer.parseInt(q[2])));
		}
		return new Especie(c[0], Float.parseFloat(c[1]), Float.parseFloat(c[2]), Double.parseDouble(c[3]), Float.parseFloat(c[4]), Float.parseFloat(c[5]), Float.parseFloat(c[6]),
				c[7].equals("1"), c[8].equals("1"), c[9].equals("1"), Double.parseDouble(c[10]), Integer.parseInt(c[11]), Integer.parseInt(c[12]),
				Integer.parseInt(c[13].substring(1), 16), Integer.parseInt(c[14].substring(1), 16), List.of(c[15].split(",")), s);
	}
}
