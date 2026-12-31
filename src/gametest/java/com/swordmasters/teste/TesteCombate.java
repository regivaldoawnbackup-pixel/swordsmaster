package com.swordmasters.teste;

import com.swordmasters.Guarda;
import com.swordmasters.Mana;
import com.swordmasters.Numeros;
import com.swordmasters.Rolamento;
import com.swordmasters.monstro.Monstro;
import com.swordmasters.monstro.Monstros;
import com.swordmasters.nivel.Niveis;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.GameMode;

/** 5.2: rolamento, esquiva perfeita e números de dano. */
public class TesteCombate implements FabricGameTest {
	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "rolamento", tickLimit = 260)
	public void rolamento(TestContext c) {
		PlayerEntity p = c.createMockPlayer(GameMode.SURVIVAL);
		p.setPosition(c.getAbsolutePos(new BlockPos(2, 1, 4)).toBottomCenterPos());
		var e = c.spawnEntity(EntityType.HUSK, new BlockPos(5, 1, 4));
		e.setAiDisabled(true);
		var fonte = p.getDamageSources().mobAttack(e);
		c.assertTrue(p.damage(fonte, 1), "parado, o golpe acerta");
		p.timeUntilRegen = 0;
		Mana.somar(p, -Mana.de(p));
		c.assertTrue(Rolamento.rolar(p, 0) && Rolamento.rolando(p), "não rolou");
		float vida = p.getHealth();
		c.assertTrue(!p.damage(fonte, 5) && p.getHealth() == vida, "rolando, o golpe passa");
		c.assertTrue(Rolamento.contra(p) && Mana.de(p) > 0 && Niveis.de(p).fez.contains("esquiva"), "esquiva perfeita: mana " + Mana.de(p));
		c.assertTrue(p.damage(p.getDamageSources().starve(), 1), "fome não se desvia");
		c.assertTrue(Math.abs(Rolamento.contraAtaque(p, e, 10) - 15) < 0.01f && Rolamento.contraAtaque(p, e, 10) == 10, "o contra-ataque vale uma vez");
		c.assertTrue(!Rolamento.rolar(p, 0), "não dá para rolar por cima do próprio rolamento");
		// a esquiva perfeita devolveu um: ainda há dois
		Passo.em(c, 12, () -> {
			p.timeUntilRegen = 0;
			c.assertTrue(!Rolamento.rolando(p) && p.damage(fonte, 1), "a proteção acaba");
			c.assertTrue(Rolamento.rolar(p, 0), "o segundo");
		});
		Passo.em(c, 24, () -> c.assertTrue(Rolamento.rolar(p, 0), "o terceiro, que a esquiva devolveu"));
		Passo.em(c, 36, () -> {
			c.assertTrue(!Rolamento.rolar(p, 0), "sem fôlego");
			c.getWorld().spawnEntity(p);
		});
		Passo.em(c, 240, () -> {
			// só jogadores ligados ao servidor recuperam o fôlego sozinhos; aqui basta não estourar
			p.discard();
			c.complete();
		});
	}

	/** 7.7: a guarda corta o golpe da frente, o aparo não deixa passar nada, e as costas continuam abertas. */
	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "guarda", tickLimit = 200)
	public void guarda(TestContext c) {
		PlayerEntity p = c.createMockPlayer(GameMode.SURVIVAL);
		p.setPosition(c.getAbsolutePos(new BlockPos(3, 1, 3)).toBottomCenterPos());
		p.setYaw(0);
		p.setStackInHand(net.minecraft.util.Hand.MAIN_HAND, new net.minecraft.item.ItemStack(net.minecraft.registry.Registries.ITEM.get(com.swordmasters.SwordMasters.id("espada_raio"))));
		var frente = c.spawnEntity(EntityType.HUSK, new BlockPos(3, 1, 5));
		var costas = c.spawnEntity(EntityType.HUSK, new BlockPos(3, 1, 1));
		frente.setAiDisabled(true);
		costas.setAiDisabled(true);
		var golpe = p.getDamageSources().mobAttack(frente);
		float[] solto = {0};
		p.damage(golpe, 6);
		solto[0] = p.getMaxHealth() - p.getHealth();
		c.assertTrue(solto[0] > 0.5f, "sem guarda o golpe entra: " + solto[0]);
		p.setHealth(p.getMaxHealth());
		p.timeUntilRegen = 0;
		Guarda.pedir(p, true);
		c.assertTrue(Guarda.erguida(p), "não ergueu a guarda");
		c.assertTrue(!p.damage(golpe, 6) && p.getHealth() == p.getMaxHealth() && Rolamento.contra(p), "o aparo na hora não deixa passar e abre o contra-ataque");
		c.assertTrue(com.swordmasters.Atordoar.tonto(frente), "o aparado perde o equilíbrio");
		frente.removeStatusEffect(com.swordmasters.Atordoar.TONTO); // para os golpes seguintes do teste
		Passo.em(c, 12, () -> {
			p.timeUntilRegen = 0;
			p.damage(golpe, 6);
			float levou = p.getMaxHealth() - p.getHealth();
			c.assertTrue(levou > 0 && levou < solto[0] * 0.5f, "a guarda corta mais da metade: " + levou + " de " + solto[0]);
			c.assertTrue(Guarda.firmeza(p) < 100, "segurar gasta firmeza");
			p.setHealth(p.getMaxHealth());
			p.timeUntilRegen = 0;
			p.damage(p.getDamageSources().mobAttack(costas), 6);
			c.assertTrue(p.getMaxHealth() - p.getHealth() > solto[0] * 0.8f, "pelas costas entra inteiro");
			for (int i = 0; i < 12 && Guarda.erguida(p); i++) {
				p.setHealth(p.getMaxHealth());
				p.timeUntilRegen = 0;
				p.damage(golpe, 9);
			}
			c.assertTrue(!Guarda.erguida(p), "a guarda quebra quando a firmeza acaba");
			Guarda.pedir(p, true);
			c.assertTrue(!Guarda.erguida(p), "quebrada, ela espera para voltar");
		});
		Passo.em(c, 80, () -> {
			Guarda.pedir(p, true);
			c.assertTrue(Guarda.erguida(p), "depois ela volta");
			double lento = p.getAttributeValue(net.minecraft.entity.attribute.EntityAttributes.GENERIC_MOVEMENT_SPEED);
			Guarda.pedir(p, false);
			c.assertTrue(!Guarda.erguida(p) && p.getAttributeValue(net.minecraft.entity.attribute.EntityAttributes.GENERIC_MOVEMENT_SPEED) > lento * 1.5, "baixar devolve a velocidade");
			// abrir e fechar sem parar não apara
			Guarda.pedir(p, true);
			p.setHealth(p.getMaxHealth());
			p.timeUntilRegen = 0;
			p.damage(golpe, 6);
			c.assertTrue(p.getHealth() < p.getMaxHealth(), "reabrir logo em seguida é só guarda");
			p.setStackInHand(net.minecraft.util.Hand.MAIN_HAND, new net.minecraft.item.ItemStack(net.minecraft.item.Items.STICK));
			Guarda.pedir(p, false);
			Guarda.pedir(p, true);
			c.assertTrue(!Guarda.erguida(p), "sem arma não há guarda");
			Niveis.esquecer(p.getUuid());
			c.complete();
		});
	}

	/** 6.9: começar o golpe não gasta a recarga, senão o dano, que vem depois, sairia fraco. */
	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "esgrima", tickLimit = 80)
	public void esgrima(TestContext c) {
		PlayerEntity p = c.createMockPlayer(GameMode.SURVIVAL);
		p.setPosition(c.getAbsolutePos(new BlockPos(2, 1, 4)).toBottomCenterPos());
		c.getWorld().spawnEntity(p);
		Passo.em(c, 40, () -> {
			c.assertTrue(p.getAttackCooldownProgress(0) >= 1, "a recarga encheu: " + p.getAttackCooldownProgress(0));
			com.swordmasters.rede.Rede.agir(p, new com.swordmasters.rede.Rede.AcaoPayload("golpe", 0, 0));
			c.assertTrue(p.handSwinging && p.getAttackCooldownProgress(0) >= 1, "o começo do golpe não gasta a recarga");
			com.swordmasters.rede.Rede.agir(p, new com.swordmasters.rede.Rede.AcaoPayload("golpe", 1, 0));
			c.assertTrue(p.getAttackCooldownProgress(0) < 0.5f, "golpe no vazio gasta");
			boolean antes = Niveis.de(p).semEsgrima;
			com.swordmasters.rede.Rede.agir(p, new com.swordmasters.rede.Rede.AcaoPayload("esgrima", 0, 0));
			c.assertTrue(Niveis.de(p).semEsgrima != antes, "a opção troca");
			p.discard();
			c.complete();
		});
	}

	private static net.minecraft.item.ItemStack item(String n) {
		var i = net.minecraft.registry.Registries.ITEM.get(com.swordmasters.SwordMasters.id(n));
		if (i == net.minecraft.item.Items.AIR) throw new IllegalStateException("não existe: " + n);
		return new net.minecraft.item.ItemStack(i);
	}

	/** 6.9: só valem as armas das duas classes do jogador. */
	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "porte", tickLimit = 40)
	public void porte(TestContext c) {
		PlayerEntity p = c.createMockPlayer(GameMode.SURVIVAL);
		p.setPosition(c.getAbsolutePos(new BlockPos(2, 1, 4)).toBottomCenterPos());
		var e = c.spawnEntity(EntityType.HUSK, new BlockPos(3, 1, 4));
		e.setAiDisabled(true);
		var f = Niveis.de(p);
		f.classe = f.segunda = "";
		String[] armas = {"espada_luz", "espada_fogo_5", "espada_vazio", "adaga_fogo", "martelo_terra", "cajado_agua", "arco_luz", "escudo_dragao", "espada_supremo_5", "trindade_fogo", "kunai_sombria", "livro_magia_1", "quebra_eras"};
		for (String a : armas) c.assertTrue(com.swordmasters.classe.Porte.pode(p, item(a)), "sem classe, tudo vale: " + a);
		String[] guerreiro = {"espada_luz", "espada_fogo_5", "martelo_terra", "escudo_dragao", "espada_supremo_5", "trindade_fogo", "quebra_eras", "martelo_guerra"};
		f.classe = "guerreiro";
		for (String a : armas) c.assertTrue(com.swordmasters.classe.Porte.pode(p, item(a)) == java.util.List.of(guerreiro).contains(a), "guerreiro e " + a);
		var ataque = net.fabricmc.fabric.api.event.player.AttackEntityCallback.EVENT.invoker();
		var uso = net.fabricmc.fabric.api.event.player.UseItemCallback.EVENT.invoker();
		var mao = net.minecraft.util.Hand.MAIN_HAND;
		p.setStackInHand(mao, item("cajado_agua"));
		c.assertTrue(ataque.interact(p, c.getWorld(), mao, e, null) == net.minecraft.util.ActionResult.FAIL, "cajado na mão do guerreiro não bate");
		c.assertTrue(uso.interact(p, c.getWorld(), mao).getResult() == net.minecraft.util.ActionResult.FAIL, "nem solta magia");
		c.assertTrue(com.swordmasters.classe.MagicoItem.naMao(p) == null, "nem conta como arma na mão");
		f.segunda = "arcano";
		c.assertTrue(ataque.interact(p, c.getWorld(), mao, e, null) == net.minecraft.util.ActionResult.PASS && uso.interact(p, c.getWorld(), mao).getResult() == net.minecraft.util.ActionResult.PASS, "com a segunda classe, vale");
		p.setStackInHand(mao, item("adaga_fogo"));
		p.setStackInHand(net.minecraft.util.Hand.OFF_HAND, item("espada_fogo"));
		c.assertTrue(!com.swordmasters.classe.Duplo.tem(p), "duas lâminas pedem as duas permitidas");
		p.setStackInHand(mao, item("espada_luz"));
		c.assertTrue(com.swordmasters.classe.Duplo.tem(p), "duas espadas, sim");
		p.equipStack(net.minecraft.entity.EquipmentSlot.HEAD, item("traje_elmo_assassino"));
		p.equipStack(net.minecraft.entity.EquipmentSlot.CHEST, item("traje_peitoral_guerreiro"));
		com.swordmasters.classe.Porte.conferirTraje(p);
		c.assertTrue(p.getEquippedStack(net.minecraft.entity.EquipmentSlot.HEAD).isEmpty() && !p.getEquippedStack(net.minecraft.entity.EquipmentSlot.CHEST).isEmpty(), "traje de outra classe sai; o da sua fica");
		c.assertTrue(p.getInventory().containsAny(s -> s.isOf(item("traje_elmo_assassino").getItem())), "e volta para a mochila");
		for (String k : com.swordmasters.classe.Classes.LISTA) {
			c.assertTrue(com.swordmasters.classe.Porte.FAMILIAS.values().stream().filter(l -> l.contains(k)).count() >= (k.equals("lutador") ? 1 : 2), "poucas armas: " + k);
			c.assertTrue(com.swordmasters.classe.Porte.donos(item("traje_elmo_" + k).getItem()).equals(java.util.List.of(k)), "traje de " + k);
		}
		f.classe = f.segunda = "";
		p.discard();
		c.complete();
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "numeros", tickLimit = 60)
	public void numeros(TestContext c) {
		PlayerEntity p = c.createMockPlayer(GameMode.SURVIVAL);
		Niveis.de(p).dif = 0;
		var e = c.spawnEntity(EntityType.HUSK, new BlockPos(5, 1, 4));
		c.assertTrue(Math.abs(Numeros.valor(p, e, 7) - 7) < 0.01f, "monstro comum: " + Numeros.valor(p, e, 7));
		Monstro m = c.spawnEntity(Monstros.TIPOS.get("mestre"), new BlockPos(4, 1, 4));
		m.setAiDisabled(true);
		m.damage(p.getDamageSources().playerAttack(p), 20);
		float tirou = m.getMaxHealth() - m.getHealth(), mostra = Numeros.valor(p, m, tirou);
		System.out.println("NUMEROS chefe tirou " + tirou + " mostra " + mostra);
		c.assertTrue(mostra > 10 && mostra < 60, "o número no chefe segue a força do golpe: " + mostra);
		m.discard();
		e.discard();
		c.complete();
	}

	/** Os ângulos que vão para os ossos têm de refazer o mesmo giro: é o que põe as duas mãos no cabo. */
	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
	public void giros(TestContext c) {
		var r = net.minecraft.util.math.random.Random.create(7);
		for (int i = 0; i < 2000; i++) {
			var g = new org.joml.Quaternionf(r.nextFloat() - 0.5f, r.nextFloat() - 0.5f, r.nextFloat() - 0.5f, r.nextFloat() - 0.5f).normalize();
			var a = com.swordmasters.Giros.angulos(g);
			var v = new org.joml.Vector3f(1, 2, 3);
			float erro = g.transform(new org.joml.Vector3f(v)).distance(new org.joml.Quaternionf().rotationZYX(a.z, a.y, a.x).transform(v));
			c.assertTrue(erro < 0.02f, "giro " + g + " errou " + erro);
		}
		c.complete();
	}
}
