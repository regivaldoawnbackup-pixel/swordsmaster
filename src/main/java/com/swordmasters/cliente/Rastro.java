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
	/** d é o caminho que a ponta já andou: a textura fica presa ao lugar por onde a lâmina passou, sem esticar. */
	private record Ponto(float t, Vec3d base, Vec3d ponta, float d) {}

	private static Ponto novo(List<Ponto> l, float t, Vec3d base, Vec3d ponta) {
		return new Ponto(t, base, ponta, l.isEmpty() ? 0 : l.getLast().d + (float) l.getLast().ponta.distanceTo(ponta));
	}

	private record Chave(int quem, boolean esquerda, boolean dentro) {}

	private static final Map<com.swordmasters.Elemento, Identifier[]> TEXTURAS = new HashMap<>();
	private static final Identifier NEUTRO = com.swordmasters.SwordMasters.id("textures/golpe/rasgo_0.png");

	/** O corte do elemento; sem elemento, o desenho neutro com a cor da arma. */
	private static Identifier textura(com.swordmasters.Elemento e, float agora) {
		if (e == null) return NEUTRO;
		Identifier[] t = TEXTURAS.computeIfAbsent(e, k -> new Identifier[]{com.swordmasters.SwordMasters.id("textures/golpe/rasgo_" + k.id() + "_0.png"), com.swordmasters.SwordMasters.id("textures/golpe/rasgo_" + k.id() + "_1.png")});
		return t[(int) (agora / 2) & 1];
	}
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
	static void desenhar(MatrixStack p, VertexConsumerProvider vcp, LivingEntity e, boolean esquerda, boolean dentro, Malha.Osso o, float guarda, boolean corta, com.swordmasters.Elemento el, int cor, int beira) {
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
			float fim = o.alto() / 32, ini = fim * (guarda + (1 - guarda) * 0.42f);
			Vector3f a = m.transformPosition(new Vector3f(ini, ini, 0.5f)), b = m.transformPosition(new Vector3f(fim, fim, 0.5f));
			Ponto novo = novo(l, agora, olho.add(a.x, a.y, a.z), olho.add(b.x, b.y, b.z));
			if (!l.isEmpty() && agora - l.getLast().t < 0.02f) l.set(l.size() - 1, novo);
			else l.add(novo);
			if (l.size() > 60) l.removeFirst();
		}
		if (l.size() < 2) {
			if (l.isEmpty()) PONTOS.remove(c);
			return;
		}
		desenha(l, vcp.getBuffer(RenderLayer.getEntityTranslucentEmissive(textura(el, agora))), agora, olho, VIDA, RAPIDO, el == null ? cor : 0xFFFFFF, el == null ? beira : 0xFFFFFF);
	}

	/** Um corte transversal da fita: a linha da lâmina, para que lado ela engorda, a força, a idade e o caminho andado. */
	private record Fatia(Vec3d base, Vec3d ponta, Vec3d lado, float brilho, float idade, float caminho) {}

	/** A força do corte em cada ponto é a média dos dois lados: a fita nasce e morre afinando, sem degrau. */
	private static float forca(List<Ponto> l, int i, float rapido) {
		float soma = 0;
		int n = 0;
		for (int j = Math.max(0, i - 1); j <= i && j + 1 < l.size(); j++) {
			Ponto a = l.get(j), b = l.get(j + 1);
			soma += (float) a.ponta.distanceTo(b.ponta) / Math.max(0.05f, b.t - a.t);
			n++;
		}
		return n == 0 ? 0 : MathHelper.clamp((soma / n - rapido) / 0.9f, 0, 1);
	}

	private static void desenha(List<Ponto> l, VertexConsumer v, float agora, Vec3d olho, float vida, float rapido, int cor, int beira) {
		for (int i = 0; i + 1 < l.size(); i++) {
			Ponto a = l.get(Math.max(0, i - 1)), b = l.get(i), d = l.get(i + 1), f = l.get(Math.min(l.size() - 1, i + 2));
			double anda = b.ponta.distanceTo(d.ponta);
			if (anda < 0.01 || anda > 9) continue;
			float f1 = forca(l, i, rapido), f2 = forca(l, i + 1, rapido);
			if (f1 <= 0 && f2 <= 0) continue;
			int n = MathHelper.clamp((int) Math.ceil(anda / 0.12), 1, 18);
			Fatia antes = null;
			for (int s = 0; s <= n; s++) {
				float x = s / (float) n, vivo = 1 - MathHelper.clamp((agora - MathHelper.lerp(x, b.t, d.t)) / vida, 0, 1), forte = MathHelper.lerp(x, f1, f2);
				Vec3d base = passa(a.base, b.base, d.base, f.base, x).subtract(olho), ponta = passa(a.ponta, b.ponta, d.ponta, f.ponta, x).subtract(olho);
				double x1 = Math.max(0, x - 0.05), x2 = Math.min(1, x + 0.05);
				Vec3d rumo = passa(a.ponta, b.ponta, d.ponta, f.ponta, x2).subtract(passa(a.ponta, b.ponta, d.ponta, f.ponta, x1));
				Fatia q = new Fatia(base, ponta, ponta.subtract(base).crossProduct(rumo).normalize(), forte * brilho(vivo), 1 - vivo * forte, MathHelper.lerp(x, b.d, d.d));
				if (antes != null) fita(v, antes, q, cor, beira);
				antes = q;
			}
		}
	}

	// ---------- as armas dos monstros ----------

	private record Dono(int quem, String osso) {}

	private static final Map<Dono, List<Ponto>> DELES = new HashMap<>();
	private static final Map<Dono, com.swordmasters.Elemento> CORES = new HashMap<>();
	private static final float VIDA_DELES = 5;

	static boolean quer(net.minecraft.entity.Entity e, String osso, boolean golpe) {
		return golpe || DELES.containsKey(new Dono(e.getId(), osso));
	}

	/** Meio e ponta em relação à câmera. */
	static void monstro(net.minecraft.entity.Entity e, String osso, Vector3f meio, Vector3f ponta, boolean corta, com.swordmasters.Elemento cor) {
		Dono d = new Dono(e.getId(), osso);
		if (!corta) return;
		Vec3d olho = MinecraftClient.getInstance().gameRenderer.getCamera().getPos();
		float agora = e.age + MinecraftClient.getInstance().getRenderTickCounter().getTickDelta(true);
		List<Ponto> l = DELES.computeIfAbsent(d, k -> new ArrayList<>());
		CORES.put(d, cor);
		Ponto novo = novo(l, agora, olho.add(meio.x, meio.y, meio.z), olho.add(ponta.x, ponta.y, ponta.z));
		if (!l.isEmpty() && agora - l.getLast().t < 0.02f) l.set(l.size() - 1, novo);
		else l.add(novo);
		if (l.size() > 60) l.removeFirst();
	}

	/** Depois de todos os bichos: as fitas que ainda não sumiram. */
	static void mundo(net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext c) {
		MinecraftClient mc = MinecraftClient.getInstance();
		if (DELES.isEmpty() || c.consumers() == null || mc.world == null) return;
		Vec3d olho = c.camera().getPos();
		DELES.entrySet().removeIf(q -> {
			net.minecraft.entity.Entity e = mc.world.getEntityById(q.getKey().quem);
			if (e == null) return true;
			float agora = e.age + c.tickCounter().getTickDelta(true);
			List<Ponto> l = q.getValue();
			l.removeIf(x -> agora - x.t > VIDA_DELES || agora < x.t);
			if (l.size() > 1) desenha(l, c.consumers().getBuffer(RenderLayer.getEntityTranslucentEmissive(textura(CORES.get(q.getKey()), agora))), agora, olho, VIDA_DELES, 0.5f, 0xFFFFFF, 0xFFFFFF);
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

	private static final float[] ONDE = {0, 0.40f, 0.74f, 0.90f, 1}, ALFA = {0, 0.55f, 0.90f, 1, 1}, GORDO = {0, 0.022f, 0.052f, 0.040f, 0};

	/** Um gume com corpo: duas faces que engordam perto do fio e se fecham nas beiradas; a de baixo fica na sombra. */
	private static void fita(VertexConsumer v, Fatia a, Fatia b, int cor, int beira) {
		for (int face = 1; face >= -1; face -= 2) {
			float luz = face > 0 ? 1 : 0.72f;
			for (int i = 0; i < 4; i++) {
				ponto(v, a, i, face, luz, cor, beira);
				ponto(v, b, i, face, luz, cor, beira);
				ponto(v, b, i + 1, face, luz, cor, beira);
				ponto(v, a, i + 1, face, luz, cor, beira);
			}
		}
	}

	private static void ponto(VertexConsumer v, Fatia q, int i, int face, float luz, int cor, int beira) {
		// envelhecendo, a fita se recolhe para o fio e termina em ponta: uma lua fina, não uma folha
		float k = ONDE[i], junto = k + (1 - k) * (float) Math.sqrt(q.idade) * 0.97f;
		Vec3d o = q.base.lerp(q.ponta, junto).add(q.lado.multiply(face * GORDO[i] * (1 - q.idade) * Math.min(1.6, q.base.distanceTo(q.ponta))));
		int c = i > 2 ? beira : cor;
		v.vertex((float) o.x, (float) o.y, (float) o.z).color((int) ((c >> 16 & 255) * luz), (int) ((c >> 8 & 255) * luz), (int) ((c & 255) * luz), (int) (255 * ALFA[i] * MathHelper.clamp(q.brilho * 1.15f, 0, 1))).texture(q.caminho / 2.6f, Math.min(0.98f, 0.02f + (1 - k) * (0.80f + 0.18f * q.idade))).overlay(OverlayTexture.DEFAULT_UV).light(LightmapTextureManager.MAX_LIGHT_COORDINATE).normal(0, 1, 0);
	}
}
