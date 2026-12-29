package com.swordmasters.teste;

import com.swordmasters.Mana;
import com.swordmasters.Numeros;
import com.swordmasters.Rolamento;
import com.swordmasters.monstro.Monstro;
import com.swordmasters.monstro.Monstros;
import com.swordmasters.nivel.Niveis;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.GameMode;

/** 5.2: rolamento, esquiva perfeita e números de dano. */
public class TesteCombate implements FabricGameTest {
	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "rolamento", tickLimit = 260)
	public void rolamento(TestContext c) {
		PlayerEntity p = c.createMockPlayer(GameMode.SURVIVAL);
		p.setPosition(c.getAbsolutePos(new BlockPos(2, 1, 4)).toBottomCenterPos());
		var e = c.spawnEntity(EntityType.HUSK, new BlockPos(5, 1, 4));
		e.setAiDisabled(true);
		var fonte = p.getDamageSources().mobAttack(e);
		c.assertTrue(p.damage(fonte, 1), "parado, o golpe acerta");
		p.timeUntilRegen = 0;
		Mana.somar(p, -Mana.de(p));
		c.assertTrue(Rolamento.rolar(p, 0) && Rolamento.rolando(p), "não rolou");
		float vida = p.getHealth();
		c.assertTrue(!p.damage(fonte, 5) && p.getHealth() == vida, "rolando, o golpe passa");
		c.assertTrue(Rolamento.contra(p) && Mana.de(p) > 0 && Niveis.de(p).fez.contains("esquiva"), "esquiva perfeita: mana " + Mana.de(p));
		c.assertTrue(p.damage(p.getDamageSources().starve(), 1), "fome não se desvia");
		c.assertTrue(Math.abs(Rolamento.contraAtaque(p, e, 10) - 15) < 0.01f && Rolamento.contraAtaque(p, e, 10) == 10, "o contra-ataque vale uma vez");
		c.assertTrue(!Rolamento.rolar(p, 0), "não dá para rolar por cima do próprio rolamento");
		// a esquiva perfeita devolveu um: ainda há dois
		Passo.em(c, 12, () -> {
			p.timeUntilRegen = 0;
			c.assertTrue(!Rolamento.rolando(p) && p.damage(fonte, 1), "a proteção acaba");
			c.assertTrue(Rolamento.rolar(p, 0), "o segundo");
		});
		Passo.em(c, 24, () -> c.assertTrue(Rolamento.rolar(p, 0), "o terceiro, que a esquiva devolveu"));
		Passo.em(c, 36, () -> {
			c.assertTrue(!Rolamento.rolar(p, 0), "sem fôlego");
			c.getWorld().spawnEntity(p);
		});
		Passo.em(c, 240, () -> {
			// só jogadores ligados ao servidor recuperam o fôlego sozinhos; aqui basta não estourar
			p.discard();
			c.complete();
		});
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "numeros", tickLimit = 60)
	public void numeros(TestContext c) {
		PlayerEntity p = c.createMockPlayer(GameMode.SURVIVAL);
		Niveis.de(p).dif = 0;
		var e = c.spawnEntity(EntityType.HUSK, new BlockPos(5, 1, 4));
		c.assertTrue(Math.abs(Numeros.valor(p, e, 7) - 7) < 0.01f, "monstro comum: " + Numeros.valor(p, e, 7));
		Monstro m = c.spawnEntity(Monstros.TIPOS.get("mestre"), new BlockPos(4, 1, 4));
		m.setAiDisabled(true);
		m.damage(p.getDamageSources().playerAttack(p), 20);
		float tirou = m.getMaxHealth() - m.getHealth(), mostra = Numeros.valor(p, m, tirou);
		System.out.println("NUMEROS chefe tirou " + tirou + " mostra " + mostra);
		c.assertTrue(mostra > 10 && mostra < 60, "o número no chefe segue a força do golpe: " + mostra);
		m.discard();
		e.discard();
		c.complete();
	}
}
