package com.swordmasters.cliente;

import com.swordmasters.Elemento;
import com.swordmasters.SwordMasters;
import com.swordmasters.Util;
import com.swordmasters.classe.Orbe;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;

import java.util.HashMap;
import java.util.Map;

/** A roda de lâminas nas costas de quem carrega o orbe (asas, quando ele voa) e o voo delas até o inimigo. */
final class OrbeCliente {
	private static final double RAIO = 0.8, COSTAS = 0.6, ALTURA = 1.15;

	private static final class Voo {
		final int alvo;
		final float saiu;
		Vec3d fim;

		Voo(int alvo, float saiu) {
			this.alvo = alvo;
			this.saiu = saiu;
		}
	}

	/** Dono -> número da lâmina -> voo. */
	private static final Map<Integer, Map<Integer, Voo>> VOOS = new HashMap<>();
	private static long pediu;

	private static final class Asas {
		int nivel;
		boolean voando;
		long visto;
		/** 0 = roda, 1 = asas abertas. */
		float aberta;
	}

	private static final Map<Integer, Asas> ASAS = new HashMap<>();

	static void asas(Orbe.Asas o) {
		MinecraftClient mc = MinecraftClient.getInstance();
		if (mc.world == null) return;
		Asas a = ASAS.computeIfAbsent(o.quem(), k -> new Asas());
		a.nivel = o.nivel();
		a.voando = o.voando();
		a.visto = mc.world.getTime();
	}

	/** O orbe deste jogador, ou null: o dele mesmo sai do inventário, o dos outros vem do servidor. */
	private static Asas de(PlayerEntity e, long agora) {
		if (e == MinecraftClient.getInstance().player) {
			int n = Orbe.guardado(e);
			if (n == 0) return null;
			Asas a = ASAS.computeIfAbsent(e.getId(), k -> new Asas());
			a.nivel = n;
			a.voando = e.getAbilities().flying;
			return a;
		}
		Asas a = ASAS.get(e.getId());
		return a == null || Math.abs(agora - a.visto) > 30 ? null : a;
	}

	private OrbeCliente() {}

	static void novo(Orbe.Voo v) {
		MinecraftClient mc = MinecraftClient.getInstance();
		if (mc.world == null) return;
		var l = VOOS.computeIfAbsent(v.quem(), k -> new HashMap<>());
		for (int i = 0; i < v.alvos().length; i++) l.put(v.primeira() + i, new Voo(v.alvos()[i], mc.world.getTime() + i * Orbe.PASSO));
	}

	static void limpar() {
		VOOS.clear();
		ASAS.clear();
	}

	/** O botão de atacar com o orbe na mão manda as lâminas; o servidor confere o alvo e a espera. */
	static void atacar(PlayerEntity p) {
		long t = p.getWorld().getTime();
		if (Orbe.naMao(p) == null || t - pediu < 4 && t >= pediu) return;
		pediu = t;
		SwordMastersCliente.pedir("laminas", 0, 0);
	}

	/** Onde a lâmina k fica na roda, em relação aos pés do dono. */
	private static Vec3d lugar(float corpo, double giro) {
		double x = -Math.sin(giro) * RAIO, y = ALTURA + Math.cos(giro) * RAIO, z = -COSTAS, a = Math.toRadians(corpo);
		return new Vec3d(x * Math.cos(a) - z * Math.sin(a), y, x * Math.sin(a) + z * Math.cos(a));
	}

	/** Lugar da lâmina k aberta em asa: metade para cada lado, batendo devagar. A que sobra fica em pé no meio. */
	private static double asa(int k, int n, float t) {
		if (n % 2 == 1 && k == n - 1) return 0;
		return Math.toRadians((k % 2 == 0 ? 1 : -1) * (42 + k / 2 * 34 + Math.sin(t * 0.22 - k / 2 * 0.5) * 11));
	}

	static void desenhar(WorldRenderContext c) {
		MinecraftClient mc = MinecraftClient.getInstance();
		MatrixStack p = c.matrixStack();
		if (p == null || c.consumers() == null || mc.world == null) return;
		Vec3d cam = c.camera().getPos();
		float delta = c.tickCounter().getTickDelta(false), agora = mc.world.getTime() + delta;
		for (PlayerEntity e : mc.world.getPlayers()) {
			Asas orbe = de(e, mc.world.getTime());
			var voos = VOOS.getOrDefault(e.getId(), Map.of());
			if (orbe == null || e.isInvisible() || e.isSpectator()) {
				VOOS.remove(e.getId());
				ASAS.remove(e.getId());
				continue;
			}
			float quadro = c.tickCounter().getLastFrameDuration();
			orbe.aberta = MathHelper.clamp(orbe.aberta + (orbe.voando ? quadro : -quadro) / 8, 0, 1);
			float aberta = orbe.aberta * orbe.aberta * (3 - 2 * orbe.aberta);
			int n = Orbe.quantas(orbe.nivel);
			float corpo = MathHelper.lerpAngleDegrees(delta, e.prevBodyYaw, e.bodyYaw), t = e.age + delta;
			Vec3d pes = e.getLerpedPos(delta);
			if (e.isInSneakingPose()) pes = pes.add(0, -0.2, 0);
			String nome = "lamina_orbe_" + orbe.nivel;
			var v = c.consumers().getBuffer(RenderLayer.getEntityCutoutNoCull(SwordMasters.id("textures/arma/" + nome + ".png")));
			for (int k = 0; k < n; k++) {
				double giro = Math.toRadians(MathHelper.wrapDegrees(t * 7 + k * 360f / n));
				if (aberta > 0) giro = Math.toRadians(MathHelper.lerpAngleDegrees(aberta, (float) Math.toDegrees(giro), (float) Math.toDegrees(asa(k, n, t))));
				Vec3d casa = pes.add(lugar(corpo, giro)), q = casa;
				Voo o = voos.get(k);
				float passou = o == null ? -1 : agora - o.saiu;
				if (o != null && (passou > Orbe.IDA + Orbe.VOLTA || passou < -60)) {
					voos.remove(k);
					o = null;
				}
				Vec3d dir = null;
				if (o != null && passou >= 0) {
					Entity a = mc.world.getEntityById(o.alvo);
					if (a != null) o.fim = a.getLerpedPos(delta).add(0, a.getHeight() * 0.55, 0);
					if (o.fim != null) {
						boolean ida = passou < Orbe.IDA;
						double f = ida ? passou / Orbe.IDA : 1 - (passou - Orbe.IDA) / Orbe.VOLTA;
						f = f * f * (3 - 2 * f);
						// sai da roda por cima do ombro e desce no alvo
						double alto = Math.sin(f * Math.PI) * 0.9;
						q = casa.lerp(o.fim, f).add(0, alto, 0);
						dir = o.fim.subtract(casa);
						if (dir.lengthSquared() < 0.01) dir = null;
						else if (mc.world.random.nextFloat() < 0.4f) {
							var po = Util.po(Elemento.VAZIO, 0.8f);
							mc.world.addParticle(po, q.x, q.y, q.z, 0, 0, 0);
						}
					}
				}
				p.push();
				p.translate(q.x - cam.x, q.y - cam.y, q.z - cam.z);
				if (dir == null) {
					p.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-corpo));
					p.multiply(RotationAxis.POSITIVE_Z.rotation((float) giro));
				} else {
					dir = dir.normalize();
					p.multiply(RotationAxis.POSITIVE_Y.rotation((float) Math.atan2(dir.x, dir.z)));
					p.multiply(RotationAxis.POSITIVE_X.rotation((float) Math.acos(MathHelper.clamp(dir.y, -1, 1))));
					p.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(agora * 40));
				}
				for (Malha.Osso b : Malha.de("arma/" + nome).ossos) Malha.desenhar(b, p.peek(), v, LightmapTextureManager.MAX_LIGHT_COORDINATE, OverlayTexture.DEFAULT_UV, -1);
				p.pop();
			}
		}
	}
}
