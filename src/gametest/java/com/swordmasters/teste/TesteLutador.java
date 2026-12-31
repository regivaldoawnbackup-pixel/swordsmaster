package com.swordmasters.teste;

import com.swordmasters.SwordMasters;
import com.swordmasters.classe.ArmaItem;
import com.swordmasters.classe.Classes;
import com.swordmasters.classe.Duplo;
import com.swordmasters.classe.Lutador;
import com.swordmasters.classe.Porte;
import com.swordmasters.equipamento.ArmaduraItem;
import com.swordmasters.nivel.Ficha;
import com.swordmasters.nivel.Hab;
import com.swordmasters.nivel.Niveis;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.GameMode;

import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** 9.0: a outra mão bate em qualquer classe, o Lutador e as luvas dele, e as armaduras de samurai. */
public class TesteLutador implements FabricGameTest {
	private static Item item(String n) {
		Item i = Registries.ITEM.get(n.contains(":") ? Identifier.of(n) : SwordMasters.id(n));
		if (i == net.minecraft.item.Items.AIR) throw new IllegalStateException("item ausente: " + n);
		return i;
	}

	private static PlayerEntity jogador(TestContext c, String classe, int nivel) {
		PlayerEntity p = c.createMockPlayer(GameMode.SURVIVAL);
		por(c, p);
		Ficha f = Niveis.de(p);
		f.classe = classe;
		f.segunda = "";
		f.nivel = nivel;
		return p;
	}

	private static void por(TestContext c, PlayerEntity p) {
		p.setPosition(c.getAbsolutePos(new BlockPos(2, 1, 4)).toBottomCenterPos());
		p.setYaw(-90);
		p.setPitch(5);
	}

	private static LivingEntity alvo(TestContext c, boolean firme) {
		LivingEntity e = c.spawnEntity(EntityType.HUSK, new BlockPos(4, 1, 4));
		e.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(1024);
		if (firme) e.getAttributeInstance(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE).setBaseValue(1);
		e.setHealth(1024);
		((MobEntity) e).setAiDisabled(firme);
		return e;
	}

	/** O mesmo caminho do jogo: o aviso do golpe e depois o golpe. */
	private static void bate(PlayerEntity p, LivingEntity e) {
		try {
			var pronto = LivingEntity.class.getDeclaredField("lastAttackedTicks");
			pronto.setAccessible(true);
			pronto.setInt(p, 40);
		} catch (ReflectiveOperationException x) {
			throw new IllegalStateException(x);
		}
		AttackEntityCallback.EVENT.invoker().interact(p, p.getWorld(), Hand.MAIN_HAND, e, null);
		p.attack(e);
	}

	/** Todas as classes, com as armas delas aos pares, inclusive as pesadas e as do jogo comum. */
	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "outra_mao", tickLimit = 1400)
	public void outraMao(TestContext c) {
		String[][] l = {{"guardiao", "espada_luz", "espada_gelo_5"}, {"sanguinario", "espada_fogo_5", "espada_vento_5"}, {"invocador", "espada_luz", "espada_terra_3"}, {"arqueira", "adaga_fogo", "adaga_gelo_2"}, {"especialista", "adaga_fogo", "espada_agua_2"},
				{"guerreiro", "martelo_terra", "martelo_fogo_2"}, {"guerreiro", "lua_errante", "espada_luz"}, {"guerreiro", "lamina_brasas", "lamina_brasas"}, {"guerreiro", "martelo_guerra_4", "espada_fogo_3"}, {"guardiao", "espada_vazio_5", "espada_vazio_5"}, {"guardiao", "maca_sagrada_4", "martelo_luz"},
				{"assassino", "kunai_sombria_4", "kunai_sombria_4"}, {"sanguinario", "ceifa_rubra_4", "adaga_sangue_2"}, {"arcano", "espada_astral_5", "espada_wither_5"}, {"lutador", "luva_fogo", "luva_gelo_2"}, {"lutador", "punhos_tigre_4", "luva_raio_2"},
				{"guerreiro", "minecraft:diamond_sword", "minecraft:diamond_axe"}, {"arcano", "minecraft:iron_sword", "minecraft:iron_sword"}, {"", "espada_luz", "espada_fogo_5"}};
		for (int k = 0; k < l.length; k++) {
			String[] q = l[k];
			boolean fim = k == l.length - 1;
			PlayerEntity[] p = {null};
			LivingEntity[] e = {null};
			float[] v = {0};
			String qual = String.join(" + ", q);
			Passo.em(c, 2 + k * 60, () -> {
				p[0] = jogador(c, q[0], 50);
				p[0].setStackInHand(Hand.MAIN_HAND, new ItemStack(item(q[1])));
				p[0].setStackInHand(Hand.OFF_HAND, new ItemStack(item(q[2])));
				c.assertTrue(Duplo.tem(p[0]) && Duplo.dano(p[0].getOffHandStack()) > 3, "não luta com as duas: " + qual);
				e[0] = alvo(c, true);
				p[0].tick();
			});
			Passo.em(c, 10 + k * 60, () -> {
				por(c, p[0]);
				bate(p[0], e[0]);
				c.assertTrue(e[0].getHealth() < 1024, "a primeira mão não feriu: " + qual);
			});
			Passo.em(c, 13 + k * 60, () -> v[0] = e[0].getHealth());
			Passo.em(c, 16 + k * 60, () -> {
				c.assertTrue(e[0].getHealth() < v[0] || e[0].isDead(), "a outra mão não feriu: " + qual);
				e[0].discard();
				Niveis.esquecer(p[0].getUuid());
				if (fim) c.complete();
			});
		}
	}

	/** A arma que não é da classe continua parada na outra mão, e a principal bate sozinha. */
	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "outra_mao2", tickLimit = 60)
	public void outraMaoDeOutro(TestContext c) {
		PlayerEntity p = jogador(c, "arqueira", 50);
		LivingEntity e = alvo(c, true);
		p.setStackInHand(Hand.MAIN_HAND, new ItemStack(item("adaga_terra")));
		p.setStackInHand(Hand.OFF_HAND, new ItemStack(item("martelo_terra")));
		c.assertTrue(!Duplo.tem(p), "martelo não é da Arqueira");
		p.setStackInHand(Hand.OFF_HAND, new ItemStack(item("escudo_fogo")));
		c.assertTrue(!Duplo.lamina(p.getOffHandStack()) && !Duplo.lamina(new ItemStack(item("cajado_fogo"))) && !Duplo.lamina(new ItemStack(item("arco_fogo"))) && !Duplo.lamina(new ItemStack(net.minecraft.item.Items.TORCH)) && !Duplo.lamina(ItemStack.EMPTY), "só arma de perto bate na outra mão");
		e.discard();
		Niveis.esquecer(p.getUuid());
		c.complete();
	}

	/** Três socos: o terceiro é o gancho, que fere duas vezes e tira o inimigo do chão. */
	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "luvas", tickLimit = 120)
	public void sequencia(TestContext c) {
		PlayerEntity p = jogador(c, "lutador", 30);
		p.setStackInHand(Hand.MAIN_HAND, new ItemStack(item("luva_terra_2")));
		LivingEntity e = alvo(c, false);
		e.addStatusEffect(new net.minecraft.entity.effect.StatusEffectInstance(net.minecraft.entity.effect.StatusEffects.SLOWNESS, 9999, 9));
		c.assertTrue(!Duplo.tem(p) && Porte.pode(p, p.getMainHandStack()) && Porte.donos(item("punho_tita")).contains("lutador"), "luvas do Lutador");
		c.assertTrue(p.getMainHandStack().getItem() instanceof ArmaItem a && a.luva && !a.martelo && Lutador.luva(a), "é luva");
		float[] v = {0};
		double chao = e.getY();
		double[] alto = {0};
		for (int k = 0; k < 3; k++) Passo.em(c, 5 + k * 12, () -> {
			por(c, p);
			p.setPosition(e.getPos().add(-1.8, 0, 0));
			bate(p, e);
			v[0] = e.getHealth();
		});
		for (int t = 30; t < 50; t++) Passo.em(c, t, () -> alto[0] = Math.max(alto[0], e.getY() - chao));
		Passo.em(c, 52, () -> {
			c.assertTrue(e.getHealth() < v[0] - 5, "o gancho não bateu de novo: " + v[0] + " " + e.getHealth());
			c.assertTrue(alto[0] > 0.4, "o gancho não levantou: " + alto[0]);
			e.discard();
			Niveis.esquecer(p.getUuid());
			c.complete();
		});
	}

	/** Quanto o Lutador fere por segundo, perto das outras classes de curta distância no mesmo nível. */
	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "luvas_forca", tickLimit = 2600)
	public void forca(TestContext c) {
		String[][] l = {{"guerreiro", "espada_dragao_5", ""}, {"assassino", "adaga_dragao_2", "adaga_dragao_2"}, {"sanguinario", "espada_sangue_5", ""}, {"lutador", "luva_dragao_2", ""}, {"lutador", "punhos_tigre_4", ""}, {"lutador", "luva_fogo", ""}, {"assassino", "adaga_fogo", "adaga_fogo"}};
		Map<Integer, Double> r = new HashMap<>();
		for (int k = 0; k < l.length; k++) {
			int n = k, de = 2 + k * 260;
			PlayerEntity[] p = {null};
			LivingEntity[] e = {null};
			double[] soma = {0};
			Passo.em(c, de, () -> {
				p[0] = jogador(c, l[n][0], 100);
				c.getWorld().spawnEntity(p[0]);
				Ficha f = Niveis.de(p[0]);
				f.redistribuir();
				f.melhorar(Hab.FORCA, 60);
				p[0].setStackInHand(Hand.MAIN_HAND, new ItemStack(item(l[n][1])));
				if (!l[n][2].isEmpty()) p[0].setStackInHand(Hand.OFF_HAND, new ItemStack(item(l[n][2])));
				com.swordmasters.equipamento.Bonus.contar(p[0]);
				Niveis.aplicarCorpo(p[0]);
				p[0].setHealth(p[0].getMaxHealth());
				e[0] = alvo(c, true);
				e[0].getAttributeInstance(EntityAttributes.GENERIC_ARMOR).setBaseValue(30);
			});
			for (int t = 10; t < 250; t++) Passo.em(c, de + t, () -> {
				soma[0] += 1024 - e[0].getHealth();
				e[0].setHealth(1024);
				por(c, p[0]);
				p[0].setVelocity(0, 0, 0);
				Duplo.cuidar(p[0]);
				if (p[0].getAttackCooldownProgress(0) >= 1) {
					AttackEntityCallback.EVENT.invoker().interact(p[0], p[0].getWorld(), Hand.MAIN_HAND, e[0], null);
					p[0].attack(e[0]);
				}
			});
			Passo.em(c, de + 252, () -> {
				r.put(n, soma[0] / 12);
				System.out.println("LIMITE forca " + String.join(" ", l[n]) + ": " + Math.round(soma[0] / 12) + " por segundo");
				e[0].discard();
				p[0].discard();
				Niveis.esquecer(p[0].getUuid());
				if (n < l.length - 1) return;
				double melhor = Math.max(r.get(0), Math.max(r.get(1), r.get(2)));
				c.assertTrue(r.get(3) > r.get(1) * 0.6 && r.get(3) < melhor * 1.5, "luva de dragão fora da linha: " + r);
				c.assertTrue(r.get(5) > r.get(6) * 0.6 && r.get(5) < r.get(6) * 1.6, "luva simples fora da linha: " + r);
				c.complete();
			});
		}
	}

	private static java.io.InputStream abre(String n) {
		return SwordMasters.class.getResourceAsStream("/assets/swordmasters/" + n);
	}

	/** Cada peça e cada luva tem malha, textura e ícone, e a malha cabe em quem veste. */
	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
	public void desenhos(TestContext c) {
		List<String> erros = new ArrayList<>();
		int n = 0;
		for (Item i : Registries.ITEM) {
			boolean luva = Lutador.luva(i);
			if (!luva && !(i instanceof ArmaduraItem)) continue;
			n++;
			String id = Registries.ITEM.getId(i).getPath(), m = luva ? "luva/" + id : "armadura/" + ((ArmaduraItem) i).malha, t = luva ? "luva/" + id : "armadura/" + ((ArmaduraItem) i).textura;
			for (String f : new String[]{"textures/" + t + ".png", "textures/item/" + id + ".png", "models/item/" + id + ".json"}) if (abre(f) == null) erros.add("falta " + f);
			try (var d = new DataInputStream(new BufferedInputStream(abre("malhas/" + m + ".bin")))) {
				if (d.readInt() != -2) erros.add(m + " formato");
				int ossos = d.readInt(), faces = 0;
				for (int o = 0; o < ossos; o++) {
					byte[] nome = new byte[d.readShort()];
					d.readFully(nome);
					String q = new String(nome);
					if (!Set.of("head", "body", "rightArm", "leftArm", "rightLeg", "leftLeg").contains(q) || luva && !q.endsWith("Arm")) erros.add(m + " osso " + q);
					d.skipBytes(12);
					int acesos = d.readInt(), f = d.readInt();
					if (acesos > f || f < 4) erros.add(m + " faces acesas " + acesos + "/" + f);
					faces += f;
					for (int k = 0; k < f; k++) {
						for (int v = 0; v < 20; v++) {
							float x = d.readShort() / 800f;
							if (v % 5 < 3 && Math.abs(x) > 30) erros.add(m + " passou do corpo " + x);
						}
						d.skipBytes(3);
					}
				}
				if (d.read() != -1) erros.add(m + " sobrou dado");
				if (faces < 180 || faces > 3200) erros.add(m + " faces " + faces);
			} catch (java.io.IOException | NullPointerException e) {
				erros.add(m + " " + e);
			}
		}
		System.out.println("LIMITE armaduras e luvas: " + n);
		c.assertTrue(erros.isEmpty(), "desenhos: " + erros.stream().limit(12).toList());
		c.assertTrue(n == 15 * 4 * 5 + 8 * 4 + 32 + 4 + 2, "peças: " + n);
		c.complete();
	}

	/** 9.1: a rasteira derruba, o pulo duplo é de quem é ágil, e as passivas valendo aparecem com a conta certa. */
	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "movimento", tickLimit = 200)
	public void movimento(TestContext c) {
		PlayerEntity p = jogador(c, "guerreiro", 40);
		c.getWorld().spawnEntity(p);
		LivingEntity e = alvo(c, false);
		e.setPosition(p.getPos().add(1, 0, 0));
		c.assertTrue(!com.swordmasters.Movimento.mover(p, com.swordmasters.Movimento.PULA, 0), "guerreiro não pula duas vezes");
		c.assertTrue(com.swordmasters.Movimento.mover(p, com.swordmasters.Movimento.DESLIZA, 270), "não deslizou");
		c.assertTrue(!com.swordmasters.Movimento.mover(p, com.swordmasters.Movimento.DESLIZA, 270), "deslizou duas vezes seguidas");
		Passo.em(c, 14, () -> {
			c.assertTrue(e.getHealth() < 1024 && e.hasStatusEffect(net.minecraft.entity.effect.StatusEffects.SLOWNESS), "a rasteira não pegou: " + e.getHealth());
			Ficha f = Niveis.de(p);
			f.classe = "assassino";
			f.nivel = 14;
			c.assertTrue(!com.swordmasters.Movimento.agil(f), "pulo duplo antes do nível");
			f.nivel = 15;
			p.fallDistance = 9;
			c.assertTrue(com.swordmasters.Movimento.mover(p, com.swordmasters.Movimento.PULA, 0) && p.fallDistance == 0, "pulo duplo do Assassino");
			f.semMovimento = true;
			c.assertTrue(Ficha.ler(f.gravar()).semMovimento && !com.swordmasters.Movimento.mover(p, com.swordmasters.Movimento.SOBE, 0), "a opção desliga");
			f.semMovimento = false;
			f.classe = "guerreiro";
			f.nivel = 100;
			p.setHealth(p.getMaxHealth());
			for (int i = 0; i < 40; i++) p.tick();
			for (int i = 0; i < 3; i++) com.swordmasters.classe.Passivas.acertar(p, e);
			var l = com.swordmasters.classe.Passivas.ativas(p);
			c.assertTrue(l.stream().anyMatch(x -> x.nome().equals("pa_guerreiro_0") && x.vezes() == 3 && x.falta() > 90), "passivas: " + l);
			for (var x : l) c.assertTrue(abre("textures/habilidade/" + x.nome() + ".png") != null, "sem desenho: " + x.nome());
			e.discard();
			p.discard();
			Niveis.esquecer(p.getUuid());
			c.complete();
		});
	}

	/** 9.1: cada arma tem o próprio desenho nas teclas do poder e do superpoder. */
	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
	public void teclas(TestContext c) {
		List<String> sem = new ArrayList<>();
		for (Item i : Registries.ITEM) {
			List<String> l = i instanceof com.swordmasters.EspadaItem e ? List.of("po_" + e.tipo.id(), "su_" + e.tipo.id())
					: i instanceof ArmaItem a ? List.of((a.luva ? "lu_" : a.martelo ? "ma_" : "ad_") + a.tipo.id())
					: i instanceof com.swordmasters.classe.ReliquiaItem r ? List.of("re_" + r.jeito)
					: i instanceof com.swordmasters.classe.MagicoItem m && m.tipo == com.swordmasters.classe.MagicoItem.Tipo.CAJADO ? List.of(com.swordmasters.classe.Magia.icone(null, m, false), com.swordmasters.classe.Magia.icone(null, m, true)) : List.of();
			for (String n : l) if (abre("textures/habilidade/" + n + ".png") == null) sem.add(n);
		}
		c.assertTrue(sem.isEmpty(), "sem desenho: " + sem);
		c.complete();
	}

	/** A receita das luvas usa o Graveto Divino, e a classe aparece na escolha com tudo no lugar. */
	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
	public void classe(TestContext c) {
		c.assertTrue(com.swordmasters.classe.Caminhos.BASES.contains("lutador") && Classes.LISTA.contains("lutador") && com.swordmasters.classe.Caminhos.ramos("lutador").isEmpty(), "base");
		c.assertTrue(Classes.doGrupo("lutador", true).size() == 6 && Classes.passivas("lutador") == 5 && com.swordmasters.classe.Vocacao.da("lutador").size() == 2 && com.swordmasters.classe.Talentos.da("lutador").size() == 15, "habilidades, passivas, vocações e talentos");
		for (String r : new String[]{"luva_fogo", "luva_supremo", "punhos_tigre"}) {
			var ing = c.getWorld().getRecipeManager().get(SwordMasters.id(r)).orElseThrow().value().getIngredients();
			c.assertTrue(ing.stream().anyMatch(x -> x.test(new ItemStack(item("graveto_divino")))), "sem Graveto Divino: " + r);
		}
		for (String r : new String[]{"luva_fogo_2", "punhos_tigre_4", "traje_elmo_lutador", "traje_peitoral_lutador", "traje_calcas_lutador", "traje_botas_lutador"}) c.assertTrue(c.getWorld().getRecipeManager().get(SwordMasters.id(r)).isPresent(), "sem receita: " + r);
		PlayerEntity p = c.createMockPlayer(GameMode.SURVIVAL);
		com.swordmasters.rede.Rede.agir(p, new com.swordmasters.rede.Rede.AcaoPayload("classe", Classes.TODAS.indexOf("lutador"), 0));
		c.assertTrue(Niveis.de(p).classe.equals("lutador") && p.getInventory().containsAny(Set.of(item("punhos_tigre"))), "escolheu e recebeu a arma");
		Niveis.esquecer(p.getUuid());
		c.complete();
	}
}
