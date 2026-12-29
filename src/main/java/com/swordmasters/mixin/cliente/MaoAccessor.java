package com.swordmasters.mixin.cliente;

import net.minecraft.client.render.item.HeldItemRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Quanto a mão principal está erguida, para a espada não sumir da tela depois de cada golpe. */
@Mixin(HeldItemRenderer.class)
public interface MaoAccessor {
	@Accessor("prevEquipProgressMainHand")
	float swordmasters$antes();

	@Accessor("equipProgressMainHand")
	float swordmasters$agora();
}
