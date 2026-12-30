package com.swordmasters;

import com.swordmasters.monstro.Monstro;
import com.swordmasters.nivel.Ficha;
import com.swordmasters.nivel.Hab;
import com.swordmasters.nivel.Niveis;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Rolar para o lado: por um instante nada acerta. Quem rola na hora exata de um golpe ganha o contra-ataque. */
public final class Rolamento {
	public static final int DURA = 9, CONTRA = 60;
	private static final int INTOCAVEL = 9, CARGAS = 2, RECARGA = 64;

	/** Servidor -> todos por perto: a cambalhota. */
	public record Rolou(int quem, float giro) implements CustomPayload {
		public static final Id<Rolou> ID = new Id<>(SwordMasters.id("rolou"));
		public static final PacketCodec<RegistryByteBuf, Rolou> CODEC = PacketCodec.ofStatic((b, v) -> {
			b.writeVarInt(v.quem);
			b.writeFloat(v.giro);
		}, b -> new Rolou(b.readVarInt(), b.readFloat()));

		@Override
		public Id<? extends CustomPayload> getId() {
			return ID;
		}
	}

	/** Servidor -> quem rola: o fôlego que sobrou, e se acabou de fazer uma esquiva perfeita. */
	public record Folego(int cargas, int falta, int total, boolean perfeito) implements CustomPayload {
		public static final Id<Folego> ID = new Id<>(SwordMasters.id("folego"));
		public static final PacketCodec<RegistryByteBuf, Folego> CODEC = PacketCodec.ofStatic((b, v) -> {
			b.writeVarInt(v.cargas);
			b.writeVarInt(v.falta);
			b.writeVarInt(v.total);
			b.writeBoolean(v.perfeito);
		}, b -> new Folego(b.readVarInt(), b.readVarInt(), b.readVarInt(), b.readBoolean()));

		@Override
		public Id<? extends CustomPayload> getId() {
			return ID;
		}
	}

	private static final class Estado {
		int cargas = CARGAS;
		long volta, ate, contra;
		boolean usou;
	}

	private static final Map<UUID, Estado> QUEM = new HashMap<>();

	private Rolamento() {}

	static void registrar() {
		PayloadTypeRegistry.playS2C().register(Rolou.ID, Rolou.CODEC);
		PayloadTypeRegistry.playS2C().register(Folego.ID, Folego.CODEC);
	}

	private static Estado de(PlayerEntity p) {
		return QUEM.computeIfAbsent(p.getUuid(), k -> new Estado());
	}

	private static int cargas(Ficha f) {
		return CARGAS + (int) f.bonus("rolos");
	}

	/** Agilidade encurta a espera. */
	private static int recarga(Ficha f) {
		return Math.max(26, Math.round((RECARGA - Math.min(25, f.hab(Hab.AGIL)) - 0.16f * Math.max(0, f.hab(Hab.AGIL) - 25)) * (1 - f.bonus("folegoRolo") / 100)));
	}

	/** O jogo já saiu andando; aqui se confere o fôlego e vale a proteção. */
	public static boolean rolar(PlayerEntity p, int giro) {
		if (!p.isAlive() || p.isSpectator() || p.hasVehicle() || p.isTouchingWater() || Atordoar.tonto(p)) return false;
		Estado e = de(p);
		Ficha f = Niveis.de(p);
		if (e.cargas < 1 || e.ate > Agenda.agora()) {
			avisar(p, e, f, false);
			return false;
		}
		if (e.cargas >= cargas(f)) e.volta = Agenda.agora() + recarga(f);
		e.cargas--;
		e.ate = Agenda.agora() + INTOCAVEL;
		e.usou = false;
		p.addExhaustion(0.4f);
		if (p.getWorld() instanceof ServerWorld m) {
			Util.som(m, "item.armor.equip_leather", p.getPos(), 1.5, 0.7);
			Util.som(m, "entity.phantom.flap", p.getPos(), 1.7, 0.35);
			m.spawnParticles(net.minecraft.particle.ParticleTypes.CLOUD, p.getX(), p.getY() + 0.15, p.getZ(), 6, 0.25, 0.05, 0.25, 0.02);
			Rolou r = new Rolou(p.getId(), giro);
			for (ServerPlayerEntity q : PlayerLookup.tracking(p)) if (ServerPlayNetworking.canSend(q, Rolou.ID)) ServerPlayNetworking.send(q, r);
			if (p instanceof ServerPlayerEntity s && s.networkHandler != null && ServerPlayNetworking.canSend(s, Rolou.ID)) ServerPlayNetworking.send(s, r);
		}
		avisar(p, e, f, false);
		return true;
	}

	private static void avisar(PlayerEntity p, Estado e, Ficha f, boolean perfeito) {
		if (p instanceof ServerPlayerEntity s && s.networkHandler != null && ServerPlayNetworking.canSend(s, Folego.ID))
			ServerPlayNetworking.send(s, new Folego(e.cargas, e.cargas >= cargas(f) ? 0 : (int) Math.max(0, e.volta - Agenda.agora()), recarga(f), perfeito));
	}

	/** A cada tick de cada jogador. */
	static void cuidar(PlayerEntity p) {
		Estado e = QUEM.get(p.getUuid());
		if (e == null) return;
		Ficha f = Niveis.de(p);
		int max = cargas(f);
		if (e.cargas > max) e.cargas = max;
		if (e.cargas >= max || e.volta > Agenda.agora()) return;
		e.cargas++;
		e.volta = Agenda.agora() + recarga(f);
		avisar(p, e, f, false);
	}

	public static boolean rolando(PlayerEntity p) {
		Estado e = QUEM.get(p.getUuid());
		return e != null && e.ate > Agenda.agora();
	}

	/** Verdadeiro se o golpe passou por cima. Queda, fogo e fome não se desviam. */
	static boolean desviar(PlayerEntity p, DamageSource d) {
		if (!rolando(p) || d.isIn(DamageTypeTags.BYPASSES_INVULNERABILITY)) return false;
		if (d.getAttacker() == null && !d.isIn(DamageTypeTags.IS_EXPLOSION) && !d.isIn(DamageTypeTags.IS_PROJECTILE)) return false;
		if (d.getAttacker() == p) return false;
		Estado e = de(p);
		if (e.usou) return true;
		e.usou = true;
		Ficha f = Niveis.de(p);
		e.contra = Agenda.agora() + CONTRA;
		e.cargas = Math.min(cargas(f), e.cargas + 1);
		Mana.somar(p, f.manaMax() / 10);
		if (p.getWorld() instanceof ServerWorld m) {
			Util.anel(m, 0x9FF0FF, p.getPos(), 2.6);
			m.spawnParticles(Po.de("faisca", 0xC8F6FF, 1.3f), p.getX(), p.getBodyY(0.5), p.getZ(), 16, 0.4, 0.6, 0.4, 0.12);
			Util.som(m, "block.amethyst_block.chime", p.getPos(), 1.5, 1.6);
			Util.som(m, "entity.player.attack.sweep", p.getPos(), 1.7, 0.6);
		}
		if (d.getAttacker() instanceof LivingEntity a) {
			if (a instanceof Monstro c && c.especie.chefe()) c.abalar(0.06f);
			else Util.efeito(a, StatusEffects.SLOWNESS, 1.5, 2);
		}
		com.swordmasters.classe.Talentos.esquivou(p);
		com.swordmasters.nivel.Missoes.anotar(p, "esquiva");
		if (!com.swordmasters.classe.Porte.sabe(Niveis.de(p), "escudo")) com.swordmasters.nivel.Missoes.anotar(p, "perfeito");
		avisar(p, e, f, true);
		return true;
	}

	/** Um aparo com a arma também abre o contra-ataque. */
	static void abrirContra(PlayerEntity p) {
		de(p).contra = Agenda.agora() + CONTRA;
	}

	/** Ainda dá tempo de contra-atacar? */
	public static boolean contra(PlayerEntity p) {
		Estado e = QUEM.get(p.getUuid());
		return e != null && e.contra > Agenda.agora();
	}

	/** O próximo golpe depois da esquiva perfeita vale mais, uma vez só. */
	public static float contraAtaque(PlayerEntity p, LivingEntity alvo, float dano) {
		if (!contra(p) || alvo.timeUntilRegen > 10) return dano;
		de(p).contra = 0;
		Numeros.tipo = Numeros.CONTRA;
		if (p.getWorld() instanceof ServerWorld m) {
			Util.som(m, "entity.player.attack.crit", alvo.getPos(), 0.8, 1.2);
			Util.anel(m, 0x9FF0FF, alvo.getPos(), 1.8);
		}
		return dano * (1.5f + Niveis.de(p).bonus("contra") / 100 + (com.swordmasters.mundo.Coliseu.sabe(p, "assassino") ? 0.3f : 0));
	}

	static void esquecer(UUID id) {
		QUEM.remove(id);
	}

	static void limpar() {
		QUEM.clear();
	}
}
