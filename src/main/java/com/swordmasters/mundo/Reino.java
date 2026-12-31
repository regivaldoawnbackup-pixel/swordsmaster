package com.swordmasters.mundo;

import com.swordmasters.Barra;
import com.swordmasters.Po;
import com.swordmasters.SwordMasters;
import com.swordmasters.Titulo;
import com.swordmasters.Util;
import com.swordmasters.nivel.Ficha;
import com.swordmasters.nivel.Missoes;
import com.swordmasters.nivel.Niveis;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.ExperienceDroppingBlock;
import net.minecraft.block.LeavesBlock;
import net.minecraft.block.MapColor;
import net.minecraft.block.PillarBlock;
import net.minecraft.block.PlantBlock;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.TransparentBlock;
import net.minecraft.block.piston.PistonBehavior;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.Rarity;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.intprovider.UniformIntProvider;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.Heightmap;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.feature.DefaultFeatureConfig;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.util.FeatureContext;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** O Reino Partido: a dimensão de ilhas cortadas por uma espada. Blocos, o que cresce nelas e o caminho de ida e volta. */
public final class Reino {
	public static final RegistryKey<World> MUNDO = RegistryKey.of(RegistryKeys.WORLD, SwordMasters.id("reino"));
	public static final List<String> BIOMAS = List.of("campos_laminas", "bosque_rubro", "ermo_cristal", "forja_morta");
	public static final List<String> MONSTROS = List.of("armadura_vazia", "cervo_lamina", "rastejante_cristal", "forjado", "lamina_viva");
	public static final Map<String, Block> BLOCOS = new LinkedHashMap<>();
	/** Blocos e páginas, na ordem da aba do criativo. */
	public static final List<Item> ITENS = new ArrayList<>();
	public static final int PAGINAS = 5, NIVEL = 80, FUNDO = 6;
	public static Block ancora;
	/** O último lugar firme de cada um, para quem cair. */
	private static final Map<UUID, Vec3d> FIRME = new HashMap<>();
	private static final Map<UUID, Long> AVISADO = new HashMap<>();

	private Reino() {}

	public static RegistryKey<Biome> bioma(String n) {
		return RegistryKey.of(RegistryKeys.BIOME, SwordMasters.id(n));
	}

	// ---------- blocos ----------
	private static AbstractBlock.Settings pedra(MapColor c, float dura) {
		return AbstractBlock.Settings.create().mapColor(c).requiresTool().strength(dura, 6).sounds(BlockSoundGroup.DEEPSLATE);
	}

	private static AbstractBlock.Settings terra(MapColor c, BlockSoundGroup som) {
		return AbstractBlock.Settings.create().mapColor(c).strength(0.6f).sounds(som);
	}

	private static Block por(String nome, Block b) {
		Registry.register(Registries.BLOCK, SwordMasters.id(nome), b);
		ITENS.add(Registry.register(Registries.ITEM, SwordMasters.id(nome), new BlockItem(b, new Item.Settings())));
		BLOCOS.put(nome, b);
		return b;
	}

	/** Só fica de pé no chão do Reino ou em terra comum. */
	private static final class Planta extends PlantBlock {
		private static final com.mojang.serialization.MapCodec<Planta> CODEC = createCodec(Planta::new);
		private static final VoxelShape FORMA = Block.createCuboidShape(2, 0, 2, 14, 13, 14);

		Planta(Settings s) {
			super(s);
		}

		@Override
		protected com.mojang.serialization.MapCodec<? extends PlantBlock> getCodec() {
			return CODEC;
		}

		@Override
		protected VoxelShape getOutlineShape(BlockState s, BlockView m, BlockPos p, ShapeContext c) {
			return FORMA;
		}

		@Override
		protected boolean canPlantOnTop(BlockState s, BlockView m, BlockPos p) {
			return s.isIn(net.minecraft.registry.tag.BlockTags.DIRT) || s.isOf(BLOCOS.get("chao_cristal")) || s.isOf(BLOCOS.get("cinza_viva"));
		}
	}

	private static AbstractBlock.Settings mato(MapColor c, int luz) {
		return AbstractBlock.Settings.create().mapColor(c).noCollision().breakInstantly().sounds(BlockSoundGroup.GRASS).luminance(s -> luz).pistonBehavior(PistonBehavior.DESTROY);
	}

	public static void registrar() {
		por("rocha_partida", new Block(pedra(MapColor.LIGHT_BLUE_GRAY, 2)));
		por("tijolos_partidos", new Block(pedra(MapColor.LIGHT_BLUE_GRAY, 2.4f)));
		por("rocha_entalhada", new Block(pedra(MapColor.LIGHT_BLUE_GRAY, 2.4f).luminance(s -> 5)));
		por("terra_partida", new Block(terra(MapColor.TERRACOTTA_BLUE, BlockSoundGroup.ROOTED_DIRT)));
		por("grama_prata", new Block(terra(MapColor.PALE_GREEN, BlockSoundGroup.GRASS)));
		por("grama_rubra", new Block(terra(MapColor.TERRACOTTA_RED, BlockSoundGroup.GRASS)));
		por("cinza_viva", new Block(terra(MapColor.BLACK, BlockSoundGroup.SAND)));
		por("chao_cristal", new Block(pedra(MapColor.LIGHT_BLUE, 1.2f).sounds(BlockSoundGroup.AMETHYST_BLOCK)));
		por("cristal_partido", new TransparentBlock(pedra(MapColor.PURPLE, 0.8f).sounds(BlockSoundGroup.AMETHYST_CLUSTER).nonOpaque().luminance(s -> 9).allowsSpawning((s, m, p, t) -> false).solidBlock((s, m, p) -> false).suffocates((s, m, p) -> false).blockVision((s, m, p) -> false)));
		por("brasa_viva", new Block(pedra(MapColor.BRIGHT_RED, 1.2f).sounds(BlockSoundGroup.NETHERRACK).luminance(s -> 12)));
		por("minerio_reinita", new ExperienceDroppingBlock(UniformIntProvider.create(4, 9), pedra(MapColor.LIGHT_BLUE_GRAY, 3.5f)));
		for (String t : List.of("prata", "rubro")) {
			boolean prata = t.equals("prata");
			por("tronco_" + t, new PillarBlock(AbstractBlock.Settings.create().mapColor(prata ? MapColor.OFF_WHITE : MapColor.TERRACOTTA_RED).strength(2).sounds(BlockSoundGroup.CHERRY_WOOD).burnable()));
			por("tabuas_" + t, new Block(AbstractBlock.Settings.create().mapColor(prata ? MapColor.OFF_WHITE : MapColor.TERRACOTTA_RED).strength(2, 3).sounds(BlockSoundGroup.CHERRY_WOOD).burnable()));
			por("folhas_" + t, new LeavesBlock(AbstractBlock.Settings.create().mapColor(prata ? MapColor.LIGHT_BLUE : MapColor.RED).strength(0.2f).ticksRandomly().sounds(BlockSoundGroup.CHERRY_LEAVES).nonOpaque()
					.allowsSpawning((s, m, p, e) -> false).suffocates((s, m, p) -> false).blockVision((s, m, p) -> false).burnable().pistonBehavior(PistonBehavior.DESTROY).solidBlock((s, m, p) -> false)));
		}
		por("capim_prata", new Planta(mato(MapColor.PALE_GREEN, 0).replaceable()));
		por("flor_lamina", new Planta(mato(MapColor.OFF_WHITE, 4)));
		por("broto_brasa", new Planta(mato(MapColor.ORANGE, 8)));
		por("dente_cristal", new Planta(mato(MapColor.LIGHT_BLUE, 6).sounds(BlockSoundGroup.AMETHYST_CLUSTER)));
		ancora = por("ancora_fenda", new Ancora());
		PortalReino.registrar();
		for (int i = 1; i <= PAGINAS; i++) ITENS.add(Registry.register(Registries.ITEM, SwordMasters.id("pagina_rei_" + i), new Pagina(i)));
		Registry.register(Registries.FEATURE, SwordMasters.id("espigao_cristal"), new Espigao());
		Registry.register(Registries.FEATURE, SwordMasters.id("espada_petrea"), new EspadaPetrea());
		Registry.register(Registries.FEATURE, SwordMasters.id("coluna_brasa"), new ColunaBrasa());
	}

	private static BlockState b(String n) {
		return BLOCOS.get(n).getDefaultState();
	}

	// ---------- o que cresce ----------
	private abstract static class Coisa extends Feature<DefaultFeatureConfig> {
		Coisa() {
			super(DefaultFeatureConfig.CODEC);
		}

		static void bloco(StructureWorldAccess m, BlockPos q, BlockState s) {
			BlockState t = m.getBlockState(q);
			if (t.isAir() || t.isReplaceable() || BLOCOS.containsValue(t.getBlock())) m.setBlockState(q, s, Block.NOTIFY_LISTENERS);
		}
	}

	/** Agulha de cristal inclinada, que afina até a ponta. */
	private static final class Espigao extends Coisa {
		@Override
		public boolean generate(FeatureContext<DefaultFeatureConfig> c) {
			Random r = c.getRandom();
			int h = 4 + r.nextInt(r.nextInt(5) == 0 ? 16 : 7);
			double g = 0.8 + h * 0.13, ax = (r.nextDouble() - 0.5) * 0.5, az = (r.nextDouble() - 0.5) * 0.5;
			for (int y = -2; y < h; y++) {
				double raio = g * (1 - (double) Math.max(0, y) / h);
				int k = (int) Math.ceil(raio);
				for (int x = -k; x <= k; x++) for (int z = -k; z <= k; z++) {
					if (x * x + z * z > raio * raio + 0.3) continue;
					bloco(c.getWorld(), c.getOrigin().add((int) Math.round(x + ax * y), y, (int) Math.round(z + az * y)), x * x + z * z < 1 && h > 6 ? Blocks.AMETHYST_BLOCK.getDefaultState() : b("cristal_partido"));
				}
			}
			return true;
		}
	}

	/** Espada de gigante cravada no chão desde o dia do corte. */
	private static final class EspadaPetrea extends Coisa {
		@Override
		public boolean generate(FeatureContext<DefaultFeatureConfig> c) {
			Random r = c.getRandom();
			boolean lado = r.nextBoolean(), viva = r.nextInt(3) == 0;
			int h = 6 + r.nextInt(8), pende = r.nextInt(3) - 1;
			BlockState aco = (viva ? Blocks.IRON_BLOCK : Blocks.POLISHED_ANDESITE).getDefaultState(), guarda = (viva ? Blocks.WAXED_CUT_COPPER : Blocks.WAXED_WEATHERED_CUT_COPPER).getDefaultState();
			for (int y = -3; y <= h + 5; y++) {
				int torto = pende * Math.max(0, y) / 5, meia = y < h ? 1 : y == h ? 3 : y == h + 5 ? 1 : 0;
				for (int k = -meia; k <= meia; k++) {
					BlockPos q = c.getOrigin().add(lado ? k + torto : torto / 2, y, lado ? torto / 2 : k + torto);
					BlockState s = y < h ? k == 0 && viva && y > 0 ? b("cristal_partido") : aco : y == h || y == h + 5 ? guarda : Blocks.DARK_OAK_LOG.getDefaultState();
					bloco(c.getWorld(), q, s);
				}
			}
			return true;
		}
	}

	/** Colunas de basalto com a ponta em brasa. */
	private static final class ColunaBrasa extends Coisa {
		@Override
		public boolean generate(FeatureContext<DefaultFeatureConfig> c) {
			Random r = c.getRandom();
			for (int i = 0; i < 5 + r.nextInt(6); i++) {
				int x = r.nextInt(7) - 3, z = r.nextInt(7) - 3, h = Math.max(1, 7 - Math.abs(x) - Math.abs(z) + r.nextInt(4) - 1);
				for (int y = -3; y < h; y++) bloco(c.getWorld(), c.getOrigin().add(x, y, z), y == h - 1 && r.nextInt(3) > 0 ? b("brasa_viva") : Blocks.POLISHED_BASALT.getDefaultState());
			}
			return true;
		}
	}

	// ---------- páginas ----------
	private static final class Pagina extends Item {
		private final int n;

		Pagina(int n) {
			super(new Settings().maxCount(1).rarity(Rarity.RARE));
			this.n = n;
		}

		@Override
		public TypedActionResult<ItemStack> use(World m, PlayerEntity p, Hand h) {
			ItemStack s = p.getStackInHand(h);
			if (m.isClient) return TypedActionResult.success(s, true);
			Ficha f = Niveis.de(p);
			boolean nova = f.fez.add("pagina_" + n);
			p.sendMessage(s.getName().copy().formatted(Formatting.GOLD), false);
			p.sendMessage(Text.translatable("swordmasters.pagina." + n).formatted(Formatting.ITALIC, Formatting.GRAY), false);
			p.sendMessage(Text.translatable("swordmasters.pagina.conta", lidas(f)).formatted(Formatting.DARK_PURPLE), false);
			m.playSound(null, p.getBlockPos(), com.swordmasters.Sons.no(SoundEvents.ITEM_BOOK_PAGE_TURN), SoundCategory.PLAYERS, 1, 0.8f);
			if (nova) Niveis.salvar(p);
			p.getItemCooldownManager().set(this, 20);
			return TypedActionResult.success(s, false);
		}

		@Override
		public void appendTooltip(ItemStack s, TooltipContext c, List<Text> l, TooltipType t) {
			l.add(Text.translatable("swordmasters.pagina.dica").formatted(Formatting.GRAY));
		}
	}

	public static int lidas(Ficha f) {
		int k = 0;
		for (int i = 1; i <= PAGINAS; i++) if (f.fez.contains("pagina_" + i)) k++;
		return k;
	}

	// ---------- ida e volta ----------
	private static final class Ancora extends Block {
		private static final VoxelShape FORMA = Block.createCuboidShape(1, 0, 1, 15, 16, 15);

		Ancora() {
			super(AbstractBlock.Settings.create().mapColor(MapColor.PURPLE).strength(3, 1200).requiresTool().sounds(BlockSoundGroup.LODESTONE).luminance(s -> 12).nonOpaque());
		}

		@Override
		protected VoxelShape getOutlineShape(BlockState s, BlockView m, BlockPos p, ShapeContext c) {
			return FORMA;
		}

		@Override
		protected ActionResult onUse(BlockState s, World m, BlockPos pos, PlayerEntity p, BlockHitResult hit) {
			if (p instanceof ServerPlayerEntity q) usar(q, pos);
			return ActionResult.success(m.isClient);
		}

		@Override
		public void randomDisplayTick(BlockState s, World m, BlockPos p, Random r) {
			for (int i = 0; i < 2; i++) {
				double a = r.nextDouble() * 6.283;
				m.addParticle(Po.de(i == 0 ? "runa" : "faisca", 0xB070FF, 0.9f), p.getX() + 0.5 + Math.cos(a) * 0.8, p.getY() + 0.3 + r.nextDouble(), p.getZ() + 0.5 + Math.sin(a) * 0.8, -Math.cos(a) * 0.03, 0.01, -Math.sin(a) * 0.03);
			}
		}
	}

	static void usar(ServerPlayerEntity p, BlockPos pos) {
		ServerWorld m = p.getServerWorld();
		boolean la = m.getRegistryKey() == MUNDO;
		if (!la && m.getRegistryKey() != World.OVERWORLD) {
			Barra.avisar(p, Text.translatable("swordmasters.reino.outro"));
			return;
		}
		if (p.hasVehicle() || p.hasPortalCooldown()) return;
		long agora = com.swordmasters.Agenda.agora();
		if (!la && Niveis.de(p).nivel < NIVEL && !p.isCreative() && agora - AVISADO.getOrDefault(p.getUuid(), -9999L) > 200) {
			AVISADO.put(p.getUuid(), agora);
			Barra.avisar(p, Text.translatable("swordmasters.reino.fraco").formatted(Formatting.YELLOW));
			return;
		}
		if (la) voltar(p);
		else ir(p, pos);
	}

	/** Leva para o mesmo ponto do Reino, na terra firme mais próxima, com uma âncora para voltar. */
	public static boolean ir(ServerPlayerEntity p, BlockPos de) {
		ServerWorld r = p.getServer().getWorld(MUNDO);
		if (r == null) return false;
		Ficha f = Niveis.de(p);
		f.ancora = p.getX() + " " + p.getY() + " " + p.getZ() + " " + p.getYaw();
		BlockPos c = chegada(r, de);
		pular(p, r, Vec3d.ofBottomCenter(c), p.getYaw());
		Missoes.anotar(p, "reino");
		Niveis.salvar(p);
		Titulo.mostrar(p, Text.translatable("swordmasters.reino.entrou").formatted(Formatting.LIGHT_PURPLE), Text.translatable("swordmasters.reino.entrou.sub").formatted(Formatting.GRAY), 3);
		return true;
	}

	/** O lugar de onde a pessoa saiu: x, y, z e para onde olhava. */
	private static double[] volta(ServerPlayerEntity p, ServerWorld m) {
		try {
			String[] c = Niveis.de(p).ancora.split(" ");
			if (c.length == 4) return new double[]{Double.parseDouble(c[0]), Double.parseDouble(c[1]), Double.parseDouble(c[2]), Float.parseFloat(c[3])};
		} catch (NumberFormatException e) {
			// anotação estragada: vale o ponto inicial do mundo
		}
		Vec3d q = Vec3d.ofBottomCenter(m.getTopPosition(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, m.getSpawnPos()));
		return new double[]{q.x, q.y, q.z, p.getYaw()};
	}

	private static void voltar(ServerPlayerEntity p) {
		ServerWorld m = p.getServer().getOverworld();
		double[] v = volta(p, m);
		pular(p, m, new Vec3d(v[0], v[1], v[2]), (float) v[3]);
		Titulo.mostrar(p, Text.literal(" "), Text.translatable("swordmasters.reino.voltou").formatted(Formatting.GREEN), 1.5);
	}

	private static void pular(ServerPlayerEntity p, ServerWorld m, Vec3d q, float giro) {
		Util.som(p.getServerWorld(), "block.end_portal_frame.fill", p.getPos(), 0.6, 1.5);
		p.stopRiding();
		p.teleport(m, q.x, q.y + 0.05, q.z, giro, 0);
		p.fallDistance = 0;
		p.resetPortalCooldown();
		FIRME.put(p.getUuid(), q);
		Util.som(m, "entity.enderman.teleport", q, 0.7, 1);
		Util.onda(m, com.swordmasters.Elemento.VAZIO, q, 5);
	}

	/** Para onde o portal leva: do mundo normal para o Reino, e do Reino para onde se entrou. */
	static net.minecraft.world.TeleportTarget destino(ServerPlayerEntity p, BlockPos portal) {
		ServerWorld m = p.getServerWorld(), r = p.getServer().getWorld(MUNDO);
		if (r == null) return null;
		if (m.getRegistryKey() == MUNDO) {
			ServerWorld w = p.getServer().getOverworld();
			double[] v = volta(p, w);
			return new net.minecraft.world.TeleportTarget(w, new Vec3d(v[0], v[1] + 0.05, v[2]), Vec3d.ZERO, (float) v[3], 0, e -> {
				p.fallDistance = 0;
				Util.som(w, "entity.enderman.teleport", p.getPos(), 0.7, 1);
				Titulo.mostrar(p, Text.literal(" "), Text.translatable("swordmasters.reino.voltou").formatted(Formatting.GREEN), 1.5);
			});
		}
		if (m.getRegistryKey() != World.OVERWORLD) return null;
		Niveis.de(p).ancora = p.getX() + " " + p.getY() + " " + p.getZ() + " " + p.getYaw();
		Vec3d q = Vec3d.ofBottomCenter(chegadaPortal(r, portal));
		return new net.minecraft.world.TeleportTarget(r, q.add(0, 0.05, 0), Vec3d.ZERO, 0, 0, e -> {
			p.fallDistance = 0;
			FIRME.put(p.getUuid(), q);
			Util.som(r, "entity.enderman.teleport", q, 0.7, 1);
			Missoes.anotar(p, "reino");
			Niveis.salvar(p);
			Titulo.mostrar(p, Text.translatable("swordmasters.reino.entrou").formatted(Formatting.LIGHT_PURPLE), Text.translatable("swordmasters.reino.entrou.sub").formatted(Formatting.GRAY), 3);
		});
	}

	/** Na frente de um portal que já exista por perto, ou de um novo. */
	private static BlockPos chegadaPortal(ServerWorld r, BlockPos de) {
		BlockPos c = terraFirme(r, de);
		for (BlockPos q : BlockPos.iterate(c.add(-24, -24, -24), c.add(24, 24, 24))) {
			if (!r.isChunkLoaded(q.getX() >> 4, q.getZ() >> 4) || !r.getBlockState(q).isOf(PortalReino.bloco)) continue;
			boolean x = r.getBlockState(q).get(PortalReino.EIXO) == Direction.Axis.X;
			for (int lado : new int[]{2, -2}) {
				BlockPos f = x ? q.add(0, 0, lado) : q.add(lado, 0, 0);
				if (r.isAir(f) && r.isAir(f.up()) && r.getBlockState(f.down()).isSideSolidFullSquare(r, f.down(), Direction.UP)) return f.toImmutable();
			}
			return q.toImmutable();
		}
		for (int x = -3; x <= 3; x++) for (int z = -4; z <= 2; z++) {
			r.setBlockState(c.add(x, -1, z), b(Math.abs(x) == 3 || z == -4 || z == 2 ? "tijolos_partidos" : "rocha_entalhada"));
			for (int y = 0; y < 6; y++) if (!r.isAir(c.add(x, y, z))) r.setBlockState(c.add(x, y, z), Blocks.AIR.getDefaultState());
		}
		PortalReino.erguer(r, c.add(0, 0, -2));
		return c;
	}

	/** Onde o jogador aparece: ao lado de uma âncora já posta por perto ou de uma nova. */
	static BlockPos chegada(ServerWorld r, BlockPos de) {
		BlockPos melhor = terraFirme(r, de);
		for (BlockPos q : BlockPos.iterate(melhor.add(-24, -24, -24), melhor.add(24, 24, 24)))
			if (r.isChunkLoaded(q.getX() >> 4, q.getZ() >> 4) && r.getBlockState(q).isOf(ancora) && r.isAir(q.add(0, 0, 2)) && r.isAir(q.add(0, 1, 2)) && !r.isAir(q.add(0, -1, 2))) return q.add(0, 0, 2).toImmutable();
		for (int x = -2; x <= 2; x++) for (int z = -3; z <= 2; z++) {
			r.setBlockState(melhor.add(x, -1, z), b(Math.abs(x) == 2 || z == -3 || z == 2 ? "tijolos_partidos" : "rocha_entalhada"));
			for (int y = 0; y < 4; y++) if (!r.isAir(melhor.add(x, y, z))) r.setBlockState(melhor.add(x, y, z), Blocks.AIR.getDefaultState());
		}
		r.setBlockState(melhor.add(0, 0, -2), ancora.getDefaultState());
		return melhor;
	}

	/** O chão firme mais perto deste ponto do mundo normal. */
	private static BlockPos terraFirme(ServerWorld r, BlockPos de) {
		BlockPos melhor = null;
		for (int volta = 0; volta <= 10 && melhor == null; volta++) for (int k = 0; k < Math.max(1, volta * 6) && melhor == null; k++) {
			double a = Math.PI * 2 * k / Math.max(1, volta * 6);
			int x = de.getX() + (int) Math.round(Math.cos(a) * volta * 16), z = de.getZ() + (int) Math.round(Math.sin(a) * volta * 16);
			r.getChunk(x >> 4, z >> 4);
			int y = r.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z);
			BlockPos q = new BlockPos(x, y, z);
			if (y > 40 && y < 150 && r.getBlockState(q.down()).isSideSolidFullSquare(r, q.down(), Direction.UP) && r.getFluidState(q).isEmpty()) melhor = q;
		}
		return melhor == null ? new BlockPos(de.getX(), 100, de.getZ()) : melhor;
	}

	/** A cada 5 ticks: guarda o chão firme e devolve quem caiu no vazio, por um preço. */
	public static void passar(MinecraftServer sv) {
		ServerWorld r = sv.getWorld(MUNDO);
		if (r == null) return;
		for (ServerPlayerEntity p : List.copyOf(r.getPlayers())) {
			if (p.isSpectator() || !p.isAlive()) continue;
			if (p.isOnGround() && p.getY() > 20 && r.getBlockState(p.getBlockPos().down()).isSideSolidFullSquare(r, p.getBlockPos().down(), Direction.UP)) FIRME.put(p.getUuid(), p.getPos());
			if (p.getY() > FUNDO) continue;
			resgatar(p, r);
		}
	}

	static void resgatar(ServerPlayerEntity p, ServerWorld r) {
		Vec3d q = FIRME.get(p.getUuid());
		// se o chão guardado sumiu, cair de novo nele não teria fim
		if (q == null || r.getBlockState(BlockPos.ofFloored(q).down()).getCollisionShape(r, BlockPos.ofFloored(q).down()).isEmpty()) q = Vec3d.ofBottomCenter(chegada(r, p.getBlockPos()));
		p.stopRiding();
		p.setVelocity(Vec3d.ZERO);
		p.velocityModified = true;
		p.teleport(r, q.x, q.y + 0.1, q.z, p.getYaw(), 0);
		p.fallDistance = 0;
		if (!p.isCreative()) p.setHealth(Math.max(1, p.getHealth() - p.getMaxHealth() * 0.35f));
		Util.som(r, "entity.player.hurt_freeze", q, 0.6, 1);
		Util.onda(r, com.swordmasters.Elemento.VAZIO, q, 4);
		Barra.avisar(p, Text.translatable("swordmasters.reino.vazio").formatted(Formatting.LIGHT_PURPLE));
	}

	public static void esquecer(UUID id) {
		FIRME.remove(id);
		AVISADO.remove(id);
	}

	public static void limpar() {
		PortalReino.limpar();
		FIRME.clear();
		AVISADO.clear();
	}
}
