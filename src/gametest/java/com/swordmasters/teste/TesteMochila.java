package com.swordmasters.teste;

import com.swordmasters.Sons;
import com.swordmasters.SwordMasters;
import com.swordmasters.mochila.AjudaMochila;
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

	private static ItemStack cercar(TestContext c, Item borda, ItemStack meio) {
		List<ItemStack> l = new ArrayList<>();
		for (int i = 0; i < 9; i++) l.add(i == 4 ? meio : new ItemStack(borda));
		var e = CraftingRecipeInput.create(3, 3, l);
		var r = c.getWorld().getRecipeManager().getFirstMatch(RecipeType.CRAFTING, e, c.getWorld());
		c.assertTrue(r.isPresent(), "sem receita com " + borda);
		return r.get().value().craft(e, c.getWorld().getRegistryManager());
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
	public void mochilas(TestContext c) {
		PlayerEntity p = c.createMockPlayer(GameMode.SURVIVAL);
		for (MochilaItem m : Mochilas.ITENS) {
			p.getInventory().clear();
			p.getInventory().setStack(0, new ItemStack(m));
			p.getInventory().setStack(1, new ItemStack(Items.DIAMOND, 40));
			p.getInventory().setStack(2, new ItemStack(Mochilas.ITENS.get(0)));
			var t = AjudaMochila.abrir(p, 0);
			int n = m.tamanho(), base = n + 27, baus = new int[]{2, 3, 4, 6}[m.nivel - 1];
			c.assertTrue(n == baus * 27, "tamanho de " + m + ": " + n);
			c.assertTrue(t.abas() == (baus + 1) / 2, "abas de " + m + ": " + t.abas());
			c.assertTrue(t.slots.size() == n + 36, "espaços de " + m + ": " + t.slots.size());
			t.onSlotClick(base + 1, 0, SlotActionType.QUICK_MOVE, p);
			c.assertTrue(dentro(p.getInventory().getStack(0)) == 40, "não guardou em " + m);
			t.onSlotClick(base + 2, 0, SlotActionType.QUICK_MOVE, p);
			c.assertTrue(p.getInventory().getStack(2).getItem() instanceof MochilaItem, "mochila dentro de mochila");
			t.onSlotClick(base, 0, SlotActionType.PICKUP, p);
			t.onSlotClick(5, 0, SlotActionType.SWAP, p);
			c.assertTrue(p.getInventory().getStack(0).isOf(m) && t.getCursorStack().isEmpty(), "a mochila aberta saiu do lugar");
			t.onClosed(p);
			// abre de novo e tira tudo
			var u = AjudaMochila.abrir(p, 0);
			u.onSlotClick(0, 0, SlotActionType.QUICK_MOVE, p);
			u.onClosed(p);
			c.assertTrue(p.getInventory().count(Items.DIAMOND) == 40 && dentro(p.getInventory().getStack(0)) == 0, "duplicou ou perdeu itens em " + m);
		}
		// a última vaga da última aba guarda, fecha e volta igual; e o conteúdo de uma mochila antiga fica no lugar
		p.getInventory().clear();
		p.getInventory().setStack(0, new ItemStack(Mochilas.ITENS.get(3)));
		p.getInventory().setStack(1, new ItemStack(Items.APPLE, 7));
		var cheia = AjudaMochila.abrir(p, 0);
		cheia.onSlotClick(162 + 27 + 1, 0, SlotActionType.PICKUP, p);
		cheia.onSlotClick(161, 0, SlotActionType.PICKUP, p);
		c.assertTrue(cheia.ocupados(2) == 1 && cheia.ocupados(0) == 0, "aba errada");
		cheia.onClosed(p);
		var outra = AjudaMochila.abrir(p, 0);
		c.assertTrue(outra.getSlot(161).getStack().isOf(Items.APPLE) && outra.getSlot(161).getStack().getCount() == 7, "a última vaga perdeu o item");
		outra.onClosed(p);
		// a melhoria leva o que estava dentro
		p.getInventory().clear();
		p.getInventory().setStack(0, new ItemStack(Mochilas.ITENS.get(0)));
		p.getInventory().setStack(1, new ItemStack(Items.EMERALD, 12));
		var t = AjudaMochila.abrir(p, 0);
		t.onSlotClick(Mochilas.TAMANHO[0] + 27 + 1, 0, SlotActionType.QUICK_MOVE, p);
		t.onClosed(p);
		ItemStack s = cercar(c, Items.DIAMOND, cercar(c, Items.GOLD_INGOT, p.getInventory().getStack(0)));
		c.assertTrue(s.isOf(Mochilas.ITENS.get(2)) && dentro(s) == 12, "melhoria: " + s + " com " + dentro(s));
		var f = new SmithingRecipeInput(new ItemStack(Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE), s, new ItemStack(Items.NETHERITE_INGOT));
		ItemStack z = c.getWorld().getRecipeManager().getFirstMatch(RecipeType.SMITHING, f, c.getWorld()).orElseThrow().value().craft(f, c.getWorld().getRegistryManager());
		c.assertTrue(z.isOf(Mochilas.ITENS.get(3)) && dentro(z) == 12, "netherite: " + z);
		// destruída no chão, devolve o que tinha
		BlockPos q = c.getAbsolutePos(new BlockPos(3, 2, 3));
		ItemEntity e = new ItemEntity(c.getWorld(), q.getX() + 0.5, q.getY(), q.getZ() + 0.5, s);
		s.getItem().onItemEntityDestroyed(e);
		int caiu = c.getWorld().getEntitiesByClass(ItemEntity.class, new net.minecraft.util.math.Box(q).expand(2), x -> x.getStack().isOf(Items.EMERALD)).stream().mapToInt(x -> x.getStack().getCount()).sum();
		c.assertTrue(caiu == 12, "o conteúdo não caiu: " + caiu);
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
			if (!id.getNamespace().equals("swordmasters") || com.swordmasters.equipamento.Equipamentos.ARTEFATOS.contains(i)) continue;
			var g = com.swordmasters.guia.Serventia.de(i);
			if (g == null) falta.add(id.getPath());
			else if (!g.onde() && !feitos.contains(i)) falta.add(id.getPath() + " (onde)");
		}
		c.assertTrue(falta.isEmpty(), "sem explicação, " + falta.size() + ": " + falta);
		c.complete();
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
	public void sons(TestContext c) {
		c.assertTrue(Sons.TODOS.size() == 35, "sons: " + Sons.TODOS.size());
		for (String n : Sons.TODOS) {
			c.assertTrue(Registries.SOUND_EVENT.containsId(SwordMasters.id(n)), "som não registrado: " + n);
			c.assertTrue(SwordMasters.class.getResource("/assets/swordmasters/sounds/" + n + ".ogg") != null, "arquivo ausente: " + n);
		}
		for (var e : com.swordmasters.Elemento.values()) c.assertTrue(Sons.TODOS.contains("poder_" + e.id()), "sem som: " + e);
		c.complete();
	}
}
