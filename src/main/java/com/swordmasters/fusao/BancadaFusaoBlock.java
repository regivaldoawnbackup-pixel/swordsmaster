package com.swordmasters.fusao;

import com.swordmasters.nivel.Missoes;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.screen.NamedScreenHandlerFactory;
import net.minecraft.screen.ScreenHandlerContext;
import net.minecraft.screen.SimpleNamedScreenHandlerFactory;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class BancadaFusaoBlock extends Block {
	public BancadaFusaoBlock(Settings config) {
		super(config);
	}

	@Override
	protected ActionResult onUse(BlockState estado, World mundo, BlockPos pos, PlayerEntity p, BlockHitResult hit) {
		if (mundo.isClient) return ActionResult.SUCCESS;
		Missoes.anotar(p, "bancada");
		p.openHandledScreen(estado.createScreenHandlerFactory(mundo, pos));
		return ActionResult.CONSUME;
	}

	@Override
	protected NamedScreenHandlerFactory createScreenHandlerFactory(BlockState estado, World mundo, BlockPos pos) {
		return new SimpleNamedScreenHandlerFactory((id, inv, p) -> new FusaoScreenHandler(id, inv, ScreenHandlerContext.create(mundo, pos)), getName());
	}
}
