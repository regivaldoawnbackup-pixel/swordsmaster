package com.swordmasters.mundo;

import com.swordmasters.Dados;
import com.swordmasters.SwordMasters;
import com.swordmasters.Util;
import com.swordmasters.equipamento.Bonus;
import net.minecraft.component.type.FoodComponent;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectCategory;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Rarity;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Comida feita com o que os monstros deixam. O bônus dura enquanto durar o efeito dela, e só vale um prato de cada vez. */
public class PratoItem extends Item {
	public static final List<PratoItem> TODOS = new ArrayList<>();
	public final RegistryEntry<StatusEffect> efeito;
	public final Map<String, Float> bonus;
	public final int segundos;
	private final String nome;

	private PratoItem(String nome, Settings s, Map<String, Float> bonus, int segundos, int cor) {
		super(s);
		this.nome = nome;
		this.bonus = bonus;
		this.segundos = segundos;
		efeito = Registry.registerReference(Registries.STATUS_EFFECT, SwordMasters.id("prato_" + nome), new StatusEffect(StatusEffectCategory.BENEFICIAL, cor) {});
	}

	/** Cada linha: nome, comida, saturação, segundos, se vem na tigela e os bônus. */
	public static void registrar() {
		for (String l : Dados.linhas("pratos.txt")) {
			String[] c = l.split(" ");
			Map<String, Float> b = new HashMap<>();
			for (String x : c[5].split(",")) b.put(x.substring(0, x.indexOf('=')), Float.parseFloat(x.substring(x.indexOf('=') + 1)));
			FoodComponent.Builder f = new FoodComponent.Builder().nutrition(Integer.parseInt(c[1])).saturationModifier(Float.parseFloat(c[2])).alwaysEdible();
			if (c[4].equals("1")) f.usingConvertsTo(Items.BOWL);
			boolean rei = c[0].equals("banquete_rei");
			PratoItem i = new PratoItem(c[0], new Settings().maxCount(16).rarity(rei ? Rarity.EPIC : Rarity.UNCOMMON).food(f.build()), b, Integer.parseInt(c[3]), rei ? 0xFFCF3A : 0xE8A34A);
			TODOS.add(Registry.register(Registries.ITEM, SwordMasters.id(c[0]), i));
		}
	}

	/** O prato que está valendo, ou nulo. */
	public static PratoItem de(LivingEntity p) {
		for (PratoItem i : TODOS) if (p.hasStatusEffect(i.efeito)) return i;
		return null;
	}

	@Override
	public ItemStack finishUsing(ItemStack s, World m, LivingEntity e) {
		if (!m.isClient) {
			for (PratoItem i : TODOS) e.removeStatusEffect(i.efeito);
			e.addStatusEffect(new StatusEffectInstance(efeito, segundos * 20, 0, true, false, true));
			if (e instanceof PlayerEntity p) {
				Bonus.contar(p);
				Util.avisar(p, "prato", getName(), segundos / 60);
			}
		}
		return super.finishUsing(s, m, e);
	}

	@Override
	public void appendTooltip(ItemStack s, TooltipContext c, List<Text> l, TooltipType t) {
		l.add(Text.translatable("swordmasters.item." + nome).formatted(Formatting.GREEN));
		l.add(Text.translatable("swordmasters.prato.dura", segundos / 60).formatted(Formatting.DARK_GRAY));
	}
}
