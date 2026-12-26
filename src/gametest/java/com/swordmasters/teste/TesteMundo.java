package com.swordmasters.teste;

import com.swordmasters.SwordMasters;
import com.swordmasters.mundo.Masmorra;
import com.swordmasters.mundo.Planta;
import com.swordmasters.nivel.Ficha;
import com.swordmasters.nivel.Niveis;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.item.Items;
import net.minecraft.loot.LootTable;
import net.minecraft.loot.context.LootContextParameterSet;
import net.minecraft.loot.context.LootContextParameters;
import net.minecraft.loot.context.LootContextTypes;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.Box;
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
			if (p.tipo.equals("masmorra")) continue;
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

	@SuppressWarnings("removal")
	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "masmorra", tickLimit = 2400)
	public void masmorra(TestContext c) {
		ServerPlayerEntity p = c.createMockCreativeServerPlayerInWorld();
		Ficha f = Niveis.de(p);
		Masmorra.entrar(p, 2);
		c.assertTrue(!Masmorra.dentro(p), "entrou num andar fechado");
		Masmorra.entrar(p, 1);
		c.assertTrue(Masmorra.dentro(p) && p.getServerWorld().getRegistryKey() == Masmorra.MUNDO, "não entrou: " + Masmorra.dentro(p) + " " + p.getServerWorld().getRegistryKey().getValue() + " " + p.getServer().getWorld(Masmorra.MUNDO) + " " + p.getServerWorld().getDifficulty() + " " + p.getServer().getWorldRegistryKeys());
		ServerWorld m = p.getServerWorld();
		c.assertTrue(!m.getBlockState(p.getBlockPos().down()).isAir(), "sem chão");
		int[] ondas = {0};
		c.runAtEveryTick(() -> {
			if (c.getTick() % 10 != 0 || !Masmorra.dentro(p)) return;
			int[] s = Masmorra.estado(p);
			ondas[0] = Math.max(ondas[0], s[2]);
			if (s[1] == Masmorra.ONDA || s[1] == Masmorra.CHEFE)
				for (LivingEntity e : m.getEntitiesByClass(MobEntity.class, new Box(p.getBlockPos()).expand(40), LivingEntity::isAlive)) {
					e.timeUntilRegen = 0;
					e.damage(p.getDamageSources().playerAttack(p), 9_000_000);
				}
			if (s[1] != Masmorra.FIM) return;
			c.assertTrue(ondas[0] == 3, "ondas: " + ondas[0]);
			c.assertTrue(f.andar == 1 && f.fez.contains("andar1"), "andar não contou");
			c.assertTrue(p.getInventory().count(Items.DIAMOND) > 0 && p.getInventory().count(Masmorra.chave) > 0, "sem prêmios");
			Masmorra.subir(p);
			c.assertTrue(Masmorra.estado(p)[0] == 2, "não subiu");
			c.assertTrue(!Masmorra.podeMorrer(p), "morreu na masmorra");
			c.runAtTick(c.getTick() + 5, () -> {
				c.assertTrue(!Masmorra.dentro(p) && p.getServerWorld() == c.getWorld(), "não voltou para casa");
				p.networkHandler.onDisconnected(new net.minecraft.network.DisconnectionInfo(net.minecraft.text.Text.literal("fim")));
				c.complete();
			});
		});
	}
}
