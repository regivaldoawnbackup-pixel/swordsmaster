package com.swordmasters.mundo;

import com.swordmasters.Agenda;
import com.swordmasters.Barra;
import com.swordmasters.Elemento;
import com.swordmasters.SwordMasters;
import com.swordmasters.Titulo;
import com.swordmasters.Util;
import com.swordmasters.monstro.Monstro;
import com.swordmasters.monstro.Monstros;
import com.swordmasters.monstro.Tita;
import com.swordmasters.nivel.Ficha;
import com.swordmasters.nivel.Niveis;
import com.swordmasters.vila.Loja;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.Rarity;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Difficulty;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** O Berrante das Eras leva o grupo à beira do abismo onde o Titã dorme. */
public final class Despertar {
	private static final int LONGE = 12000, VAGAS = 4, CHAO = 40, SOBE = 70;

	private static final class Luta {
		final int vaga;
		final ServerWorld m;
		final BlockPos c;
		final List<UUID> gente = new ArrayList<>();
		final long desde = Agenda.agora();
		Tita tita;
		long fim;

		Luta(int vaga, ServerWorld m) {
			this.vaga = vaga;
			this.m = m;
			c = new BlockPos(vaga * 400, CHAO, LONGE);
		}

		Vec3d meio() {
			return new Vec3d(c.getX() + 0.5, CHAO + 1, c.getZ() + 0.5);
		}
	}

	private static final List<Luta> LUTAS = new ArrayList<>();
	public static Item berrante;

	private Despertar() {}

	private static MutableText tr(String k, Object... a) {
		return Text.translatable("swordmasters.tt." + k, a);
	}

	public static void registrar() {
		berrante = Registry.register(Registries.ITEM, SwordMasters.id("berrante_eras"), new Item(new Item.Settings().maxCount(16).rarity(Rarity.EPIC)) {
			@Override
			public TypedActionResult<ItemStack> use(World m, PlayerEntity p, Hand h) {
				ItemStack s = p.getStackInHand(h);
				if (p instanceof ServerPlayerEntity j && entrar(j)) s.decrementUnlessCreative(1, p);
				return TypedActionResult.success(s, m.isClient);
			}

			@Override
			public void appendTooltip(ItemStack s, TooltipContext c, List<Text> l, net.minecraft.item.tooltip.TooltipType t) {
				l.add(tr("dica").formatted(Formatting.GRAY));
				l.add(tr("dica2").formatted(Formatting.DARK_GRAY));
			}
		});
	}

	private static Luta de(PlayerEntity p) {
		for (Luta l : LUTAS) if (l.gente.contains(p.getUuid())) return l;
		return null;
	}

	public static boolean dentro(PlayerEntity p) {
		return de(p) != null;
	}

	/** O Titã da luta em que a pessoa está; para os testes. */
	public static Tita tita(PlayerEntity p) {
		Luta l = de(p);
		return l == null ? null : l.tita;
	}

	private static List<ServerPlayerEntity> gente(Luta l) {
		List<ServerPlayerEntity> r = new ArrayList<>();
		for (UUID id : l.gente) if (l.m.getServer().getPlayerManager().getPlayer(id) instanceof ServerPlayerEntity p) r.add(p);
		return r;
	}

	private static String impede(PlayerEntity p) {
		return p.getWorld().getDifficulty() == Difficulty.PEACEFUL ? "paz" : !p.isAlive() || p.isSpectator() || Masmorra.dentro(p) || Duelo.fase(p) >= 0 || Historia.dentro(p) || de(p) != null || p.getWorld().getRegistryKey() == Masmorra.MUNDO ? "ocupado" : null;
	}

	// ---------- a arena ----------
	public static void montar(ServerWorld m, BlockPos c) {
		for (Entity e : m.getOtherEntities(null, new Box(c).expand(50, 40, 50), e -> !(e instanceof PlayerEntity))) e.discard();
		int r = 40;
		PecaPlanta.por(m, Planta.de("arena_tita"), c, new BlockBox(c.getX() - r, c.getY() - 30, c.getZ() - r, c.getX() + r, c.getY() + 40, c.getZ() + r));
	}

	/** Onde ficam os pés dele, com a arena em c. */
	public static Vec3d pes(BlockPos c) {
		return new Vec3d(c.getX() + 0.5, c.getY() + 1 - Tita.CHAO, c.getZ() + 0.5 - Tita.LONGE);
	}

	public static boolean entrar(ServerPlayerEntity p) {
		ServerWorld m = p.getServer().getWorld(Masmorra.MUNDO);
		int vaga = 0;
		while (true) {
			int v = vaga;
			if (LUTAS.stream().noneMatch(l -> l.vaga == v)) break;
			vaga++;
		}
		String nao = impede(p) != null ? impede(p) : m == null || vaga >= VAGAS ? "cheia" : null;
		if (nao != null) {
			Barra.avisar(p, Text.translatable("swordmasters.hi.nao." + nao));
			return false;
		}
		Luta l = new Luta(vaga, m);
		montar(m, l.c);
		LUTAS.add(l);
		List<ServerPlayerEntity> g = new ArrayList<>(p.getServerWorld().getPlayers(q -> q != p && q.squaredDistanceTo(p) <= 100 && impede(q) == null));
		g.add(0, p);
		int i = 0;
		for (ServerPlayerEntity q : g) {
			Ficha f = Niveis.de(q);
			f.volta = q.getServerWorld().getRegistryKey().getValue() + " " + q.getX() + " " + q.getY() + " " + q.getZ() + " " + q.getYaw();
			l.gente.add(q.getUuid());
			Niveis.salvar(q);
			q.closeHandledScreen();
			q.stopRiding();
			q.fallDistance = 0;
			Util.efeitoOculto(q, StatusEffects.RESISTANCE, 7, 4);
			q.teleport(m, l.meio().x + (i + 1) / 2 * (i % 2 == 0 ? 2 : -2), CHAO + 1, l.meio().z + 9, 180, -8);
			Titulo.mostrar(q, tr("chamado").formatted(Formatting.AQUA), tr("chamado.sub").formatted(Formatting.GRAY), 3);
			i++;
		}
		Util.som(m, "+berrante", l.meio(), 0.5, 5);
		Agenda.depois(50, () -> {
			if (LUTAS.contains(l)) erguer(l);
		});
		return true;
	}

	/** Ele sobe do abismo, e a arena treme. */
	private static void erguer(Luta l) {
		Vec3d q = pes(l.c);
		if (!(Monstros.TIPOS.get("tita_eras").create(l.m) instanceof Tita t)) return;
		t.refreshPositionAndAngles(q.x, q.y - 30, q.z, 0, 0);
		t.setAiDisabled(true);
		l.tita = t;
		l.m.spawnEntity(t);
		Util.som(l.m, "entity.warden.emerge", l.meio(), 0.5, 5);
		Agenda.repetir(SOBE, 1, i -> {
			double k = (i + 1) / (double) SOBE, s = 1 - Math.pow(1 - k, 3);
			t.setPosition(q.x, q.y - 30 * (1 - s), q.z);
			if (i % 6 == 0) {
				l.m.spawnParticles(net.minecraft.particle.ParticleTypes.CAMPFIRE_COSY_SMOKE, q.x, CHAO + 1, q.z + 5, 24, 8, 0.6, 3, 0.03);
				Util.som(l.m, "block.deepslate.break", l.meio(), 0.4, 3);
			}
		});
		Agenda.depois(SOBE + 4, () -> {
			if (!LUTAS.contains(l) || t.isRemoved()) return;
			t.setPosition(q.x, q.y, q.z);
			t.setAiDisabled(false);
			Util.som(l.m, "entity.ender_dragon.growl", l.meio(), 0.5, 5);
			for (ServerPlayerEntity p : gente(l)) {
				Titulo.mostrar(p, Text.translatable("entity.swordmasters.tita_eras").formatted(Formatting.GOLD), tr("sub").formatted(Formatting.GRAY), 3);
				p.sendMessage(tr("como").formatted(Formatting.YELLOW), false);
			}
		});
	}

	/** A cada 10 ticks. */
	public static void passar() {
		for (Luta l : List.copyOf(LUTAS)) cuidar(l);
	}

	private static void cuidar(Luta l) {
		long t = Agenda.agora();
		for (ServerPlayerEntity p : gente(l)) {
			if (p.getServerWorld() != l.m) {
				if (t - l.desde > 60) l.gente.remove(p.getUuid());
			} else if (p.getY() < CHAO - 5 || p.squaredDistanceTo(l.meio()) > 60 * 60) {
				Vec3d q = l.meio();
				p.fallDistance = 0;
				p.teleport(l.m, q.x, q.y, q.z + 6, 180, 0);
				if (l.fim == 0) p.damage(l.m.getDamageSources().outOfWorld(), p.getMaxHealth() * 0.15f);
				Barra.avisar(p, tr("caiu"));
			}
		}
		if (l.gente.isEmpty()) {
			fechar(l);
			return;
		}
		if (l.fim > 0) {
			if (t > l.fim) {
				for (ServerPlayerEntity p : gente(l)) sair(l, p);
				fechar(l);
			}
			return;
		}
		if (l.tita != null && (l.tita.isDead() || l.tita.isRemoved())) vencer(l);
	}

	private static void vencer(Luta l) {
		l.fim = Agenda.agora() + 260;
		for (Monstro e : l.m.getEntitiesByClass(Monstro.class, new Box(l.c).expand(40), e -> e != l.tita && e.isAlive() && !Monstros.aliado(e.especie.id()))) e.discard();
		for (ServerPlayerEntity p : gente(l)) {
			Ficha f = Niveis.de(p);
			boolean novo = f.fez.add("tita_eras");
			p.getInventory().offerOrDrop(new ItemStack(Loja.item("coracao_eras"), novo ? 2 : 1));
			p.getInventory().offerOrDrop(new ItemStack(Loja.item("moeda_alma"), novo ? 60 : 30));
			if (novo) p.getInventory().offerOrDrop(new ItemStack(Loja.item("coracao_vida"), 2));
			p.setHealth(p.getMaxHealth());
			p.sendMessage(tr("volta").formatted(Formatting.GREEN), false);
			Niveis.salvar(p);
		}
		Util.onda(l.m, Elemento.LUZ, l.meio(), 14);
	}

	private static void sair(Luta l, ServerPlayerEntity p) {
		l.gente.remove(p.getUuid());
		Masmorra.voltar(p);
		Niveis.salvar(p);
	}

	private static void fechar(Luta l) {
		LUTAS.remove(l);
		if (l.tita != null && !l.tita.isRemoved()) l.tita.discard();
	}

	/** Cair na luta não mata: a pessoa volta para onde estava. Devolve true se era o caso. */
	public static boolean caiu(PlayerEntity p) {
		Luta l = de(p);
		if (l == null) return false;
		p.setHealth(Math.max(1, p.getMaxHealth() / 2));
		p.extinguish();
		Agenda.depois(1, () -> {
			if (de(p) != l || !(p instanceof ServerPlayerEntity j)) return;
			sair(l, j);
			Titulo.mostrar(p, tr("perdeu").formatted(Formatting.RED), tr("perdeu.sub").formatted(Formatting.GRAY), 3);
			if (l.gente.isEmpty()) fechar(l);
		});
		return true;
	}

	public static void esquecer(PlayerEntity p) {
		Luta l = de(p);
		if (l == null) return;
		l.gente.remove(p.getUuid());
		if (l.gente.isEmpty()) fechar(l);
	}

	public static void limpar() {
		LUTAS.clear();
	}
}
