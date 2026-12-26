package com.swordmasters.mixin;

import com.swordmasters.Combate;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(PlayerEntity.class)
public abstract class PlayerEntityMixin {
	@ModifyVariable(method = "damage", at = @At("HEAD"), argsOnly = true)
	private float swordmasters$ajustarDano(float dano, DamageSource fonte) {
		return Combate.ajustarDano((PlayerEntity) (Object) this, fonte, dano);
	}
}
