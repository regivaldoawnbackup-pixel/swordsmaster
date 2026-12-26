package com.swordmasters.mixin;

import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(LivingEntity.class)
public interface PuloAccessor {
	@Accessor("jumping")
	boolean swordmasters$pulando();
}
