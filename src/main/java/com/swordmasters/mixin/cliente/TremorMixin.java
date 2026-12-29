package com.swordmasters.mixin.cliente;

import com.swordmasters.cliente.GolpesCliente;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.entity.Entity;
import net.minecraft.world.BlockView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Os golpes pesados sacodem a câmera; segue a opção "balanço ao levar dano" do jogo, que pode desligar. */
@Mixin(Camera.class)
public abstract class TremorMixin {
	@Shadow
	private float yaw;
	@Shadow
	private float pitch;

	@Shadow
	protected abstract void setRotation(float yaw, float pitch);

	@Inject(method = "update", at = @At("TAIL"))
	private void swordmasters$tremor(BlockView m, Entity e, boolean terceira, boolean invertida, float delta, CallbackInfo c) {
		float r = com.swordmasters.cliente.RolamentoCliente.mergulho(e, delta);
		if (r > 0 && !terceira) setRotation(yaw, pitch + r * 9);
		float f = GolpesCliente.tremor(delta) * MinecraftClient.getInstance().options.getDamageTiltStrength().getValue().floatValue();
		if (f <= 0) return;
		float t = (e.age + delta) * 2.4f;
		setRotation(yaw + (float) Math.sin(t * 1.3) * f * 1.1f, pitch + (float) Math.sin(t * 1.7 + 1) * f * 0.9f);
	}
}
