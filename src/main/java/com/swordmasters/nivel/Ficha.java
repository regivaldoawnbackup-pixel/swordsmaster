package com.swordmasters.nivel;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import net.minecraft.text.Text;

import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

/** Nível, pontos e missões de um jogador. O servidor guarda; o painel recebe uma cópia. */
public class Ficha {
	private static final int[] TITULOS = {200, 175, 150, 125, 100, 75, 50, 35, 20, 10, 1};

	public int nivel = 1;
	public int xp;
	public int frutoVida;
	public int frutoMana;
	public long turbo;
	public boolean barra = true;
	/** Quantidade de partículas do mundo; só viaja para o painel, não é salva aqui. */
	public int efeitos;
	/** Classe principal, segunda classe e monarca; vazio enquanto não houver. */
	public String classe = "", segunda = "", monarca = "";
	/** O caminho escolhido no nível 100, e se o brasão dele fica escondido. */
	public String vocacao = "";
	public boolean semBrasao;
	/** Habilidade escolhida de cada um: classe principal, segunda classe e monarca. */
	public final int[] ativa = new int[3];
	/** Magia escolhida no livro. */
	public int magia;
	/** Nasceu monarca: ganha atributos e 10 pontos. */
	public boolean dom;
	/** Companheiros domados, na ordem em que vieram. */
	public final Map<String, Amigo> pets = new java.util.LinkedHashMap<>();
	/** Maior andar vencido na masmorra e para onde voltar ao sair dela. */
	public int andar;
	public String volta = "";
	/** Dificuldade: 0 tranquila, 1 normal, 2 pesadelo. */
	public int dif = 1;
	/** O que já comprou do mercador hoje. */
	public long diaCompra = -1;
	public int[] compras = new int[0];
	/** Caça do dia do Quadro de Caça: presa, quantas faltam e o dia em que foi pega. */
	public String caca = "";
	public int cacaFalta;
	public long cacaDia = -1;
	/** Pedidos da vila: etapa, aceito e contagem de cada ofício; e quantas vezes defendeu uma vila. */
	public NbtCompound pedidos = new NbtCompound();
	/** O pacto de dupla: com quem, o nome dele e quantas missões os dois já cumpriram. */
	public NbtCompound pacto = new NbtCompound();
	public int defesas;
	/** Só no painel: o clã e a Lua de Sangue. */
	public NbtCompound cla = new NbtCompound();
	public boolean semLua;
	/** Só no painel: os recordes da masmorra. */
	public NbtCompound recordes = new NbtCompound();
	/** Só no painel: andar, fase, onda, vivos e segundos que faltam; null fora da masmorra. */
	public int[] masmorra;
	public String petAtivo = "", petUltimo = "";
	/** Onde a fenda do guardião se abriu; null se ainda não foi procurada. */
	public int[] fenda;
	private final int[] hab = new int[Hab.values().length];
	/** Soma de artefatos e armaduras, refeita a cada segundo no servidor. */
	public Map<String, Float> bonus = new HashMap<>();
	public Set<String> artefatos = new HashSet<>();
	/** Menor nível do conjunto elemental vestido; 0 sem conjunto. */
	public int conjunto;
	/** Em que primeiro passo está, e se desligou o cartão. */
	public int passo;
	public boolean semGuia;
	/** Sem os números de dano; sem a conta de golpes. */
	public boolean semNumeros, semGolpes;
	/** Prefere o clique comum do jogo, sem o golpe com peso. */
	public boolean semEsgrima, semCorpo, semMovimento;
	/** Pontos postos em cada talento da classe, e os que vieram de fora do nível. */
	public final int[] talentos = new int[15];
	public int talentoExtra;
	/** Campanha: capítulo atual, etapa (0 falta começar, 1 em andamento, 2 falta receber), a conta do capítulo e o final escolhido. */
	public int historia, histEtapa, histConta, histFim;
	/** Chefes vencidos: maior revanche e melhor tempo em ticks. E a revanche escolhida em cada pedestal. */
	public NbtCompound chefes = new NbtCompound(), escolha = new NbtCompound();

	/** Maior revanche vencida; 0 é a luta normal e -1 é nunca. */
	public int revanche(String chefe) {
		return chefes.contains(chefe) ? chefes.getCompound(chefe).getInt("r") : fez.contains(chefe) ? 0 : -1;
	}

	public int recorde(String chefe) {
		return chefes.getCompound(chefe).getInt("t");
	}

	public void anotarChefe(String chefe, int r, int ticks) {
		NbtCompound n = new NbtCompound();
		n.putInt("r", r);
		n.putInt("t", ticks);
		n.putInt("v", chefes.getCompound(chefe).getInt("v") + 1);
		chefes.put(chefe, n);
	}

	/** Quantas de cada criatura já derrotou. */
	public NbtCompound abates = new NbtCompound();

	/** De onde partiu para o Reino Partido: x y z giro. */
	public String ancora = "";

	/** Já ganhou o livro-guia. */
	public boolean livro;
	public final Set<String> feitas = new LinkedHashSet<>();
	public final Set<String> fez = new LinkedHashSet<>();

	public static class Amigo {
		public int nivel = 1, xp;
		public String nome = "";
	}

	public float bonus(String k) {
		return bonus.getOrDefault(k, 0f);
	}

	/** XP que falta para sair do nível n. O nível não tem limite; aqui só se evita passar do maior número que cabe na ficha. */
	public static int custo(int n) {
		return (int) Math.min(Integer.MAX_VALUE, 40 + n * 20L);
	}

	public static int ganhos(int nivel) {
		return nivel + nivel / 5;
	}

	public static int faixa(int nivel) {
		for (int t : TITULOS) if (nivel >= t) return t;
		return 1;
	}

	public Text titulo() {
		return Text.translatable("swordmasters.titulo." + faixa(nivel));
	}

	public int hab(Hab h) {
		return hab[h.ordinal()];
	}

	/** Quanto o atributo rende agora, com o foco da classe. */
	public float rende(Hab h) {
		return h.rende(hab(h), com.swordmasters.classe.Caminhos.foco(this, h));
	}

	/** Por quanto os pontos multiplicam o dano: Força em tudo, Mana nas magias das classes de magia, e um pouco da Vitalidade no Guardião. */
	public float poder(boolean magia) {
		float n = hab(Hab.FORCA) * (com.swordmasters.classe.Caminhos.foco(this, Hab.FORCA) ? Hab.FOCO : 1);
		if (magia && com.swordmasters.classe.Caminhos.mago(this)) n += hab(Hab.MANA);
		if (com.swordmasters.classe.Caminhos.foco(this, Hab.VIDA)) n += 0.4f * hab(Hab.VIDA);
		return Hab.forca(n);
	}

	/** Pontos que voltaram porque a classe não usa mais aquele atributo; o jogador é avisado e isto zera. */
	public int devolvidos;

	/** Devolve os pontos postos em atributos que esta classe não tem. */
	public int ajustar() {
		var pode = com.swordmasters.classe.Caminhos.atributos(this);
		int n = 0;
		for (Hab h : Hab.values()) if (hab[h.ordinal()] > 0 && !pode.contains(h)) {
			n += hab[h.ordinal()];
			hab[h.ordinal()] = 0;
		}
		devolvidos += n;
		return n;
	}

	public int gastos() {
		int s = 0;
		for (int n : hab) s += n;
		return s;
	}

	public int pontos() {
		return ganhos(nivel) + (dom ? com.swordmasters.classe.Classes.PONTOS_DOM : 0) - gastos();
	}

	/** Só melhora se couber e houver pontos. */
	public boolean melhorar(Hab h, int n) {
		if (n < 1 || n > pontos() || hab(h) + n > h.limite() || !com.swordmasters.classe.Caminhos.atributos(this).contains(h)) return false;
		hab[h.ordinal()] += n;
		return true;
	}

	public void redistribuir() {
		java.util.Arrays.fill(hab, 0);
	}

	public void recomecar() {
		nivel = 1;
		xp = 0;
		java.util.Arrays.fill(talentos, 0);
		redistribuir();
	}

	public int minutosTurbo() {
		return (int) Math.max(0, Math.ceilDiv(turbo - System.currentTimeMillis(), 60000L));
	}

	public int manaMax() {
		return 100 + Math.round(rende(Hab.MANA)) + 20 * frutoMana + (int) bonus("mana");
	}

	public double manaPorSegundo() {
		return 2 + rende(Hab.REGEN) + bonus("regenMana");
	}

	public float fatorCusto() {
		return Math.max(0.05f, (1 - rende(Hab.ECONOMIA) / 100f) * (1 - bonus("custo") / 100));
	}

	public float fatorRecarga() {
		return Math.max(0.1f, (1 - rende(Hab.RECARGA) / 100f) * (1 - bonus("recarga") / 100));
	}

	public NbtCompound gravar() {
		NbtCompound n = new NbtCompound();
		n.putInt("nivel", nivel);
		n.putInt("xp", xp);
		n.putInt("frutoVida", frutoVida);
		n.putInt("frutoMana", frutoMana);
		n.putLong("turbo", turbo);
		n.putBoolean("barra", barra);
		n.putInt("efeitos", efeitos);
		for (Hab h : Hab.values()) if (hab(h) > 0) n.putInt("hab_" + h.id(), hab(h));
		n.putInt("devolvidos", devolvidos);
		n.putString("classe", classe);
		n.putString("vocacao", vocacao);
		n.putBoolean("semBrasao", semBrasao);
		n.putString("segunda", segunda);
		n.putString("monarca", monarca);
		n.putIntArray("ativas", ativa);
		n.putInt("magia", magia);
		n.putBoolean("dom", dom);
		n.putInt("andar", andar);
		n.putString("volta", volta);
		n.putInt("dif", dif + 1);
		n.putLong("diaCompra", diaCompra);
		n.putIntArray("compras", compras);
		n.putString("caca", caca);
		n.putInt("cacaFalta", cacaFalta);
		n.putLong("cacaDia", cacaDia);
		n.put("pedidos", pedidos.copy());
		n.put("pacto", pacto.copy());
		n.putInt("defesas", defesas);
		n.put("cla", cla);
		n.put("recordes", recordes);
		n.putBoolean("semLua", semLua);
		if (masmorra != null) n.putIntArray("masmorra", masmorra);
		n.putString("petAtivo", petAtivo);
		n.putString("petUltimo", petUltimo);
		NbtCompound z = new NbtCompound();
		pets.forEach((k, a) -> {
			NbtCompound x = new NbtCompound();
			x.putInt("nivel", a.nivel);
			x.putInt("xp", a.xp);
			x.putString("nome", a.nome);
			z.put(k, x);
		});
		n.put("pets", z);
		if (fenda != null) n.putIntArray("fenda", fenda);
		n.put("feitas", lista(feitas));
		n.put("fez", lista(fez));
		n.put("artefatos", lista(artefatos));
		n.putInt("conjunto", conjunto);
		n.putBoolean("livro", livro);
		n.putInt("passo", passo);
		n.put("abates", abates.copy());
		n.putString("ancora", ancora);
		n.put("chefes", chefes.copy());
		n.put("escolha", escolha.copy());
		n.putBoolean("semGuia", semGuia);
		n.putBoolean("semNumeros", semNumeros);
		n.putBoolean("semEsgrima", semEsgrima);
		n.putBoolean("semMovimento", semMovimento);
		n.putBoolean("semCorpo", semCorpo);
		n.putIntArray("talentos", talentos);
		n.putInt("talentoExtra", talentoExtra);
		n.putIntArray("historia", new int[]{historia, histEtapa, histConta, histFim});
		n.putBoolean("semGolpes", semGolpes);
		NbtCompound b = new NbtCompound();
		bonus.forEach(b::putFloat);
		n.put("bonus", b);
		return n;
	}

	public static Ficha ler(NbtCompound n) {
		Ficha f = new Ficha();
		if (n == null || !n.contains("nivel")) return f;
		f.nivel = Math.max(1, n.getInt("nivel"));
		f.xp = Math.max(0, n.getInt("xp"));
		f.frutoVida = n.getInt("frutoVida");
		f.frutoMana = n.getInt("frutoMana");
		f.turbo = n.getLong("turbo");
		f.barra = n.getBoolean("barra");
		f.efeitos = n.getInt("efeitos");
		f.classe = n.getString("classe");
		f.vocacao = n.getString("vocacao");
		f.semBrasao = n.getBoolean("semBrasao");
		f.segunda = n.getString("segunda");
		f.monarca = n.getString("monarca");
		int[] at = n.getIntArray("ativas");
		if (at.length == 3) System.arraycopy(at, 0, f.ativa, 0, 3);
		else f.ativa[0] = n.getInt("ativa") < 6 ? n.getInt("ativa") : 0; // até a 4.3 era uma fila só
		f.magia = n.getInt("magia");
		f.dom = n.getBoolean("dom");
		f.livro = n.getBoolean("livro");
		f.andar = n.getInt("andar");
		f.volta = n.getString("volta");
		f.dif = n.contains("dif") ? Math.max(0, Math.min(2, n.getInt("dif") - 1)) : 1;
		f.diaCompra = n.contains("diaCompra") ? n.getLong("diaCompra") : -1;
		f.compras = n.getIntArray("compras");
		f.caca = n.getString("caca");
		f.cacaFalta = n.getInt("cacaFalta");
		f.cacaDia = n.contains("cacaDia") ? n.getLong("cacaDia") : -1;
		f.pedidos = n.getCompound("pedidos").copy();
		f.pacto = n.getCompound("pacto").copy();
		f.defesas = n.getInt("defesas");
		f.cla = n.getCompound("cla");
		f.recordes = n.getCompound("recordes");
		f.semLua = n.getBoolean("semLua");
		if (n.getIntArray("masmorra").length == 5) f.masmorra = n.getIntArray("masmorra");
		f.petAtivo = n.getString("petAtivo");
		f.petUltimo = n.getString("petUltimo");
		NbtCompound z = n.getCompound("pets");
		for (var pet : com.swordmasters.classe.Companheiros.LISTA) {
			if (!z.contains(pet.id())) continue;
			NbtCompound x = z.getCompound(pet.id());
			Amigo a = new Amigo();
			a.nivel = Math.max(1, x.getInt("nivel"));
			a.xp = x.getInt("xp");
			a.nome = x.getString("nome");
			f.pets.put(pet.id(), a);
		}
		if (!f.pets.containsKey(f.petAtivo)) f.petAtivo = "";
		if (n.getIntArray("fenda").length == 2) f.fenda = n.getIntArray("fenda");
		for (Hab h : Hab.values()) f.hab[h.ordinal()] = Math.max(0, Math.min(h.limite(), n.getInt("hab_" + h.id())));
		f.devolvidos = n.getInt("devolvidos");
		f.ajustar();
		n.getList("feitas", NbtElement.STRING_TYPE).forEach(e -> f.feitas.add(e.asString()));
		n.getList("fez", NbtElement.STRING_TYPE).forEach(e -> f.fez.add(e.asString()));
		n.getList("artefatos", NbtElement.STRING_TYPE).forEach(e -> f.artefatos.add(e.asString()));
		f.conjunto = n.getInt("conjunto");
		// quem já jogava antes do guia não volta para o começo
		f.passo = n.contains("passo") ? n.getInt("passo") : f.nivel > 5 || !f.classe.isEmpty() ? Passos.TODOS.size() : 0;
		f.semGuia = n.getBoolean("semGuia");
		f.semNumeros = n.getBoolean("semNumeros");
		f.semEsgrima = n.getBoolean("semEsgrima");
		f.semMovimento = n.getBoolean("semMovimento");
		f.semCorpo = n.getBoolean("semCorpo");
		int[] tl = n.getIntArray("talentos");
		if (tl.length == f.talentos.length) System.arraycopy(tl, 0, f.talentos, 0, tl.length);
		f.talentoExtra = n.getInt("talentoExtra");
		int[] hi = n.getIntArray("historia");
		if (hi.length == 4) {
			f.historia = hi[0];
			f.histEtapa = hi[1];
			f.histConta = hi[2];
			f.histFim = hi[3];
		}
		f.semGolpes = n.getBoolean("semGolpes");
		f.abates = n.getCompound("abates").copy();
		f.ancora = n.getString("ancora");
		f.chefes = n.getCompound("chefes").copy();
		f.escolha = n.getCompound("escolha").copy();
		NbtCompound b = n.getCompound("bonus");
		for (String k : b.getKeys()) f.bonus.put(k, b.getFloat(k));
		return f;
	}

	private static NbtList lista(Set<String> s) {
		NbtList l = new NbtList();
		s.forEach(x -> l.add(NbtString.of(x)));
		return l;
	}
}
