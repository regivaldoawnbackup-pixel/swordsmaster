package com.swordmasters.teste.mixin;

import com.swordmasters.teste.Filme;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public class QuadroMixin {
	@Inject(method = "render(Lnet/minecraft/client/render/RenderTickCounter;Z)V", at = @At("TAIL"))
	private void pronto(RenderTickCounter r, boolean tick, CallbackInfo c) {
		Filme.quadro();
	}
}
