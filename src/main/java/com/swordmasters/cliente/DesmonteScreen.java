package com.swordmasters.cliente;

import com.swordmasters.SwordMasters;
import com.swordmasters.oficina.DesmonteScreenHandler;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.List;

/** Mostra apagado, na saída, o que as peças vão virar; só acontece ao apertar o botão. */
public class DesmonteScreen extends HandledScreen<DesmonteScreenHandler> {
	private static final Identifier FUNDO = SwordMasters.id("textures/gui/bancada_desmonte.png");
	private static final int BX = 69, BY = 56, BW = 38, BH = 14;

	public DesmonteScreen(DesmonteScreenHandler h, PlayerInventory inv, Text titulo) {
		super(h, inv, titulo);
	}

	private boolean pode() {
		return !handler.previa().isEmpty();
	}

	private boolean em(double mx, double my) {
		return mx >= x + BX && my >= y + BY && mx < x + BX + BW && my < y + BY + BH;
	}

	@Override
	protected void drawBackground(DrawContext c, float delta, int mx, int my) {
		c.drawTexture(FUNDO, x, y, 0, 0, backgroundWidth, backgroundHeight);
		List<ItemStack> l = handler.previa();
		boolean pode = !l.isEmpty();
		c.drawGuiTexture(Identifier.ofVanilla(pode ? em(mx, my) ? "widget/button_highlighted" : "widget/button" : "widget/button_disabled"), x + BX, y + BY, BW, BH);
		Text t = Text.translatable("swordmasters.desmonte.botao");
		float z = Math.min(0.85f, (BW - 6f) / textRenderer.getWidth(t));
		c.getMatrices().push();
		c.getMatrices().translate(x + BX + BW / 2f, y + BY + BH / 2f - 4 * z, 0);
		c.getMatrices().scale(z, z, 1);
		c.drawCenteredTextWithShadow(textRenderer, t, 0, 0, pode ? 0xFFFFFFFF : 0xFFA0A0A0);
		c.getMatrices().pop();
		if (!pode || !handler.saidaVazia()) return;
		for (int i = 0; i < Math.min(DesmonteScreenHandler.N, l.size()); i++) {
			int a = x + 113 + i % 3 * 18, b = y + 21 + i / 3 * 18;
			c.drawItem(l.get(i), a, b);
			c.drawItemInSlot(textRenderer, l.get(i), a, b);
			c.getMatrices().push();
			c.getMatrices().translate(0, 0, 220);
			c.fill(a, b, a + 16, b + 16, 0xA04A4456);
			c.getMatrices().pop();
		}
	}

	@Override
	protected void drawForeground(DrawContext c, int mx, int my) {
		c.drawText(textRenderer, title, 8, 5, 0xFFFFE6B0, true);
	}

	@Override
	public boolean mouseClicked(double mx, double my, int b) {
		if (b == 0 && em(mx, my) && pode() && client != null && client.interactionManager != null) {
			client.player.playSound(com.swordmasters.Sons.no(SoundEvents.UI_BUTTON_CLICK.value()), 0.35f, 1.1f);
			client.interactionManager.clickButton(handler.syncId, 0);
			return true;
		}
		return super.mouseClicked(mx, my, b);
	}

	@Override
	public void render(DrawContext c, int mx, int my, float delta) {
		super.render(c, mx, my, delta);
		drawMouseoverTooltip(c, mx, my);
		// a prévia também diz o nome do que vai sair
		if (handler.saidaVazia() && focusedSlot != null && focusedSlot.id >= DesmonteScreenHandler.N && focusedSlot.id < DesmonteScreenHandler.N * 2) {
			List<ItemStack> l = handler.previa();
			int i = focusedSlot.id - DesmonteScreenHandler.N;
			if (i < l.size()) c.drawItemTooltip(textRenderer, l.get(i), mx, my);
		}
	}
}
