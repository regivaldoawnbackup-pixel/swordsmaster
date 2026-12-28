package com.swordmasters.teste;

import com.swordmasters.EspadaItem;
import com.swordmasters.SwordMasters;
import com.swordmasters.classe.Orbe;
import com.swordmasters.equipamento.ArtefatosInventory;
import com.swordmasters.equipamento.Bonus;
import com.swordmasters.equipamento.Equipamentos;
import com.swordmasters.lendario.TridenteLancado;
import com.swordmasters.nivel.Livro;
import com.swordmasters.nivel.Niveis;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LightningEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventories;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.Registries;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Hand;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.GameMode;

/** 2.0: efeitos das armas, tridente, orbe, armaduras, aba de 15 e livro. */
public class TesteDois implements FabricGameTest {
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

	private static LivingEntity alvo(TestContext c, EntityType<? extends MobEntity> t, int x) {
		MobEntity e = c.spawnEntity(t, new BlockPos(x, 1, 4));
		e.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(1000);
		e.setHealth(1000);
		e.setAiDisabled(true);
		return e;
	}

	/** Golpe de verdade, pelo mesmo caminho do clique do jogador. */
	private static void bater(PlayerEntity p, LivingEntity e, String arma) {
		p.setStackInHand(Hand.MAIN_HAND, new ItemStack(item(arma)));
		e.timeUntilRegen = 0;
		p.attack(e);
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "doisFogo", tickLimit = 400)
	public void fogoPegaFogo(TestContext c) {
		PlayerEntity p = jogador(c);
		LivingEntity e = alvo(c, EntityType.PIG, 3);
		String[] armas = {"espada_fogo", "espada_fogo_5", "adaga_fogo", "martelo_fogo", "trindade_fogo", "espada_dragao"};
		for (int i = 0; i < armas.length; i++) {
			String a = armas[i];
			com.swordmasters.teste.Passo.em(c, 2 + i * 40, () -> {
				e.extinguish();
				bater(p, e, a);
			});
			com.swordmasters.teste.Passo.em(c, 8 + i * 40, () -> c.assertTrue(e.getFireTicks() > 60, a + " não pôs fogo: " + e.getFireTicks()));
		}
		com.swordmasters.teste.Passo.em(c, 300, () -> {
			c.assertTrue(e.getHealth() < 1000, "não queimou");
			e.discard();
			c.complete();
		});
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "doisRaio", tickLimit = 300)
	public void raioCaiUmRaio(TestContext c) {
		PlayerEntity p = jogador(c);
		LivingEntity e = alvo(c, EntityType.PIG, 3);
		String[] armas = {"espada_raio", "adaga_raio", "martelo_raio"};
		for (int i = 0; i < armas.length; i++) {
			String a = armas[i];
			boolean[] viu = {false};
			com.swordmasters.teste.Passo.em(c, 2 + i * 60, () -> bater(p, e, a));
			for (int k = 1; k < 20; k++) com.swordmasters.teste.Passo.em(c, 2 + i * 60 + k, () -> viu[0] |= !c.getWorld().getEntitiesByClass(LightningEntity.class, e.getBoundingBox().expand(4), x -> true).isEmpty());
			com.swordmasters.teste.Passo.em(c, 24 + i * 60, () -> c.assertTrue(viu[0], a + " não chamou o raio"));
		}
		com.swordmasters.teste.Passo.em(c, 200, () -> {
			bater(p, e, "espada_gelo");
			c.assertTrue(e.getFrozenTicks() > 0 && e.hasStatusEffect(StatusEffects.SLOWNESS), "o gelo não congelou");
			e.discard();
			c.complete();
		});
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "doisTridente", tickLimit = 200)
	public void tridenteVolta(TestContext c) {
		PlayerEntity p = jogador(c);
		LivingEntity e = alvo(c, EntityType.PIG, 6);
		ItemStack s = new ItemStack(item("espada_wither_3"));
		s.onCraftByPlayer(c.getWorld(), p, 1);
		c.assertTrue(s.hasEnchantments() && s.getEnchantments().getEnchantments().iterator().next().matchesKey(net.minecraft.enchantment.Enchantments.LOYALTY), "nasceu sem lealdade");
		p.getInventory().selectedSlot = 2;
		p.setStackInHand(Hand.MAIN_HAND, s);
		TridenteLancado[] t = {TridenteLancado.lancar(p, c.getWorld(), p.getMainHandStack())};
		c.assertTrue(t[0] != null && p.getMainHandStack().isEmpty(), "não saiu da mão");
		com.swordmasters.teste.Passo.em(c, 60, () -> {
			ItemStack v = p.getInventory().getStack(2);
			c.assertTrue(e.getHealth() < 1000 && e.hasStatusEffect(StatusEffects.WITHER), "não acertou: " + e.getHealth());
			c.assertTrue(t[0].isRemoved() && EspadaItem.de(v) != null && v.hasEnchantments(), "não voltou para o mesmo lugar: " + v);
			// para o alto, sem acertar nada, também volta
			p.setPitch(-80);
			t[0] = TridenteLancado.lancar(p, c.getWorld(), v);
		});
		com.swordmasters.teste.Passo.em(c, 190, () -> {
			c.assertTrue(EspadaItem.de(p.getInventory().getStack(2)) != null, "o do alto não voltou");
			e.discard();
			c.complete();
		});
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "doisOrbe", tickLimit = 100)
	public void orbeLancaLaminas(TestContext c) {
		PlayerEntity p = jogador(c);
		LivingEntity e = alvo(c, EntityType.HUSK, 7);
		c.assertTrue(!Orbe.atacar(p), "atacou sem orbe");
		p.setStackInHand(Hand.MAIN_HAND, new ItemStack(item("orbe_laminas_3")));
		com.swordmasters.teste.Passo.em(c, 5, () -> c.assertTrue(Orbe.atacar(p) && !Orbe.atacar(p), "não lançou, ou lançou sem esperar"));
		com.swordmasters.teste.Passo.em(c, 40, () -> {
			c.assertTrue(e.getHealth() < 995, "as lâminas não feriram: " + e.getHealth());
			e.discard();
			c.complete();
		});
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "doisArmadura", tickLimit = 60)
	public void armadurasCrescem(TestContext c) {
		PlayerEntity p = jogador(c);
		double antes = 0;
		for (int n = 1; n <= 5; n++) {
			double soma = 0, res = 0;
			for (String q : new String[]{"elmo", "peitoral", "calcas", "botas"}) {
				var a = (net.minecraft.item.ArmorItem) item(q + "_terra" + (n > 1 ? "_" + n : ""));
				soma += a.getProtection();
				res += a.getToughness();
			}
			c.assertTrue(soma >= antes + 12 && res == 4 * (2 + 2 * n), "nível " + n + ": " + soma + " e " + res);
			antes = soma;
		}
		p.getInventory().armor.set(3, new ItemStack(item("elmo_dragao_5")));
		p.getInventory().armor.set(2, new ItemStack(item("peitoral_dragao_5")));
		p.getInventory().armor.set(1, new ItemStack(item("calcas_dragao_5")));
		p.getInventory().armor.set(0, new ItemStack(item("botas_dragao_5")));
		for (EquipmentSlot s : EquipmentSlot.values()) if (s.isArmorSlot()) p.getEquippedStack(s).applyAttributeModifiers(s, (a, m) -> p.getAttributeInstance(a).addTemporaryModifier(m));
		c.assertTrue(p.getArmor() == 84 && p.getAttributeValue(EntityAttributes.GENERIC_ARMOR_TOUGHNESS) == 48, "conjunto V: " + p.getArmor() + " e " + p.getAttributeValue(EntityAttributes.GENERIC_ARMOR_TOUGHNESS));
		c.complete();
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "doisAba", tickLimit = 60)
	public void abaEncolheSemPerder(TestContext c) {
		PlayerEntity p = jogador(c);
		// salvo na versão antiga, com 30 artefatos em 32 espaços
		var l = DefaultedList.ofSize(32, ItemStack.EMPTY);
		for (int i = 0; i < 30; i++) l.set(i + 2, new ItemStack(Equipamentos.ARTEFATOS.get(i)));
		NbtCompound n = new NbtCompound(), b = new NbtCompound();
		p.writeCustomDataToNbt(n);
		Inventories.writeNbt(b, l, c.getWorld().getRegistryManager());
		n.put("swordmasters_artefatos", b);
		p.readCustomDataFromNbt(n);
		var a = ArtefatosInventory.de(p);
		c.assertTrue(a.size() == 15 && java.util.stream.IntStream.range(0, 15).noneMatch(i -> a.getStack(i).isEmpty()) && a.sobra.size() == 15, "sobraram " + a.sobra.size());
		// salvar antes de devolver também não perde
		NbtCompound d = new NbtCompound();
		p.writeCustomDataToNbt(d);
		p.readCustomDataFromNbt(d);
		c.assertTrue(a.sobra.size() == 15 && a.devolver(p) == 15 && a.sobra.isEmpty(), "não devolveu");
		int tem = 0;
		for (int i = 0; i < 30; i++) tem += p.getInventory().count(Equipamentos.ARTEFATOS.get(i)) + a.count(Equipamentos.ARTEFATOS.get(i));
		c.assertTrue(tem == 30, "perdeu artefatos: " + tem);
		Bonus.contar(p);
		c.assertTrue(Niveis.de(p).artefatos.size() == 15, "valem " + Niveis.de(p).artefatos.size());
		c.complete();
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "doisLivro", tickLimit = 60)
	public void umLivroSo(TestContext c) {
		PlayerEntity p = jogador(c);
		c.assertTrue(Livro.entregar(p) && !Livro.entregar(p) && p.getInventory().count(Items.WRITTEN_BOOK) == 1, "livros: " + p.getInventory().count(Items.WRITTEN_BOOK));
		var t = Livro.pilha().get(DataComponentTypes.WRITTEN_BOOK_CONTENT);
		c.assertTrue(t != null && t.pages().size() > 60 && t.generation() == 2, "páginas");
		c.complete();
	}
}
