package com.swordmasters.cliente;

import com.swordmasters.SwordMasters;
import com.swordmasters.monstro.Especie;
import com.swordmasters.monstro.Monstro;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

/** Um desenhista por espécie, com a malha e as animações do addon. */
class MonstroRenderer extends MobEntityRenderer<Monstro, MonstroRenderer.Modelo> {
	private final Identifier textura;
	private final Especie especie;

	MonstroRenderer(EntityRendererFactory.Context c, Especie e) {
		super(c, new Modelo(e), Math.min(1.6f, e.largura() * 0.55f));
		especie = e;
		textura = SwordMasters.id("textures/entity/" + e.id() + ".png");
	}

	@Override
	public Identifier getTexture(Monstro m) {
		return textura;
	}

	@Override
	protected void scale(Monstro m, MatrixStack p, float delta) {
		p.scale(especie.escala(), especie.escala(), especie.escala());
	}

	static class Modelo extends EntityModel<Monstro> {
		private final Especie especie;
		private final Animacao.Cena cena = new Animacao.Cena();

		Modelo(Especie e) {
			super(RenderLayer::getEntityCutoutNoCull);
			especie = e;
		}

		private Malha malha() {
			return Malha.de("monstro/" + especie.id());
		}

		@Override
		public void setAngles(Monstro m, float andou, float passo, float idade, float cabecaY, float cabecaX) {
			Malha a = malha();
			a.parar();
			cena.tempo = idade / 20;
			// o Java mede o andar em outra escala; assim os pés acompanham o chão
			cena.andou = andou * 0.6662f / (float) Math.toRadians(38.17);
			cena.passo = Math.min(1, passo * 1.4f);
			cena.golpe = handSwingProgress;
			cena.olharX = cabecaX;
			cena.olharY = cabecaY;
			for (String n : especie.animacoes()) Animacao.aplicar(n, a, cena);
			float t = (idade - m.especialDesde) / 20;
			if (!m.especial.isEmpty() && t >= 0 && t < 2.1f) {
				cena.tempo = t;
				Animacao.aplicar(m.especial, a, cena);
			}
		}

		@Override
		public void render(MatrixStack p, VertexConsumer v, int luz, int sobre, int cor) {
			malha().desenhar(p, v, luz, sobre, cor);
		}
	}
}
