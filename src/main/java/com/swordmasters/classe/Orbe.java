package com.swordmasters.classe;

import com.swordmasters.Agenda;
import com.swordmasters.Elemento;
import com.swordmasters.SwordMasters;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;

import java.util.List;

import static com.swordmasters.Util.*;
import static com.swordmasters.classe.Alvos.*;

/** As lâminas do orbe: giram atrás do dono, voam até o inimigo, voltam e servem de asas. */
public final class Orbe {
	/** Ticks até a lâmina chegar no alvo e para voltar ao lugar; uma sai a cada 2. */
	public static final int IDA = 7, VOLTA = 9, PASSO = 2;
	private static final double ALCANCE = 20, ESPERA = 1.5;
	/** Mana por segundo de voo em cada nível; o último voa de graça. */
	public static final double[] CUSTO_VOO = {6, 4, 2, 0};

	/** Quem carrega o orbe, o nível dele e se está voando: os outros jogadores não veem o inventário. */
	public record Asas(int quem, int nivel, boolean voando) implements CustomPayload {
		public static final Id<Asas> ID = new Id<>(SwordMasters.id("asas"));
		public static final PacketCodec<RegistryByteBuf, Asas> CODEC = PacketCodec.ofStatic((b, v) -> {
			b.writeVarInt(v.quem);
			b.writeByte(v.nivel);
			b.writeBoolean(v.voando);
		}, b -> new Asas(b.readVarInt(), b.readByte(), b.readBoolean()));

		@Override
		public Id<? extends CustomPayload> getId() {
			return ID;
		}
	}

	/** Lâminas que saíram: a partir da número "primeira", uma para cada alvo. */
	public record Voo(int quem, int primeira, int[] alvos) implements CustomPayload {
		public static final Id<Voo> ID = new Id<>(SwordMasters.id("laminas"));
		public static final PacketCodec<RegistryByteBuf, Voo> CODEC = PacketCodec.ofStatic((b, v) -> {
			b.writeVarInt(v.quem);
			b.writeByte(v.primeira);
			b.writeIntArray(v.alvos);
		}, b -> new Voo(b.readVarInt(), b.readByte(), b.readIntArray(16)));

		@Override
		public Id<? extends CustomPayload> getId() {
			return ID;
		}
	}

	private Orbe() {}

	static void registrar() {
		PayloadTypeRegistry.playS2C().register(Voo.ID, Voo.CODEC);
		PayloadTypeRegistry.playS2C().register(Asas.ID, Asas.CODEC);
	}

	public static int quantas(int nivel) {
		return 3 + nivel;
	}

	/** O orbe na mão, ou null. */
	public static MagicoItem naMao(PlayerEntity p) {
		MagicoItem x = MagicoItem.naMao(p);
		return x != null && x.nome.equals("orbe_laminas") ? x : null;
	}

	/** O nível do melhor orbe na mão ou no inventário; 0 se não tiver nenhum. */
	public static int guardado(PlayerEntity p) {
		MagicoItem x = naMao(p);
		int n = x == null ? 0 : x.nivel;
		if (x == null && !Porte.pode(p, new net.minecraft.item.ItemStack(net.minecraft.registry.Registries.ITEM.get(SwordMasters.id("orbe_laminas"))))) return 0;
		for (int i = 0; i < p.getInventory().size(); i++) if (p.getInventory().getStack(i).getItem() instanceof MagicoItem o && o.nome.equals("orbe_laminas")) n = Math.max(n, o.nivel);
		return n;
	}

	/** Avisa quem está perto; o próprio dono vê pelo inventário. */
	public static void mostrar(net.minecraft.server.network.ServerPlayerEntity p, int nivel) {
		if (p.isSpectator() || p.isInvisible()) return;
		Asas a = new Asas(p.getId(), nivel, p.getAbilities().flying);
		for (var q : p.getServerWorld().getPlayers()) if (q != p && q.networkHandler != null && q.squaredDistanceTo(p) < 96 * 96 && ServerPlayNetworking.canSend(q, Asas.ID)) ServerPlayNetworking.send(q, a);
	}

	/** Botão de atacar: todas as lâminas em quem está na mira. */
	public static boolean atacar(PlayerEntity p) {
		MagicoItem x = naMao(p);
		if (x == null || p.isSpectator() || !p.isAlive() || !(p.getWorld() instanceof ServerWorld m) || Estados.falta(p, "laminas") > 0) return false;
		LivingEntity e = alvo(p, ALCANCE, 0.93);
		if (e == null) return false;
		Estados.ligar(p, "laminas", ESPERA);
		lancar(p, m, List.of(e), x.nivel, p.getAttributeValue(EntityAttributes.GENERIC_ATTACK_DAMAGE) * 0.35 * quantas(x.nivel));
		return true;
	}

	/** Todas as lâminas, divididas entre os alvos. */
	static void lancar(PlayerEntity p, ServerWorld m, List<LivingEntity> l, int nivel, double total) {
		int n = quantas(nivel);
		int[] ids = new int[n];
		for (int i = 0; i < n; i++) {
			LivingEntity e = l.get(i % l.size());
			ids[i] = e.getId();
			chegar(p, m, e, IDA + i * PASSO, total / n);
		}
		mandar(p, m, new Voo(p.getId(), 0, ids));
		som(m, "+laminas", p.getPos(), 1.2, 0.9);
	}

	/** Uma lâmina só, da guarda. */
	static void uma(PlayerEntity p, ServerWorld m, LivingEntity e, int qual, double dano) {
		chegar(p, m, e, IDA, dano);
		mandar(p, m, new Voo(p.getId(), qual, new int[]{e.getId()}));
		som(m, "item.trident.throw", p.getPos(), 1.6, 0.5);
	}

	private static void chegar(PlayerEntity p, ServerWorld m, LivingEntity e, int ticks, double dano) {
		Agenda.depois(ticks, () -> {
			if (!aqui(p, m) || !vale(e) || e.getWorld() != m) return;
			Vec3d q = peito(e);
			e.timeUntilRegen = 0; // cada lâmina fere, mesmo chegando juntas
			ferir(p, e, dano);
			faisca(m, Elemento.VAZIO, q);
			m.spawnParticles(net.minecraft.particle.ParticleTypes.CRIT, q.x, q.y, q.z, 6, 0.2, 0.2, 0.2, 0.2);
			som(m, "entity.player.attack.sweep", q, 1.5, 0.5);
		});
	}

	private static void mandar(PlayerEntity p, ServerWorld m, Voo v) {
		for (var q : m.getPlayers()) if (q.networkHandler != null && q.squaredDistanceTo(p) < 96 * 96 && ServerPlayNetworking.canSend(q, Voo.ID)) ServerPlayNetworking.send(q, v);
	}
}
