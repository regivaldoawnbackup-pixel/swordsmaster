package com.swordmasters.monstro;

import com.swordmasters.Dados;
import com.swordmasters.SwordMasters;
import com.swordmasters.Barra;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectionContext;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalBiomeTags;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.SpawnLocationTypes;
import net.minecraft.entity.SpawnRestriction;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.tag.BiomeTags;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.Rarity;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.Difficulty;
import net.minecraft.world.Heightmap;
import net.minecraft.world.ServerWorldAccess;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeKeys;
import net.minecraft.world.biome.Biome;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

/** Registro, lugares onde nascem, ovos e selos que chamam os chefes. */
public final class Monstros {
	public static final Map<String, EntityType<Monstro>> TIPOS = new LinkedHashMap<>();
	public static final Map<String, Especie> ESPECIES = new LinkedHashMap<>();
	public static final List<Item> OVOS = new ArrayList<>();
	public static final List<Item> SELOS = new ArrayList<>();

	private Monstros() {}

	public static void registrar() {
		for (String l : Dados.linhas("monstros.txt")) {
			Especie e = Especie.ler(l);
			EntityType.Builder<Monstro> b = EntityType.Builder.<Monstro>create((t, m) -> criar(t, m, e), aliado(e.id()) ? SpawnGroup.MISC : SpawnGroup.MONSTER).dimensions(e.largura(), e.altura()).maxTrackingRange(e.chefe() ? 12 : 8);
			if (e.semFogo()) b.makeFireImmune();
			EntityType<Monstro> t = Registry.register(Registries.ENTITY_TYPE, SwordMasters.id(e.id()), b.build());
			ESPECIES.put(e.id(), e);
			TIPOS.put(e.id(), t);
			FabricDefaultAttributeRegistry.register(t, Monstro.atributos(e));
			if (!aliado(e.id()) && !e.id().equals("tita_parte") || e.id().equals("mercador") || e.id().equals("guarda_vila")) OVOS.add(Registry.register(Registries.ITEM, SwordMasters.id("ovo_" + e.id()), new SpawnEggItem(t, e.cor1(), e.cor2(), new Item.Settings())));
		}
		selo("selo_mestre", "mestre", World.OVERWORLD);
		selo("selo_colosso", "colosso", World.NETHER);
		selo("selo_soberano", "soberano", World.END);
		selo("selo_hidra", "hidra", World.OVERWORLD);
		selo("selo_tita_areia", "tita_areia", World.OVERWORLD);
		selo("selo_senhor_brasas", "senhor_brasas", World.NETHER);
		selo("selo_devorador", "devorador", World.END);
		selo("selo_forjador", "forjador", World.NETHER);
		selo("selo_mestre_dojo", "mestre_dojo", World.OVERWORLD);
		selo("selo_rei_partido", "rei_partido", com.swordmasters.mundo.Reino.MUNDO);
		nascer();
	}

	/** Soldado e companheiros: lutam pelo jogador. */
	public static boolean aliado(String id) {
		return id.equals("soldado") || id.equals("mercador") || id.equals("guarda_vila") || id.equals("caravaneiro") || id.equals("iris") || id.startsWith("pet_") || id.startsWith("montaria_");
	}

	/** Só aparecem na campanha: não nascem sozinhos em bioma nenhum. */
	public static final java.util.Set<String> DE_HISTORIA = java.util.Set.of("enferrujado", "colecionador", "reflexo", "tita_parte");

	private static Monstro criar(EntityType<Monstro> t, World m, Especie e) {
		if (e.id().equals("pet_dragao_alado")) return new DragaoAlado(t, m, e);
		if (e.id().startsWith("pet_")) return new Companheiro(t, m, e);
		if (e.id().startsWith("montaria_")) return new Montaria(t, m, e);
		if (e.id().equals("caravaneiro")) return new com.swordmasters.vila.Caravaneiro(t, m, e);
		if (e.id().equals("tita_eras")) return new Tita(t, m, e);
		if (e.id().equals("tita_parte")) return new ParteTita(t, m, e);
		if (e.id().equals("iris")) return new com.swordmasters.vila.Iris(t, m, e);
		if (e.id().equals("mercador")) return new com.swordmasters.vila.Mercador(t, m, e);
		if (e.id().equals("guarda_vila")) return new Guarda(t, m, e);
		return e.id().equals("soldado") ? new Soldado(t, m, e) : new Monstro(t, m, e);
	}

	private static void selo(String nome, String chefe, RegistryKey<World> onde) {
		SELOS.add(Registry.register(Registries.ITEM, SwordMasters.id(nome), new Item(new Item.Settings().rarity(Rarity.EPIC).maxCount(16)) {
			@Override
			public TypedActionResult<ItemStack> use(World m, PlayerEntity p, Hand h) {
				ItemStack s = p.getStackInHand(h);
				if (!(m instanceof ServerWorld w)) return TypedActionResult.success(s, true);
				if (m.getRegistryKey() != onde) {
					Barra.avisar(p, Text.translatable("swordmasters.aviso.selo." + chefe));
					return TypedActionResult.fail(s);
				}
				com.swordmasters.mundo.Lugares.indicar(p, w, chefe);
				return TypedActionResult.success(s, false);
			}
		}));
	}

	public static boolean temPerto(ServerWorld w, String chefe, net.minecraft.util.math.BlockPos pos) {
		return !w.getEntitiesByType(TIPOS.get(chefe), new net.minecraft.util.math.Box(pos).expand(80), e -> e.isAlive()).isEmpty();
	}

	public static Monstro chamar(ServerWorld w, String chefe, net.minecraft.util.math.BlockPos pos, float giro) {
		Monstro e = TIPOS.get(chefe).create(w);
		if (e == null) return null;
		e.refreshPositionAndAngles(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, giro, 0);
		w.spawnEntity(e);
		w.playSound(null, pos, com.swordmasters.Sons.de("chefe_surge"), net.minecraft.sound.SoundCategory.HOSTILE, 3, 1);
		return e;
	}

	// ---------- Onde cada um nasce ----------
	@SafeVarargs
	private static Predicate<BiomeSelectionContext> em(TagKey<Biome>... tags) {
		return c -> {
			for (var t : tags) if (c.hasTag(t)) return true;
			return false;
		};
	}

	private static final java.util.Set<String> DE_CAVERNA = java.util.Set.of("basilisco", "golem", "golem_cristal", "viuva", "mimico");

	/**
	 * No mundo normal os pesos da addon são multiplicados: aqui eles dividem a vez com os bandos de quatro do próprio jogo,
	 * e os de caverna ainda perdem as tentativas em lugar baixo demais para o tamanho deles. Os números saíram do censo dos testes.
	 */
	private static void nasce(String id, int base, int max, Predicate<BiomeSelectionContext> onde) {
		float q = com.swordmasters.Config.de("monstros");
		if (q == 0) return;
		int peso = Math.max(1, Math.round(base * q));
		BiomeModifications.addSpawn(onde.and(BiomeSelectors.foundInOverworld()), SpawnGroup.MONSTER, TIPOS.get(id), peso * (DE_CAVERNA.contains(id) ? 8 : 5), 1, max);
		BiomeModifications.addSpawn(onde.and(BiomeSelectors.foundInOverworld().negate()), SpawnGroup.MONSTER, TIPOS.get(id), peso, 1, max);
	}

	/** Estes também andam de dia; quem os põe no mundo com o sol alto é mundo.Dia. */
	public static final java.util.Set<String> DIURNOS = java.util.Set.of("caranguejo", "escorpiao", "farao", "planta", "ent", "samurai", "lobo_gelo", "medusa", "javali_runico", "cogumelao");

	private interface Lugar {
		boolean serve(ServerWorldAccess m, net.minecraft.util.math.BlockPos q, int ceu);
	}

	/** No mundo normal, só no escuro; no Nether e no End, em qualquer lugar. */
	private static void regra(String id, Lugar l) {
		SpawnRestriction.register(TIPOS.get(id), SpawnLocationTypes.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, (t, m, motivo, pos, r) -> {
			if (m.getDifficulty() == Difficulty.PEACEFUL || !HostileEntity.canMobSpawn(t, m, motivo, pos, r)) return false;
			var onde = m.toServerWorld().getRegistryKey();
			if (onde == World.NETHER || onde == World.END || onde == com.swordmasters.mundo.Reino.MUNDO) return true;
			return l.serve(m, pos, m.getLightLevel(net.minecraft.world.LightType.SKY, pos)) && HostileEntity.isSpawnDark(m, pos, r);
		});
	}

	/** Confere se o monstro aceita nascer ali, para os testes. */
	public static boolean aceita(String id, ServerWorld m, net.minecraft.util.math.BlockPos pos) {
		return SpawnRestriction.canSpawn(TIPOS.get(id), m, net.minecraft.entity.SpawnReason.NATURAL, pos, m.random);
	}

	private static void nascer() {
		// como na addon, os cogumelos e a cidade antiga ficam sem monstros
		Predicate<BiomeSelectionContext> mundo = BiomeSelectors.foundInOverworld().and(BiomeSelectors.excludeByKey(BiomeKeys.MUSHROOM_FIELDS, BiomeKeys.DEEP_DARK));
		for (String id : TIPOS.keySet()) {
			if (ESPECIES.get(id).chefe() || aliado(id) || DE_HISTORIA.contains(id)) continue;
			switch (id) {
				case "basilisco" -> regra(id, (m, q, ceu) -> q.getY() <= 45 && ceu < 5);
				case "golem" -> regra(id, (m, q, ceu) -> q.getY() <= 40 && ceu < 5);
				case "golem_cristal" -> regra(id, (m, q, ceu) -> q.getY() <= 25 && ceu < 5);
				case "mimico" -> regra(id, (m, q, ceu) -> ceu > 4 || q.getY() <= 50);
				case "viuva" -> regra(id, (m, q, ceu) -> ceu > 4 ? m.getBiome(q).isIn(BiomeTags.IS_FOREST) : q.getY() <= 55);
				default -> regra(id, (m, q, ceu) -> ceu > 4); // só a céu aberto
			}
		}
		nasce("basilisco", 7, 2, mundo);
		nasce("golem", 7, 1, mundo);
		nasce("golem_cristal", 6, 2, mundo);
		nasce("viuva", 9, 2, mundo);
		nasce("mimico", 6, 2, mundo);
		nasce("cao_infernal", 8, 2, BiomeSelectors.foundInTheNether());
		nasce("cavaleiro_fogo", 6, 2, BiomeSelectors.foundInTheNether());
		nasce("fenix", 5, 2, BiomeSelectors.foundInTheNether());
		nasce("salamandra", 7, 2, BiomeSelectors.foundInTheNether());
		nasce("carrasco", 4, 1, BiomeSelectors.foundInTheNether());
		nasce("brasalume", 6, 3, BiomeSelectors.foundInTheNether());
		nasce("sentinela", 2, 1, BiomeSelectors.foundInTheEnd());
		nasce("arraia", 3, 2, BiomeSelectors.foundInTheEnd());
		nasce("cavaleiro_estelar", 2, 2, BiomeSelectors.foundInTheEnd());
		nasce("javali_runico", 8, 3, em(ConventionalBiomeTags.IS_PLAINS, BiomeTags.IS_FOREST, BiomeTags.IS_TAIGA));
		nasce("yeti", 7, 1, em(ConventionalBiomeTags.IS_SNOWY, ConventionalBiomeTags.IS_ICY));
		nasce("espantalho", 7, 2, em(ConventionalBiomeTags.IS_PLAINS, BiomeTags.IS_SAVANNA));
		nasce("cogumelao", 7, 2, em(ConventionalBiomeTags.IS_SWAMP, BiomeTags.IS_JUNGLE).or(BiomeSelectors.includeByKey(BiomeKeys.DARK_FOREST)));
		nasce("mariposa", 7, 2, em(BiomeTags.IS_FOREST).or(BiomeSelectors.includeByKey(BiomeKeys.CHERRY_GROVE, BiomeKeys.MEADOW)));
		Predicate<BiomeSelectionContext> reino = c -> com.swordmasters.mundo.Reino.BIOMAS.stream().anyMatch(b -> c.getBiomeKey().equals(com.swordmasters.mundo.Reino.bioma(b)));
		nasce("armadura_vazia", 14, 3, BiomeSelectors.includeByKey(com.swordmasters.mundo.Reino.bioma("campos_laminas")));
		nasce("cervo_lamina", 14, 2, BiomeSelectors.includeByKey(com.swordmasters.mundo.Reino.bioma("bosque_rubro")));
		nasce("rastejante_cristal", 14, 4, BiomeSelectors.includeByKey(com.swordmasters.mundo.Reino.bioma("ermo_cristal")));
		nasce("forjado", 14, 2, BiomeSelectors.includeByKey(com.swordmasters.mundo.Reino.bioma("forja_morta")));
		nasce("lamina_viva", 5, 2, reino);
		nasce("armadura_vazia", 3, 2, reino);
		nasce("espectro", 3, 2, BiomeSelectors.foundInTheEnd());
		nasce("vigia", 3, 2, BiomeSelectors.foundInTheEnd());
		nasce("caranguejo", 12, 2, em(BiomeTags.IS_BEACH));
		nasce("cavaleiro_fogo", 14, 2, em(ConventionalBiomeTags.IS_DESERT, BiomeTags.IS_SAVANNA, BiomeTags.IS_BADLANDS));
		nasce("cavaleiro_fogo", 4, 2, em(ConventionalBiomeTags.IS_PLAINS, BiomeTags.IS_FOREST));
		nasce("cavaleiro_veneno", 4, 2, em(ConventionalBiomeTags.IS_PLAINS, BiomeTags.IS_FOREST));
		nasce("cavaleiro_gelo", 14, 2, em(ConventionalBiomeTags.IS_SNOWY, ConventionalBiomeTags.IS_ICY));
		nasce("cavaleiro_veneno", 14, 2, em(ConventionalBiomeTags.IS_SWAMP, BiomeTags.IS_JUNGLE));
		nasce("corvo", 7, 2, em(ConventionalBiomeTags.IS_PLAINS, BiomeTags.IS_FOREST));
		nasce("ent", 9, 2, em(BiomeTags.IS_FOREST, BiomeTags.IS_JUNGLE, BiomeTags.IS_TAIGA, ConventionalBiomeTags.IS_SWAMP));
		nasce("escorpiao", 9, 2, em(ConventionalBiomeTags.IS_DESERT, BiomeTags.IS_BADLANDS, BiomeTags.IS_SAVANNA));
		nasce("farao", 6, 2, em(ConventionalBiomeTags.IS_DESERT));
		nasce("gargula", 9, 2, em(BiomeTags.IS_MOUNTAIN, BiomeTags.IS_HILL));
		nasce("lobo_gelo", 10, 2, em(ConventionalBiomeTags.IS_SNOWY, ConventionalBiomeTags.IS_ICY, BiomeTags.IS_TAIGA));
		nasce("medusa", 9, 2, em(ConventionalBiomeTags.IS_PLAINS, ConventionalBiomeTags.IS_DESERT, BiomeTags.IS_BEACH, BiomeTags.IS_SAVANNA, BiomeTags.IS_MOUNTAIN, BiomeTags.IS_BADLANDS));
		nasce("necromante", 5, 2, em(ConventionalBiomeTags.IS_SWAMP, BiomeTags.IS_TAIGA, BiomeTags.IS_FOREST));
		nasce("planta", 9, 2, em(BiomeTags.IS_JUNGLE, ConventionalBiomeTags.IS_SWAMP).or(BiomeSelectors.includeByKey(BiomeKeys.FLOWER_FOREST)));
		nasce("samurai", 6, 2, em(ConventionalBiomeTags.IS_PLAINS, BiomeTags.IS_FOREST).or(BiomeSelectors.includeByKey(BiomeKeys.CHERRY_GROVE)));
	}
}
