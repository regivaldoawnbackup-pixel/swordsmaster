package com.swordmasters;

import com.swordmasters.classe.Alvos;
import com.swordmasters.classe.MagicoItem;
import com.swordmasters.classe.ReliquiaItem;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;

/** As foices são grandes: alcançam mais longe e cada golpe ceifa quem estiver na frente, não só o alvo. */
public final class Foice {
	public static final double ALCANCE = 0.9, ROCA = 3.7;
	public static final float PARTE = 0.6f;
	private static final Identifier LONGE = SwordMasters.id("foice");

	private static final java.util.Map<PlayerEntity, Long> ULTIMA = new java.util.WeakHashMap<>();

	private Foice() {}

	public static boolean eh(Item i) {
		return i instanceof EspadaItem e && e.tipo == Elemento.VAZIO || i instanceof MagicoItem m && m.nome.equals("ceifa_rubra") || i instanceof ReliquiaItem r && r.nome().equals("foice_estelar");
	}

	public static void cuidar(PlayerEntity p) {
		EntityAttributeInstance a = p.getAttributeInstance(EntityAttributes.PLAYER_ENTITY_INTERACTION_RANGE);
		if (a == null) return;
		boolean tem = a.hasModifier(LONGE), quer = eh(p.getMainHandStack().getItem()) && com.swordmasters.classe.Porte.pode(p, p.getMainHandStack());
		if (tem && !quer) a.removeModifier(LONGE);
		else if (quer && !tem) a.addTemporaryModifier(new EntityAttributeModifier(LONGE, ALCANCE, EntityAttributeModifier.Operation.ADD_VALUE));
	}

	/** O resto do arco: todo inimigo na frente leva parte do golpe. */
	static void ceifar(PlayerEntity p, LivingEntity alvo) {
		if (!eh(p.getMainHandStack().getItem()) || !(p.getWorld() instanceof ServerWorld m)) return;
		// quando o dano é calculado o jogo já zerou a recarga: o que impede clicar sem parar é o intervalo entre as varridas
		Long antes = ULTIMA.put(p, Agenda.agora());
		if (antes != null && Agenda.agora() - antes < 7) return;
		float dano = (float) p.getAttributeValue(EntityAttributes.GENERIC_ATTACK_DAMAGE) * PARTE;
		Vec3d olha = Vec3d.fromPolar(0, p.getYaw());
		Agenda.depois(1, () -> {
			if (!p.isAlive() || p.getWorld() != m) return;
			for (LivingEntity x : Util.inimigos(m, p.getPos().add(0, 1, 0), ROCA)) {
				if (x == alvo || x == p) continue;
				Vec3d v = x.getPos().subtract(p.getPos()).multiply(1, 0, 1);
				if (v.lengthSquared() > 0.6 && v.normalize().dotProduct(olha) < -0.1) continue; // atrás fica de fora
				x.timeUntilRegen = 0;
				Alvos.ferir(p, x, dano);
			}
		});
	}
}
