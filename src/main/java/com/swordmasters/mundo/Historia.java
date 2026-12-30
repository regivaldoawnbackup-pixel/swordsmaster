package com.swordmasters.mundo;

import com.swordmasters.Agenda;
import com.swordmasters.Barra;
import com.swordmasters.Elemento;
import com.swordmasters.Sons;
import com.swordmasters.SwordMasters;
import com.swordmasters.Titulo;
import com.swordmasters.Util;
import com.swordmasters.classe.Monarcas;
import com.swordmasters.monstro.Monstro;
import com.swordmasters.monstro.Monstros;
import com.swordmasters.nivel.Dificuldade;
import com.swordmasters.nivel.Ficha;
import com.swordmasters.nivel.Missoes;
import com.swordmasters.nivel.Niveis;
import com.swordmasters.rede.Golpes;
import com.swordmasters.rede.Simbolos;
import com.swordmasters.vila.Iris;
import com.swordmasters.vila.Loja;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.block.AbstractFurnaceBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.entity.boss.ServerBossBar;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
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
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Difficulty;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** A campanha: sete capítulos com Íris, a cartógrafa, contra a Ferrugem, e dois finais. */
public final class Historia {
	/** lugar vazio: o capítulo acontece no mundo normal. */
	public record Cap(String id, int nivel, int meta, String icone, String lugar, boolean talento, List<Missoes.Premio> premios) {}

	private static Missoes.Premio da(String i, int n) {
		return new Missoes.Premio(i, n);
	}

	public static final List<Cap> CAPS = List.of(
			new Cap("estrada", 5, 1, "minecraft:lantern", "", false, List.of(da("moeda_alma", 10), da("elixir_vida", 3), da("joia_1", 2))),
			new Cap("nomes", 15, 12, "minecraft:iron_sword", "", false, List.of(da("moeda_alma", 14), da("joia_2", 2), da("elixir_mana", 3))),
			new Cap("forja", 30, 1, "minecraft:blast_furnace", "forja", true, List.of(da("moeda_alma", 20), da("joia_3", 1), da("essencia", 1))),
			new Cap("cidade", 50, 1, "minecraft:bell", "cidade", false, List.of(da("moeda_alma", 26), da("joia_4", 1), da("essencia", 2))),
			new Cap("feras", 70, 2, "minecraft:dragon_head", "", true, List.of(da("moeda_alma", 32), da("coracao_vida", 1), da("cristal_mana", 1))),
			new Cap("espelho", 90, 1, "minecraft:ender_eye", "espelho", false, List.of(da("moeda_alma", 38), da("joia_5", 1), da("essencia", 3))),
			new Cap("coracao", 110, 1, "swordmasters:memoria_ferrugem", "coracao", true, List.of(da("moeda_alma", 60), da("essencia", 8), da("coracao_vida", 2))));
	/** O que a tela pede. */
	public static final int COMECAR = 0, RECEBER = 1, GUARDAR = 2, QUEBRAR = 3, CHAMAR = 4, DENOVO = 5;
	public static final int FERRO = 8, PRECO = 10;
	private static final int LONGE = 8000, VAGAS = 4, ONDAS = 5;

	/** Servidor -> tela: abre a campanha; quem é a Íris que está na frente, ou -1. */
	public record Abrir(int iris) implements CustomPayload {
		public static final Id<Abrir> ID = new Id<>(SwordMasters.id("historia"));
		public static final PacketCodec<RegistryByteBuf, Abrir> CODEC = PacketCodecs.VAR_INT.xmap(Abrir::new, Abrir::iris).cast();

		@Override
		public Id<? extends CustomPayload> getId() {
			return ID;
		}
	}

	/** Uma luta da história: num lugar só dela, ou em volta de Íris, no mundo normal. */
	private static final class Cena {
		final int cap, vaga;
		final ServerWorld m;
		final BlockPos c;
		final List<UUID> gente = new ArrayList<>();
		final List<Monstro> vivos = new ArrayList<>();
		final ServerBossBar barra = new ServerBossBar(Text.empty(), BossBar.Color.YELLOW, BossBar.Style.PROGRESS);
		int nivel = 1, fase, onda, nasceram, acesas;
		long desde = Agenda.agora(), prazo;
		boolean mostrando;
		List<Integer> ordem = new ArrayList<>(List.of(0, 1, 2, 3));
		float memoria = 100;
		Iris iris;
		Monstro chefe;
		Vec3d luz;

		Cena(int cap, int vaga, ServerWorld m, BlockPos c) {
			this.cap = cap;
			this.vaga = vaga;
			this.m = m;
			this.c = c;
		}

		String lugar() {
			return CAPS.get(cap).lugar;
		}

		Vec3d meio() {
			return new Vec3d(c.getX() + 0.5, c.getY() + 1, c.getZ() + 0.5);
		}
	}

	private static final int PREPARO = 0, LUTA = 1, ULTIMO = 2, FIM = 9;
	private static final List<Cena> CENAS = new ArrayList<>();
	private static final Map<UUID, Iris> VISITAS = new HashMap<>();
	/** De quem é cada reflexo. */
	private static final Map<UUID, UUID> DONOS = new HashMap<>();
	private static final int[][] FORNALHAS = {{0, -12}, {12, 0}, {0, 12}, {-12, 0}};
	private static final Elemento[] CORES = {Elemento.AGUA, Elemento.FOGO, Elemento.LUZ, Elemento.CAOS};
	private static final int[] TINTAS = {0x5AA8FF, 0xFF6A4A, 0xFFD75A, 0xC08AFF};
	public static Item diario;

	private Historia() {}

	public static MutableText tr(String k, Object... a) {
		return Text.translatable("swordmasters.hi." + k, a);
	}

	public static void registrar() {
		PayloadTypeRegistry.playS2C().register(Abrir.ID, Abrir.CODEC);
		diario = Registry.register(Registries.ITEM, SwordMasters.id("diario_iris"), new Item(new Item.Settings().maxCount(1).rarity(Rarity.RARE)) {
			@Override
			public TypedActionResult<ItemStack> use(World m, PlayerEntity p, Hand h) {
				if (p instanceof ServerPlayerEntity s) abrir(s, -1);
				return TypedActionResult.success(p.getStackInHand(h), m.isClient);
			}

			@Override
			public void appendTooltip(ItemStack s, TooltipContext c, List<Text> l, net.minecraft.item.tooltip.TooltipType t) {
				l.add(tr("dica").formatted(Formatting.GRAY));
			}
		});
		CommandRegistrationCallback.EVENT.register((d, r, a) -> d.register(CommandManager.literal("historia").executes(c -> {
			abrir(c.getSource().getPlayerOrThrow(), -1);
			return 1;
		})));
		UseBlockCallback.EVENT.register((p, m, h, hit) -> {
			if (m.getRegistryKey() != Masmorra.MUNDO || !m.getBlockState(hit.getBlockPos()).isOf(Blocks.BLAST_FURNACE)) return ActionResult.PASS;
			if (h == Hand.MAIN_HAND && p instanceof ServerPlayerEntity s) acender(s, hit.getBlockPos());
			return ActionResult.success(m.isClient);
		});
		ServerLifecycleEvents.SERVER_STOPPING.register(s -> List.copyOf(CENAS).forEach(c -> fechar(c)));
	}

	public static void abrir(ServerPlayerEntity p, int iris) {
		if (p.networkHandler != null && ServerPlayNetworking.canSend(p, Abrir.ID)) ServerPlayNetworking.send(p, new Abrir(iris));
	}

	// ---------- a ficha ----------
	/** O capítulo em que está, ou null depois do fim. */
	public static Cap atual(Ficha f) {
		return f.historia >= CAPS.size() ? null : CAPS.get(f.historia);
	}

	/** Quanto já fez do que o capítulo conta. */
	public static int feito(Ficha f) {
		Cap c = atual(f);
		return c == null ? 0 : f.histEtapa == 2 ? c.meta : c.id.equals("feras") ? Integer.bitCount(f.histConta) : Math.min(c.meta, f.histConta);
	}

	/** Pedido da tela, conferido aqui. */
	public static void agir(PlayerEntity p, int o) {
		Ficha f = Niveis.de(p);
		Cap c = atual(f);
		switch (o) {
			case COMECAR -> {
				if (c == null || f.histEtapa == 2) return;
				if (f.nivel < c.nivel) {
					Barra.avisar(p, tr("nao.nivel", c.nivel));
					return;
				}
				if (c.id.equals("estrada")) estrada(p);
				else if (!c.lugar.isEmpty()) entrar(p, f.historia);
				else if (f.histEtapa == 0) {
					f.histEtapa = 1;
					f.histConta = 0;
					Niveis.salvar(p);
				}
			}
			case RECEBER, GUARDAR, QUEBRAR -> receber(p, o == GUARDAR ? 1 : o == QUEBRAR ? 2 : 0);
			case CHAMAR -> {
				if (p instanceof ServerPlayerEntity s) visitar(s);
			}
			case DENOVO -> {
				if (c != null) return;
				if (!p.isCreative() && p.getInventory().count(Loja.item("moeda_alma")) < PRECO) {
					Barra.avisar(p, tr("nao.moedas"));
					return;
				}
				if (entrar(p, CAPS.size() - 1) && !p.isCreative()) p.getInventory().remove(s -> s.isOf(Loja.item("moeda_alma")), PRECO, p.playerScreenHandler.getCraftingInput());
			}
			default -> { }
		}
	}

	/** Fecha o capítulo e paga. No último, o jogador escolhe o final: 1 fica com a lâmina, 2 a quebra. */
	public static void receber(PlayerEntity p, int fim) {
		Ficha f = Niveis.de(p);
		Cap c = atual(f);
		if (c == null || f.histEtapa != 2) return;
		boolean ultimo = f.historia == CAPS.size() - 1;
		if (ultimo != fim > 0) return;
		if (c.id.equals("nomes")) {
			if (p.getInventory().count(Items.IRON_INGOT) < FERRO) {
				Barra.avisar(p, tr("nao.ferro"));
				return;
			}
			p.getInventory().remove(s -> s.isOf(Items.IRON_INGOT), FERRO, p.playerScreenHandler.getCraftingInput());
		}
		for (Missoes.Premio q : c.premios) p.getInventory().offerOrDrop(q.pilha());
		if (c.talento) f.talentoExtra++;
		f.historia++;
		f.histEtapa = f.histConta = 0;
		if (f.historia == 1) f.fez.add("historia");
		if (ultimo) {
			f.histFim = fim;
			f.fez.add("historia_fim");
			p.getInventory().offerOrDrop(new ItemStack(Loja.item(fim == 1 ? "oitava_lamina" : "art_bussola_iris")));
			if (p.getServer() != null) p.getServer().getPlayerManager().broadcast(tr("escolheu" + fim, p.getName()).formatted(Formatting.GOLD), false);
		}
		Niveis.salvar(p);
		Niveis.darXp(p, 120 * Math.pow(f.historia, 2));
		if (p.getWorld() instanceof ServerWorld m) {
			Util.som(m, "+vitoria", p.getPos(), 1.1, 0.8);
			Util.onda(m, Elemento.LUZ, p.getPos(), ultimo ? 9 : 4);
		}
	}

	private static void cumprir(PlayerEntity p, Ficha f) {
		f.histEtapa = 2;
		Niveis.salvar(p);
		Titulo.mostrar(p, tr("venceu").formatted(Formatting.GOLD), tr("venceu.sub").formatted(Formatting.GRAY), 2.5);
		if (p.getWorld() instanceof ServerWorld m) Util.som(m, "+missao", p.getPos(), 1, 1);
	}

	/** O que morreu conta para o capítulo de quem lutou perto. */
	public static void matou(LivingEntity morto, DamageSource fonte) {
		if (!(morto instanceof Monstro x) || x.sombra() || !(fonte.getAttacker() instanceof PlayerEntity autor)) return;
		String id = x.especie.id();
		if (id.equals("enferrujado")) contar(autor, "nomes", 1);
		else if (id.equals("hidra") || id.equals("tita_areia")) {
			int b = id.equals("hidra") ? 1 : 2;
			contar(autor, "feras", b);
			for (PlayerEntity p : x.getWorld().getPlayers()) if (p != autor && p.squaredDistanceTo(x) < 48 * 48) contar(p, "feras", b);
		}
	}

	static void contar(PlayerEntity p, String cap, int n) {
		Ficha f = Niveis.de(p);
		Cap c = atual(f);
		if (c == null || !c.id.equals(cap) || f.histEtapa != 1) return;
		f.histConta = cap.equals("feras") ? f.histConta | n : f.histConta + n;
		if (feito(f) >= c.meta) cumprir(p, f);
		else Niveis.salvar(p);
	}

	// ---------- Íris de passagem ----------
	private static Iris por(ServerWorld m, Vec3d q, float giro) {
		if (!(Monstros.TIPOS.get("iris").create(m) instanceof Iris i)) return null;
		i.refreshPositionAndAngles(q.x, q.y, q.z, giro, 0);
		i.setHeadYaw(giro);
		i.setBodyYaw(giro);
		i.ate = Agenda.agora() + 1200;
		m.spawnEntity(i);
		m.spawnParticles(com.swordmasters.Po.de("faisca", 0xFFE08A, 1.2f), q.x, q.y + 1, q.z, 24, 0.3, 0.6, 0.3, 0.05);
		Util.som(m, "block.amethyst_block.chime", q, 1.2, 1);
		return i;
	}

	/** Lugar em pé perto de p, na distância pedida; null se não houver. */
	private static Vec3d chao(ServerWorld m, PlayerEntity p, double de, double ate, double giro, double abre) {
		for (int i = 0; i < 24; i++) {
			double g = Math.toRadians(giro) + (m.random.nextDouble() - 0.5) * abre, d = de + m.random.nextDouble() * (ate - de);
			BlockPos.Mutable q = new BlockPos.Mutable();
			int x = (int) Math.floor(p.getX() - Math.sin(g) * d), z = (int) Math.floor(p.getZ() + Math.cos(g) * d);
			for (int y = p.getBlockY() + 5; y > p.getBlockY() - 8; y--) {
				BlockState s = m.getBlockState(q.set(x, y - 1, z));
				if (!s.isSideSolidFullSquare(m, q, net.minecraft.util.math.Direction.UP)) continue;
				boolean cabe = true;
				for (int k = 0; k < 3; k++) {
					BlockState a = m.getBlockState(q.set(x, y + k, z));
					cabe &= a.getCollisionShape(m, q).isEmpty() && a.getFluidState().isEmpty();
				}
				if (cabe) return new Vec3d(x + 0.5, y, z + 0.5);
			}
		}
		return null;
	}

	/** Íris aparece na frente de quem chama e espera um minuto. */
	public static void visitar(ServerPlayerEntity p) {
		ServerWorld m = p.getServerWorld();
		if (m.getRegistryKey() == Masmorra.MUNDO || de(p) != null) return;
		Iris velha = VISITAS.remove(p.getUuid());
		if (velha != null && !velha.isRemoved()) velha.discard();
		Vec3d q = chao(m, p, 2.4, 3.2, p.getYaw(), 1.4);
		if (q == null) {
			Barra.avisar(p, tr("nao.lugar"));
			return;
		}
		Iris i = por(m, q, (float) Math.toDegrees(Math.atan2(-(p.getX() - q.x), p.getZ() - q.z)));
		if (i != null) VISITAS.put(p.getUuid(), i);
	}

	// ---------- monstros da história ----------
	/** Quem é da campanha acompanha o nível de quem começou, para o capítulo valer em qualquer hora. */
	private static Monstro criar(Cena s, String nome, Vec3d pos, double vida) {
		Monstro e = Monstros.TIPOS.get(nome).create(s.m);
		if (e == null) return null;
		e.refreshPositionAndAngles(pos.x, pos.y, pos.z, s.m.random.nextFloat() * 360, 0);
		fortalecer(e, s.nivel, vida);
		e.semSaque = true;
		s.m.spawnEntity(e);
		s.vivos.add(e);
		Simbolos.mostrar(s.m, pos, Elemento.TERRA, "", 1.3);
		Util.som(s.m, "block.anvil.land", pos, 0.6, 0.5);
		List<ServerPlayerEntity> l = gente(s);
		if (!l.isEmpty()) e.setTarget(l.get(s.m.random.nextInt(l.size())));
		return e;
	}

	static void fortalecer(Monstro e, int nivel, double vida) {
		e.resiste = (float) (vida * Math.pow(Dificuldade.forca(nivel), 0.7));
		var d = e.getAttributeInstance(EntityAttributes.GENERIC_ATTACK_DAMAGE);
		if (d != null) d.setBaseValue(d.getBaseValue() * (0.55 + 0.013 * nivel));
		e.setPersistent();
	}

	/** Um ponto na beira do lugar da cena. */
	private static Vec3d beira(Cena s) {
		var r = s.m.random;
		double g = r.nextInt(4) * Math.PI / 2 + (r.nextDouble() - 0.5) * 0.6;
		if (!s.lugar().isEmpty()) {
			double d = 11 + r.nextDouble() * 3;
			return s.meio().add(Math.cos(g) * d, 0, Math.sin(g) * d);
		}
		if (gente(s).isEmpty()) return s.meio();
		Vec3d q = chao(s.m, gente(s).get(0), 9, 15, r.nextFloat() * 360, 6);
		return q == null ? s.meio().add(2, 0, 0) : q;
	}

	private static void onda(Cena s, int n, double vida) {
		s.onda++;
		s.desde = Agenda.agora();
		s.nasceram = n;
		for (int i = 0; i < n; i++) Agenda.depois(1 + i * 6, () -> {
			if (CENAS.contains(s) && s.fase != FIM) criar(s, "enferrujado", beira(s), vida);
		});
		titulo(s, Text.literal(" "), tr("onda", s.onda, s.cap == 0 ? 2 : ONDAS).formatted(Formatting.YELLOW), 1.5);
		for (ServerPlayerEntity p : gente(s)) Util.som(s.m, "+berrante", p.getPos(), 1.1, 0.6);
	}

	/** Só o dono fere o próprio reflexo de verdade. */
	public static float fator(Monstro e, Entity autor) {
		if (!e.especie.id().equals("reflexo") || DONOS.isEmpty()) return 1;
		UUID dono = DONOS.get(e.getUuid());
		if (dono == null || !(autor instanceof PlayerEntity p) || p.getUuid().equals(dono)) return 1;
		return e.getServer() == null || e.getServer().getPlayerManager().getPlayer(dono) == null || de(e.getServer().getPlayerManager().getPlayer(dono)) == null ? 1 : 0.15f;
	}

	// ---------- quem está na cena ----------
	private static Cena de(PlayerEntity p) {
		for (Cena s : CENAS) if (s.gente.contains(p.getUuid())) return s;
		return null;
	}

	/** Capítulo, fase, onda, vivos e quanto falta; para os testes. */
	public static int[] estado(PlayerEntity p) {
		Cena s = de(p);
		return s == null ? null : new int[]{s.cap, s.fase, s.onda, s.vivos.size(), s.acesas, Math.round(s.memoria), s.mostrando ? 1 : 0};
	}

	/** A próxima fornalha a acender, para os testes. */
	public static BlockPos proxima(PlayerEntity p) {
		Cena s = de(p);
		return s == null || s.acesas > 3 ? null : fornalha(s, s.ordem.get(s.acesas));
	}

	public static boolean dentro(PlayerEntity p) {
		return de(p) != null;
	}

	private static List<ServerPlayerEntity> gente(Cena s) {
		List<ServerPlayerEntity> l = new ArrayList<>();
		for (UUID id : s.gente) if (s.m.getServer().getPlayerManager().getPlayer(id) instanceof ServerPlayerEntity p) l.add(p);
		return l;
	}

	private static void titulo(Cena s, Text t, Text sub, double seg) {
		for (ServerPlayerEntity p : gente(s)) Titulo.mostrar(p, t, sub, seg);
	}

	private static String impede(PlayerEntity p) {
		return p.getWorld().getDifficulty() == Difficulty.PEACEFUL ? "paz" : !p.isAlive() || p.isSpectator() || Masmorra.dentro(p) || Coliseu.dentro(p) || Duelo.fase(p) >= 0 || Despertar.dentro(p) || de(p) != null || p.getWorld().getRegistryKey() == Masmorra.MUNDO ? "ocupado" : null;
	}

	/** Quem está perto entra junto, mesmo em outro capítulo. */
	private static List<ServerPlayerEntity> grupo(ServerPlayerEntity p) {
		List<ServerPlayerEntity> l = new ArrayList<>(p.getServerWorld().getPlayers(q -> q != p && q.squaredDistanceTo(p) <= 64 && impede(q) == null));
		l.add(0, p);
		return l;
	}

	private static void juntar(Cena s, ServerPlayerEntity q) {
		s.gente.add(q.getUuid());
		s.nivel = Math.max(s.nivel, Niveis.de(q).nivel);
		s.barra.addPlayer(q);
		Ficha f = Niveis.de(q);
		if (f.historia == s.cap && f.histEtapa == 0 && f.nivel >= CAPS.get(s.cap).nivel) f.histEtapa = 1;
		Niveis.salvar(q);
	}

	// ---------- capítulo 1, na estrada ----------
	private static void estrada(PlayerEntity quem) {
		if (!(quem instanceof ServerPlayerEntity p)) return;
		String nao = p.getServerWorld().getRegistryKey() != World.OVERWORLD ? "mundo" : impede(p);
		Vec3d q = nao == null ? chao(p.getServerWorld(), p, 2.4, 3.4, p.getYaw(), 2) : null;
		if (nao == null && q == null) nao = "lugar";
		if (nao != null) {
			Barra.avisar(p, tr("nao." + nao));
			return;
		}
		Iris velha = VISITAS.remove(p.getUuid());
		if (velha != null) velha.discard();
		Cena s = new Cena(0, -1, p.getServerWorld(), BlockPos.ofFloored(q).down());
		CENAS.add(s);
		for (ServerPlayerEntity x : grupo(p)) juntar(s, x);
		s.iris = por(s.m, q, p.getYaw() + 180);
		if (s.iris != null) s.iris.fixa = true;
		s.prazo = Agenda.agora() + 70;
		titulo(s, tr("estrada").formatted(Formatting.GOLD), tr("cap", 1).formatted(Formatting.GRAY), 2.5);
	}

	// ---------- os quatro lugares ----------
	/** Devolve true se a porta abriu. */
	static boolean entrar(PlayerEntity quem, int cap) {
		if (!(quem instanceof ServerPlayerEntity p) || p.getServer() == null) return false;
		ServerWorld m = p.getServer().getWorld(Masmorra.MUNDO);
		int vaga = 0;
		for (boolean ha = true; ha; ) {
			int v = vaga;
			ha = CENAS.stream().anyMatch(s -> s.vaga == v);
			if (ha) vaga++;
		}
		String nao = impede(p) != null ? impede(p) : m == null || vaga >= VAGAS ? "cheia" : null;
		if (nao != null) {
			Barra.avisar(p, tr("nao." + nao));
			return false;
		}
		Cena s = new Cena(cap, vaga, m, new BlockPos(vaga * 400, Masmorra.CHAO, LONGE));
		List<ServerPlayerEntity> l = grupo(p);
		montar(m, s.c, "historia_" + s.lugar());
		CENAS.add(s);
		int i = 0;
		for (ServerPlayerEntity q : l) {
			Ficha f = Niveis.de(q);
			f.volta = q.getServerWorld().getRegistryKey().getValue() + " " + q.getX() + " " + q.getY() + " " + q.getZ() + " " + q.getYaw();
			q.closeHandledScreen();
			q.stopRiding();
			q.fallDistance = 0;
			Util.efeitoOculto(q, StatusEffects.RESISTANCE, 5, 4);
			q.teleport(m, s.c.getX() + 0.5 + (i + 1) / 2 * (i % 2 == 0 ? 1.5 : -1.5), s.c.getY() + 1, s.c.getZ() + 5.5, 180, 0);
			juntar(s, q);
			i++;
		}
		s.iris = por(m, s.meio().add(0, 0, cap == 6 ? 13 : cap == 5 ? 8 : cap == 2 ? -4 : 0), 0);
		if (s.iris != null) s.iris.fixa = true;
		s.prazo = Agenda.agora() + 100;
		titulo(s, tr(CAPS.get(cap).id).formatted(Formatting.GOLD), tr("cap", cap + 1).formatted(Formatting.GRAY), 3);
		for (ServerPlayerEntity q : l) {
			Util.som(m, "+masmorra", q.getPos(), 0.8, 1);
			if (cap == 6) q.sendMessage(tr("luz").formatted(Formatting.YELLOW), false);
		}
		barra(s);
		return true;
	}

	/** Ergue um lugar da história com o meio em c. */
	public static void montar(ServerWorld m, BlockPos c, String planta) {
		com.swordmasters.lendario.TridenteLancado.varrer(m, new Box(c).expand(40, 30, 40));
		BlockPos.Mutable q = new BlockPos.Mutable();
		int r = Masmorra.LADO + 2, cx = c.getX(), cz = c.getZ(), y0 = Masmorra.CHAO;
		for (int x = -r + 1; x < r; x++) for (int z = -r + 1; z < r; z++) {
			m.setBlockState(q.set(cx + x, y0 - 1, cz + z), Blocks.BARRIER.getDefaultState(), 2);
			for (int y = 1; y <= Masmorra.ALTO; y++) if (!m.isAir(q.set(cx + x, y0 + y, cz + z))) m.setBlockState(q, Blocks.AIR.getDefaultState(), 2 | 16 | 32);
		}
		PecaPlanta.por(m, Planta.de(planta), c, new BlockBox(cx - r, y0, cz - r, cx + r, y0 + Masmorra.ALTO + 1, cz + r));
		for (int a = -r; a <= r; a++) for (int y = 0; y <= Masmorra.ALTO + 2; y++)
			for (int[] w : new int[][]{{a, -r}, {a, r}, {-r, a}, {r, a}}) m.setBlockState(q.set(cx + w[0], y0 + y, cz + w[1]), Blocks.BARRIER.getDefaultState(), 2);
	}

	// ---------- capítulo 3: as fornalhas ----------
	private static BlockPos fornalha(Cena s, int i) {
		return s.c.add(FORNALHAS[i][0], 1, FORNALHAS[i][1]);
	}

	private static void chama(Cena s, int i, boolean acesa) {
		BlockPos q = fornalha(s, i);
		BlockState b = s.m.getBlockState(q);
		if (b.contains(AbstractFurnaceBlock.LIT)) s.m.setBlockState(q, b.with(AbstractFurnaceBlock.LIT, acesa));
	}

	/** Íris mostra a ordem: cada fornalha brilha na sua vez. */
	private static void mostrar(Cena s) {
		s.acesas = 0;
		s.mostrando = true;
		for (int i = 0; i < 4; i++) chama(s, i, false);
		titulo(s, Text.literal(" "), tr("olhe").formatted(Formatting.YELLOW), 1.2);
		for (int k = 0; k < 4; k++) {
			int vez = k, i = s.ordem.get(k);
			Agenda.depois(30 + k * 24, () -> {
				if (!CENAS.contains(s) || s.fase != LUTA) return;
				Vec3d q = fornalha(s, i).toBottomCenterPos();
				Golpes.zona(s.m, "pilar", CORES[i], q, 1.6, 6, q);
				Golpes.livre(s.m, "anel", CORES[i], q, Vec3d.ZERO, 3, 0, 16);
				Util.som(s.m, "block.note_block.bell", s.meio(), 0.8 + vez * 0.2, 2);
				titulo(s, Text.literal(String.valueOf(vez + 1)).withColor(TINTAS[i]), tr("cor" + i).withColor(TINTAS[i]), 0.9);
			});
		}
		Agenda.depois(30 + 4 * 24, () -> {
			if (!CENAS.contains(s) || s.fase != LUTA) return;
			s.mostrando = false;
			titulo(s, Text.literal(" "), tr("agora").formatted(Formatting.GREEN), 1.2);
			Text t = tr("ordem", s.ordem.stream().map(i -> (Object) tr("cor" + i).withColor(TINTAS[i])).toArray()).formatted(Formatting.GRAY);
			for (ServerPlayerEntity p : gente(s)) p.sendMessage(t, false);
		});
	}

	static void acender(ServerPlayerEntity p, BlockPos onde) {
		Cena s = de(p);
		if (s == null || s.cap != 2 || s.fase != LUTA || s.mostrando) return;
		int i = 0;
		while (i < 4 && !fornalha(s, i).equals(onde)) i++;
		if (i == 4 || s.ordem.subList(0, s.acesas).contains(i)) return;
		if (s.ordem.get(s.acesas) != i) {
			for (int k = 0; k < 4; k++) chama(s, k, false);
			Util.som(s.m, "block.fire.extinguish", onde.toCenterPos(), 0.7, 1.5);
			Util.explosao(s.m, onde.toCenterPos());
			titulo(s, Text.literal(" "), tr("errou").formatted(Formatting.RED), 1.4);
			p.damage(s.m.getDamageSources().magic(), 4);
			s.mostrando = true;
			Agenda.depois(30, () -> {
				if (CENAS.contains(s) && s.fase == LUTA) mostrar(s);
			});
			return;
		}
		chama(s, i, true);
		s.acesas++;
		Vec3d q = onde.toBottomCenterPos();
		Util.onda(s.m, CORES[i], q, 4);
		Util.som(s.m, "item.firecharge.use", q, 0.9, 1);
		Util.som(s.m, "block.note_block.bell", q, 0.8 + s.acesas * 0.2, 2);
		barra(s);
		if (s.acesas < 4) return;
		s.fase = ULTIMO;
		s.prazo = Agenda.agora() + 60;
		titulo(s, tr("acordou").formatted(Formatting.RED), Text.empty(), 2);
		Agenda.depois(50, () -> {
			if (!CENAS.contains(s)) return;
			criar(s, "forjado", s.meio(), 1.6);
			for (int k = 0; k < 2 + gente(s).size(); k++) criar(s, "enferrujado", beira(s), 1);
		});
	}

	// ---------- capítulo 6: os reflexos ----------
	private static void refletir(Cena s) {
		int i = 0;
		for (ServerPlayerEntity p : gente(s)) {
			Monstro e = criar(s, "reflexo", s.meio().add((i + 1) / 2 * (i % 2 == 0 ? 3 : -3), 0, -8), 3.2);
			i++;
			if (e == null) continue;
			DONOS.put(e.getUuid(), p.getUuid());
			e.setCustomName(tr("de", p.getName()).formatted(Formatting.AQUA));
			e.setCustomNameVisible(true);
			e.setTarget(p);
			Golpes.livre(s.m, "portal", Elemento.GELO, e.getPos(), Vec3d.ZERO, 2.2, 0, 24);
		}
	}

	/** Na metade da vida, o espelho trinca e solta dois ecos. */
	private static void trincar(Cena s, Monstro e) {
		if (!e.hasCustomName() || e.getHealth() > e.getMaxHealth() / 2 || e.getCommandTags().contains("trincou")) return;
		e.addCommandTag("trincou");
		UUID dono = DONOS.get(e.getUuid());
		Util.som(s.m, "block.glass.break", e.getPos(), 0.6, 2);
		Util.onda(s.m, Elemento.GELO, e.getPos(), 6);
		titulo(s, Text.literal(" "), tr("eco").formatted(Formatting.AQUA), 1.5);
		for (int k = -1; k <= 1; k += 2) {
			Monstro x = criar(s, "reflexo", e.getPos().add(k * 2, 0, 0), 0.5);
			if (x != null && dono != null) DONOS.put(x.getUuid(), dono);
		}
	}

	// ---------- andamento ----------
	private static void barra(Cena s) {
		Text t;
		float v;
		switch (s.cap) {
			case 2 -> {
				t = s.fase == ULTIMO ? tr("barra.acordou") : tr("barra.forja", s.acesas);
				v = s.fase == ULTIMO ? 1 : s.acesas / 4f;
			}
			case 3 -> {
				t = tr("barra.cidade", Math.max(1, s.onda), ONDAS);
				v = s.memoria / 100;
			}
			case 5 -> {
				t = tr("barra.espelho", s.vivos.size());
				v = s.vivos.isEmpty() ? 1 : (float) s.vivos.stream().mapToDouble(e -> e.getHealth() / e.getMaxHealth()).sum() / s.vivos.size();
			}
			default -> {
				t = tr(CAPS.get(s.cap).id);
				v = s.nasceram == 0 ? 1 : Math.min(1, (float) s.vivos.size() / s.nasceram);
			}
		}
		s.barra.setName(t);
		s.barra.setPercent(Math.clamp(v, 0, 1));
		s.barra.setColor(s.cap == 3 && s.memoria < 35 ? BossBar.Color.RED : BossBar.Color.YELLOW);
		s.barra.setVisible(s.cap != 6 && s.fase != FIM);
	}

	/** A cada 10 ticks. */
	public static void passar(MinecraftServer sv) {
		for (Cena s : List.copyOf(CENAS)) cuidar(s);
		if (Agenda.agora() % 20 < 10) for (ServerPlayerEntity p : sv.getPlayerManager().getPlayerList()) vigiar(p);
	}

	/** O diário chega sozinho, e no segundo capítulo os Enferrujados vêm atrás. */
	private static void vigiar(ServerPlayerEntity p) {
		if (!p.isAlive() || p.isSpectator()) return;
		Ficha f = Niveis.de(p);
		if (f.nivel >= CAPS.get(0).nivel && !f.fez.contains("diario")) {
			f.fez.add("diario");
			Niveis.salvar(p);
			p.getInventory().offerOrDrop(new ItemStack(diario));
			Titulo.mostrar(p, tr("carta").formatted(Formatting.GOLD), tr("carta.sub").formatted(Formatting.GRAY), 3);
			Util.som(p.getServerWorld(), "item.book.page_turn", p.getPos(), 0.8, 1.2);
		}
		if (f.historia != 1 || f.histEtapa != 1 || p.isCreative() || Agenda.agora() % 160 >= 20) return;
		ServerWorld m = p.getServerWorld();
		if (m.getRegistryKey() != World.OVERWORLD || m.getDifficulty() == Difficulty.PEACEFUL) return;
		if (m.getEntitiesByClass(Monstro.class, p.getBoundingBox().expand(40), e -> e.especie.id().equals("enferrujado")).size() >= 3) return;
		Vec3d q = chao(m, p, 10, 17, m.random.nextFloat() * 360, 1);
		if (q == null || !(Monstros.TIPOS.get("enferrujado").create(m) instanceof Monstro e)) return;
		e.refreshPositionAndAngles(q.x, q.y, q.z, 0, 0);
		fortalecer(e, f.nivel, 1);
		m.spawnEntity(e);
		e.setTarget(p);
		Simbolos.mostrar(m, q, Elemento.TERRA, "", 1.3);
		Util.som(m, "block.anvil.land", q, 0.6, 0.6);
	}

	private static boolean fora(Cena s, Vec3d l) {
		return Math.abs(l.x - s.c.getX() - 0.5) > Masmorra.LADO + 1.6 || Math.abs(l.z - s.c.getZ() - 0.5) > Masmorra.LADO + 1.6 || l.y < Masmorra.CHAO + 0.5 || l.y > Masmorra.CHAO + Masmorra.ALTO + 2;
	}

	private static void cuidar(Cena s) {
		long t = Agenda.agora();
		boolean instancia = !s.lugar().isEmpty();
		for (ServerPlayerEntity p : gente(s)) {
			boolean longe = p.getServerWorld() != s.m || !instancia && (!p.isAlive() || p.squaredDistanceTo(s.meio()) > 48 * 48);
			if (longe) {
				if (instancia && t - s.desde < 60 && s.fase == PREPARO) continue;
				tirar(s, p);
				if (!instancia) Titulo.mostrar(p, tr("falhou").formatted(Formatting.RED), tr("falhou.sub").formatted(Formatting.GRAY), 3);
			} else if (instancia && fora(s, p.getPos())) p.teleport(s.m, s.c.getX() + 0.5, s.c.getY() + 1, s.c.getZ() + 3.5, p.getYaw(), 0);
			else if (!instancia && p.squaredDistanceTo(s.meio()) > 28 * 28 && t % 40 < 10) Barra.avisar(p, tr("longe"));
		}
		if (s.gente.isEmpty()) {
			fechar(s);
			return;
		}
		s.vivos.removeIf(e -> !Util.vale(e));
		if (instancia) for (Monstro e : s.vivos) if (fora(s, e.getPos())) {
			Vec3d q = beira(s);
			e.requestTeleport(q.x, q.y, q.z);
		}
		int gente = s.gente.size();
		if (s.fase == PREPARO) {
			if (t < s.prazo) return;
			s.fase = LUTA;
			s.desde = t;
			switch (s.cap) {
				case 0 -> onda(s, 3 + gente, 0.8);
				case 2 -> {
					Collections.shuffle(s.ordem, new java.util.Random(s.m.random.nextLong()));
					mostrar(s);
				}
				case 3 -> onda(s, 3 + gente, 0.8);
				case 5 -> refletir(s);
				default -> {
					s.chefe = Monstros.chamar(s.m, "ferrugem", s.c.add(0, 1, -7), 0);
					titulo(s, Text.translatable("entity.swordmasters.ferrugem").formatted(Formatting.RED), Text.translatable("swordmasters.chefe.ferrugem.fala").formatted(Formatting.GRAY), 3);
				}
			}
			barra(s);
			return;
		}
		if (s.fase == FIM) {
			if (t > s.prazo) sairTodos(s);
			return;
		}
		boolean nascendo = t - s.desde < 1 + s.nasceram * 6 + 10;
		switch (s.cap) {
			case 0 -> {
				if (nascendo || !s.vivos.isEmpty()) break;
				if (s.onda < 2) onda(s, 4 + gente * 2, 0.8);
				else vencer(s);
			}
			case 2 -> {
				if (s.fase == LUTA) {
					if (!s.mostrando && t % 80 < 10 && s.vivos.size() < 2 + gente) criar(s, "enferrujado", beira(s), 0.8);
				} else if (t > s.prazo && s.vivos.isEmpty()) vencer(s);
			}
			case 3 -> lembrar(s, t, nascendo);
			case 5 -> {
				for (Monstro e : List.copyOf(s.vivos)) {
					trincar(s, e);
					UUID d = DONOS.get(e.getUuid());
					if (d != null && s.gente.contains(d) && s.m.getPlayerByUuid(d) instanceof PlayerEntity p && Util.vale(p)) e.setTarget(p);
				}
				if (s.vivos.isEmpty()) vencer(s);
			}
			default -> {
				if (s.chefe == null || s.chefe.isDead() || s.chefe.isRemoved()) vencer(s);
				else iluminar(s, t);
			}
		}
		if (s.fase != FIM) barra(s);
	}

	/** Capítulo 4: quem não está brigando com alguém vai até Íris e arranca um pedaço da memória dela. */
	private static void lembrar(Cena s, long t, boolean nascendo) {
		if (s.iris == null || s.iris.isRemoved()) {
			falhar(s, "falhou.sub");
			return;
		}
		boolean tocou = false;
		for (Monstro e : s.vivos) {
			e.rumo = s.iris::getPos;
			if (e.getTarget() == null) e.getNavigation().startMovingTo(s.iris, 1.15);
			if (e.squaredDistanceTo(s.iris) > (e == s.chefe ? 9 : 5.5)) continue;
			s.memoria -= e == s.chefe ? 2.2f : 1.1f;
			tocou = true;
			e.swingHand(Hand.MAIN_HAND);
			s.m.spawnParticles(com.swordmasters.Po.de("faisca", 0xFFE08A, 1.1f), s.iris.getX(), s.iris.getBodyY(0.7), s.iris.getZ(), 6, 0.3, 0.4, 0.3, 0.12);
		}
		if (tocou) Util.som(s.m, "block.amethyst_block.break", s.iris.getPos(), 0.6, 1);
		if (s.memoria <= 0) {
			falhar(s, "esqueceu");
			return;
		}
		if (s.fase == ULTIMO) {
			if (t > s.prazo && (s.chefe == null || !Util.vale(s.chefe))) vencer(s);
			return;
		}
		if (nascendo || !s.vivos.isEmpty() && t - s.desde < 460) return;
		if (s.onda < ONDAS) onda(s, 3 + s.onda / 2 + s.gente.size() * 2, 0.8);
		else if (s.vivos.isEmpty()) {
			s.fase = ULTIMO;
			s.prazo = t + 20;
			s.chefe = criar(s, "colecionador", s.meio().add(0, 0, -11), 1.3 + 0.7 * s.gente.size());
			titulo(s, Text.translatable("entity.swordmasters.colecionador").formatted(Formatting.RED), Text.empty(), 2.5);
			Util.som(s.m, "+chefe_surge", s.meio(), 1, 2);
		}
	}

	/** Capítulo 7: a cada 24 s Íris abre um círculo de luz que cura quem entra. */
	private static void iluminar(Cena s, long t) {
		long k = (t - s.desde) % 480;
		if (k < 10) {
			double g = s.m.random.nextDouble() * Math.PI * 2;
			s.luz = s.meio().add(Math.cos(g) * 9, 0, Math.sin(g) * 9);
			Golpes.zona(s.m, "cupula", Elemento.LUZ, s.luz, 3.4, 20, s.luz);
			Util.som(s.m, "block.beacon.activate", s.luz, 1.4, 1.4);
			if (s.iris != null && !s.iris.isRemoved()) s.iris.getLookControl().lookAt(s.luz);
		}
		if (s.luz == null || k > 200) return;
		Util.circulo(s.m, Elemento.LUZ, s.luz, 3.4, 18, k * 0.05);
		for (ServerPlayerEntity p : gente(s)) if (p.getPos().distanceTo(s.luz) < 3.6) {
			p.heal(p.getMaxHealth() * 0.03f);
			com.swordmasters.Mana.somar(p, 4);
		}
	}

	private static void vencer(Cena s) {
		s.fase = FIM;
		s.prazo = Agenda.agora() + (s.cap == 6 ? 200 : 110);
		for (Monstro e : s.vivos) e.discard();
		s.vivos.clear();
		s.m.getEntitiesByClass(Monstro.class, new Box(s.c).expand(30), e -> s.cap != 0 && e.isAlive() && Monstros.DE_HISTORIA.contains(e.especie.id())).forEach(Entity::discard);
		s.barra.setVisible(false);
		for (ServerPlayerEntity p : gente(s)) {
			p.setHealth(p.getMaxHealth());
			Ficha f = Niveis.de(p);
			if (f.historia == s.cap && f.histEtapa == 1) cumprir(p, f);
			else if (f.historia != s.cap && !(s.cap == 6 && f.historia > 6)) {
				Util.dar(p, new ItemStack(Loja.item("moeda_alma"), 5));
				p.sendMessage(tr("ajuda").formatted(Formatting.GOLD), false);
			}
			if (s.lugar().isEmpty()) convidar(p);
		}
		Util.onda(s.m, Elemento.LUZ, s.meio(), 10);
		Util.som(s.m, "+vitoria", s.meio(), 1, 2);
	}

	/** Pouco depois da vitória, Íris fala com quem terminou. */
	private static void convidar(ServerPlayerEntity p) {
		Agenda.depois(50, () -> {
			if (p.isAlive() && !p.isDisconnected() && Niveis.de(p).histEtapa == 2) abrir(p, -1);
		});
	}

	private static void falhar(Cena s, String porque) {
		for (ServerPlayerEntity p : gente(s)) Titulo.mostrar(p, tr("falhou").formatted(Formatting.RED), tr(porque).formatted(Formatting.GRAY), 3);
		Util.som(s.m, "block.beacon.deactivate", s.meio(), 0.7, 2);
		sairTodos(s);
	}

	private static void sairTodos(Cena s) {
		boolean instancia = !s.lugar().isEmpty();
		for (ServerPlayerEntity p : gente(s)) {
			tirar(s, p);
			if (!instancia) continue;
			Masmorra.voltar(p);
			Niveis.salvar(p);
			if (Niveis.de(p).histEtapa == 2) {
				Agenda.depois(20, () -> {
					if (p.isAlive() && !p.isDisconnected()) visitar(p);
				});
				convidar(p);
			}
		}
		fechar(s);
	}

	private static void tirar(Cena s, PlayerEntity p) {
		s.gente.remove(p.getUuid());
		if (p instanceof ServerPlayerEntity q) s.barra.removePlayer(q);
	}

	private static void fechar(Cena s) {
		CENAS.remove(s);
		s.barra.clearPlayers();
		for (Monstro e : s.vivos) e.discard();
		if (s.chefe != null && !s.chefe.isRemoved()) s.chefe.discard();
		if (s.iris != null && !s.iris.isRemoved()) {
			if (s.cap == 0 && s.fase == FIM) {
				s.iris.fixa = false;
				s.iris.ate = Agenda.agora() + 600;
			} else s.iris.discard();
		}
		if (CENAS.isEmpty()) DONOS.clear();
	}

	/** Cair num lugar da história não mata: a pessoa volta para onde estava. Devolve true se era o caso. */
	public static boolean caiu(PlayerEntity p) {
		Cena s = de(p);
		if (s == null || s.lugar().isEmpty()) return false;
		p.setHealth(Math.max(1, p.getMaxHealth() / 2));
		p.extinguish();
		Agenda.depois(1, () -> {
			if (de(p) != s) return;
			tirar(s, p);
			Masmorra.voltar(p);
			Niveis.salvar(p);
			Titulo.mostrar(p, tr("falhou").formatted(Formatting.RED), tr("falhou.sub").formatted(Formatting.GRAY), 3);
			if (s.gente.isEmpty()) fechar(s);
		});
		return true;
	}

	public static void esquecer(PlayerEntity p) {
		Iris i = VISITAS.remove(p.getUuid());
		if (i != null && !i.isRemoved()) Monarcas.sumir(i);
		Cena s = de(p);
		if (s == null) return;
		tirar(s, p);
		if (s.gente.isEmpty()) fechar(s);
	}

	public static void limpar() {
		CENAS.clear();
		VISITAS.clear();
		DONOS.clear();
	}
}
