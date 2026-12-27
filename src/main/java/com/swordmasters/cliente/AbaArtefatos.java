package com.swordmasters.cliente;

import com.swordmasters.SwordMasters;
import com.swordmasters.equipamento.ArtefatoSlot;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.screen.PlayerScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/** Moldura da aba, no mesmo estilo do inventário do jogo, com a sombra de um artefato em cada espaço vazio. */
public final class AbaArtefatos {
	private static final String[] SOMBRAS = {"coroa_pesadelo", "anel_vibora", "pena_fenix", "ankh_esquecido", "coracao_ferro", "olho_basilisco", "grimorio", "capa_rubra", "presa_aranha", "medalhao_laminas", "molho_chaves", "mao_zumbi"};

	private AbaArtefatos() {}

	private static void moldura(DrawContext c, int x, int y, int w, int h) {
		c.fill(x + 2, y, x + w - 2, y + h, 0xFF000000);
		c.fill(x, y + 2, x + w, y + h - 2, 0xFF000000);
		c.fill(x + 1, y + 1, x + w - 1, y + h - 1, 0xFF000000);
		c.fill(x + 1, y + 2, x + w - 1, y + h - 2, 0xFFC6C6C6);
		c.fill(x + 2, y + 1, x + w - 2, y + h - 1, 0xFFC6C6C6);
		c.fill(x + 2, y + 1, x + w - 3, y + 3, 0xFFFFFFFF);
		c.fill(x + 1, y + 2, x + 3, y + h - 3, 0xFFFFFFFF);
		c.fill(x + 3, y + h - 3, x + w - 2, y + h - 1, 0xFF555555);
		c.fill(x + w - 3, y + 3, x + w - 1, y + h - 2, 0xFF555555);
	}

	public static void desenhar(DrawContext c, PlayerScreenHandler h, int x, int y) {
		moldura(c, x, y, ArtefatoSlot.LARGURA, ArtefatoSlot.ALTURA);
		var letra = MinecraftClient.getInstance().textRenderer;
		int n = 0;
		for (Slot s : h.slots) if (s instanceof ArtefatoSlot && s.hasStack()) n++;
		Text t = Text.translatable("swordmasters.aba.artefatos");
		c.drawText(letra, t, x + 8, y + 6, 0x404040, false);
		String q = String.valueOf(n);
		c.drawText(letra, q, x + ArtefatoSlot.LARGURA - 8 - letra.getWidth(q), y + 6, 0x7A5A10, false);
		Desenho d = new Desenho(c);
		int i = 0;
		for (Slot s : h.slots) {
			if (!(s instanceof ArtefatoSlot)) continue;
			int sx = x - ArtefatoSlot.X + s.x, sy = y + s.y;
			d.slot(sx - 1, sy - 1, 18);
			if (!s.hasStack()) {
				Identifier img = SwordMasters.id("textures/item/art_" + SOMBRAS[(i * 5 + i / 4) % SOMBRAS.length] + ".png");
				com.mojang.blaze3d.systems.RenderSystem.enableBlend();
				c.setShaderColor(0, 0, 0, 0.16f);
				c.drawTexture(img, sx, sy, 0, 0, 16, 16, 16, 16);
				c.setShaderColor(1, 1, 1, 1);
			}
			i++;
		}
	}
}
