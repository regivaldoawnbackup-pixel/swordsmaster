package com.swordmasters.mundo;

import com.swordmasters.Agenda;
import com.swordmasters.Barra;
import com.swordmasters.Elemento;
import com.swordmasters.SwordMasters;
import com.swordmasters.Titulo;
import com.swordmasters.Util;
import com.swordmasters.monstro.Monstros;
import com.swordmasters.nivel.Missoes;
import net.fabricmc.fabric.api.entity.event.v1.EntitySleepEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.Rarity;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.Difficulty;
import net.minecraft.world.Heightmap;
import net.minecraft.world.PersistentState;
import net.minecraft.world.World;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/** Lua de Sangue: algumas noites os monstros vêm mais fortes, valem o dobro de XP e, à meia-noite, chega o Conde Rubro. */
public final class LuaDeSangue {
	private static final float CHANCE_MOEDA = 0.45f, CHANCE_GEMA = 0.12f;
	private static final int INTERVALO = 10, POR_JOGADOR = 9, PREMIO = 8, COMECO = 13000, MEIO = 17500, AMANHECE = 23000;
	private static final String ETIQUETA = "sm_lua";
	private static final List<String> MONSTROS = List.of("minecraft:skeleton", "minecraft:spider", "cavaleiro_fogo", "cavaleiro_gelo", "cavaleiro_veneno", "samurai", "corvo", "viuva", "lobo_gelo");
	private static final List<String> GEMAS = List.of("sangue", "sombra", "raio", "luz");
	private static final Set<UUID> PRESENTES = new HashSet<>();
	public static Item orbe;
	private static boolean ligada;

	public record Ceu(boolean vermelho) implements CustomPayload {
		public static final Id<Ceu> ID = new Id<>(SwordMasters.id("lua"));
		public static final PacketCodec<RegistryByteBuf, Ceu> CODEC = PacketCodec.ofStatic((b, v) -> b.writeBoolean(v.vermelho), b -> new Ceu(b.readBoolean()));

		@Override
		public Id<? extends CustomPayload> getId() {
			return ID;
		}
	}

	private static final class Dados extends PersistentState {
		long inicio;
		/** Dia da próxima, sorteado de 1 a 10 dias depois da última; -1 se ainda não foi. */
		long proxima = -1;
		boolean on, conde, desligada;

		static Dados ler(NbtCompound n, RegistryWrapper.WrapperLookup r) {
			Dados d = new Dados();
			d.proxima = n.contains("proxima") ? n.getLong("proxima") : -1;
			d.inicio = n.getLong("inicio");
			d.on = n.getBoolean("on");
			d.conde = n.getBoolean("conde");
			d.desligada = n.getBoolean("desligada");
			return d;
		}

		@Override
		public NbtCompound writeNbt(NbtCompound n, RegistryWrapper.WrapperLookup r) {
			n.putLong("proxima", proxima);
			n.putLong("inicio", inicio);
			n.putBoolean("on", on);
			n.putBoolean("conde", conde);
			n.putBoolean("desligada", desligada);
			return n;
		}
	}

	private static final PersistentState.Type<Dados> TIPO = new PersistentState.Type<>(Dados::new, Dados::ler, null);

	private LuaDeSangue() {}

	private static Dados dados(MinecraftServer s) {
		return s.getOverworld().getPersistentStateManager().getOrCreate(TIPO, "swordmasters_lua");
	}

	public static void registrar() {
		PayloadTypeRegistry.playS2C().register(Ceu.ID, Ceu.CODEC);
		orbe = Registry.register(Registries.ITEM, SwordMasters.id("orbe_lunar"), new Item(new Item.Settings().rarity(Rarity.EPIC).maxCount(16)) {
			@Override
			public TypedActionResult<ItemStack> use(World m, PlayerEntity p, Hand h) {
				ItemStack s = p.getStackInHand(h);
				if (!(m instanceof ServerWorld w)) return TypedActionResult.success(s, true);
				String nao = recusa(w);
				if (nao != null) {
					Barra.avisar(p, Text.translatable("swordmasters.lua." + nao));
					return TypedActionResult.fail(s);
				}
				s.decrementUnlessCreative(1, p);
				long hora = w.getTimeOfDay() % 24000;
				if (hora < COMECO) w.setTimeOfDay(w.getTimeOfDay() - hora + COMECO);
				comecar(w);
				return TypedActionResult.success(s, false);
			}

			@Override
			public void appendTooltip(ItemStack s, TooltipContext c, List<Text> l, net.minecraft.item.tooltip.TooltipType t) {
				l.add(Text.translatable("swordmasters.lua.orbe").formatted(Formatting.GRAY));
			}
		});
		EntitySleepEvents.ALLOW_SLEEPING.register((p, pos) -> {
			if (p.getWorld().isClient() || !ativa(p.getWorld())) return null;
			Barra.avisar(p, Text.translatable("swordmasters.lua.sem_sono"));
			return PlayerEntity.SleepFailureReason.OTHER_PROBLEM;
		});
	}

	private static String recusa(ServerWorld w) {
		long h = w.getTimeOfDay() % 24000;
		if (w.getRegistryKey() != World.OVERWORLD) return "so_mundo";
		if (dados(w.getServer()).on) return "ja";
		if (dados(w.getServer()).desligada) return "desligada";
		if (w.getDifficulty() == Difficulty.PEACEFUL) return "paz";
		return h < COMECO - 1000 || h > MEIO ? "hora" : null;
	}

	public static boolean ativa(World m) {
		return ligada && m.getRegistryKey() == World.OVERWORLD;
	}

	public static float vida(Entity e) {
		return ligada && e.getCommandTags().contains(ETIQUETA) ? 1.3f : 1;
	}

	public static float dano(Entity e) {
		return ligada && e.getCommandTags().contains(ETIQUETA) ? 1.2f : 1;
	}

	public static int xp(World m) {
		return ativa(m) ? 2 : 1;
	}

	public static boolean desligada(MinecraftServer s) {
		return dados(s).desligada;
	}

	public static void trocar(MinecraftServer s) {
		Dados d = dados(s);
		d.desligada = !d.desligada;
		d.markDirty();
		if (d.desligada && d.on) acabar(s.getOverworld(), false);
	}

	private static void ceu(ServerPlayerEntity p) {
		if (p.networkHandler != null && ServerPlayNetworking.canSend(p, Ceu.ID)) ServerPlayNetworking.send(p, new Ceu(ativa(p.getWorld())));
	}

	private static void sortear(ServerWorld m, Dados d) {
		d.proxima = m.getTimeOfDay() / 24000 + 1 + m.random.nextInt(INTERVALO);
		d.markDirty();
	}

	public static void sortear(ServerWorld m) {
		sortear(m, dados(m.getServer()));
	}

	/** Em quantos dias vem a próxima; para os testes. */
	public static long faltam(ServerWorld m) {
		return dados(m.getServer()).proxima - m.getTimeOfDay() / 24000;
	}

	public static void comecar(ServerWorld m) {
		Dados d = dados(m.getServer());
		d.on = ligada = true;
		d.conde = false;
		sortear(m, d);
		d.inicio = m.getTime();
		d.markDirty();
		PRESENTES.clear();
		for (ServerPlayerEntity p : m.getPlayers()) {
			PRESENTES.add(p.getUuid());
			Titulo.mostrar(p, Text.translatable("swordmasters.lua.nome").formatted(Formatting.DARK_RED, Formatting.BOLD), Text.translatable("swordmasters.lua.sub").formatted(Formatting.RED), 3.5);
			Util.som(m, "+lua", p.getPos(), 1, 1);
		}
		m.getServer().getPlayerManager().broadcast(Text.translatable("swordmasters.lua.nasceu").formatted(Formatting.RED), false);
		m.getServer().getPlayerManager().getPlayerList().forEach(LuaDeSangue::ceu);
	}

	private static void acabar(ServerWorld m, boolean premia) {
		Dados d = dados(m.getServer());
		d.on = ligada = false;
		d.markDirty();
		for (Entity e : m.iterateEntities()) if (e.getCommandTags().contains(ETIQUETA)) Agenda.depois(1, () -> sumir(m, e));
		for (ServerPlayerEntity p : m.getServer().getPlayerManager().getPlayerList()) {
			ceu(p);
			if (!premia || !PRESENTES.contains(p.getUuid()) || p.getServerWorld() != m) continue;
			p.getInventory().offerOrDrop(new ItemStack(item("moeda_alma"), PREMIO));
			Missoes.anotar(p, "lua");
			Titulo.mostrar(p, Text.translatable("swordmasters.lua.fim").formatted(Formatting.GOLD), Text.translatable("swordmasters.lua.fim.sub", PREMIO), 3);
			Util.som(m, "entity.player.levelup", p.getPos(), 0.9, 1);
		}
		PRESENTES.clear();
	}

	private static Item item(String n) {
		return Registries.ITEM.get(SwordMasters.id(n));
	}

	private static void sumir(ServerWorld m, Entity e) {
		if (e.isRemoved()) return;
		Util.faisca(m, Elemento.SANGUE, e.getPos().add(0, 1, 0));
		e.discard();
	}

	// ---------- Monstros da noite ----------
	private static boolean naSuperficie(ServerPlayerEntity p) {
		return !p.isCreative() && !p.isSpectator() && p.isAlive() && p.getServerWorld().getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, p.getBlockX(), p.getBlockZ()) <= p.getY() + 2;
	}

	private static BlockPos lugar(ServerPlayerEntity p, double r1, double r2) {
		ServerWorld m = p.getServerWorld();
		Random r = p.getRandom();
		for (int i = 0; i < 8; i++) {
			double g = r.nextDouble() * Math.PI * 2, d = r1 + r.nextDouble() * (r2 - r1);
			int x = (int) Math.floor(p.getX() + Math.cos(g) * d), z = (int) Math.floor(p.getZ() + Math.sin(g) * d);
			if (!m.isChunkLoaded(x >> 4, z >> 4)) continue;
			BlockPos q = new BlockPos(x, m.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z), z);
			BlockState b = m.getBlockState(q.down());
			if (Math.abs(q.getY() - p.getY()) > 12 || !b.getFluidState().isEmpty() || !b.isSideSolidFullSquare(m, q.down(), net.minecraft.util.math.Direction.UP)) continue;
			return q;
		}
		return null;
	}

	private static MobEntity nascer(ServerWorld m, String tipo, BlockPos q, LivingEntity alvo) {
		var t = Registries.ENTITY_TYPE.get(tipo.contains(":") ? Identifier.of(tipo) : SwordMasters.id(tipo));
		if (!(t.create(m) instanceof MobEntity e)) return null;
		e.refreshPositionAndAngles(q.getX() + 0.5, q.getY(), q.getZ() + 0.5, m.random.nextFloat() * 360, 0);
		e.initialize(m, m.getLocalDifficulty(q), SpawnReason.EVENT, null);
		e.addCommandTag(ETIQUETA);
		e.setTarget(alvo);
		m.spawnEntity(e);
		Util.faisca(m, Elemento.SANGUE, e.getPos().add(0, 1, 0));
		return e;
	}

	private static void onda(ServerWorld m) {
		for (ServerPlayerEntity p : m.getPlayers()) {
			if (!naSuperficie(p)) continue;
			int ja = m.getEntitiesByClass(MobEntity.class, p.getBoundingBox().expand(48), e -> e.getCommandTags().contains(ETIQUETA)).size();
			for (int i = 0; i < Math.min(3, POR_JOGADOR - ja); i++) {
				BlockPos q = lugar(p, 15, 28);
				if (q != null) nascer(m, MONSTROS.get(m.random.nextInt(MONSTROS.size())), q, p);
			}
		}
	}

	private static void chamarConde(ServerWorld m, Dados d) {
		List<ServerPlayerEntity> l = m.getPlayers(LuaDeSangue::naSuperficie);
		if (l.isEmpty()) return;
		ServerPlayerEntity p = l.get(m.random.nextInt(l.size()));
		BlockPos q = lugar(p, 9, 14);
		if (q == null || nascer(m, "conde", q, p) == null) return; // tenta de novo daqui a pouco
		d.conde = true;
		d.markDirty();
		Titulo.perto(m, p.getPos(), 80, Monstros.TIPOS.get("conde").getName().copy().formatted(Formatting.DARK_RED, Formatting.BOLD), Text.translatable("swordmasters.lua.conde").formatted(Formatting.RED), 3);
		Util.som(m, "+chefe_surge", p.getPos(), 1.1, 1);
	}

	/** A cada 2 segundos. */
	public static void passar(MinecraftServer s, long tick) {
		ServerWorld m = s.getOverworld();
		Dados d = dados(s);
		ligada = d.on;
		long hora = m.getTimeOfDay() % 24000, dia = m.getTimeOfDay() / 24000;
		boolean noite = hora >= COMECO && hora < AMANHECE, paz = m.getDifficulty() == Difficulty.PEACEFUL;
		if (tick % 200 == 0) s.getPlayerManager().getPlayerList().forEach(LuaDeSangue::ceu);
		if (!d.on) {
			// mundo novo, versão antiga ou relógio mudado por comando
			if (d.proxima < 0 || d.proxima - dia > INTERVALO) sortear(m, d);
			if (noite && hora <= COMECO + 3000 && dia >= d.proxima && !d.desligada && !paz && !m.getPlayers().isEmpty()) comecar(m);
			return;
		}
		if (!noite || paz || m.getTime() - d.inicio > 12000) {
			acabar(m, !noite && !paz);
			return;
		}
		if (tick % 240 == 0) onda(m);
		if (!d.conde && hora >= MEIO && tick % 120 == 0) chamarConde(m, d);
	}

	public static void aoMorrer(LivingEntity e, DamageSource f, PlayerEntity p) {
		if (p == null || !ligada || !e.getCommandTags().contains(ETIQUETA) || Registries.ENTITY_TYPE.getId(e.getType()).getPath().equals("conde")) return;
		Random r = e.getRandom();
		if (r.nextFloat() < CHANCE_MOEDA) e.dropStack(new ItemStack(item("moeda_alma"), 1 + r.nextInt(3)));
		if (r.nextFloat() < CHANCE_GEMA) e.dropStack(new ItemStack(item("gema_" + GEMAS.get(r.nextInt(GEMAS.size())))));
	}

	public static void limpar() {
		ligada = false;
		PRESENTES.clear();
	}
}
