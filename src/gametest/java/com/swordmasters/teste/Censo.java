package com.swordmasters.teste;

import com.swordmasters.SwordMasters;
import com.swordmasters.monstro.Monstro;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.Identifier;
import net.minecraft.world.GameMode;
import net.minecraft.world.Heightmap;
import net.minecraft.world.LightType;
import net.minecraft.world.SpawnHelper;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.WorldChunk;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Conta o que nasce de verdade em cada bioma, pelo código de nascimento do próprio jogo, e os minérios do terreno gerado. */
final class Censo {
	static final String[] MUNDO = {"plains", "forest", "dark_forest", "birch_forest", "flower_forest", "cherry_grove", "taiga", "snowy_plains", "ice_spikes", "desert", "savanna", "badlands", "swamp", "jungle", "beach", "stony_peaks", "windswept_hills", "mushroom_fields"},
			INFERNO = {"nether_wastes", "crimson_forest", "warped_forest", "soul_sand_valley", "basalt_deltas"}, FIM = {"end_highlands", "small_end_islands"};
	private static final int R = 4;
	static final Map<String, int[]> MINERIOS = new TreeMap<>();
	static final Map<String, Integer> PEDACOS = new TreeMap<>();

	private Censo() {}

	private static void mais(Map<String, Integer> m, String k) {
		m.merge(k, 1, Integer::sum);
	}

	static void fazer(ServerPlayerEntity p, String bioma) {
		RegistryKey<World> onde = List.of(INFERNO).contains(bioma) ? World.NETHER : List.of(FIM).contains(bioma) ? World.END : World.OVERWORLD;
		ServerWorld w = p.getServer().getWorld(onde);
		RegistryKey<Biome> chave = RegistryKey.of(RegistryKeys.BIOME, Identifier.ofVanilla(bioma));
		var achou = w.locateBiome(b -> b.matchesKey(chave), new BlockPos(onde == World.END ? 1400 : 0, 64, 0), 6400, 32, 64);
		if (achou == null) {
			System.out.println("CENA CENSO " + bioma + " não achado");
			return;
		}
		BlockPos c = achou.getFirst();
		ChunkPos meio = new ChunkPos(c);
		List<WorldChunk> l = new ArrayList<>();
		for (int x = -R; x <= R; x++) for (int z = -R; z <= R; z++) l.add(w.getChunk(meio.x + x, meio.z + z));
		p.changeGameMode(GameMode.CREATIVE);
		int y = onde == World.NETHER ? 64 : Math.max(w.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, c.getX(), c.getZ()) + 1, 50);
		p.getAbilities().flying = true;
		p.teleport(w, c.getX() + 0.5, y + 2, c.getZ() + 0.5, 0, 30);
		// nascimentos de noite
		w.setTimeOfDay(24000 * 41 + 18000);
		w.setWeather(999999, 0, false, false);
		w.calculateAmbientDarkness();
		contar(w, l, bioma, "noite", chave);
		if (onde == World.OVERWORLD) {
			w.setTimeOfDay(24000 * 41 + 6000);
			w.calculateAmbientDarkness();
			contar(w, l, bioma, "dia", chave);
			dia(w, p, bioma);
		}
		// minérios
		for (WorldChunk k : l) for (int s = 0; s < k.getSectionArray().length; s++) {
			var q = k.getSectionArray()[s];
			if (q.isEmpty()) continue;
			int base = k.sectionIndexToCoord(s) * 16;
			for (int i = 0; i < 4096; i++) {
				BlockState b = q.getBlockState(i & 15, i >> 8, i >> 4 & 15);
				var id = Registries.BLOCK.getId(b.getBlock());
				String n = id.getPath();
				if (!(n.startsWith("minerio_") || n.contains("_ore") || n.equals("ancient_debris"))) continue;
				n = n.replace("_profundo", "").replace("deepslate_", "");
				int alt = base + (i >> 8);
				int[] v = MINERIOS.computeIfAbsent(onde.getValue().getPath() + " " + n, z -> new int[]{0, 999, -999});
				v[0]++;
				v[1] = Math.min(v[1], alt);
				v[2] = Math.max(v[2], alt);
			}
		}
		PEDACOS.merge(onde.getValue().getPath(), l.size(), Integer::sum);
	}

	private static void contar(ServerWorld w, List<WorldChunk> l, String bioma, String hora, RegistryKey<Biome> chave) {
		Map<String, Integer> fora = new TreeMap<>(), baixo = new TreeMap<>();
		for (int v = 0; v < 150; v++) for (WorldChunk k : l) SpawnHelper.spawnEntitiesInChunk(SpawnGroup.MONSTER, w, k, (t, pos, ch) -> true, (MobEntity e, net.minecraft.world.chunk.Chunk ch) -> {
			var id = Registries.ENTITY_TYPE.getId(e.getType());
			boolean nosso = id.getNamespace().equals(SwordMasters.MOD_ID);
			boolean aberto = w.getRegistryKey() != World.OVERWORLD || w.getLightLevel(LightType.SKY, e.getBlockPos()) > 4;
			mais(aberto ? fora : baixo, (nosso ? "*" : "") + id.getPath());
			e.getPassengerList().forEach(Entity::discard);
			e.discard();
		});
		System.out.println("CENA CENSO " + bioma + " " + hora + " superficie " + resumo(fora));
		System.out.println("CENA CENSO " + bioma + " " + hora + " caverna " + resumo(baixo));
	}

	private static String resumo(Map<String, Integer> m) {
		int t = m.values().stream().mapToInt(x -> x).sum(), n = m.entrySet().stream().filter(x -> x.getKey().startsWith("*")).mapToInt(Map.Entry::getValue).sum();
		return "total " + t + " nossos " + (t == 0 ? 0 : 100 * n / t) + "% " + m;
	}

	/** Os que andam de dia, em vinte minutos de jogo, sem o limite encher. */
	private static void dia(ServerWorld w, ServerPlayerEntity p, String bioma) {
		Map<String, Integer> m = new TreeMap<>();
		int vezes = 120;
		for (int v = 0; v < vezes; v++) {
			com.swordmasters.mundo.Dia.tentar(w, p);
			for (Monstro e : w.getEntitiesByClass(Monstro.class, p.getBoundingBox().expand(128), x -> !x.especie.chefe())) {
				mais(m, e.especie.id());
				e.discard();
			}
		}
		System.out.println("CENA CENSO " + bioma + " diurnos em " + vezes + " sorteios " + m);
	}

	static void minerios() {
		MINERIOS.forEach((k, v) -> System.out.printf(java.util.Locale.ROOT, "CENA CENSO minerio %s: %.2f por pedaço, altura %d a %d%n", k, v[0] / (double) PEDACOS.get(k.split(" ")[0]), v[1], v[2]));
		System.out.println("CENA CENSO pedaços " + PEDACOS);
	}
}
