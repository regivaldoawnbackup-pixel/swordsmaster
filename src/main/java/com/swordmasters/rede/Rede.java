package com.swordmasters.rede;

import com.swordmasters.Combate;
import com.swordmasters.Efeitos;
import com.swordmasters.EspadaItem;
import com.swordmasters.Mana;
import com.swordmasters.SwordMasters;
import com.swordmasters.nivel.Ficha;
import com.swordmasters.nivel.Hab;
import com.swordmasters.nivel.Niveis;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Conversa entre o servidor e o painel. */
public final class Rede {
	/** Servidor -> painel: a ficha inteira. */
	public record FichaPayload(NbtCompound dados) implements CustomPayload {
		public static final Id<FichaPayload> ID = new Id<>(SwordMasters.id("ficha"));
		public static final PacketCodec<RegistryByteBuf, FichaPayload> CODEC =
				PacketCodecs.NBT_COMPOUND.<RegistryByteBuf>cast().xmap(FichaPayload::new, FichaPayload::dados);

		@Override
		public Id<? extends CustomPayload> getId() {
			return ID;
		}
	}

	/** Servidor -> tela do jogo: mana e recargas, em ticks. */
	public record BarraPayload(int mana, int poder, int poderTotal, int superp, int superTotal) implements CustomPayload {
		public static final Id<BarraPayload> ID = new Id<>(SwordMasters.id("barra"));
		public static final PacketCodec<RegistryByteBuf, BarraPayload> CODEC = PacketCodec.tuple(
				PacketCodecs.VAR_INT, BarraPayload::mana, PacketCodecs.VAR_INT, BarraPayload::poder, PacketCodecs.VAR_INT, BarraPayload::poderTotal,
				PacketCodecs.VAR_INT, BarraPayload::superp, PacketCodecs.VAR_INT, BarraPayload::superTotal, BarraPayload::new);

		@Override
		public Id<? extends CustomPayload> getId() {
			return ID;
		}
	}

	/** Painel -> servidor: um botão foi apertado. */
	public record AcaoPayload(String acao, int alvo, int n) implements CustomPayload {
		public static final Id<AcaoPayload> ID = new Id<>(SwordMasters.id("acao"));
		public static final PacketCodec<RegistryByteBuf, AcaoPayload> CODEC = PacketCodec.tuple(
				PacketCodecs.string(32), AcaoPayload::acao, PacketCodecs.VAR_INT, AcaoPayload::alvo, PacketCodecs.VAR_INT, AcaoPayload::n, AcaoPayload::new);

		@Override
		public Id<? extends CustomPayload> getId() {
			return ID;
		}
	}

	private static final Map<UUID, BarraPayload> ULTIMA = new HashMap<>();

	private Rede() {}

	public static void registrar() {
		PayloadTypeRegistry.playS2C().register(FichaPayload.ID, FichaPayload.CODEC);
		PayloadTypeRegistry.playS2C().register(BarraPayload.ID, BarraPayload.CODEC);
		PayloadTypeRegistry.playC2S().register(AcaoPayload.ID, AcaoPayload.CODEC);
		ServerPlayNetworking.registerGlobalReceiver(AcaoPayload.ID, (a, c) -> agir(c.player(), a));
	}

	/** O servidor confere tudo de novo: o painel só pede. */
	public static void agir(PlayerEntity p, AcaoPayload a) {
		Ficha f = Niveis.de(p);
		switch (a.acao) {
			case "melhorar" -> {
				if (a.alvo < 0 || a.alvo >= Hab.values().length || !f.melhorar(Hab.values()[a.alvo], a.n)) return;
				p.getWorld().playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, SoundCategory.PLAYERS, 0.6f, 1.4f);
			}
			case "redistribuir" -> f.redistribuir();
			case "recomecar" -> f.recomecar();
			case "barra" -> f.barra = !f.barra;
			case "efeitos" -> {
				if (p.getServer() == null || !p.getServer().isSingleplayer() && !p.hasPermissionLevel(2)) return;
				Efeitos.trocar(p.getServer());
				p.getServer().getPlayerManager().getPlayerList().forEach(q -> enviarFicha(q, Niveis.de(q)));
				return;
			}
			default -> {
				return;
			}
		}
		Niveis.aplicarCorpo(p);
		Niveis.salvar(p);
	}

	public static void enviarFicha(PlayerEntity p, Ficha f) {
		if (!(p instanceof ServerPlayerEntity s) || s.networkHandler == null || !ServerPlayNetworking.canSend(s, FichaPayload.ID)) return;
		f.efeitos = Efeitos.nivel();
		ServerPlayNetworking.send(s, new FichaPayload(f.gravar()));
	}

	public static void enviarBarra(ServerPlayerEntity p) {
		EspadaItem e = EspadaItem.naMao(p);
		BarraPayload b = e == null ? new BarraPayload(Mana.de(p), 0, 0, 0, 0) : new BarraPayload(Mana.de(p),
				(int) Combate.falta(p, e.tipo, false), Combate.espera(p, e, false), (int) Combate.falta(p, e.tipo, true), Combate.espera(p, e, true));
		if (b.equals(ULTIMA.get(p.getUuid())) || !ServerPlayNetworking.canSend(p, BarraPayload.ID)) return;
		ULTIMA.put(p.getUuid(), b);
		ServerPlayNetworking.send(p, b);
	}

	public static void esquecer(UUID id) {
		ULTIMA.remove(id);
	}
}
