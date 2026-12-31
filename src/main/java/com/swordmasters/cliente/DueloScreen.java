package com.swordmasters.cliente;

import com.swordmasters.mundo.Duelo;
import com.swordmasters.vila.Loja;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

/** A Luva do Desafio: escolher o rival e a aposta, responder a um convite e ver o ranking. */
public class DueloScreen extends Screen {
	private record Zona(float x, float y, float w, float h, Runnable acao) {}

	private static final int BRANCO = 0xFFFFFFFF, OURO = 0xFFFFAA00, CINZA = 0xFFC6B79E, VERDE = 0xFF55FF55, VERMELHO = 0xFFFF6A5A;
	private static final int L = 330, A = 196, POR_PAGINA = 5;
	private final List<Zona> zonas = new ArrayList<>();
	private final List<String[]> gente = new ArrayList<>(), ranking = new ArrayList<>();
	private final NbtCompound dados;
	private String alvo;
	private int aposta, pagina;

	private DueloScreen(NbtCompound n) {
		super(Text.translatable("swordmasters.du.titulo"));
		dados = n;
		for (NbtElement e : n.getList("jogadores", NbtElement.STRING_TYPE)) gente.add(e.asString().split("\t"));
		for (NbtElement e : n.getList("ranking", NbtElement.STRING_TYPE)) ranking.add(e.asString().split("\t"));
		alvo = n.getString("alvo");
		for (int i = 0; i < gente.size(); i++) if (gente.get(i)[0].equals(alvo)) pagina = i / POR_PAGINA;
		if (alvo.isEmpty() && gente.size() == 1) alvo = gente.get(0)[0];
	}

	static void abrir(Duelo.Abrir d) {
		MinecraftClient.getInstance().setScreen(new DueloScreen(d.dados()));
	}

	@Override
	public boolean shouldPause() {
		return false;
	}

	private static Text tr(String k, Object... a) {
		return Text.translatable("swordmasters.du." + k, a);
	}

	private void botao(Desenho d, float x, float y, float w, Text t, int cor, boolean pode, boolean marcado, int mx, int my, Runnable r) {
		boolean em = pode && mx >= x && my >= y && mx < x + w && my < y + 16;
		d.caixa(x, y, w, 16, 1, 0xFF000000);
		d.blocos("dark_oak_planks", x + 1, y + 1, w - 2, 14, em || marcado ? 0.9f : pode ? 0.6f : 0.35f);
		d.relevo(x + 1, y + 1, w - 2, 14, marcado ? OURO : em ? cor : pode ? 0xFF7A5735 : 0xFF4A3826, 0xFF24160C);
		d.centro(t, x + w / 2, y + 4, Math.min(1, (w - 6) / Desenho.largura(t, 1)), pode ? cor : 0xFF807060);
		if (pode) zonas.add(new Zona(x, y, w, 16, r));
	}

	@Override
	public void render(DrawContext c, int mx, int my, float delta) {
		renderBackground(c, mx, my, delta);
		zonas.clear();
		Desenho d = new Desenho(c);
		int x0 = (width - L) / 2, y0 = (height - A) / 2;
		d.caixa(x0 - 1, y0 - 1, L + 2, A + 2, 1, 0xFF000000);
		d.blocos("stripped_dark_oak_log", x0, y0, L, A, 0.95f);
		d.relevo(x0, y0, L, A, 0xFF9A7146, 0xFF2A1A0E);
		d.caixa(x0 + 4, y0 + 4, L - 8, A - 8, 1, 0xFF000000);
		d.blocos("polished_blackstone_bricks", x0 + 5, y0 + 5, L - 10, A - 10, 0.55f);
		d.blocos("red_nether_bricks", x0 + 5, y0 + 5, L - 10, 20, 0.75f);
		d.texto(title, x0 + 12, y0 + 11, 1, OURO);
		botao(d, x0 + L - 132, y0 + 7, 72, Text.translatable("swordmasters.col.titulo"), OURO, true, false, mx, my, () -> SwordMastersCliente.pedir("coliseu:abrir", ""));
		ItemStack moeda = new ItemStack(Loja.item("moeda_alma"));
		int tenho = client == null || client.player == null ? 0 : client.player.getInventory().count(moeda.getItem());
		d.item(moeda, x0 + L - 26, y0 + 7, 16);
		d.direita(Text.literal(String.valueOf(tenho)), x0 + L - 30, y0 + 11, 1, BRANCO);
		// à esquerda, o desafio
		float x = x0 + 12, y = y0 + 31, w = 158;
		String de = dados.getString("de");
		if (!de.isEmpty()) {
			int n = dados.getInt("aposta");
			d.caixa(x - 3, y - 3, w + 6, 40, 1, 0xC0401810);
			d.contorno(x - 3, y - 3, w + 6, 40, OURO);
			Text t = n > 0 ? tr("chegou", de, n) : tr("chegou_livre", de);
			d.texto(t, x + 2, y + 1, Math.min(0.9f, (w - 4) / Desenho.largura(t, 1)), OURO);
			botao(d, x + 2, y + 15, 74, tr("aceitar"), VERDE, tenho >= n, false, mx, my, () -> mandar("aceitar", ""));
			botao(d, x + 82, y + 15, 74, tr("recusar"), VERMELHO, true, false, mx, my, () -> mandar("recusar", ""));
			y += 43;
		}
		d.texto(tr("rival"), x, y, 0.9f, BRANCO);
		int paginas = Math.max(1, (gente.size() + POR_PAGINA - 1) / POR_PAGINA), cabe = de.isEmpty() ? POR_PAGINA : 3;
		if (paginas > 1) {
			botao(d, x + w - 34, y - 5, 16, Text.literal("<"), BRANCO, pagina > 0, false, mx, my, () -> pagina--);
			botao(d, x + w - 16, y - 5, 16, Text.literal(">"), BRANCO, pagina < paginas - 1, false, mx, my, () -> pagina++);
		}
		y += 12;
		if (gente.isEmpty()) d.paragrafo(tr("sozinho"), x, y + 2, w, 0.85f, CINZA);
		int dele = 0;
		for (String[] g : gente) if (g[0].equals(alvo)) dele = numero(g, 1);
		for (int i = 0; i < cabe && pagina * POR_PAGINA + i < gente.size(); i++) {
			String[] g = gente.get(pagina * POR_PAGINA + i);
			boolean este = g[0].equals(alvo), em = mx >= x && my >= y && mx < x + w && my < y + 14;
			d.caixa(x, y, w, 14, 1, este ? 0xD06A3A1A : em ? 0xA0503A28 : 0x90201812);
			if (este) d.contorno(x, y, w, 14, OURO);
			d.texto(Text.literal(g[0]), x + 4, y + 3.5f, 0.9f, este ? OURO : BRANCO);
			d.direita(tr("nivel", numero(g, 2)), x + w - 4, y + 4, 0.75f, CINZA);
			zonas.add(new Zona(x, y, w, 14, () -> alvo = g[0]));
			y += 16;
		}
		y = y0 + A - 56;
		d.texto(tr("aposta"), x, y, 0.9f, BRANCO);
		y += 11;
		int max = Math.min(tenho, alvo.isEmpty() ? 0 : dele);
		if (aposta > max) aposta = 0;
		for (int i = 0; i < Duelo.APOSTAS.size(); i++) {
			int n = Duelo.APOSTAS.get(i);
			botao(d, x + i * 26.4f, y, 25, Text.literal(String.valueOf(n)), n == 0 ? BRANCO : OURO, n <= max, n == aposta, mx, my, () -> aposta = n);
		}
		y += 19;
		botao(d, x, y, w, tr("desafiar"), VERDE, !alvo.isEmpty(), false, mx, my, () -> mandar("desafiar", aposta + " " + alvo));
		// à direita, o ranking
		float rx = x0 + 182, rw = L - 194;
		d.caixa(rx - 6, y0 + 28, 1, A - 38, 0, 0x60FFFFFF);
		y = y0 + 31;
		d.texto(tr("ranking"), rx, y, 0.9f, BRANCO);
		y += 13;
		if (ranking.isEmpty()) d.paragrafo(tr("ninguem"), rx, y, rw, 0.8f, CINZA);
		for (int i = 0; i < ranking.size(); i++) {
			String[] r = ranking.get(i);
			int cor = i == 0 ? OURO : i == 1 ? 0xFFD8E0EC : i == 2 ? 0xFFD08A50 : CINZA;
			d.texto(Text.literal((i + 1) + "."), rx, y, 0.85f, cor);
			Text nome = Text.literal(r[0]);
			d.texto(nome, rx + 12, y, Math.min(0.85f, 66 / Desenho.largura(nome, 1)), cor);
			d.direita(Text.literal(r[1]), rx + rw - 32, y, 0.85f, BRANCO);
			d.direita(tr("vd", r[2], r[3]), rx + rw, y + 0.5f, 0.7f, CINZA);
			y += 13;
		}
		int[] eu = dados.getIntArray("eu");
		if (eu.length == 4) {
			d.caixa(rx, y0 + A - 32, rw, 1, 0, 0x60FFFFFF);
			d.texto(tr("voce"), rx, y0 + A - 27, 0.85f, VERDE);
			d.direita(Text.literal(String.valueOf(eu[0])), rx + rw - 32, y0 + A - 27, 0.85f, VERDE);
			d.direita(tr("vd", eu[1], eu[2]), rx + rw, y0 + A - 26.5f, 0.7f, CINZA);
		}
	}

	private static int numero(String[] g, int i) {
		return i < g.length ? Integer.parseInt(g[i]) : 0;
	}

	private void mandar(String acao, String texto) {
		SwordMastersCliente.pedir("duelo:" + acao, texto);
		close();
	}

	@Override
	public boolean mouseClicked(double x, double y, int b) {
		for (Zona z : List.copyOf(zonas)) if (x >= z.x && y >= z.y && x < z.x + z.w && y < z.y + z.h) {
			if (client != null && client.player != null) client.player.playSound(com.swordmasters.Sons.no(SoundEvents.UI_BUTTON_CLICK.value()), 0.35f, 1);
			z.acao.run();
			return true;
		}
		return super.mouseClicked(x, y, b);
	}

	@Override
	public boolean keyPressed(int t, int c, int m) {
		if (client != null && client.options.inventoryKey.matchesKey(t, c)) {
			close();
			return true;
		}
		return super.keyPressed(t, c, m);
	}
}
