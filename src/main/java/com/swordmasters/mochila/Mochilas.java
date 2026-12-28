package com.swordmasters.mochila;

import com.swordmasters.SwordMasters;
import com.swordmasters.Util;
import net.fabricmc.fabric.api.networking.v1.EntityTrackingEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.screen.SimpleNamedScreenHandlerFactory;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Quatro mochilas: 2, 3, 4 e 6 baús de espaço, em abas de dois baús. O conteúdo fica no próprio item. */
public final class Mochilas {
	public static final int[] TAMANHO = {54, 81, 108, 162};
	/** Cada aba mostra dois baús. */
	public static final int ABA = 54;
	public static final List<MochilaItem> ITENS = new ArrayList<>();
	public static final List<net.minecraft.screen.ScreenHandlerType<MochilaScreenHandler>> TELAS = new ArrayList<>();
	private static final Map<UUID, Integer> COSTAS = new HashMap<>();

	/** Servidor -> quem está vendo: qual mochila aparece nas costas; 0 é nenhuma. */
	public record Costas(int quem, int nivel) implements CustomPayload {
		public static final Id<Costas> ID = new Id<>(SwordMasters.id("costas"));
		public static final PacketCodec<RegistryByteBuf, Costas> CODEC = PacketCodec.ofStatic((b, v) -> {
			b.writeVarInt(v.quem);
			b.writeVarInt(v.nivel);
		}, b -> new Costas(b.readVarInt(), b.readVarInt()));

		@Override
		public Id<? extends CustomPayload> getId() {
			return ID;
		}
	}

	private Mochilas() {}

	public static void registrar() {
		for (int n = 1; n <= TAMANHO.length; n++) ITENS.add(Registry.register(Registries.ITEM, SwordMasters.id("mochila_" + n), new MochilaItem(n)));
		for (int n = 1; n <= TAMANHO.length; n++) {
			int nivel = n;
			TELAS.add(Registry.register(Registries.SCREEN_HANDLER, SwordMasters.id("mochila_" + n), new net.minecraft.screen.ScreenHandlerType<>((id, inv) -> new MochilaScreenHandler(id, inv, nivel), net.minecraft.resource.featuretoggle.FeatureSet.empty())));
		}
		Registry.register(Registries.RECIPE_SERIALIZER, SwordMasters.id("mochila"), MochilaRecipe.LEITOR);
		PayloadTypeRegistry.playS2C().register(Costas.ID, Costas.CODEC);
		EntityTrackingEvents.START_TRACKING.register((e, p) -> {
			if (e instanceof PlayerEntity q && COSTAS.getOrDefault(q.getUuid(), 0) > 0) enviar(p, q, COSTAS.get(q.getUuid()));
		});
	}

	public static boolean eh(ItemStack s) {
		return s.getItem() instanceof MochilaItem;
	}

	/** Tecla: abre a que está na mão ou a maior do inventário. */
	public static void abrirPrimeira(PlayerEntity p) {
		int qual = eh(p.getMainHandStack()) ? p.getInventory().selectedSlot : -1, nivel = 0;
		if (qual < 0) for (int i = 0; i < p.getInventory().size(); i++)
			if (p.getInventory().getStack(i).getItem() instanceof MochilaItem m && m.nivel > nivel) {
				nivel = m.nivel;
				qual = i;
			}
		if (qual < 0) Util.avisar(p, "mochila.sem");
		else abrir(p, qual);
	}

	public static void abrir(PlayerEntity p, int vaga) {
		ItemStack s = p.getInventory().getStack(vaga);
		if (!eh(s) || !(p.getWorld() instanceof ServerWorld m) || p.isSpectator()) return;
		if (s.getCount() > 1) return;
		p.openHandledScreen(new SimpleNamedScreenHandlerFactory((id, inv, q) -> new MochilaScreenHandler(id, inv, s, vaga), s.getName()));
		Util.som(m, "+mochila_abre", p.getPos(), 1, 0.7);
	}

	/** A cada segundo: quem ganhou ou perdeu a mochila avisa os outros. */
	public static void cuidar(ServerPlayerEntity p) {
		int n = 0;
		for (int i = 0; i < p.getInventory().size(); i++) if (p.getInventory().getStack(i).getItem() instanceof MochilaItem m) n = Math.max(n, m.nivel);
		Integer antes = COSTAS.put(p.getUuid(), n);
		if (antes != null && antes == n) return;
		enviar(p, p, n);
		for (ServerPlayerEntity q : PlayerLookup.tracking(p)) enviar(q, p, n);
	}

	private static void enviar(ServerPlayerEntity para, PlayerEntity quem, int n) {
		if (para.networkHandler != null && ServerPlayNetworking.canSend(para, Costas.ID)) ServerPlayNetworking.send(para, new Costas(quem.getId(), n));
	}

	/** Também ao renascer: a entidade nova tem outro número. */
	public static void esquecer(UUID id) {
		COSTAS.remove(id);
	}
}
