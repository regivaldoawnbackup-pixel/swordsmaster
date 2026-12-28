package com.swordmasters.raridade;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.List;

/** Minério bruto, barra, gema ou pedra elemental: a dica diz de onde vem. */
public class ItemRaro extends Item {
	private final String onde;

	ItemRaro(String nome, Raridade r) {
		super(ajustes(r));
		onde = "swordmasters.item." + (nome.startsWith("pedra_") ? nome.substring(0, nome.length() - 2) : nome) + ".onde";
	}

	private static Settings ajustes(Raridade r) {
		Settings s = new Settings();
		if (r.numero() >= 5) s.fireproof();
		if (r == Raridade.MITICO) s.component(DataComponentTypes.ENCHANTMENT_GLINT_OVERRIDE, true);
		return s;
	}

	@Override
	public void appendTooltip(ItemStack s, TooltipContext c, List<Text> l, TooltipType t) {
		l.add(Text.translatable(onde).formatted(Formatting.GRAY));
	}
}
