package com.swordmasters.teste;

import com.swordmasters.monstro.Monstros;
import com.swordmasters.monstro.ParteTita;
import com.swordmasters.monstro.Tita;
import com.swordmasters.mundo.Planta;
import com.swordmasters.nivel.Niveis;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameMode;

/** 6.5: o Titã das Eras, com os punhos que quebram e o núcleo. */
public class TesteTita implements FabricGameTest {
	private static void golpe(PlayerEntity p, net.minecraft.entity.LivingEntity e, float d) {
		e.timeUntilRegen = 0;
		e.damage(p.getDamageSources().playerAttack(p), d);
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "tita", tickLimit = 3000)
	public void partes(TestContext c) {
		c.assertTrue(Planta.de("arena_tita").ops.length > 0, "a arena");
		PlayerEntity p = c.createMockPlayer(GameMode.SURVIVAL);
		Niveis.de(p).nivel = 130;
		Niveis.de(p).dif = 1;
		p.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(1000);
		p.setHealth(1000);
		Vec3d o = c.getAbsolute(new Vec3d(4, 1, 4));
		p.setPosition(o.add(0, 0, 10));
		c.getWorld().spawnEntity(p);
		Tita t = (Tita) Monstros.TIPOS.get("tita_eras").create(c.getWorld());
		t.refreshPositionAndAngles(o.x, o.y - Tita.CHAO, o.z - 10, 0, 0);
		c.getWorld().spawnEntity(t);
		int[] quando = {0, 0};
		float[] vida = {0};
		Passo.em(c, 10, () -> {
			c.assertTrue(t.parte(-1) != null && t.parte(1) != null, "os dois punhos nasceram");
			for (int k = -1; k <= 1; k += 2) c.assertTrue(t.parte(k).getPos().distanceTo(t.getPos().add(t.punho(k, 0))) < 1.5, "o punho está na mão");
			float v = t.getHealth();
			golpe(p, t, 9999);
			c.assertTrue(t.getHealth() == v, "a pedra não quebra");
		});
		// golpes de quem está no nível 130, num ritmo comum
		for (int i = 0; i < 120; i++) Passo.em(c, 20 + i * 13, () -> {
			for (int k = 0; k < 2; k++) {
				ParteTita x = t.parte(k == 0 ? -1 : 1);
				if (t.quebrado(k == 0 ? -1 : 1) || k == 1 && quando[0] == 0) continue;
				golpe(p, x, 260);
				if (t.quebrado(k == 0 ? -1 : 1)) quando[k] = (int) c.getTick();
			}
		});
		int fim = 20 + 120 * 13;
		Passo.em(c, fim - 1, () -> {
			System.out.println("TITA punhos em " + (quando[0] - 20) + " e " + (quando[1] - quando[0]) + " ticks");
			c.assertTrue(quando[0] > 100 && quando[1] > 0, "quanto cada punho aguenta: " + quando[0] + " " + quando[1]);
		});
		boolean[] viu = {false};
		for (int i = 60; i < fim + 500; i++) Passo.em(c, i, () -> {
			if (!t.exposto() || viu[0]) return;
			viu[0] = true;
			c.assertTrue(t.quebrado(-1) && t.quebrado(1), "só com os dois quebrados");
			vida[0] = t.getHealth();
			golpe(p, t, 260);
			c.assertTrue(t.getHealth() < vida[0], "o núcleo sente");
			c.runAtTick(c.getTick() + 5, () -> {
				float v = t.getHealth();
				c.assertTrue(t.parte(0) != null, "o alvo do núcleo está na beira da arena");
				golpe(p, t.parte(0), 260);
				golpe(p, t, 260);
				c.assertTrue(t.getHealth() < v && t.getHealth() > v - 1.6f * (vida[0] - v), "bater no núcleo fere o Titã, uma vez só por golpe: " + vida[0] + " " + v + " " + t.getHealth());
			});
			System.out.println("TITA golpe no núcleo tira " + (vida[0] - t.getHealth()) + " de " + t.getMaxHealth());
			c.runAtTick(c.getTick() + Tita.EXPOSTO + 20, () -> {
				c.assertTrue(!t.quebrado(-1) && !t.quebrado(1) && t.parte(1).isAlive(), "os braços voltam");
				float v = t.getHealth();
				golpe(p, t, 9999);
				c.assertTrue(t.getHealth() == v, "e o núcleo se fecha");
				t.kill();
				c.assertTrue(t.isDead() && t.parte(1).isRemoved(), "caiu inteiro");
				p.discard();
				c.complete();
			});
		});
	}
}
