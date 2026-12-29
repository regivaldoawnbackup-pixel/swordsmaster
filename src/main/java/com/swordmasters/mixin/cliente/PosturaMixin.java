package com.swordmasters.mixin.cliente;

import com.swordmasters.cliente.Corpo;
import com.swordmasters.cliente.Dobravel;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.Arm;
import net.minecraft.util.math.RotationAxis;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** O jogador anda, corre, pula e luta com o corpo articulado; o que ele segura acompanha o cotovelo. */
@Mixin(PlayerEntityModel.class)
public abstract class PosturaMixin {
	@Inject(method = "setAngles(Lnet/minecraft/entity/LivingEntity;FFFFF)V", at = @At("HEAD"))
	private void swordmasters$limpa(LivingEntity e, float andou, float anda, float idade, float y, float x, CallbackInfo c) {
		Corpo.limpa((PlayerEntityModel<?>) (Object) this);
	}

	@Inject(method = "setAngles(Lnet/minecraft/entity/LivingEntity;FFFFF)V", at = @At("TAIL"))
	private void swordmasters$posa(LivingEntity e, float andou, float anda, float idade, float y, float x, CallbackInfo c) {
		if (e instanceof AbstractClientPlayerEntity p) Corpo.posa(p, (PlayerEntityModel<?>) (Object) this, idade);
	}

	@Inject(method = "setArmAngle", at = @At("TAIL"))
	private void swordmasters$cotovelo(Arm lado, MatrixStack p, CallbackInfo c) {
		PlayerEntityModel<?> m = (PlayerEntityModel<?>) (Object) this;
		ModelPart b = lado == Arm.LEFT ? m.leftArm : m.rightArm;
		float g = Dobravel.dobra(b), j = Dobravel.junta(b) / 16;
		if (Math.abs(g) < 0.01f) return;
		p.translate(0, j, 0);
		p.multiply(RotationAxis.POSITIVE_X.rotation(g));
		p.translate(0, -j, 0);
	}
}
