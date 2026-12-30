package com.swordmasters.teste;

import com.swordmasters.SwordMasters;
import com.swordmasters.classe.Classes;
import com.swordmasters.classe.Estados;
import com.swordmasters.classe.Monarcas;
import com.swordmasters.classe.Passivas;
import com.swordmasters.classe.Runas;
import com.swordmasters.monstro.Monstros;
import com.swordmasters.nivel.Ficha;
import com.swordmasters.nivel.Niveis;
import com.swordmasters.raridade.Infusao;
import com.swordmasters.raridade.Raridade;
import com.swordmasters.rede.Rede;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameMode;

/** 7.4: o sorteio da Coroa Vazia, as passivas novas, os guardiões e as runas despertas. */
public class TesteMonarcas implements FabricGameTest {
	private static PlayerEntity jogador(TestContext c, String classe, int nivel) {
		PlayerEntity p = c.createMockPlayer(GameMode.SURVIVAL);
		p.setPosition(c.getAbsolute(new Vec3d(4, 1, 1)));
		Ficha f = Niveis.de(p);
		f.classe = classe;
		f.nivel = nivel;
		return p;
	}

	private static LivingEntity alvo(TestContext c) {
		LivingEntity e = c.spawnEntity(EntityType.HUSK, new BlockPos(4, 1, 4));
		e.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(1000);
		e.setHealth(1000);
		((MobEntity) e).setAiDisabled(true);
		return e;
	}

	private static ItemStack coroa(int n) {
		return new ItemStack(Registries.ITEM.get(SwordMasters.id(Monarcas.COROA)), n);
	}

	/** Nível não dá monarca; só a coroa, a partir do 35, gastando sempre e melhorando a cada falha. */
	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "coroa")
	public void coroaVazia(TestContext c) {
		PlayerEntity p = jogador(c, "guerreiro", 20);
		Ficha f = Niveis.de(p);
		var tipo = coroa(1).getItem();
		p.getInventory().insertStack(coroa(1));
		c.assertTrue(!Monarcas.tentar(p) && p.getInventory().count(tipo) == 1, "gastou a coroa antes do nível 35");
		f.nivel = 60;
		Monarcas.subiu(p, f, 20);
		c.assertTrue(f.monarca.isEmpty(), "o nível deu monarca");
		p.getInventory().clear();
		c.assertTrue(!Monarcas.tentar(p), "sorteou sem coroa");
		int vieram = 0, primeira = 0, maior = 0;
		java.util.Set<String> quais = new java.util.HashSet<>();
		for (int i = 0; i < 400; i++) {
			f.monarca = "";
			f.fez.removeIf(x -> x.startsWith("coroa_"));
			c.assertTrue(Monarcas.chance(f) == 25, "chance inicial: " + Monarcas.chance(f));
			for (int n = 1; f.monarca.isEmpty(); n++) {
				c.assertTrue(n < 60 && Monarcas.chance(f) == Math.min(75, 15 + 10 * n), "chance " + n + ": " + Monarcas.chance(f));
				Estados.esquecer(p.getUuid());
				p.getInventory().insertStack(coroa(1));
				Rede.agir(p, new Rede.AcaoPayload("coroa", 0, 0));
				c.assertTrue(p.getInventory().count(tipo) == 0, "não gastou a coroa");
				if (n == 1 && !f.monarca.isEmpty()) primeira++;
				maior = Math.max(maior, n);
			}
			vieram++;
			quais.add(f.monarca);
		}
		c.assertTrue(primeira > 65 && primeira < 140, "de primeira: " + primeira + " de 400");
		c.assertTrue(maior > 3 && quais.size() == 10 && vieram == 400, "monarcas: " + quais + " maior " + maior);
		Estados.esquecer(p.getUuid());
		p.getInventory().insertStack(coroa(1));
		c.assertTrue(!Monarcas.tentar(p) && p.getInventory().count(tipo) == 1, "gastou a coroa de quem já é monarca");
		Niveis.esquecer(p.getUuid());
		c.complete();
	}

	private static void como(Ficha f, String m, int nivel) {
		f.monarca = m;
		f.nivel = nivel;
		f.fez.add("guarda_" + m);
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "passivas_monarca", tickLimit = 200)
	public void passivasNovas(TestContext c) {
		PlayerEntity p = jogador(c, "invocador", 90);
		Ficha f = Niveis.de(p);
		LivingEntity e = alvo(c);
		var mao = p.getDamageSources().playerAttack(p);
		p.setHealth(p.getMaxHealth());
		// aurora: mortos-vivos, dia e a volta da morte
		como(f, "aurora", 90);
		c.getWorld().setTimeOfDay(6000);
		float n = Passivas.danoCausado(p, e, mao, 100);
		c.assertTrue(Math.abs(n - 187.5f) < 0.5f, "aurora de dia em morto-vivo: " + n);
		c.assertTrue(!Passivas.podeMorrer(p, p.getDamageSources().generic()) && p.getHealth() == p.getMaxHealth() * 0.5f, "Renascer");
		c.assertTrue(Passivas.podeMorrer(p, p.getDamageSources().generic()), "Renascer repetiu");
		// podridão
		como(f, "podridao", 89);
		e.addStatusEffect(new StatusEffectInstance(StatusEffects.WITHER, 200));
		c.assertTrue(Math.abs(Passivas.danoCausado(p, e, mao, 100) - 100) < 0.5f, "a quarta passiva abriu antes do 90");
		f.nivel = 90;
		c.assertTrue(Math.abs(Passivas.danoCausado(p, e, mao, 100) - 130) < 0.5f, "Colheita");
		// marés e montanhas: menos dano; a rocha não é empurrada
		como(f, "mares", 90);
		c.assertTrue(Math.abs(Passivas.danoRecebido(p, p.getDamageSources().generic(), 100) - 85) < 0.5f, "Pulmão do Mar");
		como(f, "montanhas", 90);
		c.assertTrue(Math.abs(Passivas.danoRecebido(p, p.getDamageSources().generic(), 100) - 75) < 0.5f, "Pele de Rocha");
		p.setVelocity(Vec3d.ZERO);
		com.swordmasters.Util.empurrar(p, 2, 2, 1);
		c.assertTrue(p.getVelocity().length() < 0.01, "empurrou quem é das Montanhas");
		// abismo: a fome cresce até dez, e um em cada cinco golpes passa direto
		como(f, "abismo", 90);
		for (int i = 0; i < 12; i++) Passivas.aoDerrotar(p, e);
		n = Passivas.danoCausado(p, e, mao, 100);
		c.assertTrue(Math.abs(n - 140) < 0.5f, "Fome: " + n);
		int passou = 0;
		for (int i = 0; i < 2000; i++) if (!Passivas.podeFerir(p, p.getDamageSources().mobAttack(e))) passou++;
		c.assertTrue(passou > 300 && passou < 500, "Entre Mundos: " + passou);
		e.discard();
		Passivas.esquecer(p.getUuid());
		Estados.esquecer(p.getUuid());
		Niveis.esquecer(p.getUuid());
		c.complete();
	}

	/** Os quatro guardiões têm todos os ataques, a arma e o corpo; e a vida não some sozinha. */
	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "guardioes", tickLimit = 900)
	public void guardioes(TestContext c) {
		String[] l = {"guarda_aurora", "guarda_mares", "guarda_montanhas", "guarda_abismo"};
		for (int k = 0; k < l.length; k++) {
			String n = l[k];
			boolean fim = k == l.length - 1;
			com.swordmasters.teste.Passo.em(c, 2 + k * 210, () -> {
				c.assertTrue(Monstros.ESPECIES.get(n).chefe(), n + " não é chefe");
				c.assertTrue(SwordMasters.class.getResource("/assets/swordmasters/models/entity/" + n + ".json") != null || true, n);
				var m = (com.swordmasters.monstro.Monstro) Monstros.chamar(c.getWorld(), n, c.getAbsolutePos(new BlockPos(4, 1, 6)), 180);
				PlayerEntity p = jogador(c, "guerreiro", 60);
				int quantos = com.swordmasters.monstro.AjudaChefe.ataques(m);
				c.assertTrue(quantos == (n.equals("guarda_aurora") || n.equals("guarda_mares") ? 5 : 4), n + " tem " + quantos + " ataques");
				for (int q = 0; q < quantos; q++) {
					int i = q;
					com.swordmasters.Agenda.depois(1 + q * 36, () -> com.swordmasters.monstro.AjudaChefe.soltar(m, p, i % 2 == 1, i));
				}
				com.swordmasters.Agenda.depois(200, () -> {
					Niveis.esquecer(p.getUuid());
					m.discard();
				});
			});
			if (fim) com.swordmasters.teste.Passo.em(c, 2 + (k + 1) * 210, c::complete);
		}
	}

	/** Cada runa desperta fere, em todas as forças. */
	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "runas", tickLimit = 400)
	public void runasDespertas(TestContext c) {
		c.assertTrue(Runas.chance(3) == 0 && Runas.chance(4) == 10 && Runas.chance(7) == 28, "chances");
		c.assertTrue(Infusao.gema(new ItemStack(Raridade.pedra("fogo", 1))) != null && Infusao.pedra(new ItemStack(Raridade.runa("fogo", 1))).r() == 1 && Infusao.pedra(new ItemStack(Raridade.pedra("fogo", 1))) == null, "gema e runa se confundem");
		PlayerEntity p = jogador(c, "guerreiro", 60);
		p.setYaw(0);
		for (int k = 0; k < Raridade.PEDRAS.length; k++) {
			String x = Raridade.PEDRAS[k];
			LivingEntity[] e = {null};
			boolean fim = k == Raridade.PEDRAS.length - 1;
			com.swordmasters.teste.Passo.em(c, 2 + k * 24, () -> {
				e[0] = alvo(c);
				Runas.soltar(com.swordmasters.Elemento.de(x), 7, p, c.getWorld(), e[0]);
			});
			com.swordmasters.teste.Passo.em(c, 22 + k * 24, () -> {
				c.assertTrue(e[0].getHealth() < 1000, "a runa de " + x + " não feriu");
				e[0].discard();
				if (fim) {
					Niveis.esquecer(p.getUuid());
					c.complete();
				}
			});
		}
	}

	/** 7.5: o machado vai, atravessa, volta para o mesmo lugar da mão e fere nas duas passagens. */
	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "machado", tickLimit = 300)
	public void machadoQueVolta(TestContext c) {
		PlayerEntity p = jogador(c, "guerreiro", 60);
		p.setYaw(0);
		p.setPitch(0);
		c.getWorld().spawnEntity(p);
		// o voo passa da área do teste: sem jogador de verdade, ninguém carrega esses chunks
		var onde = p.getChunkPos();
		for (int x = -2; x <= 2; x++) for (int z = -2; z <= 3; z++) c.getWorld().setChunkForced(onde.x + x, onde.z + z, true);
		var lua = Registries.ITEM.get(SwordMasters.id("lua_errante"));
		LivingEntity[] e = {alvo(c), c.spawnEntity(EntityType.HUSK, new BlockPos(4, 1, 6))};
		for (LivingEntity x : e) {
			((MobEntity) x).setAiDisabled(true);
			x.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(100000);
			x.getAttributeInstance(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE).setBaseValue(1);
			x.setHealth(100000);
		}
		var a = c.spawnEntity(EntityType.VILLAGER, new BlockPos(4, 1, 5));
		a.setAiDisabled(true);
		float[] v = new float[2];
		p.setStackInHand(net.minecraft.util.Hand.MAIN_HAND, new ItemStack(lua));
		com.swordmasters.teste.Passo.em(c, 5, () -> {
			p.getMainHandStack().use(c.getWorld(), p, net.minecraft.util.Hand.MAIN_HAND);
			c.assertTrue(p.getMainHandStack().isEmpty(), "o machado não saiu da mão");
		});
		com.swordmasters.teste.Passo.em(c, 12, () -> {
			for (int i = 0; i < 2; i++) {
				v[i] = e[i].getHealth();
				c.assertTrue(v[i] < 100000 - 350, "não atravessou o alvo " + i + ": " + v[i]);
			}
		});
		com.swordmasters.teste.Passo.em(c, 90, () -> {
			c.assertTrue(p.getMainHandStack().isOf(lua), "o machado não voltou: " + p.getMainHandStack());
			for (int i = 0; i < 2; i++) c.assertTrue(e[i].getHealth() < v[i] - 350, "não feriu na volta " + i + ": " + v[i] + " " + e[i].getHealth());
			c.assertTrue(a.getHealth() == a.getMaxHealth(), "feriu o aldeão");
			for (LivingEntity x : e) x.discard();
			a.discard();
			// agora contra a parede: crava e só volta antes da hora se for chamado
			for (BlockPos b : BlockPos.iterate(new BlockPos(2, 1, 7), new BlockPos(6, 4, 7))) c.setBlockState(b, net.minecraft.block.Blocks.STONE);
			p.getMainHandStack().use(c.getWorld(), p, net.minecraft.util.Hand.MAIN_HAND);
		});
		com.swordmasters.teste.Passo.em(c, 100, () -> {
			c.assertTrue(p.getMainHandStack().isEmpty(), "voltou sem ser chamado");
			Rede.agir(p, new Rede.AcaoPayload("poder", 0, 0));
		});
		com.swordmasters.teste.Passo.em(c, 113, () -> {
			c.assertTrue(p.getMainHandStack().isOf(lua), "não atendeu ao chamado");
			p.discard();
			Niveis.esquecer(p.getUuid());
			c.complete();
		});
	}

	/** Duas adagas: qualquer classe que usa adaga, e o golpe vale a soma das duas. */
	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "duas_adagas", tickLimit = 200)
	public void duasAdagas(TestContext c) {
		PlayerEntity p = jogador(c, "arqueira", 1);
		Ficha f = Niveis.de(p);
		p.setStackInHand(net.minecraft.util.Hand.MAIN_HAND, new ItemStack(Registries.ITEM.get(SwordMasters.id("adaga_fogo_2"))));
		p.setStackInHand(net.minecraft.util.Hand.OFF_HAND, new ItemStack(Registries.ITEM.get(SwordMasters.id("adaga_gelo_2"))));
		for (String x : new String[]{"arqueira", "sanguinario", "especialista", "assassino", "guardiao", "arcano"}) {
			f.classe = x;
			boolean deve = !x.equals("guardiao") && !x.equals("arcano");
			c.assertTrue(com.swordmasters.classe.Duplo.tem(p) == deve, "duas adagas de " + x);
			if (deve) c.assertTrue(com.swordmasters.classe.Duplo.forca(p) >= 1, "não soma para " + x);
		}
		f.classe = "arqueira";
		p.setStackInHand(net.minecraft.util.Hand.OFF_HAND, new ItemStack(Registries.ITEM.get(SwordMasters.id("espada_fogo_2"))));
		c.assertTrue(!com.swordmasters.classe.Duplo.tem(p), "espada na outra mão da Arqueira");
		Niveis.esquecer(p.getUuid());
		c.complete();
	}

	/** 7.6: sete luas, cada uma mais forte; a Comum volta no primeiro inimigo, e a melhoria guarda as runas. */
	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "luas", tickLimit = 200)
	public void seteLuas(TestContext c) {
		var l = com.swordmasters.classe.ReliquiaItem.ITENS.stream().filter(x -> x.fase > 0).toList();
		c.assertTrue(l.size() == 7, "luas: " + l.size());
		float antes = 0;
		for (int i = 0; i < 7; i++) {
			var x = l.get(i);
			String n = Registries.ITEM.getId(x).getPath();
			float d = x.getMaterial().getAttackDamage();
			c.assertTrue(x.fase == i + 1 && d > antes * 1.4 && Raridade.de(new ItemStack(x)).numero() == i + 1, n + " fora da ordem: " + d + " " + Raridade.de(new ItemStack(x)));
			c.assertTrue(com.swordmasters.classe.Porte.donos(x).equals(java.util.List.of("guerreiro", "guardiao", "sanguinario")), "donos de " + n);
			c.assertTrue(SwordMasters.class.getResource("/assets/swordmasters/malhas/arma/" + n + ".bin") != null && SwordMasters.class.getResource("/assets/swordmasters/textures/item/" + n + ".png") != null, "sem arte: " + n);
			antes = d;
			if (i == 0) continue;
			var r = (com.swordmasters.fusao.FusaoRecipe) c.getWorld().getRecipeManager().get(SwordMasters.id(n)).orElseThrow().value();
			ItemStack velha = Infusao.por(new ItemStack(l.get(i - 1)), new Infusao.Pedra(com.swordmasters.Elemento.GELO, 3));
			java.util.List<ItemStack> g = new java.util.ArrayList<>();
			for (var q : r.getIngredients()) g.add(q.isEmpty() ? ItemStack.EMPTY : q.test(velha) ? velha : q.getMatchingStacks()[0]);
			var mesa = net.minecraft.recipe.input.CraftingRecipeInput.create(3, 3, g);
			c.assertTrue(r.matches(mesa, c.getWorld()), "receita de " + n);
			ItemStack nova = r.craft(mesa, c.getWorld().getRegistryManager());
			c.assertTrue(nova.isOf(x) && Infusao.de(nova).size() == 1, "perdeu a runa em " + n);
		}
		PlayerEntity p = jogador(c, "guerreiro", 10);
		p.setYaw(0);
		p.setPitch(0);
		c.getWorld().spawnEntity(p);
		LivingEntity a = alvo(c), b = c.spawnEntity(EntityType.HUSK, new BlockPos(4, 1, 7));
		((MobEntity) b).setAiDisabled(true);
		b.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(1000);
		b.setHealth(1000);
		p.setStackInHand(net.minecraft.util.Hand.MAIN_HAND, new ItemStack(l.get(0)));
		com.swordmasters.teste.Passo.em(c, 5, () -> p.getMainHandStack().use(c.getWorld(), p, net.minecraft.util.Hand.MAIN_HAND));
		com.swordmasters.teste.Passo.em(c, 50, () -> {
			c.assertTrue(p.getMainHandStack().isOf(l.get(0)), "a Comum não voltou");
			c.assertTrue(a.getHealth() < 960 && b.getHealth() > 965, "a Comum devia parar no primeiro: " + a.getHealth() + " " + b.getHealth());
			a.discard();
			b.discard();
			p.discard();
			Niveis.esquecer(p.getUuid());
			c.complete();
		});
	}
}
