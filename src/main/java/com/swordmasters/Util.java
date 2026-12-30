package com.swordmasters;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LightningEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.passive.AbstractHorseEntity;
import net.minecraft.entity.passive.MerchantEntity;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.Registries;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.tag.EntityTypeTags;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class Util {
	private Util() {}

	public static boolean vale(Entity e) {
		return e != null && e.isAlive() && !e.isRemoved();
	}

	public static boolean mortoVivo(Entity e) {
		return e.getType().isIn(EntityTypeTags.UNDEAD);
	}

	/** Para onde o jogador olha, sem a inclinação. */
	public static Vec3d plana(Entity e) {
		return Vec3d.fromPolar(0, e.getYaw());
	}

	/** Seres em volta, poupando jogadores, aldeões, suportes e bichos domados. */
	public static List<LivingEntity> inimigos(ServerWorld m, Vec3d pos, double raio) {
		return m.getEntitiesByClass(LivingEntity.class, Box.of(pos, raio * 2, raio * 2, raio * 2), e ->
				vale(e) && (!(e instanceof PlayerEntity) || com.swordmasters.vila.Guerra.rival(e)) && !(e instanceof com.swordmasters.monstro.Soldado) && !(e instanceof ArmorStandEntity) && !(e instanceof MerchantEntity)
						&& !(e instanceof TameableEntity t && t.isTamed()) && !(e instanceof AbstractHorseEntity h && h.isTame())
						&& e.getPos().squaredDistanceTo(pos) <= raio * raio);
	}

	public static void efeito(LivingEntity e, RegistryEntry<StatusEffect> id, double segundos, int nivel) {
		if (vale(e)) e.addStatusEffect(new StatusEffectInstance(id, (int) Math.round(segundos * 20), nivel));
	}

	public static void efeitoOculto(LivingEntity e, RegistryEntry<StatusEffect> id, double segundos, int nivel) {
		if (vale(e)) e.addStatusEffect(new StatusEffectInstance(id, (int) Math.round(segundos * 20), nivel, true, false, true));
	}

	public static void queimar(LivingEntity e, int segundos) {
		if (vale(e)) e.setOnFireForTicks(segundos * 20);
	}

	/** Põe fogo de verdade no alvo, com as chamas subindo na hora. */
	public static void incendiar(ServerWorld m, LivingEntity e, int segundos) {
		if (!vale(e)) return;
		e.setFrozenTicks(0);
		queimar(e, segundos);
		m.spawnParticles(ParticleTypes.FLAME, e.getX(), e.getBodyY(0.5), e.getZ(), 18, e.getWidth() * 0.4, e.getHeight() * 0.3, e.getWidth() * 0.4, 0.03);
		m.spawnParticles(ParticleTypes.LAVA, e.getX(), e.getBodyY(0.5), e.getZ(), 3, 0.2, 0.2, 0.2, 0);
		som(m, "item.firecharge.use", e.getPos(), 1.2, 0.5);
	}

	/** Lento e coberto de gelo, como quem afundou na neve fofa. */
	public static void congelar(ServerWorld m, LivingEntity e, int segundos, int nivel) {
		if (!vale(e)) return;
		efeito(e, net.minecraft.entity.effect.StatusEffects.SLOWNESS, segundos, nivel);
		if (e.canFreeze()) e.setFrozenTicks(e.getMinFreezeDamageTicks() + segundos * 20);
		m.spawnParticles(ParticleTypes.SNOWFLAKE, e.getX(), e.getBodyY(0.6), e.getZ(), 16, 0.35, 0.4, 0.35, 0.03);
		som(m, "block.glass.break", e.getPos(), 1.5, 0.5);
	}

	public static void empurrar(LivingEntity e, double x, double z, double cima) {
		if (!vale(e) || com.swordmasters.classe.Passivas.firme(e)) return;
		double k = e instanceof PlayerEntity ? 1 : 1 - e.getAttributeValue(net.minecraft.entity.attribute.EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE);
		if (k <= 0) return;
		e.setVelocity(x * k, cima * k, z * k);
		e.velocityModified = true;
	}

	/** Impulso do próprio poder: quem não pode ser empurrado também precisa conseguir avançar e saltar. */
	public static void saltar(PlayerEntity p, double x, double z, double cima) {
		if (!vale(p)) return;
		p.setVelocity(x, cima, z);
		p.velocityModified = true;
	}

	/** Entrega ao jogador; o que não couber cai no chão com o nome dele, e volta junto quando ele sai de uma arena. */
	public static void dar(PlayerEntity p, net.minecraft.item.ItemStack s) {
		while (!s.isEmpty()) {
			net.minecraft.item.ItemStack q = s.split(s.getMaxCount());
			p.getInventory().insertStack(q);
			if (!q.isEmpty()) p.dropItem(q, false, true);
		}
	}

	/** Força positiva afasta do centro; negativa puxa. */
	public static void empurrarDe(LivingEntity e, Vec3d centro, double forca, double cima) {
		double dx = e.getX() - centro.x;
		double dz = e.getZ() - centro.z;
		double d = Math.hypot(dx, dz);
		if (d < 1e-4) d = 1;
		empurrar(e, dx / d * forca, dz / d * forca, cima);
	}

	/** A partícula do elemento, com o desenho e o movimento dele. */
	public static Po po(Elemento e, float tamanho) {
		return Po.de(e, tamanho);
	}

	/** Onda de choque deitada no chão, que abre até o raio. */
	public static void anel(ServerWorld m, int cor, Vec3d p, double raio) {
		m.spawnParticles(Po.de("onda", cor, (float) raio), p.x, p.y + 0.08, p.z, 1, 0, 0, 0, 0);
	}

	public static void faisca(ServerWorld m, Elemento tipo, Vec3d p) {
		if (Efeitos.passa()) m.spawnParticles(po(tipo, 1.2f), p.x, p.y, p.z, 3, 0.22, 0.22, 0.22, 0);
	}

	public static void circulo(ServerWorld m, Elemento tipo, Vec3d p, double raio, int pontos, double giro) {
		for (int i = 0; i < pontos; i++) {
			double a = (double) i / pontos * Math.PI * 2 + giro;
			faisca(m, tipo, p.add(Math.cos(a) * raio, 0.4, Math.sin(a) * raio));
		}
	}

	/** Anel que se abre no chão até o raio dado. */
	public static void onda(ServerWorld m, Elemento tipo, Vec3d p, double raio) {
		Agenda.repetir(4, 2, i -> {
			double r = raio * (i + 1) / 4;
			int pontos = Math.min(64, (int) (r * 7) + 6);
			Po po = po(tipo, 1.1f);
			if (i == 0) anel(m, tipo.cor, p, raio);
			for (int n = 0; n < pontos; n++) {
				if (!Efeitos.passa()) continue;
				double a = (double) n / pontos * Math.PI * 2;
				m.spawnParticles(po, p.x + Math.cos(a) * r, p.y + 0.15, p.z + Math.sin(a) * r, 1, 0, 0, 0, 0);
			}
		});
	}

	public static void explosao(ServerWorld m, Vec3d p) {
		// sem a nuvem branca do jogo, que tampa a visão
		int n = Efeitos.nivel() == 0 ? 1 : 2;
		m.spawnParticles(ParticleTypes.EXPLOSION, p.x, p.y + 0.6, p.z, 1, 0.3, 0.2, 0.3, 0);
		m.spawnParticles(ParticleTypes.FLAME, p.x, p.y + 0.5, p.z, 36 / n, 0.4, 0.4, 0.4, 0.16);
		m.spawnParticles(ParticleTypes.LAVA, p.x, p.y + 0.4, p.z, 10 / n, 0.8, 0.2, 0.8, 0);
		m.spawnParticles(ParticleTypes.CRIT, p.x, p.y + 0.8, p.z, 14 / n, 0.6, 0.5, 0.6, 0.5);
		m.spawnParticles(Po.de("brasa", 0xFFB040, 1.4f), p.x, p.y + 0.6, p.z, 24 / n, 0.7, 0.4, 0.7, 0.14);
		anel(m, 0xFFC070, p, 3.5);
	}

	public static void som(ServerWorld m, String id, Vec3d p, double tom, double volume) {
		SoundEvent s = Registries.SOUND_EVENT.get(id.startsWith("+") ? SwordMasters.id(id.substring(1)) : Identifier.ofVanilla(id));
		if (s != null) m.playSound(null, p.x, p.y, p.z, s, SoundCategory.PLAYERS, (float) volume, (float) tom);
	}

	public static void avisar(PlayerEntity p, String chave, Object... args) {
		Barra.avisar(p, Text.translatable("swordmasters.aviso." + chave, args));
	}

	public static BlockHitResult bloco(PlayerEntity p, Vec3d de, Vec3d dir, double alcance, boolean liquidos) {
		return p.getWorld().raycast(new RaycastContext(de, de.add(dir.multiply(alcance)), RaycastContext.ShapeType.OUTLINE,
				liquidos ? RaycastContext.FluidHandling.ANY : RaycastContext.FluidHandling.NONE, p));
	}

	public static LivingEntity naMira(PlayerEntity p, double alcance) {
		Vec3d olho = p.getEyePos();
		Vec3d dir = p.getRotationVector();
		BlockHitResult b = bloco(p, olho, dir, alcance, false);
		Vec3d fim = b.getType() == HitResult.Type.MISS ? olho.add(dir.multiply(alcance)) : b.getPos();
		LivingEntity melhor = null;
		double perto = Double.MAX_VALUE;
		for (Entity e : p.getWorld().getOtherEntities(p, new Box(olho, fim).expand(1), e -> e instanceof LivingEntity l && vale(l) && !e.isSpectator())) {
			Box caixa = e.getBoundingBox().expand(0.3);
			Optional<Vec3d> bate = caixa.contains(olho) ? Optional.of(olho) : caixa.raycast(olho, fim);
			if (bate.isEmpty()) continue;
			double d = bate.get().squaredDistanceTo(olho);
			if (d < perto) {
				perto = d;
				melhor = (LivingEntity) e;
			}
		}
		return melhor;
	}

	/** Mob ou bloco na mira; avisa e devolve null se não houver. */
	public static Vec3d mirar(PlayerEntity p, double alcance) {
		LivingEntity e = naMira(p, alcance);
		if (e != null) return e.getPos();
		BlockHitResult b = bloco(p, p.getEyePos(), p.getRotationVector(), alcance, false);
		if (b.getType() != HitResult.Type.MISS) return Vec3d.ofBottomCenter(b.getBlockPos().up());
		avisar(p, "mira");
		return null;
	}

	/**
	 * Relâmpago do poder: o clarão é visual e o dano é aplicado só nos inimigos,
	 * para não incendiar o cenário nem ferir aliados.
	 */
	public static void relampago(PlayerEntity p, ServerWorld m, Vec3d pos) {
		LightningEntity r = EntityType.LIGHTNING_BOLT.create(m);
		if (r != null) {
			r.refreshPositionAfterTeleport(pos);
			r.setCosmetic(true);
			m.spawnEntity(r);
		}
		for (LivingEntity e : inimigos(m, pos, 3)) {
			e.damage(new net.minecraft.entity.damage.DamageSource(m.getDamageSources().lightningBolt().getTypeRegistryEntry(), p), 5);
			queimar(e, 8);
		}
		faisca(m, Elemento.RAIO, pos.add(0, 1, 0));
		onda(m, Elemento.RAIO, pos, 3);
	}

	public static <T> List<T> primeiros(List<T> l, int n) {
		return new ArrayList<>(l.subList(0, Math.min(n, l.size())));
	}
}
