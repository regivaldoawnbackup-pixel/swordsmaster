package com.swordmasters.cliente;

import com.swordmasters.SwordMasters;
import net.minecraft.client.network.AbstractClientPlayerEntity;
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

/** A mochila que a pessoa carrega aparece nas costas dela. */
class CostasRenderer extends FeatureRenderer<AbstractClientPlayerEntity, PlayerEntityModel<AbstractClientPlayerEntity>> {
	static final Map<Integer, Integer> NIVEIS = new HashMap<>();
	private static final float T = 0.6f;

	CostasRenderer(FeatureRendererContext<AbstractClientPlayerEntity, PlayerEntityModel<AbstractClientPlayerEntity>> c) {
		super(c);
	}

	@Override
	public void render(MatrixStack p, VertexConsumerProvider vcp, int luz, AbstractClientPlayerEntity quem, float andou, float passo, float delta, float idade, float y, float x) {
		int n = NIVEIS.getOrDefault(quem.getId(), 0);
		if (n < 1 || quem.isInvisible() || quem.getEquippedStack(EquipmentSlot.CHEST).getItem() instanceof ElytraItem) return;
		VertexConsumer v = vcp.getBuffer(RenderLayer.getEntityCutoutNoCull(SwordMasters.id("textures/entity/mochila_" + n + ".png")));
		p.push();
		getContextModel().body.rotate(p);
		// a parte lisa encosta nas costas; a frente fica para fora
		boolean armadura = !quem.getEquippedStack(EquipmentSlot.CHEST).isEmpty();
		p.translate(0, 11.4f / 16, ((armadura ? 3.4f : 2.1f) + 4 * T) / 16);
		p.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180));
		p.scale(T, T, T);
		p.translate(0, -24f / 16, 0);
		for (Malha.Osso o : Malha.de("mochila_" + n).ossos) Malha.desenhar(o, p.peek(), v, luz, OverlayTexture.DEFAULT_UV, -1);
		p.pop();
	}
}
