package com.swordmasters.teste.mixin;

import net.minecraft.test.TestServer;
import net.minecraft.util.math.random.Random;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** O servidor de testes sorteia um lugar a até 15 milhões de blocos do centro, onde a posição das criaturas perde a precisão. Aqui ele fica perto. */
@Mixin(TestServer.class)
public abstract class OrigemMixin {
	@Redirect(method = "*", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/math/random/Random;nextBetween(II)I"), require = 1)
	private int swordmasters$perto(Random r, int de, int ate) {
		return r.nextBetween(-60000, 60000);
	}
}
