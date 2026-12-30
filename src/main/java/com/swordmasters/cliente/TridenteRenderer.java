package com.swordmasters.cliente;

import com.swordmasters.lendario.TridenteLancado;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.screen.PlayerScreenHandler;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;

final class TridenteRenderer extends EntityRenderer<TridenteLancado> {
	TridenteRenderer(EntityRendererFactory.Context c) {
		super(c);
	}

	@Override
	public void render(TridenteLancado t, float yaw, float delta, MatrixStack p, VertexConsumerProvider v, int luz) {
		p.push();
		p.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(MathHelper.lerp(delta, t.prevYaw, t.getYaw()) - 90));
		if (t.machado()) p.multiply(RotationAxis.POSITIVE_X.rotationDegrees(t.parado() ? 12 : 34)); // deitado de leve, para a lua aparecer para quem lançou
		if (t.machado()) p.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(t.parado() ? 40 : -(t.age + delta) * 44)); // o corte vai na frente do giro; parado, fica cravado com o cabo para baixo
		else p.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(MathHelper.lerp(delta, t.prevPitch, t.getPitch()) - 45));
		p.scale(1.2f, 1.2f, 1.2f);
		double peso = !t.machado() ? 0.5 : t.parado() ? 0.9 : 0.74; // gira em volta da cabeça, que é onde está o peso
		p.translate(-peso, -peso, -0.5);
		Arma3D.solta(t.item(), p, v, luz, OverlayTexture.DEFAULT_UV);
		p.pop();
		super.render(t, yaw, delta, p, v, luz);
	}

	@Override
	public Identifier getTexture(TridenteLancado t) {
		return PlayerScreenHandler.BLOCK_ATLAS_TEXTURE;
	}
}
