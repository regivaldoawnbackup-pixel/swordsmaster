package com.swordmasters.cliente;

import com.swordmasters.SwordMasters;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ElytraItem;
import net.minecraft.util.math.RotationAxis;

import java.util.HashMap;
import java.util.Map;

/** O brasão da vocação flutua atrás dos ombros: um aro que gira devagar e o emblema parado no meio. */
class BrasaoRenderer extends FeatureRenderer<AbstractClientPlayerEntity, PlayerEntityModel<AbstractClientPlayerEntity>> {
	static final Map<Integer, String> QUEM = new HashMap<>();

	BrasaoRenderer(FeatureRendererContext<AbstractClientPlayerEntity, PlayerEntityModel<AbstractClientPlayerEntity>> c) {
		super(c);
	}

	@Override
	public void render(MatrixStack p, VertexConsumerProvider vcp, int luz, AbstractClientPlayerEntity quem, float andou, float passo, float delta, float idade, float y, float x) {
		String n = QUEM.getOrDefault(quem.getId(), "");
		if (n.isEmpty() || quem.isInvisible() || quem.isSleeping() || quem.isFallFlying()) return;
		boolean asa = quem.getEquippedStack(EquipmentSlot.CHEST).getItem() instanceof ElytraItem;
		VertexConsumer v = vcp.getBuffer(RenderLayer.getEntityTranslucentEmissive(SwordMasters.id("textures/brasao/" + n + ".png")));
		p.push();
		getContextModel().body.rotate(p);
		p.translate(0, 0.16f + Math.sin(idade * 0.07f) * 0.025f, asa || quem.getEquippedStack(EquipmentSlot.CHEST).getItem() instanceof com.swordmasters.equipamento.ArmaduraItem t && t.traje && t.grupo.equals("arqueira") ? 0.5f : 0.36f);
		p.push();
		p.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(idade * 0.9f % 360));
		placa(v, p.peek(), 0.74f, 0, 0xD8);
		p.pop();
		p.translate(0, 0, 0.03f);
		placa(v, p.peek(), 0.74f, 0.5f, 0xFF);
		p.pop();
	}

	/** A luz vem sempre de cima, para o brasão não escurecer conforme a pessoa vira. O aro fica na metade esquerda da imagem, e o emblema na direita. */
	private static void placa(VertexConsumer v, MatrixStack.Entry m, float r, float u, int a) {
		float[][] q = {{-r, -r, u, 0}, {-r, r, u, 1}, {r, r, u + 0.5f, 1}, {r, -r, u + 0.5f, 0}};
		for (float[] k : q) v.vertex(m, k[0], k[1], 0).color(255, 255, 255, a).texture(k[2], k[3]).overlay(OverlayTexture.DEFAULT_UV).light(LightmapTextureManager.MAX_LIGHT_COORDINATE).normal(m, 0, -1, 0);
	}
}
