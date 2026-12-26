package com.swordmasters.mundo;

import com.swordmasters.Barra;
import com.swordmasters.SwordMasters;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.MapColor;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.piston.PistonBehavior;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.ItemActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

/** Pedestal no meio da arena: recebe o selo e chama o chefe. */
public class PedestalBlock extends Block {
	private static final VoxelShape FORMA = createCuboidShape(0, 0, 0, 16, 15, 16);
	private final String chefe;

	public PedestalBlock(String chefe) {
		super(Settings.create().mapColor(MapColor.GOLD).strength(-1, 3_600_000).luminance(s -> 12).nonOpaque().dropsNothing().pistonBehavior(PistonBehavior.BLOCK));
		this.chefe = chefe;
	}

	@Override
	protected VoxelShape getOutlineShape(BlockState s, BlockView m, BlockPos p, ShapeContext c) {
		return FORMA;
	}

	@Override
	protected ItemActionResult onUseWithItem(ItemStack s, BlockState b, World m, BlockPos pos, PlayerEntity p, Hand h, BlockHitResult hit) {
		if (!s.isOf(Registries.ITEM.get(SwordMasters.id("selo_" + chefe)))) return ItemActionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
		if (m instanceof ServerWorld w && Lugares.invocar(w, p, chefe, pos)) s.decrementUnlessCreative(1, p);
		return ItemActionResult.success(m.isClient());
	}

	@Override
	protected ActionResult onUse(BlockState b, World m, BlockPos pos, PlayerEntity p, BlockHitResult hit) {
		if (!m.isClient()) Barra.avisar(p, Text.translatable("swordmasters.aviso.pedestal", Text.translatable("item.swordmasters.selo_" + chefe)));
		return ActionResult.success(m.isClient());
	}
}
