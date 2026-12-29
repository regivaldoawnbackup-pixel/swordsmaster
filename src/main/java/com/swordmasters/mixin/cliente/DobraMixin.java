package com.swordmasters.mixin.cliente;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.swordmasters.cliente.Dobravel;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.util.math.MatrixStack;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;
import java.util.Map;

/** Joelhos e cotovelos: a caixa da perna ou do braço é cortada em volta da junta e a parte de baixo gira, com a pele e a armadura junto. */
@Mixin(ModelPart.class)
public abstract class DobraMixin implements Dobravel {
	@Unique
	private static final float[] CORTES = {-1.2f, -0.4f, 0.4f, 1.2f};
	@Shadow
	@Final
	private List<ModelPart.Cuboid> cuboids;
	@Shadow
	@Final
	private Map<String, ModelPart> children;
	@Shadow
	public boolean visible;
	@Shadow
	public boolean hidden;
	@Unique
	private float swordmasters$angulo, swordmasters$onde;

	@Override
	public void swordmasters$dobrar(float angulo, float junta) {
		swordmasters$angulo = angulo;
		swordmasters$onde = junta;
	}

	@Override
	public float swordmasters$dobra() {
		return swordmasters$angulo;
	}

	@Override
	public float swordmasters$junta() {
		return swordmasters$onde;
	}

	@Inject(method = "copyTransform", at = @At("TAIL"))
	private void swordmasters$copia(ModelPart de, CallbackInfo c) {
		swordmasters$dobrar(Dobravel.dobra(de), Dobravel.junta(de));
	}

	/** Embrulha o método inteiro, para valer também com mods que trocam o desenho das peças (Sodium). */
	@WrapMethod(method = "render(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumer;III)V")
	private void swordmasters$desenha(MatrixStack p, VertexConsumer v, int luz, int sobre, int cor, Operation<Void> original) {
		if (Math.abs(swordmasters$angulo) < 0.01f) {
			original.call(p, v, luz, sobre, cor);
			return;
		}
		if (!visible || cuboids.isEmpty() && children.isEmpty()) return;
		p.push();
		((ModelPart) (Object) this).rotate(p);
		if (!hidden) swordmasters$dobrado(p.peek(), v, luz, sobre, cor);
		for (ModelPart f : children.values()) f.render(p, v, luz, sobre, cor);
		p.pop();
	}

	@Unique
	private void swordmasters$dobrado(MatrixStack.Entry m, VertexConsumer v, int luz, int sobre, int cor) {
		Vector3f n = new Vector3f(), q = new Vector3f();
		for (ModelPart.Cuboid b : cuboids) for (ModelPart.Quad f : b.sides) {
			ModelPart.Vertex[] p = f.vertices;
			boolean deitado = Math.abs(p[0].pos.y - p[1].pos.y) < 1e-3f; // a borda 0-1 fica na mesma altura
			ModelPart.Vertex a = p[0], d = deitado ? p[3] : p[1], b1 = deitado ? p[1] : p[3], d1 = p[2];
			float y0 = a.pos.y, y1 = d.pos.y, antes = 0;
			if (Math.abs(y1 - y0) < 1e-3f) { // tampa: gira inteira
				float g = swordmasters$em(y0);
				n.set(f.direction).rotateX(g);
				m.transformNormal(n, n);
				for (ModelPart.Vertex x : p) swordmasters$ponto(m, v, x, x, 0, luz, sobre, cor, n, q);
				continue;
			}
			for (int i = 0; i <= CORTES.length; i++) {
				float corte = i == CORTES.length ? 1 : (swordmasters$onde + CORTES[y1 > y0 ? i : CORTES.length - 1 - i] - y0) / (y1 - y0);
				if (corte <= antes + 1e-3f) continue;
				corte = Math.min(1, corte);
				n.set(f.direction).rotateX(swordmasters$em(y0 + (y1 - y0) * (antes + corte) / 2));
				m.transformNormal(n, n);
				swordmasters$ponto(m, v, a, d, antes, luz, sobre, cor, n, q);
				if (deitado) {
					swordmasters$ponto(m, v, b1, d1, antes, luz, sobre, cor, n, q);
					swordmasters$ponto(m, v, b1, d1, corte, luz, sobre, cor, n, q);
					swordmasters$ponto(m, v, a, d, corte, luz, sobre, cor, n, q);
				} else {
					swordmasters$ponto(m, v, a, d, corte, luz, sobre, cor, n, q);
					swordmasters$ponto(m, v, b1, d1, corte, luz, sobre, cor, n, q);
					swordmasters$ponto(m, v, b1, d1, antes, luz, sobre, cor, n, q);
				}
				antes = corte;
				if (corte >= 1) break;
			}
		}
	}

	@Unique
	private float swordmasters$em(float y) {
		return com.swordmasters.cliente.Corpo.dobraEm(y, swordmasters$onde, swordmasters$angulo);
	}

	@Unique
	private void swordmasters$ponto(MatrixStack.Entry m, VertexConsumer v, ModelPart.Vertex a, ModelPart.Vertex b, float k, int luz, int sobre, int cor, Vector3f n, Vector3f q) {
		float x = a.pos.x + (b.pos.x - a.pos.x) * k, y = a.pos.y + (b.pos.y - a.pos.y) * k, z = a.pos.z + (b.pos.z - a.pos.z) * k, g = swordmasters$em(y), s = (float) Math.sin(g), c = (float) Math.cos(g), h = y - swordmasters$onde;
		m.getPositionMatrix().transformPosition(q.set(x / 16, (swordmasters$onde + h * c - z * s) / 16, (h * s + z * c) / 16));
		v.vertex(q.x, q.y, q.z, cor, a.u + (b.u - a.u) * k, a.v + (b.v - a.v) * k, sobre, luz, n.x, n.y, n.z);
	}
}
