package com.swordmasters.teste;

import com.swordmasters.Mana;
import com.swordmasters.SwordMasters;
import com.swordmasters.classe.Habilidades;
import com.swordmasters.equipamento.ArtefatosInventory;
import com.swordmasters.equipamento.Bonus;
import com.swordmasters.monstro.Monstro;
import com.swordmasters.monstro.Monstros;
import com.swordmasters.nivel.Ficha;
import com.swordmasters.nivel.Hab;
import com.swordmasters.nivel.Niveis;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.GameMode;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Mede quanto tempo cada chefe dura e quantos golpes o jogador aguenta em cada fase do mod. */
public class TesteEquilibrio implements FabricGameTest {
	/** Pontos = nível + nível/5. */
	record Perfil(String nome, int nivel, String espada, String armadura, Map<Hab, Integer> pontos, List<String> artefatos) {}

	static final List<Perfil> PERFIS = List.of(
			new Perfil("nivel 10", 10, "espada_fogo", "fogo_1", Map.of(Hab.FORCA, 6, Hab.VIDA, 4, Hab.CRITICO, 2), List.of()),
			new Perfil("nivel 30", 30, "espada_fogo_3", "fogo_2", Map.of(Hab.FORCA, 16, Hab.VIDA, 10, Hab.CRITICO, 5, Hab.DEFESA, 5), List.of("ferrao_magma", "presa_hoglin", "coracao_ferro")),
			new Perfil("nivel 50", 50, "espada_fogo_4", "fogo_3", Map.of(Hab.FORCA, 24, Hab.VIDA, 14, Hab.CRITICO, 10, Hab.DEFESA, 8, Hab.VELOCIDADE, 4), List.of("ferrao_magma", "presa_hoglin", "coracao_ferro", "olho_basilisco", "grilhao_partido", "runa_javali")),
			new Perfil("nivel 100", 100, "espada_dragao_5", "dragao_5", Map.of(Hab.FORCA, 40, Hab.VIDA, 24, Hab.CRITICO, 20, Hab.DEFESA, 12, Hab.VELOCIDADE, 14, Hab.EXECUCAO, 10), List.of("ferrao_magma", "presa_hoglin", "coracao_ferro", "olho_basilisco", "grilhao_partido", "runa_javali", "medalhao_laminas", "coleira_infernal", "presa_conde", "eco_profundo")),
			new Perfil("nivel 200", 200, "espada_supremo_5", "vazio_5", Map.of(Hab.FORCA, 50, Hab.VIDA, 60, Hab.CRITICO, 25, Hab.DEFESA, 25, Hab.VELOCIDADE, 25, Hab.EXECUCAO, 25, Hab.ROUBO, 15, Hab.RECARGA, 15), List.of("ferrao_magma", "presa_hoglin", "coracao_ferro", "olho_basilisco", "grilhao_partido", "runa_javali", "medalhao_laminas", "coleira_infernal", "presa_conde", "eco_profundo", "coroa_pesadelo", "brasa_real", "elo_almas", "areia_eterna")),
			new Perfil("nivel 500", 500, "espada_supremo_5", "vazio_5", Map.of(Hab.FORCA, 170, Hab.VIDA, 250, Hab.CRITICO, 40, Hab.DEFESA, 40, Hab.VELOCIDADE, 40, Hab.EXECUCAO, 30, Hab.ROUBO, 15, Hab.RECARGA, 15), List.of("ferrao_magma", "presa_hoglin", "coracao_ferro", "olho_basilisco", "grilhao_partido", "runa_javali", "medalhao_laminas", "coleira_infernal", "presa_conde", "eco_profundo", "coroa_pesadelo", "brasa_real", "elo_almas", "areia_eterna")),
			new Perfil("nivel 1000", 1000, "espada_supremo_5", "vazio_5", Map.of(Hab.FORCA, 330, Hab.VIDA, 560, Hab.CRITICO, 40, Hab.DEFESA, 40, Hab.VELOCIDADE, 40, Hab.EXECUCAO, 30, Hab.ROUBO, 15, Hab.RECARGA, 15), List.of("ferrao_magma", "presa_hoglin", "coracao_ferro", "olho_basilisco", "grilhao_partido", "runa_javali", "medalhao_laminas", "coleira_infernal", "presa_conde", "eco_profundo", "coroa_pesadelo", "brasa_real", "elo_almas", "areia_eterna")),
			new Perfil("fraco 100", 100, "espada_fogo_3", "fogo_2", Map.of(Hab.FORCA, 15, Hab.VIDA, 50, Hab.DEFESA, 15), List.of()),
			new Perfil("pesadelo 100", 100, "espada_dragao_5", "dragao_5", Map.of(Hab.FORCA, 40, Hab.VIDA, 24, Hab.CRITICO, 20, Hab.DEFESA, 12, Hab.VELOCIDADE, 14, Hab.EXECUCAO, 10), List.of("medalhao_laminas", "coleira_infernal", "presa_conde", "eco_profundo")),
			new Perfil("tranquila 50", 50, "espada_fogo_4", "fogo_3", Map.of(Hab.FORCA, 24, Hab.VIDA, 14, Hab.CRITICO, 10, Hab.DEFESA, 8), List.of()));

	private static ItemStack item(String n) {
		var i = Registries.ITEM.get(SwordMasters.id(n));
		if (i == net.minecraft.item.Items.AIR) throw new IllegalStateException("item ausente: " + n);
		return new ItemStack(i);
	}

	static void vestir(PlayerEntity p, Perfil q) {
		Ficha f = Niveis.de(p);
		f.nivel = q.nivel;
		f.classe = "guerreiro";
		f.dif = q.nome.startsWith("pesadelo") ? 2 : q.nome.startsWith("tranquila") ? 0 : 1;
		f.redistribuir();
		q.pontos.forEach((h, n) -> {
			if (com.swordmasters.classe.Caminhos.atributos(f).contains(h) && !f.melhorar(h, n)) throw new IllegalStateException(q.nome + " sem pontos para " + h);
		});
		p.setStackInHand(Hand.MAIN_HAND, item(q.espada));
		String[] peca = {"botas", "calcas", "peitoral", "elmo"};
		EquipmentSlot[] slot = {EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD};
		String a = q.armadura.endsWith("_1") ? q.armadura.substring(0, q.armadura.length() - 2) : q.armadura;
		for (int i = 0; i < 4; i++) p.equipStack(slot[i], item(peca[i] + "_" + a));
		for (int i = 0; i < 15; i++) ArtefatosInventory.de(p).setStack(i, i < q.artefatos.size() ? item("art_" + q.artefatos.get(i)) : ItemStack.EMPTY);
		if (q.nome.startsWith("infuso")) {
			int r = q.nivel > 100 ? 6 : 3;
			p.setStackInHand(Hand.MAIN_HAND, infunde(p.getMainHandStack(), r, com.swordmasters.Elemento.FOGO, com.swordmasters.Elemento.GELO, com.swordmasters.Elemento.RAIO));
			for (EquipmentSlot e : slot) p.equipStack(e, infunde(p.getEquippedStack(e), r, com.swordmasters.Elemento.TERRA, com.swordmasters.Elemento.CAOS, com.swordmasters.Elemento.SANGUE));
		}
		Bonus.contar(p);
		Niveis.aplicarCorpo(p);
		p.setHealth(p.getMaxHealth());
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "equilibrio", tickLimit = 26000)
	public void duracaoDasLutas(TestContext c) {
		lutas(c, PERFIS, List.of("arauto", "mestre", "soberano_2", "forjador"));
	}

	/** O máximo do mod: tudo com três pedras Míticas em cada peça. */
	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "equilibrioInfusao", tickLimit = 5400)
	public void lutasComInfusao(TestContext c) {
		Perfil q = PERFIS.stream().filter(x -> x.nome.equals("nivel 200")).findFirst().orElseThrow(), n = PERFIS.stream().filter(x -> x.nome.equals("nivel 50")).findFirst().orElseThrow();
		lutas(c, List.of(new Perfil("infuso 200", 200, q.espada, q.armadura, q.pontos, q.artefatos), new Perfil("infuso 50", 50, n.espada, n.armadura, n.pontos, n.artefatos)), List.of("mestre", "forjador", "rei_partido", "ferrugem"));
	}

	private static ItemStack infunde(ItemStack s, int r, com.swordmasters.Elemento... l) {
		for (int i = 0; i < Math.min(l.length, com.swordmasters.raridade.Infusao.espacos(s)); i++) s = com.swordmasters.raridade.Infusao.por(s, new com.swordmasters.raridade.Infusao.Pedra(l[i], r));
		return s;
	}

	private void lutas(TestContext c, List<Perfil> perfis, List<String> chefes) {
		PlayerEntity p = c.createMockPlayer(GameMode.SURVIVAL);
		p.setPosition(c.getAbsolutePos(new BlockPos(2, 1, 4)).toBottomCenterPos());
		p.setYaw(-90);
		c.getWorld().spawnEntity(p);
		List<String> erros = new ArrayList<>();
		int t = 5;
		for (Perfil q : perfis) for (String n : chefes) {
			Monstro[] m = {null};
			double[] tirou = {0, 0};
			int[] golpes = {0};
			com.swordmasters.teste.Passo.em(c, t, () -> {
				vestir(p, q);
				m[0] = c.spawnEntity(Monstros.TIPOS.get(n), new BlockPos(5, 1, 4));
				m[0].setAiDisabled(true);
			});
			for (int k = 10; k < 610; k++) {
				int fase = k < 410 ? 0 : 1, quando = k - 10;
				com.swordmasters.teste.Passo.em(c, t + k, () -> {
					float cheio = m[0].getMaxHealth() * (fase == 0 ? 1 : 0.25f);
					tirou[fase] += Math.max(0, cheio - m[0].getHealth()) / m[0].especie.fatorDano();
					m[0].setHealth(cheio);
					p.setPosition(c.getAbsolutePos(new BlockPos(2, 1, 4)).toBottomCenterPos());
					p.setVelocity(0, 0, 0);
					p.setYaw(-90);
					p.setPitch(-5);
					p.setHealth(p.getMaxHealth());
					// três segundos batendo, dois desviando
					if (quando % 100 < 60 && p.getAttackCooldownProgress(0) >= 1) {
						p.attack(m[0]);
						golpes[0]++;
					}
				});
				// usa o poder da espada e a habilidade quando a mana e a recarga deixam
				if (k % 5 == 0 && quando % 100 < 60) com.swordmasters.teste.Passo.em(c, t + k, () -> {
					Mana.somar(p, (float) (Niveis.de(p).manaPorSegundo() / 4));
					p.getMainHandStack().use(c.getWorld(), p, Hand.MAIN_HAND);
					Habilidades.usarNa(p, 0);
				});
			}
			com.swordmasters.teste.Passo.em(c, t + 612, () -> {
				double dps = tirou[0] / 20, fim = tirou[1] / 10;
				double[] levou = {0};
				for (int i = 0; i < 200; i++) {
					p.setHealth(p.getMaxHealth());
					p.timeUntilRegen = 0;
					p.damage(m[0].getDamageSources().mobAttack(m[0]), 20);
					levou[0] += p.getMaxHealth() - p.getHealth();
				}
				double dura = m[0].especie.vida() * (0.7 / dps + 0.3 / fim);
				System.out.printf(Locale.ROOT, "LUTA %s %s dura %.0f s: dano/s %.0f, no fim %.0f, golpes/s %.2f, ataque %.0f, vida %.0f, golpe de 20 tira %.1f (%.1f%%)%n", n, q.nome, dura, dps, fim, golpes[0] / 30.0,
						p.getAttributeValue(net.minecraft.entity.attribute.EntityAttributes.GENERIC_ATTACK_DAMAGE), p.getMaxHealth(), levou[0] / 200, levou[0] / 2 / p.getMaxHealth());
				// a medida que o mod promete: de 2 a 4 minutos nos principais, sem ninguém cair em segundos
				double tira = levou[0] / 2 / p.getMaxHealth();
				double de = n.equals("arauto") ? 18 : n.equals("mestre") ? 31 : n.equals("forjador") || n.equals("rei_partido") || n.equals("ferrugem") ? 98 : 95, ate = n.equals("arauto") ? 150 : n.equals("mestre") ? 300 : n.equals("forjador") ? 1000 : n.equals("rei_partido") || n.equals("ferrugem") ? 1300 : 720;
				if (dura < de || dura > ate) erros.add(n + " " + q.nome + " dura " + Math.round(dura));
				if (tira < (q.nome.startsWith("tranquila") ? 2 : 4) || tira > 16) erros.add(n + " " + q.nome + " tira " + Math.round(tira) + "%");
				m[0].discard();
			});
			t += 620;
		}
		com.swordmasters.teste.Passo.em(c, t, () -> {
			p.discard();
			Niveis.esquecer(p.getUuid());
			c.assertTrue(erros.isEmpty(), "fora da medida: " + erros);
			c.complete();
		});
	}

	/** Do primeiro passo ao último, e quem já jogava não volta ao começo. */
	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
	public void primeirosPassos(TestContext c) {
		PlayerEntity p = c.createMockPlayer(GameMode.SURVIVAL);
		p.setPosition(c.getAbsolutePos(new BlockPos(2, 1, 4)).toBottomCenterPos());
		Ficha f = Niveis.de(p);
		List<Runnable> faz = List.of(() -> p.getInventory().insertStack(new ItemStack(item("gema_agua").getItem(), 4)), () -> p.getInventory().insertStack(item("graveto_divino")), () -> p.getInventory().insertStack(item("espada_agua")), () -> f.fez.add("poder"),
				() -> f.melhorar(Hab.FORCA, 1), () -> f.classe = "arcano", () -> f.fez.add("habilidade"), () -> f.nivel = 10, () -> f.fez.add("bancada"), () -> f.fez.add("arauto"));
		c.assertTrue(faz.size() == com.swordmasters.nivel.Passos.TODOS.size(), "passos sem teste");
		for (int i = 0; i < faz.size(); i++) {
			com.swordmasters.nivel.Passos.conferir(p);
			c.assertTrue(f.passo == i, "adiantou no passo " + i + ": " + f.passo);
			faz.get(i).run();
			com.swordmasters.nivel.Passos.conferir(p);
			c.assertTrue(f.passo == i + 1, "não reconheceu o passo " + com.swordmasters.nivel.Passos.TODOS.get(i).id());
		}
		c.assertTrue(p.getInventory().count(item("essencia").getItem()) == 2, "sem o prêmio final");
		c.assertTrue(com.swordmasters.nivel.Passos.atual(f) == null, "o cartão deveria sumir");
		c.assertTrue(Ficha.ler(f.gravar()).passo == faz.size(), "não salvou");
		var velho = new Ficha();
		velho.nivel = 30;
		var n = velho.gravar();
		n.remove("passo");
		c.assertTrue(Ficha.ler(n).passo == faz.size(), "jogador antigo voltou ao começo");
		Niveis.esquecer(p.getUuid());
		p.discard();
		c.complete();
	}

	/** A arma aprende até o nível 10, guarda o progresso ao evoluir e dá o que promete. */
	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
	public void maestriaDasArmas(TestContext c) {
		PlayerEntity p = c.createMockPlayer(GameMode.SURVIVAL);
		p.setPosition(c.getAbsolutePos(new BlockPos(2, 1, 4)).toBottomCenterPos());
		p.setStackInHand(Hand.MAIN_HAND, item("espada_fogo"));
		ItemStack s = p.getMainHandStack();
		c.assertTrue(com.swordmasters.classe.Maestria.nivel(s) == 0 && com.swordmasters.classe.Maestria.dano(p) == 1, "começa do zero");
		for (int i = 0; i < 15; i++) com.swordmasters.classe.Maestria.aprender(p, 1);
		c.assertTrue(com.swordmasters.classe.Maestria.nivel(s) == 1 && com.swordmasters.classe.Maestria.falta(s) == 25, "nível 1 com 15");
		for (int i = 0; i < 30; i++) com.swordmasters.classe.Maestria.aprender(p, 60);
		c.assertTrue(com.swordmasters.classe.Maestria.nivel(s) == 10 && Math.abs(com.swordmasters.classe.Maestria.dano(p) - 1.3f) < 0.001f && com.swordmasters.classe.Maestria.custo(p) == 0.7f, "nível 10");
		var nova = s.copyComponentsToNewStack(item("espada_fogo_2").getItem(), 1);
		c.assertTrue(com.swordmasters.classe.Maestria.nivel(nova) == 10, "perdeu ao evoluir");
		p.setStackInHand(Hand.MAIN_HAND, new ItemStack(net.minecraft.item.Items.DIAMOND_SWORD));
		com.swordmasters.classe.Maestria.aprender(p, 60);
		c.assertTrue(com.swordmasters.classe.Maestria.pontos(p.getMainHandStack()) == 0, "só armas do mod aprendem");
		Niveis.esquecer(p.getUuid());
		p.discard();
		c.complete();
	}

	/** Só abre a próxima revanche depois de vencer a anterior; o tempo menor fica. */
	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "revanche")
	public void revancheERecorde(TestContext c) {
		PlayerEntity p = c.createMockPlayer(GameMode.SURVIVAL);
		p.setPosition(c.getAbsolutePos(new BlockPos(2, 1, 4)).toBottomCenterPos());
		Ficha f = Niveis.de(p);
		com.swordmasters.mundo.Revanche.escolher(p, "mestre");
		c.assertTrue(com.swordmasters.mundo.Revanche.escolhida(p, "mestre") == 0, "não dá para escolher antes de vencer");
		Monstro m = c.spawnEntity(Monstros.TIPOS.get("mestre"), new BlockPos(5, 1, 4));
		m.setAiDisabled(true);
		com.swordmasters.mundo.Revanche.venceu(m, c.getWorld(), List.of(p), 2400);
		com.swordmasters.mundo.Revanche.escolher(p, "mestre");
		c.assertTrue(com.swordmasters.mundo.Revanche.escolhida(p, "mestre") == 1, "a Revanche I devia abrir");
		com.swordmasters.mundo.Revanche.escolher(p, "mestre");
		c.assertTrue(com.swordmasters.mundo.Revanche.escolhida(p, "mestre") == 0, "a II ainda está fechada");
		float antes = m.resiste;
		m.tornarRevanche(1);
		c.assertTrue(Math.abs(m.resiste / antes - 1.15f) < 0.001f, "vida da revanche");
		com.swordmasters.mundo.Revanche.venceu(m, c.getWorld(), List.of(p), 3000);
		c.assertTrue(f.revanche("mestre") == 1 && f.recorde("mestre") == 2400, "recorde: " + f.recorde("mestre"));
		c.assertTrue(p.getInventory().count(item("moeda_alma").getItem()) == 9, "prêmio da revanche");
		var g = Ficha.ler(f.gravar());
		c.assertTrue(g.revanche("mestre") == 1 && g.recorde("mestre") == 2400 && g.revanche("colosso") == -1, "não salvou");
		m.discard();
		Niveis.esquecer(p.getUuid());
		p.discard();
		c.complete();
	}

	/** O cabo dos equipamentos: ouro, ferro e ouro na vertical, e nenhuma receita do mod com graveto comum. */
	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
	public void gravetoDivino(TestContext c) {
		var o = new ItemStack(net.minecraft.item.Items.GOLD_INGOT);
		var f = new ItemStack(net.minecraft.item.Items.IRON_INGOT);
		var graveto = montar(c, 1, 3, o, f, o);
		c.assertTrue(graveto.isOf(item("graveto_divino").getItem()) && graveto.getCount() == 1, "graveto divino: " + graveto);
		c.assertTrue(!montar(c, 1, 3, f, o, f).isOf(graveto.getItem()), "a ordem importa");
		var g = item("gema_terra");
		var m = new ItemStack(net.minecraft.item.Items.COAL);
		var e = ItemStack.EMPTY;
		c.assertTrue(montar(c, 3, 3, g, m, g, g, m, g, e, graveto, e).isOf(item("espada_terra").getItem()), "espada com graveto divino");
		c.assertTrue(montar(c, 3, 3, g, m, g, g, m, g, e, new ItemStack(net.minecraft.item.Items.STICK), e).isEmpty(), "o graveto comum ainda serve");
		int usa = 0;
		for (var r : c.getWorld().getRecipeManager().values()) {
			if (!r.id().getNamespace().equals(SwordMasters.MOD_ID)) continue;
			if (com.swordmasters.mundo.Construcao.ITENS.contains(r.value().getResult(c.getWorld().getRegistryManager()).getItem())) continue; // cerca e estandarte seguem com graveto comum
			for (var x : r.value().getIngredients()) {
				if (x.isEmpty()) continue;
				c.assertTrue(!x.test(new ItemStack(net.minecraft.item.Items.STICK)), "graveto comum em " + r.id());
				if (x.test(graveto)) {
					usa++;
					break;
				}
			}
		}
		c.assertTrue(usa >= 125, "receitas com graveto divino: " + usa);
		c.complete();
	}

	private static ItemStack montar(TestContext c, int l, int a, ItemStack... s) {
		var in = net.minecraft.recipe.input.CraftingRecipeInput.create(l, a, List.of(s));
		return c.getWorld().getRecipeManager().getFirstMatch(net.minecraft.recipe.RecipeType.CRAFTING, in, c.getWorld()).map(r -> r.value().craft(in, c.getWorld().getRegistryManager())).orElse(ItemStack.EMPTY);
	}

	/** Agilidade alta já travou o jogo: toda habilidade tem de responder em todo nível. */
	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
	public void habilidadesEmTodoNivel(TestContext c) {
		for (Hab h : Hab.values()) for (int n = 0; n <= 100; n++) h.diz(n).getString();
		c.assertTrue(Hab.desvio(5) == 0 && Hab.desvio(6) == 2 && Hab.desvio(15) == 20 && Hab.desvio(25) == 30, "desvio");
		c.complete();
	}
}
