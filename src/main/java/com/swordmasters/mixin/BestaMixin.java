package com.swordmasters.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.swordmasters.classe.Porte;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.CrossbowItem;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** A besta também arma mais rápido com Velocidade de Ataque. */
@Mixin(CrossbowItem.class)
public abstract class BestaMixin {
	@ModifyReturnValue(method = "getPullTime", at = @At("RETURN"))
	private static int swordmasters$puxa(int ticks, ItemStack s, LivingEntity quem) {
		return Math.max(3, Math.round(ticks / Porte.pressa(quem)));
	}
}
