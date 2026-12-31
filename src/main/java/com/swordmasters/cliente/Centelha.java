package com.swordmasters.cliente;

import com.swordmasters.Po;
import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import net.minecraft.client.particle.BillboardParticle;
import net.minecraft.client.particle.ParticleTextureSheet;
import net.minecraft.client.particle.SpriteBillboardParticle;
import net.minecraft.client.particle.SpriteProvider;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.MathHelper;

/** Todas as partículas do mod; o nome decide como cada uma se mexe. */
final class Centelha extends SpriteBillboardParticle {
	private final SpriteProvider quadros;
	private final String nome;
	private final float base, giro;
	private float yaw, pitch, rola;
	private boolean brilha = true, verso, sorteado;

	static void registrar() {
		Po.TIPOS.forEach((n, t) -> ParticleFactoryRegistry.getInstance().register(t, s -> {
			if (n.equals("solido")) Caco.branco = s;
			return (e, w, x, y, z, vx, vy, vz) -> Caco.tem(n) && (n.equals("trindade") || w.random.nextFloat() < 0.94f) ? new Caco(w, x, y, z, vx, vy, vz, n, e) : new Centelha(w, x, y, z, vx, vy, vz, s, n, e);
		}));
	}

	private Centelha(ClientWorld w, double x, double y, double z, double vx, double vy, double vz, SpriteProvider s, String n, Po e) {
		super(w, x, y, z);
		quadros = s;
		nome = n;
		float t = e.tamanho();
		setColor((e.cor() >> 16 & 255) / 255f, (e.cor() >> 8 & 255) / 255f, (e.cor() & 255) / 255f);
		velocityX = vx + (random.nextDouble() - 0.5) * 0.03;
		velocityY = vy + (random.nextDouble() - 0.5) * 0.02;
		velocityZ = vz + (random.nextDouble() - 0.5) * 0.03;
		velocityMultiplier = 0.94f;
		collidesWithWorld = false;
		float g = 0, tam = 0.1f;
		maxAge = 14 + random.nextInt(12);
		switch (n) {
			case "fogo", "dragao" -> {
				velocityY += 0.035 + random.nextDouble() * 0.03;
				tam = 0.13f;
			}
			case "gelo" -> {
				velocityY -= 0.012;
				velocityMultiplier = 0.97f;
				maxAge += 14;
				g = 5;
			}
			case "raio" -> {
				maxAge = 5 + random.nextInt(5);
				tam = 0.15f;
			}
			case "agua", "sangue" -> {
				gravityStrength = 0.7f;
				velocityY += 0.08;
				collidesWithWorld = true;
				brilha = false;
				tam = 0.09f;
			}
			case "terra" -> {
				gravityStrength = 0.9f;
				velocityY += 0.12;
				collidesWithWorld = true;
				brilha = false;
				g = 12;
			}
			case "vento" -> {
				g = 24;
				velocityY += 0.02;
				tam = 0.14f;
			}
			case "veneno" -> {
				velocityY += 0.025;
				tam = 0.09f;
			}
			case "luz", "astral", "supremo" -> {
				tam = 0.2f;
				g = n.equals("luz") ? 0 : 4;
				velocityY += 0.01;
				maxAge += 8;
			}
			case "sombra", "fumaca" -> {
				tam = 0.14f;
				g = 2;
				velocityY += 0.02;
				brilha = false;
				maxAge += 10;
			}
			case "vazio" -> {
				tam = 0.13f;
				g = -9;
			}
			case "wither" -> {
				velocityY += 0.035;
				maxAge += 6;
			}
			case "caos" -> g = 7;
			case "trindade" -> {
				tam = 0.14f;
				g = 30;
			}
			case "runa" -> {
				tam = 0.17f;
				velocityY += 0.022;
				velocityX *= 0.3;
				velocityZ *= 0.3;
				maxAge = 26 + random.nextInt(16);
				sorteado = true;
			}
			case "brasa" -> {
				tam = 0.06f;
				velocityY += 0.03;
				velocityMultiplier = 0.98f;
				maxAge = 26 + random.nextInt(24);
			}
			case "esporo" -> {
				tam = 0.06f;
				velocityMultiplier = 0.98f;
				maxAge = 40 + random.nextInt(30);
			}
			case "pena", "petala" -> {
				tam = n.equals("pena") ? 0.13f : 0.08f;
				gravityStrength = 0.03f;
				velocityMultiplier = 0.96f;
				collidesWithWorld = true;
				maxAge = 50 + random.nextInt(30);
				g = 3;
				brilha = false;
			}
			case "corte" -> {
				tam = 1;
				maxAge = 6;
				velocityX = velocityY = velocityZ = 0;
				yaw = (float) Math.toRadians(vx);
				pitch = (float) Math.toRadians(vy);
				rola = (float) Math.toRadians(vz);
			}
			case "onda" -> {
				tam = 1;
				maxAge = 12;
				velocityX = velocityY = velocityZ = 0;
			}
			default -> maxAge = 8 + random.nextInt(8);
		}
		giro = g * (random.nextBoolean() ? 1 : -1) * (float) (Math.PI / 180);
		if (g != 0 && !n.equals("vento")) angle = prevAngle = random.nextFloat() * 6.28f;
		if (!deitada() && !sorteado) tam *= 1.35f; // o desenho de 16x16 tem folga em volta
		base = scale = tam * t * (deitada() ? 1 : 0.8f + random.nextFloat() * 0.45f);
		if (sorteado) setSprite(s);
		else setSpriteForAge(s);
	}

	private boolean deitada() {
		return nome.equals("corte") || nome.equals("onda");
	}

	@Override
	public void tick() {
		super.tick();
		if (!sorteado) setSpriteForAge(quadros);
		prevAngle = angle;
		if (!onGround) angle += giro;
		switch (nome) {
			case "raio" -> { // salta de lugar, como descarga
				if (age % 2 == 0) setPos(x + (random.nextDouble() - 0.5) * 0.16, y + (random.nextDouble() - 0.5) * 0.16, z + (random.nextDouble() - 0.5) * 0.16);
			}
			case "brasa", "esporo" -> {
				velocityX += Math.sin((age + base * 900) * 0.23) * 0.0025;
				velocityZ += Math.cos((age + base * 700) * 0.19) * 0.0025;
			}
			case "pena", "petala" -> {
				if (!onGround) velocityX += Math.sin(age * 0.2 + base * 500) * 0.004;
			}
			case "vento" -> {
				double a = age * 0.6;
				velocityX += Math.cos(a) * 0.01;
				velocityZ += Math.sin(a) * 0.01;
			}
			default -> {
			}
		}
		float f = (float) age / maxAge;
		if (f > 0.7f) alpha = Math.max(0, 1 - (f - 0.7f) / 0.3f);
	}

	@Override
	public float getSize(float delta) {
		float f = MathHelper.clamp((age + delta) / maxAge, 0, 1);
		return switch (nome) {
			case "onda" -> base * (0.15f + 0.85f * (1 - (1 - f) * (1 - f)));
			case "corte" -> base * (0.85f + 0.2f * f);
			case "fumaca", "sombra" -> base * (0.7f + f * 0.9f);
			case "vazio" -> base * (1.25f - f);
			case "luz", "astral" -> base * (0.65f + 0.45f * MathHelper.abs(MathHelper.sin((age + delta) * 0.7f)));
			default -> base * MathHelper.clamp(Math.min(f * 6 + 0.4f, (1 - f) * 2.2f + 0.2f), 0, 1);
		};
	}

	@Override
	public BillboardParticle.Rotator getRotator() {
		if (!deitada()) return super.getRotator();
		return (q, c, d) -> {
			q.rotationYXZ((float) Math.PI - yaw, -pitch, rola).rotateX((float) -Math.PI / 2);
			if (verso) q.rotateY((float) Math.PI);
		};
	}

	/** As deitadas são desenhadas dos dois lados. */
	@Override
	public void buildGeometry(VertexConsumer v, Camera c, float d) {
		if (!deitada()) {
			// colada na câmera ela taparia a tela: some de perto e aparece aos poucos
			double longe = c.getPos().distanceTo(new net.minecraft.util.math.Vec3d(x, y, z));
			if (longe < 1.4) return;
			float antes = alpha;
			if (longe < 3.2) alpha *= (float) ((longe - 1.4) / 1.8);
			super.buildGeometry(v, c, d);
			alpha = antes;
			return;
		}
		super.buildGeometry(v, c, d);
		verso = true;
		super.buildGeometry(v, c, d);
		verso = false;
	}

	@Override
	protected int getBrightness(float d) {
		return brilha ? 15728880 : super.getBrightness(d);
	}

	@Override
	public ParticleTextureSheet getType() {
		return ParticleTextureSheet.PARTICLE_SHEET_TRANSLUCENT;
	}
}
