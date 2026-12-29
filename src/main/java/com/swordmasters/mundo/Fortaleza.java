package com.swordmasters.mundo;

import com.swordmasters.Agenda;
import com.swordmasters.Barra;
import com.swordmasters.Elemento;
import com.swordmasters.SwordMasters;
import com.swordmasters.Titulo;
import com.swordmasters.Util;
import com.swordmasters.monstro.Guarda;
import com.swordmasters.monstro.Monstro;
import com.swordmasters.monstro.Monstros;
import com.swordmasters.nivel.Ficha;
import com.swordmasters.nivel.Missoes;
import com.swordmasters.nivel.Niveis;
import com.swordmasters.rede.Simbolos;
import com.swordmasters.vila.Ataque;
import com.swordmasters.vila.Clas;
import com.swordmasters.vila.Loja;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.entity.boss.ServerBossBar;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.scoreboard.Team;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.BlockRotation;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Difficulty;
import net.minecraft.world.Heightmap;
import net.minecraft.world.PersistentState;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;

/** A Fortaleza do jogador ou do clã: cresce em cinco etapas, guarda um cofre, tem melhorias e pode ser cercada. */
public final class Fortaleza {
	public static final int NIVEIS = 5, RAIO = 21, LONGE = 110, ENCHE = 5;
	public static final List<String> OBRAS = List.of("guarnicao", "cofre", "forja", "templo", "estudo");
	/** Nível da Fortaleza que abre cada melhoria, e quantos cercos vencidos cada etapa pede. */
	public static final int[] ABRE = {2, 1, 3, 4, 3}, CERCOS = {0, 0, 0, 1, 3};
	public static final int GRAUS = 3;

	private static Missoes.Premio q(String i, int n) {
		return new Missoes.Premio(i, n);
	}

	public static final List<List<Missoes.Premio>> PRECO = List.of(
			List.of(q("moeda_alma", 10), q("minecraft:cobblestone", 128), q("minecraft:oak_log", 48), q("minecraft:iron_ingot", 16)),
			List.of(q("moeda_alma", 25), q("minecraft:stone_bricks", 192), q("minecraft:iron_ingot", 48), q("joia_2", 1)),
			List.of(q("moeda_alma", 45), q("minecraft:stone_bricks", 128), q("minecraft:gold_ingot", 32), q("joia_3", 1), q("essencia", 1)),
			List.of(q("moeda_alma", 75), q("minecraft:quartz_block", 64), q("minecraft:diamond", 12), q("joia_4", 1), q("essencia", 3)),
			List.of(q("moeda_alma", 120), q("minecraft:netherite_ingot", 3), q("reinita", 8), q("joia_5", 1), q("essencia", 6)));
	public static final List<List<Missoes.Premio>> MELHORA = List.of(
			List.of(q("moeda_alma", 15), q("joia_2", 1)),
			List.of(q("moeda_alma", 35), q("joia_3", 1), q("essencia", 1)),
			List.of(q("moeda_alma", 70), q("joia_4", 1), q("essencia", 3)));
	/** O que a tela pede. */
	public static final int ERGUER = 0, MELHORAR = 1, RECOLHER = 2, CERCAR = 3, CONSERTAR = 4;
	private static final List<String> TROPA = List.of("enferrujado", "cavaleiro_veneno", "samurai", "cavaleiro_fogo", "cavaleiro_gelo", "armadura_vazia", "gargula");
	private static final List<String> GEMAS = List.of("fogo", "gelo", "raio", "agua", "vento", "terra", "veneno", "sangue", "luz", "sombra");

	/** Servidor -> tela. */
	public record Abrir(NbtCompound dados) implements CustomPayload {
		public static final Id<Abrir> ID = new Id<>(SwordMasters.id("fortaleza"));
		public static final PacketCodec<RegistryByteBuf, Abrir> CODEC = PacketCodecs.NBT_COMPOUND.xmap(Abrir::new, Abrir::dados).cast();

		@Override
		public Id<? extends CustomPayload> getId() {
			return ID;
		}
	}

	public static final class Forte {
		public final UUID dono;
		public String nome = "";
		public BlockPos c = BlockPos.ORIGIN;
		public BlockRotation giro = BlockRotation.NONE;
		public boolean dePe;
		public int nivel, vitorias, dias;
		public final int[] obras = new int[OBRAS.size()];
		public final Map<String, Integer> cofre = new TreeMap<>();
		public long dia = -1, cerco = -1;

		Forte(UUID dono) {
			this.dono = dono;
		}

		/** Do desenho da planta para o mundo. */
		public BlockPos em(int x, int y, int z) {
			return new BlockPos(x, y, z).rotate(giro).add(c).down();
		}
	}

	private static final class Dados extends PersistentState {
		final Map<UUID, Forte> todos = new LinkedHashMap<>();

		static Dados ler(NbtCompound n, RegistryWrapper.WrapperLookup r) {
			Dados d = new Dados();
			for (NbtElement e : n.getList("fortes", NbtElement.COMPOUND_TYPE)) if (e instanceof NbtCompound x) {
				Forte f = new Forte(x.getUuid("dono"));
				f.nome = x.getString("nome");
				f.c = BlockPos.fromLong(x.getLong("c"));
				f.giro = BlockRotation.values()[x.getInt("giro") & 3];
				f.dePe = x.getBoolean("dePe");
				f.nivel = x.getInt("nivel");
				f.vitorias = x.getInt("vitorias");
				f.dias = x.getInt("dias");
				f.dia = x.getLong("dia");
				f.cerco = x.getLong("cerco");
				int[] o = x.getIntArray("obras");
				System.arraycopy(o, 0, f.obras, 0, Math.min(o.length, f.obras.length));
				NbtCompound k = x.getCompound("cofre");
				for (String s : k.getKeys()) f.cofre.put(s, k.getInt(s));
				d.todos.put(f.dono, f);
			}
			return d;
		}

		@Override
		public NbtCompound writeNbt(NbtCompound n, RegistryWrapper.WrapperLookup r) {
			NbtList l = new NbtList();
			for (Forte f : todos.values()) {
				NbtCompound x = new NbtCompound();
				x.putUuid("dono", f.dono);
				x.putString("nome", f.nome);
				x.putLong("c", f.c.asLong());
				x.putInt("giro", f.giro.ordinal());
				x.putBoolean("dePe", f.dePe);
				x.putInt("nivel", f.nivel);
				x.putInt("vitorias", f.vitorias);
				x.putInt("dias", f.dias);
				x.putLong("dia", f.dia);
				x.putLong("cerco", f.cerco);
				x.putIntArray("obras", f.obras);
				NbtCompound k = new NbtCompound();
				f.cofre.forEach(k::putInt);
				x.put("cofre", k);
				l.add(x);
			}
			n.put("fortes", l);
			return n;
		}
	}

	private static final PersistentState.Type<Dados> TIPO = new PersistentState.Type<>(Dados::new, Dados::ler, null);

	/** Uma obra em andamento: os blocos sobem aos poucos. */
	private static final class Obra {
		final Forte f;
		final ServerWorld m;
		final List<Map.Entry<BlockPos, BlockState>> fila;
		int i;

		Obra(Forte f, ServerWorld m, List<Map.Entry<BlockPos, BlockState>> fila) {
			this.f = f;
			this.m = m;
			this.fila = fila;
		}
	}

	private static final class Cerco {
		final Forte f;
		final ServerWorld m;
		final int total, nivel;
		final List<Monstro> vivos = new ArrayList<>();
		final ServerBossBar barra = new ServerBossBar(Text.empty(), BossBar.Color.BLUE, BossBar.Style.NOTCHED_10);
		int onda, sozinha;
		float vida = 100;
		boolean pausa = true;
		long prazo = Agenda.agora() + 300;

		Cerco(Forte f, ServerWorld m, int nivel) {
			this.f = f;
			this.m = m;
			this.nivel = nivel;
			total = 2 + (f.nivel + 1) / 2;
		}
	}

	private static final Map<UUID, Obra> EM_OBRA = new HashMap<>();
	private static final Map<UUID, Cerco> CERCADAS = new HashMap<>();
	/** Quem está com a tela de qual fortaleza. */
	private static final Map<UUID, UUID> ABERTA = new HashMap<>();
	/** De quem é a fortaleza que cada jogador usa, refeito de tempos em tempos. */
	private static final Map<UUID, Forte> MINHA = new HashMap<>();
	private static final Map<UUID, Long> VOLTOU = new HashMap<>();
	public static Block coracao;

	private Fortaleza() {}

	public static MutableText tr(String k, Object... a) {
		return Text.translatable("swordmasters.ft." + k, a);
	}

	private static Dados dados(MinecraftServer s) {
		return s.getOverworld().getPersistentStateManager().getOrCreate(TIPO, "swordmasters_fortalezas");
	}

	private static void salvar(MinecraftServer s) {
		dados(s).markDirty();
		MINHA.clear();
	}

	public static void registrar(Block b) {
		coracao = b;
		PayloadTypeRegistry.playS2C().register(Abrir.ID, Abrir.CODEC);
		PlayerBlockBreakEvents.BEFORE.register((m, p, pos, s, e) -> {
			if (!s.isOf(coracao) || !(m instanceof ServerWorld w)) return true;
			Forte f = em(w, pos);
			boolean pode = f == null || f.dono.equals(p.getUuid()) && !CERCADAS.containsKey(f.dono) && !EM_OBRA.containsKey(f.dono) || p.isCreative() && p.hasPermissionLevel(2);
			if (!pode) Barra.avisar(p, tr(f.dono.equals(p.getUuid()) ? "nao.agora" : "nao.dono", f.nome));
			return pode;
		});
		CommandRegistrationCallback.EVENT.register((d, r, a) -> d.register(CommandManager.literal("fortaleza").executes(c -> {
			voltar(c.getSource().getPlayerOrThrow());
			return 1;
		})));
		ServerLifecycleEvents.SERVER_STOPPING.register(s -> {
			for (Obra o : List.copyOf(EM_OBRA.values())) por(o, Integer.MAX_VALUE);
			for (Cerco c : List.copyOf(CERCADAS.values())) acabar(c);
		});
	}

	// ---------- de quem é ----------
	public static Forte em(ServerWorld m, BlockPos p) {
		if (m.getRegistryKey() != World.OVERWORLD) return null;
		for (Forte f : dados(m.getServer()).todos.values()) if (f.dePe && f.c.equals(p)) return f;
		return null;
	}

	private static Team cla(MinecraftServer s, String nome) {
		Team t = s.getScoreboard().getScoreHolderTeam(nome);
		return t != null && t.getName().startsWith("sm_") ? t : null;
	}

	public static boolean membro(PlayerEntity p, Forte f) {
		if (f.dono.equals(p.getUuid())) return true;
		Team t = Clas.de(p);
		return t != null && p.getServer() != null && t == cla(p.getServer(), f.nome);
	}

	/** A própria, ou a melhor do clã. */
	public static Forte da(PlayerEntity p) {
		if (p.getServer() == null) return null;
		if (MINHA.containsKey(p.getUuid())) return MINHA.get(p.getUuid());
		Dados d = dados(p.getServer());
		Forte f = d.todos.get(p.getUuid());
		if (f == null || !f.dePe || f.nivel == 0) f = d.todos.values().stream().filter(x -> x.dePe && x.nivel > 0 && membro(p, x)).max(Comparator.comparingInt(x -> x.nivel)).orElse(null);
		MINHA.put(p.getUuid(), f);
		return f;
	}

	/** O que ela dá a quem é da casa, em qualquer lugar do mundo. */
	public static Map<String, Float> bonus(PlayerEntity p) {
		Forte f = da(p);
		return f == null ? Map.of() : bonus(f);
	}

	public static Map<String, Float> bonus(Forte f) {
		Map<String, Float> b = new HashMap<>();
		b.put("vida", 2f * f.nivel);
		if (f.obras[2] > 0) b.put("dano", 3f * f.obras[2]);
		if (f.obras[3] > 0) b.put("defesa", 3f * f.obras[3]);
		if (f.obras[4] > 0) b.put("xp", 6f * f.obras[4]);
		return b;
	}

	// ---------- fundar ----------
	public static boolean fundar(ServerWorld m, BlockPos p, PlayerEntity quem) {
		MinecraftServer s = m.getServer();
		Dados d = dados(s);
		Forte f = d.todos.computeIfAbsent(quem.getUuid(), Forte::new);
		String nao = null;
		if (m.getRegistryKey() != World.OVERWORLD) nao = "mundo";
		else if (f.dePe) nao = "ja";
		else if (p.getY() < 50 || p.getY() > 220 || !m.isSkyVisible(p.up())) nao = "ceu";
		else for (Forte x : d.todos.values()) if (x != f && x.dePe && x.c.isWithinDistance(p, LONGE)) nao = "perto";
		if (nao != null) {
			Barra.avisar(quem, tr("nao." + nao));
			return false;
		}
		f.nome = quem.getNameForScoreboard();
		f.c = p.toImmutable();
		f.dePe = true;
		f.nivel = 0;
		f.dia = m.getTimeOfDay() / 24000;
		if (f.cerco < 0) f.cerco = f.dia;
		// o portão fica do lado de quem pôs o coração
		for (BlockRotation g : BlockRotation.values()) if (g.rotate(Direction.NORTH) == quem.getHorizontalFacing().getOpposite()) f.giro = g;
		salvar(s);
		Util.som(m, "block.beacon.activate", p.toCenterPos(), 1, 2);
		Util.onda(m, Elemento.LUZ, p.toBottomCenterPos(), 6);
		if (quem instanceof ServerPlayerEntity j) Agenda.depois(5, () -> abrir(j, p));
		return true;
	}

	/** Tiraram o coração: as melhorias ficam guardadas para a próxima. */
	public static void caiu(ServerWorld m, BlockPos p) {
		Forte f = em(m, p);
		if (f == null) return;
		f.dePe = false;
		f.nivel = 0;
		EM_OBRA.remove(f.dono);
		if (CERCADAS.get(f.dono) instanceof Cerco c) acabar(c);
		salvar(m.getServer());
		if (m.getServer().getPlayerManager().getPlayer(f.dono) instanceof ServerPlayerEntity j) j.sendMessage(tr("caiu").formatted(Formatting.GOLD), false);
	}

	// ---------- a tela ----------
	public static void abrir(ServerPlayerEntity p, BlockPos pos) {
		Forte f = em(p.getServerWorld(), pos);
		if (f == null) return;
		if (!membro(p, f)) {
			Barra.avisar(p, tr("nao.dono", f.nome));
			return;
		}
		ABERTA.put(p.getUuid(), f.dono);
		mandar(p, f);
	}

	private static void mandar(ServerPlayerEntity p, Forte f) {
		if (p.networkHandler != null && ServerPlayNetworking.canSend(p, Abrir.ID)) ServerPlayNetworking.send(p, new Abrir(resumo(p, f)));
	}

	public static NbtCompound resumo(PlayerEntity p, Forte f) {
		NbtCompound n = new NbtCompound();
		n.putString("nome", f.nome);
		n.putInt("nivel", f.nivel);
		n.putInt("vitorias", f.vitorias);
		n.putInt("dias", f.dias);
		n.putIntArray("obras", f.obras);
		NbtCompound k = new NbtCompound();
		f.cofre.forEach(k::putInt);
		n.put("cofre", k);
		Obra o = EM_OBRA.get(f.dono);
		n.putInt("obra", o == null ? -1 : 100 * o.i / Math.max(1, o.fila.size()));
		n.putBoolean("cercada", CERCADAS.containsKey(f.dono));
		n.putBoolean("podeCerco", p.getServer() != null && f.cerco != p.getServer().getOverworld().getTimeOfDay() / 24000);
		return n;
	}

	private static boolean pagar(PlayerEntity p, List<Missoes.Premio> l) {
		if (p.isCreative()) return true;
		for (Missoes.Premio x : l) if (p.getInventory().count(x.pilha().getItem()) < x.n()) {
			Barra.avisar(p, tr("nao.falta", x.n(), x.pilha().getName()));
			return false;
		}
		for (Missoes.Premio x : l) {
			var i = x.pilha().getItem();
			p.getInventory().remove(s -> s.isOf(i), x.n(), p.playerScreenHandler.getCraftingInput());
		}
		return true;
	}

	/** Pedido da tela, conferido aqui. */
	public static void agir(PlayerEntity p, int o, int n) {
		if (p.getServer() == null) return;
		Forte f = dados(p.getServer()).todos.get(ABERTA.getOrDefault(p.getUuid(), p.getUuid()));
		if (f == null || !f.dePe || !membro(p, f) || !(p.getWorld() instanceof ServerWorld m) || m.getRegistryKey() != World.OVERWORLD || !f.c.isWithinDistance(p.getPos(), 32)) return;
		if (CERCADAS.containsKey(f.dono) && o != RECOLHER) {
			Barra.avisar(p, tr("nao.cerco"));
			return;
		}
		switch (o) {
			case ERGUER -> erguer(p, f, m);
			case MELHORAR -> {
				if (n < 0 || n >= OBRAS.size() || f.obras[n] >= GRAUS || f.nivel < ABRE[n] || !pagar(p, MELHORA.get(f.obras[n]))) return;
				f.obras[n]++;
				Util.som(m, "block.smithing_table.use", p.getPos(), 1, 1);
				Util.som(m, "+nivel", p.getPos(), 1.2, 0.7);
				salvar(m.getServer());
			}
			case RECOLHER -> {
				if (f.cofre.isEmpty()) return;
				f.cofre.forEach((i, q) -> {
					var item = Loja.item(i);
					for (int falta = q; falta > 0; falta -= item.getMaxCount()) p.getInventory().offerOrDrop(new ItemStack(item, Math.min(falta, item.getMaxCount())));
				});
				f.cofre.clear();
				f.dias = 0;
				Util.som(m, "block.chest.open", p.getPos(), 1, 1);
				salvar(m.getServer());
			}
			case CERCAR -> {
				if (f.nivel < 2 || EM_OBRA.containsKey(f.dono)) return;
				if (m.getDifficulty() == Difficulty.PEACEFUL) Barra.avisar(p, tr("nao.paz"));
				else if (f.cerco == m.getTimeOfDay() / 24000) Barra.avisar(p, tr("nao.hoje"));
				else cercar(m, f);
			}
			case CONSERTAR -> {
				if (f.nivel == 0 || EM_OBRA.containsKey(f.dono)) return;
				var l = fila(m, f, 1, f.nivel, true);
				if (l.isEmpty()) {
					Barra.avisar(p, tr("inteira"));
					return;
				}
				EM_OBRA.put(f.dono, new Obra(f, m, l));
			}
			default -> { }
		}
		if (p instanceof ServerPlayerEntity s && !CERCADAS.containsKey(f.dono)) mandar(s, f);
	}

	private static void erguer(PlayerEntity p, Forte f, ServerWorld m) {
		if (f.nivel >= NIVEIS || EM_OBRA.containsKey(f.dono)) return;
		if (f.vitorias < CERCOS[f.nivel]) {
			Barra.avisar(p, tr("nao.vitorias", CERCOS[f.nivel]));
			return;
		}
		if (f.nivel == 0) {
			// baús, camas e fornalhas de alguém no caminho: melhor não passar por cima
			int coisas = 0;
			for (BlockPos q : BlockPos.iterate(f.em(-20, 1, -20), f.em(20, 14, 20))) if (!q.equals(f.c) && m.getBlockEntity(q) != null) coisas++;
			if (coisas > 0) {
				Barra.avisar(p, tr("nao.coisas", coisas));
				return;
			}
		}
		if (!pagar(p, PRECO.get(f.nivel))) return;
		f.nivel++;
		if (f.dono.equals(p.getUuid())) Missoes.anotar(p, f.nivel == NIVEIS ? "cidadela" : "fortaleza");
		EM_OBRA.put(f.dono, new Obra(f, m, fila(m, f, f.nivel, f.nivel, false)));
		salvar(m.getServer());
		for (ServerPlayerEntity x : gente(m, f, 64)) Titulo.mostrar(x, tr("nivel", f.nivel).formatted(Formatting.GOLD), tr("etapa" + f.nivel).formatted(Formatting.AQUA), 3);
		Util.som(m, "+vitoria", f.c.toCenterPos(), 1, 2);
	}

	// ---------- a obra ----------
	/** O que falta pôr das etapas pedidas, na ordem de subir. No conserto, só preenche buracos. */
	static List<Map.Entry<BlockPos, BlockState>> fila(ServerWorld m, Forte f, int de, int ate, boolean conserto) {
		Map<BlockPos, BlockState> l = new LinkedHashMap<>();
		for (int k = de; k <= ate; k++) {
			Planta p = Planta.de("fortaleza_" + k);
			int[] o = p.ops;
			for (int i = 0; i < o.length; i += 7) {
				BlockState s = p.blocos[o[i]].rotate(f.giro);
				for (int x = o[i + 1]; x <= o[i + 4]; x++) for (int y = o[i + 2]; y <= o[i + 5]; y++) for (int z = o[i + 3]; z <= o[i + 6]; z++) l.put(f.em(x, y, z), s);
			}
		}
		l.remove(f.c);
		// alicerce até o chão, para não ficar no ar em barranco
		if (de == 1 && !conserto) for (int x = -20; x <= 20; x++) for (int z = -20; z <= 20; z++) for (int y = -2; y >= -14; y--) {
			BlockPos q = f.em(x, y, z);
			if (!m.getBlockState(q).isReplaceable()) break;
			l.put(q, (y > -4 ? Blocks.DIRT : Blocks.STONE).getDefaultState());
		}
		List<Map.Entry<BlockPos, BlockState>> r = new ArrayList<>();
		for (var e : l.entrySet()) {
			BlockState tem = m.getBlockState(e.getKey()), quer = e.getValue();
			if (conserto ? quer.isAir() || !tem.isReplaceable() || tem.isOf(quer.getBlock()) : tem == quer) continue;
			r.add(Map.entry(e.getKey(), quer));
		}
		Vec3d c = f.c.toCenterPos();
		// primeiro abre espaço, de cima para baixo; depois sobe, do meio para fora
		r.sort(Comparator.comparingDouble(e -> {
			BlockPos q = e.getKey();
			double d = Math.hypot(q.getX() - c.x, q.getZ() - c.z);
			return e.getValue().isAir() ? -10000 - q.getY() * 4 + d * 0.1 : q.getY() * 40 + d;
		}));
		return r;
	}

	private static void por(Obra o, int quantos) {
		int fim = (int) Math.min(o.fila.size(), (long) o.i + quantos);
		BlockPos ultimo = null;
		for (; o.i < fim; o.i++) {
			var e = o.fila.get(o.i);
			BlockPos q = e.getKey();
			if (o.m.getBlockEntity(q) != null) o.m.breakBlock(q, true);
			o.m.setBlockState(q, e.getValue(), Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
			if (!e.getValue().isAir()) ultimo = q;
		}
		if (ultimo != null && quantos < 100000) {
			Vec3d v = ultimo.toCenterPos();
			var g = o.m.getBlockState(ultimo).getSoundGroup();
			o.m.playSound(null, v.x, v.y, v.z, g.getPlaceSound(), net.minecraft.sound.SoundCategory.BLOCKS, 0.9f, 0.8f + o.m.random.nextFloat() * 0.3f);
			o.m.spawnParticles(com.swordmasters.Po.de("faisca", 0x8FE8FF, 1), v.x, v.y, v.z, 6, 2, 0.6, 2, 0.02);
		}
		if (o.i < o.fila.size()) return;
		EM_OBRA.remove(o.f.dono);
		// cercas, muros, escadas e pilares se ligam aos vizinhos; o que ficou sem apoio sai
		for (var e : o.fila) {
			BlockState s = o.m.getBlockState(e.getKey());
			if (s.isAir()) continue;
			BlockState n = Block.postProcessState(s, o.m, e.getKey());
			if (n != s) o.m.setBlockState(e.getKey(), n, Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
		}
		// ninguém fica preso dentro de uma parede nova
		for (LivingEntity x : o.m.getEntitiesByClass(LivingEntity.class, new Box(o.f.c).expand(RAIO, 12, RAIO), x -> x.isInsideWall())) {
			BlockPos q = o.f.em(0, 1, -9);
			x.requestTeleport(q.getX() + 0.5, q.getY(), q.getZ() + 0.5);
		}
		if (quantos >= 100000) return;
		Util.onda(o.m, Elemento.LUZ, o.f.c.toBottomCenterPos(), 20);
		Util.som(o.m, "+missao", o.f.c.toCenterPos(), 1, 2);
		for (ServerPlayerEntity p : gente(o.m, o.f, 64)) Barra.avisar(p, tr("pronta"));
	}

	private static List<ServerPlayerEntity> gente(ServerWorld m, Forte f, double raio) {
		return m.getPlayers(p -> p.isAlive() && !p.isSpectator() && p.squaredDistanceTo(f.c.toCenterPos()) < raio * raio && membro(p, f));
	}

	// ---------- passagem do tempo ----------
	/** A cada tick, só as obras; o resto a cada 10. */
	public static void passar(MinecraftServer s) {
		for (Obra o : List.copyOf(EM_OBRA.values())) por(o, Math.max(24, o.fila.size() / 260));
		if (Agenda.agora() % 10 != 0) return;
		for (Cerco c : List.copyOf(CERCADAS.values())) cuidar(c);
		if (Agenda.agora() % 100 == 0) MINHA.clear();
		if (Agenda.agora() % 40 != 0) return;
		ServerWorld m = s.getOverworld();
		for (Forte f : dados(s).todos.values()) if (f.dePe && f.nivel > 0) viver(m, f);
	}

	static void viver(ServerWorld m, Forte f) {
		long dia = m.getTimeOfDay() / 24000;
		if (dia < f.dia) f.dia = dia;
		for (int i = 0; f.dia < dia && i < ENCHE; i++) {
			f.dia++;
			if (f.dias >= ENCHE) continue;
			f.dias++;
			render(f, m.random);
			salvar(m.getServer());
		}
		f.dia = dia;
		if (f.nivel < 2 || CERCADAS.containsKey(f.dono) || EM_OBRA.containsKey(f.dono) || !m.isChunkLoaded(f.c.getX() >> 4, f.c.getZ() >> 4)) return;
		List<ServerPlayerEntity> l = gente(m, f, 40);
		if (l.isEmpty()) return;
		if (Agenda.agora() % 400 == 0) guarnecer(m, f);
		long hora = m.getTimeOfDay() % 24000;
		if (hora > 13200 && hora < 16000 && dia - f.cerco >= 5 && m.getDifficulty() != Difficulty.PEACEFUL && l.stream().anyMatch(p -> !p.isCreative()) && com.swordmasters.Config.de("eventos") > 0) cercar(m, f);
	}

	/** O que o cofre ganha em um dia. */
	static void render(Forte f, net.minecraft.util.math.random.Random r) {
		int g = f.obras[1];
		f.cofre.merge("moeda_alma", 1 + f.nivel + 2 * g, Integer::sum);
		f.cofre.merge("gema_" + GEMAS.get(r.nextInt(GEMAS.size())), 1 + f.nivel / 2 + 2 * g, Integer::sum);
		if (g >= 2 && r.nextInt(2) == 0) f.cofre.merge("joia_" + (1 + g), 1, Integer::sum);
		if (g >= 3) f.cofre.merge("essencia", 1, Integer::sum);
	}

	private static void guarnecer(ServerWorld m, Forte f) {
		int quer = 2 + f.obras[0];
		List<Guarda> l = m.getEntitiesByClass(Guarda.class, new Box(f.c).expand(40, 24, 40), e -> e.isAlive() && e.getCommandTags().contains("forte"));
		if (l.size() >= quer) return;
		Guarda g = Ataque.guarda(m, f.em(l.size() % 2 == 0 ? -4 : 4, 1, -11));
		if (g == null) return;
		g.addCommandTag("forte");
		g.resiste = 1 + 0.5f * f.obras[0];
		var d = g.getAttributeInstance(EntityAttributes.GENERIC_ATTACK_DAMAGE);
		if (d != null) d.setBaseValue(d.getBaseValue() * (1 + 0.4 * f.obras[0]));
	}

	// ---------- o cerco ----------
	/** Manda um exército até o portão: ele quer o coração. */
	static void cercar(ServerWorld m, Forte f) {
		List<ServerPlayerEntity> l = gente(m, f, 64);
		int nivel = Math.max(15, l.stream().mapToInt(p -> Niveis.de(p).nivel).max().orElse(15));
		Cerco c = new Cerco(f, m, nivel);
		CERCADAS.put(f.dono, c);
		f.cerco = m.getTimeOfDay() / 24000;
		salvar(m.getServer());
		for (ServerPlayerEntity p : l) {
			p.closeHandledScreen();
			Titulo.mostrar(p, tr("cerco").formatted(Formatting.RED), tr("cerco.sub").formatted(Formatting.GRAY), 3);
		}
		Util.som(m, "+berrante", f.c.toCenterPos(), 0.8, 5);
		Util.som(m, "block.bell.use", f.c.toCenterPos(), 0.8, 5);
		barra(c);
	}

	private static void soltar(Cerco c) {
		c.onda++;
		c.pausa = false;
		int n = Math.min(14, 3 + c.onda + c.f.nivel / 2 + 2 * Math.max(0, gente(c.m, c.f, 64).size() - 1));
		boolean ultima = c.onda == c.total;
		for (int i = 0; i < n + (ultima ? 1 : 0); i++) {
			boolean chefe = i == n;
			Monstro e = Monstros.TIPOS.get(chefe ? "samurai" : TROPA.get(c.m.random.nextInt(Math.min(TROPA.size(), 1 + c.onda + c.f.nivel / 2)))).create(c.m);
			if (e == null) continue;
			BlockPos q = c.f.em(c.m.random.nextInt(25) - 12, 1, -27 - c.m.random.nextInt(7));
			int y = c.m.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, q.getX(), q.getZ());
			e.refreshPositionAndAngles(q.getX() + 0.5, y, q.getZ() + 0.5, 0, 0);
			Historia.fortalecer(e, c.nivel, chefe ? 4 : 0.9);
			Vec3d alvo = c.f.c.toCenterPos();
			e.rumo = () -> alvo;
			if (chefe) {
				var t = e.getAttributeInstance(EntityAttributes.GENERIC_SCALE);
				if (t != null) t.setBaseValue(1.7);
				e.setCustomName(tr("capitao").formatted(Formatting.RED));
				e.setCustomNameVisible(true);
			}
			c.m.spawnEntity(e);
			c.vivos.add(e);
			Simbolos.mostrar(c.m, e.getPos(), Elemento.SANGUE, "", chefe ? 3 : 1.4);
		}
		for (ServerPlayerEntity p : gente(c.m, c.f, 64)) Titulo.mostrar(p, tr("onda", c.onda, c.total).formatted(Formatting.YELLOW), ultima ? tr("ultima").formatted(Formatting.RED) : Text.empty(), 2);
		Util.som(c.m, "+berrante", c.f.c.toCenterPos(), ultima ? 0.8 : 1, 5);
	}

	private static void barra(Cerco c) {
		c.barra.setName(tr("barra", c.f.nome, Math.max(1, c.onda), c.total));
		c.barra.setPercent(Math.clamp(c.vida / 100, 0, 1));
		c.barra.setColor(c.vida < 35 ? BossBar.Color.RED : BossBar.Color.BLUE);
	}

	private static void cuidar(Cerco c) {
		long t = Agenda.agora();
		List<ServerPlayerEntity> l = gente(c.m, c.f, 64);
		for (ServerPlayerEntity p : l) c.barra.addPlayer(p);
		for (ServerPlayerEntity p : List.copyOf(c.barra.getPlayers())) if (!l.contains(p)) c.barra.removePlayer(p);
		c.sozinha = l.isEmpty() ? c.sozinha + 1 : 0;
		if (c.sozinha > 120) { // ninguém em casa: o exército vai embora
			acabar(c);
			return;
		}
		c.vivos.removeIf(e -> !Util.vale(e));
		Vec3d alvo = c.f.c.toCenterPos();
		for (Monstro e : c.vivos) {
			double d = e.squaredDistanceTo(alvo);
			if (e.getTarget() == null && t % 20 < 10) e.getNavigation().startMovingTo(alvo.x, alvo.y, alvo.z, 1.1);
			if (d > 70 * 70) e.requestTeleport(c.f.em(0, 1, -28).getX() + 0.5, c.m.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, c.f.em(0, 1, -28).getX(), c.f.em(0, 1, -28).getZ()), c.f.em(0, 1, -28).getZ() + 0.5);
			if (c.vivos.size() <= 3 && !e.hasStatusEffect(StatusEffects.GLOWING)) Util.efeitoOculto(e, StatusEffects.GLOWING, 60, 0);
			if (d > 9) continue;
			c.vida -= e.hasCustomName() ? 2 : 1;
			e.swingHand(Hand.MAIN_HAND);
			c.m.spawnParticles(com.swordmasters.Po.de("faisca", 0x8FE8FF, 1.2f), alvo.x, alvo.y + 0.4, alvo.z, 8, 0.3, 0.4, 0.3, 0.15);
			if (t % 20 < 10) Util.som(c.m, "block.amethyst_block.break", alvo, 0.7, 2);
		}
		if (c.vida <= 0) {
			for (ServerPlayerEntity p : l) Titulo.mostrar(p, tr("perdeu").formatted(Formatting.DARK_RED), tr("perdeu.sub").formatted(Formatting.GRAY), 4);
			c.f.cofre.clear();
			c.f.dias = 0;
			Util.som(c.m, "block.beacon.deactivate", alvo, 0.6, 3);
			acabar(c);
			salvar(c.m.getServer());
			return;
		}
		if (c.pausa) {
			if (t >= c.prazo) soltar(c);
		} else if (c.vivos.isEmpty()) {
			if (c.onda >= c.total) {
				vencer(c, l);
				return;
			}
			c.pausa = true;
			c.prazo = t + 120;
			for (ServerPlayerEntity p : l) Titulo.mostrar(p, Text.literal(" "), tr("respira").formatted(Formatting.GREEN), 1.5);
		}
		barra(c);
	}

	private static void vencer(Cerco c, List<ServerPlayerEntity> l) {
		c.f.vitorias++;
		render(c.f, c.m.random);
		for (ServerPlayerEntity p : l) {
			Ficha f = Niveis.de(p);
			p.getInventory().offerOrDrop(new ItemStack(Loja.item("moeda_alma"), 8 + 4 * c.f.nivel));
			p.getInventory().offerOrDrop(new ItemStack(Loja.item("joia_" + Math.min(5, c.f.nivel)), 1));
			p.getInventory().offerOrDrop(new ItemStack(Loja.item("essencia"), 1 + c.f.nivel / 3));
			f.fez.add("cerco");
			Niveis.salvar(p);
			Niveis.darXp(p, 300 + 30 * f.nivel);
			Titulo.mostrar(p, tr("venceu").formatted(Formatting.GOLD), tr("venceu.sub", c.f.vitorias).formatted(Formatting.GREEN), 4);
		}
		Util.som(c.m, "+vitoria", c.f.c.toCenterPos(), 1, 4);
		Util.onda(c.m, Elemento.LUZ, c.f.c.toBottomCenterPos(), 20);
		acabar(c);
		salvar(c.m.getServer());
	}

	private static void acabar(Cerco c) {
		CERCADAS.remove(c.f.dono);
		c.barra.clearPlayers();
		c.vivos.forEach(Entity::discard);
	}

	/** Onda, total, vivos e vida do coração; null se não há cerco. */
	public static int[] estado(Forte f) {
		Cerco c = CERCADAS.get(f.dono);
		return c == null ? null : new int[]{c.onda, c.total, c.vivos.size(), Math.round(c.vida)};
	}

	public static boolean emObra(Forte f) {
		return EM_OBRA.containsKey(f.dono);
	}

	/** Para os testes: termina a obra de uma vez. */
	public static void apressar(Forte f) {
		if (EM_OBRA.get(f.dono) instanceof Obra o) por(o, 99_999);
	}

	// ---------- voltar para casa ----------
	public static void voltar(ServerPlayerEntity p) {
		Forte f = da(p);
		if (f == null) {
			Barra.avisar(p, tr("nao.tem"));
			return;
		}
		if (p.getWorld().getRegistryKey() == Masmorra.MUNDO) {
			Barra.avisar(p, tr("nao.daqui"));
			return;
		}
		long falta = VOLTOU.getOrDefault(p.getUuid(), 0L) - Agenda.agora();
		if (falta > 0 && !p.isCreative()) {
			Barra.avisar(p, tr("espera", falta / 1200 + 1));
			return;
		}
		Vec3d onde = p.getPos();
		Barra.avisar(p, tr("parado"));
		Util.som(p.getServerWorld(), "block.portal.trigger", onde, 1.6, 0.3);
		Agenda.repetir(6, 10, i -> {
			if (p.isAlive()) Util.circulo(p.getServerWorld(), Elemento.LUZ, onde, 1.4, 14, i * 0.3);
		});
		Agenda.depois(60, () -> {
			if (!p.isAlive() || p.isDisconnected() || p.getPos().distanceTo(onde) > 1.5 || !f.dePe) {
				Barra.avisar(p, tr("mexeu"));
				return;
			}
			VOLTOU.put(p.getUuid(), Agenda.agora() + 5 * 1200);
			BlockPos q = f.em(0, 1, -5);
			ServerWorld m = p.getServer().getOverworld();
			p.stopRiding();
			p.fallDistance = 0;
			p.teleport(m, q.getX() + 0.5, q.getY(), q.getZ() + 0.5, f.giro.rotate(Direction.SOUTH).asRotation(), 0);
			Util.som(m, "entity.enderman.teleport", q.toCenterPos(), 1, 1);
		});
	}

	public static void esquecer(UUID id) {
		ABERTA.remove(id);
		MINHA.remove(id);
	}

	public static void limpar() {
		EM_OBRA.clear();
		CERCADAS.clear();
		ABERTA.clear();
		MINHA.clear();
		VOLTOU.clear();
	}
}
