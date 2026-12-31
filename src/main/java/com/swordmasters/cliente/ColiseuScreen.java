package com.swordmasters.cliente;

import com.swordmasters.SwordMasters;
import com.swordmasters.classe.Classes;
import com.swordmasters.mundo.Coliseu;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import java.util.ArrayList;
import java.util.List;

/** Os oito campeões do Coliseu: quem já caiu, com quantas estrelas, e o que cada um ensina. */
public class ColiseuScreen extends Screen {
	private record Zona(float x, float y, float w, float h, Runnable acao) {}

	private static final int BRANCO = 0xFFFFFFFF, OURO = 0xFFFFAA00, CINZA = 0xFFC6B79E, VERDE = 0xFF55FF55, FOSCO = 0xFF7A6E60;
	private static final int L = 340, A = 206;
	private static int escolhido, estrelas;
	private final List<Zona> zonas = new ArrayList<>();
	private final int[] v;
	private final int nivel;

	private ColiseuScreen(Coliseu.Abrir d) {
		super(Text.translatable("swordmasters.col.titulo"));
		int[] x = d.dados().getIntArray("v");
		v = x.length == Coliseu.TODOS.size() ? x : new int[Coliseu.TODOS.size()];
		nivel = d.dados().getInt("nivel");
	}

	static void abrir(Coliseu.Abrir d) {
		MinecraftClient.getInstance().setScreen(new ColiseuScreen(d));
	}

	@Override
	public boolean shouldPause() {
		return false;
	}

	private static Text tr(String k, Object... a) {
		return Text.translatable("swordmasters.col." + k, a);
	}

	private static ItemStack item(String n) {
		return new ItemStack(Registries.ITEM.get(SwordMasters.id(n)));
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
		botao(d, x0 + L - 82, y0 + 7, 72, tr("duelo"), BRANCO, true, false, mx, my, () -> {
			close();
			if (client != null && client.player != null) client.player.networkHandler.sendChatCommand("duelo");
		});
		// os oito, em duas fileiras
		float w = 38, x = x0 + 12, y = y0 + 32;
		for (int i = 0; i < v.length; i++) {
			var q = Coliseu.TODOS.get(i);
			float cx = x + i % 4 * (w + 3), cy = y + i / 4 * 62;
			boolean este = i == escolhido, em = mx >= cx && my >= cy && mx < cx + w && my < cy + 58, aberto = v[i] >= 0;
			d.caixa(cx, cy, w, 58, 1, este ? 0xE0502A14 : em ? 0xC0402A20 : 0xA0181210);
			d.contorno(cx, cy, w, 58, este ? OURO : v[i] > 0 ? 0xFF8A6A2A : 0xFF3A2E26);
			d.item(item(q.traje().matches(".*[0-9]") ? "elmo_" + q.traje() : "traje_elmo_" + q.traje()), cx + 7, cy + 3, 24);
			d.item(item(q.mao()), cx + 20, cy + 17, 16);
			if (!aberto) c.fill((int) cx + 1, (int) cy + 1, (int) (cx + w) - 1, (int) cy + 57, 0xB0080606);
			Text n = tr(q.id() + ".curto");
			d.centro(n, cx + w / 2, cy + 37, Math.min(0.8f, (w - 3) / Desenho.largura(n, 1)), aberto ? 0xFF000000 | Classes.cor(q.classe()).cor : FOSCO);
			d.centro(aberto ? Text.literal(v[i] == 0 ? "—" : v[i] == 1 ? "✔" : "★".repeat(v[i] - 1)) : Text.literal("🔒"), cx + w / 2, cy + 47, 0.8f, v[i] > 0 ? OURO : CINZA);
			int k = i;
			zonas.add(new Zona(cx, cy, w, 58, () -> {
				escolhido = k;
				estrelas = Math.min(Coliseu.ESTRELAS, Math.max(0, v[k]));
			}));
		}
		// à direita, quem ele é e o que ensina
		float rx = x0 + 180, rw = L - 192;
		d.caixa(rx - 5, y0 + 28, 1, A - 38, 0, 0x60FFFFFF);
		var q = Coliseu.TODOS.get(escolhido);
		int tem = v[escolhido];
		y = y0 + 32;
		Text nome = Coliseu.nome(escolhido, 0);
		d.texto(nome, rx, y, Math.min(1, rw / Desenho.largura(nome, 1)), OURO);
		y += 13;
		y += d.paragrafo(tr(q.id() + ".diz"), rx, y, rw, 0.8f, CINZA) + 4;
		d.texto(tr("ensina"), rx, y, 0.8f, BRANCO);
		y += 11;
		Text t = tr("t." + q.id());
		d.texto(t, rx, y, 0.95f, tem > 0 ? VERDE : 0xFF9FF0FF);
		y += 11;
		d.paragrafo(tr("t." + q.id() + ".diz"), rx, y, rw, 0.8f, tem > 0 ? BRANCO : CINZA);
		// embaixo, as estrelas e o botão
		y = y0 + A - 44;
		int max = Math.min(Coliseu.ESTRELAS, Math.max(0, tem));
		if (estrelas > max) estrelas = max;
		if (tem > 0) for (int i = 0; i <= Coliseu.ESTRELAS; i++) {
			int k = i;
			botao(d, rx + i * (rw + 3) / 4, y, (rw - 9) / 4, Text.literal(i == 0 ? "—" : "★".repeat(i)), OURO, i <= max, i == estrelas, mx, my, () -> estrelas = k);
		} else if (tem < 0) d.paragrafo(nivel < Coliseu.NIVEL ? tr("precisa", Coliseu.NIVEL) : tr("precisa_sete"), rx, y - 2, rw, 0.8f, 0xFFFF8A6A);
		botao(d, rx, y + 19, rw, tr("lutar"), VERDE, tem >= 0, false, mx, my, () -> {
			SwordMastersCliente.pedir("coliseu:lutar", escolhido + " " + estrelas);
			close();
		});
		d.paragrafo(tr("regras"), x0 + 12, y0 + 158, 160, 0.75f, CINZA);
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
