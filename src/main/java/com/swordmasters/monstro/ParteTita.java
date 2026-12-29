package com.swordmasters.monstro;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.world.World;

/** Um punho do Titã (lado -1 ou 1): invisível, no lugar onde o modelo mostra a mão. Quebrar os dois abre o núcleo (lado 0). */
public class ParteTita extends Monstro {
	public Tita dono;
	public int lado;

	public ParteTita(EntityType<? extends Monstro> tipo, World mundo, Especie e) {
		super(tipo, mundo, e);
		noClip = true;
		setNoGravity(true);
		setPersistent();
	}

	@Override
	protected void initGoals() {}

	@Override
	public boolean ritmada() {
		return true;
	}

	@Override
	public void tick() {
		super.tick();
		if (getWorld().isClient) return;
		if (dono == null || dono.isRemoved() || !dono.isAlive()) {
			discard();
			return;
		}
		acalmar();
		if (isAlive()) dono.levar(this);
	}

	@Override
	public void tickMovement() {} // quem o move é o braço

	@Override
	public void updateTrackedPositionAndAngles(double x, double y, double z, float yaw, float pitch, int passos) {
		setPosition(x, y, z); // sem deslizar: o alvo tem de estar onde o punho está
	}

	@Override
	public boolean damage(DamageSource f, float dano) {
		if (lado == 0) return dono != null && dono.damage(f, dano); // o núcleo é o próprio Titã
		if (!super.damage(f, dano)) return false;
		if (dono != null && f.getAttacker() instanceof PlayerEntity p) dono.sentir(p);
		return true;
	}

	@Override
	public void onDeath(DamageSource f) {
		if (!dead && dono != null && lado != 0) dono.quebrarParte(lado);
		dead = true;
		discard();
	}

	@Override
	public boolean isInvisible() {
		return true;
	}

	@Override
	public boolean canTarget(LivingEntity e) {
		return false;
	}

	@Override
	public boolean isPushable() {
		return false;
	}

	@Override
	protected void pushAway(net.minecraft.entity.Entity e) {}

	@Override
	public boolean shouldSave() {
		return false;
	}
}
