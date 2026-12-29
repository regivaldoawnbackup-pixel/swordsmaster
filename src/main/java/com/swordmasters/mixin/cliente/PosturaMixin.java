package com.swordmasters.mixin.cliente;

import com.swordmasters.cliente.Postura;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Quem segura uma espada do mod fica em guarda e golpeia com o corpo todo. */
@Mixin(PlayerEntityModel.class)
public abstract class PosturaMixin {
	@Inject(method = "setAngles(Lnet/minecraft/entity/LivingEntity;FFFFF)V", at = @At("TAIL"))
	private void swordmasters$posa(LivingEntity e, float andou, float anda, float idade, float y, float x, CallbackInfo c) {
		if (e instanceof AbstractClientPlayerEntity p) Postura.posa(p, (PlayerEntityModel<?>) (Object) this, anda, idade);
	}
}
