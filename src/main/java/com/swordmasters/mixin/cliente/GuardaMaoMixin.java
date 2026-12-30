package com.swordmasters.mixin.cliente;

import com.swordmasters.cliente.GuardaCliente;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** A espada ou o machado do jogo atravessado na frente dos olhos enquanto a guarda está erguida. */
@Mixin(HeldItemRenderer.class)
public abstract class GuardaMaoMixin {
	@Inject(method = "renderFirstPersonItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/item/HeldItemRenderer;renderItem(Lnet/minecraft/entity/LivingEntity;Lnet/minecraft/item/ItemStack;Lnet/minecraft/client/render/model/json/ModelTransformationMode;ZLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V"))
	private void swordmasters$guarda(AbstractClientPlayerEntity p, float delta, float pitch, Hand mao, float golpe, ItemStack s, float equipa, MatrixStack m, VertexConsumerProvider v, int luz, CallbackInfo c) {
		if (mao == Hand.MAIN_HAND) GuardaCliente.cruzar(p, s, delta, p.getMainArm() == Arm.LEFT ? -1 : 1, m);
	}
}
