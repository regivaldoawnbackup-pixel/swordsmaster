package com.swordmasters.mundo;

import com.swordmasters.Agenda;
import com.swordmasters.Barra;
import com.swordmasters.Elemento;
import com.swordmasters.SwordMasters;
import com.swordmasters.Util;
import com.swordmasters.monstro.Monstros;
import com.swordmasters.nivel.Ficha;
import com.swordmasters.nivel.Niveis;
import com.swordmasters.rede.Simbolos;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.structure.StructurePieceType;
import net.minecraft.structure.StructureStart;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Difficulty;
import net.minecraft.world.gen.structure.StructureType;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** Estruturas do mundo: registro, monstros que voltam, descobertas e o caminho até as arenas. */
public final class Lugares {
	public static final StructureType<EstruturaPlanta> TIPO = () -> EstruturaPlanta.CODEC;
	public static final StructurePieceType PECA = (c, n) -> new PecaPlanta(n);
	public static final StructureType<EstruturaVila> VILA = () -> EstruturaVila.CODEC;
	public static final StructurePieceType RUA = (c, n) -> new PecaRua(n);
	public static final List<Item> PEDESTAIS = new ArrayList<>();
	private static final int RENASCE = 3600;
	/** Estrutura -> tick em que os monstros podem voltar. */
	private static final Map<String, Long> VOLTA = new HashMap<>();

	private record Achado(String chefe, BlockPos onde, Vec3d daqui) {}

	private static final Set<BlockPos> RITUAIS = new HashSet<>();
	private static final Map<UUID, Achado> CAMINHO = new HashMap<>();

	private Lugares() {}

	public static void registrar() {
		Registry.register(Registries.STRUCTURE_TYPE, SwordMasters.id("planta"), TIPO);
		Registry.register(Registries.STRUCTURE_PIECE, SwordMasters.id("planta"), PECA);
		Registry.register(Registries.STRUCTURE_TYPE, SwordMasters.id("vila"), VILA);
		Registry.register(Registries.STRUCTURE_PIECE, SwordMasters.id("rua"), RUA);
		for (String k : List.of("mestre", "colosso", "soberano", "hidra", "tita_areia", "senhor_brasas", "devorador", "forjador", "rei_partido", "mestre_dojo")) {
			Block b = Registry.register(Registries.BLOCK, SwordMasters.id("pedestal_" + k), new PedestalBlock(k));
			PEDESTAIS.add(Registry.register(Registries.ITEM, SwordMasters.id("pedestal_" + k), new BlockItem(b, new Item.Settings())));
		}
	}

	public static Text nome(String k) {
		return Text.translatable("swordmasters.lugar." + k);
	}

	// ---------- Arenas dos chefes ----------
	static boolean invocar(ServerWorld m, PlayerEntity p, String chefe, BlockPos pos) {
		if (m.getDifficulty() == Difficulty.PEACEFUL || RITUAIS.contains(pos) || Monstros.temPerto(m, chefe, pos) || chefe.equals("soberano") && Monstros.temPerto(m, "soberano_2", pos)) {
			Barra.avisar(p, Text.translatable("swordmasters.aviso.selo.agora_nao"));
			return false;
		}
		Vec3d v = Util.plana(p).multiply(6);
		BlockPos onde = pos.add((int) v.x, 0, (int) v.z);
		for (int i = 0; i < 6 && m.getBlockState(onde.down()).isAir(); i++) onde = onde.down();
		if (!m.getBlockState(onde).isAir()) onde = pos.up();
		// o ritual: a luz corre do pedestal até onde ele vai nascer
		Elemento cor = switch (chefe) {
			case "mestre" -> Elemento.LUZ;
			case "mestre_dojo" -> Elemento.RAIO;
			case "colosso", "senhor_brasas" -> Elemento.FOGO;
			case "hidra" -> Elemento.VENENO;
			case "tita_areia" -> Elemento.TERRA;
			case "devorador" -> Elemento.ASTRAL;
			case "forjador", "rei_partido" -> Elemento.SUPREMO;
			default -> Elemento.VAZIO;
		};
		RITUAIS.add(pos);
		BlockPos ali = onde;
		Vec3d topo = Vec3d.ofBottomCenter(pos).add(0, 1, 0), chao = Vec3d.ofBottomCenter(onde);
		Util.som(m, "block.beacon.activate", topo, 0.6, 2);
		for (int i = 0; i < 16; i++) {
			int k = i;
			com.swordmasters.Agenda.depois(1 + i * 5, () -> {
				Util.faisca(m, cor, topo.add(0, 0.3 + k * 0.3, 0));
				Util.circulo(m, cor, chao, 6 - k * 0.35, 14, 0);
				Util.faisca(m, cor, topo.lerp(chao, k / 15.0).add(0, 4 * (1 - k / 15.0), 0));
				if (k % 5 == 0) Simbolos.mostrar(m, chao, cor, "", 3 + k * 0.3);
			});
		}
		com.swordmasters.Agenda.depois(82, () -> {
			RITUAIS.remove(pos);
			var c = Monstros.chamar(m, chefe, ali, p.getYaw() + 180);
			if (c == null) return;
			c.tornarRevanche(Revanche.escolhida(p, chefe));
			Util.explosao(m, chao.add(0, 1, 0));
			com.swordmasters.Titulo.perto(m, chao, 64, c.getName().copy().formatted(Formatting.DARK_RED), Text.translatable(chefe.equals("forjador") || chefe.equals("rei_partido") || chefe.equals("mestre_dojo") ? "swordmasters.chefe." + chefe + ".fala" : "swordmasters.chefe.acordou").formatted(Formatting.GRAY), chefe.equals("forjador") ? 4 : 2.5);
		});
		return true;
	}

	/** Mostra a direção da arena para quem usa o selo longe do pedestal. */
	public static void indicar(PlayerEntity p, ServerWorld m, String chefe) {
		Achado a = CAMINHO.get(p.getUuid());
		if (a == null || !a.chefe.equals(chefe) || a.daqui.distanceTo(p.getPos()) > 400) {
			boolean tem = m.getServer().getSaveProperties().getGeneratorOptions().shouldGenerateStructures();
			BlockPos q = !tem ? null : m.locateStructure(TagKey.of(RegistryKeys.STRUCTURE, SwordMasters.id(chefe)), p.getBlockPos(), 4, false);
			if (q == null) {
				Barra.avisar(p, Text.translatable("swordmasters.aviso.sem_arena"));
				return;
			}
			a = new Achado(chefe, q, p.getPos());
			CAMINHO.put(p.getUuid(), a);
		}
		Vec3d v = Util.plana(p), q = new Vec3d(a.onde.getX() + 0.5 - p.getX(), 0, a.onde.getZ() + 0.5 - p.getZ());
		double d = q.length();
		if (d < 24) {
			Barra.avisar(p, Text.translatable("swordmasters.aviso.use_pedestal"));
			return;
		}
		q = q.normalize();
		double g = Math.toDegrees(Math.atan2(v.x * q.z - v.z * q.x, v.dotProduct(q)));
		int lado = Math.abs(g) < 35 ? 0 : Math.abs(g) > 145 ? 2 : g > 0 ? 1 : 3;
		Barra.avisar(p, Text.translatable("swordmasters.aviso.arena", nome(chefe), (int) d, Text.translatable("swordmasters.lado." + lado)));
	}

	// ---------- Monstros e descobertas ----------
	/** A cada 3 segundos. */
	public static void cuidar(PlayerEntity p) {
		if (p.isSpectator() || !(p.getWorld() instanceof ServerWorld m)) return;
		ChunkPos c = p.getChunkPos();
		Set<StructureStart> perto = new HashSet<>();
		for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++)
			if (m.isChunkLoaded(c.x + x, c.z + z)) perto.addAll(m.getStructureAccessor().getStructureStarts(new ChunkPos(c.x + x, c.z + z), s -> s instanceof EstruturaPlanta || s instanceof EstruturaVila));
		for (StructureStart s : perto) {
			if (s.getStructure() instanceof EstruturaVila && s.hasChildren()) {
				var c0 = s.getBoundingBox();
				if (c0.contains(p.getBlockPos())) descobrir(p, "vila");
			}
			if (!(s.getStructure() instanceof EstruturaPlanta e) || s.getChildren().isEmpty()) continue;
			var caixa = s.getBoundingBox();
			BlockPos o = new BlockPos((caixa.getMinX() + caixa.getMaxX()) / 2, caixa.getMinY() + 12, (caixa.getMinZ() + caixa.getMaxZ()) / 2);
			Planta l = Planta.de(e.planta);
			double d = Math.hypot(o.getX() + 0.5 - p.getX(), o.getZ() + 0.5 - p.getZ());
			if (Math.abs(o.getY() - p.getY()) > 26) continue;
			if (d < l.raio + 5) descobrir(p, e.planta);
			if (d < 40) povoar(m, l, o);
		}
	}

	private static void descobrir(PlayerEntity p, String k) {
		Ficha f = Niveis.de(p);
		if (!f.fez.add("lugar_" + k)) return;
		Niveis.salvar(p);
		p.sendMessage(Text.translatable("swordmasters.aviso.descobriu", nome(k).copy().formatted(Formatting.WHITE)).formatted(Formatting.GOLD), false);
		p.getWorld().playSound(null, p.getX(), p.getY(), p.getZ(), com.swordmasters.Sons.no(SoundEvents.UI_TOAST_IN), SoundCategory.PLAYERS, 1, 0.8f);
	}

	/** Os monstros do lugar voltam 3 minutos depois de derrotados. */
	static void povoar(ServerWorld m, Planta l, BlockPos o) {
		if (l.monstros == 0 || m.getDifficulty() == Difficulty.PEACEFUL) return;
		String chave = m.getRegistryKey().getValue() + l.nome + o.asLong();
		EntityType<?> t = Registries.ENTITY_TYPE.get(Identifier.of(l.bicho));
		long agora = Agenda.agora();
		if (!m.getEntitiesByType(t, new Box(o).expand(32, 30, 32), Entity::isAlive).isEmpty()) {
			VOLTA.put(chave, agora + RENASCE);
			return;
		}
		if (VOLTA.getOrDefault(chave, 0L) > agora) return;
		for (int i = 0; i < l.monstros; i++) {
			BlockPos q = livre(m, l, o);
			if (q == null || !(t.create(m) instanceof MobEntity e)) continue;
			e.refreshPositionAndAngles(q.getX() + 0.5, q.getY(), q.getZ() + 0.5, m.random.nextFloat() * 360, 0);
			e.initialize(m, m.getLocalDifficulty(q), SpawnReason.STRUCTURE, null);
			m.spawnEntity(e);
		}
		VOLTA.put(chave, agora + RENASCE);
	}

	private static BlockPos livre(ServerWorld m, Planta l, BlockPos o) {
		for (int i = 0; i < 24; i++) {
			double a = m.random.nextDouble() * Math.PI * 2, r = 2 + m.random.nextDouble() * (l.raio - 4);
			for (int y = 1; y <= 4; y++) {
				BlockPos q = o.add((int) Math.floor(Math.cos(a) * r), y, (int) Math.floor(Math.sin(a) * r));
				if (m.isAir(q) && m.isAir(q.up()) && m.isAir(q.up(2)) && m.getBlockState(q.down()).isSideSolidFullSquare(m, q.down(), net.minecraft.util.math.Direction.UP)) return q;
			}
		}
		return null;
	}

	public static void esquecer(UUID id) {
		CAMINHO.remove(id);
	}

	public static void limpar() {
		VOLTA.clear();
		RITUAIS.clear();
		CAMINHO.clear();
	}
}
