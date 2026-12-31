package com.swordmasters.teste;

import com.swordmasters.Mana;
import com.swordmasters.SwordMasters;
import com.swordmasters.classe.Classes;
import com.swordmasters.classe.Estados;
import com.swordmasters.classe.Habilidades;
import com.swordmasters.classe.MagicoItem;
import com.swordmasters.classe.Monarcas;
import com.swordmasters.classe.Passivas;
import com.swordmasters.equipamento.Bonus;
import com.swordmasters.monstro.Monstro;
import com.swordmasters.monstro.Monstros;
import com.swordmasters.nivel.Ficha;
import com.swordmasters.nivel.Niveis;
import com.swordmasters.rede.Rede;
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
import java.util.Set;

/** Classes, monarcas, armas de classe, cajados e livros. */
public class TesteClasses implements FabricGameTest {
	private static final Set<String> SEM_DANO = Set.of("lutador2", "guerreiro2", "assassino1", "guardiao1", "guardiao2", "guardiao3", "sanguinario2", "crepusculo0", "crepusculo3", "lua1", "lua3");

	private static Item item(String nome) {
		return Registries.ITEM.get(SwordMasters.id(nome));
	}

	private static PlayerEntity jogador(TestContext c) {
		PlayerEntity p = c.createMockPlayer(GameMode.SURVIVAL);
		arrumar(c, p);
		return p;
	}

	private static void arrumar(TestContext c, PlayerEntity p) {
		p.setPosition(c.getAbsolutePos(new BlockPos(2, 1, 4)).toBottomCenterPos());
		p.setYaw(-90);
		p.setPitch(10);
		p.setOnGround(true);
		p.setHealth(10);
		Mana.somar(p, 9999);
		Estados.limpar();
	}

	private static LivingEntity alvo(TestContext c) {
		LivingEntity e = c.spawnEntity(EntityType.HUSK, new BlockPos(4, 1, 4));
		e.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(1000);
		e.getAttributeInstance(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE).setBaseValue(1);
		e.setHealth(1000);
		((MobEntity) e).setAiDisabled(true);
		return e;
	}

	private static VillagerEntity aldeao(TestContext c) {
		VillagerEntity a = c.spawnEntity(EntityType.VILLAGER, new BlockPos(2, 1, 6));
		a.setAiDisabled(true);
		return a;
	}

	private static void poupou(TestContext c, VillagerEntity a, String o) {
		c.assertTrue(a.isAlive() && a.getHealth() == a.getMaxHealth(), o + " feriu aldeão");
	}

	private void habilidades(TestContext c, String g) {
		PlayerEntity p = jogador(c);
		VillagerEntity a = aldeao(c);
		Ficha f = Niveis.de(p);
		f.nivel = 100;
		boolean m = Classes.ehMonarca(g);
		f.classe = m ? "guerreiro" : g;
		if (m) {
			f.monarca = g;
			f.fez.add("guarda_" + g);
		}
		// as duas lâminas têm teste próprio
		int n = m || Classes.duplo(g) ? 4 : 6;
		for (int k = 0; k < n; k++) {
			int i = k;
			LivingEntity[] e = {null};
			com.swordmasters.teste.Passo.em(c, 2 + i * 160, () -> {
				arrumar(c, p);
				e[0] = alvo(c);
				int dono = Classes.apontar(f, g + i);
				Classes.Ativa x = Classes.escolhida(f, dono);
				c.assertTrue(x.chave().equals(g + i), "escolhida errada: " + x.chave());
				Habilidades.usar(p, dono);
				c.assertTrue(Estados.falta(p, "r:" + g + i) > 0, "não funcionou: " + g + i);
				if (g.equals("crepusculo") && i == 0) c.assertTrue(Monarcas.soldados(p) == 3, "soldados: " + Monarcas.soldados(p));
				if (g.equals("crepusculo") && i == 3) c.assertTrue(Monarcas.soldados(p) == 6, "exército: " + Monarcas.soldados(p));
			});
			com.swordmasters.teste.Passo.em(c, 150 + i * 160, () -> {
				c.assertTrue(SEM_DANO.contains(g + i) || e[0].getHealth() < 1000, g + i + " não feriu");
				poupou(c, a, g + i);
				e[0].discard();
				Monarcas.esquecer(p.getUuid());
				if (i == n - 1) c.complete();
			});
		}
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "combos", tickLimit = 2500)
	public void combos(TestContext c) {
		PlayerEntity p = jogador(c);
		VillagerEntity a = aldeao(c);
		Ficha f = Niveis.de(p);
		f.nivel = 100;
		var l = new java.util.ArrayList<>(com.swordmasters.classe.Combos.LISTA);
		l.add(null);
		for (int k = 0; k < l.size(); k++) {
			var x = l.get(k);
			boolean fim = k == l.size() - 1;
			LivingEntity[] e = {null};
			com.swordmasters.teste.Passo.em(c, 2 + k * 120, () -> {
				arrumar(c, p);
				Estados.esquecer(p.getUuid());
				e[0] = alvo(c);
				f.classe = x == null ? "guerreiro" : x.grupo();
				f.segunda = x == null ? "arcano" : "";
				String id = com.swordmasters.classe.AjudaCombo.fazer(p, c.getWorld(), x == null ? "guerreiro0" : x.grupo() + x.de(), x == null ? "arcano1" : x.grupo() + x.para());
				c.assertTrue(id != null && id.equals(x == null ? "uniao" : x.id()), "combo não saiu: " + (x == null ? "uniao" : x.id()) + " veio " + id);
			});
			com.swordmasters.teste.Passo.em(c, 2 + k * 120 + 60, () -> {
				c.assertTrue(e[0].getHealth() < 1000, "combo não feriu: " + (x == null ? "uniao" : x.id()));
				poupou(c, a, "combo");
				e[0].discard();
				if (!fim) return;
				f.segunda = "";
				f.classe = "guerreiro";
				String id = com.swordmasters.classe.AjudaCombo.fazer(p, c.getWorld(), "guerreiro0", "guerreiro1");
				c.assertTrue(id == null, "ordem trocada não é combo: " + id);
				c.complete();
			});
		}
	}

	private void arma(TestContext c, String nome) {
		PlayerEntity p = jogador(c);
		VillagerEntity a = aldeao(c);
		LivingEntity e = alvo(c);
		p.setStackInHand(Hand.MAIN_HAND, new ItemStack(item(nome)));
		p.getMainHandStack().use(c.getWorld(), p, Hand.MAIN_HAND);
		float[] v = {0};
		com.swordmasters.teste.Passo.em(c, 60, () -> {
			v[0] = e.getHealth();
			c.assertTrue(v[0] < 1000, nome + " não feriu");
			arrumar(c, p);
			p.setSneaking(true);
			p.getMainHandStack().use(c.getWorld(), p, Hand.MAIN_HAND);
			c.assertTrue(com.swordmasters.classe.Magia.falta(p, (MagicoItem) item(nome), true) > 0, nome + " forte não funcionou");
		});
		com.swordmasters.teste.Passo.em(c, 200, () -> {
			c.assertTrue(nome.equals("maca_sagrada") || e.getHealth() < v[0], nome + " forte não feriu");
			c.assertTrue(Niveis.de(p).fez.contains("arma_classe"), "missão da arma");
			poupou(c, a, nome);
			c.complete();
		});
	}

	private void livros(TestContext c) {
		PlayerEntity p = jogador(c);
		VillagerEntity a = aldeao(c);
		Ficha f = Niveis.de(p);
		MagicoItem x = (MagicoItem) item("livro_magia_4");
		p.setStackInHand(Hand.MAIN_HAND, new ItemStack(x));
		p.getMainHandStack().use(c.getWorld(), p, Hand.MAIN_HAND);
		c.assertTrue(com.swordmasters.classe.Magia.falta(p, x, false) == 0, "só o Arcano lê");
		f.classe = "arcano";
		f.nivel = 40;
		for (int k = 0; k < 9; k++) {
			int i = k;
			LivingEntity[] e = {null};
			com.swordmasters.teste.Passo.em(c, 2 + i * 130, () -> {
				arrumar(c, p);
				p.setHealth(5);
				e[0] = alvo(c);
				c.assertTrue(f.magia == i, "página: " + f.magia);
				p.setSneaking(false);
				p.getMainHandStack().use(c.getWorld(), p, Hand.MAIN_HAND);
				c.assertTrue(com.swordmasters.classe.Magia.falta(p, x, false) > 0 || i == 3, "magia " + i + " não funcionou");
			});
			com.swordmasters.teste.Passo.em(c, 120 + i * 130, () -> {
				c.assertTrue(Set.of(1, 2, 3, 6, 8).contains(i) || e[0].getHealth() < 1000, "magia " + i + " não feriu");
				poupou(c, a, "magia " + i);
				e[0].discard();
				p.setSneaking(true);
				p.getMainHandStack().use(c.getWorld(), p, Hand.MAIN_HAND);
				if (i == 8) c.complete();
			});
		}
	}

	private void cajados(TestContext c) {
		PlayerEntity p = jogador(c);
		VillagerEntity a = aldeao(c);
		List<MagicoItem> l = com.swordmasters.classe.Magia.ITENS.stream().filter(x -> x.tipo == MagicoItem.Tipo.CAJADO).toList();
		c.assertTrue(l.size() == 32, "cajados: " + l.size());
		for (int k = 0; k < l.size(); k++) {
			MagicoItem x = l.get(k);
			boolean fim = k == l.size() - 1;
			LivingEntity[] e = {null};
			float[] v = {0};
			com.swordmasters.teste.Passo.em(c, 2 + k * 150, () -> {
				arrumar(c, p);
				p.setSneaking(false);
				e[0] = alvo(c);
				p.setStackInHand(Hand.MAIN_HAND, new ItemStack(x));
				p.getMainHandStack().use(c.getWorld(), p, Hand.MAIN_HAND);
			});
			com.swordmasters.teste.Passo.em(c, 27 + k * 150, () -> {
				v[0] = e[0].getHealth();
				c.assertTrue(v[0] < 1000, "cajado " + x.nome + " não feriu");
				p.setSneaking(true);
				p.getMainHandStack().use(c.getWorld(), p, Hand.MAIN_HAND);
				c.assertTrue(com.swordmasters.classe.Magia.falta(p, x, true) > 0, "magia maior " + x.nome);
			});
			com.swordmasters.teste.Passo.em(c, 145 + k * 150, () -> {
				c.assertTrue(e[0].getHealth() < v[0], "magia maior " + x.nome + " não feriu");
				poupou(c, a, x.nome);
				e[0].discard();
				if (fim) c.complete();
			});
		}
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "caminho", tickLimit = 200)
	public void caminhoDaClasse(TestContext c) {
		PlayerEntity p = jogador(c);
		Ficha f = Niveis.de(p);
		c.assertTrue(Classes.ativas(f).isEmpty(), "habilidade sem classe");
		Rede.agir(p, new Rede.AcaoPayload("classe", Classes.TODAS.indexOf("conjurador"), 0));
		f.nivel = 10;
		com.swordmasters.classe.Caminhos.evoluir(p, "arcano");
		f.nivel = 1;
		c.assertTrue(f.classe.equals("arcano") && p.getInventory().containsAny(Set.of(item("livro_magia_1"))), "classe ou presente");
		Rede.agir(p, new Rede.AcaoPayload("classe", 0, 1));
		c.assertTrue(f.segunda.isEmpty(), "segunda classe sem a provação");
		f.monarca = "";
		f.dom = false;
		Bonus.contar(p);
		c.assertTrue(f.manaMax() == 170, "mana do Arcano: " + f.manaMax()); // 100 + 50 da passiva + 20 do livro
		// provação
		f.nivel = 25;
		p.setStackInHand(Hand.MAIN_HAND, new ItemStack(item("calice_graal")));
		p.getMainHandStack().use(c.getWorld(), p, Hand.MAIN_HAND);
		derrotar(c, p, "arauto");
		c.assertTrue(Classes.provou(f), "provação não contou");
		Rede.agir(p, new Rede.AcaoPayload("classe", 2, 1));
		c.assertTrue(f.segunda.isEmpty(), "repetiu a mesma classe");
		Rede.agir(p, new Rede.AcaoPayload("classe", 0, 1));
		c.assertTrue(f.segunda.equals("guerreiro") && Classes.ativas(f).size() == 13, "segunda classe");
		// monarca
		f.monarca = "inverno";
		f.nivel = 50;
		p.setStackInHand(Hand.MAIN_HAND, new ItemStack(item("chave_monarca")));
		p.getMainHandStack().use(c.getWorld(), p, Hand.MAIN_HAND);
		c.assertTrue(f.fenda != null && Math.hypot(f.fenda[0] - p.getX(), f.fenda[1] - p.getZ()) > 240, "fenda");
		f.fenda = new int[]{p.getBlockX() + 3, p.getBlockZ()};
		p.getMainHandStack().use(c.getWorld(), p, Hand.MAIN_HAND);
		c.assertTrue(!Classes.venceu(f), "monarca cedo demais");
		derrotar(c, p, "guarda_inverno");
		c.assertTrue(Classes.venceu(f) && Classes.ativas(f).size() == 17 && Classes.passiva(f, "inverno", 0), "monarca");
		Ficha copia = Ficha.ler(f.gravar());
		c.assertTrue(copia.classe.equals("arcano") && copia.segunda.equals("guerreiro") && copia.monarca.equals("inverno") && Classes.venceu(copia), "não salvou");
		Monarcas.esquecer(p.getUuid());
		c.complete();
	}

	private static void derrotar(TestContext c, PlayerEntity p, String chefe) {
		var l = c.getWorld().getEntitiesByType(Monstros.TIPOS.get(chefe), p.getBoundingBox().expand(60), e -> e.isAlive());
		c.assertTrue(l.size() == 1, chefe + " não apareceu: " + l.size());
		Monstro e = l.get(0);
		e.damage(p.getDamageSources().playerAttack(p), 9_000_000);
		c.assertTrue(e.isDead(), chefe + " não morreu");
	}

	/** As vocações: só no 100, só da própria classe, uma vez; a habilidade funciona, fere e tem ícone. */
	private void vocacoes(TestContext c, int de) {
		PlayerEntity p = jogador(c);
		VillagerEntity a = aldeao(c);
		int quantas = Math.min(4, com.swordmasters.classe.Vocacao.LISTA.size() - de);
		for (int k = 0; k < quantas; k++) {
			int n = de + k;
			var t = com.swordmasters.classe.Vocacao.LISTA.get(n);
			LivingEntity[] e = {null};
			com.swordmasters.teste.Passo.em(c, 2 + k * 260, () -> {
				arrumar(c, p);
				Ficha f = Niveis.de(p);
				f.classe = t.classe();
				f.vocacao = "";
				f.nivel = 99;
				com.swordmasters.classe.Vocacao.escolher(p, t.qual());
				c.assertTrue(f.vocacao.isEmpty(), "escolheu antes do nível 100");
				f.nivel = 100;
				float antes = Classes.crescimento(f).values().stream().reduce(0f, Float::sum);
				com.swordmasters.classe.Vocacao.escolher(p, t.qual());
				c.assertTrue(f.vocacao.equals(t.id()), "vocação " + f.vocacao);
				com.swordmasters.classe.Vocacao.escolher(p, 1 - t.qual());
				c.assertTrue(f.vocacao.equals(t.id()), "trocou de vocação");
				c.assertTrue(Classes.crescimento(f).values().stream().reduce(0f, Float::sum) > antes, "sem bônus: " + t.id());
				c.assertTrue(Ficha.ler(f.gravar()).vocacao.equals(t.id()), "não gravou");
				String h = t.classe() + (6 + t.qual());
				for (String i : new String[]{"habilidade/voc_" + t.id(), "habilidade/hc_" + t.classe() + "_" + (6 + t.qual()), "brasao/" + t.id()})
					c.assertTrue(SwordMasters.class.getResource("/assets/swordmasters/textures/" + i + ".png") != null, "sem desenho: " + i);
				c.assertTrue(Classes.ativas(f, 0).size() == (com.swordmasters.classe.Caminhos.ehBase(t.classe()) ? 7 : 9), "habilidades: " + Classes.ativas(f, 0).size());
				p.setHealth(p.getMaxHealth());
				Mana.somar(p, 9999);
				e[0] = alvo(c);
				// a tecla direta dela é a última
				Habilidades.usarNa(p, Classes.TECLA[3]);
				c.assertTrue(Estados.falta(p, "r:" + h) > 0, "não funcionou: " + t.id());
			});
			com.swordmasters.teste.Passo.em(c, 240 + k * 260, () -> {
				c.assertTrue(e[0].getHealth() < 1000, t.id() + " não feriu");
				poupou(c, a, t.id());
				System.out.println("LIMITE vocacao " + t.id() + " dano " + Math.round((1000 - e[0].getHealth()) / Classes.dano(Niveis.de(p)) * 10) / 10.0 + "x");
				e[0].discard();
				Monarcas.esquecer(p.getUuid());
				if (n == de + quantas - 1) c.complete();
			});
		}
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "vocacoes0", tickLimit = 1100)
	public void vocacoes0(TestContext c) {
		vocacoes(c, 0);
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "vocacoes1", tickLimit = 1100)
	public void vocacoes1(TestContext c) {
		vocacoes(c, 4);
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "vocacoes2", tickLimit = 1100)
	public void vocacoes2(TestContext c) {
		vocacoes(c, 8);
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "vocacoes3", tickLimit = 1100)
	public void vocacoes3(TestContext c) {
		vocacoes(c, 12);
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "harqueira", tickLimit = 1100)
	public void habilidades_arqueira(TestContext c) {
		habilidades(c, "arqueira");
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "hlutador", tickLimit = 1100)
	public void habilidades_lutador(TestContext c) {
		habilidades(c, "lutador");
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "wpunhos_tigre", tickLimit = 300)
	public void arma_punhos_tigre(TestContext c) {
		arma(c, "punhos_tigre");
	}

	/** O arco da classe: puxa, solta sem gastar flecha, fere; agachado, solta a rajada; e as passivas valem. */
	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "wvendaval", tickLimit = 300)
	public void arma_vendaval(TestContext c) {
		PlayerEntity p = jogador(c);
		VillagerEntity a = aldeao(c);
		LivingEntity e = alvo(c);
		Ficha f = Niveis.de(p);
		f.nivel = 100;
		f.classe = "arqueira";
		com.swordmasters.equipamento.Bonus.contar(p);
		p.setStackInHand(Hand.MAIN_HAND, new ItemStack(item("vendaval_3")));
		com.swordmasters.equipamento.Bonus.contar(p);
		c.assertTrue(f.bonus("flecha") >= 13 + 29, "bônus de flecha: " + f.bonus("flecha"));
		arrumar(c, p);
		p.setPitch(0);
		e.addStatusEffect(new net.minecraft.entity.effect.StatusEffectInstance(net.minecraft.entity.effect.StatusEffects.RESISTANCE, 9999, 3)); // dois críticos seguidos matariam o alvo
		int mana = Mana.de(p);
		ItemStack s = p.getMainHandStack();
		c.assertTrue(s.use(c.getWorld(), p, Hand.MAIN_HAND).getResult().isAccepted() && p.isUsingItem(), "não puxou");
		s.getItem().onStoppedUsing(s, c.getWorld(), p, 72000 - 30);
		p.clearActiveItem();
		c.assertTrue(Mana.de(p) < mana, "o tiro não gastou mana");
		float[] v = {0};
		com.swordmasters.teste.Passo.em(c, 30, () -> {
			v[0] = e.getHealth();
			c.assertTrue(v[0] < 1000, "a flecha do arco não feriu");
			System.out.println("LIMITE vendaval III nivel 100 tirou " + (1000 - v[0]));
			arrumar(c, p);
			p.setSneaking(true);
			s.use(c.getWorld(), p, Hand.MAIN_HAND);
			p.setSneaking(false);
			c.assertTrue(com.swordmasters.classe.Magia.falta(p, (MagicoItem) item("vendaval_3"), true) > 0, "rajada não funcionou");
		});
		com.swordmasters.teste.Passo.em(c, 120, () -> {
			c.assertTrue(e.getHealth() < v[0], "a rajada não feriu");
			poupou(c, a, "vendaval");
			var tiro = c.getWorld().getDamageSources().arrow(new net.minecraft.entity.projectile.ArrowEntity(EntityType.ARROW, c.getWorld()), p);
			f.bonus = new java.util.HashMap<>();
			float mao = Passivas.danoCausado(p, e, p.getDamageSources().playerAttack(p), 100), flecha = Passivas.danoCausado(p, e, tiro, 100);
			c.assertTrue(Math.abs(mao - 100) < 0.01f && flecha > 129.9f && flecha < 130 * 1.61f, "Mão Firme no auge: " + mao + " " + flecha);
			c.assertTrue(Passivas.danoRecebido(p, p.getDamageSources().fall(), 10) == 5, "Pés Leves");
			// as flechas de enfeite somem
			c.assertTrue(c.getWorld().getEntitiesByClass(com.swordmasters.classe.FlechaElemental.class, p.getBoundingBox().expand(40), x -> x.isSilent()).isEmpty(), "sobrou flecha de enfeite");
			c.complete();
		});
	}

	/** Cada classe com a sua tecla: as duas atacam na mesma luta, e o que ainda não existe não responde. */
	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "duas_classes", tickLimit = 200)
	public void duasClasses(TestContext c) {
		PlayerEntity p = jogador(c);
		Ficha f = Niveis.de(p);
		f.nivel = 60;
		f.classe = "arcano";
		arrumar(c, p);
		LivingEntity e = alvo(c);
		c.assertTrue(Classes.escolhida(f, 0) != null && Classes.escolhida(f, 1) == null && Classes.escolhida(f, 2) == null, "ícone antes da hora");
		Rede.agir(p, new Rede.AcaoPayload("usar", 1, 0));
		Rede.agir(p, new Rede.AcaoPayload("usar_n", 6, 0));
		Rede.agir(p, new Rede.AcaoPayload("usar", 2, 0));
		Rede.agir(p, new Rede.AcaoPayload("trocar", 1, 0));
		f.segunda = "guerreiro";
		f.monarca = "tempestade";
		f.fez.add("guarda_tempestade");
		com.swordmasters.Mana.somar(p, 999);
		Rede.agir(p, new Rede.AcaoPayload("usar", 0, 0));
		Rede.agir(p, new Rede.AcaoPayload("usar", 1, 0));
		c.assertTrue(Estados.falta(p, "r:arcano0") > 0 && Estados.falta(p, "r:guerreiro0") > 0, "as duas classes não atacaram juntas");
		Rede.agir(p, new Rede.AcaoPayload("trocar", 1, 0));
		c.assertTrue(f.ativa[0] == 0 && f.ativa[1] == 1 && f.ativa[2] == 0, "trocou a classe errada");
		com.swordmasters.Mana.somar(p, 999);
		Rede.agir(p, new Rede.AcaoPayload("usar_n", 8, 0));
		c.assertTrue(f.ativa[1] == 2 && Estados.falta(p, "r:guerreiro2") > 0, "tecla direta da segunda classe");
		com.swordmasters.Mana.somar(p, 999);
		Rede.agir(p, new Rede.AcaoPayload("usar_n", 11, 0));
		c.assertTrue(Estados.falta(p, "r:tempestade0") > 0, "tecla direta do monarca");
		Ficha g = Ficha.ler(f.gravar());
		c.assertTrue(java.util.Arrays.equals(g.ativa, f.ativa), "não salvou as escolhas");
		// todo ícone tem desenho próprio
		java.util.List<String> sem = new java.util.ArrayList<>();
		for (String k : new java.util.ArrayList<String>() {{ addAll(Classes.TODAS); addAll(Classes.MONARCAS); }}) {
			for (Classes.Ativa a : Classes.doGrupo(k, true)) if (SwordMasters.class.getResource("/assets/swordmasters/textures/habilidade/hc_" + k + "_" + a.i() + ".png") == null) sem.add(a.chave());
			for (int i = 0; i < Classes.passivas(k); i++) if (SwordMasters.class.getResource("/assets/swordmasters/textures/habilidade/pa_" + k + "_" + i + ".png") == null) sem.add(k + " p" + i);
		}
		for (var h : com.swordmasters.nivel.Hab.values()) if (SwordMasters.class.getResource("/assets/swordmasters/textures/habilidade/hab_" + h.name().toLowerCase(java.util.Locale.ROOT) + ".png") == null) sem.add(h.name());
		c.assertTrue(sem.isEmpty(), "sem ícone: " + sem);
		for (String r : new String[]{"mestre", "colosso", "forjador", "senhor_brasas"}) {
			var ing = c.getWorld().getRecipeManager().get(SwordMasters.id("selo_" + r)).orElseThrow().value().getIngredients();
			c.assertTrue(ing.stream().anyMatch(x -> x.test(new ItemStack(net.minecraft.item.Items.DIAMOND))) && ing.stream().noneMatch(x -> x.test(new ItemStack(net.minecraft.item.Items.NETHERITE_INGOT))), "selo sem diamante: " + r);
		}
		e.discard();
		com.swordmasters.teste.Passo.em(c, 150, () -> {
			Monarcas.esquecer(p.getUuid());
			c.complete();
		});
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "passivas", tickLimit = 200)
	public void passivasDaClasse(TestContext c) {
		PlayerEntity p = jogador(c);
		Ficha f = Niveis.de(p);
		f.classe = "guardiao";
		f.nivel = 40;
		var golpe = p.getDamageSources().generic();
		float n = Passivas.danoRecebido(p, golpe, 100);
		c.assertTrue(Math.abs(n - 77.5f) < 0.01f, "defesa do Guardião no auge: " + n);
		c.assertTrue(!Passivas.podeMorrer(p, golpe) && p.getHealth() == p.getMaxHealth() * 0.4f, "Inabalável");
		c.assertTrue(Passivas.podeMorrer(p, golpe), "Inabalável repetiu");
		f.classe = "sanguinario";
		p.setHealth(20);
		LivingEntity e = alvo(c);
		float cheio = Passivas.danoCausado(p, e, p.getDamageSources().playerAttack(p), 100);
		p.setHealth(2);
		float baixo = Passivas.danoCausado(p, e, p.getDamageSources().playerAttack(p), 100);
		c.assertTrue(Math.abs(cheio - 100) < 0.01f && baixo > 140, "fúria do Sanguinário: " + cheio + " " + baixo);
		f.monarca = "cinzas";
		f.nivel = 60;
		c.assertTrue(Passivas.podeFerir(p, p.getDamageSources().lava()), "imune antes de vencer o guardião");
		f.fez.add("guarda_cinzas");
		c.assertTrue(!Passivas.podeFerir(p, p.getDamageSources().lava()), "Pele de Cinza");
		c.complete();
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "hguerreiro", tickLimit = 700)
	public void habilidadesGuerreiro(TestContext c) {
		habilidades(c, "guerreiro");
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "hassassino", tickLimit = 700)
	public void habilidadesAssassino(TestContext c) {
		habilidades(c, "assassino");
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "harcano", tickLimit = 1100)
	public void habilidadesArcano(TestContext c) {
		habilidades(c, "arcano");
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "hguardiao", tickLimit = 1100)
	public void habilidadesGuardiao(TestContext c) {
		habilidades(c, "guardiao");
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "hsanguinario", tickLimit = 1100)
	public void habilidadesSanguinario(TestContext c) {
		habilidades(c, "sanguinario");
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "hinvocador", tickLimit = 1100)
	public void habilidadesInvocador(TestContext c) {
		habilidades(c, "invocador");
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "hcrepusculo", tickLimit = 700)
	public void habilidadesCrepusculo(TestContext c) {
		habilidades(c, "crepusculo");
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "hinverno", tickLimit = 700)
	public void habilidadesInverno(TestContext c) {
		habilidades(c, "inverno");
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "hcinzas", tickLimit = 700)
	public void habilidadesCinzas(TestContext c) {
		habilidades(c, "cinzas");
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "htempestade", tickLimit = 700)
	public void habilidadesTempestade(TestContext c) {
		habilidades(c, "tempestade");
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "hpodridao", tickLimit = 700)
	public void habilidadesPodridao(TestContext c) {
		habilidades(c, "podridao");
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "hlua", tickLimit = 700)
	public void habilidadesLua(TestContext c) {
		habilidades(c, "lua");
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "haurora", tickLimit = 700)
	public void habilidadesAurora(TestContext c) {
		habilidades(c, "aurora");
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "hmares", tickLimit = 700)
	public void habilidadesMares(TestContext c) {
		habilidades(c, "mares");
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "hmontanhas", tickLimit = 700)
	public void habilidadesMontanhas(TestContext c) {
		habilidades(c, "montanhas");
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "habismo", tickLimit = 700)
	public void habilidadesAbismo(TestContext c) {
		habilidades(c, "abismo");
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "wmartelo_guerra", tickLimit = 300)
	public void arma_martelo_guerra(TestContext c) {
		arma(c, "martelo_guerra");
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "wkunai_sombria", tickLimit = 300)
	public void arma_kunai_sombria(TestContext c) {
		arma(c, "kunai_sombria");
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "wmaca_sagrada", tickLimit = 300)
	public void arma_maca_sagrada(TestContext c) {
		arma(c, "maca_sagrada");
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "wceifa_rubra", tickLimit = 300)
	public void arma_ceifa_rubra(TestContext c) {
		arma(c, "ceifa_rubra");
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "worbe_laminas", tickLimit = 300)
	public void arma_orbe_laminas(TestContext c) {
		arma(c, "orbe_laminas");
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "livros", tickLimit = 1400)
	public void todosOsLivros(TestContext c) {
		livros(c);
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "cajados", tickLimit = 5200)
	public void todosOsCajados(TestContext c) {
		cajados(c);
	}
}
