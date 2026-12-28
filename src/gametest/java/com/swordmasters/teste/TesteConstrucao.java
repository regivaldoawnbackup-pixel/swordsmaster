package com.swordmasters.teste;

import com.google.gson.JsonParser;
import com.swordmasters.SwordMasters;
import com.swordmasters.mundo.Construcao;
import com.swordmasters.mundo.Planta;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockPos;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

/** Os blocos de construção: desenho, nome, receita, o que soltam, e as construções que os usam. */
public class TesteConstrucao implements FabricGameTest {
	private static boolean tem(String c) {
		return SwordMasters.class.getResource("/assets/swordmasters/" + c) != null;
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
	public void blocos(TestContext c) throws java.io.IOException {
		List<String> erros = new ArrayList<>();
		var feitos = new HashSet<Item>();
		var rm = c.getWorld().getRegistryManager();
		for (var r : c.getWorld().getServer().getRecipeManager().values()) feitos.add(r.value().getResult(rm).getItem());
		for (String l : new String[]{"pt_br", "en_us"}) try (var in = new InputStreamReader(SwordMasters.class.getResourceAsStream("/assets/swordmasters/lang/" + l + ".json"), StandardCharsets.UTF_8)) {
			var o = JsonParser.parseReader(in).getAsJsonObject();
			for (Block b : Construcao.BLOCOS.values()) if (!o.has(b.getTranslationKey())) erros.add("nome " + l + " " + b);
		}
		BlockPos pos = c.getAbsolutePos(new BlockPos(1, 1, 1));
		for (var e : Construcao.BLOCOS.entrySet()) {
			String n = e.getKey();
			Block b = e.getValue();
			if (!tem("blockstates/" + n + ".json") || !tem("models/item/" + n + ".json")) erros.add("desenho " + n);
			if (!Construcao.CLASSE.get(n).equals("eixo") && !feitos.contains(b.asItem())) erros.add("receita " + n);
			BlockState s = b.getDefaultState();
			if (s.isToolRequired() && !s.isIn(BlockTags.PICKAXE_MINEABLE)) erros.add("ferramenta " + n);
			if (!Construcao.CLASSE.get(n).equals("vidraca") && Block.getDroppedStacks(s, c.getWorld(), pos, null, null, new ItemStack(Items.NETHERITE_PICKAXE)).stream().noneMatch(i -> i.isOf(b.asItem()))) erros.add("solta " + n);
		}
		System.out.println("LIMITE construcao: " + Construcao.BLOCOS.size() + " blocos");
		c.assertTrue(erros.isEmpty(), "blocos de construção: " + erros);
		c.assertTrue(Construcao.BLOCOS.size() >= 100, "blocos: " + Construcao.BLOCOS.size());
		c.complete();
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
	public void colunas(TestContext c) {
		Block p = Construcao.BLOCOS.get("pilar_aco");
		for (int y = 1; y <= 4; y++) c.setBlockState(new BlockPos(1, y, 1), p);
		String[] certo = {"base", "meio", "meio", "topo"};
		for (int y = 1; y <= 4; y++) c.assertTrue(c.getBlockState(new BlockPos(1, y, 1)).get(Construcao.Parte.P).asString().equals(certo[y - 1]), "pilar na altura " + y + ": " + c.getBlockState(new BlockPos(1, y, 1)));
		c.setBlockState(new BlockPos(1, 4, 1), Blocks.AIR);
		c.assertTrue(c.getBlockState(new BlockPos(1, 3, 1)).get(Construcao.Parte.P) == Construcao.Parte.TOPO, "o capitel não desceu");
		c.complete();
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
	public void lugares(TestContext c) {
		List<String> sem = new ArrayList<>();
		var usados = new HashSet<Block>();
		for (Planta p : Planta.todas().values()) {
			boolean tem = false;
			for (BlockState s : p.blocos) if (Construcao.BLOCOS.containsValue(s.getBlock())) {
				tem = true;
				usados.add(s.getBlock());
			}
			if (!tem) sem.add(p.nome);
		}
		System.out.println("LIMITE construcoes: " + usados.size() + " blocos novos em " + (Planta.todas().size() - sem.size()) + " de " + Planta.todas().size() + " plantas; sem: " + sem);
		c.assertTrue(sem.size() <= 4 && usados.size() >= 60, "plantas sem bloco novo: " + sem + " usados " + usados.size());
		c.complete();
	}
}
