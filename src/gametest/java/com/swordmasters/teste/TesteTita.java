package com.swordmasters.teste;

import com.swordmasters.Mana;
import com.swordmasters.classe.Habilidades;
import com.swordmasters.monstro.Monstros;
import com.swordmasters.monstro.ParteTita;
import com.swordmasters.monstro.Tita;
import com.swordmasters.mundo.Planta;
import com.swordmasters.nivel.Niveis;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameMode;

/** 6.5: lutas inteiras com o Titã das Eras, com o equipamento de verdade de cada nível. */
public class TesteTita implements FabricGameTest {
	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "tita100", tickLimit = 12000)
	public void nivel100(TestContext c) {
		c.assertTrue(Planta.de("arena_tita").ops.length > 0, "a arena");
		lutar(c, "nivel 100", 20000);
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "tita200", tickLimit = 12000)
	public void nivel200(TestContext c) {
		lutar(c, "nivel 200", 24000);
	}

	private static void lutar(TestContext c, String perfil, int onde) {
		ServerWorld m = c.getWorld();
		Vec3d o = new Vec3d(onde + 0.5, 100, onde + 0.5); // longe dos outros testes, que ele enxerga 46 blocos em volta
		for (int x = -4; x <= 4; x++) for (int z = -4; z <= 4; z++) m.setChunkForced((onde >> 4) + x, (onde >> 4) + z, true);
		PlayerEntity p = c.createMockPlayer(GameMode.SURVIVAL);
		p.setNoGravity(true);
		p.setPosition(o);
		Tita t = (Tita) Monstros.TIPOS.get("tita_eras").create(m);
		t.refreshPositionAndAngles(o.x, o.y - Tita.CHAO, o.z - Tita.LONGE, 0, 0);
		int[] n = {0, 0, 0, 0}; // ciclo já visto, tick do primeiro punho, golpes, já conferiu
		Passo.em(c, 60, () -> {
			m.spawnEntity(p);
			m.spawnEntity(t);
			TesteEquilibrio.vestir(p, TesteEquilibrio.PERFIS.stream().filter(q -> q.nome().equals(perfil)).findFirst().orElseThrow());
		});
		Passo.em(c, 90, () -> {
			c.assertTrue(t.parte(-1) != null && t.parte(1) != null, "os dois punhos nasceram");
			for (int k = -1; k <= 1; k += 2) c.assertTrue(t.parte(k).getPos().distanceTo(t.getPos().add(t.punho(k, 0))) < 1.5, "o punho está na mão");
			float v = t.getHealth();
			t.damage(p.getDamageSources().playerAttack(p), 9999);
			c.assertTrue(t.getHealth() == v, "a pedra não quebra");
		});
		for (int i = 100; i < 11900; i++) {
			int q = i;
			Passo.em(c, i, () -> {
				if (n[3] > 0) return;
				if (!t.isDead()) { // ele também pode cair entre um golpe e outro, por um efeito que veio depois
				p.setHealth(p.getMaxHealth());
				p.setVelocity(Vec3d.ZERO);
				ParteTita x = t.exposto() ? t.parte(0) : t.parte(-1) != null && !t.quebrado(-1) ? t.parte(-1) : t.quebrado(1) ? null : t.parte(1);
				if (x == null || !x.isAlive()) return;
				p.setPosition(x.getPos().add(0, 0, 4));
				p.setYaw(180);
				p.setPitch(5);
				// três segundos batendo, dois desviando
				if (q % 100 >= 60) return;
				if (q % 5 == 0) {
					Mana.somar(p, (float) (Niveis.de(p).manaPorSegundo() / 4));
					p.getMainHandStack().use(m, p, Hand.MAIN_HAND);
					Habilidades.usarNa(p, 0);
				}
				if (p.getAttackCooldownProgress(0) >= 1) {
					float v = t.getHealth();
					n[2]++;
					p.attack(x);
					if (x.lado == 0 && n[0] != t.ciclo()) {
						n[0] = t.ciclo();
						System.out.println("TITA " + perfil + " ciclo " + n[0] + " aos " + (q - 90) / 20 + " s com " + v + " de vida; o golpe tira " + (v - t.getHealth()));
					}
				}
				if (n[1] == 0 && t.quebrado(-1)) n[1] = q;
				if (!t.isDead()) return;
				}
				n[3] = 1;
				System.out.println("TITA " + perfil + " primeiro punho aos " + (n[1] - 90) / 20 + " s; caiu aos " + (q - 90) / 20 + " s, com " + t.ciclo() + " ciclos e " + n[2] + " golpes");
				c.assertTrue(n[1] - 90 > 40 && n[1] - 90 < 900, "quanto o punho aguenta: " + (n[1] - 90) / 20 + " s");
				c.assertTrue(t.ciclo() >= 2 && t.ciclo() <= 6, "ciclos: " + t.ciclo());
				c.assertTrue(t.parte(-1).isRemoved() && t.parte(0).isRemoved(), "caiu inteiro");
				fim(m, p, onde);
				c.complete();
			});
		}
		Passo.em(c, 11950, () -> {
			String como = "vida " + t.getHealth() + ", ciclo " + t.ciclo() + ", pose " + t.pose() + ", punho " + (t.parte(-1) == null ? "nenhum" : t.parte(-1).getHealth()) + ", golpes " + n[2];
			t.discard();
			fim(m, p, onde);
			c.throwGameTestException("a luta não acabou: " + como);
		});
	}

	private static void fim(ServerWorld m, PlayerEntity p, int onde) {
		p.discard();
		Niveis.esquecer(p.getUuid());
		for (int x = -4; x <= 4; x++) for (int z = -4; z <= 4; z++) m.setChunkForced((onde >> 4) + x, (onde >> 4) + z, false);
	}
}
