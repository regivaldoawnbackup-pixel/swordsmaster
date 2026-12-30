package com.swordmasters.cliente;

import com.mojang.authlib.GameProfile;
import com.swordmasters.monstro.Campeao;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.network.OtherClientPlayerEntity;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.util.Identifier;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * O campeão é desenhado como um jogador de verdade: um boneco que não existe no mundo copia tudo o que ele faz,
 * e assim ganha o mesmo corpo articulado, os mesmos golpes, a guarda, o rolamento e o rastro da lâmina.
 */
public final class CampeaoRenderer extends EntityRenderer<Campeao> {
	private static final Map<Integer, Boneco> BONECOS = new HashMap<>();

	private static final class Boneco extends OtherClientPlayerEntity {
		final Campeao dono;

		Boneco(ClientWorld m, Campeao dono) {
			super(m, new GameProfile(new UUID(0x5AD0L, dono.getUuid().getLeastSignificantBits()), dono.getName().getString()));
			this.dono = dono;
			setId(dono.getId());
		}

		@Override
		public boolean shouldRenderName() {
			return false;
		}
	}

	CampeaoRenderer(EntityRendererFactory.Context c) {
		super(c);
		shadowRadius = 0.5f;
	}

	/** Todo mundo que tem corpo de jogador: quem joga e os campeões. */
	static List<AbstractClientPlayerEntity> todos(ClientWorld m) {
		List<AbstractClientPlayerEntity> l = new ArrayList<>(m.getPlayers());
		if (!BONECOS.isEmpty()) {
			BONECOS.values().removeIf(b -> b.dono.isRemoved() || b.dono.getWorld() != m || m.getEntityById(b.getId()) != b.dono);
			l.addAll(BONECOS.values());
		}
		return l;
	}

	/** A cada tique, antes de quem lê os gestos. */
	static void passo(MinecraftClient mc) {
		if (mc.world == null) {
			BONECOS.clear();
			return;
		}
		for (Boneco b : BONECOS.values()) copia(b);
	}

	private static Boneco de(Campeao e) {
		Boneco b = BONECOS.get(e.getId());
		if (b == null || b.dono != e) {
			b = new Boneco((ClientWorld) e.getWorld(), e);
			BONECOS.put(e.getId(), b);
		}
		copia(b);
		return b;
	}

	private static void copia(Boneco b) {
		Campeao e = b.dono;
		b.setPos(e.getX(), e.getY(), e.getZ());
		b.prevX = e.prevX;
		b.prevY = e.prevY;
		b.prevZ = e.prevZ;
		b.lastRenderX = e.lastRenderX;
		b.lastRenderY = e.lastRenderY;
		b.lastRenderZ = e.lastRenderZ;
		b.setBoundingBox(e.getBoundingBox());
		b.setVelocity(e.getVelocity());
		b.setYaw(e.getYaw());
		b.prevYaw = e.prevYaw;
		b.setPitch(e.getPitch());
		b.prevPitch = e.prevPitch;
		b.bodyYaw = e.bodyYaw;
		b.prevBodyYaw = e.prevBodyYaw;
		b.headYaw = e.headYaw;
		b.prevHeadYaw = e.prevHeadYaw;
		b.age = e.age;
		b.setOnGround(e.isOnGround());
		b.fallDistance = e.fallDistance;
		b.handSwinging = e.handSwinging;
		b.handSwingTicks = e.handSwingTicks;
		b.handSwingProgress = e.handSwingProgress;
		b.lastHandSwingProgress = e.lastHandSwingProgress;
		b.preferredHand = e.preferredHand;
		b.hurtTime = e.hurtTime;
		b.maxHurtTime = e.maxHurtTime;
		b.deathTime = e.deathTime;
		b.setHealth(e.isDead() ? 0 : 20);
		b.setSprinting(e.isSprinting());
		b.setInvisible(e.isInvisible());
		b.setPose(EntityPose.STANDING);
		for (EquipmentSlot s : EquipmentSlot.values()) if (s != EquipmentSlot.BODY && b.getEquippedStack(s) != e.getEquippedStack(s)) b.equipStack(s, e.getEquippedStack(s));
	}

	@Override
	public boolean shouldRender(Campeao e, Frustum f, double x, double y, double z) {
		return super.shouldRender(e, f, x, y, z) || e.squaredDistanceTo(x, y, z) < 16 * 16;
	}

	@Override
	public void render(Campeao e, float yaw, float delta, MatrixStack p, VertexConsumerProvider vcp, int luz) {
		Boneco b = de(e);
		MinecraftClient.getInstance().getEntityRenderDispatcher().getRenderer((AbstractClientPlayerEntity) b).render(b, yaw, delta, p, vcp, luz);
		super.render(e, yaw, delta, p, vcp, luz);
	}

	@Override
	public Identifier getTexture(Campeao e) {
		return de(e).getSkinTextures().texture();
	}
}
