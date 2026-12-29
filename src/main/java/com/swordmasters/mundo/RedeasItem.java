package com.swordmasters.mundo;

import com.swordmasters.Elemento;
import com.swordmasters.SwordMasters;
import com.swordmasters.Util;
import com.swordmasters.classe.Monarcas;
import com.swordmasters.monstro.Monstros;
import com.swordmasters.monstro.Montaria;
import com.swordmasters.nivel.Niveis;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.Rarity;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;

/** Rédeas de uma montaria: usar chama e já monta; usar de novo guarda. */
public class RedeasItem extends Item {
	public static final List<Item> TODAS = new ArrayList<>();
	public final String qual;
	public final int nivel;

	private RedeasItem(String qual, int nivel) {
		super(new Settings().maxCount(1).rarity(Rarity.EPIC));
		this.qual = qual;
		this.nivel = nivel;
	}

	public static void registrar() {
		for (var x : new Object[][]{{"lobo", 25}, {"cavalo", 45}, {"cervo", 80}}) TODAS.add(Registry.register(Registries.ITEM, SwordMasters.id("redeas_" + x[0]), new RedeasItem((String) x[0], (int) x[1])));
	}

	@Override
	public TypedActionResult<ItemStack> use(World mundo, PlayerEntity p, Hand h) {
		ItemStack s = p.getStackInHand(h);
		if (!(mundo instanceof ServerWorld m)) return TypedActionResult.success(s, true);
		boolean guardou = guardar(p, m);
		if (guardou) return TypedActionResult.success(s, false);
		String nao = Niveis.de(p).nivel < nivel ? "nivel" : m.getRegistryKey() == Masmorra.MUNDO ? "masmorra" : p.hasVehicle() ? "ocupado" : null;
		if (nao == null) {
			Montaria e = chamar(p, m, qual);
			if (e != null) {
				p.getItemCooldownManager().set(this, 20);
				return TypedActionResult.success(s, false);
			}
			nao = "espaco";
		}
		Util.avisar(p, "redeas." + nao, nivel);
		return TypedActionResult.fail(s);
	}

	/** Guarda a montaria que já está por perto; diz se havia uma. */
	private static boolean guardar(PlayerEntity p, ServerWorld m) {
		boolean tinha = false;
		for (Montaria e : m.getEntitiesByClass(Montaria.class, p.getBoundingBox().expand(48), x -> x.dono == p)) {
			e.removeAllPassengers();
			Monarcas.sumir(e);
			Util.som(m, "item.armor.equip_leather", p.getPos(), 0.8, 1);
			tinha = true;
		}
		return tinha;
	}

	public static Montaria chamar(PlayerEntity p, ServerWorld m, String qual) {
		if (!(Monstros.TIPOS.get("montaria_" + qual).create(m) instanceof Montaria e)) return null;
		e.refreshPositionAndAngles(p.getX(), p.getY(), p.getZ(), p.getYaw(), 0);
		if (!m.isSpaceEmpty(e, e.getBoundingBox().contract(0.1).stretch(0, 0.6, 0))) return null;
		e.dono = p;
		e.ate = Long.MAX_VALUE;
		m.spawnEntity(e);
		p.startRiding(e, true);
		com.swordmasters.nivel.Missoes.anotar(p, "montaria");
		Util.onda(m, qual.equals("lobo") ? Elemento.GELO : qual.equals("cavalo") ? Elemento.LUZ : Elemento.ASTRAL, p.getPos(), 3);
		Util.som(m, qual.equals("lobo") ? "entity.wolf.howl" : qual.equals("cavalo") ? "entity.horse.angry" : "entity.goat.long_jump", p.getPos(), qual.equals("lobo") ? 0.8 : 1, 1.5);
		return e;
	}

	@Override
	public void appendTooltip(ItemStack s, TooltipContext c, List<Text> l, TooltipType t) {
		l.add(Text.translatable("swordmasters.item.redeas_" + qual).formatted(Formatting.GREEN));
		l.add(Text.translatable("swordmasters.dica.redeas", nivel).formatted(Formatting.GRAY));
	}
}
