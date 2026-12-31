package com.swordmasters;

import com.swordmasters.classe.Classes;
import com.swordmasters.monstro.Monstro;
import com.swordmasters.nivel.Ficha;
import com.swordmasters.nivel.Niveis;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.block.BlockState;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.particle.BlockStateParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** Deslizar, pular de novo no ar e subir numa beirada. O jogo de quem se mexe já saiu andando; aqui se confere, se mostra aos outros e a rasteira derruba. */
public final class Movimento {
	public static final int DESLIZA = 0, PULA = 1, SOBE = 2;
	/** Quanto dura o deslize, e o nível em que as classes ágeis aprendem o pulo duplo. */
	public static final int DURA = 13, NIVEL = 15;
	private static final List<String> AGEIS = List.of("especialista", "assassino", "arqueira", "lutador");
	private static final Map<UUID, long[]> QUANDO = new HashMap<>();

	/** Servidor -> todos por perto: quem fez o quê, e para onde. */
	public record Moveu(int quem, int tipo, float giro) implements CustomPayload {
		public static final Id<Moveu> ID = new Id<>(SwordMasters.id("moveu"));
		public static final PacketCodec<RegistryByteBuf, Moveu> CODEC = PacketCodec.ofStatic((b, v) -> {
			b.writeVarInt(v.quem);
			b.writeVarInt(v.tipo);
			b.writeFloat(v.giro);
		}, b -> new Moveu(b.readVarInt(), b.readVarInt(), b.readFloat()));

		@Override
		public Id<? extends CustomPayload> getId() {
			return ID;
		}
	}

	private Movimento() {}

	static void registrar() {
		PayloadTypeRegistry.playS2C().register(Moveu.ID, Moveu.CODEC);
	}

	/** Pulo duplo e parede de três blocos são de quem luta leve. */
	public static boolean agil(Ficha f) {
		return f.nivel >= NIVEL && AGEIS.stream().anyMatch(c -> Classes.tem(f, c));
	}

	public static boolean mover(PlayerEntity p, int tipo, int giro) {
		Ficha f = Niveis.de(p);
		if (tipo < 0 || tipo > 2 || f.semMovimento || !p.isAlive() || p.isSpectator() || p.hasVehicle() || p.isTouchingWater() || p.isFallFlying() || Atordoar.tonto(p) || tipo == PULA && !agil(f)) return false;
		long[] q = QUANDO.computeIfAbsent(p.getUuid(), k -> new long[3]);
		if (q[tipo] > Agenda.agora()) return false;
		q[tipo] = Agenda.agora() + (tipo == DESLIZA ? 20 : 5);
		p.fallDistance = 0;
		p.addExhaustion(tipo == SOBE ? 0.1f : 0.2f);
		if (!(p.getWorld() instanceof ServerWorld m)) return true;
		Moveu r = new Moveu(p.getId(), tipo, giro);
		for (ServerPlayerEntity s : PlayerLookup.tracking(p)) if (s != p && ServerPlayNetworking.canSend(s, Moveu.ID)) ServerPlayNetworking.send(s, r);
		if (tipo == DESLIZA) deslizar(p, m);
		else if (tipo == PULA) {
			Util.som(m, "entity.breeze.jump", p.getPos(), 1.5, 0.5);
			Util.anel(m, 0xD8F8F0, p.getPos(), 1.2);
			m.spawnParticles(Po.de("vento", 0xFFFFFF, 1), p.getX(), p.getY() + 0.1, p.getZ(), 7, 0.3, 0.05, 0.3, 0.06);
		} else Util.som(m, "item.armor.equip_leather", p.getPos(), 1.3, 0.6);
		return true;
	}

	/** O pé vai na frente: quem estiver no caminho leva a rasteira e perde o chão. */
	private static void deslizar(PlayerEntity p, ServerWorld m) {
		Util.som(m, "entity.player.attack.sweep", p.getPos(), 0.6, 0.35);
		Set<LivingEntity> foi = new HashSet<>();
		Agenda.repetir(DURA, 1, i -> {
			if (!p.isAlive() || p.getWorld() != m) return;
			BlockState b = p.getSteppingBlockState();
			if (p.isOnGround() && !b.isAir()) {
				m.spawnParticles(new BlockStateParticleEffect(ParticleTypes.BLOCK, b), p.getX(), p.getY() + 0.1, p.getZ(), 4, 0.2, 0.03, 0.2, 0.1);
				if (i % 3 == 0) Util.som(m, b.getSoundGroup().getStepSound().getId().getPath(), p.getPos(), 0.8, 0.5);
			}
			for (LivingEntity e : com.swordmasters.classe.Alvos.perto(m, p.getPos(), 1.5)) if (e != p && foi.add(e)) {
				com.swordmasters.classe.Alvos.ferir(p, e, p.getAttributeValue(EntityAttributes.GENERIC_ATTACK_DAMAGE) * 0.35);
				Util.som(m, "entity.player.attack.knockback", e.getPos(), 1.2, 0.8);
				if (e instanceof Monstro x && x.especie.chefe()) continue;
				Util.efeito(e, StatusEffects.SLOWNESS, 1.5, 3);
				Util.empurrar(e, 0, 0, 0.32);
			}
		});
	}

	static void esquecer(UUID id) {
		QUANDO.remove(id);
	}

	static void limpar() {
		QUANDO.clear();
	}
}
