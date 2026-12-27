package com.swordmasters.classe;

import com.swordmasters.Dados;
import com.swordmasters.Elemento;
import com.swordmasters.nivel.Ficha;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Tabelas das 6 classes e dos 6 monarcas. O painel e o servidor usam as mesmas contas. */
public final class Classes {
	public record Gasto(int mana, float seg) {}

	/** Uma habilidade que o jogador pode ter: de quem é, qual delas e em que nível abre. */
	public record Ativa(String grupo, int i, int nivel) {
		public String chave() {
			return grupo + i;
		}

		public Text nome() {
			return tr("hc." + grupo + "." + i);
		}

		public Text diz() {
			return tr("hc." + grupo + "." + i + ".diz");
		}

		public Gasto gasto() {
			return Classes.gasto(grupo, i);
		}
	}

	public static final List<String> LISTA = List.of("guerreiro", "assassino", "arcano", "guardiao", "sanguinario", "invocador");
	public static final List<String> MONARCAS = List.of("crepusculo", "inverno", "cinzas", "tempestade", "podridao", "lua");
	public static final int[] PASSIVA = {1, 10, 25, 1}, ATIVA = {1, 15, 35, 40, 5, 30}, PASSIVA_M = {50, 60, 75}, ATIVA_M = {50, 65, 80, 100};
	public static final int PROVA = 25, CHAVE = 35, GRAAL = 40, MONARCA = 50, PONTOS_DOM = 10;
	private static final float AUGE = 1.5f;
	private static final Map<String, List<Gasto>> GASTOS = new HashMap<>();
	/** Quanto cada atributo cresce por nível. */
	private static final Map<String, Map<String, Float>> CRESCE = Map.ofEntries(
			Map.entry("guerreiro", Map.of("hab", 2.2f, "dano", .25f, "critico", .08f, "defesa", .05f, "vida", .05f)),
			Map.entry("assassino", Map.of("hab", 2.4f, "critico", .2f, "desvio", .1f, "dano", .15f)),
			Map.entry("arcano", Map.of("hab", 2.6f, "mana", 1f, "magia", .3f, "regenMana", .02f)),
			Map.entry("guardiao", Map.of("hab", 1.9f, "defesa", .2f, "vida", .08f, "espinhos", .15f)),
			Map.entry("sanguinario", Map.of("hab", 2.1f, "dano", .15f, "roubo", .02f, "vida", .05f)),
			Map.entry("invocador", Map.of("hab", 2.3f, "recarga", .12f, "mana", .6f, "magia", .2f)),
			Map.entry("crepusculo", Map.of("hab", .4f, "dano", .08f, "danoNoite", .1f, "mana", .4f)),
			Map.entry("inverno", Map.of("hab", .3f, "defesa", .1f, "mana", .5f, "vida", .04f)),
			Map.entry("cinzas", Map.of("hab", .5f, "dano", .12f, "explosao", .2f, "mana", .3f)),
			Map.entry("tempestade", Map.of("hab", .4f, "critico", .1f, "recarga", .08f, "desvio", .05f)),
			Map.entry("podridao", Map.of("hab", .4f, "dano", .08f, "roubo", .01f, "vida", .04f)),
			Map.entry("lua", Map.of("hab", .4f, "dano", .1f, "desvio", .08f, "vida", .04f)));
	/** Atributos de quem nasceu monarca. */
	private static final Map<String, Map<String, Float>> DOM = Map.of(
			"crepusculo", Map.of("dano", 8f, "danoNoite", 10f, "vida", 2f),
			"inverno", Map.of("defesa", 10f, "vida", 3f, "mana", 20f),
			"cinzas", Map.of("dano", 12f, "explosao", 25f, "vida", 2f),
			"tempestade", Map.of("critico", 8f, "recarga", 8f, "vida", 2f),
			"podridao", Map.of("dano", 6f, "roubo", 1f, "vida", 3f),
			"lua", Map.of("dano", 8f, "desvio", 5f, "vida", 2f));

	private Classes() {}

	public static void carregar() {
		for (String l : Dados.linhas("habilidades.txt")) {
			String[] c = l.split(" ");
			GASTOS.computeIfAbsent(c[0], k -> new ArrayList<>()).add(new Gasto(Integer.parseInt(c[2]), Float.parseFloat(c[3])));
		}
	}

	static MutableText tr(String k, Object... a) {
		return Text.translatable("swordmasters." + k, a);
	}

	public static Gasto gasto(String grupo, int i) {
		return GASTOS.get(grupo).get(i);
	}

	public static boolean ehMonarca(String g) {
		return MONARCAS.contains(g);
	}

	public static Text nome(String g) {
		return tr((ehMonarca(g) ? "monarca." : "classe.") + g);
	}

	public static Elemento cor(String g) {
		return switch (g) {
			case "guerreiro", "cinzas" -> Elemento.FOGO;
			case "assassino", "crepusculo" -> Elemento.SOMBRA;
			case "arcano", "lua" -> Elemento.ASTRAL;
			case "guardiao" -> Elemento.LUZ;
			case "sanguinario" -> Elemento.SANGUE;
			case "inverno" -> Elemento.GELO;
			case "tempestade" -> Elemento.RAIO;
			case "podridao" -> Elemento.VENENO;
			default -> Elemento.VAZIO;
		};
	}

	// ---------- O que cada um tem ----------
	public static boolean tem(Ficha f, String c) {
		return f.classe.equals(c) || f.segunda.equals(c);
	}

	public static boolean provou(Ficha f) {
		return f.fez.contains("arauto") && f.nivel >= PROVA && !f.classe.isEmpty();
	}

	public static boolean venceu(Ficha f) {
		return !f.monarca.isEmpty() && f.fez.contains("guarda_" + f.monarca);
	}

	public static boolean graal(Ficha f) {
		return !f.classe.isEmpty() && f.nivel >= GRAAL;
	}

	public static boolean passiva(Ficha f, String g, int n) {
		return ehMonarca(g) ? f.monarca.equals(g) && venceu(f) && f.nivel >= PASSIVA_M[n] : tem(f, g) && f.nivel >= PASSIVA[n];
	}

	/** Força das passivas: 1,5 na classe principal com o Santo Graal. */
	public static float auge(Ficha f, String c) {
		return graal(f) && f.classe.equals(c) ? AUGE : 1;
	}

	/** Guerreiro e Assassino têm uma passiva e duas habilidades a mais, para as duas lâminas. */
	public static boolean duplo(String g) {
		return g.equals("guerreiro") || g.equals("assassino");
	}

	public static int passivas(String g) {
		return duplo(g) ? 4 : 3;
	}

	/** As habilidades de uma classe ou monarca, na ordem do painel. */
	public static List<Ativa> doGrupo(String g, boolean suprema) {
		List<Ativa> l = new ArrayList<>();
		boolean m = ehMonarca(g);
		for (int i = 0; i < 3; i++) l.add(new Ativa(g, i, m ? ATIVA_M[i] : ATIVA[i]));
		if (duplo(g)) for (int i = 4; i < 6; i++) l.add(new Ativa(g, i, ATIVA[i]));
		if (suprema) l.add(new Ativa(g, 3, m ? ATIVA_M[3] : GRAAL));
		return l;
	}

	/** Todas as habilidades do jogador, na ordem da troca: principal, suprema, segunda classe e monarca. */
	public static List<Ativa> ativas(Ficha f) {
		List<Ativa> l = new ArrayList<>();
		if (!f.classe.isEmpty()) {
			l.addAll(doGrupo(f.classe, true));
			if (!f.segunda.isEmpty()) l.addAll(doGrupo(f.segunda, false));
		}
		if (venceu(f)) l.addAll(doGrupo(f.monarca, true));
		return l;
	}

	/** A habilidade escolhida, ou null sem classe. */
	public static Ativa escolhida(Ficha f) {
		List<Ativa> l = ativas(f);
		return l.isEmpty() ? null : l.get(f.ativa < l.size() && f.ativa >= 0 ? f.ativa : 0);
	}

	// ---------- Crescimento ----------
	private static float hab(String g, float senao) {
		return CRESCE.containsKey(g) ? CRESCE.get(g).get("hab") : senao;
	}

	/** Dano base das habilidades: 20 no nível 1. */
	public static double dano(Ficha f) {
		return 20 + (f.nivel - 1) * (hab(f.classe, 2) + hab(f.monarca, 0));
	}

	public static float espera(Ficha f) {
		return (1 - 0.0015f * (f.nivel - 1)) * f.fatorRecarga() * (passiva(f, "invocador", 1) ? 1 - 0.15f * auge(f, "invocador") : 1);
	}

	/** O que a classe, a segunda classe (pela metade) e o monarca somam aos atributos. */
	public static Map<String, Float> crescimento(Ficha f) {
		Map<String, Float> o = new HashMap<>();
		String[] quem = {f.classe, f.segunda, f.monarca};
		for (int i = 0; i < 3; i++) {
			float vezes = (i == 1 ? 0.5f : 1) * (f.nivel - 1);
			if (CRESCE.containsKey(quem[i])) CRESCE.get(quem[i]).forEach((k, v) -> {
				if (!k.equals("hab")) o.merge(k, v * vezes, Float::sum);
			});
		}
		o.replaceAll((k, v) -> {
			float casas = k.equals("vida") || k.equals("mana") ? 1 : k.equals("roubo") || k.equals("regenMana") ? 100 : 10;
			return casas == 1 ? (float) Math.floor(v + 1e-4) : Math.round(v * casas) / casas;
		});
		o.values().removeIf(v -> v == 0);
		if (passiva(f, "arcano", 0)) o.merge("mana", 50 * auge(f, "arcano"), Float::sum);
		if (f.dom && DOM.containsKey(f.monarca)) DOM.get(f.monarca).forEach((k, v) -> o.merge(k, v, Float::sum));
		return o;
	}
}
