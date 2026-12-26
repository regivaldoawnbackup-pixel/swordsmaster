package com.swordmasters.nivel;

import com.swordmasters.Agenda;
import com.swordmasters.Barra;
import com.swordmasters.Mana;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.Rarity;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

/** Elixires, Pergaminho de XP e os frutos que aumentam vida e mana para sempre. */
public class ConsumivelItem extends Item {
	private final String tipo;

	public ConsumivelItem(String tipo) {
		super(new Item.Settings().maxCount(16).component(DataComponentTypes.ENCHANTMENT_GLINT_OVERRIDE, true)
				.rarity(tipo.equals("coracao_vida") || tipo.equals("cristal_mana") ? Rarity.EPIC : Rarity.RARE));
		this.tipo = tipo;
	}

	@Override
	public TypedActionResult<ItemStack> use(World mundo, PlayerEntity p, Hand mao) {
		ItemStack s = p.getStackInHand(mao);
		if (mundo.isClient) return TypedActionResult.success(s, true);
		Ficha f = Niveis.de(p);
		boolean fruto = false;
		switch (tipo) {
			case "elixir_vida" -> {
				p.setHealth(p.getMaxHealth());
				p.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 200, 1));
				avisar(p, "vida_cheia");
			}
			case "elixir_mana" -> {
				Mana.somar(p, f.manaMax());
				avisar(p, "mana_cheia");
			}
			case "pergaminho_xp" -> {
				f.turbo = Math.max(System.currentTimeMillis(), f.turbo) + 600_000;
				avisar(p, "turbo", f.minutosTurbo());
			}
			case "coracao_vida" -> {
				if (f.frutoVida >= Ficha.MAX_FRUTO) return cheio(p, s);
				f.frutoVida++;
				fruto = true;
				Niveis.aplicarCorpo(p);
				Agenda.depois(2, () -> p.heal(4));
				avisar(p, "coracao", f.frutoVida, Ficha.MAX_FRUTO);
			}
			case "cristal_mana" -> {
				if (f.frutoMana >= Ficha.MAX_FRUTO) return cheio(p, s);
				f.frutoMana++;
				fruto = true;
				Mana.somar(p, 20);
				avisar(p, "cristal", f.frutoMana, Ficha.MAX_FRUTO);
			}
			default -> { }
		}
		mundo.playSound(null, p.getX(), p.getY(), p.getZ(), fruto ? SoundEvents.ITEM_TOTEM_USE : SoundEvents.ENTITY_GENERIC_DRINK, SoundCategory.PLAYERS, fruto ? 0.6f : 1, fruto ? 1.6f : 1.1f);
		s.decrementUnlessCreative(1, p);
		p.getItemCooldownManager().set(this, 10);
		Niveis.salvar(p);
		return TypedActionResult.success(s, false);
	}

	private static TypedActionResult<ItemStack> cheio(PlayerEntity p, ItemStack s) {
		avisar(p, "limite", Ficha.MAX_FRUTO, Ficha.MAX_FRUTO);
		return TypedActionResult.fail(s);
	}

	private static void avisar(PlayerEntity p, String k, Object... a) {
		Barra.avisar(p, Text.translatable("swordmasters.aviso." + k, a));
	}
}
