package com.swordmasters.mundo;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.structure.StructurePiecesCollector;
import net.minecraft.util.BlockRotation;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.Heightmap;
import net.minecraft.world.gen.structure.Structure;
import net.minecraft.world.gen.structure.StructureType;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/** A Vila das Lâminas: praça no meio, duas ruas em cruz e cada casa na altura do próprio terreno. */
public class EstruturaVila extends Structure {
	public static final MapCodec<EstruturaVila> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(configCodecBuilder(i),
			Codec.STRING.fieldOf("estilo").forGetter(e -> e.estilo)).apply(i, EstruturaVila::new));
	/** Distância das casas à praça, ao longo da rua. */
	private static final int[] LONGE = {20, 34};
	private static final int MINIMO = 7;
	public final String estilo;

	public EstruturaVila(Config c, String estilo) {
		super(c);
		this.estilo = estilo;
	}

	/** Os mesmos números do conjunto "vila": diz se uma vila pode começar a menos de 7 chunks dali. */
	private static final net.minecraft.world.gen.chunk.placement.RandomSpreadStructurePlacement LUGAR =
			new net.minecraft.world.gen.chunk.placement.RandomSpreadStructurePlacement(30, 12, net.minecraft.world.gen.chunk.placement.SpreadType.LINEAR, 93482017);

	static boolean perto(Context c, int cx, int cz) {
		for (int i = -1; i <= 1; i++) for (int j = -1; j <= 1; j++) {
			var k = LUGAR.getStartChunk(c.seed(), cx + i * 30, cz + j * 30);
			if (Math.abs(k.x - cx) < 7 && Math.abs(k.z - cz) < 7) return true;
		}
		return false;
	}

	private String nome(String q) {
		return "vila_" + estilo + "_" + q;
	}

	private static int chao(Context c, int x, int z) {
		return c.chunkGenerator().getHeightInGround(x, z, Heightmap.Type.OCEAN_FLOOR_WG, c.world(), c.noiseConfig());
	}

	/** Altura do lote; vazio se for torto demais ou tiver água. */
	private static Integer lote(Context c, int x, int z, int r, int torto) {
		int mar = c.chunkGenerator().getSeaLevel();
		int[] y = new int[5];
		for (int i = 0; i < 5; i++) {
			y[i] = i == 4 ? chao(c, x, z) : chao(c, x + (i % 2 == 0 ? -r : r), z + (i < 2 ? -r : r));
			if (y[i] < mar - 1) return null;
		}
		java.util.Arrays.sort(y);
		return y[4] - y[0] > torto ? null : y[2];
	}

	@Override
	protected Optional<StructurePosition> getStructurePosition(Context c) {
		int x = c.chunkPos().getCenterX(), z = c.chunkPos().getCenterZ();
		Integer y = lote(c, x, z, 8, 5);
		if (y == null) return Optional.empty();
		// os ofícios vêm primeiro, nos lotes perto da praça; depois as casas e as hortas
		Random r = c.random();
		List<int[]> perto = new ArrayList<>(), longe = new ArrayList<>();
		for (int d : LONGE) for (int lado = 0; lado < 4; lado++) for (int s = -1; s <= 1; s += 2) (d == LONGE[0] ? perto : longe).add(new int[]{lado, d, s});
		embaralhar(perto, r);
		embaralhar(longe, r);
		perto.addAll(longe);
		List<String> obras = new ArrayList<>(List.of("forja", "torre", "caca", "joia", "casa1", "horta", "casa2", "casa1", "casa2", "casa1", "horta", "casa2", "poste", "poste"));
		List<PecaPlanta> casas = new ArrayList<>();
		int[] rua = {11, 11, 11, 11}; // cada braço vai só até a última casa
		for (int[] l : perto) {
			if (obras.isEmpty()) break;
			Planta p = Planta.de(nome(obras.get(0)));
			// as casas ficam dos dois lados da rua, de frente para ela
			int fora = l[2] * (p.raio + 3), cx, cz;
			BlockRotation g;
			if (l[0] < 2) {
				cz = z + (l[0] == 0 ? -l[1] : l[1]);
				cx = x + fora;
				g = l[2] > 0 ? BlockRotation.COUNTERCLOCKWISE_90 : BlockRotation.CLOCKWISE_90;
			} else {
				cx = x + (l[0] == 2 ? -l[1] : l[1]);
				cz = z + fora;
				g = l[2] > 0 ? BlockRotation.NONE : BlockRotation.CLOCKWISE_180;
			}
			Integer h = lote(c, cx, cz, p.raio, 5);
			if (h == null || Math.abs(h - y) > 14) continue;
			rua[l[0]] = Math.max(rua[l[0]], l[1] + 5);
			casas.add(new PecaPlanta(obras.remove(0), "vila_" + estilo + "_", new BlockPos(cx, h, cz), g));
		}
		if (casas.size() < MINIMO) return Optional.empty();
		BlockPos o = new BlockPos(x, y, z);
		return Optional.of(new StructurePosition(o, l -> montar(l, o, casas, rua)));
	}

	private static void embaralhar(List<int[]> l, Random r) {
		for (int i = l.size() - 1; i > 0; i--) Collections.swap(l, i, r.nextInt(i + 1));
	}

	private void montar(StructurePiecesCollector l, BlockPos o, List<PecaPlanta> casas, int[] rua) {
		// primeiro as ruas, para as casas ficarem por cima delas
		int a = o.getY() - 24, b = o.getY() + 40, x = o.getX(), z = o.getZ();
		l.addPiece(new PecaRua(new BlockBox(x - 1, a, z - rua[0], x + 1, b, z + rua[1]), estilo));
		l.addPiece(new PecaRua(new BlockBox(x - rua[2], a, z - 1, x + rua[3], b, z + 1), estilo));
		casas.forEach(l::addPiece);
		l.addPiece(new PecaPlanta("praca", "vila_" + estilo + "_", o, BlockRotation.NONE));
	}

	@Override
	public StructureType<?> getType() {
		return Lugares.VILA;
	}
}
