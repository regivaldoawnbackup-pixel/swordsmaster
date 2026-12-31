package com.swordmasters.cliente;

import com.swordmasters.Atordoar;
import com.swordmasters.Movimento;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

import java.util.HashMap;
import java.util.Map;

/** Correndo e agachando, desliza; no ar, quem é ágil pula de novo; segurando o pulo contra uma parede, sobe na beirada. */
public final class MovimentoCliente {
	private record Feito(int tipo, int desde) {}

	private static final Map<Integer, Feito> QUEM = new HashMap<>();
	private static final float SOBE = 9;
	private static int desliza, espera, correu, noAr, subindo;
	private static boolean agachava, pulava, gastou;
	private static double ate;
	private static Vec3d para = Vec3d.ZERO;

	private MovimentoCliente() {}

	static void limpar() {
		QUEM.clear();
		desliza = espera = correu = noAr = subindo = 0;
		agachava = pulava = gastou = false;
	}

	static void moveu(Movimento.Moveu m) {
		var w = MinecraftClient.getInstance().world;
		Entity e = w == null ? null : w.getEntityById(m.quem());
		if (e != null) mostra(e, m.tipo(), m.giro());
	}

	private static void mostra(Entity e, int tipo, float giro) {
		if (tipo == Movimento.PULA) RolamentoCliente.cambalhota(e, giro);
		else QUEM.put(e.getId(), new Feito(tipo, e.age));
	}

	/** Para as fotos e os testes: a pose, sem o empurrão. */
	public static void pose(Entity e, int tipo, float giro) {
		mostra(e, tipo, giro);
	}

	private static float quanto(Entity e, float delta, int tipo, float dura, float entra, float sai) {
		Feito f = QUEM.get(e.getId());
		if (f == null || f.tipo != tipo) return 0;
		float t = e.age - f.desde + delta;
		if (t < 0 || t >= dura) {
			QUEM.remove(e.getId());
			return 0;
		}
		float x = Math.min(1, Math.min(t / entra, (dura - t) / sai));
		return x * x * (3 - 2 * x);
	}

	/** De 0 a 1: o corpo deitado para trás, com um pé na frente. */
	static float desliza(Entity e, float delta) {
		return quanto(e, delta, Movimento.DESLIZA, Movimento.DURA + 3, 3, 5);
	}

	/** De 0 a 1: as mãos na beirada. */
	static float agarra(Entity e, float delta) {
		return quanto(e, delta, Movimento.SOBE, SOBE, 2, 4);
	}

	private static boolean livre(ClientPlayerEntity p) {
		return !Estado.ficha.semMovimento && p.isAlive() && !p.isSpectator() && !p.hasVehicle() && !p.isTouchingWater() && !p.isInLava() && !p.isFallFlying() && !p.isClimbing() && !p.getAbilities().flying && !Atordoar.tonto(p) && !RolamentoCliente.rola(p);
	}

	private static double rumo(ClientPlayerEntity p) {
		float f = p.input.movementForward, s = p.input.movementSideways;
		return Math.toRadians(p.getYaw()) - (f == 0 && s == 0 ? 0 : Math.atan2(s, f));
	}

	private static void pedir(ClientPlayerEntity p, int tipo, double giro) {
		int g = Math.floorMod((int) Math.round(Math.toDegrees(giro)), 360);
		mostra(p, tipo, g);
		SwordMastersCliente.pedir("mover", tipo, g);
	}

	static void passo(MinecraftClient mc) {
		ClientPlayerEntity p = mc.player;
		if (p == null) return;
		boolean agacha = mc.options.sneakKey.isPressed() && mc.currentScreen == null, pula = mc.options.jumpKey.isPressed() && mc.currentScreen == null, solo = p.isOnGround();
		if (espera > 0) espera--;
		correu = p.isSprinting() ? 4 : Math.max(0, correu - 1);
		noAr = solo ? 0 : noAr + 1;
		if (solo || p.isClimbing() || p.isTouchingWater()) gastou = false;
		if (!livre(p)) desliza = subindo = 0;
		else {
			if (agacha && !agachava && solo && correu > 0 && espera == 0 && p.getVelocity().horizontalLengthSquared() > 0.012) {
				double g = rumo(p);
				para = new Vec3d(-Math.sin(g), 0, Math.cos(g));
				desliza = Movimento.DURA;
				espera = 24;
				pedir(p, Movimento.DESLIZA, g);
			}
			if (desliza > 0) {
				desliza--;
				if (p.horizontalCollision || !solo && noAr > 6 || !agacha && desliza < 7) desliza = 0;
				else {
					double v = 0.20 + 0.36 * desliza / Movimento.DURA;
					p.setVelocity(para.x * v, p.getVelocity().y, para.z * v);
				}
			}
			if (subindo > 0) subir(p);
			else if (pula && !solo && noAr > 3 && p.horizontalCollision && p.input.movementForward > 0 && p.getVelocity().y < 0.12) beirada(p);
			if (subindo == 0 && pula && !pulava && !solo && noAr > 3 && !gastou && !p.getAbilities().allowFlying && Movimento.agil(Estado.ficha)) {
				gastou = true;
				double g = rumo(p);
				boolean anda = p.input.movementForward != 0 || p.input.movementSideways != 0;
				Vec3d v = p.getVelocity();
				p.setVelocity(v.x * 0.7 + (anda ? -Math.sin(g) * 0.16 : 0), 0.50, v.z * 0.7 + (anda ? Math.cos(g) * 0.16 : 0));
				p.fallDistance = 0;
				pedir(p, Movimento.PULA, g);
			}
		}
		agachava = agacha;
		pulava = pula;
	}

	/** Procura o alto da parede à frente: dois blocos para todos, três para quem é ágil, e com lugar para ficar de pé. */
	private static void beirada(ClientPlayerEntity p) {
		Vec3d d = Vec3d.of(p.getHorizontalFacing().getVector());
		double alcance = Movimento.agil(Estado.ficha) ? 2.0 : 1.15;
		BlockPos q = BlockPos.ofFloored(p.getX() + d.x * 0.75, p.getY(), p.getZ() + d.z * 0.75);
		for (int i = 0; i < 3; i++) {
			BlockPos b = q.up(i);
			var forma = p.getWorld().getBlockState(b).getCollisionShape(p.getWorld(), b);
			if (forma.isEmpty()) continue;
			double alto = b.getY() + forma.getMax(net.minecraft.util.math.Direction.Axis.Y), sobra = alto - p.getY();
			if (sobra < 0.35 || sobra > alcance) continue;
			Box corpo = p.getDimensions(net.minecraft.entity.EntityPose.STANDING).getBoxAt(p.getX() + d.x * 0.6, alto + 0.01, p.getZ() + d.z * 0.6);
			if (!p.getWorld().isSpaceEmpty(p, corpo) || !p.getWorld().isSpaceEmpty(p, p.getBoundingBox().offset(0, sobra, 0))) continue;
			ate = alto;
			para = d;
			subindo = 12;
			pedir(p, Movimento.SOBE, Math.toRadians(p.getYaw()));
			return;
		}
	}

	private static void subir(ClientPlayerEntity p) {
		subindo--;
		double falta = ate - p.getY();
		p.fallDistance = 0;
		if (falta > 0.02) p.setVelocity(para.x * 0.05, MathHelper.clamp(falta * 0.45 + 0.09, 0.12, 0.34), para.z * 0.05);
		else {
			p.setVelocity(para.x * 0.22, 0.06, para.z * 0.22);
			subindo = Math.min(subindo, 2);
		}
	}
}
