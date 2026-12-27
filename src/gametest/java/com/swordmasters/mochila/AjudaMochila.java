package com.swordmasters.mochila;

import net.minecraft.entity.player.PlayerEntity;

/** Abre a mochila sem precisar da conexão de um jogador de verdade. */
public final class AjudaMochila {
	public static MochilaScreenHandler abrir(PlayerEntity p, int vaga) {
		return new MochilaScreenHandler(1, p.getInventory(), p.getInventory().getStack(vaga), vaga);
	}
}
