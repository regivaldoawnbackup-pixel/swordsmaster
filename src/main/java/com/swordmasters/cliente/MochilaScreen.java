package com.swordmasters.cliente;

import com.swordmasters.SwordMasters;
import com.swordmasters.mochila.MochilaScreenHandler;
import com.swordmasters.mochila.Mochilas;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.util.math.Rect2i;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;

import java.util.List;

/** O lado de dentro da mochila: couro, costuras e as ferragens do metal de cada uma. As abas ficam à direita. */
public class MochilaScreen extends HandledScreen<MochilaScreenHandler> {
	/** Quanto a moldura passa dos lados, da alça em cima e da base embaixo. */
	private static final int LADO = 12, ALCA = 14, BASE = 6;
	private static final int ABA_L = 26, ABA_A = 28, ABA_Y = 14;
	private final Identifier fundo;
	private boolean apertouAba;

	public MochilaScreen(MochilaScreenHandler h, PlayerInventory inv, Text titulo) {
		super(h, inv, titulo);
		fundo = SwordMasters.id("textures/gui/mochila_" + h.nivel + ".png");
		backgroundHeight = 222;
		playerInventoryTitleY = backgroundHeight - 94;
	}

	/** O espaço das abas, para o JEI não ficar em cima. */
	public Rect2i cantoDasAbas() {
		return new Rect2i(x + backgroundWidth, y, LADO + ABA_L, ABA_Y + handler.abas() * (ABA_A + 2));
	}

	private int abaEm(double mx, double my) {
		if (handler.abas() < 2 || mx < x + backgroundWidth + 7 || mx >= x + backgroundWidth + 7 + ABA_L) return -1;
		for (int i = 0; i < handler.abas(); i++) if (my >= y + ABA_Y + i * (ABA_A + 2) && my < y + ABA_Y + i * (ABA_A + 2) + ABA_A) return i;
		return -1;
	}

	private void irPara(int i) {
		if (i < 0 || i >= handler.abas() || i == handler.aba) return;
		handler.aba = i;
		client.getSoundManager().play(PositionedSoundInstance.master(SoundEvents.ITEM_BUNDLE_INSERT, 1));
	}

	@Override
	protected void drawBackground(DrawContext c, float delta, int mx, int my) {
		if (handler.abas() > 1) for (int i = 0; i < handler.abas(); i++) if (i != handler.aba) aba(c, i, false);
		c.drawTexture(fundo, x - LADO, y - ALCA, 0, 0, backgroundWidth + LADO * 2, backgroundHeight + ALCA + BASE);
		// a última aba da mochila de ouro só tem um baú: o resto é couro liso
		int linhas = handler.espacos(handler.aba) / 9;
		if (linhas < 6) c.drawTexture(fundo, x + 7, y + 17 + linhas * 18, 200, 64, 54, (6 - linhas) * 18);
		for (int i = 1; linhas < 6 && i < 3; i++) c.drawTexture(fundo, x + 7 + i * 54, y + 17 + linhas * 18, 200, 64, 54, (6 - linhas) * 18);
		if (handler.abas() > 1) aba(c, handler.aba, true);
	}

	private void aba(DrawContext c, int i, boolean aberta) {
		int ax = x + backgroundWidth + 7, ay = y + ABA_Y + i * (ABA_A + 2);
		c.drawTexture(fundo, ax, ay, 202, aberta ? 0 : 30, ABA_L, ABA_A);
		String n = String.valueOf(i + 1);
		c.drawText(textRenderer, n, ax + 14 - textRenderer.getWidth(n) / 2, ay + 7, aberta ? 0xFFFFE9B8 : 0xFFB99C74, true);
		int largo = 14, cheio = Math.round(largo * (handler.ocupados(i) / (float) handler.espacos(i)));
		c.fill(ax + 7, ay + 19, ax + 7 + largo, ay + 21, 0xFF1C120C);
		c.fill(ax + 7, ay + 19, ax + 7 + cheio, ay + 21, cheio == largo ? 0xFFE0523C : 0xFF8FD14F);
	}

	@Override
	protected void drawForeground(DrawContext c, int mx, int my) {
		c.drawText(textRenderer, title, (backgroundWidth - textRenderer.getWidth(title)) / 2, titleY, 0xFFF1DDB4, true);
		c.drawText(textRenderer, playerInventoryTitle, playerInventoryTitleX, playerInventoryTitleY, 0xFFD9BE8E, true);
	}

	@Override
	public void render(DrawContext c, int mx, int my, float delta) {
		super.render(c, mx, my, delta);
		int i = abaEm(mx, my);
		if (i >= 0) c.drawTooltip(textRenderer, List.of(Text.translatable("swordmasters.mochila.aba", i + 1, handler.abas()),
				Text.translatable("swordmasters.mochila.espacos", handler.ocupados(i), handler.espacos(i)).formatted(Formatting.GRAY)), mx, my);
		else drawMouseoverTooltip(c, mx, my);
	}

	/** Dá para trocar de aba com um item preso no cursor: o clique na aba nunca joga o item fora. */
	@Override
	public boolean mouseClicked(double mx, double my, int b) {
		int i = abaEm(mx, my);
		apertouAba = i >= 0;
		if (!apertouAba) return super.mouseClicked(mx, my, b);
		irPara(i);
		return true;
	}

	@Override
	public boolean mouseReleased(double mx, double my, int b) {
		if (!apertouAba) return super.mouseReleased(mx, my, b);
		apertouAba = false;
		return true;
	}

	@Override
	public boolean mouseScrolled(double mx, double my, double h, double v) {
		if (handler.abas() > 1 && v != 0 && mx >= x - LADO && mx < x + backgroundWidth + LADO + ABA_L) {
			irPara(handler.aba + (v < 0 ? 1 : -1));
			return true;
		}
		return super.mouseScrolled(mx, my, h, v);
	}
}
