package com.swordmasters.mixin;

import net.minecraft.entity.attribute.ClampedEntityAttribute;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

/** O jogo corta a vida máxima em 1024; aqui ela pode passar disso. */
@Mixin(ClampedEntityAttribute.class)
public interface LimiteAccessor {
	@Mutable
	@Accessor("maxValue")
	void swordmasters$maximo(double v);
}
