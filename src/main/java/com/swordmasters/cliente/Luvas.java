package com.swordmasters.cliente;

import com.swordmasters.SwordMasters;
import com.swordmasters.classe.Lutador;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import org.joml.Matrix3f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.HashMap;
import java.util.Map;

/** As luvas do Lutador: um item só veste os dois punhos, de fora presas no braço e de dentro com os socos na frente dos olhos. */
public final class Luvas {
	/** Um momento do soco: quando, e onde está cada punho na tela. */
	private record Quadro(float t, Vector3f d, Vector3f e) {}

	private static final class Soco {
		float inicio = -100, antes, quando = -1, corre, anda, fase, trocou = -100;
		int vez = -1;
		Item item;
		Vector3f d = new Vector3f(DIREITA), e = new Vector3f(ESQUERDA), deD = new Vector3f(), deE = new Vector3f();
	}

	private static final float DURA = 8;
	private static final Vector3f DIREITA = new Vector3f(0.40f, -0.42f, -0.76f), ESQUERDA = new Vector3f(-0.34f, -0.38f, -0.90f);
	private static final Quadro GUARDA = q(0, 0.15f, -0.24f, -0.70f, -0.16f, -0.22f, -0.68f), APARO = q(0, 0.50f, -0.10f, -0.78f, -0.42f, -0.14f, -0.82f), CARGA = q(0, 0.62f, -0.30f, -0.46f, -0.20f, -0.26f, -0.98f);
	private static final Quadro[][] SOCOS = {
			{q(0.16f, 0.42f, -0.40f, -0.72f, -0.42f, -0.36f, -0.66f), q(0.38f, 0.48f, -0.38f, -0.62f, -0.02f, -0.15f, -1.22f), q(0.54f, 0.48f, -0.38f, -0.62f, -0.03f, -0.16f, -1.18f)},
			{q(0.16f, 0.54f, -0.36f, -0.54f, -0.36f, -0.36f, -0.88f), q(0.38f, 0.03f, -0.14f, -1.26f, -0.42f, -0.40f, -0.70f), q(0.54f, 0.04f, -0.15f, -1.22f, -0.42f, -0.40f, -0.70f)},
			{q(0.18f, 0.46f, -0.74f, -0.60f, -0.36f, -0.34f, -0.84f), q(0.38f, 0.14f, -0.20f, -1.10f, -0.44f, -0.44f, -0.68f), q(0.56f, 0.06f, 0.08f, -1.00f, -0.44f, -0.46f, -0.68f)},
			{q(0.12f, 0.70f, -0.30f, -0.38f, -0.26f, -0.30f, -0.94f), q(0.34f, 0.00f, -0.12f, -1.44f, -0.46f, -0.44f, -0.62f), q(0.62f, 0.01f, -0.13f, -1.38f, -0.46f, -0.44f, -0.62f)}};
	private static final Map<Integer, Soco> QUEM = new HashMap<>();

	private Luvas() {}

	private static Quadro q(float t, float x, float y, float z, float a, float b, float c) {
		return new Quadro(t, new Vector3f(x, y, z), new Vector3f(a, b, c));
	}

	static boolean eh(Item i) {
		return Lutador.luva(i);
	}

	private static String nome(ItemStack s) {
		return Registries.ITEM.getId(s.getItem()).getPath();
	}

	private static VertexConsumer tinta(ItemStack s, VertexConsumerProvider vcp) {
		Identifier t = SwordMasters.id("textures/luva/" + nome(s) + ".png");
		return ItemRenderer.getArmorGlintConsumer(vcp, RenderLayer.getArmorCutoutNoCull(t), s.hasGlint());
	}

	private static float suave(float u) {
		u = MathHelper.clamp(u, 0, 1);
		return u * u * (3 - 2 * u);
	}

	/** Devolve true sempre: a luva nunca aparece como um item comum na mão. */
	static boolean desenhar(ItemStack s, ModelTransformationMode modo, boolean esquerda, MatrixStack p, VertexConsumerProvider vcp, int luz, int sobre) {
		switch (modo) {
			case THIRD_PERSON_LEFT_HAND, THIRD_PERSON_RIGHT_HAND -> {
				return true; // quem desenha é a camada do corpo
			}
			case FIRST_PERSON_LEFT_HAND, FIRST_PERSON_RIGHT_HAND -> {
				if (Arma3D.quem instanceof AbstractClientPlayerEntity e) primeira(s, e, esquerda, p, vcp, luz);
				return true;
			}
			default -> {
			}
		}
		p.push();
		if (modo == ModelTransformationMode.GROUND) {
			p.translate(0, 4f / 16, 0);
			p.scale(0.7f, 0.7f, 0.7f);
		} else if (modo == ModelTransformationMode.FIXED) Malha.girar(p, 0, 180, 0);
		else if (modo == ModelTransformationMode.HEAD) p.translate(0, 14f / 16, 0);
		p.multiply(new Quaternionf().rotationXYZ(MathHelper.PI - 0.35f, 0.5f, 0));
		p.translate(6f / 16, -9.5f / 16, 0);
		Malha.Osso o = Malha.de("luva/" + nome(s)).osso("rightArm");
		if (o != null) Malha.desenhar(o, p.peek(), tinta(s, vcp), luz, sobre, -1);
		p.pop();
		return true;
	}

	// ---------- de dentro ----------
	private static void primeira(ItemStack s, AbstractClientPlayerEntity e, boolean esquerda, MatrixStack p, VertexConsumerProvider vcp, int luz) {
		MinecraftClient mc = MinecraftClient.getInstance();
		float d = mc.getRenderTickCounter().getTickDelta(true), agora = e.age + d;
		Hand h = e.getMainArm() == Arm.LEFT == esquerda ? Hand.MAIN_HAND : Hand.OFF_HAND;
		if (h == Hand.OFF_HAND && eh(e.getMainHandStack().getItem())) return; // a mão principal desenha as duas
		Soco g = QUEM.computeIfAbsent(e.getId(), k -> new Soco());
		if (g.item != s.getItem()) {
			g.item = s.getItem();
			g.trocou = agora;
			g.inicio = -100;
		}
		if (agora < g.inicio || agora < g.trocou) g.inicio = g.trocou = -100;
		float dt = MathHelper.clamp(agora - g.quando, 0, 3), vel = (float) Math.hypot(e.getX() - e.prevX, e.getZ() - e.prevZ), bate = e.getHandSwingProgress(d), u = (agora - g.inicio) / DURA;
		g.quando = agora;
		g.corre += ((e.isSprinting() && e.isOnGround() && vel > 0.1f ? 1 : 0) - g.corre) * (1 - (float) Math.exp(-dt * 0.32f));
		g.anda += (Math.min(1, vel / 0.2f) - g.anda) * (1 - (float) Math.exp(-dt * 0.4f));
		g.fase += dt * (0.03f + vel * 0.3f) * MathHelper.TAU;
		float passo = MathHelper.sin(g.fase) * g.anda, respira = MathHelper.sin(agora * 0.08f) * 0.006f;
		Vector3f bd = new Vector3f(DIREITA).add(0, respira - 0.02f * Math.abs(passo), passo * (0.03f + 0.16f * g.corre)), be = new Vector3f(ESQUERDA).add(0, -respira - 0.02f * Math.abs(passo), -passo * (0.03f + 0.16f * g.corre));
		float junta = GuardaCliente.carga(e, d), guarda = GuardaCliente.quanto(e, d);
		if (junta >= 0) {
			float k = suave(junta / 5), treme = Math.min(1, junta / com.swordmasters.Carga.CHEIA) * 0.008f;
			bd.lerp(CARGA.d, k).add(treme * MathHelper.sin(agora * 5), treme * MathHelper.cos(agora * 6.3f), 0);
			be.lerp(CARGA.e, k);
		}
		if (guarda > 0) {
			float varre = GuardaCliente.varre(e, d), tranco = GuardaCliente.tranco(e, d);
			bd.lerp(new Vector3f(GUARDA.d).lerp(APARO.d, varre).add(0, -0.04f * tranco, 0.12f * tranco), guarda);
			be.lerp(new Vector3f(GUARDA.e).lerp(APARO.e, varre).add(0, -0.04f * tranco, 0.12f * tranco), guarda);
		}
		float volta = 1 - suave((agora - g.trocou) / 6); // ao pegar as luvas, os punhos sobem
		bd.y -= volta * 0.6f;
		be.y -= volta * 0.6f;
		if (bate > 0 && (g.antes == 0 || bate < g.antes) && u > 0.45f) {
			g.vez = GuardaCliente.soltou(e) ? 3 : e.preferredHand == Hand.OFF_HAND ? 0 : agora - g.inicio > 32 || g.vez > 2 ? 0 : (g.vez + 1) % 3;
			g.deD.set(u >= 1 ? bd : g.d);
			g.deE.set(u >= 1 ? be : g.e);
			g.inicio = agora;
			u = 0;
		}
		g.antes = bate;
		g.d.set(bd);
		g.e.set(be);
		if (u < 1 && g.vez >= 0) {
			Quadro[] k = SOCOS[g.vez];
			int n = 0;
			while (n < k.length && k[n].t <= u) n++;
			Quadro a = n == 0 ? new Quadro(0, g.deD, g.deE) : k[n - 1], b = n == k.length ? new Quadro(1, bd, be) : k[n];
			float x = suave((u - a.t) / (b.t - a.t));
			g.d.set(new Vector3f(a.d).lerp(b.d, x));
			g.e.set(new Vector3f(a.e).lerp(b.e, x));
		}
		if (e.isInvisible()) return;
		float l = esquerda ? -1 : 1;
		p.push();
		Pegada.desfaz(p, e, h, d, l, 0);
		ItemStack outra = h == Hand.MAIN_HAND ? e.getOffHandStack() : ItemStack.EMPTY;
		punho(p, vcp, e, s, new Vector3f(l * g.d.x, g.d.y, g.d.z), l < 0, luz);
		if (h == Hand.MAIN_HAND && (outra.isEmpty() || eh(outra.getItem()))) punho(p, vcp, e, outra.isEmpty() ? s : outra, new Vector3f(l * g.e.x, g.e.y, g.e.z), l > 0, luz);
		p.pop();
	}

	/** O braço com a pele do jogador e a luva por cima, no rumo do cotovelo para o punho. */
	private static void punho(MatrixStack p, VertexConsumerProvider vcp, AbstractClientPlayerEntity e, ItemStack s, Vector3f onde, boolean esquerda, int luz) {
		float l = esquerda ? -1 : 1;
		Pegada.braco(p, vcp, e, new Vector3f(onde.x * l, onde.y, onde.z), esquerda, luz, 12.2f);
		Malha.Osso o = Malha.de("luva/" + nome(s)).osso(esquerda ? "leftArm" : "rightArm");
		if (o == null) return;
		Vector3f d = new Vector3f(onde.x * l, onde.y, onde.z).sub(Pegada.COTOVELO).normalize();
		d.x *= l;
		// o dorso virado para quem olha, meio de cima: é o lado das placas, do emblema e das garras
		Vector3f x = new Vector3f(-0.18f, -l * 0.62f, -l * 0.78f);
		x.sub(new Vector3f(d).mul(d.dot(x))).normalize();
		p.push();
		p.translate(onde.x, onde.y, onde.z);
		p.multiply(new Matrix3f(x, d, new Vector3f(x).cross(d)).getNormalizedRotation(new Quaternionf()));
		p.scale(0.58f, 0.58f, 0.58f);
		p.translate(6f / 16 * l, -10.3f / 16, 0);
		Malha.desenhar(o, p.peek(), tinta(s, vcp), luz, OverlayTexture.DEFAULT_UV, -1);
		p.pop();
	}

	static void limpar() {
		QUEM.clear();
	}

	// ---------- de fora ----------
	static final class Vestida extends FeatureRenderer<AbstractClientPlayerEntity, PlayerEntityModel<AbstractClientPlayerEntity>> {
		Vestida(FeatureRendererContext<AbstractClientPlayerEntity, PlayerEntityModel<AbstractClientPlayerEntity>> c) {
			super(c);
		}

		@Override
		public void render(MatrixStack p, VertexConsumerProvider vcp, int luz, AbstractClientPlayerEntity e, float andou, float passo, float delta, float idade, float y, float x) {
			if (e.isInvisible() || e.isSpectator()) return;
			ItemStack a = e.getMainHandStack(), b = e.getOffHandStack();
			boolean la = eh(a.getItem()), lb = eh(b.getItem()), canhoto = e.getMainArm() == Arm.LEFT;
			if (la) veste(p, vcp, luz, a, canhoto);
			if (lb) veste(p, vcp, luz, b, !canhoto);
			else if (la) veste(p, vcp, luz, a, !canhoto);
		}

		private void veste(MatrixStack p, VertexConsumerProvider vcp, int luz, ItemStack s, boolean esquerda) {
			Malha.Osso o = Malha.de("luva/" + nome(s)).osso(esquerda ? "leftArm" : "rightArm");
			ModelPart parte = esquerda ? getContextModel().leftArm : getContextModel().rightArm;
			if (o != null) ArmaduraRenderer.preso(p, parte, o, tinta(s, vcp), luz);
		}
	}

	/** Usado pelas poses: quem luta com os punhos agora. */
	static boolean veste(LivingEntity e) {
		return eh(e.getMainHandStack().getItem());
	}
}
