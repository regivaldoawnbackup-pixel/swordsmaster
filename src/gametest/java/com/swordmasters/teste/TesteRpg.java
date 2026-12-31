package com.swordmasters.teste;

import com.swordmasters.Elemento;
import com.swordmasters.SwordMasters;
import com.swordmasters.monstro.Elite;
import com.swordmasters.monstro.Monstro;
import com.swordmasters.monstro.Monstros;
import com.swordmasters.mundo.Fenda;
import com.swordmasters.mundo.TrofeuBlock;
import com.swordmasters.nivel.Bestiario;
import com.swordmasters.nivel.Ficha;
import com.swordmasters.nivel.Niveis;
import com.swordmasters.raridade.Raridade;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameMode;

import java.util.HashSet;
import java.util.List;

/** Bestiário, troféus, elites e fendas, da 3.4 e da 3.6. */
public class TesteRpg implements FabricGameTest {
	private static Monstro criar(TestContext c, String id) {
		Monstro m = Monstros.TIPOS.get(id).create(c.getWorld());
		m.refreshPositionAndAngles(Vec3d.ofBottomCenter(c.getAbsolutePos(new BlockPos(3, 2, 3))), 0, 0);
		m.setAiDisabled(true);
		return m;
	}

	private static int tem(PlayerEntity p, String n) {
		var i = Raridade.item(n);
		if (i == net.minecraft.item.Items.AIR) throw new IllegalStateException("item ausente: " + n);
		return p.getInventory().count(i);
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
	public void bestiario(TestContext c) {
		PlayerEntity p = c.createMockPlayer(GameMode.SURVIVAL);
		Ficha f = Niveis.de(p);
		Monstro y = criar(c, "yeti");
		Bestiario.derrotou(p, y);
		c.assertTrue(Bestiario.grau(f, "yeti") == 1 && Bestiario.vistos(f) == 1 && Bestiario.dano(f, y) == 1, "visto");
		for (int i = 0; i < 9; i++) Bestiario.derrotou(p, y);
		c.assertTrue(Bestiario.grau(f, "yeti") == 2 && Math.abs(Bestiario.dano(f, y) - 1.03f) < 1e-4 && tem(p, "joia_2") == 1, "estudado");
		Ficha g = Ficha.ler(f.gravar());
		c.assertTrue(Bestiario.abates(g, "yeti") == 10, "salva os abates");
		g.fez.add("golem");
		c.assertTrue(Bestiario.abates(g, "golem") == 1, "quem já jogava não perde o que derrotou");
		// chefe: troféu certo na primeira vez, e o do Pesadelo também
		Monstro h = criar(c, "hidra");
		Bestiario.derrotou(p, h);
		c.assertTrue(tem(p, "trofeu_hidra") == 1 && tem(p, "trofeu_hidra_pesadelo") == 0, "troféu da Hidra");
		h.pesadelo = true;
		Bestiario.derrotou(p, h);
		c.assertTrue(tem(p, "trofeu_hidra_pesadelo") == 1, "troféu do Pesadelo");
		p.getInventory().clear();
		for (boolean x : new boolean[]{false, true}) for (String id : Bestiario.lista(x)) {
			String k = "swordmasters.bicho." + id;
			c.assertTrue(tem(p, "ovo_" + id) == 0 && net.minecraft.util.Language.getInstance() != null, k);
			Bestiario.derrotou(p, criar(c, id));
			if (p.getInventory().getEmptySlot() < 8) p.getInventory().clear();
		}
		c.assertTrue(Bestiario.vistos(f) == Bestiario.total() && f.fez.contains("bestiario_todos") && f.fez.contains("bestiario_30"), "todas: " + Bestiario.vistos(f) + " de " + Bestiario.total());
		c.assertTrue(TrofeuBlock.TODOS.size() == Bestiario.lista(true).size() * 2, "um troféu de cada tipo por chefe");
		c.complete();
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
	public void trofeu(TestContext c) {
		BlockPos q = new BlockPos(1, 1, 1);
		for (TrofeuBlock b : TrofeuBlock.TODOS) {
			c.setBlockState(q, b.getDefaultState().with(TrofeuBlock.GIRO, 5));
			c.assertTrue(c.getBlockEntity(q) instanceof TrofeuBlock.Estatua, "estátua de " + b.chefe);
			var l = net.minecraft.block.Block.getDroppedStacks(b.getDefaultState(), c.getWorld(), c.getAbsolutePos(q), null, null, ItemStack.EMPTY);
			c.assertTrue(l.size() == 1 && l.get(0).isOf(b.asItem()), "o troféu volta para a mão: " + b.chefe);
			String n = Registries.BLOCK.getId(b).getPath();
			c.assertTrue(SwordMasters.class.getResource("/assets/swordmasters/models/item/" + n + ".json") != null, "modelo de " + n);
		}
		c.complete();
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, tickLimit = 200)
	public void elites(TestContext c) {
		Passo.acordado(c, () -> elitesAcordado(c));
	}

	private void elitesAcordado(TestContext c) {
		ServerWorld m = c.getWorld();
		PlayerEntity p = c.createMockPlayer(GameMode.SURVIVAL);
		Monstro n = criar(c, "yeti"), e = criar(c, "yeti");
		Elite.tornar(e, 2, List.of(Elite.Dom.BLINDADO, Elite.Dom.GIGANTE));
		c.assertTrue(e.elite() == 2 && e.getMaxHealth() > n.getMaxHealth() * 4 && e.getAttributeValue(EntityAttributes.GENERIC_ATTACK_DAMAGE) > n.getAttributeValue(EntityAttributes.GENERIC_ATTACK_DAMAGE) * 1.4, "vida " + e.getMaxHealth());
		c.assertTrue(e.getName().getString().startsWith("★★"), "nome: " + e.getName().getString());
		var nbt = new net.minecraft.nbt.NbtCompound();
		e.writeNbt(nbt);
		Monstro v = criar(c, "yeti");
		v.readNbt(nbt);
		c.assertTrue(v.elite() == 2 && v.dons().equals(e.dons()) && v.getMaxHealth() == e.getMaxHealth(), "volta igual depois de salvar");
		// o blindado leva menos
		m.spawnEntity(n);
		m.spawnEntity(e);
		float a = n.getHealth(), b = e.getHealth();
		n.damage(m.getDamageSources().generic(), 20);
		e.damage(m.getDamageSources().generic(), 20);
		c.assertTrue(Math.abs((b - e.getHealth()) / (a - n.getHealth()) - 0.6) < 0.02, "blindagem: " + (b - e.getHealth()) + " contra " + (a - n.getHealth()));
		n.discard();
		// cada dom bate e morre sem erro
		for (Elite.Dom d : Elite.Dom.values()) {
			Monstro x = criar(c, "lobo_gelo");
			Elite.tornar(x, 1, List.of(d));
			m.spawnEntity(x);
			x.tryAttack(p);
			p.setHealth(p.getMaxHealth());
			p.timeUntilRegen = 0;
			x.damage(m.getDamageSources().playerAttack(p), 1);
			x.damage(m.getDamageSources().genericKill(), 1e9f);
		}
		e.timeUntilRegen = 0;
		e.damage(m.getDamageSources().playerAttack(p), 1e9f);
		c.waitAndRun(40, () -> {
			var caiu = m.getEntitiesByClass(net.minecraft.entity.ItemEntity.class, new net.minecraft.util.math.Box(e.getBlockPos()).expand(8), i -> Raridade.de(i.getStack()) != null);
			c.assertTrue(!caiu.isEmpty(), "o elite solta prêmio");
			c.assertTrue(Bestiario.abates(Niveis.de(p), "yeti") == 1 && Niveis.de(p).abates.getInt("elites") == 1 && Niveis.de(p).fez.contains("campeao"), "conta no bestiário");
			var pedacos = m.getEntitiesByClass(Monstro.class, new net.minecraft.util.math.Box(e.getBlockPos()).expand(8), i -> i.semSaque);
			c.assertTrue(pedacos.size() == 2, "o Dividido se parte em dois: " + pedacos.size());
			pedacos.forEach(Monstro::discard);
			c.complete();
		});
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, tickLimit = 1200, batchId = "fenda")
	public void fenda(TestContext c) {
		Passo.acordado(c, () -> fendaAcordado(c));
	}

	private void fendaAcordado(TestContext c) {
		ServerWorld m = c.getWorld();
		Vec3d q = Vec3d.ofBottomCenter(c.getAbsolutePos(new BlockPos(4, 2, 4)));
		for (int x = -4; x < 13; x++) for (int z = -4; z < 13; z++) c.setBlockState(new BlockPos(x, 1, z), net.minecraft.block.Blocks.STONE);
		PlayerEntity p = c.createMockPlayer(GameMode.SURVIVAL);
		p.setPosition(q.add(0, 0, 2));
		m.spawnEntity(p);
		Niveis.de(p).nivel = 60;
		Fenda.abrirEm(m, q, Elemento.GELO, 60);
		var ondas = new HashSet<Integer>();
		int[] elites = {0};
		for (int t = 1; t < 900; t++) com.swordmasters.teste.Passo.em(c, t, () -> {
			p.setHealth(p.getMaxHealth());
			p.setPosition(q.add(0, 0, 2));
			int[] s = Fenda.estado(m, q);
			if (s == null) return;
			if (s[0] == Fenda.ONDA) ondas.add(s[1]);
			p.setInvulnerable(true); // um golpe de sorte do elite não pode encerrar a fenda
			for (Monstro e : m.getEntitiesByClass(Monstro.class, new net.minecraft.util.math.Box(q, q).expand(24), LivingEntity::isAlive)) {
				elites[0] = Math.max(elites[0], e.elite());
				e.timeUntilRegen = 0;
				if (e.age > 5) e.damage(m.getDamageSources().playerAttack(p), 9_000_000);
			}
		});
		com.swordmasters.teste.Passo.em(c, 950, () -> {
			c.assertTrue(ondas.size() == 3 && Fenda.estado(m, q) == null, "ondas " + ondas);
			c.assertTrue(elites[0] == 2, "guardião de duas estrelas: " + elites[0]);
			c.assertTrue(tem(p, "estilhaco_fenda") >= 2 && Niveis.de(p).fez.contains("fenda"), "prêmio da fenda");
			p.discard();
			c.complete();
		});
	}
}
