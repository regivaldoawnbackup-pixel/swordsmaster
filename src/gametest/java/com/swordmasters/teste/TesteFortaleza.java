package com.swordmasters.teste;

import com.swordmasters.SwordMasters;
import com.swordmasters.equipamento.Bonus;
import com.swordmasters.mundo.AjudaFortaleza;
import com.swordmasters.mundo.Fortaleza;
import com.swordmasters.mundo.Planta;
import com.swordmasters.nivel.Missoes;
import com.swordmasters.nivel.Niveis;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.DoorBlock;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.GameMode;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Set;

/** 6.2: a Fortaleza. */
public class TesteFortaleza implements FabricGameTest {
	private static void encher(PlayerEntity p, java.util.List<Missoes.Premio> l) {
		for (var q : l) for (int n = q.n(); n > 0; n -= 64) {
			ItemStack s = q.pilha();
			s.setCount(Math.min(n, Math.min(64, s.getMaxCount())));
			p.getInventory().offerOrDrop(s);
		}
	}

	private static int tem(PlayerEntity p, String n) {
		Item i = Registries.ITEM.get(SwordMasters.id(n));
		return p.getInventory().count(i);
	}

	private static boolean cabe(ServerWorld m, BlockPos q) {
		for (int k = 0; k < 2; k++) {
			BlockState s = m.getBlockState(q.up(k));
			var f = s.getCollisionShape(m, q.up(k));
			if (!(s.getBlock() instanceof DoorBlock) && !s.isOf(Blocks.LADDER) && !f.isEmpty() && f.getMax(Direction.Axis.Y) > 0.1) return false; // tapete não segura ninguém
		}
		return true;
	}

	/** Tudo aonde dá para ir andando, saindo do lado de fora do portão. */
	private static Set<BlockPos> anda(ServerWorld m, BlockPos de) {
		Set<BlockPos> v = new HashSet<>();
		ArrayDeque<BlockPos> f = new ArrayDeque<>();
		f.add(de);
		v.add(de);
		while (!f.isEmpty() && v.size() < 6000) {
			BlockPos q = f.poll();
			for (Direction d : Direction.Type.HORIZONTAL) for (int y = 1; y >= -2; y--) {
				BlockPos n = q.offset(d).up(y);
				if (v.contains(n) || !cabe(m, n) || m.getBlockState(n.down()).getCollisionShape(m, n.down()).isEmpty()) continue;
				if (y == 1 && !cabe(m, q.up())) continue;
				v.add(n);
				f.add(n);
				break;
			}
			if (m.getBlockState(q).isOf(Blocks.LADDER) && v.add(q.up())) f.add(q.up());
		}
		return v;
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "fortaleza", tickLimit = 400)
	public void crescer(TestContext c) {
		ServerWorld m = c.getWorld();
		for (int i = 1; i <= Fortaleza.NIVEIS; i++) c.assertTrue(Planta.de("fortaleza_" + i).ops.length > 0, "planta " + i);
		PlayerEntity p = c.createMockPlayer(GameMode.SURVIVAL);
		p.setYaw(90);
		BlockPos o = new BlockPos(150000, 100, 150000);
		for (BlockPos q : BlockPos.iterate(o.add(-24, -1, -24), o.add(24, -1, 24))) m.setBlockState(q, Blocks.GRASS_BLOCK.getDefaultState(), 2);
		Fortaleza.Forte f = AjudaFortaleza.erguer(m, o, p, 0);
		c.assertTrue(f != null && f.dePe && f.nivel == 0, "fundou");
		c.assertTrue(!Fortaleza.fundar(m, o.add(200, 0, 0), p), "só uma por pessoa");
		Fortaleza.agir(p, Fortaleza.ERGUER, 0);
		c.assertTrue(f.nivel == 0, "sem material não sobe");
		// um baú no caminho segura a obra
		encher(p, Fortaleza.PRECO.get(0));
		m.setBlockState(o.add(5, 0, 5), Blocks.CHEST.getDefaultState());
		Fortaleza.agir(p, Fortaleza.ERGUER, 0);
		c.assertTrue(f.nivel == 0 && tem(p, "moeda_alma") == 10, "não passa por cima de um baú");
		m.setBlockState(o.add(5, 0, 5), Blocks.AIR.getDefaultState());
		for (int k = 1; k <= 5; k++) {
			if (k > 1) encher(p, Fortaleza.PRECO.get(k - 1));
			if (Fortaleza.CERCOS[k - 1] > f.vitorias) {
				Fortaleza.agir(p, Fortaleza.ERGUER, 0);
				c.assertTrue(f.nivel == k - 1, "a etapa " + k + " pede cercos vencidos");
				f.vitorias = Fortaleza.CERCOS[k - 1];
			}
			Fortaleza.agir(p, Fortaleza.ERGUER, 0);
			c.assertTrue(f.nivel == k && Fortaleza.emObra(f), "ergueu a etapa " + k);
			Fortaleza.apressar(f);
			c.assertTrue(!Fortaleza.emObra(f) && m.getBlockState(o).isOf(Fortaleza.coracao), "a obra " + k + " acabou e o coração continua lá");
			Set<BlockPos> v = anda(m, f.em(0, 1, -23));
			c.assertTrue(v.contains(f.em(0, 1, -2)), "do portão ao coração na etapa " + k + ": " + v.size());
			if (k >= 2) c.assertTrue(v.contains(f.em(8, 7, -18)), "escada até o caminho da ronda na etapa " + k);
			if (k >= 3) c.assertTrue(v.contains(f.em(-12, 1, -8)) && v.contains(f.em(11, 1, -8)), "a oficina e o tesouro têm porta na etapa " + k);
			if (k >= 4) c.assertTrue(v.contains(f.em(-12, 1, 8)), "a porta do templo na etapa " + k);
			if (k >= 4) c.assertTrue(v.contains(f.em(8, 1, 6)), "o estábulo na etapa " + k);
			if (k == 5) c.assertTrue(v.contains(f.em(0, 1, 11)) && v.contains(f.em(0, 9, 11)), "o trono e o quarto de cima");
		}
		BlockPos b = f.em(-14, 1, -11);
		c.assertTrue(m.getBlockState(b).isOf(Registries.BLOCK.get(SwordMasters.id("bancada_fusao"))), "a bancada de fusão: " + m.getBlockState(b));
		// um buraco na muralha
		BlockPos muro = f.em(-10, 3, 18);
		m.setBlockState(muro, Blocks.AIR.getDefaultState());
		Fortaleza.agir(p, Fortaleza.CONSERTAR, 0);
		Fortaleza.apressar(f);
		c.assertTrue(!m.getBlockState(muro).isAir(), "consertou");
		// os bônus valem para quem é da casa
		f.obras[2] = 2;
		Bonus.contar(p);
		c.assertTrue(Fortaleza.bonus(p).get("vida") == 10 && Fortaleza.bonus(p).get("dano") == 6, "bônus: " + Fortaleza.bonus(p));
		PlayerEntity q = c.createMockPlayer(GameMode.SURVIVAL);
		q.setUuid(java.util.UUID.randomUUID());
		c.assertTrue(Fortaleza.bonus(q).isEmpty() || !Fortaleza.membro(q, f), "quem é de fora não ganha nada");
		// o cofre
		f.cofre.clear();
		f.dias = 0;
		AjudaFortaleza.dias(m, f, 12);
		c.assertTrue(f.dias == Fortaleza.ENCHE && f.cofre.getOrDefault("moeda_alma", 0) == 6 * Fortaleza.ENCHE, "cofre: " + f.dias + " " + f.cofre);
		int tinha = tem(p, "moeda_alma");
		Fortaleza.agir(p, Fortaleza.RECOLHER, 0);
		c.assertTrue(f.cofre.isEmpty() && f.dias == 0 && tem(p, "moeda_alma") == tinha + 30, "recolheu");
		c.assertTrue(Niveis.de(p).fez.contains("cidadela") && Niveis.de(p).fez.contains("fortaleza"), "missões");
		// sem o coração ela deixa de valer, mas guarda as melhorias
		m.removeBlock(o, false);
		c.assertTrue(!f.dePe && f.nivel == 0 && f.obras[2] == 2 && Fortaleza.bonus(p).isEmpty(), "tirou o coração");
		c.complete();
	}
}
