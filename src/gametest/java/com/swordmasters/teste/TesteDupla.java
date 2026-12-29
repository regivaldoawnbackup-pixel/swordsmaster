package com.swordmasters.teste;

import com.swordmasters.SwordMasters;
import com.swordmasters.mundo.Duelo;
import com.swordmasters.vila.Clas;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameMode;

/** 5.1: dois jogadores de verdade no servidor, com duelo, aposta, clã e desistência. */
public class TesteDupla implements FabricGameTest {
	private static Item item(String n) {
		return Registries.ITEM.get(SwordMasters.id(n));
	}

	private static ServerPlayerEntity jogador(TestContext c, int x) {
		ServerPlayerEntity p = c.createMockCreativeServerPlayerInWorld();
		p.changeGameMode(GameMode.SURVIVAL);
		Vec3d q = c.getAbsolutePos(new BlockPos(x, 1, 4)).toBottomCenterPos();
		p.refreshPositionAndAngles(q.x, q.y, q.z, 0, 0);
		p.getInventory().clear();
		return p;
	}

	private static int moedas(ServerPlayerEntity p) {
		return p.getInventory().count(item("moeda_alma"));
	}

	private static void sair(ServerPlayerEntity... l) {
		for (ServerPlayerEntity p : l) p.getServer().getPlayerManager().remove(p);
	}

	/** O servidor dos testes não tem a dimensão da arena; a luta inteira é jogada no teste com dois jogos abertos (Dupla). */
	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "dp_duelo", tickLimit = 60)
	public void duelo(TestContext c) {
		ServerPlayerEntity a = jogador(c, 2), b = jogador(c, 5);
		for (ServerPlayerEntity p : new ServerPlayerEntity[]{a, b}) p.giveItemStack(new ItemStack(item("moeda_alma"), 30));
		int x = moedas(a), y = moedas(b);
		Duelo.comecar(a, b, 25);
		Duelo.agir(b, "aceitar", "");
		Duelo.agir(b, "desistir", "");
		c.assertTrue(Duelo.fase(a) == -1 && moedas(a) == x && moedas(b) == y, "sem arena, ninguém paga: " + moedas(a) + " " + moedas(b));
		c.assertTrue(!Duelo.inimigos(a, b) && !Duelo.dentro(a), "sem luta, ninguém é rival");
		float cheia = b.getMaxHealth();
		c.assertTrue(Math.abs(Duelo.limitar(b, 1_000_000) - cheia * 0.12f) < 0.01f && Math.abs(Duelo.limitar(b, 2) - 0.8f) < 0.01f, "força dos golpes na arena");
		Clas.agir(a, "criar", "Dupla" + (a.getId() % 1000));
		a.getServer().getScoreboard().addScoreHolderToTeam(b.getNameForScoreboard(), Clas.de(a));
		c.assertTrue(!Clas.podeFerir(b, a), "amigos de clã não se ferem");
		Clas.agir(a, "sair", "");
		sair(a, b);
		c.complete();
	}
}
