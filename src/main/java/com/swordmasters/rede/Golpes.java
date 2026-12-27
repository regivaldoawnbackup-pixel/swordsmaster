package com.swordmasters.rede;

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

/** O que cada ataque mostra na tela. O servidor manda uma vez e o cliente desenha do aviso até o fim. */
public final class Golpes {
	/**
	 * tipo diz o desenho e forma o que sai do chão. d é o segundo ponto ou a direção, conforme o tipo.
	 * espera = ticks do aviso até o golpe; dura = quanto fica depois dele (ou o intervalo, nas linhas).
	 */
	public record Golpe(String tipo, String forma, Elemento elemento, Vec3d pos, Vec3d d, float raio, int espera, int dura, int quem, int alvo) implements CustomPayload {
		public static final Id<Golpe> ID = new Id<>(SwordMasters.id("golpe"));
		private static final Elemento[] TODOS = Elemento.values();
		public static final PacketCodec<RegistryByteBuf, Golpe> CODEC = PacketCodec.ofStatic((b, g) -> {
			b.writeString(g.tipo);
			b.writeString(g.forma);
			b.writeByte(g.elemento.ordinal());
			b.writeVec3d(g.pos);
			b.writeVec3d(g.d);
			b.writeFloat(g.raio);
			b.writeVarInt(g.espera);
			b.writeVarInt(g.dura);
			b.writeVarInt(g.quem + 1);
			b.writeVarInt(g.alvo + 1);
		}, b -> new Golpe(b.readString(), b.readString(), TODOS[Math.floorMod(b.readByte(), TODOS.length)], b.readVec3d(), b.readVec3d(), b.readFloat(), b.readVarInt(), b.readVarInt(), b.readVarInt() - 1, b.readVarInt() - 1));

		@Override
		public Id<? extends CustomPayload> getId() {
			return ID;
		}
	}

	private Golpes() {}

	static void registrar() {
		PayloadTypeRegistry.playS2C().register(Golpe.ID, Golpe.CODEC);
	}

	private static void enviar(ServerWorld m, Golpe g) {
		for (ServerPlayerEntity p : m.getPlayers())
			if (p.networkHandler != null && p.squaredDistanceTo(g.pos) < 80 * 80 && ServerPlayNetworking.canSend(p, Golpe.ID)) ServerPlayNetworking.send(p, g);
	}

	/** O que combina com cada elemento quando o ataque não pede outra coisa. */
	public static String forma(Elemento e) {
		return switch (e) {
			case RAIO -> "relampago";
			case LUZ, SUPREMO, CAOS, FOGO, AGUA -> "pilar";
			default -> "espinhos";
		};
	}

	public static void zona(ServerWorld m, String forma, Elemento e, Vec3d pos, double raio, int espera, Vec3d de) {
		enviar(m, new Golpe("zona", forma, e, pos, de, (float) raio, espera, 14, -1, -1));
	}

	/** Várias zonas em fila: a primeira em "espera" e as outras a cada "passo" ticks. */
	public static void linha(ServerWorld m, String forma, Elemento e, Vec3d pos, Vec3d salto, double raio, int espera, int passo, int quantas) {
		enviar(m, new Golpe("linha", forma, e, pos, salto, (float) raio, espera, passo, quantas, -1));
	}

	public static void livre(ServerWorld m, String tipo, Elemento e, Vec3d pos, Vec3d d, double raio, int espera, int dura) {
		enviar(m, new Golpe(tipo, "", e, pos, d, (float) raio, espera, dura, -1, -1));
	}

	/** Cópia fantasma de quem ataca, que corre de um ponto a outro. */
	public static void vulto(ServerWorld m, Elemento e, Entity quem, Vec3d de, Vec3d anda, int espera, int dura) {
		enviar(m, new Golpe("vulto", "", e, de, anda, quem.getWidth(), espera, dura, quem.getId(), -1));
	}

	/** Preso em quem ataca e, se houver, no alvo. */
	public static void preso(ServerWorld m, String tipo, Elemento e, Entity quem, Entity alvo, Vec3d d, double raio, int espera, int dura) {
		enviar(m, new Golpe(tipo, "", e, quem.getPos(), d, (float) raio, espera, dura, quem.getId(), alvo == null ? -1 : alvo.getId()));
	}
}
