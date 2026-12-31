package com.swordmasters.mundo;

import com.swordmasters.Agenda;
import com.swordmasters.Barra;
import com.swordmasters.Elemento;
import com.swordmasters.SwordMasters;
import com.swordmasters.Util;
import com.swordmasters.monstro.Monstro;
import com.swordmasters.nivel.Ficha;
import com.swordmasters.nivel.Niveis;
import com.swordmasters.rede.Simbolos;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.entity.boss.ServerBossBar;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.BucketItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.s2c.play.SubtitleS2CPacket;
import net.minecraft.network.packet.s2c.play.TitleFadeS2CPacket;
import net.minecraft.network.packet.s2c.play.TitleS2CPacket;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Difficulty;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Masmorra das Almas: ondas de monstros, o Carcereiro e andares sem fim, numa dimensão só dela. */
public final class Masmorra {
	public static final RegistryKey<World> MUNDO = RegistryKey.of(RegistryKeys.WORLD, SwordMasters.id("masmorra"));
	public static final List<String> TEMAS = List.of("calabouco", "fornalha", "gelida", "vazia");
	public static final int PAUSA = 1, ONDA = 2, CHEFE = 3, FIM = 4;
	static final int LADO = 17, ALTO = 11, CHAO = 40;
	private static final int VAGAS = 6, MAX_VIVOS = 14;
	private static final Map<String, List<String>> MONSTROS = Map.of(
			"calabouco", List.of("zombie", "skeleton", "spider", "+viuva", "+cavaleiro_veneno", "+necromante"),
			"fornalha", List.of("wither_skeleton", "zombified_piglin", "+escorpiao", "+cao_infernal", "+cavaleiro_fogo", "+golem"),
			"gelida", List.of("stray", "+lobo_gelo", "+corvo", "+cavaleiro_gelo", "+gargula", "+golem_cristal"),
			"vazia", List.of("wither_skeleton", "+samurai", "+vigia", "+espectro", "+espectro", "+basilisco"));
	private static final Map<String, List<String>> GEMAS = Map.of("calabouco", List.of("terra", "vento", "agua", "veneno"), "fornalha", List.of("fogo", "sangue", "raio"),
			"gelida", List.of("gelo", "raio", "luz", "sombra"), "vazia", List.of("astral", "vazio", "caos"));

	/** De quatro em diante, cada andar tem uma maldição; a dourada é uma bênção. */
	public static final List<String> MALDICOES = List.of("veloz", "gigante", "dourada", "explosiva", "escura", "seca");
	/** Quem manda nos andares 10, 20, 30... */
	private static final List<String> CHEFES = List.of("arauto", "conde", "mestre", "guarda_inverno", "guarda_tempestade", "colosso", "guarda_cinzas", "guarda_lua", "guarda_mares", "guarda_montanhas", "soberano_2", "hidra", "tita_areia", "guarda_aurora", "senhor_brasas", "guarda_abismo", "devorador");

	private static final class Sessao {
		final int vaga;
		final ServerWorld m;
		final BlockPos c;
		final List<UUID> membros = new ArrayList<>();
		final List<LivingEntity> vivos = new ArrayList<>();
		final ServerBossBar barra = new ServerBossBar(Text.empty(), BossBar.Color.BLUE, BossBar.Style.PROGRESS);
		int andar, fase, onda, nasceram;
		long desde, prazo;
		String tema = "";
		BlockPos bau;

		Sessao(int vaga, ServerWorld m, int andar) {
			this.vaga = vaga;
			this.m = m;
			this.andar = andar;
			c = new BlockPos(vaga * 400, CHAO, 0);
		}
	}

	private static final Map<Integer, Sessao> SESSOES = new HashMap<>();
	public static Item chave;

	private Masmorra() {}

	public static void registrar() {
		chave = novoItem("chave_masmorra");
		PlayerBlockBreakEvents.BEFORE.register((m, p, pos, s, b) -> m.getRegistryKey() != MUNDO || p.isCreative());
		UseBlockCallback.EVENT.register((p, m, h, hit) -> {
			Item i = p.getStackInHand(h).getItem();
			boolean mexe = i instanceof BlockItem || i instanceof BucketItem || i == Items.FLINT_AND_STEEL || i == Items.FIRE_CHARGE;
			return m.getRegistryKey() == MUNDO && mexe && !p.isCreative() ? ActionResult.FAIL : ActionResult.PASS;
		});
	}

	private static Item novoItem(String nome) {
		return net.minecraft.registry.Registry.register(Registries.ITEM, SwordMasters.id(nome), new ChaveItem());
	}

	/** A chave abre a aba da masmorra no painel. */
	private static class ChaveItem extends Item {
		ChaveItem() {
			super(new Settings().maxCount(16).rarity(net.minecraft.util.Rarity.RARE));
		}

		@Override
		public net.minecraft.util.TypedActionResult<ItemStack> use(World m, PlayerEntity p, net.minecraft.util.Hand h) {
			if (m.isClient()) SwordMasters.abrirPainel.accept("MASMORRA");
			return net.minecraft.util.TypedActionResult.success(p.getStackInHand(h), m.isClient());
		}

		@Override
		public void appendTooltip(ItemStack s, TooltipContext c, List<Text> l, net.minecraft.item.tooltip.TooltipType t) {
			l.add(Text.translatable("swordmasters.dica.chave_masmorra").formatted(Formatting.GRAY));
		}
	}

	// ---------- Contas ----------
	public static String tema(int andar) {
		return TEMAS.get((andar - 1) / 3 % TEMAS.size());
	}

	public static int ondas(int andar) {
		return andar >= 7 ? 5 : andar >= 4 ? 4 : 3;
	}

	public static boolean especial(int andar) {
		return andar % 10 == 0;
	}

	public static String chefe(int andar) {
		return especial(andar) ? CHEFES.get((andar / 10 - 1) % CHEFES.size()) : "carcereiro";
	}

	/** Vazio nos primeiros andares e nos de chefe especial. */
	public static String maldicao(int andar) {
		return andar < 4 || especial(andar) ? "" : MALDICOES.get((andar - 4) % MALDICOES.size());
	}

	private static Sessao de(PlayerEntity p) {
		for (Sessao s : SESSOES.values()) if (s.membros.contains(p.getUuid())) return s;
		return null;
	}

	public static boolean dentro(PlayerEntity p) {
		return de(p) != null;
	}

	/** Andar, fase, onda e vivos; para testes e para o painel. */
	public static int[] estado(PlayerEntity p) {
		Sessao s = de(p);
		return s == null ? null : new int[]{s.andar, s.fase, s.onda, s.vivos.size(), (int) Math.max(0, (s.prazo - Agenda.agora()) / 20)};
	}

	private static List<ServerPlayerEntity> gente(Sessao s) {
		List<ServerPlayerEntity> l = new ArrayList<>();
		for (UUID id : s.membros) {
			ServerPlayerEntity p = s.m.getServer().getPlayerManager().getPlayer(id);
			if (p != null) l.add(p);
		}
		return l;
	}

	// ---------- Entrar ----------
	/** No meio de um duelo, de um capítulo ou do Titã: entrar aqui faria a pessoa perder o lugar de volta. */
	private static boolean ocupado(PlayerEntity p) {
		return Duelo.fase(p) >= 0 || Coliseu.dentro(p) || Historia.dentro(p) || Despertar.dentro(p);
	}

	public static void entrar(PlayerEntity quem, int andar) {
		if (!(quem instanceof ServerPlayerEntity p) || p.getServer() == null || de(p) != null) return;
		if (!p.isAlive() || p.isSpectator()) return;
		if (ocupado(p)) {
			Barra.avisar(p, tr("hi.nao.ocupado"));
			return;
		}
		ServerWorld m = p.getServer().getWorld(MUNDO);
		if (m == null || andar < 1 || andar > Niveis.de(p).andar + 1) return;
		if (m.getDifficulty() == Difficulty.PEACEFUL) {
			avisar(p, "ms_paz");
			return;
		}
		int vaga = 0;
		while (SESSOES.containsKey(vaga)) vaga++;
		if (vaga >= VAGAS) {
			avisar(p, "ms_cheia");
			return;
		}
		if (!p.isCreative() && !p.getInventory().containsAny(s -> s.isOf(chave))) {
			avisar(p, "ms_sem_chave");
			return;
		}
		Sessao s = new Sessao(vaga, m, andar);
		SESSOES.put(vaga, s);
		montar(s);
		int i = 0;
		// quem está a até 8 blocos entra junto, cada um com a sua chave
		for (ServerPlayerEntity q : p.getServerWorld().getPlayers(q -> q == p || q.squaredDistanceTo(p) <= 64 && !q.isSpectator() && de(q) == null && !ocupado(q))) {
			if (!gastarChave(q)) {
				avisar(q, "ms_fora");
				continue;
			}
			q.sendMessage(tr("ms.chave_gasta").copy().formatted(Formatting.GRAY), false);
			Ficha f = Niveis.de(q);
			f.volta = q.getServerWorld().getRegistryKey().getValue() + " " + q.getX() + " " + q.getY() + " " + q.getZ() + " " + q.getYaw();
			s.membros.add(q.getUuid());
			Niveis.salvar(q);
			q.closeHandledScreen();
			q.stopRiding();
			Util.efeitoOculto(q, StatusEffects.RESISTANCE, 5, 4);
			q.teleport(m, s.c.getX() + 0.5 + i++, s.c.getY() + 1, s.c.getZ() + 0.5, q.getYaw(), 0);
			s.barra.addPlayer(q);
		}
		comecar(s);
	}

	/** A chave some assim que a porta abre; no criativo não precisa. */
	private static boolean gastarChave(ServerPlayerEntity p) {
		return p.isCreative() || p.getInventory().remove(s -> s.isOf(chave), 1, p.playerScreenHandler.getCraftingInput()) > 0;
	}

	/** Pedra de Retorno: sai na hora, com a chave de volta. */
	static boolean recuar(PlayerEntity p) {
		if (de(p) == null) return false;
		sair(p, "ms_retorno");
		p.getInventory().offerOrDrop(new ItemStack(chave));
		return true;
	}

	private static void porBau(Sessao s, boolean grande) {
		guardarBau(s);
		s.bau = Tesouro.por(s.m, s.c, s.andar, grande);
		if (s.bau != null) for (ServerPlayerEntity p : gente(s)) p.sendMessage(tr(grande ? "ms.bau_grande" : "ms.bau").copy().formatted(Formatting.GOLD), false);
	}

	/** O que ficou no baú vai com o grupo, dividido entre todos. */
	private static void guardarBau(Sessao s) {
		if (s.bau == null) return;
		List<ItemStack> l = Tesouro.tirar(s.m, s.bau);
		s.bau = null;
		List<ServerPlayerEntity> g = gente(s);
		if (!g.isEmpty()) for (int i = 0; i < l.size(); i++) Util.dar(g.get(i % g.size()), l.get(i));
	}

	private static void montar(Sessao s) {
		s.tema = tema(s.andar);
		limpar(s);
		Planta l = Planta.de("masmorra_" + s.tema);
		BlockPos.Mutable q = new BlockPos.Mutable();
		for (int x = -LADO - 1; x <= LADO + 1; x++) for (int z = -LADO - 1; z <= LADO + 1; z++) {
			s.m.setBlockState(q.set(s.c.getX() + x, CHAO - 1, z), Blocks.BARRIER.getDefaultState(), 2);
			for (int y = 1; y <= ALTO; y++) if (!s.m.isAir(q.set(s.c.getX() + x, CHAO + y, z))) s.m.setBlockState(q, Blocks.AIR.getDefaultState(), 2 | 16 | 32);
		}
		int r = LADO + 2;
		PecaPlanta.por(s.m, l, s.c, new BlockBox(s.c.getX() - r, CHAO, -r, s.c.getX() + r, CHAO + ALTO + 1, r));
		// paredes e teto invisíveis, para ninguém fugir
		for (int a = -r; a <= r; a++) for (int y = 0; y <= ALTO + 2; y++)
			for (int[] w : new int[][]{{a, -r}, {a, r}, {-r, a}, {r, a}}) s.m.setBlockState(q.set(s.c.getX() + w[0], CHAO + y, w[1]), Blocks.BARRIER.getDefaultState(), 2);
		for (int x = -r; x <= r; x++) for (int z = -r; z <= r; z++) if (s.m.isAir(q.set(s.c.getX() + x, CHAO + ALTO + 2, z))) s.m.setBlockState(q, Blocks.BARRIER.getDefaultState(), 2);
	}

	private static void limpar(Sessao s) {
		com.swordmasters.lendario.TridenteLancado.varrer(s.m, new Box(s.c).expand(40, 30, 40));
		s.vivos.clear();
	}

	// ---------- Ondas ----------
	private static void titulo(Sessao s, Text t, Text sub, int seg) {
		for (ServerPlayerEntity p : gente(s)) titulo(p, t, sub, seg);
	}

	private static void titulo(ServerPlayerEntity p, Text t, Text sub, int seg) {
		p.networkHandler.sendPacket(new TitleFadeS2CPacket(5, seg * 20, 10));
		p.networkHandler.sendPacket(new SubtitleS2CPacket(sub));
		p.networkHandler.sendPacket(new TitleS2CPacket(t));
	}

	private static Text tr(String k, Object... a) {
		return Text.translatable("swordmasters." + k, a);
	}

	private static void avisar(PlayerEntity p, String k, Object... a) {
		Barra.avisar(p, tr("aviso." + k, a));
	}

	private static void tocar(Sessao s, SoundEvent o, float tom) {
		for (ServerPlayerEntity p : gente(s)) p.playSoundToPlayer(o, SoundCategory.HOSTILE, 1, tom);
	}

	private static void comecar(Sessao s) {
		s.onda = 0;
		s.desde = Agenda.agora();
		s.fase = PAUSA;
		s.prazo = Agenda.agora() + 100;
		String mal = maldicao(s.andar);
		titulo(s, tr("ms.andar", s.andar).copy().formatted(Formatting.AQUA), especial(s.andar) ? tr("ms.especial", Text.translatable("entity.swordmasters." + chefe(s.andar))).copy().formatted(Formatting.LIGHT_PURPLE)
				: mal.isEmpty() ? tr("ms.sub", tr("masmorra." + s.tema), ondas(s.andar)).copy().formatted(Formatting.GRAY) : tr("mal." + mal).copy().formatted(mal.equals("dourada") ? Formatting.GOLD : Formatting.RED), 3);
		if (!mal.isEmpty()) for (ServerPlayerEntity p : gente(s)) p.sendMessage(tr("mal." + mal).copy().formatted(Formatting.GOLD).append(Text.literal(": ").append(tr("mal." + mal + ".diz")).formatted(Formatting.GRAY)), false);
		tocar(s, com.swordmasters.Sons.de("masmorra"), 1);
		contar(s);
	}

	private static Vec3d lugar(Sessao s) {
		var r = s.m.random;
		double g = r.nextInt(4) * Math.PI / 2 + (r.nextDouble() - 0.5) * 0.7, d = 9 + r.nextDouble() * 5;
		return new Vec3d(s.c.getX() + 0.5 + Math.cos(g) * d, CHAO + 1, s.c.getZ() + 0.5 + Math.sin(g) * d);
	}

	private static void multiplicar(LivingEntity e, RegistryEntry<EntityAttribute> a, double n) {
		var i = e.getAttributeInstance(a);
		if (i != null) i.setBaseValue(i.getBaseValue() * n);
	}

	private static void nascer(Sessao s, String nome, Vec3d pos) {
		EntityType<?> t = Registries.ENTITY_TYPE.get(nome.startsWith("+") ? SwordMasters.id(nome.substring(1)) : Identifier.ofVanilla(nome));
		if (!(t.create(s.m) instanceof MobEntity e)) return;
		e.refreshPositionAndAngles(pos.x, pos.y, pos.z, s.m.random.nextFloat() * 360, 0);
		e.initialize(s.m, s.m.getLocalDifficulty(BlockPos.ofFloored(pos)), SpawnReason.EVENT, null);
		// cada andar: aguentam 15% a mais e batem 6% a mais
		double vida = 1 + 0.15 * (s.andar - 1);
		String mal = maldicao(s.andar);
		boolean dono = e instanceof Monstro x && x.especie.chefe();
		if (dono) vida *= Math.min(1, 1400 / ((Monstro) e).especie.vida()); // os chefes grandes descem à medida do andar
		if (mal.equals("veloz")) multiplicar(e, EntityAttributes.GENERIC_MOVEMENT_SPEED, 1.3);
		if (mal.equals("gigante") && !dono) {
			vida *= 2;
			multiplicar(e, EntityAttributes.GENERIC_SCALE, 1.35);
			multiplicar(e, EntityAttributes.GENERIC_ATTACK_DAMAGE, 1.3);
		}
		if (e instanceof Monstro x) x.resiste = (float) vida;
		else multiplicar(e, EntityAttributes.GENERIC_MAX_HEALTH, vida);
		multiplicar(e, EntityAttributes.GENERIC_ATTACK_DAMAGE, 1 + 0.06 * (s.andar - 1));
		e.setHealth(e.getMaxHealth());
		e.setPersistent();
		s.m.spawnEntity(e);
		s.vivos.add(e);
		s.m.playSound(null, e.getBlockPos(), com.swordmasters.Sons.no(SoundEvents.BLOCK_TRIAL_SPAWNER_SPAWN_MOB), SoundCategory.HOSTILE, 1, 1);
		Simbolos.mostrar(s.m, pos, Elemento.VAZIO, "", 1.3);
		List<ServerPlayerEntity> l = gente(s);
		if (!l.isEmpty()) e.setTarget(l.get(s.m.random.nextInt(l.size())));
	}

	private static void soltarOnda(Sessao s) {
		s.onda++;
		s.desde = Agenda.agora();
		s.fase = ONDA;
		List<String> l = MONSTROS.get(s.tema);
		int alcance = Math.min(l.size(), 2 + s.onda + s.andar / 3); // quanto mais fundo, mais tipos
		s.nasceram = Math.min(MAX_VIVOS, 3 + s.onda + s.andar / 2 + 2 * (gente(s).size() - 1));
		if (maldicao(s.andar).equals("gigante")) s.nasceram = (s.nasceram + 1) / 2;
		for (int i = 0; i < s.nasceram; i++) nascer(s, l.get((int) (Math.pow(s.m.random.nextDouble(), 1.3) * alcance)), lugar(s));
		titulo(s, tr("ms.onda", s.onda, ondas(s.andar)).copy().formatted(Formatting.YELLOW), tr("ms.monstros", s.vivos.size()).copy().formatted(Formatting.GRAY), 2);
		tocar(s, com.swordmasters.Sons.de("berrante"), 1.15f);
		contar(s);
	}

	private static void soltarChefe(Sessao s) {
		s.desde = Agenda.agora();
		s.fase = CHEFE;
		nascer(s, "+" + chefe(s.andar), new Vec3d(s.c.getX() + 0.5, CHAO + 1, s.c.getZ() + 10.5));
		titulo(s, Text.translatable("entity.swordmasters." + chefe(s.andar)).formatted(Formatting.AQUA, Formatting.BOLD), tr("ms.chefe").copy().formatted(Formatting.GRAY), 3);
		tocar(s, com.swordmasters.Sons.de("chefe_surge"), 1);
		contar(s);
	}

	private static void vencer(Sessao s) {
		s.vivos.forEach(Entity::discard);
		s.vivos.clear();
		// a ajuda que o chefe chamou vai embora com ele
		s.m.getEntitiesByClass(Monstro.class, new Box(s.c).expand(30), e -> e.isAlive() && !(e instanceof com.swordmasters.monstro.Soldado) && !(e instanceof com.swordmasters.monstro.Companheiro)).forEach(Entity::discard);
		s.fase = FIM;
		s.prazo = Agenda.agora() + 900;
		tocar(s, com.swordmasters.Sons.de("vitoria"), 1);
		for (ServerPlayerEntity p : gente(s)) premiar(s, p);
		porBau(s, true);
		contar(s);
		// o que ficou no chão vem até alguém do grupo
		Agenda.depois(30, () -> {
			List<ServerPlayerEntity> l = gente(s);
			if (!l.isEmpty()) for (ItemEntity e : s.m.getEntitiesByClass(ItemEntity.class, new Box(s.c).expand(30), e -> true)) e.requestTeleport(l.get(0).getX(), l.get(0).getY(), l.get(0).getZ());
		});
	}

	private static void premiar(Sessao s, ServerPlayerEntity p) {
		int n = s.andar;
		Ficha f = Niveis.de(p);
		boolean novo = n > f.andar;
		var r = p.getRandom();
		Map<Item, Integer> o = new LinkedHashMap<>();
		List<String> g = GEMAS.get(s.tema);
		for (int i = 0; i < 2; i++) o.merge(item("gema_" + g.get(r.nextInt(g.size()))), 3 + r.nextInt(3) + n / 2, Integer::sum);
		o.merge(Items.NETHERITE_INGOT, Math.min(4, (n + 1) / 3), Integer::sum);
		o.merge(Items.DIAMOND, 1 + Math.min(6, n / 2), Integer::sum);
		o.merge(item("essencia"), (n >= 10 ? 2 : n >= 5 ? 1 : 0) + (novo && n % 5 == 0 ? 2 : 0), Integer::sum);
		o.merge(item(r.nextBoolean() ? "elixir_vida" : "elixir_mana"), 2, Integer::sum);
		o.merge(item("moeda_alma"), 2 + Math.min(20, n), Integer::sum);
		if (maldicao(n).equals("dourada")) o.replaceAll((i, q) -> q * 2);
		if (especial(n)) {
			// a cada 10 andares, o grande prêmio; na primeira vez ele é bem maior
			o.merge(item("coracao_vida"), novo ? 2 : 1, Integer::sum);
			o.merge(item("cristal_mana"), novo ? 2 : 1, Integer::sum);
			o.merge(item("essencia"), 2, Integer::sum);
			if (novo) {
				o.merge(item("fragmento_pesadelo"), Math.min(5, 1 + n / 10), Integer::sum);
				o.merge(item("soberanita"), 1, Integer::sum);
			}
		}
		if (novo) {
			Recordes.anotar(p, n);
			o.merge(chave, 1, Integer::sum); // primeira vez no andar: a chave volta
			if (n % 5 == 0) o.merge(item("pergaminho_xp"), 3, Integer::sum);
			f.andar = n;
		}
		o.forEach((i, q) -> {
			for (int falta = q; falta > 0; falta -= i.getMaxCount()) Util.dar(p, new ItemStack(i, Math.min(falta, i.getMaxCount())));
		});
		for (int k : new int[]{1, 5, 10}) if (n >= k) f.fez.add("andar" + k);
		Niveis.salvar(p); // o andar vencido vale mesmo se o jogo fechar antes de sair
		titulo(p, tr("ms.vencido", n).copy().formatted(Formatting.GOLD), tr(novo ? "ms.recorde" : "ms.premios").copy().formatted(Formatting.GREEN), 3);
		p.sendMessage(tr("ms.escolha", Text.keybind("key.swordmasters.painel")).copy().formatted(Formatting.YELLOW), false);
	}

	private static Item item(String n) {
		return Registries.ITEM.get(SwordMasters.id(n));
	}

	/** Botão do painel: sobe para o próximo andar. */
	public static void subir(PlayerEntity p) {
		Sessao s = de(p);
		if (s == null || s.fase != FIM) return;
		guardarBau(s);
		s.andar++;
		for (ServerPlayerEntity q : gente(s)) {
			Util.efeitoOculto(q, StatusEffects.RESISTANCE, 5, 4);
			q.teleport(s.m, s.c.getX() + 0.5, CHAO + 1, s.c.getZ() + 0.5, q.getYaw(), 0);
		}
		if (!tema(s.andar).equals(s.tema)) {
			// a sala troca de cara, mas o que está no chão continua lá
			List<ItemStack> chao = new ArrayList<>();
			for (ItemEntity e : s.m.getEntitiesByClass(ItemEntity.class, new Box(s.c).expand(40, 30, 40), Entity::isAlive)) chao.add(e.getStack().copy());
			montar(s);
			for (ItemStack x : chao) s.m.spawnEntity(new ItemEntity(s.m, s.c.getX() + 0.5, CHAO + 1.2, s.c.getZ() + 0.5, x));
		}
		comecar(s);
	}

	// ---------- Sair ----------
	public static void sair(PlayerEntity p, String aviso) {
		Sessao s = de(p);
		if (s == null && ocupado(p)) return;
		if (s != null) {
			if (s.fase == FIM && s.membros.size() == 1) guardarBau(s);
			s.membros.remove(p.getUuid());
			if (p instanceof ServerPlayerEntity q) s.barra.removePlayer(q);
		}
		voltar(p);
		if (aviso != null) avisar(p, aviso);
		if (s != null) {
			if (s.membros.isEmpty()) encerrar(s);
			else contar(s);
		}
		Niveis.salvar(p);
	}

	static void voltar(PlayerEntity quem) {
		Ficha f = Niveis.de(quem);
		String[] v = f.volta.split(" ");
		f.volta = "";
		if (!(quem instanceof ServerPlayerEntity p) || p.getServerWorld().getRegistryKey() != MUNDO) return;
		MinecraftServer sv = p.getServer();
		ServerWorld m = v.length == 5 ? sv.getWorld(RegistryKey.of(RegistryKeys.WORLD, Identifier.of(v[0]))) : null;
		List<ItemStack> chao = catar(p);
		p.fallDistance = 0;
		Util.efeitoOculto(p, StatusEffects.RESISTANCE, 3, 4);
		if (m != null && m.getRegistryKey() != MUNDO) p.teleport(m, Double.parseDouble(v[1]), Double.parseDouble(v[2]), Double.parseDouble(v[3]), Float.parseFloat(v[4]), 0);
		else {
			BlockPos o = sv.getOverworld().getSpawnPos();
			p.teleport(sv.getOverworld(), o.getX() + 0.5, o.getY() + 1, o.getZ() + 0.5, 0, 0);
		}
		chao.forEach(x -> Util.dar(p, x));
	}

	/** O que é da pessoa e ficou no chão da arena (bolsa cheia, por exemplo) vai com ela; o último a sair leva também o que não tem dono. */
	private static List<ItemStack> catar(ServerPlayerEntity p) {
		ServerWorld m = p.getServerWorld();
		boolean ultimo = m.getPlayers(q -> q != p && q.squaredDistanceTo(p) < 100 * 100).isEmpty();
		List<ItemStack> l = new ArrayList<>();
		for (ItemEntity e : m.getEntitiesByClass(ItemEntity.class, p.getBoundingBox().expand(60), e -> e.isAlive() && (ultimo || e.getOwner() == p))) {
			l.add(e.getStack().copy());
			e.discard();
		}
		return l;
	}

	private static void encerrar(Sessao s) {
		s.fase = 0;
		if (s.bau != null) Tesouro.tirar(s.m, s.bau);
		s.bau = null;
		s.barra.clearPlayers();
		limpar(s);
		SESSOES.remove(s.vaga);
	}

	/** Cair lá dentro não mata: a pessoa volta para casa com os itens. Devolve false para impedir a morte. */
	public static boolean podeMorrer(PlayerEntity p) {
		if (p.getWorld().getRegistryKey() != MUNDO || !(p instanceof ServerPlayerEntity)) return true;
		if (Coliseu.caiu(p) || Duelo.caiu(p) || Historia.caiu(p) || Despertar.caiu(p)) return false;
		p.setHealth(Math.max(1, p.getMaxHealth() / 2));
		p.extinguish();
		Sessao s = de(p);
		int n = s == null ? 1 : s.andar;
		Agenda.depois(1, () -> {
			sair(p, null);
			avisar(p, "ms_caiu", n);
		});
		return false;
	}

	public static void esquecer(PlayerEntity p) {
		Sessao s = de(p);
		if (s == null) return;
		if (s.fase == FIM && s.membros.size() == 1) guardarBau(s); // fechou o jogo com o prêmio ainda no baú
		s.membros.remove(p.getUuid());
		if (s.membros.isEmpty()) encerrar(s);
	}

	/** Quem saiu do jogo lá dentro volta para onde estava. */
	public static void aoEntrar(ServerPlayerEntity p) {
		if (p.getServerWorld().getRegistryKey() == MUNDO) Agenda.depois(10, () -> {
			if (de(p) == null) sair(p, null);
		});
	}

	public static void limpar() {
		SESSOES.clear();
	}

	// ---------- Andamento ----------
	/** O painel e a barra do topo acompanham cada mudança. */
	private static void contar(Sessao s) {
		Text t = switch (s.fase) {
			case ONDA -> tr("ms.barra", s.andar, tr("ms.onda", s.onda, ondas(s.andar)));
			case CHEFE -> tr("ms.barra", s.andar, Text.translatable("entity.swordmasters." + chefe(s.andar)));
			case FIM -> tr("ms.vencido", s.andar);
			default -> tr("ms.barra", s.andar, tr("masmorra." + s.tema));
		};
		s.barra.setName(t);
		s.barra.setPercent(s.fase == ONDA ? Math.min(1, (float) s.vivos.size() / Math.max(1, s.nasceram)) : 1);
		s.barra.setVisible(s.fase != CHEFE); // o Carcereiro tem a barra dele
		for (ServerPlayerEntity p : gente(s)) com.swordmasters.rede.Rede.enviarFicha(p, Niveis.de(p));
	}

	/** A cada 10 ticks. */
	public static void passar() {
		for (Sessao s : List.copyOf(SESSOES.values())) cuidar(s);
	}

	private static boolean fora(Sessao s, Vec3d l) {
		return Math.abs(l.x - s.c.getX() - 0.5) > LADO + 1.6 || Math.abs(l.z - s.c.getZ() - 0.5) > LADO + 1.6 || l.y < CHAO + 0.5 || l.y > CHAO + ALTO + 2;
	}

	/** Maldição explosiva: quem cai deixa um aviso no chão e explode. */
	private static void estourar(Sessao s, Vec3d o) {
		Simbolos.mostrar(s.m, o, Elemento.FOGO, "", 3);
		Agenda.repetir(3, 7, i -> Util.circulo(s.m, Elemento.FOGO, o, 3, 14, 0));
		Agenda.depois(22, () -> {
			Util.explosao(s.m, o);
			Util.som(s.m, "entity.generic.explode", o, 1.2, 1);
			for (ServerPlayerEntity p : gente(s)) if (p.getPos().distanceTo(o) < 3.2) p.damage(s.m.getDamageSources().explosion(null, null), 6 + s.andar);
		});
	}

	private static void cuidar(Sessao s) {
		long t = Agenda.agora();
		for (ServerPlayerEntity p : gente(s)) {
			if (p.getServerWorld() != s.m) {
				if (t - s.desde < 60) continue; // ainda chegando
				s.membros.remove(p.getUuid());
				s.barra.removePlayer(p);
				Niveis.de(p).volta = "";
				Niveis.salvar(p);
			} else if (fora(s, p.getPos())) p.teleport(s.m, s.c.getX() + 0.5, CHAO + 1, s.c.getZ() + 0.5, p.getYaw(), 0);
		}
		if (s.membros.isEmpty()) {
			encerrar(s);
			return;
		}
		int antes = s.vivos.size();
		String mal = maldicao(s.andar);
		if (mal.equals("explosiva") && s.fase != FIM) for (LivingEntity e : s.vivos) if (!Util.vale(e) && e.isDead()) estourar(s, e.getPos());
		if (mal.equals("escura") && t % 80 < 10 && s.fase != FIM) for (ServerPlayerEntity p : gente(s)) Util.efeitoOculto(p, StatusEffects.DARKNESS, 6, 0);
		if (mal.equals("seca") && s.fase != FIM) for (ServerPlayerEntity p : gente(s)) com.swordmasters.Mana.somar(p, -Niveis.de(p).manaPorSegundo() / 4);
		for (LivingEntity e : s.vivos) if (e.isDead()) Tesouro.cair(s.m, e.getPos(), s.andar, e instanceof Monstro x && x.especie.chefe());
		s.vivos.removeIf(e -> !Util.vale(e));
		for (LivingEntity e : s.vivos) if (fora(s, e.getPos())) {
			Vec3d q = lugar(s);
			e.requestTeleport(q.x, q.y, q.z);
		}
		if (antes != s.vivos.size()) contar(s);
		switch (s.fase) {
			case PAUSA -> {
				if (t < s.prazo) return;
				if (s.onda < ondas(s.andar)) soltarOnda(s);
				else soltarChefe(s);
			}
			case ONDA -> {
				if (s.vivos.isEmpty()) {
					s.fase = PAUSA;
					s.prazo = t + 80;
					tocar(s, com.swordmasters.Sons.no(SoundEvents.ENTITY_PLAYER_LEVELUP), 1.3f);
					boolean falta = s.onda < ondas(s.andar);
					titulo(s, Text.literal(" "), tr(falta ? "ms.prepare" : "ms.vindo").copy().formatted(falta ? Formatting.GREEN : Formatting.RED), 2);
					if (s.bau == null && s.m.random.nextFloat() < 0.4f) porBau(s, false);
					contar(s);
				} else if (t - s.desde > 900 && (t - s.desde) % 200 < 10) {
					// sobrou algum escondido: vem para perto
					List<ServerPlayerEntity> l = gente(s);
					if (!l.isEmpty()) for (LivingEntity e : s.vivos) e.requestTeleport((l.get(0).getX() + s.c.getX()) / 2, CHAO + 1, (l.get(0).getZ() + s.c.getZ()) / 2);
				}
			}
			case CHEFE -> {
				if (s.vivos.stream().noneMatch(e -> e instanceof Monstro x && x.especie.chefe())) vencer(s);
			}
			case FIM -> {
				if (t > s.prazo) for (ServerPlayerEntity p : gente(s)) sair(p, "ms_voltou");
			}
			default -> { }
		}
	}
}
