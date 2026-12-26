package com.swordmasters.cliente;

import com.swordmasters.fusao.FusaoScreenHandler;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class FusaoScreen extends HandledScreen<FusaoScreenHandler> {
	private static final Identifier FUNDO = Identifier.ofVanilla("textures/gui/container/crafting_table.png");

	public FusaoScreen(FusaoScreenHandler h, PlayerInventory inv, Text titulo) {
		super(h, inv, titulo);
		titleX = 29;
	}

	@Override
	protected void drawBackground(DrawContext c, float delta, int mx, int my) {
		c.drawTexture(FUNDO, x, y, 0, 0, backgroundWidth, backgroundHeight);
	}

	@Override
	public void render(DrawContext c, int mx, int my, float delta) {
		super.render(c, mx, my, delta);
		drawMouseoverTooltip(c, mx, my);
	}
}
