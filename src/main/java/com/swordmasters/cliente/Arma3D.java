package com.swordmasters.cliente;

import com.swordmasters.EspadaItem;
import com.swordmasters.SwordMasters;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;

import java.util.HashMap;
import java.util.Map;

/** Espadas em 3D fora do inventário: na mão, no chão e na moldura. */
public final class Arma3D {
	private static final Map<EspadaItem, Identifier> TEXTURAS = new HashMap<>();

	private Arma3D() {}

	private static Identifier textura(EspadaItem e) {
		return TEXTURAS.computeIfAbsent(e, k -> {
			String n = Registries.ITEM.getId(k).getPath();
			// nas fusões, os níveis IV e V usam a pintura do III
			if (n.matches("espada_[a-z]+_[45]_[a-z]+") && !n.endsWith("trindade")) n = n.replaceFirst("_[45]_", "_3_");
			return SwordMasters.id("textures/arma/" + n + ".png");
		});
	}

	/** Devolve true se desenhou no lugar do jogo. */
	public static boolean desenhar(ItemStack s, ModelTransformationMode modo, boolean esquerda, MatrixStack p, VertexConsumerProvider vcp, int luz, int sobre) {
		if (!(s.getItem() instanceof EspadaItem e) || modo == ModelTransformationMode.GUI) return false;
		p.push();
		float l = esquerda ? -1 : 1;
		switch (modo) {
			case FIRST_PERSON_RIGHT_HAND, FIRST_PERSON_LEFT_HAND -> {
				p.translate(l * 1.13f / 16, 4.9f / 16, 1.75f / 16);
				Malha.girar(p, 0, -90 * l, 25 * l);
				p.scale(0.82f, 0.82f, 0.82f);
			}
			case THIRD_PERSON_RIGHT_HAND, THIRD_PERSON_LEFT_HAND -> {
				p.translate(0, 7.52f / 16, -0.12f / 16);
				Malha.girar(p, 0, -90 * l, 55 * l);
				p.scale(1.2f, 1.2f, 1.2f);
			}
			case GROUND -> {
				p.translate(0, 3f / 16, 0);
				p.scale(0.6f, 0.6f, 0.6f);
			}
			case HEAD -> {
				p.translate(0, 13f / 16, 7f / 16);
				Malha.girar(p, 0, 180, 0);
			}
			case FIXED -> Malha.girar(p, 0, 180, 0);
			default -> { }
		}
		p.translate(-0.5f, -0.5f, -0.5f);
		VertexConsumer v = ItemRenderer.getDirectItemGlintConsumer(vcp, RenderLayer.getEntityCutoutNoCull(textura(e)), true, s.hasGlint());
		for (Malha.Osso o : Malha.de("espada/" + e.tipo.id()).ossos) Malha.desenhar(o, p.peek(), v, luz, sobre, -1);
		p.pop();
		return true;
	}
}
