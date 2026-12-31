package com.swordmasters.cliente;

import com.swordmasters.Atordoar;
import com.swordmasters.Rolamento;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import org.joml.Vector3f;

import java.util.HashMap;
import java.util.Map;

/** O lado de quem joga: sai rolando na hora, sem esperar o servidor, e desenha a cambalhota de todos. */
public final class RolamentoCliente {
	private record Giro(float giro, int desde) {}

	private static final Map<Integer, Giro> QUEM = new HashMap<>();
	private static int cargas = 2, falta, total = 64, anda, brilho;
	private static Vec3d para = Vec3d.ZERO;

	private RolamentoCliente() {}

	static void limpar() {
		QUEM.clear();
		cargas = 2;
		falta = anda = brilho = 0;
	}

	static void folego(Rolamento.Folego f) {
		cargas = f.cargas();
		falta = f.falta();
		total = Math.max(1, f.total());
		if (f.perfeito()) brilho = 14;
	}

	static void rolou(Rolamento.Rolou r) {
		var w = MinecraftClient.getInstance().world;
		Entity e = w == null ? null : w.getEntityById(r.quem());
		if (e != null) QUEM.put(r.quem(), new Giro(r.giro(), e.age));
	}

	/** A mesma volta, no ar: o pulo duplo. */
	static void cambalhota(Entity e, float giro) {
		QUEM.put(e.getId(), new Giro(giro, e.age));
	}

	static void passo(MinecraftClient mc) {
		if (falta > 0) falta--;
		if (brilho > 0) brilho--;
		ClientPlayerEntity p = mc.player;
		boolean pediu = false;
		while (SwordMastersCliente.ROLAR.wasPressed()) pediu = true;
		if (p == null) return;
		if (anda > 0) {
			anda--;
			Vec3d v = p.getVelocity();
			p.setVelocity(para.x, anda == 0 ? v.y : Math.min(v.y, 0.12), para.z);
			if (anda == 0) p.setVelocity(para.x * 0.4, v.y, para.z * 0.4);
		}
		if (pediu) rolar(p);
	}

	public static void rolar(ClientPlayerEntity p) {
		if (cargas < 1 || anda > 0 || p.isSpectator() || p.hasVehicle() || p.isTouchingWater() || p.getAbilities().flying || p.isFallFlying() || Atordoar.tonto(p) || !p.isOnGround() && p.fallDistance > 1.5f) return;
		float f = p.input.movementForward, s = p.input.movementSideways;
		if (f == 0 && s == 0) f = -1; // parado, recua
		double g = Math.toRadians(p.getYaw()) - Math.atan2(s, f);
		para = new Vec3d(-Math.sin(g), 0, Math.cos(g)).multiply(0.66);
		anda = 6;
		cargas--;
		p.setVelocity(para.x, 0.08, para.z);
		p.stopUsingItem();
		SwordMastersCliente.pedir("rolar", Math.floorMod((int) Math.round(Math.toDegrees(g)), 360), 0);
	}

	/** De 0 a 1 enquanto rola; -1 fora disso. */
	private static float quanto(Entity e, float delta) {
		Giro g = QUEM.get(e.getId());
		if (g == null) return -1;
		float t = (e.age - g.desde + delta) / Rolamento.DURA;
		if (t >= 0 && t < 1) return t;
		QUEM.remove(e.getId());
		return -1;
	}

	static boolean rola(Entity e) {
		return quanto(e, 0) >= 0;
	}

	/** Chamado depois de o corpo do jogador já estar virado para o lado dele. */
	public static void girar(Entity e, MatrixStack p, float corpo, float delta) {
		float t = quanto(e, delta);
		if (t < 0) return;
		double g = Math.toRadians(QUEM.get(e.getId()).giro);
		// eixo deitado, atravessado em relação ao caminho, no referencial do corpo
		Vector3f eixo = new Vector3f((float) Math.cos(g), 0, (float) Math.sin(g)).rotateY((float) -Math.toRadians(180 - corpo));
		float k = t < 0.5f ? 2 * t * t : 1 - 2 * (1 - t) * (1 - t), baixa = MathHelper.sin(t * MathHelper.PI) * 0.35f;
		p.translate(0, 0.9f - baixa, 0);
		p.multiply(RotationAxis.of(eixo).rotationDegrees(360 * k));
		p.translate(0, -0.9f, 0);
	}

	/** Na primeira pessoa, só uma mergulhada leve. */
	public static float mergulho(Entity e, float delta) {
		float t = quanto(e, delta);
		return t < 0 ? 0 : MathHelper.sin(t * MathHelper.PI);
	}

	/** Dois tracinhos embaixo da mira enquanto o fôlego não volta. */
	static void desenhar(DrawContext c, int w, int h) {
		int max = 2 + (int) Estado.ficha.bonus("rolos");
		if (brilho > 0) {
			float k = brilho / 14f;
			new Desenho(c).centro(net.minecraft.text.Text.translatable("swordmasters.esquiva_perfeita"), w / 2f, h / 2f + 22 - (1 - k) * 6, 1, Desenho.alfa(0xFF9FF0FF, Math.min(1, k * 2)));
		}
		if (cargas >= max) return;
		int x = w / 2 - max * 5, y = h / 2 + 12;
		for (int i = 0; i < max; i++) {
			c.fill(x + i * 10, y, x + i * 10 + 9, y + 3, 0x90000000);
			float cheio = i < cargas ? 1 : i == cargas ? 1 - (float) falta / total : 0;
			c.fill(x + i * 10 + 1, y + 1, x + i * 10 + 1 + Math.round(7 * cheio), y + 2, i < cargas ? 0xFF9FF0FF : 0xFF5A8A9A);
		}
	}
}
