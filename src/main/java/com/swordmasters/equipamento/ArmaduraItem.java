package com.swordmasters.equipamento;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ArmorMaterial;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Rarity;

import java.util.List;

/** Peça elemental (níveis 1 a 5) ou peça do traje de uma classe. */
public class ArmaduraItem extends ArmorItem {
	public final String grupo;
	public final int nivel;
	public final boolean traje;
	public final String malha;
	public final String textura;

	public ArmaduraItem(RegistryEntry<ArmorMaterial> material, Type lugar, String grupo, int nivel, boolean traje, int durabilidade, Rarity raridade, String malha, String textura) {
		super(material, lugar, new Item.Settings().maxDamage(durabilidade).rarity(raridade));
		this.grupo = grupo;
		this.nivel = nivel;
		this.traje = traje;
		this.malha = malha;
		this.textura = textura;
	}

	/** Elemento da fusão gasta na peça, ou vazio. */
	public static String par(ItemStack s) {
		return s.getOrDefault(Equipamentos.PAR, "");
	}

	@Override
	public void appendTooltip(ItemStack s, Item.TooltipContext c, List<Text> l, TooltipType t) {
		if (traje) {
			l.add(tr("traje." + grupo + ".p").formatted(Formatting.GREEN));
			l.add(tr("dica.conjunto", tr("traje." + grupo + ".c")).formatted(Formatting.YELLOW));
			return;
		}
		String par = par(s);
		l.add(tr("bonus." + grupo + ".p." + (nivel - 1)).formatted(Formatting.GREEN));
		if (!par.isEmpty()) l.add(tr("dica.fusao", tr("elemento." + par), tr("bonus." + par + ".mp." + (nivel - 1))).formatted(Formatting.LIGHT_PURPLE));
		l.add(tr("dica.conjunto", tr("bonus." + grupo + ".c." + (nivel - 1))).formatted(Formatting.YELLOW));
		if (!par.isEmpty() && nivel >= 3) l.add(tr("bonus." + par + ".mc." + (nivel - 1)).formatted(Formatting.LIGHT_PURPLE));
	}

	static net.minecraft.text.MutableText tr(String k, Object... a) {
		return Text.translatable("swordmasters." + k, a);
	}
}
