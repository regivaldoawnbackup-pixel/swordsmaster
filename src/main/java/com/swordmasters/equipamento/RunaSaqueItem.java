package com.swordmasters.equipamento;

import com.swordmasters.Util;
import net.minecraft.enchantment.EnchantmentLevelEntry;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.EnchantedBookItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Rarity;

/** As Runas de Saque saíram na 4.9: quem ainda tem uma recebe o livro de Pilhagem do mesmo nível. */
public class RunaSaqueItem extends Item {
	private final int nivel;

	public RunaSaqueItem(int nivel) {
		super(new Item.Settings().maxCount(16).rarity(Rarity.EPIC));
		this.nivel = nivel;
	}

	/** A cada segundo. */
	public static void cuidar(PlayerEntity p) {
		if (!p.isAlive() || p.isSpectator()) return;
		var inv = p.getInventory();
		for (int i = 0; i < inv.size(); i++) {
			if (!(inv.getStack(i).getItem() instanceof RunaSaqueItem r)) continue;
			int n = inv.getStack(i).getCount();
			var pilhagem = p.getWorld().getRegistryManager().get(RegistryKeys.ENCHANTMENT).getEntry(Enchantments.LOOTING).orElseThrow();
			inv.setStack(i, ItemStack.EMPTY);
			for (int k = 0; k < n; k++) inv.offerOrDrop(EnchantedBookItem.forEnchantment(new EnchantmentLevelEntry(pilhagem, r.nivel)));
			Util.avisar(p, "runa_livro", r.nivel == 4 ? "IV" : "V");
		}
	}
}
