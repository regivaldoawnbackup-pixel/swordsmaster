package com.swordmasters.mundo;

import com.swordmasters.SwordMasters;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.FenceBlock;
import net.minecraft.block.PaneBlock;
import net.minecraft.block.WallBlock;
import net.minecraft.block.entity.LootableContainerBlockEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.structure.StructureContext;
import net.minecraft.structure.StructurePiece;
import net.minecraft.util.BlockRotation;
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
	private final BlockRotation giro;

	/** Construção de vila: gira para ficar de frente para a rua. */
	public PecaPlanta(String qual, String antes, BlockPos o, BlockRotation giro) {
		super(Lugares.PECA, 0, caixa(Planta.de(antes + qual), o));
		this.nome = antes + qual;
		this.o = o;
		this.giro = giro;
	}

	public PecaPlanta(String nome, BlockPos o) {
		super(Lugares.PECA, 0, caixa(Planta.de(nome), o));
		this.nome = nome;
		this.o = o;
		giro = BlockRotation.NONE;
	}

	public PecaPlanta(NbtCompound n) {
		super(Lugares.PECA, n);
		nome = n.getString("planta");
		o = new BlockPos(n.getInt("ox"), n.getInt("oy"), n.getInt("oz"));
		giro = BlockRotation.values()[n.getInt("giro") & 3];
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
		n.putInt("giro", giro.ordinal());
	}

	@Override
	public void generate(StructureWorldAccess m, StructureAccessor a, ChunkGenerator g, Random r, BlockBox chunk, ChunkPos cp, BlockPos pivo) {
		Planta p = Planta.de(nome);
		boolean vila = p.tipo.equals("vila"), redondo = nome.endsWith("_praca") || !vila && !nome.equals("farao");
		BlockPos.Mutable q = new BlockPos.Mutable();
		if (p.base != null) {
			for (int x = Math.max(chunk.getMinX(), o.getX() - p.raio); x <= Math.min(chunk.getMaxX(), o.getX() + p.raio); x++)
				for (int z = Math.max(chunk.getMinZ(), o.getZ() - p.raio); z <= Math.min(chunk.getMaxZ(), o.getZ() + p.raio); z++) {
					int dx = x - o.getX(), dz = z - o.getZ();
					if (redondo && dx * dx + dz * dz > p.raio * p.raio) continue;
					for (int y = o.getY() - 10; y < o.getY(); y++) {
						BlockState s = m.getBlockState(q.set(x, y, z));
						if (s.isReplaceable()) m.setBlockState(q, p.base, Block.NOTIFY_LISTENERS);
					}
				}
		}
		por(m, p, o, chunk, giro);
		for (int[] b : p.baus) {
			q.set(new BlockPos(b[0], b[1], b[2]).rotate(giro).add(o));
			if (!chunk.contains(q)) continue;
			m.setBlockState(q, Blocks.CHEST.getDefaultState().rotate(giro), Block.NOTIFY_LISTENERS);
			if (m.getBlockEntity(q) instanceof LootableContainerBlockEntity c)
				c.setLootTable(RegistryKey.of(RegistryKeys.LOOT_TABLE, SwordMasters.id("bau/" + (vila ? "vila_" + nome.substring(nome.lastIndexOf('_') + 1) : nome))), r.nextLong());
		}
		if (vila && chunk.contains(o)) povoar(m, p, r);
		if (p.ped == null) return;
		q.set(o.getX() + p.ped[0], o.getY() + p.ped[1], o.getZ() + p.ped[2]);
		if (chunk.contains(q)) m.setBlockState(q, Registries.BLOCK.get(SwordMasters.id("pedestal_" + nome)).getDefaultState(), Block.NOTIFY_LISTENERS);
	}

	/** Os moradores nascem dentro de casa; na praça, um golem de ferro. */
	private void povoar(StructureWorldAccess m, Planta p, Random r) {
		boolean praca = nome.endsWith("_praca");
		for (int i = 0; i < (praca ? 1 : p.gente); i++) {
			MobEntity e = praca ? EntityType.IRON_GOLEM.create(m.toServerWorld()) : EntityType.VILLAGER.create(m.toServerWorld());
			if (e == null) continue;
			BlockPos q = praca ? o.add(0, 1, -5) : o.up();
			e.setPersistent();
			e.refreshPositionAndAngles(q.getX() + 0.5, q.getY(), q.getZ() + 0.5, r.nextFloat() * 360, 0);
			e.initialize(m, m.getLocalDifficulty(q), SpawnReason.STRUCTURE, null);
			m.spawnEntityAndPassengers(e);
		}
		if (nome.endsWith("_vigia")) com.swordmasters.vila.Ataque.guarda(m, o.add(0, 1, -4));
		if (nome.endsWith("_curral")) for (EntityType<?> t : new EntityType<?>[]{EntityType.COW, EntityType.COW, EntityType.SHEEP, EntityType.SHEEP, EntityType.PIG, EntityType.CHICKEN, EntityType.CHICKEN, EntityType.HORSE}) {
			if (!(t.create(m.toServerWorld()) instanceof MobEntity e)) continue;
			e.setPersistent();
			e.refreshPositionAndAngles(o.getX() + 0.5 + r.nextInt(5) - 2, o.getY() + 1, o.getZ() + 0.5 - r.nextInt(4), r.nextFloat() * 360, 0);
			e.initialize(m, m.getLocalDifficulty(o), SpawnReason.STRUCTURE, null);
			m.spawnEntityAndPassengers(e);
		}
		if (praca) for (int i = -1; i <= 1; i += 2) com.swordmasters.vila.Ataque.guarda(m, o.add(i * 5, 1, 0));
	}

	/** Só o que cabe na caixa dada; serve também para a masmorra. */
	static void por(StructureWorldAccess m, Planta p, BlockPos o, BlockBox c) {
		por(m, p, o, c, BlockRotation.NONE);
	}

	private static void por(StructureWorldAccess m, Planta p, BlockPos o, BlockBox c, BlockRotation giro) {
		BlockPos.Mutable q = new BlockPos.Mutable();
		int[] l = p.ops;
		boolean pronto = m instanceof net.minecraft.server.world.ServerWorld; // sala montada com o mundo já de pé
		var ligar = new java.util.LinkedHashSet<BlockPos>();
		for (int i = 0; i < l.length; i += 7) {
			BlockState s = p.blocos[l[i]].rotate(giro);
			BlockPos a = new BlockPos(l[i + 1], l[i + 2], l[i + 3]).rotate(giro), b = new BlockPos(l[i + 4], l[i + 5], l[i + 6]).rotate(giro);
			boolean liga = s.getBlock() instanceof FenceBlock || s.getBlock() instanceof PaneBlock || s.getBlock() instanceof WallBlock || s.getBlock() instanceof net.minecraft.block.StairsBlock || s.contains(Construcao.Parte.P);
			int x0 = Math.max(c.getMinX(), o.getX() + Math.min(a.getX(), b.getX())), x1 = Math.min(c.getMaxX(), o.getX() + Math.max(a.getX(), b.getX()));
			int y0 = Math.max(c.getMinY(), o.getY() + a.getY()), y1 = Math.min(c.getMaxY(), o.getY() + b.getY());
			int z0 = Math.max(c.getMinZ(), o.getZ() + Math.min(a.getZ(), b.getZ())), z1 = Math.min(c.getMaxZ(), o.getZ() + Math.max(a.getZ(), b.getZ()));
			for (int x = x0; x <= x1; x++) for (int y = y0; y <= y1; y++) for (int z = z0; z <= z1; z++) {
				m.setBlockState(q.set(x, y, z), s, Block.NOTIFY_LISTENERS);
				if (!liga) continue;
				if (pronto) ligar.add(q.toImmutable());
				else m.getChunk(q).markBlockForPostProcessing(q.toImmutable()); // cercas e grades se ligam depois
			}
		}
		for (int vez = 0; vez < 2; vez++) for (BlockPos u : ligar) { // duas passadas: o muro também olha a forma do que está em cima
			BlockState s = m.getBlockState(u), n = Block.postProcessState(s, m, u);
			if (n != s) m.setBlockState(u, n, Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
		}
	}
}
