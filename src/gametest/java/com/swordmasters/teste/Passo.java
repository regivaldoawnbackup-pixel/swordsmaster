package com.swordmasters.teste;

import net.minecraft.test.GameTestException;
import net.minecraft.test.TestContext;

/** Marca um passo do teste; se ele quebrar por um erro de verdade, mostra a pilha, que o Minecraft esconde. */
public final class Passo {
	private Passo() {}

	public static void em(TestContext c, long t, Runnable r) {
		c.runAtTick(t, () -> {
			try {
				r.run();
			} catch (GameTestException e) {
				throw e;
			} catch (RuntimeException e) {
				System.out.println("PASSO quebrou no tick " + t);
				e.printStackTrace(System.out);
				throw e;
			}
		});
	}
}
