package com.swordmasters.cliente;

import com.swordmasters.SwordMasters;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.client.gui.tooltip.Tooltip;
import net.minecraft.client.gui.widget.PressableWidget;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;

/** Quadrinho roxo e dourado com a Espada do Vazio. */
class BotaoMod extends PressableWidget {
	private final Runnable acao;

	BotaoMod(int x, int y, Runnable acao) {
		super(x, y, 22, 22, Text.literal("SwordMasters"));
		this.acao = acao;
		setTooltip(Tooltip.of(Text.translatable("swordmasters.criativo")));
	}

	@Override
	public void onPress() {
		acao.run();
	}

	@Override
	protected void renderWidget(DrawContext c, int mx, int my, float delta) {
		Desenho d = new Desenho(c);
		boolean em = isSelected();
		if (em) d.brilho(getX(), getY(), 22, 22, 5, 5, 0x66F2B632);
		d.caixa(getX(), getY(), 22, 22, 5, em ? 0xFF3A2F55 : 0xFF241E33, 0xFF120F1A);
		d.contorno(getX(), getY(), 22, 22, 5, 0.9f, em ? 0xFFFFE08A : 0xFFF2B632);
		d.item(new ItemStack(Registries.ITEM.get(SwordMasters.id("espada_supremo"))), getX() + 3, getY() + 3, 16);
	}

	@Override
	protected void appendClickableNarrations(NarrationMessageBuilder b) {
		appendDefaultNarrations(b);
	}
}
