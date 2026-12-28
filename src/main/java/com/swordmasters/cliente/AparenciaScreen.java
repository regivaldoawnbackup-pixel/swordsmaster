package com.swordmasters.cliente;

import com.swordmasters.SwordMasters;
import com.swordmasters.oficina.Aparencia;
import com.swordmasters.oficina.AparenciaScreenHandler;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.network.OtherClientPlayerEntity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/** O espelho mostra o personagem já com o visual novo antes de você aceitar. */
public class AparenciaScreen extends HandledScreen<AparenciaScreenHandler> {
	private static final Identifier FUNDO = SwordMasters.id("textures/gui/espelho_aparencias.png");
	private OtherClientPlayerEntity reflexo;

	public AparenciaScreen(AparenciaScreenHandler h, PlayerInventory inv, Text titulo) {
		super(h, inv, titulo);
	}

	private OtherClientPlayerEntity reflexo() {
		if (client == null || client.world == null || client.player == null) return null;
		if (reflexo == null) {
			reflexo = new OtherClientPlayerEntity(client.world, client.player.getGameProfile());
			reflexo.setPosition(0, -9000, 0);
		}
		for (EquipmentSlot s : EquipmentSlot.values()) if (s.isArmorSlot()) reflexo.equipStack(s, client.player.getEquippedStack(s));
		ItemStack v = handler.em(0).isEmpty() ? handler.em(1) : handler.em(0);
		if (Aparencia.serve(v)) reflexo.equipStack(Aparencia.de(v).getSlotType(), v);
		reflexo.age = (int) (Estado.agora() / 50);
		return reflexo;
	}

	@Override
	protected void drawBackground(DrawContext c, float delta, int mx, int my) {
		c.drawTexture(FUNDO, x, y, 0, 0, backgroundWidth, backgroundHeight);
		if (!handler.em(0).isEmpty()) {
			float t = 0.5f + 0.5f * (float) Math.sin(net.minecraft.util.Util.getMeasuringTimeMs() / 260.0);
			c.fill(x + 79, y + 31, x + 105, y + 57, (int) (40 + 60 * t) << 24 | 0x8FE4FF);
		}
		var r = reflexo();
		if (r != null) InventoryScreen.drawEntity(c, x + 122, y + 18, x + 166, y + 78, 25, 0.0625f, mx, my, r);
	}

	@Override
	protected void drawForeground(DrawContext c, int mx, int my) {
		c.drawText(textRenderer, title, 8, 5, 0xFFE4F6FF, true);
		Text t = Text.translatable("swordmasters." + Aparencia.dica(handler.em(1), handler.em(2)));
		float z = Math.min(0.75f, 108f / Math.max(1, textRenderer.getWidth(t)));
		c.getMatrices().push();
		c.getMatrices().translate(64, 72 - 4 * z, 0);
		c.getMatrices().scale(z, z, 1);
		c.drawCenteredTextWithShadow(textRenderer, t, 0, 0, 0xFFD8E8F4);
		c.getMatrices().pop();
	}

	@Override
	public void render(DrawContext c, int mx, int my, float delta) {
		super.render(c, mx, my, delta);
		drawMouseoverTooltip(c, mx, my);
	}
}
