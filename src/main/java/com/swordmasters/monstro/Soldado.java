package com.swordmasters.monstro;

import com.swordmasters.Agenda;
import com.swordmasters.classe.Monarcas;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundFarGoal;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.CreeperEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.world.World;

/** Soldado do Crepúsculo: luta pelo dono e some depois de um tempo. */
public class Soldado extends Monstro {
	public PlayerEntity dono;
	public long ate;
	public boolean voltou;

	public Soldado(EntityType<? extends Monstro> tipo, World mundo, Especie especie) {
		super(tipo, mundo, especie);
	}

	@Override
	protected void initGoals() {
		goalSelector.add(0, new SwimGoal(this));
		goalSelector.add(2, new MeleeAttackGoal(this, 1.25, true));
		goalSelector.add(6, new WanderAroundFarGoal(this, 0.8));
		goalSelector.add(8, new LookAroundGoal(this));
		targetSelector.add(1, new RevengeGoal(this, PlayerEntity.class, Soldado.class));
		targetSelector.add(2, new ActiveTargetGoal<>(this, MobEntity.class, 5, false, false, e -> e instanceof Monster && !(e instanceof Soldado) && !(e instanceof CreeperEntity)));
	}

	/** Quem não tem dono nem prazo para sumir. */
	protected boolean livre() {
		return false;
	}

	@Override
	protected void mobTick() {
		super.mobTick();
		if (livre()) return;
		if (dono == null || dono.isRemoved() || !dono.isAlive() || Agenda.agora() > ate) {
			Monarcas.sumir(this);
			return;
		}
		if (age % 20 == 0 && getWorld() == dono.getWorld() && !dono.isSpectator() && squaredDistanceTo(dono) > 324) requestTeleport(dono.getX(), dono.getY(), dono.getZ());
	}

	@Override
	public boolean damage(DamageSource fonte, float dano) {
		if (fonte.getAttacker() instanceof PlayerEntity || fonte.getAttacker() instanceof net.minecraft.entity.passive.GolemEntity || fonte.getAttacker() instanceof Soldado) return false;
		return aplicarDano(fonte, dano);
	}

	@Override
	public void onDeath(DamageSource fonte) {
		boolean vivia = !isRemoved() && !dead;
		super.onDeath(fonte);
		if (vivia) Monarcas.caiu(this);
	}

	@Override
	public boolean canTarget(LivingEntity e) {
		return !(e instanceof PlayerEntity) && !(e instanceof Soldado) && super.canTarget(e);
	}

	@Override
	protected boolean isDisallowedInPeaceful() {
		return false;
	}

	@Override
	public boolean shouldSave() {
		return false; // o que sobra de um mundo fechado não volta
	}
}
