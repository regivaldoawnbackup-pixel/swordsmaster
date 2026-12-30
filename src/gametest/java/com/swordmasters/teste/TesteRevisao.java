package com.swordmasters.teste;

import com.swordmasters.SwordMasters;
import com.swordmasters.Util;
import com.swordmasters.classe.Caminhos;
import com.swordmasters.classe.Prova;
import com.swordmasters.lendario.TridenteLancado;
import com.swordmasters.mundo.AjudaFortaleza;
import com.swordmasters.mundo.Fortaleza;
import com.swordmasters.mundo.Historia;
import com.swordmasters.mundo.Masmorra;
import com.swordmasters.nivel.Ficha;
import com.swordmasters.nivel.Niveis;
import com.swordmasters.raridade.MesaScreenHandler;
import com.swordmasters.rede.Rede;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.screen.ScreenHandlerContext;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.GameMode;

/** 7.6.2: um teste para cada defeito achado na revisão do mod inteiro. */
public class TesteRevisao implements FabricGameTest {
	private static Item item(String n) {
		return Registries.ITEM.get(SwordMasters.id(n));
	}

	private static PlayerEntity jogador(TestContext c, String classe, int nivel) {
		PlayerEntity p = c.createMockPlayer(GameMode.SURVIVAL);
		p.setPosition(c.getAbsolutePos(new BlockPos(4, 1, 2)).toBottomCenterPos());
		p.setYaw(0);
		p.setPitch(0);
		p.setOnGround(true);
		Ficha f = Niveis.de(p);
		f.classe = classe;
		f.nivel = nivel;
		return p;
	}

	/** Pele de Rocha segura o empurrão dos outros, mas não o próprio salto. */
	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "rv_rocha", tickLimit = 40)
	public void rochaTambemSalta(TestContext c) {
		PlayerEntity p = jogador(c, "especialista", 95);
		Ficha f = Niveis.de(p);
		f.monarca = "montanhas";
		f.fez.add("guarda_montanhas");
		p.setVelocity(Vec3d.ZERO);
		Util.empurrar(p, 1, 1, 1);
		c.assertTrue(p.getVelocity().lengthSquared() < 1e-6, "foi empurrado: " + p.getVelocity());
		com.swordmasters.Mana.somar(p, 999);
		Rede.agir(p, new Rede.AcaoPayload("usar_n", 0, 0));
		c.assertTrue(p.getVelocity().horizontalLength() > 1, "o avanço não saiu do lugar: " + p.getVelocity());
		Niveis.esquecer(p.getUuid());
		c.complete();
	}

	/** Nenhum veio escreve além dos chunks vizinhos, nem saindo da borda de um chunk. */
	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "rv_filao", tickLimit = 400)
	public void filaoNaoPassaDoChunk(TestContext c) {
		ServerWorld w = c.getWorld();
		BlockPos o = new BlockPos(180000 & ~15 | 15, 90, 180000 & ~15 | 15); // no canto: 16 blocos à frente já é longe demais
		Box caixa = new Box(o).expand(26, 20, 26);
		for (BlockPos q : BlockPos.iterate(o.add(-26, -20, -26), o.add(26, 20, 26))) w.setBlockState(q, Blocks.STONE.getDefaultState(), 2 | 16);
		for (String t : new String[]{"terra", "agua", "vento", "cinzanio"}) {
			var veio = w.getRegistryManager().get(RegistryKeys.CONFIGURED_FEATURE).get(SwordMasters.id("veio_" + t));
			for (int v = 0; v < 150; v++) veio.generate(w, w.getChunkManager().getChunkGenerator(), Random.create(v * 77L + t.hashCode()), o);
		}
		int perto = 0, longe = 0;
		for (BlockPos q : BlockPos.iterate(o.add(-26, -20, -26), o.add(26, 20, 26))) {
			if (w.getBlockState(q).isOf(Blocks.STONE)) continue;
			if (Math.abs((q.getX() >> 4) - (o.getX() >> 4)) > 1 || Math.abs((q.getZ() >> 4) - (o.getZ() >> 4)) > 1) longe++;
			else perto++;
		}
		for (BlockPos q : BlockPos.iterate(o.add(-26, -20, -26), o.add(26, 20, 26))) w.setBlockState(q, Blocks.AIR.getDefaultState(), 2 | 16);
		c.assertTrue(perto > 200 && longe == 0, "minérios perto " + perto + ", longe demais " + longe + " em " + caixa);
		c.complete();
	}

	/** Nas salas montadas com o mundo de pé, cercas, muros, grades e escadas se ligam aos vizinhos. */
	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "rv_sala", tickLimit = 600)
	public void salasLigadas(TestContext c) {
		ServerWorld w = c.getWorld();
		int k = 0;
		for (String t : Masmorra.TEMAS) {
			BlockPos o = new BlockPos(190000 + 100 * k++, 40, 190000);
			Historia.montar(w, o, "masmorra_" + t);
			int ligam = 0;
			String solto = "";
			for (BlockPos q : BlockPos.iterate(o.add(-16, 0, -16), o.add(16, 11, 16))) {
				BlockState s = w.getBlockState(q);
				Block b = s.getBlock();
				if (!(b instanceof net.minecraft.block.FenceBlock || b instanceof net.minecraft.block.WallBlock || b instanceof net.minecraft.block.PaneBlock || b instanceof net.minecraft.block.StairsBlock)) continue;
				ligam++;
				if (Block.postProcessState(s, w, q) != s) solto = s + " em " + q.subtract(o).toShortString();
			}
			System.out.println("REVISAO sala " + t + ": " + ligam + " peças que se ligam");
			c.assertTrue(solto.isEmpty(), t + ", peça solta: " + solto);
		}
		c.complete();
	}

	/** Esvaziar uma arena ou ir parar longe devolve o machado que ainda estava no ar. */
	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "rv_machado", tickLimit = 80)
	public void machadoNaoSePerde(TestContext c) {
		PlayerEntity p = jogador(c, "guardiao", 80);
		c.getWorld().spawnEntity(p);
		ItemStack s = new ItemStack(item("lua_errante"));
		p.setStackInHand(Hand.MAIN_HAND, s);
		TridenteLancado t = TridenteLancado.lancar(p, c.getWorld(), s);
		c.assertTrue(t != null && p.getInventory().count(s.getItem()) == 0, "não lançou");
		TridenteLancado.varrer(c.getWorld(), new Box(p.getBlockPos()).expand(6));
		c.assertTrue(t.isRemoved() && p.getInventory().count(item("lua_errante")) == 1, "a arena levou o machado: " + p.getInventory().count(item("lua_errante")));
		ItemStack r = p.getMainHandStack();
		TridenteLancado u = TridenteLancado.lancar(p, c.getWorld(), r);
		c.assertTrue(u != null && p.getInventory().count(item("lua_errante")) == 0, "não lançou de novo");
		Vec3d casa = p.getPos();
		p.setPosition(casa.add(0, 200, 0));
		Passo.em(c, 4, () -> {
			c.assertTrue(u.isRemoved() && p.getInventory().count(item("lua_errante")) == 1, "ficou para trás: " + p.getInventory().count(item("lua_errante")));
			Niveis.esquecer(p.getUuid());
			p.discard();
			c.complete();
		});
	}

	/** Se o Eco some sem morrer, a prova acaba e dá para tentar de novo. */
	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "rv_prova", tickLimit = 80)
	public void provaNaoTrava(TestContext c) {
		PlayerEntity p = jogador(c, Caminhos.BASES.get(0), 12);
		c.getWorld().spawnEntity(p);
		Rede.agir(p, new Rede.AcaoPayload("evoluir", 0, 0));
		c.assertTrue(Prova.lutando(p) && Prova.eco(p) != null, "a prova não começou");
		Prova.eco(p).discard();
		Passo.em(c, 30, () -> {
			c.assertTrue(!Prova.lutando(p), "a prova ficou presa sem o Eco");
			Rede.agir(p, new Rede.AcaoPayload("evoluir", 0, 0));
			c.assertTrue(Prova.lutando(p), "não deixou tentar de novo");
			Prova.esquecer(p.getUuid());
			Niveis.esquecer(p.getUuid());
			p.discard();
			c.complete();
		});
	}

	/** Bolsa quase cheia: o que não coube da bancada cai no chão em vez de sumir. */
	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "rv_bancada")
	public void bancadaNaoEngole(TestContext c) {
		var p = net.fabricmc.fabric.api.entity.FakePlayer.get(c.getWorld());
		BlockPos q = c.getAbsolutePos(new BlockPos(2, 1, 2));
		p.setPosition(q.toCenterPos());
		p.getInventory().clear();
		var runa = item("pedra_fogo_1");
		for (int i = 0; i < 36; i++) p.getInventory().setStack(i, i == 9 ? new ItemStack(runa, 63) : new ItemStack(Items.DIRT, 64));
		var h = new MesaScreenHandler(false, 1, p.getInventory(), ScreenHandlerContext.create(c.getWorld(), q));
		h.getSlot(1).setStack(new ItemStack(item("gema_fogo")));
		h.getSlot(2).setStack(new ItemStack(item("gema_fogo")));
		h.getSlot(3).setStack(new ItemStack(com.swordmasters.raridade.Criacao.gemaPara(item("gema_fogo"))));
		c.assertTrue(h.feito().isOf(runa) && h.feito().getCount() == 2, "duas gemas dão duas runas: " + h.feito());
		h.onSlotClick(0, 0, SlotActionType.QUICK_MOVE, p);
		var chao = c.getWorld().getEntitiesByClass(ItemEntity.class, new Box(q).expand(6), e -> e.getStack().isOf(runa));
		int caiu = chao.stream().mapToInt(e -> e.getStack().getCount()).sum();
		c.assertTrue(p.getInventory().count(runa) == 64 && caiu == 1, "na bolsa " + p.getInventory().count(runa) + ", no chão " + caiu);
		// e o que se entrega com a bolsa cheia fica no nome da pessoa
		Util.dar(p, new ItemStack(item("moeda_alma"), 100));
		var moedas = c.getWorld().getEntitiesByClass(ItemEntity.class, new Box(q).expand(6), e -> e.getStack().isOf(item("moeda_alma")));
		c.assertTrue(moedas.stream().mapToInt(e -> e.getStack().getCount()).sum() == 100 && moedas.stream().allMatch(e -> e.getOwner() == p), "moedas no chão: " + moedas);
		chao.forEach(ItemEntity::discard);
		moedas.forEach(ItemEntity::discard);
		p.getInventory().clear();
		c.complete();
	}

	/** A ferramenta que cava em área não passa por cima da proteção do Coração da Fortaleza. */
	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "rv_coracao", tickLimit = 200)
	public void areaRespeitaFortaleza(TestContext c) {
		ServerWorld m = c.getWorld();
		PlayerEntity dono = c.createMockPlayer(GameMode.SURVIVAL), outro = c.createMockPlayer(GameMode.SURVIVAL);
		BlockPos o = new BlockPos(170000, 100, 170000), lado = o.east();
		for (BlockPos q : BlockPos.iterate(o.add(-3, -1, -3), o.add(3, -1, 3))) m.setBlockState(q, Blocks.GRASS_BLOCK.getDefaultState(), 2);
		Fortaleza.Forte f = AjudaFortaleza.erguer(m, o, dono, 0);
		c.assertTrue(f != null && m.getBlockState(o).isOf(Fortaleza.coracao), "fundou");
		m.setBlockState(lado, Blocks.STONE.getDefaultState());
		m.setBlockState(lado.east(), Blocks.STONE.getDefaultState());
		outro.setPosition(lado.getX() + 0.5, lado.getY(), lado.getZ() - 2);
		outro.setYaw(0);
		outro.setPitch(0);
		outro.setStackInHand(Hand.MAIN_HAND, new ItemStack(item("picareta_terra")));
		BlockState antes = m.getBlockState(lado);
		m.breakBlock(lado, false, outro);
		PlayerBlockBreakEvents.AFTER.invoker().afterBlockBreak(m, outro, lado, antes, null);
		c.assertTrue(m.getBlockState(o).isOf(Fortaleza.coracao) && f.dePe, "quebrou o coração dos outros");
		c.assertTrue(m.isAir(lado.east()), "a área parou de cavar");
		m.breakBlock(o, false, dono);
		c.complete();
	}
}
