package com.swordmasters;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

/** Avisos curtos acima da barra de itens. */
public final class Barra {
	private Barra() {}

	public static void avisar(PlayerEntity p, Text texto) {
		p.sendMessage(texto.copy().formatted(Formatting.YELLOW), true);
	}
}
