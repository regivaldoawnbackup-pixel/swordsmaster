package com.swordmasters.cliente;

import com.mojang.blaze3d.systems.RenderSystem;
import com.swordmasters.SwordMasters;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.world.World;
import org.joml.Matrix4f;

/** O disco escuro na frente do sol, com a coroa em volta, enquanto dura o Eclipse. */
final class SolNegro {
	private static final Identifier FOTO = SwordMasters.id("textures/ceu/sol_negro.png");

	private SolNegro() {}

	static void desenhar(WorldRenderContext c) {
		MinecraftClient mc = MinecraftClient.getInstance();
		float e = Estado.eclipse();
		if (e <= 0 || c.matrixStack() == null || mc.world == null || mc.world.getRegistryKey() != World.OVERWORLD) return;
		// longe, atrás do terreno, no mesmo lugar em que o jogo põe o sol
		float d = mc.gameRenderer.getViewDistance() * 0.96f, r = d * 0.62f;
		MatrixStack p = c.matrixStack();
		p.push();
		p.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-90));
		p.multiply(RotationAxis.POSITIVE_X.rotationDegrees(mc.world.getSkyAngle(c.tickCounter().getTickDelta(false)) * 360));
		Matrix4f q = p.peek().getPositionMatrix();
		RenderSystem.enableBlend();
		RenderSystem.defaultBlendFunc();
		RenderSystem.enableDepthTest();
		RenderSystem.depthMask(false);
		RenderSystem.disableCull();
		RenderSystem.setShader(GameRenderer::getPositionTexColorProgram);
		RenderSystem.setShaderTexture(0, FOTO);
		int cor = (int) (e * 255) << 24 | 0xFFFFFF;
		BufferBuilder b = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
		b.vertex(q, -r, d, -r).texture(0, 0).color(cor);
		b.vertex(q, r, d, -r).texture(1, 0).color(cor);
		b.vertex(q, r, d, r).texture(1, 1).color(cor);
		b.vertex(q, -r, d, r).texture(0, 1).color(cor);
		BufferRenderer.drawWithGlobalProgram(b.end());
		RenderSystem.depthMask(true);
		RenderSystem.enableCull();
		RenderSystem.disableBlend();
		p.pop();
	}
}
