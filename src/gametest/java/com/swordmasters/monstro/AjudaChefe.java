package com.swordmasters.monstro;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;

import java.util.List;

/** Abre os ataques dos chefes para os testes. */
public final class AjudaChefe {
	public static int ataques(Monstro m) {
		return m.especie.id().equals("soberano_2") ? 6 : 3;
	}

	public static void soltar(Monstro m, PlayerEntity p, boolean furia, int qual) {
		Ataques.soltar(m, (ServerWorld) m.getWorld(), List.of(p), furia, qual);
	}

	public static void enfurecer(Monstro m) {
		Ataques.enfurecer(m, (ServerWorld) m.getWorld());
	}
}
