package com.swordmasters.teste;

import com.swordmasters.Atordoar;
import com.swordmasters.Foice;
import com.swordmasters.Guarda;
import com.swordmasters.SwordMasters;
import com.swordmasters.monstro.Monstro;
import com.swordmasters.monstro.Monstros;
import com.swordmasters.nivel.Niveis;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.GameMode;

/** 8.1: aparar com qualquer lâmina ou machado atordoa quem bateu, e as foices ceifam a frente inteira. */
public class TesteAparo implements FabricGameTest {
	private static PlayerEntity jogador(TestContext c, Item arma) {
		for (int x = 0; x < 8; x++) for (int z = 0; z < 8; z++) c.setBlockState(new BlockPos(x, 0, z), Blocks.STONE);
		PlayerEntity p = c.createMockPlayer(GameMode.SURVIVAL);
		p.setPosition(c.getAbsolutePos(new BlockPos(3, 1, 2)).toBottomCenterPos());
		p.setYaw(0);
		p.setStackInHand(Hand.MAIN_HAND, new ItemStack(arma));
		return p;
	}

	private static Item item(String n) {
		return Registries.ITEM.get(SwordMasters.id(n));
	}

	private static boolean apara(PlayerEntity p, LivingEntity de) {
		p.setHealth(p.getMaxHealth());
		p.timeUntilRegen = 0;
		Guarda.pedir(p, true);
		boolean foi = !p.damage(de instanceof PlayerEntity q ? p.getDamageSources().playerAttack(q) : p.getDamageSources().mobAttack(de), 4) && p.getHealth() == p.getMaxHealth();
		Guarda.pedir(p, false);
		return foi;
	}

	/** Espada e machado do jogo, adaga, foice, martelo e machado do mod: todos aparam e todos atordoam. */
	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "aparo_armas", tickLimit = 60)
	public void qualquerLamina(TestContext c) {
		Item[] armas = {Items.WOODEN_SWORD, Items.IRON_SWORD, Items.NETHERITE_SWORD, Items.STONE_AXE, Items.DIAMOND_AXE, Items.TRIDENT, item("espada_fogo_3"), item("adaga_fogo"), item("espada_vazio_5"), item("foice_estelar"), item("lua_errante"), item("ceifa_rubra")};
		for (Item i : armas) {
			c.assertTrue(i != Items.AIR, "item sumiu");
			PlayerEntity p = jogador(c, i);
			MobEntity z = c.spawnEntity(EntityType.HUSK, new BlockPos(3, 1, 4));
			c.assertTrue(apara(p, z), i + " não aparou");
			c.assertTrue(Atordoar.tonto(z), i + " aparou e não atordoou");
			p.timeUntilRegen = 0;
			c.assertTrue(!p.damage(p.getDamageSources().mobAttack(z), 4), "tonto, ele ainda feriu");
			z.discard();
			Niveis.esquecer(p.getUuid());
		}
		for (Item i : new Item[]{Items.STICK, Items.IRON_PICKAXE, Items.BOW, item("cajado_raio")}) {
			PlayerEntity p = jogador(c, i);
			Guarda.pedir(p, true);
			c.assertTrue(!Guarda.erguida(p), i + " não devia aparar");
			Niveis.esquecer(p.getUuid());
		}
		c.complete();
	}

	/** A Espada do Vazio é um espadão; a Foice do Vazio é que é foice. */
	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "vazio_nomes")
	public void espadaNaoEhFoice(TestContext c) {
		for (Item i : Registries.ITEM) {
			var id = Registries.ITEM.getId(i);
			if (!id.getNamespace().equals(SwordMasters.MOD_ID)) continue;
			if (id.getPath().startsWith("espada_supremo")) c.assertTrue(!Foice.eh(i) && ((com.swordmasters.EspadaItem) i).tipo.estilo == com.swordmasters.Elemento.Estilo.MONTANTE, id + " age como foice");
			if (id.getPath().startsWith("espada_vazio")) c.assertTrue(Foice.eh(i), id + " não age como foice");
		}
		c.complete();
	}

	/** O bicho fica parado pouco mais de um segundo e depois volta a atacar. */
	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "aparo_tempo", tickLimit = 200)
	public void duraPouco(TestContext c) {
		PlayerEntity p = jogador(c, Items.IRON_SWORD);
		c.getWorld().spawnEntity(p);
		MobEntity z = c.spawnEntity(EntityType.HUSK, new BlockPos(3, 1, 4));
		z.setTarget(p);
		c.assertTrue(apara(p, z), "não aparou");
		p.setHealth(p.getMaxHealth());
		float[] vida = {0};
		Passo.em(c, Atordoar.APARADO - 2, () -> {
			c.assertTrue(Atordoar.tonto(z) && p.getHealth() == p.getMaxHealth(), "devia continuar atordoado e sem bater");
			z.setTarget(p);
		});
		Passo.em(c, Atordoar.APARADO + 3, () -> c.assertTrue(!Atordoar.tonto(z), "o atordoamento não passou"));
		for (int t = Atordoar.APARADO + 4; t < 150; t++) Passo.em(c, t, () -> vida[0] = Math.max(vida[0], p.getMaxHealth() - p.getHealth()));
		Passo.em(c, 150, () -> {
			c.assertTrue(vida[0] > 0, "depois do atordoamento ele tem de voltar a atacar");
			z.discard();
			p.discard();
			Niveis.esquecer(p.getUuid());
			c.complete();
		});
	}

	/** Chefe só tropeça, e não duas vezes seguidas; jogador fica tonto; flecha é rebatida sem atordoar o arqueiro. */
	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "aparo_quem", tickLimit = 160)
	public void cadaOponente(TestContext c) {
		PlayerEntity p = jogador(c, Items.IRON_AXE);
		Monstro m = c.spawnEntity(Monstros.TIPOS.get("mestre"), new BlockPos(3, 1, 5));
		m.setAiDisabled(true); // parado no lugar: solto, ele saía da frente ou começava a se curar
		c.assertTrue(apara(p, m) && m.parado() && !Atordoar.tonto(m), "o chefe devia tropeçar");
		Passo.em(c, Atordoar.TROPECO + 3, () -> {
			c.assertTrue(!m.parado(), "o tropeço do chefe é curto");
			c.assertTrue(apara(p, m) && !m.parado(), "não tropeça duas vezes seguidas");
		});
		Passo.em(c, 70, () -> {
			c.assertTrue(apara(p, m) && m.parado(), "depois de um tempo tropeça de novo");
			m.discard();
		});
		Passo.em(c, 95, () -> {
			PlayerEntity q = c.createMockPlayer(GameMode.SURVIVAL);
			q.setPosition(c.getAbsolutePos(new BlockPos(3, 1, 4)).toBottomCenterPos());
			c.assertTrue(apara(p, q), "aparar outro jogador");
			c.assertTrue(Atordoar.tonto(q), "o outro jogador devia ficar atordoado");
			Niveis.esquecer(q.getUuid());
		});
		Passo.em(c, 120, () -> {
			MobEntity s = c.spawnEntity(EntityType.SKELETON, new BlockPos(3, 1, 6));
			var f = new net.minecraft.entity.projectile.ArrowEntity(c.getWorld(), s, new ItemStack(Items.ARROW), new ItemStack(Items.BOW));
			f.setPosition(p.getX(), p.getY() + 1, p.getZ() + 1);
			Guarda.pedir(p, true);
			p.timeUntilRegen = 0;
			c.assertTrue(!p.damage(p.getDamageSources().arrow(f, s), 4), "a flecha devia ser aparada");
			c.assertTrue(!Atordoar.tonto(s), "de longe não atordoa");
			s.discard();
			Niveis.esquecer(p.getUuid());
			c.complete();
		});
	}

	/** A foice alcança mais longe e fere quem está na frente, menos quem está atrás. */
	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "foice", tickLimit = 80)
	public void ceifa(TestContext c) {
		PlayerEntity p = jogador(c, Items.IRON_SWORD);
		c.getWorld().spawnEntity(p);
		Foice.cuidar(p);
		double antes = p.getAttributeValue(EntityAttributes.PLAYER_ENTITY_INTERACTION_RANGE);
		p.setStackInHand(Hand.MAIN_HAND, new ItemStack(item("ceifa_rubra_4")));
		Foice.cuidar(p);
		c.assertTrue(p.getAttributeValue(EntityAttributes.PLAYER_ENTITY_INTERACTION_RANGE) > antes + 0.8, "o alcance da foice");
		LivingEntity[] e = new LivingEntity[3];
		BlockPos[] onde = {new BlockPos(3, 1, 4), new BlockPos(5, 1, 3), new BlockPos(3, 1, 0)};
		for (int i = 0; i < 3; i++) {
			MobEntity h = c.spawnEntity(EntityType.HUSK, onde[i]);
			h.setAiDisabled(true);
			h.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(1000);
			h.setHealth(1000);
			e[i] = h;
		}
		Passo.em(c, 30, () -> {
			p.setPosition(c.getAbsolutePos(new BlockPos(3, 1, 2)).toBottomCenterPos());
			for (int i = 0; i < 40; i++) p.tick();
			for (LivingEntity x : e) x.setHealth(1000);
			p.setYaw(0);
			p.attack(e[0]);
		});
		Passo.em(c, 36, () -> {
			System.out.println("FOICE " + e[0].getHealth() + " " + e[1].getHealth() + " " + e[2].getHealth());
			c.assertTrue(e[0].getHealth() < 1000 && e[1].getHealth() < 995, "a foice devia ferir o alvo e quem está ao lado: " + e[0].getHealth() + " " + e[1].getHealth());
			c.assertTrue(e[2].getHealth() > 995, "quem está atrás fica de fora: " + e[2].getHealth());
			for (LivingEntity x : e) x.discard();
			p.setStackInHand(Hand.MAIN_HAND, ItemStack.EMPTY);
			Foice.cuidar(p);
			c.assertTrue(p.getAttributeValue(EntityAttributes.PLAYER_ENTITY_INTERACTION_RANGE) == antes, "guardada, o alcance volta");
			p.discard();
			Niveis.esquecer(p.getUuid());
			c.complete();
		});
	}
}
