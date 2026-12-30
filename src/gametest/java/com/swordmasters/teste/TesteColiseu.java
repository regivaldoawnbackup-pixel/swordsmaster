package com.swordmasters.teste;

import com.swordmasters.Carga;
import com.swordmasters.Guarda;
import com.swordmasters.SwordMasters;
import com.swordmasters.monstro.Campeao;
import com.swordmasters.mundo.Coliseu;
import com.swordmasters.nivel.Ficha;
import com.swordmasters.nivel.Niveis;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.GameMode;

/** 8.0: o golpe carregado, os campeões e as técnicas. */
public class TesteColiseu implements FabricGameTest {
	private static ItemStack item(String n) {
		return new ItemStack(Registries.ITEM.get(SwordMasters.id(n)));
	}

	private static PlayerEntity jogador(TestContext c, String arma) {
		for (int x = 0; x < 8; x++) for (int z = 0; z < 8; z++) c.setBlockState(new BlockPos(x, 0, z), Blocks.STONE);
		PlayerEntity p = c.createMockPlayer(GameMode.SURVIVAL);
		p.setPosition(c.getAbsolutePos(new BlockPos(3, 1, 2)).toBottomCenterPos());
		p.setYaw(0);
		p.setStackInHand(Hand.MAIN_HAND, item(arma));
		c.getWorld().spawnEntity(p);
		return p;
	}

	private static Campeao campeao(TestContext c, PlayerEntity p, String classe, int dureza) {
		Campeao e = new Campeao(Campeao.TIPO, c.getWorld());
		e.rival = p;
		e.classe = classe;
		e.dureza = dureza;
		e.vestir(classe, "espada_fogo_5", null);
		var q = c.getAbsolutePos(new BlockPos(3, 1, 5)).toBottomCenterPos();
		e.refreshPositionAndAngles(q.x, q.y, q.z, 180, 0);
		c.getWorld().spawnEntity(e);
		return e;
	}

	/** Ele luta sozinho: chega, bate, e cada golpe tira uma parte da vida, com armadura ou sem. */
	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "col_luta", tickLimit = 420)
	public void campeaoLuta(TestContext c) {
		PlayerEntity p = jogador(c, "espada_fogo_5");
		Campeao e = campeao(c, p, "guerreiro", 2);
		p.equipStack(EquipmentSlot.CHEST, new ItemStack(Items.NETHERITE_CHESTPLATE));
		p.equipStack(EquipmentSlot.LEGS, new ItemStack(Items.NETHERITE_LEGGINGS));
		int[] levou = {0};
		float[] menor = {9}, maior = {0};
		for (int t = 1; t < 400; t++) Passo.em(c, t, () -> {
			float f = 1 - p.getHealth() / p.getMaxHealth();
			if (f > 0.001f) {
				levou[0]++;
				menor[0] = Math.min(menor[0], f);
				maior[0] = Math.max(maior[0], f);
				p.setHealth(p.getMaxHealth());
			}
			// o jogador do teste não sai do lugar
			p.setVelocity(0, 0, 0);
			p.setPosition(c.getAbsolutePos(new BlockPos(3, 1, 2)).toBottomCenterPos());
		});
		Passo.em(c, 400, () -> {
			System.out.println("COLISEU em 20 s acertou " + levou[0] + " golpes, de " + menor[0] + " a " + maior[0]);
			c.assertTrue(levou[0] >= 5 && levou[0] < 45, "golpes em 20 s: " + levou[0]);
			c.assertTrue(menor[0] > 0.04f && maior[0] < 0.25f, "o tamanho dos golpes: de " + menor[0] + " a " + maior[0]);
			e.discard();
			p.discard();
			Niveis.esquecer(p.getUuid());
			c.complete();
		});
	}

	/** Quem luta de longe não fica preso no canto: rola para fora. */
	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "col_canto", tickLimit = 240)
	public void saiDoCanto(TestContext c) {
		PlayerEntity p = jogador(c, "espada_fogo_5");
		Campeao e = campeao(c, p, "arqueira", 1);
		for (int i = 0; i < 8; i++) for (int y = 1; y < 4; y++) {
			c.setBlockState(new BlockPos(i, y, 0), Blocks.STONE);
			c.setBlockState(new BlockPos(0, y, i), Blocks.STONE);
			c.setBlockState(new BlockPos(i, y, 7), Blocks.STONE);
			c.setBlockState(new BlockPos(7, y, i), Blocks.STONE);
		}
		var canto = c.getAbsolutePos(new BlockPos(6, 1, 6)).toBottomCenterPos();
		e.refreshPositionAndAngles(canto.x, canto.y, canto.z, 135, 0);
		double[] foi = {0};
		for (int t = 1; t < 200; t++) Passo.em(c, t, () -> {
			p.setHealth(p.getMaxHealth());
			p.setVelocity(0, 0, 0);
			p.setPosition(c.getAbsolutePos(new BlockPos(4, 1, 4)).toBottomCenterPos());
			foi[0] = Math.max(foi[0], e.getPos().distanceTo(canto));
		});
		Passo.em(c, 200, () -> {
			System.out.println("COLISEU saiu do canto " + foi[0]);
			c.assertTrue(foi[0] > 2.5, "ficou preso no canto: andou " + foi[0]);
			e.discard();
			p.discard();
			Niveis.esquecer(p.getUuid());
			c.complete();
		});
	}

	/** Fraco ou fortíssimo, quem joga precisa de um número parecido de golpes; e ninguém de fora se mete. */
	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "col_medida", tickLimit = 200)
	public void forcasIguais(TestContext c) {
		int[] n = new int[2];
		for (int k = 0; k < 2; k++) {
			PlayerEntity p = jogador(c, "espada_fogo_5");
			Campeao e = campeao(c, p, "guerreiro", 1);
			e.setAiDisabled(true);
			var outro = c.spawnEntity(EntityType.HUSK, new BlockPos(6, 1, 6));
			outro.setAiDisabled(true);
			c.assertTrue(!e.damage(p.getDamageSources().mobAttack(outro), 50), "só o rival fere o campeão");
			while (e.isAlive() && n[k] < 200) {
				n[k]++;
				e.timeUntilRegen = 0;
				Coliseu.descansar(e);
				e.damage(p.getDamageSources().playerAttack(p), k == 0 ? 6 : 60000);
			}
			outro.discard();
			p.discard();
			Niveis.esquecer(p.getUuid());
		}
		System.out.println("COLISEU golpes até cair: fraco " + n[0] + ", forte " + n[1]);
		c.assertTrue(n[0] > 12 && n[0] < 40 && Math.abs(n[0] - n[1]) < 12, "golpes até cair: " + n[0] + " e " + n[1]);
		c.complete();
	}

	/** Três aparos derrubam o equilíbrio, e a carga cheia vira o Golpe Final. */
	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "col_final", tickLimit = 300)
	public void golpeFinal(TestContext c) {
		PlayerEntity p = jogador(c, "espada_fogo_5");
		Campeao e = campeao(c, p, "guerreiro", 1);
		e.setAiDisabled(true);
		for (int k = 0; k < 3; k++) Passo.em(c, 5 + k * 30, () -> {
			p.setPosition(c.getAbsolutePos(new BlockPos(3, 1, 3)).toBottomCenterPos());
			Guarda.pedir(p, true);
			p.timeUntilRegen = 0;
			float antes = p.getHealth();
			c.assertTrue(!p.damage(p.getDamageSources().mobAttack(e), 6) && p.getHealth() == antes, "aparou");
			Guarda.pedir(p, false);
		});
		Passo.em(c, 80, () -> {
			c.assertTrue(e.tonto(), "três aparos deviam derrubar o equilíbrio");
			Carga.pedir(p, 1);
		});
		Passo.em(c, 80 + Carga.CHEIA + 2, () -> {
			e.derrubar(60);
			Carga.pedir(p, 2);
			c.assertTrue(Carga.batendo(p), "a carga não ficou pronta");
			float antes = e.getHealth();
			e.timeUntilRegen = 0;
			e.damage(p.getDamageSources().playerAttack(p), 10);
			float tirou = antes - e.getHealth();
			c.assertTrue(tirou > Campeao.VIDA / e.golpes * 1.4f, "o golpe final tirou só " + tirou);
			c.assertTrue(Niveis.de(p).fez.contains("golpe_final"), "não contou como golpe final");
			c.assertTrue(!Carga.batendo(p), "a carga vale uma vez");
			// num bicho comum: carregado bate mais que o dobro
			var h = c.spawnEntity(EntityType.IRON_GOLEM, new BlockPos(5, 1, 5));
			h.setAiDisabled(true);
			float cheio = h.getHealth();
			h.damage(p.getDamageSources().playerAttack(p), 5);
			float comum = cheio - h.getHealth();
			h.setHealth(cheio);
			Carga.pedir(p, 1);
			c.runAtTick(80 + Carga.CHEIA * 2 + 6, () -> {
				Carga.pedir(p, 2);
				h.timeUntilRegen = 0;
				h.damage(p.getDamageSources().playerAttack(p), 5);
				float forte = cheio - h.getHealth();
				System.out.println("COLISEU comum " + comum + ", carregado " + forte);
				c.assertTrue(forte > comum * 2, "carregado " + forte + ", comum " + comum);
				h.discard();
				e.discard();
				p.discard();
				Niveis.esquecer(p.getUuid());
				c.complete();
			});
		});
	}

	/** As técnicas mudam a guarda, e a porta do último só abre depois dos sete. */
	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "col_tecnicas", tickLimit = 80)
	public void tecnicas(TestContext c) {
		PlayerEntity p = jogador(c, "espada_fogo_5");
		Ficha f = Niveis.de(p);
		for (var q : Coliseu.TODOS) {
			Campeao e = new Campeao(Campeao.TIPO, c.getWorld());
			e.vestir(q.traje(), q.mao(), q.outra());
			for (var s : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET, EquipmentSlot.MAINHAND}) c.assertTrue(!e.getEquippedStack(s).isEmpty(), q.id() + " sem " + s);
		}
		c.assertTrue(!Coliseu.aberto(f, 0), "abre só no nível " + Coliseu.NIVEL);
		f.nivel = 30;
		c.assertTrue(Coliseu.aberto(f, 0) && !Coliseu.aberto(f, 7), "o último espera os sete");
		var h = c.spawnEntity(EntityType.HUSK, new BlockPos(3, 1, 4));
		h.setAiDisabled(true);
		float[] levou = new float[2];
		for (int k = 0; k < 2; k++) {
			int n = k;
			Passo.em(c, 2 + k * 30, () -> {
				if (n == 1) for (int i = 0; i < 7; i++) f.fez.add("col_" + Coliseu.TODOS.get(i).id());
				Guarda.pedir(p, true);
			});
			Passo.em(c, 14 + k * 30, () -> {
				p.setHealth(p.getMaxHealth());
				p.timeUntilRegen = 0;
				p.damage(p.getDamageSources().mobAttack(h), 3); // leve, para a firmeza aguentar os dois
				levou[n] = p.getMaxHealth() - p.getHealth();
				Guarda.pedir(p, false);
			});
		}
		Passo.em(c, 50, () -> {
			c.assertTrue(levou[1] > 0 && levou[1] < levou[0] * 0.75f, "Muralha Viva: " + levou[0] + " e " + levou[1]);
			c.assertTrue(Coliseu.aberto(f, 7), "com os sete vencidos, o último abre");
			f.fez.add("col_guerreiro_1");
			c.assertTrue(Coliseu.vitorias(f, 0) == 2 && Coliseu.vitorias(f, 1) == 1 && Coliseu.vitorias(f, 7) == 0, "estrelas");
			h.discard();
			p.discard();
			Niveis.esquecer(p.getUuid());
			c.complete();
		});
	}
}
