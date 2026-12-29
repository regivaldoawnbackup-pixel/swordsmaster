package com.swordmasters.mixin.cliente;

import com.swordmasters.cliente.Fisica;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.ItemEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** As espadas largadas fincam no chão em vez de flutuar girando. */
@Mixin(ItemEntityRenderer.class)
public abstract class ItemEntityRendererMixin {
	@Inject(method = "render(Lnet/minecraft/entity/ItemEntity;FFLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V", at = @At("HEAD"), cancellable = true)
	private void swordmasters$largada(ItemEntity e, float yaw, float delta, MatrixStack p, VertexConsumerProvider v, int luz, CallbackInfo ci) {
		if (Fisica.largada(e, delta, p, v, luz)) ci.cancel();
	}
}
