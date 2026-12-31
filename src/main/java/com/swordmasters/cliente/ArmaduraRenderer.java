package com.swordmasters.cliente;

import com.swordmasters.SwordMasters;
import com.swordmasters.equipamento.ArmaduraItem;
import net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;

/** Armaduras com o modelo 3D do addon, presas em cada parte do corpo. */
class ArmaduraRenderer implements ArmorRenderer {
	@Override
	public void render(MatrixStack p, VertexConsumerProvider vcp, ItemStack s, LivingEntity quem, EquipmentSlot lugar, int luz, BipedEntityModel<LivingEntity> corpo) {
		ArmaduraItem a = com.swordmasters.oficina.Aparencia.de(s);
		if (a == null) return;
		VertexConsumer v = ItemRenderer.getArmorGlintConsumer(vcp, RenderLayer.getArmorCutoutNoCull(SwordMasters.id("textures/armadura/" + a.textura + ".png")), s.hasGlint());
		for (Malha.Osso o : Malha.de("armadura/" + a.malha).ossos) {
			ModelPart parte = switch (o.nome) {
				case "head" -> corpo.head;
				case "rightArm" -> corpo.rightArm;
				case "leftArm" -> corpo.leftArm;
				case "rightLeg" -> corpo.rightLeg;
				case "leftLeg" -> corpo.leftLeg;
				default -> corpo.body;
			};
			preso(p, parte, o, v, luz);
		}
	}

	/** Uma peça presa numa parte do corpo, dobrando junto no joelho e no cotovelo. */
	static void preso(MatrixStack p, ModelPart parte, Malha.Osso o, VertexConsumer v, int luz) {
		p.push();
		parte.rotate(p);
		p.translate(-o.px / 16, -o.py / 16, -o.pz / 16);
		float dobra = Dobravel.dobra(parte);
		if (Math.abs(dobra) < 0.01f) Malha.desenhar(o, p.peek(), v, luz, net.minecraft.client.render.OverlayTexture.DEFAULT_UV, -1);
		else Malha.dobrado(o, p.peek(), v, luz, net.minecraft.client.render.OverlayTexture.DEFAULT_UV, dobra, Dobravel.junta(parte));
		p.pop();
	}
}
