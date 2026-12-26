package com.swordmasters;

import net.minecraft.entity.player.PlayerEntity;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

final class Mana {
	static final int MAXIMA = 100;
	static final int POR_INIMIGO = 5;
	private static final Map<UUID, Integer> MANAS = new HashMap<>();

	private Mana() {}

	static int de(PlayerEntity p) {
		return MANAS.getOrDefault(p.getUuid(), MAXIMA);
	}

	static void somar(PlayerEntity p, int n) {
		MANAS.put(p.getUuid(), Math.max(0, Math.min(MAXIMA, de(p) + n)));
	}

	static void esquecer(UUID id) {
		MANAS.remove(id);
	}
}
