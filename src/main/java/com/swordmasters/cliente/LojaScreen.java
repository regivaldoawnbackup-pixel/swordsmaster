package com.swordmasters.cliente;

import com.swordmasters.vila.Loja;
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

/** A banca do Mercador das Almas: ofertas em cima, venda de gemas embaixo, tudo em slots. */
public class LojaScreen extends Screen {
	private record Zona(int x, int y, int w, int h, Runnable acao, List<Text> dica) {}

	private static final int BRANCO = 0xFFFFFFFF, OURO = 0xFFFFAA00, CINZA = 0xFFC6B79E, VERDE = 0xFF55FF55, VERMELHO = 0xFFFF5555;
	private static final int L = 300, A = 196;
	private Loja.Abrir dados;
	private final List<Zona> zonas = new ArrayList<>();

	private LojaScreen(Loja.Abrir d) {
		super(Text.translatable("entity.swordmasters.mercador"));
		dados = d;
	}

	static void abrir(Loja.Abrir d) {
		var mc = MinecraftClient.getInstance();
		if (mc.currentScreen instanceof LojaScreen l) l.dados = d;
		else mc.setScreen(new LojaScreen(d));
	}

	@Override
	public boolean shouldPause() {
		return false;
	}

	private int tem(ItemStack s) {
		return client == null || client.player == null ? 0 : client.player.getInventory().count(s.getItem());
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
		d.blocos("dark_prismarine", x0 + 5, y0 + 5, L - 10, A - 10, 0.42f);
		d.blocos("dark_oak_planks", x0 + 5, y0 + 5, L - 10, 20, 0.62f);
		d.texto(title, x0 + 12, y0 + 11, 1, OURO);
		ItemStack moeda = new ItemStack(Loja.item("moeda_alma"));
		int moedas = tem(moeda);
		d.item(moeda, x0 + L - 26, y0 + 7, 16);
		d.direita(Text.literal(String.valueOf(moedas)), x0 + L - 30, y0 + 11, 1, BRANCO);
		// ele mesmo, atrás do balcão
		d.caixa(x0 + 9, y0 + 30, 58, A - 40, 1, 0xFF000000);
		d.blocos("soul_soil", x0 + 10, y0 + 31, 56, A - 42, 0.45f);
		if (client != null && client.world != null && client.world.getEntityById(dados.quem()) instanceof LivingEntity e)
			InventoryScreen.drawEntity(c, x0 + 10, y0 + 40, x0 + 66, y0 + A - 14, 42, 0.0625f, mx, my, e);
		c.draw();
		int x = x0 + 74, y = y0 + 31;
		d.texto(Text.translatable("swordmasters.loja.comprar"), x, y, 1, BRANCO);
		y += 12;
		int[] o = dados.ofertas();
		for (int i = 0; i < o.length; i++) {
			int qual = o[i];
			Loja.Oferta f = Loja.OFERTAS.get(qual);
			int resta = f.vezes() - (qual < dados.comprou().length ? dados.comprou()[qual] : 0);
			int bx = x + i % 5 * 43, by = y + i / 5 * 38;
			boolean pode = resta > 0 && moedas >= f.preco();
			ItemStack s = f.pilha();
			d.caixa(bx, by, 40, 35, 1, 0xFF000000);
			d.blocos("dark_oak_planks", bx + 1, by + 1, 38, 33, i < 4 ? 0.62f : 0.5f);
			boolean em = mx >= bx && my >= by && mx < bx + 40 && my < by + 35;
			d.relevo(bx + 1, by + 1, 38, 33, em && pode ? OURO : 0xFF7A5735, 0xFF24160C);
			d.slot(bx + 11, by + 3, 18);
			c.drawItem(s, bx + 12, by + 4);
			c.drawItemInSlot(textRenderer, s, bx + 12, by + 4);
			if (resta < 1) {
				c.getMatrices().push();
				c.getMatrices().translate(0, 0, 200);
				d.caixa(bx + 12, by + 4, 16, 16, 0, 0xB0202020);
				c.getMatrices().pop();
			}
			c.getMatrices().push();
			c.getMatrices().translate(0, 0, 250);
			d.centro(resta < 1 ? Text.translatable("swordmasters.loja.acabou") : Text.literal(f.preco() + ""), bx + (resta < 1 ? 20 : 15), by + 24, resta < 1 ? 0.7f : 1, resta < 1 ? CINZA : moedas >= f.preco() ? VERDE : VERMELHO);
			c.getMatrices().pop();
			if (resta > 0) d.item(moeda, bx + 24, by + 22, 11);
			List<Text> dica = new ArrayList<>(f.item().equals("artefato") ? List.of(Text.translatable("swordmasters.loja.artefato")) : getTooltipFromItem(MinecraftClient.getInstance(), s));
			dica.add(Text.translatable("swordmasters.loja.resta", Math.max(0, resta)).withColor(CINZA));
			zonas.add(new Zona(bx, by, 40, 35, pode ? () -> SwordMastersCliente.pedir("comprar", qual, 1) : null, dica));
		}
		y += 80;
		d.texto(Text.translatable("swordmasters.loja.vender"), x, y, 1, BRANCO);
		d.direita(Text.translatable("swordmasters.loja.shift"), x0 + L - 12, y + 1, 0.7f, CINZA);
		y += 12;
		for (int i = 0; i < Loja.VENDAS.size(); i++) {
			int qual = i;
			Loja.Venda v = Loja.VENDAS.get(i);
			ItemStack s = new ItemStack(Loja.item(v.gema()));
			int n = tem(s), lotes = n / v.n(), bx = x + i % 7 * 30, by = y + i / 7 * 21;
			d.slot(bx, by, 18);
			c.drawItem(s, bx + 1, by + 1);
			c.drawItemInSlot(textRenderer, s, bx + 1, by + 1, String.valueOf(n));
			if (lotes < 1) {
				c.getMatrices().push();
				c.getMatrices().translate(0, 0, 200);
				d.caixa(bx + 1, by + 1, 16, 16, 0, 0x90202020);
				c.getMatrices().pop();
			}
			zonas.add(new Zona(bx, by, 18, 18, lotes < 1 ? null : () -> SwordMastersCliente.pedir("vender", qual, hasShiftDown() ? Math.min(300, lotes) : 1),
					List.of(s.getName(), Text.translatable("swordmasters.loja.troca", v.n(), v.moedas()).withColor(OURO))));
		}
		for (Zona z : zonas) if (mx >= z.x && my >= z.y && mx < z.x + z.w && my < z.y + z.h) c.drawTooltip(textRenderer, z.dica, mx, my);
	}

	@Override
	public boolean mouseClicked(double x, double y, int b) {
		for (Zona z : zonas) if (z.acao != null && x >= z.x && y >= z.y && x < z.x + z.w && y < z.y + z.h) {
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
