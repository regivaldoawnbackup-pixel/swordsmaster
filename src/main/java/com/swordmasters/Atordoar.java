package com.swordmasters;

import com.swordmasters.classe.Arsenal;
import com.swordmasters.rede.Golpes;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectCategory;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.Vec3d;

/** Atordoamento curto dos golpes pesados: por um instante o jogador não anda, não ataca e não usa nada. */
public final class Atordoar {
	/** Quanto dura e quanto tempo de proteção vem depois, em ticks. */
	public static final int DURA = 22, PROTEGE = 200;
	public static final RegistryEntry<StatusEffect> TONTO = novo("atordoado", StatusEffectCategory.HARMFUL, 0xFFD84A), FIRME = novo("firme", StatusEffectCategory.BENEFICIAL, 0x8FD0FF);

	private Atordoar() {}

	private static RegistryEntry<StatusEffect> novo(String id, StatusEffectCategory c, int cor) {
		return Registry.registerReference(Registries.STATUS_EFFECT, SwordMasters.id(id), new StatusEffect(c, cor) {});
	}

	public static boolean tonto(LivingEntity e) {
		return e.hasStatusEffect(TONTO);
	}

	/** Escudo levantado ou proteção recente seguram. Devolve se pegou. */
	public static boolean atordoar(LivingEntity e) {
		if (!(e instanceof PlayerEntity p) || !Util.vale(p) || p.isCreative() || p.isSpectator() || !(p.getWorld() instanceof ServerWorld m)) return false;
		if (p.hasStatusEffect(FIRME) || p.isBlocking() || Arsenal.defendendo(p)) return false;
		p.clearActiveItem();
		p.addStatusEffect(new StatusEffectInstance(TONTO, DURA, 0, false, false, true));
		p.addStatusEffect(new StatusEffectInstance(FIRME, DURA + PROTEGE, 0, false, false, true));
		Golpes.preso(m, "tonto", Elemento.RAIO, p, null, Vec3d.ZERO, p.getWidth(), 0, DURA);
		Util.som(m, "block.bell.use", p.getPos(), 0.6, 0.8);
		Util.som(m, "entity.player.attack.crit", p.getPos(), 0.5, 1);
		return true;
	}

	static void registrar() {
		AttackEntityCallback.EVENT.register((p, m, h, e, r) -> tonto(p) ? ActionResult.FAIL : ActionResult.PASS);
		AttackBlockCallback.EVENT.register((p, m, h, b, d) -> tonto(p) ? ActionResult.FAIL : ActionResult.PASS);
		UseBlockCallback.EVENT.register((p, m, h, r) -> tonto(p) ? ActionResult.FAIL : ActionResult.PASS);
		UseEntityCallback.EVENT.register((p, m, h, e, r) -> tonto(p) ? ActionResult.FAIL : ActionResult.PASS);
		UseItemCallback.EVENT.register((p, m, h) -> tonto(p) ? TypedActionResult.fail(p.getStackInHand(h)) : TypedActionResult.pass(p.getStackInHand(h)));
	}
}
