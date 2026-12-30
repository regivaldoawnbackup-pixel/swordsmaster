package com.swordmasters.teste.mixin;

import com.swordmasters.teste.Filme;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Durante a gravação o tempo anda pelo número de quadros, não pelo relógio. */
@Mixin(RenderTickCounter.Dynamic.class)
public class RelogioMixin {
	@Shadow
	private float lastFrameDuration;
	@Shadow
	private float tickDelta;
	@Shadow
	private long prevTimeMillis;

	@Inject(method = "beginRenderTick(J)I", at = @At("HEAD"), cancellable = true)
	private void quadroAQuadro(long agora, CallbackInfoReturnable<Integer> r) {
		if (!Filme.ativo) return;
		int n = Filme.avanca();
		prevTimeMillis = agora;
		lastFrameDuration = (float) Filme.passo();
		tickDelta = (float) Filme.resto();
		r.setReturnValue(n);
	}
}
