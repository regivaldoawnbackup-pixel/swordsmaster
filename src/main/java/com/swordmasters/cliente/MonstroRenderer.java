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
		Identifier luz = SwordMasters.id("textures/entity/brilho/" + e.id() + ".png");
		addFeature(new Brilho(this, c.getResourceManager().getResource(luz).isPresent() ? luz : null));
	}

	@Override
	protected int getBlockLight(Monstro m, net.minecraft.util.math.BlockPos q) {
		// o Titã está sobre o abismo, onde não há luz nenhuma: a brasa do peito clareia o resto dele
		return especie.id().equals("tita_eras") ? Math.max(12, super.getBlockLight(m, q)) : super.getBlockLight(m, q);
	}

	/** Os olhos, gemas e runas acesos no escuro; aproveita a pose pronta para soltar as partículas. */
	private static class Brilho extends net.minecraft.client.render.entity.feature.FeatureRenderer<Monstro, Modelo> {
		private final Identifier luz;

		Brilho(MonstroRenderer r, Identifier luz) {
			super(r);
			this.luz = luz;
		}

		@Override
		public void render(MatrixStack p, net.minecraft.client.render.VertexConsumerProvider v, int claridade, Monstro m, float andou, float passo, float delta, float idade, float y, float x) {
			if (m.isInvisible()) return;
			double longe = m.squaredDistanceTo(net.minecraft.client.MinecraftClient.getInstance().gameRenderer.getCamera().getPos());
			if (luz != null && longe < (m.especie.id().equals("tita_eras") ? 128 * 128 : 64 * 64)) {
				Malha b = getContextModel().malha().comoEm(Malha.de("brilho/" + m.especie.id()));
				b.desenhar(p, v.getBuffer(RenderLayer.getEntityCutoutNoCull(luz)), 15728880, getOverlay(m, 0), -1);
				// a sombra de cada lado apagava os olhos: uma segunda camada, só de luz, acende por cima
				if (longe < 40 * 40) b.desenhar(p, v.getBuffer(RenderLayer.getEyes(luz)), 15728880, net.minecraft.client.render.OverlayTexture.DEFAULT_UV, 0xFF6A6A6A);
			}
			vultos(p, v, m, delta);
			Auras.monstro(m, getContextModel().malha(), p);
		}

		/** Cópias transparentes que ficam para trás na investida e no salto. */
		private void vultos(MatrixStack p, net.minecraft.client.render.VertexConsumerProvider v, Monstro m, float delta) {
			int t = m.age - m.especialDesde;
			if (m.especial.isEmpty() || !m.especial.equals("investida") && !m.especial.equals("salto") || t < 10 || t > 34 || m.isDead()) return;
			int cor = Auras.cor(m.especie.id()).cor;
			net.minecraft.util.math.Vec3d aqui = m.getLerpedPos(delta);
			for (int k = 1; k < 5; k++) {
				var antes = m.rastro[k];
				if (antes == null) return;
				var d = (k + 1 < m.rastro.length && m.rastro[k + 1] != null ? m.rastro[k + 1].lerp(antes, delta) : antes).subtract(aqui);
				if (d.lengthSquared() < 0.25) continue;
				MatrixStack q = new MatrixStack();
				q.translate(d.x, d.y, d.z);
				q.peek().getPositionMatrix().mul(p.peek().getPositionMatrix());
				q.peek().getNormalMatrix().set(p.peek().getNormalMatrix());
				getContextModel().malha().desenhar(q, v.getBuffer(RenderLayer.getEntityTranslucentEmissive(getContextModel().foto())), 15728880, net.minecraft.client.render.OverlayTexture.DEFAULT_UV, 120 - k * 22 << 24 | cor);
			}
		}
	}

	/** O chefe derrotado fica de pé e se desfaz, em vez de tombar. */
	@Override
	protected float getLyingAngle(Monstro m) {
		return m.lenta() ? 0 : super.getLyingAngle(m);
	}

	@Override
	public Identifier getTexture(Monstro m) {
		return textura;
	}

	@Override
	protected void scale(Monstro m, MatrixStack p, float delta) {
		float t = especie.escala();
		if (m instanceof com.swordmasters.monstro.Tita) { // volta para o abismo de onde saiu
			if (m.deathTime > 0) p.translate(0, Math.pow(Math.min(1, (m.deathTime + delta) / 60), 2) * 30, 0);
		} else if (m.lenta() && m.deathTime > 0) {
			float f = Math.max(0, (m.deathTime + delta - 40) / 20);
			p.translate(Math.sin(m.deathTime * 2.1) * 0.03, 0, Math.cos(m.deathTime * 2.7) * 0.03);
			t *= Math.max(0.02f, 1 - f * f);
		}
		p.scale(t, t, t);
	}

	static class Modelo extends EntityModel<Monstro> {
		private final Especie especie;
		private final Animacao.Cena cena = new Animacao.Cena();
		private boolean sombra;

		Modelo(Especie e) {
			super(RenderLayer::getEntityCutoutNoCull);
			especie = e;
		}

		private Identifier foto() {
			return SwordMasters.id("textures/entity/" + especie.id() + ".png");
		}

		private Malha malha() {
			return Malha.de("monstro/" + especie.id());
		}

		@Override
		public void setAngles(Monstro m, float andou, float passo, float idade, float cabecaY, float cabecaX) {
			sombra = m.sombra();
			Malha a = malha();
			a.parar();
			cena.tempo = idade / 20;
			// o Java mede o andar em outra escala; assim os pés acompanham o chão
			cena.andou = andou * 0.6662f / (float) Math.toRadians(38.17);
			cena.passo = Math.min(1, passo * 1.4f);
			cena.golpe = handSwingProgress;
			// na primeira pessoa, a montaria abaixa a cabeça para não tapar a vista
			var mc = net.minecraft.client.MinecraftClient.getInstance();
			cena.olharX = m instanceof com.swordmasters.monstro.Montaria && mc.player != null && mc.player.getVehicle() == m && mc.options.getPerspective().isFirstPerson() ? 48 : cabecaX;
			cena.olharY = cabecaY;
			boolean nosso = !(m instanceof com.swordmasters.monstro.Tita) && CorpoMonstro.serve(especie, a);
			boolean pisa = !nosso && !(m instanceof com.swordmasters.monstro.Tita) && CorpoMonstro.anda(a);
			for (String n : especie.animacoes()) if (nosso ? !n.equals("humano_andar") && !n.equals("atacar") : !pisa || !CorpoMonstro.SEM.contains(n)) Animacao.aplicar(n, a, cena);
			if (m instanceof com.swordmasters.monstro.Tita t) {
				Gigante.posar(t, a, idade, especie.escala());
				return;
			}
			float t = (idade - m.especialDesde) / 20;
			boolean antiga = !m.especial.isEmpty() && !m.especial.equals("arma") && !m.especial.equals("nada") && !m.especial.equals("prepara") && t >= 0 && t < (m.especial.equals("tonto") ? 4.1f : m.especial.equals("cura") ? 5.1f : 2.1f);
			if (antiga) {
				cena.tempo = t;
				Animacao.aplicar(m.especial, a, cena);
			}
			if (nosso) CorpoMonstro.posa(m, a, idade, antiga);
			else if (pisa) CorpoMonstro.bicho(m, a, idade, antiga);
			else CorpoMonstro.solto(a, m.isAttacking());
			CorpoMonstro.prepara(m, a, idade, nosso);
		}

		@Override
		public void render(MatrixStack p, VertexConsumer v, int luz, int sobre, int cor) {
			malha().desenhar(p, v, luz, sobre, sombra ? net.minecraft.util.math.ColorHelper.Argb.mixColor(cor, 0xFF4A3A66) : cor);
		}
	}
}
