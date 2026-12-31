package com.swordmasters.teste;

import com.swordmasters.SwordMasters;
import com.swordmasters.Util;
import com.swordmasters.equipamento.Bonus;
import com.swordmasters.monstro.Monstro;
import com.swordmasters.monstro.Monstros;
import com.swordmasters.monstro.Montaria;
import com.swordmasters.mundo.Eventos;
import com.swordmasters.mundo.RedeasItem;
import com.swordmasters.nivel.Niveis;
import com.swordmasters.vila.Caravaneiro;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.passive.LlamaEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameMode;

import java.util.List;

/** 5.0: montarias, meteoros, eclipse e caravana. */
public class TesteEventos implements FabricGameTest {
	private static Item item(String n) {
		return Registries.ITEM.get(SwordMasters.id(n));
	}

	private static PlayerEntity jogador(TestContext c) {
		PlayerEntity p = c.createMockPlayer(GameMode.SURVIVAL);
		p.setPosition(c.getAbsolutePos(new BlockPos(2, 1, 4)).toBottomCenterPos());
		p.setYaw(-90);
		p.setOnGround(true);
		return p;
	}

	private static Montaria usar(TestContext c, PlayerEntity p, String qual) {
		p.setStackInHand(Hand.MAIN_HAND, new ItemStack(item("redeas_" + qual)));
		p.getMainHandStack().use(c.getWorld(), p, Hand.MAIN_HAND);
		return p.getVehicle() instanceof Montaria e ? e : null;
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "montarias", tickLimit = 500)
	public void montarias(TestContext c) {
		Passo.acordado(c, () -> montariasAcordado(c));
	}

	private void montariasAcordado(TestContext c) {
		PlayerEntity p = jogador(c);
		c.getWorld().spawnEntity(p);
		Niveis.de(p).nivel = 20;
		c.assertTrue(RedeasItem.TODAS.size() == 3 && usar(c, p, "lobo") == null, "montou sem ter nível");
		Niveis.de(p).nivel = 100;
		float[] tirou = new float[2];
		for (int i = 0; i < 2; i++) {
			if (i == 1) c.assertTrue(usar(c, p, "cavalo") != null, "o cavalo não veio");
			tirou[i] = com.swordmasters.Combate.ajustarDano(p, c.getWorld().getDamageSources().magic(), 10);
		}
		c.assertTrue(Math.abs(tirou[1] / tirou[0] - 0.75f) < 0.01f, "o cavalo protege: " + tirou[0] + " " + tirou[1]);
		usar(c, p, "cavalo");
		c.assertTrue(!p.hasVehicle(), "usar de novo guarda");
		Montaria cervo = usar(c, p, "cervo");
		c.assertTrue(cervo != null && cervo.dono == p && Niveis.de(p).fez.contains("montaria"), "o cervo não veio");
		c.assertTrue(!cervo.damage(c.getWorld().getDamageSources().magic(), 50), "montaria não se machuca");
		usar(c, p, "cervo");
		Montaria lobo = usar(c, p, "lobo");
		c.assertTrue(lobo != null, "o lobo não veio");
		lobo.setBodyYaw(-90);
		lobo.setYaw(-90);
		var e = c.spawnEntity(EntityType.HUSK, new BlockPos(5, 1, 4));
		e.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(1000);
		e.setHealth(1000);
		e.setAiDisabled(true);
		Passo.em(c, 72, () -> {
			c.assertTrue(e.getHealth() < 1000, "o lobo não mordeu");
			System.out.println("MONTARIA lobo mordeu " + (1000 - e.getHealth()) + " em 60 ticks no nível 100");
			Montaria.derrubar(p);
		});
		Passo.em(c, 78, () -> c.assertTrue(!p.hasVehicle() && lobo.isRemoved() && p.getItemCooldownManager().isCoolingDown(item("redeas_lobo")), "o golpe do chefe derruba"));
		Passo.em(c, 280, () -> {
			for (Item i : RedeasItem.TODAS) p.getItemCooldownManager().remove(i);
			p.stopRiding();
			Montaria x = usar(c, p, "cervo");
			c.assertTrue(x != null, "o cervo não voltou");
			p.stopRiding();
			Passo.em(c, 495, () -> {
				c.assertTrue(x.isRemoved(), "sozinha, vai embora");
				p.discard();
				c.complete();
			});
		});
	}

	/** Um chão de terra no alto, longe das outras provas. */
	private static BlockPos chao(TestContext c, Block b) {
		BlockPos o = c.getAbsolutePos(new BlockPos(4, 40, 4));
		for (BlockPos q : BlockPos.iterate(o.add(-7, -6, -7), o.add(7, 7, 7))) c.getWorld().setBlockState(q, q.getY() < o.getY() ? b.getDefaultState() : Blocks.AIR.getDefaultState(), 2);
		return o;
	}

	private static int conta(ServerWorld m, BlockPos o, Block b) {
		int n = 0;
		for (BlockPos q : BlockPos.iterate(o.add(-7, -6, -7), o.add(7, 7, 7))) if (m.getBlockState(q).isOf(b)) n++;
		return n;
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "ev_meteoro", tickLimit = 200)
	public void meteoro(TestContext c) {
		ServerWorld m = c.getWorld();
		BlockPos o = chao(c, Blocks.DIRT);
		Eventos.cair(m, o);
		Passo.em(c, 40, () -> {
			c.assertTrue(conta(m, o, Eventos.meteorito) >= 2 && conta(m, o, Blocks.BLACKSTONE) > 0, "a cratera não se abriu: " + conta(m, o, Eventos.meteorito));
			c.assertTrue(Block.getDroppedStacks(Eventos.meteorito.getDefaultState(), m, o, null, null, new ItemStack(net.minecraft.item.Items.DIAMOND_PICKAXE)).stream().anyMatch(s -> s.isOf(Eventos.ferro)), "o meteorito não dá Ferro Celeste");
			chao(c, Blocks.OAK_PLANKS);
			Eventos.cair(m, o);
		});
		Passo.em(c, 82, () -> {
			c.assertTrue(conta(m, o, Eventos.meteorito) == 0 && conta(m, o, Blocks.OAK_PLANKS) == 15 * 15 * 6, "o meteoro estragou uma construção");
			var l = m.getEntitiesByClass(ItemEntity.class, new Box(o).expand(5), e -> e.getStack().isOf(Eventos.ferro));
			c.assertTrue(l.size() == 1, "sobre construção, só cai o Ferro Celeste: " + l.size());
			l.forEach(ItemEntity::discard);
			chao(c, Blocks.AIR);
			c.complete();
		});
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "ev_eclipse", tickLimit = 200)
	public void sombra(TestContext c) {
		Passo.acordado(c, () -> sombraAcordado(c));
	}

	private void sombraAcordado(TestContext c) {
		ServerWorld m = c.getWorld();
		PlayerEntity p = jogador(c);
		m.spawnEntity(p);
		long hora = m.getTimeOfDay();
		m.setTimeOfDay((hora / 24000 + 1) * 24000 + 3000); // à noite o eclipse acaba
		c.assertTrue(Eventos.comecar(m, Eventos.Tipo.ECLIPSE, null) && Eventos.atual() == Eventos.Tipo.ECLIPSE, "o eclipse não começou");
		c.assertTrue(!Eventos.comecar(m, Eventos.Tipo.METEOROS, null), "dois eventos juntos");
		Monstro e = Eventos.sombra(m, c.getAbsolutePos(new BlockPos(5, 1, 4)), "hidra");
		c.assertTrue(e != null && e.sombra() && e.resiste < 0.5f, "a sombra não veio");
		e.setAiDisabled(true);
		float xp = Niveis.de(p).nivel;
		Passo.em(c, 5, () -> {
			e.damage(m.getDamageSources().playerAttack(p), 9_000_000);
			c.assertTrue(e.isDead(), "a sombra não caiu: " + e.getHealth());
		});
		Passo.em(c, 80, () -> {
			c.assertTrue(!Niveis.de(p).fez.contains("hidra"), "a sombra não vale como o chefe de verdade");
			int moedas = 0;
			for (ItemEntity i : m.getEntitiesByClass(ItemEntity.class, new Box(e.getBlockPos()).expand(12), x -> true)) if (i.getStack().isOf(item("moeda_alma"))) moedas += i.getStack().getCount();
			moedas += p.getInventory().count(item("moeda_alma"));
			c.assertTrue(moedas >= 10, "prêmio da sombra: " + moedas);
			c.assertTrue(Niveis.de(p).nivel > xp || Niveis.de(p).xp > 0, "a sombra dá XP");
			Monstro outro = Eventos.sombra(m, c.getAbsolutePos(new BlockPos(5, 1, 4)), "mestre");
			Eventos.acabar(m, false);
			c.assertTrue(outro.isRemoved() && Eventos.atual() == null, "o eclipse acabou e a sombra ficou");
			m.setTimeOfDay(hora);
			p.discard();
			c.complete();
		});
	}

	private static ServerPlayerEntity deVerdade(TestContext c) {
		ServerPlayerEntity p = c.createMockCreativeServerPlayerInWorld();
		p.changeGameMode(GameMode.SURVIVAL);
		BlockPos o = c.getAbsolutePos(new BlockPos(4, 1, 4));
		p.refreshPositionAndAngles(o.getX() + 0.5, c.getWorld().getTopY(net.minecraft.world.Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, o.getX(), o.getZ()), o.getZ() + 0.5, 0, 0);
		p.setInvulnerable(true);
		return p;
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "ev_caravana", tickLimit = 300)
	public void caravana(TestContext c) {
		Passo.acordado(c, () -> caravanaAcordado(c));
	}

	private void caravanaAcordado(TestContext c) {
		ServerWorld m = c.getWorld();
		ServerPlayerEntity p = deVerdade(c);
		boolean veio = false;
		for (int i = 0; i < 20 && !veio; i++) veio = Eventos.comecar(m, Eventos.Tipo.CARAVANA, p);
		c.assertTrue(veio, "a caravana não achou lugar");
		Caravaneiro e = Eventos.caravaneiro();
		c.assertTrue(e != null, "sem caravaneiro");
		// ele para longe do teste: o pedaço dele também precisa estar acordado para os bichos aparecerem na busca
		var o9 = new net.minecraft.util.math.ChunkPos(e.getBlockPos());
		for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) {
			m.setChunkForced(o9.x + x, o9.z + z, true);
			m.getChunk(o9.x + x, o9.z + z);
		}
		c.assertTrue(e.getOffers().size() == 12, "ofertas: " + e.getOffers().size());
		e.getOffers().forEach(o -> c.assertTrue(!o.getSellItem().isEmpty() && !o.getSellItem().isOf(net.minecraft.item.Items.AIR) && !o.getOriginalFirstBuyItem().isEmpty(), "oferta vazia: " + o.getSellItem()));
		int caro = e.getOffers().get(1).getOriginalFirstBuyItem().getCount();
		if (!Eventos.emPerigo()) Eventos.assaltar(m, e.getPos(), 60);
		Passo.em(c, 20, () -> {
			c.assertTrue(m.getEntitiesByClass(LlamaEntity.class, e.getBoundingBox().expand(12), x -> true).size() == 2, "lhamas: " + m.getEntitiesByClass(LlamaEntity.class, e.getBoundingBox().expand(12), x -> true).size() + " em " + e.getPos() + ", pedaço acordado " + m.shouldTickEntity(e.getBlockPos()));
			var l = m.getEntitiesByClass(Monstro.class, e.getBoundingBox().expand(24), x -> !Monstros.aliado(x.especie.id()));
			c.assertTrue(l.size() >= 3, "salteadores: " + l.size());
			l.forEach(x -> x.damage(m.getDamageSources().playerAttack(p), 9_000_000));
		});
		Passo.em(c, 80, () -> {
			c.assertTrue(!Eventos.emPerigo() && e.grato, "a caravana não foi salva");
			int barato = e.getOffers().get(1).getOriginalFirstBuyItem().getCount();
			c.assertTrue(barato < caro && p.getInventory().count(item("moeda_alma")) >= 6, "desconto: " + caro + " -> " + barato);
			Eventos.acabar(m, true);
			c.assertTrue(e.isRemoved() && m.getEntitiesByClass(LlamaEntity.class, e.getBoundingBox().expand(12), x -> x.isAlive()).isEmpty(), "a caravana não foi embora");
			c.assertTrue(Niveis.de(p).fez.contains("evento"), "a missão não contou");
			p.discard();
			c.getWorld().getServer().getPlayerManager().remove(p);
			c.complete();
		});
	}

	/** Sessenta dias de agenda: os três acontecem, um de cada vez, com alguns dias entre eles. */
	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "ev_agenda", tickLimit = 100)
	public void agenda(TestContext c) {
		ServerWorld m = c.getWorld();
		ServerPlayerEntity p = deVerdade(c);
		long antes = m.getTimeOfDay();
		int[] n = new int[3];
		long base = (antes / 24000 + 1) * 24000;
		boolean lua = com.swordmasters.mundo.LuaDeSangue.desligada(m.getServer());
		if (!lua) com.swordmasters.mundo.LuaDeSangue.trocar(m.getServer());
		for (long t = 0; t < 60 * 24000L; t += 20) {
			m.setTimeOfDay(base + t);
			if (Eventos.atual() == null) Eventos.passar(m.getServer());
			if (Eventos.atual() == null) continue;
			n[Eventos.atual().ordinal()]++;
			Eventos.acabar(m, false);
		}
		if (!lua) com.swordmasters.mundo.LuaDeSangue.trocar(m.getServer());
		m.setTimeOfDay(antes);
		p.discard();
		m.getServer().getPlayerManager().remove(p);
		System.out.println("EVENTOS em 60 dias: meteoros " + n[0] + ", eclipse " + n[1] + ", caravana " + n[2]);
		c.assertTrue(n[0] >= 1 && n[1] >= 1 && n[2] >= 1 && n[0] + n[1] + n[2] <= 32, "eventos em 60 dias: " + n[0] + " " + n[1] + " " + n[2]);
		c.complete();
	}
}
