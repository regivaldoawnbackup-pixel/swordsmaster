package com.swordmasters;

/** Tabela das espadas: para mudar dano, velocidade ou recarga, edite só aqui. */
public enum Elemento {
	//    id               dano  velocidade  recarga (segundos)
	FOGO ("espada_fogo",   5,    -2.4f,      8),
	GELO ("espada_gelo",   4,    -2.4f,      10),
	RAIO ("espada_raio",   5,    -2.4f,      12),
	AGUA ("espada_agua",   4,    -2.2f,      15),
	VENTO("espada_vento",  3,    -1.8f,      5),
	TERRA("espada_terra",  7,    -2.9f,      14),
	LUZ  ("espada_luz",    4,    -2.4f,      14),
	SOMBRA("espada_sombra", 5,   -2.2f,      18);

	public final String id;
	public final int danoBase;
	public final float velocidade;
	public final int recargaTicks;

	Elemento(String id, int danoBase, float velocidade, int recargaSegundos) {
		this.id = id;
		this.danoBase = danoBase;
		this.velocidade = velocidade;
		this.recargaTicks = recargaSegundos * 20;
	}
}
