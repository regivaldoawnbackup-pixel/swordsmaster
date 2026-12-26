package com.swordmasters.vila;

import com.swordmasters.monstro.Especie;
import com.swordmasters.monstro.Monstro;
import com.swordmasters.monstro.Soldado;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

/** Mercador das Almas: não luta e não se fere; vai embora sozinho. */
public class Mercador extends Soldado {
	/** Tick do mundo em que ele some. */
	long vaiEmbora;

	public Mercador(EntityType<? extends Monstro> tipo, World mundo, Especie e) {
		super(tipo, mundo, e);
		setPersistent();
	}

	@Override
	protected void initGoals() {
		goalSelector.add(0, new SwimGoal(this));
		goalSelector.add(7, new LookAtEntityGoal(this, PlayerEntity.class, 12, 1));
		goalSelector.add(8, new LookAroundGoal(this));
	}

	@Override
	protected void mobTick() {
		if (!(getWorld() instanceof ServerWorld m) || age % 20 != 0) return;
		if (vaiEmbora == 0) vaiEmbora = m.getTime() + Loja.VISITA * 20L;
		if (m.getTime() < vaiEmbora) return;
		Loja.fumaca(m, getPos());
		discard();
	}

	@Override
	public boolean damage(DamageSource f, float dano) {
		if (f.isIn(DamageTypeTags.BYPASSES_INVULNERABILITY)) return aplicarDano(f, dano);
		if (f.getAttacker() instanceof ServerPlayerEntity p) Loja.abrir(p, this);
		return false;
	}

	@Override
	protected ActionResult interactMob(PlayerEntity p, Hand h) {
		if (p instanceof ServerPlayerEntity s && h == Hand.MAIN_HAND) Loja.abrir(s, this);
		return ActionResult.success(getWorld().isClient());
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
	public boolean shouldSave() {
		return !isRemoved();
	}

	@Override
	public void writeCustomDataToNbt(NbtCompound n) {
		super.writeCustomDataToNbt(n);
		n.putLong("ate", vaiEmbora);
	}

	@Override
	public void readCustomDataFromNbt(NbtCompound n) {
		super.readCustomDataFromNbt(n);
		vaiEmbora = n.getLong("ate");
	}
}
