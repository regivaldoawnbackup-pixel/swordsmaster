package com.swordmasters.teste;

import com.swordmasters.SwordMasters;
import com.swordmasters.monstro.Monstros;
import com.swordmasters.mundo.Planta;
import com.swordmasters.mundo.Reino;
import com.swordmasters.nivel.Bestiario;
import com.swordmasters.nivel.Niveis;
import com.swordmasters.raridade.Raridade;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.GameMode;
import net.minecraft.world.Heightmap;
import net.minecraft.world.biome.source.FixedBiomeSource;
import net.minecraft.world.gen.chunk.ChunkGeneratorSettings;
import net.minecraft.world.gen.chunk.NoiseChunkGenerator;
import net.minecraft.world.gen.noise.NoiseConfig;

import java.util.List;

/** O Reino Partido, da 4.0: registro, terreno sondado sem criar o mundo, blocos e páginas. */
public class TesteReino implements FabricGameTest {
	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
	public void terreno(TestContext c) {
		var r = c.getWorld().getRegistryManager();
		for (String b : Reino.BIOMAS) {
			var bioma = r.get(RegistryKeys.BIOME).get(Reino.bioma(b));
			c.assertTrue(bioma != null, "bioma " + b);
			var nascem = bioma.getSpawnSettings().getSpawnEntries(net.minecraft.entity.SpawnGroup.MONSTER).getEntries();
			c.assertTrue(nascem.size() >= 2 && nascem.stream().allMatch(e -> Registries.ENTITY_TYPE.getId(e.type).getNamespace().equals(SwordMasters.MOD_ID)), "quem nasce em " + b + ": " + nascem.size());
		}
		var ajuste = r.get(RegistryKeys.CHUNK_GENERATOR_SETTINGS).getEntry(RegistryKey.of(RegistryKeys.CHUNK_GENERATOR_SETTINGS, SwordMasters.id("reino"))).orElseThrow();
		var g = new NoiseChunkGenerator(new FixedBiomeSource(r.get(RegistryKeys.BIOME).entryOf(Reino.bioma("campos_laminas"))), ajuste);
		ChunkGeneratorSettings v = ajuste.value();
		int vazio = 0, n = 0, soma = 0, baixo = 999, alto = 0, grosso = 0;
		var tela = net.minecraft.world.HeightLimitView.create(0, 256);
		for (long semente : new long[]{1, 77, 4242}) {
			var ruido = NoiseConfig.create(v, r.getWrapperOrThrow(RegistryKeys.NOISE_PARAMETERS), semente);
			for (int x = -640; x <= 640; x += 40) for (int z = -640; z <= 640; z += 40) {
				int y = g.getHeight(x, z, Heightmap.Type.WORLD_SURFACE_WG, tela, ruido);
				n++;
				if (y < 10) {
					vazio++;
					continue;
				}
				soma += y;
				baixo = Math.min(baixo, y);
				alto = Math.max(alto, y);
				var coluna = g.getColumnSample(x, z, tela, ruido);
				for (int k = 0; k < 256; k++) if (!coluna.getState(k).isAir()) grosso++;
			}
		}
		System.out.println("LIMITE reino: " + n + " colunas, vazio " + vazio * 100 / n + "%, altura media " + soma / Math.max(1, n - vazio) + " de " + baixo + " a " + alto + ", espessura " + grosso / Math.max(1, n - vazio));
		c.assertTrue(vazio * 100 / n >= 8 && vazio * 100 / n <= 45, "vazio demais ou de menos: " + vazio * 100 / n + "%");
		c.assertTrue(soma / (n - vazio) > 70 && soma / (n - vazio) < 130, "altura média " + soma / (n - vazio));
		c.complete();
	}

	/** O portal acende só em moldura fechada, some inteiro quando ela quebra, e não acende com buraco. */
	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
	public void portal(TestContext c) {
		ServerWorld m = c.getWorld();
		BlockPos q = c.getAbsolutePos(new BlockPos(3, 2, 3));
		var aco = com.swordmasters.raridade.Raridade.item("tijolos_aco");
		Block b = Block.getBlockFromItem(aco);
		for (boolean deitado : new boolean[]{false, true}) {
			for (int x = -1; x <= 2; x++) for (int y = -1; y <= 3; y++) if (x < 0 || x == 2 || y < 0 || y == 3) m.setBlockState(deitado ? q.add(0, y, x) : q.add(x, y, 0), b.getDefaultState());
			BlockPos furo = q.up(3);
			m.setBlockState(furo, Blocks.STONE.getDefaultState());
			c.assertTrue(!com.swordmasters.mundo.PortalReino.acender(m, q), "acendeu com pedra na moldura");
			m.setBlockState(furo, b.getDefaultState());
			c.assertTrue(com.swordmasters.mundo.PortalReino.acender(m, q.up()), "não acendeu");
			int n = 0;
			for (BlockPos k : BlockPos.iterate(q.add(-2, -2, -2), q.add(3, 4, 3))) if (m.getBlockState(k).isOf(com.swordmasters.mundo.PortalReino.bloco)) n++;
			c.assertTrue(n == 6, "blocos do portal: " + n);
			m.setBlockState(furo, Blocks.AIR.getDefaultState());
			for (BlockPos k : BlockPos.iterate(q.add(-2, -2, -2), q.add(3, 4, 3))) {
				c.assertTrue(!m.getBlockState(k).isOf(com.swordmasters.mundo.PortalReino.bloco), "sobrou portal em " + k);
				m.setBlockState(k, Blocks.AIR.getDefaultState());
			}
		}
		c.complete();
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
	public void blocosELugares(TestContext c) {
		ServerWorld m = c.getWorld();
		BlockPos q = new BlockPos(1, 1, 1);
		for (var e : Reino.BLOCOS.entrySet()) {
			var l = Block.getDroppedStacks(e.getValue().getDefaultState(), m, c.getAbsolutePos(q), null, null, com.swordmasters.raridade.Raridade.item("picareta_fogo").getDefaultStack());
			if (!e.getKey().startsWith("folhas_") && !e.getKey().equals("capim_prata")) c.assertTrue(!l.isEmpty(), "não solta nada: " + e.getKey());
			if (e.getKey().equals("minerio_reinita")) c.assertTrue(l.get(0).isOf(Raridade.item("reinita")), "o minério solta Reinita");
			c.assertTrue(SwordMasters.class.getResource("/assets/swordmasters/blockstates/" + e.getKey() + ".json") != null, "sem desenho: " + e.getKey());
		}
		c.assertTrue(!new ItemStack(Items.IRON_PICKAXE).isSuitableFor(Reino.BLOCOS.get("minerio_reinita").getDefaultState()) && new ItemStack(Items.DIAMOND_PICKAXE).isSuitableFor(Reino.BLOCOS.get("minerio_reinita").getDefaultState()), "picareta da Reinita");
		var fixos = m.getRegistryManager();
		for (String k : List.of("armadura_vazia", "cervo_lamina", "rastejante_cristal", "forjado", "lamina_viva", "rei_partido")) {
			Planta p = Planta.de(k);
			c.assertTrue(p != null && fixos.get(RegistryKeys.STRUCTURE).containsId(SwordMasters.id(k)) && Monstros.TIPOS.containsKey(k), "lugar " + k);
			c.assertTrue(Bestiario.lista(k.equals("rei_partido")).contains(k), "bestiário " + k);
		}
		for (String f : List.of("espigao_cristal", "espada_petrea", "coluna_brasa")) {
			var x = fixos.get(RegistryKeys.CONFIGURED_FEATURE).get(SwordMasters.id(f));
			BlockPos o = c.getAbsolutePos(new BlockPos(3, 2, 3));
			c.assertTrue(x != null && x.generate(m, m.getChunkManager().getChunkGenerator(), Random.create(5), o), "não cresceu: " + f);
			boolean tem = false;
			for (BlockPos p : BlockPos.iterate(o.add(-4, 0, -4), o.add(4, 8, 4))) {
				tem |= !m.isAir(p);
				m.setBlockState(p, Blocks.AIR.getDefaultState());
			}
			c.assertTrue(tem, "nada no chão: " + f);
		}
		c.complete();
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
	public void paginas(TestContext c) {
		PlayerEntity p = c.createMockPlayer(GameMode.SURVIVAL);
		for (int i = 1; i <= Reino.PAGINAS; i++) {
			p.setStackInHand(Hand.MAIN_HAND, new ItemStack(Raridade.item("pagina_rei_" + i)));
			p.getMainHandStack().use(c.getWorld(), p, Hand.MAIN_HAND);
			c.assertTrue(Reino.lidas(Niveis.de(p)) == i, "página " + i);
		}
		int achou = 0;
		for (int k = 1; k <= 200; k++) for (ItemStack s : TesteBaus.abrir(c.getWorld(), SwordMasters.id("bau/forjado"), k * 91L)) if (Registries.ITEM.getId(s.getItem()).getPath().startsWith("pagina_rei_")) achou++;
		c.assertTrue(achou > 60 && achou < 140, "páginas nos baús: " + achou);
		c.complete();
	}
}
