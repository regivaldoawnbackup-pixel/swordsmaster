package com.swordmasters.classe;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.Rarity;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

import java.util.List;

/** Laço das Almas, Apito das Almas e Ovo de Dragonita. */
public class AliadoItem extends Item {
	private final String nome;

	public AliadoItem(String nome) {
		super(new Settings().rarity(nome.startsWith("ovo") ? Rarity.EPIC : Rarity.UNCOMMON).maxCount(nome.startsWith("laco") ? 16 : 1));
		this.nome = nome;
	}

	@Override
	public TypedActionResult<ItemStack> use(World m, PlayerEntity p, Hand h) {
		ItemStack s = p.getStackInHand(h);
		if (!(m instanceof ServerWorld w)) return TypedActionResult.success(s, true);
		boolean gasta = switch (nome) {
			case "laco_almas" -> Companheiros.lacar(p, w);
			case "ovo_dragonita" -> {
				Companheiros.receber(p, "dragao");
				yield true;
			}
			default -> {
				Companheiros.apitar(p, w);
				yield false;
			}
		};
		p.getItemCooldownManager().set(this, 10);
		if (gasta) s.decrementUnlessCreative(1, p);
		return TypedActionResult.success(s, false);
	}

	@Override
	public void appendTooltip(ItemStack s, TooltipContext c, List<Text> l, TooltipType t) {
		l.add(Classes.tr("dica." + nome.substring(0, nome.indexOf('_'))).formatted(Formatting.GRAY));
	}
}
