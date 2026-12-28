package com.swordmasters.mundo;

import com.swordmasters.SwordMasters;
import com.swordmasters.monstro.Especie;
import com.swordmasters.monstro.Monstros;
import com.swordmasters.nivel.Bestiario;
import com.swordmasters.nivel.Ficha;
import com.swordmasters.nivel.Niveis;
import net.minecraft.block.Block;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.BlockState;
import net.minecraft.block.MapColor;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.sound.SoundCategory;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.IntProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.BlockMirror;
import net.minecraft.util.BlockRotation;
import net.minecraft.util.Formatting;
import net.minecraft.util.Rarity;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RotationPropertyHelper;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;

/** Estátua de um chefe vencido. A do Pesadelo é roxa e solta faíscas. */
public class TrofeuBlock extends Block implements BlockEntityProvider {
	public static final IntProperty GIRO = Properties.ROTATION;
	private static final VoxelShape FORMA = VoxelShapes.union(Block.createCuboidShape(2, 0, 2, 14, 5, 14), Block.createCuboidShape(4, 5, 4, 12, 16, 12));
	public static final List<TrofeuBlock> TODOS = new ArrayList<>();
	public static BlockEntityType<Estatua> TIPO;
	/** Espécie do modelo; o Soberano usa a forma verdadeira. */
	public final String chefe;
	public final boolean pesadelo;

	private TrofeuBlock(String chefe, boolean pesadelo) {
		super(Settings.create().mapColor(pesadelo ? MapColor.PURPLE : MapColor.BLACK).strength(1.5f, 1200).sounds(BlockSoundGroup.POLISHED_DEEPSLATE).nonOpaque().luminance(s -> pesadelo ? 9 : 4));
		this.chefe = chefe;
		this.pesadelo = pesadelo;
		setDefaultState(getDefaultState().with(GIRO, 0));
	}

	public static void registrar() {
		for (Especie e : Monstros.ESPECIES.values()) {
			if (!e.chefe() || e.id().equals("soberano")) continue;
			String n = "trofeu_" + (e.id().equals("soberano_2") ? "soberano" : e.id());
			for (boolean p : new boolean[]{false, true}) {
				TrofeuBlock b = Registry.register(Registries.BLOCK, SwordMasters.id(p ? n + "_pesadelo" : n), new TrofeuBlock(e.id(), p));
				Registry.register(Registries.ITEM, Registries.BLOCK.getId(b), new BlockItem(b, new Item.Settings().rarity(p ? Rarity.EPIC : Rarity.RARE).fireproof()));
				TODOS.add(b);
			}
		}
		TIPO = Registry.register(Registries.BLOCK_ENTITY_TYPE, SwordMasters.id("trofeu"), BlockEntityType.Builder.create(Estatua::new, TODOS.toArray(new Block[0])).build(null));
	}

	public static class Estatua extends BlockEntity {
		public Estatua(BlockPos p, BlockState s) {
			super(TIPO, p, s);
		}
	}

	@Override
	public BlockEntity createBlockEntity(BlockPos p, BlockState s) {
		return new Estatua(p, s);
	}

	@Override
	protected void appendProperties(StateManager.Builder<Block, BlockState> b) {
		b.add(GIRO);
	}

	@Override
	public BlockState getPlacementState(ItemPlacementContext c) {
		return getDefaultState().with(GIRO, RotationPropertyHelper.fromYaw(c.getPlayerYaw() + 180));
	}

	@Override
	protected BlockState rotate(BlockState s, BlockRotation r) {
		return s.with(GIRO, r.rotate(s.get(GIRO), 16));
	}

	@Override
	protected BlockState mirror(BlockState s, BlockMirror m) {
		return s.with(GIRO, m.mirror(s.get(GIRO), 16));
	}

	@Override
	protected VoxelShape getOutlineShape(BlockState s, BlockView m, BlockPos p, ShapeContext c) {
		return FORMA;
	}

	/** Com a mão, ele ruge e lembra as suas vitórias. */
	@Override
	protected ActionResult onUse(BlockState s, World m, BlockPos pos, PlayerEntity p, BlockHitResult hit) {
		if (!m.isClient) {
			Ficha f = Niveis.de(p);
			int t = f.recorde(chefe);
			Text nome = Text.translatable("entity.swordmasters." + chefe).formatted(Formatting.GOLD);
			com.swordmasters.Barra.avisar(p, t > 0 ? Text.translatable("swordmasters.trofeu.tempo", nome, Bestiario.abates(f, chefe), Revanche.tempo(t)) : Text.translatable("swordmasters.trofeu.vezes", nome, Bestiario.abates(f, chefe)));
			m.playSound(null, pos, com.swordmasters.Sons.de("chefe_surge"), SoundCategory.BLOCKS, 0.35f, pesadelo ? 1.2f : 1.6f);
		}
		return ActionResult.success(m.isClient);
	}

	@Override
	public void randomDisplayTick(BlockState s, World m, BlockPos p, net.minecraft.util.math.random.Random r) {
		if (pesadelo) m.addParticle(com.swordmasters.Po.de("runa", 0xC06CFF, 0.7f), p.getX() + 0.2 + r.nextDouble() * 0.6, p.getY() + 0.3 + r.nextDouble() * 1.2, p.getZ() + 0.2 + r.nextDouble() * 0.6, 0, 0.02, 0);
	}

	@Override
	public void appendTooltip(ItemStack s, Item.TooltipContext c, List<Text> l, TooltipType t) {
		l.add(Text.translatable("swordmasters.trofeu.dica").formatted(Formatting.GRAY));
	}
}
