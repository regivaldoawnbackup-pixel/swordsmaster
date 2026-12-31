package com.swordmasters.cliente;

/** Abre a conta da passada para os testes. */
public final class AjudaPassada {
	private AjudaPassada() {}

	/** Velocidade do pé apoiado dividida pela do corpo: 1 é não escorregar. E a distância entre o fim de uma volta e o começo da outra. */
	public static float[] pe(float vel, boolean quatro) {
		Passada p = quatro ? Passada.quatro(vel) : Passada.de(vel, 1);
		float a = p.chao() * 0.25f, b = p.chao() * 0.75f;
		return new float[]{(p.z(b) - p.z(a)) * Passada.PX / ((b - a) / p.ritmo()) / vel, Math.abs(p.z(0.9999f) - p.z(0)), Math.abs(p.z(p.chao() + 0.0001f) - p.z(p.chao() - 0.0001f)), p.ritmo()};
	}
}
