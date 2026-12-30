package com.swordmasters.mundo;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.swordmasters.Elemento;
import com.swordmasters.Po;
import com.swordmasters.SwordMasters;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.block.*;
import net.minecraft.block.piston.PistonBehavior;
import net.minecraft.fluid.Fluids;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.state.property.Properties;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.intprovider.IntProvider;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.GenerationStep;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.FeatureConfig;
import net.minecraft.world.gen.feature.util.FeatureContext;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;

/** Como os minérios nascem: filões que se ramificam, cristais nas paredes das cavernas e geodos de um elemento só. */
public final class Minerios {
	public static final String[] ELEMENTOS = {"fogo", "gelo", "raio", "agua", "vento", "terra", "veneno", "luz", "sombra", "sangue", "astral", "vazio", "caos"};
	public static final Map<String, Block> CRISTAIS = new LinkedHashMap<>();
	public static final List<Item> ITENS = new ArrayList<>();

	private Minerios() {}

	/** Minério elemental: exposto ao ar, solta de vez em quando a partícula do elemento. */
	public static final class Veio extends ExperienceDroppingBlock {
		private final String elemento;

		public Veio(String elemento, IntProvider xp, Settings s) {
			super(xp, s);
			this.elemento = elemento;
		}

		@Override
		public void randomDisplayTick(BlockState s, World m, BlockPos p, Random r) {
			if (r.nextInt(7) != 0) return;
			Direction d = Direction.random(r);
			BlockPos q = p.offset(d);
			if (!m.getBlockState(q).isOpaqueFullCube(m, q)) faisca(m, elemento, p, d, r, 0.56);
		}
	}

	/** Cristal que cresce em qualquer face de um bloco firme. */
	public static final class Cristal extends AmethystClusterBlock {
		private final String elemento;

		Cristal(String elemento, Settings s) {
			super(11, 3, s);
			this.elemento = elemento;
		}

		@Override
		public void randomDisplayTick(BlockState s, World m, BlockPos p, Random r) {
			if (r.nextInt(9) == 0) faisca(m, elemento, p, s.get(FACING), r, 0.1);
		}
	}

	private static void faisca(World m, String e, BlockPos p, Direction d, Random r, double fora) {
		double a = 0.5 + d.getOffsetX() * fora, b = 0.5 + d.getOffsetY() * fora, c = 0.5 + d.getOffsetZ() * fora;
		if (d.getOffsetX() == 0) a += (r.nextDouble() - 0.5) * 0.8;
		if (d.getOffsetY() == 0) b += (r.nextDouble() - 0.5) * 0.8;
		if (d.getOffsetZ() == 0) c += (r.nextDouble() - 0.5) * 0.8;
		m.addParticle(Po.de(Elemento.de(e), 0.45f), p.getX() + a, p.getY() + b, p.getZ() + c, 0, 0.01, 0);
	}

	public static void registrar() {
		for (String e : ELEMENTOS) {
			Block b = Registry.register(Registries.BLOCK, SwordMasters.id("cristal_" + e), new Cristal(e, AbstractBlock.Settings.create().mapColor(MapColor.PURPLE).solid().nonOpaque().strength(1.5f, 3).requiresTool()
					.sounds(BlockSoundGroup.AMETHYST_CLUSTER).luminance(s -> 6).pistonBehavior(PistonBehavior.DESTROY)));
			CRISTAIS.put(e, b);
			ITENS.add(Registry.register(Registries.ITEM, SwordMasters.id("cristal_" + e), new BlockItem(b, new Item.Settings())));
		}
		Registry.register(Registries.FEATURE, SwordMasters.id("filao"), new Filao());
		Registry.register(Registries.FEATURE, SwordMasters.id("geodo"), new Geodo());
	}

	/** Biomas em que o elemento é mais comum. */
	public static TagKey<Biome> rico(String e) {
		return TagKey.of(RegistryKeys.BIOME, SwordMasters.id("rico_" + e));
	}

	public static void geracao() {
		for (String e : ELEMENTOS) BiomeModifications.addFeature(BiomeSelectors.tag(rico(e)), GenerationStep.Feature.UNDERGROUND_ORES, RegistryKey.of(RegistryKeys.PLACED_FEATURE, SwordMasters.id("veio_" + e + "_rico")));
		BiomeModifications.addFeature(BiomeSelectors.foundInOverworld(), GenerationStep.Feature.UNDERGROUND_ORES, RegistryKey.of(RegistryKeys.PLACED_FEATURE, SwordMasters.id("geodo_mundo")));
		BiomeModifications.addFeature(BiomeSelectors.foundInTheNether(), GenerationStep.Feature.UNDERGROUND_ORES, RegistryKey.of(RegistryKeys.PLACED_FEATURE, SwordMasters.id("geodo_nether")));
		BiomeModifications.addFeature(BiomeSelectors.foundInTheEnd(), GenerationStep.Feature.UNDERGROUND_ORES, RegistryKey.of(RegistryKeys.PLACED_FEATURE, SwordMasters.id("geodo_fim")));
	}

	private static BlockState bloco(String n) {
		return Registries.BLOCK.get(SwordMasters.id(n)).getDefaultState();
	}

	/** O minério que cabe no lugar desta pedra, ou nada se ela não serve. */
	public static BlockState minerio(String tipo, BlockState pedra) {
		boolean serve = switch (tipo) {
			case "caos", "violanio" -> pedra.isIn(BlockTags.BASE_STONE_NETHER);
			case "astral", "vazio", "douranio", "rubranio" -> pedra.isOf(Blocks.END_STONE);
			case "reinita" -> pedra.isOf(Reino.BLOCOS.get("rocha_partida"));
			default -> pedra.isIn(BlockTags.STONE_ORE_REPLACEABLES);
		};
		if (serve) return bloco("minerio_" + tipo);
		return pedra.isIn(BlockTags.DEEPSLATE_ORE_REPLACEABLES) && Registries.BLOCK.containsId(SwordMasters.id("minerio_" + tipo + "_profundo")) ? bloco("minerio_" + tipo + "_profundo") : null;
	}

	/** Põe um cristal virado para fora, se ali houver ar ou água. */
	private static boolean brotar(StructureWorldAccess m, BlockPos p, Direction d, String tipo) {
		Block c = CRISTAIS.get(tipo);
		BlockPos q = p.offset(d);
		BlockState s = m.getBlockState(q);
		boolean agua = s.isOf(Blocks.WATER) && m.getFluidState(q).isOf(Fluids.WATER);
		if (c == null || !s.isAir() && !agua) return false;
		m.setBlockState(q, c.getDefaultState().with(AmethystClusterBlock.FACING, d).with(Properties.WATERLOGGED, agua), Block.NOTIFY_LISTENERS);
		return true;
	}

	public record ConfigFilao(String tipo, int tamanho, float cristal) implements FeatureConfig {
		static final Codec<ConfigFilao> CODEC = RecordCodecBuilder.create(i -> i.group(Codec.STRING.fieldOf("tipo").forGetter(ConfigFilao::tipo), Codec.INT.fieldOf("tamanho").forGetter(ConfigFilao::tamanho),
				Codec.FLOAT.fieldOf("cristal").forGetter(ConfigFilao::cristal)).apply(i, ConfigFilao::new));
	}

	/** Um caminho torto pela pedra, grosso no começo e fino no fim, com um ou dois galhos. */
	public static final class Filao extends Feature<ConfigFilao> {
		Filao() {
			super(ConfigFilao.CODEC);
		}

		@Override
		public boolean generate(FeatureContext<ConfigFilao> c) {
			ConfigFilao k = c.getConfig();
			StructureWorldAccess m = c.getWorld();
			Random r = c.getRandom();
			int quer = Math.max(1, k.tamanho - 1 + r.nextInt(3));
			var feitos = new LinkedHashSet<BlockPos>();
			double x = 0, y = 0, z = 0, giro = r.nextDouble() * Math.PI * 2, sobe = (r.nextDouble() - 0.5) * 1.1;
			for (int passo = 0; feitos.size() < quer && passo < quer * 3; passo++) {
				BlockPos q = c.getOrigin().add((int) Math.round(x), (int) Math.round(y), (int) Math.round(z));
				if (longe(c.getOrigin(), q)) { // só dá para escrever nos chunks vizinhos: o veio recomeça do meio
					x = y = z = 0;
					giro = r.nextDouble() * Math.PI * 2;
					continue;
				}
				por(m, q, k.tipo, feitos);
				if (feitos.size() < quer && r.nextFloat() < 0.75f - 0.5f * feitos.size() / quer) {
					BlockPos w = q.offset(Direction.random(r));
					if (!longe(c.getOrigin(), w)) por(m, w, k.tipo, feitos);
				}
				giro += (r.nextDouble() - 0.5) * 0.9;
				sobe = Math.max(-0.9, Math.min(0.9, sobe + (r.nextDouble() - 0.5) * 0.5));
				double plano = Math.cos(sobe);
				x += Math.cos(giro) * plano;
				z += Math.sin(giro) * plano;
				y += Math.sin(sobe);
				if (feitos.size() > 3 && r.nextInt(6) == 0) {
					BlockPos g = new ArrayList<>(feitos).get(r.nextInt(feitos.size())).subtract(c.getOrigin());
					x = g.getX();
					y = g.getY();
					z = g.getZ();
					giro = r.nextDouble() * Math.PI * 2;
				}
			}
			int cristais = 0;
			for (BlockPos q : feitos) for (Direction d : Direction.values()) if (cristais < 4 && r.nextFloat() < k.cristal && !longe(c.getOrigin(), q.offset(d)) && brotar(m, q, d, k.tipo)) cristais++;
			return !feitos.isEmpty();
		}

		private static boolean longe(BlockPos o, BlockPos q) {
			return Math.abs((q.getX() >> 4) - (o.getX() >> 4)) > 1 || Math.abs((q.getZ() >> 4) - (o.getZ() >> 4)) > 1;
		}

		private static void por(StructureWorldAccess m, BlockPos q, String tipo, LinkedHashSet<BlockPos> feitos) {
			if (feitos.contains(q) || q.getY() <= m.getBottomY()) return;
			BlockState s = minerio(tipo, m.getBlockState(q));
			if (s == null) return;
			m.setBlockState(q, s, Block.NOTIFY_LISTENERS);
			feitos.add(q.toImmutable());
		}
	}

	public record ConfigGeodo(List<String> tipos) implements FeatureConfig {
		static final Codec<ConfigGeodo> CODEC = RecordCodecBuilder.create(i -> i.group(Codec.STRING.listOf().fieldOf("tipos").forGetter(ConfigGeodo::tipos)).apply(i, ConfigGeodo::new));
	}

	/** Bolha oca na pedra: casca escura, forro do elemento, minério por dentro e cristais apontando para o meio. */
	public static final class Geodo extends Feature<ConfigGeodo> {
		private static final Map<String, Block> FORRO = Map.ofEntries(Map.entry("fogo", Blocks.MAGMA_BLOCK), Map.entry("gelo", Blocks.PACKED_ICE), Map.entry("raio", Blocks.YELLOW_TERRACOTTA), Map.entry("agua", Blocks.PRISMARINE),
				Map.entry("vento", Blocks.CALCITE), Map.entry("terra", Blocks.MOSS_BLOCK), Map.entry("veneno", Blocks.LIME_TERRACOTTA), Map.entry("luz", Blocks.CALCITE), Map.entry("sombra", Blocks.TUFF), Map.entry("sangue", Blocks.RED_TERRACOTTA),
				Map.entry("astral", Blocks.PURPUR_BLOCK), Map.entry("vazio", Blocks.OBSIDIAN), Map.entry("caos", Blocks.CRYING_OBSIDIAN));

		Geodo() {
			super(ConfigGeodo.CODEC);
		}

		private static boolean firme(BlockState s) {
			return s.isIn(BlockTags.STONE_ORE_REPLACEABLES) || s.isIn(BlockTags.DEEPSLATE_ORE_REPLACEABLES) || s.isIn(BlockTags.BASE_STONE_NETHER) || s.isOf(Blocks.END_STONE);
		}

		@Override
		public boolean generate(FeatureContext<ConfigGeodo> c) {
			StructureWorldAccess m = c.getWorld();
			Random r = c.getRandom();
			BlockPos o = c.getOrigin();
			double raio = 4.2 + r.nextDouble() * 1.5;
			int k = (int) Math.ceil(raio);
			if (o.getY() - k <= m.getBottomY() + 1 || !firme(m.getBlockState(o))) return false;
			int oco = 0;
			for (Direction d : Direction.values()) if (!firme(m.getBlockState(o.offset(d, k)))) oco++;
			if (oco > 1) return false;
			// o elemento do bioma tem preferência
			String tipo = c.getConfig().tipos.get(r.nextInt(c.getConfig().tipos.size()));
			var bioma = m.getBiome(o);
			if (r.nextInt(5) < 3) {
				List<String> casa = c.getConfig().tipos.stream().distinct().filter(e -> bioma.isIn(rico(e))).toList();
				if (!casa.isEmpty()) tipo = casa.get(r.nextInt(casa.size()));
			}
			BlockState casca = (m.getBlockState(o).isOf(Blocks.END_STONE) ? Blocks.END_STONE_BRICKS : m.getBlockState(o).isIn(BlockTags.BASE_STONE_NETHER) ? Blocks.BLACKSTONE : Blocks.SMOOTH_BASALT).getDefaultState(), forro = FORRO.get(tipo).getDefaultState();
			double ax = 0.85 + r.nextDouble() * 0.3, ay = 0.8 + r.nextDouble() * 0.25, az = 0.85 + r.nextDouble() * 0.3, f1 = r.nextDouble() * 6, f2 = r.nextDouble() * 6;
			double bx = r.nextDouble() - 0.5, by = r.nextDouble() * 0.6 - 0.2, bz = r.nextDouble() - 0.5, bn = Math.sqrt(bx * bx + by * by + bz * bz) + 0.001;
			List<BlockPos> dentro = new ArrayList<>();
			for (BlockPos q : BlockPos.iterate(o.add(-k - 1, -k - 1, -k - 1), o.add(k + 1, k + 1, k + 1))) {
				BlockState s = m.getBlockState(q);
				if (!s.isAir() && !firme(s) && !s.isOf(Blocks.WATER) && !s.isIn(BlockTags.COAL_ORES) && !s.isIn(BlockTags.IRON_ORES) && !s.isIn(BlockTags.COPPER_ORES)) continue;
				double x = q.getX() - o.getX(), y = q.getY() - o.getY(), z = q.getZ() - o.getZ();
				double d = Math.sqrt(x * x / ax + y * y / ay + z * z / az) + Math.sin(x * 1.3 + f1) * 0.22 + Math.cos(z * 1.1 + y + f2) * 0.22;
				double reta = (x * bx + y * by + z * bz) / bn, lado = Math.sqrt(Math.max(0, x * x + y * y + z * z - reta * reta));
				if (d > raio) continue;
				boolean fresta = reta > 1.5 && lado < 1.1; // rachadura por onde se vê o brilho
				BlockState n;
				if (d < raio - 2.3 || fresta) n = Blocks.CAVE_AIR.getDefaultState();
				else if (d < raio - 1.25) {
					BlockState rica = r.nextFloat() < 0.26f ? minerio(tipo, o.getY() < 0 && !casca.isOf(Blocks.BLACKSTONE) && !casca.isOf(Blocks.END_STONE_BRICKS) ? Blocks.DEEPSLATE.getDefaultState() : m.getBlockState(o).isAir() ? Blocks.STONE.getDefaultState() : firme(s) ? s : Blocks.STONE.getDefaultState()) : null;
					n = rica != null ? rica : forro;
					dentro.add(q.toImmutable());
				} else n = casca;
				if (s.isAir() && !n.isAir() && d > raio - 0.6) continue;
				m.setBlockState(q, n, Block.NOTIFY_LISTENERS);
			}
			for (BlockPos q : dentro) for (Direction d : Direction.values()) if (r.nextFloat() < 0.3f && q.offset(d).getSquaredDistance(o) < q.getSquaredDistance(o) && !m.getBlockState(q).isAir()) brotar(m, q, d, tipo);
			return true;
		}
	}
}
