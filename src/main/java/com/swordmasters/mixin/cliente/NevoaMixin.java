package com.swordmasters.mixin.cliente;

import com.swordmasters.cliente.Estado;
import net.minecraft.client.render.DimensionEffects;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Névoa da Lua de Sangue. */
@Mixin(DimensionEffects.Overworld.class)
public class NevoaMixin {
	@Inject(method = "adjustFogColor", at = @At("RETURN"), cancellable = true)
	private void swordmasters$nevoa(Vec3d cor, float sol, CallbackInfoReturnable<Vec3d> r) {
		float l = Estado.lua();
		if (l > 0) r.setReturnValue(r.getReturnValue().lerp(new Vec3d(0.42, 0.04, 0.05), l * 0.85));
		float e = Estado.eclipse();
		if (e > 0) r.setReturnValue(r.getReturnValue().lerp(new Vec3d(0.16, 0.10, 0.24), e * 0.88));
	}
}
