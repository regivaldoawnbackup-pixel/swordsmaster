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
	}
}
