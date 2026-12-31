package com.swordmasters.teste;

import com.swordmasters.Elemento;
import com.swordmasters.Mana;
import com.swordmasters.SwordMasters;
import com.swordmasters.classe.ArcoItem;
import com.swordmasters.classe.Classes;
import com.swordmasters.classe.FlechaElemental;
import com.swordmasters.classe.Orbe;
import com.swordmasters.classe.ReliquiaItem;
import com.swordmasters.mundo.ItemMundo;
import com.swordmasters.mundo.Planta;
import com.swordmasters.nivel.Ficha;
import com.swordmasters.nivel.Hab;
import com.swordmasters.nivel.Niveis;
import com.swordmasters.rede.Rede;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.StructureTags;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.GameMode;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** 2.1: classe para sempre, flechas, força, chefes e armas novas, vilas e asas do orbe. */
public class TesteVinteUm implements FabricGameTest {
	private static Item item(String n) {
		return Registries.ITEM.get(SwordMasters.id(n));
	}

	private static PlayerEntity jogador(TestContext c) {
		PlayerEntity p = c.createMockPlayer(GameMode.SURVIVAL);
		p.setPosition(c.getAbsolutePos(new BlockPos(1, 1, 4)).toBottomCenterPos());
		p.setYaw(-90);
		p.setPitch(5);
		p.setOnGround(true);
		return p;
	}

	private static LivingEntity alvo(TestContext c, int x) {
		var e = c.spawnEntity(EntityType.HUSK, new BlockPos(x, 1, 4));
		e.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(1000);
		e.setHealth(1000);
		e.setAiDisabled(true);
		return e;
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "vuClasse")
	public void classeParaSempre(TestContext c) {
		PlayerEntity p = jogador(c);
		Ficha f = Niveis.de(p);
		Rede.agir(p, new Rede.AcaoPayload("classe", 1, 0));
		c.assertTrue(f.classe.isEmpty(), "escolheu uma especialização sem a base");
		Rede.agir(p, new Rede.AcaoPayload("classe", Classes.TODAS.indexOf("especialista"), 0));
		Rede.agir(p, new Rede.AcaoPayload("classe", 0, 0));
		c.assertTrue(f.classe.equals("especialista"), "trocou de classe: " + f.classe);
		f.classe = "assassino";
		f.nivel = 25;
		f.fez.add("arauto");
		c.assertTrue(Classes.provou(f), "provação");
		// a segunda sorteada nunca repete a primeira, e também não troca
		Set<String> vistas = new HashSet<>();
		for (int i = 0; i < 140; i++) {
			f.segunda = "";
			Rede.agir(p, new Rede.AcaoPayload("classe", -1, 1));
			vistas.add(f.segunda);
		}
		c.assertTrue(vistas.size() == 7 && !vistas.contains("") && !vistas.contains("assassino"), "sorteio da segunda: " + vistas);
		f.segunda = "arcano";
		Rede.agir(p, new Rede.AcaoPayload("classe", 0, 1));
		c.assertTrue(f.segunda.equals("arcano"), "trocou a segunda classe");
		vistas.clear();
		for (int i = 0; i < 160; i++) {
			f.classe = "";
			f.segunda = "";
			Rede.agir(p, new Rede.AcaoPayload("classe", -1, 0));
			vistas.add(f.classe);
		}
		c.assertTrue(vistas.size() == 4 && !vistas.contains(""), "sorteio: " + vistas);
		c.complete();
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "vuForca")
	public void forca(TestContext c) {
		PlayerEntity p = jogador(c);
		Ficha f = Niveis.de(p);
		f.nivel = 200;
		c.assertTrue(Hab.FORCA.semLimite() && Hab.VIDA.semLimite() && Hab.MANA.semLimite() && Hab.CRITICO.limite() == 100, "limites");
		c.assertTrue(f.melhorar(Hab.FORCA, 130) && !f.melhorar(Hab.CRITICO, 101) && f.melhorar(Hab.CRITICO, 100) && !f.melhorar(Hab.CRITICO, 1) && f.hab(Hab.FORCA) == 130, "força: " + f.hab(Hab.FORCA));
		double antes = 0;
		for (int i = 1; i <= 5; i++) {
			p.setStackInHand(Hand.MAIN_HAND, new ItemStack(item("espada_fogo" + (i > 1 ? "_" + i : ""))));
			double n = p.getMainHandStack().getOrDefault(net.minecraft.component.DataComponentTypes.ATTRIBUTE_MODIFIERS, net.minecraft.component.type.AttributeModifiersComponent.DEFAULT).modifiers().stream()
					.filter(m -> m.attribute() == EntityAttributes.GENERIC_ATTACK_DAMAGE).mapToDouble(m -> m.modifier().value()).sum();
			c.assertTrue(n > antes * 1.25, "espada nível " + i + ": " + n + " depois de " + antes);
			antes = n;
		}
		c.complete();
	}

	/** Os pontos de Força têm de aparecer no dano de verdade, no monstro comum e no chefe. */
	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "forcaDeVerdade", tickLimit = 900)
	public void forcaDeVerdade(TestContext c) {
		PlayerEntity p = jogador(c);
		Ficha f = Niveis.de(p);
		f.nivel = 100;
		p.setStackInHand(Hand.MAIN_HAND, new ItemStack(item("espada_dragao_5")));
		c.getWorld().spawnEntity(p); // só no mundo a arma na mão conta
		int[] pontos = {0, 42, 120};
		double[][] tirou = new double[2][3];
		int t = 4;
		for (int k = 0; k < 2; k++) for (int i = 0; i < 3; i++) {
			int q = k, n = i;
			LivingEntity[] e = {null};
			com.swordmasters.teste.Passo.em(c, t, () -> {
				f.redistribuir();
				if (pontos[n] > 0) c.assertTrue(f.melhorar(Hab.FORCA, pontos[n]), "pontos");
				LivingEntity x = q == 0 ? c.spawnEntity(net.minecraft.entity.EntityType.IRON_GOLEM, new BlockPos(5, 1, 4)) : c.spawnEntity(com.swordmasters.monstro.Monstros.TIPOS.get("mestre"), new BlockPos(5, 1, 4));
				((net.minecraft.entity.mob.MobEntity) x).setAiDisabled(true);
				if (q == 0) x.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(100000);
				x.setHealth(x.getMaxHealth());
				e[0] = x;
			});
			for (int g = 1; g <= 5; g++) com.swordmasters.teste.Passo.em(c, t + g * 20, () -> {
				float antes = e[0].getHealth();
				e[0].timeUntilRegen = 0;
				p.setHealth(p.getMaxHealth());
				p.attack(e[0]);
				tirou[q][n] += antes - e[0].getHealth();
				e[0].setHealth(e[0].getMaxHealth());
			});
			com.swordmasters.teste.Passo.em(c, t + 105, () -> e[0].discard());
			t += 110;
		}
		com.swordmasters.teste.Passo.em(c, t, () -> {
			System.out.println("CERTO força no dano: monstro " + java.util.Arrays.toString(tirou[0]) + " chefe " + java.util.Arrays.toString(tirou[1]));
			p.discard();
			c.assertTrue(tirou[0][0] > 500, "a arma não contou: " + tirou[0][0]);
			c.assertTrue(tirou[0][1] > tirou[0][0] * 3.6 && tirou[0][2] > tirou[0][1] * 2.0, "monstro: " + java.util.Arrays.toString(tirou[0]));
			c.assertTrue(tirou[1][1] > tirou[1][0] * 1.5 && tirou[1][2] > tirou[1][1] * 1.5, "chefe: " + java.util.Arrays.toString(tirou[1]));
			c.complete();
		});
	}

	/** O quarto golpe de cada arma de chefe solta um ataque a mais, só dela. */
	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "arremate", tickLimit = 2100)
	public void arremate(TestContext c) {
		PlayerEntity p = jogador(c);
		c.getWorld().spawnEntity(p);
		Niveis.de(p).nivel = 100;
		List<String> erros = new java.util.ArrayList<>();
		int t = 4;
		for (ReliquiaItem r : ReliquiaItem.ITENS) {
			LivingEntity[] e = {null};
			float[] vida = new float[2];
			for (int g = 0; g < 4; g++) {
				int vez = g;
				com.swordmasters.teste.Passo.em(c, t + g * 24, () -> {
					if (vez == 0) {
						p.setStackInHand(Hand.MAIN_HAND, new ItemStack(r));
						e[0] = c.spawnEntity(net.minecraft.entity.EntityType.IRON_GOLEM, new BlockPos(3, 1, 4));
						((net.minecraft.entity.mob.MobEntity) e[0]).setAiDisabled(true);
						e[0].getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(100000);
						e[0].setHealth(100000);
					}
					vida[vez == 3 ? 1 : 0] = e[0].getHealth();
					r.postHit(p.getMainHandStack(), e[0], p);
				});
				// só o que os efeitos do golpe tiraram: o terceiro sem arremate, o quarto com ele
				if (g >= 2) com.swordmasters.teste.Passo.em(c, t + g * 24 + 21, () -> vida[vez == 3 ? 1 : 0] -= e[0].getHealth());
			}
			com.swordmasters.teste.Passo.em(c, t + 98, () -> {
				System.out.println("CERTO arremate " + Registries.ITEM.getId(r).getPath() + " terceiro " + vida[0] + " quarto " + vida[1]);
				if (vida[1] < vida[0] + 40) erros.add(Registries.ITEM.getId(r).getPath() + " " + vida[0] + "/" + vida[1]);
				e[0].discard();
			});
			t += 104;
		}
		com.swordmasters.teste.Passo.em(c, t, () -> {
			p.discard();
			c.assertTrue(erros.isEmpty(), "sem arremate: " + erros);
			c.complete();
		});
	}

	/** Cada arco solta a flecha do seu elemento, e ela faz efeito mesmo errando o alvo. */
	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "vuFlecha", tickLimit = 200)
	public void flechaNoChao(TestContext c) {
		PlayerEntity p = jogador(c);
		LivingEntity e = alvo(c, 5);
		p.setPitch(40); // mira no chão, antes do alvo
		ArcoItem x = (ArcoItem) item("arco_fogo");
		ItemStack s = new ItemStack(x);
		p.setStackInHand(Hand.MAIN_HAND, s);
		p.getInventory().setStack(5, new ItemStack(Items.ARROW, 3));
		com.swordmasters.teste.Passo.em(c, 3, () -> {
			x.onStoppedUsing(s, c.getWorld(), p, x.getMaxUseTime(s, p) - 25);
			var l = c.getWorld().getEntitiesByType(FlechaElemental.TIPO, p.getBoundingBox().expand(8), a -> !a.isSilent());
			c.assertTrue(l.size() == 1 && l.get(0).elemento() == Elemento.FOGO && l.get(0).isOnFire(), "flecha: " + l);
		});
		com.swordmasters.teste.Passo.em(c, 25, () -> {
			c.assertTrue(e.getHealth() < 1000 && e.isOnFire(), "o poder não saiu no chão: vida " + e.getHealth() + " fogo " + e.isOnFire());
			c.complete();
		});
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "vuArmas", tickLimit = 860)
	public void armasDosChefes(TestContext c) {
		PlayerEntity p = jogador(c);
		p.setPitch(0);
		c.assertTrue(ReliquiaItem.ITENS.size() == 18, "armas de chefe: " + ReliquiaItem.ITENS.size());
		for (int i = 0; i < 5; i++) {
			ReliquiaItem r = ReliquiaItem.ITENS.get(i);
			LivingEntity[] e = {null};
			float[] v = {0};
			com.swordmasters.teste.Passo.em(c, 2 + i * 160, () -> {
				e[0] = alvo(c, 3);
				p.setStackInHand(Hand.MAIN_HAND, new ItemStack(r));
				p.attack(e[0]);
				c.assertTrue(e[0].getHealth() < 1000, r + " não bateu");
			});
			com.swordmasters.teste.Passo.em(c, 30 + i * 160, () -> {
				e[0].setHealth(1000);
				Mana.somar(p, 999);
				int mana = Mana.de(p);
				p.getMainHandStack().use(c.getWorld(), p, Hand.MAIN_HAND);
				c.assertTrue(Mana.de(p) == mana - 40 && r.falta(p) > 0, r + " não gastou mana: " + (mana - Mana.de(p)));
				c.assertTrue(!p.getMainHandStack().use(c.getWorld(), p, Hand.MAIN_HAND).getResult().isAccepted(), "sem recarga");
			});
			com.swordmasters.teste.Passo.em(c, 135 + i * 160, () -> {
				c.assertTrue(e[0].getHealth() < 900, "poder de " + r + ": vida " + e[0].getHealth());
				e[0].discard();
			});
		}
		com.swordmasters.teste.Passo.em(c, 820, c::complete);
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "vuItens")
	public void itensNovos(TestContext c) {
		PlayerEntity p = jogador(c);
		c.assertTrue(ItemMundo.MATERIAIS.size() == 17 && ItemMundo.COMIDAS.size() == 4, "materiais: " + ItemMundo.MATERIAIS.size());
		Mana.somar(p, -Mana.de(p) + 3);
		p.setStackInHand(Hand.MAIN_HAND, new ItemStack(item("frasco_estrelas"), 2));
		p.getMainHandStack().use(c.getWorld(), p, Hand.MAIN_HAND);
		c.assertTrue(Mana.de(p) == Niveis.de(p).manaMax() && p.getMainHandStack().getCount() == 1 && p.hasStatusEffect(StatusEffects.SLOW_FALLING), "frasco: " + Mana.de(p));
		ItemStack s = item("ensopado_fungo").finishUsing(new ItemStack(item("ensopado_fungo")), c.getWorld(), p);
		c.assertTrue(s.isOf(Items.BOWL), "tigela: " + s);
		item("carne_javali_assada").finishUsing(new ItemStack(item("carne_javali_assada")), c.getWorld(), p);
		c.assertTrue(p.hasStatusEffect(StatusEffects.STRENGTH), "carne sem força");
		c.assertTrue(Orbe.guardado(p) == 0, "orbe fantasma");
		p.getInventory().setStack(20, new ItemStack(item("orbe_laminas_2")));
		p.getInventory().setStack(9, new ItemStack(item("orbe_laminas_4")));
		c.assertTrue(Orbe.guardado(p) == 4 && Orbe.CUSTO_VOO[3] == 0, "orbe no inventário: " + Orbe.guardado(p));
		c.complete();
	}

	/** Só existem as vilas do mod, e tudo que procura vila (mapas, invasões) acha as nossas. */
	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "vuVilas")
	public void vilas(TestContext c) {
		var r = c.getWorld().getRegistryManager();
		var conjunto = r.get(RegistryKeys.STRUCTURE_SET).get(Identifier.ofVanilla("villages"));
		c.assertTrue(conjunto.structures().size() == 8 && conjunto.structures().stream().allMatch(e -> e.structure().getKey().orElseThrow().getValue().getNamespace().equals(SwordMasters.MOD_ID)), "conjunto das vilas: " + conjunto.structures());
		var marca = r.get(RegistryKeys.STRUCTURE).getEntryList(StructureTags.VILLAGE).orElseThrow();
		c.assertTrue(marca.size() == 8 && marca.stream().allMatch(e -> e.getKey().orElseThrow().getValue().getNamespace().equals(SwordMasters.MOD_ID)), "marca de vila: " + marca.size());
		for (String e : List.of("planicie", "neve", "deserto", "savana", "taiga", "pantano", "selva", "cerejeira"))
			for (String o : List.of("praca", "taverna", "templo", "ferreiro", "biblioteca", "curral", "mercado", "casa3", "moinho", "vigia", "poco", "portao")) c.assertTrue(Planta.de("vila_" + e + "_" + o) != null, "falta " + o + " de " + e);
		c.complete();
	}
}
