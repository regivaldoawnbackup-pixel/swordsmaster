package com.swordmasters.mundo;

import com.swordmasters.Agenda;
import com.swordmasters.Barra;
import com.swordmasters.Config;
import com.swordmasters.Elemento;
import com.swordmasters.SwordMasters;
import com.swordmasters.Titulo;
import com.swordmasters.Util;
import com.swordmasters.monstro.Elite;
import com.swordmasters.monstro.Guarda;
import com.swordmasters.monstro.Monstro;
import com.swordmasters.monstro.Monstros;
import com.swordmasters.nivel.Missoes;
import com.swordmasters.nivel.Niveis;
import com.swordmasters.rede.Golpes;
import com.swordmasters.vila.Caravaneiro;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.MapColor;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.entity.boss.ServerBossBar;
import net.minecraft.entity.passive.LlamaEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.Rarity;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.Difficulty;
import net.minecraft.world.GameRules;
import net.minecraft.world.Heightmap;
import net.minecraft.world.PersistentState;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;

/** O que acontece no mundo de tempos em tempos: Chuva de Meteoros, Eclipse e Caravana. Um de cada vez, só no mundo normal. */
public final class Eventos {
	public enum Tipo {
		METEOROS(3600, 13500, 19000, 0xFF9A4A, BossBar.Color.RED), ECLIPSE(4200, 1500, 7000, 0x8A5CFF, BossBar.Color.PURPLE), CARAVANA(6000, 1000, 6500, 0xE8C060, BossBar.Color.YELLOW);

		final int dura, de, ate, cor;
		final BossBar.Color barra;

		Tipo(int dura, int de, int ate, int cor, BossBar.Color barra) {
			this.dura = dura;
			this.de = de;
			this.ate = ate;
			this.cor = cor;
			this.barra = barra;
		}

		public String id() {
			return name().toLowerCase(java.util.Locale.ROOT);
		}

		boolean naHora(ServerWorld m) {
			long h = m.getTimeOfDay() % 24000;
			return h >= de && h <= ate;
		}
	}

	/** Servidor -> jogador: o sol está encoberto. */
	public record Sol(boolean encoberto) implements CustomPayload {
		public static final Id<Sol> ID = new Id<>(SwordMasters.id("eclipse"));
		public static final PacketCodec<RegistryByteBuf, Sol> CODEC = PacketCodec.ofStatic((b, v) -> b.writeBoolean(v.encoberto), b -> new Sol(b.readBoolean()));

		@Override
		public Id<? extends CustomPayload> getId() {
			return ID;
		}
	}

	private static final class Dados extends PersistentState {
		long proximo = -1;
		int qual = -1;

		static Dados ler(NbtCompound n, RegistryWrapper.WrapperLookup r) {
			Dados d = new Dados();
			d.proximo = n.getLong("proximo");
			d.qual = n.getInt("qual");
			return d;
		}

		@Override
		public NbtCompound writeNbt(NbtCompound n, RegistryWrapper.WrapperLookup r) {
			n.putLong("proximo", proximo);
			n.putInt("qual", qual);
			return n;
		}
	}

	private static final PersistentState.Type<Dados> TIPO = new PersistentState.Type<>(Dados::new, Dados::ler, null);
	private static final String ETIQUETA = "sm_evento";
	private static final List<String> SOMBRAS = List.of("samurai", "corvo", "viuva", "gargula", "espantalho", "cavaleiro_veneno", "necromante", "mariposa"), CHEFES = List.of("mestre", "hidra", "tita_areia"),
			SALTEADORES = List.of("samurai", "cavaleiro_fogo", "cavaleiro_veneno", "javali_runico");
	public static Block meteorito;
	public static Item ferro, ampulheta;

	private static Tipo atual;
	private static long comecou;
	private static ServerBossBar barra;
	private static boolean chefe, perigo;
	private static Caravaneiro dono;
	private static final List<LivingEntity> TROPA = new ArrayList<>();

	private Eventos() {}

	private static MutableText tr(String k, Object... a) {
		return Text.translatable("swordmasters." + k, a);
	}

	private static Dados dados(MinecraftServer s) {
		return s.getOverworld().getPersistentStateManager().getOrCreate(TIPO, "swordmasters_eventos");
	}

	public static Tipo atual() {
		return atual;
	}

	public static boolean emPerigo() {
		return perigo;
	}

	// ---------- registro ----------
	public static void registrar(List<net.minecraft.item.ItemConvertible> materiais) {
		PayloadTypeRegistry.playS2C().register(Sol.ID, Sol.CODEC);
		meteorito = Registry.register(Registries.BLOCK, SwordMasters.id("meteorito"), new Block(AbstractBlock.Settings.create().mapColor(MapColor.DARK_RED).strength(20, 1200).requiresTool().luminance(s -> 9).sounds(BlockSoundGroup.NETHERITE)));
		materiais.add(Registry.register(Registries.ITEM, SwordMasters.id("meteorito"), new BlockItem(meteorito, new Item.Settings().rarity(Rarity.RARE).fireproof())));
		ferro = Registry.register(Registries.ITEM, SwordMasters.id("ferro_celeste"), new Item(new Item.Settings().rarity(Rarity.EPIC).fireproof()));
		materiais.add(ferro);
		ampulheta = Registry.register(Registries.ITEM, SwordMasters.id("ampulheta_celeste"), new Ampulheta());
		materiais.add(ampulheta);
		// as lhamas da caravana não se montam nem guardam nada
		net.fabricmc.fabric.api.event.player.UseEntityCallback.EVENT.register((p, m, h, e, r) -> e instanceof LlamaEntity && !m.isClient && e.getCommandTags().contains(ETIQUETA) ? net.minecraft.util.ActionResult.FAIL : net.minecraft.util.ActionResult.PASS);
		// o que sobrou de um evento num mundo fechado não volta
		ServerEntityEvents.ENTITY_LOAD.register((e, m) -> {
			if (atual == null && e.getCommandTags().contains(ETIQUETA)) Agenda.depois(1, e::discard);
		});
	}

	/** Agachado escolhe o evento; em pé, chama. */
	private static final class Ampulheta extends Item {
		Ampulheta() {
			super(new Item.Settings().maxCount(16).rarity(Rarity.EPIC));
		}

		static Tipo qual(ItemStack s) {
			return Tipo.values()[Math.floorMod(s.getOrDefault(DataComponentTypes.CUSTOM_DATA, NbtComponent.DEFAULT).copyNbt().getInt("evento"), 3)];
		}

		@Override
		public TypedActionResult<ItemStack> use(World mundo, PlayerEntity p, Hand h) {
			ItemStack s = p.getStackInHand(h);
			if (!(mundo instanceof ServerWorld m)) return TypedActionResult.success(s, true);
			if (p.isSneaking()) {
				Tipo t = Tipo.values()[(qual(s).ordinal() + 1) % 3];
				NbtComponent.set(DataComponentTypes.CUSTOM_DATA, s, n -> n.putInt("evento", t.ordinal()));
				Util.som(m, "item.book.page_turn", p.getPos(), 1.2, 1);
				Barra.avisar(p, tr("ev.escolhido", tr("ev." + t.id())));
				return TypedActionResult.success(s, false);
			}
			String nao = recusa(m, qual(s));
			if (nao != null) {
				Barra.avisar(p, tr("ev.nao." + nao));
				return TypedActionResult.fail(s);
			}
			if (!comecar(m, qual(s), p)) {
				Barra.avisar(p, tr("ev.nao.lugar"));
				return TypedActionResult.fail(s);
			}
			s.decrementUnlessCreative(1, p);
			return TypedActionResult.success(s, false);
		}

		@Override
		public void appendTooltip(ItemStack s, TooltipContext c, List<Text> l, net.minecraft.item.tooltip.TooltipType t) {
			l.add(tr("ev.escolhido", tr("ev." + qual(s).id())).withColor(qual(s).cor));
			l.add(tr("ev.dica").formatted(Formatting.GRAY));
		}
	}

	private static String recusa(ServerWorld m, Tipo t) {
		if (m.getRegistryKey() != World.OVERWORLD) return "mundo";
		if (atual != null || LuaDeSangue.ativa(m)) return "ja";
		if (m.getDifficulty() == Difficulty.PEACEFUL && t != Tipo.CARAVANA) return "paz";
		return t.naHora(m) ? null : t == Tipo.METEOROS ? "noite" : "dia";
	}

	// ---------- começo e fim ----------
	public static boolean comecar(ServerWorld m, Tipo t, PlayerEntity quem) {
		if (atual != null) return false;
		atual = t;
		comecou = Agenda.agora();
		chefe = perigo = false;
		TROPA.clear();
		barra = new ServerBossBar(tr("ev." + t.id()).withColor(t.cor), t.barra, BossBar.Style.PROGRESS);
		if (t == Tipo.ECLIPSE) barra.setThickenFog(true);
		if (t == Tipo.CARAVANA) {
			ServerPlayerEntity p = quem instanceof ServerPlayerEntity s ? s : sorteado(m);
			if (p == null || !montar(m, p)) {
				atual = null;
				barra = null;
				return false;
			}
		}
		for (ServerPlayerEntity p : m.getPlayers()) {
			Titulo.mostrar(p, tr("ev." + t.id()).withColor(t.cor), tr("ev." + t.id() + ".sub").formatted(Formatting.GRAY), 3.5);
			Util.som(m, t == Tipo.CARAVANA ? "block.bell.use" : t == Tipo.ECLIPSE ? "entity.wither.spawn" : "entity.ghast.shoot", p.getPos(), t == Tipo.ECLIPSE ? 0.5 : 0.7, 1);
		}
		m.getServer().getPlayerManager().broadcast(tr("ev." + t.id() + ".chegou").withColor(t.cor), false);
		sol(m.getServer());
		return true;
	}

	public static void acabar(ServerWorld m, boolean premia) {
		Tipo t = atual;
		if (t == null) return;
		atual = null;
		if (barra != null) barra.clearPlayers();
		barra = null;
		List<Entity> l = new ArrayList<>();
		for (Entity e : m.iterateEntities()) if (e.getCommandTags().contains(ETIQUETA)) {
			// o chefe do eclipse só vai embora se ninguém estiver lutando com ele
			if (e instanceof Monstro x && x.sombra() && x.getHealth() < x.getMaxHealth()) e.removeCommandTag(ETIQUETA);
			else l.add(e);
		}
		for (Entity e : l) {
			Util.faisca(m, t == Tipo.CARAVANA ? Elemento.TERRA : Elemento.SOMBRA, e.getPos().add(0, 1, 0));
			e.discard();
		}
		TROPA.clear();
		dono = null;
		perigo = false;
		sol(m.getServer());
		if (!premia) return;
		for (ServerPlayerEntity p : m.getPlayers()) {
			if (t != Tipo.CARAVANA) p.getInventory().offerOrDrop(new ItemStack(item("moeda_alma"), 5));
			Missoes.anotar(p, "evento");
			Titulo.mostrar(p, tr("ev." + t.id() + ".fim").withColor(t.cor), tr(t == Tipo.CARAVANA ? "ev.adeus" : "ev.premio"), 2.5);
		}
	}

	private static Item item(String n) {
		return Registries.ITEM.get(SwordMasters.id(n));
	}

	private static void sol(MinecraftServer s) {
		for (ServerPlayerEntity p : s.getPlayerManager().getPlayerList()) sol(p);
	}

	public static void sol(ServerPlayerEntity p) {
		if (p.networkHandler != null && ServerPlayNetworking.canSend(p, Sol.ID)) ServerPlayNetworking.send(p, new Sol(atual == Tipo.ECLIPSE && p.getServerWorld().getRegistryKey() == World.OVERWORLD));
	}

	private static boolean naSuperficie(ServerPlayerEntity p) {
		return !p.isSpectator() && p.isAlive() && p.getServerWorld().getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, p.getBlockX(), p.getBlockZ()) <= p.getY() + 2;
	}

	private static ServerPlayerEntity sorteado(ServerWorld m) {
		List<ServerPlayerEntity> l = m.getPlayers(Eventos::naSuperficie);
		return l.isEmpty() ? null : l.get(m.random.nextInt(l.size()));
	}

	/** Um lugar de chão firme e a céu aberto, entre r1 e r2 blocos. */
	private static BlockPos lugar(ServerWorld m, Vec3d c, double r1, double r2, int tenta) {
		Random r = m.random;
		for (int i = 0; i < tenta; i++) {
			double g = r.nextDouble() * Math.PI * 2, d = r1 + r.nextDouble() * (r2 - r1);
			int x = (int) Math.floor(c.x + Math.cos(g) * d), z = (int) Math.floor(c.z + Math.sin(g) * d);
			if (!m.isChunkLoaded(x >> 4, z >> 4)) continue;
			BlockPos q = new BlockPos(x, m.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z), z);
			BlockState b = m.getBlockState(q.down());
			if (Math.abs(q.getY() - c.y) <= 14 && b.getFluidState().isEmpty() && b.isSideSolidFullSquare(m, q.down(), Direction.UP)) return q;
		}
		return null;
	}

	// ---------- a cada segundo ----------
	public static void passar(MinecraftServer s) {
		ServerWorld m = s.getOverworld();
		long tick = Agenda.agora();
		if (atual == null) {
			agenda(s, m);
			return;
		}
		long foi = tick - comecou;
		for (ServerPlayerEntity p : s.getPlayerManager().getPlayerList()) {
			boolean ve = p.getServerWorld() == m && (atual != Tipo.CARAVANA || dono != null && dono.squaredDistanceTo(p) < 96 * 96);
			if (ve) barra.addPlayer(p);
			else barra.removePlayer(p);
		}
		barra.setPercent(Math.clamp(1 - (float) foi / atual.dura, 0, 1));
		if (tick % 200 < 20) sol(s);
		boolean noite = m.getTimeOfDay() % 24000 >= 13000;
		if (foi > atual.dura || atual == Tipo.METEOROS && !noite || atual == Tipo.ECLIPSE && noite || m.getDifficulty() == Difficulty.PEACEFUL && atual != Tipo.CARAVANA) {
			acabar(m, foi > atual.dura / 2);
			return;
		}
		switch (atual) {
			case METEOROS -> chover(m, foi);
			case ECLIPSE -> escurecer(m, foi);
			case CARAVANA -> cuidarDaCaravana(m);
		}
	}

	private static void agenda(MinecraftServer s, ServerWorld m) {
		float q = Config.de("eventos");
		if (q == 0) return;
		Dados d = dados(s);
		long dia = m.getTimeOfDay() / 24000;
		if (d.qual < 0 || d.proximo - dia > 12) sortear(m, d);
		Tipo t = Tipo.values()[Math.floorMod(d.qual, 3)];
		if (dia < d.proximo || m.random.nextInt(20) != 0 || !t.naHora(m) || recusa(m, t) != null || sorteado(m) == null) return;
		if (t == Tipo.METEOROS && LuaDeSangue.faltam(m) == 0 && !LuaDeSangue.desligada(s)) return;
		if (comecar(m, t, null)) sortear(m, d);
	}

	private static void sortear(ServerWorld m, Dados d) {
		int antes = d.qual;
		do d.qual = m.random.nextInt(3); while (d.qual == antes);
		d.proximo = m.getTimeOfDay() / 24000 + Math.max(1, Math.round((2 + m.random.nextInt(3)) / Config.de("eventos")));
		d.markDirty();
	}

	// ---------- meteoros ----------
	private static void chover(ServerWorld m, long foi) {
		for (ServerPlayerEntity p : m.getPlayers(q -> !q.isSpectator())) {
			// riscos no céu
			for (int i = 0; i < 2; i++) {
				Vec3d o = p.getPos().add(m.random.nextGaussian() * 60, 55 + m.random.nextInt(25), m.random.nextGaussian() * 60);
				for (int k = 0; k < 10; k++) m.spawnParticles(p, net.minecraft.particle.ParticleTypes.END_ROD, true, o.x - k * 1.4, o.y - k * 0.8, o.z + k * 0.5, 1, 0, 0, 0, 0);
			}
			if (naSuperficie(p) && foi > 100 && m.random.nextInt(7) == 0) {
				BlockPos q = lugar(m, p.getPos(), 14, 44, 10);
				if (q != null) cair(m, q);
			}
		}
	}

	/** Só pousa em terreno natural: nada do que alguém construiu é mexido. */
	public static boolean natural(ServerWorld m, BlockPos o) {
		for (BlockPos q : BlockPos.iterate(o.add(-5, -3, -5), o.add(5, 5, 5))) {
			BlockState b = m.getBlockState(q);
			if (b.isAir() || b.isReplaceable() || !b.getFluidState().isEmpty()) continue;
			if (b.isIn(BlockTags.DIRT) || b.isIn(BlockTags.SAND) || b.isIn(BlockTags.BASE_STONE_OVERWORLD) || b.isIn(BlockTags.LOGS) || b.isIn(BlockTags.LEAVES) || b.isIn(BlockTags.SNOW) || b.isIn(BlockTags.TERRACOTTA) || b.isIn(BlockTags.FLOWERS) || b.isIn(BlockTags.ICE)
					|| b.isIn(BlockTags.OVERWORLD_CARVER_REPLACEABLES) || b.isOf(Blocks.GRAVEL) || b.isOf(meteorito) || b.isOf(Blocks.BLACKSTONE) || b.isOf(Blocks.MAGMA_BLOCK) || b.isOf(Blocks.CACTUS)) continue;
			return false;
		}
		return true;
	}

	public static void cair(ServerWorld m, BlockPos q) {
		Vec3d c = Vec3d.ofBottomCenter(q);
		Golpes.livre(m, "meteoro", Elemento.FOGO, c, Vec3d.ZERO, 3.5, 34, 10);
		Agenda.depois(10, () -> Util.som(m, "entity.ghast.shoot", c.add(0, 10, 0), 0.5, 3));
		Agenda.depois(34, () -> {
			Util.explosao(m, c);
			Util.som(m, "entity.generic.explode", c, 0.7, 4);
			for (LivingEntity e : m.getEntitiesByClass(LivingEntity.class, new net.minecraft.util.math.Box(c, c).expand(4), e -> e.isAlive() && e.squaredDistanceTo(c) < 14)) {
				e.damage(m.getDamageSources().explosion(null, null), 8);
				Util.empurrarDe(e, c, 0.8, 0.4);
			}
			if (!m.getGameRules().getBoolean(GameRules.DO_MOB_GRIEFING) || !natural(m, q)) {
				Block.dropStack(m, q, new ItemStack(ferro));
				return;
			}
			Random r = m.random;
			for (BlockPos x : BlockPos.iterate(q.add(-3, -2, -3), q.add(3, 0, 3))) {
				double d = Math.sqrt(x.getSquaredDistance(q.down()));
				BlockState b = m.getBlockState(x);
				if (d > 3.1 || b.isAir() && x.getY() >= q.getY() || !b.getFluidState().isEmpty()) continue;
				if (x.getY() == q.getY() - 1 && d < 2 || x.getY() >= q.getY()) m.setBlockState(x, Blocks.AIR.getDefaultState());
				else if (r.nextFloat() < 1.25 - d * 0.3) m.setBlockState(x, (r.nextInt(4) == 0 ? Blocks.MAGMA_BLOCK : r.nextInt(3) == 0 ? Blocks.COBBLED_DEEPSLATE : Blocks.BLACKSTONE).getDefaultState());
			}
			m.setBlockState(q.down(2), meteorito.getDefaultState());
			m.setBlockState(q.down(), meteorito.getDefaultState());
			if (r.nextInt(3) == 0) m.setBlockState(q.down(2).offset(Direction.Type.HORIZONTAL.random(r)), meteorito.getDefaultState());
			m.spawnParticles(net.minecraft.particle.ParticleTypes.CAMPFIRE_SIGNAL_SMOKE, c.x, c.y, c.z, 12, 0.6, 0.3, 0.6, 0.02);
		});
	}

	// ---------- eclipse ----------
	private static <T extends LivingEntity> T por(ServerWorld m, T e, BlockPos q) {
		e.refreshPositionAndAngles(q.getX() + 0.5, q.getY(), q.getZ() + 0.5, m.random.nextFloat() * 360, 0);
		e.addCommandTag(ETIQUETA);
		m.spawnEntity(e);
		return e;
	}

	private static void escurecer(ServerWorld m, long foi) {
		if (foi % 200 < 20) for (ServerPlayerEntity p : m.getPlayers(q -> naSuperficie(q) && !q.isCreative())) {
			int ja = m.getEntitiesByClass(Monstro.class, p.getBoundingBox().expand(48), e -> e.getCommandTags().contains(ETIQUETA)).size();
			for (int i = 0; i < Math.min(3, 8 - ja); i++) {
				BlockPos q = lugar(m, p.getPos(), 16, 28, 8);
				if (q == null) continue;
				Monstro e = Monstros.TIPOS.get(SOMBRAS.get(m.random.nextInt(SOMBRAS.size()))).create(m);
				if (e == null) continue;
				if (m.random.nextInt(9) == 0) Elite.tornar(e, Niveis.de(p).nivel >= 60 ? 2 : 1, m.random);
				por(m, e, q).setTarget(p);
				Util.faisca(m, Elemento.SOMBRA, e.getPos().add(0, 1, 0));
			}
		}
		if (chefe || foi < 1200) return;
		ServerPlayerEntity p = sorteado(m);
		BlockPos q = p == null ? null : lugar(m, p.getPos(), 14, 24, 12);
		if (q == null) return;
		chefe = sombra(m, q, CHEFES.get(m.random.nextInt(CHEFES.size()))) != null;
	}

	/** A sombra de um chefe: metade da vida, sem selo, sem recorde e com prêmio próprio. */
	public static Monstro sombra(ServerWorld m, BlockPos q, String qual) {
		Monstro e = Monstros.TIPOS.get(qual).create(m);
		if (e == null) return null;
		e.tornarSombra();
		por(m, e, q);
		Titulo.perto(m, e.getPos(), 96, tr("ev.sombra", e.getType().getName()).withColor(Tipo.ECLIPSE.cor), tr("ev.sombra.sub").formatted(Formatting.GRAY), 3);
		m.playSound(null, q, com.swordmasters.Sons.de("chefe_surge"), net.minecraft.sound.SoundCategory.HOSTILE, 3, 0.7f);
		Util.onda(m, Elemento.SOMBRA, e.getPos(), 9);
		return e;
	}

	// ---------- caravana ----------
	private static boolean montar(ServerWorld m, ServerPlayerEntity p) {
		BlockPos q = lugar(m, p.getPos(), 14, 26, 30);
		if (q == null || !(Monstros.TIPOS.get("caravaneiro").create(m) instanceof Caravaneiro e)) return false;
		dono = por(m, e, q);
		Vec3d c = dono.getPos();
		for (int i = 0; i < 2; i++) {
			BlockPos x = lugar(m, c, 2, 4, 12);
			LlamaEntity l = x == null ? null : EntityType.LLAMA.create(m);
			if (l == null) continue;
			l.setTame(true);
			l.setBreedingAge(0);
			l.setHasChest(true);
			l.equipBodyArmor(new ItemStack(i == 0 ? Items.ORANGE_CARPET : Items.CYAN_CARPET));
			l.setInvulnerable(true);
			por(m, l, x);
		}
		for (int i = 0; i < 2; i++) {
			BlockPos x = lugar(m, c, 3, 5, 12);
			if (x == null || !(Monstros.TIPOS.get("guarda_vila").create(m) instanceof Guarda g)) continue;
			por(m, g, x).postar(x);
		}
		// metade das vezes, os salteadores chegam junto
		perigo = m.random.nextBoolean() && m.getDifficulty() != Difficulty.PEACEFUL;
		if (perigo) assaltar(m, c, Niveis.de(p).nivel);
		p.sendMessage(tr("ev.caravana.onde", (int) Math.sqrt(p.squaredDistanceTo(c)), tr("fd." + Direction.getFacing(c.x - p.getX(), 0, c.z - p.getZ()).getName())).withColor(Tipo.CARAVANA.cor), false);
		return true;
	}

	/** Para os testes e para a caravana azarada. */
	public static void assaltar(ServerWorld m, Vec3d c, int nivel) {
		perigo = true;
		for (int i = 0; i < 5; i++) {
			BlockPos x = lugar(m, c, 7, 12, 12);
			Monstro e = x == null ? null : Monstros.TIPOS.get(SALTEADORES.get(m.random.nextInt(SALTEADORES.size()))).create(m);
			if (e == null) continue;
			if (i == 0) Elite.tornar(e, nivel >= 60 ? 2 : 1, m.random);
			por(m, e, x).atacarVila();
			TROPA.add(e);
		}
	}

	private static void cuidarDaCaravana(ServerWorld m) {
		if (dono == null || dono.isRemoved()) {
			acabar(m, false);
			return;
		}
		if (!perigo) return;
		TROPA.removeIf(e -> !Util.vale(e));
		if (!TROPA.isEmpty()) return;
		perigo = false;
		dono.agradecer();
		Util.som(m, "+vitoria", dono.getPos(), 1.2, 1.5);
		for (ServerPlayerEntity p : m.getPlayers(q -> q.squaredDistanceTo(dono) < 64 * 64 && !q.isSpectator())) {
			p.getInventory().offerOrDrop(new ItemStack(item("moeda_alma"), 6));
			Niveis.darXp(p, 120 + Niveis.de(p).nivel * 10);
			Titulo.mostrar(p, tr("ev.salvou").formatted(Formatting.GOLD), tr("ev.salvou.sub").formatted(Formatting.GREEN), 3);
		}
	}

	public static Caravaneiro caravaneiro() {
		return dono;
	}

	public static void limpar() {
		atual = null;
		barra = null;
		dono = null;
		chefe = perigo = false;
		TROPA.clear();
	}
}
