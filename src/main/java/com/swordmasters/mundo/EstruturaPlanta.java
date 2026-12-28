package com.swordmasters.mundo;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.Heightmap;
import net.minecraft.world.gen.chunk.VerticalBlockSample;
import net.minecraft.world.gen.structure.Structure;
import net.minecraft.world.gen.structure.StructureType;

import java.util.Arrays;
import java.util.Optional;

/** Escolhe a altura de cada estrutura e recusa terreno ruim. */
public class EstruturaPlanta extends Structure {
	public static final MapCodec<EstruturaPlanta> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(configCodecBuilder(i),
			Codec.STRING.fieldOf("planta").forGetter(e -> e.planta)).apply(i, EstruturaPlanta::new));
	public final String planta;

	public EstruturaPlanta(Config config, String planta) {
		super(config);
		this.planta = planta;
	}

	@Override
	protected Optional<StructurePosition> getStructurePosition(Context c) {
		Planta p = Planta.de(planta);
		ChunkPos k = c.chunkPos();
		int x = k.getStartX() + c.random().nextInt(16), z = k.getStartZ() + c.random().nextInt(16);
		int y = altura(c, p, x, z);
		if (y == Integer.MIN_VALUE) return Optional.empty();
		BlockPos o = new BlockPos(x, y, z);
		return Optional.of(new StructurePosition(o, l -> l.addPiece(new PecaPlanta(planta, o))));
	}

	private static int chao(Context c, int x, int z, Heightmap.Type t) {
		return c.chunkGenerator().getHeightInGround(x, z, t, c.world(), c.noiseConfig());
	}

	private static int altura(Context c, Planta p, int x, int z) {
		int nao = Integer.MIN_VALUE;
		switch (p.tipo) {
			case "caverna" -> {
				int y = p.yMin + c.random().nextInt(p.yMax - p.yMin + 1);
				return y + p.altura + 8 > chao(c, x, z, Heightmap.Type.OCEAN_FLOOR_WG) ? nao : y;
			}
			case "nether", "colosso" -> {
				// um salão aberto acima do mar de lava
				VerticalBlockSample s = c.chunkGenerator().getColumnSample(x, z, c.world(), c.noiseConfig());
				int livres = 0;
				for (int y = 95; y >= 36; y--) {
					if (s.getState(y).isAir()) livres++;
					else {
						if (livres >= 8 && s.getState(y).getFluidState().isEmpty()) return y;
						livres = 0;
					}
				}
				return p.tipo.equals("colosso") ? 48 : nao;
			}
			case "reino", "reino_chefe" -> {
				int y = chao(c, x, z, Heightmap.Type.WORLD_SURFACE_WG);
				if (p.tipo.equals("reino_chefe")) return y > 60 && y < 130 ? y : 92;
				// o lugar inteiro tem de caber na ilha
				for (int[] d : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) if (Math.abs(chao(c, x + d[0] * p.raio, z + d[1] * p.raio, Heightmap.Type.WORLD_SURFACE_WG) - y) > 9) return nao;
				return y > 50 && y < 140 ? y - 1 : nao;
			}
			case "fim", "soberano" -> {
				int y = chao(c, x, z, Heightmap.Type.WORLD_SURFACE_WG);
				if (y > 40) return y;
				return p.tipo.equals("soberano") ? 62 : nao;
			}
			default -> {
				if (EstruturaVila.perto(c, x >> 4, z >> 4)) return nao;
				int mar = c.chunkGenerator().getSeaLevel(), agua = 0;
				int[] ys = new int[9];
				for (int i = 0; i < 9; i++) {
					ys[i] = chao(c, x + (i % 3 - 1) * p.raio, z + (i / 3 - 1) * p.raio, Heightmap.Type.OCEAN_FLOOR_WG);
					if (ys[i] < mar - 1) agua++;
				}
				Arrays.sort(ys);
				boolean praia = p.tipo.equals("praia") || p.nome.equals("navio"), chefe = p.tipo.equals("mestre");
				if (agua > (praia ? 4 : chefe ? 2 : 0)) return nao;
				if (ys[8] - ys[0] > (chefe ? 20 : p.nome.equals("gargula") ? 16 : 9)) return nao;
				return Math.max(mar - 1, ys[4]);
			}
		}
	}

	@Override
	public StructureType<?> getType() {
		return Lugares.TIPO;
	}
}
