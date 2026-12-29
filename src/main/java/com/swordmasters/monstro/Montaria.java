package com.swordmasters.monstro;

import com.swordmasters.Combate;
import com.swordmasters.Elemento;
import com.swordmasters.Util;
import com.swordmasters.classe.Monarcas;
import com.swordmasters.mixin.PuloAccessor;
import com.swordmasters.nivel.Niveis;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/** Lobo Gigante, Cavalo de Guerra e Cervo do Luar: vêm pelas rédeas, levam o dono e somem quando ficam sozinhos. */
public class Montaria extends Soldado {
	private static final int ESPERA = 200;
	/** lobo, cavalo ou cervo. */
	public final String qual;
	private int sozinha;

	public Montaria(EntityType<? extends Monstro> tipo, World mundo, Especie especie) {
		super(tipo, mundo, especie);
		qual = especie.id().substring(9);
		var degrau = getAttributeInstance(EntityAttributes.GENERIC_STEP_HEIGHT);
		if (degrau != null) degrau.setBaseValue(1.1);
	}

	@Override
	protected void initGoals() {}

	@Override
	public boolean damage(DamageSource fonte, float dano) {
		return fonte.isIn(DamageTypeTags.BYPASSES_INVULNERABILITY) && aplicarDano(fonte, dano);
	}

	@Override
	public boolean isPushable() {
		return false;
	}

	// ---------- levar o dono ----------
	@Override
	public LivingEntity getControllingPassenger() {
		return getFirstPassenger() instanceof PlayerEntity p ? p : null;
	}

	@Override
	protected boolean canAddPassenger(Entity e) {
		return getPassengerList().isEmpty();
	}

	@Override
	protected ActionResult interactMob(PlayerEntity p, Hand h) {
		if (p.isSneaking() || p.hasVehicle() || hasPassengers()) return ActionResult.PASS;
		if (!getWorld().isClient) {
			if (p != dono) return ActionResult.FAIL;
			p.startRiding(this);
		}
		return ActionResult.success(getWorld().isClient);
	}

	@Override
	protected Vec3d getPassengerAttachmentPos(Entity e, EntityDimensions d, float escala) {
		double alto = switch (qual) {
			case "lobo" -> 1.5;
			case "cavalo" -> 1.62;
			default -> 1.4;
		};
		return new Vec3d(0, alto, qual.equals("lobo") ? -0.15 : 0).rotateY((float) Math.toRadians(-bodyYaw));
	}

	@Override
	protected Vec3d getControlledMovementInput(PlayerEntity p, Vec3d v) {
		float f = p.forwardSpeed;
		return new Vec3d(p.sidewaysSpeed * 0.5, 0, f < 0 ? f * 0.35 : f);
	}

	@Override
	protected float getSaddledSpeed(PlayerEntity p) {
		return (float) getAttributeValue(EntityAttributes.GENERIC_MOVEMENT_SPEED);
	}

	/** Roda em quem conduz: vira com a câmera e pula com a tecla de pular. */
	@Override
	protected void tickControlled(PlayerEntity p, Vec3d entrada) {
		super.tickControlled(p, entrada);
		setRotation(p.getYaw(), p.getPitch() * 0.5f);
		prevYaw = bodyYaw = headYaw = getYaw();
		if (!isLogicalSideForUpdatingMovement() || !((PuloAccessor) p).swordmasters$pulando()) return;
		Vec3d v = getVelocity();
		if (isOnGround()) {
			double g = Math.toRadians(getYaw()), frente = p.forwardSpeed > 0 ? qual.equals("lobo") ? 0.75 : 0.4 : 0;
			setVelocity(v.x - Math.sin(g) * frente, qual.equals("cervo") ? 1.05 : qual.equals("lobo") ? 0.72 : 0.68, v.z + Math.cos(g) * frente);
			velocityDirty = true;
		} else if (qual.equals("cervo") && v.y < -0.09) setVelocity(v.x, -0.09, v.z); // segurando o pulo, o cervo plana
	}

	/** O jogo não pensa pelo bicho enquanto alguém o conduz; por isso a ajuda da montaria fica aqui, e não no mobTick. */
	@Override
	public void tick() {
		super.tick();
		if (isRemoved() || !(getWorld() instanceof ServerWorld m)) return;
		if (!(getControllingPassenger() instanceof PlayerEntity p)) {
			if (++sozinha > ESPERA) Monarcas.sumir(this);
			return;
		}
		sozinha = 0;
		int n = Niveis.de(p).nivel;
		switch (qual) {
			// morde quem estiver na frente
			case "lobo" -> {
				if (age % 24 != 0) return;
				for (LivingEntity e : Util.inimigos(m, getPos().add(Util.plana(this).multiply(1.8)), 2.6)) {
					if (e == p || e instanceof PlayerEntity) continue;
					swingHand(Hand.MAIN_HAND);
					e.timeUntilRegen = 0;
					Combate.golpear(null, p, e, 10 + n * 0.6);
					Util.efeito(e, StatusEffects.SLOWNESS, 2, 1);
					Util.faisca(m, Elemento.GELO, e.getPos().add(0, e.getHeight() * 0.6, 0));
					Util.som(m, "entity.wolf.growl", getPos(), 0.7, 1);
					return;
				}
			}
			// atropela enquanto corre
			case "cavalo" -> {
				if (age % 8 != 0) return;
				double anda = new Vec3d(getX() - lastX8, 0, getZ() - lastZ8).length();
				lastX8 = getX();
				lastZ8 = getZ();
				if (anda < 1.1 || anda > 12) return;
				for (LivingEntity e : Util.inimigos(m, getPos(), 2.1)) if (e != p && !(e instanceof PlayerEntity)) {
					Combate.golpear(null, p, e, 8 + n * 0.45);
					Util.empurrarDe(e, getPos(), 0.8, 0.35);
					Util.som(m, "entity.horse.gallop", getPos(), 0.8, 1);
				}
			}
			// a luz do cervo cura devagar e clareia a noite
			default -> {
				if (age % 60 != 0) return;
				p.heal(1);
				Util.efeitoOculto(p, StatusEffects.NIGHT_VISION, 15, 0);
				Util.faisca(m, Elemento.LUZ, getPos().add(0, 1.6, 0));
			}
		}
	}

	private double lastX8, lastZ8;

	/** Golpe de chefe derruba quem está montado. */
	public static void derrubar(PlayerEntity p) {
		if (!(p.getVehicle() instanceof Montaria e)) return;
		com.swordmasters.Agenda.depois(1, () -> {
			if (p.getVehicle() == e) p.stopRiding();
			if (!e.isRemoved()) Monarcas.sumir(e);
			for (var i : com.swordmasters.mundo.RedeasItem.TODAS) p.getItemCooldownManager().set(i, 200);
			Util.avisar(p, "derrubado");
		});
	}
}
