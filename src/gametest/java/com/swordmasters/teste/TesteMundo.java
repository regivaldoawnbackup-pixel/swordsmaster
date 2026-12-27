package com.swordmasters.teste;

import com.swordmasters.SwordMasters;
import com.swordmasters.mundo.Planta;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.loot.LootTable;
import net.minecraft.loot.context.LootContextParameterSet;
import net.minecraft.loot.context.LootContextParameters;
import net.minecraft.loot.context.LootContextTypes;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.Vec3d;

/** Estruturas, baús e a masmorra. */
public class TesteMundo implements FabricGameTest {
	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "estruturas")
	public void estruturas(TestContext c) {
		ServerWorld m = c.getWorld();
		var registro = m.getRegistryManager().get(RegistryKeys.STRUCTURE);
		int n = 0;
		for (Planta p : Planta.todas().values()) {
			for (int i = 0; i < p.ops.length; i += 7) c.assertTrue(p.ops[i] >= 0 && p.ops[i] < p.blocos.length && p.ops[i + 1] <= p.ops[i + 4], "caixa errada em " + p.nome);
			if (p.tipo.equals("masmorra") || p.tipo.equals("vila")) continue;
			n++;
			c.assertTrue(registro.containsId(SwordMasters.id(p.nome)), "estrutura sem registro: " + p.nome);
			c.assertTrue(p.monstros == 0 || net.minecraft.registry.Registries.ENTITY_TYPE.containsId(net.minecraft.util.Identifier.of(p.bicho)), "monstro de " + p.nome);
			if (p.baus.length == 0) continue;
			LootTable t = m.getServer().getReloadableRegistries().getLootTable(RegistryKey.of(RegistryKeys.LOOT_TABLE, SwordMasters.id("bau/" + p.nome)));
			c.assertTrue(t != LootTable.EMPTY, "baú vazio: " + p.nome);
			int itens = 0;
			for (int i = 0; i < 20; i++) itens += t.generateLoot(new LootContextParameterSet.Builder(m).add(LootContextParameters.ORIGIN, Vec3d.ZERO).build(LootContextTypes.CHEST)).size();
			c.assertTrue(itens > 60, "pouco saque em " + p.nome + ": " + itens);
		}
		c.assertTrue(n == 34 || n == 35, "estruturas: " + n);
		c.complete();
	}
}
