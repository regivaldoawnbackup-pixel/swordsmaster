package com.swordmasters.raridade;

import com.swordmasters.Po;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.screen.NamedScreenHandlerFactory;
import net.minecraft.screen.ScreenHandlerContext;
import net.minecraft.screen.SimpleNamedScreenHandlerFactory;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

/** Bancada de Criação ou de Infusão. */
public class MesaBlock extends Block {
	private static final VoxelShape FORMA = Block.createCuboidShape(0, 0, 0, 16, 13, 16);
	private final boolean infunde;

	public MesaBlock(boolean infunde, Settings s) {
		super(s);
		this.infunde = infunde;
	}

	@Override
	protected VoxelShape getOutlineShape(BlockState e, BlockView m, BlockPos p, ShapeContext c) {
		return FORMA;
	}

	@Override
	protected ActionResult onUse(BlockState e, World m, BlockPos pos, PlayerEntity p, BlockHitResult hit) {
		if (m.isClient) return ActionResult.SUCCESS;
		p.openHandledScreen(e.createScreenHandlerFactory(m, pos));
		return ActionResult.CONSUME;
	}

	@Override
	protected NamedScreenHandlerFactory createScreenHandlerFactory(BlockState e, World m, BlockPos pos) {
		return new SimpleNamedScreenHandlerFactory((id, inv, p) -> new MesaScreenHandler(infunde, id, inv, ScreenHandlerContext.create(m, pos)), getName());
	}

	@Override
	public void randomDisplayTick(BlockState e, World m, BlockPos p, Random r) {
		if (infunde) m.addParticle(Po.de("runa", 0xC06CFF, 0.8f), p.getX() + 0.2 + r.nextDouble() * 0.6, p.getY() + 0.9, p.getZ() + 0.2 + r.nextDouble() * 0.6, 0, 0.03, 0);
		else if (r.nextInt(3) == 0) m.addParticle(Po.de("brasa", 0xFFB040, 0.8f), p.getX() + 0.35 + r.nextDouble() * 0.3, p.getY() + 0.9, p.getZ() + 0.35 + r.nextDouble() * 0.3, 0, 0.02, 0);
	}
}
