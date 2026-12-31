package com.swordmasters.teste;

import com.swordmasters.Mana;
import com.swordmasters.classe.Classes;
import com.swordmasters.classe.Estados;
import com.swordmasters.classe.Habilidades;
import com.swordmasters.classe.Talentos;
import com.swordmasters.equipamento.Bonus;
import com.swordmasters.nivel.Ficha;
import com.swordmasters.nivel.Niveis;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.GameMode;

/** 5.5: a árvore de talentos. */
public class TesteTalentos implements FabricGameTest {
	private static PlayerEntity jogador(TestContext c, String classe, int nivel) {
		PlayerEntity p = c.createMockPlayer(GameMode.SURVIVAL);
		p.setPosition(c.getAbsolutePos(new BlockPos(2, 1, 4)).toBottomCenterPos());
		p.setYaw(-90);
		p.setOnGround(true);
		Ficha f = Niveis.de(p);
		f.classe = classe;
		f.nivel = nivel;
		f.dif = 0;
		return p;
	}

	private static LivingEntity alvo(TestContext c, int x, int z) {
		var e = c.spawnEntity(EntityType.HUSK, new BlockPos(x, 1, z));
		e.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(1000);
		e.getAttributeInstance(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE).setBaseValue(1);
		e.setHealth(1000);
		e.setAiDisabled(true);
		return e;
	}

	private static void por(PlayerEntity p, String... ids) {
		Ficha f = Niveis.de(p);
		java.util.Arrays.fill(f.talentos, 0);
		for (String id : ids) for (var n : Talentos.da(f.classe)) if (n.id().equals(id)) f.talentos[n.i()] = n.max();
		Bonus.contar(p);
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "talentos")
	public void pontos(TestContext c) {
		for (String g : Classes.LISTA) c.assertTrue(Talentos.da(g).size() == 15 && Talentos.da(g).stream().filter(Talentos.No::chave).count() == 6, "nós de " + g);
		PlayerEntity p = jogador(c, "guerreiro", 9);
		Ficha f = Niveis.de(p);
		Talentos.aprender(p, 0);
		c.assertTrue(Talentos.ganhos(f) == 0 && Talentos.gastos(f) == 0 && Talentos.proximo(f) == 10, "sem ponto antes do nível 10");
		f.nivel = 200;
		c.assertTrue(Talentos.ganhos(f) == 24, "pontos no 200: " + Talentos.ganhos(f));
		Talentos.aprender(p, 1);
		c.assertTrue(Talentos.gastos(f) == 0, "o segundo andar abriu cedo");
		for (int i = 0; i < 5; i++) Talentos.aprender(p, 0);
		c.assertTrue(f.talentos[0] == 3 && Math.abs(f.bonus("dano") - Classes.crescimento(f).getOrDefault("dano", 0f) - 6) < 0.01f, "três pontos no máximo: " + f.talentos[0] + " " + f.bonus("dano"));
		for (int n = 0; n < 60; n++) for (int i = 0; i < 15; i++) Talentos.aprender(p, i);
		c.assertTrue(Talentos.gastos(f) == 24, "gastou além do que tem: " + Talentos.gastos(f));
		f.nivel = 5000;
		for (int n = 0; n < 60; n++) for (int i = 0; i < 15; i++) Talentos.aprender(p, i);
		c.assertTrue(Talentos.ganhos(f) == Talentos.TUDO && Talentos.gastos(f) == Talentos.TUDO && Talentos.da("guerreiro").stream().mapToInt(Talentos.No::max).sum() == Talentos.TUDO, "a árvore inteira: " + Talentos.gastos(f));
		Ficha copia = Ficha.ler(f.gravar());
		c.assertTrue(java.util.Arrays.equals(copia.talentos, f.talentos), "os talentos não foram salvos");
		Talentos.zerar(p);
		c.assertTrue(Talentos.gastos(f) == Talentos.TUDO, "refazer sem moedas");
		p.giveItemStack(new ItemStack(com.swordmasters.vila.Loja.item("moeda_alma"), 10));
		Talentos.zerar(p);
		c.assertTrue(Talentos.gastos(f) == 0 && p.getInventory().count(com.swordmasters.vila.Loja.item("moeda_alma")) == 0, "refazer");
		c.complete();
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "talentos2", tickLimit = 200)
	public void efeitos(TestContext c) {
		var m = c.getWorld();
		// dois rolamentos viram três
		PlayerEntity p = jogador(c, "assassino", 100);
		por(p, "fantasma");
		c.assertTrue(Niveis.de(p).bonus("rolos") == 1, "Passo Fantasma");
		// nenhum golpe tira mais de 35%
		PlayerEntity g = jogador(c, "guardiao", 100);
		por(g, "inquebravel");
		g.setHealth(g.getMaxHealth());
		LivingEntity e = alvo(c, 5, 4), vizinho = alvo(c, 6, 5);
		g.damage(g.getDamageSources().mobAttack(e), 100_000);
		c.assertTrue(g.isAlive() && g.getHealth() >= g.getMaxHealth() * 0.64f, "Inquebrável: " + g.getHealth() + " de " + g.getMaxHealth());
		// a morte volta atrás uma vez
		PlayerEntity s = jogador(c, "sanguinario", 100);
		por(s, "renascido");
		s.damage(s.getDamageSources().mobAttack(e), 100_000);
		c.assertTrue(s.isAlive() && s.getHealth() / s.getMaxHealth() > 0.3f, "Renascido: " + s.getHealth() + " de " + s.getMaxHealth());
		// a quarta habilidade é de graça
		PlayerEntity a = jogador(c, "arcano", 100);
		por(a, "sobrecarga");
		int[] gasto = new int[4];
		for (int i = 0; i < 4; i++) {
			Mana.somar(a, 99999);
			int antes = Mana.de(a);
			Estados.limpar();
			Habilidades.usarNa(a, 0);
			gasto[i] = antes - Mana.de(a);
		}
		c.assertTrue(gasto[0] > 0 && gasto[2] > 0 && gasto[3] == 0, "Sobrecarga: " + java.util.Arrays.toString(gasto));
		// oito golpes e a explosão alcança o vizinho
		PlayerEntity w = jogador(c, "guerreiro", 100);
		por(w, "devastar");
		float v = vizinho.getHealth();
		for (int i = 0; i < 8; i++) {
			e.timeUntilRegen = 0;
			e.damage(w.getDamageSources().playerAttack(w), 1);
		}
		Passo.em(c, 8, () -> {
			c.assertTrue(vizinho.getHealth() < v, "Golpe Devastador não alcançou o vizinho");
			c.complete();
		});
	}

	/** Cada classe com a árvore cheia, usando tudo por alguns segundos: nada pode quebrar nem se encadear sem fim. */
	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "talentos3", tickLimit = 1100)
	public void tudoLigado(TestContext c) {
		var m = c.getWorld();
		for (int k = 0; k < Classes.LISTA.size(); k++) {
			String g = Classes.LISTA.get(k);
			int de = 2 + k * 110;
			PlayerEntity[] p = {null};
			LivingEntity[] l = new LivingEntity[3];
			Passo.em(c, de, () -> {
				p[0] = jogador(c, g, 150);
				m.spawnEntity(p[0]);
				java.util.Arrays.fill(Niveis.de(p[0]).talentos, 0);
				for (var n : Talentos.da(g)) Niveis.de(p[0]).talentos[n.i()] = n.max();
				Bonus.contar(p[0]);
				p[0].setHealth(p[0].getMaxHealth() * 0.45f);
				for (int i = 0; i < 3; i++) l[i] = alvo(c, 5, 3 + i);
			});
			for (int t = 4; t < 90; t += 6) {
				int n = t / 6;
				Passo.em(c, de + t, () -> {
					Mana.somar(p[0], 9999);
					Estados.limpar();
					Habilidades.usarNa(p[0], n % 6);
					for (LivingEntity e : l) if (e.isAlive()) {
						e.timeUntilRegen = 0;
						e.damage(p[0].getDamageSources().playerAttack(p[0]), 5);
					}
					p[0].timeUntilRegen = 0;
					p[0].setHealth(p[0].getMaxHealth() * 0.45f);
					p[0].damage(p[0].getDamageSources().mobAttack(l[0]), 4);
					if (n == 9) l[2].damage(p[0].getDamageSources().playerAttack(p[0]), 1e7f);
				});
			}
			Passo.em(c, de + 104, () -> {
				System.out.println("TALENTOS " + g + ": tirou " + (1000 - Math.max(0, l[1].getHealth())) + ", vida " + p[0].getHealth() + "/" + p[0].getMaxHealth());
				c.assertTrue(p[0].isAlive(), g + " morreu com a árvore cheia");
				for (LivingEntity e : l) e.discard();
				p[0].discard();
				com.swordmasters.classe.Monarcas.esquecer(p[0].getUuid());
			});
		}
		Passo.em(c, 880, c::complete);
	}
}
