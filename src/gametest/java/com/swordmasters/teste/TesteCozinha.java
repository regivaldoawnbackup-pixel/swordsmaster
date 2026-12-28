package com.swordmasters.teste;

import com.swordmasters.Mana;
import com.swordmasters.SwordMasters;
import com.swordmasters.classe.Estados;
import com.swordmasters.equipamento.Bonus;
import com.swordmasters.equipamento.Encantos;
import com.swordmasters.monstro.Monstro;
import com.swordmasters.monstro.Monstros;
import com.swordmasters.mundo.PratoItem;
import com.swordmasters.nivel.Niveis;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.tag.EnchantmentTags;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.GameMode;

import java.util.Map;

/** 4.8: pratos, elixires e encantamentos. */
public class TesteCozinha implements FabricGameTest {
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

	private static RegistryEntry<Enchantment> enc(TestContext c, String n) {
		return c.getWorld().getRegistryManager().get(RegistryKeys.ENCHANTMENT).getEntry(SwordMasters.id(n)).orElseThrow();
	}

	private static LivingEntity alvo(TestContext c) {
		var e = c.spawnEntity(EntityType.HUSK, new BlockPos(4, 1, 4));
		e.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(1000);
		e.getAttributeInstance(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE).setBaseValue(1);
		e.setHealth(1000);
		e.setAiDisabled(true);
		return e;
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "cozinha")
	public void pratos(TestContext c) {
		PlayerEntity p = jogador(c);
		c.assertTrue(PratoItem.TODOS.size() == 9, "pratos: " + PratoItem.TODOS.size());
		Bonus.contar(p);
		Map<String, Float> antes = Niveis.de(p).bonus;
		PratoItem ultimo = null;
		for (PratoItem x : PratoItem.TODOS) {
			ItemStack s = new ItemStack(x, 2);
			c.assertTrue(p.canConsume(s.get(net.minecraft.component.DataComponentTypes.FOOD).canAlwaysEat()), x + " não dá para comer de barriga cheia");
			x.finishUsing(s, c.getWorld(), p);
			c.assertTrue(s.getCount() == 1, x + " não gastou");
			c.assertTrue(PratoItem.de(p) == x && (ultimo == null || !p.hasStatusEffect(ultimo.efeito)), x + ": dois pratos ao mesmo tempo");
			for (var b : x.bonus.entrySet()) c.assertTrue(Math.abs(Niveis.de(p).bonus(b.getKey()) - antes.getOrDefault(b.getKey(), 0f) - b.getValue()) < 0.01f, x + " sem o bônus " + b);
			ultimo = x;
		}
		float cheio = p.getMaxHealth();
		p.clearStatusEffects();
		Bonus.contar(p);
		c.assertTrue(PratoItem.de(p) == null && Niveis.de(p).bonus("dano") == antes.getOrDefault("dano", 0f) && p.getMaxHealth() == cheio - 8, "o bônus ficou sem o prato: " + cheio + " " + p.getMaxHealth());
		c.complete();
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "cozinha")
	public void elixires(TestContext c) {
		PlayerEntity p = jogador(c);
		Mana.somar(p, -Mana.de(p));
		Estados.ligar(p, "r:teste", 40);
		beber(c, p, "elixir_foco");
		c.assertTrue(Mana.de(p) == 60 && Estados.falta(p, "r:teste") == 500, "foco: " + Mana.de(p) + " " + Estados.falta(p, "r:teste"));
		beber(c, p, "elixir_sombras");
		beber(c, p, "elixir_escamas");
		p.addStatusEffect(new StatusEffectInstance(StatusEffects.POISON, 200));
		p.addStatusEffect(new StatusEffectInstance(StatusEffects.WITHER, 200));
		p.setHealth(5);
		beber(c, p, "elixir_pureza");
		c.assertTrue(p.getHealth() == 15 && !p.hasStatusEffect(StatusEffects.POISON) && !p.hasStatusEffect(StatusEffects.WITHER), "pureza");
		c.assertTrue(p.hasStatusEffect(StatusEffects.INVISIBILITY) && p.hasStatusEffect(StatusEffects.WATER_BREATHING) && p.hasStatusEffect(StatusEffects.NIGHT_VISION) && p.hasStatusEffect(StatusEffects.FIRE_RESISTANCE), "a pureza tirou efeitos bons");
		c.complete();
	}

	private static void beber(TestContext c, PlayerEntity p, String n) {
		p.setStackInHand(Hand.MAIN_HAND, new ItemStack(item(n), 2));
		p.getMainHandStack().use(c.getWorld(), p, Hand.MAIN_HAND);
		c.assertTrue(p.getMainHandStack().getCount() == 1, n + " não gastou");
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "encantos")
	public void ondeEntram(TestContext c) {
		for (String n : Encantos.TODOS) {
			var e = enc(c, n);
			c.assertTrue(e.isIn(EnchantmentTags.IN_ENCHANTING_TABLE) && e.isIn(EnchantmentTags.ON_RANDOM_LOOT) && e.isIn(EnchantmentTags.TRADEABLE), n + " não sai na mesa, nos baús ou nas trocas");
		}
		String[][] cabe = {{"corte_duplo", "espada_fogo_3"}, {"corte_duplo", "adaga_gelo"}, {"sede_mana", "martelo_terra_2"}, {"eco", "espada_supremo_5"}, {"quebra_postura", "espada_raio"}, {"cacador_chefes", "cajado_fogo"}, {"cacador_chefes", "arco_vento"},
				{"passo_vento", "botas_fogo_2"}, {"vigor", "peitoral_agua"}, {"mente_clara", "elmo_luz_5"}, {"escudo_runico", "calcas_terra_3"}};
		for (String[] x : cabe) c.assertTrue(enc(c, x[0]).value().isAcceptableItem(new ItemStack(item(x[1]))), x[0] + " não entra em " + x[1]);
		c.assertTrue(enc(c, "corte_duplo").value().isAcceptableItem(new ItemStack(Items.IRON_SWORD)) && !enc(c, "vigor").value().isAcceptableItem(new ItemStack(Items.IRON_SWORD)), "espada de ferro");
		var afiada = c.getWorld().getRegistryManager().get(RegistryKeys.ENCHANTMENT).getEntry(net.minecraft.enchantment.Enchantments.SHARPNESS).orElseThrow();
		c.assertTrue(!Enchantment.canBeCombined(afiada, enc(c, "cacador_chefes")) && Enchantment.canBeCombined(afiada, enc(c, "corte_duplo")), "combinação com Afiação");
		// a mesa de encantamento oferece mesmo
		int achou = 0;
		var todos = c.getWorld().getRegistryManager().get(RegistryKeys.ENCHANTMENT).getEntryList(EnchantmentTags.IN_ENCHANTING_TABLE).orElseThrow();
		for (int k = 0; k < 300; k++) for (var l : net.minecraft.enchantment.EnchantmentHelper.generateEnchantments(net.minecraft.util.math.random.Random.create(k), new ItemStack(item("espada_fogo_3")), 30, todos.stream())) if (Encantos.TODOS.contains(l.enchantment.getKey().orElseThrow().getValue().getPath())) achou++;
		System.out.println("LIMITE encantos do mod em 300 idas à mesa: " + achou);
		c.assertTrue(achou > 40, "a mesa quase não oferece: " + achou);
		c.complete();
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "encantos", tickLimit = 200)
	public void oQueFazem(TestContext c) {
		PlayerEntity p = jogador(c);
		String[] pecas = {"botas_fogo_2", "calcas_terra_3", "peitoral_agua", "elmo_luz_5"}, e = {"passo_vento", "escudo_runico", "vigor", "mente_clara"}, k = {"desvio", "defesaChefe", "regen", "regenMana"};
		EquipmentSlot[] onde = {EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD};
		float[] v = {9, 15, 0.75f, 1.5f};
		for (int i = 0; i < 4; i++) {
			ItemStack s = new ItemStack(item(pecas[i]));
			p.equipStack(onde[i], s);
			Bonus.contar(p);
			float antes = Niveis.de(p).bonus(k[i]);
			s.addEnchantment(enc(c, e[i]), 3);
			Bonus.contar(p);
			float foi = Niveis.de(p).bonus(k[i]) - antes;
			c.assertTrue(Math.abs(foi - v[i]) < 0.01f, e[i] + " deu " + foi);
		}
		// Caçador de Chefes só vale em chefe
		Monstro chefe = (Monstro) Monstros.TIPOS.get("hidra").create(c.getWorld());
		LivingEntity comum = alvo(c);
		ItemStack s = new ItemStack(item("espada_fogo_3"));
		p.setStackInHand(Hand.MAIN_HAND, s);
		s.addEnchantment(enc(c, "cacador_chefes"), 5);
		Niveis.de(p).bonus = new java.util.HashMap<>();
		c.assertTrue(Math.abs(Bonus.danoCausado(p, chefe, 100) - 130) < 0.1f && Bonus.danoCausado(p, comum, 100) == 100, "Caçador de Chefes: " + Bonus.danoCausado(p, chefe, 100));
		// o segundo corte fere sozinho
		s.addEnchantment(enc(c, "corte_duplo"), 3);
		s.addEnchantment(enc(c, "sede_mana"), 3);
		com.swordmasters.teste.Passo.em(c, 5, () -> {
			float antes = comum.getHealth();
			Encantos.cortar(p, c.getWorld(), comum, s);
			c.assertTrue(comum.getHealth() < antes, "o segundo corte não feriu");
			Mana.somar(p, -Mana.de(p));
		});
		com.swordmasters.teste.Passo.em(c, 60, () -> {
			double antes = Mana.de(p);
			Encantos.acertar(p, comum);
			c.assertTrue(Mana.de(p) - antes >= 6 || p.getAttackCooldownProgress(0.5f) < 0.85f, "Sede de Mana: " + (Mana.de(p) - antes));
			chefe.discard();
			c.complete();
		});
	}
}
