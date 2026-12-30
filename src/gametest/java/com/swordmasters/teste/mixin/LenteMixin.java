package com.swordmasters.teste.mixin;

import com.swordmasters.teste.Filme;
import net.minecraft.client.render.Camera;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.BlockView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** A câmera do filme, livre do jogador. */
@Mixin(value = Camera.class, priority = 2000)
public abstract class LenteMixin {
	@Shadow
	protected abstract void setRotation(float yaw, float pitch);

	@Shadow
	protected abstract void setPos(Vec3d p);

	@Inject(method = "update", at = @At("TAIL"))
	private void filma(BlockView m, Entity e, boolean terceira, boolean invertida, float delta, CallbackInfo c) {
		Vec3d[] v = Filme.olhar();
		if (v == null) return;
		Vec3d d = v[1].subtract(v[0]);
		float f = Filme.tremor(delta), t = (e.age + delta) * 2.4f;
		setPos(v[0]);
		setRotation((float) Math.toDegrees(Math.atan2(-d.x, d.z)) + (float) Math.sin(t * 1.3) * f, (float) -Math.toDegrees(Math.atan2(d.y, Math.hypot(d.x, d.z))) + (float) Math.sin(t * 1.7 + 1) * f * 0.8f);
	}
}
