package com.swordmasters.lendario;

import com.swordmasters.Elemento;
import com.swordmasters.EspadaItem;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.recipe.Ingredient;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.Rarity;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/** Trindade das Lâminas: três katanas numa só. O botão direito troca; agachado, solta o poder. */
public class TrindadeItem extends EspadaItem {
	public TrindadeItem(Elemento tipo) {
		super(tipo, 4, tipo == Elemento.VENTO ? Elemento.SANGUE : Elemento.VENTO, new Material(0, 137, 25, () -> Ingredient.EMPTY, 9), Rarity.EPIC);
	}

	@Override
	public Set<Elemento> passivas() {
		return EnumSet.of(Elemento.FOGO, Elemento.VENTO, Elemento.SANGUE);
	}

	@Override
	public TypedActionResult<ItemStack> use(World mundo, PlayerEntity p, Hand mao) {
		ItemStack s = p.getStackInHand(mao);
		if (mao != Hand.MAIN_HAND) return TypedActionResult.pass(s);
		if (mundo instanceof ServerWorld m) {
			if (p.isSneaking()) Trindade.poder(p, m, this);
			else Trindade.trocar(p, m, s, this);
		}
		return TypedActionResult.success(p.getStackInHand(mao), mundo.isClient());
	}

	@Override
	public boolean hasGlint(ItemStack s) {
		return true;
	}

	@Override
	public void appendTooltip(ItemStack s, Item.TooltipContext c, List<Text> l, TooltipType t) {
		for (String k : new String[]{"trocar", "poder", "danca", "orbita", "voo"}) l.add(Text.translatable("swordmasters.dica.trindade." + k).formatted(k.equals("danca") ? Formatting.GOLD : Formatting.GRAY));
		super.appendTooltip(s, c, l, t);
	}
}
