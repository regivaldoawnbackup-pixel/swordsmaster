package com.swordmasters.mundo;

import com.swordmasters.Agenda;
import com.swordmasters.Config;
import com.swordmasters.Elemento;
import com.swordmasters.Po;
import com.swordmasters.SwordMasters;
import com.swordmasters.Titulo;
import com.swordmasters.Util;
import com.swordmasters.monstro.Elite;
import com.swordmasters.monstro.Monstro;
import com.swordmasters.monstro.Monstros;
import com.swordmasters.nivel.Ficha;
import com.swordmasters.nivel.Missoes;
import com.swordmasters.nivel.Niveis;
import com.swordmasters.rede.Golpes;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.entity.boss.ServerBossBar;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Difficulty;
import net.minecraft.world.GameRules;
import net.minecraft.world.Heightmap;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Fenda Elemental: um rasgo que se abre perto do jogador. Quem chega perto enfrenta as ondas; fechá-la dá um prêmio de baú forte. */
public final class Fenda {
	public static final int ESPERA = 0, ONDA = 1, PAUSA = 2, NIVEL = 10;
	private static final int FICA = 3600, ENTRE = 80, LIMITE = 6000, PERTO = 11, RAIO = 64;
	private static final float CHANCE = 0.05f;
	private static final Map<Elemento, List<String>> TROPAS = new LinkedHashMap<>();

	static {
		TROPAS.put(Elemento.FOGO, List.of("cavaleiro_fogo", "escorpiao", "cao_infernal", "salamandra"));
		TROPAS.put(Elemento.GELO, List.of("cavaleiro_gelo", "lobo_gelo", "cavaleiro_gelo", "yeti"));
		TROPAS.put(Elemento.VENENO, List.of("cavaleiro_veneno", "planta", "cogumelao", "basilisco"));
		TROPAS.put(Elemento.SOMBRA, List.of("corvo", "viuva", "gargula", "espectro"));
		TROPAS.put(Elemento.LUZ, List.of("medusa", "farao", "brasalume", "vigia"));
		TROPAS.put(Elemento.SANGUE, List.of("espantalho", "samurai", "javali_runico", "necromante"));
	}

	private static final class Rasgo {
		final ServerWorld m;
		final Vec3d c;
		final Elemento e;
		final int nivel, total;
		final long desde = Agenda.agora();
		final List<LivingEntity> vivos = new ArrayList<>();
		final ServerBossBar barra;
		int fase = ESPERA, onda, nasceram, sozinha;
		long prazo;

		Rasgo(ServerWorld m, Vec3d c, Elemento e, int nivel) {
			this.m = m;
			this.c = c;
			this.e = e;
			this.nivel = nivel;
			total = nivel >= 80 ? 4 : 3;
			barra = new ServerBossBar(tr("fd.nome", elemento(e)), BossBar.Color.PURPLE, BossBar.Style.PROGRESS);
		}
	}

	private static final List<Rasgo> ABERTAS = new ArrayList<>();

	private Fenda() {}

	private static MutableText tr(String k, Object... a) {
		return Text.translatable("swordmasters." + k, a);
	}

	private static Text elemento(Elemento e) {
		return tr("elemento." + e.id());
	}

	/** Abre uma a cerca de 25 blocos do jogador; false se não houver lugar. */
	public static boolean abrir(ServerWorld m, PlayerEntity p, Elemento e) {
		var r = m.random;
		for (int i = 0; i < 30; i++) {
			double g = r.nextDouble() * Math.PI * 2, d = 18 + r.nextDouble() * 14;
			int x = (int) Math.floor(p.getX() + Math.cos(g) * d), z = (int) Math.floor(p.getZ() + Math.sin(g) * d);
			if (!m.isChunkLoaded(x >> 4, z >> 4)) continue;
			BlockPos q = new BlockPos(x, m.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z), z);
			if (Math.abs(q.getY() - p.getY()) > 14 || !m.getFluidState(q.down()).isEmpty() || !m.getBlockState(q.down()).isSideSolidFullSquare(m, q.down(), Direction.UP)) continue;
			if (com.swordmasters.vila.Ataque.centro(m, q) != null) continue;
			abrirEm(m, Vec3d.ofBottomCenter(q), e, Niveis.de(p).nivel);
			return true;
		}
		return false;
	}

	public static void abrirEm(ServerWorld m, Vec3d c, Elemento e, int nivel) {
		Rasgo s = new Rasgo(m, c, e, nivel);
		ABERTAS.add(s);
		for (ServerPlayerEntity p : m.getPlayers(p -> p.getPos().isInRange(c, RAIO) && !p.isSpectator())) {
			Titulo.mostrar(p, tr("fd.abriu", elemento(e)).withColor(e.cor), tr("fd.onde", (int) p.getPos().distanceTo(c), lado(p, c)).formatted(Formatting.GRAY), 3);
		}
		Util.som(m, "block.end_portal.spawn", c, 1.3, 2);
		Util.onda(m, e, c, 8);
	}

	/** Para que lado do mundo: norte, leste, sul ou oeste. */
	private static Text lado(PlayerEntity p, Vec3d c) {
		return tr("fd." + Direction.getFacing(c.x - p.getX(), 0, c.z - p.getZ()).getName());
	}

	/** Fase, onda, total e vivos da mais próxima, para os testes; null se não houver. */
	public static int[] estado(ServerWorld m, Vec3d p) {
		for (Rasgo s : ABERTAS) if (s.m == m && s.c.isInRange(p, RAIO)) return new int[]{s.fase, s.onda, s.total, s.vivos.size()};
		return null;
	}

	private static List<PlayerEntity> gente(Rasgo s, double raio) {
		return s.m.getEntitiesByClass(PlayerEntity.class, new Box(s.c, s.c).expand(raio), p -> p.isAlive() && !p.isSpectator() && p.getPos().isInRange(s.c, raio));
	}

	/** Uma tentativa por minuto para cada jogador na superfície. */
	private static void sortear(MinecraftServer sv) {
		float sorte = CHANCE * Config.de("fendas");
		if (sorte <= 0) return;
		for (ServerPlayerEntity p : sv.getPlayerManager().getPlayerList()) {
			ServerWorld m = p.getServerWorld();
			if (m.getRegistryKey() != net.minecraft.world.World.OVERWORLD || m.getDifficulty() == Difficulty.PEACEFUL || !m.getGameRules().getBoolean(GameRules.DO_MOB_SPAWNING)) continue;
			Ficha f = Niveis.de(p);
			if (p.isCreative() || p.isSpectator() || !p.isAlive() || f.nivel < NIVEL || f.dif == 0 || m.random.nextFloat() >= sorte || !m.isSkyVisible(p.getBlockPos())) continue;
			if (ABERTAS.stream().anyMatch(s -> s.m == m && s.c.isInRange(p.getPos(), 200))) continue;
			List<Elemento> l = List.copyOf(TROPAS.keySet());
			abrir(m, p, l.get(m.random.nextInt(l.size())));
		}
	}

	/** A cada 10 ticks. */
	public static void passar(MinecraftServer sv) {
		if (Agenda.agora() % 1200 == 0) sortear(sv);
		for (Rasgo s : List.copyOf(ABERTAS)) cuidar(s);
	}

	private static void cuidar(Rasgo s) {
		long t = Agenda.agora();
		List<PlayerEntity> l = gente(s, 40);
		if (t % 20 < 10) {
			Golpes.livre(s.m, "portal", s.e, s.c, Vec3d.ZERO, 3.4, 0, 28);
			s.m.spawnParticles(Po.de(s.e, 1.2f), s.c.x, s.c.y + 1.7, s.c.z, 8, 0.7, 1.1, 0.7, 0.02);
			for (ServerPlayerEntity p : s.m.getPlayers(p -> p.getPos().isInRange(s.c, 96))) s.m.spawnParticles(p, Po.de("runa", s.e.cor, 2), true, s.c.x, s.c.y + 9, s.c.z, 6, 0.15, 5, 0.15, 0.01);
		}
		if (t % 100 < 10) Util.som(s.m, "block.portal.ambient", s.c, 0.6, 0.7);
		if (s.fase == ESPERA) {
			if (t - s.desde > FICA) fechar(s, null);
			else if (!gente(s, PERTO).isEmpty()) onda(s);
			return;
		}
		for (PlayerEntity p : l) if (p instanceof ServerPlayerEntity q) s.barra.addPlayer(q);
		for (ServerPlayerEntity p : List.copyOf(s.barra.getPlayers())) if (!l.contains(p)) s.barra.removePlayer(p);
		s.sozinha = l.isEmpty() ? s.sozinha + 1 : 0;
		if (s.sozinha > 40 || t - s.prazo > LIMITE && s.fase == ONDA) {
			fechar(s, "fd.perdeu");
			return;
		}
		s.vivos.removeIf(e -> !Util.vale(e));
		s.barra.setPercent(s.fase == ONDA ? Math.clamp((float) s.vivos.size() / Math.max(1, s.nasceram), 0, 1) : 1);
		if (s.fase == PAUSA) {
			if (t >= s.prazo) onda(s);
			return;
		}
		if (!s.vivos.isEmpty()) {
			for (LivingEntity e : s.vivos) if (e instanceof Monstro x && x.getTarget() == null && !l.isEmpty() && t % 40 < 10) x.setTarget(l.get(s.m.random.nextInt(l.size())));
			return;
		}
		if (s.onda >= s.total) {
			// quem caiu junto com o último monstro ainda tem uns segundos para voltar e receber
			if (!l.isEmpty()) vencer(s);
		}
		else {
			s.fase = PAUSA;
			s.prazo = t + ENTRE;
		}
	}

	private static void onda(Rasgo s) {
		s.onda++;
		s.fase = ONDA;
		s.prazo = Agenda.agora();
		boolean fim = s.onda == s.total;
		List<String> tropa = TROPAS.get(s.e);
		int n = 2 + s.onda + Math.min(4, Math.max(0, gente(s, 40).size() - 1) * 2);
		s.nasceram = 0;
		for (int i = 0; i < n; i++) {
			Monstro e = Monstros.TIPOS.get(tropa.get(s.m.random.nextInt(Math.min(tropa.size(), 1 + s.onda)))).create(s.m);
			if (e == null) continue;
			double a = Math.PI * 2 * i / n;
			BlockPos q = BlockPos.ofFloored(s.c.add(Math.cos(a) * 3, 0.5, Math.sin(a) * 3));
			for (int k = 0; k < 4 && !s.m.isSpaceEmpty(Monstros.TIPOS.get(e.especie.id()).getSpawnBox(q.getX() + 0.5, q.getY(), q.getZ() + 0.5)); k++) q = q.up();
			e.refreshPositionAndAngles(q.getX() + 0.5, q.getY(), q.getZ() + 0.5, s.m.random.nextFloat() * 360, 0);
			// a última onda traz quem segura a fenda aberta
			if (fim && i == 0) Elite.tornar(e, s.nivel >= 120 ? 3 : s.nivel >= 40 ? 2 : 1, s.m.random);
			s.m.spawnEntity(e);
			s.vivos.add(e);
			s.nasceram++;
			var alvo = s.m.getClosestPlayer(e, 40);
			if (alvo != null && !alvo.isCreative()) e.setTarget(alvo);
		}
		s.barra.setName(tr("fd.barra", elemento(s.e), s.onda, s.total));
		for (PlayerEntity p : gente(s, 40)) Titulo.mostrar(p, tr("at.onda", s.onda, s.total).withColor(s.e.cor), fim ? tr("fd.guardiao").formatted(Formatting.RED) : Text.empty(), 1.5);
		Util.som(s.m, "entity.evoker.prepare_summon", s.c, 0.8, 2);
		Util.onda(s.m, s.e, s.c, 5);
	}

	private static void vencer(Rasgo s) {
		int forca = s.nivel >= 120 ? 5 : s.nivel >= 60 ? 4 : s.nivel >= 25 ? 3 : 2;
		for (PlayerEntity p : gente(s, 40)) {
			List<ItemStack> l = new ArrayList<>(Baus.premio(s.m, forca, "mundo", 0.8f));
			l.add(new ItemStack(Registries.ITEM.get(SwordMasters.id("estilhaco_fenda")), 2 + s.m.random.nextInt(2)));
			l.add(new ItemStack(Registries.ITEM.get(SwordMasters.id("moeda_alma")), 4 + forca * 2));
			for (ItemStack i : l) p.getInventory().offerOrDrop(i);
			Niveis.darXp(p, 150 + Niveis.de(p).nivel * 15);
			Missoes.anotar(p, "fenda");
			Titulo.mostrar(p, tr("fd.fechou").formatted(Formatting.GOLD), tr("fd.premio").formatted(Formatting.GREEN), 2.5);
		}
		Util.som(s.m, "+vitoria", s.c, 1, 2);
		Util.explosao(s.m, s.c.add(0, 1.6, 0));
		Util.onda(s.m, s.e, s.c, 12);
		fechar(s, null);
	}

	private static void fechar(Rasgo s, String aviso) {
		if (aviso != null) for (PlayerEntity p : gente(s, RAIO)) p.sendMessage(tr(aviso).formatted(Formatting.GRAY), false);
		s.barra.clearPlayers();
		s.vivos.forEach(LivingEntity::discard);
		Util.anel(s.m, s.e.cor, s.c, 4);
		ABERTAS.remove(s);
	}

	public static void limpar() {
		ABERTAS.clear();
	}
}
