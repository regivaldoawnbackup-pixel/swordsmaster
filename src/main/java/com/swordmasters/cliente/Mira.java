package com.swordmasters.cliente;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

/** A mira que trava: a câmera acompanha o inimigo. Um puxão no mouse passa para o do lado; quando ele cai, vai para o próximo. */
public final class Mira {
	private static final double LONGE = 20, SOLTA = 26;
	private static Entity alvo;
	private static int sumido, espera;
	private static float yaw, puxao, abre, ombro;
	private static long quando;

	private Mira() {}

	/** Quem está travado agora, ou null. */
	public static Entity alvo() {
		return alvo;
	}

	/** De 0 a 1: quanto a câmera de fora já foi para o ombro. */
	public static float ombro() {
		return ombro * ombro * (3 - 2 * ombro);
	}

	static void limpar() {
		alvo = null;
		sumido = 0;
		puxao = 0;
	}

	private static Vec3d centro(Entity e, float d) {
		return e.getLerpedPos(d).add(0, e.getHeight() * 0.58, 0);
	}

	private static void travar(ClientPlayerEntity p, Entity e) {
		alvo = e;
		sumido = 0;
		puxao = 0;
		espera = 6;
		abre = 1;
		yaw = p.getYaw();
		if (e != null) p.playSound(com.swordmasters.Sons.no(SoundEvents.UI_BUTTON_CLICK.value()), 0.25f, 1.8f);
	}

	static void passo(MinecraftClient mc) {
		ClientPlayerEntity p = mc.player;
		boolean pediu = false;
		while (SwordMastersCliente.MIRAR.wasPressed()) pediu = true;
		if (p == null || mc.world == null) {
			limpar();
			return;
		}
		if (mc.isPaused()) return;
		if (espera > 0) espera--;
		abre *= 0.7f;
		if (pediu) {
			if (alvo != null) limpar();
			else {
				Entity e = mc.crosshairTarget instanceof EntityHitResult h && h.getEntity() instanceof LivingEntity l && l.isAlive() ? l : achar(p, 0, 55, LONGE, null);
				if (e != null) travar(p, e);
				else p.sendMessage(net.minecraft.text.Text.translatable("swordmasters.mira_nada"), true);
			}
		}
		if (alvo == null) return;
		if (!p.isAlive() || p.isSpectator() || alvo.getWorld() != p.getWorld()) {
			limpar();
			return;
		}
		if (!alvo.isAlive() || alvo.isRemoved()) { // caiu: passa para quem ainda está perto
			Entity e = achar(p, 0, 110, 11, alvo);
			if (e == null) limpar();
			else travar(p, e);
			return;
		}
		sumido = p.canSee(alvo) ? 0 : sumido + 1;
		if (sumido > 50 || alvo.squaredDistanceTo(p) > SOLTA * SOLTA) limpar();
	}

	private static float lado(ClientPlayerEntity p, Entity e) {
		return MathHelper.wrapDegrees((float) Math.toDegrees(Math.atan2(p.getX() - e.getX(), e.getZ() - p.getZ())) - p.getYaw());
	}

	/** O inimigo mais perto do meio da tela; "para" diferente de zero só aceita quem está daquele lado. */
	private static Entity achar(ClientPlayerEntity p, float para, float graus, double longe, Entity menos) {
		Entity melhor = null;
		double nota = 1e9;
		for (Entity e : p.getWorld().getOtherEntities(p, p.getBoundingBox().expand(longe), Esgrima::inimigo)) {
			float g = lado(p, e);
			double d = e.distanceTo(p) - e.getWidth() / 2;
			if (e == menos || d > longe || Math.abs(g) > graus || para != 0 && g * para <= 0 || !p.canSee(e)) continue;
			double n = Math.abs(g) + d * 2.2;
			if (n < nota) {
				nota = n;
				melhor = e;
			}
		}
		return melhor;
	}

	/** A cada quadro: leva a câmera para o inimigo, macio, sem brigar com o mouse. */
	static void girar(float delta) {
		MinecraftClient mc = MinecraftClient.getInstance();
		ClientPlayerEntity p = mc.player;
		long t = System.nanoTime();
		float dt = Math.min(0.1f, (t - quando) / 1e9f);
		quando = t;
		ombro = MathHelper.clamp(ombro + (alvo == null ? -dt : dt) * 3.5f, 0, 1);
		if (alvo == null || p == null || mc.currentScreen != null || mc.isPaused()) {
			if (p != null) yaw = p.getYaw();
			return;
		}
		puxao = puxao * (float) Math.exp(-dt * 7) + MathHelper.wrapDegrees(p.getYaw() - yaw);
		if (Math.abs(puxao) > 24 && espera == 0) {
			Entity e = achar(p, puxao, 100, LONGE, alvo);
			if (e != null) travar(p, e);
			puxao = 0;
			espera = 8;
		}
		Vec3d d = centro(alvo, delta).subtract(p.getCameraPosVec(delta));
		double plano = Math.sqrt(d.x * d.x + d.z * d.z);
		if (plano > 0.35) {
			float k = 1 - (float) Math.exp(-dt * 11), y = MathHelper.wrapDegrees((float) Math.toDegrees(Math.atan2(-d.x, d.z)) - p.getYaw()), x = MathHelper.clamp((float) -Math.toDegrees(Math.atan2(d.y, plano)), -55, 50) - p.getPitch();
			p.changeLookDirection(y * k / 0.15, x * k / 0.15);
		}
		yaw = p.getYaw();
	}

	/** Quatro lâminas girando em volta do inimigo travado. */
	static void desenhar(WorldRenderContext c) {
		if (alvo == null || c.matrixStack() == null || c.consumers() == null || MinecraftClient.getInstance().options.hudHidden) return;
		float delta = c.tickCounter().getTickDelta(false);
		Vec3d q = centro(alvo, delta).subtract(c.camera().getPos());
		float r = MathHelper.clamp(alvo.getWidth() * 0.5f, 0.34f, 1.7f) * (float) Math.max(1, q.length() / 9) * (1 + abre * 1.4f), l = r * 0.42f, w = r * 0.13f;
		MatrixStack p = c.matrixStack();
		p.push();
		p.translate(q.x, q.y, q.z);
		p.multiply(c.camera().getRotation());
		p.multiply(RotationAxis.POSITIVE_Z.rotationDegrees((alvo.age + delta) * 3 + abre * 120));
		VertexConsumer v = c.consumers().getBuffer(RenderLayer.getTextBackgroundSeeThrough());
		for (int i = 0; i < 4; i++) {
			Matrix4f m = p.peek().getPositionMatrix();
			lamina(v, m, r, l * 1.25f, w * 1.7f, 0xA0100C14, 0);
			lamina(v, m, r, l, w, 0xFFFFD98A, 0.002f);
			p.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(90));
		}
		p.pop();
	}

	private static void lamina(VertexConsumer v, Matrix4f m, float r, float l, float w, int cor, float z) {
		float[][] q = {{r - l * 0.7f, 0}, {r, w}, {r + l * 0.45f, 0}, {r, -w}};
		for (int k = 0; k < 8; k++) { // as duas faces
			float[] a = q[k < 4 ? k : 7 - k];
			v.vertex(m, a[0], a[1], z).color(cor).light(15728880);
		}
	}
}
