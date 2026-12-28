package com.swordmasters.teste;

import com.swordmasters.SwordMasters;
import com.swordmasters.monstro.Guarda;
import com.swordmasters.monstro.Monstro;
import com.swordmasters.monstro.Soldado;
import com.swordmasters.nivel.Ficha;
import com.swordmasters.nivel.Niveis;
import com.swordmasters.vila.Ataque;
import com.swordmasters.vila.Oficios;
import com.swordmasters.vila.Pedidos;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.GameMode;

/** Guardas, pedidos com história e ataque à vila. */
public class TesteVila implements FabricGameTest {
	private static PlayerEntity jogador(TestContext c) {
		PlayerEntity p = c.createMockPlayer(GameMode.SURVIVAL);
		p.setPosition(c.getAbsolutePos(new BlockPos(2, 1, 4)).toBottomCenterPos());
		p.setOnGround(true);
		return p;
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "guarda", tickLimit = 300)
	public void guarda(TestContext c) {
		Guarda g = Ataque.guarda(c.getWorld(), c.getAbsolutePos(new BlockPos(2, 1, 2)));
		LivingEntity z = c.spawnEntity(EntityType.HUSK, new BlockPos(5, 1, 5));
		z.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(500);
		z.setHealth(500);
		var golem = c.spawnEntity(EntityType.IRON_GOLEM, new BlockPos(2, 1, 6));
		golem.setAiDisabled(true);
		c.assertTrue(!golem.canTarget(g) && golem.canTarget(z), "golem estranha o guarda");
		PlayerEntity p = jogador(c);
		g.damage(p.getDamageSources().playerAttack(p), 50);
		c.assertTrue(g.getHealth() == g.getMaxHealth(), "jogador feriu o guarda");
		com.swordmasters.teste.Passo.em(c, 240, () -> {
			c.assertTrue(z.getHealth() < 500, "o guarda não lutou");
			c.assertTrue(g.isAlive() && g.shouldSave(), "o guarda sumiu");
			g.discard();
			golem.discard();
			z.discard();
			c.complete();
		});
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "pedidos")
	public void pedidos(TestContext c) {
		PlayerEntity p = jogador(c);
		Ficha f = Niveis.de(p);
		c.assertTrue(Pedidos.TODOS.size() == 4 && Pedidos.TODOS.values().stream().allMatch(l -> l.size() == 5), "pedidos: " + Pedidos.TODOS.keySet());
		for (int i = 0; i < 4; i++) {
			String quem = Pedidos.QUEM.get(i);
			Pedidos.agir(p, i, 0);
			c.assertTrue(!Pedidos.aceito(f, quem), "aceitou sem morador por perto");
			VillagerEntity v = c.spawnEntity(EntityType.VILLAGER, new BlockPos(3, 1, 4));
			v.setVillagerData(v.getVillagerData().withProfession(Oficios.TODOS.get(quem)));
			for (int e = 0; e < 5; e++) {
				Pedidos.Pedido q = Pedidos.atual(f, quem);
				c.assertTrue(Pedidos.etapa(f, quem) == e && q != null, quem + " na etapa " + Pedidos.etapa(f, quem));
				Pedidos.agir(p, i, 1);
				c.assertTrue(Pedidos.etapa(f, quem) == e, "entregou sem aceitar");
				Pedidos.agir(p, i, 0);
				Pedidos.agir(p, i, 1);
				c.assertTrue(Pedidos.etapa(f, quem) == e, "entregou sem cumprir: " + quem + e);
				switch (q.tipo()) {
					case "traz" -> p.getInventory().insertStack(new ItemStack(Oficios.item(q.alvo()), q.n()));
					case "mata" -> {
						var t = Registries.ENTITY_TYPE.get(q.alvo().startsWith(":") ? Identifier.ofVanilla(q.alvo().substring(1)) : SwordMasters.id(q.alvo()));
						for (int n = 0; n < q.n(); n++) Pedidos.derrotou(p, (LivingEntity) t.create(c.getWorld()));
					}
					case "andar" -> f.andar = q.n();
					default -> f.fez.add(q.alvo());
				}
				Pedidos.agir(p, i, 1);
				c.assertTrue(Pedidos.etapa(f, quem) == e + 1, "não entregou: " + quem + e);
				var x = q.premios().get(0);
				c.assertTrue(p.getInventory().count(x.pilha().getItem()) >= x.n(), "sem prêmio: " + quem + e);
				boolean fim = i == 3 && e == 4;
				c.assertTrue(p.getInventory().containsAny(s -> s.isOf(Registries.ITEM.get(SwordMasters.id("art_medalhao_laminas")))) == fim, "medalhão na hora errada");
				if (!fim) p.getInventory().clear();
			}
			v.discard();
		}
		Ficha g = Ficha.ler(f.gravar());
		c.assertTrue(Pedidos.total(g) == 20, "os pedidos não foram salvos");
		c.complete();
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "ataque", tickLimit = 1200)
	public void ataqueAVila(TestContext c) {
		PlayerEntity p = jogador(c);
		c.getWorld().spawnEntity(p);
		Ficha f = Niveis.de(p);
		f.nivel = 60;
		VillagerEntity v = c.spawnEntity(EntityType.VILLAGER, new BlockPos(3, 1, 3));
		v.setAiDisabled(true);
		BlockPos o = c.getAbsolutePos(new BlockPos(4, 1, 4));
		c.assertTrue(Ataque.comecar(c.getWorld(), o, f.nivel, 20), "não começou");
		c.assertTrue(!Ataque.comecar(c.getWorld(), o.add(5, 0, 5), f.nivel, 20), "dois ataques na mesma vila");
		int[] maior = {0};
		boolean[] capitao = {false};
		for (int t = 1; t < 1150; t++) com.swordmasters.teste.Passo.em(c, t, () -> {
			p.setHealth(p.getMaxHealth());
			int[] s = Ataque.estado(c.getWorld(), o);
			if (s == null || s[0] != Ataque.ONDA) return;
			maior[0] = Math.max(maior[0], s[1]);
			for (Monstro e : c.getWorld().getEntitiesByClass(Monstro.class, p.getBoundingBox().expand(60), e -> e.isAlive() && !(e instanceof Soldado))) {
				capitao[0] |= e.hasCustomName();
				e.timeUntilRegen = 0;
				e.damage(p.getDamageSources().playerAttack(p), 9_000_000);
			}
		});
		com.swordmasters.teste.Passo.em(c, 1155, () -> {
			c.assertTrue(Ataque.estado(c.getWorld(), o) == null, "o ataque não acabou: " + java.util.Arrays.toString(Ataque.estado(c.getWorld(), o)));
			c.assertTrue(maior[0] == 4 && capitao[0], "ondas: " + maior[0] + ", capitão: " + capitao[0]);
			c.assertTrue(f.defesas == 1 && f.fez.contains("vila"), "defesa não contada");
			c.assertTrue(v.isAlive(), "o morador caiu");
			var l = c.getWorld().getEntitiesByClass(Guarda.class, p.getBoundingBox().expand(40), e -> true);
			c.assertTrue(l.size() == 2, "guardas repostos: " + l.size());
			l.forEach(net.minecraft.entity.Entity::discard);
			v.discard();
			p.discard();
			c.complete();
		});
	}
}
