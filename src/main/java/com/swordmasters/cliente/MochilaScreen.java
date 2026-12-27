package com.swordmasters.cliente;

import com.swordmasters.SwordMasters;
import com.swordmasters.mochila.MochilaScreenHandler;
import com.swordmasters.mochila.Mochilas;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/** O lado de dentro da mochila: couro, costuras e as ferragens do metal de cada uma. */
public class MochilaScreen extends HandledScreen<MochilaScreenHandler> {
	/** Quanto a moldura passa dos lados, da alça em cima e da base embaixo. */
	private static final int LADO = 12, ALCA = 14, BASE = 6;
	private final Identifier fundo;

	public MochilaScreen(MochilaScreenHandler h, PlayerInventory inv, Text titulo) {
		super(h, inv, titulo);
		fundo = SwordMasters.id("textures/gui/mochila_" + h.nivel + ".png");
		backgroundHeight = 114 + Mochilas.TAMANHO[h.nivel - 1] / 9 * 18;
		playerInventoryTitleY = backgroundHeight - 94;
	}

	@Override
	protected void drawBackground(DrawContext c, float delta, int mx, int my) {
		c.drawTexture(fundo, x - LADO, y - ALCA, 0, 0, backgroundWidth + LADO * 2, backgroundHeight + ALCA + BASE);
	}

	@Override
	protected void drawForeground(DrawContext c, int mx, int my) {
		c.drawText(textRenderer, title, (backgroundWidth - textRenderer.getWidth(title)) / 2, titleY, 0xFFF1DDB4, true);
		c.drawText(textRenderer, playerInventoryTitle, playerInventoryTitleX, playerInventoryTitleY, 0xFFD9BE8E, true);
	}

	@Override
	public void render(DrawContext c, int mx, int my, float delta) {
		super.render(c, mx, my, delta);
		drawMouseoverTooltip(c, mx, my);
	}
}
