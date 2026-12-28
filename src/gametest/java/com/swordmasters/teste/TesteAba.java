package com.swordmasters.teste;

import com.swordmasters.SwordMasters;
import com.swordmasters.equipamento.ArtefatoSlot;
import com.swordmasters.equipamento.ArtefatosInventory;
import com.swordmasters.equipamento.Bonus;
import com.swordmasters.equipamento.Equipamentos;
import com.swordmasters.monstro.Monstros;
import com.swordmasters.mundo.LuaDeSangue;
import com.swordmasters.nivel.Ficha;
import com.swordmasters.nivel.Niveis;
import com.swordmasters.rede.Rede;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.Registries;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.GameMode;

import java.util.HashSet;
import java.util.Set;

/** Aba de artefatos, teclas diretas, monstros de dia e o sorteio da Lua de Sangue. */
public class TesteAba implements FabricGameTest {
	private static Item item(String n) {
		return Registries.ITEM.get(SwordMasters.id(n));
	}

	private static PlayerEntity jogador(TestContext c) {
		PlayerEntity p = c.createMockPlayer(GameMode.SURVIVAL);
		p.setPosition(c.getAbsolutePos(new BlockPos(2, 1, 4)).toBottomCenterPos());
		p.setYaw(-90);
		p.setPitch(5);
		p.setOnGround(true);
		return p;
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "aba", tickLimit = 60)
	public void abaDeArtefatos(TestContext c) {
		PlayerEntity p = jogador(c);
		var t = p.playerScreenHandler;
		var bolsa = ArtefatosInventory.de(p);
		c.assertTrue(t.slots.size() == 46 + ArtefatosInventory.TAMANHO && t.getSlot(46) instanceof ArtefatoSlot, "espaços: " + t.slots.size());
		// shift + clique
		p.getInventory().setStack(9, new ItemStack(item("art_presa_conde")));
		t.onSlotClick(9, 0, SlotActionType.QUICK_MOVE, p);
		c.assertTrue(p.getInventory().getStack(9).isEmpty() && bolsa.count(item("art_presa_conde")) == 1, "shift + clique não guardou");
		// arrastar, e só artefato cabe
		t.setCursorStack(new ItemStack(Items.DIAMOND));
		t.onSlotClick(50, 0, SlotActionType.PICKUP, p);
		c.assertTrue(t.getSlot(50).getStack().isEmpty(), "diamante na aba");
		t.setCursorStack(new ItemStack(item("art_presa_conde")));
		t.onSlotClick(50, 0, SlotActionType.PICKUP, p);
		c.assertTrue(t.getSlot(50).getStack().isEmpty(), "artefato repetido");
		t.setCursorStack(new ItemStack(item("art_capa_rubra")));
		t.onSlotClick(50, 0, SlotActionType.PICKUP, p);
		c.assertTrue(t.getSlot(50).getStack().isOf(item("art_capa_rubra")) && t.getCursorStack().isEmpty(), "arrastar não guardou");
		// botão direito
		p.setStackInHand(Hand.MAIN_HAND, new ItemStack(item("art_pena_fenix")));
		p.getMainHandStack().use(c.getWorld(), p, Hand.MAIN_HAND);
		c.assertTrue(p.getMainHandStack().isEmpty() && bolsa.count(item("art_pena_fenix")) == 1, "botão direito não guardou");
		Bonus.contar(p);
		Ficha f = Niveis.de(p);
		c.assertTrue(f.artefatos.equals(Set.of("presa_conde", "capa_rubra", "pena_fenix")) && f.bonus("roubo") > 0, "não valem na aba: " + f.artefatos);
		// salvar e carregar
		NbtCompound n = new NbtCompound();
		p.writeCustomDataToNbt(n);
		PlayerEntity q = jogador(c);
		q.readCustomDataFromNbt(n);
		c.assertTrue(ArtefatosInventory.de(q).count(item("art_capa_rubra")) == 1 && ArtefatosInventory.de(q).getStack(4).isOf(item("art_capa_rubra")), "não foram salvos");
		// de volta ao inventário
		t.onSlotClick(50, 0, SlotActionType.QUICK_MOVE, p);
		c.assertTrue(p.getInventory().count(item("art_capa_rubra")) == 1 && t.getSlot(50).getStack().isEmpty(), "não voltou");
		// cabem todos os espaços
		for (Item a : Equipamentos.ARTEFATOS) bolsa.guardar(new ItemStack(a));
		c.assertTrue(java.util.stream.IntStream.range(0, bolsa.size()).noneMatch(i -> bolsa.getStack(i).isEmpty()), "sobrou espaço vazio");
		c.assertTrue(!bolsa.guardar(new ItemStack(item("art_medalhao_laminas"))), "coube a mais");
		// morrer solta tudo
		p.getInventory().clear();
		c.getWorld().spawnEntity(p);
		p.kill();
		com.swordmasters.teste.Passo.em(c, 5, () -> {
			// o jogador de teste não cria os itens no chão; o de verdade cria
			c.assertTrue(bolsa.isEmpty(), "ficaram com quem morreu");
			p.discard();
			c.complete();
		});
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "teclas", tickLimit = 300)
	public void teclas(TestContext c) {
		PlayerEntity p = jogador(c);
		LivingEntity e = c.spawnEntity(EntityType.HUSK, new BlockPos(4, 1, 4));
		e.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(1000);
		e.setHealth(1000);
		((MobEntity) e).setAiDisabled(true);
		Ficha f = Niveis.de(p);
		f.nivel = 20;
		f.classe = "guerreiro";
		f.ativa[0] = 0;
		com.swordmasters.Mana.somar(p, 999);
		Rede.agir(p, new Rede.AcaoPayload("usar_n", 1, 0));
		c.assertTrue(f.ativa[0] == 1 && com.swordmasters.classe.Estados.falta(p, "r:guerreiro1") > 0, "a tecla 2 não usou a habilidade 2");
		Rede.agir(p, new Rede.AcaoPayload("usar_n", 2, 0));
		c.assertTrue(f.ativa[0] == 1, "usou habilidade ainda fechada");
		Rede.agir(p, new Rede.AcaoPayload("usar_n", 40, 0));
		com.swordmasters.teste.Passo.em(c, 60, () -> {
			p.setStackInHand(Hand.MAIN_HAND, new ItemStack(item("espada_terra_3")));
			com.swordmasters.Mana.somar(p, 999);
			Rede.agir(p, new Rede.AcaoPayload("poder", 0, 0));
			c.assertTrue(com.swordmasters.Combate.falta(p, com.swordmasters.Elemento.TERRA, false) > 0 && com.swordmasters.Combate.falta(p, com.swordmasters.Elemento.TERRA, true) == 0, "tecla do poder");
			Rede.agir(p, new Rede.AcaoPayload("poder", 1, 0));
			c.assertTrue(com.swordmasters.Combate.falta(p, com.swordmasters.Elemento.TERRA, true) > 0 && !p.isSneaking(), "tecla do superpoder");
		});
		com.swordmasters.teste.Passo.em(c, 200, () -> {
			e.discard();
			c.complete();
		});
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "dia", tickLimit = 40)
	public void monstrosDeDia(TestContext c) {
		var w = c.getWorld();
		// um platô no alto, longe da luz dos faróis e dos monstros dos outros testes
		BlockPos o = c.getAbsolutePos(new BlockPos(3, 80, 3));
		for (int x = -4; x <= 4; x++) for (int z = -4; z <= 4; z++) w.getChunk((o.getX() >> 4) + x, (o.getZ() >> 4) + z);
		var chao = java.util.List.of(net.minecraft.block.Blocks.STONE.getDefaultState(), net.minecraft.block.Blocks.AIR.getDefaultState());
		Runnable[] por = new Runnable[2];
		for (int k = 0; k < 2; k++) {
			var s = chao.get(k);
			por[k] = () -> {
				for (int x = -50; x <= 50; x++) for (int z = -50; z <= 50; z++) w.setBlockState(o.add(x, -1, z), s, 2);
			};
		}
		por[0].run();
		w.setTimeOfDay(6000);
		com.swordmasters.teste.Passo.em(c, 10, () -> {
			PlayerEntity p = jogador(c);
			p.setPosition(o.toBottomCenterPos());
			int n = 0;
			for (int i = 0; i < 60; i++) {
				var e = com.swordmasters.mundo.Dia.tentar(w, p);
				if (e == null) continue;
				n++;
				c.assertTrue(Monstros.DIURNOS.contains(e.especie.id()), "não é diurno: " + e.especie.id());
				double d = Math.sqrt(e.squaredDistanceTo(p));
				c.assertTrue(d > 24 && d < 50 && e.canSpawn(w, SpawnReason.NATURAL), e.especie.id() + " a " + d);
				e.setAiDisabled(true);
			}
			c.assertTrue(n == com.swordmasters.mundo.Dia.LIMITE, "nasceram " + n);
			w.getEntitiesByClass(com.swordmasters.monstro.Monstro.class, p.getBoundingBox().expand(80, 48, 80), x -> true).forEach(net.minecraft.entity.Entity::discard);
			por[1].run();
			c.complete();
		});
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "sorteio")
	public void luaDeUmADezDias(TestContext c) {
		var w = c.getWorld();
		Set<Long> dias = new HashSet<>();
		for (int i = 0; i < 300; i++) {
			LuaDeSangue.sortear(w);
			long n = LuaDeSangue.faltam(w);
			c.assertTrue(n >= 1 && n <= 10, "faltam " + n);
			dias.add(n);
		}
		c.assertTrue(dias.size() == 10, "dias sorteados: " + dias);
		c.complete();
	}
}
