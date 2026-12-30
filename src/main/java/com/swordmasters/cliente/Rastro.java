package com.swordmasters.cliente;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** A fita de luz que a lâmina deixa no ar: passa exatamente por onde ela passou, e some em poucos instantes. */
final class Rastro {
	private record Ponto(float t, Vec3d base, Vec3d ponta) {}

	private record Chave(int quem, boolean esquerda, boolean dentro) {}

	private static final Identifier BRANCO = Identifier.ofVanilla("textures/misc/white.png");
	private static final Map<Chave, List<Ponto>> PONTOS = new HashMap<>();
	/** Quantos tiques dura e a partir de que velocidade da ponta, em blocos por tique, aparece. */
	private static final float VIDA = 4.4f, RAPIDO = 0.45f;

	private Rastro() {}

	/** Quem luta com o corpo articulado deixa a fita; sem ele, continua o arco de antes. */
	static boolean deixa(net.minecraft.client.network.AbstractClientPlayerEntity e, net.minecraft.item.Item i) {
		boolean dentro = e == MinecraftClient.getInstance().player && MinecraftClient.getInstance().options.getPerspective().isFirstPerson();
		return com.swordmasters.Guarda.arma(i) && Pegada.segura(i) && Estado.ficha.efeitos < 2 && (dentro || !Estado.ficha.semCorpo);
	}

	static void limpar() {
		PONTOS.clear();
		DELES.clear();
		CORES.clear();
	}

	/** A matriz está no modelo da arma. Guarda onde a lâmina está agora, se ela está cortando, e desenha a fita. */
	static void desenhar(MatrixStack p, VertexConsumerProvider vcp, LivingEntity e, boolean esquerda, boolean dentro, Malha.Osso o, float guarda, boolean corta, int cor, int beira) {
		Chave c = new Chave(e.getId(), esquerda, dentro);
		List<Ponto> l = PONTOS.get(c);
		if (l == null && !corta) return;
		MinecraftClient mc = MinecraftClient.getInstance();
		float agora = e.age + mc.getRenderTickCounter().getTickDelta(true);
		if (l == null) PONTOS.put(c, l = new ArrayList<>());
		// na mão de quem joga, tudo é medido a partir do olho; de fora, a partir do mundo
		Vec3d olho = dentro ? Vec3d.ZERO : mc.gameRenderer.getCamera().getPos();
		l.removeIf(q -> agora - q.t > VIDA || agora < q.t);
		if (corta) {
			Matrix4f m = p.peek().getPositionMatrix();
			float fim = o.alto() / 32, ini = fim * (guarda + (1 - guarda) * 0.30f);
			Vector3f a = m.transformPosition(new Vector3f(ini, ini, 0.5f)), b = m.transformPosition(new Vector3f(fim, fim, 0.5f));
			Ponto novo = new Ponto(agora, olho.add(a.x, a.y, a.z), olho.add(b.x, b.y, b.z));
			if (!l.isEmpty() && agora - l.getLast().t < 0.02f) l.set(l.size() - 1, novo);
			else l.add(novo);
			if (l.size() > 60) l.removeFirst();
		}
		if (l.size() < 2) {
			if (l.isEmpty()) PONTOS.remove(c);
			return;
		}
		desenha(l, vcp.getBuffer(RenderLayer.getEntityTranslucentEmissive(BRANCO)), agora, olho, VIDA, RAPIDO, cor, beira);
	}

	private static void desenha(List<Ponto> l, VertexConsumer v, float agora, Vec3d olho, float vida, float rapido, int cor, int beira) {
		for (int i = 0; i + 1 < l.size(); i++) {
			Ponto a = l.get(Math.max(0, i - 1)), b = l.get(i), d = l.get(i + 1), f = l.get(Math.min(l.size() - 1, i + 2));
			double anda = b.ponta.distanceTo(d.ponta);
			if (anda < 0.01 || anda > 9) continue;
			int n = MathHelper.clamp((int) Math.ceil(anda / 0.12), 1, 18);
			float vai = (float) anda / Math.max(0.05f, d.t - b.t), forca = MathHelper.clamp((vai - rapido) / 0.7f, 0, 1);
			if (forca <= 0) continue;
			Vec3d[] antes = null;
			float ka = 0;
			for (int s = 0; s <= n; s++) {
				float x = s / (float) n, k = forca * brilho(1 - (agora - MathHelper.lerp(x, b.t, d.t)) / vida);
				Vec3d[] q = {passa(a.base, b.base, d.base, f.base, x).subtract(olho), passa(a.ponta, b.ponta, d.ponta, f.ponta, x).subtract(olho)};
				if (antes != null) fita(v, antes, q, ka, k, cor, beira);
				antes = q;
				ka = k;
			}
		}
	}

	// ---------- as armas dos monstros ----------

	private record Dono(int quem, String osso) {}

	private static final Map<Dono, List<Ponto>> DELES = new HashMap<>();
	private static final Map<Dono, Integer> CORES = new HashMap<>();
	private static final float VIDA_DELES = 5;

	static boolean quer(net.minecraft.entity.Entity e, String osso, boolean golpe) {
		return golpe || DELES.containsKey(new Dono(e.getId(), osso));
	}

	/** Meio e ponta em relação à câmera. */
	static void monstro(net.minecraft.entity.Entity e, String osso, Vector3f meio, Vector3f ponta, boolean corta, int cor) {
		Dono d = new Dono(e.getId(), osso);
		if (!corta) return;
		Vec3d olho = MinecraftClient.getInstance().gameRenderer.getCamera().getPos();
		float agora = e.age + MinecraftClient.getInstance().getRenderTickCounter().getTickDelta(true);
		List<Ponto> l = DELES.computeIfAbsent(d, k -> new ArrayList<>());
		CORES.put(d, cor);
		Ponto novo = new Ponto(agora, olho.add(meio.x, meio.y, meio.z), olho.add(ponta.x, ponta.y, ponta.z));
		if (!l.isEmpty() && agora - l.getLast().t < 0.02f) l.set(l.size() - 1, novo);
		else l.add(novo);
		if (l.size() > 60) l.removeFirst();
	}

	/** Depois de todos os bichos: as fitas que ainda não sumiram. */
	static void mundo(net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext c) {
		MinecraftClient mc = MinecraftClient.getInstance();
		if (DELES.isEmpty() || c.consumers() == null || mc.world == null) return;
		Vec3d olho = c.camera().getPos();
		VertexConsumer v = c.consumers().getBuffer(RenderLayer.getEntityTranslucentEmissive(BRANCO));
		DELES.entrySet().removeIf(q -> {
			net.minecraft.entity.Entity e = mc.world.getEntityById(q.getKey().quem);
			if (e == null) return true;
			float agora = e.age + c.tickCounter().getTickDelta(true);
			List<Ponto> l = q.getValue();
			l.removeIf(x -> agora - x.t > VIDA_DELES || agora < x.t);
			if (l.size() > 1) desenha(l, v, agora, olho, VIDA_DELES, 0.5f, CORES.getOrDefault(q.getKey(), 0xFFFFFF), 0xFFFFFF);
			return l.isEmpty();
		});
	}

	private static float brilho(float k) {
		k = MathHelper.clamp(k, 0, 1);
		return (float) Math.pow(k, 1.35);
	}

	private static Vec3d passa(Vec3d a, Vec3d b, Vec3d c, Vec3d d, double x) {
		double x2 = x * x, x3 = x2 * x;
		return a.multiply(-0.5 * x3 + x2 - 0.5 * x).add(b.multiply(1.5 * x3 - 2.5 * x2 + 1)).add(c.multiply(-1.5 * x3 + 2 * x2 + 0.5 * x)).add(d.multiply(0.5 * x3 - 0.5 * x2));
	}

	/** De dentro para fora: some perto da guarda, enche de cor e termina num fio claro. */
	private static void fita(VertexConsumer v, Vec3d[] a, Vec3d[] b, float ka, float kb, int cor, int beira) {
		float[] onde = {0, 0.45f, 0.86f, 0.93f, 1}, alfa = {0, 0.30f, 0.80f, 1, 0.45f};
		int[] tinta = {cor, cor, cor, beira, beira};
		for (int i = 0; i < 4; i++) {
			ponto(v, a, onde[i], alfa[i] * ka, tinta[i]);
			ponto(v, b, onde[i], alfa[i] * kb, tinta[i]);
			ponto(v, b, onde[i + 1], alfa[i + 1] * kb, tinta[i + 1]);
			ponto(v, a, onde[i + 1], alfa[i + 1] * ka, tinta[i + 1]);
		}
	}

	private static void ponto(VertexConsumer v, Vec3d[] q, float k, float alfa, int cor) {
		Vec3d o = q[0].lerp(q[1], k);
		v.vertex((float) o.x, (float) o.y, (float) o.z).color(cor >> 16 & 255, cor >> 8 & 255, cor & 255, (int) (255 * alfa)).texture(0.5f, 0.5f).overlay(OverlayTexture.DEFAULT_UV).light(LightmapTextureManager.MAX_LIGHT_COORDINATE).normal(0, 1, 0);
	}
}
