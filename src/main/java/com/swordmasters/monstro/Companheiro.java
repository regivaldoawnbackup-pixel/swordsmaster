package com.swordmasters.monstro;

import com.swordmasters.Util;
import com.swordmasters.classe.Companheiros;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

import java.util.EnumSet;

/** Companheiro do jogador: segue, luta e é guardado quando o dono sai. */
public class Companheiro extends Soldado {
	/** lobo, fenix, golem ou dragao. */
	public final String qual;

	public Companheiro(EntityType<? extends Monstro> tipo, World mundo, Especie especie) {
		super(tipo, mundo, especie);
		qual = especie.id().substring(4);
	}

	@Override
	protected void initGoals() {
		super.initGoals();
		goalSelector.add(5, new Seguir());
	}

	private class Seguir extends Goal {
		Seguir() {
			setControls(EnumSet.of(Control.MOVE, Control.LOOK));
		}

		@Override
		public boolean canStart() {
			return dono != null && getTarget() == null && squaredDistanceTo(dono) > 36;
		}

		@Override
		public boolean shouldContinue() {
			return dono != null && getTarget() == null && squaredDistanceTo(dono) > 6;
		}

		@Override
		public void tick() {
			getLookControl().lookAt(dono, 10, 40);
			if (age % 8 == 0 || getNavigation().isIdle()) getNavigation().startMovingTo(dono, 1.3);
		}

		@Override
		public void stop() {
			getNavigation().stop();
		}
	}

	@Override
	protected void mobTick() {
		super.mobTick();
		if (dono == null || isRemoved() || age % 10 != 0) return;
		// ajuda o dono: primeiro quem ele atacou, depois quem atacou ele
		for (LivingEntity e : new LivingEntity[]{dono.getAttacking(), dono.getAttacker()})
			if (e != null && e.isAlive() && getTarget() == null && canTarget(e) && squaredDistanceTo(e) < 400) setTarget(e);
	}

	@Override
	public boolean tryAttack(Entity e) {
		if (!super.tryAttack(e)) return false;
		if (e instanceof LivingEntity a) switch (qual) {
			case "lobo" -> Util.efeito(a, StatusEffects.SLOWNESS, 2.5, 1);
			case "fenix" -> Util.queimar(a, 4);
			case "golem" -> Util.empurrarDe(a, getPos(), 0.8, 0.35);
			default -> { }
		}
		return true;
	}

	@Override
	public boolean damage(DamageSource fonte, float dano) {
		if (fonte.isIn(DamageTypeTags.IS_FALL) || fonte.isIn(DamageTypeTags.IS_DROWNING) || fonte.isOf(net.minecraft.entity.damage.DamageTypes.IN_WALL) || fonte.isOf(net.minecraft.entity.damage.DamageTypes.CACTUS)) return false;
		return super.damage(fonte, fonte.isIn(DamageTypeTags.BYPASSES_INVULNERABILITY) ? dano : dano / Companheiros.dura(this));
	}

	@Override
	public void onDeath(DamageSource fonte) {
		super.onDeath(fonte);
		if (!getWorld().isClient()) Companheiros.caiu(this);
	}

	@Override
	protected ActionResult interactMob(PlayerEntity p, Hand h) {
		ItemStack s = p.getStackInHand(h);
		if (!s.isOf(Items.NAME_TAG) || !s.contains(net.minecraft.component.DataComponentTypes.CUSTOM_NAME)) return super.interactMob(p, h);
		if (getWorld().isClient()) return ActionResult.CONSUME;
		if (p != dono) return ActionResult.FAIL;
		Companheiros.batizar(p, this, s.getName().getString());
		s.decrementUnlessCreative(1, p);
		return ActionResult.SUCCESS;
	}
}
