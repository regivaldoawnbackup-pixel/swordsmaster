package com.swordmasters.cliente;

import com.swordmasters.Elemento;
import com.swordmasters.SwordMasters;
import com.swordmasters.rede.Simbolos;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.List;

/** Desenha no mundo os círculos mágicos e os símbolos das magias. */
final class Magico {
	private static final class Vivo {
		final Simbolos.Selo s;
		final long de = Estado.agora();
		final int cor;
		Vec3d pos;

		Vivo(Simbolos.Selo s) {
			this.s = s;
			cor = Elemento.de(s.elemento()).cor;
			pos = new Vec3d(s.x(), s.y(), s.z());
		}

		float idade() {
			return (Estado.agora() - de) / 50f;
		}
	}

	private static final List<Vivo> VIVOS = new ArrayList<>();

	private Magico() {}

	static void novo(Simbolos.Selo s) {
		// quem lança várias seguidas mantém só o círculo mais novo
		if (s.quem() >= 0) VIVOS.removeIf(v -> v.s.quem() == s.quem() && s.icone().isEmpty() && v.s.icone().isEmpty());
		if (VIVOS.size() > 60) VIVOS.remove(0);
		VIVOS.add(new Vivo(s));
	}

	static void limpar() {
		VIVOS.clear();
	}

	private static float suave(float t) {
		t = Math.max(0, Math.min(1, t));
		return 1 - (1 - t) * (1 - t) * (1 - t);
	}

	static void desenhar(WorldRenderContext c) {
		if (VIVOS.isEmpty()) return;
		VIVOS.removeIf(v -> v.idade() > v.s.ticks());
		MinecraftClient mc = MinecraftClient.getInstance();
		MatrixStack p = c.matrixStack();
		if (p == null || c.consumers() == null || mc.world == null) return;
		Vec3d cam = c.camera().getPos();
		float delta = c.tickCounter().getTickDelta(false);
		boolean primeira = mc.options.getPerspective().isFirstPerson();
		for (Vivo v : VIVOS) {
			Entity e = v.s.quem() < 0 ? null : mc.world.getEntityById(v.s.quem());
			if (e != null) v.pos = e.getLerpedPos(delta);
			float t = v.idade(), fim = v.s.ticks(), entra = suave(t / 7), some = Math.min(1, (fim - t) / 9);
			int a = Math.round(255 * Math.min(entra, some));
			if (a <= 4) continue;
			p.push();
			p.translate(v.pos.x - cam.x, v.pos.y - cam.y, v.pos.z - cam.z);
			circulo(c, p, v, t, entra, a);
			if (!v.s.icone().isEmpty()) {
				// na primeira pessoa o símbolo de quem lança fica na barra, para não tampar a mira
				if (!(primeira && e == mc.player)) icone(c, p, v, e == null ? 1.6f : e.getHeight() + 0.75f, t, entra, a);
			}
			p.pop();
		}
	}

	private static void circulo(WorldRenderContext c, MatrixStack p, Vivo v, float t, float entra, int a) {
		VertexConsumer b = c.consumers().getBuffer(RenderLayer.getEntityTranslucentEmissive(SwordMasters.id("textures/selo/" + v.s.elemento() + ".png")));
		for (int k = 0; k < 2; k++) {
			p.push();
			p.translate(0, 0.04 + k * 0.03, 0);
			p.multiply(RotationAxis.POSITIVE_Y.rotationDegrees((k == 0 ? 3 : -5) * t));
			float r = v.s.raio() * entra * (k == 0 ? 1 : 0.55f);
			quad(b, p.peek(), -r, 0, -r, -r, 0, r, r, 0, r, r, 0, -r, v.cor, k == 0 ? a : a / 2);
			p.pop();
		}
	}

	/** O ícone da habilidade flutua sobre quem a lançou. */
	private static void icone(WorldRenderContext c, MatrixStack p, Vivo v, float alto, float t, float entra, int a) {
		p.push();
		p.translate(0, alto + 0.25f * entra, 0);
		p.multiply(c.camera().getRotation());
		float r = 0.62f * (0.4f + 0.6f * entra) * Math.min(1, a / 120f);
		p.scale(r, r, 0.02f);
		var textura = Icones.textura(v.s.icone());
		if (textura != null) {
			quad(c.consumers().getBuffer(RenderLayer.getEntityTranslucentEmissive(textura)), p.peek(), -0.5f, 0.5f, 0, -0.5f, -0.5f, 0, 0.5f, -0.5f, 0, 0.5f, 0.5f, 0, 0xFFFFFF, 255);
			p.pop();
			return;
		}
		var mc = MinecraftClient.getInstance();
		mc.getItemRenderer().renderItem(Icones.de(v.s.icone()), net.minecraft.client.render.model.json.ModelTransformationMode.GUI, LightmapTextureManager.MAX_LIGHT_COORDINATE, OverlayTexture.DEFAULT_UV, p, c.consumers(), mc.world, 0);
		p.pop();
	}

	private static void quad(VertexConsumer b, MatrixStack.Entry m, float x1, float y1, float z1, float x2, float y2, float z2, float x3, float y3, float z3, float x4, float y4, float z4, int cor, int a) {
		ponto(b, m, x1, y1, z1, 0, 0, cor, a);
		ponto(b, m, x2, y2, z2, 0, 1, cor, a);
		ponto(b, m, x3, y3, z3, 1, 1, cor, a);
		ponto(b, m, x4, y4, z4, 1, 0, cor, a);
	}

	private static void ponto(VertexConsumer b, MatrixStack.Entry m, float x, float y, float z, float u, float v, int cor, int a) {
		b.vertex(m, x, y, z).color(cor >> 16 & 255, cor >> 8 & 255, cor & 255, a).texture(u, v).overlay(OverlayTexture.DEFAULT_UV).light(LightmapTextureManager.MAX_LIGHT_COORDINATE).normal(m, 0, 1, 0);
	}
}
