package com.swordmasters.mixin.cliente;

import com.swordmasters.cliente.RolamentoCliente;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** O corpo inteiro vira no rolamento. */
@Mixin(PlayerEntityRenderer.class)
public abstract class CambalhotaMixin {
	@Inject(method = "setupTransforms(Lnet/minecraft/client/network/AbstractClientPlayerEntity;Lnet/minecraft/client/util/math/MatrixStack;FFFF)V", at = @At("TAIL"))
	private void swordmasters$cambalhota(AbstractClientPlayerEntity e, MatrixStack p, float idade, float corpo, float delta, float escala, CallbackInfo c) {
		com.swordmasters.cliente.Corpo.calcula(e, p, idade, corpo, delta);
		RolamentoCliente.girar(e, p, corpo, delta);
	}
}
