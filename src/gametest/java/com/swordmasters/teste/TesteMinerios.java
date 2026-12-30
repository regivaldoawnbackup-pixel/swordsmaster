package com.swordmasters.teste;

import com.swordmasters.SwordMasters;
import com.swordmasters.mundo.Minerios;
import com.swordmasters.raridade.Infusao;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.AmethystClusterBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.gen.feature.ConfiguredFeature;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Os minérios da 4.3: filões do tamanho certo, cristais presos na pedra e geodos cheios. */
public class TesteMinerios implements FabricGameTest {
	private static final Map<String, Block> PEDRA = Map.of("caos", Blocks.NETHERRACK, "violanio", Blocks.NETHERRACK, "astral", Blocks.END_STONE, "vazio", Blocks.END_STONE, "douranio", Blocks.END_STONE, "rubranio", Blocks.END_STONE);

	private static ConfiguredFeature<?, ?> feitio(ServerWorld w, String n) {
		return w.getRegistryManager().get(RegistryKeys.CONFIGURED_FEATURE).get(SwordMasters.id(n));
	}

	private static void cubo(ServerWorld w, BlockPos o, int k, BlockState s) {
		for (BlockPos q : BlockPos.iterate(o.add(-k, -k, -k), o.add(k, k, k))) w.setBlockState(q, s, 2 | 16);
	}

	private static Map<String, Integer> conta(ServerWorld w, BlockPos o, int k, List<String> soltos) {
		Map<String, Integer> n = new TreeMap<>();
		for (BlockPos q : BlockPos.iterate(o.add(-k, -k, -k), o.add(k, k, k))) {
			BlockState s = w.getBlockState(q);
			String i = Registries.BLOCK.getId(s.getBlock()).getPath();
			if (i.startsWith("minerio_")) n.merge("minerio", 1, Integer::sum);
			if (s.getBlock() instanceof Minerios.Cristal) {
				n.merge("cristal", 1, Integer::sum);
				if (!s.canPlaceAt(w, q)) soltos.add(i + " " + q.toShortString() + " " + s.get(AmethystClusterBlock.FACING));
			}
		}
		return n;
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, tickLimit = 200)
	public void filoes(TestContext c) {
		ServerWorld w = c.getWorld();
		BlockPos o = new BlockPos(c.getAbsolutePos(BlockPos.ORIGIN).getX(), 90, c.getAbsolutePos(BlockPos.ORIGIN).getZ());
		List<String> erros = new ArrayList<>(), soltos = new ArrayList<>();
		for (String t : List.of("terra", "fogo", "luz", "vazio", "caos", "cinzanio", "azuranio", "violanio", "rubranio", "astral")) {
			int total = 0, vezes = 12;
			for (int v = 0; v < vezes; v++) {
				cubo(w, o, 11, PEDRA.getOrDefault(t, Blocks.STONE).getDefaultState());
				feitio(w, "veio_" + t).generate(w, w.getChunkManager().getChunkGenerator(), Random.create(v * 31L + t.hashCode()), o);
				total += conta(w, o, 11, soltos).getOrDefault("minerio", 0);
			}
			double media = total / (double) vezes;
			System.out.printf(java.util.Locale.ROOT, "LIMITE filao %s: %.1f por filão%n", t, media);
			if (media < 2.5 || media > 12) erros.add(t + " " + media);
		}
		// na parede de uma caverna, os cristais nascem para fora
		int cristais = 0;
		for (int v = 0; v < 15; v++) {
			cubo(w, o, 11, Blocks.STONE.getDefaultState());
			for (BlockPos q : BlockPos.iterate(o.add(-11, 1, -11), o.add(11, 11, 11))) w.setBlockState(q, Blocks.AIR.getDefaultState(), 2 | 16);
			feitio(w, "veio_gelo").generate(w, w.getChunkManager().getChunkGenerator(), Random.create(v), o);
			cristais += conta(w, o, 11, soltos).getOrDefault("cristal", 0);
		}
		cubo(w, o, 11, Blocks.AIR.getDefaultState());
		System.out.println("LIMITE filao cristais na caverna: " + cristais + " em 15");
		c.assertTrue(erros.isEmpty() && soltos.isEmpty() && cristais >= 10, "filões: " + erros + " soltos " + soltos + " cristais " + cristais);
		c.complete();
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, tickLimit = 200)
	public void geodos(TestContext c) {
		ServerWorld w = c.getWorld();
		BlockPos o = new BlockPos(c.getAbsolutePos(BlockPos.ORIGIN).getX(), 130, c.getAbsolutePos(BlockPos.ORIGIN).getZ());
		List<String> erros = new ArrayList<>(), soltos = new ArrayList<>();
		for (String g : List.of("geodo_mundo", "geodo_nether", "geodo_fim")) for (int v = 0; v < 6; v++) {
			cubo(w, o, 9, (g.endsWith("mundo") ? Blocks.STONE : g.endsWith("fim") ? Blocks.END_STONE : Blocks.NETHERRACK).getDefaultState());
			boolean fez = feitio(w, g).generate(w, w.getChunkManager().getChunkGenerator(), Random.create(v * 7L), o);
			var n = conta(w, o, 9, soltos);
			System.out.println("LIMITE " + g + " " + n);
			if (!fez || n.getOrDefault("minerio", 0) < 12 || n.getOrDefault("cristal", 0) < 6 || !w.getBlockState(o).isAir()) erros.add(g + " " + n);
		}
		cubo(w, o, 9, Blocks.AIR.getDefaultState());
		c.assertTrue(erros.isEmpty() && soltos.isEmpty(), "geodos: " + erros + " soltos " + soltos);
		c.complete();
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
	public void cristais(TestContext c) {
		BlockPos p = new BlockPos(2, 2, 2), a = c.getAbsolutePos(p);
		c.setBlockState(p.down(), Blocks.STONE);
		for (String e : Minerios.ELEMENTOS) {
			Block b = Minerios.CRISTAIS.get(e);
			c.assertTrue(w(c).getRegistryManager().get(RegistryKeys.PLACED_FEATURE).containsId(SwordMasters.id("veio_" + e + "_rico")), "sem veio rico: " + e);
			int gemas = 0;
			for (int i = 0; i < 200; i++) for (ItemStack s : Block.getDroppedStacks(b.getDefaultState(), w(c), a, null, null, new ItemStack(Items.IRON_PICKAXE))) {
				c.assertTrue((net.minecraft.registry.Registries.ITEM.getId(s.getItem()).getPath() + "_").matches("(gema|pedra)_" + e + "_.*"), "cristal solta " + s);
				gemas += s.getCount();
			}
			c.assertTrue(gemas > 45 && gemas < 120, "cristal " + e + " soltou " + gemas + " em 200");
			c.assertTrue(SwordMasters.class.getResource("/assets/swordmasters/models/block/minerio_" + e + "_b.json") != null && SwordMasters.class.getResource("/assets/swordmasters/blockstates/cristal_" + e + ".json") != null, "sem desenho: " + e);
		}
		c.setBlockState(p, Minerios.CRISTAIS.get("fogo").getDefaultState());
		c.setBlockState(p.down(), Blocks.AIR);
		com.swordmasters.teste.Passo.em(c, 3, () -> {
			c.assertTrue(c.getBlockState(p).isAir(), "cristal ficou no ar");
			c.complete();
		});
	}

	private static ServerWorld w(TestContext c) {
		return c.getWorld();
	}
}
