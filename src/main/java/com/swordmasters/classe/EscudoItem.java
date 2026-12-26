package com.swordmasters.classe;

import com.swordmasters.Elemento;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.UseAction;
import net.minecraft.world.World;

import java.util.List;

/** Escudo elemental: defende agachado ou com o botão direito; a conta fica no Arsenal. */
public class EscudoItem extends Item {
	public final Elemento tipo;
	final Arsenal.Dado dado;

	public EscudoItem(Elemento tipo, Arsenal.Dado d) {
		super(new Settings().maxCount(1).maxDamage(d.escudo()).rarity(d.raridade()));
		this.tipo = tipo;
		dado = d;
	}

	@Override
	public UseAction getUseAction(ItemStack s) {
		return UseAction.BLOCK;
	}

	@Override
	public int getMaxUseTime(ItemStack s, LivingEntity quem) {
		return 72000;
	}

	@Override
	public TypedActionResult<ItemStack> use(World m, PlayerEntity p, Hand h) {
		p.setCurrentHand(h);
		return TypedActionResult.consume(p.getStackInHand(h));
	}

	@Override
	public boolean canRepair(ItemStack s, ItemStack gema) {
		return gema.isOf(Registries.ITEM.get(com.swordmasters.SwordMasters.id(dado.reparo())));
	}

	@Override
	public void appendTooltip(ItemStack s, TooltipContext c, List<Text> l, TooltipType t) {
		l.add(Classes.tr("dica.escudo", dado.bloqueia()).formatted(Formatting.AQUA));
		l.add(Classes.tr("dica.reacao", Classes.tr("escudo." + tipo.id())).formatted(Formatting.LIGHT_PURPLE));
		l.add(Classes.tr("dica.perfeito").formatted(Formatting.GRAY));
	}
}
