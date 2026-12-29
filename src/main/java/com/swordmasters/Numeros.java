package com.swordmasters;

import com.swordmasters.monstro.Monstro;
import com.swordmasters.monstro.Soldado;
import com.swordmasters.nivel.Dificuldade;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.server.network.ServerPlayerEntity;

/** O dano de cada golpe, mandado só para quem bateu. */
public final class Numeros {
	public static final int NORMAL = 0, CRITICO = 1, HABILIDADE = 2, CONTRA = 3, ALIADO = 4;
	/** O que houve de especial no golpe que está sendo contado agora. */
	public static int tipo;

	public record Numero(int quem, float valor, int tipo) implements CustomPayload {
		public static final Id<Numero> ID = new Id<>(SwordMasters.id("numero"));
		public static final PacketCodec<RegistryByteBuf, Numero> CODEC = PacketCodec.ofStatic((b, v) -> {
			b.writeVarInt(v.quem);
			b.writeFloat(v.valor);
			b.writeByte(v.tipo);
		}, b -> new Numero(b.readVarInt(), b.readFloat(), b.readByte()));

		@Override
		public Id<? extends CustomPayload> getId() {
			return ID;
		}
	}

	private Numeros() {}

	static void registrar() {
		PayloadTypeRegistry.playS2C().register(Numero.ID, Numero.CODEC);
	}

	/** Tira da conta o que o mod usa por dentro (vida acima de mil, ritmo dos chefes): o número cresce com a força de quem bate. */
	public static float valor(PlayerEntity p, LivingEntity e, float dano) {
		if (e instanceof Monstro m) dano = m.medir(dano);
		return e instanceof PlayerEntity ? dano : dano * (float) Math.max(1, Dificuldade.vida(p, e));
	}

	public static void mandar(LivingEntity e, DamageSource d, float dano, int tipo) {
		if (dano <= 0) return;
		PlayerEntity p = d.getAttacker() instanceof PlayerEntity a ? a : d.getAttacker() instanceof Soldado s ? s.dono : null;
		if (p == null || p == e || !(p instanceof ServerPlayerEntity s) || s.networkHandler == null || !ServerPlayNetworking.canSend(s, Numero.ID)) return;
		ServerPlayNetworking.send(s, new Numero(e.getId(), valor(p, e, dano), d.getAttacker() == p ? tipo : ALIADO));
	}
}
