package com.swordmasters;

/** Ajustes de cada elemento, com os mesmos números do addon. */
public enum Elemento {
	//      força  poder super  estilo          cor de partícula (RGB)
	FOGO   (2.12f,  6,   25, Estilo.KATANA,   0xFF8F1F),
	GELO   (2.04f,  8,   25, Estilo.ESPADA,   0x8FDCFF),
	RAIO   (2.21f,  5,   30, Estilo.ESPADA,   0xFFE135),
	VENENO (1.95f,  8,   25, Estilo.ADAGA,    0x74CF2C),
	VENTO  (1.78f,  4,   25, Estilo.KATANA,   0xCDF2EA),
	TERRA  (1.70f,  7,   25, Estilo.ESPADA,   0x8C6B47),
	AGUA   (1.87f,  6,   25, Estilo.ESPADA,   0x38B4F5),
	SOMBRA (2.55f,  4,   30, Estilo.ADAGA,    0x9A56E0),
	LUZ    (2.38f, 12,   30, Estilo.ESPADA,   0xFFF0A8),
	SANGUE (2.29f,  8,   35, Estilo.KATANA,   0xF2545B),
	ASTRAL (2.63f,  6,   35, Estilo.LANCA,    0xB9C8FF),
	VAZIO  (2.72f,  9,   40, Estilo.FOICE,    0x12908A),
	WITHER (2.98f,  7,   40, Estilo.TRIDENTE, 0x5D6A75),
	DRAGAO (3.06f,  8,   40, Estilo.MONTANTE, 0x5A4672),
	CAOS   (2.89f,  4,   45, Estilo.ESPADA,   0xC04DFF),
	SUPREMO(4.00f,  6,   40, Estilo.FOICE,    0xC04DFF),
	/** Só existe como parceiro da Espada do Vazio + Trindade. */
	TRINDADE(0,     0,    0, Estilo.ESPADA,   0xFF4058);

	public enum Estilo { ESPADA, KATANA, ADAGA, LANCA, FOICE, TRIDENTE, MONTANTE }

	public final float forca;
	public final int recarga;
	public final int superRecarga;
	public final Estilo estilo;
	public final int cor;

	Elemento(float forca, int recarga, int superRecarga, Estilo estilo, int cor) {
		this.forca = forca;
		this.recarga = recarga;
		this.superRecarga = superRecarga;
		this.estilo = estilo;
		this.cor = cor;
	}

	public String id() {
		return name().toLowerCase(java.util.Locale.ROOT);
	}

	public static Elemento de(String id) {
		return valueOf(id.toUpperCase(java.util.Locale.ROOT));
	}

	/** Parceiro usado quando a espada não tem uma fusão escolhida. */
	public Elemento parceiro() {
		return switch (this) {
			case FOGO -> TERRA;
			case TERRA -> FOGO;
			case RAIO -> VENTO;
			case VENTO -> RAIO;
			case GELO -> AGUA;
			case AGUA -> GELO;
			case VENENO -> SANGUE;
			case SANGUE -> VENENO;
			case LUZ -> SOMBRA;
			case SOMBRA -> LUZ;
			case ASTRAL -> VAZIO;
			case DRAGAO -> WITHER;
			case WITHER -> DRAGAO;
			case CAOS -> LUZ;
			case VAZIO -> ASTRAL;
			default -> VAZIO;
		};
	}
}
