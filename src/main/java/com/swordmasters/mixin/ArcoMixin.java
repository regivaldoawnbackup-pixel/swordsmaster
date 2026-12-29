package com.swordmasters.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.swordmasters.classe.Porte;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.BowItem;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Hand;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

/** Velocidade de Ataque também vale no arco: puxa em menos tempo, e a flecha do Especialista e da Arqueira sai mais rápida. */
@Mixin(BowItem.class)
public abstract class ArcoMixin {
	@WrapOperation(method = "onStoppedUsing", at = @At(value = "INVOKE", target = "Lnet/minecraft/item/BowItem;getPullProgress(I)F"))
	private float swordmasters$puxa(int ticks, Operation<Float> conta, ItemStack s, World m, LivingEntity quem, int resta) {
		return conta.call(Porte.puxar(quem, ticks));
	}

	@WrapOperation(method = "onStoppedUsing", at = @At(value = "INVOKE", target = "Lnet/minecraft/item/BowItem;shootAll(Lnet/minecraft/server/world/ServerWorld;Lnet/minecraft/entity/LivingEntity;Lnet/minecraft/util/Hand;Lnet/minecraft/item/ItemStack;Ljava/util/List;FFZLnet/minecraft/entity/LivingEntity;)V"))
	private void swordmasters$solta(BowItem arco, ServerWorld m, LivingEntity quem, Hand mao, ItemStack arma, List<ItemStack> flechas, float forca, float desvio, boolean critica, LivingEntity alvo, Operation<Void> solta) {
		solta.call(arco, m, quem, mao, arma, flechas, forca * Porte.solta(quem), desvio, critica, alvo);
	}
}
