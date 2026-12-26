package com.swordmasters.mixin.cliente;

import com.swordmasters.monstro.DragaoAlado;
import net.minecraft.client.render.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(Camera.class)
public abstract class CameraMixin {
	/** Montado no dragão, a câmera fica mais longe para caber as asas. */
	@ModifyVariable(method = "clipToSpace", at = @At("HEAD"), argsOnly = true)
	private float swordmasters$longe(float d) {
		var e = ((Camera) (Object) this).getFocusedEntity();
		return e != null && e.getVehicle() instanceof DragaoAlado ? d * 2.2f : d;
	}
}
