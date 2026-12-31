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
		c.createTimedTaskRunner().expectMinDurationAndRun(12, () -> {
			// os tiques do teste passam mais depressa do que o mundo carrega: aqui se espera de verdade, sem gastar tique
			boolean tudo = false;
			for (int n = 0; n < 160 && !tudo; n++) {
				int k = 0;
				while (k++ < 2000 && m.getChunkManager().executeQueuedTasks()) ;
				tudo = true;
				for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) tudo &= m.shouldTickEntity(new net.minecraft.util.math.ChunkPos(o.x + x, o.z + z).getCenterAtY(-50));
				if (!tudo) try {
					Thread.sleep(25);
				} catch (InterruptedException e) {
					Thread.currentThread().interrupt();
				}
			}
			if (!tudo) System.out.println("PASSO o mundo não acordou em volta de " + o);
			r.run();
		});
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
