package com.swordmasters.teste;

import com.swordmasters.Config;
import com.swordmasters.SwordMasters;
import com.swordmasters.equipamento.ArmaduraItem;
import com.swordmasters.oficina.Aparencia;
import com.swordmasters.oficina.AparenciaScreenHandler;
import com.swordmasters.oficina.Desmonte;
import com.swordmasters.oficina.DesmonteScreenHandler;
import com.swordmasters.raridade.Infusao;
import com.swordmasters.raridade.Raridade;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.screen.ScreenHandlerContext;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.GameMode;

import java.nio.file.Files;
import java.nio.file.Path;

/** Configuração, Bancada de Desmonte e Espelho das Aparências, da 3.3. */
public class TesteOficina implements FabricGameTest {
	private static ItemStack s(String n) {
		Item i = Raridade.item(n);
		if (i == net.minecraft.item.Items.AIR) throw new IllegalStateException("item ausente: " + n);
		return new ItemStack(i);
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
	public void configuracao(TestContext c) {
		try {
			Path a = Files.createTempDirectory("sm").resolve("x.properties");
			c.assertTrue(Config.ler(a).isEmpty() && Files.readString(a).contains("minerios=1"), "arquivo novo");
			Files.writeString(a, "minerios=2,5\nxp=99\n");
			c.assertTrue(Config.ler(a).isEmpty() && Config.de("minerios") == 2.5f && Config.de("xp") == 10 && Config.de("baus") == 1, "valores lidos: " + Config.de("minerios"));
			c.assertTrue(Files.readString(a).contains("minerios=2.5") && Files.readString(a).contains("baus=1"), "completou o arquivo");
			Files.writeString(a, "minerios=muito\nbaus=0.5\n");
			c.assertTrue(Config.ler(a).equals(java.util.List.of("minerios")) && Config.de("minerios") == 1 && Config.de("baus") == 0.5f && Files.readString(a).contains("muito"), "erro não apaga o que a pessoa escreveu");
		} catch (java.io.IOException e) {
			throw new IllegalStateException(e);
		} finally {
			Config.ler();
		}
		c.complete();
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
	public void desmonte(TestContext c) {
		int n = 0;
		for (Item i : Registries.ITEM) {
			var id = Registries.ITEM.getId(i);
			ItemStack x = new ItemStack(i);
			if (!id.getNamespace().equals(SwordMasters.MOD_ID) || !Desmonte.serve(x)) continue;
			var l = Desmonte.de(x);
			c.assertTrue(!l.isEmpty() && l.stream().noneMatch(ItemStack::isEmpty), "desmonte vazio: " + id);
			for (ItemStack y : l) c.assertTrue(Raridade.de(y) != null && Raridade.de(y).numero() <= Raridade.de(x).numero(), id + " vira algo mais raro: " + y);
			n++;
		}
		c.assertTrue(n > 1000, "peças que se desmontam: " + n);
		for (String q : new String[]{"trindade_fogo", "presa_hidra", "traje_elmo_arcano", "espada_supremo", "gema_fogo", "mochila_1", "orbe_laminas", "art_coroa_pesadelo"}) c.assertTrue(!Desmonte.serve(s(q)), "não devia desmontar " + q);
		PlayerEntity p = c.createMockPlayer(GameMode.SURVIVAL);
		BlockPos b = new BlockPos(1, 1, 1);
		c.setBlockState(b, Registries.BLOCK.get(SwordMasters.id("bancada_desmonte")));
		var h = new DesmonteScreenHandler(1, p.getInventory(), ScreenHandlerContext.create(c.getWorld(), c.getAbsolutePos(b)));
		ItemStack e = Infusao.por(s("espada_fogo_3"), new Infusao.Pedra(com.swordmasters.Elemento.GELO, 2));
		p.getInventory().setStack(9, e.copy());
		h.quickMove(p, 18);
		c.assertTrue(h.slots.get(0).getStack().isOf(e.getItem()), "a espada entrou");
		var previa = h.previa().toString();
		c.assertTrue(h.onButtonClick(p, 0), "botão");
		var sai = new java.util.ArrayList<ItemStack>();
		for (int i = 9; i < 18; i++) if (h.slots.get(i).hasStack()) sai.add(h.slots.get(i).getStack());
		c.assertTrue(h.slots.get(0).getStack().isEmpty() && sai.toString().equals(previa) && sai.stream().anyMatch(x -> x.isOf(Raridade.pedra("fogo", 3))) && sai.stream().anyMatch(x -> x.isOf(Raridade.pedra("gelo", 2))), "saiu " + sai + " e a prévia era " + previa);
		c.assertTrue(!h.onButtonClick(p, 0), "sem peças não faz nada");
		// saída cheia: a peça que não cabe fica
		for (int i = 9; i < 18; i++) h.slots.get(i).inventory.setStack(i - 9, new ItemStack(net.minecraft.item.Items.DIRT, 64));
		h.slots.get(0).inventory.setStack(0, s("espada_gelo"));
		c.assertTrue(!h.onButtonClick(p, 0) && h.slots.get(0).hasStack(), "a peça não some sem ter onde pôr");
		c.assertTrue(com.swordmasters.nivel.Niveis.de(p).fez.contains("desmonte"), "missão");
		c.complete();
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
	public void aparencia(TestContext c) {
		PlayerEntity p = c.createMockPlayer(GameMode.SURVIVAL);
		BlockPos b = new BlockPos(1, 1, 1);
		c.setBlockState(b, Registries.BLOCK.get(SwordMasters.id("espelho_aparencias")));
		var h = new AparenciaScreenHandler(1, p.getInventory(), ScreenHandlerContext.create(c.getWorld(), c.getAbsolutePos(b)));
		ItemStack forte = Infusao.por(s("peitoral_dragao_5"), new Infusao.Pedra(com.swordmasters.Elemento.TERRA, 3)), bonita = s("traje_peitoral_arcano");
		h.slots.get(1).inventory.setStack(0, forte.copy());
		c.assertTrue(h.em(0).isEmpty(), "sem modelo não sai nada");
		h.slots.get(1).inventory.setStack(1, bonita.copy());
		ItemStack r = h.em(0).copy();
		c.assertTrue(r.isOf(forte.getItem()) && Aparencia.de(r) == bonita.getItem() && Infusao.de(r).equals(Infusao.de(forte)), "visual novo com a força antiga");
		h.onSlotClick(0, 0, SlotActionType.PICKUP, p);
		c.assertTrue(Aparencia.mudou(h.getCursorStack()) && h.em(1).isEmpty() && h.em(2).isOf(bonita.getItem()), "o modelo fica");
		ItemStack volta = Aparencia.fazer(h.getCursorStack(), ItemStack.EMPTY);
		c.assertTrue(!Aparencia.mudou(volta) && ItemStack.areItemsAndComponentsEqual(volta, forte), "volta ao que era");
		c.assertTrue(Aparencia.fazer(forte, s("elmo_fogo")).isEmpty() && Aparencia.dica(forte, s("elmo_fogo")).equals("ap.lugar"), "elmo não vira peitoral");
		c.assertTrue(((ArmaduraItem) r.getItem()).nivel == 5, "nível da peça");
		c.complete();
	}
}
