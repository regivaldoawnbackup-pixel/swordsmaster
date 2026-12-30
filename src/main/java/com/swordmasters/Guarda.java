package com.swordmasters;

import com.swordmasters.classe.ArmaItem;
import com.swordmasters.classe.MagicoItem;
import com.swordmasters.classe.Porte;
import com.swordmasters.classe.ReliquiaItem;
import com.swordmasters.monstro.Monstro;
import com.swordmasters.nivel.Missoes;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * A guarda com a própria arma: segurar a tecla cruza a lâmina na frente do corpo e corta mais da metade do golpe que vem de frente.
 * Erguer na hora exata é o aparo: nada passa, o inimigo perde o equilíbrio e o contra-ataque sai mais forte.
 * Cada golpe segurado gasta firmeza; quando ela acaba, a guarda quebra por alguns segundos.
 */
public final class Guarda {
	/** O que os jogos de quem está perto precisam desenhar. */
	public static final int BAIXOU = 0, ERGUEU = 1, SEGUROU = 2, APAROU = 3, QUEBROU = 4, CARREGOU = 5, SOLTOU = 6, TONTEOU = 7, ACORDOU = 8, FINAL = 9;
	public static final int APARO = 6;
	/** Quanto volta por tique, e quanto tempo depois do último golpe começa a voltar. */
	public static final float VOLTA = 1.2f;
	public static final int ESPERA = 24, QUEBRADA = 60;
	private static final int DESCANSO = 14;
	private static final float CORTA = 0.6f;
	private static final Identifier LENTO = SwordMasters.id("guarda");

	public record Sinal(int quem, int que, int resta) implements CustomPayload {
		public static final Id<Sinal> ID = new Id<>(SwordMasters.id("guarda"));
		public static final PacketCodec<RegistryByteBuf, Sinal> CODEC = PacketCodec.ofStatic((b, v) -> {
			b.writeVarInt(v.quem);
			b.writeByte(v.que);
			b.writeByte(v.resta);
		}, b -> new Sinal(b.readVarInt(), b.readByte(), b.readByte()));

		@Override
		public Id<? extends CustomPayload> getId() {
			return ID;
		}
	}

	private static final class Estado {
		boolean erguida;
		long desde = -1000, baixou = -1000, golpe = -1000, quebrada = -1000, segurou = -1000;
		float firmeza = 100;
	}

	private static final Map<UUID, Estado> QUEM = new HashMap<>();
	/** Quem teve o golpe aparado há pouco e ainda está sem equilíbrio. */
	private static final Map<LivingEntity, Long> ABALADOS = new java.util.WeakHashMap<>();

	private Guarda() {}

	static void registrar() {
		PayloadTypeRegistry.playS2C().register(Sinal.ID, Sinal.CODEC);
	}

	private static Estado de(PlayerEntity p) {
		return QUEM.computeIfAbsent(p.getUuid(), k -> new Estado());
	}

	/** Armas de perto do mod: as que têm lâmina ou cabo para cruzar na frente do corpo. */
	public static boolean arma(Item i) {
		return i instanceof EspadaItem || i instanceof ReliquiaItem || i instanceof ArmaItem || i instanceof MagicoItem m && m.tipo == MagicoItem.Tipo.ARMA && !m.arco() && !m.nome.equals("orbe_laminas");
	}

	/** Qualquer lâmina ou machado segura e apara, do mod, do Minecraft ou de outro mod. */
	public static boolean apara(net.minecraft.item.ItemStack s) {
		return arma(s.getItem()) || comum(s);
	}

	/** As que não têm pose própria: espadas, machados e tridente do jogo. */
	public static boolean comum(net.minecraft.item.ItemStack s) {
		return !s.isEmpty() && !arma(s.getItem()) && (s.isIn(net.minecraft.registry.tag.ItemTags.SWORDS) || s.isIn(net.minecraft.registry.tag.ItemTags.AXES) || s.getItem() instanceof net.minecraft.item.SwordItem || s.getItem() instanceof net.minecraft.item.AxeItem || s.getItem() instanceof net.minecraft.item.TridentItem);
	}

	private static boolean pode(PlayerEntity p) {
		return p.isAlive() && !p.isSpectator() && !p.hasVehicle() && !p.isUsingItem() && !p.isFallFlying() && !Atordoar.tonto(p) && apara(p.getMainHandStack()) && Porte.pode(p, p.getMainHandStack());
	}

	public static boolean erguida(PlayerEntity p) {
		Estado e = QUEM.get(p.getUuid());
		return e != null && e.erguida;
	}

	public static float firmeza(PlayerEntity p) {
		return de(p).firmeza;
	}

	/** O pedido do jogador: erguer ou baixar. */
	public static void pedir(PlayerEntity p, boolean ergue) {
		Estado e = de(p);
		long t = Agenda.agora();
		if (!ergue) {
			baixar(p, e);
			return;
		}
		if (e.erguida || !pode(p)) return;
		if (t < e.quebrada + QUEBRADA) {
			mandar(p, e, BAIXOU);
			return;
		}
		e.erguida = true;
		// quem fica abrindo e fechando a guarda sem parar não ganha aparo de graça
		e.desde = t - e.baixou < DESCANSO ? t - APARO : t;
		p.setSprinting(false);
		lento(p, true);
		if (p.getWorld() instanceof ServerWorld m) Util.som(m, "item.armor.equip_chain", p.getPos(), 1.5, 0.6);
		mandar(p, e, ERGUEU);
	}

	private static void baixar(PlayerEntity p, Estado e) {
		if (!e.erguida) return;
		e.erguida = false;
		e.baixou = Agenda.agora();
		lento(p, false);
		mandar(p, e, BAIXOU);
	}

	private static void lento(PlayerEntity p, boolean sim) {
		EntityAttributeInstance a = p.getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED);
		if (a == null) return;
		a.removeModifier(LENTO);
		if (sim) a.addTemporaryModifier(new EntityAttributeModifier(LENTO, -0.45, EntityAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
	}

	private static void mandar(PlayerEntity p, Estado e, int que) {
		if (!(p.getWorld() instanceof ServerWorld)) return;
		Sinal s = new Sinal(p.getId(), que, Math.round(e.firmeza));
		for (ServerPlayerEntity q : PlayerLookup.tracking(p)) if (ServerPlayNetworking.canSend(q, Sinal.ID)) ServerPlayNetworking.send(q, s);
		if (p instanceof ServerPlayerEntity q && q.networkHandler != null && ServerPlayNetworking.canSend(q, Sinal.ID)) ServerPlayNetworking.send(q, s);
	}

	/** Mostra a quem está perto um gesto que não muda a guarda. */
	static void mostrar(PlayerEntity p, int que) {
		mandar(p, de(p), que);
	}

	static boolean abalado(LivingEntity e) {
		Long t = ABALADOS.get(e);
		return t != null && t > Agenda.agora();
	}

	/** Quanto do golpe que acabou de chegar passou pela guarda. */
	public static float fator(PlayerEntity p) {
		Estado e = QUEM.get(p.getUuid());
		return e != null && e.segurou == Agenda.agora() ? 1 - corta(p) : 1;
	}

	private static float corta(PlayerEntity p) {
		return com.swordmasters.mundo.Coliseu.sabe(p, "guardiao") ? 0.75f : CORTA;
	}

	/** Um golpe carregado passa por cima de uma guarda parada; só o aparo o detém. */
	public static void esmagar(PlayerEntity p) {
		Estado e = QUEM.get(p.getUuid());
		if (e == null || !e.erguida || Agenda.agora() - e.desde < APARO) return;
		quebrar(p, e);
	}

	private static void quebrar(PlayerEntity p, Estado e) {
		e.firmeza = 40;
		e.quebrada = Agenda.agora();
		e.erguida = false;
		lento(p, false);
		Util.efeito(p, StatusEffects.SLOWNESS, 1.5, 1);
		if (p.getWorld() instanceof ServerWorld m) Util.som(m, "item.shield.break", p.getPos(), 0.8, 1);
		mandar(p, e, QUEBROU);
	}

	/** A cada tick de cada jogador. */
	static void cuidar(PlayerEntity p) {
		Estado e = QUEM.get(p.getUuid());
		if (e == null) return;
		if (e.erguida && !pode(p)) baixar(p, e);
		long t = Agenda.agora();
		if (e.firmeza < 100 && t > e.golpe + ESPERA && t > e.quebrada + QUEBRADA) e.firmeza = Math.min(100, e.firmeza + (e.erguida ? VOLTA * 0.3f : VOLTA));
	}

	/** Só golpe que vem de alguém e de frente: queda, fogo e fome passam. */
	private static boolean defende(PlayerEntity p, DamageSource d) {
		Estado e = QUEM.get(p.getUuid());
		if (e == null || !e.erguida || d.getAttacker() == null || d.getAttacker() == p || d.isIn(DamageTypeTags.BYPASSES_INVULNERABILITY) || d.isIn(DamageTypeTags.BYPASSES_SHIELD)) return false;
		Vec3d de = d.getSource() != null && d.isIn(DamageTypeTags.IS_PROJECTILE) ? d.getSource().getPos() : d.getAttacker().getPos(), v = de.subtract(p.getPos()).multiply(1, 0, 1);
		if (v.lengthSquared() < 0.05) return true;
		return v.normalize().dotProduct(Vec3d.fromPolar(0, p.getYaw())) > 0.1;
	}

	/** O aparo: verdadeiro se o golpe foi devolvido. */
	static boolean aparar(PlayerEntity p, DamageSource d) {
		if (!defende(p, d)) return false;
		Estado e = de(p);
		long t = Agenda.agora();
		if (t - e.desde >= APARO) return false;
		if (e.golpe == t) return true; // dois golpes no mesmo instante: um aparo só
		e.golpe = t;
		e.firmeza = Math.min(100, e.firmeza + 15);
		Mana.somar(p, com.swordmasters.nivel.Niveis.de(p).manaMax() / 12);
		Rolamento.abrirContra(p);
		if (p.getWorld() instanceof ServerWorld m) {
			Vec3d c = p.getPos().add(0, 1.15, 0).add(Vec3d.fromPolar(0, p.getYaw()).multiply(0.8));
			m.spawnParticles(Po.de("faisca", 0xFFE6A0, 1.5f), c.x, c.y, c.z, 22, 0.12, 0.2, 0.12, 0.34);
			m.spawnParticles(net.minecraft.particle.ParticleTypes.FLASH, c.x, c.y, c.z, 1, 0, 0, 0, 0);
			Util.anel(m, 0xFFE6A0, p.getPos(), 2.2);
			Util.som(m, "item.trident.hit_ground", p.getPos(), 1.7, 1.1);
			Util.som(m, "block.anvil.land", p.getPos(), 1.95, 0.45);
		}
		// flecha e magia de longe só são rebatidas; quem bateu de perto fica atordoado por um instante
		if (d.getAttacker() instanceof LivingEntity a && !d.isIn(DamageTypeTags.IS_PROJECTILE) && a.squaredDistanceTo(p) < 64) {
			if (a instanceof com.swordmasters.monstro.Campeao c) c.aparado();
			else {
				if (a instanceof Monstro c && c.especie.chefe()) c.abalar(0.13f);
				else {
					if (!(a instanceof PlayerEntity)) ABALADOS.put(a, Agenda.agora() + 50);
					if (a.squaredDistanceTo(p) < 30) a.takeKnockback(0.5, p.getX() - a.getX(), p.getZ() - a.getZ());
				}
				Atordoar.aparado(a);
			}
		}
		if (com.swordmasters.mundo.Coliseu.sabe(p, "sanguinario")) p.heal(p.getMaxHealth() * 0.06f);
		Missoes.anotar(p, "perfeito");
		mandar(p, e, APAROU);
		return true;
	}

	/** A guarda comum: corta o dano e gasta firmeza conforme o peso do golpe. */
	static float segurar(PlayerEntity p, DamageSource d, float dano) {
		if (dano <= 0 || !defende(p, d)) return dano;
		Estado e = de(p);
		if (Agenda.agora() - e.desde < APARO) return dano; // este vai ser aparado
		e.golpe = Agenda.agora();
		e.firmeza -= d.getAttacker() instanceof com.swordmasters.monstro.Campeao ? 17 : 10 + Math.min(60, 90 * dano / Math.max(1, p.getMaxHealth()));
		if (p.getWorld() instanceof ServerWorld m) {
			Vec3d c = p.getPos().add(0, 1.1, 0).add(Vec3d.fromPolar(0, p.getYaw()).multiply(0.7));
			m.spawnParticles(Po.de("faisca", 0xFFC060, 1), c.x, c.y, c.z, 8, 0.12, 0.2, 0.12, 0.2);
			Util.som(m, "item.shield.block", p.getPos(), 1.35, 0.8);
		}
		if (!p.isCreative()) p.getMainHandStack().damage(1, p, net.minecraft.entity.EquipmentSlot.MAINHAND);
		if (e.firmeza <= 0) {
			quebrar(p, e);
			return dano * (1 - corta(p) * 0.5f);
		}
		e.segurou = Agenda.agora();
		mandar(p, e, SEGUROU);
		return dano * (1 - corta(p));
	}

	static void esquecer(UUID id) {
		QUEM.remove(id);
	}

	static void limpar() {
		QUEM.clear();
		ABALADOS.clear();
	}
}
