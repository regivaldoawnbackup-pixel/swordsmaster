package com.swordmasters;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SwordItem;
import net.minecraft.item.ToolMaterials;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.Rarity;

import java.util.ArrayList;
import java.util.List;

public class SwordMasters implements ModInitializer {
	public static final String MOD_ID = "swordmasters";
	private static final List<Item> ESPADAS = new ArrayList<>();

	@Override
	public void onInitialize() {
		for (Elemento elemento : Elemento.values()) {
			ESPADAS.add(registrar(elemento));
		}

		ItemGroup aba = FabricItemGroup.builder()
				.icon(() -> new ItemStack(ESPADAS.get(0)))
				.displayName(Text.translatable("itemGroup.swordmasters"))
				.entries((contexto, itens) -> ESPADAS.forEach(itens::add))
				.build();
		Registry.register(Registries.ITEM_GROUP, id("espadas"), aba);
	}

	private static Item registrar(Elemento elemento) {
		// Dano mostrado no jogo = 1 (base) + 3 (diamante) + danoBase
		Item.Settings config = new Item.Settings()
				.rarity(Rarity.RARE)
				.attributeModifiers(SwordItem.createAttributeModifiers(
						ToolMaterials.DIAMOND, elemento.danoBase, elemento.velocidade));
		return Registry.register(Registries.ITEM, id(elemento.id), new EspadaElemental(elemento, config));
	}

	public static Identifier id(String caminho) {
		return Identifier.of(MOD_ID, caminho);
	}
}
