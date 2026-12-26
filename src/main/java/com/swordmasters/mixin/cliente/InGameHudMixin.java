package com.swordmasters.mixin.cliente;

import com.swordmasters.cliente.Hud;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
public abstract class InGameHudMixin {
	@Inject(method = "renderHealthBar", at = @At("HEAD"), cancellable = true)
	private void swordmasters$barraDeVida(DrawContext c, PlayerEntity p, int x, int y, int linhas, int regenera, float max, int antes, int vida, int absorcao, boolean pisca, CallbackInfo ci) {
		if (!Hud.trocaCoracoes()) return;
		Hud.vida(c, p, x, y);
		ci.cancel();
	}

	/** Sem fileiras de corações, a armadura fica logo acima da barra. */
	@ModifyVariable(method = "renderArmor", at = @At("HEAD"), argsOnly = true, ordinal = 1)
	private static int swordmasters$armadura(int fileiras) {
		return Hud.trocaCoracoes() ? 1 : fileiras;
	}
}
