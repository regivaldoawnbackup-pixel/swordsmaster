package com.swordmasters.nivel;

import net.minecraft.text.MutableText;
import net.minecraft.text.Text;

import java.util.Locale;

/** As 12 habilidades, de 0 a 15 pontos cada. */
public enum Hab {
	FORCA(Arvore.COMBATE, "espada_dragao"), CRITICO(Arvore.COMBATE, "laminita"), EXECUCAO(Arvore.COMBATE, "espada_sombra"), ROUBO(Arvore.COMBATE, "gema_sangue"),
	MANA(Arvore.MAGIA, "gema_agua"), REGEN(Arvore.MAGIA, "cristal_mana"), ECONOMIA(Arvore.MAGIA, "gema_vazio"), RECARGA(Arvore.MAGIA, "gema_raio"),
	VIDA(Arvore.DEFESA, "coracao_vida"), DEFESA(Arvore.DEFESA, "gema_terra"), AGIL(Arvore.DEFESA, "gema_vento"), CACADOR(Arvore.DEFESA, "gema_astral");

	public static final int MAX = 15;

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

	/** O que a habilidade faz com n pontos. */
	public Text diz(int n) {
		String k = "swordmasters.diz." + id();
		return switch (this) {
			case FORCA -> Text.translatable(k, 6 * n);
			case EXECUCAO -> Text.translatable(k, 10 * n);
			case CRITICO, RECARGA, DEFESA -> Text.translatable(k, 4 * n);
			case ROUBO -> Text.translatable(k, decimal(0.4 * n));
			case MANA -> Text.translatable(k, 20 * n);
			case REGEN -> Text.translatable(k, decimal(0.6 * n));
			case ECONOMIA -> Text.translatable(k, 5 * n);
			case VIDA -> Text.translatable(k, 2 * n);
			case CACADOR -> Text.translatable(k, 10 * n, 4 * n);
			case AGIL -> {
				MutableText t = Text.translatable(k, Math.min(100, 20 * n));
				if (n >= 3) t.append(", ").append(Text.translatable(k + ".vel", n >= 5 ? "II" : "I"));
				if (n > 5) t.append(", ").append(Text.translatable(k + ".desvio", 2 * (n - 5)));
				yield t;
			}
		};
	}
}
