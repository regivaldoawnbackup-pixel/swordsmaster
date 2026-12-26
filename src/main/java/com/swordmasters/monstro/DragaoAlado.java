package com.swordmasters.monstro;

import com.swordmasters.mixin.PuloAccessor;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MovementType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/** O dragão adulto: voa para onde o dono olha e leva um amigo na garupa. */
public class DragaoAlado extends Soldado {
	public DragaoAlado(EntityType<? extends Monstro> tipo, World mundo, Especie especie) {
		super(tipo, mundo, especie);
		setNoGravity(true);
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

	// ---------- Montaria ----------
	@Override
	public LivingEntity getControllingPassenger() {
		return getFirstPassenger() instanceof PlayerEntity p ? p : null;
	}

	@Override
	protected boolean canAddPassenger(Entity e) {
		return getPassengerList().size() < 2;
	}

	@Override
	protected ActionResult interactMob(PlayerEntity p, Hand h) {
		if (p.isSneaking() || p.hasVehicle() || getPassengerList().size() != 1) return ActionResult.PASS;
		if (!getWorld().isClient()) p.startRiding(this);
		return ActionResult.success(getWorld().isClient());
	}

	@Override
	protected Vec3d getPassengerAttachmentPos(Entity e, EntityDimensions d, float escala) {
		return new Vec3d(0, 2.15, getPassengerList().indexOf(e) > 0 ? -0.65 : 0.35).rotateY((float) Math.toRadians(-bodyYaw));
	}

	@Override
	protected void tickControlled(PlayerEntity p, Vec3d entrada) {
		super.tickControlled(p, entrada);
		setRotation(p.getYaw(), p.getPitch() * 0.5f);
		prevYaw = bodyYaw = headYaw = getYaw();
	}

	@Override
	public void travel(Vec3d entrada) {
		Vec3d v = getVelocity().multiply(0.88);
		if (getControllingPassenger() instanceof PlayerEntity p) {
			double frente = p.forwardSpeed < 0 ? p.forwardSpeed * 0.5 : p.forwardSpeed;
			Vec3d quer = p.getRotationVector().multiply(frente).add(Vec3d.fromPolar(0, p.getYaw() - 90).multiply(p.sidewaysSpeed * 0.7));
			if (((PuloAccessor) p).swordmasters$pulando()) quer = quer.add(0, 0.7, 0);
			v = v.add(quer.multiply(0.085));
		}
		setVelocity(v);
		move(MovementType.SELF, v);
		updateLimbs(true);
	}
}
