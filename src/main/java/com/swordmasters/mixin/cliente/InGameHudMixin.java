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

	@org.spongepowered.asm.mixin.Shadow
	private net.minecraft.text.Text title;
	@org.spongepowered.asm.mixin.Shadow
	private net.minecraft.text.Text subtitle;

	/** Títulos e legendas compridos encolhem até caber na tela. */
	@org.spongepowered.asm.mixin.injection.Redirect(method = "renderTitleAndSubtitle", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/util/math/MatrixStack;scale(FFF)V"))
	private void swordmasters$cabeNaTela(net.minecraft.client.util.math.MatrixStack p, float x, float y, float z) {
		var mc = net.minecraft.client.MinecraftClient.getInstance();
		net.minecraft.text.Text t = x > 3 ? title : subtitle;
		float n = t == null ? x : Math.min(x, (mc.getWindow().getScaledWidth() - 24f) / Math.max(1, mc.textRenderer.getWidth(t)));
		p.scale(n, n, n);
	}

	/** O dragão não se machuca: sem corações de montaria. */
	@Inject(method = "getRiddenEntity", at = @At("RETURN"), cancellable = true)
	private void swordmasters$semCoracoes(org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<net.minecraft.entity.LivingEntity> r) {
		if (r.getReturnValue() instanceof com.swordmasters.monstro.DragaoAlado || r.getReturnValue() instanceof com.swordmasters.monstro.Montaria) r.setReturnValue(null);
	}
}
