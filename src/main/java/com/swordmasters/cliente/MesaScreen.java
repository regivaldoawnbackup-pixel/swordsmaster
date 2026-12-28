package com.swordmasters.cliente;

import com.swordmasters.SwordMasters;
import com.swordmasters.raridade.Criacao;
import com.swordmasters.raridade.Infusao;
import com.swordmasters.raridade.MesaScreenHandler;
import com.swordmasters.raridade.Raridade;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.List;

/** Tela das bancadas de Criação e de Infusão: embaixo sempre diz o que falta. */
public class MesaScreen extends HandledScreen<MesaScreenHandler> {
	private final Identifier fundo;

	public MesaScreen(MesaScreenHandler h, PlayerInventory inv, Text titulo) {
		super(h, inv, titulo);
		fundo = SwordMasters.id("textures/gui/" + (h.infunde ? "bancada_infusao" : "bancada_criacao") + ".png");
	}

	@Override
	protected void drawBackground(DrawContext c, float delta, int mx, int my) {
		c.drawTexture(fundo, x, y, 0, 0, backgroundWidth, backgroundHeight);
		ItemStack feito = handler.feito();
		if (!feito.isEmpty()) {
			Raridade r = handler.infunde ? Raridade.de(Infusao.pedra(handler.em(1)) == null ? 1 : Infusao.pedra(handler.em(1)).r()) : Raridade.de(feito);
			int cor = DicaRaridade.cor(r == null ? Raridade.COMUM : r), cy = y + (handler.infunde ? 25 : 29);
			float t = 0.5f + 0.5f * (float) Math.sin(net.minecraft.util.Util.getMeasuringTimeMs() / 260.0);
			c.fill(x + 123, cy, x + 149, cy + 26, (int) (40 + 60 * t) << 24 | cor);
			c.drawBorder(x + 122, cy - 1, 28, 28, 0xFF000000 | cor);
		}
		if (!handler.infunde || !Infusao.serve(handler.em(0))) return;
		// os espaços da peça, com a cor de cada pedra
		List<Infusao.Pedra> tem = Infusao.de(handler.em(0));
		int n = Infusao.espacos(handler.em(0)), x0 = x + 30 - n * 4;
		for (int i = 0; i < n; i++) {
			int a = x0 + i * 8, b = y + 53;
			c.fill(a, b, a + 7, b + 7, 0xFF000000);
			c.fill(a + 1, b + 1, a + 6, b + 6, i < tem.size() ? 0xFF000000 | DicaRaridade.cor(Raridade.de(tem.get(i).r())) : 0xFF3A3446);
			if (i < tem.size()) c.fill(a + 2, b + 2, a + 5, b + 5, 0xFF000000 | tem.get(i).elemento().cor);
		}
	}

	private Text dica() {
		if (!handler.infunde) return Criacao.dica(handler.em(0), handler.em(1), handler.em(2));
		Text falta = Infusao.dica(handler.em(0), handler.em(1), handler.em(2), handler.em(3));
		if (!falta.getString().isEmpty()) return falta;
		Infusao.Pedra sai = Infusao.troca(handler.em(0), handler.em(1));
		return sai == null ? falta : Text.translatable("swordmasters.mesa.inf.troca", sai.item().getName());
	}

	@Override
	protected void drawForeground(DrawContext c, int mx, int my) {
		c.drawText(textRenderer, title, 8, 5, 0xFFFFE6B0, true);
		Text t = dica();
		if (t.getString().isEmpty()) {
			Infusao.Pedra p = handler.infunde ? Infusao.pedra(handler.em(1)) : null;
			if (p != null) t = Infusao.texto(p, Infusao.armadura(handler.em(0))).withColor(0x8CF09A);
			else {
				Raridade r = Raridade.de(handler.feito());
				if (r != null) t = Text.translatable("swordmasters.raridade." + r.numero()).withColor(DicaRaridade.cor(r));
			}
		}
		List<OrderedText> l = textRenderer.wrapLines(t, 156);
		if (l.isEmpty()) return;
		float z = l.size() > 1 ? Math.max(0.6f, 156f / Math.max(156, textRenderer.getWidth(t))) : 1;
		c.getMatrices().push();
		c.getMatrices().translate(88, 74 - 4 * z, 0);
		c.getMatrices().scale(z, z, 1);
		c.drawCenteredTextWithShadow(textRenderer, t, 0, 0, 0xFFE8DCF4);
		c.getMatrices().pop();
	}

	@Override
	public void render(DrawContext c, int mx, int my, float delta) {
		super.render(c, mx, my, delta);
		drawMouseoverTooltip(c, mx, my);
	}
}
