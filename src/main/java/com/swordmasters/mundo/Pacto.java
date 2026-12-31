package com.swordmasters.mundo;

import com.swordmasters.Agenda;
import com.swordmasters.Barra;
import com.swordmasters.Elemento;
import com.swordmasters.SwordMasters;
import com.swordmasters.Titulo;
import com.swordmasters.Util;
import com.swordmasters.monstro.Monstro;
import com.swordmasters.nivel.Ficha;
import com.swordmasters.nivel.Missoes;
import com.swordmasters.nivel.Niveis;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.entity.boss.ServerBossBar;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.Rarity;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;

/** O pacto entre dois amigos: missões que só se cumprem a dois, um elo que cresce e deixa os dois mais fortes juntos, e o chamado até o parceiro. */
public final class Pacto {
	/** Tudo o que uma missão em dupla pode pedir. */
	public static final List<String> TIPOS = List.of("cacar", "juntos", "aparos", "costas", "compasso", "pressa", "elite", "chefe");
	private static final int PERTO = 24, VALE = 60 * 20, PRAZO = 10 * 60 * 20, PAUSA = 90 * 20, CHAMADO = 180 * 20;

	private record Convite(UUID de, long ate) {}

	/** Uma dupla que está no jogo agora. */
	private static final class Par {
		final UUID a, b;
		String tipo = "";
		int meta, feito;
		final int[] cada = new int[2];
		long ate, proxima;
		String ultimo = "";
		final ServerBossBar barra = new ServerBossBar(Text.empty(), BossBar.Color.PINK, BossBar.Style.NOTCHED_10);

		Par(UUID a, UUID b) {
			this.a = a;
			this.b = b;
		}

		int lado(PlayerEntity p) {
			return p.getUuid().equals(a) ? 0 : 1;
		}
	}

	private static final Map<UUID, Convite> CONVITES = new HashMap<>();
	private static final Map<UUID, Par> PARES = new HashMap<>();
	private static final Map<UUID, Long> CHAMOU = new HashMap<>();
	/** Quem bateu em cada inimigo e quando: {primeiro, segundo}. */
	private static final Map<LivingEntity, long[]> BATEU = new WeakHashMap<>();
	public static Item item;

	private Pacto() {}

	private static MutableText tr(String k, Object... n) {
		return Text.translatable("swordmasters.pacto." + k, n);
	}

	public static void registrar() {
		item = Registry.register(Registries.ITEM, SwordMasters.id("pacto_dupla"), new Item(new Item.Settings().maxCount(1).rarity(Rarity.UNCOMMON)) {
			@Override
			public ActionResult useOnEntity(ItemStack s, PlayerEntity p, LivingEntity e, Hand h) {
				if (!(e instanceof PlayerEntity q)) return ActionResult.PASS;
				if (p instanceof ServerPlayerEntity a && q instanceof ServerPlayerEntity b) tocar(a, b);
				return ActionResult.success(p.getWorld().isClient);
			}

			@Override
			public TypedActionResult<ItemStack> use(World m, PlayerEntity p, Hand h) {
				if (p instanceof ServerPlayerEntity a) {
					if (a.isSneaking()) mostrar(a);
					else chamar(a);
				}
				return TypedActionResult.success(p.getStackInHand(h), m.isClient);
			}

			@Override
			public void appendTooltip(ItemStack s, TooltipContext c, List<Text> l, net.minecraft.item.tooltip.TooltipType t) {
				for (int i = 0; i < 3; i++) l.add(tr("dica" + i).formatted(Formatting.GRAY));
			}
		});
	}

	// ---------- quem é o par ----------
	public static UUID com(Ficha f) {
		return f.pacto.containsUuid("com") ? f.pacto.getUuid("com") : null;
	}

	public static int feitas(Ficha f) {
		return f.pacto.getInt("n");
	}

	/** O elo vai de 0 a 10: sobe a cada três missões em dupla. */
	public static int elo(Ficha f) {
		return Math.min(10, feitas(f) / 3);
	}

	/** O parceiro, se ele estiver no jogo e o pacto valer dos dois lados. */
	public static ServerPlayerEntity parceiro(PlayerEntity p) {
		if (!(p instanceof ServerPlayerEntity) || p.getServer() == null) return null;
		UUID u = com(Niveis.de(p));
		ServerPlayerEntity q = u == null ? null : p.getServer().getPlayerManager().getPlayer(u);
		return q != null && p.getUuid().equals(com(Niveis.de(q))) ? q : null;
	}

	public static boolean juntos(PlayerEntity p, double raio) {
		ServerPlayerEntity q = parceiro(p);
		return q != null && p.isAlive() && q.isAlive() && q.getWorld() == p.getWorld() && q.squaredDistanceTo(p) < raio * raio;
	}

	/** Lado a lado, cada um bate mais forte: 2% e mais 1% por elo. */
	public static float danoCausado(PlayerEntity p, LivingEntity alvo, float n) {
		if (!juntos(p, PERTO)) return n;
		bateu(p, alvo);
		return n * (1.02f + 0.01f * elo(Niveis.de(p)));
	}

	public static float danoRecebido(PlayerEntity p, float n) {
		return juntos(p, PERTO) ? n * (0.98f - 0.01f * elo(Niveis.de(p))) : n;
	}

	// ---------- fazer e desfazer ----------
	public static void tocar(ServerPlayerEntity p, ServerPlayerEntity q) {
		if (p == q) return;
		Ficha f = Niveis.de(p), g = Niveis.de(q);
		if (q.getUuid().equals(com(f))) {
			if (p.isSneaking()) desfazer(p);
			else mostrar(p);
			return;
		}
		if (com(f) != null || com(g) != null) {
			Barra.avisar(p, tr(com(f) != null ? "ja.voce" : "ja.ele", com(f) != null ? f.pacto.getString("nome") : q.getName()));
			return;
		}
		Convite c = CONVITES.get(p.getUuid());
		if (c != null && c.de.equals(q.getUuid()) && c.ate > Agenda.agora()) {
			CONVITES.remove(p.getUuid());
			selar(p, q);
			return;
		}
		CONVITES.put(q.getUuid(), new Convite(p.getUuid(), Agenda.agora() + VALE));
		Barra.avisar(p, tr("mandou", q.getName()));
		q.sendMessage(tr("convite", p.getName()).formatted(Formatting.LIGHT_PURPLE), false);
		if (!q.getInventory().contains(new ItemStack(item))) q.getInventory().offerOrDrop(new ItemStack(item));
		Util.som(p.getServerWorld(), "block.note_block.bell", q.getPos(), 1.4, 1);
	}

	public static void selar(ServerPlayerEntity p, ServerPlayerEntity q) {
		for (ServerPlayerEntity[] x : new ServerPlayerEntity[][]{{p, q}, {q, p}}) {
			Ficha f = Niveis.de(x[0]);
			// voltar para o mesmo amigo não apaga o elo; trocar de parceiro começa de novo
			boolean mesmo = f.pacto.containsUuid("antes") && f.pacto.getUuid("antes").equals(x[1].getUuid());
			NbtCompound n = new NbtCompound();
			n.putUuid("com", x[1].getUuid());
			n.putString("nome", x[1].getNameForScoreboard());
			n.putInt("n", mesmo ? f.pacto.getInt("n") : 0);
			f.pacto = n;
			Missoes.anotar(x[0], "pacto");
			Niveis.salvar(x[0]);
			Titulo.mostrar(x[0], tr("selado").formatted(Formatting.LIGHT_PURPLE), tr("selado.sub", x[1].getName()).formatted(Formatting.GRAY), 3);
		}
		ServerWorld m = p.getServerWorld();
		Vec3d meio = p.getPos().lerp(q.getPos(), 0.5);
		Util.onda(m, Elemento.LUZ, meio, 4);
		m.spawnParticles(net.minecraft.particle.ParticleTypes.HEART, meio.x, meio.y + 1.6, meio.z, 14, 0.8, 0.5, 0.8, 0);
		Util.som(m, "+missao", meio, 1, 1);
		Par x = par(p, q);
		x.proxima = Agenda.agora() + 200;
	}

	public static void desfazer(ServerPlayerEntity p) {
		ServerPlayerEntity q = parceiro(p);
		for (ServerPlayerEntity x : new ServerPlayerEntity[]{p, q}) if (x != null) {
			Ficha f = Niveis.de(x);
			NbtCompound n = new NbtCompound();
			n.putUuid("antes", com(f));
			n.putInt("n", feitas(f));
			f.pacto = n;
			Niveis.salvar(x);
			x.sendMessage(tr("desfeito").formatted(Formatting.GRAY), false);
			encerrar(PARES.get(x.getUuid()));
		}
	}

	private static void encerrar(Par x) {
		if (x == null) return;
		x.barra.clearPlayers();
		PARES.remove(x.a);
		PARES.remove(x.b);
	}

	public static void mostrar(ServerPlayerEntity p) {
		Ficha f = Niveis.de(p);
		if (com(f) == null) {
			Barra.avisar(p, tr("sem"));
			return;
		}
		int e = elo(f);
		p.sendMessage(tr("estado", f.pacto.getString("nome"), feitas(f), e, 2 + e).formatted(Formatting.LIGHT_PURPLE), false);
	}

	/** Usado no ar, leva até o parceiro depois de três segundos parado. */
	public static void chamar(ServerPlayerEntity p) {
		ServerPlayerEntity q = parceiro(p);
		if (com(Niveis.de(p)) == null) {
			Barra.avisar(p, tr("sem"));
			return;
		}
		if (q == null) {
			Barra.avisar(p, tr("fora", Niveis.de(p).pacto.getString("nome")));
			return;
		}
		if (Coliseu.impede(p) != null || Coliseu.impede(q) != null) {
			Barra.avisar(p, tr("ocupado"));
			return;
		}
		long falta = CHAMOU.getOrDefault(p.getUuid(), 0L) - Agenda.agora();
		if (falta > 0 && !p.isCreative()) {
			Barra.avisar(p, tr("espera", (falta + 19) / 20));
			return;
		}
		Vec3d o = p.getPos();
		float vida = p.getHealth();
		CHAMOU.put(p.getUuid(), Agenda.agora() + 80);
		Barra.avisar(p, tr("indo", q.getName()));
		Util.som(p.getServerWorld(), "block.beacon.power_select", o, 1.3, 1);
		Agenda.repetir(6, 10, i -> {
			if (vale(p)) Util.circulo(p.getServerWorld(), Elemento.LUZ, p.getPos(), 1.6 - i * 0.2, 12, 0.1 + i * 0.3);
		});
		Agenda.depois(60, () -> {
			if (!vale(p) || !vale(q) || p.getPos().squaredDistanceTo(o) > 1.5 || p.getHealth() < vida || Coliseu.impede(p) != null || Coliseu.impede(q) != null) {
				if (!p.isRemoved()) Barra.avisar(p, tr("quebrou"));
				return;
			}
			CHAMOU.put(p.getUuid(), Agenda.agora() + CHAMADO);
			Util.som(p.getServerWorld(), "entity.enderman.teleport", o, 1, 1);
			p.stopRiding();
			p.teleport(q.getServerWorld(), q.getX(), q.getY(), q.getZ(), q.getYaw(), q.getPitch());
			Util.onda(q.getServerWorld(), Elemento.LUZ, q.getPos(), 3);
			Util.som(q.getServerWorld(), "entity.enderman.teleport", q.getPos(), 1.2, 1);
		});
	}

	private static boolean vale(ServerPlayerEntity p) {
		return !p.isRemoved() && p.isAlive() && !p.isDisconnected();
	}

	// ---------- as missões ----------
	private static Par par(ServerPlayerEntity p, ServerPlayerEntity q) {
		Par x = PARES.get(p.getUuid());
		if (x != null && PARES.get(q.getUuid()) == x) return x;
		encerrar(x);
		encerrar(PARES.get(q.getUuid()));
		x = p.getUuid().compareTo(q.getUuid()) < 0 ? new Par(p.getUuid(), q.getUuid()) : new Par(q.getUuid(), p.getUuid());
		x.proxima = Agenda.agora() + 400;
		PARES.put(x.a, x);
		PARES.put(x.b, x);
		return x;
	}

	private static int meta(String tipo, int elo) {
		return switch (tipo) {
			case "cacar" -> 12 + elo * 2;
			case "juntos" -> 6 + elo;
			case "aparos" -> 6;
			case "costas" -> 45;
			case "compasso" -> 12 + elo;
			case "pressa" -> 8 + elo;
			default -> 1;
		};
	}

	public static void comecar(ServerPlayerEntity p, ServerPlayerEntity q, String tipo) {
		Par x = par(p, q);
		x.tipo = tipo;
		x.meta = meta(tipo, elo(Niveis.de(p)));
		x.feito = x.cada[0] = x.cada[1] = 0;
		x.ate = Agenda.agora() + (tipo.equals("pressa") ? 120 * 20 : PRAZO);
		for (ServerPlayerEntity y : new ServerPlayerEntity[]{p, q}) {
			Titulo.mostrar(y, tr("nova").formatted(Formatting.LIGHT_PURPLE), tr("m." + tipo, x.meta).formatted(Formatting.WHITE), 3.5);
			Util.som(y.getServerWorld(), "block.bell.use", y.getPos(), 1.3, 0.8);
			x.barra.addPlayer(y);
		}
		pintar(x);
	}

	private static void pintar(Par x) {
		long s = Math.max(0, x.ate - Agenda.agora()) / 20;
		x.barra.setName(tr("barra", tr("m." + x.tipo, x.meta), Math.min(x.feito, x.meta), x.meta, s / 60, String.format("%02d", s % 60)));
		x.barra.setPercent(Math.min(1, (float) x.feito / Math.max(1, x.meta)));
	}

	private static void somar(Par x, int n) {
		x.feito += n;
		pintar(x);
	}

	private static Par ativo(PlayerEntity p, String... tipos) {
		Par x = PARES.get(p.getUuid());
		return x != null && !x.tipo.isEmpty() && List.of(tipos).contains(x.tipo) && juntos(p, PERTO) ? x : null;
	}

	/** Os dois golpes no mesmo inimigo contam para "juntos" e, quase no mesmo instante, para "compasso". */
	private static void bateu(PlayerEntity p, LivingEntity alvo) {
		Par x = ativo(p, "juntos", "compasso");
		if (x == null || !(alvo instanceof Monster)) return;
		long[] t = BATEU.computeIfAbsent(alvo, k -> new long[]{-9999, -9999});
		int eu = x.lado(p);
		long agora = Agenda.agora();
		t[eu] = agora;
		if (x.tipo.equals("compasso") && agora - t[1 - eu] <= 20) {
			t[0] = t[1] = -9999;
			somar(x, 1);
			if (p.getWorld() instanceof ServerWorld m) {
				Util.anel(m, 0xFF9AD8, alvo.getPos(), 1.6);
				Util.som(m, "block.note_block.bell", alvo.getPos(), 1 + 0.08 * Math.min(10, x.feito), 0.8);
			}
		}
	}

	public static void aparou(PlayerEntity p) {
		Par x = ativo(p, "aparos");
		if (x == null) return;
		// metade é de cada um: um só não cumpre pelos dois
		int eu = x.lado(p);
		if (x.cada[eu] >= x.meta / 2) return;
		x.cada[eu]++;
		somar(x, 1);
	}

	public static void morreu(LivingEntity morto, DamageSource fonte) {
		if (morto instanceof ServerPlayerEntity p) {
			Par x = PARES.get(p.getUuid());
			if (x != null && !x.tipo.isEmpty() && !x.tipo.equals("chefe")) falhar(p.getServer(), x);
			return;
		}
		if (!(fonte.getAttacker() instanceof PlayerEntity p) || !(morto instanceof Monster)) return;
		Par x = ativo(p, "cacar", "pressa", "juntos", "elite", "chefe");
		if (x == null) return;
		switch (x.tipo) {
			case "cacar", "pressa" -> somar(x, 1);
			case "juntos" -> {
				long[] t = BATEU.get(morto);
				if (t != null && Agenda.agora() - Math.min(t[0], t[1]) < 200) somar(x, 1);
			}
			case "elite" -> {
				if (morto instanceof Monstro m && m.elite() > 0) somar(x, 1);
			}
			default -> {
				if (com.swordmasters.equipamento.Bonus.chefe(morto)) somar(x, 1);
			}
		}
	}

	private static void falhar(MinecraftServer s, Par x) {
		x.tipo = "";
		x.barra.clearPlayers();
		x.proxima = Agenda.agora() + 60 * 20;
		for (UUID u : List.of(x.a, x.b)) {
			ServerPlayerEntity p = s.getPlayerManager().getPlayer(u);
			if (p != null) Barra.avisar(p, tr("falhou").formatted(Formatting.GRAY));
		}
	}

	private static void vencer(ServerPlayerEntity p, ServerPlayerEntity q, Par x) {
		String tipo = x.tipo;
		x.ultimo = tipo;
		x.tipo = "";
		x.barra.clearPlayers();
		x.proxima = Agenda.agora() + PAUSA;
		for (ServerPlayerEntity y : new ServerPlayerEntity[]{p, q}) {
			Ficha f = Niveis.de(y);
			int antes = elo(f);
			f.pacto.putInt("n", feitas(f) + 1);
			int e = elo(f), dobro = tipo.equals("chefe") ? 3 : tipo.equals("elite") ? 2 : 1;
			y.getInventory().offerOrDrop(new ItemStack(Registries.ITEM.get(SwordMasters.id("elo_ouro")), dobro));
			y.getInventory().offerOrDrop(new ItemStack(Registries.ITEM.get(SwordMasters.id("moeda_alma")), (4 + e) * dobro));
			Niveis.darXp(y, (60 + 6 * f.nivel) * dobro);
			Niveis.salvar(y);
			Titulo.mostrar(y, tr("cumprida").formatted(Formatting.GOLD), e > antes ? tr("subiu", e, 2 + e).formatted(Formatting.LIGHT_PURPLE) : tr("premio", dobro, (4 + e) * dobro).formatted(Formatting.GRAY), 3);
			Util.som(y.getServerWorld(), e > antes ? "+nivel" : "+missao", y.getPos(), 1, 1);
			Util.onda(y.getServerWorld(), Elemento.LUZ, y.getPos(), 4);
		}
	}

	/** A cada segundo. */
	public static void passar(MinecraftServer s) {
		List<Par> vistos = new ArrayList<>();
		for (ServerPlayerEntity p : s.getPlayerManager().getPlayerList()) {
			ServerPlayerEntity q = parceiro(p);
			if (q == null) {
				Par x = PARES.get(p.getUuid());
				if (x != null) encerrar(x);
				continue;
			}
			Par x = par(p, q);
			if (vistos.contains(x)) continue;
			vistos.add(x);
			if (x.tipo.isEmpty()) {
				boolean livres = Coliseu.impede(p) == null && Coliseu.impede(q) == null;
				if (Agenda.agora() < x.proxima || !juntos(p, PERTO) || !livres) continue;
				List<String> l = new ArrayList<>(TIPOS);
				l.remove(x.ultimo);
				if (Math.min(Niveis.de(p).nivel, Niveis.de(q).nivel) < 25) l.remove("chefe");
				comecar(p, q, l.get(p.getRandom().nextInt(l.size())));
				continue;
			}
			if (x.tipo.equals("costas") && juntos(p, 5) && !p.getWorld().getEntitiesByClass(LivingEntity.class, p.getBoundingBox().expand(12), e -> e instanceof Monster && e.isAlive()).isEmpty()) x.feito++;
			if (x.feito >= x.meta) vencer(p, q, x);
			else if (Agenda.agora() > x.ate) falhar(s, x);
			else pintar(x);
		}
	}

	/** Para os testes: o que está valendo agora e quanto já foi. */
	public static String tipo(PlayerEntity p) {
		Par x = PARES.get(p.getUuid());
		return x == null ? "" : x.tipo;
	}

	public static int feito(PlayerEntity p) {
		Par x = PARES.get(p.getUuid());
		return x == null ? 0 : x.feito;
	}

	public static void esquecer(UUID id) {
		encerrar(PARES.get(id));
		CONVITES.remove(id);
	}

	public static void limpar() {
		CONVITES.clear();
		PARES.clear();
		CHAMOU.clear();
		BATEU.clear();
	}
}
