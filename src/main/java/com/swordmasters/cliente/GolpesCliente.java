package com.swordmasters.cliente;

import com.swordmasters.Elemento;
import com.swordmasters.Po;
import com.swordmasters.SwordMasters;
import com.swordmasters.monstro.Monstro;
import com.swordmasters.rede.Golpes.Golpe;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.random.Random;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Desenha os ataques de chefes e monstros: o aviso no chão, o golpe e o que sobra dele. */
public final class GolpesCliente {
	private static final int CLARO = 15728880;
	private static final Map<String, Identifier> TEXTURAS = new HashMap<>();
	private static final List<Vivo> VIVOS = new ArrayList<>();
	private static int tick;
	private static float tremor, tremorAntes;

	private static final class Vivo {
		final Golpe g;
		final int de = tick, cor, semente, lado;
		float[] alturas;
		/** Quantos golpes desta linha já soltaram as partículas. */
		int bateu;

		Vivo(Golpe g) {
			this.g = g;
			cor = claro(g.elemento());
			double d = g.d().horizontalLength(), r = g.raio();
			lado = MathHelper.clamp(MathHelper.ceil(switch (g.tipo()) {
				case "linha" -> d * g.quem() + r * 2;
				case "trilha" -> d + r;
				case "feixes", "raio", "corrente", "portal", "carga", "corte", "tonto", "vulto", "marcado" -> 6;
				case "abrigo" -> r + 2;
				default -> r * 1.6 + 2;
			}) + 2, 3, 42);
			semente = Math.floorMod(tick * 31 + (int) (g.pos().x * 7 + g.pos().z * 13), 9973); // pequena: ela entra em senos
		}

		float idade(float delta) {
			return tick - de + delta;
		}

		int fim() {
			return switch (g.tipo()) {
				case "linha" -> g.espera() + g.dura() * g.quem() + 14;
				case "terremoto" -> g.espera() + g.dura() + 10;
				default -> g.espera() + g.dura() + (g.tipo().equals("zona") && g.forma().equals("rachadura") ? 16 : 2);
			};
		}
	}

	private GolpesCliente() {}

	// ---------- cor, tempo e textura ----------
	/** A cor do elemento, clareada para aparecer no escuro. */
	private static int claro(Elemento e) {
		int c = 0;
		for (int s = 16; s >= 0; s -= 8) {
			int v = e.cor >> s & 255;
			c |= (v + (255 - v) * 3 / 10) << s;
		}
		return c;
	}

	private static int misto(int cor, float branco) {
		int c = 0;
		for (int s = 16; s >= 0; s -= 8) {
			int v = cor >> s & 255;
			c |= (int) (v + (255 - v) * branco) << s;
		}
		return c;
	}

	private static Identifier tex(String n) {
		return TEXTURAS.computeIfAbsent(n, k -> SwordMasters.id("textures/golpe/" + k + ".png"));
	}

	// ---------- a textura do elemento ----------
	/** O que cada elemento tem com desenho próprio, e em quantos quadros. */
	private static final Map<String, Integer> PROPRIAS = Map.of("feixe", 4, "rasgo", 4, "cupula", 4, "miolo", 1, "rachadura", 1);
	private static final Map<Identifier, String> NOMES = new HashMap<>();
	private static boolean vestiu;

	/** Quando a tinta é a cor do elemento, entra o desenho dele, já colorido; para as outras cores, o desenho neutro tingido. */
	private static Identifier veste(Identifier t, int cor) {
		vestiu = false;
		if (vivo == null) return t;
		String n = NOMES.computeIfAbsent(t, k -> k.getPath().substring(k.getPath().lastIndexOf('/') + 1).replace(".png", ""));
		Integer q = PROPRIAS.get(n);
		if (q == null) return t;
		vestiu = (cor & 0xFFFFFF) == vivo.cor;
		Golpe g = vivo.g;
		int k = q == 1 ? 0 : n.equals("rasgo") ? MathHelper.clamp((int) ((idadeAgora - g.espera()) / (g.tipo().equals("corte") ? 7 : 9) * 4), 0, 3) : (int) (idadeAgora / 2) & 3;
		if (!vestiu) return n.equals("rasgo") ? tex("rasgo_" + k) : t;
		return tex(n + "_" + g.elemento().id() + (q == 1 ? "" : "_" + k));
	}

	private static int tinta(int cor) {
		return vestiu ? cor | 0xFFFFFF : cor;
	}

	private static float f(float t) {
		return MathHelper.clamp(t, 0, 1);
	}

	/** Rápido no começo, devagar no fim. */
	private static float sai(float t) {
		t = 1 - f(t);
		return 1 - t * t * t;
	}

	private static float entra(float t) {
		t = f(t);
		return t * t * t;
	}

	private static float acaso(int s) {
		s = (s ^ 61) ^ (s >>> 16);
		s *= 9;
		s ^= s >>> 4;
		s *= 0x27d4eb2d;
		s ^= s >>> 15;
		return (s & 0xFFFF) / 65535f;
	}

	static void novo(Golpe g) {
		if (g.tipo().equals("cancela")) { // o chefe perdeu o ataque: some tudo dele que ainda não caiu
			double r = 45 * 45;
			VIVOS.removeIf(v -> !v.g.tipo().equals("tonto") && !v.g.tipo().equals("corte") && v.g.pos().squaredDistanceTo(g.pos()) < r && v.idade(0) < v.fim() - 12);
			tremer(g.pos(), 1.4f);
		}
		if (VIVOS.size() > 160) VIVOS.remove(0);
		VIVOS.add(new Vivo(g));
	}

	static void limpar() {
		VIVOS.clear();
		tremor = tremorAntes = 0;
	}

	/** Golpe de perto de um monstro, criado aqui mesmo quando o braço dele se mexe. */
	static void corteDe(Monstro m, String forma, Elemento e) {
		double a = Math.toRadians(m.bodyYaw);
		VIVOS.add(new Vivo(new Golpe("corte", forma, e, m.getPos(), new Vec3d(-Math.sin(a), 0, Math.cos(a)), m.getWidth() * 0.6f + 1.1f, 0, 7, m.getId(), -1)));
	}

	public static float tremor(float delta) {
		return MathHelper.lerp(delta, tremorAntes, tremor);
	}

	private static void tremer(Vec3d p, float forca) {
		var j = MinecraftClient.getInstance().player;
		if (j == null) return;
		float d = (float) Math.sqrt(j.squaredDistanceTo(p));
		tremor = Math.max(tremor, forca * f(1 - d / 34));
	}

	// ---------- a cada tick: partículas e tremor na hora certa ----------
	static void passo(MinecraftClient mc) {
		if (mc.isPaused()) return;
		tick++;
		tremorAntes = tremor;
		tremor *= 0.82f;
		if (tremor < 0.01f) tremor = 0;
		if (mc.world == null) {
			limpar();
			return;
		}
		VIVOS.removeIf(v -> v.idade(0) > v.fim());
		float vezes = new float[]{1, 0.5f, 0.2f}[MathHelper.clamp(Estado.ficha.efeitos, 0, 2)];
		for (Vivo v : VIVOS) {
			Golpe g = v.g;
			int t = tick - v.de;
			switch (g.tipo()) {
				case "zona" -> {
					if (t == g.espera()) impacto(mc.world, g.forma(), g.elemento(), v.cor, g.pos(), g.raio(), vezes);
					if (g.forma().equals("meteoro") && t < g.espera() && t > g.espera() - 13) {
						Vec3d q = queda(g.pos(), v.semente, (float) t / g.espera(), 16);
						for (int i = 0; i < 3 * vezes; i++) po(mc.world, i == 0 ? Po.de("fumaca", 0x4A3A34, 2.2f) : Po.de(g.elemento(), 2.2f), q, 0.5, 0.02);
					}
				}
				case "linha" -> {
					while (v.bateu < g.quem() && t >= g.espera() + v.bateu * g.dura()) impacto(mc.world, g.forma(), g.elemento(), v.cor, g.pos().add(g.d().multiply(++v.bateu)), g.raio(), vezes * 0.6f);
				}
				case "anel" -> {
					if (t == g.espera()) {
						for (int i = 0; i < 16; i++) po(mc.world, Po.de(g.elemento(), 1.2f), g.pos().add(new Vec3d(g.raio(), 0.4, 0).rotateY(i * 0.3927f)), 0.3, 0.1);
						tremer(g.pos(), 0.6f);
					}
				}
				case "terremoto" -> {
					if (t == g.espera()) tremer(g.pos(), 1.8f);
					else if (t > g.espera() && t % 3 == 0) tremer(g.pos(), 0.6f);
				}
				case "abrigo" -> {
					if (t == g.espera()) impacto(mc.world, "espada", g.elemento(), v.cor, g.pos(), 2, vezes);
				}
				case "eclipse", "refugio", "forno" -> {
					if (t == g.espera()) {
						tremer(g.pos(), 2.2f);
						for (int i = 0; i < 60 * vezes; i++) po(mc.world, Po.de(g.elemento(), 2), g.pos().add(new Vec3d(5 + i % 6 * 3, 0.5, 0).rotateY(i * 0.7f)), 0.6, 0.25);
					}
				}
				case "buraco" -> {
					if (t < g.espera()) {
						for (int i = 0; i < 2 * vezes; i++) {
							Vec3d q = g.pos().add(new Vec3d(5 + acaso(t * 7 + i) * 4, acaso(t * 3 + i) * 5 - 3, 0).rotateY(acaso(t * 11 + i) * 6.28f)), x = g.pos().subtract(q).multiply(0.09);
							mc.world.addParticle(Po.de(g.elemento(), 1.4f), q.x, q.y, q.z, x.x, x.y, x.z);
						}
					} else if (t == g.espera()) tremer(g.pos(), 1.6f);
				}
				case "nevasca" -> {
					for (int i = 0; i < 5 * vezes; i++) {
						Vec3d q = g.pos().add((acaso(t * 7 + i) - 0.5) * 30, 0.5 + acaso(t * 3 + i * 5) * 4, (acaso(t * 13 + i * 3) - 0.5) * 30);
						mc.world.addParticle(Po.de(g.elemento(), 1), q.x, q.y, q.z, g.d().x * 0.45, -0.03, g.d().z * 0.45);
					}
				}
				case "metade" -> {
					if (t == g.espera()) tremer(g.pos(), 1.3f);
				}
				case "sopro" -> {
					if (t < g.espera() || t > g.espera() + g.dura() - 4) break;
					Entity e = mc.world.getEntityById(g.quem());
					Vec3d o = g.pos().add(0, e == null ? 1.2 : e.getHeight() * 0.62, 0).add(g.d().multiply(e == null ? 0.5 : e.getWidth() * 0.6));
					for (int i = 0; i < 7 * vezes; i++) {
						Vec3d x = g.d().rotateY((acaso(t * 17 + i * 5) - 0.5f) * 1.15f).multiply(0.36 + acaso(t * 5 + i) * 0.28).add(0, -0.05 + acaso(t + i * 9) * 0.07, 0);
						mc.world.addParticle(Po.de(g.elemento(), 1.9f), o.x, o.y, o.z, x.x, x.y, x.z);
					}
				}
				case "raio" -> {
					if (t == g.espera()) {
						tremer(g.pos(), 0.5f);
						for (int i = 0; i < 24 * vezes; i++) po(mc.world, Po.de(g.elemento(), 1), g.pos().add(g.d().multiply(i / 24.0)), 0.2, 0.05);
					}
				}
				default -> { }
			}
		}
	}

	private static void po(ClientWorld w, Po p, Vec3d q, double abre, double vel) {
		Random r = w.random;
		w.addParticle(p, q.x + (r.nextDouble() - 0.5) * 2 * abre, q.y + (r.nextDouble() - 0.5) * 2 * abre, q.z + (r.nextDouble() - 0.5) * 2 * abre, (r.nextDouble() - 0.5) * 2 * vel, r.nextDouble() * vel, (r.nextDouble() - 0.5) * 2 * vel);
	}

	private static void impacto(ClientWorld w, String forma, Elemento e, int cor, Vec3d p, float raio, float vezes) {
		if (forma.isEmpty()) return;
		for (int i = 0; i < (6 + raio * 6) * vezes; i++) {
			double a = w.random.nextDouble() * 6.283, r = Math.sqrt(w.random.nextDouble()) * raio, v = 0.05 + w.random.nextDouble() * 0.1;
			w.addParticle(Po.de(e, 1.3f + raio * 0.06f), p.x + Math.cos(a) * r, p.y + 0.3, p.z + Math.sin(a) * r, Math.cos(a) * v, 0.08 + w.random.nextDouble() * 0.16, Math.sin(a) * v);
		}
		for (int i = 0; i < (3 + raio * 2) * vezes; i++) po(w, Po.de("faisca", cor, 1.3f), p.add(0, 0.8, 0), raio * 0.5, 0.12);
		if (forma.equals("espinhos") || forma.equals("rachadura") || forma.equals("meteoro") || forma.equals("cela") || forma.equals("espada")) {
			BlockState s = w.getBlockState(BlockPos.ofFloored(p.x, p.y - 0.3, p.z));
			if (!s.isAir()) for (int i = 0; i < (8 + raio * 6) * vezes; i++)
				w.addParticle(new net.minecraft.particle.BlockStateParticleEffect(net.minecraft.particle.ParticleTypes.BLOCK, s), p.x + (w.random.nextDouble() - 0.5) * raio * 1.6, p.y + 0.2, p.z + (w.random.nextDouble() - 0.5) * raio * 1.6, (w.random.nextDouble() - 0.5) * 0.4, 0.3, (w.random.nextDouble() - 0.5) * 0.4);
		}
		tremer(p, switch (forma) {
			case "meteoro" -> 1.1f;
			case "cupula" -> 0.5f + raio * 0.12f;
			case "rachadura" -> 0.9f;
			case "giro" -> 0.6f;
			default -> 0.25f;
		});
	}

	// ---------- desenho ----------
	private static VertexConsumerProvider tintas;
	private static MatrixStack p;

	static void desenhar(WorldRenderContext c) {
		if (VIVOS.isEmpty() || c.matrixStack() == null || c.consumers() == null) return;
		MinecraftClient mc = MinecraftClient.getInstance();
		if (mc.world == null) return;
		tintas = c.consumers();
		p = c.matrixStack();
		float delta = mc.isPaused() ? 0 : c.tickCounter().getTickDelta(false);
		Vec3d cam = c.camera().getPos();
		for (int i = 0; i < VIVOS.size(); i++) {
			Vivo v = VIVOS.get(i);
			float t = v.idade(delta);
			if (t < 0 || t > v.fim()) continue;
			p.push();
			p.translate(v.g.pos().x - cam.x, v.g.pos().y - cam.y, v.g.pos().z - cam.z);
			vivo = v;
			idadeAgora = t;
			double fx = v.g.pos().x - cam.x, fy = cam.y - v.g.pos().y, fz = v.g.pos().z - cam.z, alcance = v.g.raio() + 0.6;
			perto = mc.options.getPerspective().isFirstPerson() && fx * fx + fz * fz < (v.lado + 4) * (v.lado + 4);
			dentro = perto && fx * fx + fz * fz < alcance * alcance && fy > -2 && fy < 14;
			centro(0, 0);
			um(mc, v, t, delta, cam);
			p.pop();
		}
		soltarPontas();
		perto = dentro = false;
		vivo = null;
		tintas = null;
		p = null;
	}

	private static void um(MinecraftClient mc, Vivo v, float t, float delta, Vec3d cam) {
		Golpe g = v.g;
		float e = g.espera(), r = g.raio(), d = t - e;
		int cor = v.cor;
		switch (g.tipo()) {
			case "zona" -> {
				p.translate(0, oy, 0);
				if (d < 3) aviso(g.elemento(), cor, r, t, e);
				zona(mc, g.forma(), g.elemento(), cor, r, t, e, d, v.semente, g.d().subtract(g.pos()), cam.subtract(g.pos()));
			}
			case "linha" -> linha(mc, v, t, cam);
			case "anel" -> {
				p.translate(0, oy, 0);
				if (d < 3) {
					int a = (int) (170 * f(t / 6) * f(1 - d / 3));
					fita(tex("cupula"), r - 1.3f * f(t / e), r + 1.3f * f(t / e), 0.05f, 48, cor, a / 2, a / 2, r * 1.5f);
					fita(tex("feixe"), r - 1.4f, r - 1.25f, 0.06f, 48, cor, a, a, 1);
					fita(tex("feixe"), r + 1.25f, r + 1.4f, 0.06f, 48, cor, a, a, 1);
				}
				if (d >= 0) {
					int n = (int) (r * 3.2f);
					for (int i = 0; i < n; i++) {
						float a = i * 6.283f / n;
						p.push();
						p.translate(MathHelper.cos(a) * r, chaoEm(MathHelper.cos(a) * r, MathHelper.sin(a) * r), MathHelper.sin(a) * r);
						espinho(g.elemento(), sobe(d, 14) * (1.5f + acaso(v.semente + i)), 0.55f, (acaso(i * 3) - 0.5f) * 40, a * 57.3f);
						p.pop();
					}
				}
			}
			case "terremoto" -> {
				p.translate(0, oy, 0);
				terremoto(mc, g, t - e);
			}
			case "trilha" -> trilha(g, cor, t, e);
			case "carga" -> {
				Entity x = mc.world.getEntityById(g.quem());
				if (x != null && t < e) carga(cor, x.getHeight() * 1.15f + 0.6f, r, t / e, t);
			}
			case "buraco" -> buraco(g, cor, t, e, d);
			case "eclipse" -> {
				p.translate(0, oy, 0);
				eclipse(g, cor, t, e, d);
			}
			case "refugio" -> refugio(g, cor, t, e, d);
			case "forno" -> {
				p.translate(0, oy, 0);
				float some = 1 - f(d / 14);
				if (d < 0) { // o calor sobe do meio para fora
					float a = f(t / 10) * (0.65f + 0.35f * MathHelper.sin(t * (0.25f + t * 0.01f)));
					fita(tex("cupula"), 0.01f, r * f(t / e), 0.04f, 56, cor, (int) (130 * a), (int) (170 * a), 20);
					fita(tex("feixe"), r - 0.3f, r, 0.05f, 56, cor, 220, 220, 1);
					chao(tex("rachadura"), 9 * f(t / e), 0.05f, 0xFFB040, (int) (230 * f(t / e)), 0);
				} else {
					cupula(r * sai(d / 9), cor, (int) (200 * some), t);
					fita(tex("feixe"), 0.01f, r, 0.08f, 56, 0xFFF0C0, (int) (210 * some), 0, 14);
				}
			}
			case "abrigo" -> {
				p.translate(0, oy, 0);
				float some = f((e + g.dura() - t) / 8), chega = entra(t / e);
				chao(tex("aviso"), r + 0.6f, 0.08f, 0xFFE9A0, (int) (240 * some * sai(t / 8)), t * 1.5f);
				if (d >= 0) {
					chao(tex("miolo"), r + 0.6f, 0.075f, 0xFFF6D0, (int) (130 * some), 0);
					cupula((r + 0.5f) * sai(d / 8), 0xFFE9A0, (int) (80 * some), t);
					coluna(0.4f, 13, cor, (int) (150 * some), t);
				}
				p.translate(0, (1 - chega) * 22 - (1 - some) * 5, 0);
				espada(g.elemento(), 1.5f, v.semente);
			}
			case "feixes" -> feixes(g, cor, t, e);
			case "corrente" -> corrente(mc, g, t, delta);
			case "portal" -> portal(cor, r, t, g.dura());
			case "sopro" -> {
				if (d < 2) {
					p.push();
					p.translate(0, oy, 0);
					leque(g, cor, t, e);
					p.pop();
				}
				if (d >= 0 && d < g.dura()) bafo(mc, g, cor, d, g.dura());
			}
			case "raio" -> {
				if (d < 0) feixe(g.d(), 0.05f + 0.03f * MathHelper.sin(t * 2), cor, (int) (110 + 120 * f(t / e)), t);
				else {
					float k = 1 - f(d / g.dura());
					feixe(g.d(), r * (0.4f + k), cor, (int) (255 * k), t);
					feixe(g.d(), r * 0.3f * (0.4f + k), 0xFFFFFF, (int) (200 * k), t * 1.7f);
				}
			}
			case "corte" -> corte(mc, g, cor, t, delta, cam);
			case "cancela" -> { // casca que estilhaça
				float k = sai(t / 9), some = 1 - f(t / 14);
				p.translate(0, oy, 0);
				cupula(r * (0.6f + 0.7f * k), 0xFFFFFF, (int) (200 * some), t * 3);
				fita(tex("rasgo"), r * k, r * 1.5f * k, 0.1f, 36, cor, 0, (int) (240 * some), 1);
				for (int i = 0; i < 14; i++) {
					float a = i * 0.449f + v.semente, q = r * (0.4f + 1.3f * k), z = 0.14f + acaso(i + v.semente) * 0.2f;
					p.push();
					p.translate(MathHelper.cos(a) * q, r * (0.3f + acaso(i * 3) * 0.7f) + t * 0.12f - t * t * 0.016f, MathHelper.sin(a) * q);
					p.multiply(RotationAxis.POSITIVE_X.rotationDegrees(t * 25 + i * 50));
					p.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(t * 18 + i * 20));
					prisma(luz(tex("cupula")), CRISTAL, 4, z * 2.6f, z * 0.8f, 0, 0.3f, 0.35f, i * 7, argb(0xFFFFFF, (int) (255 * some)));
					p.pop();
				}
			}
			case "tonto" -> tonto(mc, g, t, delta);
			case "cura" -> cura(mc, g, cor, t);
			case "nevasca" -> nevasca(g, cor, t);
			case "marcado" -> {
				Entity x = mc.world.getEntityById(g.quem());
				if (x == null || t > e) return;
				Vec3d o = x.getLerpedPos(delta).subtract(g.pos());
				p.translate(o.x, o.y, o.z);
				colado = false;
				aviso(g.elemento(), cor, r, t, e);
				float k = 1 - f(t / e);
				chao(tex("aviso"), r * (1 + k * 1.4f), 0.08f, 0xFFFFFF, (int) (200 * (1 - k)), -t * 5);
				colado = true;
				coluna(0.35f, 9, cor, (int) (150 * f(t / e)), t * 2);
			}
			case "poca" -> {
				p.translate(0, oy, 0);
				if (d < 0) aviso(g.elemento(), cor, r, t, e);
				else {
					float some = f(d / 5) * f((g.dura() - d) / 14), z = r * (0.96f + 0.04f * MathHelper.sin(d * 0.2f));
					chao(tex("miolo"), z, 0.05f, cor, (int) (235 * some), d * 0.6f);
					chao(tex("disco"), z * 0.9f, 0.06f, cor, (int) (170 * some), -d * 1.1f);
					chao(tex("aviso"), z, 0.07f, cor, (int) (150 * some), d * 0.8f);
					p.push(); // o líquido tem altura e ondula
					p.scale(1, (0.10f + 0.012f * MathHelper.sin(d * 0.3f)) * Math.min(1, 1.6f / z), 1);
					cupula(z * 0.94f, cor, (int) (150 * some), d * 0.7f);
					p.pop();
					for (int i = 0; i < 6; i++) { // bolhas que sobem e estouram
						float s = d * 0.035f + i * 0.37f, q = s % 1, a = acaso(v.semente + i + (int) s * 7) * 6.283f, w = z * 0.75f * acaso(v.semente + i * 3), b = 0.16f * MathHelper.sin(q * 3.1416f) * some;
						if (b >= 0.02f) {
							p.push();
							p.translate(MathHelper.cos(a) * w, q * 0.35f, MathHelper.sin(a) * w);
							bola(duro(tex("m_" + g.elemento().id())), b * 1.15f, 8, 5, -1, 0xFFFFFFFF, t * 3, 2);
							p.pop();
						}
					}
				}
			}
			case "metade" -> {
				p.translate(0, oy, 0);
				float a0 = (float) Math.atan2(g.d().z, g.d().x) - 1.5708f, k = f(t / e);
				if (d < 0) {
					int q = e - t < 6 && ((int) t & 1) == 0 ? 0xFFFFFF : cor;
					setor(tex("cupula"), 0.2f, r * sai(t / 7), 0.05f, a0, 3.1416f, 28, q, 190, 230);
					setor(tex("feixe"), 0.2f, r * k, 0.055f, a0, 3.1416f, 28, q, 60, 150);
					setor(tex("feixe"), r - 0.35f, r, 0.06f, a0, 3.1416f, 28, q, 230, 230);
				} else { // a lâmina varre a metade marcada
					float some = 1 - f(d / 10);
					p.push();
					p.translate(0, 1.1f, 0);
					p.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-a0 * 57.3f - 180));
					arco(r * 0.35f, r, 180 * sai((d + 1) / 4), 34, cor, (int) (255 * some));
					arco(r * 0.92f, r * 1.01f, 180 * sai((d + 1) / 4), 34, 0xFFFFFF, (int) (215 * some));
					p.pop();
					setor(tex("feixe"), 0.2f, r, 0.07f, a0, 3.1416f, 28, cor, (int) (170 * some), (int) (220 * some));
				}
			}
			case "vulto" -> vulto(mc, g, cor, t, d);
			default -> { }
		}
	}

	/** O que sai do chão ou cai do céu numa zona. */
	private static void zona(MinecraftClient mc, String forma, Elemento el, int cor, float r, float t, float e, float d, int s, Vec3d de, Vec3d olho) {
		switch (forma) {
			case "espinhos" -> {
				if (d < 0 || d > 14) return;
				chao(tex("rachadura"), r * 1.25f * sai(d / 3), 0.05f, cor, (int) (245 * f((14 - d) / 6)), Math.floorMod(s, 8) * 45);
				entulho(r * 0.95f, d, s, r > 2.2f ? 8 : 5);
				int n = (int) (4 + r * r * 1.1f);
				for (int i = 0; i < n; i++) {
					float a = i * 2.4f + Math.floorMod(s, 360), q = i == 0 ? 0 : r * 0.88f * MathHelper.sqrt((i + 0.3f) / n);
					p.push();
					p.translate(MathHelper.cos(a) * q, chaoEm(MathHelper.cos(a) * q, MathHelper.sin(a) * q), MathHelper.sin(a) * q);
					espinho(el, sobe(d - i % 3 * 0.8f, 14) * (i == 0 ? 2.5f : 1.9f - q / r * 0.7f) * (0.8f + r * 0.1f), 0.36f + r * 0.08f, q / r * 34, a * 57.3f);
					p.pop();
				}
			}
			case "pilar" -> {
				if (d < -1 || d > 14) return;
				float k = f((d + 1) / 2), some = 1 - f((d - 3) / 11);
				coluna(r * 0.72f * k * (0.5f + some * 0.5f), 11, cor, (int) (235 * some), t);
				coluna(r * 0.34f * k * some, 13, 0xFFFFFF, (int) (150 * some), t * 1.6f);
				chao(tex("miolo"), r * 1.25f * sai(d / 5), 0.06f, cor, (int) (200 * some), t * 4);
			}
			case "relampago" -> {
				if (d < 0 || d > 9) return;
				int salto = (int) (d / 2.2f);
				float some = 1 - f(d / 9);
				for (int k = 0; k < 3; k++) relampago(s + salto * 17 + k * 91, k == 0 ? 0.22f : 0.09f, cor, (int) (255 * some), k == 0 ? 0 : r * 0.7f);
				chao(tex("miolo"), r * 1.2f, 0.06f, 0xFFFFFF, (int) (210 * some), 0);
			}
			case "queda" -> {
				if (d < 0) {
					if (t < e * 0.35f) return;
					float k = (t - e * 0.35f) / (e * 0.65f);
					Vec3d q = queda(Vec3d.ZERO, s, k, 13);
					p.push();
					p.translate(q.x, q.y, q.z);
					virar(queda(Vec3d.ZERO, s, k + 0.02f, 13).subtract(q));
					p.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(t * 24));
					dardo(el, 0.34f + r * 0.1f, 1.5f + r * 0.35f);
					p.pop();
					cauda(q, queda(Vec3d.ZERO, s, Math.max(0, k - 0.3f), 13), 0.3f + r * 0.1f, cor, 170, olho);
				} else zona(mc, el == Elemento.AGUA ? "pilar" : "espinhos", el, cor, r * 0.8f, t, e, d + (el == Elemento.VENENO || el == Elemento.SANGUE ? 2 : 0), s, de, olho);
			}
			case "espada" -> {
				if (d > 14 || t < e * 0.45f) return;
				float cai = entra((t - e * 0.45f) / (e * 0.55f)), some = d > 8 ? 1 - (d - 8) / 6 : 1;
				if (d >= 0) {
					marca(r * 1.2f, cor, d);
					fita(tex("rasgo"), r * 0.7f * sai(d / 6), r * 1.2f * sai(d / 6), 0.1f, 28, 0xFFFFFF, 0, (int) (220 * (1 - f(d / 7))), 1);
				} else paredes(0.16f, 14, cor, 130, t);
				p.push();
				p.translate(0, (1 - cai) * 15 - (1 - some) * 4, 0);
				espada(el, 0.62f + r * 0.22f, s);
				p.pop();
			}
			case "meteoro" -> {
				if (d < 0) {
					float k = t / e;
					Vec3d q = queda(Vec3d.ZERO, s, k, 16);
					float z = 0.55f + r * 0.22f;
					cauda(q, queda(Vec3d.ZERO, s, Math.max(0, k - 0.22f), 16), z * 1.5f, 0xFF7A20, 210, olho);
					cauda(q, queda(Vec3d.ZERO, s, Math.max(0, k - 0.13f), 16), z * 0.9f, 0xFFF0A0, 240, olho);
					p.push(); // a labareda aponta para o lado de onde ele veio
					p.translate(q.x, q.y, q.z);
					virar(queda(Vec3d.ZERO, s, Math.max(0, k - 0.05f), 16).subtract(q));
					p.translate(0, -z * 0.7f, 0);
					chama(Elemento.FOGO, z * 1.75f, z * 4.6f, t, s, 235);
					p.pop();
					p.push();
					p.translate(q.x, q.y, q.z);
					p.multiply(RotationAxis.POSITIVE_X.rotationDegrees(t * 13));
					p.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(t * 9));
					rocha(z * 1.05f, s);
					p.pop();
				} else {
					marca(r * 1.25f, 0xFF7A20, d);
					cupula(r * 1.25f * sai(d / 6), 0xFF9A30, (int) (170 * (1 - f(d / 9))), t);
					for (int i = 0; i < 9; i++) { // pedaços que voam
						float a = i * 0.7f + s, k = d / 14, y = 3.4f * k * (1 - k) * (2 + acaso(s + i)), q = r * (0.3f + 1.5f * k);
						if (k > 1 || y < 0) continue;
						p.push();
						p.translate(MathHelper.cos(a) * q, y + 0.2f, MathHelper.sin(a) * q);
						p.multiply(RotationAxis.POSITIVE_X.rotationDegrees(d * 31 + i * 40));
						float z = 0.16f + acaso(i * 5 + s) * 0.18f;
						rocha(z * 1.25f, s + i * 5);
						p.pop();
					}
				}
			}
			case "cupula" -> {
				if (d < 0) {
					chao(tex("disco"), r * (1 - f(t / e) * 0.55f), 0.09f, cor, (int) (150 * f(t / e)), -t * (4 + t * 0.4f));
					return;
				}
				float some = 1 - f(d / 14), k = sai(d / 9);
				cupula(r * 1.12f * k, cor, (int) (210 * some), t);
				cupula(r * 0.8f * k, 0xFFFFFF, (int) (120 * some * some), -t);
				fita(tex("rasgo"), r * k, r * 1.3f * k, 0.1f, 36, 0xFFFFFF, 0, (int) (230 * some), 1);
				if (d < 14) {
					int n = (int) (r * 2.6f);
					for (int i = 0; i < n; i++) { // coroa de pontas na borda
						float a = i * 6.283f / n;
						p.push();
						p.translate(MathHelper.cos(a) * r * 0.86f, chaoEm(MathHelper.cos(a) * r * 0.86f, MathHelper.sin(a) * r * 0.86f), MathHelper.sin(a) * r * 0.86f);
						espinho(el, sobe(d - 1, 13) * (1.1f + acaso(s + i) * 1.1f), 0.5f, 36, a * 57.3f);
						p.pop();
					}
				}
			}
			case "rachadura" -> {
				if (d < 0) return;
				marca(r * 1.5f, el == Elemento.TERRA ? 0xFFB060 : cor, d);
				fita(tex("rasgo"), r * sai(d / 7), r * 1.4f * sai(d / 7), 0.12f, 32, 0xFFF0D8, 0, (int) (220 * (1 - f(d / 9))), 1);
				if (d < 14) for (int i = 0; i < 7; i++) {
					float a = i * 0.9f + s;
					p.push();
					p.translate(MathHelper.cos(a) * r * 0.7f, chaoEm(MathHelper.cos(a) * r * 0.7f, MathHelper.sin(a) * r * 0.7f), MathHelper.sin(a) * r * 0.7f);
					espinho(el, sobe(d, 14) * (0.9f + acaso(s + i)), 0.6f, 42, a * 57.3f);
					p.pop();
				}
			}
			case "giro" -> {
				if (d < -2 || d > 9) return;
				for (int k = 0; k < 2; k++) {
					p.push();
					p.translate(0, 0.9f + k * 0.8f, 0);
					p.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-(d + 2) * 62 + k * 180));
					p.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(k == 0 ? 7 : -9));
					arco(r * 0.45f, r * 1.08f, 250, 26, cor, (int) (255 * (1 - f((d - 2) / 7))));
					p.pop();
				}
			}
			case "cela" -> {
				if (d > 14) return;
				float cai = entra((t - e * 0.55f) / (e * 0.45f)), some = d > 9 ? 1 - (d - 9) / 5 : 1;
				if (t < e * 0.55f) return;
				p.push();
				p.translate(0, (1 - cai) * 9, 0);
				p.scale(1, some, 1);
				VertexConsumer b = duro(tex("m_wither"));
				for (int i = 0; i < 12; i++) {
					float a = i * 0.5236f, x = MathHelper.cos(a) * r * 0.92f, z = MathHelper.sin(a) * r * 0.92f;
					caixa(b, x, 1.6f, z, 0.1f, 1.7f, 0.1f, 0xFFFFFFFF);
					caixa(b, x, 0.05f, z, 0.2f, 0.12f, 0.2f, 0xFFFFFFFF);
				}
				for (float y : new float[]{0.7f, 2.0f, 3.2f}) aro(b, r * 0.92f, y, 0.12f, 12);
				for (int i = 0; i < 6; i++) { // teto fechando em ponta
					p.push();
					p.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(i * 60));
					p.translate(r * 0.46f, 3.75f, 0);
					p.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-22));
					caixa(b, 0, 0, 0, r * 0.52f, 0.09f, 0.09f, 0xFFFFFFFF);
					p.pop();
				}
				p.pop();
				if (d >= 0) chao(tex("miolo"), r, 0.07f, 0x48F0D8, (int) (150 * some), t * 5);
			}
			case "morcegos" -> {
				if (d > 6) return;
				float k = f((t - 2) / (e - 2));
				for (int i = 0; i < 9; i++) {
					float q = f(k * 1.25f - i * 0.025f), a = i * 2.1f + t * 0.35f, abre = (1.7f * (1 - q) + r * 0.5f * (d > 0 ? 1 + d : 1)) * (0.6f + acaso(i + s) * 0.7f);
					Vec3d x = de.multiply(1 - q).add(MathHelper.cos(a) * abre, 0.8 + MathHelper.sin(a * 1.3f) * 0.6 + q * (1 - q) * 5, MathHelper.sin(a) * abre);
					p.push();
					p.translate(x.x, x.y, x.z);
					p.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-a * 57.3f + i * 30));
					float z = 0.5f * (d > 0 ? 1 - d / 7 : 1), asa = 0.75f * MathHelper.sin(t * 1.5f + i * 1.3f);
					VertexConsumer b = duro(tex("m_sombra"));
					caixa(b, 0, 0, 0, z * 0.13f, z * 0.15f, z * 0.22f, 0xFFB0A0C0);
					caixa(b, 0, z * 0.12f, z * 0.24f, z * 0.11f, z * 0.10f, z * 0.09f, 0xFFC0B0D0);
					for (int l = -1; l < 2; l += 2) for (int j = 0; j < 2; j++) { // cada asa tem duas dobras
						p.push();
						p.translate(l * z * 0.11f, z * 0.05f, 0);
						p.multiply(RotationAxis.POSITIVE_Z.rotation(l * asa));
						if (j == 1) {
							p.translate(l * z * 0.40f, 0, 0);
							p.multiply(RotationAxis.POSITIVE_Z.rotation(l * (asa * 0.9f - 0.35f)));
						}
						caixa(b, l * z * 0.20f, 0, -z * 0.02f * j, z * 0.20f, z * 0.018f, z * (j == 0 ? 0.24f : 0.16f), 0xFF9080A8);
						p.pop();
					}
					p.pop();
				}
			}
			default -> { }
		}
	}

	/** Sobe num estalo, segura e volta para o chão. */
	private static float sobe(float d, float dura) {
		if (d <= 0) return 0;
		float k = d < 2.5f ? d / 2.5f * 1.12f : d < 3.6f ? 1.12f - (d - 2.5f) * 0.11f : 1;
		return d > dura * 0.62f ? k * (1 - entra((d - dura * 0.62f) / (dura * 0.38f))) : k;
	}

	private static Vec3d queda(Vec3d o, int s, float k, float alto) {
		float a = acaso(s) * 6.283f, c = 1 - k;
		return o.add(MathHelper.cos(a) * 6 * c, alto * c * (1.25 - 0.25 * c) + 0.3, MathHelper.sin(a) * 6 * c);
	}

	/** Círculo que enche até a hora do golpe e pisca no fim. */
	private static void aviso(Elemento el, int cor, float r, float t, float e) {
		float k = f(t / e), nasce = sai(t / 6), some = t > e ? 1 - (t - e) / 3 : 1;
		boolean pisca = e - t < 6 && t < e && ((int) t & 1) == 0;
		int c = pisca ? 0xFFFFFF : cor;
		chao(tex("aviso"), r * nasce, 0.055f, c, (int) (235 * some * nasce), t * 1.6f);
		chao(tex("miolo"), r * k, 0.045f, c, (int) ((70 + 90 * k) * some), 0);
		if (r > 1.9f) chao(SwordMasters.id("textures/selo/" + el.id() + ".png"), r * 0.62f * nasce, 0.065f, c, (int) (170 * some * nasce), -t * 2.4f);
	}

	private static void linha(MinecraftClient mc, Vivo v, float t, Vec3d cam) {
		Golpe g = v.g;
		int n = g.quem();
		float passo = (float) g.d().horizontalLength(), r = g.raio(), fim = g.espera() + g.dura() * n;
		if (t < fim) { // tapete que acende na direção do golpe
			float ate = passo * (n + 0.5f) * sai(t / 12), some = f((fim - t) / 6), k = f(t / g.espera());
			tapete(tex("seta"), (float) g.d().x / passo, (float) g.d().z / passo, r * 0.8f, passo * 0.4f, ate, 0.05f, v.cor, (int) ((90 + 110 * k) * some), t * 0.05f, r * 1.6f);
		}
		for (int i = 1; i <= n; i++) {
			float e = g.espera() + (i - 1) * g.dura(), d = t - e;
			if (d < -1 || d > 14) continue;
			p.push();
			centro(g.d().x * i, g.d().z * i);
			p.translate(ox, oy, oz);
			zona(mc, g.forma(), g.elemento(), v.cor, r, t, e, d, v.semente + i * 7, Vec3d.ZERO, cam.subtract(g.pos().add(g.d().multiply(i))));
			p.pop();
		}
	}

	/** Os blocos do próprio chão pulam em anel, do centro para fora. */
	private static void terremoto(MinecraftClient mc, Golpe g, float d) {
		if (d < 0) return;
		float r = d / 3 * 2.2f;
		if (r > g.raio() + 2) return;
		var desenha = mc.getBlockRenderManager();
		int m = MathHelper.ceil(r + 2), cx = MathHelper.floor(g.pos().x), cy = MathHelper.floor(g.pos().y), cz = MathHelper.floor(g.pos().z), n = 0;
		var q = new BlockPos.Mutable();
		for (int x = -m; x <= m; x++) for (int z = -m; z <= m; z++) {
			float k = MathHelper.sqrt(x * x + z * z) - r;
			if (k > 0.8f || k < -2.6f || n > 260 || r > 9 && ((x * 7 + z * 13) & 1) == 0) continue;
			BlockState s = null;
			int y = cy + 1;
			for (; y >= cy - 3; y--) {
				s = mc.world.getBlockState(q.set(cx + x, y, cz + z));
				if (!s.isAir() && s.getRenderType() == BlockRenderType.MODEL && s.isSolidBlock(mc.world, q)) break;
				s = null;
			}
			if (s == null) continue;
			float sobe = MathHelper.sin((0.8f - k) / 3.4f * 3.1416f) * (1.15f - r / g.raio() * 0.45f) * (0.75f + acaso(x * 31 + z) * 0.5f);
			p.push();
			p.translate(cx + x + 0.5 - g.pos().x, y + 0.5 + sobe - g.pos().y - oy, cz + z + 0.5 - g.pos().z);
			p.multiply(RotationAxis.POSITIVE_X.rotationDegrees((acaso(x * 5 + z * 3) - 0.5f) * 34 * sobe));
			p.multiply(RotationAxis.POSITIVE_Z.rotationDegrees((acaso(x * 3 + z * 11) - 0.5f) * 34 * sobe));
			p.translate(-0.5, -0.5, -0.5);
			desenha.renderBlockAsEntity(s, p, tintas, WorldRenderer.getLightmapCoordinates(mc.world, q.set(cx + x, y + 1, cz + z)), OverlayTexture.DEFAULT_UV);
			p.pop();
			n++;
		}
		fita(tex("rasgo"), r * 0.86f, r * 1.12f + 0.4f, 0.14f, 40, 0xFFE8C8, 0, (int) (200 * f(1 - r / (g.raio() + 2))), 1);
	}

	private static void trilha(Golpe g, int cor, float t, float e) {
		float longe = (float) g.d().horizontalLength(), some = t > e ? 1 - (t - e) / (g.dura() + 2) : 1;
		if (longe < 0.1f) return;
		int c = e - t < 5 && ((int) t & 1) == 0 ? 0xFFFFFF : cor;
		p.push();
		p.translate(0, oy, 0);
		tapete(tex("seta"), (float) g.d().x / longe, (float) g.d().z / longe, g.raio(), 0.4f, longe * sai(t / 8), 0.05f, c, (int) (210 * some), t * 0.12f, g.raio() * 2);
		p.pop();
		if (t > e) { // vento cortado pela passagem
			float k = f((t - e) / 7);
			for (int i = 0; i < 3; i++) {
				p.push();
				p.translate(0, 0.5 + i * 0.6, 0);
				p.multiply(RotationAxis.POSITIVE_Y.rotationDegrees((float) Math.toDegrees(Math.atan2(g.d().x, g.d().z))));
				p.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(i * 60 - 60));
				tapete(tex("feixe"), 0.12f, longe * Math.max(0, k - 0.5f), longe * k, 0, 0xFFFFFF, (int) (200 * (1 - k)), 0, 4);
				p.pop();
			}
		}
	}

	/** Energia que se junta em cima de quem vai atacar. */
	private static void carga(int cor, float alto, float r, float k, float t) {
		p.push();
		p.translate(0, alto, 0);
		float z = Math.max(0.16f, r * 0.42f) * sai(k * 1.3f) * (1 + 0.08f * MathHelper.sin(t * 1.7f));
		for (int i = 0; i < 3; i++) {
			p.push();
			p.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(t * (9 + i * 5) + i * 60));
			p.multiply(RotationAxis.POSITIVE_X.rotationDegrees(45 + i * 30 + t * 6));
			caixa(luz(tex("cupula")), 0, 0, 0, z * (1 + i * 0.32f), z * (1 + i * 0.32f), z * (1 + i * 0.32f), argb(i == 0 ? 0xFFFFFF : cor, i == 0 ? 235 : 120 - i * 25));
			p.pop();
		}
		for (int i = 0; i < 10; i++) { // riscos entrando
			float q = 1 - (t * 0.09f + i * 0.31f) % 1, a = i * 2.4f, h = (acaso(i * 7) - 0.5f) * 2.4f;
			Vec3d v = new Vec3d(MathHelper.cos(a), h, MathHelper.sin(a)).normalize().multiply((z + 0.2f) + q * r * 2.6f);
			p.push();
			p.translate(v.x, v.y, v.z);
			feixe(v.normalize().multiply(0.5 + q * 0.7), 0.045f, cor, (int) (220 * (1 - q)), 0);
			p.pop();
		}
		p.pop();
	}

	private static void buraco(Golpe g, int cor, float t, float e, float d) {
		float k = sai(t / 22), z = d < 0 ? 1.35f * k * (1 + 0.05f * MathHelper.sin(t)) * (d > -8 ? 1 + (d + 8) / 9 : 1) : 2.4f * (1 - f(d / 5));
		if (z <= 0.02f) return;
		esfera(tex("m_nada"), z, 0xFF000000 | 0xFFFFFF, false);
		p.push(); // aro de luz virado para quem olha
		p.multiply(MinecraftClient.getInstance().gameRenderer.getCamera().getRotation());
		p.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(t * 2));
		placa(luz(tex("coroa")), z * 2.05f, z * 2.05f, argb(cor, 235));
		p.pop();
		colado = false;
		p.push();
		p.multiply(RotationAxis.POSITIVE_X.rotationDegrees(18));
		p.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(9));
		chao(tex("disco"), z * 3.1f, 0, cor, 235, -t * 11);
		chao(tex("disco"), z * 2.3f, 0.03f, 0xFFFFFF, 190, -t * 17);
		chaoVirado(tex("disco"), z * 3.1f, -0.03f, cor, 235, -t * 11);
		colado = true;
		p.pop();
		esfera(tex("cupula"), z * 1.18f, argb(cor, 90), true);
		if (d >= 0) return;
		Vec3d v = g.d().subtract(g.pos()); // o chão embaixo é puxado para cima
		float r = g.raio();
		for (int i = 0; i < 8; i++) {
			float a = i * 0.785f + t * 0.12f, q = 1 - (t * 0.045f + i * 0.37f) % 1;
			Vec3d x = v.multiply(q).add(MathHelper.cos(a) * r * q, 0, MathHelper.sin(a) * r * q), y = v.multiply(q * 0.8).add(MathHelper.cos(a + 0.5f) * r * q * 0.8, 0, MathHelper.sin(a + 0.5f) * r * q * 0.8);
			p.push();
			p.translate(x.x, x.y, x.z);
			feixe(y.subtract(x), 0.09f * q + 0.02f, cor, (int) (200 * f((1 - q) * 4) * k), t);
			p.pop();
		}
	}

	private static void eclipse(Golpe g, int cor, float t, float e, float d) {
		float seguro = (float) g.d().x, alto = (float) g.d().y, k = sai(t / 24), some = 1 - f(d / 14);
		if (d < 4) {
			p.push();
			p.translate(0, alto, 0);
			float z = 2.6f * k * (d > 0 ? 1 + d * 0.4f : 1) * (d > 0 ? 1 - d / 5 : 1);
			esfera(tex("m_nada"), Math.max(0.01f, z), 0xFFFFFFFF, false);
			p.multiply(MinecraftClient.getInstance().gameRenderer.getCamera().getRotation());
			for (int i = 0; i < 2; i++) {
				p.push();
				p.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(t * (i == 0 ? 0.8f : -1.3f)));
				placa(luz(tex("coroa")), z * (2.1f + i * 0.5f), z * (2.1f + i * 0.5f), argb(i == 0 ? 0xFFF4D0 : cor, i == 0 ? 255 : 170));
				p.pop();
			}
			p.pop();
		}
		if (d < 0) { // só o miolo dourado é seguro
			float a = f(t / 10) * (0.7f + 0.3f * MathHelper.sin(t * (0.3f + t * 0.012f)));
			fita(tex("cupula"), seguro, seguro + (g.raio() - seguro) * f(t / e), 0.05f, 56, cor, (int) (210 * a), (int) (150 * a), 20);
			fita(tex("feixe"), g.raio() - 0.3f, g.raio(), 0.05f, 56, cor, 220, 220, 1);
			chao(tex("aviso"), seguro, 0.07f, 0xFFE9A0, 240, t);
			paredes(seguro, 1.6f, 0xFFE9A0, 90, t);
			return;
		}
		cupula(g.raio() * sai(d / 9), cor, (int) (200 * some), t);
		cupula(g.raio() * 0.9f * sai(d / 10), 0xFFFFFF, (int) (90 * some), -t);
		fita(tex("feixe"), seguro, g.raio(), 0.08f, 56, 0xFFFFFF, (int) (200 * some), 0, 14);
	}

	private static void refugio(Golpe g, int cor, float t, float e, float d) {
		Vec3d v = g.d().subtract(g.pos());
		float r = g.raio(), some = 1 - f(d / 14);
		if (d < 0) {
			float a = f(t / 10) * (0.65f + 0.35f * MathHelper.sin(t * (0.3f + t * 0.012f)));
			fita(tex("cupula"), 0.01f, r * f(t / e), 0.045f, 56, cor, (int) (110 * a), (int) (150 * a), 20);
			fita(tex("feixe"), r - 0.3f, r, 0.05f, 56, cor, 220, 220, 1);
		} else {
			cupula(r * sai(d / 9), cor, (int) (200 * some), t);
			fita(tex("feixe"), 0.01f, r, 0.08f, 56, 0xFFFFFF, (int) (210 * some), 0, 14);
		}
		if (d > 14) return;
		p.push();
		centro(v.x, v.z);
		p.translate(v.x, oy, v.z);
		chao(tex("aviso"), 3.6f, 0.08f, 0xFFE9A0, (int) (255 * some), t * 2);
		chao(tex("miolo"), 3.6f, 0.075f, 0xFFF6D0, (int) (150 * some), 0);
		cupula(3.7f * sai(t / 12), 0xFFE9A0, (int) (120 * some), t);
		coluna(0.5f, 14, 0xFFF2C0, (int) (170 * some), t);
		p.pop();
	}

	private static void feixes(Golpe g, int cor, float t, float e) {
		// mesma conta do servidor: 24 ticks de aviso e depois gira 0,075 a cada 3
		double a0 = g.d().x + g.d().y * Math.max(0, (t - 1) / 3 - 8) * 0.075;
		boolean aviso = t < e;
		float some = f((e + g.dura() - t) / 6);
		p.push();
		p.translate(0, 0.55, 0);
		for (int b = 0; b < 4; b++) {
			double a = a0 + b * Math.PI / 2;
			Vec3d v = new Vec3d(Math.cos(a) * g.raio(), 0, Math.sin(a) * g.raio());
			if (aviso) feixe(v, 0.07f, 0xFFE9A0, (int) (120 + 100 * f(t / e)), t);
			else {
				float z = 0.62f * sai((t - e) / 4) * some;
				feixe(v, z, cor, (int) (235 * some), t);
				feixe(v, z * 0.36f, 0xFFFFFF, (int) (190 * some), t * 1.6f);
				p.push();
				p.translate(v.x, 0, v.z);
				p.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(t * 20));
				caixa(luz(tex("cupula")), 0, 0, 0, z * 1.5f, z * 1.5f, z * 1.5f, argb(cor, 200));
				p.pop();
			}
		}
		p.pop();
	}

	private static void corrente(MinecraftClient mc, Golpe g, float t, float delta) {
		Entity a = mc.world.getEntityById(g.quem()), b = mc.world.getEntityById(g.alvo());
		if (a == null || b == null) return;
		Vec3d o = a.getLerpedPos(delta).add(0, a.getHeight() * 0.6, 0).subtract(g.pos()), v = b.getLerpedPos(delta).add(0, b.getHeight() * 0.5, 0).subtract(g.pos()).subtract(o);
		float k = f(t / g.espera()), solta = t - g.espera() - g.dura() + 5;
		if (solta > 0) k *= 1 - f(solta / 5);
		double l = v.length();
		if (l < 0.1) return;
		p.push();
		p.translate(o.x, o.y, o.z);
		virar(v);
		VertexConsumer x = duro(tex("corrente"));
		for (int i = 0; i < 2; i++) {
			p.push();
			p.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(45 + i * 90));
			retangulo(x, -0.26f, 0, 0.26f, (float) l * k, 0, 0, 1, (float) l * k / 0.62f, 0xFFFFFFFF);
			p.pop();
		}
		p.pop();
	}

	private static void portal(int cor, float alto, float t, float dura) {
		float k = sai(t / 5) * (1 - entra((t - dura * 0.5f) / (dura * 0.5f)));
		if (k <= 0) return;
		p.push();
		p.translate(0, alto * 0.5, 0);
		p.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-MinecraftClient.getInstance().gameRenderer.getCamera().getYaw()));
		p.scale(k * 0.62f, 1.15f, 1);
		for (int i = 0; i < 2; i++) {
			p.push();
			p.translate(0, 0, i * 0.03);
			p.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(t * (i == 0 ? 14 : -20)));
			float z = alto * (0.62f - i * 0.16f);
			placa(luz(tex(i == 0 ? "disco" : "aviso")), z, z, argb(i == 0 ? cor : 0xFFFFFF, 220));
			placa(luz(tex("miolo")), z * 0.5f, z * 0.5f, argb(0x100818, 230));
			p.pop();
		}
		p.pop();
	}

	/** Setor no chão, aberto na direção do sopro. */
	private static void leque(Golpe g, int cor, float t, float e) {
		float k = f(t / e), some = t > e ? 1 - (t - e) / 2 : 1, a0 = (float) Math.atan2(g.d().z, g.d().x) - 0.64f;
		int c = e - t < 5 && ((int) t & 1) == 0 ? 0xFFFFFF : cor;
		setor(tex("cupula"), 0.6f, g.raio() * sai(t / 7), 0.05f, a0, 1.28f, 14, c, (int) (110 * some), (int) (110 * some));
		setor(tex("feixe"), 0.6f, 0.6f + (g.raio() - 0.6f) * k, 0.055f, a0, 1.28f, 14, c, (int) (70 * some), (int) (170 * some));
		setor(tex("feixe"), g.raio() - 0.2f, g.raio(), 0.06f, a0, 1.28f, 14, c, (int) (230 * some), (int) (230 * some));
	}

	private static void bafo(MinecraftClient mc, Golpe g, int cor, float d, float dura) {
		Entity x = mc.world.getEntityById(g.quem());
		float alto = x == null ? 1.2f : x.getHeight() * 0.62f, k = sai(d / 5), some = f((dura - d) / 5);
		p.push();
		p.translate(g.d().x * 0.5, alto, g.d().z * 0.5);
		virar(g.d().add(0, -0.09, 0));
		for (int c = 0; c < 2; c++) { // cone de fora e o miolo claro
			VertexConsumer b = luz(veste(tex("feixe"), c == 0 ? cor : 0xFFFFFF));
			float l = g.raio() * k * (c == 0 ? 1 : 0.7f), r1 = 0.16f, r2 = (c == 0 ? 1.9f : 0.9f) * k;
			int q = tinta(argb(c == 0 ? cor : 0xFFFFFF, (int) ((c == 0 ? 235 : 120) * some))), q2 = tinta(argb(c == 0 ? cor : 0xFFFFFF, (int) ((c == 0 ? 90 : 0) * some)));
			for (int i = 0; i < 10; i++) {
				float a = i * 0.6283f + d * 0.2f, a2 = a + 0.6283f, u = i / 5f, vv = -d * 0.16f;
				MatrixStack.Entry m = p.peek();
				ponto(b, m, MathHelper.cos(a) * r1, 0, MathHelper.sin(a) * r1, u, vv, q, 0, 1, 0);
				ponto(b, m, MathHelper.cos(a) * r2, l, MathHelper.sin(a) * r2, u, vv + 1, q2, 0, 1, 0);
				ponto(b, m, MathHelper.cos(a2) * r2, l, MathHelper.sin(a2) * r2, u + 0.2f, vv + 1, q2, 0, 1, 0);
				ponto(b, m, MathHelper.cos(a2) * r1, 0, MathHelper.sin(a2) * r1, u + 0.2f, vv, q, 0, 1, 0);
			}
		}
		for (int i = 0; i < 4; i++) { // ondas que correm pelo cone
			float q = (d * 0.11f + i * 0.25f) % 1, l = g.raio() * k * q;
			p.push();
			p.translate(0, l, 0);
			colado = false;
			fita(tex("rasgo"), (0.16f + 1.74f * q) * 0.55f, 0.2f + 1.9f * q * k, 0, 16, i % 2 == 0 ? 0xFFFFFF : cor, 0, (int) (230 * some * (1 - q * 0.7f)), 1);
			colado = true;
			p.pop();
		}
		p.pop();
	}

	/** Riscos de vento cruzando a área, com neve ou areia. */
	private static void nevasca(Golpe g, int cor, float t) {
		float fim = g.espera() + g.dura(), some = f(t / g.espera()) * f((fim - t) / 10), r = g.raio();
		Vec3d v = g.d(), l = new Vec3d(-v.z, 0, v.x);
		for (int i = 0; i < 44; i++) {
			float q = (t * (0.05f + acaso(i) * 0.03f) + acaso(i * 7)) % 1, lado = (acaso(i * 3 + 1) - 0.5f) * 2 * r, y = 0.2f + acaso(i * 5) * 4.6f;
			Vec3d o = v.multiply((q * 2 - 1) * r).add(l.multiply(lado)).add(0, y + MathHelper.sin(t * 0.2f + i) * 0.25f, 0);
			p.push();
			p.translate(o.x, o.y, o.z);
			feixe(v.multiply(1.6 + acaso(i * 11) * 2.2), 0.03f + acaso(i * 13) * 0.035f, i % 3 == 0 ? 0xFFFFFF : cor, (int) (210 * some * MathHelper.sin(q * 3.1416f)), t);
			p.pop();
		}
		p.push();
		p.translate(0, oy, 0);
		tapete(tex("seta"), (float) v.x, (float) v.z, 2.2f, -r * 0.7f, r * 0.7f, 0.05f, cor, (int) (120 * some), t * 0.14f, 4);
		p.pop();
	}

	/** Cópia transparente do chefe que atravessa a trilha. */
	private static void vulto(MinecraftClient mc, Golpe g, int cor, float t, float d) {
		if (!(mc.world.getEntityById(g.quem()) instanceof Monstro m)) return;
		float k = d < 0 ? 0 : f(d / 6), some = d < 0 ? f(t / 10) * 0.7f : 1 - f((d - 4) / 5), z = m.especie.escala();
		p.push();
		p.translate(g.d().x * k, oy, g.d().z * k);
		p.multiply(RotationAxis.POSITIVE_Y.rotationDegrees((float) Math.toDegrees(Math.atan2(g.d().x, g.d().z)) + 180));
		p.scale(-z, -z, z);
		p.translate(0, -1.501f, 0);
		Malha.de("monstro/" + m.especie.id()).desenhar(p, luz(SwordMasters.id("textures/entity/" + m.especie.id() + ".png")), CLARO, OverlayTexture.DEFAULT_UV, argb(cor, (int) (190 * some)));
		p.pop();
	}

	/** Estrelas girando em volta da cabeça. */
	private static void tonto(MinecraftClient mc, Golpe g, float t, float delta) {
		Entity x = mc.world.getEntityById(g.quem());
		if (x == null || x == mc.cameraEntity && mc.options.getPerspective().isFirstPerson()) return;
		Vec3d o = x.getLerpedPos(delta).subtract(g.pos());
		float r = 0.35f + g.raio() * 0.45f, z = 0.13f + g.raio() * 0.1f, some = f(t / 4) * f((g.dura() - t) / 6);
		boolean chefe = x instanceof Monstro;
		p.push();
		p.translate(o.x, o.y + x.getHeight() * (chefe ? 0.98f : 1) + 0.3f, o.z);
		for (int i = 0; i < 5; i++) {
			float a = t * 0.24f + i * 1.2566f;
			p.push();
			p.translate(MathHelper.cos(a) * r, MathHelper.sin(a * 2 + t * 0.1f) * 0.08f, MathHelper.sin(a) * r);
			p.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(t * 11 + i * 40));
			p.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(MathHelper.sin(t * 0.3f + i) * 20));
			estrela(z * 1.15f * some);
			p.pop();
		}
		p.pop();
	}

	/** Cinco pontas de ouro em volta de um miolo, com frente e costas inclinadas. */
	private static void estrela(float z) {
		if (z < 0.01f) return;
		VertexConsumer b = duro(tex("m_ouro"));
		MatrixStack.Entry m = p.peek();
		for (int i = 0; i < 10; i++) {
			float a = i * 0.62832f + 1.5708f, c = a + 0.62832f, r1 = i % 2 == 0 ? z : z * 0.45f, r2 = i % 2 == 0 ? z * 0.45f : z, x1 = MathHelper.cos(a) * r1, y1 = MathHelper.sin(a) * r1, x2 = MathHelper.cos(c) * r2, y2 = MathHelper.sin(c) * r2, n = (a + c) / 2, nx = MathHelper.cos(n) * 0.5f, ny = MathHelper.sin(n) * 0.5f + 0.3f;
			for (int l = -1; l < 2; l += 2) {
				ponto(b, m, 0, 0, l * z * 0.36f, 0.5f, 0.5f, 0xFFFFFFFF, nx, ny, l * 0.8f);
				ponto(b, m, x1, y1, 0, 0.5f + x1 / z / 2, 0.5f - y1 / z / 2, 0xFFFFFFFF, nx, ny, l * 0.8f);
				ponto(b, m, x2, y2, 0, 0.5f + x2 / z / 2, 0.5f - y2 / z / 2, 0xFFFFFFFF, nx, ny, l * 0.8f);
				ponto(b, m, x2, y2, 0, 0.5f + x2 / z / 2, 0.5f - y2 / z / 2, 0xFFFFFFFF, nx, ny, l * 0.8f);
			}
		}
	}

	/** Energia subindo em espiral pelo chefe enquanto ele se cura. */
	private static void cura(MinecraftClient mc, Golpe g, int cor, float t) {
		Entity x = mc.world.getEntityById(g.quem());
		if (x == null) return;
		float alto = x.getHeight() * 1.15f, r = g.raio(), some = f(t / 8) * f((g.dura() - t) / 6);
		p.push();
		p.translate(0, oy, 0);
		chao(tex("aviso"), r * 1.5f, 0.06f, cor, (int) (220 * some), t * 3);
		chao(tex("miolo"), r * 1.5f * ((t % 20) / 20), 0.05f, cor, (int) (170 * some * (1 - (t % 20) / 20)), 0);
		paredes(r * 1.05f, alto * 0.7f, cor, (int) (120 * some), t);
		for (int k = 0; k < 3; k++) for (int i = 0; i < 14; i++) {
			float q = (i / 14f + t * 0.012f) % 1, a = q * 9 + k * 2.094f + t * 0.05f, w = r * (1.05f - q * 0.35f), q2 = q + 0.076f, a2 = q2 * 9 + k * 2.094f + t * 0.05f, w2 = r * (1.05f - q2 * 0.35f);
			Vec3d de = new Vec3d(MathHelper.cos(a) * w, q * alto, MathHelper.sin(a) * w), ate = new Vec3d(MathHelper.cos(a2) * w2, q2 * alto, MathHelper.sin(a2) * w2);
			p.push();
			p.translate(de.x, de.y, de.z);
			feixe(ate.subtract(de), 0.055f + 0.05f * MathHelper.sin(q * 3.1416f), cor, (int) (225 * some * MathHelper.sin(q * 3.1416f)), t);
			p.pop();
		}
		p.pop();
	}

	/** Golpe de perto: arco da arma, garras, mordida ou pancada, na frente do monstro. */
	private static void corte(MinecraftClient mc, Golpe g, int cor, float t, float delta, Vec3d cam) {
		Entity x = mc.world.getEntityById(g.quem());
		if (x == null) return;
		Vec3d o = x.getLerpedPos(delta).subtract(g.pos());
		float some = 1 - f((t - 3) / 5), r = g.raio(), yaw = (float) Math.toDegrees(Math.atan2(g.d().x, g.d().z)), alto = x.getHeight() * 0.55f;
		p.push();
		p.translate(o.x, o.y + alto, o.z);
		p.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(yaw));
		switch (g.forma()) {
			case "garra" -> { // quatro unhas rasgando o ar, uma ao lado da outra
				p.multiply(RotationAxis.POSITIVE_Z.rotationDegrees((g.quem() + tickDe(t)) % 2 == 0 ? 24 : -24));
				float z = r * 0.92f, abre = 135 * sai(t / 3.2f);
				for (int i = 0; i < 4; i++) {
					p.push();
					p.translate((i - 1.5f) * (0.13f + z * 0.17f), 0.12f * z - Math.abs(i - 1.5f) * 0.10f * z, Math.abs(i - 1.5f) * -0.10f * z);
					p.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(90 + (i - 1.5f) * 5)); // o plano do arco fica em pé
					p.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-22));
					p.scale(1, 1, -1); // de cima para baixo, pela frente
					arco(z * (0.72f + 0.05f * (i == 0 || i == 3 ? 1 : 0)), z * 1.14f, abre, 14, cor, (int) (255 * some));
					p.pop();
				}
			}
			case "mordida" -> { // duas arcadas de dentes de verdade que se fecham
				float z = 0.30f + r * 0.20f, fecha = t < 3.2f ? 1 - entra(t / 3.2f) : 0, k = Math.max(0, some);
				if (k < 0.03f) break;
				VertexConsumer b = duro(tex("ponta_osso"));
				int tom = misto(cor, 0.45f) | 0xFF000000;
				p.translate(0, 0, r * 0.80f);
				for (int cima = -1; cima < 2; cima += 2) {
					p.push();
					p.translate(0, cima * (0.10f + 0.10f * fecha) * z, 0);
					p.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-cima * (4 + 52 * fecha)));
					for (int i = 0; i < 9; i++) {
						float a = (i - 4) * 0.36f, canino = i == 2 || i == 6 ? 1.5f : i == 4 ? 0.8f : 1 - Math.abs(i - 4) * 0.06f;
						p.push();
						p.translate(MathHelper.sin(a) * z * 0.92f, cima * z * 0.34f, MathHelper.cos(a) * z * 0.80f);
						p.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(a * 57.3f - 90));
						if (cima > 0) p.multiply(RotationAxis.POSITIVE_X.rotationDegrees(180));
						p.scale(k, k, k);
						dente(b, z * 0.52f * canino, z * 0.115f * (0.8f + canino * 0.25f), -0.16f, i * 7 + cima, tom);
						p.pop();
					}
					p.pop();
				}
			}
			case "pancada" -> {
				colado = false;
				p.translate(0, -alto + 0.08f, r);
				fita(tex("rasgo"), r * 0.5f * sai(t / 5), r * 0.95f * sai(t / 5), 0, 24, cor, 0, (int) (240 * some), 1);
				chao(tex("rachadura"), r * 0.8f, 0.01f, cor, (int) (220 * some), g.quem() * 40);
				colado = true;
			}
			default -> { // arma: arco grande, inclinado
				float abre = 170 * sai(t / 4), giro = (g.quem() + tickDe(t)) % 2 == 0 ? 48 : -48;
				p.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(giro));
				p.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-175)); // de um lado ao outro pela frente; antes ele terminava nas costas
				arco(r * 0.62f, r * 1.30f, abre, 22, cor, (int) (235 * some));
			}
		}
		p.pop();
	}

	private static int tickDe(float t) {
		return tick - (int) t;
	}

	// ---------- formas ----------
	private static int argb(int cor, int a) {
		return MathHelper.clamp(a, 0, 255) << 24 | cor & 0xFFFFFF;
	}

	/** O que é de luz não escurece conforme o lado: a normal dele aponta sempre para cima. */
	private static boolean aceso;

	/** Transparente e aceso. */
	private static VertexConsumer luz(Identifier t) {
		aceso = true;
		return tintas.getBuffer(RenderLayer.getEntityTranslucentEmissive(t));
	}

	/** Sólido, com as faces sombreadas. */
	private static VertexConsumer duro(Identifier t) {
		aceso = false;
		return tintas.getBuffer(perto ? RenderLayer.getEntityTranslucent(t) : RenderLayer.getEntityCutoutNoCull(t));
	}

	/** Desenhando no chão: o aviso nunca some. */
	private static boolean noChao;
	/** A câmera, na primeira pessoa, está dentro deste golpe: o que tem volume fica quase transparente para não tapar a vista. */
	private static boolean dentro, perto;
	private static final org.joml.Vector3f OLHO = new org.joml.Vector3f();

	/** Quem olha de dentro, ou de muito perto, enxerga através. */
	private static int limpar(MatrixStack.Entry m, float x, float y, float z, int cor) {
		float k = dentro ? 0.28f : 1;
		float d = m.getPositionMatrix().transformPosition(x, y, z, OLHO).length();
		if (d < 4) k = Math.min(k, 0.1f + 0.225f * d);
		return k >= 1 ? cor : (int) ((cor >>> 24) * k) << 24 | cor & 0xFFFFFF;
	}

	private static void ponto(VertexConsumer b, MatrixStack.Entry m, float x, float y, float z, float u, float v, int cor, float nx, float ny, float nz) {
		if (perto && !noChao) cor = limpar(m, x, y, z, cor);
		b.vertex(m, x, y, z).color(cor).texture(u, v).overlay(OverlayTexture.DEFAULT_UV).light(CLARO);
		if (aceso) b.normal(0, 1, 0);
		else b.normal(m, nx, ny, nz);
	}

	// ---------- o relevo do chão embaixo do golpe ----------
	private static Vivo vivo;
	/** Centro do desenho atual em relação à posição do golpe. */
	private static float ox, oy, oz;
	private static boolean colado = true;
	private static final float SEM = Float.NaN;

	/** Altura do chão no bloco deste ponto, contada do centro do desenho; NaN onde há parede ou buraco. */
	private static float relevo(float x, float z) {
		Vec3d o = vivo.g.pos();
		int bx = MathHelper.floor(o.x + ox + x), bz = MathHelper.floor(o.z + oz + z), i = bx - MathHelper.floor(o.x) + vivo.lado, k = bz - MathHelper.floor(o.z) + vivo.lado, n = vivo.lado * 2 + 1;
		if (i < 0 || k < 0 || i >= n || k >= n) return SEM;
		if (vivo.alturas == null) {
			vivo.alturas = new float[n * n];
			java.util.Arrays.fill(vivo.alturas, Float.MAX_VALUE);
		}
		float h = vivo.alturas[i * n + k];
		if (h == Float.MAX_VALUE) h = vivo.alturas[i * n + k] = medir(bx, o.y, bz);
		return h - oy;
	}

	private static float medir(int x, double y0, int z) {
		var w = MinecraftClient.getInstance().world;
		var q = new BlockPos.Mutable();
		int topo = MathHelper.floor(y0 + 0.01) + 1;
		for (int y = topo; y > topo - 6; y--) {
			BlockState s = w.getBlockState(q.set(x, y, z));
			if (s.isAir()) continue;
			var f = s.isIn(net.minecraft.registry.tag.BlockTags.SNOW) || s.isIn(net.minecraft.registry.tag.BlockTags.WOOL_CARPETS) ? s.getOutlineShape(w, q) : s.getCollisionShape(w, q);
			double h = f.isEmpty() ? s.getFluidState().isEmpty() ? 0 : s.getFluidState().getHeight(w, q) : f.getMax(net.minecraft.util.math.Direction.Axis.Y);
			if (h <= 0) continue;
			return y == topo && h > 0.6 ? SEM : (float) (y + h - y0);
		}
		return SEM;
	}

	private static float chaoEm(float x, float z) {
		float h = relevo(x, z);
		return Float.isNaN(h) ? 0 : h;
	}

	/** Muda o centro do desenho (e a altura dele) dentro do mesmo golpe. */
	private static void centro(double x, double z) {
		ox = (float) x;
		oz = (float) z;
		oy = 0;
		oy = chaoEm(0, 0);
	}

	private static final float[][] CORTE = new float[2][4 * 12];

	/** Deitado no chão, girando; acompanha degraus, neve e tapetes. */
	private static void chao(Identifier t, float r, float y, int cor, int a, float giro) {
		noChao = true;
		deitar(t, r, y, cor, a, giro);
		noChao = false;
	}

	private static void deitar(Identifier t, float r, float y, int cor, int a, float giro) {
		if (r <= 0.01f || a < 4) return;
		VertexConsumer b = luz(veste(t, cor));
		MatrixStack.Entry m = p.peek();
		int c = tinta(argb(cor, a));
		float g = giro * 0.017453f, co = MathHelper.cos(g) / (2 * r), si = MathHelper.sin(g) / (2 * r), alcance = r * (Math.abs(MathHelper.cos(g)) + Math.abs(MathHelper.sin(g)));
		boolean plano = !colado;
		if (colado) {
			plano = true;
			for (float x = -alcance; plano && x < alcance + 1; x++) for (float z = -alcance; z < alcance + 1; z++) {
				float h = relevo(Math.min(x, alcance), Math.min(z, alcance));
				if (!(Math.abs(h) < 0.02f)) {
					plano = false;
					break;
				}
			}
		}
		if (plano) {
			float k = 2 * r * r, dx = co * k, dz = si * k;
			ponto(b, m, -dx - dz, y, dx * -1 + dz, 0, 0, c, 0, 1, 0);
			ponto(b, m, -dx + dz, y, dz + dx, 0, 1, c, 0, 1, 0);
			ponto(b, m, dx + dz, y, dx - dz, 1, 1, c, 0, 1, 0);
			ponto(b, m, dx - dz, y, -dz - dx, 1, 0, c, 0, 1, 0);
			return;
		}
		double bx = vivo.g.pos().x + ox, bz = vivo.g.pos().z + oz;
		for (int i = MathHelper.floor(bx - alcance); i <= MathHelper.floor(bx + alcance); i++) for (int k = MathHelper.floor(bz - alcance); k <= MathHelper.floor(bz + alcance); k++) {
			float x = (float) (i - bx), z = (float) (k - bz), h = relevo(x + 0.5f, z + 0.5f);
			if (Float.isNaN(h)) continue;
			float[] de = CORTE[0], para = CORTE[1];
			int n = 4;
			for (int q = 0; q < 4; q++) {
				float px = x + (q == 2 || q == 3 ? 1 : 0), pz = z + (q == 1 || q == 2 ? 1 : 0);
				de[q * 4] = px;
				de[q * 4 + 1] = pz;
				de[q * 4 + 2] = 0.5f + px * co - pz * si;
				de[q * 4 + 3] = 0.5f + px * si + pz * co;
			}
			for (int lado = 0; lado < 4 && n > 0; lado++) { // corta o bloco na borda da imagem
				int e = 2 + (lado >> 1), novo = 0;
				boolean max = (lado & 1) == 1;
				for (int q = 0; q < n; q++) {
					int w = (q + 1) % n;
					float v1 = max ? 1 - de[q * 4 + e] : de[q * 4 + e], v2 = max ? 1 - de[w * 4 + e] : de[w * 4 + e];
					if (v1 >= 0) System.arraycopy(de, q * 4, para, novo++ * 4, 4);
					if (v1 >= 0 != v2 >= 0) {
						float f = v1 / (v1 - v2);
						for (int s = 0; s < 4; s++) para[novo * 4 + s] = de[q * 4 + s] + (de[w * 4 + s] - de[q * 4 + s]) * f;
						novo++;
					}
				}
				n = novo;
				float[] troca = de;
				de = para;
				para = troca;
			}
			for (int q = 1; q + 1 < n; q += 2) for (int w : new int[]{0, q, q + 1, Math.min(q + 2, n - 1)}) ponto(b, m, de[w * 4], h + y, de[w * 4 + 1], de[w * 4 + 2], de[w * 4 + 3], c, 0, 1, 0);
		}
	}

	private static void chaoVirado(Identifier t, float r, float y, int cor, int a, float giro) {
		p.push();
		p.multiply(RotationAxis.POSITIVE_X.rotationDegrees(180));
		chao(t, r, -y, cor, a, -giro);
		p.pop();
	}

	/** Marca de rachadura que esfria devagar. */
	private static void marca(float r, int cor, float d) {
		entulho(r * 0.72f, d, (int) (r * 100), 9);
		chao(tex("rachadura"), r * sai(d / 3), 0.05f, cor, (int) (255 * (1 - f((d - 8) / 20))), 0);
	}

	private static void placa(VertexConsumer b, float x, float y, int cor) {
		retangulo(b, -x, -y, x, y, 0, 0, 1, 1, cor, true);
	}

	private static void retangulo(VertexConsumer b, float x1, float y1, float x2, float y2, float u1, float v1, float u2, float v2, int cor) {
		retangulo(b, x1, y1, x2, y2, u1, v1, u2, v2, cor, false);
	}

	/** Em pé, dos dois lados. "topo" = v1 em cima. */
	private static void retangulo(VertexConsumer b, float x1, float y1, float x2, float y2, float u1, float v1, float u2, float v2, int cor, boolean topo) {
		MatrixStack.Entry m = p.peek();
		float a = topo ? v2 : v1, c = topo ? v1 : v2;
		ponto(b, m, x1, y1, 0, u1, a, cor, 0, 1, 0);
		ponto(b, m, x2, y1, 0, u2, a, cor, 0, 1, 0);
		ponto(b, m, x2, y2, 0, u2, c, cor, 0, 1, 0);
		ponto(b, m, x1, y2, 0, u1, c, cor, 0, 1, 0);
		ponto(b, m, x1, y2, 0, u1, c, cor, 0, 1, 0);
		ponto(b, m, x2, y2, 0, u2, c, cor, 0, 1, 0);
		ponto(b, m, x2, y1, 0, u2, a, cor, 0, 1, 0);
		ponto(b, m, x1, y1, 0, u1, a, cor, 0, 1, 0);
	}

	/** Tira no chão na direção (dx, dz), de z1 a z2, subindo e descendo com ele. */
	private static void tapete(Identifier t, float dx, float dz, float l, float z1, float z2, float y, int cor, int a, float corre, float tile) {
		if (z2 - z1 < 0.02f || a < 4) return;
		VertexConsumer b = luz(veste(t, cor));
		MatrixStack.Entry m = p.peek();
		int c = tinta(argb(cor, a)), faixas = Math.max(1, Math.round(l * 2));
		for (float z = z1; z < z2; z += 0.5f) for (int f = 0; f < faixas; f++) {
			float e = Math.min(z2, z + 0.5f), x1 = -l + 2 * l * f / faixas, x2 = -l + 2 * l * (f + 1) / faixas, xm = (x1 + x2) / 2, zm = (z + e) / 2, h = relevo(dz * xm + dx * zm, -dx * xm + dz * zm);
			if (Float.isNaN(h)) continue;
			float u1 = (float) f / faixas, u2 = (float) (f + 1) / faixas, v1 = -z / tile + corre, v2 = -e / tile + corre;
			h += y;
			ponto(b, m, dz * x1 + dx * z, h, -dx * x1 + dz * z, u1, v1, c, 0, 1, 0);
			ponto(b, m, dz * x1 + dx * e, h, -dx * x1 + dz * e, u1, v2, c, 0, 1, 0);
			ponto(b, m, dz * x2 + dx * e, h, -dx * x2 + dz * e, u2, v2, c, 0, 1, 0);
			ponto(b, m, dz * x2 + dx * z, h, -dx * x2 + dz * z, u2, v1, c, 0, 1, 0);
		}
	}

	/** Tira solta para +z, de z1 a z2. */
	private static void tapete(Identifier t, float l, float z1, float z2, float y, int cor, int a, float corre, float tile) {
		if (z2 - z1 < 0.02f || a < 4) return;
		VertexConsumer b = luz(veste(t, cor));
		MatrixStack.Entry m = p.peek();
		int c = tinta(argb(cor, a));
		float v1 = -(z1 / tile) + corre, v2 = -(z2 / tile) + corre;
		ponto(b, m, -l, y, z1, 0, v1, c, 0, 1, 0);
		ponto(b, m, -l, y, z2, 0, v2, c, 0, 1, 0);
		ponto(b, m, l, y, z2, 1, v2, c, 0, 1, 0);
		ponto(b, m, l, y, z1, 1, v1, c, 0, 1, 0);
		ponto(b, m, l, y, z1, 1, v1, c, 0, 1, 0);
		ponto(b, m, l, y, z2, 1, v2, c, 0, 1, 0);
		ponto(b, m, -l, y, z2, 0, v2, c, 0, 1, 0);
		ponto(b, m, -l, y, z1, 0, v1, c, 0, 1, 0);
	}

	private static void fita(Identifier t, float r1, float r2, float y, int n, int cor, int a1, int a2, float voltas) {
		setor(t, r1, r2, y, 0, 6.2832f, n, cor, a1, a2);
	}

	/** Pedaço de anel deitado; a1 e a2 são a força na borda de dentro e na de fora. */
	private static void setor(Identifier t, float r1, float r2, float y, float a0, float abre, int n, int cor, int a1, int a2) {
		if (r2 - r1 < 0.01f || a1 < 4 && a2 < 4) return;
		vestiu = false;
		VertexConsumer b = luz(r2 - r1 < 0.5f && t == tex("feixe") ? t : veste(t, cor)); // as bordas dos avisos ficam lisas, para ler de longe
		if (vestiu) cor = 0xFFFFFF;
		MatrixStack.Entry m = p.peek();
		float du = abre * r2 / 2f / n, vv = r2 - r1 < 1 ? r2 - r1 : MathHelper.clamp((r2 - r1) / 2, 1, 8);
		int faixas = colado ? Math.max(1, MathHelper.ceil((r2 - r1) / 1.5f)) : 1;
		for (int k = 0; k < faixas; k++) {
			float f1 = (float) k / faixas, f2 = (float) (k + 1) / faixas, q1 = MathHelper.lerp(f1, r1, r2), q2 = MathHelper.lerp(f2, r1, r2), v1 = MathHelper.lerp(f1, vv, 0.02f), v2 = MathHelper.lerp(f2, vv, 0.02f);
			int c1 = argb(cor, (int) MathHelper.lerp(f1, a1, a2)), c2 = argb(cor, (int) MathHelper.lerp(f2, a1, a2));
			for (int i = 0; i < n; i++) {
				float a = a0 + abre * i / n, q = a0 + abre * (i + 1) / n, u = i * du, h = y;
				if (colado) {
					float d = (a + q) / 2, rm = (q1 + q2) / 2;
					h += relevo(MathHelper.cos(d) * rm, MathHelper.sin(d) * rm);
					if (Float.isNaN(h)) continue;
				}
				ponto(b, m, MathHelper.cos(a) * q1, h, MathHelper.sin(a) * q1, u, v1, c1, 0, 1, 0);
				ponto(b, m, MathHelper.cos(q) * q1, h, MathHelper.sin(q) * q1, u + du, v1, c1, 0, 1, 0);
				ponto(b, m, MathHelper.cos(q) * q2, h, MathHelper.sin(q) * q2, u + du, v2, c2, 0, 1, 0);
				ponto(b, m, MathHelper.cos(a) * q2, h, MathHelper.sin(a) * q2, u, v2, c2, 0, 1, 0);
			}
		}
	}

	/** Lâmina de luz em arco, começando em +x: um gume com barriga dos dois lados, não uma fita. */
	private static void arco(float r1, float r2, float graus, int n, int cor, int a) {
		if (graus < 2 || a < 4) return;
		VertexConsumer b = luz(veste(tex("rasgo"), cor));
		if (vestiu) cor = 0xFFFFFF;
		MatrixStack.Entry m = p.peek();
		float g = graus * 0.017453f;
		int sombra = (cor >> 17 & 0x7F) * 3 / 2 << 16 | (cor >> 9 & 0x7F) * 3 / 2 << 8 | (cor >> 1 & 0x7F) * 3 / 2;
		float[] x = {0, 0.30f, 1}, tv = {0.03f, 0.38f, 0.97f}; // fio, lombo e o lado de dentro
		for (int i = 0; i < n; i++) {
			float k1 = (float) i / n, k2 = (float) (i + 1) / n, q1 = -k1 * g, q2 = -k2 * g, f1 = MathHelper.sin(k1 * 3.1416f), f2 = MathHelper.sin(k2 * 3.1416f), l1 = (r2 - r1) * f1, l2 = (r2 - r1) * f2, c1 = MathHelper.cos(q1), s1 = MathHelper.sin(q1), c2 = MathHelper.cos(q2), s2 = MathHelper.sin(q2);
			int a1 = (int) (a * (0.25f + 0.75f * k1)), a2 = (int) (a * (0.25f + 0.75f * k2));
			for (int lado = -1; lado < 2; lado += 2) for (int j = 0; j < 2; j++) {
				float h1 = lado * 0.13f, y1 = j == 0 ? 0 : h1 * l1, y2 = j == 0 ? 0 : h1 * l2, y3 = j == 0 ? h1 * l1 : 0, y4 = j == 0 ? h1 * l2 : 0;
				int d1 = argb(lado > 0 ? cor : sombra, a1), d2 = argb(lado > 0 ? cor : sombra, a2);
				ponto(b, m, c1 * (r2 - l1 * x[j]), y1, s1 * (r2 - l1 * x[j]), k1, tv[j], d1, 0, 1, 0);
				ponto(b, m, c1 * (r2 - l1 * x[j + 1]), y3, s1 * (r2 - l1 * x[j + 1]), k1, tv[j + 1], d1, 0, 1, 0);
				ponto(b, m, c2 * (r2 - l2 * x[j + 1]), y4, s2 * (r2 - l2 * x[j + 1]), k2, tv[j + 1], d2, 0, 1, 0);
				ponto(b, m, c2 * (r2 - l2 * x[j]), y2, s2 * (r2 - l2 * x[j]), k2, tv[j], d2, 0, 1, 0);
			}
		}
	}

	private static void caixa(VertexConsumer b, float x, float y, float z, float hx, float hy, float hz, int cor) {
		MatrixStack.Entry m = p.peek();
		float a = Math.min(1, hx * 2), c = Math.min(1, hy * 2), d = Math.min(1, hz * 2), x1 = x - hx, x2 = x + hx, y1 = y - hy, y2 = y + hy, z1 = z - hz, z2 = z + hz;
		face(b, m, x1, y1, z1, x1, y2, z1, x2, y2, z1, x2, y1, z1, a, c, cor, 0, 0, -1);
		face(b, m, x2, y1, z2, x2, y2, z2, x1, y2, z2, x1, y1, z2, a, c, cor, 0, 0, 1);
		face(b, m, x1, y1, z2, x1, y2, z2, x1, y2, z1, x1, y1, z1, d, c, cor, -1, 0, 0);
		face(b, m, x2, y1, z1, x2, y2, z1, x2, y2, z2, x2, y1, z2, d, c, cor, 1, 0, 0);
		face(b, m, x1, y2, z1, x1, y2, z2, x2, y2, z2, x2, y2, z1, a, d, cor, 0, 1, 0);
		face(b, m, x1, y1, z2, x1, y1, z1, x2, y1, z1, x2, y1, z2, a, d, cor, 0, -1, 0);
	}

	private static void face(VertexConsumer b, MatrixStack.Entry m, float ax, float ay, float az, float bx, float by, float bz, float cx, float cy, float cz, float dx, float dy, float dz, float u, float v, int cor, float nx, float ny, float nz) {
		ponto(b, m, ax, ay, az, 0, v, cor, nx, ny, nz);
		ponto(b, m, bx, by, bz, 0, 0, cor, nx, ny, nz);
		ponto(b, m, cx, cy, cz, u, 0, cor, nx, ny, nz);
		ponto(b, m, dx, dy, dz, u, v, cor, nx, ny, nz);
	}

	// ---------- as pontas: cristal, pedra, garra, jato, redemoinho ou lâmina, conforme o elemento ----------
	private enum Forma { CRISTAL, PEDRA, GARRA, JATO, REDEMOINHO, LAMINA }

	/** Uma ponta à espera de ser desenhada: juntas por textura, custam muito menos. */
	private record Ponta(org.joml.Matrix4f onde, org.joml.Matrix3f normal, Elemento e, Forma forma, float alto, float largo, int s, float idade, boolean perto, boolean dentro, boolean solta) {}

	private static final List<Ponta> FILA = new ArrayList<>();
	/** Altura e largura de cada perfil, do pé à ponta. */
	private static final float[] CRISTAL = {-0.06f, 0.62f, 0.16f, 1, 0.66f, 0.80f, 1, 0}, PEDRA = {-0.06f, 1.1f, 0.22f, 0.92f, 0.52f, 0.70f, 0.80f, 0.36f, 1, 0.05f}, GARRA = {-0.06f, 1, 0.2f, 0.88f, 0.42f, 0.68f, 0.64f, 0.45f, 0.84f, 0.22f, 1, 0}, DENTE = {-0.10f, 0, 0.04f, 0.90f, 0.28f, 0.92f, 0.58f, 0.62f, 0.84f, 0.26f, 1, 0}, LAMINA = {-0.06f, 0.92f, 0.70f, 1, 0.86f, 0.70f, 1, 0};
	private static float idadeAgora;

	private static Forma forma(Elemento e) {
		return switch (e) {
			case TERRA, FOGO -> Forma.PEDRA;
			case VENENO, SANGUE, SOMBRA, WITHER -> Forma.GARRA;
			case AGUA -> Forma.JATO;
			case VENTO -> Forma.REDEMOINHO;
			case TRINDADE -> Forma.LAMINA;
			default -> Forma.CRISTAL;
		};
	}

	private static boolean arde(Elemento e) {
		return e == Elemento.FOGO || e == Elemento.DRAGAO || e == Elemento.SOMBRA || e == Elemento.VAZIO;
	}

	private static void guarda(Elemento e, Forma f, float alto, float largo, int s, boolean solta) {
		var m = p.peek();
		FILA.add(new Ponta(new org.joml.Matrix4f(m.getPositionMatrix()), new org.joml.Matrix3f(m.getNormalMatrix()), e, f, alto, largo, s, idadeAgora, perto, dentro, solta));
	}

	/** O que sai do chão: a forma e a pele são do elemento. */
	private static void espinho(Elemento e, float alto, float largo, float tomba, float yaw) {
		if (alto < 0.05f) return;
		yaw = MathHelper.floorMod(yaw, 360); // a semente é enorme: sem isto, os senos perdem a precisão e a forma se desmancha
		p.push();
		p.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-yaw));
		p.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-tomba));
		guarda(e, forma(e), alto, largo * 0.56f, (int) (yaw * 13 + largo * 101), false);
		p.pop();
	}

	/** Todas as pontas deste quadro, uma textura de cada vez: a pele, o que acende nela e o que arde em volta. */
	private static void soltarPontas() {
		if (FILA.isEmpty()) return;
		FILA.sort(java.util.Comparator.comparing(Ponta::e));
		for (int passe = 0; passe < 3; passe++) for (Ponta q : FILA) {
			perto = q.perto;
			dentro = q.dentro;
			p.push();
			p.peek().getPositionMatrix().set(q.onde);
			p.peek().getNormalMatrix().set(q.normal);
			String el = q.e.id();
			switch (q.forma) {
				case JATO -> {
					if (passe == 2) jato(q, tex("feixe_" + el + "_" + ((int) (q.idade / 1.5f) & 3)));
				}
				case REDEMOINHO -> {
					if (passe == 2) redemoinho(q, tex("feixe_" + el + "_" + ((int) (q.idade / 1.5f) & 3)));
				}
				default -> {
					if (passe == 0) corpoDe(q, duro(tex("ponta_" + el)), 1, 0xFFFFFFFF);
					else if (passe == 1) {
						if (q.e != Elemento.TERRA && q.e != Elemento.WITHER) corpoDe(q, luz(tex("ponta_" + el + "_luz")), 1.02f, argb(0xFFFFFF, (int) (205 + 50 * MathHelper.sin(q.idade * 0.7f + q.s))));
					} else if (arde(q.e) && q.solta) { // no ar, o fogo fica para trás da ponta
						p.translate(0, q.alto * 0.85f, 0);
						p.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(180));
						chama(q.e, q.largo * 1.7f, q.alto * (q.forma == Forma.LAMINA ? 1 : 1.5f), q.idade, q.s, q.forma == Forma.LAMINA ? 150 : 215);
					} else if (arde(q.e)) chama(q.e, q.largo * (q.e == Elemento.FOGO ? 2.3f : 1.9f), q.alto * (q.e == Elemento.FOGO ? 1.45f : 1.1f), q.idade, q.s, q.e == Elemento.FOGO ? 245 : 170);
				}
			}
			p.pop();
		}
		FILA.clear();
		perto = dentro = false;
	}

	private static void corpoDe(Ponta q, VertexConsumer b, float mais, int cor) {
		switch (q.forma) {
			case PEDRA -> {
				float alto = q.e == Elemento.FOGO && !q.solta ? q.alto * 0.72f : q.alto;
				prisma(b, PEDRA, 5, alto, q.largo * mais, 0.10f, 0.42f, 1, q.s, cor);
				if (!q.solta) lascas(b, q, PEDRA, 5, alto, mais, 0.42f, cor);
			}
			case GARRA -> {
				prisma(b, GARRA, 6, q.alto, q.largo * 0.92f * mais, q.solta ? 0 : 0.30f, 0.12f, 1, q.s, cor);
				if (!q.solta) lascas(b, q, GARRA, 6, q.alto, mais, 0.12f, cor);
			}
			case LAMINA -> prisma(b, LAMINA, 4, q.alto, q.largo * mais, 0, 0, 0.30f, q.s, cor);
			default -> {
				prisma(b, CRISTAL, 6, q.alto, q.largo * 0.94f * mais, 0, 0.14f, 1, q.s, cor);
				if (!q.solta) lascas(b, q, CRISTAL, 6, q.alto, mais, 0.14f, cor);
			}
		}
	}

	/** Duas ou três pontas menores nascendo do mesmo pé. */
	private static void lascas(VertexConsumer b, Ponta q, float[] perfil, int lados, float alto, float mais, float torto, int cor) {
		int n = 2 + (q.s & 1);
		for (int i = 0; i < n; i++) {
			float k = 0.34f + 0.26f * acaso(q.s + i * 17);
			p.push();
			p.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(i * 360f / n + 70 * acaso(q.s + i * 5)));
			p.translate(q.largo * 0.55f, 0, 0);
			p.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-22 - 20 * acaso(q.s + i * 11)));
			prisma(b, perfil, lados, alto * k, q.largo * (0.40f + 0.3f * k) * mais, perfil == GARRA ? 0.25f : 0, torto, 1, q.s + i * 31, cor);
			p.pop();
		}
	}

	/** Um sólido facetado que afina: curva empurra a ponta para o lado, torto desiguala os cantos, chato aperta a espessura. */
	private static void prisma(VertexConsumer b, float[] perfil, int lados, float alto, float r, float curva, float torto, float chato, int s, int cor) {
		MatrixStack.Entry m = p.peek();
		for (int j = 0; j + 3 < perfil.length; j += 2) {
			float h1 = perfil[j] * alto, h2 = perfil[j + 2] * alto, k1 = perfil[j], k2 = perfil[j + 2], d1 = curva * alto * k1 * Math.abs(k1), d2 = curva * alto * k2 * k2, v1 = Math.min(1, (alto - h1) / 2.4f), v2 = Math.min(1, (alto - h2) / 2.4f);
			for (int i = 0; i < lados; i++) {
				float a = i * 6.2832f / lados, c = (i + 1) * 6.2832f / lados, meio = (a + c) / 2;
				float r1 = r * perfil[j + 1] * canto(s, i, j, torto, lados), r2 = r * perfil[j + 1] * canto(s, i + 1, j, torto, lados), r3 = r * perfil[j + 3] * canto(s, i + 1, j + 2, torto, lados), r4 = r * perfil[j + 3] * canto(s, i, j + 2, torto, lados);
				float nx = MathHelper.cos(meio) * chato, nz = MathHelper.sin(meio), ny = 0.55f + r * (perfil[j + 1] - perfil[j + 3]) / Math.max(0.05f, h2 - h1), n = MathHelper.sqrt(nx * nx + ny * ny + nz * nz), u1 = (float) i / lados, u2 = (float) (i + 1) / lados;
				nx /= n;
				ny /= n;
				nz /= n;
				ponto(b, m, d1 + MathHelper.cos(a) * r1, h1, MathHelper.sin(a) * r1 * chato, u1, v1, cor, nx, ny, nz);
				ponto(b, m, d2 + MathHelper.cos(a) * r4, h2, MathHelper.sin(a) * r4 * chato, u1, v2, cor, nx, ny, nz);
				ponto(b, m, d2 + MathHelper.cos(c) * r3, h2, MathHelper.sin(c) * r3 * chato, u2, v2, cor, nx, ny, nz);
				ponto(b, m, d1 + MathHelper.cos(c) * r2, h1, MathHelper.sin(c) * r2 * chato, u2, v1, cor, nx, ny, nz);
			}
		}
	}

	private static float canto(int s, int i, int j, float torto, int lados) {
		return 1 + (acaso(s + i % lados * 7 + j * 3) - 0.5f) * 2 * torto;
	}

	/** Água que irrompe: a coluna engrossa e afina, e em cima se abre e cai. */
	private static void jato(Ponta q, Identifier t) {
		VertexConsumer b = luz(t);
		MatrixStack.Entry m = p.peek();
		int n = 8;
		for (int c = 0; c < 2; c++) {
			float[] h = {0, 0.16f, 0.42f, 0.72f, 0.92f, 1, 0.90f}, r = {1.35f, 0.92f, 0.72f, 0.66f, 0.74f, 0.98f, 1.42f};
			float z = c == 0 ? 1 : 0.62f;
			for (int j = 0; j + 1 < h.length; j++) {
				int a1 = argb(0xFFFFFF, j == 5 ? 200 : 235), a2 = argb(0xFFFFFF, j == 5 ? 0 : 235);
				float o1 = 1 + 0.12f * MathHelper.sin(q.idade * 1.3f + j * 1.9f + q.s), o2 = 1 + 0.12f * MathHelper.sin(q.idade * 1.3f + j * 1.9f + 1.9f + q.s), v1 = -h[j] * q.alto / 2 + q.idade * 0.16f, v2 = v1 - Math.abs(h[j + 1] - h[j]) * q.alto / 2;
				for (int i = 0; i < n; i++) {
					float a = i * 6.2832f / n + c * 0.4f, d = a + 6.2832f / n, r1 = q.largo * r[j] * z * o1, r2 = q.largo * r[j + 1] * z * o2, u1 = i / 4f, u2 = u1 + 0.25f;
					ponto(b, m, MathHelper.cos(a) * r1, h[j] * q.alto, MathHelper.sin(a) * r1, u1, v1, a1, 0, 1, 0);
					ponto(b, m, MathHelper.cos(a) * r2, h[j + 1] * q.alto, MathHelper.sin(a) * r2, u1, v2, a2, 0, 1, 0);
					ponto(b, m, MathHelper.cos(d) * r2, h[j + 1] * q.alto, MathHelper.sin(d) * r2, u2, v2, a2, 0, 1, 0);
					ponto(b, m, MathHelper.cos(d) * r1, h[j] * q.alto, MathHelper.sin(d) * r1, u2, v1, a1, 0, 1, 0);
				}
			}
		}
	}

	/** Vento que se enrola: cones abertos em cima, rodando um dentro do outro. */
	private static void redemoinho(Ponta q, Identifier t) {
		VertexConsumer b = luz(t);
		MatrixStack.Entry m = p.peek();
		int n = 10;
		for (int c = 0; c < 2; c++) for (int j = 0; j < 5; j++) {
			float k1 = j / 5f, k2 = (j + 1) / 5f, z = c == 0 ? 1 : 0.6f, w = q.idade * (c == 0 ? 0.55f : -0.8f) + q.s;
			float r1 = q.largo * z * (0.6f + 2.5f * k1 * k1), r2 = q.largo * z * (0.6f + 2.5f * k2 * k2), x1 = 0.14f * k1 * MathHelper.sin(q.idade * 0.5f + k1 * 5), x2 = 0.14f * k2 * MathHelper.sin(q.idade * 0.5f + k2 * 5);
			int a1 = argb(0xFFFFFF, (int) (250 * (1 - k1 * 0.75f))), a2 = argb(0xFFFFFF, (int) (250 * (1 - k2 * 0.95f)));
			for (int i = 0; i < n; i++) { // a textura vai deitada: os riscos dão a volta no cone
				float a = i * 6.2832f / n + w + k1 * 1.4f, d = a + 6.2832f / n, a3 = i * 6.2832f / n + w + k2 * 1.4f, d3 = a3 + 6.2832f / n, v1 = i / 5f, v2 = v1 + 0.2f;
				ponto(b, m, x1 + MathHelper.cos(a) * r1, k1 * q.alto, MathHelper.sin(a) * r1, k1 * 1.5f, v1, a1, 0, 1, 0);
				ponto(b, m, x2 + MathHelper.cos(a3) * r2, k2 * q.alto, MathHelper.sin(a3) * r2, k2 * 1.5f, v1, a2, 0, 1, 0);
				ponto(b, m, x2 + MathHelper.cos(d3) * r2, k2 * q.alto, MathHelper.sin(d3) * r2, k2 * 1.5f, v2, a2, 0, 1, 0);
				ponto(b, m, x1 + MathHelper.cos(d) * r1, k1 * q.alto, MathHelper.sin(d) * r1, k1 * 1.5f, v2, a1, 0, 1, 0);
			}
		}
	}

	/** Labareda com volume: línguas que nascem gordas, sobem torcendo, afinam e se soltam. Nenhuma é uma folha plana. */
	private static void chama(Elemento e, float largo, float alto, float idade, int s, int a) {
		VertexConsumer b = luz(tex("feixe_" + e.id() + "_" + ((int) (idade / 1.6f) & 3)));
		MatrixStack.Entry m = p.peek();
		int linguas = 6, lados = 6, n = 7;
		for (int i = 0; i <= linguas; i++) {
			boolean meio = i == linguas; // a do meio fica sempre acesa
			float q = meio ? 0.55f + 0.08f * MathHelper.sin(idade * 0.6f + s) : (idade * (0.055f + 0.02f * acaso(s + i * 3)) + acaso(s + i * 7)) % 1, vida = meio ? 1 : MathHelper.sin(q * 3.1416f);
			float ang = i * 2.4f + s % 7, fora = meio ? 0 : largo * 0.42f, h = alto * (meio ? 0.92f : 0.34f + 0.42f * acaso(s + i * 11)) * (0.55f + 0.45f * vida), r = largo * (meio ? 0.44f : 0.30f) * (0.4f + 0.6f * vida), pe = meio ? -0.06f * alto : alto * 0.55f * q * q - 0.05f * alto;
			float ox = MathHelper.cos(ang) * fora, oz = MathHelper.sin(ang) * fora;
			for (int camada = 0; camada < 2; camada++) { // por fora a cor cheia; por dentro o miolo claro
				float z = camada == 0 ? 1 : 0.52f;
				float[] ax = new float[n + 1], ay = new float[n + 1], az = new float[n + 1], ar = new float[n + 1];
				for (int j = 0; j <= n; j++) {
					float k = (float) j / n, mexe = largo * 0.34f * k * k;
					ax[j] = ox * (1 - 0.55f * k) + mexe * MathHelper.sin(idade * 0.55f - k * 4.2f + i * 1.9f);
					az[j] = oz * (1 - 0.55f * k) + mexe * MathHelper.cos(idade * 0.47f - k * 3.6f + i * 2.7f);
					ay[j] = pe + h * k * (camada == 0 ? 1 : 0.72f);
					ar[j] = r * z * (float) (Math.pow(k + 0.10f, 0.45f) * Math.pow(1 - k, 0.85f) * 1.55f) * (1 + 0.16f * MathHelper.sin(idade * 0.9f - k * 9 + i));
				}
				for (int j = 0; j < n; j++) {
					float k1 = (float) j / n, k2 = (float) (j + 1) / n;
					int c1 = calor(k1, camada, (int) (a * Math.min(1, vida * 1.6f))), c2 = calor(k2, camada, (int) (a * Math.min(1, vida * 1.6f)));
					for (int l = 0; l < lados; l++) {
						float g1 = l * 6.2832f / lados + k1 * 1.1f, g2 = g1 + 6.2832f / lados, g3 = l * 6.2832f / lados + k2 * 1.1f, g4 = g3 + 6.2832f / lados, u1 = l / 3f, u2 = u1 + 1 / 3f, v1 = (k1 * h) / 2 * -1 + idade * 0.09f + i * 0.3f, v2 = v1 - h / n / 2;
						ponto(b, m, ax[j] + MathHelper.cos(g1) * ar[j], ay[j], az[j] + MathHelper.sin(g1) * ar[j], u1, v1, c1, 0, 1, 0);
						ponto(b, m, ax[j + 1] + MathHelper.cos(g3) * ar[j + 1], ay[j + 1], az[j + 1] + MathHelper.sin(g3) * ar[j + 1], u1, v2, c2, 0, 1, 0);
						ponto(b, m, ax[j + 1] + MathHelper.cos(g4) * ar[j + 1], ay[j + 1], az[j + 1] + MathHelper.sin(g4) * ar[j + 1], u2, v2, c2, 0, 1, 0);
						ponto(b, m, ax[j] + MathHelper.cos(g2) * ar[j], ay[j], az[j] + MathHelper.sin(g2) * ar[j], u2, v1, c1, 0, 1, 0);
					}
				}
			}
		}
	}

	/** Do pé claro à ponta que escurece e some. */
	private static int calor(float k, int camada, int a) {
		int v = camada == 1 ? 255 : (int) (255 - 70 * k * k);
		return argb(v << 16 | v << 8 | v, (int) (a * (k < 0.55f ? 1 : 1 - (k - 0.55f) / 0.45f) * (camada == 1 ? 0.95f : 0.82f)));
	}

	/** Um dente: marfim facetado, com a raiz mais escura. */
	private static void dente(VertexConsumer b, float alto, float r, float curva, int s, int cor) {
		prisma(b, DENTE, 6, alto, r, curva, 0.05f, 0.8f, s, cor);
	}

	/** Pedaços do próprio chão que o golpe arrancou: saltam, ficam de pé em volta da cratera e afundam. */
	private static void entulho(float r, float d, int s, int n) {
		if (d < 0 || d > 15 || vivo == null) return;
		MinecraftClient mc = MinecraftClient.getInstance();
		var q = new BlockPos.Mutable();
		float k = d < 3 ? sai(d / 3) : d > 10 ? 1 - entra((d - 10) / 5) : 1, pula = d < 4 ? MathHelper.sin(d / 4 * 3.1416f) * 0.35f : 0;
		for (int i = 0; i < n; i++) {
			float a = i * 6.2832f / n + acaso(s + i * 5) * 0.7f, z = r * (0.80f + 0.32f * acaso(s + i * 9)), x = MathHelper.cos(a) * z, w = MathHelper.sin(a) * z, t = (0.26f + 0.24f * acaso(s + i * 13)) * Math.min(1.25f, 0.6f + r * 0.22f), h = relevo(x, w);
			if (Float.isNaN(h)) continue;
			BlockState b = mc.world.getBlockState(q.set(vivo.g.pos().x + ox + x, vivo.g.pos().y + oy + h - 0.3, vivo.g.pos().z + oz + w));
			if (b.isAir() || b.getRenderType() != BlockRenderType.MODEL || !b.isSolidBlock(mc.world, q)) continue;
			int claro = WorldRenderer.getLightmapCoordinates(mc.world, q.up());
			p.push();
			p.translate(x, h + t * 0.28f * k - (1 - k) * t + pula * (0.4f + acaso(s + i)), w);
			p.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-a * 57.3f));
			p.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-28 - 34 * acaso(s + i * 17)));
			p.multiply(RotationAxis.POSITIVE_X.rotationDegrees((acaso(s + i * 19) - 0.5f) * 50));
			p.scale(t, t * 1.15f, t);
			p.translate(-0.5, -0.5, -0.5);
			mc.getBlockRenderManager().renderBlockAsEntity(b, p, tintas, claro, OverlayTexture.DEFAULT_UV);
			p.pop();
		}
	}

	private static final Map<String, Identifier> ESPADAS = new HashMap<>();

	/** A espada do mod, gigante e de ponta para baixo: o modelo do elemento, no nível que a semente sortear. */
	private static void espada(Elemento e, float z, int s) {
		// a do Vazio é uma foice, que não cai de ponta: no lugar dela vem a Suprema, forjada do próprio Vazio
		String n = switch (e) {
			case VAZIO -> "supremo";
			case TRINDADE -> "sangue";
			default -> e.id();
		} + "_" + (3 + Math.floorMod(s, 3));
		Malha a = Malha.de("espada/" + n);
		if (a.ossos.length == 0) return;
		Malha.Osso o = a.ossos[0];
		float ponta = o.alto() / 32, longo = (o.alto() - o.baixo()) / 16 * 0.7071f, t = z * (e.estilo == Elemento.Estilo.KATANA || e == Elemento.TRINDADE ? 5.6f : 5) / longo;
		p.push();
		p.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(Math.floorMod(s * 37, 360)));
		p.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(acaso(s) * 12 - 6));
		p.translate(0, -longo * t * 0.13f, 0); // fincada
		p.scale(t, t, t);
		p.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-135)); // a arma é feita na diagonal
		p.translate(-ponta, -ponta, -0.5f);
		VertexConsumer v = duro(ESPADAS.computeIfAbsent(n, k -> SwordMasters.id("textures/arma/" + k + ".png")));
		for (Malha.Osso q : a.ossos) Malha.viva(q, p.peek(), v, CLARO, OverlayTexture.DEFAULT_UV, 0.6f);
		p.pop();
	}

	/** Projétil pontudo ao longo de +y. */
	private static void dardo(Elemento e, float largo, float longo) {
		Forma f = forma(e);
		p.push();
		p.translate(0, -longo * 0.35f, 0);
		guarda(e, f == Forma.JATO || f == Forma.REDEMOINHO || f == Forma.PEDRA ? Forma.CRISTAL : f, longo, largo * 0.8f, 3, true);
		p.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(180)); // o pé fecha em ponta curta
		guarda(e, Forma.CRISTAL, longo * 0.32f, largo * 0.52f, 4, true);
		p.pop();
	}

	/** Pedra de meteoro: uma bola de cantos desiguais. */
	private static void rocha(float r, int s) {
		VertexConsumer b = duro(tex("m_meteoro"));
		MatrixStack.Entry m = p.peek();
		int n = 7, k = 5;
		for (int j = 0; j < k; j++) for (int i = 0; i < n; i++) {
			float[] x = new float[12];
			for (int c = 0; c < 4; c++) {
				int jj = j + (c == 1 || c == 2 ? 1 : 0), ii = (i + (c > 1 ? 1 : 0)) % n;
				float a = -1.5708f + 3.1416f * jj / k, g = ii * 6.2832f / n + jj * 0.45f, z = r * (jj == 0 || jj == k ? 0.95f : 0.80f + 0.36f * acaso(s + ii * 7 + jj * 13));
				x[c * 3] = MathHelper.cos(g) * MathHelper.cos(a) * z;
				x[c * 3 + 1] = MathHelper.sin(a) * z;
				x[c * 3 + 2] = MathHelper.sin(g) * MathHelper.cos(a) * z;
			}
			float nx = x[0] + x[3] + x[6] + x[9], ny = x[1] + x[4] + x[7] + x[10], nz = x[2] + x[5] + x[8] + x[11], l = Math.max(0.01f, MathHelper.sqrt(nx * nx + ny * ny + nz * nz)), u = i * 0.5f, v = j * 0.5f;
			for (int c = 0; c < 4; c++) ponto(b, m, x[c * 3], x[c * 3 + 1], x[c * 3 + 2], u + (c > 1 ? 0.5f : 0), v + (c == 1 || c == 2 ? 0.5f : 0), 0xFFFFFFFF, nx / l, ny / l, nz / l);
		}
	}

	private static void aro(VertexConsumer b, float r, float y, float z, int n) {
		for (int i = 0; i < n; i++) {
			p.push();
			p.multiply(RotationAxis.POSITIVE_Y.rotationDegrees((i + 0.5f) * 360f / n));
			caixa(b, r * MathHelper.cos(3.1416f / n), y, 0, z * 0.7f, z, r * MathHelper.sin(3.1416f / n) + 0.04f, 0xFFFFFFFF);
			p.pop();
		}
	}

	/** Meia esfera de escamas de luz. */
	private static void cupula(float r, int cor, int a, float t) {
		if (r < 0.05f || a < 4) return;
		VertexConsumer b = luz(veste(tex("cupula"), cor));
		bola(b, r, 18, 6, 0, tinta(argb(cor, a)), t * 1.2f, Math.max(4, r * 1.6f));
	}

	private static void esfera(Identifier t, float r, int cor, boolean acesa) {
		bola(acesa ? luz(t) : duro(t), r, 16, 10, -1, cor, tick, 4);
	}

	/** de = -1 esfera inteira, 0 só a metade de cima. */
	private static void bola(VertexConsumer b, float r, int n, int k, int de, int cor, float giro, float voltas) {
		p.push();
		p.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(giro));
		MatrixStack.Entry m = p.peek();
		float ini = de < 0 ? -1.5708f : 0, passo = (1.5708f - ini) / k, du = Math.round(voltas) / (float) n;
		for (int j = 0; j < k; j++) {
			float a = ini + passo * j, c = a + passo, ca = MathHelper.cos(a) * r, sa = MathHelper.sin(a) * r, cc = MathHelper.cos(c) * r, sc = MathHelper.sin(c) * r, v1 = j * 0.5f, v2 = v1 + 0.5f;
			for (int i = 0; i < n; i++) {
				float q = i * 6.2832f / n, s = (i + 1) * 6.2832f / n, x = MathHelper.cos(q), z = MathHelper.sin(q), x2 = MathHelper.cos(s), z2 = MathHelper.sin(s);
				ponto(b, m, x * ca, sa, z * ca, i * du, v1, cor, x, 0.4f, z);
				ponto(b, m, x * cc, sc, z * cc, i * du, v2, cor, x, 0.4f, z);
				ponto(b, m, x2 * cc, sc, z2 * cc, (i + 1) * du, v2, cor, x2, 0.4f, z2);
				ponto(b, m, x2 * ca, sa, z2 * ca, (i + 1) * du, v1, cor, x2, 0.4f, z2);
			}
		}
		p.pop();
	}

	/** Coluna de luz de oito lados, com as estrias subindo. */
	private static void coluna(float r, float alto, int cor, int a, float t) {
		paredes(r, alto, cor, a, t);
	}

	private static void paredes(float r, float alto, int cor, int a, float t) {
		if (r < 0.02f || a < 4) return;
		VertexConsumer b = luz(veste(tex("feixe"), cor));
		if (vestiu) cor = 0xFFFFFF;
		MatrixStack.Entry m = p.peek();
		boolean muro = r > 3;
		int n = muro ? 32 : 16, partes = muro ? 1 : 7;
		float v = t * 0.07f, u = Math.max(1, Math.round(r * 6.28f)) / (float) n;
		for (int j = 0; j < partes; j++) {
			float k1 = (float) j / partes, k2 = (float) (j + 1) / partes, r1 = r * barriga(k1, t, muro), r2 = r * barriga(k2, t, muro), g1 = muro ? 0 : k1 * 0.9f - t * 0.05f, g2 = muro ? 0 : k2 * 0.9f - t * 0.05f;
			int c1 = argb(cor, (int) (a * (1 - k1) * (1 + k1) * (j == 0 && !muro ? 0.45f : 1))), c2 = argb(cor, (int) (a * (1 - k2) * (1 + k2)));
			for (int i = 0; i < n; i++) {
				float q = i * 6.2832f / n, s = (i + 1) * 6.2832f / n;
				ponto(b, m, MathHelper.cos(q + g1) * r1, alto * k1, MathHelper.sin(q + g1) * r1, i * u, v + alto * (1 - k1) / 3, c1, 0, 1, 0);
				ponto(b, m, MathHelper.cos(q + g2) * r2, alto * k2, MathHelper.sin(q + g2) * r2, i * u, v + alto * (1 - k2) / 3, c2, 0, 1, 0);
				ponto(b, m, MathHelper.cos(s + g2) * r2, alto * k2, MathHelper.sin(s + g2) * r2, (i + 1) * u, v + alto * (1 - k2) / 3, c2, 0, 1, 0);
				ponto(b, m, MathHelper.cos(s + g1) * r1, alto * k1, MathHelper.sin(s + g1) * r1, (i + 1) * u, v + alto * (1 - k1) / 3, c1, 0, 1, 0);
			}
		}
	}

	private static float barriga(float k, float t, boolean muro) {
		return muro ? 1 : 1 + 0.45f * (float) Math.pow(1 - k, 7) + 0.09f * MathHelper.sin(k * 11 - t * 0.8f) + 0.05f * MathHelper.sin(k * 23 - t * 1.5f);
	}

	/** Vira +y para a direção dada. */
	private static void virar(Vec3d v) {
		if (v.lengthSquared() < 1e-8) return;
		p.multiply(new org.joml.Quaternionf().rotationTo(0, 1, 0, (float) v.x, (float) v.y, (float) v.z));
	}

	/** Feixe redondo até o fim de v: fecha nas duas pontas, e o corpo engrossa e afina como se corresse por dentro. */
	private static void feixe(Vec3d v, float r, int cor, int a, float t) {
		float l = (float) v.length();
		if (l < 0.02f || a < 4) return;
		p.push();
		virar(v);
		p.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(t * 6));
		VertexConsumer b = luz(veste(tex("feixe"), cor));
		MatrixStack.Entry m = p.peek();
		int c = tinta(argb(cor, a));
		boolean fino = r < 0.14f;
		int lados = fino ? 5 : 10, n = fino ? 3 : MathHelper.clamp(MathHelper.ceil(l / 0.8f), 4, 14);
		float bico = Math.min(l * 0.3f, r * 1.6f), vv = -t * 0.12f, volta = fino ? 1 : Math.max(1, Math.round(r * 6.2832f));
		for (int j = 0; j < n; j++) {
			float y1 = onde(j, n, l, bico), y2 = onde(j + 1, n, l, bico), r1 = grossura(y1, l, bico, r, t, fino), r2 = grossura(y2, l, bico, r, t, fino);
			for (int i = 0; i < lados; i++) {
				float q = i * 6.2832f / lados, s = (i + 1) * 6.2832f / lados, u1 = volta * i / lados, u2 = volta * (i + 1) / lados;
				ponto(b, m, MathHelper.cos(q) * r1, y1, MathHelper.sin(q) * r1, u1, vv + y1 / 2, c, 0, 1, 0);
				ponto(b, m, MathHelper.cos(q) * r2, y2, MathHelper.sin(q) * r2, u1, vv + y2 / 2, c, 0, 1, 0);
				ponto(b, m, MathHelper.cos(s) * r2, y2, MathHelper.sin(s) * r2, u2, vv + y2 / 2, c, 0, 1, 0);
				ponto(b, m, MathHelper.cos(s) * r1, y1, MathHelper.sin(s) * r1, u2, vv + y1 / 2, c, 0, 1, 0);
			}
		}
		p.pop();
	}

	private static float onde(int j, int n, float l, float bico) {
		return j == 0 ? 0 : j == n ? l : bico + (l - 2 * bico) * (j - 1) / Math.max(1, n - 2);
	}

	private static float grossura(float y, float l, float bico, float r, float t, boolean fino) {
		float ponta = Math.min(1, Math.min(y, l - y) / bico);
		return r * MathHelper.sqrt(Math.max(0, ponta * (2 - ponta))) * (fino ? 1 : 1 + 0.10f * MathHelper.sin(y * 2.1f - t * 0.9f) + 0.06f * MathHelper.sin(y * 5.3f - t * 1.7f));
	}

	/** Rastro de cometa virado para a câmera: cheio na cabeça, some na ponta. */
	private static void cauda(Vec3d cabeca, Vec3d fim, float largo, int cor, int a, Vec3d olho) {
		Vec3d v = fim.subtract(cabeca);
		if (v.lengthSquared() < 0.01) return;
		Vec3d l = v.crossProduct(olho.subtract(cabeca)).normalize().multiply(largo);
		VertexConsumer b = luz(veste(tex("feixe"), cor));
		if (vestiu) cor = 0xFFFFFF;
		MatrixStack.Entry m = p.peek();
		int c1 = argb(cor, a), c2 = argb(cor, 0);
		for (int k = 0; k < 2; k++) {
			float s = k == 0 ? 1 : -1;
			ponto(b, m, (float) (cabeca.x - l.x * s), (float) (cabeca.y - l.y * s), (float) (cabeca.z - l.z * s), 0, tick * 0.1f, c1, 0, 1, 0);
			ponto(b, m, (float) (cabeca.x + l.x * s), (float) (cabeca.y + l.y * s), (float) (cabeca.z + l.z * s), 1, tick * 0.1f, c1, 0, 1, 0);
			ponto(b, m, (float) fim.x, (float) fim.y, (float) fim.z, 1, tick * 0.1f + 2, c2, 0, 1, 0);
			ponto(b, m, (float) fim.x, (float) fim.y, (float) fim.z, 0, tick * 0.1f + 2, c2, 0, 1, 0);
		}
	}

	/** Raio em ziguezague do céu até o chão. */
	private static void relampago(int s, float largo, int cor, int a, float desvia) {
		float x = (acaso(s) - 0.5f) * 5, z = (acaso(s + 5) - 0.5f) * 5, y = 15, fx = (acaso(s + 9) - 0.5f) * 2 * desvia, fz = (acaso(s + 13) - 0.5f) * 2 * desvia;
		int n = 9;
		for (int i = 1; i <= n; i++) {
			float k = (float) i / n, nx = i == n ? fx : MathHelper.lerp(k, x, fx) + (acaso(s + i * 3) - 0.5f) * 2.1f, nz = i == n ? fz : MathHelper.lerp(k, z, fz) + (acaso(s + i * 7) - 0.5f) * 2.1f, ny = 15 * (1 - k);
			p.push();
			p.translate(x, y, z);
			Vec3d v = new Vec3d(nx - x, ny - y, nz - z);
			feixe(v, largo * 1.5f, cor, (int) (a * 0.9f), 0);
			feixe(v, largo * 0.45f, 0xFFFFFF, a, 0);
			p.pop();
			x = nx;
			z = nz;
			y = ny;
		}
	}
}
