package com.swordmasters.teste;

import com.swordmasters.SwordMasters;
import com.swordmasters.monstro.AjudaChefe;
import com.swordmasters.monstro.Monstro;
import com.swordmasters.monstro.Monstros;
import com.swordmasters.nivel.Ficha;
import com.swordmasters.nivel.Niveis;
import com.swordmasters.vila.Ataque;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.option.Perspective;
import net.minecraft.client.util.ScreenshotRecorder;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntryList;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.resource.DataConfiguration;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Difficulty;
import net.minecraft.world.GameMode;
import net.minecraft.world.GameRules;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;
import net.minecraft.world.gen.GeneratorOptions;
import net.minecraft.world.gen.WorldPresets;
import net.minecraft.world.level.LevelInfo;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;

/** Fotos de divulgação: chefes nas arenas, monstros na natureza, vilas e armas, sem a interface na frente. */
public class Ensaio implements ClientModInitializer {
	private static final int ESPERA = 200;

	/** O que montar no servidor, a câmera do jogador e a pose dois segundos antes da foto. */
	private record Cena(String nome, Perspective olhar, Consumer<ServerPlayerEntity> monta, boolean golpe, Consumer<ServerPlayerEntity> solta, int[] fotos, int filme) {}

	private final List<Cena> cenas = new ArrayList<>();
	private static final Map<String, BlockBox> CAIXAS = new HashMap<>();
	private static final Map<String, BlockPos> LUGARES = new HashMap<>();
	private static final List<Monstro> ATORES = new ArrayList<>();
	private static com.swordmasters.Elemento golpe = com.swordmasters.Elemento.FOGO;
	private boolean criou;
	private volatile boolean pronto = true;
	private int i = -1, t, passo;

	// ---------- lugares ----------
	private static ServerWorld mundo(ServerPlayerEntity p, String l) {
		var s = p.getServer();
		var pl = com.swordmasters.mundo.Planta.todas().get(l);
		if (pl != null && pl.tipo.equals("nether")) return s.getWorld(World.NETHER);
		if (pl != null && pl.tipo.equals("fim")) return s.getWorld(World.END);
		if (List.of("salamandra", "carrasco", "brasalume", "senhor_brasas", "colosso", "forjador").contains(l)) return s.getWorld(World.NETHER);
		if (List.of("sentinela", "arraia", "cavaleiro_estelar", "devorador", "soberano").contains(l)) return s.getWorld(World.END);
		if (l.equals("rei_partido") || com.swordmasters.mundo.Reino.MONSTROS.contains(l)) return s.getWorld(com.swordmasters.mundo.Reino.MUNDO);
		return s.getOverworld();
	}

	/** Paisagem de um bioma do Reino: ponto alto com chão firme perto, olhando para onde há mais coisa. */
	private static void paisagem(ServerPlayerEntity p, String b, int qual) {
		ServerWorld w = p.getServer().getWorld(com.swordmasters.mundo.Reino.MUNDO);
		BlockPos q = w.locateBiome(x -> x.matchesKey(com.swordmasters.mundo.Reino.bioma(b)), new BlockPos(qual * 900, 90, 300), 6400, 32, 64).getFirst();
		for (int x = -7; x <= 7; x++) for (int z = -7; z <= 7; z++) w.getChunk((q.getX() >> 4) + x, (q.getZ() >> 4) + z);
		var tipo = net.minecraft.world.Heightmap.Type.MOTION_BLOCKING;
		Vec3d olho = null, alvo = null;
		double nota = -1e9;
		for (int x = -64; x <= 64; x += 8) for (int z = -64; z <= 64; z += 8) {
			int y = w.getTopY(tipo, q.getX() + x, q.getZ() + z);
			if (y < 40) continue;
			Vec3d o = new Vec3d(q.getX() + x + 0.5, y + (qual == 0 ? 3 : 14), q.getZ() + z + 0.5);
			for (int g = 0; g < 360; g += 30) {
				Vec3d d = new Vec3d(Math.sin(Math.toRadians(g)), qual == 0 ? 0.02 : -0.24, Math.cos(Math.toRadians(g)));
				double s = 0;
				for (int l = -30; l <= 30; l += 10) {
					Vec3d r = d.rotateY((float) Math.toRadians(l));
					var h = w.raycast(new RaycastContext(o, o.add(r.multiply(60)), RaycastContext.ShapeType.VISUAL, RaycastContext.FluidHandling.NONE, p));
					double longe = h.getPos().distanceTo(o);
					s += longe < 9 ? -30 : h.getType() == HitResult.Type.MISS ? 3 : 14;
					if (!w.getBiome(BlockPos.ofFloored(o.add(r.multiply(25)))).matchesKey(com.swordmasters.mundo.Reino.bioma(b))) s -= 12;
				}
				if (s > nota) {
					nota = s;
					olho = o;
					alvo = o.add(d.multiply(20));
				}
			}
		}
		if (olho == null) throw new IllegalStateException("sem chão em " + b);
		camera(p, w, olho, alvo);
	}

	/** O lugar inteiro visto de cima e de lado. */
	private static void lugarReino(ServerPlayerEntity p, String l) {
		ServerWorld w = mundo(p, l);
		achar(w, l);
		BlockBox b = CAIXAS.get(l);
		Vec3d c = new Vec3d((b.getMinX() + b.getMaxX()) / 2.0, (b.getMinY() * 2 + b.getMaxY()) / 3.0, (b.getMinZ() + b.getMaxZ()) / 2.0);
		double r = b.getBlockCountX() * 0.8 + 8;
		camera(p, w, c.add(r * 0.75, r * 0.55, -r), c);
	}

	private static final String[] MINAS = {"fogo", "gelo", "raio", "agua", "vento", "terra", "veneno", "luz", "sombra", "sangue", "cinzanio", "verdanio", "azuranio", "astral", "vazio", "douranio", "rubranio", "caos", "violanio", "reinita"};

	private static BlockState min(String n) {
		return Registries.BLOCK.get(SwordMasters.id(n)).getDefaultState();
	}

	private static void caixa(ServerWorld w, BlockPos a, BlockPos b, BlockState s) {
		for (BlockPos q : BlockPos.iterate(a, b)) w.setBlockState(q, s, 2 | 16);
	}

	/** Todos os minérios numa parede: à luz do dia ou dentro de uma sala escura. */
	private static void parede(ServerPlayerEntity p, boolean escuro, boolean cristais) {
		ServerWorld w = p.getServer().getOverworld();
		BlockPos o = new BlockPos(4000 + (escuro ? 64 : 0) + (cristais ? 128 : 0), 180, 4000);
		caixa(w, o.add(-10, -2, -10), o.add(10, 9, 6), escuro ? Blocks.STONE.getDefaultState() : Blocks.AIR.getDefaultState());
		if (escuro) caixa(w, o.add(-8, 0, -8), o.add(8, 6, 3), Blocks.AIR.getDefaultState());
		caixa(w, o.add(-9, -1, 4), o.add(9, 7, 5), Blocks.STONE.getDefaultState());
		caixa(w, o.add(-9, -1, -9), o.add(9, -1, 4), Blocks.STONE.getDefaultState());
		for (int i = 0; i < MINAS.length; i++) {
			BlockPos q = o.add(8 - i % 7 * 2 - i % 7 / 2, 5 - i / 7 * 2, 3);
			String n = MINAS[i];
			if (cristais) {
				if (i < com.swordmasters.mundo.Minerios.ELEMENTOS.length) {
					String e = com.swordmasters.mundo.Minerios.ELEMENTOS[i];
					BlockPos c = o.add(7 - i % 7 * 2, 0, i / 7 * 2 - 1);
					w.setBlockState(c, min("cristal_" + e));
					w.setBlockState(o.add(7 - i % 7 * 2, 2 + i / 7 * 2, 3), min("cristal_" + e).with(net.minecraft.block.AmethystClusterBlock.FACING, net.minecraft.util.math.Direction.NORTH));
				}
			} else {
				w.setBlockState(q, min("minerio_" + n));
				if (i < 13) w.setBlockState(q.west(), min("minerio_" + n + "_profundo"));
			}
		}
		hora(p, escuro ? 18000 : 5000);
		camera(p, w, Vec3d.ofCenter(o).add(0, 2.4, escuro ? -5 : -4.4), Vec3d.ofCenter(o).add(0, cristais ? 1.5 : 2.6, 3));
	}

	/** Filões de verdade nas paredes de uma caverna, ou um geodo cortado ao meio. */
	private static void mina(ServerPlayerEntity p, String e, boolean geodo) {
		ServerWorld w = p.getServer().getOverworld();
		int qual = java.util.Arrays.asList(MINAS).indexOf(e);
		BlockPos o = new BlockPos(4600 + qual * 48, geodo ? 180 : 230, 4000);
		var r = net.minecraft.util.math.random.Random.create(11 + qual);
		var g = w.getChunkManager().getChunkGenerator();
		BlockState pedra = (List.of("astral", "vazio").contains(e) ? Blocks.END_STONE : e.equals("caos") ? Blocks.NETHERRACK : qual % 2 == 0 ? Blocks.STONE : Blocks.DEEPSLATE).getDefaultState();
		caixa(w, o.add(-13, -9, -13), o.add(13, 9, 13), pedra);
		if (geodo) {
			new net.minecraft.world.gen.feature.ConfiguredFeature<>((com.swordmasters.mundo.Minerios.Geodo) Registries.FEATURE.get(SwordMasters.id("geodo")), new com.swordmasters.mundo.Minerios.ConfigGeodo(List.of(e))).generate(w, g, r, o);
			caixa(w, o.add(-13, -9, -13), o.add(13, 9, -1), Blocks.AIR.getDefaultState());
			camera(p, w, Vec3d.ofCenter(o).add(2.5, 2.5, -8), Vec3d.ofCenter(o).add(0, 0, 1));
		} else {
			for (BlockPos q : BlockPos.iterate(o.add(-10, -5, -10), o.add(10, 6, 10))) {
				double x = q.getX() - o.getX(), y = q.getY() - o.getY(), z = q.getZ() - o.getZ();
				if (x * x / 70 + y * y / 18 + z * z / 80 + Math.sin(x) * 0.1 + Math.cos(z * 0.9 + y) * 0.1 < 1) w.setBlockState(q, Blocks.AIR.getDefaultState(), 2 | 16);
			}
			var f = w.getRegistryManager().get(RegistryKeys.CONFIGURED_FEATURE).get(SwordMasters.id("veio_" + e + "_rico"));
			for (int[] l : new int[][]{{-5, -1, 7}, {5, 1, 6}, {0, -4, 4}, {0, 4, 3}}) f.generate(w, g, r, o.add(l[0], l[1], l[2]));
			camera(p, w, Vec3d.ofCenter(o).add(0, 0, -5.5), Vec3d.ofCenter(o).add(0, -0.6, 5));
		}
		hora(p, geodo ? 5000 : 18000);
	}

	/** Uma família de blocos por coluna, num tablado de grama no céu. */
	private static void mostruario(ServerPlayerEntity p, int qual) {
		ServerWorld w = p.getServer().getOverworld();
		BlockPos o = new BlockPos(3000 + qual * 64, 180, 3000);
		for (BlockPos q : BlockPos.iterate(o.add(-14, 0, -4), o.add(14, 0, 10))) w.setBlockState(q, Blocks.GRASS_BLOCK.getDefaultState());
		var b = com.swordmasters.mundo.Construcao.BLOCOS;
		var alto = net.minecraft.block.enums.BlockHalf.TOP;
		if (qual < 2) {
			String[] f = qual == 0 ? new String[]{"aco", "marmore", "umbra", "farao"} : new String[]{"fornalha", "glacial", "jade", "carmim"};
			for (int k = 0; k < 4; k++) {
				BlockPos q = o.add(-10 + k * 7, 1, 2);
				for (BlockPos r : BlockPos.iterate(q.add(-2, 0, 2), q.add(2, 3, 2))) w.setBlockState(r, b.get("tijolos_" + f[k]).getDefaultState());
				w.setBlockState(q.add(0, 2, 2), b.get("entalhado_" + f[k]).getDefaultState());
				for (int x = -2; x <= 2; x++) {
					w.setBlockState(q.add(x, 4, 2), b.get("laje_" + f[k]).getDefaultState());
					w.setBlockState(q.add(x, -1, 1), b.get("placa_" + f[k]).getDefaultState());
					w.setBlockState(q.add(x, -1, 0), b.get("placa_" + f[k]).getDefaultState());
				}
				for (int y = 0; y < 4; y++) for (int x = -2; x <= 2; x += 4) w.setBlockState(q.add(x, y, 0), b.get("pilar_" + f[k]).getDefaultState(), 3);
				for (int x = -1; x <= 1; x++) w.setBlockState(q.add(x, 0, 1), b.get("escada_" + f[k]).getDefaultState().with(net.minecraft.block.StairsBlock.FACING, net.minecraft.util.math.Direction.SOUTH));
				for (int x = -2; x <= 2; x++) w.setBlockState(q.add(x, 4, 0), b.get("escada_" + f[k]).getDefaultState().with(net.minecraft.block.StairsBlock.FACING, net.minecraft.util.math.Direction.SOUTH).with(net.minecraft.block.StairsBlock.HALF, alto));
				w.setBlockState(q.add(0, 0, -2), b.get("muro_" + f[k]).getDefaultState());
			}
		} else {
			String[] f = {"prata", "rubro"}, t = {"azul", "rubra", "verde", "roxa", "escura", "dourada"}, e = {"braseiro", "lampiao_cristal", "braseiro_alma", "lampiao_ouro", "estatua_lamina", "lampiao_rubro", "estatua_sombria", "urna_farao", "urna_jade"}, v = {"azul", "rubro", "ambar", "roxo"}, n = {"azul", "rubro", "roxo", "verde"};
			for (int k = 0; k < 2; k++) {
				BlockPos q = o.add(-9 + k * 7, 1, 4);
				for (BlockPos r : BlockPos.iterate(q.add(-2, 0, 0), q.add(2, 2, 0))) w.setBlockState(r, com.swordmasters.mundo.Reino.BLOCOS.get("tabuas_" + f[k]).getDefaultState());
				for (int x = -2; x <= 2; x += 4) for (int y = 0; y < 3; y++) w.setBlockState(q.add(x, y, 0), b.get("tronco_descascado_" + f[k]).getDefaultState());
				for (int x = -2; x <= 2; x++) {
					w.setBlockState(q.add(x, 3, -1), b.get("escada_" + f[k]).getDefaultState().with(net.minecraft.block.StairsBlock.FACING, net.minecraft.util.math.Direction.SOUTH));
					w.setBlockState(q.add(x, 4, 0), b.get("laje_" + f[k]).getDefaultState());
					if (x != 0) w.setBlockState(q.add(x, 0, -3), b.get("cerca_" + f[k]).getDefaultState(), 3);
				}
				w.setBlockState(q.add(0, 0, -3), b.get("portao_" + f[k]).getDefaultState());
				var d = b.get("porta_" + f[k]).getDefaultState().with(net.minecraft.block.DoorBlock.FACING, net.minecraft.util.math.Direction.SOUTH);
				w.setBlockState(q, d, 2 | 16);
				w.setBlockState(q.up(), d.with(net.minecraft.block.DoorBlock.HALF, net.minecraft.block.enums.DoubleBlockHalf.UPPER), 2 | 16);
				w.setBlockState(q.add(1, 1, -1), b.get("alcapao_" + f[k]).getDefaultState().with(net.minecraft.block.TrapdoorBlock.FACING, net.minecraft.util.math.Direction.NORTH).with(net.minecraft.block.TrapdoorBlock.OPEN, true));
			}
			for (int k = 0; k < 6; k++) for (int y = 0; y < 3; y++) w.setBlockState(o.add(4 + k + (k > 2 ? 1 : 0), 1 + y, 4 - y + 3), b.get((y == 1 ? "telhas_" : "escada_telha_") + t[k]).getDefaultState());
			for (int k = 0; k < e.length; k++) w.setBlockState(o.add(-10 + k * 2, 1, -2), b.get(e[k]).getDefaultState());
			for (BlockPos r : BlockPos.iterate(o.add(4, 1, 8), o.add(11, 5, 8))) w.setBlockState(r, b.get("tijolos_marmore").getDefaultState());
			for (int k = 0; k < 4; k++) for (int y = 2; y <= 4; y++) w.setBlockState(o.add(4 + k * 2, y, 8), b.get("vitral_" + v[k]).getDefaultState(), 3);
			for (int k = 0; k < 4; k++) for (int y = 5; y >= 3; y--) w.setBlockState(o.add(5 + k * 2, y, 7), b.get("estandarte_" + n[k]).getDefaultState(), 3);
		}
		hora(p, 5000);
		camera(p, w, Vec3d.ofCenter(o).add(1.5, 5.5, -10.5), Vec3d.ofCenter(o).add(0, 2, 3));
	}

	private static BlockPos achar(ServerWorld w, String l) {
		return LUGARES.computeIfAbsent(l, k -> {
			var r = w.getRegistryManager().get(RegistryKeys.STRUCTURE);
			var e = r.getEntry(SwordMasters.id(l)).orElseThrow();
			BlockPos q = w.getChunkManager().getChunkGenerator().locateStructure(w, RegistryEntryList.of(e), new BlockPos(0, 64, 0), 60, false).getFirst();
			BlockBox b = w.getChunk(q.getX() >> 4, q.getZ() >> 4).getStructureStart(e.value()).getBoundingBox();
			CAIXAS.put(l, b);
			for (int x = (b.getMinX() >> 4) - 2; x <= (b.getMaxX() >> 4) + 2; x++) for (int z = (b.getMinZ() >> 4) - 2; z <= (b.getMaxZ() >> 4) + 2; z++) w.getChunk(x, z);
			return q;
		});
	}

	private static boolean mato(BlockState s) {
		return s.isIn(BlockTags.LEAVES) || s.isIn(BlockTags.LOGS) || s.isOf(Blocks.VINE) || s.isOf(Blocks.BAMBOO);
	}

	/** Primeiro chão firme de cima para baixo com espaço em cima; -999 se não houver ou for água. */
	private static int chao(ServerWorld w, int x, int z, int de, int ate) {
		var q = new BlockPos.Mutable();
		int livre = 0;
		for (int y = de; y >= ate; y--) {
			BlockState s = w.getBlockState(q.set(x, y, z));
			if (!s.getFluidState().isEmpty()) return -999;
			if (s.getCollisionShape(w, q).isEmpty() || mato(s)) livre++;
			else if (livre >= 4) return y + 1;
			else livre = 0;
		}
		return -999;
	}

	private static boolean vista(ServerWorld w, Vec3d a, Vec3d b, Entity quem) {
		return w.raycast(new RaycastContext(a, b, RaycastContext.ShapeType.VISUAL, RaycastContext.FluidHandling.NONE, quem)).getType() == HitResult.Type.MISS;
	}

	/** Tira folhas e cipós que ficariam colados na lente. */
	private static void podar(ServerWorld w, Vec3d de, Vec3d ate) {
		Vec3d v = ate.subtract(de);
		int n = (int) v.length();
		for (int k = 0; k <= n; k++) {
			BlockPos c = BlockPos.ofFloored(de.add(v.multiply((double) k / Math.max(1, n))));
			for (BlockPos q : BlockPos.iterate(c.add(-2, -1, -2), c.add(2, 3, 2))) {
				BlockState s = w.getBlockState(q);
				if (mato(s) || !s.isAir() && s.getCollisionShape(w, q).isEmpty() && s.getFluidState().isEmpty() && k < 4) w.setBlockState(q, Blocks.AIR.getDefaultState(), 2 | 16);
			}
		}
	}

	private static void vocacionar(ServerPlayerEntity p, com.swordmasters.classe.Vocacao.Tipo v) {
		var f = Niveis.de(p);
		f.nivel = 100;
		f.classe = v.classe();
		f.vocacao = v.id();
		Niveis.salvar(p);
		com.swordmasters.classe.Vocacao.mostrar(p);
	}

	private static void camera(ServerPlayerEntity p, ServerWorld w, Vec3d olho, Vec3d alvo) {
		p.changeGameMode(GameMode.SPECTATOR);
		Vec3d v = alvo.subtract(olho);
		p.teleport(w, olho.x, olho.y - 1.62, olho.z, (float) Math.toDegrees(Math.atan2(-v.x, v.z)), (float) -Math.toDegrees(Math.atan2(v.y, Math.hypot(v.x, v.z))));
	}

	private static Monstro ator(ServerWorld w, String n, Vec3d q, float olha) {
		Monstro m = Monstros.TIPOS.get(n).create(w);
		m.setAiDisabled(true);
		if (m instanceof com.swordmasters.vila.Iris x) x.fixa = true;
		m.setNoGravity(true);
		m.setSilent(true);
		m.refreshPositionAndAngles(q.x, q.y, q.z, olha, 0);
		m.setBodyYaw(olha);
		m.setHeadYaw(olha);
		m.prevBodyYaw = m.prevHeadYaw = olha;
		w.spawnEntity(m);
		ATORES.add(m);
		return m;
	}

	private static void limpar(ServerPlayerEntity p) {
		ATORES.forEach(Entity::discard);
		ATORES.clear();
		for (ServerWorld w : p.getServer().getWorlds()) {
			var l = new ArrayList<Entity>();
			w.iterateEntities().forEach(l::add);
			for (Entity e : l) if (e instanceof Monstro && !(e instanceof com.swordmasters.monstro.Guarda) || e instanceof net.minecraft.entity.mob.HostileEntity && !(e instanceof com.swordmasters.monstro.Guarda) || e instanceof net.minecraft.entity.decoration.DisplayEntity) e.discard();
		}
		p.getInventory().clear();
		p.clearStatusEffects();
	}

	// ---------- cenas ----------
	/** Chefe na arena: procura ângulos com a vista livre e chão plano; "qual" pula para o próximo ângulo bom. */
	private static void chefe(ServerPlayerEntity p, String lugar, String n, int qual) {
		ServerWorld w = mundo(p, lugar);
		achar(w, lugar);
		BlockBox b = CAIXAS.get(lugar);
		BlockPos ped = null;
		var bloco = Registries.BLOCK.get(SwordMasters.id("pedestal_" + lugar));
		for (BlockPos q : BlockPos.iterate(b.getMinX(), b.getMinY(), b.getMinZ(), b.getMaxX(), b.getMaxY(), b.getMaxZ())) if (w.getBlockState(q).isOf(bloco)) ped = q.toImmutable();
		Vec3d c = ped.toCenterPos();
		var tipo = Monstros.TIPOS.get(n);
		double alto = tipo.getHeight(), largo = tipo.getWidth(), longe = (Math.max(alto * 1.35, largo * 1.5) + largo / 2 + 0.6) * Ensaio.longe, cima = (Ensaio.longe - 1) * alto * 1.5;
		// nota de cada ângulo: chão plano, chefe à vista e nada na frente da lente, nem dos lados
		record Vista(double nota, double g, Vec3d[] v) {}
		var todas = new ArrayList<Vista>();
		for (int g = 0; g < 360; g += 12) for (double perto : new double[]{3.5 + largo, 6 + largo}) {
			double a = Math.toRadians(g + 5);
			Vec3d d = new Vec3d(Math.sin(a), 0, Math.cos(a)), m = c.add(d.multiply(perto)), o = c.add(d.multiply(perto + longe));
			int y = chao(w, (int) Math.floor(m.x), (int) Math.floor(m.z), ped.getY() + 6, ped.getY() - 8), yo = chao(w, (int) Math.floor(o.x), (int) Math.floor(o.z), ped.getY() + 6, ped.getY() - 10);
			if (y == -999) continue;
			Vec3d pe = new Vec3d(m.x, y, m.z), olho = new Vec3d(o.x, y + 1.3 + cima, o.z);
			double nota = yo == -999 ? -4 : -3 * Math.abs(y - yo);
			for (double h : new double[]{0.15, 0.5, 0.9}) if (!vista(w, olho, pe.add(0, alto * h, 0), p)) nota -= 12;
			for (int lado = -42; lado <= 42; lado += 12) for (double h : new double[]{0.2, 1.6, 3.5}) {
				Vec3d r = d.multiply(-longe).rotateY((float) Math.toRadians(lado));
				if (!vista(w, olho, olho.add(r).add(0, h - 1, 0), p)) nota -= 2;
			}
			todas.add(new Vista(nota, g, new Vec3d[]{pe, olho, pe.add(0, alto * 0.52, 0)}));
		}
		todas.sort(java.util.Comparator.comparingDouble(Vista::nota).reversed());
		Vec3d[] melhor = todas.isEmpty() ? null : todas.get(0).v;
		if (qual > 0) for (Vista x : todas) {
			double q = Math.abs(x.g - todas.get(0).g) % 360;
			if (Math.min(q, 360 - q) >= 50) {
				melhor = x.v;
				break;
			}
		}
		if (melhor == null) throw new IllegalStateException("sem ângulo em " + lugar);
		podar(w, melhor[1], melhor[2]);
		Vec3d v = melhor[1].subtract(melhor[0]);
		ator(w, n, melhor[0], (float) Math.toDegrees(Math.atan2(-v.x, v.z)) + (qual == 0 ? 22 : -24));
		camera(p, w, melhor[1], melhor[2]);
	}

	/** Monstro do lado de fora da casa dele, com outro logo atrás. */
	private static void bicho(ServerPlayerEntity p, String n) {
		ServerWorld w = mundo(p, n);
		achar(w, n);
		BlockBox b = CAIXAS.get(n);
		var tipo = Monstros.TIPOS.get(n);
		double alto = tipo.getHeight(), largo = tipo.getWidth(), longe = (Math.max(alto * 1.5, largo * 1.6) + 1.2) * Ensaio.longe, cx = (b.getMinX() + b.getMaxX()) / 2.0, cz = (b.getMinZ() + b.getMaxZ()) / 2.0;
		Vec3d[] melhor = null;
		double nota = -1e9;
		for (int r = 5; r <= b.getBlockCountX() / 2 + 6; r++) for (int g = 0; g < 24; g++) {
			double a = Math.toRadians(g * 15 + 7);
			Vec3d d = new Vec3d(Math.sin(a), 0, Math.cos(a)), m = new Vec3d(cx, 0, cz).add(d.multiply(r)), o = new Vec3d(cx, 0, cz).add(d.multiply(r + longe));
			int topo = b.getMaxY() + 4, baixo = b.getMinY();
			int y = chao(w, (int) Math.floor(m.x), (int) Math.floor(m.z), topo, baixo), yo = chao(w, (int) Math.floor(o.x), (int) Math.floor(o.z), topo, baixo);
			if (y == -999 || yo == -999) continue;
			Vec3d pe = new Vec3d(m.x, y, m.z), olho = new Vec3d(o.x, Math.max(y, yo) + 1.35 + (Ensaio.longe - 1) * alto * 0.9, o.z);
			double s = -Math.abs(y - yo) * 3 - Math.abs(r - b.getBlockCountX() / 2.0 - 2) * 0.4 - Math.abs(y - (b.getMinY() + b.getMaxY()) / 2.0) * 0.2;
			for (double h : new double[]{0.3, 0.6, 0.95}) if (!vista(w, olho, pe.add(0, alto * h, 0), p)) s -= 12;
			if (s > nota) {
				nota = s;
				melhor = new Vec3d[]{pe, olho, pe.add(0, alto * 0.62, 0)};
			}
		}
		if (melhor == null) throw new IllegalStateException("sem ângulo em " + n);
		System.out.println("CENA " + n + " nota " + nota);
		podar(w, melhor[1], melhor[2]);
		Vec3d v = melhor[1].subtract(melhor[0]).normalize(), lado = new Vec3d(-v.z, 0, v.x);
		float yaw = (float) Math.toDegrees(Math.atan2(-v.x, v.z));
		ator(w, n, melhor[0].add(lado.multiply(-0.3 * largo)), yaw + 18);
		Vec3d s = melhor[0].add(lado.multiply(1.5 + largo * 1.1)).add(v.multiply(-2.2 - largo * 0.6));
		int y = chao(w, (int) Math.floor(s.x), (int) Math.floor(s.z), (int) melhor[0].y + 5, (int) melhor[0].y - 3);
		if (Ensaio.longe == 1 && y != -999 && Math.abs(y - melhor[0].y) < 3) ator(w, n, new Vec3d(s.x, y, s.z), yaw - 30);
		camera(p, w, melhor[1], melhor[2]);
	}

	private static BlockPos praca(ServerPlayerEntity p, String estilo) {
		ServerWorld w = p.getServer().getOverworld();
		BlockPos q = achar(w, "vila_" + estilo);
		BlockPos c = Ataque.centro(w, q.add(8, 0, 8));
		if (c == null) c = q;
		w.getChunk((c.getX() + 5) >> 4, c.getZ() >> 4); // sem o pedaço carregado a altura vem errada
		return new BlockPos(c.getX(), w.getTopY(net.minecraft.world.Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, c.getX() + 5, c.getZ()), c.getZ());
	}

	private static void vila(ServerPlayerEntity p, String estilo, double dx, double dy, double dz) {
		ServerWorld w = p.getServer().getOverworld();
		BlockPos c = praca(p, estilo);
		int x = (int) (c.getX() + dx), z = (int) (c.getZ() + dz);
		w.getChunk(x >> 4, z >> 4);
		double y = Math.max(c.getY() + dy, w.getTopY(net.minecraft.world.Heightmap.Type.MOTION_BLOCKING, x, z) + 5);
		camera(p, w, new Vec3d(x, y, z), new Vec3d(c.getX(), c.getY() + 4, c.getZ()));
	}

	private static ItemStack item(String n) {
		var i = Registries.ITEM.get(SwordMasters.id(n));
		if (i == net.minecraft.item.Items.AIR) throw new IllegalStateException("item " + n);
		return new ItemStack(i);
	}

	/** O jogador, vestido, de costas para a espada da praça. */
	private static void heroi(ServerPlayerEntity p, String estilo, int[] onde, String traje, String mao, String outra) {
		ServerWorld w = p.getServer().getOverworld();
		hora(p, 5000);
		BlockPos c = praca(p, estilo);
		p.changeGameMode(GameMode.CREATIVE);
		String[] peca = {"botas", "calcas", "peitoral", "elmo"};
		EquipmentSlot[] slot = {EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD};
		for (int k = 0; k < 4; k++) p.equipStack(slot[k], item(Character.isDigit(traje.charAt(traje.length() - 1)) ? peca[k] + "_" + traje : "traje_" + peca[k] + "_" + traje));
		p.equipStack(EquipmentSlot.MAINHAND, item(mao));
		if (outra != null) p.equipStack(EquipmentSlot.OFFHAND, item(outra));
		int x = c.getX() + onde[0], z = c.getZ() + onde[1], y = chao(w, x, z, c.getY() + 12, c.getY() - 12);
		float yaw = (float) Math.toDegrees(Math.atan2(-onde[0], onde[1]));
		p.getAbilities().flying = false;
		p.sendAbilitiesUpdate();
		p.teleport(w, x + 0.5, y == -999 ? c.getY() + 1 : y, z + 0.5, yaw + 12, -4);
	}

	private static boolean k_(String n) {
		return n.contains("vento") || n.contains("sangue") || n.contains("raio") || n.contains("agua") || n.contains("fogo");
	}

	/** Voando em cima da vila com as asas do orbe. */
	private static void asas(ServerPlayerEntity p, String estilo, float vira) {
		ServerWorld w = p.getServer().getOverworld();
		BlockPos c = praca(p, estilo);
		p.changeGameMode(GameMode.CREATIVE);
		String[] peca = {"botas", "calcas", "peitoral", "elmo"};
		EquipmentSlot[] slot = {EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD};
		for (int k = 0; k < 4; k++) p.equipStack(slot[k], item("traje_" + peca[k] + "_invocador"));
		p.getInventory().setStack(20, item("orbe_laminas_4"));
		p.getAbilities().allowFlying = p.getAbilities().flying = true;
		p.sendAbilitiesUpdate();
		p.teleport(w, c.getX() + 26, c.getY() + 19, c.getZ() + 26, 135 + vira, 14);
	}

	/** Armas soltas no céu, em fileiras. */
	private static void vitrine(ServerPlayerEntity p, String[] nomes, int porLinha, double esc) {
		ServerWorld w = p.getServer().getOverworld();
		hora(p, 5000);
		BlockPos c = praca(p, "cerejeira");
		var s = p.getServer();
		double x0 = c.getX() + 0.5, y0 = c.getY() + 34, z0 = c.getZ() - 40;
		w.getChunk(c.getX() >> 4, (int) z0 >> 4);
		p.changeGameMode(GameMode.SPECTATOR);
		p.teleport(w, x0, y0 - 1.62, z0, 0, 0);
		int linhas = (nomes.length + porLinha - 1) / porLinha;
		for (int k = 0; k < nomes.length; k++) {
			item(nomes[k]);
			double x = x0 + ((porLinha - 1) / 2.0 - k % porLinha) * esc * 1.12, y = y0 + ((linhas - 1) / 2.0 - k / porLinha) * esc * 1.25;
			s.getCommandManager().executeWithPrefix(s.getCommandSource().withSilent(), String.format(Locale.ROOT, "execute in minecraft:overworld run summon item_display %.2f %.2f %.2f {item:{id:'swordmasters:%s',count:1},item_display:'gui',brightness:{sky:15,block:15},Rotation:[0f,0f],transformation:{left_rotation:[0f,1f,0f,0f],right_rotation:[0f,0f,0f,1f],translation:[0f,0f,0f],scale:[%.2ff,%.2ff,%.2ff]}}", x, y, z0 + 7.5, nomes[k], esc, esc, esc));
		}
	}

	/** As duas bancadas no meio dos minérios; qual abre a tela de uma delas. */
	private static void bancadas(ServerPlayerEntity p, int qual) {
		ServerWorld w = p.getServer().getOverworld();
		hora(p, 5000);
		BlockPos c = praca(p, "cerejeira").add(0, 30, -40);
		w.getChunk(c.getX() >> 4, c.getZ() >> 4);
		for (int x = -7; x <= 7; x++) for (int z = -3; z <= 7; z++) w.setBlockState(c.add(x, -1, z), ((x + z) % 5 == 0 ? Blocks.POLISHED_DEEPSLATE : Blocks.DEEPSLATE_TILES).getDefaultState());
		String[] m = com.swordmasters.raridade.Raridade.METAIS;
		for (int i = 0; i < 6; i++) for (int y = 0; y < 3; y++) for (int d = 0; d < 2; d++) w.setBlockState(c.add(5 - i * 2 + d, y, 6), (d == y % 2 ? Registries.BLOCK.get(SwordMasters.id("minerio_" + m[i] + (i < 3 && y == 2 ? "_profundo" : ""))) : i < 3 ? Blocks.STONE : i == 3 ? Blocks.NETHERRACK : Blocks.END_STONE).getDefaultState());
		BlockPos a = c.add(1, 0, 3), b = c.add(-1, 0, 3);
		w.setBlockState(a, Registries.BLOCK.get(SwordMasters.id("bancada_criacao")).getDefaultState());
		w.setBlockState(b, Registries.BLOCK.get(SwordMasters.id("bancada_infusao")).getDefaultState());
		p.changeGameMode(qual < 0 ? GameMode.SPECTATOR : GameMode.SURVIVAL);
		p.getInventory().clear();
		p.teleport(w, c.getX() + 0.5, c.getY() + 0.6, c.getZ() + 0.3, 0, 22);
		if (qual < 0) return;
		boolean inf = qual > 1;
		p.openHandledScreen(w.getBlockState(inf ? b : a).createScreenHandlerFactory(w, inf ? b : a));
		if (!(p.currentScreenHandler instanceof com.swordmasters.raridade.MesaScreenHandler h)) throw new IllegalStateException("bancada não abriu");
		String[][] poe = {{"barra_violanio 12", "barra_violanio 12", "joia_3 2"}, {"pedra_fogo_5 1", "pedra_fogo_5 1", "joia_6 1"}, {"espada_dragao_5 1", "pedra_gelo_6 1", "joia_6 1", "barra_rubranio 3"}, {"espada_dragao_5 1", "pedra_gelo_6 1", "", ""}};
		for (int i = 0; i < poe[qual].length; i++) {
			if (poe[qual][i].isEmpty()) continue;
			String[] x = poe[qual][i].split(" ");
			ItemStack s = new ItemStack(item(x[0]).getItem(), Integer.parseInt(x[1]));
			if (x[0].startsWith("espada")) {
				s = com.swordmasters.raridade.Infusao.por(s, new com.swordmasters.raridade.Infusao.Pedra(com.swordmasters.Elemento.FOGO, 5));
				s = com.swordmasters.raridade.Infusao.por(s, new com.swordmasters.raridade.Infusao.Pedra(com.swordmasters.Elemento.RAIO, 4));
			}
			h.getSlot(i + 1).setStack(s);
		}
		for (int r = 1; r <= 6; r++) p.getInventory().setStack(8 + r, new ItemStack(com.swordmasters.raridade.Raridade.joia(r), 7 - r));
		for (int r = 1; r <= 6; r++) p.getInventory().setStack(17 + r, new ItemStack(com.swordmasters.raridade.Raridade.pedra("raio", r)));
		h.sendContentUpdates();
		// o ponteiro em cima da peça, para a dica aparecer
		MinecraftClient mc = MinecraftClient.getInstance();
		mc.execute(() -> {
			try {
				double e = mc.getWindow().getScaleFactor();
				int x0 = (mc.getWindow().getScaledWidth() - 176) / 2, y0 = (mc.getWindow().getScaledHeight() - 166) / 2;
				double[] v = {qual == 3 ? (x0 + 30) * e : 1, qual == 3 ? (y0 + 38) * e : 1};
				for (int i = 0; i < 2; i++) {
					var f = net.minecraft.client.Mouse.class.getDeclaredField(i == 0 ? "x" : "y");
					f.setAccessible(true);
					f.setDouble(mc.mouse, v[i]);
				}
			} catch (ReflectiveOperationException x) {
				System.out.println("CENA mouse " + x);
			}
		});
	}

	private static void hora(ServerPlayerEntity p, int h) {
		p.getServer().getOverworld().setTimeOfDay(24000 * 40 + h);
	}

	private static void titaNaArena(ServerPlayerEntity p) {
		ServerWorld w = p.getServer().getWorld(com.swordmasters.mundo.Masmorra.MUNDO);
		BlockPos c = new BlockPos(9000, 40, 6000);
		com.swordmasters.mundo.Despertar.montar(w, c);
		ator(w, "tita_eras", com.swordmasters.mundo.Despertar.pes(c), 0);
	}

	/** Uma Fortaleza num campo aberto, já erguida até a etapa pedida, com o portão no norte. */
	private static com.swordmasters.mundo.Fortaleza.Forte fortaleza(ServerPlayerEntity p, int nivel) {
		ServerWorld w = p.getServer().getOverworld();
		BlockPos o = new BlockPos(5000, 150, 5000);
		caixa(w, o.add(-21, 0, -24), o.add(21, 27, 21), Blocks.AIR.getDefaultState());
		caixa(w, o.add(-34, -2, -44), o.add(34, -1, 34), Blocks.GRASS_BLOCK.getDefaultState());
		p.changeGameMode(GameMode.CREATIVE);
		p.setYaw(0);
		p.teleport(w, 5000.5, 150, 4998.5, 0, 0);
		var f = com.swordmasters.mundo.AjudaFortaleza.erguer(w, o, p, nivel);
		if (f == null) throw new IllegalStateException("a fortaleza não nasceu");
		return f;
	}

	private void cena(String n, Perspective o, boolean golpe, Consumer<ServerPlayerEntity> c) {
		cenas.add(new Cena(n, o, c, golpe, null, null, 0));
	}

	private static void diz(boolean ok, String o) {
		System.out.println((ok ? "CENA CERTO " : "CENA ERRADO ") + o);
	}

	private static void teclaAndar(boolean anda, boolean pula) {
		MinecraftClient.getInstance().execute(() -> {
			MinecraftClient.getInstance().options.forwardKey.setPressed(anda);
			MinecraftClient.getInstance().options.jumpKey.setPressed(pula);
		});
	}

	private static final Vec3d PALCO = new Vec3d(5000.5, 180, 4300.5);

	/** Um palco de grama visto de lado; as figuras existem só no jogo de quem vê. */
	private void corpo(String n, int filme, double longe, double alto, Runnable poe, int... fotos) {
		cenas.add(new Cena("ataque-corpo-" + n, Perspective.FIRST_PERSON, p -> {
			hora(p, 5000);
			ServerWorld w = p.getServer().getOverworld();
			BlockPos c = BlockPos.ofFloored(PALCO);
			for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) w.getChunk((c.getX() >> 4) + x, (c.getZ() >> 4) + z);
			caixa(w, c.add(-14, -1, -8), c.add(14, -1, 14), Blocks.GRASS_BLOCK.getDefaultState());
			camera(p, w, PALCO.add(0, 1.3 + alto, -longe), PALCO.add(0, 0.95, 0));
		}, false, p -> MinecraftClient.getInstance().execute(() -> {
			com.swordmasters.cliente.Figuras.limpa();
			poe.run();
			com.swordmasters.cliente.Figuras.comeca();
			if (n.equals("anda")) com.swordmasters.Agenda.depois(20, () -> MinecraftClient.getInstance().execute(() -> diz(com.swordmasters.cliente.Figuras.ver(0).joelho() > 15, "o joelho dobra andando: " + com.swordmasters.cliente.Figuras.ver(0).joelho())));
		}), fotos, filme));
	}

	/** Um ataque de verdade contra um alvo de mentira, com fotos em vários momentos ou um filme de tantos ticks. */
	private void ataque(String n, int filme, Consumer<ServerPlayerEntity> monta, Consumer<ServerPlayerEntity> solta, int... fotos) {
		cenas.add(new Cena("ataque-" + n, Perspective.FIRST_PERSON, monta, false, solta, fotos, filme));
	}

	private void chefeAtaca(String lugar, String n, boolean furia, int qual, int h, int filme, int... fotos) {
		ataque(n + "-" + qual, filme, p -> {
			hora(p, h);
			longe = 1.4;
			chefe(p, lugar, n, 0);
			longe = 1;
		}, p -> {
			PlayerEntity b = boneco(p, 0.48);
			AjudaChefe.soltar(ATORES.get(0), b, furia, qual);
		}, fotos);
	}

	private void bichoAtaca(String n, int filme, int... fotos) {
		ataque(n, filme, p -> {
			hora(p, 4000);
			longe = 1.6;
			if (List.of("yeti", "salamandra", "cogumelao", "sentinela", "carrasco", "espantalho").contains(n)) bicho(p, n);
			else chefe(p, List.of("cavaleiro_gelo", "golem", "farao", "samurai").contains(n) ? "tita_areia" : "mestre", n, 0);
			longe = 1;
		}, p -> {
			PlayerEntity b = boneco(p, 0.5);
			AjudaChefe.especial(ATORES.get(0), b);
		}, fotos);
	}

	/** Alvo invisível entre o monstro e a câmera. */
	private static PlayerEntity boneco(ServerPlayerEntity p, double k) {
		if (ATORES.get(0).isRemoved()) { // o pedaço do mundo recarregou e trouxe outra cópia dele
			Monstro x = ATORES.get(0);
			var l = x.getWorld().getEntitiesByClass(Monstro.class, x.getBoundingBox().expand(3), e -> e.getType() == x.getType());
			if (!l.isEmpty()) ATORES.set(0, l.get(0));
		}
		Monstro m = ATORES.get(0);
		var f = net.fabricmc.fabric.api.entity.FakePlayer.get((ServerWorld) m.getWorld());
		// de lado para a câmera, para o ataque aparecer inteiro
		Vec3d q = m.getPos().add(p.getPos().subtract(m.getPos()).multiply(k).rotateY(0.75f));
		float olha = (float) Math.toDegrees(Math.atan2(m.getX() - q.x, q.z - m.getZ()));
		m.setYaw(olha);
		m.setBodyYaw(olha);
		m.setHeadYaw(olha);
		m.setAiDisabled(false);
		m.setNoGravity(false);
		f.refreshPositionAndAngles(q.x, m.getY(), q.z, 0, 0);
		f.setHealth(20);
		return f;
	}

	private static double longe = 1;

	private static void ritmo(ServerPlayerEntity p, float r) {
		p.getServer().getTickManager().setTickRate(r);
	}

	private void roteiro() {
		var olho = Perspective.FIRST_PERSON;
		cena("zz-aquece", olho, false, p -> chefe(p, "mestre", "mestre", 0));
		// arena, chefe, elemento do golpe, hora
		String[][] chefes = {{"mestre_dojo", "mestre_dojo", "vento", "3500"}, {"mestre", "mestre", "caos", "3500"}, {"hidra", "hidra", "veneno", "3500"}, {"tita_areia", "tita_areia", "terra", "3500"}, {"colosso", "colosso", "fogo", "0"}, {"senhor_brasas", "senhor_brasas", "fogo", "0"}, {"soberano", "soberano_2", "supremo", "0"}, {"devorador", "devorador", "astral", "0"}, {"forjador", "forjador", "supremo", "0"},
				{"mestre", "conde", "sangue", "13200"}, {"mestre", "arauto", "luz", "3500"}, {"soberano", "carcereiro", "wither", "0"}, {"colosso", "guarda_cinzas", "fogo", "0"}, {"soberano", "guarda_crepusculo", "sombra", "0"}, {"mestre", "guarda_inverno", "gelo", "3500"}, {"mestre", "guarda_lua", "astral", "17500"}, {"hidra", "guarda_podridao", "veneno", "3500"}, {"tita_areia", "guarda_tempestade", "raio", "13400"}, {"soberano", "soberano", "vazio", "0"}};
		for (int c0 = 0; c0 < chefes.length; c0++) for (int q = 0; q < 2; q++) {
			String[] c = chefes[c0];
			int k = q;
			cena("chefe-" + c[1] + "-" + (q + 1), olho, q == 1, p -> {
				hora(p, Integer.parseInt(c[3]));
				golpe = com.swordmasters.Elemento.de(c[2]);
				chefe(p, c[0], c[1], k);
			});
		}
		for (String n : List.of("javali_runico", "yeti", "espantalho", "cogumelao", "mariposa", "salamandra", "carrasco", "brasalume", "sentinela", "arraia", "cavaleiro_estelar")) cena("monstro-" + n, olho, false, p -> {
			hora(p, 4000);
			bicho(p, n);
		});
		// nome da arena, chefe, fúria, qual ataque, hora, filme, momentos das fotos
		for (int k : new int[]{0, 1, 2, 8, 10}) ataque("hud-guia-" + k, 0, p -> {
			hora(p, 5000);
			heroi(p, "planicie", new int[]{9, 9}, "guerreiro", "espada_terra", null);
			if (k < 3) p.getInventory().clear();
			p.changeGameMode(GameMode.SURVIVAL);
			var f = Niveis.de(p);
			f.passo = 10;
			f.feitas.clear();
			f.classe = k > 5 && k < 10 ? "guerreiro" : "";
			f.nivel = k == 7 ? 6 : 12;
			if (k == 0) p.getInventory().insertStack(new ItemStack(item("gema_terra").getItem(), 2));
			if (k == 10) f.passo = 5;
			Niveis.salvar(p);
		}, p -> {
			var f = Niveis.de(p);
			if (k < 10) f.passo = k;
			else f.classe = "guerreiro";
			Niveis.salvar(p);
			if (k == 10) com.swordmasters.nivel.Passos.conferir(p);
		}, k == 10 ? 3 : 9);
		for (String n : List.of("quebra", "hud-quebra")) ataque(n, n.startsWith("hud") ? 0 : 96, p -> {
			hora(p, 3500);
			longe = 1.4;
			chefe(p, "mestre", "mestre", 0);
			longe = 1;
		}, p -> {
			PlayerEntity b = boneco(p, 0.48);
			Monstro m = ATORES.get(0);
			m.abalar(0.8f);
			AjudaChefe.soltar(m, b, true, 0);
			com.swordmasters.Agenda.depois(16, () -> m.quebrar((ServerWorld) m.getWorld()));
		}, 12, 20, 40);
		for (String[] n : new String[][]{{"hidra", "hidra"}, {"soberano", "carcereiro"}, {"mestre", "arauto"}, {"devorador", "devorador"}}) ataque("cura-" + n[1], n[1].equals("carcereiro") ? 0 : 84, p -> {
			hora(p, 3500);
			longe = 1.3;
			chefe(p, n[0], n[1], 0);
			longe = 1;
		}, p -> {
			boneco(p, 0.48);
			Monstro m = ATORES.get(0);
			m.setHealth(m.getMaxHealth() / 2);
			m.comecarCura((ServerWorld) m.getWorld());
			com.swordmasters.Agenda.depois(62, () -> {
				for (int k = 0; k < 6; k++) {
					m.timeUntilRegen = 0;
					m.damage(m.getDamageSources().playerAttack(p), m.getMaxHealth());
					if (!m.curando()) break;
				}
			});
		}, 40, 66);
		ataque("hud-tonto", 0, p -> {
			hora(p, 3500);
			chefe(p, "soberano", "carcereiro", 0);
		}, p -> {
			boneco(p, 0.5);
			p.changeGameMode(GameMode.SURVIVAL);
			com.swordmasters.Atordoar.atordoar(p);
		}, 6, 12);
		chefeAtaca("forjador", "forjador", false, 0, 0, 76, 26, 58);
		chefeAtaca("forjador", "forjador", true, 1, 0, 90, 34, 50);
		chefeAtaca("forjador", "forjador", false, 2, 0, 0, 14, 28);
		chefeAtaca("forjador", "forjador", false, 3, 0, 0, 20, 33);
		chefeAtaca("forjador", "forjador", false, 4, 0, 96, 40, 66);
		chefeAtaca("mestre", "guarda_inverno", false, 3, 3500, 0, 30, 60);
		chefeAtaca("colosso", "guarda_cinzas", false, 3, 0, 60, 34, 50);
		chefeAtaca("tita_areia", "guarda_tempestade", false, 3, 13400, 0, 30, 61);
		chefeAtaca("hidra", "guarda_podridao", false, 3, 3500, 0, 30, 60);
		chefeAtaca("mestre", "guarda_lua", false, 3, 17500, 56, 28, 45);
		chefeAtaca("soberano", "guarda_crepusculo", false, 3, 0, 0, 24, 33);
		for (String n : List.of("hidra", "tita_areia", "senhor_brasas", "devorador")) ataque("arena-" + n, 0, p -> {
			hora(p, 3500);
			longe = 1.4;
			chefe(p, n, n, 0);
			longe = 1;
		}, p -> AjudaChefe.arena(ATORES.get(0), boneco(p, 0.48)), 24, 42);
		for (String n : List.of("mestre", "colosso", "devorador", "forjador")) ataque("musica-" + n, 0, p -> {
			hora(p, 3500);
			longe = 1.6;
			chefe(p, n, n, 0);
			longe = 1;
		}, p -> { }, 40, 100);
		for (String[] g : new String[][]{Censo.MUNDO, Censo.INFERNO, Censo.FIM}) for (String b : g) cena("censo-" + b, olho, false, p -> Censo.fazer(p, b));
		cena("censo-zz", olho, false, p -> Censo.minerios());
		// conta os minérios de verdade em 49 pedaços de cada mundo
		cena("conta-minerios", olho, false, p -> {
			var vai = List.of(World.OVERWORLD, World.NETHER, World.END);
			for (var k : vai) {
				ServerWorld w = p.getServer().getWorld(k);
				java.util.TreeMap<String, Integer> n = new java.util.TreeMap<>();
				for (int x = -3; x <= 3; x++) for (int z = -3; z <= 3; z++) {
					var c = w.getChunk(x, z);
					for (var s : c.getSectionArray()) if (!s.isEmpty()) for (int i = 0; i < 4096; i++) {
						BlockState b = s.getBlockState(i & 15, i >> 8, i >> 4 & 15);
						String q = Registries.BLOCK.getId(b.getBlock()).getPath();
						if (q.startsWith("minerio_") || q.contains("diamond_ore") || q.contains("iron_ore")) n.merge(q, 1, Integer::sum);
					}
				}
				System.out.println("CENA minerios " + k.getValue() + " " + n);
			}
		});
		cena("raro-pedras", olho, false, p -> {
			List<String> l = new ArrayList<>();
			for (String e : List.of("fogo", "gelo", "raio", "sombra", "terra")) for (int r = 1; r <= 6; r++) l.add(r == 1 ? "gema_" + e : "pedra_" + e + "_" + r);
			vitrine(p, l.toArray(String[]::new), 6, 1.7);
		});
		cena("raro-gemas", olho, false, p -> {
			List<String> l = new ArrayList<>();
			for (String k : List.of("minerio_", "bruto_", "barra_")) for (String m : com.swordmasters.raridade.Raridade.METAIS) l.add(k + m);
			for (int r = 1; r <= 6; r++) l.add("joia_" + r);
			vitrine(p, l.toArray(String[]::new), 6, 2);
		});
		cena("raro-bancadas", olho, false, p -> bancadas(p, -1));
		for (int k = 0; k < 4; k++) {
			int q = k;
			cena("tela-raro-" + k, olho, false, p -> bancadas(p, q));
		}
		for (int k = 0; k < 2; k++) {
			boolean inf = k == 1;
			cena("tela-raro-jei-" + k, olho, false, p -> {
				bancadas(p, inf ? 2 : 0);
				com.swordmasters.Agenda.depois(16, () -> MinecraftClient.getInstance().execute(() -> System.out.println("CENA jei " + com.swordmasters.cliente.jei.Jei.abrirBancada(inf))));
			});
		}
		for (int k = 0; k < 6; k++) {
			int q = k;
			ataque("arq-" + k, 0, p -> {
				ServerWorld w = p.getServer().getOverworld();
				BlockPos o = new BlockPos(4000, 180, 4400);
				caixa(w, o.add(-14, -1, -14), o.add(14, -1, 20), Blocks.MOSS_BLOCK.getDefaultState());
				for (int i = 0; i < 6; i++) {
					var m = net.minecraft.entity.EntityType.HUSK.create(w);
					m.setAiDisabled(true);
					m.getAttributeInstance(net.minecraft.entity.attribute.EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(1000);
					m.setHealth(1000);
					m.refreshPositionAndAngles(4000 + (i % 3 - 1) * 2.5, 180, 4407 + i / 3 * 2.5, 180, 0);
					w.spawnEntity(m);
				}
				p.teleport(w, 4000.5, 180, 4398, 0, 12);
				var fi = Niveis.de(p);
				fi.classe = "arqueira";
				fi.segunda = fi.monarca = "";
				fi.nivel = 90;
				Niveis.salvar(p);
				com.swordmasters.Mana.somar(p, 9999);
				p.changeGameMode(GameMode.CREATIVE);
				p.equipStack(EquipmentSlot.MAINHAND, item("vendaval_4"));
			}, p -> com.swordmasters.classe.Habilidades.usarNa(p, List.of(0, 1, 2, 5, 3, 4).get(q)), 4, 12, 40);
		}
		for (int k = 0; k < 4; k++) {
			int q = k;
			cena((k == 2 ? "ataque-hud-" : "") + "arq-puxa-" + k, List.of(Perspective.THIRD_PERSON_FRONT, Perspective.THIRD_PERSON_BACK, Perspective.FIRST_PERSON, Perspective.THIRD_PERSON_FRONT).get(k), false, p -> {
				heroi(p, "planicie", new int[]{9, 9}, "arqueira", "vendaval" + List.of("_4", "_3", "_2", "").get(q), null);
				ServerWorld w = p.getServer().getOverworld();
				caixa(w, new BlockPos(3986, 179, 4386), new BlockPos(4014, 179, 4414), Blocks.MOSS_BLOCK.getDefaultState());
				p.teleport(w, 4000.5, 180, 4400, 20, 0);
				if (q < 3) {
					com.swordmasters.Agenda.repetir(40, 2, n -> MinecraftClient.getInstance().execute(() -> {
						var mc = MinecraftClient.getInstance();
						mc.options.useKey.setPressed(true);
						if (mc.player != null && !mc.player.isUsingItem()) mc.player.setCurrentHand(net.minecraft.util.Hand.MAIN_HAND);
					}));
				}
				com.swordmasters.Agenda.depois(100, () -> MinecraftClient.getInstance().execute(() -> MinecraftClient.getInstance().options.useKey.setPressed(false)));
			});
		}
		// ---------- 5.5: talentos ----------
		for (int k = 0; k < 8; k++) {
			String g = k < 7 ? com.swordmasters.classe.Classes.LISTA.get(k) : "guerreiro";
			int q = k;
			cena("tela-tal-" + k, olho, false, p -> {
				p.changeGameMode(GameMode.CREATIVE);
				var fi = Niveis.de(p);
				fi.nivel = q == 7 ? 12 : 130;
				fi.classe = g;
				fi.segunda = fi.monarca = fi.vocacao = "";
				java.util.Arrays.fill(fi.talentos, 0);
				if (q < 7) for (int i : new int[]{0, 0, 0, 1, 1, 2, 3, 3, 3, 4, 5, 5, 6}) fi.talentos[(i + q * 5) % 15]++;
				Niveis.salvar(p);
				com.swordmasters.Agenda.depois(8, () -> MinecraftClient.getInstance().execute(() -> {
					com.swordmasters.cliente.PainelScreen.irPara(com.swordmasters.cliente.PainelScreen.Aba.TALENTOS, null);
					com.swordmasters.cliente.PainelScreen.talento(q == 7 ? 0 : (q * 5 + 4) % 15);
					MinecraftClient.getInstance().setScreen(new com.swordmasters.cliente.PainelScreen());
				}));
			});
		}
		// ---------- 5.2: combate ----------
		for (int k = 0; k < 4; k++) {
			int q = k;
			cena("rola-" + k, k == 1 ? Perspective.THIRD_PERSON_FRONT : Perspective.THIRD_PERSON_BACK, false, p -> {
				heroi(p, "planicie", new int[]{9, 9}, "guerreiro", "espada_fogo_3", null);
				ServerWorld w = p.getServer().getOverworld();
				caixa(w, new BlockPos(3950, 179, 4350), new BlockPos(4050, 179, 4450), Blocks.GRASS_BLOCK.getDefaultState());
				p.teleport(w, 4000.5, 180, 4400.5, 0, 8);
				com.swordmasters.Agenda.repetir(400, 1, n -> {
					int r = (n * 10 + q * 3) % 40;
					if (n % (10 + q) == 0) net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.send(p, new com.swordmasters.Rolamento.Rolou(p.getId(), 90));
				});
			});
		}
		ataque("hud-numeros", 0, p -> {
			ServerWorld w = p.getServer().getOverworld();
			hora(p, 5000);
			BlockPos o = new BlockPos(4000, 180, 4400);
			caixa(w, o.add(-14, -1, -14), o.add(14, -1, 20), Blocks.SMOOTH_STONE.getDefaultState());
			for (int i = 0; i < 3; i++) {
				var m = net.minecraft.entity.EntityType.HUSK.create(w);
				m.setAiDisabled(true);
				m.getAttributeInstance(net.minecraft.entity.attribute.EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(1000);
				m.setHealth(1000);
				m.refreshPositionAndAngles(3998.5 + i * 2, 180, 4402.5, 180, 0);
				w.spawnEntity(m);
			}
			p.teleport(w, 4000.5, 180, 4398.5, 0, 5);
			p.changeGameMode(GameMode.SURVIVAL);
			p.equipStack(EquipmentSlot.MAINHAND, item("espada_fogo_3"));
		}, p -> com.swordmasters.Agenda.repetir(24, 3, n -> {
			var l = p.getServerWorld().getEntitiesByClass(net.minecraft.entity.mob.HuskEntity.class, p.getBoundingBox().expand(8), x -> x.isAlive());
			for (var e : l) {
				e.timeUntilRegen = 0;
				if (n % l.size() == l.indexOf(e)) e.damage(p.getDamageSources().playerAttack(p), 14 + n);
			}
			if (n == 9) com.swordmasters.Rolamento.rolar(p, 0);
			if (n == 10) p.damage(p.getDamageSources().mobAttack(l.get(0)), 5);
		}), 24, 40, 60);
		// a mesma chama, com a câmera dentro dela
		ataque("dentro", 0, p -> {
			ServerWorld w = p.getServer().getOverworld();
			hora(p, 5000);
			caixa(w, new BlockPos(3986, 179, 4386), new BlockPos(4014, 179, 4420), Blocks.SMOOTH_STONE.getDefaultState());
			p.teleport(w, 4000.5, 180, 4400.5, 0, 5);
		}, p -> {
			ServerWorld w = p.getServerWorld();
			for (String s : List.of("pilar", "cupula", "espinhos")) com.swordmasters.rede.Golpes.zona(w, s, com.swordmasters.Elemento.FOGO, new Vec3d(4000.5, 180, 4400.5), 4, 10, new Vec3d(4000.5, 180, 4400.5));
		}, 6, 12, 17);
		// ---------- 6.7: física e partículas em 3D ----------
		for (int k = 0; k < 3; k++) {
			int q = k;
			ataque("fis-po-" + k, 0, p -> {
				hora(p, 5000);
				ServerWorld w = p.getServer().getOverworld();
				BlockPos c = new BlockPos(4600, 180, 4300);
				w.getChunk(c);
				caixa(w, c.add(-9, -1, -9), c.add(9, -1, 9), Blocks.SMOOTH_STONE.getDefaultState());
				camera(p, w, new Vec3d(4600.5, 181.9, 4296.4), new Vec3d(4600.5, 180.5, 4300.5));
			}, p -> {
				String[][] n = {{"fogo", "gelo", "raio", "agua", "vento", "terra"}, {"veneno", "sangue", "luz", "sombra", "astral", "vazio"}, {"wither", "dragao", "caos", "supremo", "trindade", "faisca"}};
				for (int i = 0; i < 6; i++) p.getServerWorld().spawnParticles(p, com.swordmasters.Po.de(n[q][i], n[q][i].equals("faisca") ? 0xFFC860 : 0xFFFFFF, 1.6f), true, 4602.7 - (i % 3) * 2.2, i < 3 ? 182 : 181, i < 3 ? 4301.3 : 4299.4, 14, 0.25, 0.2, 0.25, 0.04);
			}, 4, 12, 26, 40);
		}
		ataque("fis-chao", 0, p -> {
			hora(p, 5000);
			ServerWorld w = p.getServer().getOverworld();
			BlockPos c = new BlockPos(4600, 180, 4300);
			w.getChunk(c);
			caixa(w, c.add(-9, -1, -9), c.add(9, -1, 9), Blocks.GRASS_BLOCK.getDefaultState());
			camera(p, w, new Vec3d(4600.5, 181.9, 4295.6), new Vec3d(4600.5, 180.6, 4300.5));
		}, p -> {
			String[] n = {"espada_fogo_5", "espada_luz_5", "espada_dragao_5", "espada_gelo_5", "espada_caos_5", "quebra_eras", "espada_vazio_5", "espada_wither_5"};
			for (int i = 0; i < n.length; i++) {
				var e = new net.minecraft.entity.ItemEntity(p.getServerWorld(), 4604 - i, 181.6 + i % 2 * 0.5, 4300 + i % 2 * 1.4, item(n[i]), 0, 0.1, 0);
				e.setPickupDelayInfinite();
				p.getServerWorld().spawnEntity(e);
			}
		}, 4, 9, 40);
		for (int k = 0; k < 2; k++) {
			boolean fora = k == 1;
			ataque("hud-fis-mao-" + k, 0, p -> {
				heroi(p, "planicie", new int[]{9, 9}, "guerreiro", "espada_agua_5", null);
				if (fora) p.changeGameMode(GameMode.SURVIVAL);
			}, p -> com.swordmasters.Agenda.repetir(30, 1, i -> {
				if (fora && i == 0) p.setVelocity(0, 0.6, 0);
				if (fora && i == 0) p.velocityModified = true;
				if (!fora && i < 10) p.networkHandler.requestTeleport(p.getX(), p.getY(), p.getZ(), p.getYaw() + 14, p.getPitch());
			}), 3, 6, 9, 13, 20, 34);
		}
		// ---------- 6.7: a espada na mão, com o braço, nos golpes ----------
		String[] golpeia = {"espada_agua_5", "espada_luz_5", "espada_astral_5", "espada_vazio_5"};
		for (int k = 0; k < golpeia.length; k++) {
			String n = golpeia[k];
			ataque("hud-punho-" + n, 0, p -> heroi(p, "planicie", new int[]{9, 9}, "guerreiro", n, n.endsWith("agua_5") ? "espada_fogo_5" : null), p -> com.swordmasters.Agenda.repetir(40, 1, i -> {
				if (i == 2 || i == 12 || i == 22) p.swingHand(net.minecraft.util.Hand.MAIN_HAND, true);
			}), 1, 4, 5, 6, 8, 14, 16, 18, 24, 26);
		}
		for (int k = 0; k < 3; k++) {
			String n = List.of("espada_agua_5", "espada_luz_5", "quebra_eras").get(k), o2 = k == 0 ? "espada_fogo_5" : null;
			cenas.add(new Cena("ataque-hud-corpo-" + k, Perspective.THIRD_PERSON_FRONT, p -> heroi(p, "planicie", new int[]{9, 9}, "guerreiro", n, o2), false, p -> com.swordmasters.Agenda.repetir(20, 1, i -> {
				if (i == 2) p.swingHand(net.minecraft.util.Hand.MAIN_HAND, true);
			}), new int[]{1, 5, 7}, 0));
		}
		for (int v = 0; v < 3; v++) {
			int vira = List.of(90, 215, 145).get(v);
			cena("lisa-pega-" + v, olho, false, p -> {
				hora(p, 5000);
				ServerWorld w = p.getServer().getOverworld();
				BlockPos c = new BlockPos(4700, 180, 4300);
				w.getChunk(c);
				caixa(w, c.add(-12, -1, -12), c.add(12, -1, 12), Blocks.GRASS_BLOCK.getDefaultState());
				for (var e : w.getEntitiesByClass(net.minecraft.entity.decoration.ArmorStandEntity.class, new net.minecraft.util.math.Box(c).expand(20), e -> true)) e.discard();
				String[] n = {"espada_fogo_5", "espada_luz_5", "espada_dragao_5", "espada_sombra_5", "espada_vazio_5", "espada_wither_5"};
				for (int i = 0; i < n.length; i++) {
					var e = new net.minecraft.entity.decoration.ArmorStandEntity(w, c.getX() + 5.5 - i * 2, c.getY(), c.getZ() + 0.5);
					var t = new net.minecraft.nbt.NbtCompound();
					t.putBoolean("ShowArms", true);
					t.putBoolean("NoBasePlate", true);
					e.readCustomDataFromNbt(t);
					e.setNoGravity(true);
					e.setRightArmRotation(new net.minecraft.util.math.EulerAngle(-18, 0, 0));
					e.setLeftArmRotation(new net.minecraft.util.math.EulerAngle(i == 0 ? -18 : 8, 0, 0));
					e.setYaw(vira);
					e.setBodyYaw(vira);
					e.setHeadYaw(vira);
					e.equipStack(EquipmentSlot.MAINHAND, item(n[i]));
					if (i == 0) e.equipStack(EquipmentSlot.OFFHAND, item("espada_agua_5"));
					w.spawnEntity(e);
				}
				camera(p, w, new Vec3d(4700.5, 181.4, 4294.6), new Vec3d(4700.5, 181, 4300.5));
			});
		}
		// ---------- 6.6: as espadas lisas ----------
		String[] lisas = {"espada_fogo_5", "espada_raio_5", "espada_agua_5", "espada_vento_5", "espada_sangue_5", "espada_luz_5", "espada_terra_5", "espada_dragao_5", "espada_gelo_5", "espada_veneno_5", "espada_sombra_5", "espada_caos_5", "espada_supremo_5", "espada_vazio_5", "espada_wither_5", "espada_astral_5"};
		String[][] fileiras = {java.util.Arrays.copyOfRange(lisas, 0, 6), java.util.Arrays.copyOfRange(lisas, 6, 11), java.util.Arrays.copyOfRange(lisas, 11, 16), {"lamina_brasas", "lamina_primordial", "lamina_partida", "oitava_lamina", "quebra_eras"}, {"espada_fogo_5_gelo", "espada_vento_5_sangue", "espada_gelo_5_fogo", "espada_terra_5_raio", "espada_supremo_5_trindade"}, {"espada_luz", "espada_luz_2", "espada_luz_3", "espada_luz_4", "espada_luz_5"}};
		for (int k = 0; k < fileiras.length; k++) {
			String[] q = fileiras[k];
			cena("lisa-fila-" + k, olho, false, p -> {
				vitrine(p, new String[0], 5, 2.4);
				var s = p.getServer();
				for (int i = 0; i < q.length; i++) {
					item(q[i]);
					s.getCommandManager().executeWithPrefix(s.getCommandSource().withSilent(), String.format(Locale.ROOT, "execute in minecraft:overworld run summon item_display %.2f %.2f %.2f {item:{id:'swordmasters:%s',count:1},item_display:'fixed',brightness:{sky:15,block:15},Rotation:[20f,0f],transformation:{left_rotation:[0f,0f,0.3827f,0.9239f],right_rotation:[0f,0f,0f,1f],translation:[0f,0f,0f],scale:[4f,4f,4f]}}", p.getX() + (q.length - 1) * 1.15 - i * 2.3, p.getY() + 1.7, p.getZ() + 6, q[i]));
				}
			});
		}
		// ---------- 7.1: o corpo articulado ----------
		corpo("anda", 0, 4, 0, () -> {
			String[][] q = {{null, null}, {"dragao_5", "espada_dragao_5"}, {"guerreiro", "espada_agua_5"}, {"minecraft:iron", "minecraft:torch"}};
			for (int k = 0; k < 4; k++) {
				double x0 = PALCO.x - 7 + k * 2.3;
				com.swordmasters.cliente.Figuras.nova(q[k][0], q[k][1], null, x0, PALCO.y, PALCO.z, -90, (f, t) -> {
					if (t == 1) f.bate(false);
					f.x = x0 + t * 0.216;
				});
			}
		}, 16, 18, 20, 22, 24);
		corpo("corre", 0, 4, 0, () -> {
			String[][] q = {{null, null}, {"dragao_5", "espada_dragao_5"}, {"guerreiro", "espada_agua_5"}, {"assassino", "espada_astral_5"}};
			for (int k = 0; k < 4; k++) {
				double x0 = PALCO.x - 9 + k * 2.3;
				com.swordmasters.cliente.Figuras.nova(q[k][0], q[k][1], null, x0, PALCO.y, PALCO.z, -90, (f, t) -> {
					if (t == 1) f.bate(false);
					f.e.setSprinting(true);
					f.x = x0 + t * 0.28;
				});
			}
		}, 18, 20, 22, 24, 26, 28);
		corpo("lados", 0, 4.6, 1, () -> {
			// de costas, para a esquerda, para a direita e agachado, todos olhando para a câmera de lado
			double[][] v = {{0, 0.16}, {0.12, 0}, {-0.12, 0}, {0, -0.065}};
			for (int k = 0; k < 4; k++) {
				double[] d = v[k];
				double x0 = PALCO.x + 3.6 - k * 2.4 - d[0] * 18, z0 = PALCO.z - d[1] * 18;
				com.swordmasters.cliente.Figuras.nova(k == 1 ? null : "guerreiro", k == 1 ? null : "espada_dragao_5", null, x0, PALCO.y, z0, 180, (f, t) -> {
					if (d[1] < 0) f.agacha(true);
					f.x = x0 + d[0] * t;
					f.z = z0 + d[1] * t;
				});
			}
		}, 16, 18, 20, 22);
		corpo("pula", 0, 4.6, 0, () -> {
			for (int k = 0; k < 4; k++) {
				int n = k;
				com.swordmasters.cliente.Figuras.nova(k == 0 ? null : k == 2 ? "dragao_5" : "guerreiro", k == 0 ? null : k == 3 ? "espada_luz_5" : "espada_dragao_5", null, PALCO.x + 3.8 - k * 2.5, PALCO.y, PALCO.z, -130, (f, t) -> {
					double h = 0, s = 0.42;
					if (n < 3) {
						int u = t - 8;
						for (int i = 0; i < u; i++) {
							h += s;
							s = (s - 0.08) * 0.98;
						}
						if (n == 2 && u > 0) h += 0.9 * Math.min(1, u / 6.0) * 2; // de mais alto
						if (u > 0 && h < 0) h = 0;
						f.chao = h <= 0;
						f.y = PALCO.y + Math.max(0, h);
					} else {
						if (t == 8) f.rola(-90);
						if (t == 20) f.agacha(true);
					}
				});
			}
		}, 5, 9, 11, 14, 17, 19, 20, 21, 22, 23, 24, 28);
		corpo("luta", 0, 4.4, 0, () -> {
			String[][] q = {{"espada_dragao_5", null}, {"espada_astral_5", null}, {"espada_fogo_5", "espada_agua_5"}, {"adaga_vazio_2", "adaga_fogo_2"}};
			for (int k = 0; k < 4; k++) com.swordmasters.cliente.Figuras.nova(k % 2 == 0 ? "guerreiro" : null, q[k][0], q[k][1], PALCO.x + 3.9 - k * 2.6, PALCO.y, PALCO.z, 150, (f, t) -> {
				if (t % 12 == 3) f.bate(q[(int) Math.round((PALCO.x + 3.9 - f.x) / 2.6)][1] != null && t % 24 == 15);
			});
		}, 2, 5, 7, 9, 11, 17, 19, 21, 29, 31, 33, 41, 43, 45, 58);
		corpo("soco", 0, 4.4, 0, () -> {
			String[][] q = {{null, null}, {"minecraft:iron_pickaxe", null}, {"minecraft:diamond_block", "minecraft:torch"}, {"minecraft:bow", null}};
			for (int k = 0; k < 4; k++) com.swordmasters.cliente.Figuras.nova(k % 2 == 0 ? null : "minecraft:iron", q[k][0], q[k][1], PALCO.x + 3.9 - k * 2.6, PALCO.y, PALCO.z, 150, (f, t) -> {
				if (t == 5) f.bate(false);
			});
		}, 3, 7, 9, 20);
		corpo("filme", 220, 5.6, 0.3, () -> com.swordmasters.cliente.Figuras.nova("guerreiro", "espada_agua_5", null, PALCO.x - 2, PALCO.y, PALCO.z, 180, (f, t) -> {
			// uma volta andando, uma correndo com um pulo, a luta e o rolamento
			double v = t < 15 ? 0 : t < 70 ? 0.2 : t < 125 ? 0.28 : 0;
			f.e.setSprinting(t >= 70 && t < 125);
			double r = 2;
			if (v > 0) {
				f.olha += (float) Math.toDegrees(v / r);
				f.x -= Math.sin(Math.toRadians(f.olha)) * v;
				f.z += Math.cos(Math.toRadians(f.olha)) * v;
			} else if (t >= 125) f.olha += net.minecraft.util.math.MathHelper.wrapDegrees(150 - f.olha) * 0.25f;
			double h = 0, s = 0.42;
			for (int i = 0; i < t - 95; i++) {
				h += s;
				s = (s - 0.08) * 0.98;
			}
			f.chao = t <= 95 || h <= 0;
			f.y = PALCO.y + (t <= 95 ? 0 : Math.max(0, h));
			if (t >= 135 && t < 186 && (t - 135) % 12 == 0) f.bate(false);
			if (t == 200) f.rola((int) f.olha + 90);
			if (t >= 200 && t < 206) f.x += 0.3;
		}));
		// ---------- 7.2: a postura de cada chefe e a sequência que só ele faz ----------
		Object[][] armados = {{"arauto", 20, 34, 58}, {"carcereiro", 18, 42, 68}, {"conde", 16, 34, 62}, {"guarda_inverno", 22, 42, 68}, {"guarda_tempestade", 18, 40, 64}, {"guarda_crepusculo", 26, 38, 52}, {"guarda_podridao", 24, 48, 74}, {"guarda_aurora", 20, 54, 80}, {"guarda_mares", 24, 62, 84}, {"guarda_montanhas", 10, 30, 60}, {"guarda_abismo", 12, 34, 44}, {"mestre", 18, 44, 70}, {"soberano", 30, 44, 60}, {"soberano_2", 22, 46, 72},
				{"senhor_brasas", 26, 40, 56}, {"forjador", 22, 58, 84}, {"rei_partido", 28, 54, 82}, {"ferrugem", 30, 50, 64}};
		for (Object[] q : armados) {
			String n = (String) q[0];
			ataque("chefe-" + n, 0, p -> {
				hora(p, 5000);
				ServerWorld w = p.getServer().getOverworld();
				double alto = Monstros.TIPOS.get(n).getHeight();
				BlockPos c = BlockPos.ofFloored(PALCO);
				for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) w.getChunk((c.getX() >> 4) + x, (c.getZ() >> 4) + z);
				caixa(w, c.add(-20, -1, -16), c.add(20, -1, 20), Blocks.GRASS_BLOCK.getDefaultState());
				ator(w, n, PALCO, 168);
				camera(p, w, PALCO.add(alto * 0.5, 1.2 + alto * 0.45, -alto * 1.45 - 1.6), PALCO.add(0, alto * 0.48, 0));
			}, p -> com.swordmasters.Agenda.repetir(16, 1, i -> {
				var m = ATORES.get(0);
				if (i == 2) m.setAttacking(true);
				if (i == 15) {
					var b = net.fabricmc.fabric.api.entity.FakePlayer.get((ServerWorld) m.getWorld());
					b.refreshPositionAndAngles(m.getX() - 1.2, m.getY(), m.getZ() - 4, 0, 0);
					b.setHealth(20);
					AjudaChefe.soltar(m, b, false, AjudaChefe.ataques(m) - 1);
				}
			}), 1, 14, 15 + (int) q[1] + 1, 15 + (int) q[2] + 1, 15 + (int) q[3] + 1);
		}
		// ---------- 9.3: cada ataque com a textura do elemento ----------
		for (var el : com.swordmasters.Elemento.values()) for (int v = 0; v < 2; v++) {
			int q = v;
			corpo("tex-" + el.id() + "-" + v, 0, 7.6, 2.4, () -> {
				Vec3d z = Vec3d.ZERO, c = PALCO.add(0, 0, 1);
				if (q == 0) {
					com.swordmasters.cliente.Figuras.golpe("zona", "espinhos", el, c.add(5, 0, 0), z, 1.7f, 12, 14, 0);
					com.swordmasters.cliente.Figuras.golpe("zona", "pilar", el, c.add(1.4, 0, 0), z, 1.5f, 12, 14, 0);
					com.swordmasters.cliente.Figuras.golpe("zona", "queda", el, c.add(-1.9, 0, 0), c.add(-1.9, 0, 0), 1.5f, 18, 14, 0);
					com.swordmasters.cliente.Figuras.golpe("zona", "giro", el, c.add(-5, 0, 0), z, 1.7f, 12, 14, 0);
				} else {
					com.swordmasters.cliente.Figuras.golpe("zona", "cupula", el, c.add(4.6, 0, 0), z, 2, 12, 14, 0);
					com.swordmasters.cliente.Figuras.golpe("raio", "", el, c.add(1.6, 0.6, 1.6), new Vec3d(-4.5, 0.6, 0), 0.6f, 12, 10, 0);
					com.swordmasters.cliente.Figuras.golpe("zona", "espada", el, c.add(-5.2, 0, 0), z, 1.6f, 12, 14, 0);
					com.swordmasters.cliente.Figuras.golpe("poca", "", el, c.add(-1.2, 0, -1.6), z, 1.7f, 8, 40, 0);
				}
			}, 9, 14, 17, 21);
		}
		// ---------- 9.2: quem não tem casa para a foto, em fila ----------
		String[][] enfila = {{"soldado", "guarda_vila", "cavaleiro_fogo", "cavaleiro_gelo"}, {"espectro", "mercador", "caravaneiro", "iris"}, {"enferrujado", "mimico", "basilisco", "planta"}, {"golem", "golem_cristal"}, {"lobo_gelo", "cao_infernal", "escorpiao", "rastejante_cristal"}};
		for (int k = 0; k < enfila.length * 2; k++) {
			String[] n = enfila[k / 2];
			boolean arma = k % 2 == 1;
			ataque("fila-" + k / 2 + (arma ? "-arma" : ""), 0, p -> {
				hora(p, 5000);
				ServerWorld w = p.getServer().getOverworld();
				BlockPos c = BlockPos.ofFloored(PALCO);
				for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) w.getChunk((c.getX() >> 4) + x, (c.getZ() >> 4) + z);
				caixa(w, c.add(-20, -1, -16), c.add(20, -1, 20), Blocks.GRASS_BLOCK.getDefaultState());
				double passo = n.length == 2 ? 3.6 : 2.1, largo = passo * (n.length - 1) / 2;
				for (int i = 0; i < n.length; i++) if (Monstros.TIPOS.containsKey(n[i])) ator(w, n[i], PALCO.add(largo - i * passo, 0, 0), arma ? 140 : 165);
				camera(p, w, PALCO.add(0.4, 1.9, n.length == 2 ? -6.4 : -5.6), PALCO.add(0, 1.1, 0));
			}, p -> {
				if (arma) for (var m : ATORES) AjudaChefe.animar(m, "prepara");
			}, arma ? new int[]{6, 9, 13} : new int[]{6});
		}
		int[][] doDojo = {{8, 14, 20, 26}, {10, 18, 26, 34}, {14, 22, 28}, {8, 20, 34}, {16, 26, 36, 46, 60}};
		for (int k = 0; k < doDojo.length; k++) {
			int q = k;
			ataque("dojo-golpe-" + k, 0, p -> {
				hora(p, 5000);
				ServerWorld w = p.getServer().getOverworld();
				BlockPos c = BlockPos.ofFloored(PALCO);
				for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) w.getChunk((c.getX() >> 4) + x, (c.getZ() >> 4) + z);
				caixa(w, c.add(-20, -1, -16), c.add(20, -1, 20), Blocks.GRASS_BLOCK.getDefaultState());
				ator(w, "mestre_dojo", PALCO, 168);
				camera(p, w, PALCO.add(2.6, 2.2, -5.4), PALCO.add(0, 1.3, -0.6));
			}, p -> {
				var m = ATORES.get(0);
				m.setAttacking(true);
				var b = net.fabricmc.fabric.api.entity.FakePlayer.get((ServerWorld) m.getWorld());
				b.refreshPositionAndAngles(m.getX() - 0.6, m.getY(), m.getZ() - 3, 0, 0);
				b.setHealth(20);
				AjudaChefe.soltar(m, b, false, q);
			}, doDojo[k]);
		}
		corpo("luvas-chefe", 0, 4.2, 0.4, () -> {
			com.swordmasters.cliente.Figuras.nova("lutador", "punhos_mestre", null, PALCO.x + 1.3, PALCO.y, PALCO.z, 200, (g, n) -> {
				if (n == 6) g.bate(false);
			});
			com.swordmasters.cliente.Figuras.nova("lutador", "manoplas_primordiais", null, PALCO.x - 1.3, PALCO.y, PALCO.z, 160, (g, n) -> {
				if (n == 6) g.bate(false);
			});
		}, 3, 9, 12, 16);
		ataque("chefe-anda", 0, p -> {
			hora(p, 5000);
			ServerWorld w = p.getServer().getOverworld();
			BlockPos c = BlockPos.ofFloored(PALCO);
			for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) w.getChunk((c.getX() >> 4) + x, (c.getZ() >> 4) + z);
			caixa(w, c.add(-20, -1, -16), c.add(20, -1, 20), Blocks.GRASS_BLOCK.getDefaultState());
			String[] n = {"mestre", "rei_partido", "forjador", "conde"};
			for (int i = 0; i < 4; i++) ator(w, n[i], PALCO.add(-13 + i * 5, 0, 1), -90);
			camera(p, w, PALCO.add(0, 3, -8.5), PALCO.add(0, 2.4, 0));
		}, p -> com.swordmasters.Agenda.repetir(60, 1, i -> {
			for (var m : ATORES) {
				m.setAttacking(true);
				m.setPosition(m.getX() + 0.15, m.getY(), m.getZ());
			}
		}), 30, 34, 38, 42, 46, 50);
		for (int v = 0; v < 3; v++) {
			String[] q = v == 2 ? new String[]{"lua_errante", "quebra_eras", "lua_errante", "lamina_brasas"} : v == 0 ? new String[]{"presa_hidra", "lamina_brasas", "foice_estelar", "quebra_eras"} : new String[]{"lamina_primordial", "lamina_partida", "oitava_lamina", "punho_tita"};
			corpo("reliquia-" + v, 0, 4.4, 0, () -> {
				for (int k = 0; k < 4; k++) com.swordmasters.cliente.Figuras.nova(k % 2 == 0 ? "guerreiro" : null, q[k], null, PALCO.x + 3.9 - k * 2.6, PALCO.y, PALCO.z, 160, (f, t) -> {
					if (t % 13 == 6) f.bate(false);
				});
			}, 4, 10, 12, 23, 25, 36, 38);
		}
		// ---------- 9.1: a pele dos monstros, os blocos que se mexem, o movimento novo e os quadros na tela ----------
		for (String n : List.of("lobo_gelo", "golem", "basilisco", "ent", "cao_infernal", "caranguejo", "escorpiao", "viuva", "mimico", "cavaleiro_fogo", "samurai", "farao", "gargula", "espectro", "mercador", "salamandra", "javali_runico", "yeti", "cogumelao", "hidra", "medusa", "golem_cristal", "rastejante_cristal", "sentinela", "corvo", "fenix", "planta", "vigia", "necromante", "soldado", "guarda_vila", "cavaleiro_gelo", "cavaleiro_veneno", "armadura_vazia", "enferrujado", "espantalho", "forjado", "carrasco", "cavaleiro_estelar", "cervo_lamina", "arraia", "mariposa", "brasalume", "lamina_viva", "caravaneiro", "iris", "pet_dragao", "montaria_cavalo", "montaria_lobo", "montaria_cervo", "pet_dragao_alado")) cena("pele-" + n, olho, false, p -> {
			hora(p, 4000);
			bicho(p, n);
		});
		String[] muro = {"placa_aco", "placa_marmore", "placa_umbra", "placa_farao", "placa_fornalha", "placa_glacial", "placa_jade", "placa_ferrugem", "placa_carmim", "placa_partido", "entalhado_umbra", "tijolos_umbra", "tijolos_fornalha", "tijolos_aco", "meteorito", "brasa_viva", "cinza_viva", "chao_cristal", "cristal_agua", "cristal_sangue", "cristal_fogo", "cristal_sombra", "tabuas_prata", "tabuas_rubro"};
		for (int v = 0; v < 2; v++) {
			int noite = v;
			ataque("bl-muro-" + v, 0, p -> {
				hora(p, noite == 1 ? 18000 : 5000);
				ServerWorld w = p.getServer().getOverworld();
				BlockPos o = new BlockPos(5200, 180, 4300 + noite * 48);
				for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) w.getChunk((o.getX() >> 4) + x, (o.getZ() >> 4) + z);
				caixa(w, o.add(-9, -1, -9), o.add(9, 8, 3), Blocks.AIR.getDefaultState());
				for (int i = 0; i < muro.length; i++) {
					var b = Registries.BLOCK.get(SwordMasters.id(muro[i]));
					if (b == Blocks.AIR) throw new IllegalStateException("bloco " + muro[i]);
					caixa(w, o.add(-8 + i % 8 * 2, 4 - i / 8 * 2, 0), o.add(-7 + i % 8 * 2, 5 - i / 8 * 2, 0), b.getDefaultState());
				}
				camera(p, w, Vec3d.ofBottomCenter(o).add(-0.5, 3, -7.4), Vec3d.ofBottomCenter(o).add(-0.5, 3, 0));
			}, p -> {}, 10, 76, 80, 84);
		}
		for (int v = 0; v < 2; v++) {
			float lado = v == 0 ? 90 : 150;
			corpo("mov-desliza-" + v, 0, 3.8, 0, () -> {
				com.swordmasters.cliente.Figuras.nova("lutador", "punhos_tigre_4", null, PALCO.x + 2.4, PALCO.y, PALCO.z, lado, (g, n) -> {
					if (n == 3) com.swordmasters.cliente.MovimentoCliente.pose(g.e, com.swordmasters.Movimento.DESLIZA, lado);
					if (n >= 3 && n < 17) g.x -= 0.22;
				});
				com.swordmasters.cliente.Figuras.nova("guerreiro", "espada_fogo_5", null, PALCO.x + 0.2, PALCO.y, PALCO.z + 0.4, lado, (g, n) -> {
					if (n == 3) com.swordmasters.cliente.MovimentoCliente.pose(g.e, com.swordmasters.Movimento.DESLIZA, lado);
					if (n >= 3 && n < 17) g.x -= 0.22;
				});
			}, 5, 8, 11, 15, 19);
		}
		corpo("mov-pulo", 0, 4.4, 0.6, () -> {
			com.swordmasters.cliente.Figuras.nova("assassino", "adaga_sombra_2", "adaga_sombra_2", PALCO.x + 1.2, PALCO.y, PALCO.z, 90, (g, n) -> {
				if (n == 4) com.swordmasters.cliente.MovimentoCliente.pose(g.e, com.swordmasters.Movimento.PULA, 90);
				g.chao = n < 1;
				g.y = PALCO.y + Math.max(0, 1.6 - 0.018 * (n - 9) * (n - 9));
			});
			com.swordmasters.cliente.Figuras.nova(null, null, null, PALCO.x - 1.2, PALCO.y + 0.4, PALCO.z, 160, (g, n) -> {
				if (n % 9 == 4) com.swordmasters.cliente.MovimentoCliente.pose(g.e, com.swordmasters.Movimento.SOBE, 160);
				g.chao = false;
			});
		}, 6, 8, 10, 12);
		// de verdade: as teclas apertadas e o corpo no mundo
		ataque("hud-mov", 0, p -> {
			heroi(p, "planicie", new int[]{9, 9}, "assassino", "adaga_fogo", null);
			ServerWorld w = p.getServer().getOverworld();
			BlockPos o = new BlockPos(5300, 180, 4300);
			for (int x = -1; x <= 1; x++) for (int z = -1; z <= 3; z++) w.getChunk((o.getX() >> 4) + x, (o.getZ() >> 4) + z);
			caixa(w, o.add(-6, -1, -4), o.add(6, 12, 40), Blocks.AIR.getDefaultState());
			caixa(w, o.add(-6, -1, -4), o.add(6, -1, 40), Blocks.GRASS_BLOCK.getDefaultState());
			caixa(w, o.add(-6, 0, 22), o.add(6, 1, 40), Blocks.STONE.getDefaultState());
			Ficha f = Niveis.de(p);
			f.classe = "assassino";
			f.segunda = "";
			f.nivel = 30;
			Niveis.salvar(p);
			p.changeGameMode(GameMode.SURVIVAL);
			p.teleport(w, o.getX() + 0.5, o.getY(), o.getZ() + 0.5, 0, 5);
		}, p -> {
			double[] v = new double[4];
			com.swordmasters.Agenda.repetir(150, 1, i -> MinecraftClient.getInstance().execute(() -> {
				var mc = MinecraftClient.getInstance();
				var j = mc.player;
				if (j == null) return;
				var o = mc.options;
				if (i == 0) {
					o.forwardKey.setPressed(true);
					o.sprintKey.setPressed(true);
				}
				if (i == 14) {
					v[0] = j.getZ();
					o.sneakKey.setPressed(true);
				}
				if (i == 26) {
					v[1] = j.getZ();
					o.sneakKey.setPressed(false);
					o.forwardKey.setPressed(false);
					o.sprintKey.setPressed(false);
				}
				if (i == 40) {
					v[2] = j.getY();
					o.jumpKey.setPressed(true);
				}
				if (i == 43) o.jumpKey.setPressed(false);
				if (i == 47) o.jumpKey.setPressed(true);
				if (i == 49) o.jumpKey.setPressed(false);
				if (i > 40 && i < 70) v[3] = Math.max(v[3], j.getY() - v[2]);
				if (i == 72) {
					diz(v[1] - v[0] > 3.6, "deslizou " + (v[1] - v[0]));
					diz(v[3] > 1.9, "o pulo duplo subiu " + v[3]);
					diz(Niveis.de(p).classe.equals("assassino") && p.getHealth() >= p.getMaxHealth() - 0.1f, "caiu sem se ferir");
					o.forwardKey.setPressed(true);
					o.jumpKey.setPressed(true);
				}
				if (i == 146) {
					diz(j.getY() > 181.9 && j.getZ() > 4322, "subiu na beirada: " + j.getPos());
					o.forwardKey.setPressed(false);
					o.jumpKey.setPressed(false);
				}
			}));
		}, 18, 22, 50, 100, 120, 152);
		// os ícones do poder e do superpoder, e as passivas valendo
		String[][] mao = {{"guerreiro", "espada_fogo_5"}, {"guerreiro", "espada_supremo_5"}, {"guardiao", "martelo_luz_2"}, {"lutador", "luva_dragao_2"}, {"arcano", "cajado_agua_2"}, {"guerreiro", "quebra_eras"}, {"assassino", "adaga_veneno_2"}, {"guerreiro", "espada_gelo_3"}};
		for (int k = 0; k < mao.length; k++) {
			String[] q = mao[k];
			ataque("hud-tecla-" + k, 0, p -> {
				heroi(p, "planicie", new int[]{9, 9}, q[0], q[1], null);
				Ficha f = Niveis.de(p);
				f.classe = q[0];
				f.segunda = q[0].equals("arcano") ? "" : "arcano";
				f.nivel = 100;
				Niveis.salvar(p);
				p.changeGameMode(GameMode.SURVIVAL);
			}, p -> {
				com.swordmasters.Mana.somar(p, 9999);
				var e = net.minecraft.entity.EntityType.HUSK.create(p.getServerWorld());
				e.setPosition(p.getPos().add(0, 0, 3));
				for (int i = 0; i < 4; i++) com.swordmasters.classe.Passivas.acertar(p, e);
				if (q[1].equals("espada_gelo_3")) com.swordmasters.Agenda.depois(8, () -> com.swordmasters.rede.Rede.agir(p, new com.swordmasters.rede.Rede.AcaoPayload("poder", 1, 0)));
			}, 7, 24);
		}
		// ---------- 9.0: as armaduras de samurai, o Lutador e as luvas ----------
		String[][] samurais = {{"fogo_5", "gelo_5", "raio_5", "veneno_5", "vento_5"}, {"terra_5", "agua_5", "sombra_5", "luz_5", "sangue_5"}, {"astral_5", "vazio_5", "dragao_5", "caos_5", "wither_5"}, {"fogo", "fogo_2", "fogo_3", "fogo_4", "fogo_5"}, {"guerreiro", "assassino", "arcano", "guardiao"}, {"sanguinario", "invocador", "arqueira", "lutador"}};
		for (int k = 0; k < samurais.length; k++) for (int costas = 0; costas < 2; costas++) {
			String[] q = samurais[k];
			float vira = costas == 0 ? 172 : -12;
			corpo("sam-" + k + "-" + costas, 0, 4.6, 0.25, () -> {
				for (int i = 0; i < q.length; i++) {
					String t = q[i].equals("fogo") ? "minecraft:iron" : q[i];
					com.swordmasters.cliente.Figuras.nova(t, null, null, PALCO.x + (q.length - 1) * 0.72 - i * 1.44, PALCO.y, PALCO.z, vira, (g, n) -> {});
				}
			}, 12);
		}
		corpo("luva-parada", 0, 3.2, 0.1, () -> {
			String[][] q = {{"lutador", "punhos_tigre_4"}, {null, "luva_gelo_2"}, {"fogo_5", "luva_fogo_2"}};
			for (int i = 0; i < 3; i++) com.swordmasters.cliente.Figuras.nova(q[i][0], q[i][1], null, PALCO.x + 1.5 - i * 1.5, PALCO.y, PALCO.z, 168, (g, n) -> {});
		}, 12);
		for (int v = 0; v < 2; v++) {
			float lado = v == 0 ? 110 : 175;
			corpo("luva-soco-" + v, 0, 3.4, 0.15, () -> {
				com.swordmasters.cliente.Figuras.nova("lutador", "punhos_tigre_4", null, PALCO.x + 1.0, PALCO.y, PALCO.z, lado, (g, n) -> {
					if (n % 11 == 6) g.bate(false);
				});
				com.swordmasters.cliente.Figuras.nova(null, "luva_raio_2", null, PALCO.x - 1.0, PALCO.y, PALCO.z, lado, (g, n) -> {
					if (n % 11 == 6) g.bate(false);
				});
			}, 8, 10, 12, 14, 19, 21, 23, 25, 30, 32, 34, 36);
		}
		corpo("luva-corre", 0, 5, 0.2, () -> com.swordmasters.cliente.Figuras.nova("lutador", "punhos_tigre_4", null, PALCO.x + 3, PALCO.y, PALCO.z, 90, (g, n) -> {
			g.x -= 0.26;
			g.e.setSprinting(true);
		}), 6, 9, 12, 15);
		ataque("hud-luva-olho", 0, p -> {
			heroi(p, "planicie", new int[]{9, 9}, "lutador", "punhos_tigre_4", null);
			var f = Niveis.de(p);
			f.classe = "lutador";
			f.segunda = "";
			Niveis.salvar(p);
		}, p -> com.swordmasters.Agenda.repetir(60, 1, i -> {
			if (i == 6 || i == 17 || i == 28) p.swingHand(net.minecraft.util.Hand.MAIN_HAND, true);
			if (i == 42) MinecraftClient.getInstance().execute(() -> com.swordmasters.cliente.SwordMastersCliente.APARAR.setPressed(true));
			if (i == 56) MinecraftClient.getInstance().execute(() -> com.swordmasters.cliente.SwordMastersCliente.APARAR.setPressed(false));
		}), 2, 8, 10, 12, 19, 21, 23, 30, 32, 34, 52);
		for (int k = 0; k < 3; k++) {
			int q = k;
			cena("tela-lut-" + k, olho, false, p -> {
				var f = Niveis.de(p);
				f.nivel = q == 0 ? 1 : 100;
				f.classe = q == 0 ? "" : q == 1 ? "guerreiro" : "lutador";
				f.segunda = "";
				f.vocacao = "";
				f.fez.add("arauto");
				Niveis.salvar(p);
				com.swordmasters.Agenda.depois(8, () -> MinecraftClient.getInstance().execute(() -> {
					com.swordmasters.cliente.PainelScreen.irPara(com.swordmasters.cliente.PainelScreen.Aba.CLASSE, null);
					if (q == 1) com.swordmasters.cliente.PainelScreen.verClasse(1, "");
					MinecraftClient.getInstance().setScreen(new com.swordmasters.cliente.PainelScreen());
				}));
			});
		}
		// ---------- 9.0: cada arma, sozinha e em par, clicando de verdade ----------
		String[] pares = {"guerreiro espada_luz", "guerreiro espada_fogo_5", "guardiao espada_vazio_5", "guardiao espada_wither_5", "arcano espada_astral_5", "guerreiro espada_supremo_5", "guerreiro trindade_fogo", "assassino adaga_fogo", "guerreiro martelo_terra", "guerreiro martelo_dragao_2",
				"guerreiro lua_errante", "guardiao foice_estelar", "guerreiro punho_tita", "guerreiro quebra_eras", "assassino presa_hidra", "sanguinario ceifa_rubra_4", "guerreiro martelo_guerra_4", "guardiao maca_sagrada_4", "assassino kunai_sombria_4", "arcano cajado_fogo", "guerreiro lamina_brasas", "guerreiro oitava_lamina",
				"guerreiro espada_luz espada_gelo_5", "guardiao espada_luz espada_gelo_5", "assassino espada_fogo_5 espada_vento_5", "sanguinario espada_fogo_5 espada_vento_5", "assassino adaga_fogo adaga_vento_2", "arqueira adaga_fogo adaga_vento_2", "guerreiro trindade_fogo espada_fogo_5", "guerreiro espada_fogo_5 trindade_fogo", "assassino presa_hidra adaga_fogo",
				"guerreiro lamina_brasas lamina_brasas", "guerreiro lua_errante lua_errante", "guerreiro lua_errante espada_luz", "guerreiro martelo_terra martelo_terra", "guerreiro martelo_terra escudo_fogo", "guardiao espada_vazio_5 escudo_fogo", "guerreiro espada_luz adaga_fogo", "assassino kunai_sombria_4 kunai_sombria_4", "guardiao espada_vazio_5 espada_vazio_5", "- espada_luz espada_fogo_5", "guerreiro minecraft:diamond_sword minecraft:diamond_sword"};
		for (int v = 0; v < 2; v++) {
			boolean fora = v == 0;
			net.minecraft.entity.LivingEntity[] h = new net.minecraft.entity.LivingEntity[1];
			int[] fotos = new int[pares.length / 6];
			for (int k = 0; k < fotos.length; k++) fotos[k] = k * 780 + 40;
			cenas.add(new Cena("ataque-hud-bate-" + v, fora ? Perspective.THIRD_PERSON_BACK : Perspective.FIRST_PERSON, p -> {
				heroi(p, "planicie", new int[]{9, 9}, "guerreiro", "espada_luz", null);
				ServerWorld w = p.getServer().getOverworld();
				BlockPos c = new BlockPos(4800, 180, 4500 + (fora ? 0 : 64));
				for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) w.getChunk((c.getX() >> 4) + x, (c.getZ() >> 4) + z);
				caixa(w, c.add(-14, -1, -14), c.add(14, -1, 14), Blocks.GRASS_BLOCK.getDefaultState());
				p.changeGameMode(GameMode.SURVIVAL);
				p.teleport(w, c.getX() + 0.5, c.getY(), c.getZ() + 0.5, 0, 0);
				for (var e : w.getEntitiesByClass(net.minecraft.entity.mob.HuskEntity.class, new net.minecraft.util.math.Box(c).expand(30), e -> true)) e.discard();
				var e = net.minecraft.entity.EntityType.HUSK.create(w);
				e.setAiDisabled(true);
				e.setPersistent();
				e.setInvulnerable(false);
				e.getAttributeInstance(net.minecraft.entity.attribute.EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(1024);
				e.getAttributeInstance(net.minecraft.entity.attribute.EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE).setBaseValue(1);
				e.refreshPositionAndAngles(c.getX() + 0.5, c.getY(), c.getZ() + 3, 180, 0);
				w.spawnEntity(e);
				h[0] = e;
			}, false, p -> {
				ritmo(p, 20);
				float[] antes = {0};
				StringBuilder fala = new StringBuilder();
				BlockPos c = new BlockPos(4800, 180, 4500 + (fora ? 0 : 64));
				com.swordmasters.Agenda.repetir(pares.length * 130, 1, i -> {
					var mc = MinecraftClient.getInstance();
					var tecla = mc.options.attackKey;
					String[] q = pares[i / 130].split(" ");
					int t = i % 130;
					if (t == 0) {
						fala.setLength(0);
						Ficha f = Niveis.de(p);
						f.classe = q[0].equals("-") ? "" : q[0];
						f.segunda = "";
						Niveis.salvar(p);
						for (int k = 0; k < 2; k++) p.equipStack(k == 0 ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND, k + 1 >= q.length ? ItemStack.EMPTY : q[k + 1].contains(":") ? new ItemStack(Registries.ITEM.get(net.minecraft.util.Identifier.of(q[k + 1]))) : item(q[k + 1]));
					}
					if (t % 40 == 0) {
						h[0].clearStatusEffects();
						h[0].extinguish();
						h[0].setPosition(c.getX() + 0.5, c.getY(), c.getZ() + 3);
						p.networkHandler.requestTeleport(c.getX() + 0.5, c.getY(), c.getZ() + 0.5, 0, 0);
						p.setHealth(p.getMaxHealth());
						h[0].setHealth(1024);
						antes[0] = 1024;
					}
					float agora = h[0].getHealth();
					if (agora < antes[0]) fala.append(" ").append(t).append(":").append(Math.round(antes[0] - agora));
					if (agora < 300) h[0].setHealth(agora = 1024);
					antes[0] = agora;
					// um toque; quatro toques seguidos; preso e solto
					if (t == 30 || t == 50 || t == 55 || t == 60 || t == 65 || t == 84) {
						fala.append(t == 30 ? " | toque" : t == 50 ? " | quatro" : t == 84 ? " | preso" : "");
						mc.execute(() -> {
							tecla.setPressed(true);
							net.minecraft.client.option.KeyBinding.onKeyPressed(tecla.getDefaultKey());
						});
					}
					if (t == 31 || t == 51 || t == 56 || t == 61 || t == 66 || t == 114) mc.execute(() -> tecla.setPressed(false));
					if (t == 129) System.out.println("CENA bate " + (fora ? "fora " : "olho ") + pares[i / 130] + " =>" + fala);
				});
			}, fotos, pares.length * 130 + 4));
		}
		// ---------- 6.9: o dano na hora da lâmina, o passo à frente e a mira que trava ----------
		for (int v = 0; v < 2; v++) {
			boolean fora = v == 0;
			net.minecraft.entity.LivingEntity[] h = new net.minecraft.entity.LivingEntity[2];
			double[] n = new double[3];
			cenas.add(new Cena("ataque-hud-esgrima-" + v, fora ? Perspective.THIRD_PERSON_BACK : Perspective.FIRST_PERSON, p -> {
				heroi(p, "planicie", new int[]{9, 9}, "guerreiro", fora ? "espada_dragao_5" : "espada_agua_5", null);
				ServerWorld w = p.getServer().getOverworld();
				BlockPos c = new BlockPos(4800, 180, 4300 + (fora ? 0 : 64));
				for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) w.getChunk((c.getX() >> 4) + x, (c.getZ() >> 4) + z);
				caixa(w, c.add(-14, -1, -14), c.add(14, -1, 14), Blocks.GRASS_BLOCK.getDefaultState());
				p.changeGameMode(GameMode.SURVIVAL);
				p.teleport(w, c.getX() + 0.5, c.getY(), c.getZ() + 0.5, 28, 0);
				for (var e : w.getEntitiesByClass(net.minecraft.entity.mob.HuskEntity.class, new net.minecraft.util.math.Box(c).expand(30), e -> true)) e.discard();
				for (int k = 0; k < 2; k++) {
					var e = net.minecraft.entity.EntityType.HUSK.create(w);
					e.setAiDisabled(true);
					e.setPersistent();
					e.getAttributeInstance(net.minecraft.entity.attribute.EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(1000);
					e.setHealth(1000);
					e.refreshPositionAndAngles(c.getX() + 0.5 + k * 4.5, c.getY(), c.getZ() + 4.4 + k * 1.5, 180, 0);
					w.spawnEntity(e);
					h[k] = e;
				}
			}, false, p -> com.swordmasters.Agenda.repetir(60, 1, i -> {
				var mc = MinecraftClient.getInstance();
				if (i == 2) mc.execute(() -> net.minecraft.client.option.KeyBinding.onKeyPressed(com.swordmasters.cliente.SwordMastersCliente.MIRAR.getDefaultKey()));
				if (i == 14) mc.execute(() -> diz(com.swordmasters.cliente.Mira.alvo() != null && com.swordmasters.cliente.Mira.alvo().getId() == h[0].getId() && Math.abs(net.minecraft.util.math.MathHelper.wrapDegrees(mc.player.getYaw())) < 4, "a mira travou e virou a câmera: " + com.swordmasters.cliente.Mira.alvo() + " giro " + mc.player.getYaw()));
				if (i == 16) {
					n[0] = p.getZ();
					n[1] = h[0].getHealth();
					mc.execute(() -> net.minecraft.client.option.KeyBinding.onKeyPressed(mc.options.attackKey.getDefaultKey()));
				}
				if (i == 18) diz(h[0].getHealth() == n[1], "no clique ainda não há dano: " + h[0].getHealth());
				if (i == 26) {
					diz(h[0].getHealth() < n[1], "a lâmina acertou: " + (n[1] - h[0].getHealth()));
					diz(p.getZ() - n[0] > 0.5 && p.getZ() - n[0] < 2.2, "o passo à frente: " + (p.getZ() - n[0]));
					n[2] = h[0].getHealth();
					for (int k = 0; k < 2; k++) mc.execute(() -> net.minecraft.client.option.KeyBinding.onKeyPressed(mc.options.attackKey.getDefaultKey()));
				}
				if (i == 42) {
					diz(h[0].getHealth() < n[2], "o golpe seguinte, guardado, saiu: " + (n[2] - h[0].getHealth()));
					h[0].kill();
				}
				if (i == 58) mc.execute(() -> {
					diz(com.swordmasters.cliente.Mira.alvo() != null && com.swordmasters.cliente.Mira.alvo().getId() == h[1].getId(), "morto o primeiro, a mira passa ao segundo: " + com.swordmasters.cliente.Mira.alvo());
					net.minecraft.client.option.KeyBinding.onKeyPressed(com.swordmasters.cliente.SwordMastersCliente.MIRAR.getDefaultKey());
				});
			}), new int[]{1, 15, 17, 19, 20, 21, 23, 30, 32, 57, 62}, 62));
		}
		// ---------- 6.8: a katana na bainha, o saque e os golpes de corpo inteiro ----------
		for (String n : new String[]{"espada_agua_5", "espada_sangue_5", "espada_dragao_5", "espada_astral_5"}) for (Perspective v : new Perspective[]{Perspective.THIRD_PERSON_FRONT, Perspective.THIRD_PERSON_BACK}) {
			if (v == Perspective.THIRD_PERSON_BACK && !n.endsWith("agua_5")) continue;
			cenas.add(new Cena("ataque-hud-saque-" + n + (v == Perspective.THIRD_PERSON_BACK ? "-costas" : ""), v, p -> {
				heroi(p, "planicie", new int[]{9, 9}, "guerreiro", n, null);
				if (v == Perspective.THIRD_PERSON_BACK) p.networkHandler.requestTeleport(p.getX(), p.getY(), p.getZ(), p.getYaw() + 150, 8);
			}, false, p -> com.swordmasters.Agenda.repetir(60, 1, i -> {
				if (i == 0 && v == Perspective.THIRD_PERSON_FRONT) p.networkHandler.requestTeleport(p.getX(), p.getY(), p.getZ(), p.getYaw() + 48, 2);
				if (i == 3 || i == 15 || i == 27 || i == 39) p.swingHand(net.minecraft.util.Hand.MAIN_HAND, true);
			}), new int[]{2, 5, 7, 9, 11, 17, 19, 21, 29, 31, 33, 41, 43, 45, 58}, 0));
		}
		ataque("hud-saque-olho", 0, p -> heroi(p, "planicie", new int[]{9, 9}, "guerreiro", "espada_agua_5", null), p -> com.swordmasters.Agenda.repetir(40, 1, i -> {
			if (i == 3 || i == 15 || i == 27) p.swingHand(net.minecraft.util.Hand.MAIN_HAND, true);
		}), 1, 5, 6, 8, 10, 17, 19, 29, 31, 38);
		// ---------- 6.8: as armas refeitas, de dia e no escuro ----------
		String[][] novas = {{"adaga_fogo_2", "adaga_vento_2", "adaga_luz_2", "adaga_veneno_2", "adaga_vazio_2", "kunai_sombria_4"}, {"martelo_dragao_2", "martelo_terra_2", "cajado_agua_2", "cajado_wither_2", "maca_sagrada_4", "ceifa_rubra_4"}, {"espada_fogo_5", "espada_raio_5", "espada_dragao_5", "espada_supremo_5", "espada_vazio_5", "lamina_brasas"}};
		for (int k = 0; k < novas.length; k++) {
			String[] q = novas[k];
			boolean noite = k == 2;
			cena("v68-fila-" + k, olho, false, p -> {
				vitrine(p, new String[0], 5, 2.4);
				if (noite) hora(p, 18000);
				var s = p.getServer();
				for (int i = 0; i < q.length; i++) {
					item(q[i]);
					s.getCommandManager().executeWithPrefix(s.getCommandSource().withSilent(), String.format(Locale.ROOT, "execute in minecraft:overworld run summon item_display %.2f %.2f %.2f {item:{id:'swordmasters:%s',count:1},item_display:'fixed',%sRotation:[20f,0f],transformation:{left_rotation:[0f,0f,0.3827f,0.9239f],right_rotation:[0f,0f,0f,1f],translation:[0f,0f,0f],scale:[4f,4f,4f]}}", p.getX() + (q.length - 1) * 1.15 - i * 2.3, p.getY() + 1.7, p.getZ() + 6, q[i], noite ? "brightness:{sky:0,block:2}," : "brightness:{sky:15,block:15},"));
				}
			});
		}
		for (String[] n : new String[][]{{"adaga_agua_2", "adaga_fogo_2"}, {"martelo_raio_2", "escudo_dragao_2"}, {"arco_luz_2", null}, {"cajado_dragao_2", "escudo_astral_2"}, {"vendaval_4", null}, {"quebra_eras", null}, {"lua_errante", null}, {"adaga_sombra_2", "adaga_luz_2"}})
			cena("v68-heroi-" + n[0], Perspective.THIRD_PERSON_FRONT, false, p -> heroi(p, "planicie", new int[]{9, 9}, "guerreiro", n[0], n[1]));
		for (String n : new String[]{"adaga_agua_2", "arco_luz_2", "escudo_dragao_2", "cajado_dragao_2"}) cena("ataque-hud-v68-" + n, olho, false, p -> heroi(p, "planicie", new int[]{9, 9}, "guerreiro", n, null));
		for (int k = 0; k < lisas.length; k++) {
			String n = lisas[k];
			cena("ataque-hud-lisa-mao-" + k, olho, false, p -> heroi(p, k_(n) ? "cerejeira" : "planicie", new int[]{9, 9}, "guerreiro", n, null));
		}
		for (String n : new String[]{"espada_fogo_5", "espada_luz_5", "espada_dragao_5", "espada_vazio_5", "espada_astral_5"}) cena("lisa-heroi-" + n, Perspective.THIRD_PERSON_FRONT, false, p -> heroi(p, "planicie", new int[]{9, 9}, "guerreiro", n, n.endsWith("fogo_5") ? "espada_agua_5" : null));
		for (String n : new String[]{"cavaleiro_fogo", "cavaleiro_gelo", "conde", "carrasco", "espantalho", "senhor_brasas", "ferrugem", "rei_partido", "mestre", "colecionador", "arauto", "guarda_inverno", "guarda_tempestade", "guarda_crepusculo", "soberano", "soberano_2"}) cena("lisa-bicho-" + n, olho, false, p -> {
			hora(p, 5000);
			ServerWorld w = p.getServer().getOverworld();
			BlockPos c = new BlockPos(4300, 180, 4300);
			w.getChunk(c);
			caixa(w, c.add(-14, -1, -14), c.add(14, -1, 14), Blocks.SMOOTH_STONE.getDefaultState());
			for (var e : w.getEntitiesByClass(Monstro.class, new net.minecraft.util.math.Box(c).expand(30), e -> true)) e.discard();
			Monstro m = ator(w, n, Vec3d.ofBottomCenter(c), 0);
			double h = m.getHeight();
			camera(p, w, m.getPos().add(-h * 1.75, h * 0.7, h * 0.95), m.getPos().add(0, h * 0.5, h * 0.35));
		});
		// ---------- 6.5: o Titã das Eras ----------
		for (int k = 0; k < 4; k++) {
			int q = k;
			cena("tita-" + k, olho, false, p -> {
				titaNaArena(p);
				Vec3d c = new Vec3d(9000.5, 41, 6000.5);
				camera(p, p.getServer().getWorld(com.swordmasters.mundo.Masmorra.MUNDO), c.add(new Vec3d[]{new Vec3d(9, 4, 17), new Vec3d(0, 1.7, 12), new Vec3d(-34, 20, 22), new Vec3d(5, 2, -3)}[q]), c.add(new Vec3d[]{new Vec3d(-1, 7, -19), new Vec3d(0, 8, -21), new Vec3d(0, 3, -10), new Vec3d(-1, 7, -20)}[q]));
			});
		}
		for (int k = 0; k < 5; k++) {
			int q = k;
			ataque("tita-golpe-" + k, 0, p -> {
				titaNaArena(p);
				Vec3d c = new Vec3d(9000.5, 41, 6000.5);
				camera(p, p.getServer().getWorld(com.swordmasters.mundo.Masmorra.MUNDO), c.add(20, 11, 19), c.add(-2, 3, -10));
			}, p -> {
				var t = (com.swordmasters.monstro.Tita) ATORES.get(0);
				var b = boneco(p, 0.5);
				b.setPosition(9003.5, 41, q == 0 ? 6002.5 : 5996.5);
				if (q < 4) AjudaChefe.soltar(t, b, q == 3, q);
				else for (int s = -1; s <= 1; s += 2) AjudaChefe.quebrar(t, s);
			}, q == 0 ? new int[]{10, 26, 33, 60} : q == 1 ? new int[]{22, 40, 48} : new int[]{26, 40, 80});
		}
		ataque("hud-tita-joga", 0, p -> {
			hora(p, 5000);
			ServerWorld w = p.getServer().getOverworld();
			caixa(w, new BlockPos(3990, 179, 4690), new BlockPos(4010, 179, 4710), Blocks.GRASS_BLOCK.getDefaultState());
			p.changeGameMode(GameMode.SURVIVAL);
			p.setInvulnerable(true);
			p.teleport(w, 4000.5, 180, 4700.5, 0, 0);
			p.equipStack(EquipmentSlot.MAINHAND, item("quebra_eras"));
			Niveis.de(p).nivel = 150;
			Niveis.de(p).passo = 99;
			Niveis.salvar(p);
		}, com.swordmasters.mundo.AjudaTita::jogar, 100, 200, 300, 420, 560, 1980);
		cena("tita-itens", olho, false, p -> vitrine(p, new String[]{"quebra_eras", "art_pulso_tita", "coracao_eras", "berrante_eras", "coracao_fortaleza", "trofeu_tita_eras"}, 3, 2.6));
		// ---------- 6.2: a Fortaleza ----------
		Vec3d[][] vista = {{new Vec3d(-25, 19, -35), new Vec3d(0, 3, 0)}, {new Vec3d(-27, 21, -36), new Vec3d(0, 3, 0)}, {new Vec3d(26, 24, -33), new Vec3d(-1, 2, 0)}, {new Vec3d(-28, 26, -28), new Vec3d(1, 2, 2)}, {new Vec3d(0, 16, -42), new Vec3d(0, 8, 0)},
				{new Vec3d(-8.6, 4, -10.8), new Vec3d(-14, 1.4, -5.5)}, {new Vec3d(0, 3.4, 9.6), new Vec3d(0, 3, 15)}, {new Vec3d(-8.6, 4.4, 5.4), new Vec3d(-14, 2, 9)}, {new Vec3d(0, 3, -5.5), new Vec3d(0, 6, 9)}, {new Vec3d(-7, 9, -18), new Vec3d(8, 5, -2)}, {new Vec3d(9, 3.6, -5), new Vec3d(14, 1.4, -9)}};
		for (int k = 0; k < vista.length; k++) {
			int q = k;
			cena("fort-" + k, olho, false, p -> {
				hora(p, 4200);
				var f = fortaleza(p, Math.min(5, q + 1));
				camera(p, p.getServer().getOverworld(), new Vec3d(5000.5, 150, 5000.5).add(vista[q][0]), new Vec3d(5000.5, 150, 5000.5).add(vista[q][1]));
			});
		}
		for (int k = 0; k < 5; k++) {
			int q = k;
			cena("tela-fort-" + k, olho, false, p -> {
				hora(p, 4200);
				var f = fortaleza(p, new int[]{0, 1, 3, 4, 5}[q]);
				p.changeGameMode(GameMode.SURVIVAL);
				p.getInventory().clear();
				for (String s : List.of("cobblestone", "stone_bricks", "iron_ingot", "gold_ingot", "oak_log", "diamond")) for (int i = 0; i < 3; i++) p.giveItemStack(new ItemStack(Registries.ITEM.get(net.minecraft.util.Identifier.ofVanilla(s)), 64));
				p.giveItemStack(item("moeda_alma").copyWithCount(60));
				p.giveItemStack(item("joia_2").copyWithCount(2));
				if (q > 1) {
					f.obras[0] = 1;
					f.obras[1] = 2;
					f.obras[2] = q > 3 ? 3 : 0;
				}
				if (q == 2) com.swordmasters.mundo.AjudaFortaleza.dias(p.getServer().getOverworld(), f, 4);
				com.swordmasters.cliente.FortalezaScreen.irPara(q == 2 ? 2 : q == 3 ? 1 : 0);
				com.swordmasters.Agenda.depois(8, () -> com.swordmasters.mundo.Fortaleza.abrir(p, f.c));
			});
		}
		ataque("hud-fort-obra", 0, p -> {
			hora(p, 4200);
			fortaleza(p, 1);
			camera(p, p.getServer().getOverworld(), new Vec3d(4974, 170, 4964), new Vec3d(5000.5, 153, 5000.5));
		}, p -> {
			p.changeGameMode(GameMode.CREATIVE);
			p.getAbilities().flying = true;
			p.sendAbilitiesUpdate();
			var v = p.getPos();
			p.setPosition(5000.5, 150, 4998.5);
			com.swordmasters.mundo.Fortaleza.agir(p, com.swordmasters.mundo.Fortaleza.ERGUER, 0);
			p.setPosition(v);
			p.getServer().getTickManager().setTickRate(20);
		}, 60, 130, 200, 300);
		ataque("hud-fort-cerco", 0, p -> {
			hora(p, 13500);
			fortaleza(p, 3);
			ServerWorld w = p.getServer().getOverworld();
			caixa(w, new BlockPos(4980, 149, 4960), new BlockPos(5021, 149, 4980), Blocks.GRASS_BLOCK.getDefaultState());
			p.changeGameMode(GameMode.SURVIVAL);
			p.setInvulnerable(true);
			p.equipStack(EquipmentSlot.MAINHAND, item("oitava_lamina"));
			Niveis.de(p).nivel = 60;
			p.teleport(w, 5000.5, 150, 5006.5, 180, 0);
		}, p -> com.swordmasters.mundo.AjudaFortaleza.cerco(p, com.swordmasters.mundo.Fortaleza.da(p)), 60, 420, 600, 800, 1575);
		// ---------- 6.0: a campanha ----------
		for (String l : List.of("forja", "cidade", "espelho", "coracao")) for (int k = 0; k < 2; k++) {
			int q = k;
			cena("hist-sala-" + l + "-" + k, olho, false, p -> {
				ServerWorld w = p.getServer().getWorld(com.swordmasters.mundo.Masmorra.MUNDO);
				com.swordmasters.mundo.Historia.montar(w, new BlockPos(9000, 40, 4000), "historia_" + l);
				if (q == 0) p.teleport(w, 9000.5, 44, 4000.5 - 15.5, 0, 14);
				else p.teleport(w, 9000.5 - 14, 45.5, 4000.5 + 3.5, -100, 22);
			});
		}
		for (String[] n : new String[][]{{"iris", "cidade"}, {"enferrujado", "forja"}, {"colecionador", "cidade"}, {"reflexo", "espelho"}, {"ferrugem", "coracao"}}) cena("hist-bicho-" + n[0], olho, false, p -> {
			ServerWorld w = p.getServer().getWorld(com.swordmasters.mundo.Masmorra.MUNDO);
			com.swordmasters.mundo.Historia.montar(w, new BlockPos(9000, 40, 4000), "historia_" + n[1]);
			Monstro m = ator(w, n[0], new Vec3d(9000.5, 41, 4004.5), 160);
			double h = m.getHeight();
			camera(p, w, new Vec3d(9000.5 - h * 0.35, 41 + h * 0.75, 4004.5 - h * 1.35 - m.getWidth() / 2 - 0.4), new Vec3d(9000.5, 41 + h * 0.5, 4004.5));
		});
		int[][] rust = {{0, 34}, {1, 36}, {2, 34}, {3, 36}, {4, 40}, {5, 46}};
		for (int[] r : rust) ataque("ferrugem-" + r[0], 0, p -> {
			ServerWorld w = p.getServer().getWorld(com.swordmasters.mundo.Masmorra.MUNDO);
			com.swordmasters.mundo.Historia.montar(w, new BlockPos(9000, 40, 4000), "historia_coracao");
			ator(w, "ferrugem", new Vec3d(9000.5, 41, 4006.5), 180);
			camera(p, w, new Vec3d(8996, 46.5, 3990), new Vec3d(9000.5, 42.5, 4003));
		}, p -> AjudaChefe.soltar(ATORES.get(0), boneco(p, 0.48), r[0] > 2, r[0]), r[1] - 14, r[1]);
		for (int k = 0; k < 8; k++) {
			int q = k;
			cena("tela-hist-" + k, olho, false, p -> {
				p.changeGameMode(GameMode.CREATIVE);
				p.getInventory().clear();
				if (q == 2) p.giveItemStack(new ItemStack(net.minecraft.item.Items.IRON_INGOT, 12));
				var fi = Niveis.de(p);
				int[] e = new int[][]{{0, 0, 0, 0}, {1, 1, 5, 0}, {1, 2, 12, 0}, {2, 0, 0, 0}, {4, 1, 1, 0}, {6, 2, 1, 0}, {7, 0, 0, 1}, {7, 0, 0, 2}}[q];
				fi.nivel = q == 3 ? 22 : 130;
				fi.historia = e[0];
				fi.histEtapa = e[1];
				fi.histConta = e[2];
				fi.histFim = e[3];
				Niveis.salvar(p);
				com.swordmasters.Agenda.depois(8, () -> com.swordmasters.mundo.Historia.abrir(p, -1));
			});
		}
		for (int k = 0; k < 2; k++) {
			int q = k;
			ataque("hud-hist-" + k, 0, p -> {
				heroi(p, "planicie", new int[]{12, 12}, "guerreiro", q == 0 ? "oitava_lamina" : "espada_fogo_5", null);
				var fi = Niveis.de(p);
				fi.passo = 99;
				fi.historia = 1;
				fi.histEtapa = 1;
				fi.histConta = 5 + q;
				fi.nivel = 40;
				Niveis.salvar(p);
			}, p -> { }, 8);
		}
		cena("hist-itens", olho, false, p -> vitrine(p, new String[]{"oitava_lamina", "art_bussola_iris", "diario_iris", "memoria_ferrugem", "tijolos_ferrugem", "entalhado_ferrugem", "placa_ferrugem", "pilar_ferrugem", "escada_ferrugem"}, 3, 2.6));
		// os lugares jogados de verdade, do começo ao fim
		for (int k : new int[]{0, 2, 3, 5, 6}) ataque("hud-hist-joga-" + k, 0, p -> {
			hora(p, 5000);
			ServerWorld w = p.getServer().getOverworld();
			BlockPos o = new BlockPos(4000, 180, 4700);
			caixa(w, o.add(-20, -1, -20), o.add(20, -1, 20), Blocks.GRASS_BLOCK.getDefaultState());
			p.changeGameMode(GameMode.SURVIVAL);
			p.setInvulnerable(true);
			p.teleport(w, 4000.5, 180, 4700.5, 0, 0);
			p.equipStack(EquipmentSlot.MAINHAND, item("oitava_lamina"));
			var fi = Niveis.de(p);
			fi.classe = "guerreiro";
			fi.nivel = 120;
			fi.passo = 99;
			fi.historia = k;
			fi.histEtapa = fi.histConta = fi.histFim = 0;
			Niveis.salvar(p);
		}, p -> com.swordmasters.mundo.AjudaHistoria.jogar(p, k), 60, 200, 420, k == 3 ? 2000 : 640, k == 3 ? 2300 : 820);
		// ---------- 5.1: arena de duelo ----------
		for (int k = 0; k < 3; k++) {
			int q = k;
			cena("du-arena-" + k, olho, false, p -> {
				ServerWorld w = p.getServer().getWorld(com.swordmasters.mundo.Masmorra.MUNDO);
				BlockPos o = new BlockPos(8000, 40, 4000);
				com.swordmasters.mundo.Duelo.montar(w, o);
				if (q == 0) p.teleport(w, 8000.5, 44, 4000.5 - 15.5, 0, 14);
				else if (q == 1) p.teleport(w, 8000.5 - 14, 45.5, 4000.5 + 1.5, -90, 24);
				else p.teleport(w, 8000.5, 49.4, 4000.5, 0, 89);
			});
		}
		for (int k = 0; k < 2; k++) {
			int q = k;
			cena("tela-duelo-" + k, olho, false, p -> {
				p.changeGameMode(GameMode.CREATIVE);
				p.getInventory().clear();
				p.giveItemStack(new ItemStack(item("moeda_alma").getItem(), 48));
				var n = new net.minecraft.nbt.NbtCompound();
				var l = new net.minecraft.nbt.NbtList();
				for (String s : q == 0 ? List.of("Aurora\t60\t84", "Bento\t12\t31", "Ciro_Forte\t0\t12", "Lia\t200\t120", "MestreDasLaminas\t30\t99", "Nina\t5\t7") : List.of("Aurora\t60\t84")) l.add(net.minecraft.nbt.NbtString.of(s));
				n.put("jogadores", l);
				n.putString("alvo", q == 0 ? "Aurora" : "");
				if (q == 1) {
					n.putString("de", "Aurora");
					n.putInt("aposta", 25);
				}
				var r = new net.minecraft.nbt.NbtList();
				if (q == 0) for (String s : List.of("Lia\t1184\t14\t3", "Aurora\t1096\t9\t4", "MestreDasLaminas\t1032\t5\t4", "Bento\t988\t3\t4", "Nina\t941\t1\t6")) r.add(net.minecraft.nbt.NbtString.of(s));
				n.put("ranking", r);
				n.putIntArray("eu", new int[]{1016, 1, 0, 0});
				com.swordmasters.Agenda.depois(8, () -> net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.send(p, new com.swordmasters.mundo.Duelo.Abrir(n)));
			});
		}
		// ---------- 5.0: montarias e eventos ----------
		cena("ev-itens", olho, false, p -> vitrine(p, new String[]{"redeas_lobo", "redeas_cavalo", "redeas_cervo", "ampulheta_celeste", "ferro_celeste", "meteorito", "art_estrela_cadente", "barra_rubranio"}, 4, 2.6));
		cena("mont-lado", olho, false, p -> {
			hora(p, 5000);
			ServerWorld w = p.getServer().getOverworld();
			caixa(w, new BlockPos(3980, 179, 4380), new BlockPos(4020, 179, 4420), Blocks.GRASS_BLOCK.getDefaultState());
			p.teleport(w, 4000.5, 180, 4394, 0, 3);
			for (int i = 0; i < 3; i++) {
				var e = Monstros.TIPOS.get("montaria_" + List.of("lobo", "cavalo", "cervo").get(i)).create(w);
				((com.swordmasters.monstro.Soldado) e).dono = p;
				((com.swordmasters.monstro.Soldado) e).ate = Long.MAX_VALUE;
				e.setAiDisabled(true);
				e.refreshPositionAndAngles(4004.5 - i * 4, 180, 4401, 90, 0);
				e.setBodyYaw(90);
				e.setHeadYaw(90);
				w.spawnEntity(e);
				var h = net.minecraft.entity.EntityType.HUSK.create(w);
				h.setAiDisabled(true);
				h.refreshPositionAndAngles(4004.5 - i * 4, 180, 4401, 90, 0);
				h.setBodyYaw(90);
				h.setHeadYaw(90);
				w.spawnEntity(h);
				h.startRiding(e, true);
			}
		});
		for (String q : List.of("lobo", "cavalo", "cervo")) {
			for (int k = 0; k < 2; k++) {
				int lado = k;
				cena("mont-" + q + "-" + k, k == 0 ? Perspective.THIRD_PERSON_FRONT : Perspective.THIRD_PERSON_BACK, false, p -> {
					heroi(p, "planicie", new int[]{9, 9}, "arqueira", "vendaval_3", null);
					ServerWorld w = p.getServer().getOverworld();
					caixa(w, new BlockPos(3980, 179, 4380), new BlockPos(4020, 179, 4420), Blocks.GRASS_BLOCK.getDefaultState());
					p.teleport(w, 4000.5, 180, 4400.5, lado == 0 ? 35 : -30, lado == 0 ? 5 : 12);
					com.swordmasters.Agenda.depois(5, () -> com.swordmasters.mundo.RedeasItem.chamar(p, w, q));
				});
			}
			ataque("mont-" + q, 0, p -> {
				ServerWorld w = p.getServer().getOverworld();
				caixa(w, new BlockPos(3990, 179, 4380), new BlockPos(4010, 179, 4480), Blocks.GRASS_BLOCK.getDefaultState());
				hora(p, 5000);
				p.changeGameMode(GameMode.CREATIVE);
				p.teleport(w, 4000.5, 180, 4384.5, 0, 0);
				com.swordmasters.Agenda.depois(4, () -> com.swordmasters.mundo.RedeasItem.chamar(p, w, q));
			}, p -> {
				Vec3d de = p.getPos();
				double[] alto = {0};
				teclaAndar(true, false);
				com.swordmasters.Agenda.depois(40, () -> {
					System.out.println("CENA montaria " + q + " andou " + String.format("%.1f", p.getPos().distanceTo(de)) + " blocos em 2 s, montado " + p.hasVehicle());
					teclaAndar(true, true);
				});
				com.swordmasters.Agenda.repetir(80, 1, n -> alto[0] = Math.max(alto[0], p.getY() - de.y));
				com.swordmasters.Agenda.depois(79, () -> {
					System.out.println("CENA montaria " + q + " pulou " + String.format("%.1f", alto[0]) + " blocos");
					teclaAndar(false, false);
				});
			}, 10, 30, 56);
		}
		ataque("meteoro", 0, p -> {
			ServerWorld w = p.getServer().getOverworld();
			if (!com.swordmasters.mundo.LuaDeSangue.desligada(p.getServer())) com.swordmasters.mundo.LuaDeSangue.trocar(p.getServer());
			hora(p, 15000);
			caixa(w, new BlockPos(3980, 174, 4390), new BlockPos(4020, 179, 4430), Blocks.GRASS_BLOCK.getDefaultState());
			p.teleport(w, 4000.5, 181, 4394, 0, 12);
			for (var x : com.swordmasters.mundo.Eventos.Tipo.values()) if (com.swordmasters.mundo.Eventos.atual() != null) com.swordmasters.mundo.Eventos.acabar(w, false);
			com.swordmasters.mundo.Eventos.comecar(w, com.swordmasters.mundo.Eventos.Tipo.METEOROS, p);
		}, p -> {
			ServerWorld w = p.getServer().getOverworld();
			com.swordmasters.mundo.Eventos.cair(w, new BlockPos(4000, 180, 4406));
			com.swordmasters.Agenda.depois(8, () -> com.swordmasters.mundo.Eventos.cair(w, new BlockPos(3991, 180, 4412)));
			com.swordmasters.Agenda.depois(74, () -> com.swordmasters.mundo.Eventos.acabar(w, false));
		}, 20, 30, 37, 70);
		for (int k = 0; k < 2; k++) {
			int q = k;
			cena("ev-eclipse-" + k, olho, false, p -> {
				heroi(p, "planicie", new int[]{9, 9}, "arqueira", "vendaval_3", null);
				ServerWorld w = p.getServer().getOverworld();
				p.changeGameMode(GameMode.SPECTATOR);
				hora(p, 3000);
				if (com.swordmasters.mundo.Eventos.atual() != null) com.swordmasters.mundo.Eventos.acabar(w, false);
				com.swordmasters.mundo.Eventos.comecar(w, com.swordmasters.mundo.Eventos.Tipo.ECLIPSE, p);
				caixa(w, new BlockPos(3980, 179, 4380), new BlockPos(4020, 179, 4420), Blocks.GRASS_BLOCK.getDefaultState());
				if (q == 1) {
					p.teleport(w, 4000.5, 181, 4392.5, 0, -6);
					var s = com.swordmasters.mundo.Eventos.sombra(w, new BlockPos(4000, 180, 4403), "mestre");
					if (s != null) {
						s.setAiDisabled(true);
						s.refreshPositionAndAngles(4000.5, 180, 4403.5, 180, 0);
						s.setBodyYaw(180);
						s.setHeadYaw(180);
					}
				} else p.teleport(w, 4000.5, 181, 4400.5, -90, -38);
			});
		}
		for (int k = 0; k < 2; k++) {
			int q = k;
			cena((k == 1 ? "tela-" : "") + "ev-caravana", olho, false, p -> {
				ServerWorld w = p.getServer().getOverworld();
				hora(p, 3000);
				heroi(p, "planicie", new int[]{9, 9}, "arqueira", "vendaval_3", null);
				hora(p, 3000);
				caixa(w, new BlockPos(3960, 179, 4360), new BlockPos(4040, 179, 4440), Blocks.GRASS_BLOCK.getDefaultState());
				if (com.swordmasters.mundo.Eventos.atual() != null) com.swordmasters.mundo.Eventos.acabar(w, false);
				p.teleport(w, 4000.5, 180, 4400.5, 0, 0);
				com.swordmasters.Agenda.depois(4, () -> {
					boolean foi = com.swordmasters.mundo.Eventos.comecar(w, com.swordmasters.mundo.Eventos.Tipo.CARAVANA, p);
					var e = com.swordmasters.mundo.Eventos.caravaneiro();
					System.out.println("CENA caravana " + foi);
					if (e == null) return;
					for (Monstro x : w.getEntitiesByClass(Monstro.class, e.getBoundingBox().expand(24), x -> !Monstros.aliado(x.especie.id()))) x.discard();
					p.teleport(w, e.getX(), 180, e.getZ() - 6.5, 0, 8);
					if (q == 1) com.swordmasters.Agenda.depois(30, () -> e.interact(p, net.minecraft.util.Hand.MAIN_HAND));
				});
			});
		}
		cena("arq-itens", olho, false, p -> vitrine(p, new String[]{"vendaval", "vendaval_2", "vendaval_3", "vendaval_4", "traje_elmo_arqueira", "traje_peitoral_arqueira", "traje_calcas_arqueira", "traje_botas_arqueira"}, 4, 2.6));
		for (int k = 0; k < 3; k++) {
			int q = k;
			cena("tela-arq-" + k, olho, false, p -> {
				p.changeGameMode(GameMode.CREATIVE);
				var fi = Niveis.de(p);
				fi.nivel = q == 2 ? 100 : 60;
				fi.classe = q == 0 ? "" : "arqueira";
				fi.segunda = fi.monarca = fi.vocacao = "";
				Niveis.salvar(p);
				com.swordmasters.Agenda.depois(8, () -> MinecraftClient.getInstance().execute(() -> {
					com.swordmasters.cliente.PainelScreen.irPara(com.swordmasters.cliente.PainelScreen.Aba.CLASSE, null);
					MinecraftClient.getInstance().setScreen(new com.swordmasters.cliente.PainelScreen());
				}));
			});
		}
		for (int k = 0; k < com.swordmasters.classe.Vocacao.LISTA.size(); k++) {
			var v = com.swordmasters.classe.Vocacao.LISTA.get(k);
			cena("voc-costas-" + v.id(), Perspective.THIRD_PERSON_BACK, false, p -> {
				heroi(p, "planicie", new int[]{9, 9}, v.classe(), com.swordmasters.classe.Magia.arma(v.classe()), null);
				ServerWorld w = p.getServer().getOverworld();
				caixa(w, new BlockPos(3986, 179, 4386), new BlockPos(4014, 179, 4414), Blocks.SMOOTH_STONE.getDefaultState());
				p.teleport(w, 4000.5, 180, 4400, 0, 0);
				vocacionar(p, v);
			});
			ataque("voc-" + v.id(), 0, p -> {
				ServerWorld w = p.getServer().getOverworld();
				BlockPos o = new BlockPos(4000, 180, 4400);
				caixa(w, o.add(-14, -1, -14), o.add(14, -1, 14), Blocks.SMOOTH_STONE.getDefaultState());
				for (int i = 0; i < 6; i++) {
					var m = net.minecraft.entity.EntityType.HUSK.create(w);
					m.setAiDisabled(true);
					m.getAttributeInstance(net.minecraft.entity.attribute.EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(1000);
					m.setHealth(1000);
					m.refreshPositionAndAngles(4000 + (i % 3 - 1) * 2.5, 180, 4404 + i / 3 * 2.5, 180, 0);
					w.spawnEntity(m);
				}
				p.teleport(w, 4000.5, 180, 4398, 0, 12);
				vocacionar(p, v);
				com.swordmasters.Mana.somar(p, 9999);
				p.changeGameMode(GameMode.CREATIVE);
			}, p -> com.swordmasters.classe.Habilidades.usarNa(p, com.swordmasters.classe.Classes.TECLA[3]), 6, 16, 44);
		}
		for (int k = 0; k < 3; k++) {
			int q = k;
			cena("tela-voc-" + k, olho, false, p -> {
				var f = Niveis.de(p);
				f.nivel = q == 1 ? 60 : 100;
				f.classe = q == 1 ? "sanguinario" : "guerreiro";
				f.vocacao = q == 2 ? "berserker" : "";
				Niveis.salvar(p);
				com.swordmasters.Agenda.depois(8, () -> MinecraftClient.getInstance().execute(() -> {
					com.swordmasters.cliente.PainelScreen.irPara(com.swordmasters.cliente.PainelScreen.Aba.CLASSE, null);
					MinecraftClient.getInstance().setScreen(new com.swordmasters.cliente.PainelScreen());
				}));
			});
		}
		// as salas da masmorra, na dimensão delas, de três pontos de vista
		for (int k = 0; k < com.swordmasters.mundo.Masmorra.TEMAS.size(); k++) for (int v = 0; v < 3; v++) {
			String tema = com.swordmasters.mundo.Masmorra.TEMAS.get(k);
			int q = v, onde = 6000 + k * 200;
			cena("sala-" + tema + "-" + v, olho, false, p -> {
				ServerWorld w = p.getServer().getWorld(com.swordmasters.mundo.Masmorra.MUNDO);
				BlockPos o = new BlockPos(onde, 40, 0);
				for (int x = -3; x <= 3; x++) for (int z = -3; z <= 3; z++) w.getChunk((o.getX() >> 4) + x, z);
				if (q == 0) com.swordmasters.mundo.AjudaMundo.planta(w, "masmorra_" + tema, o);
				Vec3d c = Vec3d.ofBottomCenter(o);
				camera(p, w, c.add(q == 0 ? 0 : q == 1 ? 14 : -5, q == 1 ? 8.6 : 2.7, q == 0 ? -12 : q == 1 ? 11 : -4), c.add(q == 0 ? 0 : q == 1 ? -5 : 6, q == 1 ? 0 : 5, q == 0 ? 16 : q == 1 ? -6 : 16));
			});
		}
		for (int k = 0; k < 3; k++) {
			int q = k;
			cena("portal-" + k, olho, false, p -> {
				if (q == 2) {
					p.teleport(p.getServer().getOverworld(), 0, 300, 0, 0, 0);
					var d = com.swordmasters.mundo.PortalReino.bloco.createTeleportTarget(p.getServer().getOverworld(), p, new BlockPos(40, 64, 40));
					p.teleportTo(d);
					Vec3d c = p.getPos();
					camera(p, p.getServerWorld(), c.add(4, 3, 6), c.add(0.5, 1.5, -2));
					return;
				}
				hora(p, 5000);
				BlockPos o = praca(p, "planicie").add(9, 1, 9);
				ServerWorld w = p.getServerWorld();
				com.swordmasters.mundo.AjudaMundo.portal(w, o.up());
				Vec3d c = Vec3d.ofBottomCenter(o.up());
				camera(p, w, q == 0 ? c.add(0.5, 1.6, -6) : c.add(5, 3, -4), c.add(0.5, 1.6, 0));
			});
		}
		// todos os círculos mágicos lado a lado, e alguns com o símbolo da habilidade por cima
		Consumer<ServerPlayerEntity> chao = p -> {
			ServerWorld w = p.getServer().getOverworld();
			BlockPos o = new BlockPos(4000, 180, 4300);
			caixa(w, o.add(-17, -1, -9), o.add(17, -1, 9), Blocks.SMOOTH_STONE.getDefaultState());
			camera(p, w, Vec3d.ofCenter(o).add(0, 15, -15), Vec3d.ofCenter(o).add(0, 0, -1));
		};
		Consumer<ServerPlayerEntity> perto = p -> {
			chao.accept(p);
			camera(p, p.getServerWorld(), new Vec3d(4000.5, 186, 4290), new Vec3d(4000.5, 181, 4300));
		};
		ataque("circulos", 0, chao, p -> {
			var l = com.swordmasters.Elemento.values();
			for (int k = 0; k < l.length; k++) com.swordmasters.rede.Simbolos.mostrar(p.getServerWorld(), new Vec3d(4013 - k % 6 * 5, 180, 4305.5 - k / 6 * 5), l[k], "", 2.2);
		}, 3);
		ataque("circulos-icones", 0, perto, p -> {
			String[] n = {"hc_guerreiro_3", "hc_arcano_0", "hc_assassino_1", "hc_sanguinario_0", "hc_inverno_0", "hc_tempestade_0"};
			String[] e = {"fogo", "astral", "sombra", "sangue", "gelo", "raio"};
			for (int k = 0; k < 6; k++) com.swordmasters.rede.Simbolos.mostrar(p.getServerWorld(), new Vec3d(4013 - k * 5, 180, 4300), com.swordmasters.Elemento.de(e[k]), n[k], 2.2);
		}, 3);
		String[][] jei = {{"espada_fogo_5_gelo", "r", "caminho"}, {"elmo_dragao_5", "r", "caminho"}, {"adaga_raio_2", "r", "caminho"}, {"espada_supremo_5_trindade", "r", "caminho"},
				{"gema_fogo", "u", ""}, {"gema_fogo", "r", ""}, {"gema_veneno", "r", "quedas"}, {"coracao_forja", "r", "quedas"}, {"cristal_mana", "r", "trocas"}, {"art_iris_vazio", "r", "trocas"},
				{"espada_gelo_3", "u", "desmonte"}, {"selo_hidra", "u", "uso"}, {"gema_agua", "u", "uso"}, {"espada_raio", "r", "information"}, {"minerio_reinita", "r", "information"}, {"espada_fogo", "r", ""}, {"espada_fogo_4", "u", ""}};
		for (int k = 0; k < jei.length; k++) {
			String[] q = jei[k];
			cena("tela-jei-" + k, olho, false, p -> com.swordmasters.Agenda.depois(4, () -> MinecraftClient.getInstance().execute(() -> {
				MinecraftClient mc = MinecraftClient.getInstance();
				mc.setScreen(new net.minecraft.client.gui.screen.ingame.InventoryScreen(mc.player));
				System.out.println("CENA jei " + String.join(" ", q) + " " + com.swordmasters.cliente.jei.Jei.abrirItem(q[0], q[1].equals("u"), q[2]));
			})));
		}
		for (String x : List.of("village/village_weaponsmith", "simple_dungeon", "desert_pyramid", "bastion_treasure", "end_city_treasure", "ancient_city")) for (int k = 0; k < 2; k++) {
			int q = k;
			cena("tela-bau-" + x.replaceAll(".*/", "") + "-" + k, olho, false, p -> {
				// o espectador não abre baú que ainda não foi sorteado
				bancadas(p, -1);
				p.changeGameMode(GameMode.SURVIVAL);
				var w = p.getServerWorld();
				BlockPos b = p.getBlockPos().add(0, 0, 2);
				w.setBlockState(b, Blocks.AIR.getDefaultState());
				w.setBlockState(b, Blocks.CHEST.getDefaultState().with(net.minecraft.block.ChestBlock.FACING, net.minecraft.util.math.Direction.NORTH));
				// os dois primeiros baús, da semente 1 em diante, que trazem uma peça pronta: é o que a foto quer mostrar
				int n = 0;
				for (long s = 1; s < 400; s++) {
					boolean tem = TesteBaus.abrir(w, net.minecraft.util.Identifier.ofVanilla("chests/" + x), s).stream().anyMatch(i -> Registries.ITEM.getId(i.getItem()).getNamespace().equals("swordmasters") && i.getMaxCount() == 1);
					if (!tem || n++ < q) continue;
					if (w.getBlockEntity(b) instanceof net.minecraft.block.entity.ChestBlockEntity c) {
						c.setLootTable(net.minecraft.registry.RegistryKey.of(RegistryKeys.LOOT_TABLE, net.minecraft.util.Identifier.ofVanilla("chests/" + x)), s);
						p.openHandledScreen(c);
					}
					break;
				}
			});
		}
		for (int k = 0; k < 5; k++) {
			int q = k;
			cena("tela-cozinha-" + k, olho, false, p -> {
				p.changeGameMode(GameMode.SURVIVAL);
				p.getInventory().clear();
				int n = 9;
				for (var x : com.swordmasters.mundo.PratoItem.TODOS) p.getInventory().setStack(n++, new net.minecraft.item.ItemStack(x, 3));
				for (String x : List.of("foco", "sombras", "escamas", "pureza")) p.getInventory().setStack(n++, new net.minecraft.item.ItemStack(Registries.ITEM.get(com.swordmasters.SwordMasters.id("elixir_" + x)), 2));
				n = 27;
				var reg = p.getServerWorld().getRegistryManager().get(RegistryKeys.ENCHANTMENT);
				for (String x : com.swordmasters.equipamento.Encantos.TODOS) {
					var e = reg.getEntry(com.swordmasters.SwordMasters.id(x)).orElseThrow();
					p.getInventory().setStack(n++, net.minecraft.item.EnchantedBookItem.forEnchantment(new net.minecraft.enchantment.EnchantmentLevelEntry(e, e.value().getMaxLevel())));
				}
				var espada = new net.minecraft.item.ItemStack(Registries.ITEM.get(com.swordmasters.SwordMasters.id("espada_fogo_5")));
				for (String x : List.of("corte_duplo", "sede_mana", "eco", "cacador_chefes")) espada.addEnchantment(reg.getEntry(com.swordmasters.SwordMasters.id(x)).orElseThrow(), 2);
				p.getInventory().setStack(0, espada);
				com.swordmasters.mundo.PratoItem.TODOS.get(8).finishUsing(new net.minecraft.item.ItemStack(com.swordmasters.mundo.PratoItem.TODOS.get(8)), p.getServerWorld(), p);
				int slot = new int[]{17, 9, 27, 30, 36}[q];
				com.swordmasters.Agenda.depois(6, () -> MinecraftClient.getInstance().execute(() -> MinecraftClient.getInstance().setScreen(new net.minecraft.client.gui.screen.ingame.InventoryScreen(MinecraftClient.getInstance().player) {
					@Override
					public void render(net.minecraft.client.gui.DrawContext g, int mx, int my, float d) {
						var s = handler.slots.get(slot);
						super.render(g, x + s.x + 8, y + s.y + 8, d);
					}
				})));
			});
		}
		for (int k = 0; k < 3; k++) {
			String quem = List.of("yeti", "hidra", "forjador").get(k);
			cena("tela-bestiario-" + k, olho, false, p -> {
				var f = Niveis.de(p);
				int n = 0;
				for (boolean ch : new boolean[]{false, true}) for (String id : com.swordmasters.nivel.Bestiario.lista(ch)) if (n++ % 4 != 3 && !id.equals("forjador")) f.abates.putInt(id, new int[]{3, 14, 70, 260}[n % 4] / (ch ? 12 : 1) + 1);
				f.abates.putInt("elites", 17);
				Niveis.salvar(p);
				MinecraftClient.getInstance().execute(() -> {
					com.swordmasters.cliente.PainelScreen.irPara(com.swordmasters.cliente.PainelScreen.Aba.BESTIARIO, null);
					com.swordmasters.cliente.PainelScreen.verCriatura(quem);
					MinecraftClient.getInstance().setScreen(new com.swordmasters.cliente.PainelScreen());
				});
			});
		}
		cena("rpg-trofeus", olho, false, p -> {
			bancadas(p, -1);
			var w = p.getServerWorld();
			BlockPos b = p.getBlockPos().add(0, 0, 4);
			var l = com.swordmasters.mundo.TrofeuBlock.TODOS;
			for (BlockPos q : BlockPos.iterate(b.add(-9, 0, -3), b.add(9, 6, 3))) w.setBlockState(q, Blocks.AIR.getDefaultState());
			for (int i = 0; i < l.size(); i++) {
				int fila = i / 10;
				BlockPos q = b.add(9 - i % 10 * 2, fila, fila * 2 + 3);
				for (int x = -1; x <= 1; x++) for (int z = 0; z < 2; z++) for (int y = 0; y < fila; y++) w.setBlockState(new BlockPos(q.getX() + x, b.getY() + y, q.getZ() + z), Blocks.POLISHED_BLACKSTONE_BRICKS.getDefaultState());
				w.setBlockState(q, l.get(i).getDefaultState().with(com.swordmasters.mundo.TrofeuBlock.GIRO, 8));
			}
			p.teleport(w, p.getX(), p.getY() + 3, p.getZ() - 2, 0, 18);
		});
		for (int k = 0; k < 2; k++) {
			boolean espelho = k == 1;
			cena(espelho ? "tela-espelho" : "tela-desmonte", olho, false, p -> {
				bancadas(p, -1);
				p.changeGameMode(GameMode.SURVIVAL);
				var w = p.getServerWorld();
				BlockPos b = p.getBlockPos().add(0, 0, 2);
				var e = Registries.BLOCK.get(SwordMasters.id(espelho ? "espelho_aparencias" : "bancada_desmonte")).getDefaultState();
				w.setBlockState(b, e);
				p.openHandledScreen(e.createScreenHandlerFactory(w, b));
				String[] l = espelho ? new String[]{"", "peitoral_dragao_5", "peitoral_vazio_5"} : new String[]{"espada_fogo_3", "peitoral_gelo_2", "adaga_raio_2", "art_livro_mortos", "espada_luz_4"};
				for (int i = 0; i < l.length; i++) if (!l[i].isEmpty()) p.currentScreenHandler.getSlot(i).setStack(new ItemStack(item(l[i]).getItem()));
				p.currentScreenHandler.sendContentUpdates();
			});
		}
		cena("rpg-oficina", olho, false, p -> {
			bancadas(p, -1);
			var w = p.getServerWorld();
			BlockPos b = p.getBlockPos().add(0, 0, 3);
			for (BlockPos q : BlockPos.iterate(b.add(-6, 0, -2), b.add(6, 3, 3))) w.setBlockState(q, Blocks.AIR.getDefaultState());
			w.setBlockState(b.add(1, 0, 0), Registries.BLOCK.get(SwordMasters.id("bancada_desmonte")).getDefaultState());
			w.setBlockState(b.add(-1, 0, 0), Registries.BLOCK.get(SwordMasters.id("espelho_aparencias")).getDefaultState());
		});
		cena("rpg-elites", olho, false, p -> {
			bancadas(p, -1);
			String[] l = {"yeti", "samurai", "lobo_gelo"};
			for (int i = 0; i < 3; i++) {
				var e = Monstros.TIPOS.get(l[i]).create(p.getServerWorld());
				e.refreshPositionAndAngles(p.getX() + 3.2 - i * 3.2, p.getBlockY(), p.getZ() + 5.5, 180, 0);
				e.setHeadYaw(180);
				e.setBodyYaw(180);
				com.swordmasters.monstro.Elite.tornar(e, 3 - i, p.getRandom());
				e.setAiDisabled(true);
				p.getServerWorld().spawnEntity(e);
			}
		});
		for (int k = 0; k < 2; k++) {
			boolean luta = k == 1;
			cena("rpg-fenda-" + k, olho, false, p -> {
				hora(p, 13000);
				BlockPos q = praca(p, "planicie").add(40, 0, 40);
				var w = p.getServer().getOverworld();
				w.getChunk(q.getX() >> 4, q.getZ() >> 4);
				w.getChunk(q.getX() >> 4, (q.getZ() - 12) >> 4);
				int y = w.getTopY(net.minecraft.world.Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, q.getX(), q.getZ()), yp = w.getTopY(net.minecraft.world.Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, q.getX(), q.getZ() - 12);
				p.changeGameMode(luta ? GameMode.CREATIVE : GameMode.SPECTATOR);
				p.teleport(w, q.getX() + 0.5, Math.max(y, yp) + 0.3, q.getZ() - (luta ? 9 : 12), 0, 2);
				com.swordmasters.mundo.Fenda.limpar();
				com.swordmasters.mundo.Fenda.abrirEm(w, Vec3d.ofBottomCenter(new BlockPos(q.getX(), y, q.getZ())), luta ? com.swordmasters.Elemento.FOGO : com.swordmasters.Elemento.SOMBRA, 60);
			});
		}
		for (int k = 0; k < 3; k++) {
			int q = k;
			cena("ataque-hud-classes-" + k, olho, false, p -> {
				heroi(p, "planicie", new int[]{12, 12}, "guerreiro", "espada_fogo_5", null);
				Ficha f = Niveis.de(p);
				f.nivel = 100;
				f.classe = "guerreiro";
				f.segunda = q > 0 ? "arcano" : "";
				f.monarca = q > 1 ? "tempestade" : "";
				f.fez.add("guarda_tempestade");
				com.swordmasters.classe.Classes.apontar(f, "guerreiro5");
				if (q > 0) com.swordmasters.classe.Classes.apontar(f, "arcano3");
				Niveis.salvar(p);
			});
		}
		for (int k = 0; k < 14; k++) {
			int q = k;
			cena("tela-icones-" + k, olho, false, p -> {
				Ficha f = Niveis.de(p);
				f.nivel = 100;
				f.classe = q < 6 ? com.swordmasters.classe.Classes.LISTA.get(q) : "guerreiro";
				f.segunda = q == 12 ? "" : q < 6 ? com.swordmasters.classe.Classes.LISTA.get((q + 1) % 6) : "arcano";
				f.monarca = q >= 6 && q < 12 ? com.swordmasters.classe.Classes.MONARCAS.get(q - 6) : "";
				f.fez.add("guarda_" + f.monarca);
				Niveis.salvar(p);
				MinecraftClient.getInstance().execute(() -> {
					com.swordmasters.cliente.PainelScreen.irPara(q == 13 ? com.swordmasters.cliente.PainelScreen.Aba.HABILIDADES : com.swordmasters.cliente.PainelScreen.Aba.CLASSE, null);
					com.swordmasters.cliente.PainelScreen.verDono(q >= 6 && q < 12 ? 2 : 0);
					MinecraftClient.getInstance().setScreen(new com.swordmasters.cliente.PainelScreen());
				});
			});
		}
		// 7.4: os monarcas novos no painel, o sorteio e as runas
		String[] tronos = {"", "aurora", "mares", "montanhas", "abismo"};
		for (int k = 0; k < tronos.length; k++) {
			String x = tronos[k];
			cena("tela-trono-" + k, olho, false, p -> {
				p.changeGameMode(GameMode.CREATIVE);
				Ficha f = Niveis.de(p);
				f.nivel = 95;
				f.classe = "guerreiro";
				f.segunda = "arcano";
				f.monarca = x;
				f.fez.add("guarda_" + x);
				f.fez.add("coroa_1");
				p.getInventory().insertStack(new ItemStack(Registries.ITEM.get(SwordMasters.id("coroa_vazia")), 2));
				Niveis.salvar(p);
				MinecraftClient.getInstance().execute(() -> {
					com.swordmasters.cliente.PainelScreen.irPara(com.swordmasters.cliente.PainelScreen.Aba.CLASSE, null);
					com.swordmasters.cliente.PainelScreen.verDono(2);
					MinecraftClient.getInstance().setScreen(new com.swordmasters.cliente.PainelScreen());
				});
			});
		}
		// 7.6: as sete luas, na mão e no inventário
		corpo("luas", 0, 4.4, 0, () -> {
			for (int k = 0; k < 7; k++) com.swordmasters.cliente.Figuras.nova(k % 2 == 0 ? "guerreiro" : null, k == 6 ? "lua_errante" : "lua_errante_" + (k + 1), null, PALCO.x + 5.1 - k * 1.7, PALCO.y, PALCO.z, 160, (f, t) -> {
				if (t % 16 == 6) f.bate(false);
			});
		}, 4, 12, 28, 44);
		cena("luas-itens", olho, false, p -> vitrine(p, new String[]{"lua_errante_1", "lua_errante_2", "lua_errante_3", "lua_errante_4", "lua_errante_5", "lua_errante_6", "lua_errante"}, 7, 1.5));
		for (int k = 1; k < 7; k++) {
			String n = "lua_errante_" + k;
			cena("ataque-hud-luas-" + k, olho, false, p -> heroi(p, "planicie", new int[]{9, 9}, "guerreiro", n, null));
		}
		// 7.5: o machado na mão, no ar e de volta
		cena("ataque-hud-lua-mao", olho, false, p -> heroi(p, "planicie", new int[]{9, 9}, "guerreiro", "lua_errante", null));
		ataque("lua-voa", 0, p -> {
			heroi(p, "planicie", new int[]{9, 9}, "guerreiro", "lua_errante", null);
			p.setPitch(2);
		}, p -> {
			p.changeGameMode(GameMode.SURVIVAL);
			p.getMainHandStack().use(p.getWorld(), p, net.minecraft.util.Hand.MAIN_HAND);
		}, 2, 5, 9, 14, 20, 26);
		ataque("lua-lado", 0, p -> { // de lado: o giro e o machado cravado
			hora(p, 5000);
			ServerWorld w = p.getServer().getOverworld();
			BlockPos c = BlockPos.ofFloored(PALCO);
			for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) w.getChunk((c.getX() >> 4) + x, (c.getZ() >> 4) + z);
			caixa(w, c.add(-14, -1, -8), c.add(14, -1, 14), Blocks.GRASS_BLOCK.getDefaultState());
			caixa(w, c.add(6, 0, 1), c.add(6, 4, 4), Blocks.OAK_PLANKS.getDefaultState());
			camera(p, w, PALCO.add(0, 2, -5.5), PALCO.add(0, 1.6, 2));
		}, p -> {
			ServerWorld w = p.getServerWorld();
			var b = net.fabricmc.fabric.api.entity.FakePlayer.get(w);
			b.refreshPositionAndAngles(PALCO.x - 6, PALCO.y, PALCO.z + 2.5, -90, 0);
			b.setHealth(20);
			b.setStackInHand(net.minecraft.util.Hand.MAIN_HAND, new ItemStack(Registries.ITEM.get(SwordMasters.id("lua_errante_5"))));
			com.swordmasters.lendario.TridenteLancado.lancar(b, w, b.getMainHandStack());
		}, 3, 4, 5, 6, 14);
		ataque("lua-poder", 0, p -> heroi(p, "planicie", new int[]{9, 9}, "guerreiro", "lua_errante", null), p -> {
			p.setSneaking(true);
			com.swordmasters.Mana.somar(p, 999);
			p.getMainHandStack().use(p.getWorld(), p, net.minecraft.util.Hand.MAIN_HAND);
			p.setSneaking(false);
		}, 6, 12, 20);
		String[] fila = new String[28];
		for (int i = 0; i < 28; i++) fila[i] = i < 13 ? "pedra_" + com.swordmasters.raridade.Raridade.PEDRAS[i] + "_7" : i < 19 ? "pedra_fogo_" + (i - 12) : i < 26 ? "joia_" + (i - 18) : i == 26 ? "coroa_vazia" : "barra_celestanio";
		cena("runas-todas", olho, false, p -> vitrine(p, fila, 7, 1.1));
		String[] telas = {":1", "guerreiro:12", "especialista:4", "conjurador:10", "guardiao:62", "arqueira:62", "#guerreiro:90", "#guardiao:90", "#arqueira:90", "#invocador:90", "#assassino:90:arcano", "#:12", "=arcano:90"};
		for (int k = 0; k < telas.length; k++) {
			String[] x = telas[k].replaceAll("[#=]", "").split(":", -1);
			char aba = telas[k].charAt(0);
			cena("tela-classe-" + k, olho, false, p -> {
				p.changeGameMode(GameMode.CREATIVE); // espectador só mostra a cabeça
				Ficha f = Niveis.de(p);
				f.redistribuir();
				f.nivel = Integer.parseInt(x[1]);
				f.classe = x[0];
				f.segunda = x.length > 2 ? x[2] : "";
				f.monarca = f.vocacao = "";
				int i = 0;
				for (var h : com.swordmasters.classe.Caminhos.atributos(f)) if (f.nivel > 50 && i++ % 3 != 1) f.melhorar(h, 5 + i * 2);
				p.getInventory().insertStack(new ItemStack(Registries.ITEM.get(SwordMasters.id("espelho_almas"))));
				Niveis.salvar(p);
				MinecraftClient.getInstance().execute(() -> {
					com.swordmasters.cliente.PainelScreen.verClasse(0, "");
					com.swordmasters.cliente.PainelScreen.irPara(aba == '#' ? com.swordmasters.cliente.PainelScreen.Aba.HABILIDADES : aba == '=' ? com.swordmasters.cliente.PainelScreen.Aba.STATUS : com.swordmasters.cliente.PainelScreen.Aba.CLASSE, aba == '#' && !x[0].isEmpty() ? com.swordmasters.classe.Caminhos.focos(x[0]).get(1) : null);
					MinecraftClient.getInstance().setScreen(new com.swordmasters.cliente.PainelScreen());
				});
			});
		}
		for (int k = 0; k < 6; k++) {
			String base = List.of("guerreiro", "especialista", "conjurador").get(k / 2);
			int q = k % 2;
			cena("prova-eco-" + com.swordmasters.classe.Caminhos.ramos(base).get(q), olho, false, p -> {
				heroi(p, "planicie", new int[]{12, 12}, "guerreiro", "espada_fogo", null);
				Ficha f = Niveis.de(p);
				f.nivel = 10;
				f.classe = base;
				f.segunda = f.monarca = "";
				p.setHealth(p.getMaxHealth());
				Niveis.salvar(p);
				com.swordmasters.classe.Prova.esquecer(p.getUuid());
				com.swordmasters.classe.Caminhos.provar(p, q);
			});
		}
		cena("mina-dia", olho, false, p -> parede(p, false, false));
		cena("mina-escuro", olho, false, p -> parede(p, true, false));
		cena("mina-cristais", olho, false, p -> parede(p, true, true));
		for (String e : com.swordmasters.mundo.Minerios.ELEMENTOS) {
			cena("mina-filao-" + e, olho, false, p -> mina(p, e, false));
			cena("mina-geodo-" + e, olho, false, p -> mina(p, e, true));
		}
		for (int k = 0; k < 3; k++) {
			int q = k;
			cena("obra-blocos-" + k, olho, false, p -> mostruario(p, q));
		}
		for (var pl : com.swordmasters.mundo.Planta.todas().values()) if (!pl.tipo.equals("vila") && !pl.tipo.equals("masmorra")) cena("obra-lugar-" + pl.nome, olho, false, p -> {
			hora(p, 5000);
			lugarReino(p, pl.nome);
		});
		for (String e : new String[]{"planicie", "neve", "deserto", "savana", "taiga", "pantano", "selva", "cerejeira"}) for (int k = 0; k < 2; k++) {
			int q = k;
			cena("obra-vila-" + e + "-" + k, olho, false, p -> {
				hora(p, 5000);
				if (q == 0) vila(p, e, 30, 24, -34);
				else vila(p, e, -14, 7, -16);
			});
		}
		String[] ordem = {"fogo", "gelo", "raio", "luz", "sombra", "dragao", "agua", "vento", "terra", "veneno", "sangue", "caos", "astral", "wither", "vazio", "supremo"};
		cena("nova-todas", olho, false, p -> vitrine(p, java.util.Arrays.stream(ordem).map(e -> "espada_" + e + "_5").toArray(String[]::new), 8, 2.6));
		for (int k = 0; k < 2; k++) {
			String e = k == 0 ? "fogo" : "raio", f = k == 0 ? "sangue" : "agua";
			cena("nova-niveis-" + k, olho, false, p -> {
				var l = new ArrayList<String>();
				for (String q : new String[]{e, f}) for (int n = 1; n <= 5; n++) l.add("espada_" + q + (n > 1 ? "_" + n : ""));
				vitrine(p, l.toArray(String[]::new), 5, 2.7);
			});
		}
		cena("nova-fusoes", olho, false, p -> vitrine(p, new String[]{"espada_fogo_5_gelo", "espada_gelo_5_fogo", "espada_raio_5_agua", "espada_luz_5_sangue", "espada_terra_5_raio", "espada_vazio_5_sangue", "espada_astral_5_fogo", "espada_veneno_5_vento", "espada_luz_5_vazio", "espada_supremo_5_trindade"}, 5, 2.7));
		cena("nova-outras", olho, false, p -> vitrine(p, new String[]{"adaga_fogo_2", "martelo_raio_2", "cajado_vento_2", "escudo_dragao_2", "livro_magia_4", "kunai_sombria_4", "maca_sagrada_4", "ceifa_rubra_4", "picareta_fogo", "machado_gelo", "pa_raio", "enxada_agua"}, 6, 2.4));
		String[] maos = {"espada_fogo_5", "espada_raio_5", "espada_agua_5", "espada_sangue_5", "espada_gelo_5", "espada_dragao_5", "espada_sombra", "espada_vazio_5", "espada_wither_5", "espada_astral_5", "espada_supremo_5", "espada_fogo_5_gelo", "picareta_fogo", "livro_magia_4"};
		for (String n : maos) {
			cena("ataque-hud-" + n, olho, false, p -> heroi(p, "planicie", new int[]{12, 12}, "guerreiro", n, null));
			cena("heroi-com-" + n, Perspective.THIRD_PERSON_FRONT, false, p -> heroi(p, "planicie", new int[]{9, 9}, "guerreiro", n, null));
		}
		for (String b : com.swordmasters.mundo.Reino.BIOMAS) for (int k = 0; k < 2; k++) {
			int q = k;
			cena("reino-bioma-" + b + "-" + k, olho, false, p -> paisagem(p, b, q));
		}
		for (String b : com.swordmasters.mundo.Reino.MONSTROS) {
			cena("reino-lugar-" + b, olho, false, p -> lugarReino(p, b));
			cena("reino-bicho-" + b, olho, false, p -> bicho(p, b));
		}
		cena("reino-lugar-rei_partido", olho, false, p -> lugarReino(p, "rei_partido"));
		cena("reino-rei-0", olho, false, p -> chefe(p, "rei_partido", "rei_partido", 0));
		cena("reino-rei-1", olho, false, p -> chefe(p, "rei_partido", "rei_partido", 1));
		cena("reino-ancora", olho, false, p -> {
			com.swordmasters.mundo.Reino.ir(p, new BlockPos(40, 64, 40));
			Vec3d c = p.getPos();
			camera(p, p.getServerWorld(), c.add(3.5, 3, 5), c.add(0, 0.6, -2));
		});
		int[][] rei = {{0, 34}, {1, 32}, {2, 34}, {3, 36}, {4, 38}, {5, 36}};
		for (int[] r : rei) chefeAtaca("rei_partido", "rei_partido", r[0] > 3, r[0], 0, 0, r[1] - 12, r[1]);
		cena("tela-chefes", olho, false, p -> {
			var f = Niveis.de(p);
			for (int k = 0; k < 9; k++) f.anotarChefe(com.swordmasters.mundo.Revanche.LISTA.get(k), k % 4, 1400 + k * 317);
			Niveis.salvar(p);
			MinecraftClient.getInstance().execute(() -> {
				com.swordmasters.cliente.PainelScreen.irPara(com.swordmasters.cliente.PainelScreen.Aba.CHEFES, null);
				MinecraftClient.getInstance().setScreen(new com.swordmasters.cliente.PainelScreen());
			});
		});
		chefeAtaca("mestre", "mestre", false, 1, 3500, 0, 18, 33);
		chefeAtaca("mestre", "mestre", false, 2, 3500, 44);
		chefeAtaca("mestre", "mestre", true, 0, 13200, 0, 32);
		chefeAtaca("colosso", "colosso", true, 0, 0, 60);
		chefeAtaca("colosso", "colosso", true, 1, 0, 0, 22, 32);
		chefeAtaca("soberano", "soberano_2", false, 0, 0, 78);
		chefeAtaca("soberano", "soberano_2", false, 3, 0, 0, 24, 34);
		chefeAtaca("soberano", "soberano_2", false, 4, 0, 84, 45, 70);
		chefeAtaca("devorador", "devorador", false, 1, 0, 0, 34);
		chefeAtaca("hidra", "hidra", true, 0, 3500, 0, 26);
		chefeAtaca("hidra", "hidra", false, 1, 3500, 0, 38);
		chefeAtaca("tita_areia", "tita_areia", false, 2, 3500, 0, 34);
		chefeAtaca("senhor_brasas", "senhor_brasas", false, 0, 0, 62);
		chefeAtaca("senhor_brasas", "senhor_brasas", true, 1, 0, 0, 36);
		chefeAtaca("mestre", "conde", false, 0, 13200, 0, 24);
		chefeAtaca("mestre", "arauto", true, 0, 3500, 0, 34);
		chefeAtaca("mestre", "arauto", true, 1, 3500, 0, 32);
		chefeAtaca("soberano", "carcereiro", false, 0, 0, 0, 34);
		chefeAtaca("soberano", "carcereiro", false, 1, 0, 50, 28);
		chefeAtaca("soberano", "carcereiro", false, 2, 0, 0, 36);
		chefeAtaca("mestre", "guarda_inverno", true, 1, 3500, 44, 33);
		chefeAtaca("tita_areia", "guarda_tempestade", true, 0, 13400, 60, 28);
		chefeAtaca("soberano", "guarda_crepusculo", false, 2, 0, 0, 34);
		chefeAtaca("devorador", "devorador", false, 0, 0, 76, 44, 57);
		for (String n : List.of("mestre", "yeti", "basilisco", "golem")) ataque("perto-" + n, 0, p -> {
			hora(p, 3500);
			longe = 1.3;
			chefe(p, "mestre", n, 0);
			longe = 1;
		}, p -> {
			boneco(p, 0.4);
			ATORES.get(0).swingHand(net.minecraft.util.Hand.MAIN_HAND);
		}, 3, 5);
		bichoAtaca("cao_infernal", 40);
		bichoAtaca("yeti", 44);
		for (String n : List.of("basilisco", "salamandra", "cogumelao", "golem", "sentinela", "cavaleiro_gelo")) bichoAtaca(n, 0, 27);
		for (String n : List.of("vigia", "medusa")) bichoAtaca(n, 0, 26);
		for (String n : List.of("farao", "necromante", "fenix", "espantalho", "ent", "carrasco", "samurai")) bichoAtaca(n, 0, 23);
		roteiroFilmes();
		roteiroAntigo();
		String so = System.getenv("ENSAIO_SO");
		if (so != null && so.contains("[so:")) {
			String x = so.substring(so.indexOf("[so:") + 4, so.indexOf(']', so.indexOf("[so:")));
			cenas.removeIf(c -> !c.nome.matches("zz-aquece|" + x));
			System.out.println("CENAS " + cenas.size());
		}
	}

	// ---------- filme de divulgação ----------
	private static final Map<String, Filme.Tomada> FILMES = new HashMap<>();
	private static final Map<String, BlockPos> CAMPOS = new HashMap<>();
	/** De onde a cena parte e para onde olha; quem monta a cena preenche. */
	private static volatile Vec3d base = Vec3d.ZERO, mira = Vec3d.ZERO;

	private void filme(String n, Perspective o, int pula, int quadros, double passo, Filme.Lente l, Consumer<ServerPlayerEntity> monta, Consumer<ServerPlayerEntity> solta) {
		FILMES.put("filme-" + n, new Filme.Tomada(pula, quadros, passo, l));
		cenas.add(new Cena("filme-" + n, o, monta, false, solta, new int[0], 0));
	}

	private static Vec3d[] vai(double k, Vec3d de, Vec3d ate, Vec3d olhaDe, Vec3d olhaAte) {
		return new Vec3d[]{base.add(de.lerp(ate, k)), base.add(olhaDe.lerp(olhaAte, k))};
	}

	/** Em volta de base: ângulo em graus, 0 é o sul. */
	private static Vec3d[] volta(double graus, double raio, double alto, double olha) {
		double a = Math.toRadians(graus);
		return new Vec3d[]{base.add(Math.sin(a) * raio, alto, Math.cos(a) * raio), base.add(0, olha, 0)};
	}

	/** Um campo aberto de verdade perto da vila, aplainado só onde se pisa. Devolve o chão, onde se fica em pé. */
	private static BlockPos campo(ServerPlayerEntity p, String estilo, int raio) {
		ServerWorld w = p.getServer().getOverworld();
		return CAMPOS.computeIfAbsent(estilo, e -> {
			BlockPos c = praca(p, estilo), melhor = null;
			var tipo = net.minecraft.world.Heightmap.Type.MOTION_BLOCKING_NO_LEAVES;
			double nota = -1e9;
			for (int x = -144; x <= 144; x += 16) for (int z = -144; z <= 144; z += 16) {
				if (Math.hypot(x, z) < 78) continue;
				int baixo = 999, alto = -999, ruim = 0;
				for (int a = -20; a <= 20; a += 5) for (int b = -20; b <= 20; b += 5) {
					int px = c.getX() + x + a, pz = c.getZ() + z + b;
					w.getChunk(px >> 4, pz >> 4);
					int y = w.getTopY(tipo, px, pz);
					BlockState s = w.getBlockState(new BlockPos(px, y - 1, pz));
					if (!s.isOf(Blocks.GRASS_BLOCK) && !s.isOf(Blocks.SNOW_BLOCK)) ruim++;
					baixo = Math.min(baixo, y);
					alto = Math.max(alto, y);
				}
				double n = -(alto - baixo) * 2 - ruim * 1.5 - Math.hypot(x, z) * 0.01;
				if (n > nota) {
					nota = n;
					int m = (baixo + alto) / 2;
					melhor = new BlockPos(c.getX() + x, m, c.getZ() + z);
				}
			}
			System.out.println("CENA campo " + estilo + " " + melhor + " nota " + nota);
			for (int a = -raio; a <= raio; a++) for (int b = -raio; b <= raio; b++) {
				if (a * a + b * b > raio * raio) continue;
				BlockPos q = melhor.add(a, 0, b);
				for (int y = 9; y >= 0; y--) w.setBlockState(q.up(y), Blocks.AIR.getDefaultState(), 2 | 16);
				for (int y = 1; y <= 5; y++) {
					if (y > 1 && w.getBlockState(q.down(y)).isOpaque()) break;
					w.setBlockState(q.down(y), (y == 1 ? Blocks.GRASS_BLOCK : Blocks.DIRT).getDefaultState(), 2 | 16);
				}
				int r = (a * 31 + b * 17) & 15;
				if (r == 3 || r == 9) w.setBlockState(q, Blocks.SHORT_GRASS.getDefaultState(), 2 | 16);
			}
			return melhor;
		});
	}

	private static void vestir(ServerPlayerEntity p, String traje, String mao, String outra) {
		String[] peca = {"botas", "calcas", "peitoral", "elmo"};
		EquipmentSlot[] slot = {EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD};
		for (int k = 0; k < 4; k++) p.equipStack(slot[k], item(Character.isDigit(traje.charAt(traje.length() - 1)) ? peca[k] + "_" + traje : "traje_" + peca[k] + "_" + traje));
		p.getInventory().selectedSlot = 0;
		p.equipStack(EquipmentSlot.MAINHAND, item(mao));
		if (outra != null) p.equipStack(EquipmentSlot.OFFHAND, item(outra));
	}

	/** O herói num campo, pronto para lutar. */
	private static void noCampo(ServerPlayerEntity p, String estilo, float giro, String traje, String mao, String outra, GameMode modo) {
		BlockPos c = campo(p, estilo, 19);
		var f = Niveis.de(p);
		f.classe = f.segunda = f.monarca = f.vocacao = "";
		f.nivel = 100;
		f.semNumeros = true;
		Niveis.salvar(p);
		p.changeGameMode(modo);
		p.setInvulnerable(true);
		p.getAbilities().flying = false;
		p.sendAbilitiesUpdate();
		vestir(p, traje, mao, outra);
		base = Vec3d.ofBottomCenter(c);
		p.teleport(p.getServer().getOverworld(), base.x, base.y, base.z, giro, 0);
	}

	private static Monstro inimigo(ServerPlayerEntity p, String n, Vec3d onde, boolean vivo) {
		Vec3d v = base.subtract(onde);
		Monstro m = ator(p.getServerWorld(), n, onde, (float) Math.toDegrees(Math.atan2(-v.x, v.z)));
		m.setNoGravity(false);
		m.setAiDisabled(!vivo);
		if (vivo) m.setTarget(p);
		return m;
	}

	private static void aperta(net.minecraft.client.util.InputUtil.Key k) {
		MinecraftClient.getInstance().execute(() -> net.minecraft.client.option.KeyBinding.onKeyPressed(k));
	}

	/** Um filme de lado das figuras, no palco de grama: para ver o corpo quadro a quadro. */
	private void anima(String n, int pula, int quadros, double passo, Filme.Lente l, Consumer<ServerWorld> obra, Runnable poe) {
		filme("z-" + n, Perspective.FIRST_PERSON, pula, quadros, passo, l, p -> {
			hora(p, 4000);
			ServerWorld w = p.getServer().getOverworld();
			BlockPos c = BlockPos.ofFloored(PALCO);
			for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) w.getChunk((c.getX() >> 4) + x, (c.getZ() >> 4) + z);
			caixa(w, c.add(-15, 0, -8), c.add(15, 12, 14), Blocks.AIR.getDefaultState());
			caixa(w, c.add(-15, -3, -8), c.add(15, -1, 14), Blocks.GRASS_BLOCK.getDefaultState());
			if (obra != null) obra.accept(w);
			base = PALCO;
			camera(p, w, PALCO.add(0, 1.8, -7), PALCO.add(0, 0.95, 0));
			com.swordmasters.Agenda.depois(60, () -> MinecraftClient.getInstance().execute(() -> {
				com.swordmasters.cliente.Figuras.limpa();
				poe.run();
			}));
		}, p -> MinecraftClient.getInstance().execute(com.swordmasters.cliente.Figuras::comeca));
	}

	/** Três monstros andando na velocidade de verdade, com a câmera ao lado; no fim, param e batem. */
	private void bichos(String n, List<String> quais) {
		double[] v = quais.stream().mapToDouble(q -> 2.16 * Math.pow(Monstros.ESPECIES.get(q).velocidade(), 2)).toArray();
		double vel = java.util.Arrays.stream(v).average().orElse(0.2), largo = quais.stream().mapToDouble(q -> Monstros.TIPOS.get(q).getWidth()).max().orElse(1), alto = quais.stream().mapToDouble(q -> Monstros.TIPOS.get(q).getHeight()).max().orElse(2);
		double passo = Math.max(2.1, largo + 1.5), longe = Math.max(4.4, Math.max(passo * 1.75 + 0.6, alto * 1.7 + 1));
		filme("z-bicho-" + n, Perspective.FIRST_PERSON, 0, 132, 2 / 3.0, (s, k) -> {
			double t = Math.clamp(s * 20 - 10, 0, 50), x = -11 + passo + t * vel;
			return new Vec3d[]{PALCO.add(x + 0.7, 0.5 + alto * 0.45, -longe), PALCO.add(x, alto * 0.42, 0)};
		}, p -> {
			hora(p, 4000);
			ServerWorld w = p.getServer().getOverworld();
			BlockPos c = BlockPos.ofFloored(PALCO);
			for (int x = -2; x <= 2; x++) for (int z = -1; z <= 1; z++) w.getChunk((c.getX() >> 4) + x, (c.getZ() >> 4) + z);
			caixa(w, c.add(-24, 0, -9), c.add(24, 12, 14), Blocks.AIR.getDefaultState());
			caixa(w, c.add(-24, -3, -9), c.add(24, -1, 14), Blocks.GRASS_BLOCK.getDefaultState());
			base = PALCO;
			camera(p, w, PALCO.add(-11 + passo, 1, -longe), PALCO.add(-11 + passo, 1, 0));
			for (int i = 0; i < quais.size(); i++) ator(w, quais.get(i), PALCO.add(-11 + i * passo, 0, 0), -90);
		}, p -> com.swordmasters.Agenda.repetir(92, 1, i -> {
			for (int j = 0; j < ATORES.size(); j++) {
				Monstro m = ATORES.get(j);
				if (i >= 10 && i < 60) m.setPosition(m.getX() + vel, m.getY(), m.getZ());
				if (i == 62) m.setAttacking(true);
				if (i == 64) AjudaChefe.animar(m, "prepara");
				if (i == 64 + Monstro.aviso(m.especie)) m.swingHand(net.minecraft.util.Hand.MAIN_HAND);
			}
		}));
	}

	private void roteiroColiseu() {
		List<String> andam = Monstros.ESPECIES.values().stream().filter(e -> e.velocidade() > 0.08 && !e.id().startsWith("tita_") || e.id().equals("tita_areia")).sorted(java.util.Comparator.comparingDouble(e -> e.altura())).map(e -> e.id()).toList();
		for (int i = 0; i < andam.size(); i += 3) bichos((i / 3 < 10 ? "0" : "") + i / 3, andam.subList(i, Math.min(andam.size(), i + 3)));
		// os oito campeões contra o jogador, na arena de verdade
		for (int i = 0; i < 8; i++) {
			int n = i;
			filme("w-col-" + com.swordmasters.mundo.Coliseu.TODOS.get(i).id(), Perspective.THIRD_PERSON_BACK, 100, 190, 2 / 3.0, (s, k) -> {
				var e = MinecraftClient.getInstance().player;
				if (e == null) return new Vec3d[]{base, base.add(1, 0, 0)};
				float d = (float) Filme.resto();
				Vec3d eu = e.getLerpedPos(d), ele = eu.add(7, 0, 0);
				for (var x : e.clientWorld.getEntities()) if (x instanceof com.swordmasters.monstro.Campeao q) ele = q.getLerpedPos(d);
				Vec3d meio = eu.lerp(ele, 0.5);
				centro = centro == null || centro.distanceTo(meio) > 12 ? meio : centro.lerp(meio, 0.12);
				double a = Math.toRadians(-10 + 50 * k), r = 2.7 + 0.62 * eu.distanceTo(ele);
				double meiox = Math.round(centro.x / 400) * 400 + 0.5;
				return new Vec3d[]{new Vec3d(MathHelper.clamp(centro.x + Math.sin(a) * r, meiox - 13, meiox + 13), centro.y + 1.7, MathHelper.clamp(centro.z + Math.cos(a) * r, 7987.5, 8013.5)), centro.add(0, 1.05, 0)};
			}, p -> {
				hora(p, 6000);
				centro = null;
				var f = Niveis.de(p);
				f.classe = f.segunda = f.monarca = f.vocacao = "";
				f.nivel = 60;
				f.semNumeros = true;
				Niveis.salvar(p);
				p.changeGameMode(GameMode.SURVIVAL);
				p.setInvulnerable(false);
				vestir(p, "dragao_5", "espada_luz_5", null);
				com.swordmasters.mundo.Coliseu.comecar(p, n, 1);
			}, p -> {
				// o herói se vira para o campeão, chega perto, bate, defende e carrega
				com.swordmasters.Agenda.repetir(226, 1, t -> {
					p.setHealth(p.getMaxHealth());
					MinecraftClient.getInstance().execute(() -> {
						var mc = MinecraftClient.getInstance();
						if (mc.player == null) return;
						com.swordmasters.monstro.Campeao ele = null;
						for (var x : mc.world.getEntities()) if (x instanceof com.swordmasters.monstro.Campeao q) ele = q;
						if (ele == null) return;
						Vec3d v = ele.getPos().subtract(mc.player.getPos());
						mc.player.setYaw((float) Math.toDegrees(Math.atan2(-v.x, v.z)));
						mc.player.setPitch(4);
						double longe = v.horizontalLength();
						mc.options.forwardKey.setPressed(longe > 2.7);
						mc.options.sprintKey.setPressed(longe > 6);
						int z = t % 90;
						com.swordmasters.cliente.SwordMastersCliente.APARAR.setPressed(z > 40 && z < 58);
						mc.options.attackKey.setPressed(z > 60 && z < 88);
						if (z < 40 && z % 11 == 4 || z == 60) aperta(mc.options.attackKey.getDefaultKey());
					});
				});
				com.swordmasters.Agenda.depois(228, () -> {
					com.swordmasters.mundo.Coliseu.esquecer(p);
					MinecraftClient.getInstance().execute(() -> {
						var o = MinecraftClient.getInstance().options;
						o.forwardKey.setPressed(false);
						o.sprintKey.setPressed(false);
						o.attackKey.setPressed(false);
						com.swordmasters.cliente.SwordMastersCliente.APARAR.setPressed(false);
					});
				});
			});
		}
		// golpe carregado e golpe final, cajado, livro e arco
		String[][] g = {{"guerreiro", "espada_fogo_5"}, {"dragao_5", "juramento"}, {"arcano", "cajado_raio_2"}, {"arcano", "livro_magia_4"}, {"guerreiro", "espada_gelo_5"}};
		anima("carga", 0, 190, 0.5, (s, k) -> new Vec3d[]{PALCO.add(0.3, 1.5, -4.2), PALCO.add(0, 1.0, 0)}, null, () -> {
			for (int i = 0; i < g.length; i++) {
				int n = i;
				com.swordmasters.cliente.Figuras.nova(g[i][0], g[i][1], null, PALCO.x + 4 - i * 2, PALCO.y, PALCO.z, 160, (f, t) -> {
					if (n < 2) {
						if (t == 6 || t == 54) com.swordmasters.cliente.GuardaCliente.ver(f.e, com.swordmasters.Guarda.CARREGOU);
						if (t == 34 || t == 82) {
							com.swordmasters.cliente.GuardaCliente.ver(f.e, com.swordmasters.Guarda.SOLTOU);
							f.bate(false);
						}
						if (t == 39) f.acertou();
					} else if (n < 4) {
						if (t % 24 == 10) f.bate(false);
					} else {
						if (t == 1) f.bate(false);
						if (t == 20) com.swordmasters.cliente.GuardaCliente.ver(f.e, com.swordmasters.Guarda.TONTEOU);
						if (t == 76) com.swordmasters.cliente.GuardaCliente.ver(f.e, com.swordmasters.Guarda.ACORDOU);
					}
				});
			}
		});
		filme("z-olho-9", Perspective.FIRST_PERSON, 0, 150, 2 / 3.0, null, p -> {
			hora(p, 5000);
			noCampo(p, "cerejeira", 0, "guerreiro", "juramento", null, GameMode.CREATIVE);
		}, p -> {
			var ataca = MinecraftClient.getInstance().options.attackKey;
			com.swordmasters.Agenda.depois(8, () -> {
				aperta(ataca.getDefaultKey());
				MinecraftClient.getInstance().execute(() -> ataca.setPressed(true));
			});
			com.swordmasters.Agenda.depois(58, () -> MinecraftClient.getInstance().execute(() -> ataca.setPressed(false)));
		});
		for (int k = 0; k < 2; k++) {
			int n = k;
			cena("tela-coliseu-" + k, Perspective.FIRST_PERSON, false, p -> {
				var f = Niveis.de(p);
				f.nivel = n == 0 ? 30 : 90;
				f.fez.removeIf(x -> x.startsWith("col_"));
				if (n == 1) for (var q : com.swordmasters.mundo.Coliseu.TODOS) if (!q.id().equals("final")) f.fez.add("col_" + q.id());
				if (n == 1) f.fez.addAll(List.of("col_guerreiro_1", "col_guerreiro_2", "col_assassino_1"));
				Niveis.salvar(p);
				com.swordmasters.mundo.Coliseu.abrir(p);
			});
		}
		// 8.2.1: o Nether com Visão Noturna, sobre o mar de lava
		for (int k = 0; k < 2; k++) {
			int n = k;
			cena("nether-visao-" + k, Perspective.FIRST_PERSON, false, p -> {
				ServerWorld w = p.getServer().getWorld(net.minecraft.world.World.NETHER);
				Vec3d onde = new Vec3d(0.5, 60, 0.5);
				procura:
				for (int r = 0; r < 14; r++) for (int cx = -r; cx <= r; cx++) for (int cz = -r; cz <= r; cz++) {
					if (Math.max(Math.abs(cx), Math.abs(cz)) != r) continue;
					w.getChunk(cx, cz);
					boolean serve = true;
					for (int dx = 1; dx < 16 && serve; dx += 7) for (int dz = 1; dz < 16 && serve; dz += 7) {
						BlockPos b = new BlockPos(cx * 16 + dx, 31, cz * 16 + dz);
						serve = w.getBlockState(b).isOf(Blocks.LAVA);
						for (int y = 32; y < 66 && serve; y += 3) serve = w.isAir(b.withY(y));
					}
					if (serve) {
						onde = new Vec3d(cx * 16 + 8.5, 54, cz * 16 + 8.5);
						break procura;
					}
				}
				p.removeStatusEffect(net.minecraft.entity.effect.StatusEffects.NIGHT_VISION);
				if (n == 1) p.addStatusEffect(new net.minecraft.entity.effect.StatusEffectInstance(net.minecraft.entity.effect.StatusEffects.NIGHT_VISION, 6000, 0, true, false, true));
				camera(p, w, onde, onde.add(10, -4, 6));
			});
		}
		// 8.2: o painel de quem passou do 200
		String[] abas = {"STATUS", "HABILIDADES", "TALENTOS", "HABILIDADES"};
		for (int k = 0; k < abas.length; k++) {
			int n = k;
			cena("tela-nivel-" + k, Perspective.FIRST_PERSON, false, p -> {
				var f = Niveis.de(p);
				f.classe = "guerreiro";
				f.nivel = n == 3 ? 123456 : n == 2 ? 230 : 1234;
				f.xp = 9000;
				Niveis.salvar(p);
				com.swordmasters.Agenda.depois(8, () -> MinecraftClient.getInstance().execute(() -> com.swordmasters.SwordMasters.abrirPainel.accept(abas[n])));
			});
		}
	}

	private static Vec3d centro;

	/** 8.1: as foices grandes, o aparo com armas do jogo e os blocos novos. */
	private void roteiroFoice() {
		String[][] g = {{"guardiao", "espada_vazio_5"}, {"sanguinario", "ceifa_rubra_4"}, {"dragao_5", "foice_estelar"}};
		for (int j = 0; j < 3; j++) {
			int n = j;
			anima("foice-" + j, 0, 260, 0.5, (s, k) -> new Vec3d[]{PALCO.add(1.4, 1.5, -3.7), PALCO.add(0, 1.15, 0)}, null, () -> com.swordmasters.cliente.Figuras.nova(g[n][0], g[n][1], null, PALCO.x, PALCO.y, PALCO.z + 0.3, 170, (f, t) -> {
				if (t == 16 || t == 28 || t == 40) f.bate(false);
				if (t == 20 || t == 32) f.acertou();
				if (t == 64) com.swordmasters.cliente.GuardaCliente.ver(f.e, com.swordmasters.Guarda.CARREGOU);
				if (t == 88) {
					com.swordmasters.cliente.GuardaCliente.ver(f.e, com.swordmasters.Guarda.SOLTOU);
					f.bate(false);
				}
				if (t == 108) com.swordmasters.cliente.GuardaCliente.ver(f.e, com.swordmasters.Guarda.ERGUEU);
				if (t == 116) com.swordmasters.cliente.GuardaCliente.ver(f.e, com.swordmasters.Guarda.APAROU);
				if (t == 126) com.swordmasters.cliente.GuardaCliente.ver(f.e, com.swordmasters.Guarda.BAIXOU);
			}));
		}
		anima("foice-corre", 0, 130, 2 / 3.0, (s, k) -> {
			double x = s * 20 < 8 ? 0 : Math.min(11, (s * 20 - 8) * 0.26);
			return new Vec3d[]{PALCO.add(-7 + x, 1.5, -4.4), PALCO.add(-7 + x, 1.0, 0)};
		}, null, () -> {
			for (int i = 0; i < 2; i++) com.swordmasters.cliente.Figuras.nova(g[i][0], g[i][1], null, PALCO.x - 8 + i * 2.4, PALCO.y, PALCO.z, -90, (f, t) -> {
				if (t == 1) f.bate(false);
				f.e.setSprinting(t >= 8 && t < 50);
				f.x += t >= 8 && t < 50 ? 0.26 : 0;
				if (t == 38) f.bate(false);
			});
		});
		anima("lamina-jogo", 0, 120, 0.5, (s, k) -> new Vec3d[]{PALCO.add(0.4, 1.4, -3.6), PALCO.add(0, 1.0, 0)}, null, () -> {
			String[] a = {"minecraft:iron_sword", "minecraft:diamond_axe", "minecraft:netherite_sword", "minecraft:trident"};
			for (int i = 0; i < a.length; i++) {
				com.swordmasters.cliente.Figuras.nova(i % 2 == 0 ? null : "guerreiro", a[i], null, PALCO.x + 3 - i * 2, PALCO.y, PALCO.z, 160, (f, t) -> {
					if (t == 10) com.swordmasters.cliente.GuardaCliente.ver(f.e, com.swordmasters.Guarda.ERGUEU);
					if (t == 24) com.swordmasters.cliente.GuardaCliente.ver(f.e, com.swordmasters.Guarda.SEGUROU);
					if (t == 36) com.swordmasters.cliente.GuardaCliente.ver(f.e, com.swordmasters.Guarda.APAROU);
					if (t == 50) com.swordmasters.cliente.GuardaCliente.ver(f.e, com.swordmasters.Guarda.BAIXOU);
				});
			}
		});
		// pelos olhos: a foice, e depois a espada de ferro aparando um zumbi de verdade
		filme("z-olho-foice", Perspective.FIRST_PERSON, 0, 190, 2 / 3.0, null, p -> {
			hora(p, 5000);
			noCampo(p, "cerejeira", 0, "guardiao", "espada_vazio_5", null, GameMode.CREATIVE);
		}, p -> {
			for (int t : new int[]{8, 20, 32, 74}) com.swordmasters.Agenda.depois(t, () -> aperta(MinecraftClient.getInstance().options.attackKey.getDefaultKey()));
			var o = MinecraftClient.getInstance().options;
			com.swordmasters.Agenda.depois(46, () -> MinecraftClient.getInstance().execute(() -> {
				o.sprintKey.setPressed(true);
				o.forwardKey.setPressed(true);
			}));
			com.swordmasters.Agenda.depois(82, () -> MinecraftClient.getInstance().execute(() -> {
				o.sprintKey.setPressed(false);
				o.forwardKey.setPressed(false);
			}));
			com.swordmasters.Agenda.depois(92, () -> MinecraftClient.getInstance().execute(() -> com.swordmasters.cliente.SwordMastersCliente.APARAR.setPressed(true)));
			com.swordmasters.Agenda.depois(116, () -> MinecraftClient.getInstance().execute(() -> com.swordmasters.cliente.SwordMastersCliente.APARAR.setPressed(false)));
		});
		filme("z-olho-aparo", Perspective.FIRST_PERSON, 0, 150, 2 / 3.0, null, p -> {
			hora(p, 5000);
			noCampo(p, "cerejeira", 0, "guerreiro", "espada_luz_5", null, GameMode.SURVIVAL);
			p.setStackInHand(net.minecraft.util.Hand.MAIN_HAND, new ItemStack(net.minecraft.item.Items.IRON_SWORD));
			p.setPitch(6);
			var z = net.minecraft.entity.EntityType.HUSK.create(p.getServerWorld());
			Vec3d q = p.getPos().add(Vec3d.fromPolar(0, p.getYaw()).multiply(2.1));
			z.refreshPositionAndAngles(q.x, q.y, q.z, p.getYaw() + 180, 0);
			z.setAiDisabled(true);
			z.addCommandTag("ensaio");
			p.getServerWorld().spawnEntity(z);
			husk = z;
		}, p -> {
			p.setInvulnerable(false);
			for (int k = 0; k < 2; k++) {
				int t0 = 12 + k * 46;
				com.swordmasters.Agenda.depois(t0, () -> MinecraftClient.getInstance().execute(() -> com.swordmasters.cliente.SwordMastersCliente.APARAR.setPressed(true)));
				com.swordmasters.Agenda.depois(t0 + 4, () -> {
					husk.swingHand(net.minecraft.util.Hand.MAIN_HAND);
					p.timeUntilRegen = 0;
					p.damage(p.getDamageSources().mobAttack(husk), 3);
				});
				com.swordmasters.Agenda.depois(t0 + 14, () -> MinecraftClient.getInstance().execute(() -> com.swordmasters.cliente.SwordMastersCliente.APARAR.setPressed(false)));
				com.swordmasters.Agenda.depois(t0 + 20, () -> aperta(MinecraftClient.getInstance().options.attackKey.getDefaultKey()));
			}
			com.swordmasters.Agenda.depois(110, () -> husk.discard());
		});
		// o mostruário dos blocos: paredes inteiras, para ver a repetição
		String[][] parede = {{"tijolos_aco", "tijolos_marmore", "tijolos_umbra", "tijolos_farao", "tijolos_fornalha"}, {"tijolos_glacial", "tijolos_jade", "tijolos_ferrugem", "tijolos_carmim", "tijolos_partidos"},
				{"entalhado_aco", "placa_marmore", "entalhado_umbra", "entalhado_farao", "entalhado_fornalha", "entalhado_glacial", "entalhado_jade", "placa_ferrugem", "entalhado_carmim", "rocha_entalhada"},
				{"cristal_fogo", "cristal_agua", "cristal_raio", "cristal_sombra", "cristal_vazio", "cristal_sangue", "cristal_luz", "cristal_veneno", "cristal_caos", "meteorito"},
				{"tabuas_prata", "tronco_prata", "tabuas_rubro", "tronco_rubro", "telhas_azul", "telhas_rubra", "telhas_dourada", "grama_prata", "grama_rubra", "ouro_velho"}};
		for (int k = 0; k < parede.length; k++) {
			String[] b = parede[k];
			cena("blocos-" + k, Perspective.FIRST_PERSON, false, p -> {
				hora(p, 4000);
				ServerWorld w = p.getServer().getOverworld();
				BlockPos c = BlockPos.ofFloored(PALCO);
				for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) w.getChunk((c.getX() >> 4) + x, (c.getZ() >> 4) + z);
				caixa(w, c.add(-15, 0, -8), c.add(15, 12, 14), Blocks.AIR.getDefaultState());
				caixa(w, c.add(-15, -3, -8), c.add(15, -1, 14), Blocks.GRASS_BLOCK.getDefaultState());
				int larga = 3;
				for (int x = 0; x < 15 / larga * larga; x++) for (int y = 0; y < 6; y++) {
					var q = Registries.BLOCK.get(SwordMasters.id(b[Math.min(b.length - 1, b.length > 5 ? y / 3 * 5 + x / 3 : x / 3)]));
					w.setBlockState(c.add(7 - x, y, 2), q.getDefaultState(), 2 | 16);
				}
				camera(p, w, PALCO.add(0, 2.9, -5.4), PALCO.add(0, 2.9, 2));
			});
		}
	}

	private static net.minecraft.entity.mob.HuskEntity husk;

	private void roteiroMovimento() {
		roteiroColiseu();
		roteiroFoice();
		String[][] q = {{null, null}, {"dragao_5", "espada_dragao_5"}, {"guerreiro", "espada_agua_5"}, {"guerreiro", "espada_astral_5"}};
		// andar, parar, correr, frear: a câmera vai junto
		anima("anda", 0, 200, 2 / 3.0, (s, k) -> {
			double t = s * 20, x = t < 12 ? 0 : t < 45 ? (t - 12) * 0.216 : t < 66 ? 7.1 : t < 106 ? 7.1 + (t - 66) * 0.28 : 18.3;
			return new Vec3d[]{PALCO.add(-9 + x * 0.93 + 0.4, 1.2, -3.5), PALCO.add(-9 + x * 0.93 + 0.4, 0.95, 0)};
		}, w -> {
			for (int i = 0; i < 4; i++) w.getChunk((BlockPos.ofFloored(PALCO).getX() >> 4) + i, BlockPos.ofFloored(PALCO).getZ() >> 4);
			caixa(w, BlockPos.ofFloored(PALCO).add(-15, -1, -3), BlockPos.ofFloored(PALCO).add(22, -1, 8), Blocks.GRASS_BLOCK.getDefaultState());
		}, () -> {
			for (int i = 0; i < 4; i++) {
				double x0 = PALCO.x - 12.4 + i * 2.2;
				com.swordmasters.cliente.Figuras.nova(q[i][0], q[i][1], null, x0, PALCO.y, PALCO.z, -90, (f, t) -> {
					if (t == 1) f.bate(false);
					f.e.setSprinting(t >= 66 && t < 106);
					f.x += t >= 12 && t < 45 ? 0.216 : t >= 66 && t < 106 ? 0.28 : 0;
					if (x0 < PALCO.x - 12 && (t > 24 && t < 45 || t > 78 && t < 106)) System.out.println("CENA pe " + t + " " + java.util.Arrays.toString(com.swordmasters.cliente.Corpo.pes(f.e)));
				});
			}
		});
		// a sequência de golpes com a parada do acerto, a investida e o golpe do alto
		String[][] g = {{"guerreiro", "espada_agua_5"}, {"dragao_5", "espada_luz_5"}, {null, "espada_astral_5"}};
		for (int j = 0; j < 3; j++) {
			int n = j;
			anima("luta-" + j, 0, 220, 0.5, (s, k) -> new Vec3d[]{PALCO.add(1.5, 1.3, -2.5), PALCO.add(0.1, 1.05, 0)}, null, () -> com.swordmasters.cliente.Figuras.nova(g[n][0], g[n][1], null, PALCO.x, PALCO.y, PALCO.z + 0.3, -120, (f, t) -> {
				int u = t < 44 ? t : -1;
				if (u >= 0 && u % 12 == 4) f.bate(false);
				if (u >= 0 && u % 12 == 8) f.acertou();
				// investida: recua, corre e bate
				if (t == 48) {
					f.x = PALCO.x - 2.6;
					f.z = PALCO.z + 1.8;
				}
				boolean corre = t >= 52 && t < 62;
				f.e.setSprinting(corre || t == 62);
				if (corre) {
					f.x += 0.24;
					f.z -= 0.14;
				}
				if (t == 61) f.bate(false);
				if (t == 65) f.acertou();
				// do alto
				double h = 0, v = 0.42;
				for (int i = 0; i < t - 80; i++) {
					h += v;
					v = (v - 0.08) * 0.98;
				}
				f.chao = t <= 80 || h <= 0;
				f.y = PALCO.y + (t <= 80 ? 0 : Math.max(0, h));
				if (t == 86) f.bate(false);
			}));
		}
		// 9.3: a câmera dá a volta bem perto: o que for imagem colada aparece
		String[] perto = {"FOGO espinhos", "GELO espinhos", "AGUA espinhos", "DRAGAO pilar", "FOGO meteoro", "RAIO cupula", "SOMBRA giro", "TERRA rachadura"};
		anima("perto", 0, 420, 2 / 3.0, (s, k) -> {
			double a = s * 1.5, r = 4.3;
			return new Vec3d[]{PALCO.add(Math.sin(a) * r, 1.5 + 0.8 * Math.sin(s * 0.7), 1.5 - Math.cos(a) * r), PALCO.add(0, 0.8, 1.5)};
		}, null, () -> com.swordmasters.cliente.Figuras.nova(null, null, null, PALCO.x, PALCO.y - 30, PALCO.z, 0, (f, t) -> {
			int n = t / 34;
			if (n >= perto.length || t % 34 != 0) return;
			String[] x = perto[n].split(" ");
			com.swordmasters.cliente.Figuras.golpe("zona", x[1], com.swordmasters.Elemento.valueOf(x[0]), PALCO.add(0, 0, 1.5), Vec3d.ZERO, 1.7f, x[1].equals("meteoro") ? 18 : 10, 14, 0);
		}));
		// 9.3: as espadas que caem do céu são as do mod
		anima("espadas", 0, 390, 2 / 3.0, (s, k) -> {
			double a = 0.5 * Math.sin(s * 0.5), r = 9.5;
			return new Vec3d[]{PALCO.add(Math.sin(a) * r, 2.4, 1.5 - Math.cos(a) * r), PALCO.add(0, 2.1, 1.5)};
		}, null, () -> com.swordmasters.cliente.Figuras.nova(null, null, null, PALCO.x, PALCO.y - 30, PALCO.z, 0, (f, t) -> {
			int n = t / 5, vez = n / 11, i = n % 11;
			if (t % 5 != 0 || i >= 5) return;
			String[] x = "FOGO GELO LUZ TERRA SANGUE AGUA SUPREMO RAIO CAOS VENTO DRAGAO SOMBRA VAZIO VENENO WITHER".split(" ");
			if (vez < 3) com.swordmasters.cliente.Figuras.golpe("zona", "espada", com.swordmasters.Elemento.valueOf(x[vez * 5 + i]), PALCO.add(6 - i * 3, 0, 1.5 + (i % 2) * 2), Vec3d.ZERO, 1.8f, 20, 14, 0);
			else if (vez == 3 && i == 0) for (int j = 0; j < 3; j++) com.swordmasters.cliente.Figuras.golpe("abrigo", "", com.swordmasters.Elemento.valueOf(x[new int[]{0, 9, 4}[j]]), PALCO.add(6 - j * 6, 0, 5), Vec3d.ZERO, 3, 18, 60, 0);
		}));
		// 9.3: os golpes de perto dos bichos, de frente e devagar
		String[][] deFrente = {{"lobo_gelo", "caranguejo"}, {"cao_infernal", "cavaleiro_fogo"}, {"basilisco", "viuva"}, {"planta", "carrasco"}};
		for (int j = 0; j < deFrente.length; j++) {
			String[] par = deFrente[j];
			filme("z-bate-" + j, Perspective.FIRST_PERSON, 0, 130, 1 / 3.0, (s, k) -> new Vec3d[]{PALCO.add(2.6 - 5.2 * k, 1.5, -4.2), PALCO.add(0, 0.9, 0)}, p -> {
				hora(p, 4000);
				ServerWorld w = p.getServer().getOverworld();
				BlockPos c = BlockPos.ofFloored(PALCO);
				for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) w.getChunk((c.getX() >> 4) + x, (c.getZ() >> 4) + z);
				caixa(w, c.add(-15, 0, -9), c.add(15, 12, 14), Blocks.AIR.getDefaultState());
				caixa(w, c.add(-15, -3, -9), c.add(15, -1, 14), Blocks.GRASS_BLOCK.getDefaultState());
				base = PALCO;
				camera(p, w, PALCO.add(2.6, 1.5, -4.2), PALCO);
				for (int i = 0; i < 2; i++) ator(w, par[i], PALCO.add(1.6 - i * 3.2, 0, 0.4), 180);
			}, p -> com.swordmasters.Agenda.repetir(40, 1, i -> {
				for (Monstro m : ATORES) {
					if (i == 0) m.setAttacking(true);
					if (i == 2 || i == 22) AjudaChefe.animar(m, "prepara");
					if (i == 2 + Monstro.aviso(m.especie) || i == 22 + Monstro.aviso(m.especie)) m.swingHand(net.minecraft.util.Hand.MAIN_HAND);
				}
			}));
		}
		// 9.3: um elemento atrás do outro
		com.swordmasters.Elemento[] ordem = {com.swordmasters.Elemento.FOGO, com.swordmasters.Elemento.GELO, com.swordmasters.Elemento.RAIO, com.swordmasters.Elemento.AGUA, com.swordmasters.Elemento.TERRA, com.swordmasters.Elemento.VENENO, com.swordmasters.Elemento.VENTO, com.swordmasters.Elemento.SOMBRA, com.swordmasters.Elemento.SANGUE, com.swordmasters.Elemento.DRAGAO};
		anima("golpes", 0, 400, 2 / 3.0, (s, k) -> new Vec3d[]{PALCO.add(1.4 - 2.8 * k, 3.1, -5.4), PALCO.add(0.4 - 0.8 * k, 1.1, 0.8)}, null, () -> com.swordmasters.cliente.Figuras.nova(null, null, null, PALCO.x, PALCO.y - 30, PALCO.z, 0, (f, t) -> {
			int n = t / 26;
			if (n >= ordem.length) return;
			Vec3d z = Vec3d.ZERO, c = PALCO.add(0, 0, 1.4);
			if (t % 26 == 0) com.swordmasters.cliente.Figuras.golpe("zona", "espinhos", ordem[n], c.add(3.5, 0, 0), z, 1.6f, 10, 14, 0);
			if (t % 26 == 3) com.swordmasters.cliente.Figuras.golpe("zona", n % 2 == 0 ? "pilar" : "queda", ordem[n], c, n % 2 == 0 ? z : c, 1.4f, 10, 14, 0);
			if (t % 26 == 6) com.swordmasters.cliente.Figuras.golpe("zona", n % 3 == 0 ? "cupula" : n % 3 == 1 ? "espada" : "giro", ordem[n], c.add(-3.5, 0, 0), z, 1.6f, 10, 14, 0);
		}));
		// virar parado, cair de muito alto, escada, nadar em pé e voar
		anima("resto", 0, 210, 2 / 3.0, (s, k) -> new Vec3d[]{PALCO.add(0, 1.9, -7.4), PALCO.add(0, 1.35, 0)}, w -> {
			BlockPos c = BlockPos.ofFloored(PALCO);
			caixa(w, c.add(-2, 0, 1), c.add(-2, 9, 1), Blocks.STONE_BRICKS.getDefaultState());
			caixa(w, c.add(-2, 0, 0), c.add(-2, 9, 0), Blocks.LADDER.getDefaultState());
			caixa(w, c.add(-6, 0, -1), c.add(-4, 1, 1), Blocks.GLASS.getDefaultState());
			caixa(w, c.add(-5, 0, 0), c.add(-5, 1, 0), Blocks.WATER.getDefaultState());
		}, () -> {
			com.swordmasters.cliente.Figuras.nova("guerreiro", "espada_dragao_5", null, PALCO.x + 5, PALCO.y, PALCO.z, 180, (f, t) -> {
				if (t == 1) f.bate(false);
				if (t > 30 && t < 110) f.olha = f.corpo = 180 + 70 * (float) Math.sin((t - 30) * 0.07);
			});
			com.swordmasters.cliente.Figuras.nova(null, null, null, PALCO.x + 2.6, PALCO.y + 12, PALCO.z, 215, (f, t) -> {
				double h = 12, v = 0;
				for (int i = 0; i < t - 12; i++) {
					v = (v - 0.08) * 0.98;
					h += v;
				}
				f.chao = h <= 0;
				f.y = PALCO.y + Math.max(0, h);
				if (t > 30 && t < 56) System.out.println("CENA pouso " + t + " " + h + " " + java.util.Arrays.toString(com.swordmasters.cliente.Corpo.estado(f.e)));
			});
			com.swordmasters.cliente.Figuras.nova("guerreiro", null, null, PALCO.x + 0.3, PALCO.y, PALCO.z, 180, (f, t) -> {});
			com.swordmasters.cliente.Figuras.nova(null, null, null, PALCO.x - 2, PALCO.y, PALCO.z - 0.1, 0, (f, t) -> {
				f.chao = false;
				f.y = PALCO.y + 0.2 + (t < 70 ? t : 140 - t) * 0.09;
			});
			com.swordmasters.cliente.Figuras.nova(null, "espada_fogo_5", null, PALCO.x - 5, PALCO.y + 0.25, PALCO.z, 180, (f, t) -> {
				f.chao = false;
				f.y = PALCO.y + 0.35 + 0.1 * Math.sin(t * 0.12);
			});
		});
		anima("voa", 0, 120, 2 / 3.0, (s, k) -> new Vec3d[]{PALCO.add(-7 + s * 7.2, 4.6, -4.4), PALCO.add(-7 + s * 7.2, 3.9, 0)}, null, () -> {
			for (int i = 0; i < 3; i++) {
				int n = i;
				com.swordmasters.cliente.Figuras.nova(i == 1 ? "dragao_5" : i == 2 ? "guerreiro" : null, i == 0 ? null : i == 1 ? "espada_dragao_5" : "adaga_fogo_2", i == 2 ? "adaga_agua_2" : null, PALCO.x - 7 - i * 1.4, PALCO.y + 4.6 - i, PALCO.z, -90, (f, t) -> {
					f.e.startFallFlying();
					f.chao = false;
					f.x += 0.36;
					f.y = PALCO.y + 4.6 - n + 0.25 * Math.sin(t * 0.2);
				});
			}
		});
		// as armas de classe com o corpo inteiro, uma de cada vez de perto
		String[][] cl = {{"assassino", "adaga_fogo_2", "adaga_agua_2"}, {"assassino", "adaga_veneno_2", null}, {"guardiao", "martelo_terra_2", null}, {"guardiao", "maca_sagrada_4", null}, {"sanguinario", "ceifa_rubra_4", null}, {"guerreiro", "lua_errante", null}};
		anima("classe", 0, 170, 0.5, (s, k) -> new Vec3d[]{PALCO.add(0.2, 1.5, -4.3), PALCO.add(0, 0.95, 0)}, null, () -> {
			for (int i = 0; i < cl.length; i++) {
				int n = i;
				com.swordmasters.cliente.Figuras.nova(cl[i][0], cl[i][1], cl[i][2], PALCO.x + 5 - i * 2, PALCO.y, PALCO.z, 160, (f, t) -> {
					if (t % 14 == 6) f.bate(false);
					if (n == 0 && t % 14 == 10) f.bate(true);
				});
			}
		});
		// guarda, golpe segurado e aparo
		anima("guarda", 0, 130, 0.5, (s, k) -> new Vec3d[]{PALCO.add(0.4, 1.4, -3.6), PALCO.add(0, 1.0, 0)}, null, () -> {
			String[][] a = {{"guerreiro", "espada_agua_5", null}, {null, "espada_luz_5", null}, {"dragao_5", "espada_astral_5", null}, {"assassino", "adaga_fogo_2", "adaga_agua_2"}};
			for (int i = 0; i < a.length; i++) com.swordmasters.cliente.Figuras.nova(a[i][0], a[i][1], a[i][2], PALCO.x + 3 - i * 2, PALCO.y, PALCO.z, 160, (f, t) -> {
				if (t == 1) f.bate(false);
				if (t == 14) com.swordmasters.cliente.GuardaCliente.ver(f.e, com.swordmasters.Guarda.ERGUEU);
				if (t == 24) com.swordmasters.cliente.GuardaCliente.ver(f.e, com.swordmasters.Guarda.SEGUROU);
				if (t == 38) com.swordmasters.cliente.GuardaCliente.ver(f.e, com.swordmasters.Guarda.APAROU);
				if (t == 54) com.swordmasters.cliente.GuardaCliente.ver(f.e, com.swordmasters.Guarda.BAIXOU);
			});
		});
		// pelos olhos de quem joga: golpes, corrida, investida e guarda
		String[][] eu = {{"guerreiro", "espada_fogo_5", null}, {"dragao_5", "espada_luz_5", null}, {"assassino", "adaga_fogo_2", "adaga_agua_2"}, {"guardiao", "martelo_terra_2", null}};
		for (int j = 0; j < eu.length; j++) {
			String[] q2 = eu[j];
			filme("z-olho-" + j, Perspective.FIRST_PERSON, 0, 190, 2 / 3.0, null, p -> {
				hora(p, 5000);
				noCampo(p, "cerejeira", 0, q2[0], q2[1], q2[2], GameMode.CREATIVE);
			}, p -> {
				for (int t : new int[]{8, 20, 32, 74}) com.swordmasters.Agenda.depois(t, () -> aperta(MinecraftClient.getInstance().options.attackKey.getDefaultKey()));
				com.swordmasters.Agenda.depois(46, () -> MinecraftClient.getInstance().execute(() -> {
					MinecraftClient.getInstance().options.sprintKey.setPressed(true);
					MinecraftClient.getInstance().options.forwardKey.setPressed(true);
				}));
				com.swordmasters.Agenda.depois(82, () -> MinecraftClient.getInstance().execute(() -> {
					MinecraftClient.getInstance().options.sprintKey.setPressed(false);
					MinecraftClient.getInstance().options.forwardKey.setPressed(false);
				}));
				com.swordmasters.Agenda.depois(92, () -> MinecraftClient.getInstance().execute(() -> com.swordmasters.cliente.SwordMastersCliente.APARAR.setPressed(true)));
				com.swordmasters.Agenda.depois(116, () -> MinecraftClient.getInstance().execute(() -> com.swordmasters.cliente.SwordMastersCliente.APARAR.setPressed(false)));
			});
		}
		// as lâminas de perto, girando devagar para o reflexo correr
		anima("laminas", 0, 150, 2 / 3.0, (s, k) -> new Vec3d[]{PALCO.add(3.0 - 6 * k, 1.5, -2.5), PALCO.add(3.0 - 6 * k, 1.12, 0)}, null, () -> {
			String[] a = {"espada_fogo_5", "espada_luz_5", "espada_gelo_5", "espada_supremo_5", "espada_raio_5"};
			for (int i = 0; i < a.length; i++) com.swordmasters.cliente.Figuras.nova(i % 2 == 0 ? "guerreiro" : null, a[i], null, PALCO.x + 3.4 - i * 1.7, PALCO.y, PALCO.z, 160, (f, t) -> {
				if (t % 46 == 1) f.bate(false);
			});
		});
	}

	private void roteiroFilmes() {
		var olho = Perspective.FIRST_PERSON;
		var fora = Perspective.THIRD_PERSON_BACK;
		roteiroMovimento();
		// a: o herói
		filme("a-tita", fora, 6, 165, 2 / 3.0, (s, k) -> vai(k, new Vec3d(3.4, 0.9, 7.4), new Vec3d(-1.2, 2.2, 5.4), new Vec3d(-0.4, 5.5, -10), new Vec3d(0, 8.5, -12)), p -> {
			titaNaArena(p);
			base = new Vec3d(9000.5, 41, 6010.5);
			p.changeGameMode(GameMode.CREATIVE);
			p.setInvulnerable(true);
			vestir(p, "dragao_5", "espada_vazio_5", null);
			p.getAbilities().flying = false;
			p.sendAbilitiesUpdate();
			p.teleport(p.getServer().getWorld(com.swordmasters.mundo.Masmorra.MUNDO), base.x, base.y, base.z, 180, -10);
			com.swordmasters.Agenda.depois(100, () -> MinecraftClient.getInstance().execute(() -> {
				com.swordmasters.cliente.Figuras.nova("guerreiro", "espada_fogo_5", null, base.x - 3, 41, base.z + 0.8, 176, (f, t) -> {});
				com.swordmasters.cliente.Figuras.nova("arqueira", "vendaval_4", null, base.x + 2.9, 41, base.z + 1.1, -176, (f, t) -> {});
			}));
		}, p -> {
			var b = boneco(p, 0.5);
			b.setPosition(9003.5, 41, 5998.5);
			AjudaChefe.soltar(ATORES.get(0), b, false, 1);
			com.swordmasters.Agenda.depois(62, () -> AjudaChefe.soltar(ATORES.get(0), b, false, 0));
		});
		for (int v = 0; v < 2; v++) {
			boolean noite = v == 1;
			filme("a-luta-" + v, fora, 0, 200, 2 / 3.0, (s, k) -> {
				var e = MinecraftClient.getInstance().player;
				Vec3d m = e == null ? base : base.lerp(e.getLerpedPos((float) Filme.resto()), 0.85);
				double a = Math.toRadians(noite ? 215 - 75 * k : 130 + 70 * k), r = 4.6 - 0.7 * k;
				return new Vec3d[]{m.add(Math.sin(a) * r, 1.5 + 0.5 * k, Math.cos(a) * r), m.add(0, 1.15, 0.5)};
			}, p -> {
				hora(p, noite ? 13300 : 5000);
				noCampo(p, noite ? "savana" : "planicie", 0, noite ? "vazio_5" : "guerreiro", noite ? "espada_astral_5" : "espada_fogo_5", null, GameMode.SURVIVAL);
				String[] q = noite ? new String[]{"armadura_vazia", "forjado", "lamina_viva", "armadura_vazia"} : new String[]{"enferrujado", "samurai", "enferrujado", "samurai"};
				for (int i = 0; i < 4; i++) inimigo(p, q[i], base.add((i - 1.5) * 2.1, 0, 5.2 + i % 2 * 2.4), false);
			}, p -> {
				for (Monstro m : ATORES) {
					m.setAiDisabled(false);
					m.setTarget(p);
				}
				aperta(com.swordmasters.cliente.SwordMastersCliente.MIRAR.getDefaultKey());
				com.swordmasters.Agenda.repetir(13, 9, i -> aperta(MinecraftClient.getInstance().options.attackKey.getDefaultKey()));
				com.swordmasters.Agenda.repetir(5, 24, i -> {
					if (i > 0) p.getServer().execute(() -> {
						com.swordmasters.Mana.somar(p, 999);
						if (p.getMainHandStack().getItem() instanceof com.swordmasters.EspadaItem x && i == 3) x.poder(p.getWorld(), p, false);
					});
				});
			});
		}
		filme("a-katana", fora, 0, 100, 2 / 3.0, (s, k) -> volta(38 - 62 * k, 3.1 - 0.5 * k, 1.0 + 0.4 * k, 1.05), p -> {
			hora(p, 5000);
			noCampo(p, "cerejeira", 0, "guerreiro", "espada_agua_5", null, GameMode.CREATIVE);
		}, p -> com.swordmasters.Agenda.repetir(60, 1, i -> {
			if (i == 6 || i == 18 || i == 30 || i == 44) p.swingHand(net.minecraft.util.Hand.MAIN_HAND, true);
		}));
		filme("a-lua", fora, 0, 100, 2 / 3.0, (s, k) -> vai(k, new Vec3d(-2.6, 1.7, -3.2), new Vec3d(-4.6, 2.3, -1.4), new Vec3d(0.6, 1.1, 6), new Vec3d(0.4, 1.2, 4)), p -> {
			hora(p, 5000);
			noCampo(p, "planicie", 0, "guerreiro", "lua_errante", null, GameMode.SURVIVAL);
			for (int i = 0; i < 5; i++) inimigo(p, i % 2 == 0 ? "enferrujado" : "samurai", base.add(i % 2 == 0 ? -0.15 : 0.2, 0, 4.5 + i * 2.2), false);
		}, p -> com.swordmasters.Agenda.depois(8, () -> p.getMainHandStack().use(p.getWorld(), p, net.minecraft.util.Hand.MAIN_HAND)));
		// b: o poder das classes
		String[][] poder = {{"armeiro", "invocador", "cerejeira", "5000"}, {"elementalista", "arcano", "savana", "13300"}, {"paladino", "guardiao", "planicie", "5000"}, {"hemomante", "sanguinario", "savana", "13500"}, {"atiradora", "arqueira", "cerejeira", "5000"}};
		for (String[] q : poder) filme("b-" + q[0], fora, 0, 115, 2 / 3.0, (s, k) -> vai(k, new Vec3d(4.6, 1.5, -3.6), new Vec3d(3.2, 2.6, -5), new Vec3d(-0.2, 1.4, 3.4), new Vec3d(0, 1.6, 4)), p -> {
			hora(p, Integer.parseInt(q[3]));
			noCampo(p, q[2], 0, q[1], com.swordmasters.classe.Magia.arma(q[1]).replace("_1", "_4"), null, GameMode.CREATIVE);
			p.teleport(p.getServerWorld(), base.x, base.y, base.z, 0, 14);
			vocacionar(p, com.swordmasters.classe.Vocacao.LISTA.stream().filter(x -> x.id().equals(q[0])).findFirst().orElseThrow());
			com.swordmasters.Mana.somar(p, 9999);
			for (int i = 0; i < 6; i++) inimigo(p, i % 2 == 0 ? "enferrujado" : "samurai", base.add((i % 3 - 1) * 2.3, 0, 5 + i / 3 * 2.3), false).setHealth(400);
		}, p -> com.swordmasters.Agenda.depois(4, () -> com.swordmasters.classe.Habilidades.usarNa(p, com.swordmasters.classe.Classes.TECLA[3])));
		// c: os chefes; a câmera avança e escorrega para o lado
		Object[][] chefes = {{"soberano", "soberano_2", false, 4, 0, 24, 90}, {"devorador", "devorador", false, 0, 0, 22, 84}, {"colosso", "colosso", true, 0, 0, 6, 84}, {"forjador", "forjador", false, 4, 0, 20, 96}, {"tita_areia", "guarda_tempestade", true, 0, 13400, 8, 80},
				{"rei_partido", "rei_partido", true, 4, 0, 10, 84}, {"senhor_brasas", "senhor_brasas", false, 0, 0, 10, 80}, {"hidra", "hidra", true, 0, 3500, 6, 80}, {"mestre", "mestre", false, 2, 3500, 4, 66}, {"mestre", "guarda_lua", false, 3, 17500, 10, 70}};
		for (int j = 0; j < chefes.length; j++) {
			Object[] q = chefes[j];
			double lado = j % 2 == 0 ? 1 : -1;
			filme("c-" + q[1], olho, (int) q[5], (int) q[6], 2 / 3.0, (s, k) -> {
				Vec3d v = mira.subtract(base), l = new Vec3d(-v.z, 0, v.x).multiply(lado * 0.2);
				return new Vec3d[]{base.add(v.multiply(-0.06 + 0.24 * k)).add(l.multiply(k * 2 - 1)).add(0, -0.25 + 0.4 * k, 0), mira.add(0, 0.3 * k, 0)};
			}, p -> {
				hora(p, (int) q[4]);
				longe = 1.35;
				chefe(p, (String) q[0], (String) q[1], 0);
				longe = 1;
				base = p.getPos().add(0, 1.62, 0);
				Monstro m = ATORES.get(0);
				mira = m.getPos().add(0, m.getHeight() * 0.52, 0);
			}, p -> AjudaChefe.soltar(ATORES.get(0), boneco(p, 0.48), (boolean) q[2], (int) q[3]));
		}
		// d: o mundo
		for (String e : new String[]{"cerejeira", "deserto"}) filme("d-vila-" + e, olho, 0, 100, 2 / 3.0, (s, k) -> {
			Vec3d v = mira.subtract(base);
			return new Vec3d[]{base.add(v.multiply(0.3 * k)).add(new Vec3d(-v.z, 0, v.x).multiply(0.22 * k)).add(0, -1.5 * k, 0), mira};
		}, p -> {
			hora(p, e.equals("deserto") ? 12300 : 5000);
			vila(p, e, 34, 20, -36);
			base = p.getPos().add(0, 1.62, 0);
			BlockPos c = praca(p, e);
			mira = Vec3d.ofCenter(c).add(0, 4, 0);
		}, p -> {});
		for (String b : com.swordmasters.mundo.Reino.BIOMAS) filme("d-reino-" + b, olho, 0, 100, 2 / 3.0, (s, k) -> {
			Vec3d v = mira.subtract(base).normalize();
			return new Vec3d[]{base.add(v.x * 7 * k, 1.5 * k, v.z * 7 * k), mira.add(v.x * 7 * k, 1.5 * k, v.z * 7 * k)};
		}, p -> {
			paisagem(p, b, 1);
			base = p.getPos().add(0, 1.62, 0);
			mira = base.add(p.getRotationVector().multiply(20));
		}, p -> {});
		filme("d-forte", olho, 0, 150, 6, (s, k) -> volta(205 - 65 * k, 44 - 4 * k, 24 - 3 * k, 4), p -> {
			hora(p, 4200);
			base = new Vec3d(5000.5, 150, 5000.5);
			fortaleza(p, 0).vitorias = 99;
			p.getAbilities().flying = true;
			p.sendAbilitiesUpdate();
			p.teleport(p.getServer().getOverworld(), 5000.5, 163, 4980.5, 0, 20);
		}, p -> com.swordmasters.Agenda.repetir(200, 5, i -> {
			var f = com.swordmasters.mundo.Fortaleza.da(p);
			if (f == null) f = com.swordmasters.mundo.Fortaleza.em(p.getServerWorld(), new BlockPos(5000, 150, 5000));
			if (f == null || f.nivel >= 4 || com.swordmasters.mundo.Fortaleza.emObra(f)) return;
			com.swordmasters.mundo.Fortaleza.agir(p, com.swordmasters.mundo.Fortaleza.ERGUER, 0);
		}));
		filme("d-meteoro", fora, 0, 135, 2 / 3.0, (s, k) -> vai(k, new Vec3d(-1.6, 0.8, -4.4), new Vec3d(1.2, 1.3, -3.8), new Vec3d(0, 4.6, 8), new Vec3d(0, 2.4, 8)), p -> {
			ServerWorld w = p.getServer().getOverworld();
			if (!com.swordmasters.mundo.LuaDeSangue.desligada(p.getServer())) com.swordmasters.mundo.LuaDeSangue.trocar(p.getServer());
			hora(p, 15000);
			noCampo(p, "planicie", 0, "assassino", "adaga_fogo_2", "adaga_vazio_2", GameMode.CREATIVE);
			p.setPitch(-20);
			if (com.swordmasters.mundo.Eventos.atual() != null) com.swordmasters.mundo.Eventos.acabar(w, false);
			com.swordmasters.mundo.Eventos.comecar(w, com.swordmasters.mundo.Eventos.Tipo.METEOROS, p);
		}, p -> {
			ServerWorld w = p.getServerWorld();
			BlockPos c = BlockPos.ofFloored(base);
			int[][] onde = {{0, 4, 14}, {14, -8, 17}, {26, 9, 18}, {40, -2, 11}, {52, 6, 16}};
			for (int[] o : onde) com.swordmasters.Agenda.depois(1 + o[0], () -> com.swordmasters.mundo.Eventos.cair(w, new BlockPos(c.getX() + o[1], c.getY(), c.getZ() + o[2])));
			com.swordmasters.Agenda.depois(100, () -> com.swordmasters.mundo.Eventos.acabar(w, false));
		});
		filme("d-asas", fora, 10, 110, 2 / 3.0, (s, k) -> {
			var e = MinecraftClient.getInstance().player;
			Vec3d m = e == null ? base : e.getLerpedPos((float) Filme.resto());
			double a = Math.toRadians(-45 + 180 - 40 + 70 * k), r = 5.4;
			return new Vec3d[]{m.add(Math.sin(a) * r, 2.6 - 1.2 * k, Math.cos(a) * r), m.add(0, 0.9, 0)};
		}, p -> {
			hora(p, 5000);
			asas(p, "cerejeira", 0);
			base = p.getPos();
		}, p -> teclaAndar(true, false));
		// e: a turma no fim do dia
		filme("e-turma", olho, 0, 210, 2 / 3.0, (s, k) -> vai(k, new Vec3d(3.6, 0.8, 5.2), new Vec3d(-2.6, 1.25, 6.2), new Vec3d(1.4, 1.35, 0), new Vec3d(-0.5, 1.5, 0)), p -> {
			hora(p, 12250);
			BlockPos c = campo(p, "planicie", 19);
			base = Vec3d.ofBottomCenter(c);
			camera(p, p.getServer().getOverworld(), base.add(0, 2, 7), base.add(0, 1.4, 0));
			com.swordmasters.Agenda.depois(120, () -> MinecraftClient.getInstance().execute(() -> {
				String[][] g = {{"guardiao", "maca_sagrada_4", null}, {"sanguinario", "ceifa_rubra_4", null}, {"guerreiro", "espada_fogo_5", null}, {"arqueira", "vendaval_4", null}, {"assassino", "adaga_vazio_2", "adaga_fogo_2"}, {"arcano", "livro_magia_4", null}, {"invocador", "orbe_laminas_4", null}};
				for (int i = 0; i < g.length; i++) com.swordmasters.cliente.Figuras.nova(g[i][0], g[i][1], g[i][2], base.x + (i - 3) * 1.45, base.y, base.z - Math.abs(i - 3) * 0.55, (float) (i - 3) * -4, (f, t) -> {});
			}));
		}, p -> {});
		// ---------- segunda tomada ----------
		filme("x-tita", fora, 4, 170, 2 / 3.0, (s, k) -> vai(k, new Vec3d(2.6, 0.55, 3.9), new Vec3d(-1.5, 1.0, 3.3), new Vec3d(-0.2, 4.6, -9), new Vec3d(0, 6.4, -9)), p -> {
			titaNaArena(p);
			base = new Vec3d(9000.5, 41, 6003.5);
			p.changeGameMode(GameMode.CREATIVE);
			p.setInvulnerable(true);
			vestir(p, "dragao_5", "espada_vazio_5", null);
			p.getAbilities().flying = false;
			p.sendAbilitiesUpdate();
			p.teleport(p.getServer().getWorld(com.swordmasters.mundo.Masmorra.MUNDO), base.x, base.y, base.z, 180, -14);
			com.swordmasters.Agenda.depois(100, () -> MinecraftClient.getInstance().execute(() -> {
				com.swordmasters.cliente.Figuras.nova("guerreiro", "espada_fogo_5", null, base.x - 1.9, 41, base.z + 0.5, 176, (f, t) -> {});
				com.swordmasters.cliente.Figuras.nova("arqueira", "vendaval_4", null, base.x + 1.8, 41, base.z + 0.7, -176, (f, t) -> {});
			}));
		}, p -> {
			var b = boneco(p, 0.5);
			b.setPosition(9003.5, 41, 5996.5);
			AjudaChefe.soltar(ATORES.get(0), b, false, 1);
			com.swordmasters.Agenda.depois(58, () -> AjudaChefe.soltar(ATORES.get(0), b, false, 0));
		});
		Object[][] duelo = {{"soberano", "soberano_2", false, 3, 0, "dragao_5", "espada_luz_5"}, {"rei_partido", "rei_partido", false, 0, 0, "guerreiro", "espada_fogo_5"}, {"mestre", "mestre", false, 1, 3500, "vazio_5", "espada_raio_5"}, {"colosso", "colosso", false, 1, 0, "guerreiro", "espada_gelo_5"}};
		Vec3d[] frente = {Vec3d.ZERO};
		for (int j = 0; j < duelo.length; j++) {
			Object[] q = duelo[j];
			double lado = j % 2 == 0 ? 1 : -1;
			filme("x-duelo-" + q[1], fora, 0, 170, 2 / 3.0, (s, k) -> {
				var e = MinecraftClient.getInstance().player;
				Vec3d h = e == null ? base : base.lerp(e.getLerpedPos((float) Filme.resto()), 0.8), v = frente[0], l = new Vec3d(-v.z, 0, v.x).multiply(lado);
				return new Vec3d[]{h.add(v.multiply(-3.5 + 0.8 * k)).add(l.multiply(2.7 - 3.6 * k)).add(0, 1.0 + 0.7 * k, 0), h.lerp(mira, 0.55).add(0, 0.25, 0)};
			}, p -> {
				hora(p, (int) q[4]);
				chefe(p, (String) q[0], (String) q[1], 0);
				Monstro m = ATORES.get(0);
				m.resiste = 60;
				Vec3d olha = p.getPos().subtract(m.getPos()).multiply(1, 0, 1).normalize();
				frente[0] = olha.multiply(-1);
				Vec3d h = m.getPos().add(olha.multiply(m.getWidth() / 2 + 4.6));
				ServerWorld w = (ServerWorld) m.getWorld();
				int y = chao(w, (int) Math.floor(h.x), (int) Math.floor(h.z), (int) m.getY() + 5, (int) m.getY() - 4);
				base = new Vec3d(h.x, y == -999 ? m.getY() : y, h.z);
				mira = m.getPos().add(0, m.getHeight() * 0.55, 0);
				float yaw = (float) Math.toDegrees(Math.atan2(-frente[0].x, frente[0].z));
				m.setYaw(yaw + 180);
				m.setBodyYaw(yaw + 180);
				m.setHeadYaw(yaw + 180);
				var f = Niveis.de(p);
				f.classe = f.segunda = f.monarca = f.vocacao = "";
				f.nivel = 100;
				Niveis.salvar(p);
				p.changeGameMode(GameMode.SURVIVAL);
				p.setInvulnerable(true);
				vestir(p, (String) q[5], (String) q[6], null);
				com.swordmasters.Mana.somar(p, 9999);
				p.teleport(w, base.x, base.y, base.z, yaw, -4);
			}, p -> {
				Monstro m = ATORES.get(0);
				m.setAiDisabled(false);
				m.setNoGravity(false);
				m.setTarget(p);
				AjudaChefe.soltar(m, p, (boolean) q[2], (int) q[3]);
				com.swordmasters.Agenda.depois(62, () -> AjudaChefe.soltar(m, p, true, (int) q[3]));
				com.swordmasters.Agenda.repetir(11, 9, i -> aperta(MinecraftClient.getInstance().options.attackKey.getDefaultKey()));
				com.swordmasters.Agenda.depois(48, () -> {
					if (p.getMainHandStack().getItem() instanceof com.swordmasters.EspadaItem x) x.poder(p.getWorld(), p, true);
				});
			});
		}
		String[][] forca = {{"armeiro", "invocador", "vazia"}, {"elementalista", "arcano", "gelida"}, {"paladino", "guardiao", "calabouco"}, {"hemomante", "sanguinario", "fornalha"}, {"berserker", "guerreiro", "fornalha"}, {"atiradora", "arqueira", "calabouco"}};
		for (int j = 0; j <= forca.length; j++) {
			boolean lua = j == forca.length;
			String[] q = lua ? new String[]{"lua", "guerreiro", "vazia"} : forca[j];
			int onde = 12000 + j * 200;
			filme("y-" + q[0], fora, 0, lua ? 95 : 125, 2 / 3.0, (s, k) -> lua ? vai(k, new Vec3d(-5.6, 1.5, 2.2), new Vec3d(-5.0, 1.9, 3.4), new Vec3d(0, 1.1, 3.4), new Vec3d(0, 1.2, 3.8))
					: vai(k, new Vec3d(2.9, 0.9, -2.5), new Vec3d(-1.6, 1.9, -3.7), new Vec3d(-0.5, 1.2, 3), new Vec3d(0.2, 1.4, 4)), p -> {
				ServerWorld w = p.getServer().getWorld(com.swordmasters.mundo.Masmorra.MUNDO);
				BlockPos o = new BlockPos(onde, 40, 0);
				for (int x = -3; x <= 3; x++) for (int z = -3; z <= 3; z++) w.getChunk((o.getX() >> 4) + x, z);
				com.swordmasters.mundo.AjudaMundo.planta(w, "masmorra_" + q[2], o);
				base = Vec3d.ofBottomCenter(o).add(0, 1, -5);
				p.changeGameMode(lua ? GameMode.SURVIVAL : GameMode.CREATIVE);
				p.setInvulnerable(true);
				p.getAbilities().flying = false;
				p.sendAbilitiesUpdate();
				vestir(p, lua ? "guerreiro" : q[1], lua ? "lua_errante" : com.swordmasters.classe.Magia.arma(q[1]).replace("_1", "") + "_4", null);
				p.teleport(w, base.x, base.y, base.z, 0, lua ? 0 : 14);
				var f = Niveis.de(p);
				f.nivel = 100;
				f.classe = f.segunda = f.monarca = f.vocacao = "";
				Niveis.salvar(p);
				if (!lua) vocacionar(p, com.swordmasters.classe.Vocacao.LISTA.stream().filter(x -> x.id().equals(q[0])).findFirst().orElseThrow());
				com.swordmasters.Mana.somar(p, 9999);
				String[] quem = {"enferrujado", "samurai", "armadura_vazia"};
				for (int i = 0; i < (lua ? 4 : 6); i++) {
					Monstro m = inimigo(p, quem[i % 3], lua ? base.add(i % 2 * 0.3 - 0.1, 0, 3.4 + i * 1.6) : base.add((i % 3 - 1) * 2.1, 0, 4.4 + i / 3 * 2.2), false);
					m.resiste = 400;
				}
			}, p -> com.swordmasters.Agenda.depois(4, () -> {
				if (lua) p.getMainHandStack().use(p.getWorld(), p, net.minecraft.util.Hand.MAIN_HAND);
				else com.swordmasters.classe.Habilidades.usarNa(p, com.swordmasters.classe.Classes.TECLA[3]);
			}));
		}
		filme("y-turma", olho, 0, 220, 2 / 3.0, (s, k) -> vai(k, new Vec3d(3.5, 0.75, 3.4), new Vec3d(4.1, 1.15, -2.6), new Vec3d(0, 1.35, 1.6), new Vec3d(0, 1.55, -0.9)), p -> {
			hora(p, 12650);
			BlockPos c = campo(p, "planicie", 19);
			ServerWorld w = p.getServer().getOverworld();
			for (BlockPos q : BlockPos.iterate(c.add(-9, 0, -9), c.add(9, 0, 9))) w.setBlockState(q, Blocks.AIR.getDefaultState(), 2 | 16);
			base = Vec3d.ofBottomCenter(c);
			camera(p, w, base.add(7, 2, 0), base.add(0, 1.4, 0));
			com.swordmasters.Agenda.depois(120, () -> MinecraftClient.getInstance().execute(() -> {
				String[][] g = {{"guardiao", "maca_sagrada_4", null}, {"sanguinario", "ceifa_rubra_4", null}, {"arqueira", "vendaval_4", null}, {"guerreiro", "espada_fogo_5", null}, {"assassino", "adaga_vazio_2", "adaga_fogo_2"}, {"arcano", "livro_magia_4", null}, {"invocador", "orbe_laminas_4", null}};
				for (int i = 0; i < g.length; i++) com.swordmasters.cliente.Figuras.nova(g[i][0], g[i][1], g[i][2], base.x - Math.abs(i - 3) * 0.5, base.y, base.z + (3 - i) * 1.3, -90 + (i - 3) * 5, (f, t) -> {});
			}));
		}, p -> {});
		filme("y-asas", fora, 10, 110, 2 / 3.0, (s, k) -> {
			var e = MinecraftClient.getInstance().player;
			Vec3d m = e == null ? base : e.getLerpedPos((float) Filme.resto());
			double a = Math.toRadians(-45 - 50 + 75 * k), r = 3.5;
			return new Vec3d[]{m.add(Math.sin(a) * r, 1.9 - 0.8 * k, Math.cos(a) * r), m.add(0, 1.0, 0)};
		}, p -> {
			hora(p, 12000);
			asas(p, "cerejeira", 0);
			base = p.getPos();
		}, p -> teclaAndar(true, false));
	}

	private void roteiroAntigo() {
		var olho = Perspective.FIRST_PERSON;
		cena("heroi-guerreiro", Perspective.THIRD_PERSON_FRONT, false, p -> heroi(p, "planicie", new int[]{9, 9}, "guerreiro", "espada_fogo_5", null));
		cena("heroi-vazio", Perspective.THIRD_PERSON_FRONT, false, p -> heroi(p, "savana", new int[]{9, 9}, "vazio_5", "foice_estelar", null));
		cena("heroi-dragao", Perspective.THIRD_PERSON_FRONT, false, p -> heroi(p, "cerejeira", new int[]{9, 9}, "dragao_5", "lamina_brasas", "escudo_dragao_2"));
		cena("asas-cerejeira", Perspective.THIRD_PERSON_BACK, false, p -> asas(p, "cerejeira", 0));
		cena("asas-frente", Perspective.THIRD_PERSON_FRONT, false, p -> asas(p, "cerejeira", 180));
		cena("armas-espadas", olho, false, p -> vitrine(p, new String[]{"espada_fogo_5", "espada_gelo_5", "espada_raio_5", "espada_agua_5", "espada_vento_5", "espada_terra_5", "espada_veneno_5", "espada_luz_5", "espada_sombra_5", "espada_sangue_5", "espada_astral_5", "espada_vazio_5", "espada_wither_5", "espada_dragao_5", "espada_caos_5", "espada_supremo_5_trindade"}, 8, 2.1));
		cena("armas-exclusivas", olho, false, p -> vitrine(p, new String[]{"trindade_fogo", "trindade_vento", "trindade_sangue", "presa_hidra", "punho_tita", "lamina_brasas", "foice_estelar", "martelo_guerra_4", "kunai_sombria_4", "maca_sagrada_4", "ceifa_rubra_4", "orbe_laminas_4"}, 6, 2.5));
	}

	@Override
	public void onInitializeClient() {
		if (!Boolean.getBoolean("swordmasters.ensaio")) return;
		System.setProperty("swordmasters.guia", "60000");
		Filme.registrar();
		roteiro();
		ClientTickEvents.END_CLIENT_TICK.register(mc -> {
			if (!criou && mc.currentScreen instanceof TitleScreen && mc.getOverlay() == null) {
				criou = true;
				mc.options.pauseOnLostFocus = false;
				mc.getTutorialManager().setStep(net.minecraft.client.tutorial.TutorialStep.NONE);
				mc.createIntegratedServerLoader().createAndStart("ensaio", new LevelInfo("ensaio", GameMode.CREATIVE, false, Difficulty.EASY, true, new GameRules(), DataConfiguration.SAFE_MODE),
						new GeneratorOptions(7, true, false), WorldPresets::createDemoOptions, mc.currentScreen);
			}
			if (mc.player == null || mc.world == null || mc.getServer() == null) return;
			if (mc.currentScreen != null && (i < 0 || !cenas.get(i).nome.startsWith("tela"))) mc.setScreen(null);
			mc.options.hudHidden = i < 0 || !cenas.get(i).nome.startsWith("ataque-hud") && !cenas.get(i).nome.startsWith("filme-z-olho");
			mc.getToastManager().clear();
			int agora = mc.getServer().getTicks();
			if (!pronto || agora == passo && !mc.isPaused()) return;
			passo = agora;
			t++;
			if (i < 0) {
				if (t < 60) return;
				servidor(mc, p -> {
					var r = p.getServer().getOverworld().getGameRules();
					r.get(GameRules.DO_MOB_SPAWNING).set(false, p.getServer());
					com.swordmasters.Config.trocar("eventos", 0);
					r.get(GameRules.DO_DAYLIGHT_CYCLE).set(false, p.getServer());
					r.get(GameRules.DO_WEATHER_CYCLE).set(false, p.getServer());
					p.getServer().getOverworld().setWeather(999999, 0, false, false);
					Niveis.de(p).nivel = 100;
				});
				passa(mc);
				return;
			}
			Cena c = cenas.get(i);
			if (c.golpe && t == ESPERA - 9) servidor(mc, p -> ATORES.forEach(m -> {
				AjudaChefe.pose(m, false);
				com.swordmasters.Util.onda((ServerWorld) m.getWorld(), golpe, m.getPos(), 5 + m.getWidth());
			}));
			if (c.golpe && t == ESPERA - 4) servidor(mc, p -> ATORES.forEach(m -> com.swordmasters.Util.circulo((ServerWorld) m.getWorld(), golpe, m.getPos(), 2 + m.getWidth(), 14, 0)));
			if (c.nome.startsWith("heroi") && t == ESPERA - 3) mc.player.swingHand(net.minecraft.util.Hand.MAIN_HAND);
			mc.options.getGamma().setValue(0.75);
			Filme.Tomada tomada = FILMES.get(c.nome);
			if (tomada != null) {
				if (t == 5) Filme.prepara(c.nome, tomada);
				if (t == ESPERA - 10) Filme.comeca();
				if (t == ESPERA) Filme.tarefa = () -> {
					try {
						c.solta.accept(mc.getServer().getPlayerManager().getPlayerList().get(0));
					} catch (RuntimeException e) {
						System.out.println("CENA falhou " + c.nome + ": " + e);
						e.printStackTrace();
					}
				};
				if (t >= ESPERA + 1 + tomada.pula() && !Filme.gravando() && !Filme.acabou()) Filme.grava();
				if (t > ESPERA && Filme.acabou()) {
					Filme.para();
					teclaAndar(false, false);
					if (i == cenas.size() - 1) mc.scheduleStop();
					else passa(mc);
				}
				return;
			}
			if (c.solta != null) {
				if (t == ESPERA - 6) servidor(mc, p -> ritmo(p, 4));
				if (t == ESPERA) servidor(mc, p -> {
					try {
						c.solta.accept(p);
					} catch (RuntimeException e) {
						System.out.println("CENA falhou " + c.nome + ": " + e);
						e.printStackTrace();
					}
				});
				int k = t - ESPERA, fim = c.filme;
				for (int f : c.fotos) fim = Math.max(fim, f);
				for (int f : c.fotos) if (f == k) {
					foto(mc, c.nome + "-" + f);
					System.out.println("CENA trilha " + c.nome + " " + com.swordmasters.cliente.Trilha.tocando() + " " + com.swordmasters.cliente.Trilha.soa(mc));
				}
				if (k == 12) for (Entity e : mc.world.getEntities()) if (e instanceof Monstro m && !m.especial.isEmpty()) System.out.println("CENA " + c.nome + " pose " + m.especial + " ha " + (m.age - m.especialDesde));
				if (c.filme > 0 && k >= -2 && k < c.filme) foto(mc, String.format(Locale.ROOT, "f_%s_%03d", c.nome, k + 2));
				if (k > fim) {
					servidor(mc, p -> ritmo(p, 20));
					if (i == cenas.size() - 1) mc.scheduleStop();
					else passa(mc);
				}
				return;
			}
			if (t == ESPERA) {
				ScreenshotRecorder.saveScreenshot(mc.runDirectory, c.nome + ".png", mc.getFramebuffer(), x -> System.out.println("FOTO " + c.nome));
				if (i == cenas.size() - 1) mc.scheduleStop();
				else passa(mc);
			}
		});
	}

	private static void foto(MinecraftClient mc, String n) {
		ScreenshotRecorder.saveScreenshot(mc.runDirectory, n + ".png", mc.getFramebuffer(), x -> {
			if (!n.startsWith("f_")) System.out.println("FOTO " + n);
		});
	}

	private void passa(MinecraftClient mc) {
		i++;
		t = 0;
		Cena c = cenas.get(i);
		com.swordmasters.cliente.Figuras.limpa();
		mc.options.setPerspective(c.olhar);
		mc.setScreen(null); // a tela do JEI para o mundo
		servidor(mc, p -> {
			limpar(p);
			try {
				c.monta.accept(p);
			} catch (RuntimeException e) {
				System.out.println("CENA falhou " + c.nome + ": " + e);
				e.printStackTrace();
			}
		});
	}

	private void servidor(MinecraftClient mc, Consumer<ServerPlayerEntity> a) {
		var s = mc.getServer();
		pronto = false;
		s.execute(() -> {
			try {
				a.accept(s.getPlayerManager().getPlayerList().get(0));
			} finally {
				pronto = true;
			}
		});
	}
}
