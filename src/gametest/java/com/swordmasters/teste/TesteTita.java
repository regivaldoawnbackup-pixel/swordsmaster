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

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "tita", tickLimit = 11900)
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
		Passo.em(c, 10, () -> {
			c.assertTrue(t.parte(-1) != null && t.parte(1) != null, "os dois punhos nasceram");
			for (int k = -1; k <= 1; k += 2) c.assertTrue(t.parte(k).getPos().distanceTo(t.getPos().add(t.punho(k, 0))) < 1.5, "o punho está na mão");
			float v = t.getHealth();
			golpe(p, t, 9999);
			c.assertTrue(t.getHealth() == v, "a pedra não quebra");
		});
		// uma luta inteira, com golpes de quem está no nível 130 num ritmo comum: dois punhos, núcleo, e de novo
		long[] punho = {0}; // quando o primeiro quebrou
		int[] visto = {0};
		for (int i = 0; i < 900; i++) Passo.em(c, 20 + i * 13, () -> {
			if (t.isDead()) return;
			p.setHealth(1000);
			p.setPosition(o.add(0, 0, 10));
			if (t.exposto()) {
				c.assertTrue(t.quebrado(-1) && t.quebrado(1), "só com os dois quebrados");
				if (t.parte(0) == null) return;
				float v = t.getHealth();
				golpe(p, t.parte(0), 260);
				float v2 = t.getHealth();
				c.assertTrue(v2 < v, "bater no núcleo fere o Titã");
				golpe(p, t, 260);
				c.assertTrue(t.getHealth() == v2, "o golpe em área vale uma vez só");
				if (t.ciclo() != visto[0]) System.out.println("TITA ciclo " + t.ciclo() + " no tick " + c.getTick() + ", o golpe tira " + (v - v2) + " de " + v);
				visto[0] = t.ciclo();
			} else for (int k = -1; k <= 1; k += 2) if (t.parte(k) != null && !t.quebrado(k) && t.parte(k).isAlive()) {
				golpe(p, t.parte(k), 260);
				if (t.quebrado(k) && punho[0] == 0) punho[0] = c.getTick();
				break;
			}
			if (!t.isDead()) return;
			System.out.println("TITA primeiro punho em " + punho[0] / 20 + " s; caiu em " + c.getTick() / 20 + " s, com " + t.ciclo() + " ciclos");
			c.assertTrue(punho[0] > 160 && punho[0] < 900, "quanto o punho aguenta: " + punho[0]);
			c.assertTrue(t.ciclo() >= 2 && t.ciclo() <= 5, "ciclos: " + t.ciclo());
			c.assertTrue(t.parte(-1).isRemoved() && t.parte(0).isRemoved(), "caiu inteiro");
			p.discard();
			c.complete();
		});
	}
}
