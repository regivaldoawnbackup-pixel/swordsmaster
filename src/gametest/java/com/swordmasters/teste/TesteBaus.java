package com.swordmasters.teste;

import com.swordmasters.SwordMasters;
import com.swordmasters.mundo.Baus;
import com.swordmasters.raridade.Raridade;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.item.ItemStack;
import net.minecraft.loot.LootTable;
import net.minecraft.loot.context.LootContextParameterSet;
import net.minecraft.loot.context.LootContextParameters;
import net.minecraft.loot.context.LootContextTypes;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Abre cada baú centenas de vezes e conta o que o mod pôs nele. */
public class TesteBaus implements FabricGameTest {
	private static final int VEZES = 600;

	static List<ItemStack> abrir(ServerWorld w, Identifier id, long semente) {
		LootTable t = w.getServer().getReloadableRegistries().getLootTable(RegistryKey.of(RegistryKeys.LOOT_TABLE, id));
		if (t == LootTable.EMPTY) throw new IllegalStateException("baú que não existe: " + id);
		return t.generateLoot(new LootContextParameterSet.Builder(w).add(LootContextParameters.ORIGIN, Vec3d.ZERO).build(LootContextTypes.CHEST), semente);
	}

	private static boolean pronto(ItemStack s) {
		return s.getMaxCount() == 1 && Registries.ITEM.getId(s.getItem()).getPath().matches("(espada|adaga|martelo|arco|cajado|escudo|elmo|peitoral|calcas|botas|picareta|machado|pa|enxada|art)_.*");
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
	public void baus(TestContext c) {
		for (var k : net.minecraft.loot.LootTables.getAll()) {
			String n = k.getValue().getPath();
			// os prêmios comum, raro e único são partes do baú de prêmio
			if (n.startsWith("chests/") && !n.matches(".*(dispenser|reward_.*(common|rare|unique))")) c.assertTrue(Baus.JOGO.containsKey(n), "baú do jogo esquecido: " + n);
		}
		int[][] soma = new int[6][7];
		int[] abertos = new int[6], comAlgo = new int[6], pecas = new int[6];
		for (Map.Entry<String, Baus.Bau> e : Baus.JOGO.entrySet()) {
			int f = e.getValue().forca(), com = 0, pec = 0, doJogo = 0, maior = 0;
			int[] r = new int[7];
			var nomes = new TreeMap<String, Integer>();
			for (int k = 1; k <= VEZES; k++) {
				boolean tem = false;
				for (ItemStack s : abrir(c.getWorld(), Identifier.ofVanilla(e.getKey()), k * 7919L)) {
					var id = Registries.ITEM.getId(s.getItem());
					if (!id.getNamespace().equals(SwordMasters.MOD_ID)) {
						doJogo++;
						continue;
					}
					String n = id.getPath();
					Raridade q = Raridade.de(s);
					c.assertTrue(q != null && !n.matches("(selo|ovo|trindade|fusao|nucleo|chave_monarca|coracao_forja|dragonita|orbe_laminas).*"), "não devia sair de baú: " + n);
					tem = true;
					r[q.numero()]++;
					maior = Math.max(maior, q.numero());
					if (pronto(s)) {
						pec++;
						nomes.merge(n, 1, Integer::sum);
					}
				}
				if (tem) com++;
			}
			c.assertTrue(com > VEZES * 0.4 && doJogo > 0, e.getKey() + ": com itens do mod " + com + ", do jogo " + doJogo);
			c.assertTrue(maior <= (f == 1 ? 3 : f == 2 ? 4 : f == 3 ? 5 : 6), e.getKey() + " fraco demais para a raridade " + maior);
			if (f == 5) c.assertTrue(r[4] + r[5] + r[6] > r[1] + r[2] + r[3], e.getKey() + " forte demais para dar tão pouco");
			abertos[f] += VEZES;
			comAlgo[f] += com;
			pecas[f] += pec;
			for (int k = 1; k < 7; k++) soma[f][k] += r[k];
			System.out.println("LIMITE bau " + f + " " + e.getKey().substring(7) + " com " + com * 100 / VEZES + "% pecas " + pec * 100 / VEZES + "% raridades " + java.util.Arrays.toString(java.util.Arrays.copyOfRange(r, 1, 7))
					+ " tipos " + nomes.size() + " " + nomes.keySet().stream().limit(9).toList());
		}
		for (int f = 1; f <= 5; f++) System.out.println("LIMITE forca " + f + ": com itens " + comAlgo[f] * 100 / abertos[f] + "%, peca pronta " + pecas[f] * 1000 / abertos[f] / 10f + "%, por raridade "
				+ java.util.Arrays.toString(java.util.Arrays.copyOfRange(soma[f], 1, 7)) + " em " + abertos[f]);
		c.complete();
	}

	/** Os baús das estruturas do mod ganham a chance de uma peça pronta, e o sorteio muda de baú para baú. */
	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
	public void bausDoMod(TestContext c) {
		for (String n : List.of("vila_forja", "acampamento", "farao", "forte", "vigia")) {
			int p = 0;
			for (int k = 1; k <= VEZES; k++) for (ItemStack s : abrir(c.getWorld(), SwordMasters.id("bau/" + n), k * 104729L)) if (pronto(s)) p++;
			c.assertTrue(p > VEZES / 20, n + " sem peças: " + p);
			System.out.println("LIMITE bau do mod " + n + " pecas " + p * 100 / VEZES + "%");
		}
		var a = new java.util.HashSet<String>();
		for (int k = 1; k <= 30; k++) a.add(abrir(c.getWorld(), Identifier.ofVanilla("chests/ancient_city"), k * 31L).stream().filter(s -> Raridade.de(s) != null).map(ItemStack::toString).toList().toString());
		c.assertTrue(a.size() > 20, "baús iguais demais: " + a.size());
		c.complete();
	}

	/** O baú de verdade, posto no mundo, enche quando alguém abre. */
	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
	public void bauNoMundo(TestContext c) {
		BlockPos q = new BlockPos(1, 1, 1);
		int com = 0;
		for (int k = 1; k <= 40; k++) {
			c.setBlockState(q, net.minecraft.block.Blocks.AIR.getDefaultState());
			c.setBlockState(q, net.minecraft.block.Blocks.CHEST.getDefaultState());
			net.minecraft.block.entity.ChestBlockEntity b = c.getBlockEntity(q);
			b.setLootTable(net.minecraft.loot.LootTables.END_CITY_TREASURE_CHEST, k * 17L);
			b.generateLoot(null);
			boolean tem = false;
			for (int i = 0; i < b.size(); i++) tem |= Raridade.de(b.getStack(i)) != null;
			if (tem) com++;
			b.clear();
		}
		c.assertTrue(com == 40, "baús da End City com itens do mod: " + com);
		c.complete();
	}
}
