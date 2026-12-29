package com.swordmasters.teste;

import com.swordmasters.SwordMasters;
import com.swordmasters.classe.Habilidades;
import com.swordmasters.mundo.Duelo;
import com.swordmasters.mundo.Masmorra;
import com.swordmasters.nivel.Niveis;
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
import net.minecraft.world.World;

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

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "dp_duelo", tickLimit = 420)
	public void duelo(TestContext c) {
		ServerPlayerEntity a = jogador(c, 2), b = jogador(c, 5);
		for (ServerPlayerEntity p : new ServerPlayerEntity[]{a, b}) {
			p.giveItemStack(new ItemStack(item("moeda_alma"), 30));
			Niveis.de(p).nivel = 60;
		}
		Niveis.de(a).classe = "guerreiro";
		a.setHealth(7);
		Vec3d casa = a.getPos();
		Duelo.agir(a, "desafiar", "25 " + b.getNameForScoreboard());
		// os dois jogadores de mentira têm o mesmo nome; se o jogo achar o próprio, o desafio não sai
		if (a.getNameForScoreboard().equals(b.getNameForScoreboard())) Duelo.comecar(a, b, 25);
		else Duelo.agir(b, "aceitar", "");
		c.assertTrue(Duelo.fase(a) == Duelo.CONTAGEM && Duelo.fase(b) == Duelo.CONTAGEM, "o duelo não começou");
		c.assertTrue(moedas(a) == 5 && moedas(b) == 5, "a aposta não saiu: " + moedas(a) + " " + moedas(b));
		c.assertTrue(a.getServerWorld().getRegistryKey() == Masmorra.MUNDO && a.getHealth() == a.getMaxHealth(), "não foi para a arena");
		c.assertTrue(!b.damage(a.getDamageSources().playerAttack(a), 10), "não vale bater na contagem");
		Passo.em(c, 125, () -> {
			c.assertTrue(Duelo.fase(a) == Duelo.LUTA, "a luta não abriu: " + Duelo.fase(a));
			float antes = b.getHealth();
			b.timeUntilRegen = 0;
			b.damage(a.getDamageSources().playerAttack(a), 1_000_000);
			float tirou = antes - b.getHealth();
			c.assertTrue(tirou > 0 && tirou <= b.getMaxHealth() * 0.121f, "um golpe tirou " + tirou + " de " + b.getMaxHealth());
			// e a habilidade da classe também alcança o rival
			Vec3d q = b.getPos();
			a.refreshPositionAndAngles(q.x - 2, q.y, q.z, -90, 0);
			b.timeUntilRegen = 0;
			b.setHealth(b.getMaxHealth());
			com.swordmasters.Mana.somar(a, 9999);
			Habilidades.usarNa(a, 0);
		});
		Passo.em(c, 170, () -> {
			c.assertTrue(b.getHealth() < b.getMaxHealth(), "a habilidade não acertou o rival");
			for (int i = 0; i < 40 && Duelo.fase(b) == Duelo.LUTA; i++) {
				b.timeUntilRegen = 0;
				b.damage(a.getDamageSources().playerAttack(a), 1_000_000);
			}
			c.assertTrue(b.isAlive() && Duelo.fase(b) == Duelo.FIM, "quem cai não morre: " + b.getHealth());
			c.assertTrue(moedas(a) == 55 && moedas(b) == 5, "prêmio: " + moedas(a) + " " + moedas(b));
			var x = Duelo.nota(a.getServer(), a.getUuid());
			var y = Duelo.nota(a.getServer(), b.getUuid());
			c.assertTrue(x.pontos == 1016 && y.pontos == 984 && x.vitorias == 1 && y.derrotas == 1, "ranking: " + x.pontos + " " + y.pontos);
		});
		Passo.em(c, 290, () -> {
			c.assertTrue(Duelo.fase(a) == -1 && a.getServerWorld().getRegistryKey() == World.OVERWORLD && a.getPos().distanceTo(casa) < 1, "não voltou para casa: " + a.getPos());
			c.assertTrue(Math.abs(a.getHealth() - 7) < 2, "a vida de antes: " + a.getHealth());
			sair(a, b);
			c.complete();
		});
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "dp_sair", tickLimit = 420)
	public void saiuNoMeio(TestContext c) {
		ServerPlayerEntity a = jogador(c, 2), b = jogador(c, 5);
		for (ServerPlayerEntity p : new ServerPlayerEntity[]{a, b}) p.giveItemStack(new ItemStack(item("moeda_alma"), 10));
		Clas.agir(a, "criar", "Dupla" + (a.getId() % 1000));
		a.getServer().getScoreboard().addScoreHolderToTeam(b.getNameForScoreboard(), Clas.de(a));
		c.assertTrue(!Clas.podeFerir(b, a), "amigos de clã não se ferem fora da arena");
		Duelo.comecar(a, b, 10);
		Passo.em(c, 125, () -> {
			float antes = b.getHealth();
			b.timeUntilRegen = 0;
			b.damage(a.getDamageSources().playerAttack(a), 10);
			c.assertTrue(b.getHealth() < antes, "no duelo, amigos do mesmo clã podem lutar");
			sair(b);
			c.assertTrue(Duelo.fase(a) == Duelo.FIM && moedas(a) == 20, "quem sai do jogo perde: " + Duelo.fase(a) + " " + moedas(a));
			c.assertTrue(!Niveis.de(b).volta.isEmpty(), "quem saiu perdeu o caminho de casa");
		});
		Passo.em(c, 240, () -> {
			c.assertTrue(Duelo.fase(a) == -1 && a.getServerWorld().getRegistryKey() == World.OVERWORLD, "o outro não voltou");
			Clas.agir(a, "sair", "");
			sair(a);
			c.complete();
		});
	}
}
