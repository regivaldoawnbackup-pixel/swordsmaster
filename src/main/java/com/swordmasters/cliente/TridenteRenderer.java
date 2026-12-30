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
		if (t.machado()) p.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(t.parado() ? -100 : -(t.age + delta) * 44)); // gira no ar; parado, fica cravado de lado
		else p.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(MathHelper.lerp(delta, t.prevPitch, t.getPitch()) - 45));
		p.scale(1.2f, 1.2f, 1.2f);
		p.translate(-0.5, -0.5, -0.5);
		Arma3D.solta(t.item(), p, v, luz, OverlayTexture.DEFAULT_UV);
		p.pop();
		super.render(t, yaw, delta, p, v, luz);
	}

	@Override
	public Identifier getTexture(TridenteLancado t) {
		return PlayerScreenHandler.BLOCK_ATLAS_TEXTURE;
	}
}
