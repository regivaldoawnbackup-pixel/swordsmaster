package com.swordmasters.mundo;

import com.swordmasters.SwordMasters;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.FenceBlock;
import net.minecraft.block.PaneBlock;
import net.minecraft.block.WallBlock;
import net.minecraft.block.entity.LootableContainerBlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.structure.StructureContext;
import net.minecraft.structure.StructurePiece;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.gen.StructureAccessor;
import net.minecraft.world.gen.chunk.ChunkGenerator;

/** Põe os blocos da planta, um chunk de cada vez, junto com o mundo. */
public class PecaPlanta extends StructurePiece {
	private final String nome;
	private final BlockPos o;

	public PecaPlanta(String nome, BlockPos o) {
		super(Lugares.PECA, 0, caixa(Planta.de(nome), o));
		this.nome = nome;
		this.o = o;
	}

	public PecaPlanta(NbtCompound n) {
		super(Lugares.PECA, n);
		nome = n.getString("planta");
		o = new BlockPos(n.getInt("ox"), n.getInt("oy"), n.getInt("oz"));
	}

	private static BlockBox caixa(Planta p, BlockPos o) {
		int r = p.raio;
		for (int i = 0; i < p.ops.length; i += 7) for (int k : new int[]{1, 3, 4, 6}) r = Math.max(r, Math.abs(p.ops[i + k]));
		return new BlockBox(o.getX() - r, o.getY() - 12, o.getZ() - r, o.getX() + r, o.getY() + p.altura + 6, o.getZ() + r);
	}

	@Override
	protected void writeNbt(StructureContext c, NbtCompound n) {
		n.putString("planta", nome);
		n.putInt("ox", o.getX());
		n.putInt("oy", o.getY());
		n.putInt("oz", o.getZ());
	}

	@Override
	public void generate(StructureWorldAccess m, StructureAccessor a, ChunkGenerator g, Random r, BlockBox chunk, ChunkPos cp, BlockPos pivo) {
		Planta p = Planta.de(nome);
		BlockPos.Mutable q = new BlockPos.Mutable();
		if (p.base != null) {
			for (int x = Math.max(chunk.getMinX(), o.getX() - p.raio); x <= Math.min(chunk.getMaxX(), o.getX() + p.raio); x++)
				for (int z = Math.max(chunk.getMinZ(), o.getZ() - p.raio); z <= Math.min(chunk.getMaxZ(), o.getZ() + p.raio); z++) {
					int dx = x - o.getX(), dz = z - o.getZ();
					if (!nome.equals("farao") && dx * dx + dz * dz > p.raio * p.raio) continue;
					for (int y = o.getY() - 10; y < o.getY(); y++) {
						BlockState s = m.getBlockState(q.set(x, y, z));
						if (s.isReplaceable()) m.setBlockState(q, p.base, Block.NOTIFY_LISTENERS);
					}
				}
		}
		por(m, p, o, chunk);
		for (int[] b : p.baus) {
			q.set(o.getX() + b[0], o.getY() + b[1], o.getZ() + b[2]);
			if (!chunk.contains(q)) continue;
			m.setBlockState(q, Blocks.CHEST.getDefaultState(), Block.NOTIFY_LISTENERS);
			if (m.getBlockEntity(q) instanceof LootableContainerBlockEntity c)
				c.setLootTable(RegistryKey.of(RegistryKeys.LOOT_TABLE, SwordMasters.id("bau/" + nome)), r.nextLong());
		}
		if (p.ped == null) return;
		q.set(o.getX() + p.ped[0], o.getY() + p.ped[1], o.getZ() + p.ped[2]);
		if (chunk.contains(q)) m.setBlockState(q, Registries.BLOCK.get(SwordMasters.id("pedestal_" + nome)).getDefaultState(), Block.NOTIFY_LISTENERS);
	}

	/** Só o que cabe na caixa dada; serve também para a masmorra. */
	static void por(StructureWorldAccess m, Planta p, BlockPos o, BlockBox c) {
		BlockPos.Mutable q = new BlockPos.Mutable();
		int[] l = p.ops;
		for (int i = 0; i < l.length; i += 7) {
			BlockState s = p.blocos[l[i]];
			boolean liga = s.getBlock() instanceof FenceBlock || s.getBlock() instanceof PaneBlock || s.getBlock() instanceof WallBlock;
			int x0 = Math.max(c.getMinX(), o.getX() + l[i + 1]), x1 = Math.min(c.getMaxX(), o.getX() + l[i + 4]);
			int y0 = Math.max(c.getMinY(), o.getY() + l[i + 2]), y1 = Math.min(c.getMaxY(), o.getY() + l[i + 5]);
			int z0 = Math.max(c.getMinZ(), o.getZ() + l[i + 3]), z1 = Math.min(c.getMaxZ(), o.getZ() + l[i + 6]);
			for (int x = x0; x <= x1; x++) for (int y = y0; y <= y1; y++) for (int z = z0; z <= z1; z++) {
				m.setBlockState(q.set(x, y, z), s, Block.NOTIFY_LISTENERS);
				if (liga) m.getChunk(q).markBlockForPostProcessing(q.toImmutable()); // cercas e grades se ligam depois
			}
		}
	}
}
