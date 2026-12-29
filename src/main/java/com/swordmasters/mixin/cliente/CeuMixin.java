package com.swordmasters.mixin.cliente;

import com.swordmasters.cliente.Estado;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Céu da Lua de Sangue. */
@Mixin(ClientWorld.class)
public class CeuMixin {
	@Inject(method = "getSkyColor", at = @At("RETURN"), cancellable = true)
	private void swordmasters$ceu(Vec3d camera, float delta, CallbackInfoReturnable<Vec3d> r) {
		float l = Estado.lua();
		if (l > 0 && ((World) (Object) this).getRegistryKey() == World.OVERWORLD) r.setReturnValue(r.getReturnValue().lerp(new Vec3d(0.34, 0.02, 0.03), l * 0.9));
		float e = Estado.eclipse();
		if (e > 0 && ((World) (Object) this).getRegistryKey() == World.OVERWORLD) r.setReturnValue(r.getReturnValue().lerp(new Vec3d(0.05, 0.03, 0.12), e * 0.93));
	}

	/** De dia, no Eclipse, o mundo fica na penumbra. */
	@Inject(method = "getSkyBrightness", at = @At("RETURN"), cancellable = true)
	private void swordmasters$penumbra(float delta, CallbackInfoReturnable<Float> r) {
		float e = Estado.eclipse();
		if (e > 0 && ((World) (Object) this).getRegistryKey() == World.OVERWORLD) r.setReturnValue(Math.min(r.getReturnValue(), 1 - e * 0.62f));
	}

	/** E as estrelas aparecem. */
	@Inject(method = "method_23787", at = @At("RETURN"), cancellable = true, require = 0)
	private void swordmasters$estrelas(float delta, CallbackInfoReturnable<Float> r) {
		float e = Estado.eclipse();
		if (e > 0 && ((World) (Object) this).getRegistryKey() == World.OVERWORLD) r.setReturnValue(Math.max(r.getReturnValue(), e * 0.45f));
	}
}
