package com.swordmasters.mochila;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ContainerComponent;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsage;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.Rarity;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

import java.util.List;

/** Mochila antiga: já não se fabrica, e devolve o que guardava. */
public class MochilaItem extends Item {
	public final int nivel;

	MochilaItem(int nivel) {
		super(ajustes(nivel));
		this.nivel = nivel;
	}

	private static Settings ajustes(int n) {
		Settings s = new Settings().maxCount(1).rarity(n == 4 ? Rarity.EPIC : n == 3 ? Rarity.RARE : Rarity.UNCOMMON).component(DataComponentTypes.CONTAINER, ContainerComponent.DEFAULT);
		return n == 4 ? s.fireproof() : s; // a de netherite não queima
	}

	public static ContainerComponent dentro(ItemStack s) {
		return s.getOrDefault(DataComponentTypes.CONTAINER, ContainerComponent.DEFAULT);
	}

	@Override
	public TypedActionResult<ItemStack> use(World m, PlayerEntity p, Hand h) {
		ItemStack s = p.getStackInHand(h);
		if (!m.isClient) Mochilas.soltar(p, s);
		return TypedActionResult.success(s, m.isClient);
	}

	/** Uma mochila não cabe em outra, nem em caixas de shulker. */
	@Override
	public boolean canBeNested() {
		return false;
	}

	/** Se o item for destruído, o que estava dentro cai no chão. */
	@Override
	public void onItemEntityDestroyed(ItemEntity e) {
		ContainerComponent c = e.getStack().get(DataComponentTypes.CONTAINER);
		if (c == null) return;
		e.getStack().set(DataComponentTypes.CONTAINER, ContainerComponent.DEFAULT);
		ItemUsage.spawnItemContents(e, c.iterateNonEmptyCopy());
	}

	@Override
	public void appendTooltip(ItemStack s, TooltipContext c, List<Text> l, TooltipType t) {
		l.add(Text.translatable("swordmasters.mochila.velha").formatted(Formatting.GRAY));
	}
}
