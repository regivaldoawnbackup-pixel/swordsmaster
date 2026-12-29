package com.swordmasters.vila;

import com.swordmasters.Agenda;
import com.swordmasters.classe.Monarcas;
import com.swordmasters.monstro.Especie;
import com.swordmasters.monstro.Monstro;
import com.swordmasters.monstro.Soldado;
import com.swordmasters.mundo.Historia;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

/** Íris, a cartógrafa da campanha. Não luta e não pode ser ferida: o que ela perde é a memória. */
public class Iris extends Soldado {
	/** Fica até alguém mandar embora; as outras visitas têm hora para acabar. */
	public boolean fixa;

	public Iris(EntityType<? extends Monstro> tipo, World mundo, Especie e) {
		super(tipo, mundo, e);
	}

	@Override
	protected boolean livre() {
		return true;
	}

	@Override
	protected void initGoals() {
		goalSelector.add(0, new SwimGoal(this));
		goalSelector.add(7, new LookAtEntityGoal(this, PlayerEntity.class, 12, 1));
		goalSelector.add(8, new LookAroundGoal(this));
	}

	@Override
	public void tick() {
		super.tick();
		if (!getWorld().isClient && !fixa && Agenda.agora() > ate) Monarcas.sumir(this);
	}

	@Override
	public boolean damage(DamageSource f, float dano) {
		return f.isIn(DamageTypeTags.BYPASSES_INVULNERABILITY) && aplicarDano(f, dano);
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
	protected ActionResult interactMob(PlayerEntity p, Hand h) {
		if (h != Hand.MAIN_HAND) return ActionResult.PASS;
		if (p instanceof ServerPlayerEntity s && !fixa) Historia.abrir(s, getId());
		return ActionResult.success(getWorld().isClient);
	}
}
