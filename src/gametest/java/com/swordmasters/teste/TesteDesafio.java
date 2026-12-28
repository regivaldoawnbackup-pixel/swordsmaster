package com.swordmasters.teste;

import com.swordmasters.SwordMasters;
import com.swordmasters.monstro.AjudaChefe;
import com.swordmasters.monstro.Monstro;
import com.swordmasters.monstro.Monstros;
import com.swordmasters.mundo.Masmorra;
import com.swordmasters.mundo.Recordes;
import com.swordmasters.nivel.Dificuldade;
import com.swordmasters.nivel.Ficha;
import com.swordmasters.nivel.Niveis;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.Registries;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.GameMode;

/** Chefes que acompanham o jogador, Pesadelo e masmorra sem fim. */
public class TesteDesafio implements FabricGameTest {
	private static PlayerEntity jogador(TestContext c) {
		PlayerEntity p = c.createMockPlayer(GameMode.SURVIVAL);
		p.setPosition(c.getAbsolutePos(new BlockPos(2, 1, 4)).toBottomCenterPos());
		p.setOnGround(true);
		return p;
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "forca", tickLimit = 40)
	public void chefesCrescemComOJogador(TestContext c) {
		PlayerEntity p = jogador(c);
		Ficha f = Niveis.de(p);
		f.dif = 1;
		f.nivel = 1;
		p.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(40);
		Monstro m = c.spawnEntity(Monstros.TIPOS.get("mestre"), new BlockPos(6, 1, 4));
		var z = c.spawnEntity(EntityType.HUSK, new BlockPos(6, 1, 6));
		m.setAiDisabled(true);
		float d0 = Dificuldade.dano(p, m), v0 = Dificuldade.vida(p, m), z0 = Dificuldade.dano(p, z);
		c.assertTrue(d0 == 1 && v0 == 1, "no começo é igual: " + d0 + " " + v0);
		p.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(600);
		float d1 = Dificuldade.dano(p, m);
		c.assertTrue(d1 > 5 && d1 < 10, "chefe não acompanha a vida: " + d1);
		c.assertTrue(Dificuldade.dano(p, z) == z0, "monstro comum não deve acompanhar a vida");
		f.dif = 0;
		c.assertTrue(Dificuldade.dano(p, m) == 1, "na Tranquila nada cresce");
		f.dif = 1;
		c.getWorld().spawnEntity(p);
		PlayerEntity q = jogador(c);
		c.getWorld().spawnEntity(q);
		float v2 = Dificuldade.vida(p, m);
		c.assertTrue(v2 > v0 * 1.6f && v2 < v0 * 1.8f, "em dupla o chefe aguenta mais: " + v2);
		p.discard();
		q.discard();
		c.complete();
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "pesadelo", tickLimit = 500)
	public void pesadelo(TestContext c) {
		PlayerEntity p = jogador(c);
		p.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(400);
		p.setHealth(400);
		c.getWorld().spawnEntity(p);
		Monstro m = c.spawnEntity(Monstros.TIPOS.get("colosso"), new BlockPos(6, 1, 4));
		m.setAiDisabled(true);
		Niveis.de(p).dif = 1;
		c.assertTrue(!AjudaChefe.querPesadelo(m, p), "Normal não chama o Pesadelo");
		Niveis.de(p).dif = 2;
		c.assertTrue(AjudaChefe.querPesadelo(m, p), "Pesadelo não chamou o Pesadelo");
		m.tornarPesadelo(c.getWorld());
		boolean[] feriu = new boolean[3];
		for (int k = 0; k < 3; k++) {
			int q = k;
			com.swordmasters.teste.Passo.em(c, 5 + k * 120, () -> {
				p.setHealth(400);
				AjudaChefe.pesadelo(m, q);
			});
			for (int d = 3; d < 116; d += 3) {
				double a = d * 0.1;
				com.swordmasters.teste.Passo.em(c, 5 + k * 120 + d, () -> {
					if (p.getHealth() < 400) feriu[q] = true;
					p.setHealth(400);
					// longe da luz, dando a volta no chefe
					double r = q == 2 ? 13 : 4;
					p.setPosition(m.getX() + Math.cos(a) * r, m.getY(), m.getZ() + Math.sin(a) * r);
				});
			}
		}
		com.swordmasters.teste.Passo.em(c, 370, () -> {
			c.assertTrue(feriu[0] && feriu[1] && feriu[2], "ataques do Pesadelo: " + java.util.Arrays.toString(feriu));
			p.setPosition(m.getX() - 2, m.getY(), m.getZ());
			m.timeUntilRegen = 0;
			m.damage(p.getDamageSources().playerAttack(p), 9_000_000);
		});
		com.swordmasters.teste.Passo.em(c, 400, () -> {
			var fr = Registries.ITEM.get(SwordMasters.id("fragmento_pesadelo"));
			int n = c.getWorld().getEntitiesByClass(ItemEntity.class, p.getBoundingBox().expand(20), e -> e.getStack().isOf(fr)).stream().mapToInt(e -> e.getStack().getCount()).sum() + p.getInventory().count(fr);
			c.assertTrue(n == 2, "fragmentos do Colosso: " + n);
			c.getWorld().getEntitiesByClass(ItemEntity.class, p.getBoundingBox().expand(20), e -> true).forEach(net.minecraft.entity.Entity::discard);
			p.discard();
			c.complete();
		});
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
	public void andares(TestContext c) {
		c.assertTrue(Masmorra.maldicao(3).isEmpty() && !Masmorra.maldicao(4).isEmpty() && Masmorra.maldicao(10).isEmpty(), "maldições no lugar errado");
		for (int i = 1; i <= 300; i++) {
			String s = Masmorra.chefe(i);
			c.assertTrue(Monstros.TIPOS.containsKey(s) && Monstros.ESPECIES.get(s).chefe(), "chefe do andar " + i + ": " + s);
			c.assertTrue(i % 10 == 0 != s.equals("carcereiro"), "andar " + i + " com " + s);
		}
		PlayerEntity p = jogador(c);
		Recordes.anotar(p, 7);
		Recordes.anotar(p, 5);
		c.assertTrue(Recordes.resumo(c.getWorld().getServer()).getInt("n0") == 7, "recorde: " + Recordes.resumo(c.getWorld().getServer()));
		c.complete();
	}
}
