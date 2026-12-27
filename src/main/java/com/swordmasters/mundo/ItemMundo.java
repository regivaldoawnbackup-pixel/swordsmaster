package com.swordmasters.mundo;

import com.swordmasters.Dados;
import com.swordmasters.Mana;
import com.swordmasters.SwordMasters;
import com.swordmasters.Util;
import com.swordmasters.nivel.Niveis;
import net.minecraft.component.type.FoodComponent;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.Rarity;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;

/** O que os monstros novos deixam, e a comida e a bebida feitas com isso. */
public class ItemMundo extends Item {
	public static final List<Item> MATERIAIS = new ArrayList<>(), COMIDAS = new ArrayList<>();
	private final String dica;
	private final boolean frasco;

	private ItemMundo(String nome, Settings s, boolean material) {
		super(s);
		dica = "swordmasters.item." + nome + (material ? ".onde" : "");
		frasco = nome.equals("frasco_estrelas");
	}

	public static void registrar() {
		List<String> l = Dados.linhas("materiais21.txt");
		// os quatro últimos são dos chefes
		for (int i = 0; i < l.size(); i++) MATERIAIS.add(por(l.get(i), new Settings().rarity(i >= l.size() - 4 ? Rarity.EPIC : Rarity.UNCOMMON), true));
		COMIDAS.add(por("carne_javali", new Settings().food(new FoodComponent.Builder().nutrition(3).saturationModifier(0.3f).build()), false));
		COMIDAS.add(por("carne_javali_assada", new Settings().food(new FoodComponent.Builder().nutrition(9).saturationModifier(0.9f).statusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 400, 0), 1).build()), false));
		COMIDAS.add(por("ensopado_fungo", new Settings().maxCount(16).food(new FoodComponent.Builder().nutrition(8).saturationModifier(0.8f).usingConvertsTo(Items.BOWL).statusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 200, 1), 1).build()), false));
		COMIDAS.add(por("frasco_estrelas", new Settings().maxCount(16).rarity(Rarity.RARE), false));
	}

	private static Item por(String nome, Settings s, boolean material) {
		return Registry.register(Registries.ITEM, SwordMasters.id(nome), new ItemMundo(nome, s, material));
	}

	@Override
	public TypedActionResult<ItemStack> use(World m, PlayerEntity p, Hand h) {
		if (!frasco) return super.use(m, p, h);
		ItemStack s = p.getStackInHand(h);
		if (m.isClient) return TypedActionResult.success(s, true);
		Mana.somar(p, Niveis.de(p).manaMax());
		Util.efeito(p, StatusEffects.SLOW_FALLING, 60, 0);
		Util.avisar(p, "mana_cheia");
		Util.som((net.minecraft.server.world.ServerWorld) m, "entity.generic.drink", p.getPos(), 1.2, 1);
		s.decrementUnlessCreative(1, p);
		p.getItemCooldownManager().set(this, 20);
		return TypedActionResult.success(s, false);
	}

	@Override
	public void appendTooltip(ItemStack s, TooltipContext c, List<Text> l, TooltipType t) {
		l.add(Text.translatable(dica).formatted(Formatting.GRAY));
	}
}
