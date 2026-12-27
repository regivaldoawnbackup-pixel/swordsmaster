package com.swordmasters.mixin.cliente;

import com.swordmasters.cliente.Trilha;
import net.minecraft.client.sound.MusicTracker;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** A música do jogo espera enquanto a da luta toca. */
@Mixin(MusicTracker.class)
public class MusicTrackerMixin {
	@Inject(method = "tick", at = @At("HEAD"), cancellable = true)
	private void swordmasters$espera(CallbackInfo c) {
		if (!Trilha.tocando().isEmpty()) c.cancel();
	}
}
