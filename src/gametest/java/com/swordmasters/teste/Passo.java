package com.swordmasters.teste;

import net.minecraft.test.GameTestException;
import net.minecraft.test.TestContext;

/** Marca um passo do teste; se ele quebrar por um erro de verdade, mostra a pilha, que o Minecraft esconde. */
public final class Passo {
	private Passo() {}

	/**
	 * Para testes que criam bichos: segura os pedaços de mundo em volta e espera eles acordarem. Sem isso, quando o teste cai
	 * longe do centro de um pedaço, os bichos do vizinho ainda dormem e nenhuma busca os encontra.
	 */
	public static void acordado(TestContext c, Runnable r) {
		var m = c.getWorld();
		var o = new net.minecraft.util.math.ChunkPos(c.getAbsolutePos(new net.minecraft.util.math.BlockPos(4, 1, 4)));
		for (int x = -3; x <= 3; x++) for (int z = -3; z <= 3; z++) {
			m.setChunkForced(o.x + x, o.z + z, true);
			m.getChunk(o.x + x, o.z + z);
		}
		c.createTimedTaskRunner().expectMinDurationAndRun(12, r);
	}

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
