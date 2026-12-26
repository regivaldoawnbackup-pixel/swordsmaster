package com.swordmasters.rede;

import com.swordmasters.Efeitos;
import com.swordmasters.Elemento;
import com.swordmasters.SwordMasters;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.Entity;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;

/** Círculos mágicos no chão e símbolos que sobem de quem usa uma magia. */
public final class Simbolos {
	/** quem = -1 fica parado no lugar; senão acompanha a entidade. */
	public record Selo(double x, double y, double z, int quem, String elemento, String icone, float raio, int ticks) implements CustomPayload {
		public static final Id<Selo> ID = new Id<>(SwordMasters.id("simbolo"));
		public static final PacketCodec<RegistryByteBuf, Selo> CODEC = PacketCodec.ofStatic((b, s) -> {
			b.writeDouble(s.x);
			b.writeDouble(s.y);
			b.writeDouble(s.z);
			b.writeVarInt(s.quem + 1);
			b.writeString(s.elemento);
			b.writeString(s.icone);
			b.writeFloat(s.raio);
			b.writeVarInt(s.ticks);
		}, b -> new Selo(b.readDouble(), b.readDouble(), b.readDouble(), b.readVarInt() - 1, b.readString(), b.readString(), b.readFloat(), b.readVarInt()));

		@Override
		public Id<? extends CustomPayload> getId() {
			return ID;
		}
	}

	private Simbolos() {}

	static void registrar() {
		PayloadTypeRegistry.playS2C().register(Selo.ID, Selo.CODEC);
	}

	private static void enviar(ServerWorld m, Selo s) {
		if (Efeitos.nivel() == 2 && s.icone.isEmpty()) return;
		for (ServerPlayerEntity p : m.getPlayers())
			if (p.networkHandler != null && p.squaredDistanceTo(s.x, s.y, s.z) < 64 * 64 && ServerPlayNetworking.canSend(p, Selo.ID)) ServerPlayNetworking.send(p, s);
	}

	/** Círculo parado no lugar onde a magia cai. */
	public static void mostrar(ServerWorld m, Vec3d pos, Elemento e, String icone, double raio) {
		enviar(m, new Selo(pos.x, pos.y, pos.z, -1, e.id(), icone, (float) raio, 34));
	}

	/** Círculo aos pés de quem lança, com o símbolo da magia por cima. */
	public static void lancar(Entity quem, Elemento e, String icone, double raio) {
		if (quem.getWorld() instanceof ServerWorld m) enviar(m, new Selo(quem.getX(), quem.getY(), quem.getZ(), quem.getId(), e.id(), icone, (float) raio, 28));
	}
}
