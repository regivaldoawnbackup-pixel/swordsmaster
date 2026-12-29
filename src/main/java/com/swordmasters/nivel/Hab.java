package com.swordmasters.nivel;

import net.minecraft.text.MutableText;
import net.minecraft.text.Text;

import java.util.Locale;

/** Os atributos: até 100 pontos cada um; Força, Vitalidade e Mana Máxima não têm limite. Cada classe usa uma parte deles (Caminhos). */
public enum Hab {
	FORCA(Arvore.COMBATE, "espada_dragao"), CRITICO(Arvore.COMBATE, "laminita"), EXECUCAO(Arvore.COMBATE, "espada_sombra"), ROUBO(Arvore.COMBATE, "gema_sangue"),
	MANA(Arvore.MAGIA, "gema_agua"), REGEN(Arvore.MAGIA, "cristal_mana"), ECONOMIA(Arvore.MAGIA, "gema_vazio"), RECARGA(Arvore.MAGIA, "gema_raio"),
	VIDA(Arvore.DEFESA, "coracao_vida"), DEFESA(Arvore.DEFESA, "gema_terra"), AGIL(Arvore.DEFESA, "gema_vento"), CACADOR(Arvore.DEFESA, "gema_astral"),
	/** Ficam no fim para não mudar o número dos outros. */
	VELOCIDADE(Arvore.COMBATE, "adaga_vento"),
	FURIA(Arvore.COMBATE, "gema_fogo"), SOMBRA(Arvore.COMBATE, "gema_sombra"), FLECHA(Arvore.COMBATE, "vendaval"), COMANDO(Arvore.COMBATE, "orbe_laminas"),
	MAGIA(Arvore.MAGIA, "gema_astral"), CURA(Arvore.MAGIA, "coracao_vida"), ESPINHOS(Arvore.DEFESA, "gema_veneno");

	/** Os que existiam antes de cada classe ter os seus: valem para quem ainda não escolheu. */
	public static final java.util.List<Hab> ANTIGOS = java.util.List.of(FORCA, CRITICO, EXECUCAO, ROUBO, MANA, REGEN, ECONOMIA, RECARGA, VIDA, DEFESA, AGIL, CACADOR, VELOCIDADE);
	/** Quanto o foco da classe rende a mais. */
	public static final float FOCO = 1.25f;

	public static final int MAX = 100;
	/** Até 15 pontos cada um vale cheio; até 25, 1%; daí até 100 falta pouco para o teto, e ele nunca chega a 100%. */
	private static final int CHEIO = 15, MEIO = 25;
	/** Quanto cada ponto de Força soma ao dano. */
	public static final float POR_FORCA = 0.08f;

	public boolean semLimite() {
		return this == VIDA || this == MANA || this == FORCA;
	}

	public int limite() {
		return semLimite() ? 1_000_000 : MAX;
	}

	private static float porCento(int n, int cada, float teto) {
		float meio = cada * CHEIO + MEIO - CHEIO;
		return n <= MEIO ? cada * Math.min(n, CHEIO) + Math.max(0, n - CHEIO) : meio + (teto - meio) * (n - MEIO) / (MAX - MEIO);
	}

	/** Cheio até 25 pontos, mais devagar depois. */
	private static float devagar(int n, float cada, float depois) {
		return cada * Math.min(n, MEIO) + depois * Math.max(0, n - MEIO);
	}

	public static float forca(float n) {
		return 1 + POR_FORCA * n;
	}

	public static float defesa(int n) {
		return porCento(n, 4, 85);
	}

	public static float recarga(int n) {
		return porCento(n, 4, 85);
	}

	public static float economia(int n) {
		return porCento(n, 5, 95);
	}

	/** Chance de crítico, em %; depois de 25 pontos é o crítico que fica mais forte. */
	public static float critico(int n) {
		return Math.min(100, 4 * n);
	}

	/** Por quanto o crítico multiplica o dano. */
	public static float forcaCritico(int n) {
		return 2 + 0.02f * Math.max(0, n - MEIO);
	}

	public static float execucao(int n) {
		return devagar(n, 10, 4);
	}

	public static float roubo(int n) {
		return devagar(n, 0.4f, 0.2f);
	}

	public static float velocidade(int n) {
		return devagar(n, 3, 1);
	}

	public static float xp(int n) {
		return devagar(n, 10, 4);
	}

	/** Chance de gema extra; acima de 100% pode vir a segunda. */
	public static float gema(int n) {
		return devagar(n, 4, 1);
	}

	/** Chance de desviar, a partir de 6 pontos de Agilidade. */
	public static float desvio(int n) {
		return n <= 5 ? 0 : n <= MEIO ? Math.min(20, 2 * (n - 5)) + Math.max(0, n - CHEIO) : 30 + 20f * (n - MEIO) / (MAX - MEIO);
	}

	/** Quanto n pontos rendem, na unidade do atributo; com o foco da classe, 25% a mais, sem passar do teto. */
	public float rende(int n, boolean foco) {
		float v = switch (this) {
			case FORCA -> 100 * POR_FORCA * n;
			case CRITICO -> critico(n);
			case EXECUCAO -> execucao(n);
			case ROUBO -> roubo(n);
			case MANA -> 20 * n;
			case REGEN -> 0.6f * n;
			case ECONOMIA -> economia(n);
			case RECARGA -> recarga(n);
			case VIDA -> 2 * n;
			case DEFESA -> defesa(n);
			case AGIL -> desvio(n);
			case CACADOR -> xp(n);
			case VELOCIDADE -> velocidade(n);
			case FURIA, ESPINHOS -> devagar(n, 3, 1);
			case SOMBRA, FLECHA, MAGIA, COMANDO -> devagar(n, 4, 1.5f);
			case CURA -> devagar(n, 2, 1);
		};
		if (!foco) return v;
		float teto = switch (this) {
			case CRITICO -> 100;
			case ECONOMIA -> 95;
			case RECARGA, DEFESA -> 90;
			case AGIL -> 60;
			default -> Float.MAX_VALUE;
		};
		return Math.max(v, Math.min(teto, v * FOCO));
	}

	/** O multiplicador do crítico, já com o foco. */
	public static float forcaCritico(int n, boolean foco) {
		return forcaCritico(n) + (foco && n > 0 ? 0.25f : 0);
	}

	public enum Arvore {
		COMBATE(0xFFFF4D5E), MAGIA(0xFF4DA3FF), DEFESA(0xFF4DDB8A);

		public final int cor;

		Arvore(int cor) {
			this.cor = cor;
		}

		public Text nome() {
			return Text.translatable("swordmasters.arvore." + name().toLowerCase(Locale.ROOT));
		}
	}

	public final Arvore arvore;
	public final String icone;

	Hab(Arvore arvore, String icone) {
		this.arvore = arvore;
		this.icone = icone;
	}

	public String id() {
		return name().toLowerCase(Locale.ROOT);
	}

	public Text nome() {
		return Text.translatable("swordmasters.hab." + id());
	}

	private static String decimal(double v) {
		return String.format(Locale.ROOT, "%.1f", v);
	}

	/** Sem casa decimal quando o número é inteiro. */
	public static String conta(float v) {
		return Math.abs(v - Math.round(v)) < 0.05f ? "" + Math.round(v) : decimal(v);
	}

	/** O que a habilidade faz com n pontos. */
	public Text diz(int n) {
		return diz(n, false);
	}

	public Text diz(int n, boolean foco) {
		String k = "swordmasters.diz." + id();
		float v = rende(n, foco);
		return switch (this) {
			case CRITICO -> n > MEIO ? Text.translatable(k + ".mais", conta(forcaCritico(n, foco) * 100)) : Text.translatable(k, conta(v));
			case ROUBO, REGEN -> Text.translatable(k, decimal(v));
			case CACADOR -> Text.translatable(k, conta(v), conta(gema(n)));
			case AGIL -> {
				MutableText t = Text.translatable(k, Math.min(100, 20 * n));
				if (n >= 3) t.append(", ").append(Text.translatable(k + ".vel", n >= 5 ? "II" : "I"));
				if (n > 5) t.append(", ").append(Text.translatable(k + ".desvio", conta(v)));
				yield t;
			}
			default -> Text.translatable(k, conta(v));
		};
	}
}
