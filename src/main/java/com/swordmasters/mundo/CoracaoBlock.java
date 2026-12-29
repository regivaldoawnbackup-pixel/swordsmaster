package com.swordmasters.mundo;

import com.swordmasters.Po;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

import java.util.List;

/** O Coração da Fortaleza: onde ele é posto, ela nasce. */
public class CoracaoBlock extends Block {
	private static final VoxelShape FORMA = createCuboidShape(1, 0, 1, 15, 16, 15);

	public CoracaoBlock(Settings s) {
		super(s);
	}

	@Override
	protected VoxelShape getOutlineShape(BlockState s, BlockView m, BlockPos p, ShapeContext c) {
		return FORMA;
	}

	@Override
	public void onPlaced(World m, BlockPos p, BlockState s, LivingEntity quem, ItemStack i) {
		super.onPlaced(m, p, s, quem, i);
		if (!(m instanceof ServerWorld w)) return;
		if (quem instanceof ServerPlayerEntity j && Fortaleza.fundar(w, p, j)) return;
		w.removeBlock(p, false);
		if (quem instanceof PlayerEntity j && !j.isCreative()) j.getInventory().offerOrDrop(new ItemStack(this));
	}

	@Override
	protected ActionResult onUse(BlockState b, World m, BlockPos pos, PlayerEntity p, BlockHitResult hit) {
		if (p instanceof ServerPlayerEntity s) Fortaleza.abrir(s, pos);
		return ActionResult.success(m.isClient);
	}

	@Override
	protected void onStateReplaced(BlockState s, World m, BlockPos p, BlockState novo, boolean movido) {
		if (!s.isOf(novo.getBlock()) && m instanceof ServerWorld w) Fortaleza.caiu(w, p);
		super.onStateReplaced(s, m, p, novo, movido);
	}

	@Override
	public void appendTooltip(ItemStack s, Item.TooltipContext c, List<Text> l, TooltipType t) {
		l.add(Text.translatable("swordmasters.ft.dica").formatted(Formatting.GRAY));
		l.add(Text.translatable("swordmasters.ft.dica2").formatted(Formatting.DARK_GRAY));
	}

	@Override
	public void randomDisplayTick(BlockState e, World m, BlockPos p, Random r) {
		double g = r.nextDouble() * Math.PI * 2;
		m.addParticle(Po.de("faisca", 0x8FE8FF, 0.9f), p.getX() + 0.5 + Math.cos(g) * 0.6, p.getY() + 0.5 + r.nextDouble() * 0.7, p.getZ() + 0.5 + Math.sin(g) * 0.6, 0, 0.03, 0);
		if (r.nextInt(4) == 0) m.addParticle(Po.de("runa", 0x5AA8FF, 0.9f), p.getX() + 0.5, p.getY() + 1.1, p.getZ() + 0.5, 0, 0.04, 0);
	}
}
