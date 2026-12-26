package com.swordmasters.equipamento;

import com.swordmasters.Barra;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.Rarity;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

import java.util.List;

/** Leva o Pilhagem da arma além do III, que é o limite da mesa de encantamentos. */
public class RunaSaqueItem extends Item {
	private final int nivel;

	public RunaSaqueItem(int nivel) {
		super(new Item.Settings().maxCount(16).rarity(Rarity.EPIC).component(DataComponentTypes.ENCHANTMENT_GLINT_OVERRIDE, true));
		this.nivel = nivel;
	}

	@Override
	public TypedActionResult<ItemStack> use(World m, PlayerEntity p, Hand h) {
		ItemStack runa = p.getStackInHand(h);
		if (m.isClient) return TypedActionResult.success(runa, true);
		var pilhagem = m.getRegistryManager().get(RegistryKeys.ENCHANTMENT).getEntry(Enchantments.LOOTING).orElseThrow();
		for (int i = 0; i < p.getInventory().size(); i++) {
			ItemStack s = p.getInventory().getStack(i);
			if (s.isEmpty() || EnchantmentHelper.getLevel(pilhagem, s) != nivel - 1) continue;
			EnchantmentHelper.apply(s, b -> b.set(pilhagem, nivel));
			runa.decrementUnlessCreative(1, p);
			m.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.ENTITY_PLAYER_LEVELUP, SoundCategory.PLAYERS, 1, 1);
			Barra.avisar(p, Text.translatable("swordmasters.aviso.runa", nivel == 4 ? "IV" : "V", s.getName()));
			return TypedActionResult.success(runa, false);
		}
		Barra.avisar(p, Text.translatable("swordmasters.aviso.runa_falta", nivel == 4 ? "III" : "IV"));
		return TypedActionResult.fail(runa);
	}

	@Override
	public void appendTooltip(ItemStack s, TooltipContext c, List<Text> l, net.minecraft.item.tooltip.TooltipType t) {
		l.add(Text.translatable("swordmasters.dica.runa", nivel == 4 ? "III" : "IV", nivel == 4 ? "IV" : "V").formatted(Formatting.GRAY));
	}
}
