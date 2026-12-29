package com.swordmasters.teste;

import com.swordmasters.Combate;
import com.swordmasters.Elemento;
import com.swordmasters.EspadaItem;
import com.swordmasters.SwordMasters;
import com.swordmasters.equipamento.Bonus;
import com.swordmasters.equipamento.Equipamentos;
import com.swordmasters.fusao.FusaoScreenHandler;
import com.swordmasters.monstro.Monstro;
import com.swordmasters.monstro.Monstros;
import com.swordmasters.nivel.Ficha;
import com.swordmasters.nivel.Hab;
import com.swordmasters.nivel.Missoes;
import com.swordmasters.nivel.Niveis;
import com.swordmasters.rede.Rede;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Block;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.recipe.RecipeEntry;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.screen.ScreenHandlerContext;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.GameMode;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class TesteEspadas implements FabricGameTest {
	private static Item item(String nome) {
		Identifier id = SwordMasters.id(nome);
		if (!Registries.ITEM.containsId(id)) throw new IllegalStateException("item ausente: " + nome);
		return Registries.ITEM.get(id);
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
	public void dadosCarregam(TestContext c) {
		ServerWorld m = c.getWorld();
		c.assertTrue(SwordMasters.ESPADAS.size() == 657, "espadas: " + SwordMasters.ESPADAS.size());
		Set<Item> fabricaveis = new HashSet<>();
		int receitas = 0;
		for (RecipeEntry<?> r : m.getRecipeManager().values()) {
			if (!r.id().getNamespace().equals("swordmasters")) continue;
			receitas++;
			fabricaveis.add(r.value().getResult(m.getRegistryManager()).getItem());
		}
		c.assertTrue(receitas == RECEITAS, "receitas: " + receitas);
		for (EspadaItem e : SwordMasters.ESPADAS) c.assertTrue(fabricaveis.contains(e) || e.par == Elemento.TRINDADE, "sem receita: " + e);
		for (String t : List.of("terra", "vento", "agua", "veneno", "gelo", "fogo", "raio", "sangue", "luz", "sombra", "astral", "vazio", "caos")) {
			c.assertTrue(m.getRegistryManager().get(RegistryKeys.PLACED_FEATURE).containsId(SwordMasters.id("veio_" + t)), "veio ausente: " + t);
			Block b = Registries.BLOCK.get(SwordMasters.id("minerio_" + t));
			var pos = c.getAbsolutePos(new BlockPos(1, 1, 1));
			var drops = Block.getDroppedStacks(b.getDefaultState(), m, pos, null, null, new ItemStack(Items.NETHERITE_PICKAXE));
			c.assertTrue(drops.size() == 1 && com.swordmasters.raridade.Infusao.pedra(drops.get(0)) instanceof com.swordmasters.raridade.Infusao.Pedra q && q.elemento().id().equals(t), "drop errado: " + t + " " + drops);
		}
		for (String nome : new String[]{"primeira", "todas"})
			c.assertTrue(m.getServer().getAdvancementLoader().get(SwordMasters.id(nome)) != null, "conquista ausente: " + nome);
		for (String s : SONS) c.assertTrue(Registries.SOUND_EVENT.containsId(Identifier.ofVanilla(s)), "som ausente: " + s);
		c.complete();
	}

	private static final int RECEITAS = 2456;
	private static final String[] SONS = {"block.beacon.activate", "block.fire.extinguish", "block.glass.break", "block.portal.travel", "block.respawn_anchor.deplete", "entity.blaze.shoot", "entity.ender_dragon.flap", "entity.ender_dragon.growl", "entity.enderman.teleport", "entity.experience_orb.pickup", "entity.firework_rocket.large_blast", "entity.firework_rocket.twinkle", "entity.generic.explode", "entity.lightning_bolt.thunder", "entity.player.levelup", "entity.player.splash.high_speed", "entity.ravager.roar", "entity.shulker.shoot", "entity.warden.sonic_boom", "entity.wither.shoot", "entity.wither.spawn", "item.totem.use"};

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
	public void bancadaDeFusao(TestContext c) {
		PlayerEntity p = c.createMockPlayer(GameMode.SURVIVAL);
		BlockPos pos = c.getAbsolutePos(new BlockPos(2, 2, 2));
		var tela = new FusaoScreenHandler(1, p.getInventory(), ScreenHandlerContext.create(c.getWorld(), pos));
		ItemStack velha = new ItemStack(item("espada_fogo"));
		velha.addEnchantment(c.getWorld().getRegistryManager().get(RegistryKeys.ENCHANTMENT).getEntry(Enchantments.SHARPNESS).orElseThrow(), 5);
		velha.setDamage(100);
		tela.getSlot(1).setStack(new ItemStack(item("fusao_fogo_agua"), 2));
		tela.getSlot(2).setStack(velha);
		tela.getSlot(3).setStack(new ItemStack(Items.NETHERITE_INGOT));
		ItemStack nova = tela.getSlot(0).getStack().copy();
		c.assertTrue(nova.isOf(item("espada_fogo_2_agua")), "fusão errada: " + nova);
		c.assertTrue(nova.hasEnchantments() && nova.getDamage() == 100, "perdeu encantamento ou desgaste");
		c.assertTrue(nova.getMaxDamage() == 7280, "durabilidade errada: " + nova.getMaxDamage());
		tela.onSlotClick(0, 0, SlotActionType.QUICK_MOVE, p);
		c.assertTrue(p.getInventory().contains(new ItemStack(item("fusao_fogo_agua"))) == false, "devolveu material");
		c.assertTrue(p.getInventory().containsAny(s -> s.isOf(item("espada_fogo_2_agua"))), "espada não chegou");
		c.assertTrue(tela.getSlot(1).getStack().getCount() == 1 && tela.getSlot(2).getStack().isEmpty() && tela.getSlot(0).getStack().isEmpty(), "grade errada depois da fusão");
		c.complete();
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
	public void niveisEHabilidades(TestContext c) {
		PlayerEntity p = c.createMockPlayer(GameMode.SURVIVAL);
		Ficha f = Niveis.de(p);
		Niveis.darXp(p, 60 + 80 + 5);
		c.assertTrue(f.nivel == 3 && f.xp == 5 && f.pontos() == 3, "nível errado: " + f.nivel + " " + f.xp);
		Rede.agir(p, new Rede.AcaoPayload("melhorar", Hab.MANA.ordinal(), 4));
		c.assertTrue(f.gastos() == 0, "gastou pontos que não tem");
		Rede.agir(p, new Rede.AcaoPayload("melhorar", Hab.MANA.ordinal(), 2));
		Rede.agir(p, new Rede.AcaoPayload("melhorar", 99, 1));
		c.assertTrue(f.manaMax() == 140 && f.pontos() == 1, "mana errada: " + f.manaMax());
		Ficha copia = Ficha.ler(f.gravar());
		c.assertTrue(copia.nivel == 3 && copia.hab(Hab.MANA) == 2, "não guardou a ficha");
		Rede.agir(p, new Rede.AcaoPayload("redistribuir", 0, 0));
		c.assertTrue(f.pontos() == 3, "não devolveu os pontos");
		f.nivel = 50;
		f.melhorar(Hab.VIDA, 5);
		f.melhorar(Hab.FORCA, 10);
		Niveis.aplicarCorpo(p);
		c.assertTrue(p.getMaxHealth() == 40, "vida errada: " + p.getMaxHealth());
		var z = c.spawnEntity(EntityType.IRON_GOLEM, new BlockPos(4, 2, 4));
		z.damage(p.getDamageSources().playerAttack(p), 10);
		c.assertTrue(Math.abs(z.getMaxHealth() - z.getHealth() - 18) < 0.01, "força errada: " + z.getHealth());
		int xp = f.xp;
		var v = c.spawnEntity(EntityType.HUSK, new BlockPos(2, 2, 2));
		v.damage(p.getDamageSources().playerAttack(p), 500);
		c.assertTrue(f.xp == xp + 17, "XP do husk errado: " + (f.xp - xp));
		p.giveItemStack(new ItemStack(item("gema_terra")));
		Missoes.conferir(p);
		c.assertTrue(f.feitas.contains("gema") && p.getInventory().containsAny(s -> s.isOf(item("moeda_alma"))), "missão não entregou");
		for (var m : Missoes.TODAS) for (var q : m.premios()) if (m.pronta()) c.assertTrue(!q.pilha().isEmpty(), "prêmio inexistente: " + q.item());
		c.complete();
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
	public void armadurasEArtefatos(TestContext c) {
		PlayerEntity p = c.createMockPlayer(GameMode.SURVIVAL);
		Ficha f = Niveis.de(p);
		c.assertTrue(Equipamentos.ARMADURAS.size() == 328 && Equipamentos.FERRAMENTAS.size() == 60 && Equipamentos.ARTEFATOS.size() == 72, "faltam itens");
		String[] lugar = {"botas", "calcas", "peitoral", "elmo"};
		for (int i = 0; i < 4; i++) {
			ItemStack s = new ItemStack(item(lugar[i] + "_terra_3"));
			s.set(Equipamentos.PAR, "agua");
			p.getInventory().armor.set(i, s);
		}
		Bonus.contar(p);
		// 4 x 3,0 + conjunto 8,0 da Terra, e o conjunto da Água pela metade (2,5)
		c.assertTrue(f.conjunto == 3 && Math.abs(f.bonus("defesa") - 22.5f) < 0.01, "defesa errada: " + f.bonus("defesa"));
		c.assertTrue(f.bonus("queda") == 80 && f.bonus("mana") == 20 && f.manaMax() == 120, "conjunto errado: " + f.bonus);
		p.giveItemStack(new ItemStack(item("art_ferrao_magma")));
		p.giveItemStack(new ItemStack(item("art_ferrao_magma")));
		Bonus.contar(p);
		c.assertTrue(f.bonus("dano") == 5 && f.artefatos.size() == 1, "artefato errado: " + f.bonus("dano"));
		for (String k : f.artefatos) c.assertTrue(Bonus.ARTEFATOS.containsKey(k), k);
		BlockPos pos = c.getAbsolutePos(new BlockPos(2, 2, 2));
		var tela = new FusaoScreenHandler(1, p.getInventory(), ScreenHandlerContext.create(c.getWorld(), pos));
		tela.getSlot(1).setStack(new ItemStack(item("fusao_fogo_agua")));
		tela.getSlot(2).setStack(new ItemStack(item("peitoral_fogo")));
		tela.getSlot(3).setStack(new ItemStack(Items.NETHERITE_INGOT));
		ItemStack r = tela.getSlot(0).getStack();
		c.assertTrue(r.isOf(item("peitoral_fogo_2")) && "agua".equals(r.get(Equipamentos.PAR)), "armadura não guardou a fusão: " + r);
		c.complete();
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, tickLimit = 100)
	public void ferramentaCavaEmArea(TestContext c) {
		PlayerEntity p = c.createMockPlayer(GameMode.SURVIVAL);
		p.setPosition(c.getAbsolutePos(new BlockPos(3, 2, 0)).toBottomCenterPos());
		p.setYaw(0);
		p.setPitch(0);
		for (int x = 2; x <= 4; x++) for (int y = 2; y <= 4; y++) c.setBlockState(new BlockPos(x, y, 3), net.minecraft.block.Blocks.STONE.getDefaultState());
		ItemStack s = new ItemStack(item("picareta_terra"));
		p.setStackInHand(Hand.MAIN_HAND, s);
		BlockPos meio = c.getAbsolutePos(new BlockPos(3, 3, 3));
		var antes = c.getWorld().getBlockState(meio);
		c.getWorld().breakBlock(meio, false, p);
		net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents.AFTER.invoker().afterBlockBreak(c.getWorld(), p, meio, antes, null);
		for (int x = 2; x <= 4; x++) for (int y = 2; y <= 4; y++) c.expectBlock(net.minecraft.block.Blocks.AIR, new BlockPos(x, y, 3));
		c.assertTrue(s.getDamage() == 8, "desgaste errado: " + s.getDamage());
		c.complete();
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "monstros", tickLimit = 200)
	public void monstrosNascemEMorrem(TestContext c) {
		c.assertTrue(Monstros.TIPOS.size() == 77, "monstros: " + Monstros.TIPOS.size());
		PlayerEntity p = c.createMockPlayer(GameMode.SURVIVAL);
		Niveis.de(p).dif = 0; // Tranquila: a vida não cresce com o nível
		for (var e : Monstros.TIPOS.entrySet()) {
			if (e.getKey().equals("soldado") || e.getKey().equals("guarda_vila") || e.getKey().equals("mercador") || e.getKey().equals("caravaneiro") || e.getKey().equals("iris") || e.getKey().startsWith("tita_parte") || e.getKey().equals("tita_eras") || e.getKey().startsWith("montaria_") || e.getKey().startsWith("pet_")) continue; // jogadores não ferem o soldado
			Monstro m = c.spawnEntity(e.getValue(), new BlockPos(3, 2, 3));
			m.setAiDisabled(true);
			var especie = Monstros.ESPECIES.get(e.getKey());
			c.assertTrue(m.getHealth() == especie.vidaNoJogo(), "vida de " + e.getKey() + ": " + m.getHealth());
			m.damage(p.getDamageSources().playerAttack(p), 20);
			float tirou = m.getMaxHealth() - m.getHealth();
			// nos chefes o ritmo de dano entra na conta; veja o TesteEquilibrio
			c.assertTrue(especie.chefe() ? tirou > 0 && tirou < 40 : Math.abs(tirou - 20) < 0.01, "dano em " + e.getKey() + ": " + tirou);
			for (var s : especie.saque()) for (String i : s.itens()) item(i);
			m.timeUntilRegen = 0;
			m.damage(p.getDamageSources().playerAttack(p), 1_000_000);
			c.assertTrue(m.isDead(), "não morreu: " + e.getKey());
			c.assertTrue(e.getKey().equals("soberano") || Niveis.de(p).nivel > 1, "não deu XP");
		}
		for (var a : Bonus.ARTEFATOS.values()) for (String m : a.mobs()) c.assertTrue(Registries.ENTITY_TYPE.containsId(Identifier.of(m)) || m.contains("conde") || m.startsWith("minecraft:"), "monstro inexistente: " + m);
		com.swordmasters.teste.Passo.em(c, 120, () -> {
			var forma = c.getWorld().getEntitiesByType(Monstros.TIPOS.get("soberano_2"), new net.minecraft.util.math.Box(c.getAbsolutePos(new BlockPos(3, 2, 3))).expand(5), x -> x.isAlive());
			c.assertTrue(!forma.isEmpty(), "o Soberano não voltou na segunda forma");
			forma.forEach(net.minecraft.entity.Entity::discard);
			c.complete();
		});
	}

	private interface Acao { void fazer(PlayerEntity p, ItemStack s, LivingEntity alvo); }

	/** Prepara jogador e alvo, age e confere 130 ticks depois. */
	private void ensaio(TestContext c, String espada, boolean deveFerir, Acao acao) {
		PlayerEntity p = c.createMockPlayer(GameMode.SURVIVAL);
		p.setPosition(c.getAbsolutePos(new BlockPos(2, 1, 4)).toBottomCenterPos());
		p.setYaw(-90);
		p.setPitch(10);
		LivingEntity alvo = c.spawnEntity(EntityType.HUSK, new BlockPos(4, 1, 4));
		VillagerEntity aldeao = c.spawnEntity(EntityType.VILLAGER, new BlockPos(2, 1, 6));
		alvo.getAttributeInstance(net.minecraft.entity.attribute.EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(1000);
		alvo.getAttributeInstance(net.minecraft.entity.attribute.EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE).setBaseValue(1);
		alvo.setHealth(1000);
		((net.minecraft.entity.mob.MobEntity) alvo).setAiDisabled(true);
		aldeao.setAiDisabled(true);
		ItemStack s = new ItemStack(item(espada));
		p.setStackInHand(Hand.MAIN_HAND, s);
		acao.fazer(p, s, alvo);
		com.swordmasters.teste.Passo.em(c, 130, () -> {
			c.assertTrue(!deveFerir || alvo.getHealth() < 1000, espada + " não feriu");
			c.assertTrue(aldeao.isAlive() && aldeao.getHealth() == aldeao.getMaxHealth(), espada + " feriu aldeão");
			c.complete();
		});
	}

	private void usar(TestContext c, Elemento e, boolean ehSuper) {
		boolean fere = !(ehSuper ? e == Elemento.SANGUE : e == Elemento.SOMBRA);
		ensaio(c, "espada_" + e.id() + "_5", fere, (p, s, alvo) -> {
			p.setSneaking(ehSuper);
			double x = p.getX();
			s.use(c.getWorld(), p, Hand.MAIN_HAND);
			if (p.isUsingItem()) p.stopUsingItem(); // o tridente: um toque rápido
			c.assertTrue(Combate.falta(p, e, ehSuper) > 0, "sem recarga: " + e + (ehSuper ? " super" : ""));
			c.assertTrue(e != Elemento.SOMBRA || ehSuper || p.getX() != x, "não teleportou");
		});
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "pFOGO", tickLimit = 200)
	public void poderFogo(TestContext c) {
		usar(c, Elemento.FOGO, false);
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "sFOGO", tickLimit = 200)
	public void superFogo(TestContext c) {
		usar(c, Elemento.FOGO, true);
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "gFOGO", tickLimit = 200)
	public void golpeFogo(TestContext c) {
		ensaio(c, "espada_fogo_5", true, (p, s, alvo) -> {
			for (int i = 0; i < 6; i++) com.swordmasters.teste.Passo.em(c, 1 + i * 12, () -> s.getItem().postHit(s, alvo, p));
		});
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "pGELO", tickLimit = 200)
	public void poderGelo(TestContext c) {
		usar(c, Elemento.GELO, false);
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "sGELO", tickLimit = 200)
	public void superGelo(TestContext c) {
		usar(c, Elemento.GELO, true);
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "gGELO", tickLimit = 200)
	public void golpeGelo(TestContext c) {
		ensaio(c, "espada_gelo_5", true, (p, s, alvo) -> {
			for (int i = 0; i < 6; i++) com.swordmasters.teste.Passo.em(c, 1 + i * 12, () -> s.getItem().postHit(s, alvo, p));
		});
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "pRAIO", tickLimit = 200)
	public void poderRaio(TestContext c) {
		usar(c, Elemento.RAIO, false);
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "sRAIO", tickLimit = 200)
	public void superRaio(TestContext c) {
		usar(c, Elemento.RAIO, true);
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "gRAIO", tickLimit = 200)
	public void golpeRaio(TestContext c) {
		ensaio(c, "espada_raio_5", true, (p, s, alvo) -> {
			for (int i = 0; i < 6; i++) com.swordmasters.teste.Passo.em(c, 1 + i * 12, () -> s.getItem().postHit(s, alvo, p));
		});
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "pVENENO", tickLimit = 200)
	public void poderVeneno(TestContext c) {
		usar(c, Elemento.VENENO, false);
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "sVENENO", tickLimit = 200)
	public void superVeneno(TestContext c) {
		usar(c, Elemento.VENENO, true);
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "gVENENO", tickLimit = 200)
	public void golpeVeneno(TestContext c) {
		ensaio(c, "espada_veneno_5", true, (p, s, alvo) -> {
			for (int i = 0; i < 6; i++) com.swordmasters.teste.Passo.em(c, 1 + i * 12, () -> s.getItem().postHit(s, alvo, p));
		});
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "pVENTO", tickLimit = 200)
	public void poderVento(TestContext c) {
		usar(c, Elemento.VENTO, false);
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "sVENTO", tickLimit = 200)
	public void superVento(TestContext c) {
		usar(c, Elemento.VENTO, true);
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "gVENTO", tickLimit = 200)
	public void golpeVento(TestContext c) {
		ensaio(c, "espada_vento_5", true, (p, s, alvo) -> {
			for (int i = 0; i < 6; i++) com.swordmasters.teste.Passo.em(c, 1 + i * 12, () -> s.getItem().postHit(s, alvo, p));
		});
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "pTERRA", tickLimit = 200)
	public void poderTerra(TestContext c) {
		usar(c, Elemento.TERRA, false);
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "sTERRA", tickLimit = 200)
	public void superTerra(TestContext c) {
		usar(c, Elemento.TERRA, true);
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "gTERRA", tickLimit = 200)
	public void golpeTerra(TestContext c) {
		ensaio(c, "espada_terra_5", true, (p, s, alvo) -> {
			for (int i = 0; i < 6; i++) com.swordmasters.teste.Passo.em(c, 1 + i * 12, () -> s.getItem().postHit(s, alvo, p));
		});
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "pAGUA", tickLimit = 200)
	public void poderAgua(TestContext c) {
		usar(c, Elemento.AGUA, false);
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "sAGUA", tickLimit = 200)
	public void superAgua(TestContext c) {
		usar(c, Elemento.AGUA, true);
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "gAGUA", tickLimit = 200)
	public void golpeAgua(TestContext c) {
		ensaio(c, "espada_agua_5", true, (p, s, alvo) -> {
			for (int i = 0; i < 6; i++) com.swordmasters.teste.Passo.em(c, 1 + i * 12, () -> s.getItem().postHit(s, alvo, p));
		});
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "pSOMBRA", tickLimit = 200)
	public void poderSombra(TestContext c) {
		usar(c, Elemento.SOMBRA, false);
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "sSOMBRA", tickLimit = 200)
	public void superSombra(TestContext c) {
		usar(c, Elemento.SOMBRA, true);
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "gSOMBRA", tickLimit = 200)
	public void golpeSombra(TestContext c) {
		ensaio(c, "espada_sombra_5", true, (p, s, alvo) -> {
			for (int i = 0; i < 6; i++) com.swordmasters.teste.Passo.em(c, 1 + i * 12, () -> s.getItem().postHit(s, alvo, p));
		});
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "pLUZ", tickLimit = 200)
	public void poderLuz(TestContext c) {
		usar(c, Elemento.LUZ, false);
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "sLUZ", tickLimit = 200)
	public void superLuz(TestContext c) {
		usar(c, Elemento.LUZ, true);
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "gLUZ", tickLimit = 200)
	public void golpeLuz(TestContext c) {
		ensaio(c, "espada_luz_5", true, (p, s, alvo) -> {
			for (int i = 0; i < 6; i++) com.swordmasters.teste.Passo.em(c, 1 + i * 12, () -> s.getItem().postHit(s, alvo, p));
		});
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "pSANGUE", tickLimit = 200)
	public void poderSangue(TestContext c) {
		usar(c, Elemento.SANGUE, false);
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "sSANGUE", tickLimit = 200)
	public void superSangue(TestContext c) {
		usar(c, Elemento.SANGUE, true);
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "gSANGUE", tickLimit = 200)
	public void golpeSangue(TestContext c) {
		ensaio(c, "espada_sangue_5", true, (p, s, alvo) -> {
			for (int i = 0; i < 6; i++) com.swordmasters.teste.Passo.em(c, 1 + i * 12, () -> s.getItem().postHit(s, alvo, p));
		});
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "pASTRAL", tickLimit = 200)
	public void poderAstral(TestContext c) {
		usar(c, Elemento.ASTRAL, false);
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "sASTRAL", tickLimit = 200)
	public void superAstral(TestContext c) {
		usar(c, Elemento.ASTRAL, true);
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "gASTRAL", tickLimit = 200)
	public void golpeAstral(TestContext c) {
		ensaio(c, "espada_astral_5", true, (p, s, alvo) -> {
			for (int i = 0; i < 6; i++) com.swordmasters.teste.Passo.em(c, 1 + i * 12, () -> s.getItem().postHit(s, alvo, p));
		});
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "pVAZIO", tickLimit = 200)
	public void poderVazio(TestContext c) {
		usar(c, Elemento.VAZIO, false);
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "sVAZIO", tickLimit = 200)
	public void superVazio(TestContext c) {
		usar(c, Elemento.VAZIO, true);
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "gVAZIO", tickLimit = 200)
	public void golpeVazio(TestContext c) {
		ensaio(c, "espada_vazio_5", true, (p, s, alvo) -> {
			for (int i = 0; i < 6; i++) com.swordmasters.teste.Passo.em(c, 1 + i * 12, () -> s.getItem().postHit(s, alvo, p));
		});
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "pWITHER", tickLimit = 200)
	public void poderWither(TestContext c) {
		usar(c, Elemento.WITHER, false);
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "sWITHER", tickLimit = 200)
	public void superWither(TestContext c) {
		usar(c, Elemento.WITHER, true);
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "gWITHER", tickLimit = 200)
	public void golpeWither(TestContext c) {
		ensaio(c, "espada_wither_5", true, (p, s, alvo) -> {
			for (int i = 0; i < 6; i++) com.swordmasters.teste.Passo.em(c, 1 + i * 12, () -> s.getItem().postHit(s, alvo, p));
		});
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "pDRAGAO", tickLimit = 200)
	public void poderDragao(TestContext c) {
		usar(c, Elemento.DRAGAO, false);
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "sDRAGAO", tickLimit = 200)
	public void superDragao(TestContext c) {
		usar(c, Elemento.DRAGAO, true);
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "gDRAGAO", tickLimit = 200)
	public void golpeDragao(TestContext c) {
		ensaio(c, "espada_dragao_5", true, (p, s, alvo) -> {
			for (int i = 0; i < 6; i++) com.swordmasters.teste.Passo.em(c, 1 + i * 12, () -> s.getItem().postHit(s, alvo, p));
		});
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "pCAOS", tickLimit = 200)
	public void poderCaos(TestContext c) {
		usar(c, Elemento.CAOS, false);
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "sCAOS", tickLimit = 200)
	public void superCaos(TestContext c) {
		usar(c, Elemento.CAOS, true);
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "gCAOS", tickLimit = 200)
	public void golpeCaos(TestContext c) {
		ensaio(c, "espada_caos_5", true, (p, s, alvo) -> {
			for (int i = 0; i < 6; i++) com.swordmasters.teste.Passo.em(c, 1 + i * 12, () -> s.getItem().postHit(s, alvo, p));
		});
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "pSUPREMO", tickLimit = 200)
	public void poderSupremo(TestContext c) {
		usar(c, Elemento.SUPREMO, false);
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "sSUPREMO", tickLimit = 200)
	public void superSupremo(TestContext c) {
		usar(c, Elemento.SUPREMO, true);
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "gSUPREMO", tickLimit = 200)
	public void golpeSupremo(TestContext c) {
		ensaio(c, "espada_supremo_5", true, (p, s, alvo) -> {
			for (int i = 0; i < 6; i++) com.swordmasters.teste.Passo.em(c, 1 + i * 12, () -> s.getItem().postHit(s, alvo, p));
		});
	}
}
