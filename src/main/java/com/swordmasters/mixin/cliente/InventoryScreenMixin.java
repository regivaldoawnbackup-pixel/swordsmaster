package com.swordmasters.mixin.cliente;

import com.swordmasters.cliente.AbaArtefatos;
import com.swordmasters.equipamento.ArtefatoSlot;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.gui.screen.recipebook.RecipeBookWidget;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.screen.PlayerScreenHandler;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** A aba de artefatos, à esquerda da armadura. */
@Mixin(InventoryScreen.class)
public abstract class InventoryScreenMixin extends HandledScreen<PlayerScreenHandler> {
	@Shadow
	@Final
	private RecipeBookWidget recipeBook;

	protected InventoryScreenMixin(PlayerScreenHandler h, PlayerInventory i, Text t) {
		super(h, i, t);
	}

	@Inject(method = "drawBackground", at = @At("TAIL"))
	private void swordmasters$aba(DrawContext c, float delta, int mx, int my, CallbackInfo ci) {
		ArtefatoSlot.escondido = recipeBook.isOpen() || x < -ArtefatoSlot.X;
		if (!ArtefatoSlot.escondido) AbaArtefatos.desenhar(c, handler, x + ArtefatoSlot.X, y);
	}

	/** Clicar na aba não joga o item fora. */
	@Inject(method = "isClickOutsideBounds", at = @At("HEAD"), cancellable = true)
	private void swordmasters$dentro(double mx, double my, int esq, int topo, int botao, CallbackInfoReturnable<Boolean> r) {
		if (!ArtefatoSlot.escondido && mx >= esq + ArtefatoSlot.X && mx < esq && my >= topo && my < topo + ArtefatoSlot.ALTURA) r.setReturnValue(false);
	}
}
