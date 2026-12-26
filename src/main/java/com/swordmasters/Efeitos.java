package com.swordmasters;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.server.MinecraftServer;

import java.util.concurrent.ThreadLocalRandom;

/** Quantidade de partículas dos poderes, guardada no mundo. */
public final class Efeitos {
	private static final AttachmentType<Integer> SALVO = AttachmentRegistry.<Integer>builder()
			.persistent(com.mojang.serialization.Codec.INT).buildAndRegister(SwordMasters.id("efeitos"));
	private static final double[] PASSA = {1, 0.5, 0.2};
	private static int nivel;

	private Efeitos() {}

	public static int nivel() {
		return nivel;
	}

	static void ler(MinecraftServer s) {
		nivel = Math.max(0, Math.min(2, s.getOverworld().getAttachedOrElse(SALVO, 0)));
	}

	public static void trocar(MinecraftServer s) {
		nivel = (nivel + 1) % PASSA.length;
		s.getOverworld().setAttached(SALVO, nivel);
	}

	static boolean passa() {
		return nivel == 0 || ThreadLocalRandom.current().nextDouble() < PASSA[nivel];
	}
}
