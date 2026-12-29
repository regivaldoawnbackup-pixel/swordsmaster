package com.swordmasters.teste;

import com.swordmasters.SwordMasters;
import com.swordmasters.monstro.Monstro;
import com.swordmasters.monstro.Monstros;
import com.swordmasters.mundo.AjudaHistoria;
import com.swordmasters.mundo.Historia;
import com.swordmasters.mundo.Planta;
import com.swordmasters.nivel.Ficha;
import com.swordmasters.nivel.Niveis;
import com.swordmasters.vila.Iris;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Blocks;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.GameMode;

import java.util.List;

/** 6.0: a campanha com Íris. */
public class TesteHistoria implements FabricGameTest {
	private static PlayerEntity jogador(TestContext c, int nivel, int cap, int etapa) {
		PlayerEntity p = c.createMockPlayer(GameMode.SURVIVAL);
		p.setPosition(c.getAbsolutePos(new BlockPos(2, 1, 4)).toBottomCenterPos());
		Ficha f = Niveis.de(p);
		f.nivel = nivel;
		f.dif = 0;
		f.historia = cap;
		f.histEtapa = etapa;
		return p;
	}

	private static int tem(PlayerEntity p, String n) {
		Item i = Registries.ITEM.get(SwordMasters.id(n));
		return p.getInventory().count(i);
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
	public void capitulos(TestContext c) {
		c.assertTrue(Historia.CAPS.size() == 7 && Historia.CAPS.stream().filter(Historia.Cap::talento).count() == 3, "capítulos");
		for (int i = 1; i < 7; i++) c.assertTrue(Historia.CAPS.get(i).nivel() > Historia.CAPS.get(i - 1).nivel(), "níveis em ordem");
		for (Historia.Cap k : Historia.CAPS) {
			c.assertTrue(Registries.ITEM.containsId(net.minecraft.util.Identifier.of(k.icone())), "ícone " + k.icone());
			for (var q : k.premios()) c.assertTrue(!q.pilha().isEmpty(), "prêmio " + q.item());
		}
		// matar os Enferrujados só conta com o capítulo aberto
		PlayerEntity p = jogador(c, 14, 1, 0);
		Ficha f = Niveis.de(p);
		Historia.agir(p, Historia.COMECAR);
		c.assertTrue(f.histEtapa == 0, "nível 14 não abre o capítulo do 15");
		f.nivel = 20;
		AjudaHistoria.contar(p, "nomes", 1);
		c.assertTrue(f.histConta == 0, "não conta antes de começar");
		Historia.agir(p, Historia.COMECAR);
		c.assertTrue(f.histEtapa == 1, "começou");
		for (int i = 0; i < 12; i++) {
			Monstro m = c.spawnEntity(Monstros.TIPOS.get("enferrujado"), new BlockPos(4, 1, 4));
			m.damage(p.getDamageSources().playerAttack(p), 99999);
			c.assertTrue(Historia.feito(f) == i + 1, "conta " + (i + 1) + ": " + Historia.feito(f));
		}
		c.assertTrue(f.histEtapa == 2, "doze nomes");
		Historia.agir(p, Historia.RECEBER);
		c.assertTrue(f.historia == 1, "sem o ferro não fecha");
		int tinha = tem(p, "moeda_alma");
		p.getInventory().insertStack(new ItemStack(Items.IRON_INGOT, 11));
		Historia.agir(p, Historia.RECEBER);
		c.assertTrue(f.historia == 2 && f.histEtapa == 0 && p.getInventory().count(Items.IRON_INGOT) == 3 && tem(p, "moeda_alma") >= tinha + 14, "fechou e pagou: " + f.historia + " " + f.histEtapa + " " + p.getInventory().count(Items.IRON_INGOT) + " " + tinha + " " + tem(p, "moeda_alma"));
		// a ficha guarda tudo
		f.histEtapa = 1;
		f.histFim = 2;
		Ficha g = Ficha.ler(f.gravar());
		c.assertTrue(g.historia == 2 && g.histEtapa == 1 && g.histFim == 2, "ficha");
		c.complete();
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
	public void finais(TestContext c) {
		PlayerEntity p = jogador(c, 75, 4, 1);
		Ficha f = Niveis.de(p);
		AjudaHistoria.contar(p, "feras", 1);
		AjudaHistoria.contar(p, "feras", 1);
		c.assertTrue(f.histEtapa == 1 && Historia.feito(f) == 1, "a mesma fera não conta duas vezes");
		AjudaHistoria.contar(p, "feras", 2);
		c.assertTrue(f.histEtapa == 2, "as duas feras");
		int t = f.talentoExtra;
		Historia.agir(p, Historia.RECEBER);
		c.assertTrue(f.historia == 5 && f.talentoExtra == t + 1, "ponto de talento");
		for (int fim = 1; fim <= 2; fim++) {
			PlayerEntity q = jogador(c, 130, 6, 2);
			Ficha g = Niveis.de(q);
			Historia.agir(q, Historia.RECEBER);
			c.assertTrue(g.historia == 6, "o último capítulo pede uma escolha");
			Historia.agir(q, fim == 1 ? Historia.GUARDAR : Historia.QUEBRAR);
			c.assertTrue(g.historia == 7 && g.histFim == fim && Historia.atual(g) == null, "final " + fim);
			c.assertTrue(tem(q, "oitava_lamina") == (fim == 1 ? 1 : 0) && tem(q, "art_bussola_iris") == (fim == 2 ? 1 : 0), "prêmio do final " + fim);
			c.assertTrue(g.fez.contains("historia_fim"), "missão do final");
		}
		c.complete();
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
	public void lugares(TestContext c) {
		for (String n : List.of("forja", "cidade", "espelho", "coracao")) c.assertTrue(Planta.de("historia_" + n) != null, "planta " + n);
		BlockPos o = new BlockPos(120000, 40, 120000);
		Historia.montar(c.getWorld(), o, "historia_forja");
		for (int[] f : new int[][]{{0, -12}, {12, 0}, {0, 12}, {-12, 0}}) {
			c.assertTrue(c.getWorld().getBlockState(o.add(f[0], 1, f[1])).isOf(Blocks.BLAST_FURNACE), "fornalha em " + f[0] + " " + f[1]);
			c.assertTrue(c.getWorld().getBlockState(o.add(f[0] * 11 / 12, 1, f[1] * 11 / 12)).isAir(), "dá para chegar na fornalha");
		}
		Historia.montar(c.getWorld(), o, "historia_cidade");
		for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) c.assertTrue(c.getWorld().getBlockState(o.add(x, 1, z)).isAir() && !c.getWorld().getBlockState(o.add(x, 0, z)).isAir(), "a praça está livre");
		c.complete();
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
	public void iris(TestContext c) {
		Monstro i = c.spawnEntity(Monstros.TIPOS.get("iris"), new BlockPos(3, 1, 3));
		c.assertTrue(i instanceof Iris, "a classe da Íris");
		PlayerEntity p = jogador(c, 30, 0, 0);
		c.assertTrue(!i.damage(p.getDamageSources().playerAttack(p), 500) && i.getHealth() == i.getMaxHealth(), "ninguém fere Íris");
		Monstro e = c.spawnEntity(Monstros.TIPOS.get("enferrujado"), new BlockPos(6, 1, 6));
		p.setPosition(e.getPos().add(8, 0, 0));
		c.assertTrue(e.canTarget(p), "sem rumo ele olha para qualquer um");
		e.rumo = i::getPos;
		c.assertTrue(!e.canTarget(p), "com rumo ele ignora quem está longe");
		p.setPosition(e.getPos().add(2, 0, 0));
		c.assertTrue(e.canTarget(p), "e briga com quem chega perto");
		c.assertTrue(!e.damage(i.getDamageSources().mobAttack(e), 5), "os monstros não se ferem");
		c.complete();
	}
}
