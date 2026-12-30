package com.swordmasters.mixin.cliente;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.BackgroundRenderer;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Com Visão Noturna o jogo clareia a cor da névoa até o máximo: no Nether o vermelho escuro vira um vermelho vivo que tapa tudo.
 * Muita arma e artefato do mod dá esse efeito, então lá a névoa fica na cor dela; os blocos continuam claros.
 */
@Mixin(BackgroundRenderer.class)
public class NevoaNetherMixin {
	@ModifyExpressionValue(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/GameRenderer;getNightVisionStrength(Lnet/minecraft/entity/LivingEntity;F)F"))
	private static float swordmasters$semClarao(float forca) {
		var m = MinecraftClient.getInstance().world;
		return m != null && m.getRegistryKey() == World.NETHER ? 0 : forca;
	}
}
