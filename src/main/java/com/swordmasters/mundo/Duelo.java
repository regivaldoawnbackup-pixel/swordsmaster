package com.swordmasters.mundo;

import com.swordmasters.Agenda;
import com.swordmasters.Barra;
import com.swordmasters.Elemento;
import com.swordmasters.Mana;
import com.swordmasters.SwordMasters;
import com.swordmasters.Titulo;
import com.swordmasters.Util;
import com.swordmasters.nivel.Ficha;
import com.swordmasters.nivel.Niveis;
import com.swordmasters.vila.Loja;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.entity.boss.ServerBossBar;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.Rarity;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.PersistentState;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** Arena de duelo: dois jogadores, uma sala só deles, aposta em Moedas das Almas e um ranking. Ninguém morre nem perde item. */
public final class Duelo {
	public static final List<Integer> APOSTAS = List.of(0, 5, 10, 25, 50, 100);
	public static final int CONTAGEM = 0, LUTA = 1, FIM = 2, VAGAS = 4, TEMPO = 180 * 20;
	/** No duelo os golpes valem bem menos: a luta dura mais do que três pancadas. */
	private static final float DANO = 0.4f, MAIOR_GOLPE = 0.12f;
	private static final int VALE = 60 * 20, ESPERA = 100, DESPEDE = 90, LONGE = 4000;

	/** Servidor -> tela: quem está no jogo, o convite que chegou e o ranking. */
	public record Abrir(NbtCompound dados) implements CustomPayload {
		public static final Id<Abrir> ID = new Id<>(SwordMasters.id("duelo"));
		public static final PacketCodec<RegistryByteBuf, Abrir> CODEC = PacketCodecs.NBT_COMPOUND.xmap(Abrir::new, Abrir::dados).cast();

		@Override
		public Id<? extends CustomPayload> getId() {
			return ID;
		}
	}

	private record Convite(UUID de, String nome, int aposta, long ate) {}

	public static final class Nota {
		public String nome = "";
		public int pontos = 1000, vitorias, derrotas, empates;
	}

	private static final class Dados extends PersistentState {
		final Map<UUID, Nota> notas = new HashMap<>();
		/** O que cada um pôs numa luta que ainda não acabou: volta se o servidor cair no meio. */
		final Map<UUID, Integer> presas = new HashMap<>();

		static Dados ler(NbtCompound n, RegistryWrapper.WrapperLookup r) {
			Dados d = new Dados();
			for (NbtElement e : n.getList("notas", NbtElement.COMPOUND_TYPE)) if (e instanceof NbtCompound c) {
				Nota x = new Nota();
				x.nome = c.getString("nome");
				x.pontos = c.getInt("pontos");
				x.vitorias = c.getInt("v");
				x.derrotas = c.getInt("d");
				x.empates = c.getInt("e");
				d.notas.put(c.getUuid("id"), x);
			}
			NbtCompound p = n.getCompound("presas");
			for (String k : p.getKeys()) d.presas.put(UUID.fromString(k), p.getInt(k));
			return d;
		}

		@Override
		public NbtCompound writeNbt(NbtCompound n, RegistryWrapper.WrapperLookup r) {
			NbtList l = new NbtList();
			notas.forEach((id, x) -> {
				NbtCompound c = new NbtCompound();
				c.putUuid("id", id);
				c.putString("nome", x.nome);
				c.putInt("pontos", x.pontos);
				c.putInt("v", x.vitorias);
				c.putInt("d", x.derrotas);
				c.putInt("e", x.empates);
				l.add(c);
			});
			n.put("notas", l);
			NbtCompound p = new NbtCompound();
			presas.forEach((k, v) -> p.putInt(k.toString(), v));
			n.put("presas", p);
			return n;
		}
	}

	private static final class Luta {
		final int vaga, aposta;
		final ServerWorld m;
		final BlockPos c;
		final UUID[] quem = new UUID[2];
		final String[] nome = new String[2];
		final float[] vida = new float[2];
		final ServerBossBar[] barra = {new ServerBossBar(Text.empty(), BossBar.Color.BLUE, BossBar.Style.NOTCHED_10), new ServerBossBar(Text.empty(), BossBar.Color.RED, BossBar.Style.NOTCHED_10)};
		int fase = CONTAGEM;
		long desde = Agenda.agora();
		final Set<UUID> dentro = new HashSet<>();

		Luta(int vaga, ServerWorld m, int aposta) {
			this.vaga = vaga;
			this.m = m;
			this.aposta = aposta;
			c = new BlockPos(vaga * 400, Masmorra.CHAO, LONGE);
		}

		ServerPlayerEntity p(int i) {
			return m.getServer().getPlayerManager().getPlayer(quem[i]);
		}

		int lado(PlayerEntity p) {
			return p.getUuid().equals(quem[0]) ? 0 : p.getUuid().equals(quem[1]) ? 1 : -1;
		}
	}

	private static final PersistentState.Type<Dados> TIPO = new PersistentState.Type<>(Dados::new, Dados::ler, null);
	private static final Map<Integer, Luta> LUTAS = new HashMap<>();
	private static final Map<UUID, Convite> CONVITES = new HashMap<>();
	public static Item luva;

	private Duelo() {}

	private static MutableText tr(String k, Object... a) {
		return Text.translatable("swordmasters.du." + k, a);
	}

	private static Dados dados(MinecraftServer s) {
		return s.getOverworld().getPersistentStateManager().getOrCreate(TIPO, "swordmasters_duelos");
	}

	public static Nota nota(MinecraftServer s, UUID id) {
		return dados(s).notas.computeIfAbsent(id, k -> new Nota());
	}

	public static void registrar() {
		PayloadTypeRegistry.playS2C().register(Abrir.ID, Abrir.CODEC);
		luva = Registry.register(Registries.ITEM, SwordMasters.id("luva_desafio"), new Item(new Item.Settings().maxCount(1).rarity(Rarity.UNCOMMON)) {
			@Override
			public ActionResult useOnEntity(ItemStack s, PlayerEntity p, LivingEntity e, Hand h) {
				if (!(e instanceof PlayerEntity q)) return ActionResult.PASS;
				if (p instanceof ServerPlayerEntity a) abrir(a, q.getNameForScoreboard());
				return ActionResult.success(p.getWorld().isClient);
			}

			@Override
			public TypedActionResult<ItemStack> use(World m, PlayerEntity p, Hand h) {
				if (p instanceof ServerPlayerEntity a) abrir(a, "");
				return TypedActionResult.success(p.getStackInHand(h), m.isClient);
			}

			@Override
			public void appendTooltip(ItemStack s, TooltipContext c, List<Text> l, net.minecraft.item.tooltip.TooltipType t) {
				l.add(tr("dica").formatted(Formatting.GRAY));
			}
		});
		CommandRegistrationCallback.EVENT.register((d, r, a) -> {
			var raiz = CommandManager.literal("duelo").executes(c -> {
				abrir(c.getSource().getPlayerOrThrow(), "");
				return 1;
			});
			for (String k : List.of("aceitar", "recusar", "desistir")) raiz.then(CommandManager.literal(k).executes(c -> {
				agir(c.getSource().getPlayerOrThrow(), k, "");
				return 1;
			}));
			d.register(raiz);
		});
		// com o servidor fechando no meio da luta, cada um leva de volta o que apostou
		ServerLifecycleEvents.SERVER_STOPPING.register(s -> List.copyOf(LUTAS.values()).forEach(l -> {
			if (l.fase != FIM) encerrar(l, -2);
			fechar(l);
		}));
	}

	// ---------- desafio ----------
	private static Luta de(PlayerEntity p) {
		for (Luta l : LUTAS.values()) if (l.lado(p) >= 0) return l;
		return null;
	}

	public static boolean dentro(PlayerEntity p) {
		Luta l = de(p);
		return l != null && l.dentro.contains(p.getUuid());
	}

	/** Os dois estão lutando um contra o outro agora. */
	public static boolean inimigos(PlayerEntity a, PlayerEntity b) {
		if (LUTAS.isEmpty() || a == b) return false;
		Luta l = de(a);
		return l != null && l.fase == LUTA && l.lado(b) >= 0;
	}

	public static float limitar(PlayerEntity alvo, float dano) {
		return Math.min(dano * DANO, alvo.getMaxHealth() * MAIOR_GOLPE);
	}

	private static int moedas(PlayerEntity p) {
		return p.getInventory().count(Loja.item("moeda_alma"));
	}

	private static String impede(PlayerEntity p) {
		return !p.isAlive() || p.isSpectator() || Historia.dentro(p) || Despertar.dentro(p) ? "ocupado" : Masmorra.dentro(p) || p.getWorld().getRegistryKey() == Masmorra.MUNDO ? "masmorra" : de(p) != null ? "lutando" : null;
	}

	public static void abrir(ServerPlayerEntity p, String alvo) {
		MinecraftServer s = p.getServer();
		if (de(p) != null) {
			Barra.avisar(p, tr("nao.lutando", p.getName()));
			return;
		}
		NbtCompound n = new NbtCompound();
		NbtList l = new NbtList();
		for (ServerPlayerEntity q : s.getPlayerManager().getPlayerList()) if (q != p && impede(q) == null) l.add(NbtString.of(q.getNameForScoreboard() + "\t" + moedas(q) + "\t" + Niveis.de(q).nivel));
		n.put("jogadores", l);
		n.putString("alvo", alvo);
		Convite c = convite(p);
		if (c != null) {
			n.putString("de", c.nome);
			n.putInt("aposta", c.aposta);
		}
		NbtList r = new NbtList();
		dados(s).notas.values().stream().filter(x -> x.vitorias + x.derrotas + x.empates > 0).sorted(Comparator.comparingInt(x -> -x.pontos)).limit(8).forEach(x -> r.add(NbtString.of(x.nome + "\t" + x.pontos + "\t" + x.vitorias + "\t" + x.derrotas)));
		n.put("ranking", r);
		Nota eu = nota(s, p.getUuid());
		n.putIntArray("eu", new int[]{eu.pontos, eu.vitorias, eu.derrotas, eu.empates});
		if (p.networkHandler != null && ServerPlayNetworking.canSend(p, Abrir.ID)) ServerPlayNetworking.send(p, new Abrir(n));
	}

	private static Convite convite(PlayerEntity p) {
		Convite c = CONVITES.get(p.getUuid());
		if (c != null && (c.ate < Agenda.agora() || p.getServer() == null || p.getServer().getPlayerManager().getPlayer(c.de) == null)) {
			CONVITES.remove(p.getUuid());
			return null;
		}
		return c;
	}

	/** Pedido da tela ou do comando, conferido aqui. O texto do desafio é "aposta nome". */
	public static void agir(ServerPlayerEntity p, String acao, String texto) {
		MinecraftServer s = p.getServer();
		switch (acao) {
			case "desafiar" -> {
				int i = texto.indexOf(' ');
				if (i < 1) return;
				int aposta;
				try {
					aposta = Integer.parseInt(texto.substring(0, i));
				} catch (NumberFormatException e) {
					return;
				}
				ServerPlayerEntity q = s.getPlayerManager().getPlayer(texto.substring(i + 1));
				if (q == null || q == p || !APOSTAS.contains(aposta) || !podem(p, p, q, aposta)) return;
				// os dois se desafiaram: já vale
				Convite volta = convite(p);
				if (volta != null && volta.de.equals(q.getUuid()) && volta.aposta == aposta) {
					agir(p, "aceitar", "");
					return;
				}
				CONVITES.put(q.getUuid(), new Convite(p.getUuid(), p.getNameForScoreboard(), aposta, Agenda.agora() + VALE));
				Barra.avisar(p, tr("mandou", q.getName()));
				q.sendMessage((aposta > 0 ? tr("convite", p.getName(), aposta) : tr("convite_livre", p.getName())).formatted(Formatting.GOLD).append(" ")
						.append(tr("aceitar").styled(x -> x.withColor(Formatting.GREEN).withBold(true).withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/duelo aceitar")))).append(" ")
						.append(tr("recusar").styled(x -> x.withColor(Formatting.RED).withBold(true).withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/duelo recusar")))), false);
				Util.som(q.getServerWorld(), "block.bell.use", q.getPos(), 1.4, 0.7);
			}
			case "aceitar" -> {
				Convite c = convite(p);
				if (c == null) {
					Barra.avisar(p, tr("nao.convite"));
					return;
				}
				CONVITES.remove(p.getUuid());
				ServerPlayerEntity q = s.getPlayerManager().getPlayer(c.de);
				if (q != null && podem(p, q, p, c.aposta)) comecar(q, p, c.aposta);
			}
			case "recusar" -> {
				Convite c = convite(p);
				CONVITES.remove(p.getUuid());
				if (c != null && s.getPlayerManager().getPlayer(c.de) instanceof ServerPlayerEntity q) Barra.avisar(q, tr("recusou", p.getName()));
			}
			case "desistir" -> {
				Luta l = de(p);
				if (l != null && l.fase == LUTA) encerrar(l, 1 - l.lado(p));
			}
			default -> {}
		}
	}

	private static boolean podem(ServerPlayerEntity avisa, ServerPlayerEntity a, ServerPlayerEntity b, int aposta) {
		for (ServerPlayerEntity x : List.of(a, b)) {
			String nao = impede(x);
			if (nao == null && moedas(x) < aposta) nao = "moedas";
			if (nao == null) continue;
			Barra.avisar(avisa, tr("nao." + nao, x.getName(), aposta));
			return false;
		}
		if (a.getServer().getWorld(Masmorra.MUNDO) != null && LUTAS.size() < VAGAS) return true;
		Barra.avisar(avisa, tr("nao.cheia"));
		return false;
	}

	// ---------- a luta ----------
	public static void comecar(ServerPlayerEntity a, ServerPlayerEntity b, int aposta) {
		MinecraftServer s = a.getServer();
		if (s.getWorld(Masmorra.MUNDO) == null) return;
		int vaga = 0;
		while (LUTAS.containsKey(vaga)) vaga++;
		Luta l = new Luta(vaga, s.getWorld(Masmorra.MUNDO), aposta);
		LUTAS.put(vaga, l);
		CONVITES.remove(a.getUuid());
		CONVITES.remove(b.getUuid());
		montar(l.m, l.c);
		Dados d = dados(s);
		for (int i = 0; i < 2; i++) {
			ServerPlayerEntity p = i == 0 ? a : b;
			l.quem[i] = p.getUuid();
			l.nome[i] = p.getNameForScoreboard();
			l.dentro.add(p.getUuid());
			Nota n = nota(s, p.getUuid());
			n.nome = l.nome[i];
			if (aposta > 0) {
				p.getInventory().remove(x -> x.isOf(Loja.item("moeda_alma")), aposta, p.playerScreenHandler.getCraftingInput());
				d.presas.put(p.getUuid(), aposta);
			}
			Ficha f = Niveis.de(p);
			f.volta = p.getServerWorld().getRegistryKey().getValue() + " " + p.getX() + " " + p.getY() + " " + p.getZ() + " " + p.getYaw();
			Niveis.salvar(p);
			l.vida[i] = p.getHealth();
			p.closeHandledScreen();
			p.stopRiding();
			p.extinguish();
			p.fallDistance = 0;
			p.teleport(l.m, l.c.getX() + 0.5 + (i == 0 ? -11 : 11), l.c.getY() + 1, l.c.getZ() + 0.5, i == 0 ? -90 : 90, 0);
			p.setHealth(p.getMaxHealth());
			Mana.somar(p, 99999);
			jaula(l, i, Blocks.BARRIER);
		}
		d.markDirty();
		for (int i = 0; i < 2; i++) for (ServerPlayerEntity p : List.of(a, b)) l.barra[i].addPlayer(p);
		contar(l);
		for (int k = 0; k < 5; k++) {
			int falta = 5 - k;
			Agenda.depois(1 + k * 20, () -> {
				if (l.fase != CONTAGEM) return;
				for (int i = 0; i < 2; i++) if (l.p(i) instanceof ServerPlayerEntity p) {
					Titulo.mostrar(p, Text.literal(String.valueOf(falta)).formatted(falta < 3 ? Formatting.RED : Formatting.GOLD), tr("contra", l.nome[1 - i]).formatted(Formatting.GRAY), 0.9);
					Util.som(l.m, "block.note_block.hat", p.getPos(), 1, 1);
				}
			});
		}
	}

	/** Ergue a arena com o meio em c. */
	public static void montar(ServerWorld m, BlockPos c) {
		for (Entity e : m.getOtherEntities(null, new Box(c).expand(40, 30, 40), e -> !(e instanceof PlayerEntity))) e.discard();
		BlockPos.Mutable q = new BlockPos.Mutable();
		int r = Masmorra.LADO + 2, cx = c.getX(), cz = c.getZ(), y0 = Masmorra.CHAO;
		for (int x = -r + 1; x < r; x++) for (int z = -r + 1; z < r; z++) {
			m.setBlockState(q.set(cx + x, y0 - 1, cz + z), Blocks.BARRIER.getDefaultState(), 2);
			for (int y = 1; y <= Masmorra.ALTO; y++) if (!m.isAir(q.set(cx + x, y0 + y, cz + z))) m.setBlockState(q, Blocks.AIR.getDefaultState(), 2 | 16 | 32);
		}
		PecaPlanta.por(m, Planta.de("arena_duelo"), c, new BlockBox(cx - r, y0, cz - r, cx + r, y0 + Masmorra.ALTO + 1, cz + r));
		for (int a = -r; a <= r; a++) for (int y = 0; y <= Masmorra.ALTO + 2; y++)
			for (int[] w : new int[][]{{a, -r}, {a, r}, {-r, a}, {r, a}}) m.setBlockState(q.set(cx + w[0], y0 + y, cz + w[1]), Blocks.BARRIER.getDefaultState(), 2);
	}

	/** Enquanto conta, cada um espera cercado no seu canto. */
	private static void jaula(Luta l, int i, Block b) {
		BlockPos o = l.c.add(i == 0 ? -11 : 11, 1, 0);
		for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) for (int y = 0; y < 4; y++) {
			if (Math.abs(x) != 2 && Math.abs(z) != 2 && y != 3) continue;
			BlockPos q = o.add(x, y, z);
			if (l.m.getBlockState(q).isOf(b == Blocks.AIR ? Blocks.BARRIER : Blocks.AIR)) l.m.setBlockState(q, b.getDefaultState());
		}
	}

	private static void contar(Luta l) {
		long falta = l.fase == LUTA ? Math.max(0, TEMPO - (Agenda.agora() - l.desde)) / 20 : TEMPO / 20;
		for (int i = 0; i < 2; i++) {
			ServerPlayerEntity p = l.p(i);
			l.barra[i].setPercent(p == null ? 0 : Math.clamp(p.getHealth() / p.getMaxHealth(), 0, 1));
			l.barra[i].setName(i == 0 ? tr("barra", l.nome[0], String.format("%d:%02d", falta / 60, falta % 60)) : Text.literal(l.nome[1]));
		}
	}

	/** A cada meio segundo. */
	public static void passar() {
		if (LUTAS.isEmpty()) return;
		for (Luta l : List.copyOf(LUTAS.values())) {
			long foi = Agenda.agora() - l.desde;
			if (l.fase == CONTAGEM && foi > ESPERA) {
				l.fase = LUTA;
				l.desde = Agenda.agora();
				for (int i = 0; i < 2; i++) {
					jaula(l, i, Blocks.AIR);
					if (l.p(i) instanceof ServerPlayerEntity p) {
						p.setHealth(p.getMaxHealth());
						Titulo.mostrar(p, tr("lutem").formatted(Formatting.RED, Formatting.BOLD), l.aposta > 0 ? tr("valendo", l.aposta * 2).formatted(Formatting.GOLD) : Text.empty(), 1.2);
						Util.som(l.m, "entity.ender_dragon.growl", p.getPos(), 1.6, 0.5);
					}
				}
			} else if (l.fase == LUTA) {
				boolean[] fora = new boolean[2];
				for (int i = 0; i < 2; i++) {
					ServerPlayerEntity p = l.p(i);
					fora[i] = p == null || p.getServerWorld() != l.m || p.squaredDistanceTo(l.c.toCenterPos()) > 45 * 45;
				}
				if (fora[0] || fora[1]) encerrar(l, fora[0] && fora[1] ? -1 : fora[0] ? 1 : 0);
				else if (foi >= TEMPO) {
					float x = l.p(0).getHealth() / l.p(0).getMaxHealth(), y = l.p(1).getHealth() / l.p(1).getMaxHealth();
					encerrar(l, Math.abs(x - y) < 0.02f ? -1 : x > y ? 0 : 1);
				} else if (TEMPO - foi == 600 || TEMPO - foi == 601) for (int i = 0; i < 2; i++) Barra.avisar(l.p(i), tr("trinta"));
			} else if (l.fase == FIM && foi > DESPEDE) {
				fechar(l);
				continue;
			}
			contar(l);
		}
	}

	/** Quem cai perde, mas não morre. Devolve true se era um duelo. */
	public static boolean caiu(PlayerEntity p) {
		Luta l = de(p);
		if (l == null) return false;
		p.setHealth(1);
		p.extinguish();
		if (l.fase == LUTA) encerrar(l, 1 - l.lado(p));
		return true;
	}

	/** Vencedor 0 ou 1; -1 empate; -2 o servidor fechou e nada conta. */
	private static void encerrar(Luta l, int venceu) {
		l.fase = FIM;
		l.desde = Agenda.agora();
		MinecraftServer s = l.m.getServer();
		Dados d = dados(s);
		Item moeda = Loja.item("moeda_alma");
		for (int i = 0; i < 2; i++) {
			ServerPlayerEntity p = l.p(i);
			d.presas.remove(l.quem[i]);
			int ganha = venceu < 0 ? l.aposta : venceu == i ? l.aposta * 2 : 0;
			if (ganha == 0) continue;
			if (p != null) p.getInventory().offerOrDrop(new ItemStack(moeda, ganha));
			else d.presas.put(l.quem[i], ganha); // recebe quando voltar
		}
		d.markDirty();
		if (venceu == -2) return;
		Nota a = nota(s, l.quem[0]), b = nota(s, l.quem[1]);
		double espera = 1 / (1 + Math.pow(10, (b.pontos - a.pontos) / 400.0));
		int muda = (int) Math.round(32 * ((venceu == 0 ? 1 : venceu == 1 ? 0 : 0.5) - espera));
		if (venceu == 0) muda = Math.max(1, muda);
		if (venceu == 1) muda = Math.min(-1, muda);
		a.pontos = Math.max(0, a.pontos + muda);
		b.pontos = Math.max(0, b.pontos - muda);
		if (venceu < 0) {
			a.empates++;
			b.empates++;
		} else {
			(venceu == 0 ? a : b).vitorias++;
			(venceu == 0 ? b : a).derrotas++;
		}
		for (int i = 0; i < 2; i++) if (l.p(i) instanceof ServerPlayerEntity p) {
			int foi = i == 0 ? muda : -muda;
			Titulo.mostrar(p, tr(venceu < 0 ? "empate" : venceu == i ? "venceu" : "perdeu").formatted(venceu < 0 ? Formatting.YELLOW : venceu == i ? Formatting.GOLD : Formatting.GRAY),
					tr("pontos", (foi >= 0 ? "+" : "") + foi, (i == 0 ? a : b).pontos).formatted(Formatting.AQUA), 3);
			if (venceu == i) {
				Util.som(l.m, "+vitoria", p.getPos(), 1.2, 1);
				Util.onda(l.m, Elemento.LUZ, p.getPos(), 7);
			}
		}
		s.getPlayerManager().broadcast(venceu < 0 ? tr("placar.empate", l.nome[0], l.nome[1]).formatted(Formatting.YELLOW)
				: (l.aposta > 0 ? tr("placar.aposta", l.nome[venceu], l.nome[1 - venceu], l.aposta * 2) : tr("placar", l.nome[venceu], l.nome[1 - venceu])).formatted(Formatting.GOLD), false);
	}

	/** Todos voltam para onde estavam, com a vida de antes. */
	private static void fechar(Luta l) {
		LUTAS.remove(l.vaga);
		for (int i = 0; i < 2; i++) {
			l.barra[i].clearPlayers();
			ServerPlayerEntity p = l.p(i);
			if (p == null || !l.dentro.contains(p.getUuid())) continue;
			p.clearStatusEffects();
			p.setHealth(Math.clamp(l.vida[i], 1, p.getMaxHealth()));
			Masmorra.voltar(p);
			Niveis.salvar(p);
		}
	}

	/** Saiu do jogo no meio: o outro vence. O lugar de volta fica guardado para quando entrar de novo. */
	public static void esquecer(PlayerEntity p) {
		CONVITES.remove(p.getUuid());
		Luta l = de(p);
		if (l == null) return;
		l.dentro.remove(p.getUuid());
		if (l.fase != FIM) encerrar(l, 1 - l.lado(p));
	}

	/** Devolve a aposta de uma luta que o servidor não deixou terminar. */
	public static void aoEntrar(ServerPlayerEntity p) {
		if (de(p) != null) return;
		Dados d = dados(p.getServer());
		Integer n = d.presas.remove(p.getUuid());
		if (n == null) return;
		d.markDirty();
		p.getInventory().offerOrDrop(new ItemStack(Loja.item("moeda_alma"), n));
		p.sendMessage(tr("devolveu", n).formatted(Formatting.GOLD), false);
	}

	/** Fase da luta em que a pessoa está, ou -1; para os testes. */
	public static int fase(PlayerEntity p) {
		Luta l = de(p);
		return l == null ? -1 : l.fase;
	}

	public static void limpar() {
		LUTAS.clear();
		CONVITES.clear();
	}
}
