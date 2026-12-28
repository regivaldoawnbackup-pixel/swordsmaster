package com.swordmasters.vila;

import com.swordmasters.Agenda;
import com.swordmasters.Barra;
import com.swordmasters.Elemento;
import com.swordmasters.SwordMasters;
import com.swordmasters.Util;
import com.swordmasters.equipamento.Bonus;
import com.swordmasters.monstro.Monstros;
import com.swordmasters.nivel.Ficha;
import com.swordmasters.nivel.Missoes;
import com.swordmasters.nivel.Niveis;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.Rarity;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

/** O que o Mercador das Almas compra e vende, e quando ele aparece. */
public final class Loja {
	/** gema, quantas, por quantas moedas. */
	public record Venda(String gema, int n, int moedas) {}

	/** item, quantos, preço, quantas vezes por dia. */
	public record Oferta(String item, int n, int preco, int vezes) {
		public ItemStack pilha() {
			return new ItemStack(item.equals("artefato") ? Loja.item("art_iris_vazio") : Loja.item(item), n);
		}
	}

	/** Abre a tela: quem é o mercador, as ofertas do dia e o que o jogador já comprou. */
	public record Abrir(int quem, int[] ofertas, int[] comprou) implements CustomPayload {
		public static final Id<Abrir> ID = new Id<>(SwordMasters.id("loja"));
		public static final PacketCodec<RegistryByteBuf, Abrir> CODEC = PacketCodec.ofStatic((b, v) -> {
			b.writeVarInt(v.quem);
			b.writeIntArray(v.ofertas);
			b.writeIntArray(v.comprou);
		}, b -> new Abrir(b.readVarInt(), b.readIntArray(), b.readIntArray()));

		@Override
		public Id<? extends CustomPayload> getId() {
			return ID;
		}
	}

	static final int VISITA = 600, SINO = 180, ESPERA_SINO = 300;
	private static final float CHANCE_DIA = 0.4f;
	private static final int DO_DIA = 5;
	public static final int FIXAS = 4;
	public static final List<Venda> VENDAS = List.of(new Venda("gema_terra", 8, 1), new Venda("gema_vento", 8, 1), new Venda("gema_agua", 8, 1), new Venda("gema_veneno", 4, 1), new Venda("gema_gelo", 4, 1), new Venda("gema_fogo", 4, 1),
			new Venda("gema_raio", 1, 1), new Venda("gema_sangue", 1, 1), new Venda("gema_luz", 1, 1), new Venda("gema_sombra", 1, 1), new Venda("gema_astral", 1, 2), new Venda("gema_vazio", 1, 2), new Venda("gema_caos", 1, 3));
	/** As quatro primeiras estão sempre à venda; das outras, cinco por dia. */
	public static final List<Oferta> OFERTAS = List.of(new Oferta("chave_masmorra", 1, 8, 5), new Oferta("elixir_vida", 1, 4, 10), new Oferta("elixir_mana", 1, 4, 10), new Oferta("pergaminho_xp", 1, 12, 5),
			new Oferta("artefato", 1, 90, 1), new Oferta("essencia", 1, 45, 1), new Oferta("coracao_vida", 1, 40, 1), new Oferta("cristal_mana", 1, 40, 1), new Oferta("minecraft:netherite_ingot", 1, 15, 3), new Oferta("minecraft:enchanted_golden_apple", 1, 40, 1),
			new Oferta("dragonita", 1, 18, 4), new Oferta("fragmento_wither", 1, 18, 4), new Oferta("laminita", 1, 20, 2), new Oferta("primordita", 1, 30, 2), new Oferta("soberanita", 1, 45, 1), new Oferta("gema_astral", 4, 16, 3), new Oferta("gema_vazio", 4, 16, 3), new Oferta("gema_caos", 4, 20, 3),
			new Oferta("laco_almas", 1, 10, 3), new Oferta("orbe_xp", 2, 12, 3), new Oferta("orbe_lunar", 1, 14, 1));
	private static final Map<UUID, Long> SINOS = new HashMap<>();
	private static long ultimoDia = -1;
	public static Item sino;

	private Loja() {}

	public static Item item(String n) {
		return Registries.ITEM.get(n.contains(":") ? Identifier.of(n) : SwordMasters.id(n));
	}

	public static void registrar() {
		PayloadTypeRegistry.playS2C().register(Abrir.ID, Abrir.CODEC);
		sino = Registry.register(Registries.ITEM, SwordMasters.id("sino_mercador"), new Item(new Item.Settings().rarity(Rarity.RARE).maxCount(1)) {
			@Override
			public TypedActionResult<ItemStack> use(World m, PlayerEntity p, Hand h) {
				ItemStack s = p.getStackInHand(h);
				if (m instanceof ServerWorld w && !tocar(p, w)) return TypedActionResult.fail(s);
				return TypedActionResult.success(s, m.isClient());
			}

			@Override
			public void appendTooltip(ItemStack s, TooltipContext c, List<Text> l, net.minecraft.item.tooltip.TooltipType t) {
				l.add(Text.translatable("swordmasters.loja.sino").formatted(Formatting.GRAY));
			}
		});
	}

	// ---------- Loja ----------
	/** As mesmas ofertas para todos no mundo. */
	public static int[] doDia(ServerWorld m) {
		List<Integer> l = new ArrayList<>();
		for (int i = FIXAS; i < OFERTAS.size(); i++) l.add(i);
		Collections.shuffle(l, new Random(m.getServer().getOverworld().getSeed() * 31 + dia(m) * 7919));
		int[] o = new int[FIXAS + DO_DIA];
		for (int i = 0; i < o.length; i++) o[i] = i < FIXAS ? i : l.get(i - FIXAS);
		return o;
	}

	private static long dia(ServerWorld m) {
		return m.getServer().getOverworld().getTimeOfDay() / 24000;
	}

	private static int[] comprou(PlayerEntity p, ServerWorld m) {
		Ficha f = Niveis.de(p);
		if (f.diaCompra != dia(m) || f.compras.length != OFERTAS.size()) {
			f.diaCompra = dia(m);
			f.compras = new int[OFERTAS.size()];
		}
		return f.compras;
	}

	public static void abrir(ServerPlayerEntity p, Mercador e) {
		ServerWorld m = p.getServerWorld();
		Util.som(m, "entity.villager.ambient", e.getPos(), 0.7, 1);
		if (p.networkHandler != null && ServerPlayNetworking.canSend(p, Abrir.ID)) ServerPlayNetworking.send(p, new Abrir(e.getId(), doDia(m), comprou(p, m)));
	}

	private static Mercador perto(PlayerEntity p) {
		List<Mercador> l = p.getWorld().getEntitiesByClass(Mercador.class, p.getBoundingBox().expand(12), Entity::isAlive);
		return l.isEmpty() ? null : l.get(0);
	}

	private static boolean tirar(PlayerEntity p, String oque, int n) {
		Item i = item(oque);
		if (p.getInventory().count(i) < n) return false;
		p.getInventory().remove(s -> s.isOf(i), n, p.playerScreenHandler.getCraftingInput());
		return true;
	}

	private static void dar(PlayerEntity p, Item i, int n) {
		for (; n > 0; n -= i.getMaxCount()) p.getInventory().offerOrDrop(new ItemStack(i, Math.min(n, i.getMaxCount())));
	}

	/** Vende vezes lotes da gema. */
	public static boolean vender(PlayerEntity p, int qual, int vezes) {
		if (perto(p) == null || qual < 0 || qual >= VENDAS.size() || vezes < 1 || vezes > 300) return false;
		Venda v = VENDAS.get(qual);
		if (!tirar(p, v.gema, v.n * vezes)) return false;
		dar(p, item("moeda_alma"), v.moedas * vezes);
		if (p.getWorld() instanceof ServerWorld m) Util.som(m, "entity.experience_orb.pickup", p.getPos(), 1.2, 0.8);
		return true;
	}

	/** O que pode sair do Artefato Misterioso. */
	public static List<String> sorteaveis() {
		List<String> l = new ArrayList<>(Bonus.ARTEFATOS.keySet());
		l.remove("presa_conde");
		l.remove("capa_rubra");
		l.remove("molho_chaves");
		l.remove("grilhao_partido");
		l.remove("coroa_pesadelo"); // só do Pesadelo
		l.remove("medalhao_laminas"); // só da história da vila
		return l;
	}

	public static boolean comprar(PlayerEntity p, int qual) {
		Mercador e = perto(p);
		if (e == null || !(p.getWorld() instanceof ServerWorld m) || qual < 0 || qual >= OFERTAS.size()) return false;
		boolean tem = false;
		for (int i : doDia(m)) tem |= i == qual;
		Oferta o = OFERTAS.get(qual);
		int[] c = comprou(p, m);
		if (!tem || c[qual] >= o.vezes || !tirar(p, "moeda_alma", o.preco)) {
			Util.som(m, "entity.villager.no", p.getPos(), 0.7, 1);
			return false;
		}
		c[qual]++;
		if (o.item.equals("artefato")) {
			List<String> l = sorteaveis();
			ItemStack s = new ItemStack(item("art_" + l.get(p.getRandom().nextInt(l.size()))));
			Barra.avisar(p, Text.translatable("swordmasters.loja.ganhou", s.getName()));
			p.getInventory().offerOrDrop(s);
		} else dar(p, item(o.item), o.n);
		Missoes.anotar(p, "comprou");
		Niveis.salvar(p);
		Util.som(m, "entity.villager.yes", p.getPos(), 0.7, 1);
		if (p instanceof ServerPlayerEntity s) abrir(s, e);
		return true;
	}

	// ---------- Chegar e ir embora ----------
	static void fumaca(ServerWorld m, Vec3d pos) {
		for (int i = 0; i < 12; i++) Util.faisca(m, Elemento.VAZIO, pos.add(Math.cos(i) * 0.7, i * 0.18, Math.sin(i) * 0.7));
		Util.som(m, "entity.enderman.teleport", pos, 0.7, 1);
	}

	public static Mercador chegar(PlayerEntity p, ServerWorld m, int seg) {
		for (int i = 0; i < 16; i++) {
			double g = p.getRandom().nextDouble() * Math.PI * 2, r = 4 + p.getRandom().nextDouble() * 4;
			for (int y = 3; y >= -4; y--) {
				BlockPos q = BlockPos.ofFloored(p.getX() + Math.cos(g) * r, p.getY() + y, p.getZ() + Math.sin(g) * r);
				if (!m.getBlockState(q.down()).isSideSolidFullSquare(m, q.down(), Direction.UP) || !m.isAir(q) || !m.isAir(q.up()) || !m.isAir(q.up(2))) continue;
				if (!(Monstros.TIPOS.get("mercador").create(m) instanceof Mercador e)) return null;
				e.refreshPositionAndAngles(q.getX() + 0.5, q.getY(), q.getZ() + 0.5, (float) Math.toDegrees(g) + 90, 0);
				e.vaiEmbora = m.getTime() + seg * 20L;
				m.spawnEntity(e);
				fumaca(m, e.getPos());
				return e;
			}
		}
		return null;
	}

	private static boolean tocar(PlayerEntity p, ServerWorld m) {
		long falta = SINOS.getOrDefault(p.getUuid(), 0L) - Agenda.agora();
		if (falta > 0) Barra.avisar(p, Text.translatable("swordmasters.loja.descansa", (falta + 19) / 20));
		else if (perto(p) != null) Barra.avisar(p, Text.translatable("swordmasters.loja.perto"));
		else if (chegar(p, m, SINO) == null) Barra.avisar(p, Text.translatable("swordmasters.loja.sem_espaco"));
		else {
			SINOS.put(p.getUuid(), Agenda.agora() + ESPERA_SINO * 20L);
			Util.som(m, "block.bell.use", p.getPos(), 0.6, 2);
			Barra.avisar(p, Text.translatable("swordmasters.loja.atendeu"));
			return true;
		}
		return false;
	}

	/** A cada 5 segundos: a visita da manhã. */
	public static void passar(MinecraftServer s) {
		ServerWorld m = s.getOverworld();
		long hoje = dia(m), h = m.getTimeOfDay() % 24000;
		if (ultimoDia < 0) ultimoDia = hoje;
		if (hoje == ultimoDia || h < 500 || h > 9000) return;
		ultimoDia = hoje;
		if (m.random.nextFloat() > CHANCE_DIA) return;
		List<ServerPlayerEntity> l = m.getPlayers(p -> !p.isSpectator() && m.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, p.getBlockX(), p.getBlockZ()) <= p.getY() + 1);
		if (l.isEmpty()) return;
		ServerPlayerEntity p = l.get(m.random.nextInt(l.size()));
		if (chegar(p, m, VISITA) == null) return;
		p.sendMessage(Text.translatable("swordmasters.loja.chegou").formatted(Formatting.DARK_AQUA), false);
		Util.som(m, "block.bell.use", p.getPos(), 0.7, 1);
	}

	public static void limpar() {
		SINOS.clear();
		ultimoDia = -1;
	}
}
