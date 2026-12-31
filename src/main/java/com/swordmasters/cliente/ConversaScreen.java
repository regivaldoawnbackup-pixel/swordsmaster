package com.swordmasters.cliente;

import com.swordmasters.nivel.Ficha;
import com.swordmasters.nivel.Missoes;
import com.swordmasters.vila.Pedidos;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

/** Conversa com um morador da vila: o que ele conta, o que pede e o que paga. */
public class ConversaScreen extends Screen {
	private record Zona(float x, float y, float w, float h, Runnable acao) {}

	private static final int BRANCO = 0xFFFFFFFF, OURO = 0xFFFFAA00, CINZA = 0xFFC6B79E, VERDE = 0xFF55FF55;
	private static final int L = 300, A = 168;
	private final Pedidos.Conversa dados;
	private final String quem;
	private final List<Zona> zonas = new ArrayList<>();
	private long abriu = System.currentTimeMillis();
	private int vista = -1;

	ConversaScreen(Pedidos.Conversa d) {
		super(Text.translatable("entity.minecraft.villager." + Pedidos.QUEM.get(d.oficio())));
		dados = d;
		quem = Pedidos.QUEM.get(d.oficio());
	}

	@Override
	public boolean shouldPause() {
		return false;
	}

	private static Text tr(String k, Object... a) {
		return Text.translatable("swordmasters." + k, a);
	}

	private void botao(Desenho d, float x, float y, float w, Text t, int cor, boolean pode, int mx, int my, Runnable r) {
		boolean em = pode && mx >= x && my >= y && mx < x + w && my < y + 18;
		d.caixa(x, y, w, 18, 1, 0xFF000000);
		d.blocos("dark_oak_planks", x + 1, y + 1, w - 2, 16, em ? 0.85f : pode ? 0.62f : 0.35f);
		d.relevo(x + 1, y + 1, w - 2, 16, em ? cor : pode ? 0xFF7A5735 : 0xFF4A3826, 0xFF24160C);
		d.centro(t, x + w / 2, y + 5, Math.min(1, (w - 8) / Desenho.largura(t, 1)), pode ? cor : 0xFF807060);
		if (pode) zonas.add(new Zona(x, y, w, 18, r));
	}

	@Override
	public void render(DrawContext c, int mx, int my, float delta) {
		renderBackground(c, mx, my, delta);
		zonas.clear();
		Desenho d = new Desenho(c);
		Ficha f = Estado.ficha;
		int x0 = (width - L) / 2, y0 = (height - A) / 2;
		d.caixa(x0 - 1, y0 - 1, L + 2, A + 2, 1, 0xFF000000);
		d.blocos("stripped_spruce_log", x0, y0, L, A, 0.95f);
		d.relevo(x0, y0, L, A, 0xFFB08A5A, 0xFF2A1A0E);
		d.caixa(x0 + 4, y0 + 4, L - 8, A - 8, 1, 0xFF000000);
		d.blocos("spruce_planks", x0 + 5, y0 + 5, L - 10, A - 10, 0.36f);
		// o morador, na moldura da esquerda
		d.caixa(x0 + 10, y0 + 10, 66, A - 20, 1, 0xFF000000);
		d.blocos("cobblestone", x0 + 11, y0 + 11, 64, A - 22, 0.42f);
		if (client != null && client.world != null && client.world.getEntityById(dados.quem()) instanceof LivingEntity e)
			InventoryScreen.drawEntity(c, x0 + 11, y0 + 14, x0 + 75, y0 + A - 24, 48, 0.0625f, mx, my, e);
		c.draw();
		float x = x0 + 84, y = y0 + 12, w = L - 96;
		d.texto(title, x, y, 1.1f, OURO);
		int i = Pedidos.etapa(f, quem), max = Pedidos.TODOS.get(quem).size();
		if (vista != i) {
			vista = i;
			abriu = System.currentTimeMillis();
		}
		for (int k = 0; k < max; k++) d.caixa(x + w - (max - k) * 9, y + 1, 7, 7, 1, k < i ? VERDE : k == i ? OURO : 0xFF3A2C1E);
		y += 14;
		Pedidos.Pedido p = Pedidos.atual(f, quem);
		String chave = "ped." + quem + "." + i;
		if (p == null) {
			fala(d, tr("ped." + quem + ".fim"), x, y + 2, w);
			botao(d, x + w - 80, y0 + A - 28, 80, tr("ped.tchau"), BRANCO, true, mx, my, this::close);
			return;
		}
		d.texto(tr(chave), x, y, 0.9f, BRANCO);
		y += 13;
		boolean on = Pedidos.aceito(f, quem);
		int feito = Pedidos.feito(f, quem, t -> client == null || client.player == null ? 0 : client.player.getInventory().count(t));
		boolean pronto = on && feito >= p.n();
		fala(d, tr(chave + (pronto ? ".obrigado" : ".fala")), x, y, w);
		y = y0 + A - 70;
		d.caixa(x, y, w, 1, 0, 0x60FFFFFF);
		y += 5;
		Text como = p.como();
		d.texto(como, x, y, Math.min(0.85f, (w - 44) / Desenho.largura(como, 1)), pronto ? VERDE : 0xFFFFE9B0);
		if (on) d.direita(Text.literal(feito + "/" + p.n()), x + w, y, 0.85f, pronto ? VERDE : CINZA);
		if (on) d.barra(x, y + 11, w, 3, (float) feito / p.n(), 0xFFFFE08A, 0xFFD98E1B);
		y += 19;
		d.texto(tr("ped.paga"), x, y + 4, 0.75f, CINZA);
		float px = x + 6 + Desenho.largura(tr("ped.paga"), 0.75f);
		for (Missoes.Premio q : p.premios()) {
			ItemStack s = q.pilha();
			d.slot(px, y - 2, 18);
			c.drawItem(s, (int) px + 1, (int) y - 1);
			c.drawItemInSlot(textRenderer, s, (int) px + 1, (int) y - 1);
			px += 20;
		}
		float by = y0 + A - 28;
		if (!on) botao(d, x, by, 96, tr("ped.aceitar"), VERDE, true, mx, my, () -> SwordMastersCliente.pedir("pedido", dados.oficio(), 0));
		else botao(d, x, by, 96, tr("ped.entregar"), VERDE, pronto, mx, my, () -> SwordMastersCliente.pedir("pedido", dados.oficio(), 1));
		botao(d, x + w - 80, by, 80, tr("ped.tchau"), BRANCO, true, mx, my, this::close);
	}

	/** As letras aparecem aos poucos, como em um RPG. */
	private void fala(Desenho d, Text t, float x, float y, float w) {
		String s = t.getString();
		int n = (int) Math.min(s.length(), (System.currentTimeMillis() - abriu) / 14);
		d.paragrafo(Text.literal(s.substring(0, n)), x, y, w, 0.85f, 0xFFEDE3CF);
	}

	@Override
	public boolean mouseClicked(double x, double y, int b) {
		for (Zona z : zonas) if (x >= z.x && y >= z.y && x < z.x + z.w && y < z.y + z.h) {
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

	static void abrir(Pedidos.Conversa d) {
		MinecraftClient.getInstance().setScreen(new ConversaScreen(d));
	}
}
