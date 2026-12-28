package com.swordmasters.mixin;

import com.swordmasters.equipamento.Encantos;
import net.minecraft.enchantment.Enchantment;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Pilhagem e Fortuna vão até o V: na mesa, na bigorna, nos baús e com os bibliotecários. */
@Mixin(Enchantment.class)
public class EncantamentoMixin {
	@Inject(method = "getMaxLevel", at = @At("RETURN"), cancellable = true)
	private void swordmasters$ateCinco(CallbackInfoReturnable<Integer> r) {
		if (r.getReturnValue() == 3 && Encantos.vaiAteCinco((Enchantment) (Object) this)) r.setReturnValue(5);
	}
}
