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
		dano = Niveis.danoCausado((LivingEntity) (Object) this, fonte, dano);
		return (Object) this instanceof com.swordmasters.monstro.Monstro c && c.especie.chefe() && !c.getWorld().isClient ? c.amaciar(dano) : dano;
	}

	/** Última conta do dano, depois da armadura. */
	@Inject(method = "modifyAppliedDamage", at = @At("RETURN"), cancellable = true)
	private void swordmasters$pisoDoChefe(DamageSource fonte, float dano, CallbackInfoReturnable<Float> r) {
		if ((Object) this instanceof net.minecraft.entity.player.PlayerEntity p && !p.getWorld().isClient && r.getReturnValueF() > 0 && fonte.getAttacker() instanceof com.swordmasters.monstro.Monstro c && c.especie.chefe())
			r.setReturnValue(com.swordmasters.nivel.Dificuldade.piso(p, c, r.getReturnValueF()));
	}

	/** Os golens de ferro não estranham guardas, soldados nem companheiros. */
	@Inject(method = "canTarget(Lnet/minecraft/entity/LivingEntity;)Z", at = @At("HEAD"), cancellable = true)
	private void swordmasters$golem(LivingEntity alvo, CallbackInfoReturnable<Boolean> r) {
		if (alvo instanceof com.swordmasters.monstro.Soldado && (Object) this instanceof net.minecraft.entity.passive.GolemEntity) r.setReturnValue(false);
	}

	/** O escudo elemental tem a própria conta, no Arsenal. */
	@Inject(method = "blockedByShield", at = @At("HEAD"), cancellable = true)
	private void swordmasters$escudo(DamageSource fonte, CallbackInfoReturnable<Boolean> r) {
		if (((LivingEntity) (Object) this).getActiveItem().getItem() instanceof EscudoItem) r.setReturnValue(false);
	}
}
