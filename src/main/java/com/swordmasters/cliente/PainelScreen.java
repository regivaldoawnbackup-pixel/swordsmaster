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

/** O painel do SwordMasters: status, habilidades, missões, guia e opções. */
public class PainelScreen extends Screen {
	static final int OURO = 0xFFF2B632, ROXO = 0xFFA64DFF, BRANCO = 0xFFF4F2FA, CINZA = 0xFFA09CB0, APAGADO = 0xFF5D5A6B, VERDE = 0xFF63E07F;

	public enum Aba {
		STATUS("espada_supremo"), HABILIDADES("cristal_mana"), CLASSE("calice_graal"), COMPANHEIROS("apito_almas"), ARTEFATOS("art_pena_fenix"), MISSOES("pergaminho_xp"), GUIA(null), MASMORRA("chave_masmorra"), MUNDO("pedestal_mestre"), OPCOES(null);

		final String icone;

		Aba(String icone) {
			this.icone = icone;
		}

		ItemStack pilha() {
			return icone != null ? item(icone) : new ItemStack(this == GUIA ? Items.KNOWLEDGE_BOOK : Items.COMPARATOR);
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
	private static int guia = -1;
	/** Na aba Classe: qual das três colunas está aberta e qual classe está sendo vista. */
	private static int quem;
	private static String vendo = "";
	private static KeyBinding mudando;
	private boolean trocando;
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

	public static void irPara(Aba a, Hab h) {
		aba = a;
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
		if (client != null && client.player != null) client.player.playSound(SoundEvents.UI_BUTTON_CLICK.value(), 0.35f, 1.3f);
	}

	private void botao(String id, float x, float y, float w, float h, Text t, int cor, boolean ligado, Runnable r) {
		boolean em = ligado && mx >= x && my >= y && mx < x + w && my < y + h;
		float s = suave("b:" + id, em ? 1 : 0, 14);
		if (s > 0.02f) d.brilho(x, y, w, h, 4, 5, Desenho.alfa(cor, 0.35f * s));
		int base = ligado ? Desenho.mistura(0xFF1C1A26, cor, 0.18f + 0.3f * s) : 0xFF17161D;
		d.caixa(x, y, w, h, 4, Desenho.mistura(base, 0xFFFFFFFF, 0.06f), base);
		d.contorno(x, y, w, h, 4, 0.6f, ligado ? Desenho.alfa(cor, 0.6f + 0.4f * s) : 0x33FFFFFF);
		float e = Math.min(1, (w - 6) / Math.max(1, Desenho.largura(t, 1)));
		e = Math.min(e, h < 14 ? 0.8f : 1);
		d.centro(t, x + w / 2, y + h / 2 - 3.8f * e, e, ligado ? BRANCO : APAGADO);
		if (ligado) zona(x, y, w, h, () -> {
			clique();
			r.run();
		});
	}

	private void cartao(float x, float y, float w, float h, float realce, int cor) {
		if (realce > 0.02f) d.brilho(x, y, w, h, 6, 6, Desenho.alfa(cor, 0.25f * realce));
		d.caixa(x, y, w, h, 6, Desenho.mistura(0xF01D1B27, 0xF02A2638, realce), 0xF0131219);
		d.contorno(x, y, w, h, 6, 0.6f, Desenho.mistura(0x30FFFFFF, Desenho.alfa(cor, 0.9f), realce));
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
			case COMPANHEIROS -> companheiros(f);
			case ARTEFATOS -> artefatos(f);
			case MISSOES -> missoes(f);
			case GUIA -> guia();
			case OPCOES -> opcoes(f);
			case MASMORRA -> masmorra(f);
			case MUNDO -> mundo(f);
		}
		pilha.pop();
		if (pergunta != null) dialogo();
		pilha.pop();
	}

	private void moldura(float abre) {
		d.brilho(x0, y0, w, h, 9, 18, Desenho.alfa(0xFF000000, 0.55f * abre));
		d.caixa(x0, y0, w, h, 9, 0xF4181622, 0xF40B0A10);
		c().enableScissor((int) x0 + 1, (int) y0 + 1, (int) (x0 + w) - 1, (int) (y0 + h) - 1);
		// feixes de luz e poeira ao fundo
		for (int i = 0; i < 4; i++) {
			float a = x0 + w * (0.55f + i * 0.13f) + (float) Math.sin(tempo() * 0.25 + i) * 8;
			d.linha(a + 50, y0, a - 70, y0 + h, 5 + i * 4, Desenho.alfa(i % 2 == 0 ? OURO : ROXO, 0.05f), 0);
		}
		for (int i = 0; i < 22; i++) {
			float v = (tempo() * (3 + i % 5) + i * 37.7f) % (h + 10);
			float px = x0 + (i * 97.3f) % w + (float) Math.sin(tempo() * 0.6 + i) * 5;
			d.circulo(px, y0 + h - v, 0.5f + i % 3 * 0.25f, Desenho.alfa(i % 3 == 0 ? OURO : ROXO, 0.35f), Desenho.alfa(ROXO, 0.2f));
		}
		c().disableScissor();
		d.contorno(x0, y0, w, h, 9, 0.8f, Desenho.alfa(OURO, 0.75f));
	}

	private DrawContext c() {
		return ctx;
	}

	private void menu() {
		float y = y0 + 40;
		float passo = Math.min(33, (h - 46) / Aba.values().length);
		float alvo = y + aba.ordinal() * passo;
		abaY = abaY < 0 ? alvo : abaY + (alvo - abaY) * (1 - (float) Math.exp(-dt * 16));
		d.caixa(x0 + 5, abaY, 25, passo - 4, 6, Desenho.alfa(ROXO, 0.45f), Desenho.alfa(ROXO, 0.18f));
		d.caixa(x0 + 2.5f, abaY + 5, 1.6f, passo - 14, 0.8f, OURO);
		for (Aba a : Aba.values()) {
			float ay = y + a.ordinal() * passo;
			boolean em = sobre(x0 + 4, ay, 28, passo - 3);
			float s = suave("aba" + a, em || a == aba ? 1 : 0, 14);
			float t = 14 + 3 * s;
			d.item(a.pilha(), x0 + 17.5f - t / 2, ay + (passo - 4) / 2 - t / 2, t);
			if (a == Aba.HABILIDADES && Estado.ficha.pontos() > 0 || a == Aba.CLASSE && (Estado.ficha.classe.isEmpty() || Classes.provou(Estado.ficha) && Estado.ficha.segunda.isEmpty())) {
				float p = 2.4f + 0.5f * (float) Math.sin(tempo() * 4);
				c().getMatrices().push();
				c().getMatrices().translate(0, 0, 200);
				d.luz(x0 + 27, ay + 4, 7, Desenho.alfa(OURO, 0.6f));
				d.circulo(x0 + 27, ay + 4, p, 0xFFFFE08A, OURO);
				c().getMatrices().pop();
			}
			if (em) {
				Text n = a.nome();
				float lw = Desenho.largura(n, 1) + 10;
				c().getMatrices().push();
				c().getMatrices().translate(0, 0, 350);
				d.caixa(x0 + 34, ay + 5, lw, 15, 4, 0xFF2A2638, 0xFF1A1824);
				d.contorno(x0 + 34, ay + 5, lw, 15, 4, 0.6f, Desenho.alfa(OURO, 0.8f));
				d.texto(n, x0 + 39, ay + 9, 1, BRANCO);
				c().getMatrices().pop();
			}
			zona(x0 + 4, ay, 28, passo - 3, () -> {
				if (aba == a) return;
				clique();
				aba = a;
				guia = -1;
				vendo = "";
				trocando = false;
				rolagem = rolagemAlvo = 0;
				trocouAba = Estado.agora();
				suaves.keySet().removeIf(k -> k.startsWith("r:"));
			});
		}
	}

	private void topo(Ficha f) {
		float y = y0 + 8;
		d.texto(tr("nivel"), x0 + 12, y, 0.6f, CINZA);
		d.texto(String.valueOf(f.nivel), x0 + 12, y + 7, 1.8f, BRANCO);
		float bx = x0 + 52;
		String nome = client != null && client.player != null ? client.player.getName().getString() : "SwordMaster";
		d.texto(nome, bx, y, 1, BRANCO);
		d.texto(f.titulo(), bx + Desenho.largura(Text.literal(nome), 1) + 6, y + 1, 0.85f, OURO);
		boolean max = f.nivel >= Ficha.NIVEL_MAX;
		float parte = max ? 1 : (float) f.xp / Ficha.custo(f.nivel);
		if (nivelSuave < 0) nivelSuave = 0;
		nivelSuave += (parte - nivelSuave) * (1 - (float) Math.exp(-dt * 6));
		float bw = w - 76;
		d.barra(bx, y + 12, bw, 6, nivelSuave, 0xFFC98BFF, 0xFF7A22E0);
		for (int i = 1; i < 4; i++) d.linha(bx + bw * i / 4, y + 13.5f, bx + bw * i / 4, y + 16.5f, 0.5f, 0x55FFFFFF, 0x55FFFFFF);
		d.texto(max ? tr("xp_max") : tr("xp", f.xp, Ficha.custo(f.nivel)), bx, y + 21, 0.7f, CINZA);
		int p = f.pontos();
		if (f.minutosTurbo() > 0) d.centro(tr("turbo", f.minutosTurbo()), bx + bw / 2, y + 21, 0.7f, VERDE);
		d.direita(p == 0 ? tr("sem_pontos") : p == 1 ? tr("ponto") : tr("pontos", p), bx + bw, y + 20, p > 0 ? 0.85f : 0.7f, p > 0 ? OURO : APAGADO);
		boolean em = sobre(x0 + w - 18, y0 + 4, 14, 14);
		float sx = suave("fechar", em ? 1 : 0, 14), qx = x0 + w - 11, qy = y0 + 11;
		if (sx > 0.02f) d.luz(qx, qy, 13, Desenho.alfa(0xFFFF4D5E, 0.5f * sx));
		d.caixa(x0 + w - 18, y0 + 4, 14, 14, 4, Desenho.mistura(0xFF2A2533, 0xFFE23A4C, sx), Desenho.mistura(0xFF17141D, 0xFF9C1F30, sx));
		d.contorno(x0 + w - 18, y0 + 4, 14, 14, 4, 0.7f, Desenho.mistura(0xFFFF7A86, 0xFFFFFFFF, sx));
		d.linha(qx - 3, qy - 3, qx + 3, qy + 3, 1.6f, BRANCO, BRANCO);
		d.linha(qx + 3, qy - 3, qx - 3, qy + 3, 1.6f, BRANCO, BRANCO);
		zona(x0 + w - 20, y0 + 2, 18, 18, () -> {
			clique();
			close();
		});
		d.linha(x0 + 34, y0 + 37, x0 + w - 8, y0 + 37, 0.6f, Desenho.alfa(OURO, 0.6f), Desenho.alfa(OURO, 0.05f));
	}

	// ---------- Status ----------
	private static final Hab[][] EIXOS = {{Hab.FORCA, Hab.EXECUCAO}, {Hab.CRITICO, Hab.ROUBO}, {Hab.AGIL, Hab.CACADOR}, {Hab.VIDA, Hab.DEFESA}, {Hab.ECONOMIA, Hab.RECARGA}, {Hab.MANA, Hab.REGEN}};
	private static final String[] NOMES = {"ataque", "precisao", "agilidade", "corpo", "foco", "magia"};

	private void status(Ficha f, float entra) {
		boolean modelo = cw >= 330 && client != null && client.player != null;
		float mw = modelo ? 84 : 0;
		if (modelo) {
			cartao(cx, cy, mw - 6, ch, 0, OURO);
			d.luz(cx + mw / 2 - 3, cy + ch - 24, 34, Desenho.alfa(ROXO, 0.35f));
			var p = client.player;
			InventoryScreen.drawEntity(c(), (int) cx + 3, (int) cy + 6, (int) (cx + mw) - 9, (int) (cy + ch) - 12, (int) Math.min(52, ch * 0.33f), 0.0625f, (float) mx, (float) my, p);
			c().draw();
		}
		float rw = (cw - mw) * 0.5f, rx = cx + mw + rw / 2, ry = cy + ch / 2, r = Math.min(rw * 0.30f, ch * 0.33f);
		for (int k = 1; k <= 4; k++) d.tracado(hexagono(rx, ry, r * k / 4), true, k == 4 ? 0.8f : 0.4f, k == 4 ? 0xAAC9C4DA : 0x55C9C4DA);
		float[] forma = new float[12];
		for (int i = 0; i < 6; i++) {
			double a = Math.toRadians(i * 60 - 90);
			d.linha(rx, ry, rx + (float) Math.cos(a) * r, ry + (float) Math.sin(a) * r, 0.4f, 0x33FFFFFF, 0x77FFFFFF);
			int soma = f.hab(EIXOS[i][0]) + f.hab(EIXOS[i][1]);
			float v = cresce("r:" + i, 0.06f + 0.94f * soma / 20f) * r;
			forma[i * 2] = rx + (float) Math.cos(a) * v;
			forma[i * 2 + 1] = ry + (float) Math.sin(a) * v;
			float lx = rx + (float) Math.cos(a) * (r + 23), ly = ry + (float) Math.sin(a) * (r + 13);
			d.centro(tr("raio." + NOMES[i]), lx, ly - 7, 0.65f, CINZA);
			d.centro(Text.literal(soma + "/20"), lx, ly, 0.85f, soma > 0 ? VERDE : APAGADO);
		}
		d.luz(rx, ry, r * 1.1f, Desenho.alfa(ROXO, 0.18f + 0.05f * (float) Math.sin(tempo() * 2)));
		estrela(forma, rx, ry);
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
				{"st.dano", "+" + Math.round(6 * f.hab(Hab.FORCA) + f.bonus("dano")) + "%"}, {"st.critico", Math.round(4 * f.hab(Hab.CRITICO) + f.bonus("critico")) + "%"},
				{"st.execucao", "+" + 10 * f.hab(Hab.EXECUCAO) + "%"}, {"st.roubo", decimal(0.4 * f.hab(Hab.ROUBO) + f.bonus("roubo"))},
				{"st.regen", decimal(f.manaPorSegundo())}, {"st.custo", "-" + Math.round(100 * (1 - f.fatorCusto())) + "%"},
				{"st.recarga", "-" + Math.round(100 * (1 - f.fatorRecarga())) + "%"}, {"st.defesa", "-" + Math.round(100 * (1 - (1 - 0.04 * f.hab(Hab.DEFESA)) * (1 - f.bonus("defesa") / 100))) + "%"},
				{"st.desvio", Math.round(2 * Math.max(0, f.hab(Hab.AGIL) - 5) + f.bonus("desvio")) + "%"}, {"st.xp", "+" + Math.round(10 * f.hab(Hab.CACADOR) + f.bonus("xp")) + "%"},
				{"st.frutos", f.frutoVida + "/" + Ficha.MAX_FRUTO}, {"st.cristais", f.frutoMana + "/" + Ficha.MAX_FRUTO}};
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
			d.texto(tr("st.dano").append(" " + (1 + Math.round(arma.getMaterial().getAttackDamage()))), sx + 32, ay + 22, 0.7f, OURO);
		}
	}

	private static String decimal(double v) {
		return String.format(Locale.ROOT, "%.1f", v);
	}

	private static float[] hexagono(float x, float y, float r) {
		float[] p = new float[12];
		for (int i = 0; i < 6; i++) {
			double a = Math.toRadians(i * 60 - 90);
			p[i * 2] = x + (float) Math.cos(a) * r;
			p[i * 2 + 1] = y + (float) Math.sin(a) * r;
		}
		return p;
	}

	/** Forma do radar, que pode ser côncava: um triângulo por eixo. */
	private void estrela(float[] p, float x, float y) {
		for (int i = 0; i < 6; i++) {
			int j = (i + 1) % 6;
			float[] t = {x, y, p[i * 2], p[i * 2 + 1], p[j * 2], p[j * 2 + 1]};
			d.triangulo(t, Desenho.alfa(ROXO, 0.35f), Desenho.alfa(ROXO, 0.6f));
		}
		d.tracado(p, true, 1.2f, 0xFFC88BFF);
		for (int i = 0; i < 6; i++) d.circulo(p[i * 2], p[i * 2 + 1], 1.8f, 0xFFFFFFFF, 0xFFD9B3FF);
	}

	// ---------- Habilidades ----------
	private static final float[][] LUGAR = {{62, 0}, {112, -24}, {112, 24}, {164, 0}};
	private static final int[][] FIOS = {{-1, 0}, {0, 1}, {0, 2}, {1, 3}, {2, 3}};

	private static float[] lugar(Hab h) {
		double giro = Math.toRadians(new int[]{-150, -30, 90}[h.arvore.ordinal()]);
		float[] q = LUGAR[h.ordinal() % 4];
		double a = giro + Math.toRadians(q[1]);
		return new float[]{(float) Math.cos(a) * q[0], (float) Math.sin(a) * q[0] * 0.86f};
	}

	private float larguraArvore() {
		return cw - 128;
	}

	private void habilidades(Ficha f) {
		float aw = larguraArvore();
		zoom += (zoomAlvo - zoom) * (1 - (float) Math.exp(-dt * 12));
		float base = Math.min(aw / 330, ch / 330) * zoom;
		d.caixa(cx, cy, aw, ch, 6, 0xD00D0C14, 0xD0100D1A);
		c().enableScissor((int) cx + 1, (int) cy + 1, (int) (cx + aw) - 1, (int) (cy + ch) - 1);
		float ox = cx + aw / 2 + panX, oy = cy + ch * 0.44f + panY;
		// malha de fundo, mais lenta que os nós
		float g = 22 * (0.6f + 0.4f * zoom);
		for (float x = (ox * 0.6f) % g; x < cx + aw; x += g) if (x > cx) d.linha(x, cy, x, cy + ch, 0.4f, 0x18A64DFF, 0x30A64DFF);
		for (float y = (oy * 0.6f) % g; y < cy + ch; y += g) if (y > cy) d.linha(cx, y, cx + aw, y, 0.4f, 0x18A64DFF, 0x18A64DFF);
		for (Hab.Arvore a : Hab.Arvore.values()) {
			int gasto = 0;
			for (Hab h : Hab.values()) if (h.arvore == a) gasto += f.hab(h);
			Hab primeira = Hab.values()[a.ordinal() * 4];
			float[] fim = lugar(Hab.values()[a.ordinal() * 4 + 3]);
			d.luz(ox + fim[0] * 0.6f * base, oy + fim[1] * 0.6f * base, 95 * base, Desenho.alfa(a.cor, 0.05f + 0.12f * gasto / 40f));
			for (int[] fio : FIOS) {
				float[] q = lugar(Hab.values()[primeira.ordinal() + fio[1]]), o = fio[0] < 0 ? new float[]{0, 0} : lugar(Hab.values()[primeira.ordinal() + fio[0]]);
				float n = suave("f" + a + fio[0] + fio[1], f.hab(Hab.values()[primeira.ordinal() + fio[1]]) > 0 ? 1 : 0, 6);
				float ax = ox + o[0] * base, ay = oy + o[1] * base, bx = ox + q[0] * base, by = oy + q[1] * base;
				if (n > 0.02f) d.linha(ax, ay, bx, by, 4 * base, Desenho.alfa(a.cor, 0.22f * n), Desenho.alfa(a.cor, 0.22f * n));
				d.linha(ax, ay, bx, by, 1.2f, Desenho.mistura(0xFF3A3748, a.cor, n), Desenho.mistura(0xFF3A3748, a.cor, n));
				if (n > 0.5f) {
					float t = (tempo() * 0.5f + fio[1] * 0.27f) % 1;
					d.luz(ax + (bx - ax) * t, ay + (by - ay) * t, 5, Desenho.alfa(0xFFFFFFFF, 0.8f * (float) Math.sin(t * Math.PI)));
				}
			}
		}
		// centro
		float cr = 21 * base;
		d.luz(ox, oy, cr * 2, Desenho.alfa(OURO, 0.25f + 0.06f * (float) Math.sin(tempo() * 2)));
		d.poligono(hexagono(ox, oy, cr), 0xFF2B2438, 0xFF15121D);
		d.tracado(hexagono(ox, oy, cr), true, 1.2f, OURO);
		d.centro(Text.literal(String.valueOf(f.nivel)), ox, oy - 5.5f * base * 1.4f, 1.5f * base * 1.3f, BRANCO);
		for (Hab h : Hab.values()) no(f, h, ox, oy, base, aw);
		c().disableScissor();
		d.contorno(cx, cy, aw, ch, 6, 0.6f, 0x40FFFFFF);
		d.direita(tr("arraste"), cx + aw - 6, cy + 9, Math.min(0.6f, (aw - 82) / Desenho.largura(tr("arraste"), 1)), APAGADO);
		for (Hab.Arvore a : Hab.Arvore.values()) {
			int gasto = 0;
			for (Hab h : Hab.values()) if (h.arvore == a) gasto += f.hab(h);
			float ly = cy + ch - 34 + a.ordinal() * 10;
			d.circulo(cx + 9, ly + 3, 2, a.cor, a.cor);
			d.texto(a.nome(), cx + 14, ly, 0.75f, a.cor);
			d.direita(Text.literal(gasto + "/40"), cx + 74, ly, 0.75f, gasto > 0 ? BRANCO : APAGADO);
		}
		boolean pode = f.gastos() > 0;
		botao("redis", cx + 5, cy + 5, 62, 13, tr("redistribuir"), CINZA, pode, () -> perguntar(tr("redistribuir"), tr("redistribuir.diz"), () -> SwordMastersCliente.pedir("redistribuir", 0, 0)));
		ficha(f, cx + aw + 5, cy, 123, ch);
	}

	private void no(Ficha f, Hab h, float ox, float oy, float base, float aw) {
		float[] q = lugar(h);
		float x = ox + q[0] * base, y = oy + q[1] * base, r = 15 * base;
		boolean dentro = mx > cx && mx < cx + aw && my > cy + 20 && my < cy + ch;
		boolean em = pergunta == null && dentro && Math.hypot(mx - x, my - y) < r + 3;
		float s = suave("n" + h, em || escolhida == h ? 1 : 0, 14);
		r *= 1 + 0.12f * s;
		int n = f.hab(h), cor = h.arvore.cor;
		float cheio = suave("q" + h, n, 8);
		if (n > 0 || s > 0.02f) d.luz(x, y, r * 2.1f, Desenho.alfa(cor, 0.12f + 0.2f * n / 10f + 0.25f * s));
		d.circulo(x, y, r, Desenho.mistura(0xFF221F2E, cor, n > 0 ? 0.28f : 0), 0xFF100E17);
		for (int i = 0; i < Hab.MAX; i++) {
			float de = i * 36 + 4;
			d.arco(x, y, r, de, de + 28, 1.8f * base + 0.5f, 0xFF3A3748);
			float parte = Math.max(0, Math.min(1, cheio - i));
			if (parte > 0) d.arco(x, y, r, de, de + 28 * parte, 1.8f * base + 0.7f, n >= Hab.MAX ? OURO : cor);
		}
		float t = r * 1.05f;
		d.item(item(h.icone), x - t / 2, y - t / 2, t);
		c().draw();
		float e = Math.max(0.5f, 0.72f * base);
		d.centro(h.nome(), x, y + r + 3, e, s > 0.5f ? BRANCO : 0xFFCFCBDC);
		d.centro(Text.literal(n + "/10"), x, y + r + 3 + 9 * e, e, n >= Hab.MAX ? OURO : n > 0 ? cor : APAGADO);
		if (dentro) zona(x - r, y - r, r * 2, r * 2, () -> {
			if (escolhida != h) clique();
			escolhida = h;
		});
	}

	private void ficha(Ficha f, float x, float y, float w, float h) {
		Hab e = escolhida;
		cartao(x, y, w, h, 0, OURO);
		if (e == null) {
			d.item(item("cristal_mana"), x + w / 2 - 14, y + h / 2 - 32, 28);
			d.centro(tr("escolha"), x + w / 2, y + h / 2 + 4, Math.min(0.8f, (w - 10) / Desenho.largura(tr("escolha"), 1)), CINZA);
			return;
		}
		int n = f.hab(e), cor = e.arvore.cor, tem = f.pontos();
		d.luz(x + w / 2, y + 22, 34, Desenho.alfa(cor, 0.3f));
		d.item(item(e.icone), x + w / 2 - 13, y + 9, 26);
		c().draw();
		d.centro(e.nome(), x + w / 2, y + 39, Math.min(1, (w - 10) / Desenho.largura(e.nome(), 1)), BRANCO);
		d.centro(e.arvore.nome(), x + w / 2, y + 50, 0.7f, cor);
		d.barra(x + 10, y + 59, w - 20, 5, suave("fb", n / 10f, 10), Desenho.mistura(cor, 0xFFFFFFFF, 0.35f), cor);
		d.centro(Text.literal(n + "/" + Hab.MAX), x + w / 2, y + 66, 0.75f, CINZA);
		float ty = y + 77;
		d.texto(tr("agora"), x + 8, ty, 0.7f, CINZA);
		ty += 8 + d.paragrafo(n > 0 ? e.diz(n) : tr("nada"), x + 8, ty + 8, w - 16, 0.75f, n > 0 ? BRANCO : APAGADO) + 4;
		if (n < Hab.MAX) {
			d.texto(tr("proximo"), x + 8, ty, 0.7f, CINZA);
			d.paragrafo(e.diz(n + 1), x + 8, ty + 8, w - 16, 0.75f, VERDE);
		} else d.texto(tr("maximo"), x + 8, ty, 0.8f, OURO);
		float by = y + h - 20, bw = (w - 24) / 3;
		int cabe = Math.min(Hab.MAX - n, tem);
		int[] quanto = {1, 5, cabe};
		for (int i = 0; i < 3; i++) {
			int k = quanto[i];
			botao("m" + i, x + 8 + i * (bw + 4), by, bw, 14, i < 2 ? Text.literal("+" + k) : tr("max"), i == 2 ? OURO : cor, k > 0 && k <= cabe, () -> SwordMastersCliente.pedir("melhorar", e.ordinal(), k));
		}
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
			d.caixa(bx, cy, 2, ch, 1, 0x22FFFFFF);
			d.caixa(bx, cy + (ch - bh) * rolagem / max, 2, bh, 1, OURO, ROXO);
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
		return 0xFF000000 | Classes.cor(g).cor;
	}

	private void classe(Ficha f) {
		if (!vendo.isEmpty()) detalhe(f, vendo, quem == 1);
		else if (f.classe.isEmpty() || trocando) {
			if (f.classe.isEmpty()) quem = 0;
			grade(f, quem == 1);
		} else if (quem == 1 && f.segunda.isEmpty() && Classes.provou(f)) grade(f, true);
		else minha(f);
	}

	private void grade(Ficha f, boolean segunda) {
		lista(() -> {
			float y = cy - rolagem;
			d.centro(tr(segunda ? "cl.escolher2" : "cl.escolher"), cx + cw / 2, y + 2, 1.1f, OURO);
			if (f.monarca.isEmpty()) d.centro(tr("cl.sorte"), cx + cw / 2, y + 14, 0.7f, CINZA);
			if (!f.classe.isEmpty()) botao("volta2", cx, y, 40, 14, tr("cl.voltar"), CINZA, true, () -> {
				trocando = false;
				if (f.segunda.isEmpty()) quem = 0;
			});
			y += 25;
			float bw = (cw - 12) / 3, bh = Math.max(64, (ch - 33) / 2);
			for (int i = 0; i < 6; i++) {
				String g = Classes.LISTA.get(i);
				float x = cx + i % 3 * (bw + 4), by = y + i / 3 * (bh + 4);
				boolean pode = !g.equals(f.classe);
				float a = suave("cl" + g, pode && sobre(x, by, bw, bh) ? 1 : 0, 14), t = 30 * (1 + 0.1f * a);
				cartao(x, by, bw, bh, 0.25f + 0.75f * a, corDe(g));
				d.luz(x + bw / 2, by + bh / 2 - 12, 30, Desenho.alfa(corDe(g), 0.25f + 0.25f * a));
				icone(g, x + bw / 2 - t / 2, by + bh / 2 - 12 - t / 2, t);
				d.centro(Classes.nome(g), x + bw / 2, by + bh - 24, 1, pode ? BRANCO : APAGADO);
				Text r = pode ? tr("classe." + g + ".resumo") : tr("cl.principal");
				d.centro(r, x + bw / 2, by + bh - 12, Math.min(0.75f, (bw - 8) / Desenho.largura(r, 1)), pode ? corDe(g) : APAGADO);
				if (pode) zona(x, by, bw, bh, () -> ver(g));
			}
			alturaLista = y + bh * 2 + 4 + rolagem - cy;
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
			botao("ser", cx + cw - 94, y, 90, 16, tr("cl.usar"), OURO, pode, () -> perguntar(tr("cl.confirma", Classes.nome(g)), tr("cl.confirma.diz"), () -> {
				SwordMastersCliente.pedir("classe", Classes.LISTA.indexOf(g), segunda ? 1 : 0);
				vendo = "";
				trocando = false;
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
		for (int i = 0; i < 3; i++) {
			int min = m ? Classes.PASSIVA_M[i] : Classes.PASSIVA[i];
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
		if (Classes.graal(f) && f.classe.equals(g)) {
			d.texto(tr("cl.graal").append(": +50%"), cx + 8, ey + 2, 0.75f, OURO);
			ey += 12;
		}
		for (int i = 0; i < (suprema ? 4 : 3); i++) {
			Classes.Ativa a = new Classes.Ativa(g, i, m ? Classes.ATIVA_M[i] : i == 3 ? Classes.GRAAL : Classes.ATIVA[i]);
			int k = base + i;
			boolean abre = base >= 0 && f.nivel >= a.nivel() && (!m || Classes.venceu(f)), usa = base >= 0 && a.equals(Classes.escolhida(f));
			Text z = a.diz();
			float bh = Math.max(34, 26 + Desenho.altura(z, rw - 42, 0.7f));
			boolean em = abre && !usa && sobre(rx, Math.max(dy, cy), rw, bh) && my < cy + ch;
			cartao(rx, dy, rw, bh, suave("ha" + g + i, usa ? 1 : em ? 0.7f : 0, 12), i == 3 ? OURO : cor);
			Text n = i == 3 ? a.nome().copy().append(" (").append(tr("cl.suprema")).append(")") : a.nome();
			d.simbolo("hc_" + g + "_" + i, rx + 5, dy + bh / 2 - 12, 24, base < 0 || abre ? 1 : 0.4f);
			d.texto(n, rx + 34, dy + 5, Math.min(0.9f, (rw - 76) / Desenho.largura(n, 1)), base >= 0 && !abre ? APAGADO : i == 3 ? OURO : BRANCO);
			d.direita(usa ? tr("cl.escolhida") : tr("cl.nivel", a.nivel()), rx + rw - 7, dy + 5, 0.65f, usa ? OURO : abre ? VERDE : CINZA);
			d.paragrafo(z, rx + 34, dy + 14, rw - 42, 0.7f, CINZA);
			float seg = base >= 0 ? com.swordmasters.classe.Habilidades.espera(f, a) / 20f : a.gasto().seg();
			d.texto(tr("cl.custo", base >= 0 ? (int) Math.ceil(a.gasto().mana() * f.fatorCusto()) : a.gasto().mana(), decimal(seg).replace(".0", "")), rx + 34, dy + bh - 9, 0.65f, 0xFF8CC2FF);
			if (abre && !usa) zona(rx, dy, rw, bh, () -> {
				clique();
				SwordMastersCliente.pedir("escolher", k, 0);
			});
			dy += bh + 4;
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
				else d.item(item(i == 1 ? "calice_graal" : "chave_monarca"), x + 7, y + 8, 18);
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
			Text dica = tr("cl.dica", SwordMastersCliente.HABILIDADE.getBoundKeyLocalizedText(), SwordMastersCliente.TROCAR.getBoundKeyLocalizedText());
			if (quem < 2) {
				d.direita(dica, cx + cw - 90, y + 3, 0.7f, OURO);
				boolean pode = quem == 0 || Classes.provou(f);
				if (quem == 0 || !f.segunda.isEmpty()) botao("troca", cx + cw - 84, y - 1, 80, 13, tr("cl.trocar"), ROXO, pode, () -> trocando = true);
			} else d.direita(dica, cx + cw - 6, y + 3, 0.7f, OURO);
			y += 17;
			int primeira = quem == 0 ? 0 : quem == 1 ? 4 : f.segunda.isEmpty() ? 4 : 7;
			if (quem == 1 && f.segunda.isEmpty()) {
				y = recado(tr("cl.prova"), y);
				if (f.nivel >= Classes.PROVA) botao("calice", cx, y, 130, 16, tr("cl.pedir_calice"), OURO, true, () -> SwordMastersCliente.pedir("item", 0, 0));
				y += 20;
			} else if (quem == 2 && f.monarca.isEmpty()) y = recado(tr("cl.sem_monarca"), y);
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
				y = habilidadesDe(f, g[quem], y, quem != 1, primeira);
			}
			alturaLista = y + rolagem - cy;
		});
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
				d.luz(px + bw / 2, y + 26, 26, Desenho.alfa(cor, a == null ? 0.08f : 0.2f + 0.2f * s));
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
	private static final String[][] BONUS = {{"dano", "%"}, {"critico", "%"}, {"danoNoite", "%"}, {"danoMorto", "%"}, {"danoChefe", "%"}, {"defesa", "%"}, {"desvio", "%"}, {"projetil", "%"}, {"explosao", "%"}, {"queda", "%"},
			{"espinhos", "%"}, {"vida", ""}, {"regen", "/s"}, {"roubo", ""}, {"mana", ""}, {"regenMana", "/s"}, {"recarga", "%"}, {"custo", "%"}, {"xp", "%"}, {"magia", "%"}, {"veloz", ""}, {"semfogo", ""}};

	private void artefatos(Ficha f) {
		lista(() -> {
			float y = cy - rolagem;
			List<String> l = new ArrayList<>();
			for (String[] b : BONUS) if (f.bonus(b[0]) != 0) l.add(tr("bn." + b[0]).getString() + (b[0].equals("veloz") || b[0].equals("semfogo") ? "" : " +" + decimal(f.bonus(b[0])).replace(".0", "") + b[1]));
			Text soma = l.isEmpty() ? tr("arte.nada") : Text.literal(String.join("   ", l));
			float ah = 21 + Desenho.altura(soma, cw - 24, 0.8f);
			cartao(cx, y, cw - 4, ah, l.isEmpty() ? 0 : 0.6f, OURO);
			d.texto(tr("arte.soma"), cx + 10, y + 6, 0.65f, OURO);
			d.direita(tr("mis.feitas", f.artefatos.size(), Bonus.ARTEFATOS.size()), cx + cw - 14, y + 6, 0.75f, CINZA);
			d.paragrafo(soma, cx + 10, y + 15, cw - 24, 0.8f, l.isEmpty() ? CINZA : BRANCO);
			y += ah + 6;
			int col = cw >= 330 ? 2 : 1;
			float bw = (cw - 4 - (col - 1) * 4) / col;
			List<String> ordem = new ArrayList<>(Bonus.ARTEFATOS.keySet());
			ordem.sort((a, b) -> Boolean.compare(f.artefatos.contains(b), f.artefatos.contains(a)));
			for (int i = 0; i < ordem.size(); i++) {
				String k = ordem.get(i);
				boolean tem = f.artefatos.contains(k);
				float x = cx + i % col * (bw + 4), bh = 38;
				if (y + bh > cy && y < cy + ch) {
					float a = suave("ar" + k, sobre(x, y, bw, bh) ? 1 : tem ? 0.5f : 0, 12);
					cartao(x, y, bw, bh, a, tem ? VERDE : ROXO);
					d.item(item("art_" + k), x + 5, y + 8, 22);
					c().draw();
					Text n = item("art_" + k).getName();
					d.texto(n, x + 32, y + 5, Math.min(0.85f, (bw - 38) / Desenho.largura(n, 1)), tem ? VERDE : BRANCO);
					Text z = tr("art." + k);
					d.paragrafo(z, x + 32, y + 14, bw - 38, Desenho.altura(z, bw - 38, 0.68f) > 15 ? 0.56f : 0.68f, CINZA);
					Text o = tr("arte.cai", tr("art." + k + ".onde"));
					d.texto(o, x + 32, y + bh - 8, Math.min(0.6f, (bw - 38) / Desenho.largura(o, 1)), APAGADO);
				}
				if (i % col == col - 1 || i == ordem.size() - 1) y += bh + 4;
			}
			alturaLista = y + rolagem - cy;
		});
	}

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
						d.circulo(cx + 11, y + mh / 2, 4.5f, feita ? VERDE : 0xFF2C2938, feita ? 0xFF2E9E4B : 0xFF1B1923);
						if (feita) d.tracado(new float[]{cx + 8.8f, y + mh / 2, cx + 10.5f, y + mh / 2 + 1.8f, cx + 13.4f, y + mh / 2 - 2}, false, 1, 0xFFFFFFFF);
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
	private static final String[][] TEMAS = {{"armas", "espada_fogo"}, {"bancada", "bancada_fusao"}, {"nivel", "coracao_vida"}, {"classes", "calice_graal"}, {"aliados", "arco_fogo"}, {"mundo", "pedestal_soberano"}};
	private static final String[] ORDEM = {"terra", "vento", "agua", "veneno", "gelo", "fogo", "raio", "sangue", "luz", "sombra", "astral", "vazio", "caos", "wither", "dragao", "supremo"};

	private void guia() {
		lista(() -> {
			float y = cy - rolagem;
			int temas = TEMAS.length;
			if (guia >= 0) {
				botao("volta", cx, y, 20, 14, Text.literal("<"), OURO, true, () -> abrirGuia(-1));
				boolean tema = guia < temas;
				Elemento el = tema ? null : Elemento.de(ORDEM[guia - temas]);
				String icone = tema ? TEMAS[guia][1] : "espada_" + ORDEM[guia - temas];
				int cor = tema ? OURO : 0xFF000000 | el.cor;
				d.luz(cx + 40, y + 12, 26, Desenho.alfa(cor, 0.4f));
				d.item(item(icone), cx + 28, y, 24);
				c().draw();
				if (!tema) d.simbolo("el_" + ORDEM[guia - temas], cx + cw - 34, y, 24, 1);
				d.texto(tema ? tr("guia." + TEMAS[guia][0]) : item(icone).getName(), cx + 60, y + 8, 1.15f, BRANCO);
				y += 32;
				if (tema) for (String l : tr("guia." + TEMAS[guia][0] + ".texto").getString().split("\n")) {
					Text t = Text.literal(l);
					float ph = Desenho.altura(t, cw - 26, 0.85f) + 9;
					cartao(cx, y, cw - 4, ph, 0, OURO);
					d.caixa(cx + 5, y + 5, 1.6f, ph - 10, 0.8f, OURO, ROXO);
					d.paragrafo(t, cx + 12, y + 5, cw - 26, 0.85f, 0xFFDAD6E6);
					y += ph + 4;
				}
				else {
					String k = "espada.swordmasters." + el.id() + ".";
					for (String p : new String[]{"golpe", "poder", "super", "passiva"}) {
						Text t = Text.translatable(k + p);
						float ph = Desenho.altura(t, cw - 90, 0.9f) + 11;
						cartao(cx, y, cw - 4, ph, 0, cor);
						d.texto(tr("guia." + p), cx + 9, y + 6.5f, 0.75f, cor);
						d.paragrafo(t, cx + 78, y + 6, cw - 90, 0.9f, BRANCO);
						y += ph + 4;
					}
					Text t = tr("guia.minerio", tr("onde." + el.id()));
					y += 3 + d.paragrafo(t, cx + 4, y + 3, cw - 12, 0.8f, CINZA) + 6;
					for (int n = 0; n < 5; n++) {
						float bx = cx + n * (cw - 4) / 5, bw = (cw - 4) / 5 - 4;
						cartao(bx, y, bw, 40, 0, cor);
						d.item(item("espada_" + el.id() + (n == 0 ? "" : "_" + (n + 1))), bx + bw / 2 - 12, y + 4, 24);
						c().draw();
						d.centro(Text.literal(new String[]{"I", "II", "III", "IV", "V"}[n]), bx + bw / 2, y + 30, 0.75f, OURO);
					}
					y += 44;
				}
				alturaLista = y + rolagem - cy;
				return;
			}
			for (int i = 0; i < temas; i++) {
				int k = i;
				float bw = (cw - 12) / 3, bx = cx + i % 3 * (bw + 4);
				bloco("t" + i, bx, y + i / 3 * 42, bw, 38, item(TEMAS[i][1]), 20, tr("guia." + TEMAS[i][0]), OURO, () -> abrirGuia(k));
			}
			y += (temas + 2) / 3 * 42 + 6;
			d.texto(tr("guia.elementos"), cx + 2, y, 1, OURO);
			y += 13;
			int col = cw >= 330 ? 8 : 5;
			float bw = (cw - 4 - (col - 1) * 4) / col;
			for (int i = 0; i < ORDEM.length; i++) {
				int k = temas + i;
				Elemento el = Elemento.de(ORDEM[i]);
				Text n = tr("elemento." + ORDEM[i]);
				bloco("e" + i, cx + i % col * (bw + 4), y + i / col * 46, bw, 42, item("espada_" + ORDEM[i]), 22, n, 0xFF000000 | el.cor, () -> abrirGuia(k));
			}
			y += (ORDEM.length + col - 1) / col * 46;
			alturaLista = y + rolagem - cy;
		});
	}

	private void abrirGuia(int k) {
		guia = k;
		rolagem = rolagemAlvo = 0;
		trocouAba = Estado.agora();
	}

	private void bloco(String id, float x, float y, float w, float h, ItemStack s, float t, Text nome, int cor, Runnable r) {
		boolean em = sobre(x, y, w, h) && my > cy && my < cy + ch;
		float a = suave("bl" + id, em ? 1 : 0, 14);
		cartao(x, y, w, h, a, cor);
		float tt = t * (1 + 0.12f * a);
		d.item(s, x + w / 2 - tt / 2, y + (h - 12) / 2 - tt / 2 + 1, tt);
		c().draw();
		d.centro(nome, x + w / 2, y + h - 10, Math.min(0.75f, (w - 6) / Math.max(1, Desenho.largura(nome, 1))), Desenho.mistura(0xFFCFCBDC, 0xFFFFFFFF, a));
		zona(x, y, w, h, () -> {
			clique();
			r.run();
		});
	}

	// ---------- Opções ----------
	private void opcoes(Ficha f) {
		lista(() -> {
			float y = cy - rolagem;
			y = tecla(y, "tecla", SwordMastersCliente.PAINEL);
			y = tecla(y, "tecla_hab", SwordMastersCliente.HABILIDADE);
			y = tecla(y, "tecla_troca", SwordMastersCliente.TROCAR);
			y = opcao(y, "barra", tr(f.barra ? "ligada" : "desligada"), f.barra ? VERDE : CINZA, () -> SwordMastersCliente.pedir("barra", 0, 0));
			y = opcao(y, "efeitos", tr("op.efeitos." + f.efeitos), ROXO, () -> SwordMastersCliente.pedir("efeitos", 0, 0));
			botao("recomeca", cx, y + 2, 130, 16, tr("recomecar"), 0xFFFF4D5E, f.nivel > 1 || f.xp > 0, () -> perguntar(tr("recomecar"), tr("recomecar.diz"), () -> SwordMastersCliente.pedir("recomecar", 0, 0)));
			d.texto(tr("op.idioma"), cx + 138, y + 7, 0.7f, APAGADO);
			alturaLista = y + 22 + rolagem - cy;
		});
	}

	private float tecla(float y, String k, KeyBinding t) {
		boolean e = esperaTecla && mudando == t;
		return opcao(y, k, e ? tr("op.aperte") : t.getBoundKeyLocalizedText(), e ? OURO : ROXO, () -> {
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
	private void masmorra(Ficha f) {
		lista(() -> {
			float y = cy - rolagem;
			d.luz(cx + 18, y + 14, 26, Desenho.alfa(ROXO, 0.4f));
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
				Text t = fim ? tr("ms.volta", s[4]) : s[1] == Masmorra.CHEFE ? Text.translatable("entity.swordmasters.carcereiro") : tr("ms.onda", Math.max(1, s[2]), Masmorra.ondas(s[0]));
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
				d.circulo(x + 18, by + 18, 12, Desenho.mistura(cor, 0xFF000000, 0.45f), Desenho.mistura(cor, 0xFF000000, 0.75f));
				d.arco(x + 18, by + 18, 12, 0, 360, 1.2f, cor);
				d.centro(Text.literal(String.valueOf(n)), x + 18.5f, by + 13.5f, n > 99 ? 0.9f : 1.2f, BRANCO);
				d.texto(tr("masmorra." + tema), x + 36, by + 7, 0.9f, BRANCO);
				MutableText t = tr("ms.ondas", Masmorra.ondas(n));
				if (n == max) t.append(", ").append(tr("ms.novo"));
				d.texto(t, x + 36, by + 19, 0.7f, n == max ? VERDE : CINZA);
				botao("en" + n, x + bw - 50, by + 10, 44, 16, tr("ms.entrar"), cor, pode, () -> {
					SwordMastersCliente.pedir("masmorra", andar, 0);
					close();
				});
			}
			alturaLista = y + (i + col - 1) / col * 40 + rolagem - cy;
		});
	}

	// ---------- Estruturas ----------
	private static final String[] ARENAS = {"mestre", "colosso", "soberano"};
	private static final Map<String, String> IMAGEM = Map.ofEntries(Map.entry("circulo", "gema_terra"), Map.entry("torre_mago", "livro_magia_3"), Map.entry("acampamento", "minecraft:campfire"), Map.entry("poco", "minecraft:water_bucket"),
			Map.entry("casa", "minecraft:oak_door"), Map.entry("moinho", "minecraft:wheat"), Map.entry("navio", "minecraft:oak_boat"), Map.entry("altar", "essencia"), Map.entry("ruina", "minecraft:mossy_stone_bricks"), Map.entry("horta", "minecraft:carved_pumpkin"),
			Map.entry("cripta", "minecraft:skeleton_skull"), Map.entry("mina", "minecraft:iron_pickaxe"), Map.entry("forte", "minecraft:wither_skeleton_skull"), Map.entry("arco", "gema_astral"));

	private static ItemStack imagemDe(String k) {
		String i = IMAGEM.getOrDefault(k, "ovo_" + k);
		return i.contains(":") ? new ItemStack(Registries.ITEM.get(net.minecraft.util.Identifier.of(i))) : item(i);
	}

	private void mundo(Ficha f) {
		lista(() -> {
			float y = cy - rolagem;
			var todas = com.swordmasters.mundo.Planta.todas().values().stream().filter(p -> !p.tipo.equals("masmorra") && p.ped == null).toList();
			long achou = todas.stream().filter(p -> f.fez.contains("lugar_" + p.nome)).count();
			d.texto(tr("lu.descobertas"), cx + 2, y + 1, 1, OURO);
			d.direita(tr("mis.feitas", achou, todas.size()), cx + cw - 6, y + 2, 0.8f, CINZA);
			d.barra(cx + 2, y + 13, cw - 8, 4, cresce("r:lu", (float) achou / todas.size()), 0xFFFFE08A, 0xFFD98E1B);
			y += 21;
			y = recado(tr("lu.diz"), y);
			d.texto(tr("lu.chefes"), cx + 2, y + 2, 0.95f, OURO);
			y += 13;
			float tw = (cw - 12) / 3;
			for (int i = 0; i < 3; i++) {
				float x = cx + i * (tw + 4);
				boolean foi = f.fez.contains("lugar_" + ARENAS[i]);
				cartao(x, y, tw, 62, foi ? 0.7f : 0.2f, OURO);
				d.item(item("pedestal_" + ARENAS[i]), x + tw / 2 - 11, y + 3, 22);
				c().draw();
				Text n = com.swordmasters.mundo.Lugares.nome(ARENAS[i]);
				d.centro(n, x + tw / 2, y + 28, Math.min(0.8f, (tw - 8) / Desenho.largura(n, 1)), foi ? VERDE : BRANCO);
				d.paragrafo(tr("lu." + ARENAS[i]), x + 6, y + 39, tw - 12, 0.6f, CINZA);
			}
			y += 68;
			for (boolean livre : new boolean[]{false, true}) {
				d.texto(tr(livre ? "lu.exploracao" : "lu.habitats"), cx + 2, y + 2, 0.95f, OURO);
				y += 13;
				float bw = (cw - 8) / 2;
				int i = 0;
				for (var p : todas) {
					if (p.livre != livre) continue;
					float x = cx + i % 2 * (bw + 4), by = y + i / 2 * 34;
					i++;
					if (by + 30 < cy || by > cy + ch) continue;
					boolean foi = f.fez.contains("lugar_" + p.nome);
					cartao(x, by, bw, 30, foi ? 0.45f : 0, foi ? VERDE : ROXO);
					d.item(imagemDe(p.nome), x + 6, by + 6, 18);
					c().draw();
					Text n = com.swordmasters.mundo.Lugares.nome(p.nome), m = tr("lugar." + p.nome + ".monstro"), o = tr("lugar." + p.nome + ".onde");
					d.texto(n, x + 30, by + 4, Math.min(0.85f, (bw - 36) / Desenho.largura(n, 1)), foi ? VERDE : BRANCO);
					d.texto(m, x + 30, by + 13, Math.min(0.65f, (bw - 36) / Desenho.largura(m, 1)), CINZA);
					d.texto(o, x + 30, by + 21, Math.min(0.6f, (bw - 36) / Desenho.largura(o, 1)), APAGADO);
				}
				y += (i + 1) / 2 * 34 + 4;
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
		d.caixa(x0, y0, w, h, 9, Desenho.alfa(0xFF000000, 0.65f * a));
		float dw = 220, dh = 46 + Desenho.altura(explica, dw - 24, 0.85f), x = x0 + (w - dw) / 2, y = y0 + (h - dh) / 2 + 8 * (1 - a);
		d.brilho(x, y, dw, dh, 8, 10, Desenho.alfa(OURO, 0.25f * a));
		d.caixa(x, y, dw, dh, 8, 0xFF262233, 0xFF14121B);
		d.contorno(x, y, dw, dh, 8, 0.8f, OURO);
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
