package com.swordmasters.mundo;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.structure.StructureContext;
import net.minecraft.structure.StructurePiece;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.Heightmap;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.gen.StructureAccessor;
import net.minecraft.world.gen.chunk.ChunkGenerator;

/** Uma rua da vila: acompanha o terreno e vira ponte em cima da água. */
public class PecaRua extends StructurePiece {
	private final String estilo;

	public PecaRua(BlockBox b, String estilo) {
		super(Lugares.RUA, 0, b);
		this.estilo = estilo;
	}

	public PecaRua(NbtCompound n) {
		super(Lugares.RUA, n);
		estilo = n.getString("estilo");
	}

	@Override
	protected void writeNbt(StructureContext c, NbtCompound n) {
		n.putString("estilo", estilo);
	}

	private BlockState piso(BlockState s, Random r) {
		if (estilo.equals("deserto")) return r.nextInt(4) == 0 ? Blocks.CUT_SANDSTONE.getDefaultState() : Blocks.SMOOTH_SANDSTONE.getDefaultState();
		if (r.nextInt(5) == 0) return Blocks.GRAVEL.getDefaultState();
		return s.isOf(Blocks.GRASS_BLOCK) || s.isOf(Blocks.DIRT) || s.isOf(Blocks.COARSE_DIRT) || s.isOf(Blocks.PODZOL) || s.isOf(Blocks.SNOW_BLOCK) ? Blocks.DIRT_PATH.getDefaultState() : Blocks.COBBLESTONE.getDefaultState();
	}

	@Override
	public void generate(StructureWorldAccess m, StructureAccessor a, ChunkGenerator g, Random r, BlockBox chunk, ChunkPos cp, BlockPos pivo) {
		BlockBox b = getBoundingBox();
		BlockPos.Mutable q = new BlockPos.Mutable();
		for (int x = Math.max(b.getMinX(), chunk.getMinX()); x <= Math.min(b.getMaxX(), chunk.getMaxX()); x++)
			for (int z = Math.max(b.getMinZ(), chunk.getMinZ()); z <= Math.min(b.getMaxZ(), chunk.getMaxZ()); z++) {
				int y = m.getTopY(Heightmap.Type.WORLD_SURFACE_WG, x, z) - 1;
				if (y < b.getMinY() || y > b.getMaxY()) continue;
				BlockState s = m.getBlockState(q.set(x, y, z));
				// neve fina ou mato por cima do chão
				if (s.isReplaceable() && s.getFluidState().isEmpty()) {
					m.setBlockState(q, Blocks.AIR.getDefaultState(), Block.NOTIFY_LISTENERS);
					s = m.getBlockState(q.set(x, --y, z));
				}
				m.setBlockState(q, s.getFluidState().isEmpty() ? piso(s, r) : Blocks.OAK_PLANKS.getDefaultState(), Block.NOTIFY_LISTENERS);
			}
	}
}
