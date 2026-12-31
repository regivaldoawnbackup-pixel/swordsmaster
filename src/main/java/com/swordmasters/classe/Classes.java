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

/** Tabelas das 8 classes e dos 10 monarcas. O painel e o servidor usam as mesmas contas. */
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

	public static final List<String> LISTA = List.of("guerreiro", "assassino", "arcano", "guardiao", "sanguinario", "invocador", "arqueira", "lutador");
	/** As 8 e as duas bases que só existem até a prova do nível 10. */
	public static final List<String> TODAS = java.util.stream.Stream.concat(LISTA.stream(), java.util.stream.Stream.of("especialista", "conjurador")).toList();
	public static final List<String> MONARCAS = List.of("crepusculo", "inverno", "cinzas", "tempestade", "podridao", "lua", "aurora", "mares", "montanhas", "abismo");
	public static final int[] PASSIVA = {1, 10, 25, 30, 60}, ATIVA = {1, 15, 35, 40, 5, 30}, PASSIVA_B = {1, 5}, ATIVA_B = {1, 3, 6}, PASSIVA_M = {50, 60, 75, 90}, ATIVA_M = {50, 65, 80, 100};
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
			Map.entry("arqueira", Map.of("hab", 2.3f, "flecha", .3f, "critico", .15f, "desvio", .06f)),
			Map.entry("lutador", Map.of("hab", 2.3f, "dano", .2f, "critico", .1f, "desvio", .06f, "vida", .05f)),
			Map.entry("especialista", Map.of("hab", 2.3f, "critico", .15f, "dano", .15f)),
			Map.entry("conjurador", Map.of("hab", 2.4f, "mana", .8f, "magia", .2f)),
			Map.entry("crepusculo", Map.of("hab", .4f, "dano", .08f, "danoNoite", .1f, "mana", .4f)),
			Map.entry("inverno", Map.of("hab", .3f, "defesa", .1f, "mana", .5f, "vida", .04f)),
			Map.entry("cinzas", Map.of("hab", .5f, "dano", .12f, "explosao", .2f, "mana", .3f)),
			Map.entry("tempestade", Map.of("hab", .4f, "critico", .1f, "recarga", .08f, "desvio", .05f)),
			Map.entry("podridao", Map.of("hab", .4f, "dano", .08f, "roubo", .01f, "vida", .04f)),
			Map.entry("lua", Map.of("hab", .4f, "dano", .1f, "desvio", .08f, "vida", .04f)),
			Map.entry("aurora", Map.of("hab", .4f, "dano", .08f, "mana", .4f, "vida", .06f)),
			Map.entry("mares", Map.of("hab", .4f, "recarga", .08f, "mana", .5f, "defesa", .05f)),
			Map.entry("montanhas", Map.of("hab", .3f, "defesa", .15f, "vida", .08f, "espinhos", .1f)),
			Map.entry("abismo", Map.of("hab", .5f, "critico", .1f, "magia", .2f, "desvio", .05f)));
	/** Atributos de quem nasceu monarca. */
	private static final Map<String, Map<String, Float>> DOM = Map.of(
			"crepusculo", Map.of("dano", 8f, "danoNoite", 10f, "vida", 2f),
			"inverno", Map.of("defesa", 10f, "vida", 3f, "mana", 20f),
			"cinzas", Map.of("dano", 12f, "explosao", 25f, "vida", 2f),
			"tempestade", Map.of("critico", 8f, "recarga", 8f, "vida", 2f),
			"podridao", Map.of("dano", 6f, "roubo", 1f, "vida", 3f),
			"lua", Map.of("dano", 8f, "desvio", 5f, "vida", 2f),
			"aurora", Map.of("dano", 6f, "mana", 20f, "vida", 3f),
			"mares", Map.of("recarga", 8f, "mana", 25f, "defesa", 6f),
			"montanhas", Map.of("defesa", 12f, "vida", 4f, "espinhos", 10f),
			"abismo", Map.of("critico", 8f, "magia", 12f, "desvio", 4f));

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
		return i >= Vocacao.HABILIDADE && LISTA.contains(grupo) ? Vocacao.da(grupo).get(i - Vocacao.HABILIDADE).gasto() : GASTOS.get(grupo).get(i);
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
			case "guardiao", "aurora" -> Elemento.LUZ;
			case "sanguinario" -> Elemento.SANGUE;
			case "arqueira" -> Elemento.VENTO;
			case "especialista" -> Elemento.VENENO;
			case "conjurador", "mares" -> Elemento.AGUA;
			case "montanhas" -> Elemento.TERRA;
			case "inverno" -> Elemento.GELO;
			case "tempestade", "lutador" -> Elemento.RAIO;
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
		return ehMonarca(g) ? f.monarca.equals(g) && venceu(f) && f.nivel >= PASSIVA_M[n] : tem(f, g) ? f.nivel >= nivelPassiva(g, n) : n == 0 && Caminhos.herda(f, g);
	}

	/** O nível em que a passiva abre. */
	public static int nivelPassiva(String g, int n) {
		return ehMonarca(g) ? PASSIVA_M[n] : g.equals("especialista") || g.equals("conjurador") ? PASSIVA_B[n] : n == 3 && duplo(g) ? 1 : PASSIVA[n];
	}

	/** Força das passivas: 1,5 na classe principal com o Santo Graal; metade na que veio da classe base. */
	public static float auge(Ficha f, String c) {
		if (!tem(f, c) && Caminhos.herda(f, c)) return .5f;
		return graal(f) && f.classe.equals(c) ? AUGE : 1;
	}

	/** Guerreiro e Assassino têm uma passiva a mais, para as duas lâminas. */
	public static boolean duplo(String g) {
		return g.equals("guerreiro") || g.equals("assassino");
	}

	public static int passivas(String g) {
		return ehMonarca(g) ? 4 : g.equals("especialista") || g.equals("conjurador") ? 2 : 5;
	}

	/** As habilidades de uma classe ou monarca, na ordem do painel. */
	public static List<Ativa> doGrupo(String g, boolean suprema) {
		List<Ativa> l = new ArrayList<>();
		boolean m = ehMonarca(g);
		if (g.equals("especialista") || g.equals("conjurador")) {
			for (int i = 0; i < 3; i++) l.add(new Ativa(g, i, ATIVA_B[i]));
			return l;
		}
		for (int i = 0; i < 3; i++) l.add(new Ativa(g, i, m ? ATIVA_M[i] : ATIVA[i]));
		if (!m) for (int i = 4; i < 6; i++) l.add(new Ativa(g, i, ATIVA[i]));
		if (suprema) l.add(new Ativa(g, 3, m ? ATIVA_M[3] : GRAAL));
		return l;
	}

	/** Todas as habilidades do jogador, na ordem da troca: principal, suprema, segunda classe e monarca. */
	public static List<Ativa> ativas(Ficha f) {
		List<Ativa> l = new ArrayList<>();
		for (int d = 0; d < 3; d++) l.addAll(ativas(f, d));
		return l;
	}

	/** Primeira tecla direta de cada dono: 6 da classe principal, 5 da segunda e 4 do monarca. */
	public static final int[] TECLA = {0, 6, 11, 15};

	/** A tecla direta da k-ésima habilidade do dono; a da vocação vem depois das outras, e as que ficaram da classe base são as últimas. */
	public static int tecla(Ficha f, int dono, int k) {
		if (dono > 0) return TECLA[dono] + k;
		Ativa a = ativas(f, 0).get(k);
		return a.i >= Vocacao.HABILIDADE ? TECLA[3] : a.grupo.equals(f.classe) ? k : TECLA[3] + 1 + a.i;
	}

	/** De quem é a tecla e em que posição a habilidade está na lista dele; null se nada responde a ela. */
	public static int[] daTecla(Ficha f, int i) {
		for (int d = 0; d < 3; d++) for (int k = 0; k < ativas(f, d).size(); k++) if (tecla(f, d, k) == i) return new int[]{d, k};
		return null;
	}

	/** As habilidades de um dono só: 0 classe principal, 1 segunda classe, 2 monarca. Vazia enquanto não houver. */
	public static List<Ativa> ativas(Ficha f, int dono) {
		return switch (dono) {
			case 0 -> {
				if (f.classe.isEmpty()) yield List.of();
				List<Ativa> l = doGrupo(f.classe, true);
				if (!Caminhos.ehBase(f.classe)) for (int i = 0; i < Caminhos.HERANCA; i++) l.add(new Ativa(Caminhos.base(f.classe), i, 1));
				Vocacao.Tipo t = Vocacao.atual(f);
				if (t != null) l.add(new Ativa(f.classe, Vocacao.HABILIDADE + t.qual(), Vocacao.NIVEL));
				yield l;
			}
			case 1 -> f.classe.isEmpty() || f.segunda.isEmpty() ? List.of() : doGrupo(f.segunda, false);
			case 2 -> venceu(f) ? doGrupo(f.monarca, true) : List.of();
			default -> List.of();
		};
	}

	/** De quem é a habilidade: 0, 1, 2 ou -1. */
	public static int dono(Ficha f, String chave) {
		for (int d = 0; d < 3; d++) if (ativas(f, d).stream().anyMatch(a -> a.chave().equals(chave))) return d;
		return -1;
	}

	/** Deixa a habilidade pronta na tecla do dono dela, e diz quem é. */
	public static int apontar(Ficha f, String chave) {
		int d = dono(f, chave);
		if (d >= 0) f.ativa[d] = ativas(f, d).stream().map(Ativa::chave).toList().indexOf(chave);
		return d;
	}

	/** A habilidade na tecla daquele dono, ou null se ele ainda não existe. */
	public static Ativa escolhida(Ficha f, int dono) {
		List<Ativa> l = ativas(f, dono);
		return l.isEmpty() ? null : l.get(f.ativa[dono] < l.size() && f.ativa[dono] >= 0 ? f.ativa[dono] : 0);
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
		return (1 - 0.0015f * (f.nivel - 1)) * f.fatorRecarga() * (passiva(f, "invocador", 1) ? 1 - 0.15f * auge(f, "invocador") : 1) * Vocacao.recarga(f);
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
		if (passiva(f, "conjurador", 0)) o.merge("regenMana", 2 * auge(f, "conjurador"), Float::sum);
		if (passiva(f, "especialista", 1)) o.merge("desvio", 8f, Float::sum);
		if (passiva(f, "arcano", 0)) o.merge("mana", 50 * auge(f, "arcano"), Float::sum);
		if (Vocacao.atual(f) != null) Vocacao.atual(f).bonus().forEach((k, v) -> o.merge(k, v, Float::sum));
		if (f.dom && DOM.containsKey(f.monarca)) DOM.get(f.monarca).forEach((k, v) -> o.merge(k, v, Float::sum));
		return o;
	}
}
