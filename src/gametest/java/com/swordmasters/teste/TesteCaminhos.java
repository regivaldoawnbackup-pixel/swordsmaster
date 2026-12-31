package com.swordmasters.teste;

import com.swordmasters.Mana;
import com.swordmasters.SwordMasters;
import com.swordmasters.classe.Caminhos;
import com.swordmasters.classe.Classes;
import com.swordmasters.classe.Estados;
import com.swordmasters.classe.Habilidades;
import com.swordmasters.classe.Porte;
import com.swordmasters.classe.Prova;
import com.swordmasters.equipamento.Bonus;
import com.swordmasters.nivel.Ficha;
import com.swordmasters.nivel.Hab;
import com.swordmasters.nivel.Niveis;
import com.swordmasters.rede.Rede;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.GameMode;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** 7.3: classes base, a prova do nível 10, a troca paga e os atributos de cada classe. */
public class TesteCaminhos implements FabricGameTest {
	private static PlayerEntity jogador(TestContext c, String classe, int nivel) {
		PlayerEntity p = c.createMockPlayer(GameMode.SURVIVAL);
		p.setPosition(c.getAbsolutePos(new BlockPos(2, 1, 4)).toBottomCenterPos());
		p.setYaw(-90);
		p.setOnGround(true);
		Ficha f = Niveis.de(p);
		f.classe = classe;
		f.nivel = nivel;
		f.dif = 0;
		return p;
	}

	private static LivingEntity alvo(TestContext c, int x) {
		var e = c.spawnEntity(EntityType.HUSK, new BlockPos(x, 1, 4));
		e.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(1000);
		e.getAttributeInstance(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE).setBaseValue(1);
		e.setHealth(1000);
		e.setAiDisabled(true);
		return e;
	}

	private static Item item(String n) {
		return Registries.ITEM.get(SwordMasters.id(n));
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "caminhos")
	public void atributosDeCadaClasse(TestContext c) {
		Set<List<Hab>> vistos = new HashSet<>();
		for (String g : Classes.TODAS) {
			PlayerEntity p = jogador(c, g, 200);
			Ficha f = Niveis.de(p);
			List<Hab> l = Caminhos.atributos(f);
			c.assertTrue(l.containsAll(List.of(Hab.FORCA, Hab.VIDA, Hab.MANA)) && l.size() >= 8 && new HashSet<>(l).size() == l.size(), "atributos de " + g + ": " + l);
			c.assertTrue(Caminhos.focos(g).size() == 3 && l.containsAll(Caminhos.focos(g)) && vistos.add(Caminhos.focos(g)), "foco repetido ou fora da lista: " + g);
			for (Hab.Arvore a : Hab.Arvore.values()) c.assertTrue(l.stream().filter(h -> h.arvore == a).count() <= 5, "atributos demais em " + a + " de " + g);
			for (Hab h : Hab.values()) {
				f.redistribuir();
				c.assertTrue(f.melhorar(h, 1) == l.contains(h), g + " e " + h);
				if (!l.contains(h)) continue;
				c.assertTrue(f.melhorar(h, 100) == h.semLimite(), "limite de " + h + " em " + g);
				c.assertTrue(h.rende(50, true) >= h.rende(50, false) && h.rende(100, false) >= h.rende(50, false), "foco piora " + h);
				for (int n = 0; n <= 100; n += 5) h.diz(n, true).getString();
			}
		}
		// quem tinha pontos em um atributo que a classe não usa recebe de volta, e nada se perde
		PlayerEntity p = jogador(c, "", 100);
		Ficha f = Niveis.de(p);
		c.assertTrue(f.melhorar(Hab.ROUBO, 20) && f.melhorar(Hab.FORCA, 30) && f.melhorar(Hab.ECONOMIA, 10), "pontos sem classe");
		int livres = f.pontos();
		var velho = f.gravar();
		velho.putString("classe", "guardiao");
		Ficha g = Ficha.ler(velho);
		c.assertTrue(g.hab(Hab.ROUBO) == 0 && g.hab(Hab.ECONOMIA) == 0 && g.hab(Hab.FORCA) == 30 && g.pontos() == livres + 30 && g.devolvidos == 30, "pontos que voltaram: " + g.devolvidos);
		c.assertTrue(Ficha.ler(g.gravar()).devolvidos == 30 && Ficha.ler(g.gravar()).pontos() == livres + 30, "devolveu duas vezes");
		c.complete();
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "caminhos2", tickLimit = 2600)
	public void prova(TestContext c) {
		int k = 0;
		for (String base : Caminhos.BASES) for (int q = 0; q < Caminhos.ramos(base).size(); q++) {
			int qual = q, de = 2 + k++ * 420;
			String nova = Caminhos.ramos(base).get(q);
			PlayerEntity[] p = {null};
			Passo.em(c, de, () -> {
				p[0] = jogador(c, base, 9);
				c.getWorld().spawnEntity(p[0]);
				Ficha f = Niveis.de(p[0]);
				f.melhorar(Hab.VIDA, 8);
				Niveis.aplicarCorpo(p[0]);
				p[0].setHealth(p[0].getMaxHealth());
				Rede.agir(p[0], new Rede.AcaoPayload("evoluir", qual, 0));
				c.assertTrue(!Prova.lutando(p[0]), "prova antes do nível 10");
				f.nivel = 10;
				Rede.agir(p[0], new Rede.AcaoPayload("evoluir", qual, 0));
				var e = Prova.eco(p[0]);
				c.assertTrue(e != null && e.isAlive() && e.getEquippedStack(EquipmentSlot.CHEST).isOf(item("traje_peitoral_" + nova)) && !e.getMainHandStack().isEmpty(), "Eco de " + nova);
			});
			for (int t = 10; t < 390; t += 10) Passo.em(c, de + t, () -> p[0].setHealth(p[0].getMaxHealth())); // o jogador do teste não se defende
			Passo.em(c, de + 390, () -> {
				var e = Prova.eco(p[0]);
				Ficha f = Niveis.de(p[0]);
				c.assertTrue(e != null && f.classe.equals(base), "a prova acabou sozinha: " + nova);
				e.setHealth(1);
				com.swordmasters.mundo.Coliseu.descansar(e);
				for (int z = 0; z < 20 && e.isAlive(); z++) {
					com.swordmasters.mundo.Coliseu.descansar(e);
					e.damage(p[0].getDamageSources().playerAttack(p[0]), 100000);
				}
				c.assertTrue(f.classe.equals(nova) && !Prova.lutando(p[0]), "não evoluiu: " + f.classe);
				c.assertTrue(Classes.ativas(f, 0).size() == 8 && Classes.ativas(f, 0).get(6).chave().equals(base + "0"), "herança de " + nova);
				c.assertTrue(p[0].getInventory().containsAny(Set.of(item(com.swordmasters.classe.Magia.arma(nova)))), "arma de " + nova);
				p[0].discard();
				if (nova.equals("invocador")) c.complete();
			});
		}
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "caminhos3")
	public void trocaPaga(TestContext c) {
		PlayerEntity p = jogador(c, "guardiao", 100);
		Ficha f = Niveis.de(p);
		f.vocacao = "paladino";
		f.talentos[0] = 3;
		f.melhorar(Hab.FORCA, 40);
		f.melhorar(Hab.DEFESA, 10);
		f.melhorar(Hab.ESPINHOS, 10);
		int pontos = f.pontos() + f.gastos();
		Rede.agir(p, new Rede.AcaoPayload("trocar_classe", 0, 0));
		c.assertTrue(f.classe.equals("guardiao"), "trocou sem o espelho");
		p.getInventory().insertStack(new ItemStack(item("espelho_almas"), 2));
		Rede.agir(p, new Rede.AcaoPayload("trocar_classe", 0, 0));
		c.assertTrue(f.classe.equals("sanguinario") && p.getInventory().count(item("espelho_almas")) == 1, "troca: " + f.classe);
		c.assertTrue(f.vocacao.isEmpty() && f.talentos[0] == 0 && f.nivel == 100, "vocação e talentos");
		c.assertTrue(f.hab(Hab.FORCA) == 40 && f.hab(Hab.DEFESA) == 10 && f.hab(Hab.ESPINHOS) == 0 && f.pontos() + f.gastos() == pontos, "pontos na troca");
		// Guerreiro e Lutador trocam entre si; as outras bases, não
		f.classe = "guerreiro";
		Rede.agir(p, new Rede.AcaoPayload("trocar_classe", 0, 0));
		c.assertTrue(f.classe.equals("lutador") && p.getInventory().count(item("espelho_almas")) == 0, "Guerreiro vira Lutador: " + f.classe);
		p.getInventory().insertStack(new ItemStack(item("espelho_almas"), 2));
		Rede.agir(p, new Rede.AcaoPayload("trocar_classe", 0, 0));
		c.assertTrue(f.classe.equals("guerreiro") && p.getInventory().count(item("espelho_almas")) == 1, "Lutador vira Guerreiro");
		f.classe = "especialista";
		Rede.agir(p, new Rede.AcaoPayload("trocar_classe", 0, 0));
		c.assertTrue(f.classe.equals("especialista") && p.getInventory().count(item("espelho_almas")) == 1, "gastou o espelho à toa");
		c.complete();
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "caminhos4", tickLimit = 900)
	public void habilidadesDasBases(TestContext c) {
		int k = 0;
		for (String base : List.of("especialista", "conjurador")) for (int i = 0; i < 3; i++) {
			int n = i, de = 2 + k++ * 130;
			PlayerEntity[] p = {null};
			LivingEntity[] e = {null};
			Passo.em(c, de, () -> {
				p[0] = jogador(c, base, 8);
				c.getWorld().spawnEntity(p[0]);
				Bonus.contar(p[0]);
				Mana.somar(p[0], n == 2 && base.equals("conjurador") ? -999 : 999);
				e[0] = alvo(c, 5);
				Habilidades.usarNa(p[0], n);
				c.assertTrue(Estados.falta(p[0], "r:" + base + n) > 0, "não funcionou: " + base + n);
			});
			Passo.em(c, de + 90, () -> {
				boolean cura = base.equals("conjurador") && n == 2, salto = base.equals("especialista") && n == 1;
				c.assertTrue(cura ? Mana.de(p[0]) > 40 : salto || e[0].getHealth() < 1000, base + n + " não fez nada");
				e[0].discard();
				p[0].discard();
				if (cura) c.complete();
			});
		}
	}

	/** Cada atributo novo faz mesmo o que diz. */
	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "caminhos5", tickLimit = 60)
	public void atributosNovos(TestContext c) {
		PlayerEntity p = jogador(c, "sanguinario", 200);
		Ficha f = Niveis.de(p);
		LivingEntity e = alvo(c, 5);
		var golpe = p.getDamageSources().playerAttack(p);
		f.classe = "guardiao"; // sem passiva que mexa no dano deste teste
		f.nivel = 9;
		float normal = Niveis.danoCausado(e, golpe, 10);
		c.assertTrue(normal > 0, "dano base");
		f.nivel = 200;
		f.classe = "arqueira";
		f.melhorar(Hab.VELOCIDADE, 25);
		Niveis.aplicarCorpo(p);
		c.assertTrue(Porte.puxar(p, 10) >= 19 && Porte.solta(p) > 1.25f, "arco: " + Porte.puxar(p, 10) + " " + Porte.solta(p));
		f.redistribuir();
		c.assertTrue(Porte.puxar(p, 10) == 10 && Porte.solta(p) == 1, "arco sem pontos");
		// cura
		f.classe = "guardiao";
		Niveis.aplicarCorpo(p);
		f.melhorar(Hab.CURA, 100);
		p.setHealth(1);
		p.heal(2);
		float com = p.getHealth() - 1;
		c.assertTrue(com > 4, "Vigor: " + com);
		// mana dos magos vira dano das habilidades, e a força continua valendo para todos
		f.classe = "arcano";
		f.redistribuir();
		f.melhorar(Hab.MANA, 50);
		c.assertTrue(f.poder(true) > 4.9f && f.poder(false) == 1 && f.manaMax() >= 100 + 1250, "mana do arcano: " + f.poder(true) + " " + f.manaMax());
		f.classe = "guerreiro";
		f.redistribuir();
		f.melhorar(Hab.FORCA, 40);
		c.assertTrue(Math.abs(f.poder(false) - 5) < 0.01f, "força com foco: " + f.poder(false));
		e.discard();
		c.complete();
	}

	/** O arco comum de verdade: com pontos, chega à força cheia em metade do tempo. */
	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "caminhos6", tickLimit = 60)
	public void arcoMaisRapido(TestContext c) {
		PlayerEntity p = jogador(c, "arqueira", 200);
		c.getWorld().spawnEntity(p);
		ItemStack s = new ItemStack(Items.BOW);
		p.setStackInHand(net.minecraft.util.Hand.MAIN_HAND, s);
		p.getInventory().insertStack(new ItemStack(Items.ARROW, 10));
		double[] v = new double[2];
		for (int i = 0; i < 2; i++) {
			if (i == 1) Niveis.de(p).melhorar(Hab.VELOCIDADE, 25);
			s.onStoppedUsing(c.getWorld(), p, s.getMaxUseTime(p) - 10);
			var l = c.getWorld().getEntitiesByClass(net.minecraft.entity.projectile.ArrowEntity.class, p.getBoundingBox().expand(12), a -> a.getOwner() == p);
			c.assertTrue(l.size() == 1, "flechas: " + l.size());
			v[i] = l.get(0).getVelocity().length();
			l.get(0).discard();
		}
		c.assertTrue(v[1] > v[0] * 2.2, "velocidade da flecha: " + v[0] + " e " + v[1]);
		p.discard();
		c.complete();
	}
}
