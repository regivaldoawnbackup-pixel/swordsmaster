package com.swordmasters.cliente;

import com.swordmasters.Elemento;
import com.swordmasters.EspadaItem;
import com.swordmasters.SwordMasters;
import com.swordmasters.classe.Classes;
import com.swordmasters.classe.Companheiros;
import com.swordmasters.equipamento.Bonus;
import com.swordmasters.mundo.Masmorra;
import com.swordmasters.nivel.Ficha;
import com.swordmasters.nivel.Hab;
import com.swordmasters.nivel.Missoes;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** O painel do SwordMasters: status, habilidades, classe e opções. */
public class PainelScreen extends Screen {
	static final int OURO = 0xFFFFAA00, ROXO = 0xFFD9A86C, BRANCO = 0xFFFFFFFF, CINZA = 0xFFC6B79E, APAGADO = 0xFF85785F, VERDE = 0xFF55FF55;

	public enum Aba {
		STATUS("espada_supremo"), HABILIDADES("cristal_mana"), CLASSE("calice_graal"), TALENTOS("joia_5"), COMPANHEIROS("apito_almas"), MISSOES("pergaminho_xp"), MASMORRA("chave_masmorra"), CHEFES("selo_soberano"), BESTIARIO("art_codice_cacador"), CLA("moeda_alma"), OPCOES(null);

		final String icone;

		Aba(String icone) {
			this.icone = icone;
		}

		ItemStack pilha() {
			return icone != null ? item(icone) : new ItemStack(Items.COMPARATOR);
		}

		Text nome() {
			return tr("aba." + name().toLowerCase(Locale.ROOT));
		}
	}

	private record Zona(float x, float y, float w, float h, Runnable acao) {
		boolean tem(double mx, double my) {
			return mx >= x && my >= y && mx < x + w && my < y + h;
		}
	}

	private static Aba aba = Aba.STATUS;
	private static float panX, panY, zoom = 1, zoomAlvo = 1;
	private static Hab escolhida;
	/** Com o JEI as missões ficam nele, e o painel perde a aba. */
	public static boolean semMissoes = net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded("jei");
	/** Na aba Classe: qual das três colunas está aberta e qual classe está sendo vista. */
	private static int quem;
	private static String vendo = "";
	private static KeyBinding mudando;
	private static int amigo;

	private final long abriu = Estado.agora();
	private long antes = abriu, trocouAba = abriu;
	private float dt, nivelSuave = -1, abaY = -1;
	private final Map<String, Float> suaves = new HashMap<>();
	private final List<Zona> zonas = new ArrayList<>();
	private Desenho d;
	private DrawContext ctx;
	private double mx, my;
	private float x0, y0, w, h, cx, cy, cw, ch;
	private float rolagem, rolagemAlvo, alturaLista;
	private boolean arrastando, moveu, esperaTecla;
	private Text pergunta, explica;
	private Runnable confirma;

	public PainelScreen() {
		super(Text.literal("SwordMasters"));
	}

	public static void verAmigo(int q) {
		amigo = q;
	}

	public static void verClasse(int q, String c) {
		quem = q;
		vendo = c;
	}

	/** Qual coluna da aba Classe abre: 0 principal, 1 segunda, 2 monarca. */
	public static void verDono(int dono) {
		quem = dono;
		vendo = "";
	}

	public static void irPara(Aba a, Hab h) {
		aba = a == Aba.MISSOES && semMissoes ? Aba.STATUS : a;
		escolhida = h;
	}

	static MutableText tr(String k, Object... a) {
		return Text.translatable("swordmasters." + k, a);
	}

	static ItemStack item(String nome) {
		return new ItemStack(Registries.ITEM.get(SwordMasters.id(nome)));
	}

	@Override
	public boolean shouldPause() {
		return false;
	}

	// ---------- Movimento ----------
	/** Leva um valor até o alvo aos poucos; cada nome tem o seu. */
	private float suave(String nome, float alvo, float vel) {
		float v = suaves.getOrDefault(nome, alvo);
		v += (alvo - v) * (1 - (float) Math.exp(-dt * vel));
		suaves.put(nome, v);
		return v;
	}

	private float cresce(String nome, float alvo) {
		suaves.putIfAbsent(nome, 0f);
		return suave(nome, alvo, 7);
	}

	private static float saida(float t) {
		t = Math.max(0, Math.min(1, t));
		return 1 - (1 - t) * (1 - t) * (1 - t);
	}

	private static float tempo() {
		return Estado.agora() % 1_000_000 / 1000f;
	}

	// ---------- Peças da tela ----------
	private boolean sobre(float x, float y, float w, float h) {
		return pergunta == null && mx >= x && my >= y && mx < x + w && my < y + h;
	}

	private void zona(float x, float y, float w, float h, Runnable r) {
		zonas.add(new Zona(x, y, w, h, r));
	}

	private void clique() {
		if (client != null && client.player != null) client.player.playSound(com.swordmasters.Sons.no(SoundEvents.UI_BUTTON_CLICK.value()), 0.35f, 1.3f);
	}

	private void botao(String id, float x, float y, float w, float h, Text t, int cor, boolean ligado, Runnable r) {
		boolean em = ligado && mx >= x && my >= y && mx < x + w && my < y + h;
		d.jogo(ligado ? em ? "widget/button_highlighted" : "widget/button" : "widget/button_disabled", x, y, w, h);
		float e = Math.min(1, (w - 6) / Math.max(1, Desenho.largura(t, 1)));
		e = Math.min(e, h < 14 ? 0.8f : 1);
		d.centro(t, x + w / 2, y + h / 2 - 3.8f * e, e, !ligado ? 0xFFA0A0A0 : em ? 0xFFFFFFA0 : cor == CINZA ? BRANCO : Desenho.mistura(cor, 0xFFFFFFFF, 0.55f));
		if (ligado) zona(x, y, w, h, () -> {
			clique();
			r.run();
		});
	}

	private void cartao(float x, float y, float w, float h, float realce, int cor) {
		d.caixa(x, y, w, h, 1, 0xFF000000);
		d.blocos("dark_oak_planks", x + 1, y + 1, w - 2, h - 2, 0.46f + 0.14f * realce);
		d.relevo(x + 1, y + 1, w - 2, h - 2, 0xFF7A5735, 0xFF24160C);
		if (realce > 0.3f) d.contorno(x + 1, y + 1, w - 2, h - 2, Desenho.alfa(Desenho.mistura(cor, 0xFFFFFFFF, 0.15f), Math.min(1, realce)));
	}

	// ---------- Desenho geral ----------
	@Override
	public void render(DrawContext c, int mouseX, int mouseY, float delta) {
		renderBackground(c, mouseX, mouseY, delta);
		long agora = Estado.agora();
		dt = Math.min(0.1f, (agora - antes) / 1000f);
		antes = agora;
		ctx = c;
		d = new Desenho(c);
		mx = mouseX;
		my = mouseY;
		zonas.clear();
		w = Math.min(width - 16, 440);
		h = Math.min(height - 16, 246);
		x0 = (width - w) / 2;
		float abre = saida((agora - abriu) / 280f);
		y0 = (height - h) / 2 + 14 * (1 - abre);
		var pilha = c.getMatrices();
		pilha.push();
		pilha.translate(width / 2f, height / 2f, 0);
		pilha.scale(0.94f + 0.06f * abre, 0.94f + 0.06f * abre, 1);
		pilha.translate(-width / 2f, -height / 2f, 0);

		Ficha f = Estado.ficha;
		moldura(abre);
		menu();
		topo(f);
		cx = x0 + 36;
		cy = y0 + 40;
		cw = w - 44;
		ch = h - 48;
		float entra = saida((agora - trocouAba) / 260f);
		pilha.push();
		pilha.translate(10 * (1 - entra), 0, 0);
		rolagem += (rolagemAlvo - rolagem) * (1 - (float) Math.exp(-dt * 16));
		switch (aba) {
			case STATUS -> status(f, entra);
			case HABILIDADES -> habilidades(f);
			case CLASSE -> classe(f);
			case TALENTOS -> talentos(f);
			case COMPANHEIROS -> companheiros(f);
			case MISSOES -> missoes(f);
			case OPCOES -> opcoes(f);
			case MASMORRA -> masmorra(f);
			case CHEFES -> chefes(f);
			case BESTIARIO -> bestiario(f);
			case CLA -> cla(f);
		}
		pilha.pop();
		if (pergunta != null) dialogo();
		pilha.pop();
	}

	private static final String[] CANTO = {"kkkkkkk.", "kyoooodk", "kowooddk", "kooodkk.", "koodk...", "koddk...", "kddk....", ".kk....."};
	private static final Map<Character, Integer> METAL = Map.of('k', 0xFF2A1602, 'y', 0xFFFFF3A8, 'w', 0xFFFFFFFF, 'o', 0xFFF6C033, 'd', 0xFFB06F10);

	/** Janela de madeira e pedra, com cantos de ouro. */
	private void moldura(float abre) {
		d.caixa(x0 - 1, y0 - 1, w + 2, h + 2, 1, 0xFF000000);
		d.blocos("stripped_dark_oak_log", x0, y0, w, h, 0.95f);
		d.relevo(x0, y0, w, h, 0xFF9A7146, 0xFF2A1A0E);
		d.caixa(x0 + 4, y0 + 4, w - 8, h - 8, 1, 0xFF000000);
		d.blocos("deepslate_bricks", x0 + 5, y0 + 5, w - 10, h - 10, 0.5f);
		d.blocos("dark_oak_planks", x0 + 5, y0 + 5, w - 10, 31, 0.62f);
		d.caixa(x0 + 5, y0 + 36, w - 10, 1, 0, 0xFF000000);
		d.caixa(x0 + 5, y0 + 37, w - 10, 1, 0, 0xFFB9822B);
		d.caixa(x0 + 5, y0 + 38, w - 10, 1, 0, 0xFF000000);
		var p = c().getMatrices();
		for (int k = 0; k < 4; k++) {
			p.push();
			p.translate(k % 2 == 0 ? x0 - 2 : x0 + w + 2, k < 2 ? y0 - 2 : y0 + h + 2, 0);
			p.scale(k % 2 == 0 ? 1 : -1, k < 2 ? 1 : -1, 1);
			com.mojang.blaze3d.systems.RenderSystem.disableCull();
			d.pixels(CANTO, 0, 0, 1, METAL);
			c().draw();
			com.mojang.blaze3d.systems.RenderSystem.enableCull();
			p.pop();
		}
	}

	private DrawContext c() {
		return ctx;
	}

	private static List<Aba> abas() {
		return java.util.Arrays.stream(Aba.values()).filter(a -> a != Aba.MISSOES || !semMissoes).toList();
	}

	private void menu() {
		List<Aba> todas = abas();
		float y = y0 + 40;
		float passo = Math.min(33, (h - 45) / todas.size());
		float alvo = y + Math.max(0, todas.indexOf(aba)) * passo;
		abaY = abaY < 0 ? alvo : abaY + (alvo - abaY) * (1 - (float) Math.exp(-dt * 16));
		for (Aba a : todas) {
			float ay = y + todas.indexOf(a) * passo;
			boolean em = sobre(x0 + 4, ay, 28, passo - 3);
			float s = suave("aba" + a, em || a == aba ? 1 : 0, 14);
			float t = Math.min(18, passo - 1), sx = x0 + 9, sy = ay + (passo - 4) / 2 - t / 2;
			d.slot(sx, sy, t);
			if (a == aba) d.contorno(sx - 1, sy - 1, t + 2, t + 2, OURO);
			d.item(a.pilha(), Math.round(sx) + t / 18, Math.round(sy) + t / 18, t * 16 / 18);
			if (em) {
				c().draw();
				c().getMatrices().push();
				c().getMatrices().translate(0, 0, 200);
				d.caixa(sx + 1, sy + 1, t - 2, t - 2, 0, 0x80FFFFFF);
				c().getMatrices().pop();
			}
			if (a == Aba.HABILIDADES && Estado.ficha.pontos() > 0 || a == Aba.TALENTOS && !com.swordmasters.classe.Talentos.da(Estado.ficha.classe).isEmpty() && com.swordmasters.classe.Talentos.gastos(Estado.ficha) < com.swordmasters.classe.Talentos.ganhos(Estado.ficha) || a == Aba.CLASSE && (Estado.ficha.classe.isEmpty() || Classes.provou(Estado.ficha) && Estado.ficha.segunda.isEmpty() || com.swordmasters.classe.Vocacao.pode(Estado.ficha))) {
				c().getMatrices().push();
				c().getMatrices().translate(0, 0, 250);
				d.texto("!", x0 + 25, ay - 1 + (float) Math.abs(Math.sin(tempo() * 3)) * -1.5f, 1, 0xFFFFFF55);
				c().getMatrices().pop();
			}
			if (em) {
				Text n = a.nome();
				c().drawTooltip(net.minecraft.client.MinecraftClient.getInstance().textRenderer, n, (int) x0 + 26, (int) ay + 14);
			}
			zona(x0 + 4, ay, 28, passo - 3, () -> {
				if (aba == a) return;
				clique();
				aba = a;
				vendo = "";
				rolagem = rolagemAlvo = 0;
				trocouAba = Estado.agora();
				suaves.keySet().removeIf(k -> k.startsWith("r:"));
			});
		}
	}

	private void topo(Ficha f) {
		float y = y0 + 8;
		d.texto(tr("nivel"), x0 + 12, y, 0.6f, CINZA);
		String nivel = String.valueOf(f.nivel);
		float cabe = Math.min(1.8f, 37 / Desenho.largura(Text.literal(nivel), 1)); // sem limite de nível, o número pode ficar comprido
		d.texto(nivel, x0 + 12, y + 7 + (1.8f - cabe) * 4, cabe, BRANCO);
		float bx = x0 + 52;
		String nome = client != null && client.player != null ? client.player.getName().getString() : "SwordMaster";
		d.texto(nome, bx, y, 1, BRANCO);
		d.texto(f.titulo(), bx + Desenho.largura(Text.literal(nome), 1) + 6, y + 1, 0.85f, OURO);
		float parte = (float) f.xp / Ficha.custo(f.nivel);
		if (nivelSuave < 0) nivelSuave = 0;
		nivelSuave += (parte - nivelSuave) * (1 - (float) Math.exp(-dt * 6));
		float bw = w - 76;
		d.barra(bx, y + 12, bw, 6, nivelSuave, 0xFFC8FF8F, 0xFF6FC22E);
		d.texto(tr("xp", f.xp, Ficha.custo(f.nivel)), bx, y + 21, 0.7f, CINZA);
		int p = f.pontos();
		if (f.minutosTurbo() > 0) d.centro(tr("turbo", f.minutosTurbo()), bx + bw / 2, y + 21, 0.7f, VERDE);
		d.direita(p == 0 ? tr("sem_pontos") : p == 1 ? tr("ponto") : tr("pontos", p), bx + bw, y + 20, p > 0 ? 0.85f : 0.7f, p > 0 ? OURO : APAGADO);
		boolean em = sobre(x0 + w - 18, y0 + 4, 14, 14);
		d.jogo(em ? "widget/button_highlighted" : "widget/button", x0 + w - 20, y0 + 5, 15, 15);
		d.pixels(new String[]{"x...x", ".x.x.", "..x..", ".x.x.", "x...x"}, x0 + w - 15, y0 + 10, 1, Map.of('x', em ? 0xFFFFFFA0 : 0xFFFFFFFF));
		zona(x0 + w - 20, y0 + 2, 18, 18, () -> {
			clique();
			close();
		});
	}

	// ---------- Status ----------
	private static final Hab[][] EIXOS = {{Hab.FORCA, Hab.EXECUCAO, Hab.VELOCIDADE, Hab.FURIA, Hab.FLECHA}, {Hab.CRITICO, Hab.ROUBO, Hab.SOMBRA}, {Hab.AGIL, Hab.CACADOR}, {Hab.VIDA, Hab.DEFESA, Hab.ESPINHOS, Hab.CURA}, {Hab.ECONOMIA, Hab.RECARGA, Hab.COMANDO}, {Hab.MANA, Hab.REGEN, Hab.MAGIA}};
	private static final String[] NOMES = {"ataque", "precisao", "agilidade", "corpo", "foco", "magia"};

	private static final net.minecraft.item.Item[] FIGURAS = {Items.IRON_SWORD, Items.TARGET, Items.FEATHER, Items.IRON_CHESTPLATE, Items.CLOCK, Items.ENCHANTED_BOOK};
	private static final int[] CORES = {0xFFE0413A, 0xFFF0A030, 0xFF8FE3C8, 0xFFB9BEC6, 0xFFE8D44D, 0xFF4F8BFF};

	private void status(Ficha f, float entra) {
		boolean modelo = cw >= 330 && client != null && client.player != null;
		float mw = modelo ? 84 : 0;
		if (modelo) {
			cartao(cx, cy, mw - 6, ch, 0, OURO);
			var p = client.player;
			InventoryScreen.drawEntity(c(), (int) cx + 3, (int) cy + 6, (int) (cx + mw) - 9, (int) (cy + ch) - 12, (int) Math.min(52, ch * 0.33f), 0.0625f, (float) mx, (float) my, p);
			c().draw();
		}
		float rw = (cw - mw) * 0.5f, rx = cx + mw, linha = (ch - 4) / 6;
		cartao(rx, cy, rw, ch, 0, OURO);
		for (int i = 0; i < 6; i++) {
			int soma = 0, cheio = 0;
			for (Hab h : EIXOS[i]) if (com.swordmasters.classe.Caminhos.atributos(f).contains(h)) cheio += h.semLimite() ? Hab.MAX : h.limite();
			cheio = Math.max(1, cheio);
			boolean infinito = false;
			for (Hab h : EIXOS[i]) {
				soma += f.hab(h);
				infinito |= h.semLimite();
			}
			float ly = cy + 2 + i * linha, t = Math.min(20, linha - 4), g = Math.max(5, Math.min(9, (rw - t - 18) / 10 - 1));
			d.slot(rx + 6, ly + linha / 2 - t / 2, t);
			d.item(new ItemStack(FIGURAS[i]), Math.round(rx + 6) + t / 18, Math.round(ly + linha / 2 - t / 2) + t / 18, t * 16 / 18);
			d.texto(tr("raio." + NOMES[i]), rx + 11 + t, ly + linha / 2 - 9, 0.8f, soma > 0 ? BRANCO : CINZA);
			d.direita(Text.literal(infinito ? "" + soma : soma + "/" + cheio), rx + rw - 7, ly + linha / 2 - 9, 0.8f, soma > 0 ? VERDE : APAGADO);
			d.gomos(rx + 11 + t, ly + linha / 2 + 1, g, Math.min(10, Math.round(cresce("r:" + i, 10f * soma / cheio))), 10, CORES[i]);
		}
		// atributos
		float sx = cx + mw + rw + 4, sw = cw - mw - rw - 4, y = cy;
		var p = client == null ? null : client.player;
		float vida = p == null ? 20 : p.getHealth(), vidaMax = p == null ? 20 : p.getMaxHealth();
		cartao(sx, y, sw, 38, 0, OURO);
		d.texto(tr("st.vida"), sx + 7, y + 6, 0.8f, CINZA);
		d.direita(Text.literal((int) Math.ceil(vida) + "/" + Math.round(vidaMax)), sx + sw - 7, y + 6, 0.8f, BRANCO);
		d.barra(sx + 7, y + 14, sw - 14, 5, cresce("r:vida", vida / vidaMax), 0xFFFF7A8A, 0xFFC71F3A);
		d.texto(tr("st.mana"), sx + 7, y + 21, 0.8f, CINZA);
		d.direita(Text.literal(Estado.mana + "/" + f.manaMax()), sx + sw - 7, y + 21, 0.8f, BRANCO);
		d.barra(sx + 7, y + 29, sw - 14, 5, cresce("r:mana", (float) Estado.mana / f.manaMax()), 0xFF8CC2FF, 0xFF2467E8);
		y += 43;
		String[][] linhas = {
				{"st.dano", "+" + Math.round(100 * (f.poder(false) - 1) + f.bonus("dano")) + "%"}, {"st.critico", Math.round(f.rende(Hab.CRITICO) + f.bonus("critico")) + "%"},
				{"st.execucao", "+" + Hab.conta(f.rende(Hab.EXECUCAO)) + "%"}, {"st.roubo", decimal(f.rende(Hab.ROUBO) + f.bonus("roubo"))},
				{"st.regen", decimal(f.manaPorSegundo())}, {"st.custo", "-" + Math.round(100 * (1 - f.fatorCusto())) + "%"},
				{"st.recarga", "-" + Math.round(100 * (1 - f.fatorRecarga())) + "%"}, {"st.defesa", "-" + Math.round(100 * (1 - (1 - f.rende(Hab.DEFESA) / 100f) * (1 - f.bonus("defesa") / 100))) + "%"},
				{"st.desvio", Math.round(f.rende(Hab.AGIL) + f.bonus("desvio")) + "%"}, {"st.xp", "+" + Math.round(f.rende(Hab.CACADOR) + f.bonus("xp")) + "%"},
				{"st.velataque", "+" + Hab.conta(f.rende(Hab.VELOCIDADE)) + "%"}, {"st.frutos", "" + f.frutoVida}, {"st.cristais", "" + f.frutoMana}};
		c().draw();
		float altura = ch - 43 - 37, passo = Math.min(11, (altura - 8) / linhas.length), e = Math.min(0.8f, passo / 9.5f);
		cartao(sx, y, sw, passo * linhas.length + 8, 0, OURO);
		for (int i = 0; i < linhas.length; i++) {
			float ly = y + 5 + i * passo;
			boolean zero = linhas[i][1].matches("[+-]?0(%|\\.0)?");
			d.texto(tr(linhas[i][0]), sx + 7, ly, e, CINZA);
			d.direita(Text.literal(zero ? "0" : linhas[i][1]), sx + sw - 7, ly, e, zero ? APAGADO : BRANCO);
		}
		EspadaItem arma = p == null ? null : EspadaItem.naMao(p);
		float ay = cy + ch - 32;
		cartao(sx, ay, sw, 32, arma != null ? 0.6f : 0, arma == null ? CINZA : 0xFF000000 | arma.tipo.cor);
		if (arma == null) {
			d.texto(tr("st.arma"), sx + 7, ay + 7, 0.65f, CINZA);
			d.texto(tr("st.sem_arma"), sx + 7, ay + 17, 0.8f, APAGADO);
		} else {
			d.item(p.getMainHandStack(), sx + 5, ay + 5, 22);
			d.texto(tr("st.arma"), sx + 32, ay + 6, 0.6f, CINZA);
			Text n = p.getMainHandStack().getName();
			d.texto(n, sx + 32, ay + 13, Math.min(0.85f, (sw - 38) / Math.max(1, Desenho.largura(n, 1))), BRANCO);
			d.texto(tr("st.dano").append(" " + (1 + Math.round(arma.getMaterial().getAttackDamage())) + " → " + Dano.comForca(p.getMainHandStack())), sx + 32, ay + 22, 0.7f, OURO);
		}
	}

	private static String decimal(double v) {
		return String.format(Locale.ROOT, "%.1f", v);
	}

	// ---------- Habilidades ----------
	/** Posição de cada nó no ramo: distância do centro e desvio para o lado. */
	private static final float[][] LUGAR = {{56, 0}, {104, -34}, {104, 34}, {152, 0}, {152, 66}, {152, -66}, {200, 33}};
	private static final int[][] FIOS = {{-1, 0}, {0, 1}, {0, 2}, {1, 3}, {2, 3}, {2, 4}, {1, 5}, {3, 6}};

	/** Os atributos deste ramo que a classe tem, na ordem dos lugares. */
	private static List<Hab> ramo(Ficha f, Hab.Arvore a) {
		return com.swordmasters.classe.Caminhos.atributos(f).stream().filter(h -> h.arvore == a).limit(LUGAR.length).toList();
	}

	private static float[] lugar(Hab h, int i) {
		float[] q = LUGAR[i];
		return switch (h.arvore) {
			case COMBATE -> new float[]{-q[0], q[1] - 22};
			case MAGIA -> new float[]{q[0], q[1] - 22};
			default -> new float[]{q[1] * 1.7f, q[0] * 0.86f - 6};
		};
	}

	private float larguraArvore() {
		return cw - 128;
	}

	private void habilidades(Ficha f) {
		float aw = larguraArvore();
		zoom += (zoomAlvo - zoom) * (1 - (float) Math.exp(-dt * 12));
		float base = Math.min(aw / 360, ch / 250) * zoom;
		d.caixa(cx, cy, aw, ch, 1, 0xFF000000);
		c().enableScissor((int) cx + 1, (int) cy + 1, (int) (cx + aw) - 1, (int) (cy + ch) - 1);
		float ox = cx + aw / 2 + panX, oy = cy + ch * 0.36f + panY;
		// parede de pedra atrás, mais lenta que os nós, como nas conquistas
		int fx = Math.floorMod(Math.round(panX * 0.6f), 16), fy = Math.floorMod(Math.round(panY * 0.6f), 16);
		c().getMatrices().push();
		c().getMatrices().translate(fx - 16 - Math.floorMod((int) cx, 16), fy - 16 - Math.floorMod((int) cy, 16), 0);
		d.blocos("polished_blackstone_bricks", cx, cy, aw + 48, ch + 48, 0.62f);
		c().getMatrices().pop();
		for (Hab.Arvore a : Hab.Arvore.values()) {
			List<Hab> l = ramo(f, a);
			for (int passada = 0; passada < 2; passada++) for (int[] fio : FIOS) {
				if (fio[1] >= l.size()) continue;
				Hab ate = l.get(fio[1]);
				boolean aceso = f.hab(ate) > 0;
				if (aceso != (passada == 1)) continue;
				float[] q = lugar(ate, fio[1]), o = fio[0] < 0 ? new float[]{0, -22} : lugar(l.get(fio[0]), fio[0]);
				float ax = ox + o[0] * base, ay = oy + o[1] * base, bx = ox + q[0] * base, by = oy + q[1] * base;
				int cor = aceso ? a.cor : 0xFF8B8B8B;
				if (a == Hab.Arvore.DEFESA) {
					float my = (ay + by) / 2;
					d.fio(ax, ay, ax, my, cor);
					d.fio(ax, my, bx, my, cor);
					d.fio(bx, my, bx, by, cor);
				} else {
					float mx = (ax + bx) / 2;
					d.fio(ax, ay, mx, ay, cor);
					d.fio(mx, ay, mx, by, cor);
					d.fio(mx, by, bx, by, cor);
				}
			}
		}
		// centro: o nível
		float cr = 34 * base, oc = oy - 22 * base;
		d.jogo("advancements/challenge_frame_obtained", ox - cr / 2, oc - cr / 2, cr, cr);
		float en = Math.max(0.8f, 1.35f * base);
		Text nivel = Text.literal(String.valueOf(f.nivel));
		en = Math.min(en, cr * 0.72f / Desenho.largura(nivel, 1));
		d.centro(nivel, ox, oc - 4 * en, en, BRANCO);
		for (Hab.Arvore a : Hab.Arvore.values()) {
			List<Hab> l = ramo(f, a);
			for (int i = 0; i < l.size(); i++) no(f, l.get(i), lugar(l.get(i), i), i, ox, oy, base, aw);
		}
		c().disableScissor();
		d.contorno(cx, cy, aw, ch, 0xFF000000);
		d.direita(tr("arraste"), cx + aw - 6, cy + 9, Math.min(0.6f, (aw - 82) / Desenho.largura(tr("arraste"), 1)), APAGADO);
		for (Hab.Arvore a : Hab.Arvore.values()) {
			int gasto = 0;
			for (Hab h : Hab.values()) if (h.arvore == a) gasto += f.hab(h);
			float ly = cy + ch - 34 + a.ordinal() * 10;
			d.gomos(cx + 6, ly + 0.5f, 6, 1, 1, a.cor);
			d.texto(a.nome(), cx + 14, ly, 0.75f, a.cor);
			d.direita(Text.literal("" + gasto), cx + 74, ly, 0.75f, gasto > 0 ? BRANCO : APAGADO);
		}
		boolean pode = f.gastos() > 0;
		botao("redis", cx + 5, cy + 5, 62, 13, tr("redistribuir"), CINZA, pode, () -> perguntar(tr("redistribuir"), tr("redistribuir.diz"), () -> SwordMastersCliente.pedir("redistribuir", 0, 0)));
		ficha(f, cx + aw + 5, cy, 123, ch);
	}

	private void no(Ficha f, Hab h, float[] q, int i, float ox, float oy, float base, float aw) {
		float x = ox + q[0] * base, y = oy + q[1] * base, r = 15 * base;
		boolean dentro = mx > cx && mx < cx + aw && my > cy + 20 && my < cy + ch;
		boolean em = pergunta == null && dentro && Math.hypot(mx - x, my - y) < r + 3;
		float s = suave("n" + h, em || escolhida == h ? 1 : 0, 14);
		r *= 1 + 0.12f * s;
		int n = f.hab(h), cor = h.arvore.cor;
		float q2 = r * 2.1f;
		d.jogo("advancements/" + (n >= h.limite() ? "challenge" : i == 3 ? "goal" : "task") + (n > 0 ? "_frame_obtained" : "_frame_unobtained"), x - q2 / 2, y - q2 / 2, q2, q2);
		if (com.swordmasters.classe.Caminhos.foco(f, h)) d.contorno(x - q2 / 2 - 1, y - q2 / 2 - 1, q2 + 2, q2 + 2, OURO); // foco da classe
		if (escolhida == h) d.contorno(x - q2 / 2 - 3, y - q2 / 2 - 3, q2 + 6, q2 + 6, BRANCO);
		float t = q2 * 16 / 26;
		d.habilidade("hab_" + h.name().toLowerCase(java.util.Locale.ROOT), Math.round(x - q2 / 2) + (q2 - t) / 2, Math.round(y - q2 / 2) + (q2 - t) / 2, t);
		c().draw();
		float e = Math.max(0.5f, 0.72f * base);
		// perto da borda, o nome chega para dentro em vez de sair cortado
		float meio = Desenho.largura(h.nome(), e) / 2, tx = Math.max(x - 26, Math.min(x + 26, Math.max(cx + 4 + meio, Math.min(cx + aw - 4 - meio, x))));
		d.centro(h.nome(), tx, y + r + 3, e, s > 0.5f ? BRANCO : 0xFFCFCBDC);
		d.centro(Text.literal(h.semLimite() ? "" + n : n + "/" + h.limite()), x, y + r + 3 + 9 * e, e, n >= h.limite() ? OURO : n > 0 ? cor : APAGADO);
		if (dentro) zona(x - r, y - r, r * 2, r * 2, () -> {
			if (escolhida != h) clique();
			escolhida = h;
		});
	}

	/** O efeito com n pontos; para a Arqueira e o Especialista, a Velocidade fala do arco, e para os magos a Mana fala do dano. */
	private static Text diz(Ficha f, Hab h, int n) {
		boolean foco = com.swordmasters.classe.Caminhos.foco(f, h);
		Text t = h.diz(n, foco);
		if (h == Hab.VELOCIDADE && com.swordmasters.classe.Caminhos.base(f.classe).equals("especialista")) return t.copy().append(tr("diz.velocidade.arco", Hab.conta(h.rende(n, foco)), Hab.conta(Math.min(50, h.rende(n, foco) / 3))));
		if (h == Hab.MANA && com.swordmasters.classe.Caminhos.mago(f)) return t.copy().append(tr("diz.mana.mago", Hab.conta(100 * Hab.POR_FORCA * n)));
		if (h == Hab.VIDA && foco) return t.copy().append(tr("diz.vida.guardiao", Hab.conta(40 * Hab.POR_FORCA * n)));
		return t;
	}

	private void ficha(Ficha f, float x, float y, float w, float h) {
		Hab e = escolhida != null && com.swordmasters.classe.Caminhos.atributos(f).contains(escolhida) ? escolhida : null;
		boolean foco = e != null && com.swordmasters.classe.Caminhos.foco(f, e);
		cartao(x, y, w, h, 0, OURO);
		if (e == null) {
			d.item(item("cristal_mana"), x + w / 2 - 14, y + h / 2 - 32, 28);
			d.centro(tr("escolha"), x + w / 2, y + h / 2 + 4, Math.min(0.8f, (w - 10) / Desenho.largura(tr("escolha"), 1)), CINZA);
			var focos = com.swordmasters.classe.Caminhos.focos(f.classe);
			if (!focos.isEmpty()) {
				MutableText t = tr("foco_de", Classes.nome(f.classe));
				for (int i = 0; i < focos.size(); i++) t.append(i == 0 ? ": " : ", ").append(focos.get(i).nome());
				d.paragrafo(t, x + 8, y + h / 2 + 18, w - 16, 0.7f, OURO);
			}
			return;
		}
		int n = f.hab(e), cor = e.arvore.cor, tem = f.pontos();
		d.jogo("advancements/" + (n >= e.limite() ? "challenge" : "task") + (n > 0 ? "_frame_obtained" : "_frame_unobtained"), x + w / 2 - 15, y + 7, 30, 30);
		d.habilidade("hab_" + e.name().toLowerCase(java.util.Locale.ROOT), x + w / 2 - 9, y + 13, 18);
		c().draw();
		d.centro(e.nome(), x + w / 2, y + 39, Math.min(1, (w - 10) / Desenho.largura(e.nome(), 1)), BRANCO);
		d.centro(foco ? tr("foco_classe") : e.arvore.nome(), x + w / 2, y + 50, 0.7f, foco ? OURO : cor);
		d.barra(x + 10, y + 59, w - 20, 5, suave("fb", Math.min(1, (float) n / (e.semLimite() ? Hab.MAX : e.limite())), 10), Desenho.mistura(cor, 0xFFFFFFFF, 0.35f), cor);
		d.centro(Text.literal(e.semLimite() ? n + " (" + tr("sem_limite").getString() + ")" : n + "/" + e.limite()), x + w / 2, y + 66, 0.75f, CINZA);
		float ty = y + 77;
		d.texto(tr("agora"), x + 8, ty, 0.7f, CINZA);
		ty += 8 + d.paragrafo(n > 0 ? diz(f, e, n) : tr("nada"), x + 8, ty + 8, w - 16, 0.75f, n > 0 ? BRANCO : APAGADO) + 4;
		if (n < e.limite()) {
			d.texto(tr("proximo"), x + 8, ty, 0.7f, CINZA);
			d.paragrafo(diz(f, e, n + 1), x + 8, ty + 8, w - 16, 0.75f, VERDE);
		} else d.texto(tr("maximo"), x + 8, ty, 0.8f, OURO);
		float by = y + h - 20, bw = (w - 24) / 3;
		int cabe = Math.min(e.limite() - n, tem);
		int[] quanto = {1, 5, cabe};
		for (int i = 0; i < 3; i++) {
			int k = quanto[i];
			botao("m" + i, x + 8 + i * (bw + 4), by, bw, 14, i < 2 ? Text.literal("+" + k) : tr("max"), i == 2 ? OURO : cor, k > 0 && k <= cabe, () -> SwordMastersCliente.pedir("melhorar", e.ordinal(), k));
		}
	}

	// ---------- Talentos ----------
	private static int talento = -1;

	public static void talento(int i) {
		talento = i;
	}

	/** Três ramos lado a lado, de cima para baixo; à direita, o que o nó escolhido faz. */
	private void talentos(Ficha f) {
		if (com.swordmasters.classe.Talentos.da(f.classe).isEmpty()) {
			d.centro(tr(f.classe.isEmpty() ? "tl.sem_classe" : "tl.evolua"), cx + cw / 2, cy + ch / 2 - 6, 1, CINZA);
			return;
		}
		var nos = com.swordmasters.classe.Talentos.da(f.classe);
		int livres = com.swordmasters.classe.Talentos.ganhos(f) - com.swordmasters.classe.Talentos.gastos(f), cor = corDe(f.classe);
		float lado = 118, aw = cw - lado - 5, rw = aw / 3, passo = (ch - 24) / 5f, r = Math.min(24, passo - 5);
		d.caixa(cx, cy, aw, ch, 1, 0xFF000000);
		d.blocos("deepslate_tiles", cx + 1, cy + 1, aw - 2, ch - 2, 0.6f);
		for (int ramo = 0; ramo < 3; ramo++) {
			float x = cx + rw * ramo, mx0 = x + rw / 2;
			if (ramo > 0) d.caixa(x, cy + 5, 1, ch - 10, 0, 0x50FFFFFF);
			int gasto = com.swordmasters.classe.Talentos.noRamo(f, ramo);
			Text titulo = tr("tl." + f.classe + "." + ramo);
			d.centro(titulo, mx0, cy + 5, Math.min(0.9f, (rw - 8) / Desenho.largura(titulo, 1)), gasto > 0 ? cor : CINZA);
			for (var n : nos) if (n.ramo() == ramo) {
				float y = cy + 18 + n.andar() * passo;
				int tem = f.talentos[n.i()];
				boolean aberto = com.swordmasters.classe.Talentos.aberto(f, n), pode = com.swordmasters.classe.Talentos.pode(f, n);
				if (n.andar() > 0) d.caixa(mx0 - 1, y - passo + r, 2, passo - r, 0, aberto ? cor : 0xFF55525C);
				boolean em = pergunta == null && sobre(mx0 - r / 2 - 2, y - 2, r + 4, r + 4);
				d.jogo("advancements/" + (n.chave() ? "goal" : "task") + (tem > 0 ? "_frame_obtained" : "_frame_unobtained"), mx0 - r / 2, y, r, r);
				if (talento == n.i()) d.contorno(mx0 - r / 2 - 2, y - 2, r + 4, r + 4, OURO);
				float t = r * 16 / 26;
				d.habilidade(n.icone(), mx0 - t / 2, y + (r - t) / 2, t);
				c().draw();
				if (!aberto) d.caixa(mx0 - t / 2, y + (r - t) / 2, t, t, 0, 0xA0101014);
				else if (pode) d.contorno(mx0 - r / 2, y, r, r, Desenho.alfa(VERDE, (float) (0.55 + 0.45 * Math.sin(tempo() * 4))));
				d.texto(Text.literal(tem + "/" + n.max()), mx0 + r / 2 + 3, y + r / 2 - 3, 0.7f, tem >= n.max() ? OURO : tem > 0 ? BRANCO : aberto ? CINZA : APAGADO);
				if (em && n.chave()) d.contorno(mx0 - r / 2 - 1, y - 1, r + 2, r + 2, BRANCO);
				zona(mx0 - r / 2 - 2, y - 2, r + 4, r + 4, () -> {
					clique();
					talento = n.i();
				});
			}
		}
		float x = cx + aw + 5, y = cy;
		cartao(x, y, lado, ch, 0, cor);
		d.centro(tr("tl.livres", livres), x + lado / 2, y + 7, Math.min(0.95f, (lado - 12) / Desenho.largura(tr("tl.livres", livres), 1)), livres > 0 ? VERDE : CINZA);
		Text prox = tr("tl.proximo", com.swordmasters.classe.Talentos.proximo(f));
		if (com.swordmasters.classe.Talentos.ganhos(f) < com.swordmasters.classe.Talentos.TUDO) d.centro(prox, x + lado / 2, y + 18, Math.min(0.7f, (lado - 12) / Desenho.largura(prox, 1)), APAGADO);
		com.swordmasters.classe.Talentos.No e = null;
		for (var n : nos) if (n.i() == talento) e = n;
		if (e == null) d.paragrafo(tr("tl.ajuda"), x + 9, y + 36, lado - 18, 0.75f, CINZA);
		else {
			var n = e;
			int tem = f.talentos[n.i()];
			d.habilidade(n.icone(), x + lado / 2 - 9, y + 32, 18);
			c().draw();
			d.centro(n.nome(), x + lado / 2, y + 54, Math.min(1, (lado - 12) / Desenho.largura(n.nome(), 1)), n.chave() ? OURO : BRANCO);
			float ty = y + 67;
			if (n.chave()) ty += d.paragrafo(n.diz(), x + 9, ty, lado - 18, 0.78f, 0xFFDAD6E6) + 4;
			for (var b : n.bonus().entrySet()) {
				float v = b.getValue();
				d.texto(Text.translatable("swordmasters.bn." + b.getKey()), x + 9, ty, 0.78f, CINZA);
				d.direita(Text.literal("+" + curto(v * tem) + (tem < n.max() ? " > " + curto(v * (tem + 1)) : "")), x + lado - 9, ty, 0.78f, VERDE);
				ty += 10;
			}
			boolean aberto = com.swordmasters.classe.Talentos.aberto(f, n);
			if (!aberto) d.paragrafo(tr("tl.fechado", com.swordmasters.classe.Talentos.ABRE[n.andar()]), x + 9, ty + 3, lado - 18, 0.75f, 0xFFFF8A6A);
			botao("aprende", x + 9, y + ch - 38, lado - 18, 15, tem >= n.max() ? tr("maximo") : tr("tl.aprender"), VERDE, com.swordmasters.classe.Talentos.pode(f, n), () -> SwordMastersCliente.pedir("talento", n.i(), 0));
		}
		botao("tlzera", x + 9, y + ch - 20, lado - 18, 13, tr("tl.zerar", com.swordmasters.classe.Talentos.PRECO), CINZA, com.swordmasters.classe.Talentos.gastos(f) > 0,
				() -> perguntar(tr("tl.zerar.titulo"), tr("tl.zerar.diz", com.swordmasters.classe.Talentos.PRECO), () -> SwordMastersCliente.pedir("talento_zera", 0, 0)));
	}

	private static String curto(float v) {
		return v % 1 == 0 ? String.valueOf((int) v) : String.format(java.util.Locale.ROOT, "%.1f", v);
	}

	// ---------- Listas com rolagem ----------
	private void lista(Runnable conteudo) {
		c().enableScissor((int) cx - 8, (int) cy - 1, (int) (cx + cw) + 4, (int) (cy + ch) + 1);
		int de = zonas.size();
		conteudo.run();
		// só vale clicar no que está visível
		for (int i = zonas.size() - 1; i >= de; i--) {
			Zona z = zonas.get(i);
			float topo = Math.max(z.y, cy), base = Math.min(z.y + z.h, cy + ch);
			if (base <= topo) zonas.remove(i);
			else zonas.set(i, new Zona(z.x, topo, z.w, base - topo, z.acao));
		}
		c().disableScissor();
		float max = Math.max(0, alturaLista - ch);
		rolagemAlvo = Math.max(0, Math.min(max, rolagemAlvo));
		if (max > 0) {
			float bh = Math.max(14, ch * ch / alturaLista), bx = cx + cw + 1.5f;
			d.caixa(bx - 1, cy, 4, ch, 0, 0xFF000000);
			d.caixa(bx - 1, cy + (ch - bh) * rolagem / max, 4, bh, 0, 0xFF808080);
			d.caixa(bx - 1, cy + (ch - bh) * rolagem / max, 3, bh - 1, 0, 0xFFC0C0C0);
		}
	}

	// ---------- Classe ----------
	private void icone(String g, float x, float y, float t) {
		var p = c().getMatrices();
		p.push();
		p.translate(x, y, 0);
		p.scale(t / 16, t / 16, 1);
		c().drawTexture(SwordMasters.id("textures/gui/" + (Classes.ehMonarca(g) ? "monarca_" : "classe_") + g + ".png"), 0, 0, 0, 0, 16, 16, 16, 16);
		p.pop();
	}

	private static int corDe(String g) {
		return g.equals("lutador") ? 0xFFFFA63C : g.equals("arqueira") ? 0xFF9BE05A : 0xFF000000 | Classes.cor(g).cor;
	}

	private void classe(Ficha f) {
		if (!vendo.isEmpty()) detalhe(f, vendo, quem == 1);
		else if (f.classe.isEmpty()) {
			quem = 0;
			bases(f);
		} else if (quem == 1 && f.segunda.isEmpty() && Classes.provou(f)) grade(f, true);
		else minha(f);
	}

	/** O bloco do fundo e o do chão de cada classe. */
	private static final Map<String, String[]> CENARIO = Map.of("guerreiro", new String[]{"polished_blackstone_bricks", "iron_block"}, "assassino", new String[]{"deepslate_tiles", "sculk"}, "arcano", new String[]{"amethyst_block", "bookshelf"},
			"guardiao", new String[]{"stone_bricks", "gold_block"}, "sanguinario", new String[]{"red_nether_bricks", "nether_wart_block"}, "invocador", new String[]{"dark_prismarine", "crying_obsidian"}, "arqueira", new String[]{"mossy_stone_bricks", "moss_block"},
			"especialista", new String[]{"spruce_planks", "moss_block"}, "conjurador", new String[]{"prismarine_bricks", "lapis_block"}, "lutador", new String[]{"dark_oak_planks", "hay_block_side"});
	private static final Map<String, net.minecraft.client.network.OtherClientPlayerEntity> MODELOS = new HashMap<>();
	private long sorteio;
	private int sorteada = -1;

	/** Você mesmo, vestido com o traje e a arma da classe. */
	private net.minecraft.entity.LivingEntity modelo(String g) {
		if (client == null || client.world == null || client.player == null) return null;
		var m = MODELOS.get(g);
		if (m != null && m.getWorld() == client.world) return m;
		m = new net.minecraft.client.network.OtherClientPlayerEntity(client.world, client.player.getGameProfile());
		m.setPosition(0, -9000, 0); // longe da câmera: o nome não aparece em cima da cabeça
		// as bases sem traje próprio usam peças das duas especializações delas, de rosto à mostra
		boolean mistura = g.equals("especialista") || g.equals("conjurador");
		String a = mistura ? com.swordmasters.classe.Caminhos.ramos(g).get(0) : g, b = mistura ? com.swordmasters.classe.Caminhos.ramos(g).get(1) : g;
		if (!mistura) m.equipStack(net.minecraft.entity.EquipmentSlot.HEAD, item("traje_elmo_" + g));
		m.equipStack(net.minecraft.entity.EquipmentSlot.CHEST, item("traje_peitoral_" + b));
		m.equipStack(net.minecraft.entity.EquipmentSlot.LEGS, item("traje_calcas_" + a));
		m.equipStack(net.minecraft.entity.EquipmentSlot.FEET, item("traje_botas_" + a));
		m.equipStack(net.minecraft.entity.EquipmentSlot.MAINHAND, item(com.swordmasters.classe.Magia.arma(g)));
		MODELOS.put(g, m);
		return m;
	}

	/** Moldura cinza do inventário do jogo, com um cenário de blocos e o personagem no meio. */
	private void vitrine(String g, float x, float y, float w, float h, float a, boolean pode) {
		d.caixa(x, y, w, h, 1, 0xFF000000);
		d.caixa(x + 1, y + 1, w - 2, h - 2, 0, a > 0.5f ? 0xFFE8E0A0 : 0xFFC6C6C6);
		d.relevo(x + 1, y + 1, w - 2, h - 2, 0xFFFFFFFF, 0xFF555555);
		float ix = x + 4, iy = y + 4, iw = w - 8, ih = h - 8, luz = pode ? 0.42f + 0.25f * a : 0.2f;
		String[] b = CENARIO.get(g);
		d.blocos(b[0], ix, iy, iw, ih, luz);
		d.blocos(b[1], ix, iy + ih - 20, iw, 8, luz + 0.3f);
		d.relevo(ix, iy, iw, ih, 0xFF373737, 0xFFFFFFFF);
		var m = modelo(g);
		if (m != null) {
			int meio = (int) (ix + iw * 0.36f), t = (int) (ih * (0.31f + 0.02f * a));
			m.age = (int) (Estado.agora() / 50);
			InventoryScreen.drawEntity(c(), (int) ix + 1, (int) iy + 1, (int) (ix + iw * 0.72f), (int) (iy + ih) - 11, t, 0.0625f, meio + (pode ? Math.max(-22, Math.min(22, ((float) mx - meio) * 0.3f)) : 0) - 8, iy + ih * 0.3f + (pode ? Math.max(-12, Math.min(12, ((float) my - iy) * 0.2f)) : 0), m);
		}
		// a arma, o elmo e o símbolo em slots do inventário
		float sx = ix + iw - 23;
		d.slot(sx, iy + 3, 20);
		d.item(item(com.swordmasters.classe.Magia.arma(g)), sx + 2, iy + 5, 16);
		d.slot(sx, iy + 25, 20);
		c().draw();
		icone(g, sx + 2, iy + 27, 16);
		c().getMatrices().push();
		c().getMatrices().translate(0, 0, 160);
		d.caixa(ix, iy + ih - 12, iw, 12, 0, 0xD0000000);
		Text n = pode ? Classes.nome(g) : tr("cl.principal");
		d.centro(n, x + w / 2, iy + ih - 10, Math.min(1, (iw - 6) / Desenho.largura(n, 1)), !pode ? APAGADO : a > 0.5f ? 0xFFFFFFA0 : corDe(g));
		c().getMatrices().pop();
	}

	/** A primeira escolha: as quatro classes base, com o que cada uma pode virar, e o sorteio embaixo. */
	private void bases(Ficha f) {
		lista(() -> {
			var l = com.swordmasters.classe.Caminhos.BASES;
			float y = cy - rolagem, bw = (cw - 4 * (l.size() - 1)) / l.size(), bh = Math.max(96, ch - 23 - 50);
			d.centro(tr("cl.escolher"), cx + cw / 2, y + 1, 1.1f, OURO);
			Text aviso = tr("cl.bases");
			d.centro(aviso, cx + cw / 2, y + 13, Math.min(0.75f, (cw - 20) / Desenho.largura(aviso, 1)), CINZA);
			y += 23;
			boolean rola = sorteio > 0;
			int brilha = -1;
			if (rola) {
				float t = (Estado.agora() - sorteio) / 2200f;
				brilha = (int) (22 * saida(Math.min(1, t))) % l.size();
				if (brilha != sorteada) {
					sorteada = brilha;
					clique();
				}
				if (t >= 1) {
					sorteio = 0;
					SwordMastersCliente.pedir("classe", -1, 0);
				}
			}
			for (int i = 0; i < l.size(); i++) {
				String g = l.get(i);
				float x = cx + i * (bw + 4), by = y;
				float a = suave("cl" + g, rola ? i == brilha ? 1 : 0 : sobre(x, by, bw, bh) ? 1 : 0, rola ? 40 : 14);
				vitrine(g, x, by, bw, bh, a, true);
				var r = com.swordmasters.classe.Caminhos.ramos(g);
				Text vira = r.isEmpty() ? tr("cl.segue") : tr("cl.vira", Classes.nome(r.get(0)), Classes.nome(r.get(1)));
				for (int k = 0; k < Math.max(1, r.size()); k++) icone(r.isEmpty() ? g : r.get(k), x + 2 + k * 11, by + bh + 4, 10);
				float recuo = r.isEmpty() ? 14 : 25;
				d.paragrafo(vira, x + recuo, by + bh + 4, bw - recuo, 0.6f, 0xFFDAD6E6);
				if (!rola) {
					zona(x, by, bw, bh, () -> ver(g));
					if (sobre(x, by, bw, bh) && my > cy && my < cy + ch) explica = tr("classe." + g + ".resumo");
				}
			}
			botao("sorteia", cx + cw / 2 - 60, y + bh + 27, 120, 16, tr("cl.sortear"), OURO, !rola, () -> perguntar(tr("cl.sortear"), tr("cl.sortear.diz"), () -> {
				sorteio = Estado.agora();
				sorteada = -1;
			}));
			alturaLista = y + bh + 46 + rolagem - cy;
		});
	}

	/** As duas especializações, lado a lado; antes do nível 10, só para olhar. */
	private float caminhos(Ficha f, float y) {
		boolean pode = com.swordmasters.classe.Caminhos.pode(f);
		Text titulo = tr(pode ? "cm.escolha" : "cm.depois");
		d.centro(titulo, cx + cw / 2, y + 2, Math.min(1, (cw - 10) / Desenho.largura(titulo, 1)), OURO);
		y += 15;
		var l = com.swordmasters.classe.Caminhos.ramos(f.classe);
		float bw = (cw - 8) / 2, maior = 0;
		for (int i = 0; i < l.size(); i++) {
			String g = l.get(i);
			int q = i;
			float x = cx + i * (bw + 4), tw = bw - 14;
			var focos = com.swordmasters.classe.Caminhos.focos(g);
			MutableText fo = tr("cm.foco");
			for (int k = 0; k < focos.size(); k++) fo.append(k == 0 ? " " : ", ").append(focos.get(k).nome());
			MutableText ha = tr("cm.ganha", tr("hc." + g + ".0"), tr("hc." + g + ".4"));
			float a1 = Desenho.altura(tr("classe." + g + ".resumo"), tw - 34, 0.7f), a2 = Desenho.altura(fo, tw, 0.7f), a3 = Desenho.altura(ha, tw, 0.7f);
			float bh = Math.max(36, 20 + a1) + a2 + a3 + 10 + (pode ? 38 : 18);
			maior = Math.max(maior, bh);
			cartao(x, y, bw, bh, pode && sobre(x, y, bw, bh) ? 0.6f : 0.15f, corDe(g));
			icone(g, x + 7, y + 6, 26);
			d.texto(Classes.nome(g), x + 39, y + 7, Math.min(1.1f, (tw - 34) / Desenho.largura(Classes.nome(g), 1)), corDe(g));
			d.paragrafo(tr("classe." + g + ".resumo"), x + 39, y + 19, tw - 34, 0.7f, CINZA);
			float k = y + Math.max(36, 20 + a1) + 2;
			d.paragrafo(fo, x + 7, k, tw, 0.7f, VERDE);
			k += a2 + 3;
			d.paragrafo(ha, x + 7, k, tw, 0.7f, 0xFFDAD6E6);
			botao("cmv" + i, x + 7, y + bh - (pode ? 36 : 18), tw, 14, tr("cm.ver"), CINZA, true, () -> ver(g));
			if (pode) botao("cm" + i, x + 7, y + bh - 19, tw, 15, tr("cm.provar"), OURO, true, () -> perguntar(tr("cm.confirma", Classes.nome(g)), tr("cm.confirma.diz"), () -> {
				SwordMastersCliente.pedir("evoluir", q, 0);
				close();
			}));
		}
		return y + maior + 8;
	}

	private void grade(Ficha f, boolean segunda) {
		lista(() -> {
			float y = cy - rolagem;
			d.centro(tr(segunda ? "cl.escolher2" : "cl.escolher"), cx + cw / 2, y + 1, 1.1f, OURO);
			Text aviso = tr("cl.unica");
			d.centro(aviso, cx + cw / 2, y + 13, Math.min(0.75f, (cw - 100) / Desenho.largura(aviso, 1)), 0xFFFF7A6B);
			if (!f.classe.isEmpty()) botao("volta2", cx, y, 40, 14, tr("cl.voltar"), CINZA, true, () -> quem = 0);
			y += 23;
			float bw = (cw - 16) / 5, bh = Math.max(66, (ch - 23 - 8) / 2);
			boolean rola = sorteio > 0;
			int brilha = -1;
			if (rola) {
				// a luz corre pelas classes, cada vez mais devagar, até o destino decidir
				float t = (Estado.agora() - sorteio) / 2200f;
				brilha = (int) (28 * saida(Math.min(1, t))) % Classes.LISTA.size();
				if (brilha != sorteada) {
					sorteada = brilha;
					clique();
				}
				if (t >= 1) {
					sorteio = 0;
					SwordMastersCliente.pedir("classe", -1, segunda ? 1 : 0);
				}
			}
			for (int i = 0; i < Classes.LISTA.size(); i++) {
				String g = Classes.LISTA.get(i);
				float x = cx + i % 5 * (bw + 4), by = y + i / 5 * (bh + 3);
				boolean pode = !g.equals(f.classe);
				float a = suave("cl" + g, rola ? i == brilha ? 1 : 0 : pode && sobre(x, by, bw, bh) ? 1 : 0, rola ? 40 : 14);
				vitrine(g, x, by, bw, bh, a, pode);
				if (pode && !rola) {
					zona(x, by, bw, bh, () -> ver(g));
					if (sobre(x, by, bw, bh) && my > cy && my < cy + ch) explica = tr("classe." + g + ".resumo");
				}
			}
			// o lugar depois da última classe é do destino
			float sx = cx + 3 * (bw + 4), sy = y + bh + 3;
			boolean em = !rola && sobre(sx, sy, bw, bh);
			d.caixa(sx, sy, bw, bh, 1, 0xFF000000);
			d.caixa(sx + 1, sy + 1, bw - 2, bh - 2, 0, em ? 0xFFE8E0A0 : 0xFFC6C6C6);
			d.relevo(sx + 1, sy + 1, bw - 2, bh - 2, 0xFFFFFFFF, 0xFF555555);
			d.blocos("chiseled_bookshelf_side", sx + 4, sy + 4, bw - 8, bh - 8, em ? 0.55f : 0.35f);
			d.relevo(sx + 4, sy + 4, bw - 8, bh - 8, 0xFF373737, 0xFFFFFFFF);
			d.centro(Text.literal("?"), sx + bw / 2, sy + bh / 2 - 22, 4, em || rola ? 0xFFFFFFA0 : OURO);
			d.caixa(sx + 4, sy + bh - 16, bw - 8, 12, 0, 0xD0000000);
			d.centro(tr("cl.sortear"), sx + bw / 2, sy + bh - 14, Math.min(1, (bw - 14) / Desenho.largura(tr("cl.sortear"), 1)), em ? 0xFFFFFFA0 : OURO);
			if (!rola) zona(sx, sy, bw, bh, () -> {
				clique();
				perguntar(tr("cl.sortear"), tr("cl.sortear.diz"), () -> {
					sorteio = Estado.agora();
					sorteada = -1;
				});
			});
			alturaLista = y + bh * 2 + 7 + rolagem - cy;
		});
	}

	private void ver(String g) {
		clique();
		vendo = g;
		rolagem = rolagemAlvo = 0;
		trocouAba = Estado.agora();
	}

	private void detalhe(Ficha f, String g, boolean segunda) {
		lista(() -> {
			float y = cy - rolagem;
			botao("volta2", cx, y, 40, 14, tr("cl.voltar"), CINZA, true, () -> ver(""));
			icone(g, cx + 48, y - 2, 20);
			d.texto(Classes.nome(g), cx + 73, y, 1.2f, corDe(g));
			d.texto(tr("classe." + g + ".resumo"), cx + 73, y + 12, 0.7f, CINZA);
			boolean pode = segunda ? Classes.provou(f) && !g.equals(f.classe) && !g.equals(f.segunda) : !g.equals(f.classe);
			if (!f.classe.isEmpty() && !segunda) pode = false; // só está olhando as especializações
			else if (!segunda) pode = com.swordmasters.classe.Caminhos.ehBase(g);
			if (pode) botao("ser", cx + cw - 94, y, 90, 16, tr("cl.usar"), OURO, true, () -> perguntar(tr("cl.confirma", Classes.nome(g)), tr(segunda ? "cl.confirma.diz" : "cl.confirma.base"), () -> {
				SwordMastersCliente.pedir("classe", Classes.TODAS.indexOf(g), segunda ? 1 : 0);
				vendo = "";
			}));
			y = habilidadesDe(f, g, y + 26, !segunda, -1);
			alturaLista = y + rolagem - cy;
		});
	}

	/** Colunas de passivas e habilidades; base >= 0 deixa escolher. */
	private float habilidadesDe(Ficha f, String g, float y, boolean suprema, int base) {
		boolean m = Classes.ehMonarca(g);
		float lw = cw * 0.42f, rx = cx + lw + 4, rw = cw - 8 - lw, ey = y + 12, dy = y + 12;
		int cor = corDe(g);
		d.texto(tr("cl.passivas"), cx + 2, y, 0.85f, OURO);
		d.texto(tr("cl.ativas"), rx + 2, y, 0.85f, OURO);
		for (int i = 0; i < Classes.passivas(g); i++) {
			int min = Classes.nivelPassiva(g, i);
			Text n = tr((m ? "monarca." : "classe.") + g + ".p" + i), z = tr((m ? "monarca." : "classe.") + g + ".p" + i + ".diz");
			boolean tem = base >= 0 && f.nivel >= min && (!m || Classes.venceu(f));
			float bh = Math.max(28, 17 + Desenho.altura(z, lw - 36, 0.7f));
			cartao(cx, ey, lw, bh, tem ? 0.35f : 0, cor);
			d.simbolo("pa_" + g + "_" + i, cx + 5, ey + bh / 2 - 10, 20, base < 0 || tem ? 1 : 0.4f);
			d.texto(n, cx + 29, ey + 5, Math.min(0.85f, (lw - 60) / Desenho.largura(n, 1)), base < 0 || tem ? BRANCO : APAGADO);
			d.direita(tr("cl.nivel", min), cx + lw - 7, ey + 5, 0.65f, tem ? VERDE : CINZA);
			d.paragrafo(z, cx + 29, ey + 14, lw - 36, 0.7f, CINZA);
			ey += bh + 4;
		}
		String origem = com.swordmasters.classe.Caminhos.base(g);
		if (base <= 0 && !m && !origem.equals(g)) { // o que ficou da classe base, pela metade
			Text n = tr("classe." + origem + ".p0"), z = tr("cm.herda", tr("classe." + origem + ".p0.diz"));
			float bh = Math.max(28, 17 + Desenho.altura(z, lw - 36, 0.7f));
			cartao(cx, ey, lw, bh, 0.2f, corDe(origem));
			d.simbolo("pa_" + origem + "_0", cx + 5, ey + bh / 2 - 10, 20, 1);
			d.texto(n, cx + 29, ey + 5, Math.min(0.85f, (lw - 60) / Desenho.largura(n, 1)), BRANCO);
			d.direita(Classes.nome(origem), cx + lw - 7, ey + 5, 0.6f, corDe(origem));
			d.paragrafo(z, cx + 29, ey + 14, lw - 36, 0.7f, CINZA);
			ey += bh + 4;
		}
		if (Classes.graal(f) && f.classe.equals(g)) {
			d.texto(tr("cl.graal").append(": +50%"), cx + 8, ey + 2, 0.75f, OURO);
			ey += 12;
		}
		var voc = base == 0 ? com.swordmasters.classe.Vocacao.atual(f) : null;
		if (voc != null) {
			float bh = Math.max(40, 28 + Desenho.altura(voc.diz(), lw - 36, 0.7f));
			cartao(cx, ey, lw, bh, 0.6f, OURO);
			d.simbolo("voc_" + voc.id(), cx + 5, ey + bh / 2 - 10, 20, 1);
			d.texto(voc.nome(), cx + 29, ey + 5, Math.min(0.9f, (lw - 36) / Desenho.largura(voc.nome(), 1)), OURO);
			d.texto(voc.passiva(), cx + 29, ey + 15, Math.min(0.75f, (lw - 36) / Desenho.largura(voc.passiva(), 1)), BRANCO);
			d.paragrafo(voc.diz(), cx + 29, ey + 24, lw - 36, 0.7f, CINZA);
			ey += bh + 4;
		}
		int fila = 0;
		for (Classes.Ativa a : base == 0 ? Classes.ativas(f, 0) : Classes.doGrupo(g, suprema)) {
			int i = a.i(), k = base < 0 ? -1 : Classes.tecla(f, base, fila++);
			String ga = a.grupo();
			boolean abre = base >= 0 && f.nivel >= a.nivel() && (!m || Classes.venceu(f)), usa = base >= 0 && a.equals(Classes.escolhida(f, base));
			Text z = a.diz();
			float bh = Math.max(34, 26 + Desenho.altura(z, rw - 42, 0.7f));
			boolean em = abre && !usa && sobre(rx, Math.max(dy, cy), rw, bh) && my < cy + ch;
			cartao(rx, dy, rw, bh, suave("ha" + ga + i, usa ? 1 : em ? 0.7f : 0, 12), i == 3 || i >= com.swordmasters.classe.Vocacao.HABILIDADE ? OURO : corDe(ga));
			Text n = i == 3 ? a.nome().copy().append(" (").append(tr("cl.suprema")).append(")") : a.nome();
			d.simbolo("hc_" + ga + "_" + i, rx + 5, dy + bh / 2 - 12, 24, base < 0 || abre ? 1 : 0.4f);
			d.texto(n, rx + 34, dy + 5, Math.min(0.9f, (rw - 76) / Desenho.largura(n, 1)), base >= 0 && !abre ? APAGADO : i == 3 ? OURO : BRANCO);
			d.direita(usa ? tr("cl.escolhida") : tr("cl.nivel", a.nivel()), rx + rw - 7, dy + 5, 0.65f, usa ? OURO : abre ? VERDE : CINZA);
			if (base >= 0 && k >= 0 && k < SwordMastersCliente.DIRETAS.length && !SwordMastersCliente.DIRETAS[k].isUnbound())
				d.direita(tr("cl.tecla", SwordMastersCliente.nome(SwordMastersCliente.DIRETAS[k])), rx + rw - 7, dy + bh - 9, 0.65f, OURO);
			d.paragrafo(z, rx + 34, dy + 14, rw - 42, 0.7f, CINZA);
			float seg = base >= 0 ? com.swordmasters.classe.Habilidades.espera(f, a) / 20f : a.gasto().seg();
			d.texto(tr("cl.custo", base >= 0 ? (int) Math.ceil(a.gasto().mana() * f.fatorCusto() * com.swordmasters.classe.Vocacao.custo(f)) : a.gasto().mana(), decimal(seg).replace(".0", "")), rx + 34, dy + bh - 9, 0.65f, 0xFF8CC2FF);
			if (abre && !usa) zona(rx, dy, rw, bh, () -> {
				clique();
				SwordMastersCliente.pedir("escolher", k, 0);
			});
			dy += bh + 4;
		}
		if (m || com.swordmasters.classe.Combos.de(g).isEmpty()) return Math.max(ey, dy);
		// combos: ficam embaixo das passivas, onde sobra espaço
		ey += 4;
		d.texto(tr("cl.combos"), cx + 2, ey, 0.85f, OURO);
		ey += 12;
		for (com.swordmasters.classe.Combos.Combo k : com.swordmasters.classe.Combos.de(g)) {
			Text z = tr("combo." + k.id() + ".diz");
			MutableText q = tr("hc." + g + "." + k.de()).copy().append("  >  ").append(tr("hc." + g + "." + k.para()));
			float bh = 29 + Desenho.altura(z, lw - 14, 0.65f);
			cartao(cx, ey, lw, bh, 0.15f, OURO);
			d.simbolo("hc_" + g + "_" + k.de(), cx + 5, ey + 4, 14, 1);
			d.simbolo("hc_" + g + "_" + k.para(), cx + 21, ey + 4, 14, 1);
			d.texto(tr("combo." + k.id()), cx + 39, ey + 5, Math.min(0.85f, (lw - 46) / Desenho.largura(tr("combo." + k.id()), 1)), OURO);
			d.texto(q, cx + 7, ey + 20, Math.min(0.65f, (lw - 14) / Desenho.largura(q, 1)), BRANCO);
			d.paragrafo(z, cx + 7, ey + 28, lw - 14, 0.65f, CINZA);
			ey += bh + 4;
		}
		return Math.max(ey, dy);
	}

	private void minha(Ficha f) {
		lista(() -> {
			float y = cy - rolagem, bw = (cw - 12) / 3;
			String[] g = {f.classe, f.segunda, f.monarca}, rot = {"cl.principal", "cl.segunda", "cl.monarca"};
			for (int i = 0; i < 3; i++) {
				int q = i;
				boolean tem = !g[i].isEmpty();
				float x = cx + i * (bw + 4);
				int cor = tem ? corDe(g[i]) : CINZA;
				cartao(x, y, bw, 34, suave("mc" + i, quem == i ? 1 : sobre(x, y, bw, 34) ? 0.5f : 0, 14), cor);
				if (tem) icone(g[i], x + 5, y + 6, 22);
				else d.slot(x + 7, y + 8, 18); // vazio até conseguir
				d.texto(tr(rot[i]), x + 32, y + 7, 0.65f, CINZA);
				Text n = tem ? Classes.nome(g[i]) : Text.literal(i == 1 ? f.nivel < Classes.PROVA ? "25+" : "?" : "?");
				d.texto(n, x + 32, y + 17, Math.min(1, (bw - 38) / Desenho.largura(n, 1)), tem ? cor : APAGADO);
				zona(x, y, bw, 34, () -> {
					clique();
					quem = q;
					rolagem = rolagemAlvo = 0;
				});
			}
			y += 40;
			d.texto(tr("cl.dano", (int) Classes.dano(f)), cx + 2, y + 3, 0.8f, BRANCO);
			Text dica = tr("cl.dica" + (quem == 0 ? "" : quem), SwordMastersCliente.DONOS[quem].getBoundKeyLocalizedText(), SwordMastersCliente.TROCAR.getBoundKeyLocalizedText());
			if (!Classes.ativas(f, quem).isEmpty()) d.direita(dica, cx + cw - 6, y + 3, 0.7f, OURO);
			y += 17;
			if (quem == 1 && f.segunda.isEmpty()) {
				y = recado(tr("cl.prova"), y);
				if (f.nivel >= Classes.PROVA) botao("calice", cx, y, 130, 16, tr("cl.pedir_calice"), OURO, true, () -> SwordMastersCliente.pedir("item", 0, 0));
				y += 20;
			} else if (quem == 2 && f.monarca.isEmpty()) {
				y = recado(tr("cl.sem_monarca"), y);
				boolean cria = client != null && client.player != null && client.player.isCreative();
				int tem = client == null || client.player == null ? 0 : client.player.getInventory().count(item("coroa_vazia").getItem());
				cartao(cx, y, cw - 4, 38, 0.15f, OURO);
				d.item(item("coroa_vazia"), cx + 8, y + 9, 20);
				d.texto(tr("cl.sorteio", com.swordmasters.classe.Monarcas.chance(f)), cx + 36, y + 15, 0.9f, OURO);
				botao("coroa", cx + cw - 146, y + 11, 134, 16, tr("cl.coroa", tem), OURO, f.nivel >= Classes.CHAVE && !f.classe.isEmpty() && (tem > 0 || cria), () -> perguntar(tr("cl.coroa.titulo"), tr("cl.coroa.diz"), () -> SwordMastersCliente.pedir("coroa", 0, 0)));
				y += 46;
				d.texto(tr("cl.tronos"), cx + 2, y, 0.8f, BRANCO);
				y += 12;
				float mw = (cw - 8) / 2;
				for (int i = 0; i < Classes.MONARCAS.size(); i++) { // os dez que podem aparecer
					String k = Classes.MONARCAS.get(i);
					float x = cx + i % 2 * (mw + 4), yy = y + i / 2 * 32;
					Text n = Classes.nome(k), r = tr("monarca." + k + ".resumo");
					cartao(x, yy, mw, 29, 0.1f, corDe(k));
					icone(k, x + 4, yy + 5, 18);
					d.texto(n, x + 27, yy + 6, Math.min(0.85f, (mw - 32) / Desenho.largura(n, 1)), corDe(k));
					d.texto(r, x + 27, yy + 17, Math.min(0.65f, (mw - 32) / Desenho.largura(r, 1)), CINZA);
				}
				y += (Classes.MONARCAS.size() + 1) / 2 * 32;
			}
			else {
				if (quem == 2) {
					if (f.dom) y = recado(tr("cl.dom"), y);
					if (!Classes.venceu(f)) {
						y = recado(tr("cl.fenda"), y);
						botao("chave", cx, y, 130, 16, tr("cl.pedir_chave"), OURO, f.nivel >= Classes.CHAVE, () -> SwordMastersCliente.pedir("item", 1, 0));
						botao("fenda", cx + 136, y, 110, 16, tr("cl.mudar_fenda"), ROXO, f.fenda != null, () -> SwordMastersCliente.pedir("fenda", 0, 0));
						y += 22;
					}
				}
				boolean ehBase = com.swordmasters.classe.Caminhos.ehBase(f.classe);
				if (quem == 0 && com.swordmasters.classe.Caminhos.pode(f)) y = caminhos(f, y);
				if (quem == 0 && com.swordmasters.classe.Vocacao.pode(f)) y = vocacoes(f, y);
				y = habilidadesDe(f, g[quem], y, quem != 1, quem);
				if (quem == 0 && ehBase && !com.swordmasters.classe.Caminhos.pode(f) && !com.swordmasters.classe.Caminhos.ramos(f.classe).isEmpty()) y = caminhos(f, y + 6);
				if (quem == 0 && !com.swordmasters.classe.Vocacao.da(f.classe).isEmpty() && (!ehBase || f.nivel > 10) && !com.swordmasters.classe.Vocacao.pode(f) && com.swordmasters.classe.Vocacao.atual(f) == null) y = vocacoes(f, y + 6);
				if (quem == 0 && !com.swordmasters.classe.Caminhos.troca(f.classe).isEmpty()) { // troca paga
					String outra = com.swordmasters.classe.Caminhos.troca(f.classe);
					int tem = client == null || client.player == null ? 0 : client.player.getInventory().count(item("espelho_almas").getItem());
					Text z = tr("cm.troca.diz", Classes.nome(outra));
					float bh = 24 + Desenho.altura(z, cw - 160, 0.7f);
					y += 4;
					cartao(cx, y, cw - 4, Math.max(38, bh), 0.15f, corDe(outra));
					d.item(item("espelho_almas"), cx + 7, y + 8, 20);
					d.texto(tr("cm.troca", Classes.nome(outra)), cx + 34, y + 7, 0.85f, corDe(outra));
					d.paragrafo(z, cx + 34, y + 18, cw - 160, 0.7f, CINZA);
					botao("troca", cx + cw - 116, y + 11, 104, 16, tr("cm.trocar", tem), OURO, tem > 0 || client != null && client.player != null && client.player.isCreative(), () -> perguntar(tr("cm.troca", Classes.nome(outra)), tr("cm.troca.confirma"), () -> SwordMastersCliente.pedir("trocar_classe", 0, 0)));
					y += Math.max(38, bh) + 6;
				}
			}
			alturaLista = y + rolagem - cy;
		});
	}

	/** Os dois caminhos da classe, lado a lado; antes do nível 100, só para olhar. */
	private float vocacoes(Ficha f, float y) {
		boolean pode = com.swordmasters.classe.Vocacao.pode(f);
		Text titulo = tr(pode ? "voc.escolha" : "voc.depois");
		d.centro(titulo, cx + cw / 2, y + 2, Math.min(1, (cw - 10) / Desenho.largura(titulo, 1)), OURO);
		y += 15;
		var l = com.swordmasters.classe.Vocacao.da(f.classe);
		float bw = (cw - 8) / 2, tw = bw - 14, maior = 0;
		for (int i = 0; i < l.size(); i++) {
			var t = l.get(i);
			int q = i;
			Text resumo = tr("voc." + t.id() + ".resumo"), soma = tr("voc." + t.id() + ".soma"), passiva = t.passiva().copy().append(": ").append(t.diz()),
					ativa = tr("hc." + f.classe + "." + (com.swordmasters.classe.Vocacao.HABILIDADE + i)).copy().append(": ").append(tr("hc." + f.classe + "." + (com.swordmasters.classe.Vocacao.HABILIDADE + i) + ".diz"));
			float x = cx + i * (bw + 4), a1 = Desenho.altura(resumo, tw - 34, 0.7f), a2 = Desenho.altura(passiva, tw - 20, 0.7f), a3 = Desenho.altura(ativa, tw - 20, 0.7f), a4 = Desenho.altura(soma, tw, 0.7f);
			float bh = Math.max(36, 20 + a1) + Math.max(18, a2) + Math.max(18, a3) + a4 + 18 + (pode ? 20 : 0);
			maior = Math.max(maior, bh);
			cartao(x, y, bw, bh, pode && sobre(x, y, bw, bh) ? 0.6f : 0.15f, 0xFF000000 | t.cor().cor);
			d.simbolo("voc_" + t.id(), x + 7, y + 6, 26, 1);
			d.texto(t.nome(), x + 39, y + 7, Math.min(1.1f, (tw - 34) / Desenho.largura(t.nome(), 1)), 0xFF000000 | t.cor().cor);
			d.paragrafo(resumo, x + 39, y + 19, tw - 34, 0.7f, CINZA);
			float k = y + Math.max(36, 20 + a1) + 2;
			d.simbolo("voc_" + t.id(), x + 7, k, 14, 1);
			d.paragrafo(passiva, x + 27, k + 1, tw - 20, 0.7f, 0xFFDAD6E6);
			k += Math.max(18, a2) + 2;
			d.simbolo("hc_" + f.classe + "_" + (com.swordmasters.classe.Vocacao.HABILIDADE + i), x + 7, k, 14, 1);
			d.paragrafo(ativa, x + 27, k + 1, tw - 20, 0.7f, 0xFFDAD6E6);
			k += Math.max(18, a3) + 3;
			d.paragrafo(soma, x + 7, k, tw, 0.7f, VERDE);
			if (pode) botao("voc" + i, x + bw / 2 - 45, y + bh - 20, 90, 15, tr("voc.seguir"), OURO, true, () -> perguntar(tr("voc.confirma", t.nome()), tr("voc.confirma.diz"), () -> SwordMastersCliente.pedir("vocacao", q, 0)));
		}
		return y + maior + 8;
	}

	private float recado(Text t, float y) {
		float ph = Desenho.altura(t, cw - 26, 0.85f) + 10;
		cartao(cx, y, cw - 4, ph, 0.2f, OURO);
		d.paragrafo(t, cx + 12, y + 5, cw - 26, 0.85f, 0xFFDAD6E6);
		return y + ph + 5;
	}

	// ---------- Companheiros ----------
	private void retrato(String k, float x, float y, float t, boolean tem) {
		var p = c().getMatrices();
		p.push();
		p.translate(x, y, 0);
		p.scale(t / 64, t / 64, 1);
		if (!tem) c().setShaderColor(0.25f, 0.24f, 0.32f, 1);
		c().drawTexture(SwordMasters.id("textures/gui/pet_" + k + ".png"), 0, 0, 0, 0, 64, 64, 64, 64);
		c().setShaderColor(1, 1, 1, 1);
		p.pop();
	}

	private static String numeroDe(String k, float v) {
		return k.equals("veloz") || k.equals("semfogo") ? "" : " +" + decimal(v).replace(".0", "") + (k.equals("mana") ? "" : k.equals("regen") ? "/s" : "%");
	}

	private static int corDoAmigo(Companheiros.Pet x) {
		return x.id().equals("dragao") ? 0xFFB07CF0 : 0xFF000000 | x.cor().cor;
	}

	private void companheiros(Ficha f) {
		lista(() -> {
			float y = cy - rolagem, bw = (cw - 16) / 4;
			for (int i = 0; i < 4; i++) {
				var x = Companheiros.LISTA.get(i);
				int q = i, cor = corDoAmigo(x);
				Ficha.Amigo a = f.pets.get(x.id());
				float px = cx + i * (bw + 4), s = suave("pt" + i, amigo == i ? 1 : sobre(px, y, bw, 66) ? 0.5f : 0, 14);
				cartao(px, y, bw, 66, s, cor);
				retrato(x.id(), px + bw / 2 - 20, y + 4 - 2 * s, 40, a != null);
				Text n = a == null || a.nome.isEmpty() ? x.nome() : Text.literal(a.nome);
				d.centro(n, px + bw / 2, y + 46, Math.min(0.85f, (bw - 8) / Desenho.largura(n, 1)), a == null ? APAGADO : BRANCO);
				Text r = a == null ? tr("pet.falta") : f.petAtivo.equals(x.id()) ? tr("pet.fora") : tr("cl.nivel", a.nivel);
				d.centro(r, px + bw / 2, y + 56, Math.min(0.65f, (bw - 8) / Desenho.largura(r, 1)), a == null ? APAGADO : f.petAtivo.equals(x.id()) ? VERDE : cor);
				zona(px, y, bw, 66, () -> {
					clique();
					amigo = q;
				});
			}
			y += 72;
			var x = Companheiros.LISTA.get(amigo);
			Ficha.Amigo a = f.pets.get(x.id());
			int nv = a == null ? 1 : a.nivel, cor = corDoAmigo(x);
			float lw = cw * 0.44f, rx = cx + lw + 4, rw = cw - 8 - lw, ey = y, dy = y;
			// à esquerda: nível, bônus e botões
			List<String> l = new ArrayList<>();
			x.bonus(nv).forEach((k, v) -> l.add(tr("bn." + k).getString() + numeroDe(k, v)));
			Text soma = Text.literal(String.join(", ", l)), onde = a == null ? tr("pet.achar", tr("pet." + x.id() + ".onde")) : tr("pet.golpe", decimal(x.dano(nv)).replace(".0", ""));
			float ah = 44 + Desenho.altura(soma, lw - 16, 0.75f) + Desenho.altura(onde, lw - 16, 0.7f);
			cartao(cx, ey, lw, ah, 0.3f, cor);
			d.texto(tr("cl.nivel", nv + "/" + Companheiros.MAX), cx + 8, ey + 6, 0.8f, BRANCO);
			boolean max = nv >= Companheiros.MAX;
			if (a != null) d.direita(max ? tr("maximo") : Text.literal(a.xp + "/" + Companheiros.custo(nv) + " XP"), cx + lw - 8, ey + 6, 0.7f, max ? OURO : CINZA);
			d.barra(cx + 8, ey + 16, lw - 16, 5, suave("px" + amigo, a == null ? 0 : max ? 1 : (float) a.xp / Companheiros.custo(nv), 8), Desenho.mistura(cor, 0xFFFFFFFF, 0.35f), cor);
			d.texto(tr("pet.bonus"), cx + 8, ey + 26, 0.65f, OURO);
			float by = ey + 34;
			by += d.paragrafo(soma, cx + 8, by, lw - 16, 0.75f, a == null ? CINZA : VERDE) + 3;
			d.paragrafo(onde, cx + 8, by, lw - 16, 0.7f, CINZA);
			ey += ah + 5;
			if (a == null) {
				Text t = tr(x.id().equals("dragao") ? "pet.ovo" : "pet.domar");
				ey += d.paragrafo(t, cx + 4, ey, lw - 8, 0.75f, OURO) + 4;
			} else {
				boolean fora = f.petAtivo.equals(x.id());
				botao("chama", cx, ey, x.id().equals("dragao") ? lw / 2 - 2 : lw, 16, tr(fora ? "pet.guardar" : "pet.chamar"), fora ? CINZA : VERDE, true, () -> SwordMastersCliente.pedir("pet", amigo, 0));
				if (x.id().equals("dragao")) botao("monta", cx + lw / 2 + 2, ey, lw / 2 - 2, 16, tr("pet.montar"), ROXO, client != null && client.player != null && Companheiros.podeMontar(client.player, f), () -> {
					SwordMastersCliente.pedir("pet", amigo, 1);
					close();
				});
				ey += 21;
				ey += d.paragrafo(tr("pet.nome"), cx + 4, ey, lw - 8, 0.65f, APAGADO) + 4;
			}
			// à direita: habilidades
			for (int i = 0; i < x.seg().length; i++) {
				boolean abre = a != null && nv >= Companheiros.ABRE[i];
				MutableText z = tr("pet." + x.id() + ".h" + i + ".diz");
				if (x.seg()[i] > 0) z.append(", ").append(tr("pet.cada", x.seg()[i]));
				float bh = Math.max(28, 17 + Desenho.altura(z, rw - 38, 0.7f));
				cartao(rx, dy, rw, bh, abre ? 0.4f : 0, cor);
				d.simbolo("pet_" + x.id() + "_" + i, rx + 5, dy + bh / 2 - 10, 20, abre ? 1 : 0.4f);
				Text n = tr("pet." + x.id() + ".h" + i);
				d.texto(n, rx + 30, dy + 5, Math.min(0.85f, (rw - 62) / Desenho.largura(n, 1)), abre ? BRANCO : APAGADO);
				d.direita(tr("cl.nivel", Companheiros.ABRE[i]), rx + rw - 7, dy + 5, 0.65f, abre ? VERDE : CINZA);
				d.paragrafo(z, rx + 30, dy + 14, rw - 38, 0.7f, CINZA);
				dy += bh + 4;
			}
			alturaLista = Math.max(ey, dy) + rolagem - cy;
		});
	}

	// ---------- Artefatos ----------
	private static final String[] OFICIO = {"bancada_fusao", "mesa_arcana", "quadro_caca", "lapidadora"};

	private void missoes(Ficha f) {
		lista(() -> {
			float y = cy - rolagem;
			Missoes.Missao prox = Missoes.proxima(f);
			Text como = prox == null ? tr("mis.fim") : prox.como();
			float ah = 34 + Desenho.altura(como, cw - 24, 0.8f) + (prox == null ? -20 : 4);
			cartao(cx, y, cw - 4, ah, 0.7f, OURO);
			if (prox == null) d.paragrafo(como, cx + 10, y + 7, cw - 24, 0.9f, OURO);
			else {
				d.texto(tr("mis.agora"), cx + 10, y + 7, 0.65f, OURO);
				d.texto(prox.nome(), cx + 10, y + 15, 1, BRANCO);
				d.paragrafo(como, cx + 10, y + 27, cw - 24, 0.8f, 0xFFCFCBDC);
				premios(prox, cx + cw - 14, y + 8, 14);
			}
			y += ah + 8;
			// os pedidos da vila, um cartão por ofício
			int etapas = com.swordmasters.vila.Pedidos.total(f), todas = com.swordmasters.vila.Pedidos.TODOS.values().stream().mapToInt(List::size).sum();
			d.texto(tr("ped.titulo"), cx + 2, y, 1, OURO);
			d.direita(tr("mis.feitas", etapas, todas), cx + cw - 6, y + 1, 0.8f, CINZA);
			d.barra(cx + 2, y + 11, cw - 8, 4, cresce("r:ped", (float) etapas / todas), 0xFFFFE08A, 0xFFD98E1B);
			y += 20;
			float pw = (cw - 8) / 2;
			for (int k = 0; k < 4; k++) {
				String q = com.swordmasters.vila.Pedidos.QUEM.get(k);
				var p = com.swordmasters.vila.Pedidos.atual(f, q);
				boolean on = com.swordmasters.vila.Pedidos.aceito(f, q);
				float x = cx + k % 2 * (pw + 4), by = y + k / 2 * 38;
				cartao(x, by, pw, 34, on ? 0.7f : p == null ? 0.35f : 0, p == null ? VERDE : OURO);
				d.item(item(OFICIO[k]), x + 6, by + 8, 18);
				d.texto(Text.translatable("entity.minecraft.villager." + q), x + 30, by + 5, 0.85f, p == null ? VERDE : BRANCO);
				Text n = p == null ? tr("ped.acabou") : tr("ped." + q + "." + com.swordmasters.vila.Pedidos.etapa(f, q));
				d.texto(n, x + 30, by + 15, Math.min(0.7f, (pw - 36) / Desenho.largura(n, 1)), OURO);
				Text z = p == null ? Text.empty() : !on ? tr("ped.va") : p.como().copy().append(p.tipo().equals("mata") ? " (" + com.swordmasters.vila.Pedidos.feito(f, q, t -> 0) + ")" : "");
				d.texto(z, x + 30, by + 24, Math.min(0.65f, (pw - 36) / Math.max(1, Desenho.largura(z, 1))), CINZA);
			}
			y += 82;
			for (int k = 0; k < Missoes.CAPITULOS; k++) {
				int cap = k;
				List<Missoes.Missao> l = Missoes.TODAS.stream().filter(m -> m.capitulo() == cap).toList();
				long feitas = l.stream().filter(m -> f.feitas.contains(m.id())).count();
				d.texto(tr("capitulo." + k), cx + 2, y, 1, OURO);
				d.direita(tr("mis.feitas", feitas, l.size()), cx + cw - 6, y + 1, 0.8f, CINZA);
				d.barra(cx + 2, y + 11, cw - 8, 4, cresce("r:cap" + k, (float) feitas / l.size()), 0xFFFFE08A, 0xFFD98E1B);
				y += 20;
				for (Missoes.Missao m : l) {
					boolean feita = f.feitas.contains(m.id());
					Text corpo = m.pronta() ? m.como() : tr("mis.breve");
					float mh = 16 + Desenho.altura(corpo, cw - 100, 0.72f);
					if (y + mh > cy && y < cy + ch) {
						boolean em = sobre(cx, Math.max(y, cy), cw - 4, mh) && my < cy + ch;
						cartao(cx, y, cw - 4, mh, suave("mi" + m.id(), em ? 1 : feita ? 0.35f : 0, 12), feita ? VERDE : ROXO);
						d.jogo(feita ? "widget/checkbox_selected" : "widget/checkbox", cx + 5, y + mh / 2 - 6, 12, 12);
						d.texto(m.nome(), cx + 21, y + 5, 0.85f, !m.pronta() ? APAGADO : feita ? VERDE : BRANCO);
						d.paragrafo(corpo, cx + 21, y + 14, cw - 100, 0.72f, m.pronta() ? CINZA : APAGADO);
						if (m.pronta() && !feita) premios(m, cx + cw - 12, y + mh / 2 - 6, 12);
					}
					y += mh + 4;
				}
				y += 6;
			}
			alturaLista = y + rolagem - cy;
		});
	}

	private void premios(Missoes.Missao m, float dir, float y, float t) {
		for (Missoes.Premio q : m.premios()) {
			dir -= t + 6;
			ItemStack s = q.pilha();
			d.item(s, dir, y, t);
			c().getMatrices().push();
			c().getMatrices().translate(0, 0, 200);
			d.texto(String.valueOf(q.n()), dir + t - 3, y + t - 5, 0.7f, BRANCO);
			c().getMatrices().pop();
		}
	}

	// ---------- Guia ----------
	// ---------- Clã ----------
	private boolean digitando;
	private String escrito = "";

	private void cla(Ficha f) {
		lista(() -> {
			float y = cy - rolagem;
			var n = f.cla;
			String nome = n.getString("nome");
			if (nome.isEmpty()) {
				y = recado(tr("cla.diz"), y);
				for (String x : com.swordmasters.vila.Clas.lista(n, "convites")) {
					String[] q = x.split("\t");
					cartao(cx, y, cw - 4, 26, 0.5f, VERDE);
					d.texto(tr("cla.de", q[1], q[2]), cx + 10, y + 9, 0.9f, BRANCO);
					botao("ce" + q[0], cx + cw - 84, y + 5, 74, 16, tr("cla.entrar"), VERDE, true, () -> SwordMastersCliente.pedir("entrar", q[0]));
					y += 30;
				}
				cartao(cx, y, cw - 4, 44, digitando ? 1 : 0.2f, OURO);
				d.texto(tr("cla.nome"), cx + 10, y + 7, 0.8f, CINZA);
				d.caixa(cx + 10, y + 18, cw - 120, 16, 0, 0xFF000000);
				d.contorno(cx + 10, y + 18, cw - 120, 16, digitando ? BRANCO : 0xFFA0A0A0);
				d.texto(escrito + (digitando && tempo() % 1 < 0.5f ? "_" : ""), cx + 14, y + 22, 1, BRANCO);
				zona(cx + 10, y + 18, cw - 120, 16, () -> digitando = true);
				botao("cc", cx + cw - 102, y + 18, 90, 16, tr("cla.criar"), OURO, escrito.trim().length() >= 3, () -> {
					SwordMastersCliente.pedir("criar", escrito);
					digitando = false;
				});
				alturaLista = y + 50 + rolagem - cy;
				return;
			}
			digitando = false;
			String eu = client == null || client.player == null ? "" : client.player.getNameForScoreboard(), lider = n.getString("lider");
			boolean manda = eu.equals(lider);
			int cor = 0xFF000000 | n.getInt("cor");
			List<String> membros = com.swordmasters.vila.Clas.lista(n, "membros"), aqui = com.swordmasters.vila.Clas.lista(n, "online"), livres = com.swordmasters.vila.Clas.lista(n, "livres");
			cartao(cx, y, cw - 4, 46, 0.7f, cor);
			d.texto(nome, cx + 10, y + 8, 1.3f, cor);
			d.direita(tr("cla.membros", membros.size(), com.swordmasters.vila.Clas.MAX), cx + cw - 14, y + 10, 0.8f, CINZA);
			float bw = (cw - 28) / 3;
			botao("ccor", cx + 8, y + 25, bw, 15, tr("cla.cor"), cor, manda, () -> SwordMastersCliente.pedir("cor", ""));
			botao("cfogo", cx + 12 + bw, y + 25, bw, 15, tr(n.getBoolean("fogo") ? "cla.fogo1" : "cla.fogo0"), n.getBoolean("fogo") ? 0xFFFF5555 : VERDE, manda, () -> SwordMastersCliente.pedir("fogo", ""));
			botao("csai", cx + 16 + bw * 2, y + 25, bw, 15, tr("cla.sair"), 0xFFFF5555, true, () -> perguntar(tr("cla.sair"), tr("cla.sair.diz"), () -> SwordMastersCliente.pedir("sair", "")));
			y += 52;
			for (String m : membros) {
				boolean on = aqui.contains(m);
				cartao(cx, y, cw - 4, 22, on ? 0.35f : 0, cor);
				d.gomos(cx + 8, y + 8, 6, on ? 1 : 0, 1, VERDE);
				d.texto(m, cx + 20, y + 7, 1, on ? BRANCO : APAGADO);
				if (m.equals(lider)) d.texto(tr("cla.lider"), cx + 26 + Desenho.largura(Text.literal(m), 1), y + 8, 0.75f, OURO);
				if (manda && !m.equals(eu)) {
					botao("cl" + m, cx + cw - 146, y + 3, 66, 15, tr("cla.passar"), OURO, true, () -> perguntar(tr("cla.passar"), tr("cla.passar.diz", m), () -> SwordMastersCliente.pedir("lider", m)));
					botao("cx" + m, cx + cw - 76, y + 3, 66, 15, tr("cla.expulsar"), 0xFFFF5555, true, () -> SwordMastersCliente.pedir("expulsar", m));
				}
				y += 25;
			}
			if (!livres.isEmpty()) {
				d.texto(tr("cla.chamar"), cx + 2, y + 4, 0.9f, OURO);
				y += 16;
				for (String m : livres) {
					cartao(cx, y, cw - 4, 22, 0, OURO);
					d.texto(m, cx + 10, y + 7, 1, BRANCO);
					botao("ci" + m, cx + cw - 76, y + 3, 66, 15, tr("cla.convidar"), VERDE, membros.size() < com.swordmasters.vila.Clas.MAX, () -> SwordMastersCliente.pedir("convidar", m));
					y += 25;
				}
			}
			alturaLista = y + rolagem - cy;
		});
	}

	@Override
	public boolean charTyped(char c, int mods) {
		if (!digitando || aba != Aba.CLA) return super.charTyped(c, mods);
		if (escrito.length() < 16 && net.minecraft.util.StringHelper.isValidChar(c)) escrito += c;
		return true;
	}

	// ---------- Opções ----------
	private void opcoes(Ficha f) {
		lista(() -> {
			float y = cy - rolagem;
			y = tecla(y, "tecla", SwordMastersCliente.PAINEL);
			y = tecla(y, "tecla_hab", SwordMastersCliente.HABILIDADE);
			if (!f.segunda.isEmpty()) y = tecla(y, "tecla_segunda", SwordMastersCliente.SEGUNDA);
			if (Classes.venceu(f)) y = tecla(y, "tecla_monarca", SwordMastersCliente.MONARCA);
			y = tecla(y, "tecla_troca", SwordMastersCliente.TROCAR);
			y = tecla(y, "tecla_poder", SwordMastersCliente.PODER);
			y = tecla(y, "tecla_super", SwordMastersCliente.SUPER);
			y = tecla(y, "tecla_rolar", SwordMastersCliente.ROLAR);
			y = tecla(y, "tecla_aparar", SwordMastersCliente.APARAR);
			y = tecla(y, "tecla_mirar", SwordMastersCliente.MIRAR);
			y = tecla(y, "tecla_missoes", SwordMastersCliente.MISSOES);
			y = opcao(y, "controles", tr("op.abrir"), OURO, () -> {
				if (client != null) client.setScreen(new net.minecraft.client.gui.screen.option.KeybindsScreen(this, client.options));
			});
			y = opcao(y, "barra", tr(f.barra ? "ligada" : "desligada"), f.barra ? VERDE : CINZA, () -> SwordMastersCliente.pedir("barra", 0, 0));
			if (f.passo < com.swordmasters.nivel.Passos.TODOS.size()) y = opcao(y, "guia", tr(f.semGuia ? "desligada" : "ligada"), f.semGuia ? CINZA : VERDE, () -> SwordMastersCliente.pedir("guia", 0, 0));
			y = opcao(y, "esgrima", tr(f.semEsgrima ? "desligada" : "ligada"), f.semEsgrima ? CINZA : VERDE, () -> SwordMastersCliente.pedir("esgrima", 0, 0));
			y = opcao(y, "movimento", tr(f.semMovimento ? "desligada" : "ligada"), f.semMovimento ? CINZA : VERDE, () -> SwordMastersCliente.pedir("movimento", 0, 0));
			y = opcao(y, "corpo", tr(f.semCorpo ? "desligada" : "ligada"), f.semCorpo ? CINZA : VERDE, () -> SwordMastersCliente.pedir("corpo", 0, 0));
			y = opcao(y, "numeros", tr(f.semNumeros ? "desligada" : "ligada"), f.semNumeros ? CINZA : VERDE, () -> SwordMastersCliente.pedir("numeros", 0, 0));
			y = opcao(y, "golpes", tr(f.semGolpes ? "desligada" : "ligada"), f.semGolpes ? CINZA : VERDE, () -> SwordMastersCliente.pedir("golpes", 0, 0));
			y = opcao(y, "dif", tr("op.dif." + f.dif), f.dif == 2 ? 0xFFFF5555 : f.dif == 0 ? VERDE : OURO, () -> SwordMastersCliente.pedir("dif", 0, 0));
			if (com.swordmasters.classe.Vocacao.atual(f) != null) y = opcao(y, "brasao", tr(f.semBrasao ? "desligada" : "ligada"), f.semBrasao ? CINZA : VERDE, () -> SwordMastersCliente.pedir("brasao", 0, 0));
			y = opcao(y, "lua", tr(f.semLua ? "desligada" : "ligada"), f.semLua ? CINZA : 0xFFFF5555, () -> SwordMastersCliente.pedir("lua", 0, 0));
			y = opcao(y, "efeitos", tr("op.efeitos." + f.efeitos), ROXO, () -> SwordMastersCliente.pedir("efeitos", 0, 0));
			botao("recomeca", cx, y + 2, 130, 16, tr("recomecar"), 0xFFFF4D5E, f.nivel > 1 || f.xp > 0, () -> perguntar(tr("recomecar"), tr("recomecar.diz"), () -> SwordMastersCliente.pedir("recomecar", 0, 0)));
			d.texto(tr("op.idioma"), cx + 138, y + 7, 0.7f, APAGADO);
			alturaLista = y + 22 + rolagem - cy;
		});
	}

	private float tecla(float y, String k, KeyBinding t) {
		boolean e = esperaTecla && mudando == t;
		return opcao(y, k, e ? tr("op.aperte") : SwordMastersCliente.nome(t), e ? OURO : ROXO, () -> {
			esperaTecla = true;
			mudando = t;
		});
	}

	private float opcao(float y, String k, Text valor, int cor, Runnable r) {
		cartao(cx, y, cw - 4, 36, 0, cor);
		d.texto(tr("op." + k), cx + 10, y + 7, 1, BRANCO);
		d.paragrafo(tr("op." + k + ".diz"), cx + 10, y + 19, cw - 124, 0.7f, CINZA);
		botao("op" + k, cx + cw - 104, y + 10, 92, 16, valor, cor, true, r);
		return y + 41;
	}

	// ---------- Masmorra ----------
	/** Um cartão por chefe: revanche, melhor tempo e quantas vezes caiu. */
	private void chefes(Ficha f) {
		lista(() -> {
			float y = recado(tr("rv.diz"), cy - rolagem) + 1;
			for (String id : com.swordmasters.mundo.Revanche.LISTA) {
				if (!com.swordmasters.monstro.Monstros.TIPOS.containsKey(id)) continue;
				int r = f.revanche(id), t = f.recorde(id), v = f.chefes.getCompound(id).getInt("v");
				boolean foi = r >= 0;
				cartao(cx, y, cw - 4, 34, suave("rv" + id, sobre(cx, y, cw - 4, 34) ? 1 : foi ? 0.3f : 0, 12), r >= 10 ? 0xFFFF7BE0 : foi ? OURO : APAGADO);
				d.jogo("advancements/" + (r >= 5 ? "challenge" : "task") + (foi ? "_frame_obtained" : "_frame_unobtained"), cx + 5, y + 4, 26, 26);
				d.item(item("ovo_" + id), cx + 10, y + 9, 16);
				d.texto(Text.translatable("entity.swordmasters." + id), cx + 37, y + 5, 0.95f, foi ? BRANCO : CINZA);
				if (foi) {
					d.gomos(cx + 37, y + 19, 7, r, 10, r >= 10 ? 0xFFFF7BE0 : OURO);
					d.texto(r == 0 ? tr("rv.nenhuma") : tr("rv.nivel", com.swordmasters.mundo.Revanche.romano(r)), cx + 122, y + 19, 0.75f, r > 0 ? OURO : CINZA);
					d.direita(t > 0 ? tr("rv.tempo", com.swordmasters.mundo.Revanche.tempo(t)) : tr("rv.semtempo"), cx + cw - 12, y + 6, 0.85f, t > 0 ? VERDE : APAGADO);
					if (v > 0) d.direita(tr("rv.vezes", v), cx + cw - 12, y + 19, 0.75f, CINZA);
				} else d.texto(tr("rv.falta", com.swordmasters.nivel.Dificuldade.feitoPara(id)), cx + 37, y + 18, 0.75f, APAGADO);
				y += 38;
			}
			alturaLista = y + rolagem - cy;
		});
	}

	// ---------- Bestiário ----------
	private static String criatura = "";
	private static final Map<String, net.minecraft.entity.LivingEntity> BICHOS = new HashMap<>();
	private static final int[] CORES_GRAU = {APAGADO, 0xFFC8CCD4, 0xFF5BE06A, 0xFF4FA3FF, 0xFFFFB92E};

	public static void verCriatura(String id) {
		criatura = id;
	}

	private net.minecraft.entity.LivingEntity bicho(String id) {
		if (client == null || client.world == null) return null;
		var m = BICHOS.get(id);
		if (m != null && m.getWorld() == client.world) return m;
		m = com.swordmasters.monstro.Monstros.TIPOS.get(id).create(client.world);
		if (m == null) return null;
		m.setPosition(0, -9000, 0);
		BICHOS.put(id, m);
		return m;
	}

	private void bestiario(Ficha f) {
		float lado = Math.min(178, cw * 0.46f), px = cx + lado + 6, pw = cw - lado - 10, inteira = cw;
		if (criatura.isEmpty()) criatura = com.swordmasters.nivel.Bestiario.lista(false).get(0);
		cw = lado;
		lista(() -> {
			float y = cy - rolagem;
			d.texto(tr("bs.vistos", com.swordmasters.nivel.Bestiario.vistos(f), com.swordmasters.nivel.Bestiario.total()), cx + 2, y + 1, 0.8f, OURO);
			d.direita(tr("bs.elites", f.abates.getInt("elites")), cx + cw - 6, y + 1, 0.7f, CINZA);
			y += 12;
			int cols = Math.max(4, (int) ((cw - 4) / 22));
			for (boolean chefes : new boolean[]{false, true}) {
				d.texto(tr(chefes ? "bs.chefes" : "bs.monstros"), cx + 2, y, 0.75f, CINZA);
				y += 10;
				List<String> l = com.swordmasters.nivel.Bestiario.lista(chefes);
				for (int i = 0; i < l.size(); i++) {
					String id = l.get(i);
					float sx = cx + 2 + i % cols * 22, sy = y + i / cols * 22;
					int g = com.swordmasters.nivel.Bestiario.grau(f, id);
					boolean em = sobre(sx, sy, 20, 20);
					d.slot(sx, sy, 20);
					if (g > 0) d.item(item("ovo_" + id), sx + 2, sy + 2, 16);
					else d.centro(Text.literal("?"), sx + 10, sy + 6, 1.1f, 0xFF4A4A4A);
					if (g > 1) d.contorno(sx, sy, 20, 20, CORES_GRAU[g]);
					if (id.equals(criatura)) d.contorno(sx - 1, sy - 1, 22, 22, BRANCO);
					else if (em) d.contorno(sx - 1, sy - 1, 22, 22, 0xFFFFFFA0);
					zona(sx, sy, 20, 20, () -> {
						clique();
						criatura = id;
					});
				}
				y += (l.size() + cols - 1) / cols * 22 + 5;
			}
			alturaLista = y + rolagem - cy;
		});
		cw = inteira;
		var e = com.swordmasters.monstro.Monstros.ESPECIES.get(criatura);
		int n = com.swordmasters.nivel.Bestiario.abates(f, criatura), g = com.swordmasters.nivel.Bestiario.grau(f, criatura), falta = com.swordmasters.nivel.Bestiario.proximo(f, criatura);
		cartao(px, cy, pw, ch, 0.2f, CORES_GRAU[g]);
		Text nome = n > 0 ? Text.translatable("entity.swordmasters." + criatura) : tr("bs.oculto");
		d.centro(nome, px + pw / 2, cy + 6, Math.min(1.05f, (pw - 10) / Desenho.largura(nome, 1)), n > 0 ? BRANCO : CINZA);
		float alto = Math.min(88, ch * 0.44f), qy = cy + 18;
		d.blocos("deepslate_tiles", px + 6, qy, pw - 12, alto, 0.42f);
		d.relevo(px + 6, qy, pw - 12, alto, 0xFF24160C, 0xFF7A5735);
		var b = bicho(criatura);
		if (b != null) {
			b.age = (int) (Estado.agora() / 50);
			float t = (alto - 14) / Math.max(e.altura(), e.largura() * 1.1f) / (e.chefe() ? 1.55f : 1.12f);
			c().draw();
			if (n == 0) com.mojang.blaze3d.systems.RenderSystem.setShaderColor(0, 0, 0, 1);
			InventoryScreen.drawEntity(c(), (int) px + 7, (int) qy + 1, (int) (px + pw) - 7, (int) (qy + alto) - 1, Math.max(5, (int) t), 0.0625f, (float) mx, (float) my, b);
			c().draw();
			com.mojang.blaze3d.systems.RenderSystem.setShaderColor(1, 1, 1, 1);
		}
		float y = qy + alto + 5;
		for (int i = 0; i < 4; i++) d.gomos(px + 8 + i * 10, y, 8, i < g ? 1 : 0, 1, CORES_GRAU[Math.max(1, g)]);
		d.texto(tr("bs.grau." + g), px + 52, y + 1, 0.8f, CORES_GRAU[g]);
		d.direita(falta > 0 ? tr("bs.conta", n, falta) : tr("bs.vezes", n), px + pw - 8, y + 1, 0.75f, CINZA);
		y += 13;
		y += d.paragrafo(tr("bicho." + criatura), px + 8, y, pw - 16, 0.72f, n > 0 ? 0xFFDAD6E6 : CINZA) + 3;
		if (g > 1) {
			d.texto(tr("bs.forca", Math.round(e.vida()), Math.round(e.dano())), px + 8, y, 0.72f, 0xFFFF9A8A);
			d.direita(tr("bs.bonus", com.swordmasters.nivel.Bestiario.bonus(g)), px + pw - 8, y, 0.72f, VERDE);
		} else d.texto(tr("bs.estude", com.swordmasters.nivel.Bestiario.bonus(2)), px + 8, y, 0.68f, APAGADO);
		y += 10;
		if (g == 0) return;
		int k = 0;
		for (var q : e.saque()) for (String i : q.itens()) {
			if (k >= (int) ((pw - 14) / 19) || k > 2 && g < 3) break;
			ItemStack s = i.contains(":") ? new ItemStack(Registries.ITEM.get(net.minecraft.util.Identifier.of(i))) : item(i);
			float sx = px + 8 + k++ * 19, sy = Math.min(y, cy + ch - 22);
			d.slot(sx, sy, 18);
			d.item(s, sx + 1, sy + 1, 16);
			if (sobre(sx, sy, 18, 18)) c().drawTooltip(net.minecraft.client.MinecraftClient.getInstance().textRenderer, s.getName(), (int) mx, (int) my);
		}
	}

	private void masmorra(Ficha f) {
		lista(() -> {
			float y = cy - rolagem;
			d.item(item("chave_masmorra"), cx + 6, y + 2, 24);
			d.texto(tr("ms.titulo"), cx + 38, y + 3, 1.2f, OURO);
			int[] s = f.masmorra;
			d.texto(tr("ms.maior", f.andar), cx + 38, y + 16, 0.75f, CINZA);
			int tem = client == null || client.player == null ? 0 : client.player.getInventory().count(Masmorra.chave);
			d.direita(tr("ms.chaves", tem), cx + cw - 8, y + 5, 0.9f, tem > 0 ? VERDE : APAGADO);
			y += 32;
			if (s != null) {
				boolean fim = s[1] == Masmorra.FIM;
				cartao(cx, y, cw - 4, 58, 0.7f, OURO);
				d.centro(tr(fim ? "ms.vencido" : "ms.andar", s[0]), cx + cw / 2, y + 9, 1.4f, fim ? VERDE : BRANCO);
				Text t = fim ? tr("ms.volta", s[4]) : s[1] == Masmorra.CHEFE ? Text.translatable("entity.swordmasters." + Masmorra.chefe(s[0])) : tr("ms.onda", Math.max(1, s[2]), Masmorra.ondas(s[0]));
				d.centro(t, cx + cw / 2, y + 27, 0.9f, OURO);
				d.centro(tr("masmorra." + Masmorra.tema(s[0])), cx + cw / 2, y + 41, 0.75f, CINZA);
				y += 64;
				float bw = (cw - 8) / 2;
				if (fim) botao("sobe", cx, y, bw, 18, tr("ms.subir", s[0] + 1), VERDE, true, () -> {
					SwordMastersCliente.pedir("masmorra", 0, 1);
					close();
				});
				botao("sai", fim ? cx + bw + 4 : cx + bw / 2, y, bw, 18, tr(fim ? "ms.sair_premios" : "ms.sair"), fim ? OURO : 0xFFFF4D5E, true, () -> {
					if (fim) {
						SwordMastersCliente.pedir("masmorra", 0, 2);
						close();
					} else perguntar(tr("ms.sair"), tr("ms.sair.diz"), () -> {
						SwordMastersCliente.pedir("masmorra", 0, 2);
						close();
					});
				});
				alturaLista = y + 22 + rolagem - cy;
				return;
			}
			y = recado(tr("ms.diz"), y) + 1;
			boolean pode = tem > 0 || client != null && client.player != null && client.player.isCreative();
			int col = 2, max = f.andar + 1, i = 0;
			float bw = (cw - 8) / col;
			for (int n = max; n >= Math.max(1, max - 9); n--, i++) {
				int andar = n;
				String tema = Masmorra.tema(n);
				int cor = switch (tema) {
					case "fornalha" -> 0xFFFF7A1F;
					case "gelida" -> 0xFF7FD4FF;
					case "vazia" -> 0xFFB07CF0;
					default -> 0xFF5FC9A8;
				};
				float x = cx + i % col * (bw + 4), by = y + i / col * 40;
				cartao(x, by, bw, 36, suave("ms" + n, sobre(x, by, bw, 36) ? 1 : n == max ? 0.5f : 0.1f, 12), cor);
				d.jogo("advancements/" + (n % 5 == 0 ? "challenge" : "task") + (n <= f.andar ? "_frame_obtained" : "_frame_unobtained"), x + 5, by + 5, 26, 26);
				d.centro(Text.literal(String.valueOf(n)), x + 18.5f, by + 13.5f, n > 99 ? 0.9f : 1.2f, BRANCO);
				d.texto(tr("masmorra." + tema), x + 36, by + 4, 0.85f, BRANCO);
				MutableText t = tr("ms.ondas", Masmorra.ondas(n));
				if (n == max) t.append(", ").append(tr("ms.novo"));
				d.texto(t, x + 36, by + 15, 0.65f, n == max ? VERDE : CINZA);
				String mal = Masmorra.maldicao(n);
				Text extra = Masmorra.especial(n) ? Text.translatable("entity.swordmasters." + Masmorra.chefe(n)) : mal.isEmpty() ? Text.empty() : tr("mal." + mal);
				d.texto(extra, x + 36, by + 25, Math.min(0.65f, (bw - 92) / Math.max(1, Desenho.largura(extra, 1))), Masmorra.especial(n) ? 0xFFFF55FF : mal.equals("dourada") ? OURO : 0xFFFF7A6B);
				botao("en" + n, x + bw - 50, by + 10, 44, 16, tr("ms.entrar"), cor, pode, () -> {
					SwordMastersCliente.pedir("masmorra", andar, 0);
					close();
				});
			}
			y += (i + col - 1) / col * 40 + 4;
			if (!f.recordes.isEmpty()) {
				d.texto(tr("ms.recordes"), cx + 2, y, 0.95f, OURO);
				y += 12;
				for (int k = 0; f.recordes.contains("n" + k); k++) {
					cartao(cx, y, cw - 4, 15, k == 0 ? 0.6f : 0, OURO);
					d.texto(Text.literal((k + 1) + ".  " + f.recordes.getString(String.valueOf(k))), cx + 8, y + 4, 0.8f, k == 0 ? OURO : BRANCO);
					d.direita(tr("ms.andar", f.recordes.getInt("n" + k)), cx + cw - 12, y + 4, 0.8f, CINZA);
					y += 17;
				}
			}
			alturaLista = y + rolagem - cy;
		});
	}

	// ---------- Confirmação ----------
	private void perguntar(Text titulo, Text texto, Runnable r) {
		pergunta = titulo;
		explica = texto;
		confirma = r;
		suaves.put("dialogo", 0f);
	}

	private void dialogo() {
		zonas.clear();
		float a = suave("dialogo", 1, 14);
		c().getMatrices().push();
		c().getMatrices().translate(0, 0, 400);
		d.caixa(x0, y0, w, h, 0, Desenho.alfa(0xFF000000, 0.65f * a));
		float dw = 220, dh = 46 + Desenho.altura(explica, dw - 24, 0.85f), x = x0 + (w - dw) / 2, y = y0 + (h - dh) / 2 + 8 * (1 - a);
		cartao(x, y, dw, dh, 1, OURO);
		d.centro(pergunta, x + dw / 2, y + 9, 1.1f, BRANCO);
		d.paragrafo(explica, x + 12, y + 23, dw - 24, 0.85f, 0xFFCFCBDC);
		botao("nao", x + 12, y + dh - 21, (dw - 30) / 2, 15, tr("cancelar"), CINZA, true, () -> pergunta = null);
		botao("sim", x + 18 + (dw - 30) / 2, y + dh - 21, (dw - 30) / 2, 15, tr("confirmar"), OURO, true, () -> {
			confirma.run();
			pergunta = null;
		});
		c().getMatrices().pop();
	}

	// ---------- Mouse e teclado ----------
	@Override
	public boolean mouseClicked(double x, double y, int botao) {
		if (botao != 0) return super.mouseClicked(x, y, botao);
		moveu = false;
		for (int i = zonas.size() - 1; i >= 0; i--)
			if (zonas.get(i).tem(x, y)) {
				zonas.get(i).acao.run();
				return true;
			}
		arrastando = pergunta == null && aba == Aba.HABILIDADES && x > cx && x < cx + larguraArvore() && y > cy && y < cy + ch;
		return arrastando;
	}

	@Override
	public boolean mouseReleased(double x, double y, int botao) {
		if (arrastando && !moveu) escolhida = null;
		arrastando = false;
		return super.mouseReleased(x, y, botao);
	}

	@Override
	public boolean mouseDragged(double x, double y, int botao, double dx, double dy) {
		if (!arrastando) return super.mouseDragged(x, y, botao, dx, dy);
		moveu = true;
		panX = Math.max(-180 * zoom, Math.min(180 * zoom, panX + (float) dx));
		panY = Math.max(-150 * zoom, Math.min(150 * zoom, panY + (float) dy));
		return true;
	}

	@Override
	public boolean mouseScrolled(double x, double y, double lado, double cima) {
		if (pergunta != null) return true;
		if (aba == Aba.HABILIDADES) zoomAlvo = Math.max(0.8f, Math.min(2.2f, zoomAlvo * (cima > 0 ? 1.15f : 1 / 1.15f)));
		else rolagemAlvo -= (float) cima * 26;
		return true;
	}

	@Override
	public boolean keyPressed(int tecla, int codigo, int mods) {
		if (digitando && aba == Aba.CLA) {
			if (tecla == GLFW.GLFW_KEY_BACKSPACE && !escrito.isEmpty()) escrito = escrito.substring(0, escrito.length() - 1);
			else if (tecla == GLFW.GLFW_KEY_ESCAPE || tecla == GLFW.GLFW_KEY_ENTER) digitando = false;
			return true;
		}
		if (esperaTecla) {
			esperaTecla = false;
			if (tecla != GLFW.GLFW_KEY_ESCAPE && client != null) {
				mudando.setBoundKey(InputUtil.fromKeyCode(tecla, codigo));
				KeyBinding.updateKeysByCode();
				client.options.write();
			}
			return true;
		}
		if (pergunta != null && tecla == GLFW.GLFW_KEY_ESCAPE) {
			pergunta = null;
			return true;
		}
		if (SwordMastersCliente.PAINEL.matchesKey(tecla, codigo)) {
			close();
			return true;
		}
		return super.keyPressed(tecla, codigo, mods);
	}
}
