package com.swordmasters.mixin;

import com.swordmasters.classe.EscudoItem;
import com.swordmasters.nivel.Niveis;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
	@ModifyVariable(method = "damage", at = @At("HEAD"), argsOnly = true)
	private float swordmasters$danoCausado(float dano, DamageSource fonte) {
		return Niveis.danoCausado((LivingEntity) (Object) this, fonte, dano);
	}

	/** O escudo elemental tem a própria conta, no Arsenal. */
	@Inject(method = "blockedByShield", at = @At("HEAD"), cancellable = true)
	private void swordmasters$escudo(DamageSource fonte, CallbackInfoReturnable<Boolean> r) {
		if (((LivingEntity) (Object) this).getActiveItem().getItem() instanceof EscudoItem) r.setReturnValue(false);
	}
}
