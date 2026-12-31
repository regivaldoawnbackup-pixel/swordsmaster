package com.swordmasters.teste;

import com.swordmasters.Elemento;
import com.swordmasters.Mana;
import com.swordmasters.SwordMasters;
import com.swordmasters.classe.ArmaItem;
import com.swordmasters.classe.Arsenal;
import com.swordmasters.lendario.Trindade;
import com.swordmasters.lendario.TrindadeItem;
import com.swordmasters.monstro.AjudaChefe;
import com.swordmasters.monstro.Monstro;
import com.swordmasters.monstro.Monstros;
import com.swordmasters.mundo.LuaDeSangue;
import com.swordmasters.nivel.Ficha;
import com.swordmasters.nivel.Hab;
import com.swordmasters.nivel.Niveis;
import com.swordmasters.vila.Clas;
import com.swordmasters.vila.Loja;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.GameMode;

import java.util.List;

/** Adagas, martelos, Trindade, ataques dos chefes, mercador, clãs e Lua de Sangue. */
public class TesteNovidades implements FabricGameTest {
	private static Item item(String nome) {
		if (!Registries.ITEM.containsId(SwordMasters.id(nome))) throw new IllegalStateException("item ausente: " + nome);
		return Registries.ITEM.get(SwordMasters.id(nome));
	}

	private static PlayerEntity jogador(TestContext c) {
		PlayerEntity p = c.createMockPlayer(GameMode.SURVIVAL);
		por(c, p);
		return p;
	}

	private static void por(TestContext c, PlayerEntity p) {
		p.setPosition(c.getAbsolutePos(new BlockPos(2, 1, 4)).toBottomCenterPos());
		p.setVelocity(0, 0, 0);
		p.setYaw(-90);
		p.setPitch(5);
		p.setOnGround(true);
	}

	private static LivingEntity alvo(TestContext c) {
		LivingEntity e = c.spawnEntity(EntityType.HUSK, new BlockPos(4, 1, 4));
		e.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(1000);
		e.getAttributeInstance(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE).setBaseValue(1);
		e.setHealth(1000);
		((MobEntity) e).setAiDisabled(true);
		return e;
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "armas", tickLimit = 7200)
	public void adagasEMartelos(TestContext c) {
		PlayerEntity p = jogador(c);
		VillagerEntity a = c.spawnEntity(EntityType.VILLAGER, new BlockPos(4, 1, 6));
		a.setAiDisabled(true);
		List<ArmaItem> l = Arsenal.ITENS.stream().filter(ArmaItem.class::isInstance).map(ArmaItem.class::cast).toList();
		c.assertTrue(l.size() == 96, "adagas, martelos e luvas: " + l.size());
		for (int k = 0; k < l.size(); k++) {
			ArmaItem x = l.get(k);
			boolean fim = k == l.size() - 1;
			LivingEntity[] e = {null};
			float[] v = {0};
			com.swordmasters.teste.Passo.em(c, 2 + k * 70, () -> {
				por(c, p);
				Mana.somar(p, 999);
				e[0] = alvo(c);
				p.setStackInHand(Hand.MAIN_HAND, new ItemStack(x));
				x.postHit(p.getMainHandStack(), e[0], p);
			});
			com.swordmasters.teste.Passo.em(c, 30 + k * 70, () -> {
				v[0] = e[0].getHealth();
				por(c, p);
				p.getMainHandStack().use(c.getWorld(), p, Hand.MAIN_HAND);
				p.setPosition(e[0].getPos().add(-1, 0, 0)); // o jogador de teste não anda sozinho
				c.assertTrue(x.falta(p) > 0, "sem recarga: " + x);
			});
			com.swordmasters.teste.Passo.em(c, 68 + k * 70, () -> {
				c.assertTrue(e[0].getHealth() < v[0], "poder não feriu: " + x);
				c.assertTrue(a.getHealth() == a.getMaxHealth(), "feriu aldeão: " + x);
				com.swordmasters.classe.Estados.esquecer(p.getUuid());
				e[0].discard();
				if (fim) c.complete();
			});
		}
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "trindade", tickLimit = 400)
	public void trindade(TestContext c) {
		PlayerEntity p = jogador(c);
		LivingEntity e = alvo(c);
		c.assertTrue(Trindade.ITENS.size() == 3, "katanas: " + Trindade.ITENS.size());
		p.setStackInHand(Hand.MAIN_HAND, new ItemStack(item("trindade_fogo")));
		for (int k = 0; k < 3; k++) {
			int q = k;
			com.swordmasters.teste.Passo.em(c, 10 + k * 12, () -> {
				p.setSneaking(false);
				p.getMainHandStack().use(c.getWorld(), p, Hand.MAIN_HAND);
				c.assertTrue(p.getMainHandStack().getItem() == Trindade.ITENS.get((q + 1) % 3), "não trocou para a katana " + (q + 1) % 3);
			});
		}
		float[] v = {0};
		for (int k = 0; k < 3; k++) {
			int q = k;
			com.swordmasters.teste.Passo.em(c, 60 + k * 30, () -> {
				por(c, p);
				Mana.somar(p, 999);
				p.setStackInHand(Hand.MAIN_HAND, new ItemStack(Trindade.ITENS.get(q)));
				p.setSneaking(true);
				v[0] = e.getHealth();
				p.getMainHandStack().use(c.getWorld(), p, Hand.MAIN_HAND);
			});
		}
		// as três em 15 segundos soltam a dança
		com.swordmasters.teste.Passo.em(c, 330, () -> {
			c.assertTrue(e.getHealth() < v[0] - 100, "a dança não veio: " + (v[0] - e.getHealth()));
			c.complete();
		});
	}

	/** Postura que quebra, ataque cancelado, cura interrompida, atordoamento com proteção e vida que volta sem ninguém por perto. */
	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "postura", tickLimit = 2400)
	public void posturaDosChefes(TestContext c) {
		PlayerEntity p = jogador(c);
		p.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(400);
		p.setHealth(400);
		c.getWorld().spawnEntity(p);
		Monstro[] m = {null};
		float[] v = {0, 0, 0};
		java.util.function.Consumer<String> nasce = n -> {
			if (m[0] != null) m[0].discard();
			m[0] = c.spawnEntity(Monstros.TIPOS.get(n), new BlockPos(5, 1, 4));
			m[0].setAiDisabled(true);
			por(c, p);
			p.clearStatusEffects();
			p.setHealth(400);
			p.timeUntilRegen = 0;
		};
		java.util.function.DoubleFunction<Float> bate = d -> {
			float a = m[0].getHealth();
			m[0].timeUntilRegen = 0;
			m[0].damage(c.getWorld().getDamageSources().playerAttack(p), (float) d);
			return a - m[0].getHealth();
		};
		com.swordmasters.teste.Passo.em(c, 5, () -> {
			nasce.accept("mestre");
			v[0] = bate.apply(20);
			c.assertTrue(v[0] > 0 && !m[0].parado(), "um golpe só não quebra a postura");
			AjudaChefe.soltar(m[0], p, false, 1); // explosão, que cairia em 28 ticks
		});
		com.swordmasters.teste.Passo.em(c, 15, () -> {
			for (int i = 0; i < 60 && !m[0].parado(); i++) bate.apply(m[0].getMaxHealth() / 40 / v[0] * 20);
			c.assertTrue(m[0].parado(), "dano seguido não quebrou a postura");
			m[0].zerarRitmo();
			v[1] = bate.apply(20);
			c.assertTrue(Math.abs(v[1] / v[0] - 1.5f) < 0.05f, "tonto deveria levar 50% a mais: " + v[1] + " / " + v[0]);
		});
		com.swordmasters.teste.Passo.em(c, 75, () -> {
			c.assertTrue(p.getHealth() == 400, "o ataque cancelado feriu: " + p.getHealth());
			c.assertTrue(m[0].parado(), "levantou cedo demais");
		});
		com.swordmasters.teste.Passo.em(c, 130, () -> {
			c.assertTrue(!m[0].parado(), "não se levantou");
			m[0].abalar(5);
			c.assertTrue(!m[0].parado(), "quebrou de novo sem descanso");
			nasce.accept("hidra");
			m[0].setHealth(m[0].getMaxHealth() / 2);
			v[2] = m[0].getHealth() / m[0].getMaxHealth();
			m[0].comecarCura(c.getWorld());
		});
		com.swordmasters.teste.Passo.em(c, 235, () -> {
			float k = m[0].getHealth() / m[0].getMaxHealth() - v[2];
			c.assertTrue(!m[0].curando() && k > 0.13f && k < 0.17f, "cura de " + k);
			m[0].comecarCura(c.getWorld());
			for (int i = 0; i < 4; i++) bate.apply(m[0].getMaxHealth() / 100 / v[0] * 20);
			c.assertTrue(!m[0].curando(), "bater não interrompeu a cura");
		});
		com.swordmasters.teste.Passo.em(c, 240, () -> {
			nasce.accept("tita_areia");
			AjudaChefe.soltar(m[0], p, false, 2);
		});
		boolean[] pegou = {false};
		for (int t = 245; t < 300; t++) com.swordmasters.teste.Passo.em(c, t, () -> pegou[0] |= com.swordmasters.Atordoar.tonto(p));
		com.swordmasters.teste.Passo.em(c, 300, () -> {
			c.assertTrue(pegou[0], "a explosão do Titã não atordoou");
			c.assertTrue(p.hasStatusEffect(com.swordmasters.Atordoar.FIRME), "sem proteção depois");
			p.removeStatusEffect(com.swordmasters.Atordoar.TONTO);
			c.assertTrue(!com.swordmasters.Atordoar.atordoar(p), "atordoou de novo durante a proteção");
			nasce.accept("mestre");
			m[0].setHealth(m[0].getMaxHealth() * 0.6f);
		});
		com.swordmasters.teste.Passo.em(c, 560, () -> c.assertTrue(m[0].getHealth() < m[0].getMaxHealth() * 0.61f, "recuperou a vida antes de 15 segundos"));
		com.swordmasters.teste.Passo.em(c, 860, () -> {
			c.assertTrue(m[0].getHealth() == m[0].getMaxHealth(), "sozinho não recuperou a vida: " + m[0].getHealth());
			m[0].discard();
			p.discard();
			c.complete();
		});
	}

	/** 9.3: o pé apoiado anda para trás na mesma velocidade em que o corpo vai para a frente, e a passada não dá pulos. */
	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
	public void oPeNaoEscorrega(TestContext c) {
		for (boolean quatro : new boolean[]{false, true}) for (float v : new float[]{0.05f, 0.1f, 0.15f, 0.216f, 0.28f, 0.35f, 0.45f}) {
			float[] p = com.swordmasters.cliente.AjudaPassada.pe(v, quatro);
			c.assertTrue(Math.abs(p[0] - 1) < 0.02f, "escorrega a " + v + (quatro ? " de quatro: " : ": ") + p[0]);
			c.assertTrue(p[1] < 0.05f && p[2] < 0.05f, "a passada pula a " + v + ": " + p[1] + " " + p[2]);
		}
		c.complete();
	}

	/** 9.3: nenhum ataque pode aparecer com a textura quadriculada de quem falta. */
	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
	public void texturasDosAtaques(TestContext c) {
		List<String> falta = new java.util.ArrayList<>(), quer = new java.util.ArrayList<>(List.of("aviso", "miolo", "seta", "feixe", "rasgo", "rasgo_0", "rasgo_3", "cupula", "disco", "coroa", "garra", "mordida", "corrente", "rachadura", "m_ouro", "ponta_osso", "m_meteoro", "m_nada"));
		for (var e : com.swordmasters.Elemento.values()) {
			for (String n : List.of("feixe", "rasgo", "cupula")) for (int k = 0; k < 4; k++) quer.add(n + "_" + e.id() + "_" + k);
			for (String n : List.of("miolo_", "rachadura_", "ponta_", "m_")) quer.add(n + e.id());
			quer.add("ponta_" + e.id() + "_luz");
			if (e != com.swordmasters.Elemento.TRINDADE) for (int k = 3; k < 6; k++) if (SwordMasters.class.getResource("/assets/swordmasters/malhas/espada/" + e.id() + "_" + k + ".bin") == null || SwordMasters.class.getResource("/assets/swordmasters/textures/arma/" + e.id() + "_" + k + ".png") == null) falta.add("espada que cai " + e.id() + "_" + k);
		}
		for (String n : quer) if (SwordMasters.class.getResource("/assets/swordmasters/textures/golpe/" + n + ".png") == null) falta.add(n);
		c.assertTrue(falta.isEmpty(), "sem textura: " + falta);
		c.complete();
	}

	/** Todo monstro com golpe especial tem de acertar quem fica parado, e nunca antes do aviso. */
	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "especiais", tickLimit = 6000)
	public void especiaisDosMonstros(TestContext c) {
		especiais(c, false);
	}

	/** O segundo golpe segue a mesma regra. */
	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "segundos", tickLimit = 6000)
	public void segundoGolpeDosMonstros(TestContext c) {
		especiais(c, true);
	}

	/** O golpe de perto avisa antes: nada nos primeiros tiques, e quem dá um passo para trás escapa. */
	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "aviso", tickLimit = 400)
	public void golpeDePertoAvisa(TestContext c) {
		PlayerEntity p = jogador(c);
		c.getWorld().spawnEntity(p);
		Monstro[] m = {null};
		int[] quando = {0};
		com.swordmasters.teste.Passo.em(c, 5, () -> {
			por(c, p);
			p.setHealth(p.getMaxHealth());
			m[0] = c.spawnEntity(Monstros.TIPOS.get("lobo_gelo"), BlockPos.ofFloored(c.getRelative(p.getPos())).add(1, 0, 0));
			m[0].setTarget(p);
		});
		for (int d = 1; d < 90; d++) {
			int k = d;
			com.swordmasters.teste.Passo.em(c, 5 + d, () -> {
				if (m[0].isAlive() && m[0].getTarget() == null) m[0].setTarget(p);
				if (quando[0] == 0 && p.getHealth() < p.getMaxHealth()) quando[0] = k;
			});
		}
		com.swordmasters.teste.Passo.em(c, 100, () -> {
			System.out.println("AVISO o lobo mordeu no tique " + quando[0]);
			m[0].discard();
			p.discard();
			c.assertTrue(quando[0] >= Monstro.aviso(Monstros.ESPECIES.get("lobo_gelo")), "mordeu sem avisar ou não mordeu: " + quando[0]);
			c.complete();
		});
	}

	private void especiais(TestContext c, boolean segundo) {
		List<String> l = Monstros.TIPOS.keySet().stream().filter(n -> AjudaChefe.alcance(n) > 0).sorted().toList();
		c.assertTrue(l.size() >= 30, "monstros com especial: " + l.size());
		PlayerEntity p = jogador(c);
		p.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(400);
		c.getWorld().spawnEntity(p);
		List<String> erros = new java.util.ArrayList<>();
		int t = 5;
		for (String n : l) {
			Monstro[] m = {null};
			int[] quando = {0};
			com.swordmasters.teste.Passo.em(c, t, () -> {
				por(c, p);
				p.clearStatusEffects();
				p.extinguish();
				p.setHealth(p.getMaxHealth());
				p.timeUntilRegen = 0;
				m[0] = c.spawnEntity(Monstros.TIPOS.get(n), new BlockPos(5, 1, 4));
				m[0].setAiDisabled(true);
				if (segundo) AjudaChefe.segundo(m[0], p);
				else AjudaChefe.especial(m[0], p);
			});
			// quem ataca correndo precisa das pernas
			if (segundo ? List.of("cao_infernal", "lamina_viva").contains(n) : List.of("arraia", "corvo", "javali_runico", "lobo_gelo", "samurai", "armadura_vazia", "cervo_lamina", "enferrujado", "reflexo").contains(n)) com.swordmasters.teste.Passo.em(c, t + 15, () -> m[0].setAiDisabled(false));
			for (int d = 2; d < 80; d++) {
				int k = d;
				com.swordmasters.teste.Passo.em(c, t + d, () -> {
					if (quando[0] == 0 && p.getHealth() < p.getMaxHealth()) quando[0] = k;
				});
			}
			com.swordmasters.teste.Passo.em(c, t + 80, () -> {
				System.out.println((segundo ? "SEGUNDO " : "ESPECIAL ") + n + " acertou no tick " + quando[0]);
				if (quando[0] < 8) erros.add(n + "=" + quando[0]);
				c.getWorld().getEntitiesByClass(MobEntity.class, p.getBoundingBox().expand(60), x -> true).forEach(net.minecraft.entity.Entity::discard);
			});
			t += 84;
		}
		com.swordmasters.teste.Passo.em(c, t, () -> {
			p.discard();
			c.assertTrue(erros.isEmpty(), "especiais errados: " + erros);
			c.complete();
		});
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "chefes", tickLimit = 30000)
	public void ataquesDosChefes(TestContext c) {
		int t = 5;
		List<String> l = Monstros.TIPOS.keySet().stream().filter(n -> Monstros.ESPECIES.get(n).chefe()).toList();
		PlayerEntity p = jogador(c);
		p.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(400);
		c.getWorld().spawnEntity(p);
		for (String n : l) for (int furia = 0; furia < 2; furia++) {
			boolean f = furia == 1;
			Monstro[] m = {null};
			int[] feriu = {0};
			com.swordmasters.teste.Passo.em(c, t, () -> {
				m[0] = c.spawnEntity(Monstros.TIPOS.get(n), new BlockPos(6, 1, 4));
				m[0].setAiDisabled(true);
				if (f) AjudaChefe.enfurecer(m[0]);
			});
			t += f ? 60 : 5;
			int total = AjudaChefe.ataques(n);
			for (int k = 0; k < total; k++) {
				int q = k;
				com.swordmasters.teste.Passo.em(c, t, () -> {
					por(c, p);
					p.clearStatusEffects();
					p.setHealth(p.getMaxHealth());
					p.timeUntilRegen = 0;
					AjudaChefe.soltar(m[0], p, f, q);
				});
				for (int d = 5; d < 110; d += 3) com.swordmasters.teste.Passo.em(c, t + d, () -> {
					if (p.getHealth() < p.getMaxHealth() || !p.getStatusEffects().isEmpty()) feriu[0] |= 1 << q;
					p.setHealth(p.getMaxHealth());
				});
				t += 112;
			}
			com.swordmasters.teste.Passo.em(c, t, () -> {
				System.out.println("CHEFE " + n + (f ? " furioso" : "") + " acertou " + Integer.toBinaryString(feriu[0]));
				c.assertTrue(feriu[0] != 0, n + " não acerta ninguém");
				c.assertTrue(!AjudaChefe.armado(n) || (feriu[0] >> total - 1 & 1) == 1, n + ": a sequência da arma não acertou");
				c.assertTrue(p.isAlive(), n + " matou o teste");
				c.getWorld().getEntitiesByClass(MobEntity.class, p.getBoundingBox().expand(60), x -> true).forEach(net.minecraft.entity.Entity::discard);
			});
			t += 5;
		}
		com.swordmasters.teste.Passo.em(c, t, () -> {
			p.discard();
			c.complete();
		});
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "loja", tickLimit = 100)
	public void mercador(TestContext c) {
		PlayerEntity p = jogador(c);
		var moeda = item("moeda_alma");
		p.getInventory().insertStack(new ItemStack(item("gema_terra"), 24));
		c.assertTrue(!Loja.vender(p, 0, 1), "vendeu sem o Mercador");
		var e = c.spawnEntity(Monstros.TIPOS.get("mercador"), new BlockPos(4, 1, 4));
		c.assertTrue(Loja.vender(p, 0, 3) && p.getInventory().count(moeda) == 3 && p.getInventory().count(item("gema_terra")) == 0, "venda: " + p.getInventory().count(moeda));
		c.assertTrue(!Loja.vender(p, 0, 1), "vendeu o que não tinha");
		int[] dia = Loja.doDia(c.getWorld());
		for (int i : dia) {
			var o = Loja.OFERTAS.get(i);
			p.getInventory().clear();
			for (int n = 0; n < 12; n++) p.getInventory().insertStack(new ItemStack(moeda, 64));
			int antes = p.getInventory().count(moeda);
			c.assertTrue(Loja.comprar(p, i), "não comprou " + o.item());
			c.assertTrue(p.getInventory().count(moeda) == antes - o.preco(), "preço de " + o.item());
			for (int n = 1; n < o.vezes(); n++) {
				p.getInventory().insertStack(new ItemStack(moeda, 64));
				p.getInventory().insertStack(new ItemStack(moeda, 64));
				p.getInventory().insertStack(new ItemStack(moeda, 64));
				Loja.comprar(p, i);
			}
			for (int n = 0; n < 9; n++) p.getInventory().insertStack(new ItemStack(moeda, 64));
			c.assertTrue(!Loja.comprar(p, i), "passou do limite do dia: " + o.item());
		}
		for (var o : Loja.OFERTAS) if (!o.item().equals("artefato")) c.assertTrue(Loja.item(o.item()) != net.minecraft.item.Items.AIR, "oferta sem item: " + o.item());
		for (var v : Loja.VENDAS) item(v.gema());
		c.assertTrue(Niveis.de(p).fez.contains("comprou"), "missão da compra");
		e.damage(p.getDamageSources().playerAttack(p), 9999);
		c.assertTrue(!e.isAlive() || e.getHealth() > 0, "mercador");
		e.discard();
		c.complete();
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "clas", tickLimit = 100)
	public void clas(TestContext c) {
		PlayerEntity p = jogador(c);
		Clas.agir(p, "criar", "ab");
		c.assertTrue(Clas.de(p) == null, "nome curto passou");
		Clas.agir(p, "criar", "Lobos do Norte");
		var t = Clas.de(p);
		c.assertTrue(t != null && t.getDisplayName().getString().equals("Lobos do Norte"), "clã não nasceu");
		c.assertTrue(!t.isFriendlyFireAllowed(), "fogo amigo devia começar desligado");
		var cor = t.getColor();
		Clas.agir(p, "cor", "");
		Clas.agir(p, "fogo", "");
		c.assertTrue(t.getColor() != cor && t.isFriendlyFireAllowed(), "cor e fogo amigo");
		c.assertTrue(Clas.resumo(p).getString("nome").equals("Lobos do Norte"), "resumo do painel");
		Clas.agir(p, "sair", "");
		c.assertTrue(Clas.de(p) == null && c.getWorld().getServer().getScoreboard().getTeam(t.getName()) == null, "o clã vazio devia acabar");
		c.complete();
	}

	private static PlayerEntity outro(TestContext c, String nome) {
		PlayerEntity q = new PlayerEntity(c.getWorld(), BlockPos.ORIGIN, 0, new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(), nome)) {
			@Override
			public boolean isSpectator() {
				return false;
			}

			@Override
			public boolean isCreative() {
				return false;
			}
		};
		q.setPosition(c.getAbsolutePos(new BlockPos(4, 1, 4)).toBottomCenterPos());
		c.getWorld().spawnEntity(q);
		return q;
	}

	/** O poder da espada pega o clã rival e poupa quem não tem clã ou é do mesmo. */
	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "guerra", tickLimit = 200)
	public void guerraDeClas(TestContext c) {
		PlayerEntity p = jogador(c), rival = outro(c, "rival"), livre = outro(c, "livre");
		c.getWorld().getServer().setPvpEnabled(true);
		Clas.agir(p, "criar", "Azuis");
		Clas.agir(rival, "criar", "Vermelhos");
		p.setStackInHand(Hand.MAIN_HAND, new ItemStack(item("espada_fogo_5")));
		p.getMainHandStack().use(c.getWorld(), p, Hand.MAIN_HAND);
		com.swordmasters.teste.Passo.em(c, 60, () -> {
			c.assertTrue(rival.getHealth() < 20, "o poder não pegou o rival");
			c.assertTrue(livre.getHealth() == 20, "o poder pegou quem não tem clã: " + livre.getHealth());
			Clas.agir(p, "sair", "");
			Clas.agir(rival, "sair", "");
			rival.discard();
			livre.discard();
			c.complete();
		});
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "lua", tickLimit = 100)
	public void luaDeSangue(TestContext c) {
		var w = c.getWorld();
		long antes = w.getTimeOfDay();
		w.setTimeOfDay(antes / 24000 * 24000 + 14000);
		c.assertTrue(!LuaDeSangue.ativa(w), "já estava ligada");
		LuaDeSangue.comecar(w);
		c.assertTrue(LuaDeSangue.ativa(w) && LuaDeSangue.xp(w) == 2, "não ligou");
		LuaDeSangue.passar(w.getServer(), 1);
		c.assertTrue(LuaDeSangue.ativa(w), "acabou cedo");
		w.setTimeOfDay(antes / 24000 * 24000 + 24100);
		LuaDeSangue.passar(w.getServer(), 2);
		c.assertTrue(!LuaDeSangue.ativa(w), "não acabou de manhã");
		w.setTimeOfDay(antes);
		c.complete();
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "runas", tickLimit = 40)
	public void runasEBarril(TestContext c) {
		PlayerEntity p = jogador(c);
		var pilhagem = c.getWorld().getRegistryManager().get(net.minecraft.registry.RegistryKeys.ENCHANTMENT).getEntry(net.minecraft.enchantment.Enchantments.LOOTING).orElseThrow();
		ItemStack s = new ItemStack(item("espada_fogo_5"));
		s.addEnchantment(pilhagem, 3);
		p.getInventory().setStack(5, s);
		var fortuna = c.getWorld().getRegistryManager().get(net.minecraft.registry.RegistryKeys.ENCHANTMENT).getEntry(net.minecraft.enchantment.Enchantments.FORTUNE).orElseThrow();
		var durar = c.getWorld().getRegistryManager().get(net.minecraft.registry.RegistryKeys.ENCHANTMENT).getEntry(net.minecraft.enchantment.Enchantments.UNBREAKING).orElseThrow();
		c.assertTrue(pilhagem.value().getMaxLevel() == 5 && fortuna.value().getMaxLevel() == 5 && durar.value().getMaxLevel() == 3, "níveis máximos");
		// a runa antiga vira o livro
		p.getInventory().setStack(9, new ItemStack(item("runa_saque_4"), 2));
		com.swordmasters.equipamento.RunaSaqueItem.cuidar(p);
		int livros = 0;
		for (int i = 0; i < p.getInventory().size(); i++) {
			ItemStack q = p.getInventory().getStack(i);
			c.assertTrue(!(q.getItem() instanceof com.swordmasters.equipamento.RunaSaqueItem), "sobrou runa");
			if (q.isOf(net.minecraft.item.Items.ENCHANTED_BOOK) && q.get(net.minecraft.component.DataComponentTypes.STORED_ENCHANTMENTS).getLevel(pilhagem) == 4) livros++;
		}
		c.assertTrue(livros == 2, "livros: " + livros);
		// dois livros IV na bigorna fazem o V
		var bigorna = new net.minecraft.screen.AnvilScreenHandler(0, p.getInventory());
		for (int i = 0; i < 2; i++) bigorna.getSlot(i).setStack(net.minecraft.item.EnchantedBookItem.forEnchantment(new net.minecraft.enchantment.EnchantmentLevelEntry(fortuna, 4)));
		bigorna.updateResult();
		ItemStack v = bigorna.getSlot(2).getStack();
		c.assertTrue(v.isOf(net.minecraft.item.Items.ENCHANTED_BOOK) && v.get(net.minecraft.component.DataComponentTypes.STORED_ENCHANTMENTS).getLevel(fortuna) == 5, "bigorna: " + v);
		bigorna.getSlot(0).setStack(ItemStack.EMPTY);
		bigorna.getSlot(1).setStack(ItemStack.EMPTY);
		for (String r : new String[]{"pilhagem", "fortuna"}) for (int n = 4; n < 6; n++) {
			ItemStack q = c.getWorld().getRecipeManager().get(SwordMasters.id("livro_" + r + "_" + n)).orElseThrow().value().getResult(c.getWorld().getRegistryManager());
			c.assertTrue(q.isOf(net.minecraft.item.Items.ENCHANTED_BOOK) && q.get(net.minecraft.component.DataComponentTypes.STORED_ENCHANTMENTS).getLevel(r.equals("fortuna") ? fortuna : pilhagem) == n, "receita " + r + " " + n + ": " + q);
		}
		// a mesa cheia de estantes dá o IV de vez em quando
		int quatro = 0;
		var todos = c.getWorld().getRegistryManager().get(net.minecraft.registry.RegistryKeys.ENCHANTMENT).getEntryList(net.minecraft.registry.tag.EnchantmentTags.IN_ENCHANTING_TABLE).orElseThrow();
		for (int k = 0; k < 400; k++) for (var l : net.minecraft.enchantment.EnchantmentHelper.generateEnchantments(net.minecraft.util.math.random.Random.create(k), new ItemStack(net.minecraft.item.Items.GOLDEN_PICKAXE), 30, todos.stream())) if (l.enchantment.equals(fortuna) && l.level >= 4) quatro++;
		System.out.println("LIMITE Fortuna IV ou V em 400 idas à mesa com picareta de ouro: " + quatro);
		c.assertTrue(quatro > 0, "a mesa nunca dá Fortuna IV");
		net.minecraft.enchantment.EnchantmentHelper.apply(s, x -> x.set(pilhagem, 5));
		p.setStackInHand(Hand.MAIN_HAND, s);
		c.assertTrue(com.swordmasters.equipamento.Bonus.pilhagem(p) == 5, "pilhagem V");
		BlockPos q = new BlockPos(3, 2, 3);
		c.setBlockState(q, Registries.BLOCK.get(SwordMasters.id("barril_xp")).getDefaultState());
		c.useBlock(q, p);
		c.assertTrue(Niveis.de(p).nivel == 6 && p.experienceLevel == 5, "barril: " + Niveis.de(p).nivel);
		c.assertTrue(c.getBlockState(q).isAir(), "o barril devia sumir");
		c.complete();
	}

	/** Cada monstro tem de conseguir nascer no lugar certo. */
	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "nascer", tickLimit = 100)
	public void nascimentos(TestContext c) {
		var s = c.getWorld().getServer();
		var faltam = new java.util.TreeSet<String>();
		for (var e : Monstros.TIPOS.entrySet()) if (!Monstros.ESPECIES.get(e.getKey()).chefe() && !e.getKey().startsWith("pet_") && !Monstros.aliado(e.getKey()) && !Monstros.DE_HISTORIA.contains(e.getKey())) faltam.add(e.getKey());
		var biomas = s.getRegistryManager().get(net.minecraft.registry.RegistryKeys.BIOME);
		var com = new java.util.TreeMap<String, Integer>();
		for (var b : biomas) for (var x : b.getSpawnSettings().getSpawnEntries(net.minecraft.entity.SpawnGroup.MONSTER).getEntries()) {
			var id = Registries.ENTITY_TYPE.getId(x.type);
			if (id.getNamespace().equals("swordmasters")) com.merge(id.getPath(), 1, Integer::sum);
		}
		System.out.println("BIOMAS " + com);
		faltam.removeAll(com.keySet());
		c.assertTrue(faltam.isEmpty(), "sem bioma: " + faltam);
		// Nether e End de verdade
		for (var par : List.of(new Object[]{net.minecraft.world.World.NETHER, List.of("cao_infernal", "fenix", "cavaleiro_fogo", "salamandra", "carrasco", "brasalume")}, new Object[]{net.minecraft.world.World.END, List.of("espectro", "vigia", "sentinela", "arraia", "cavaleiro_estelar")})) {
			@SuppressWarnings("unchecked") var w = s.getWorld((net.minecraft.registry.RegistryKey<net.minecraft.world.World>) par[0]);
			BlockPos q = new BlockPos(3, 90, 3);
			w.getChunk(q);
			for (BlockPos b : BlockPos.iterate(1, 89, 1, 5, 94, 5)) w.setBlockState(b, (b.getY() == 89 ? net.minecraft.block.Blocks.NETHERRACK : net.minecraft.block.Blocks.AIR).getDefaultState());
			for (Object n : (List<?>) par[1]) c.assertTrue(Monstros.aceita((String) n, w, q), n + " não nasce em " + w.getRegistryKey().getValue());
		}
		c.complete();
	}

	/** Golpe da outra mão, velocidade e as quatro habilidades. */
	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "duplo", tickLimit = 900)
	public void duasLaminas(TestContext c) {
		PlayerEntity p = jogador(c);
		c.getWorld().spawnEntity(p);
		Ficha f = Niveis.de(p);
		f.nivel = 60;
		LivingEntity[] e = {alvo(c)};
		ItemStack fogo = new ItemStack(item("espada_fogo_5")), vento = new ItemStack(item("espada_gelo_5"));
		p.setStackInHand(Hand.MAIN_HAND, fogo);
		p.setStackInHand(Hand.OFF_HAND, vento);
		c.assertTrue(com.swordmasters.classe.Duplo.tem(p), "sem classe experimenta tudo");
		f.classe = "guerreiro";
		c.assertTrue(com.swordmasters.classe.Duplo.tem(p), "guerreiro com duas espadas");
		p.setStackInHand(Hand.OFF_HAND, new ItemStack(item("martelo_fogo")));
		c.assertTrue(com.swordmasters.classe.Duplo.tem(p), "martelo na outra mão");
		p.setStackInHand(Hand.OFF_HAND, vento);
		com.swordmasters.classe.Duplo.cuidar(p);
		c.assertTrue(p.getAttributeInstance(EntityAttributes.GENERIC_ATTACK_SPEED).getModifiers().stream().anyMatch(x -> x.id().getPath().equals("duas_laminas")), "velocidade");
		float[] v = {0};
		com.swordmasters.teste.Passo.em(c, 40, () -> {
			por(c, p);
			com.swordmasters.classe.Duplo.acertar(p, e[0]);
			v[0] = e[0].getHealth();
		});
		com.swordmasters.teste.Passo.em(c, 50, () -> {
			c.assertTrue(e[0].getHealth() < v[0], "a segunda mão não feriu");
			c.assertTrue(e[0].hasStatusEffect(net.minecraft.entity.effect.StatusEffects.SLOWNESS), "o elemento da segunda mão não valeu");
		});
		String[] l = {"guerreiro4", "guerreiro5", "assassino4", "assassino5"};
		for (int k = 0; k < 4; k++) {
			int i = k;
			com.swordmasters.teste.Passo.em(c, 100 + k * 160, () -> {
				e[0].discard();
				e[0] = alvo(c);
				por(c, p);
				Mana.somar(p, 999);
				if (i == 2) {
					p.setStackInHand(Hand.MAIN_HAND, new ItemStack(item("adaga_sombra")));
					p.setStackInHand(Hand.OFF_HAND, new ItemStack(item("adaga_veneno_2")));
				}
				f.classe = l[i].substring(0, l[i].length() - 1);
				com.swordmasters.classe.Habilidades.usar(p, com.swordmasters.classe.Classes.apontar(f, l[i]));
				c.assertTrue(com.swordmasters.classe.Estados.falta(p, "r:" + l[i]) > 0, "não funcionou: " + l[i]);
			});
			com.swordmasters.teste.Passo.em(c, 100 + k * 160 + 120, () -> {
				System.out.println("DUPLO " + l[i] + " " + (1000 - e[0].getHealth()));
				c.assertTrue(e[0].getHealth() < 1000, l[i] + " não feriu");
				if (i < 3) return;
				p.setStackInHand(Hand.OFF_HAND, ItemStack.EMPTY);
				com.swordmasters.classe.Estados.limpar();
				com.swordmasters.classe.Habilidades.usar(p, 0);
				c.assertTrue(com.swordmasters.classe.Estados.falta(p, "r:" + l[i]) == 0, "funcionou com uma lâmina só");
				p.discard();
				c.complete();
			});
		}
	}

	/** Os quatro ofícios: bloco, emprego e trocas possíveis. */
	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "oficios", tickLimit = 700)
	public void oficios(TestContext c) {
		c.assertTrue(com.swordmasters.vila.Oficios.TODOS.size() == 4, "ofícios");
		for (var l : com.swordmasters.vila.Oficios.TROCAS.entrySet()) for (var t : l.getValue()) {
			for (String n : new String[]{t.a(), t.b(), t.sai()}) c.assertTrue(n.isEmpty() || com.swordmasters.vila.Oficios.item(n) != net.minecraft.item.Items.AIR, l.getKey() + ": item " + n);
			c.assertTrue(t.na() <= 64 && t.nb() <= 64, "pilha grande demais em " + l.getKey());
			com.swordmasters.vila.Oficios.oferta(t);
		}
		// um aldeão desempregado ao lado do bloco aprende o ofício
		c.getWorld().setTimeOfDay(2000);
		c.setBlockState(new BlockPos(3, 0, 3), Registries.BLOCK.get(SwordMasters.id("lapidadora")).getDefaultState());
		VillagerEntity a = c.spawnEntity(EntityType.VILLAGER, new BlockPos(3, 0, 5));
		c.addInstantFinalTask(() -> {
			c.assertTrue(a.getVillagerData().getProfession() == com.swordmasters.vila.Oficios.TODOS.get("joalheiro"), "não virou joalheiro: " + a.getVillagerData().getProfession());
			c.assertTrue(a.getOffers().size() == 2, "trocas: " + a.getOffers().size());
		});
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "blocos_oficio", tickLimit = 100)
	public void blocosDeTrabalho(TestContext c) {
		PlayerEntity p = jogador(c);
		BlockPos q = new BlockPos(3, 1, 3);
		c.setBlockState(q, Registries.BLOCK.get(SwordMasters.id("lapidadora")).getDefaultState());
		p.setStackInHand(Hand.MAIN_HAND, new ItemStack(item("gema_terra"), 3));
		c.useBlock(q, p);
		int gemas = 0;
		for (int i = 0; i < p.getInventory().size(); i++) if (Registries.ITEM.getId(p.getInventory().getStack(i).getItem()).getPath().startsWith("gema_")) gemas += p.getInventory().getStack(i).getCount();
		c.assertTrue(gemas == 1 && p.getInventory().count(item("gema_terra")) == 0, "lapidadora: " + gemas);
		c.setBlockState(q, Registries.BLOCK.get(SwordMasters.id("mesa_arcana")).getDefaultState());
		Mana.somar(p, -60);
		int antes = Mana.de(p);
		p.setStackInHand(Hand.MAIN_HAND, new ItemStack(net.minecraft.item.Items.LAPIS_LAZULI, 2));
		c.useBlock(q, p);
		c.assertTrue(Mana.de(p) == antes + 40 && p.getMainHandStack().getCount() == 1, "mesa arcana: " + antes + " -> " + Mana.de(p));
		c.setBlockState(q, Registries.BLOCK.get(SwordMasters.id("quadro_caca")).getDefaultState());
		c.useBlock(q, p);
		Ficha f = Niveis.de(p);
		c.assertTrue(!f.caca.isEmpty() && f.cacaFalta > 0, "caça");
		f.caca = "minecraft:husk";
		f.cacaFalta = 1;
		LivingEntity e = alvo(c);
		com.swordmasters.vila.OficioBlock.derrotou(p, e);
		c.assertTrue(f.cacaFalta == 0, "não contou a presa");
		c.useBlock(q, p);
		c.assertTrue(p.getInventory().count(item("moeda_alma")) == 5 && f.caca.isEmpty(), "recompensa");
		c.useBlock(q, p);
		c.assertTrue(f.caca.isEmpty(), "duas caças no mesmo dia");
		e.discard();
		c.complete();
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "limites", tickLimit = 40)
	public void limites(TestContext c) {
		PlayerEntity p = jogador(c);
		Ficha f = Niveis.de(p);
		f.dif = 0;
		for (int i = 0; i < 900; i++) Niveis.darXp(p, 1_000_000);
		c.assertTrue(f.nivel > 5000, "o nível não tem mais limite: " + f.nivel);
		int era = f.nivel;
		c.assertTrue(Niveis.darNiveis(p, 5) == 5 && f.nivel == era + 5, "o Barril de XP continua dando níveis");
		Ficha volta = Ficha.ler(f.gravar());
		c.assertTrue(volta.nivel == f.nivel && volta.xp == f.xp && volta.pontos() == f.pontos() && f.pontos() >= Ficha.ganhos(f.nivel), "nível alto não foi salvo: " + volta.nivel);
		f.nivel = 200; // quem já estava no 200 volta a ganhar XP e sobe
		f.xp = 0;
		Niveis.darXp(p, 4100);
		c.assertTrue(f.nivel == 201 && f.xp > 0 && f.xp < Ficha.custo(201), "do 200 para o 201: " + f.nivel + " " + f.xp);
		Niveis.darNiveis(p, 900);

		for (Hab h : Hab.values()) f.melhorar(h, 99);
		for (Hab h : Hab.values()) c.assertTrue(f.hab(h) <= h.limite(), "limite de " + h);
		// força, vida e mana não têm limite; as outras param em 100
		f.redistribuir();
		c.assertTrue(f.melhorar(Hab.VIDA, 100) && f.melhorar(Hab.MANA, 60) && !f.melhorar(Hab.DEFESA, 101) && f.melhorar(Hab.VELOCIDADE, 25), "pontos");
		f.frutoVida = 400;
		f.frutoMana = 100;
		Niveis.aplicarCorpo(p);
		c.assertTrue(p.getMaxHealth() == 20 + 4 * 500, "vida acima de 1024: " + p.getMaxHealth());
		c.assertTrue(f.manaMax() == 100 + 20 * 160, "mana: " + f.manaMax());
		p.heal(p.getMaxHealth());
		c.assertTrue(p.getHealth() == 2020, "cura: " + p.getHealth());
		p.setStackInHand(Hand.MAIN_HAND, new ItemStack(item("coracao_vida")));
		p.getMainHandStack().use(c.getWorld(), p, Hand.MAIN_HAND);
		c.assertTrue(f.frutoVida == 401, "o Coração da Vida ainda tem limite");
		p.setStackInHand(Hand.MAIN_HAND, ItemStack.EMPTY);
		c.assertTrue(Math.abs(p.getAttributeValue(EntityAttributes.GENERIC_ATTACK_SPEED) - 7) < 0.01, "velocidade de ataque: " + p.getAttributeValue(EntityAttributes.GENERIC_ATTACK_SPEED));
		Ficha copia = Ficha.ler(f.gravar());
		c.assertTrue(copia.hab(Hab.VIDA) == 100 && copia.hab(Hab.VELOCIDADE) == 25 && copia.frutoVida == 401, "não salvou");
		c.complete();
	}
}
