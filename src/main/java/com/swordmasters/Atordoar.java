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

	/** Quanto o aparo segura cada um: gente e bicho comum, e chefe (que só tropeça). */
	public static final int APARADO = 26, TROPECO = 14;

	/** O golpe foi aparado: quem bateu fica um instante sem reagir. */
	public static void aparado(LivingEntity e) {
		if (!(e.getWorld() instanceof ServerWorld m) || !e.isAlive()) return;
		if (e instanceof PlayerEntity) {
			atordoar(e);
			return;
		}
		if (e instanceof com.swordmasters.monstro.Monstro c && c.especie.chefe()) {
			if (c.tropecar(TROPECO)) Golpes.preso(m, "tonto", Elemento.RAIO, c, null, Vec3d.ZERO, c.getWidth(), 0, TROPECO);
			return;
		}
		if (!(e instanceof net.minecraft.entity.mob.MobEntity b)) return;
		b.addStatusEffect(new StatusEffectInstance(TONTO, APARADO, 0, false, false, false));
		if (b instanceof com.swordmasters.monstro.Monstro c) c.tropecar(APARADO);
		b.getNavigation().stop();
		b.clearActiveItem();
		if (b instanceof net.minecraft.entity.mob.CreeperEntity k) k.setFuseSpeed(-1);
		Golpes.preso(m, "tonto", Elemento.RAIO, b, null, Vec3d.ZERO, b.getWidth(), 0, APARADO);
	}

	/** Bicho tonto não fere com o próprio corpo; o que ele já tinha atirado continua valendo. */
	public static boolean semForca(net.minecraft.entity.damage.DamageSource d) {
		return d.getAttacker() instanceof net.minecraft.entity.mob.MobEntity b && d.getSource() == b && tonto(b);
	}

	static void registrar() {
		AttackEntityCallback.EVENT.register((p, m, h, e, r) -> tonto(p) ? ActionResult.FAIL : ActionResult.PASS);
		AttackBlockCallback.EVENT.register((p, m, h, b, d) -> tonto(p) ? ActionResult.FAIL : ActionResult.PASS);
		UseBlockCallback.EVENT.register((p, m, h, r) -> tonto(p) ? ActionResult.FAIL : ActionResult.PASS);
		UseEntityCallback.EVENT.register((p, m, h, e, r) -> tonto(p) ? ActionResult.FAIL : ActionResult.PASS);
		UseItemCallback.EVENT.register((p, m, h) -> tonto(p) ? TypedActionResult.fail(p.getStackInHand(h)) : TypedActionResult.pass(p.getStackInHand(h)));
	}
}
