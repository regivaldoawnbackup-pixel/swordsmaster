package com.swordmasters.monstro;

import com.swordmasters.Util;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** Guarda da Vila das Lâminas: ronda perto do posto e enfrenta os monstros. */
public class Guarda extends Soldado {
	public static final float DANO = 16;
	private static final int FALAS = 5, RONDA = 26;
	private BlockPos posto;

	public Guarda(EntityType<? extends Monstro> tipo, World mundo, Especie e) {
		super(tipo, mundo, e);
		setPersistent();
	}

	@Override
	protected void initGoals() {
		super.initGoals();
		goalSelector.add(7, new LookAtEntityGoal(this, PlayerEntity.class, 8));
	}

	@Override
	protected boolean livre() {
		return true;
	}

	public void postar(BlockPos p) {
		posto = p.toImmutable();
	}

	@Override
	protected void mobTick() {
		super.mobTick();
		if (posto == null) posto = getBlockPos();
		if (age % 60 == 0 && getHealth() < getMaxHealth()) heal(3);
		if (age % 20 != 0) return;
		double d = posto.getSquaredDistance(getPos());
		// não persegue ninguém para longe da vila
		if (d > 56 * 56) setTarget(null);
		if (getTarget() == null && d > RONDA * RONDA) getNavigation().startMovingTo(posto.getX(), posto.getY(), posto.getZ(), 1.1);
	}

	@Override
	protected ActionResult interactMob(PlayerEntity p, Hand h) {
		if (h != Hand.MAIN_HAND) return ActionResult.PASS;
		if (!(getWorld() instanceof ServerWorld m)) return ActionResult.SUCCESS;
		ItemStack s = p.getStackInHand(h);
		if (s.isOf(Items.IRON_INGOT) && getHealth() < getMaxHealth()) {
			s.decrementUnlessCreative(1, p);
			heal(40);
			Util.som(m, "entity.iron_golem.repair", getPos(), 1.1, 1);
			return ActionResult.CONSUME;
		}
		Util.som(m, "entity.villager.ambient", getPos(), 0.7, 1);
		p.sendMessage(Text.translatable("swordmasters.guarda.fala." + p.getRandom().nextInt(FALAS)), true);
		return ActionResult.CONSUME;
	}

	@Override
	public boolean canImmediatelyDespawn(double d) {
		return false;
	}

	@Override
	public boolean shouldSave() {
		return !isRemoved();
	}

	@Override
	public void writeCustomDataToNbt(NbtCompound n) {
		super.writeCustomDataToNbt(n);
		if (posto != null) n.putLong("posto", posto.asLong());
	}

	@Override
	public void readCustomDataFromNbt(NbtCompound n) {
		super.readCustomDataFromNbt(n);
		if (n.contains("posto")) posto = BlockPos.fromLong(n.getLong("posto"));
	}
}
