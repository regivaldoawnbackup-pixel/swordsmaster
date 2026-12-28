package com.swordmasters.mundo;

import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;

/** Monta uma planta inteira num lugar qualquer, para fotos e testes. */
public final class AjudaMundo {
	private AjudaMundo() {}

	public static void planta(ServerWorld m, String nome, BlockPos o) {
		PecaPlanta.por(m, Planta.de(nome), o, new BlockBox(o.getX() - 40, o.getY() - 20, o.getZ() - 40, o.getX() + 40, o.getY() + 60, o.getZ() + 40));
	}

	public static void portal(ServerWorld m, BlockPos q) {
		PortalReino.erguer(m, q);
	}
}
