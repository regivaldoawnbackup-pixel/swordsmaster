package com.swordmasters.mundo;

import com.mojang.serialization.MapCodec;
import com.swordmasters.Dados;
import com.swordmasters.SwordMasters;
import net.fabricmc.fabric.api.registry.FlammableBlockRegistry;
import net.fabricmc.fabric.api.registry.StrippableBlockRegistry;
import net.minecraft.block.*;
import net.minecraft.block.piston.PistonBehavior;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.TallBlockItem;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.util.StringIdentifiable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Pedras, madeiras, telhas, vitrais e enfeites de construção, lidos de construcao.txt. */
public final class Construcao {
	public static final Map<String, Block> BLOCOS = new LinkedHashMap<>();
	public static final List<Item> ITENS = new ArrayList<>();
	/** Classe de cada um no arquivo, para o cliente escolher como desenhar. */
	public static final Map<String, String> CLASSE = new LinkedHashMap<>();
	private static final Map<String, MapColor> CORES = Map.ofEntries(Map.entry("LIGHT_BLUE_GRAY", MapColor.LIGHT_BLUE_GRAY), Map.entry("OFF_WHITE", MapColor.OFF_WHITE), Map.entry("PURPLE", MapColor.PURPLE),
			Map.entry("PALE_YELLOW", MapColor.PALE_YELLOW), Map.entry("TERRACOTTA_BLACK", MapColor.TERRACOTTA_BLACK), Map.entry("LIGHT_BLUE", MapColor.LIGHT_BLUE), Map.entry("EMERALD_GREEN", MapColor.EMERALD_GREEN),
			Map.entry("DARK_RED", MapColor.DARK_RED), Map.entry("TERRACOTTA_RED", MapColor.TERRACOTTA_RED), Map.entry("COLOR_BLUE", MapColor.BLUE), Map.entry("COLOR_RED", MapColor.RED), Map.entry("COLOR_GREEN", MapColor.GREEN),
			Map.entry("COLOR_PURPLE", MapColor.PURPLE), Map.entry("COLOR_BLACK", MapColor.BLACK), Map.entry("COLOR_YELLOW", MapColor.YELLOW), Map.entry("GOLD", MapColor.GOLD), Map.entry("BLACK", MapColor.BLACK));

	private Construcao() {}

	/** Em que ponto da fileira vertical o bloco está. */
	public enum Parte implements StringIdentifiable {
		SO("so"), BASE("base"), MEIO("meio"), TOPO("topo");

		public static final EnumProperty<Parte> P = EnumProperty.of("parte", Parte.class);
		private final String nome;

		Parte(String nome) {
			this.nome = nome;
		}

		@Override
		public String asString() {
			return nome;
		}

		static Parte de(boolean emCima, boolean embaixo) {
			return emCima ? embaixo ? MEIO : BASE : embaixo ? TOPO : SO;
		}
	}

	/** Coluna que se monta sozinha: base embaixo, fuste no meio e capitel em cima. */
	private static final class Pilar extends Block {
		private static final MapCodec<Pilar> CODEC = createCodec(Pilar::new);
		private static final VoxelShape FUSTE = createCuboidShape(3, 0, 3, 13, 16, 13), PE = createCuboidShape(0, 0, 0, 16, 5, 16), CAPITEL = createCuboidShape(0, 11, 0, 16, 16, 16);

		Pilar(Settings s) {
			super(s);
			setDefaultState(getDefaultState().with(Parte.P, Parte.SO));
		}

		@Override
		protected MapCodec<? extends Block> getCodec() {
			return CODEC;
		}

		@Override
		protected void appendProperties(StateManager.Builder<Block, BlockState> b) {
			b.add(Parte.P);
		}

		private BlockState certo(BlockState s, BlockView m, BlockPos p) {
			return s.with(Parte.P, Parte.de(m.getBlockState(p.up()).isOf(this), m.getBlockState(p.down()).isOf(this)));
		}

		@Override
		public BlockState getPlacementState(ItemPlacementContext c) {
			return certo(getDefaultState(), c.getWorld(), c.getBlockPos());
		}

		@Override
		protected BlockState getStateForNeighborUpdate(BlockState s, Direction d, BlockState v, WorldAccess m, BlockPos p, BlockPos q) {
			return d.getAxis().isVertical() ? certo(s, m, p) : s;
		}

		@Override
		protected VoxelShape getOutlineShape(BlockState s, BlockView m, BlockPos p, ShapeContext c) {
			return switch (s.get(Parte.P)) {
				case SO -> VoxelShapes.union(FUSTE, PE, CAPITEL);
				case BASE -> VoxelShapes.union(FUSTE, PE);
				case TOPO -> VoxelShapes.union(FUSTE, CAPITEL);
				default -> FUSTE;
			};
		}
	}

	/** Pano pendurado na parede; vários em fila viram um só, comprido. */
	private static final class Estandarte extends HorizontalFacingBlock {
		private static final MapCodec<Estandarte> CODEC = createCodec(Estandarte::new);
		private static final Map<Direction, VoxelShape> FORMA = Map.of(Direction.NORTH, createCuboidShape(0, 0, 13.5, 16, 16, 16), Direction.SOUTH, createCuboidShape(0, 0, 0, 16, 16, 2.5),
				Direction.WEST, createCuboidShape(13.5, 0, 0, 16, 16, 16), Direction.EAST, createCuboidShape(0, 0, 0, 2.5, 16, 16));

		Estandarte(Settings s) {
			super(s);
			setDefaultState(getDefaultState().with(FACING, Direction.NORTH).with(Parte.P, Parte.SO));
		}

		@Override
		protected MapCodec<? extends HorizontalFacingBlock> getCodec() {
			return CODEC;
		}

		@Override
		protected void appendProperties(StateManager.Builder<Block, BlockState> b) {
			b.add(FACING, Parte.P);
		}

		private boolean igual(BlockState s, BlockState o) {
			return o.isOf(this) && o.get(FACING) == s.get(FACING);
		}

		private BlockState certo(BlockState s, BlockView m, BlockPos p) {
			return s.with(Parte.P, Parte.de(igual(s, m.getBlockState(p.up())), igual(s, m.getBlockState(p.down()))));
		}

		@Override
		public BlockState getPlacementState(ItemPlacementContext c) {
			Direction d = c.getSide().getAxis().isHorizontal() ? c.getSide() : c.getHorizontalPlayerFacing().getOpposite();
			return certo(getDefaultState().with(FACING, d), c.getWorld(), c.getBlockPos());
		}

		@Override
		protected BlockState getStateForNeighborUpdate(BlockState s, Direction d, BlockState v, WorldAccess m, BlockPos p, BlockPos q) {
			return d.getAxis().isVertical() ? certo(s, m, p) : s;
		}

		@Override
		protected VoxelShape getOutlineShape(BlockState s, BlockView m, BlockPos p, ShapeContext c) {
			return FORMA.get(s.get(FACING));
		}
	}

	private static final class Estatua extends HorizontalFacingBlock {
		private static final MapCodec<Estatua> CODEC = createCodec(Estatua::new);
		private static final VoxelShape FORMA = VoxelShapes.union(createCuboidShape(1, 0, 1, 15, 6, 15), createCuboidShape(5, 6, 5, 11, 16, 11));

		Estatua(Settings s) {
			super(s);
			setDefaultState(getDefaultState().with(FACING, Direction.NORTH));
		}

		@Override
		protected MapCodec<? extends HorizontalFacingBlock> getCodec() {
			return CODEC;
		}

		@Override
		protected void appendProperties(StateManager.Builder<Block, BlockState> b) {
			b.add(FACING);
		}

		@Override
		public BlockState getPlacementState(ItemPlacementContext c) {
			return getDefaultState().with(FACING, c.getHorizontalPlayerFacing().getOpposite());
		}

		@Override
		protected VoxelShape getOutlineShape(BlockState s, BlockView m, BlockPos p, ShapeContext c) {
			return FORMA;
		}
	}

	/** Bacia de ferro com fogo: solta fumaça e queima quem pisa dentro. */
	private static final class Braseiro extends Block {
		private static final VoxelShape FORMA = VoxelShapes.union(createCuboidShape(5, 0, 5, 11, 7, 11), createCuboidShape(1.5, 7, 1.5, 14.5, 11, 14.5));
		private final boolean alma;

		Braseiro(Settings s, boolean alma) {
			super(s);
			this.alma = alma;
		}

		@Override
		protected VoxelShape getOutlineShape(BlockState s, BlockView m, BlockPos p, ShapeContext c) {
			return FORMA;
		}

		@Override
		public void onSteppedOn(World m, BlockPos p, BlockState s, Entity e) {
			if (!m.isClient && e instanceof LivingEntity && !e.bypassesSteppingEffects()) e.damage(m.getDamageSources().inFire(), 1);
			super.onSteppedOn(m, p, s, e);
		}

		@Override
		public void randomDisplayTick(BlockState s, World m, BlockPos p, Random r) {
			if (r.nextInt(12) == 0) m.playSound(p.getX() + 0.5, p.getY() + 0.7, p.getZ() + 0.5, SoundEvents.BLOCK_CAMPFIRE_CRACKLE, SoundCategory.BLOCKS, 0.4f, 0.8f + r.nextFloat() * 0.4f, false);
			double x = p.getX() + 0.3 + r.nextDouble() * 0.4, z = p.getZ() + 0.3 + r.nextDouble() * 0.4;
			m.addParticle(alma ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.FLAME, x, p.getY() + 0.8, z, 0, 0.02 + r.nextDouble() * 0.02, 0);
			if (r.nextInt(3) == 0) m.addParticle(ParticleTypes.SMOKE, x, p.getY() + 1.2, z, 0, 0.04, 0);
		}
	}

	private static final class Urna extends Block {
		private static final VoxelShape FORMA = VoxelShapes.union(createCuboidShape(3, 0, 3, 13, 11, 13), createCuboidShape(4.6, 11, 4.6, 11.4, 14, 11.4));

		Urna(Settings s) {
			super(s);
		}

		@Override
		protected VoxelShape getOutlineShape(BlockState s, BlockView m, BlockPos p, ShapeContext c) {
			return FORMA;
		}
	}

	private static BlockSoundGroup som(String s) {
		return switch (s) {
			case "madeira" -> BlockSoundGroup.CHERRY_WOOD;
			case "telha" -> BlockSoundGroup.DECORATED_POT;
			case "vidro" -> BlockSoundGroup.GLASS;
			case "ferro" -> BlockSoundGroup.NETHERITE;
			case "lampiao" -> BlockSoundGroup.LANTERN;
			case "la" -> BlockSoundGroup.WOOL;
			case "vaso" -> BlockSoundGroup.DECORATED_POT;
			default -> BlockSoundGroup.DEEPSLATE_BRICKS;
		};
	}

	private static Block criar(String classe, AbstractBlock.Settings s, String nome, Block base) {
		boolean prata = nome.endsWith("prata");
		return switch (classe) {
			case "escada" -> new StairsBlock(base.getDefaultState(), s) {};
			case "laje" -> new SlabBlock(s) {};
			case "muro" -> new WallBlock(s.solid()) {};
			case "eixo" -> new PillarBlock(s);
			case "cerca" -> new FenceBlock(s.solid());
			case "portao" -> new FenceGateBlock(WoodType.CHERRY, s.solid());
			case "porta" -> new DoorBlock(BlockSetType.CHERRY, s.nonOpaque().pistonBehavior(PistonBehavior.DESTROY)) {};
			case "alcapao" -> new TrapdoorBlock(BlockSetType.CHERRY, s.nonOpaque().allowsSpawning((a, b, c, d) -> false)) {};
			case "vidraca" -> new PaneBlock(s.nonOpaque()) {};
			case "lampiao" -> new LanternBlock(s.nonOpaque().solid().pistonBehavior(PistonBehavior.DESTROY)) {};
			case "pilar" -> new Pilar(s.nonOpaque());
			case "estandarte" -> new Estandarte(s.nonOpaque().noCollision());
			case "estatua" -> new Estatua(s.nonOpaque());
			case "braseiro" -> new Braseiro(s.nonOpaque(), nome.endsWith("alma"));
			case "urna" -> new Urna(s.nonOpaque());
			default -> new Block(s);
		};
	}

	public static void registrar() {
		for (String l : Dados.linhas("construcao.txt")) {
			String[] c = l.split(" ");
			int luz = Integer.parseInt(c[5]);
			boolean madeira = c[3].equals("madeira");
			AbstractBlock.Settings s = AbstractBlock.Settings.create().mapColor(CORES.getOrDefault(c[2], MapColor.STONE_GRAY)).strength(Float.parseFloat(c[4]), madeira ? 3 : 6).sounds(som(c[3]));
			if (luz > 0) s.luminance(e -> luz);
			if (madeira) s.burnable();
			else if (!List.of("vidro", "la", "vaso").contains(c[3])) s.requiresTool();
			Block base = c[6].equals("-") ? Blocks.STONE : BLOCOS.containsKey(c[6]) ? BLOCOS.get(c[6]) : Reino.BLOCOS.getOrDefault(c[6], Blocks.STONE);
			Block b = Registry.register(Registries.BLOCK, SwordMasters.id(c[0]), criar(c[1], s, c[0], base));
			BLOCOS.put(c[0], b);
			CLASSE.put(c[0], c[1]);
			ITENS.add(Registry.register(Registries.ITEM, SwordMasters.id(c[0]), c[1].equals("porta") ? new TallBlockItem(b, new Item.Settings()) : new BlockItem(b, new Item.Settings())));
			if (madeira && !c[1].equals("porta") && !c[1].equals("alcapao")) FlammableBlockRegistry.getDefaultInstance().add(b, 5, c[1].equals("eixo") ? 5 : 20);
			if (c[1].equals("eixo") && base instanceof PillarBlock) StrippableBlockRegistry.register(base, b);
		}
	}
}
