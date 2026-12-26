package com.swordmasters.mixin.cliente;

import com.swordmasters.cliente.Arma3D;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemRenderer.class)
public abstract class ItemRendererMixin {
	@Inject(method = "renderItem(Lnet/minecraft/item/ItemStack;Lnet/minecraft/client/render/model/json/ModelTransformationMode;ZLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;IILnet/minecraft/client/render/model/BakedModel;)V", at = @At("HEAD"), cancellable = true)
	private void swordmasters$arma3d(ItemStack s, ModelTransformationMode modo, boolean esquerda, MatrixStack p, VertexConsumerProvider v, int luz, int sobre, BakedModel m, CallbackInfo ci) {
		if (Arma3D.desenhar(s, modo, esquerda, p, v, luz, sobre)) ci.cancel();
	}

	private static final String COM_DONO = "renderItem(Lnet/minecraft/entity/LivingEntity;Lnet/minecraft/item/ItemStack;Lnet/minecraft/client/render/model/json/ModelTransformationMode;ZLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;Lnet/minecraft/world/World;III)V";

	@Inject(method = COM_DONO, at = @At("HEAD"))
	private void swordmasters$quem(LivingEntity e, ItemStack s, ModelTransformationMode modo, boolean esquerda, MatrixStack p, VertexConsumerProvider v, World w, int luz, int sobre, int semente, CallbackInfo ci) {
		Arma3D.quem = e;
	}

	@Inject(method = COM_DONO, at = @At("RETURN"))
	private void swordmasters$ninguem(LivingEntity e, ItemStack s, ModelTransformationMode modo, boolean esquerda, MatrixStack p, VertexConsumerProvider v, World w, int luz, int sobre, int semente, CallbackInfo ci) {
		Arma3D.quem = null;
	}
}
