package com.swordmasters.mixin;

import com.swordmasters.equipamento.ArtefatoSlot;
import com.swordmasters.equipamento.ArtefatosInventory;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.PlayerScreenHandler;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.screen.slot.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Junta os espaços de artefato ao inventário comum. */
@Mixin(PlayerScreenHandler.class)
public abstract class PlayerScreenHandlerMixin extends ScreenHandler {
	@Unique
	private int swordmasters$primeiro;

	protected PlayerScreenHandlerMixin(ScreenHandlerType<?> t, int id) {
		super(t, id);
	}

	@Inject(method = "<init>", at = @At("TAIL"))
	private void swordmasters$espacos(PlayerInventory inv, boolean servidor, PlayerEntity dono, CallbackInfo ci) {
		swordmasters$primeiro = slots.size();
		ArtefatosInventory b = ArtefatosInventory.de(dono);
		for (int i = 0; i < b.size(); i++) addSlot(new ArtefatoSlot(b, i));
	}

	/** Shift + clique leva o artefato para a aba e traz de volta. */
	@Inject(method = "quickMove", at = @At("HEAD"), cancellable = true)
	private void swordmasters$rapido(PlayerEntity p, int i, CallbackInfoReturnable<ItemStack> r) {
		Slot s = slots.get(i);
		if (!s.hasStack()) return;
		ItemStack q = s.getStack();
		if (s instanceof ArtefatoSlot) {
			ItemStack antes = q.copy();
			if (!insertItem(q, 9, 45, false)) {
				r.setReturnValue(ItemStack.EMPTY);
				return;
			}
			if (q.isEmpty()) s.setStack(ItemStack.EMPTY);
			else s.markDirty();
			r.setReturnValue(antes);
		} else if (i >= 9 && i < 45 && ArtefatosInventory.de(p).guardar(q)) {
			if (q.isEmpty()) s.setStack(ItemStack.EMPTY);
			else s.markDirty();
			r.setReturnValue(ItemStack.EMPTY); // um por vez: não repete o clique
		}
	}
}
