package com.swordmasters.mixin;

import com.swordmasters.mundo.Duelo;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Num duelo aceito pelos dois, vale lutar mesmo com o PvP do servidor desligado ou sendo do mesmo clã. */
@Mixin(ServerPlayerEntity.class)
public class DueloMixin {
	@Inject(method = "shouldDamagePlayer", at = @At("HEAD"), cancellable = true)
	private void swordmasters$duelo(PlayerEntity alvo, CallbackInfoReturnable<Boolean> r) {
		if (Duelo.inimigos((PlayerEntity) (Object) this, alvo)) r.setReturnValue(true);
	}
}
