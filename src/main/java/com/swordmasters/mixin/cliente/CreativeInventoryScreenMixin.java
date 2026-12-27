package com.swordmasters.mixin.cliente;

import com.swordmasters.equipamento.ArtefatoSlot;
import net.minecraft.client.gui.screen.ingame.CreativeInventoryScreen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemGroup;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** O inventário do criativo arruma os espaços do próprio jeito e empilharia os nossos na barra: aqui eles ficam de fora. */
@Mixin(CreativeInventoryScreen.class)
public abstract class CreativeInventoryScreenMixin extends HandledScreen<CreativeInventoryScreen.CreativeScreenHandler> {
	protected CreativeInventoryScreenMixin(CreativeInventoryScreen.CreativeScreenHandler h, PlayerInventory i, Text t) {
		super(h, i, t);
	}

	@Inject(method = "setSelectedTab", at = @At("TAIL"))
	private void swordmasters$semArtefatos(ItemGroup g, CallbackInfo ci) {
		if (g.getType() != ItemGroup.Type.INVENTORY || client == null || client.player == null) return;
		var l = client.player.playerScreenHandler.slots;
		for (int i = Math.min(l.size(), handler.slots.size()) - 1; i >= 0; i--) if (l.get(i) instanceof ArtefatoSlot) handler.slots.remove(i);
	}
}
