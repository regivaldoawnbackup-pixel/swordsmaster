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

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "armas", tickLimit = 5000)
	public void adagasEMartelos(TestContext c) {
		PlayerEntity p = jogador(c);
		VillagerEntity a = c.spawnEntity(EntityType.VILLAGER, new BlockPos(4, 1, 6));
		a.setAiDisabled(true);
		List<ArmaItem> l = Arsenal.ITENS.stream().filter(ArmaItem.class::isInstance).map(ArmaItem.class::cast).toList();
		c.assertTrue(l.size() == 64, "adagas e martelos: " + l.size());
		for (int k = 0; k < l.size(); k++) {
			ArmaItem x = l.get(k);
			boolean fim = k == l.size() - 1;
			LivingEntity[] e = {null};
			float[] v = {0};
			c.runAtTick(2 + k * 70, () -> {
				por(c, p);
				Mana.somar(p, 999);
				e[0] = alvo(c);
				p.setStackInHand(Hand.MAIN_HAND, new ItemStack(x));
				x.postHit(p.getMainHandStack(), e[0], p);
			});
			c.runAtTick(30 + k * 70, () -> {
				v[0] = e[0].getHealth();
				por(c, p);
				p.getMainHandStack().use(c.getWorld(), p, Hand.MAIN_HAND);
				p.setPosition(e[0].getPos().add(-1, 0, 0)); // o jogador de teste não anda sozinho
				c.assertTrue(x.falta(p) > 0, "sem recarga: " + x);
			});
			c.runAtTick(68 + k * 70, () -> {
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
			c.runAtTick(10 + k * 12, () -> {
				p.setSneaking(false);
				p.getMainHandStack().use(c.getWorld(), p, Hand.MAIN_HAND);
				c.assertTrue(p.getMainHandStack().getItem() == Trindade.ITENS.get((q + 1) % 3), "não trocou para a katana " + (q + 1) % 3);
			});
		}
		float[] v = {0};
		for (int k = 0; k < 3; k++) {
			int q = k;
			c.runAtTick(60 + k * 30, () -> {
				por(c, p);
				Mana.somar(p, 999);
				p.setStackInHand(Hand.MAIN_HAND, new ItemStack(Trindade.ITENS.get(q)));
				p.setSneaking(true);
				v[0] = e.getHealth();
				p.getMainHandStack().use(c.getWorld(), p, Hand.MAIN_HAND);
			});
		}
		// as três em 15 segundos soltam a dança
		c.runAtTick(330, () -> {
			c.assertTrue(e.getHealth() < v[0] - 100, "a dança não veio: " + (v[0] - e.getHealth()));
			c.complete();
		});
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "chefes", tickLimit = 16000)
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
			c.runAtTick(t, () -> {
				m[0] = c.spawnEntity(Monstros.TIPOS.get(n), new BlockPos(6, 1, 4));
				m[0].setAiDisabled(true);
				if (f) AjudaChefe.enfurecer(m[0]);
			});
			t += f ? 60 : 5;
			int total = n.equals("soberano_2") ? 6 : 3;
			for (int k = 0; k < total; k++) {
				int q = k;
				c.runAtTick(t, () -> {
					por(c, p);
					p.clearStatusEffects();
					p.setHealth(p.getMaxHealth());
					p.timeUntilRegen = 0;
					AjudaChefe.soltar(m[0], p, f, q);
				});
				for (int d = 5; d < 110; d += 3) c.runAtTick(t + d, () -> {
					if (p.getHealth() < p.getMaxHealth() || !p.getStatusEffects().isEmpty()) feriu[0] |= 1 << q;
					p.setHealth(p.getMaxHealth());
				});
				t += 112;
			}
			c.runAtTick(t, () -> {
				System.out.println("CHEFE " + n + (f ? " furioso" : "") + " acertou " + Integer.toBinaryString(feriu[0]));
				c.assertTrue(feriu[0] != 0, n + " não acerta ninguém");
				c.assertTrue(p.isAlive(), n + " matou o teste");
				c.getWorld().getEntitiesByClass(MobEntity.class, p.getBoundingBox().expand(60), x -> true).forEach(net.minecraft.entity.Entity::discard);
			});
			t += 5;
		}
		c.runAtTick(t, () -> {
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
		c.runAtTick(60, () -> {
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
		for (int n = 5; n > 3; n--) {
			p.setStackInHand(Hand.MAIN_HAND, new ItemStack(item("runa_saque_" + n)));
			p.getMainHandStack().use(c.getWorld(), p, Hand.MAIN_HAND);
			c.assertTrue(net.minecraft.enchantment.EnchantmentHelper.getLevel(pilhagem, s) == (n == 5 ? 3 : 4), "runa " + n);
		}
		p.setStackInHand(Hand.MAIN_HAND, new ItemStack(item("runa_saque_5")));
		p.getMainHandStack().use(c.getWorld(), p, Hand.MAIN_HAND);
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
		for (var e : Monstros.TIPOS.entrySet()) if (!Monstros.ESPECIES.get(e.getKey()).chefe() && !e.getKey().startsWith("pet_") && !List.of("soldado", "mercador").contains(e.getKey())) faltam.add(e.getKey());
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
		for (var par : List.of(new Object[]{net.minecraft.world.World.NETHER, List.of("cao_infernal", "fenix", "cavaleiro_fogo")}, new Object[]{net.minecraft.world.World.END, List.of("espectro", "vigia")})) {
			@SuppressWarnings("unchecked") var w = s.getWorld((net.minecraft.registry.RegistryKey<net.minecraft.world.World>) par[0]);
			BlockPos q = new BlockPos(3, 90, 3);
			w.getChunk(q);
			for (BlockPos b : BlockPos.iterate(1, 89, 1, 5, 94, 5)) w.setBlockState(b, (b.getY() == 89 ? net.minecraft.block.Blocks.NETHERRACK : net.minecraft.block.Blocks.AIR).getDefaultState());
			for (Object n : (List<?>) par[1]) c.assertTrue(Monstros.aceita((String) n, w, q), n + " não nasce em " + w.getRegistryKey().getValue());
		}
		c.complete();
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "limites", tickLimit = 40)
	public void limites(TestContext c) {
		PlayerEntity p = jogador(c);
		Ficha f = Niveis.de(p);
		f.dif = 0;
		for (int i = 0; i < 900; i++) Niveis.darXp(p, 1_000_000);
		c.assertTrue(f.nivel == 200, "nível máximo: " + f.nivel);
		for (Hab h : Hab.values()) f.melhorar(h, 99);
		for (Hab h : Hab.values()) c.assertTrue(f.hab(h) <= Hab.MAX, "limite de " + h);
		c.complete();
	}
}
