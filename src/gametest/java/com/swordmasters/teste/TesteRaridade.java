package com.swordmasters.teste;

import com.swordmasters.Elemento;
import com.swordmasters.SwordMasters;
import com.swordmasters.equipamento.Bonus;
import com.swordmasters.nivel.Ficha;
import com.swordmasters.nivel.Niveis;
import com.swordmasters.raridade.Criacao;
import com.swordmasters.raridade.Infusao;
import com.swordmasters.raridade.MesaScreenHandler;
import com.swordmasters.raridade.Raridade;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Block;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.screen.ScreenHandlerContext;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.GameMode;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeMap;

/** Raridades, minérios, gemas e as duas bancadas da 3.1. */
public class TesteRaridade implements FabricGameTest {
	private static Item item(String n) {
		Item i = Raridade.item(n);
		if (i == Items.AIR) throw new IllegalStateException("item ausente: " + n);
		return i;
	}

	private static ItemStack s(String n) {
		return new ItemStack(item(n));
	}

	private static boolean tem(String caminho) {
		return SwordMasters.class.getResource("/assets/swordmasters/" + caminho) != null;
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
	public void itensEMinerios(TestContext c) {
		c.assertTrue(Raridade.ITENS.size() == 121, "itens: " + Raridade.ITENS.size());
		for (Item i : Raridade.ITENS) {
			String n = Registries.ITEM.getId(i).getPath();
			c.assertTrue(tem("models/item/" + n + ".json") && tem("textures/item/" + n + ".png"), "sem arte: " + n);
			c.assertTrue(Raridade.de(new ItemStack(i)) != null, "sem raridade: " + n);
		}
		int[] brilho = {0};
		for (int r = 1; r <= 6; r++) {
			String m = Raridade.METAIS[r - 1];
			c.assertTrue(c.getWorld().getRegistryManager().get(RegistryKeys.PLACED_FEATURE).containsId(SwordMasters.id("veio_" + m)), "veio ausente: " + m);
			for (String q : r <= 3 ? List.of("", "_profundo") : List.of("")) {
				Block b = Registries.BLOCK.get(SwordMasters.id("minerio_" + m + q));
				var fraca = new ItemStack(Items.WOODEN_PICKAXE);
				c.assertTrue(!fraca.isSuitableFor(b.getDefaultState()) && new ItemStack(Items.DIAMOND_PICKAXE).isSuitableFor(b.getDefaultState()), "picareta de " + m);
				var d = Block.getDroppedStacks(b.getDefaultState(), c.getWorld(), c.getAbsolutePos(new BlockPos(1, 1, 1)), null, null, new ItemStack(Items.DIAMOND_PICKAXE));
				c.assertTrue(d.size() == 1 && d.get(0).isOf(item("bruto_" + m)), "drop de " + m + ": " + d);
			}
			brilho[0]++;
		}
		// veio de 2 ou 3 blocos quase nunca põe nenhum no mundo: foi assim que Caosita, Luz e Sombra sumiram
		var veios = c.getWorld().getRegistryManager().get(RegistryKeys.CONFIGURED_FEATURE);
		int n = 0;
		for (var v : veios.getEntrySet()) if (v.getKey().getValue().getNamespace().equals(SwordMasters.MOD_ID) && v.getValue().config() instanceof net.minecraft.world.gen.feature.OreFeatureConfig o) {
			c.assertTrue(o.size >= 4, "veio pequeno demais: " + v.getKey().getValue());
			n++;
		}
		c.assertTrue(n == 2, "bolsões do Reino: " + n);
		long filoes = veios.getEntrySet().stream().filter(v -> v.getValue().config() instanceof com.swordmasters.mundo.Minerios.ConfigFilao f && f.tamanho() >= 3).count();
		c.assertTrue(filoes == 33, "filões: " + filoes);
		// raridade do que já existia
		String[][] v = {{"espada_fogo", "1"}, {"espada_fogo_5", "5"}, {"espada_supremo_5", "6"}, {"lamina_primordial", "6"}, {"trindade_fogo", "7"}, {"elmo_luz_3", "3"}, {"gema_caos", "1"}, {"essencia", "5"}, {"art_bigorna_eterna", "6"}, {"martelo_guerra_4", "4"}};
		for (String[] x : v) c.assertTrue(Raridade.de(s(x[0])).numero() == Integer.parseInt(x[1]), x[0] + " é " + Raridade.de(s(x[0])));
		c.assertTrue(Raridade.de(new ItemStack(Items.DIAMOND)) == null && Raridade.de(s("bancada_fusao")) == null, "itens de fora não têm raridade");
		c.complete();
	}

	/** Sobe da pedra comum até a mítica, e a gema cinza até a mítica. */
	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
	public void criacao(TestContext c) {
		c.assertTrue(Criacao.todas().size() == 7 + 13 + 13 * 6, "receitas: " + Criacao.todas().size());
		Set<Item> sai = new HashSet<>();
		for (var r : Criacao.todas()) {
			ItemStack f = Criacao.fazer(r.igual(), r.igual(), r.gema());
			c.assertTrue(f.isOf(r.saida().getItem()) && f.getCount() == r.saida().getCount(), "não fez " + r.saida());
			c.assertTrue(Criacao.dica(r.igual(), r.igual(), r.gema()).getString().isEmpty(), "dica sobrando");
			c.assertTrue(Criacao.fazer(r.igual(), ItemStack.EMPTY, r.gema()).isEmpty() && Criacao.fazer(r.igual(), r.igual(), ItemStack.EMPTY).isEmpty(), "fez faltando");
			sai.add(f.getItem());
		}
		c.assertTrue(sai.size() == 98, "saídas repetidas");
		c.assertTrue(Criacao.fazer(s("pedra_fogo_1"), s("pedra_gelo_1"), s("joia_2")).isEmpty(), "misturou elementos");
		c.assertTrue(Criacao.fazer(s("pedra_fogo_1"), s("pedra_fogo_1"), s("joia_3")).isEmpty(), "gema errada");
		c.assertTrue(Criacao.fazer(s("pedra_fogo_7"), s("pedra_fogo_7"), s("joia_7")).isEmpty(), "passou do Divino");
		c.complete();
	}

	/** As bancadas de verdade: coloca, tira, gasta o certo e devolve ao fechar. */
	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
	public void bancadas(TestContext c) {
		PlayerEntity p = c.createMockPlayer(GameMode.SURVIVAL);
		BlockPos q = new BlockPos(2, 1, 2);
		c.setBlockState(q, Registries.BLOCK.get(SwordMasters.id("bancada_criacao")).getDefaultState());
		p.setPosition(c.getAbsolutePos(q).toCenterPos());
		var h = new MesaScreenHandler(false, 1, p.getInventory(), ScreenHandlerContext.create(c.getWorld(), c.getAbsolutePos(q)));
		c.assertTrue(h.canUse(p), "não abre");
		p.getInventory().setStack(9, new ItemStack(item("pedra_fogo_1"), 10));
		p.getInventory().setStack(10, new ItemStack(item("joia_2"), 3));
		h.quickMove(p, 4);
		h.quickMove(p, 5);
		c.assertTrue(h.em(0).getCount() == 5 && h.em(1).getCount() == 5 && h.em(2).getCount() == 3, "não dividiu: " + h.em(0) + " " + h.em(1) + " " + h.em(2));
		c.assertTrue(h.feito().isOf(item("pedra_fogo_2")), "saída: " + h.feito());
		h.onSlotClick(0, 0, SlotActionType.PICKUP, p);
		c.assertTrue(h.getCursorStack().isOf(item("pedra_fogo_2")) && h.em(0).getCount() == 4 && h.em(1).getCount() == 4 && h.em(2).getCount() == 2, "gastou errado: " + h.em(0) + h.em(1) + h.em(2));
		h.setCursorStack(ItemStack.EMPTY);
		h.onSlotClick(0, 0, SlotActionType.QUICK_MOVE, p); // com shift, faz todas
		c.assertTrue(p.getInventory().count(item("pedra_fogo_2")) == 2 && h.em(2).isEmpty() && h.em(0).getCount() == 2, "shift: " + p.getInventory().count(item("pedra_fogo_2")) + " " + h.em(0));
		// fechar devolve o que sobrou; o jogo só faz isso com um jogador de servidor
		var real = net.fabricmc.fabric.api.entity.FakePlayer.get(c.getWorld());
		real.getInventory().clear();
		var fecha = new MesaScreenHandler(false, 3, real.getInventory(), ScreenHandlerContext.create(c.getWorld(), c.getAbsolutePos(q)));
		fecha.getSlot(1).setStack(new ItemStack(item("pedra_fogo_1"), 4));
		fecha.getSlot(3).setStack(s("joia_2"));
		fecha.onClosed(real);
		c.assertTrue(real.getInventory().count(item("pedra_fogo_1")) == 4 && real.getInventory().count(item("joia_2")) == 1 && real.getInventory().count(item("pedra_fogo_2")) == 0, "não devolveu: " + real.getInventory().count(item("pedra_fogo_1")));
		real.getInventory().clear();

		p.getInventory().clear();
		c.setBlockState(q, Registries.BLOCK.get(SwordMasters.id("bancada_infusao")).getDefaultState());
		var i = new MesaScreenHandler(true, 2, p.getInventory(), ScreenHandlerContext.create(c.getWorld(), c.getAbsolutePos(q)));
		p.getInventory().setStack(9, s("espada_fogo_3"));
		p.getInventory().setStack(10, s("pedra_raio_3"));
		p.getInventory().setStack(11, s("joia_3"));
		p.getInventory().setStack(12, new ItemStack(item("barra_azuranio"), 5));
		for (int k = 5; k < 9; k++) i.quickMove(p, k);
		c.assertTrue(i.feito().isOf(item("espada_fogo_3")) && Infusao.de(i.feito()).equals(List.of(new Infusao.Pedra(Elemento.RAIO, 3))), "infusão: " + i.feito());
		i.onSlotClick(0, 0, SlotActionType.PICKUP, p);
		c.assertTrue(i.em(0).isEmpty() && i.em(1).isEmpty() && i.em(2).isEmpty() && i.em(3).getCount() == 2, "gastou errado: " + i.em(0) + i.em(1) + i.em(2) + i.em(3));
		c.assertTrue(i.feito().isEmpty() && Niveis.de(p).fez.contains("infusao"), "saída presa ou missão perdida");
		Niveis.esquecer(p.getUuid());
		p.discard();
		c.complete();
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "infusao")
	public void bonusDasInfusoes(TestContext c) {
		ItemStack e = s("espada_fogo_3"); // Rara: dois espaços
		c.assertTrue(Infusao.espacos(e) == 2 && Infusao.espacos(s("espada_fogo")) == 1 && Infusao.espacos(s("lamina_primordial")) == 3 && Infusao.espacos(new ItemStack(Items.DIAMOND_SWORD)) == 1, "espaços");
		c.assertTrue(!Infusao.serve(new ItemStack(Items.STONE)) && !Infusao.serve(s("gema_fogo")), "aceita qualquer coisa");
		e = Infusao.por(e, new Infusao.Pedra(Elemento.FOGO, 2));
		e = Infusao.por(e, new Infusao.Pedra(Elemento.RAIO, 4));
		ItemStack gelo1 = s("pedra_gelo_1"), j1 = s("joia_1"), b1 = new ItemStack(item("barra_cinzanio"), 3);
		c.assertTrue(Infusao.fazer(e, gelo1, j1, b1).isEmpty(), "entrou sem espaço");
		c.assertTrue(Infusao.fazer(e, s("pedra_fogo_1"), j1, b1).isEmpty(), "trocou por uma pior");
		ItemStack t = Infusao.fazer(e, s("pedra_gelo_3"), s("joia_3"), new ItemStack(item("barra_azuranio"), 3));
		c.assertTrue(Infusao.de(t).equals(List.of(new Infusao.Pedra(Elemento.GELO, 3), new Infusao.Pedra(Elemento.RAIO, 4))), "a mais fraca devia sair: " + Infusao.de(t));
		// evoluir a espada leva as pedras junto
		c.assertTrue(Infusao.de(t.copyComponentsToNewStack(item("espada_fogo_4"), 1)).size() == 2, "perdeu ao evoluir");
		for (String x : Raridade.PEDRAS) for (int r = 1; r <= Raridade.TOPO; r++) for (boolean a : new boolean[]{false, true}) {
			var q = new Infusao.Pedra(Elemento.de(x), r);
			c.assertTrue(!Infusao.bonus(q, a).isEmpty() && Infusao.bonus(q, a).values().stream().allMatch(n -> n > 0), "sem bônus: " + q);
			if (r > 1) {
				var antes = Infusao.bonus(new Infusao.Pedra(q.elemento(), r - 1), a);
				String k = antes.keySet().iterator().next();
				c.assertTrue(Infusao.bonus(q, a).get(k) > antes.get(k), "não cresce: " + q + " " + k);
			}
		}
		PlayerEntity p = c.createMockPlayer(GameMode.SURVIVAL);
		Ficha f = Niveis.de(p);
		p.setStackInHand(Hand.MAIN_HAND, s("espada_fogo_3"));
		Bonus.contar(p);
		float d0 = f.bonus("dano"), def0 = f.bonus("defesa");
		p.setStackInHand(Hand.MAIN_HAND, Infusao.por(s("espada_fogo_3"), new Infusao.Pedra(Elemento.FOGO, 6)));
		Bonus.contar(p);
		c.assertTrue(Math.abs(f.bonus("dano") - d0 - 12) < 0.01 && f.bonus("fogo") >= 4, "arma: " + f.bonus);
		p.equipStack(EquipmentSlot.CHEST, Infusao.por(new ItemStack(Items.IRON_CHESTPLATE), new Infusao.Pedra(Elemento.TERRA, 6)));
		Bonus.contar(p);
		c.assertTrue(Math.abs(f.bonus("defesa") - def0 - 6) < 0.01, "armadura: " + f.bonus);
		p.setStackInHand(Hand.MAIN_HAND, ItemStack.EMPTY);
		Bonus.contar(p);
		c.assertTrue(Math.abs(f.bonus("dano") - d0) < 0.01, "o bônus ficou depois de guardar a arma");
		Niveis.esquecer(p.getUuid());
		p.discard();
		c.complete();
	}

	/** Trinta mil minérios quebrados: a sorte sai como o prometido. */
	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
	public void sorteDosMinerios(TestContext c) {
		var m = Registries.BLOCK.get(SwordMasters.id("minerio_fogo")).getDefaultState();
		var onde = c.getAbsolutePos(new BlockPos(1, 1, 1));
		TreeMap<Integer, Integer> v = new TreeMap<>();
		List<String> fora = new ArrayList<>();
		for (int i = 0; i < 30000; i++) for (ItemStack d : Block.getDroppedStacks(m, c.getWorld(), onde, null, null, new ItemStack(Items.NETHERITE_PICKAXE))) {
			var q = Infusao.gema(d) != null ? new Infusao.Pedra(Infusao.gema(d), 1) : Infusao.pedra(d);
			if (q == null || q.elemento() != Elemento.FOGO) fora.add(d.toString());
			else v.merge(q.r(), 1, Integer::sum);
		}
		System.out.println("SORTE " + v);
		c.assertTrue(fora.isEmpty(), "caiu outra coisa: " + fora);
		c.assertTrue(v.get(1) > 24000 && v.get(2) > 2500 && v.get(3) > 700 && v.get(4) > 150 && v.get(5) > 25, "sorte: " + v);
		c.complete();
	}
}
