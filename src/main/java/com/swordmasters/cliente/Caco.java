package com.swordmasters.cliente;

import com.swordmasters.Po;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleTextureSheet;
import net.minecraft.client.particle.SpriteProvider;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Partícula em 3D de verdade: tem forma, gira, cai, quica nos blocos e descansa no chão. */
final class Caco extends Particle {
	/** Faces com vértices na ordem de fora; o tom vai do escuro (0) ao claro (1). */
	record Face(Vector3f[] v, Vector3f n, float tom) {}

	private static final Map<String, Face[]> FORMAS = new HashMap<>();
	private static final Map<String, int[]> CORES = new HashMap<>();
	private static final int LIMITE = 1400;
	private static final Vector3f LUZ = new Vector3f(-0.35f, 0.85f, 0.4f).normalize();
	static SpriteProvider branco;
	private static int vivos;
	private static long contado = -1;

	static {
		cor("fogo", 0xC8300A, 0xFF8A1C, 0xFFE68A);
		cor("dragao", 0x6A1CB0, 0xC850FF, 0xFFD8FF);
		cor("gelo", 0x5AB0EC, 0xB4E6FF, 0xFFFFFF);
		cor("raio", 0xFFB81C, 0xFFE45A, 0xFFFFE8);
		cor("agua", 0x1C68C0, 0x3FAEF4, 0xC8F0FF);
		cor("sangue", 0x5A0810, 0xB41424, 0xFF7A84);
		cor("veneno", 0x2C7010, 0x6ACC28, 0xE4FFA0);
		cor("vento", 0x5CB8A8, 0xA8E8DC, 0xFFFFFF);
		cor("terra", 0x4A3420, 0x86623E, 0xC89A68);
		cor("luz", 0xFFC23C, 0xFFE68A, 0xFFFFFF);
		cor("sombra", 0x1A0E30, 0x4C2A80, 0x9A60E0);
		cor("astral", 0x5A74E8, 0xB4C4FF, 0xFFFFFF);
		cor("vazio", 0x083430, 0x20B4A4, 0xB0FFF2);
		cor("wither", 0x5A646C, 0xB0BAC0, 0xF4F8F8);
		cor("caos", 0, 0, 0);
		cor("supremo", 0x6A1CC0, 0xD48AFF, 0xFFF0B8);
		cor("trindade", 0, 0, 0);
		cor("brasa", 0x8C8C8C, 0xD8D8D8, 0xFFFFFF);
		cor("faisca", 0x9C9C9C, 0xE0E0E0, 0xFFFFFF);
		cor("petala", 0xA8A8A8, 0xDCDCDC, 0xFFFFFF);
		cor("pena", 0xB0B0B0, 0xE4E4E4, 0xFFFFFF);
		forma("chama", torno(5, new float[][]{{-0.8f, 0}, {-0.35f, 0.62f}, {0.2f, 0.5f}, {1.5f, 0}}, 1, 0.1f));
		forma("lasca", torno(6, new float[][]{{-1.1f, 0}, {-0.35f, 0.48f}, {0.45f, 0.42f}, {1.3f, 0}}, 0, 1));
		forma("gota", torno(6, new float[][]{{-0.7f, 0}, {-0.5f, 0.42f}, {-0.1f, 0.55f}, {0.4f, 0.3f}, {1.1f, 0}}, 0.1f, 1));
		forma("poca", torno(8, new float[][]{{0, 1.0f}, {0.10f, 0.82f}, {0.14f, 0}}, 0.35f, 0.9f));
		forma("joia", torno(4, new float[][]{{-1, 0}, {0, 0.72f}, {1, 0}}, 0.1f, 0.9f));
		forma("bola", torno(6, new float[][]{{-0.7f, 0}, {-0.4f, 0.6f}, {0.4f, 0.6f}, {0.7f, 0}}, 0.1f, 1));
		forma("pedra", pedra());
		forma("cubo", caixa(-0.5f, -0.5f, -0.5f, 0.5f, 0.5f, 0.5f));
		forma("risco", caixa(-0.11f, -1.1f, -0.11f, 0.11f, 1.1f, 0.11f));
		forma("raio", junta(torta(-0.15f, -1.2f, 0.35f, -0.25f), torta(0.35f, -0.3f, -0.35f, 0.25f), torta(-0.35f, 0.2f, 0.2f, 1.2f)));
		forma("estrela", estrela(4, 1.15f, 0.30f, 0.22f));
		forma("estrela5", estrela(5, 1, 0.42f, 0.24f));
		forma("folha", folha(0.5f, 0.22f));
		forma("pena", folha(0.26f, 0.1f));
		forma("osso", junta(caixa(-0.17f, -0.7f, -0.17f, 0.17f, 0.7f, 0.17f), caixa(-0.4f, 0.55f, -0.2f, 0.4f, 0.95f, 0.2f), caixa(-0.4f, -0.95f, -0.2f, 0.4f, -0.55f, 0.2f)));
		forma("lamina", junta(torno(4, new float[][]{{-0.3f, 0.2f}, {0.9f, 0.16f}, {1.4f, 0}}, 0.8f, 1), caixa(-0.42f, -0.42f, -0.12f, 0.42f, -0.26f, 0.12f), caixa(-0.1f, -0.95f, -0.1f, 0.1f, -0.42f, 0.1f)));
	}

	private final String nome;
	private Face[] forma;
	private final int[] cores;
	private final float tam, volta, atrito, peso;
	private final boolean brilha, segue, encolhe;
	private float giroX, giroY, giroZ;
	private Quaternionf rot = new Quaternionf(), antes;
	private boolean parou;
	private float achata = 1;

	/** As que têm forma própria; runa, corte, onda e fumaça continuam sendo desenho no ar. */
	static boolean tem(String nome) {
		return CORES.containsKey(nome) && branco != null && Estado.ficha.efeitos < 2 && vivos(false) < LIMITE;
	}

	static int vivos(boolean mais) {
		long t = MinecraftClient.getInstance().world == null ? 0 : MinecraftClient.getInstance().world.getTime();
		if (t != contado) {
			contado = t;
			vivos = 0;
		}
		return mais ? ++vivos : vivos;
	}

	Caco(ClientWorld w, double x, double y, double z, double vx, double vy, double vz, String n, Po e) {
		super(w, x, y, z);
		nome = n;
		vivos(true);
		velocityX = vx + (random.nextDouble() - 0.5) * 0.05;
		velocityY = vy + (random.nextDouble() - 0.5) * 0.03;
		velocityZ = vz + (random.nextDouble() - 0.5) * 0.05;
		int[] c = CORES.get(n).clone();
		String f = "lasca";
		float g = 0.5f, t = 0.05f, volta = 0.35f, atrito = 0.7f, ar = 0.98f, gira = 0.35f;
		boolean luz = false, segue = false, encolhe = true;
		maxAge = 26 + random.nextInt(20);
		switch (n) {
			case "fogo", "dragao" -> {
				luz = true;
				if (random.nextInt(4) == 0) { // brasa: pula da chama e quica no chão
					f = "cubo";
					t = 0.035f;
					g = 0.45f;
					volta = 0.5f;
					velocityY += 0.10;
					maxAge += 14;
				} else {
					f = "chama";
					t = 0.085f;
					g = -0.05f;
					ar = 0.93f;
					gira = 0.12f;
					velocityY += 0.02;
					maxAge = 14 + random.nextInt(12);
				}
			}
			case "gelo" -> {
				t = 0.055f + random.nextFloat() * 0.03f;
				g = 0.55f;
				volta = 0.4f;
				atrito = 0.93f; // escorrega
				luz = true;
				velocityY += 0.03;
				maxAge += 16;
			}
			case "raio" -> {
				f = "raio";
				t = 0.085f;
				g = 0;
				ar = 0.8f;
				gira = 0.9f;
				luz = true;
				maxAge = 6 + random.nextInt(6);
			}
			case "agua", "sangue", "veneno" -> {
				f = "gota";
				t = 0.05f + random.nextFloat() * 0.02f;
				g = n.equals("veneno") ? 0.45f : 0.75f;
				velocityY += 0.09;
				segue = true;
				volta = 0;
				atrito = 0;
				maxAge += 14;
			}
			case "vento" -> {
				f = "folha";
				t = 0.08f;
				g = 0.04f;
				ar = 0.95f;
				gira = 0.3f;
				maxAge += 14;
			}
			case "terra" -> {
				f = "pedra";
				t = 0.045f + random.nextFloat() * 0.04f;
				g = 0.9f;
				volta = 0.32f;
				atrito = 0.6f;
				velocityY += 0.12;
				maxAge += 24;
				encolhe = false;
			}
			case "luz" -> {
				f = "estrela";
				t = 0.09f;
				g = 0.02f;
				ar = 0.94f;
				luz = true;
				gira = 0.16f;
			}
			case "astral" -> {
				f = "estrela5";
				t = 0.07f;
				g = 0.18f;
				volta = 0.65f;
				luz = true;
				gira = 0.22f;
				maxAge += 14;
			}
			case "sombra" -> {
				t = 0.06f;
				g = -0.04f;
				ar = 0.94f;
			}
			case "vazio" -> {
				f = "joia";
				t = 0.06f;
				g = -0.02f;
				ar = 0.9f;
				luz = true;
				gira = 0.5f;
			}
			case "wither" -> {
				f = "osso";
				t = 0.055f;
				g = 0.7f;
				volta = 0.38f;
				velocityY += 0.09;
				maxAge += 18;
			}
			case "caos" -> {
				int[][] q = {{0xB01830, 0xFF4058, 0xFFC0C8}, {0xC07800, 0xFFB020, 0xFFF0B0}, {0x189030, 0x58E060, 0xD8FFD8}, {0x1474C8, 0x38B4FF, 0xD0F0FF}, {0x7A18C0, 0xC04DFF, 0xF0D0FF}};
				c = q[random.nextInt(5)];
				f = random.nextBoolean() ? "cubo" : "joia";
				t = f.equals("cubo") ? 0.075f : 0.06f;
				volta = 0.7f;
				luz = true;
				velocityY += 0.05;
			}
			case "supremo" -> {
				f = random.nextInt(3) == 0 ? "estrela" : "joia";
				t = 0.075f;
				g = 0.06f;
				ar = 0.95f;
				luz = true;
			}
			case "trindade" -> {
				int[][] q = {{0xC8300A, 0xFF8A1C, 0xFFE68A}, {0x5CB8A8, 0xA8E8DC, 0xFFFFFF}, {0x7A0A18, 0xE02C40, 0xFFC0C0}};
				c = q[random.nextInt(3)];
				f = "lamina";
				t = 0.075f;
				g = 0.6f;
				volta = 0.4f;
				velocityY += 0.08;
				maxAge += 14;
			}
			case "brasa" -> {
				f = "cubo";
				t = 0.035f;
				g = random.nextBoolean() ? -0.03f : 0.3f;
				volta = 0.5f;
				luz = true;
			}
			case "faisca" -> {
				f = "risco";
				t = 0.05f;
				g = 0.55f;
				volta = 0.55f;
				segue = true;
				luz = true;
				maxAge = 12 + random.nextInt(12);
			}
			case "petala", "pena" -> {
				f = n.equals("pena") ? "pena" : "folha";
				t = n.equals("pena") ? 0.12f : 0.06f;
				g = 0.05f;
				ar = 0.94f;
				gira = 0.18f;
				maxAge = 50 + random.nextInt(30);
				encolhe = false;
			}
			default -> {
			}
		}
		// as neutras recebem a cor de quem as soltou
		if (e.cor() != 0xFFFFFF) for (int i = 0; i < 3; i++) c[i] = vezes(c[i], e.cor());
		cores = c;
		forma = FORMAS.get(f);
		tam = t * e.tamanho() * (0.8f + random.nextFloat() * 0.45f);
		gravityStrength = g;
		this.volta = volta;
		this.atrito = atrito;
		peso = ar;
		brilha = luz;
		this.segue = segue;
		this.encolhe = encolhe;
		giroX = (random.nextFloat() - 0.5f) * 2 * gira;
		giroY = (random.nextFloat() - 0.5f) * 2 * gira;
		giroZ = (random.nextFloat() - 0.5f) * 2 * gira;
		if (!segue && gira != 0.12f) rot.rotationXYZ(random.nextFloat() * 6.28f, random.nextFloat() * 6.28f, random.nextFloat() * 6.28f);
		setBoundingBoxSpacing(tam, tam);
		antes = new Quaternionf(rot);
	}

	private static int vezes(int a, int b) {
		return (a >> 16 & 255) * (b >> 16 & 255) / 255 << 16 | (a >> 8 & 255) * (b >> 8 & 255) / 255 << 8 | (a & 255) * (b & 255) / 255;
	}

	@Override
	public void tick() {
		prevPosX = x;
		prevPosY = y;
		prevPosZ = z;
		antes.set(rot);
		if (age++ >= maxAge) {
			markDead();
			return;
		}
		boolean molhado = !world.getFluidState(net.minecraft.util.math.BlockPos.ofFloored(x, y, z)).isEmpty();
		if (!parou) {
			velocityY -= 0.04 * gravityStrength * (molhado ? 0.25 : 1);
			Vec3d v = new Vec3d(velocityX, velocityY, velocityZ), a = Entity.adjustMovementForCollisions(null, v, getBoundingBox(), world, List.of());
			setPos(x + a.x, y + a.y, z + a.z);
			boolean bx = Math.abs(a.x - v.x) > 1e-6, by = Math.abs(a.y - v.y) > 1e-6, bz = Math.abs(a.z - v.z) > 1e-6;
			if (bx) velocityX = -v.x * volta;
			if (bz) velocityZ = -v.z * volta;
			onGround = by && v.y < 0;
			if (by) velocityY = -v.y * volta;
			if (by || bx || bz) bateu(by && v.y < 0);
			velocityX *= peso * (molhado ? 0.8 : 1);
			velocityY *= peso * (molhado ? 0.8 : 1);
			velocityZ *= peso * (molhado ? 0.8 : 1);
		} else if (Entity.adjustMovementForCollisions(null, new Vec3d(0, -0.06, 0), getBoundingBox(), world, List.of()).y < -0.05) parou = false; // o bloco de baixo sumiu
		if (segue && !parou && velocityX * velocityX + velocityY * velocityY + velocityZ * velocityZ > 1e-5) {
			Vector3f d = new Vector3f((float) velocityX, (float) velocityY, (float) velocityZ).normalize();
			// a gota tem a ponta para trás; a faísca vai de comprido
			rot.rotationTo(new Vector3f(0, nome.equals("faisca") ? 1 : -1, 0), d);
		} else if (!parou) {
			if (nome.equals("vento") || nome.equals("petala") || nome.equals("pena")) {
				velocityX += Math.sin(age * 0.24 + tam * 900) * 0.004;
				velocityZ += Math.cos(age * 0.19 + tam * 700) * 0.004;
			}
			rot.premul(new Quaternionf().rotationXYZ(giroX, giroY, giroZ)).normalize();
		}
		float f = (float) age / maxAge;
		alpha = f > 0.8f ? Math.max(0, 1 - (f - 0.8f) / 0.2f) : 1;
	}

	private void bateu(boolean chao) {
		if (volta == 0) { // gota: vira poça onde encostou
			if (!chao) {
				markDead();
				return;
			}
			parou = true;
			forma = FORMAS.get("poca");
			achata = 1.5f + random.nextFloat() * 0.7f;
			rot.identity();
			antes.identity();
			velocityX = velocityY = velocityZ = 0;
			maxAge = Math.min(maxAge, age + 26);
			return;
		}
		if (!chao) return;
		velocityX *= atrito;
		velocityZ *= atrito;
		giroX = giroX * 0.6f + (float) velocityZ * 2;
		giroZ = giroZ * 0.6f - (float) velocityX * 2;
		giroY *= 0.6f;
		if (Math.abs(velocityY) < 0.045 && velocityX * velocityX + velocityZ * velocityZ < 0.0006) {
			parou = true;
			velocityX = velocityY = velocityZ = 0;
		} else if (Math.abs(velocityY) < 0.03) velocityY = 0;
	}

	@Override
	public void buildGeometry(VertexConsumer v, Camera c, float d) {
		Vec3d cam = c.getPos();
		float px = (float) (MathHelper.lerp(d, prevPosX, x) - cam.x), py = (float) (MathHelper.lerp(d, prevPosY, y) - cam.y), pz = (float) (MathHelper.lerp(d, prevPosZ, z) - cam.z);
		float longe = MathHelper.sqrt(px * px + py * py + pz * pz);
		if (longe < 0.35f) return;
		float f = (age + d) / maxAge, t = tam * achata, some = alpha * MathHelper.clamp((longe - 0.35f) / 0.5f, 0, 1);
		if (encolhe) t *= MathHelper.clamp(Math.min(f * 7 + 0.35f, (1 - f) * 2.4f + 0.12f), 0, 1);
		if (nome.equals("luz") || nome.equals("supremo")) t *= 0.8f + 0.3f * MathHelper.abs(MathHelper.sin((age + d) * 0.4f));
		if (achata == 1) py += tam * 0.5f; // a caixa da colisão começa nos pés
		Sprite s = branco.getSprite(0, 1);
		float u = s.getFrameU(0.5f), w = s.getFrameV(0.5f);
		int luz = brilha ? 15728880 : getBrightness(d);
		Quaternionf q = new Quaternionf(antes).slerp(rot, d);
		Vector3f a = new Vector3f(), n = new Vector3f();
		// a brasa esfria enquanto o tempo passa
		float frio = nome.equals("fogo") || nome.equals("brasa") || nome.equals("dragao") ? f * 0.55f : 0;
		for (Face k : forma) {
			q.transform(k.n, n);
			float l = (brilha ? 0.80f : 0.62f) + (brilha ? 0.20f : 0.38f) * n.dot(LUZ), tom = MathHelper.clamp(k.tom - frio, 0, 1);
			int de = tom < 0.5f ? cores[0] : cores[1], ate = tom < 0.5f ? cores[1] : cores[2];
			float m = tom < 0.5f ? tom * 2 : tom * 2 - 1;
			float r = mistura(de, ate, m, 16) * l, g = mistura(de, ate, m, 8) * l, b = mistura(de, ate, m, 0) * l;
			for (int i = 0; i < 4; i++) {
				q.transform(k.v[Math.min(i, k.v.length - 1)], a).mul(t);
				v.vertex(px + a.x, py + a.y, pz + a.z).texture(u, w).color(Math.min(1, r), Math.min(1, g), Math.min(1, b), some).light(luz);
			}
		}
	}

	private static float mistura(int a, int b, float k, int s) {
		return ((a >> s & 255) * (1 - k) + (b >> s & 255) * k) / 255;
	}

	@Override
	public ParticleTextureSheet getType() {
		return ParticleTextureSheet.PARTICLE_SHEET_TRANSLUCENT;
	}

	boolean noChao() {
		return parou;
	}

	// ---------- formas ----------
	private static void cor(String n, int a, int b, int c) {
		CORES.put(n, new int[]{a, b, c});
	}

	private static void forma(String n, Face[] f) {
		FORMAS.put(n, f);
	}

	private static Face face(float tom, Vector3f centro, Vector3f... v) {
		Vector3f n = new Vector3f(v[1]).sub(v[0]).cross(new Vector3f(v[2]).sub(v[0]));
		if (n.lengthSquared() < 1e-9f && v.length > 3) n = new Vector3f(v[2]).sub(v[0]).cross(new Vector3f(v[3]).sub(v[0]));
		n.normalize();
		Vector3f m = new Vector3f();
		for (Vector3f q : v) m.add(q);
		m.div(v.length).sub(centro);
		if (n.dot(m) < 0) { // vira para fora: o jogo só mostra um lado
			Vector3f[] w = new Vector3f[v.length];
			for (int i = 0; i < v.length; i++) w[i] = v[v.length - 1 - i];
			return new Face(w, n.negate(), tom);
		}
		return new Face(v, n, tom);
	}

	private static Face[] junta(Face[]... p) {
		List<Face> l = new ArrayList<>();
		for (Face[] q : p) l.addAll(List.of(q));
		return l.toArray(Face[]::new);
	}

	/** Peça torneada: pares (altura, raio), de baixo para cima; o tom muda ao longo dela. */
	private static Face[] torno(int lados, float[][] p, float baixo, float cima) {
		List<Face> l = new ArrayList<>();
		for (int i = 0; i + 1 < p.length; i++)
			for (int k = 0; k < lados; k++) {
				float a = (float) (k * Math.PI * 2 / lados), b = (float) ((k + 1) * Math.PI * 2 / lados), r = p[i][1], s = p[i + 1][1], tom = baixo + (cima - baixo) * (i + 0.5f) / (p.length - 1);
				Vector3f v0 = new Vector3f((float) Math.cos(a) * r, p[i][0], (float) Math.sin(a) * r), v1 = new Vector3f((float) Math.cos(b) * r, p[i][0], (float) Math.sin(b) * r), v2 = new Vector3f((float) Math.cos(b) * s, p[i + 1][0], (float) Math.sin(b) * s), v3 = new Vector3f((float) Math.cos(a) * s, p[i + 1][0], (float) Math.sin(a) * s);
				Vector3f c = new Vector3f(0, (p[i][0] + p[i + 1][0]) / 2, 0);
				float t = MathHelper.clamp(tom + (k % 2 == 0 ? 0.10f : -0.08f), 0, 1);
				if (r == 0) l.add(face(t, c, v0, v2, v3));
				else if (s == 0) l.add(face(t, c, v0, v1, v2));
				else l.add(face(t, c, v0, v1, v2, v3));
			}
		if (p[0][1] > 0) for (int k = 1; k + 1 < lados; k++) { // fundo
			double a = Math.PI * 2 / lados;
			l.add(face(baixo, new Vector3f(0, p[0][0] + 1, 0), new Vector3f(p[0][1], p[0][0], 0), new Vector3f((float) Math.cos(a * k) * p[0][1], p[0][0], (float) Math.sin(a * k) * p[0][1]), new Vector3f((float) Math.cos(a * (k + 1)) * p[0][1], p[0][0], (float) Math.sin(a * (k + 1)) * p[0][1])));
		}
		return l.toArray(Face[]::new);
	}

	private static Face[] caixote(Vector3f[] c, float[] tons) {
		int[][] f = {{0, 1, 3, 2}, {4, 5, 7, 6}, {0, 1, 5, 4}, {2, 3, 7, 6}, {0, 2, 6, 4}, {1, 3, 7, 5}};
		Vector3f m = new Vector3f();
		for (Vector3f q : c) m.add(q);
		m.div(8);
		Face[] r = new Face[6];
		for (int i = 0; i < 6; i++) r[i] = face(tons[i], m, c[f[i][0]], c[f[i][1]], c[f[i][2]], c[f[i][3]]);
		return r;
	}

	private static Face[] caixa(float x0, float y0, float z0, float x1, float y1, float z1) {
		Vector3f[] c = new Vector3f[8];
		for (int i = 0; i < 8; i++) c[i] = new Vector3f((i & 4) == 0 ? x0 : x1, (i & 2) == 0 ? y0 : y1, (i & 1) == 0 ? z0 : z1);
		return caixote(c, new float[]{0.45f, 0.7f, 0.2f, 1, 0.5f, 0.6f});
	}

	private static Face[] pedra() {
		float[] t = {0.9f, 0.62f, 0.75f, 1.0f, 0.6f, 0.85f, 0.7f, 0.55f};
		Vector3f[] c = new Vector3f[8];
		for (int i = 0; i < 8; i++) c[i] = new Vector3f((i & 4) == 0 ? -0.8f : 0.8f, (i & 2) == 0 ? -0.6f : 0.6f, (i & 1) == 0 ? -0.7f : 0.7f).mul(t[i]);
		return caixote(c, new float[]{0.35f, 0.7f, 0.1f, 0.95f, 0.5f, 0.6f});
	}

	/** Um pedaço do raio, da base (x0, y0) ao topo (x1, y1). */
	private static Face[] torta(float x0, float y0, float x1, float y1) {
		Vector3f[] c = new Vector3f[8];
		for (int i = 0; i < 8; i++) {
			boolean topo = (i & 2) != 0;
			c[i] = new Vector3f((topo ? x1 : x0) + ((i & 4) == 0 ? -0.16f : 0.16f), topo ? y1 : y0, (i & 1) == 0 ? -0.13f : 0.13f);
		}
		return caixote(c, new float[]{0.8f, 0.9f, 0.3f, 1, 0.6f, 0.7f});
	}

	private static Face[] estrela(int pontas, float fora, float dentro, float alto) {
		List<Face> l = new ArrayList<>();
		for (int k = 0; k < pontas * 2; k++) {
			double a = k * Math.PI / pontas + Math.PI / 2, b = (k + 1) * Math.PI / pontas + Math.PI / 2;
			float r = k % 2 == 0 ? fora : dentro, s = k % 2 == 0 ? dentro : fora;
			for (int z = -1; z <= 1; z += 2) l.add(face(k % 2 == 0 ? 0.55f : 0.95f, new Vector3f(), new Vector3f(0, 0, alto * z), new Vector3f((float) Math.cos(a) * r, (float) Math.sin(a) * r, 0), new Vector3f((float) Math.cos(b) * s, (float) Math.sin(b) * s, 0)));
		}
		return l.toArray(Face[]::new);
	}

	/** Folha dobrada na nervura, com frente e verso. */
	private static Face[] folha(float larga, float dobra) {
		List<Face> l = new ArrayList<>();
		for (int s = -1; s <= 1; s += 2)
			for (int z = -1; z <= 1; z += 2) l.add(face(s < 0 ? 0.55f : 0.95f, new Vector3f(0, 0, -5 * z), new Vector3f(0, -1, 0), new Vector3f(larga * s, -0.1f, dobra), new Vector3f(0, 1, 0)));
		return l.toArray(Face[]::new);
	}
}
