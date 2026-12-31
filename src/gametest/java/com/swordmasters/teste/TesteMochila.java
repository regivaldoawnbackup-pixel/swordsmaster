package com.swordmasters.teste;

import com.swordmasters.Sons;
import com.swordmasters.SwordMasters;
import com.swordmasters.mochila.MochilaItem;
import com.swordmasters.mochila.Mochilas;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.recipe.RecipeType;
import net.minecraft.recipe.input.CraftingRecipeInput;
import net.minecraft.recipe.input.SmithingRecipeInput;
import net.minecraft.registry.Registries;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.GameMode;

import java.util.ArrayList;
import java.util.List;

/** Mochilas e sons próprios. */
public class TesteMochila implements FabricGameTest {
	private static int dentro(ItemStack s) {
		return MochilaItem.dentro(s).streamNonEmpty().mapToInt(ItemStack::getCount).sum();
	}

	/** As mochilas saíram do mod: quem tinha uma recebe tudo de volta, sem perder nem duplicar. */
	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
	public void mochilas(TestContext c) {
		for (var r : c.getWorld().getRecipeManager().values()) c.assertTrue(!(r.value().getResult(c.getWorld().getRegistryManager()).getItem() instanceof MochilaItem), "ainda se fabrica: " + r.id());
		PlayerEntity p = c.createMockPlayer(GameMode.SURVIVAL);
		for (MochilaItem m : Mochilas.ITENS) {
			p.getInventory().clear();
			ItemStack s = new ItemStack(m);
			List<ItemStack> l = new ArrayList<>();
			for (int i = 0; i < 54; i++) l.add(i % 2 == 0 ? ItemStack.EMPTY : new ItemStack(Items.DIAMOND, 64));
			s.set(net.minecraft.component.DataComponentTypes.CONTAINER, net.minecraft.component.type.ContainerComponent.fromStacks(l));
			p.getInventory().setStack(4, s);
			// com pouco espaço, só passa o que cabe e o resto espera
			for (int i = 10; i < 36; i++) p.getInventory().setStack(i, new ItemStack(Items.IRON_SWORD));
			Mochilas.cuidar(p);
			int fora = p.getInventory().count(Items.DIAMOND);
			c.assertTrue(p.getInventory().getStack(4).isOf(m) && fora > 0 && fora + dentro(p.getInventory().getStack(4)) == 27 * 64, m + ": fora " + fora + ", dentro " + dentro(p.getInventory().getStack(4)));
			// com espaço, devolve tudo e some
			for (int i = 10; i < 36; i++) p.getInventory().setStack(i, ItemStack.EMPTY);
			Mochilas.cuidar(p);
			c.assertTrue(p.getInventory().count(Items.DIAMOND) == 27 * 64 && p.getInventory().count(m) == 0, m + " devolveu " + p.getInventory().count(Items.DIAMOND));
		}
		c.complete();
	}

	/** Todo item do mod diz para que serve, e o que não tem receita diz onde se consegue. */
	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
	public void serventia(TestContext c) {
		var feitos = new java.util.HashSet<net.minecraft.item.Item>();
		for (var e : c.getWorld().getRecipeManager().values()) feitos.add(e.value().getResult(c.getWorld().getRegistryManager()).getItem());
		var falta = new java.util.ArrayList<String>();
		for (var i : Registries.ITEM) {
			var id = Registries.ITEM.getId(i);
			if (!id.getNamespace().equals("swordmasters") || i instanceof MochilaItem || i instanceof com.swordmasters.equipamento.RunaSaqueItem || com.swordmasters.equipamento.Equipamentos.ARTEFATOS.contains(i)) continue;
			var g = com.swordmasters.guia.Serventia.de(i);
			if (g == null) falta.add(id.getPath());
			else if (!g.onde() && !feitos.contains(i)) falta.add(id.getPath() + " (onde)");
		}
		c.assertTrue(falta.isEmpty(), "sem explicação, " + falta.size() + ": " + falta);
		c.complete();
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
	public void sons(TestContext c) {
		c.assertTrue(Sons.TODOS.size() == 120, "sons: " + Sons.TODOS.size());
		for (String n : Sons.TODOS) {
			c.assertTrue(Registries.SOUND_EVENT.containsId(SwordMasters.id(n)), "som não registrado: " + n);
			c.assertTrue(SwordMasters.class.getResource("/assets/swordmasters/sounds/" + n + ".ogg") != null || SwordMasters.class.getResource("/assets/swordmasters/sounds/" + n + "-1.ogg") != null, "arquivo ausente: " + n);
		}
		for (String l : com.swordmasters.Dados.linhas("sons_troca.txt")) {
			String[] q = l.split("=");
			c.assertTrue(Registries.SOUND_EVENT.containsId(net.minecraft.util.Identifier.ofVanilla(q[0])), "o jogo não tem o som " + q[0]);
			c.assertTrue(Sons.acha(q[0]).getId().equals(SwordMasters.id(q[1])), "troca sem som: " + l);
		}
		for (var e : com.swordmasters.Elemento.values()) c.assertTrue(Sons.TODOS.contains("poder_" + e.id()), "sem som: " + e);
		c.complete();
	}
}
