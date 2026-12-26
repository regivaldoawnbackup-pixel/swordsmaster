package com.swordmasters;

import com.swordmasters.nivel.Niveis;
import net.minecraft.entity.player.PlayerEntity;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class Mana {
	static final int POR_INIMIGO = 5;
	private static final Map<UUID, Double> MANAS = new HashMap<>();

	private Mana() {}

	private static double exata(PlayerEntity p) {
		double max = Niveis.de(p).manaMax();
		return Math.min(max, MANAS.getOrDefault(p.getUuid(), max));
	}

	public static int de(PlayerEntity p) {
		return (int) Math.floor(exata(p) + 1e-6);
	}

	public static void somar(PlayerEntity p, double n) {
		MANAS.put(p.getUuid(), Math.max(0, Math.min(Niveis.de(p).manaMax(), exata(p) + n)));
	}

	static void esquecer(UUID id) {
		MANAS.remove(id);
	}
}
