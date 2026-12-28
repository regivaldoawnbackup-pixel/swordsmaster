package com.swordmasters.oficina;

import com.swordmasters.Po;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.screen.NamedScreenHandlerFactory;
import net.minecraft.screen.ScreenHandlerContext;
import net.minecraft.screen.SimpleNamedScreenHandlerFactory;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.DirectionProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.util.ActionResult;
import net.minecraft.util.BlockMirror;
import net.minecraft.util.BlockRotation;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

/** Bancada de Desmonte e Espelho das Aparências. */
public class OficinaBlock extends Block {
	public static final DirectionProperty LADO = Properties.HORIZONTAL_FACING;
	private final boolean espelho;
	private final VoxelShape forma;

	public OficinaBlock(boolean espelho, Settings s) {
		super(s);
		this.espelho = espelho;
		forma = Block.createCuboidShape(0, 0, 0, 16, espelho ? 16 : 13, 16);
		setDefaultState(getDefaultState().with(LADO, Direction.NORTH));
	}

	@Override
	protected void appendProperties(StateManager.Builder<Block, BlockState> b) {
		b.add(LADO);
	}

	@Override
	public BlockState getPlacementState(ItemPlacementContext c) {
		return getDefaultState().with(LADO, c.getHorizontalPlayerFacing().getOpposite());
	}

	@Override
	protected BlockState rotate(BlockState e, BlockRotation r) {
		return e.with(LADO, r.rotate(e.get(LADO)));
	}

	@Override
	protected BlockState mirror(BlockState e, BlockMirror m) {
		return e.rotate(m.getRotation(e.get(LADO)));
	}

	@Override
	protected VoxelShape getOutlineShape(BlockState e, BlockView m, BlockPos p, ShapeContext c) {
		return forma;
	}

	@Override
	protected ActionResult onUse(BlockState e, World m, BlockPos pos, PlayerEntity p, BlockHitResult hit) {
		if (m.isClient) return ActionResult.SUCCESS;
		p.openHandledScreen(e.createScreenHandlerFactory(m, pos));
		return ActionResult.CONSUME;
	}

	@Override
	protected NamedScreenHandlerFactory createScreenHandlerFactory(BlockState e, World m, BlockPos pos) {
		var c = ScreenHandlerContext.create(m, pos);
		return new SimpleNamedScreenHandlerFactory((id, inv, p) -> espelho ? new AparenciaScreenHandler(id, inv, c) : new DesmonteScreenHandler(id, inv, c), getName());
	}

	@Override
	public void randomDisplayTick(BlockState e, World m, BlockPos p, Random r) {
		if (espelho) m.addParticle(Po.de("faisca", 0xBFE8FF, 0.7f), p.getX() + 0.2 + r.nextDouble() * 0.6, p.getY() + 0.5 + r.nextDouble() * 0.9, p.getZ() + 0.2 + r.nextDouble() * 0.6, 0, 0.015, 0);
		else if (r.nextInt(3) == 0) m.addParticle(Po.de("brasa", 0xFF8030, 0.7f), p.getX() + 0.3 + r.nextDouble() * 0.4, p.getY() + 0.85, p.getZ() + 0.3 + r.nextDouble() * 0.4, 0, 0.03, 0);
	}
}
