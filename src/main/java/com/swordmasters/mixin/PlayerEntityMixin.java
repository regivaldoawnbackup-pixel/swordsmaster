package com.swordmasters.mixin;

import com.swordmasters.Combate;
import com.swordmasters.equipamento.ArtefatosInventory;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventories;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.sound.SoundEvent;
import net.minecraft.world.GameRules;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerEntity.class)
public abstract class PlayerEntityMixin implements ArtefatosInventory.Dono {
	@Unique
	private static final String SALVO = "swordmasters_artefatos";
	/** Criado no primeiro uso: o inventário do jogador é montado antes dos campos do mixin. */
	@Unique
	private ArtefatosInventory swordmasters$bolsa;

	@Override
	public ArtefatosInventory swordmasters$artefatos() {
		if (swordmasters$bolsa == null) swordmasters$bolsa = new ArtefatosInventory();
		return swordmasters$bolsa;
	}

	@ModifyVariable(method = "damage", at = @At("HEAD"), argsOnly = true)
	private float swordmasters$ajustarDano(float dano, DamageSource fonte) {
		return Combate.ajustarDano((PlayerEntity) (Object) this, fonte, dano);
	}

	/** O jogo solta um coração preto para cada dois pontos de dano: com armas fortes eram milhares por golpe. */
	@org.spongepowered.asm.mixin.injection.ModifyArg(method = "attack", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/world/ServerWorld;spawnParticles(Lnet/minecraft/particle/ParticleEffect;DDDIDDDD)I"), index = 4)
	private int swordmasters$coracoes(int quantos) {
		return Math.min(quantos, 3);
	}

	/** Com uma arma do mod, os golpes têm o som dela. */
	@org.spongepowered.asm.mixin.injection.ModifyArg(method = "attack", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;playSound(Lnet/minecraft/entity/player/PlayerEntity;DDDLnet/minecraft/sound/SoundEvent;Lnet/minecraft/sound/SoundCategory;FF)V"), index = 4)
	private SoundEvent swordmasters$somDoGolpe(SoundEvent s) {
		return com.swordmasters.Sons.golpe(((PlayerEntity) (Object) this).getMainHandStack().getItem(), s);
	}

	/** Atordoado não anda nem pula; vale nos dois lados, então a tela acompanha sem tranco. */
	@Inject(method = "isImmobile", at = @At("HEAD"), cancellable = true)
	private void swordmasters$tonto(org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<Boolean> r) {
		if (com.swordmasters.Atordoar.tonto((PlayerEntity) (Object) this)) r.setReturnValue(true);
	}

	@Inject(method = "writeCustomDataToNbt", at = @At("TAIL"))
	private void swordmasters$gravar(NbtCompound n, CallbackInfo ci) {
		NbtCompound b = new NbtCompound();
		Inventories.writeNbt(b, swordmasters$artefatos().tudo(), ((PlayerEntity) (Object) this).getRegistryManager());
		n.put(SALVO, b);
	}

	@Inject(method = "readCustomDataFromNbt", at = @At("TAIL"))
	private void swordmasters$ler(NbtCompound n, CallbackInfo ci) {
		var l = net.minecraft.util.collection.DefaultedList.ofSize(64, net.minecraft.item.ItemStack.EMPTY);
		Inventories.readNbt(n.getCompound(SALVO), l, ((PlayerEntity) (Object) this).getRegistryManager());
		swordmasters$artefatos().carregar(l);
	}

	/** Cai junto com o resto do inventário. */
	@Inject(method = "dropInventory", at = @At("TAIL"))
	private void swordmasters$soltar(CallbackInfo ci) {
		PlayerEntity p = (PlayerEntity) (Object) this;
		if (!p.getWorld().getGameRules().getBoolean(GameRules.KEEP_INVENTORY)) swordmasters$artefatos().soltarTudo(p);
	}
}
