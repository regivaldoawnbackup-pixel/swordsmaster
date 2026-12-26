package com.swordmasters.cliente;

import com.swordmasters.SwordMasters;
import com.swordmasters.lendario.Trindade;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;

import java.util.HashMap;
import java.util.Map;

/** As katanas da Trindade girando em volta do dono. */
final class OrbitaCliente {
	private record Vista(int modo, long ate) {}

	private static final Map<Integer, Vista> DONOS = new HashMap<>();

	private OrbitaCliente() {}

	static void nova(Trindade.Orbita o) {
		DONOS.put(o.quem(), new Vista(o.modo(), Estado.agora() + 2200));
	}

	static void limpar() {
		DONOS.clear();
	}

	static void desenhar(WorldRenderContext c) {
		if (DONOS.isEmpty()) return;
		MinecraftClient mc = MinecraftClient.getInstance();
		MatrixStack p = c.matrixStack();
		if (p == null || c.consumers() == null || mc.world == null) return;
		DONOS.values().removeIf(v -> v.ate < Estado.agora());
		Vec3d cam = c.camera().getPos();
		float delta = c.tickCounter().getTickDelta(false);
		for (var d : DONOS.entrySet()) {
			Entity e = mc.world.getEntityById(d.getKey());
			if (e == null || e.isInvisible()) continue;
			Vec3d q = e.getLerpedPos(delta).subtract(cam);
			float t = e.age + delta;
			// na primeira pessoa elas ficam mais longe e mais baixas, fora da mira
			boolean eu = e == mc.player && mc.options.getPerspective().isFirstPerson();
			for (int k = 0; k < 3; k++) {
				if (d.getValue().modo == k + 1) continue;
				String cor = Trindade.KATANAS.get(k).id();
				p.push();
				p.translate(q.x, q.y + (eu ? 0.35 : 0.75) + Math.sin(t * 0.09 + k * 2) * 0.08, q.z);
				p.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-t * 4 + k * 120));
				p.translate(0, 0, eu ? 1.9 : 1.35);
				p.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(18));
				p.scale(0.95f, 0.95f, 0.95f);
				p.translate(-0.5, -0.35, -0.5);
				var v = c.consumers().getBuffer(RenderLayer.getEntityCutoutNoCull(SwordMasters.id("textures/arma/" + cor + "_5.png")));
				for (Malha.Osso o : Malha.de("espada/" + cor + "_5").ossos) Malha.desenhar(o, p.peek(), v, WorldRenderer.getLightmapCoordinates(mc.world, e.getBlockPos().up()), OverlayTexture.DEFAULT_UV, -1);
				p.pop();
			}
		}
	}
}
