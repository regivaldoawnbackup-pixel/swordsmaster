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

/** Mochila: o botão direito abre os espaços. */
public class MochilaItem extends Item {
	private static final int MOSTRA = 5;
	public final int nivel;

	MochilaItem(int nivel) {
		super(ajustes(nivel));
		this.nivel = nivel;
	}

	private static Settings ajustes(int n) {
		Settings s = new Settings().maxCount(1).rarity(n == 4 ? Rarity.EPIC : n == 3 ? Rarity.RARE : Rarity.UNCOMMON).component(DataComponentTypes.CONTAINER, ContainerComponent.DEFAULT);
		return n == 4 ? s.fireproof() : s; // a de netherite não queima
	}

	public int tamanho() {
		return Mochilas.TAMANHO[nivel - 1];
	}

	public static ContainerComponent dentro(ItemStack s) {
		return s.getOrDefault(DataComponentTypes.CONTAINER, ContainerComponent.DEFAULT);
	}

	@Override
	public TypedActionResult<ItemStack> use(World m, PlayerEntity p, Hand h) {
		ItemStack s = p.getStackInHand(h);
		if (!m.isClient) Mochilas.abrir(p, h == Hand.MAIN_HAND ? p.getInventory().selectedSlot : 40);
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
		List<ItemStack> tem = dentro(s).streamNonEmpty().toList();
		l.add(Text.translatable("swordmasters.mochila.espacos", tem.size(), tamanho()).formatted(Formatting.GRAY));
		for (int i = 0; i < Math.min(MOSTRA, tem.size()); i++) l.add(tem.get(i).getName().copy().append(" x" + tem.get(i).getCount()).formatted(Formatting.DARK_GRAY));
		if (tem.size() > MOSTRA) l.add(Text.translatable("swordmasters.mochila.mais", tem.size() - MOSTRA).formatted(Formatting.DARK_GRAY));
		if (nivel < 4) l.add(Text.translatable("swordmasters.mochila.melhora." + nivel).formatted(Formatting.DARK_AQUA));
	}
}
