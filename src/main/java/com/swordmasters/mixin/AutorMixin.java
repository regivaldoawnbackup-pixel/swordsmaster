package com.swordmasters.mixin;

import com.swordmasters.vila.Guerra;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Marca o dono do poder enquanto o item é usado ou acerta alguém. */
@Mixin(ItemStack.class)
public class AutorMixin {
	@Inject(method = "use", at = @At("HEAD"))
	private void comeca(World m, PlayerEntity p, Hand h, CallbackInfoReturnable<TypedActionResult<ItemStack>> c) {
		if (!m.isClient) Guerra.autor = p;
	}

	@Inject(method = "use", at = @At("RETURN"))
	private void acaba(World m, PlayerEntity p, Hand h, CallbackInfoReturnable<TypedActionResult<ItemStack>> c) {
		if (!m.isClient) Guerra.autor = null;
	}

	@Inject(method = "postHit", at = @At("HEAD"))
	private void bate(LivingEntity alvo, PlayerEntity p, CallbackInfoReturnable<Boolean> c) {
		if (!p.getWorld().isClient) Guerra.autor = p;
	}

	@Inject(method = "postHit", at = @At("RETURN"))
	private void bateu(LivingEntity alvo, PlayerEntity p, CallbackInfoReturnable<Boolean> c) {
		if (!p.getWorld().isClient) Guerra.autor = null;
	}
}
