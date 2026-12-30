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
	/** Para o número na tela: quanto o golpe tirou depois da armadura, e o que houve de especial. */
	@org.spongepowered.asm.mixin.Unique
	private float swordmasters$tirou;
	@org.spongepowered.asm.mixin.Unique
	private int swordmasters$tipo;

	@Inject(method = "modifyAppliedDamage", at = @At("RETURN"))
	private void swordmasters$medir(DamageSource fonte, float dano, CallbackInfoReturnable<Float> r) {
		if (((LivingEntity) (Object) this).getWorld().isClient) return;
		swordmasters$tirou = r.getReturnValueF();
		swordmasters$tipo = com.swordmasters.Numeros.tipo;
		com.swordmasters.Numeros.tipo = 0;
	}

	@Inject(method = "damage", at = @At("RETURN"))
	private void swordmasters$contar(DamageSource fonte, float dano, CallbackInfoReturnable<Boolean> r) {
		com.swordmasters.Numeros.tipo = 0;
		if (swordmasters$tirou <= 0) return;
		float n = swordmasters$tirou;
		swordmasters$tirou = 0;
		com.swordmasters.Numeros.mandar((LivingEntity) (Object) this, fonte, n, swordmasters$tipo);
	}

	@ModifyVariable(method = "damage", at = @At("HEAD"), argsOnly = true)
	private float swordmasters$danoCausado(float dano, DamageSource fonte) {
		dano = Niveis.danoCausado((LivingEntity) (Object) this, fonte, dano);
		return (Object) this instanceof com.swordmasters.monstro.Monstro c && (c.especie.chefe() || c.ritmada()) && !c.getWorld().isClient ? c.amaciar(dano, fonte) : dano;
	}

	@Inject(method = "damage", at = @At("HEAD"), cancellable = true)
	private void swordmasters$tontoNaoFere(DamageSource fonte, float dano, CallbackInfoReturnable<Boolean> r) {
		if (!((LivingEntity) (Object) this).getWorld().isClient && com.swordmasters.Atordoar.semForca(fonte)) r.setReturnValue(false);
	}

	/** Atordoado não anda, não mira e não ataca. */
	@Inject(method = "isImmobile", at = @At("RETURN"), cancellable = true)
	private void swordmasters$tonto(CallbackInfoReturnable<Boolean> r) {
		if (!r.getReturnValueZ() && (Object) this instanceof net.minecraft.entity.mob.MobEntity b && com.swordmasters.Atordoar.tonto(b)) r.setReturnValue(true);
	}

	/** O atributo Cura: tudo o que cura o jogador rende mais. */
	@ModifyVariable(method = "heal", at = @At("HEAD"), argsOnly = true)
	private float swordmasters$cura(float n) {
		return (Object) this instanceof net.minecraft.entity.player.PlayerEntity p && !p.getWorld().isClient ? n * (1 + Niveis.de(p).rende(com.swordmasters.nivel.Hab.CURA) / 100) * com.swordmasters.mundo.Coliseu.cura(p) : n;
	}

	/** Última conta do dano, depois da armadura. */
	@Inject(method = "modifyAppliedDamage", at = @At("RETURN"), cancellable = true)
	private void swordmasters$pisoDoChefe(DamageSource fonte, float dano, CallbackInfoReturnable<Float> r) {
		if ((Object) this instanceof net.minecraft.entity.player.PlayerEntity p && !p.getWorld().isClient && r.getReturnValueF() > 0 && fonte.getAttacker() instanceof com.swordmasters.monstro.Monstro c && c.especie.chefe())
			r.setReturnValue(com.swordmasters.nivel.Dificuldade.piso(p, c, r.getReturnValueF()));
		if ((Object) this instanceof net.minecraft.entity.player.PlayerEntity p && !p.getWorld().isClient && fonte.getAttacker() instanceof com.swordmasters.monstro.Campeao c) r.setReturnValue(c.fere(p));
	}

	/** Os golens de ferro não estranham guardas, soldados nem companheiros. */
	@Inject(method = "canTarget(Lnet/minecraft/entity/LivingEntity;)Z", at = @At("HEAD"), cancellable = true)
	private void swordmasters$golem(LivingEntity alvo, CallbackInfoReturnable<Boolean> r) {
		if (alvo instanceof com.swordmasters.monstro.Soldado && (Object) this instanceof net.minecraft.entity.passive.GolemEntity) r.setReturnValue(false);
		if (com.swordmasters.classe.Prova.ehEco(alvo)) r.setReturnValue(false); // a prova é só do jogador
	}

	/** O escudo elemental tem a própria conta, no Arsenal. */
	@Inject(method = "blockedByShield", at = @At("HEAD"), cancellable = true)
	private void swordmasters$escudo(DamageSource fonte, CallbackInfoReturnable<Boolean> r) {
		if (((LivingEntity) (Object) this).getActiveItem().getItem() instanceof EscudoItem) r.setReturnValue(false);
	}
}
