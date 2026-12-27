package com.swordmasters.vila;

import com.swordmasters.Agenda;
import com.swordmasters.Elemento;
import com.swordmasters.SwordMasters;
import com.swordmasters.Titulo;
import com.swordmasters.Util;
import com.swordmasters.monstro.Guarda;
import com.swordmasters.monstro.Monstro;
import com.swordmasters.monstro.Monstros;
import com.swordmasters.nivel.Ficha;
import com.swordmasters.nivel.Niveis;
import com.swordmasters.rede.Simbolos;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.entity.boss.ServerBossBar;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.Rarity;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Difficulty;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Ataque à Vila das Lâminas: ondas de monstros que chegam de noite ou quando alguém toca o Berrante. */
public final class Ataque {
	public static final int PAUSA = 1, ONDA = 2;
	private static final List<String> ESTILOS = List.of("planicie", "neve", "deserto", "savana", "taiga", "pantano", "selva", "cerejeira");
	private static final List<String> TROPA = List.of("cavaleiro_veneno", "cavaleiro_fogo", "samurai", "cavaleiro_gelo", "viuva", "necromante", "gargula", "basilisco");
	private static final List<String> GEMAS = List.of("fogo", "gelo", "raio", "sangue", "luz", "sombra");
	private static final int AVISO = 300, ENTRE = 120, MAX = 16, RAIO = 96, LIMITE = 14400, NIVEL = 10, GUARDAS = 2;
	private static final float CHANCE = 0.25f;

	private static final class Cerco {
		final ServerWorld m;
		final BlockPos c;
		final int total;
		final List<LivingEntity> vivos = new ArrayList<>();
		final ServerBossBar barra = new ServerBossBar(Text.empty(), BossBar.Color.RED, BossBar.Style.PROGRESS);
		int onda, fase = PAUSA, nasceram, sozinha;
		long prazo;
		final long desde = Agenda.agora();
		boolean tinhaGente;

		Cerco(ServerWorld m, BlockPos c, int total) {
			this.m = m;
			this.c = c;
			this.total = total;
		}
	}

	private static final Map<BlockPos, Cerco> CERCOS = new HashMap<>();
	/** Última noite em que cada vila já teve a sorte dela. */
	private static final Map<BlockPos, Long> NOITES = new HashMap<>();
	public static Item berrante;

	private Ataque() {}

	public static void registrar() {
		berrante = Registry.register(Registries.ITEM, SwordMasters.id("berrante_guerra"), new Item(new Item.Settings().maxCount(16).rarity(Rarity.RARE)) {
			@Override
			public TypedActionResult<ItemStack> use(World mundo, PlayerEntity p, Hand h) {
				ItemStack s = p.getStackInHand(h);
				if (!(mundo instanceof ServerWorld m)) return TypedActionResult.success(s, true);
				BlockPos c = centro(m, p.getBlockPos());
				if (c == null) Util.avisar(p, "berrante.longe");
				else if (m.getDifficulty() == Difficulty.PEACEFUL) Util.avisar(p, "ms_paz");
				else if (!comecar(m, c, Niveis.de(p).nivel, AVISO)) Util.avisar(p, "berrante.ja");
				else {
					Util.som(m, "+berrante", p.getPos(), 0.8, 4);
					s.decrementUnlessCreative(1, p);
					p.getItemCooldownManager().set(this, 100);
				}
				return TypedActionResult.success(s, false);
			}

			@Override
			public void appendTooltip(ItemStack s, TooltipContext c, List<Text> l, net.minecraft.item.tooltip.TooltipType t) {
				l.add(Text.translatable("swordmasters.dica.berrante_guerra").formatted(Formatting.GRAY));
			}
		});
	}

	/** Meio da praça da vila em volta do ponto dado, ou null. */
	public static BlockPos centro(ServerWorld m, BlockPos p) {
		var r = m.getRegistryManager().get(RegistryKeys.STRUCTURE);
		for (String e : ESTILOS) {
			var s = r.get(SwordMasters.id("vila_" + e));
			if (s == null) continue;
			var i = m.getStructureAccessor().getStructureAt(p, s);
			if (!i.hasChildren()) continue;
			var q = i.getChildren().get(i.getChildren().size() - 1).getBoundingBox().getCenter(); // a praça é a última peça
			return new BlockPos(q.getX(), m.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, q.getX() + 5, q.getZ()), q.getZ());
		}
		return null;
	}

	public static boolean comecar(ServerWorld m, BlockPos c, int nivel, int aviso) {
		for (Cerco x : CERCOS.values()) if (x.m == m && x.c.isWithinDistance(c, 60)) return false;
		Cerco s = new Cerco(m, c, 3 + Math.min(3, nivel / 50));
		s.prazo = Agenda.agora() + aviso;
		s.tinhaGente = !moradores(s).isEmpty();
		CERCOS.put(c, s);
		titulo(s, tr("at.perigo").formatted(Formatting.RED), tr("at.chegam", aviso / 20).formatted(Formatting.GRAY), 3);
		tocar(s, "block.bell.use", 0.8);
		contar(s);
		return true;
	}

	/** Fase, onda, total e vivos do ataque mais perto; null se não houver. */
	public static int[] estado(ServerWorld m, BlockPos p) {
		for (Cerco s : CERCOS.values()) if (s.m == m && s.c.isWithinDistance(p, RAIO)) return new int[]{s.fase, s.onda, s.total, s.vivos.size()};
		return null;
	}

	private static net.minecraft.text.MutableText tr(String k, Object... a) {
		return Text.translatable("swordmasters." + k, a);
	}

	private static List<PlayerEntity> gente(Cerco s) {
		return s.m.getEntitiesByClass(PlayerEntity.class, new Box(s.c).expand(RAIO), p -> p.isAlive() && !p.isSpectator());
	}

	private static List<VillagerEntity> moradores(Cerco s) {
		return s.m.getEntitiesByClass(VillagerEntity.class, new Box(s.c).expand(60, 30, 60), LivingEntity::isAlive);
	}

	private static List<Guarda> guardas(Cerco s) {
		return s.m.getEntitiesByClass(Guarda.class, new Box(s.c).expand(60, 30, 60), LivingEntity::isAlive);
	}

	private static void titulo(Cerco s, Text t, Text sub, double seg) {
		for (PlayerEntity p : gente(s)) Titulo.mostrar(p, t, sub, seg);
	}

	private static void tocar(Cerco s, String som, double tom) {
		Util.som(s.m, som, Vec3d.ofCenter(s.c), tom, 5);
	}

	/** Chão firme em volta da vila. */
	private static BlockPos fora(Cerco s) {
		var r = s.m.random;
		BlockPos q = s.c;
		for (int i = 0; i < 12; i++) {
			double g = r.nextDouble() * Math.PI * 2, d = 24 + r.nextDouble() * 8;
			int x = s.c.getX() + (int) (Math.cos(g) * d), z = s.c.getZ() + (int) (Math.sin(g) * d);
			q = new BlockPos(x, s.m.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z), z);
			if (Math.abs(q.getY() - s.c.getY()) < 14 && s.m.getFluidState(q.down()).isEmpty()) return q;
		}
		return q;
	}

	private static void nascer(Cerco s, String qual, boolean capitao) {
		Monstro e = Monstros.TIPOS.get(qual).create(s.m);
		if (e == null) return;
		BlockPos q = fora(s);
		e.refreshPositionAndAngles(q.getX() + 0.5, q.getY(), q.getZ() + 0.5, s.m.random.nextFloat() * 360, 0);
		e.setPersistent();
		e.atacarVila();
		if (capitao) {
			e.resiste = 4 + s.total;
			var t = e.getAttributeInstance(EntityAttributes.GENERIC_SCALE);
			if (t != null) t.setBaseValue(1.6);
			var d = e.getAttributeInstance(EntityAttributes.GENERIC_ATTACK_DAMAGE);
			if (d != null) d.setBaseValue(d.getBaseValue() * 1.4);
			e.setCustomName(tr("at.capitao").formatted(Formatting.RED));
			e.setCustomNameVisible(true);
		}
		s.m.spawnEntity(e);
		s.vivos.add(e);
		Simbolos.mostrar(s.m, e.getPos(), Elemento.SANGUE, "", capitao ? 3 : 1.4);
	}

	private static void soltarOnda(Cerco s) {
		s.onda++;
		s.fase = ONDA;
		boolean fim = s.onda == s.total;
		s.nasceram = Math.min(MAX, 4 + s.onda * 2 + 2 * Math.max(0, gente(s).size() - 1));
		int tipos = Math.min(TROPA.size(), 2 + s.onda);
		for (int i = 0; i < s.nasceram; i++) nascer(s, TROPA.get(s.m.random.nextInt(tipos)), false);
		if (fim) {
			nascer(s, "samurai", true);
			s.nasceram++;
		}
		titulo(s, tr("at.onda", s.onda, s.total).formatted(Formatting.YELLOW), fim ? tr("at.ultima").formatted(Formatting.RED) : tr("ms.monstros", s.nasceram).formatted(Formatting.GRAY), 2);
		tocar(s, "+berrante", fim ? 0.8 : 1);
		// o sino dá coragem: os moradores aguentam mais até o fim do ataque
		for (VillagerEntity v : moradores(s)) Util.efeitoOculto(v, StatusEffects.RESISTANCE, 120, 2);
		contar(s);
	}

	private static void contar(Cerco s) {
		s.barra.setName(s.fase == ONDA ? tr("at.barra", s.onda, s.total) : tr("at.nome"));
		s.barra.setPercent(s.fase == ONDA ? Math.clamp((float) s.vivos.size() / Math.max(1, s.nasceram), 0, 1) : 1);
	}

	private static void acabar(Cerco s) {
		s.barra.clearPlayers();
		s.vivos.forEach(Entity::discard);
		s.vivos.clear();
		CERCOS.remove(s.c);
	}

	private static void vencer(Cerco s) {
		int salvos = moradores(s).size();
		for (PlayerEntity p : gente(s)) {
			Ficha f = Niveis.de(p);
			f.defesas++;
			f.fez.add("vila");
			int moedas = 8 + s.total * 3 + Math.min(10, f.nivel / 10), xp = 300 + f.nivel * 25;
			dar(p, new ItemStack(Loja.item("moeda_alma"), moedas));
			dar(p, new ItemStack(Items.EMERALD, 8 + s.total * 4 + Math.min(16, salvos)));
			for (int i = 0; i < 2; i++) dar(p, new ItemStack(Loja.item("gema_" + GEMAS.get(p.getRandom().nextInt(GEMAS.size()))), 3 + s.total));
			dar(p, new ItemStack(Loja.item("essencia"), s.total > 4 ? 2 : 1));
			Util.efeito(p, StatusEffects.HERO_OF_THE_VILLAGE, 1200, Math.min(4, s.total - 2));
			Niveis.darXp(p, xp);
			Niveis.salvar(p);
			Titulo.mostrar(p, tr("at.salva").formatted(Formatting.GOLD), tr("at.salva.sub", salvos).formatted(Formatting.GREEN), 3);
		}
		tocar(s, "+vitoria", 1);
		Util.onda(s.m, Elemento.LUZ, Vec3d.ofCenter(s.c), 14);
		// quem caiu na guarda ganha um substituto
		for (int n = guardas(s).size(); n < GUARDAS; n++) guarda(s.m, s.c.add(n * 2 - 1, 0, 5));
		acabar(s);
	}

	private static void dar(PlayerEntity p, ItemStack s) {
		p.getInventory().offerOrDrop(s);
	}

	public static Guarda guarda(net.minecraft.world.ServerWorldAccess m, BlockPos q) {
		if (!(Monstros.TIPOS.get("guarda_vila").create(m.toServerWorld()) instanceof Guarda g)) return null;
		g.refreshPositionAndAngles(q.getX() + 0.5, q.getY(), q.getZ() + 0.5, 0, 0);
		g.postar(q);
		m.spawnEntity(g);
		return g;
	}

	/** A cada 10 ticks. */
	public static void passar(MinecraftServer sv) {
		for (Cerco s : List.copyOf(CERCOS.values())) cuidar(s);
		if (Agenda.agora() % 200 == 0) noite(sv.getOverworld());
	}

	/** Uma chance por noite em cada vila com um jogador dentro. */
	private static void noite(ServerWorld m) {
		long hora = m.getTimeOfDay() % 24000, dia = m.getTimeOfDay() / 24000;
		if (hora < 13200 || hora > 15000 || m.getDifficulty() == Difficulty.PEACEFUL || com.swordmasters.mundo.LuaDeSangue.xp(m) > 1) return;
		for (ServerPlayerEntity p : m.getPlayers()) {
			Ficha f = Niveis.de(p);
			if (p.isSpectator() || p.isCreative() || f.nivel < NIVEL || f.dif == 0) continue;
			BlockPos c = centro(m, p.getBlockPos());
			if (c == null || NOITES.getOrDefault(new BlockPos(c.getX(), 0, c.getZ()), -1L) == dia) continue;
			NOITES.put(new BlockPos(c.getX(), 0, c.getZ()), dia);
			if (m.random.nextFloat() < CHANCE) comecar(m, c, f.nivel, AVISO);
		}
	}

	private static void cuidar(Cerco s) {
		long t = Agenda.agora();
		List<PlayerEntity> l = gente(s);
		for (PlayerEntity p : l) if (p instanceof ServerPlayerEntity q) s.barra.addPlayer(q);
		for (ServerPlayerEntity p : List.copyOf(s.barra.getPlayers())) if (!l.contains(p)) s.barra.removePlayer(p);
		s.sozinha = l.isEmpty() ? s.sozinha + 1 : 0;
		if (s.sozinha > 120 || t - s.desde > LIMITE) {
			acabar(s);
			return;
		}
		int antes = s.vivos.size();
		s.vivos.removeIf(e -> !Util.vale(e));
		if (antes != s.vivos.size()) contar(s);
		if (s.tinhaGente && s.fase == ONDA && moradores(s).isEmpty()) {
			titulo(s, tr("at.caiu").formatted(Formatting.DARK_RED), tr("at.caiu.sub").formatted(Formatting.GRAY), 3);
			tocar(s, "entity.wither.death", 0.7);
			acabar(s);
			return;
		}
		if (s.fase == PAUSA) {
			if (t >= s.prazo) soltarOnda(s);
			return;
		}
		if (s.vivos.isEmpty()) {
			if (s.onda >= s.total) {
				vencer(s);
				return;
			}
			s.fase = PAUSA;
			s.prazo = t + ENTRE;
			titulo(s, Text.literal(" "), tr("ms.prepare").formatted(Formatting.GREEN), 1.5);
			contar(s);
			return;
		}
		boolean poucos = s.vivos.size() <= 3;
		for (LivingEntity e : s.vivos) {
			if (poucos && !e.hasStatusEffect(StatusEffects.GLOWING)) Util.efeitoOculto(e, StatusEffects.GLOWING, 60, 0);
			if (!(e instanceof Monstro x) || x.getTarget() != null || t % 40 >= 10) continue;
			double d = x.getPos().squaredDistanceTo(Vec3d.ofCenter(s.c));
			// quem se perdeu volta para perto da vila
			if (d > 60 * 60) {
				BlockPos q = fora(s);
				x.requestTeleport(q.getX() + 0.5, q.getY(), q.getZ() + 0.5);
			} else if (d > 64) x.getNavigation().startMovingTo(s.c.getX(), s.c.getY(), s.c.getZ(), 1.1);
		}
	}

	public static void limpar() {
		CERCOS.clear();
		NOITES.clear();
	}
}
