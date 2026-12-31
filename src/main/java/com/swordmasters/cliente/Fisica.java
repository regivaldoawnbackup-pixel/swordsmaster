package com.swordmasters.cliente;

import com.swordmasters.Elemento;
import com.swordmasters.EspadaItem;
import com.swordmasters.Po;
import com.swordmasters.classe.ReliquiaItem;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;

/** O peso das espadas: balançam na mão, o cordão das katanas pende solto e, no chão, elas fincam. Só no cliente. */
public final class Fisica {
	/** Mola de cada arma na mão: ângulo, velocidade e o que o corpo fazia no quadro anterior. */
	private static final class Mola {
		final float[] a = new float[3], v = new float[3];
		float yaw, pitch;
		double vy;
		long antes;
		boolean batia;
		float tranco;
	}

	/** Cordão: nós soltos no mundo, ligados por fios do mesmo tamanho. */
	private static final class Cordao {
		final Vector3f[] p = new Vector3f[NOS], q = new Vector3f[NOS];
		Vec3d base;
		long antes;
	}

	private record Chave(int quem, boolean esquerda, boolean dentro) {}

	private static final int NOS = 7;
	private static final Map<Chave, Mola> MOLAS = new HashMap<>();
	private static final Map<Chave, Cordao[]> CORDOES = new HashMap<>();
	private static final Map<ItemEntity, Integer> FINCOU = new WeakHashMap<>();
	private static final Map<Chave, Integer> SOLTOU = new HashMap<>();
	private static final net.minecraft.util.Identifier BRANCO = net.minecraft.util.Identifier.ofVanilla("textures/misc/white.png");

	private Fisica() {}

	static void registrar() {
		// a lâmina que bate num bloco solta faíscas e recua
		AttackBlockCallback.EVENT.register((p, w, h, q, lado) -> {
			ItemStack s = p.getStackInHand(h);
			if (w.isClient && !p.isSpectator() && espada(s.getItem()) && !w.getBlockState(q).isReplaceable()) {
				var alvo = MinecraftClient.getInstance().crosshairTarget;
				Vec3d c = alvo != null && alvo.getType() == net.minecraft.util.hit.HitResult.Type.BLOCK ? alvo.getPos() : q.toCenterPos(), n = Vec3d.of(lado.getVector());
				boolean duro = w.getBlockState(q).isToolRequired();
				faiscas(p, elemento(s.getItem()), c.add(n.multiply(0.06)), n, duro ? 9 : 3);
				tranco(p, h == net.minecraft.util.Hand.OFF_HAND, duro ? 1 : 0.4f);
			}
			return ActionResult.PASS;
		});
	}

	public static boolean espada(Item i) {
		return com.swordmasters.Guarda.arma(i);
	}

	static Elemento elemento(Item i) {
		Elemento e = Auras.elemento(i);
		return e == null ? Elemento.LUZ : e;
	}

	private static void faiscas(PlayerEntity p, Elemento e, Vec3d c, Vec3d n, int quantas) {
		var r = p.getRandom();
		for (int i = 0; i < quantas; i++) {
			Vec3d v = n.multiply(0.10 + r.nextDouble() * 0.10).add((r.nextDouble() - 0.5) * 0.28, r.nextDouble() * 0.16, (r.nextDouble() - 0.5) * 0.28);
			p.getWorld().addParticle(i % 3 == 2 ? Po.de(e, 0.6f) : Po.de("faisca", i % 3 == 0 ? 0xFFE6A0 : 0xFFB048, 0.8f), c.x, c.y, c.z, v.x, v.y, v.z);
		}
	}

	/** Quanto pesa: as pesadas demoram mais a acompanhar a mão. */
	private static float peso(Item i) {
		if (i instanceof ReliquiaItem) return 1.35f;
		if (Pegada.curta(i)) return 0.7f;
		if (Pegada.batedor(i)) return 1.6f;
		return i instanceof EspadaItem e ? switch (e.tipo.estilo) {
			case ADAGA -> 0.7f;
			case MONTANTE, FOICE -> 1.5f;
			case LANCA, TRIDENTE -> 1.2f;
			default -> 1;
		} : 1;
	}

	static void tranco(LivingEntity p, boolean esquerda, float forca) {
		for (boolean dentro : new boolean[]{true, false}) MOLAS.computeIfAbsent(new Chave(p.getId(), esquerda, dentro), k -> new Mola()).tranco += forca;
	}

	/** O boneco do inventário é desenhado em pixels, fora do mundo: lá nada balança. */
	static boolean noMundo(MatrixStack p) {
		return p.peek().getPositionMatrix().getScale(new Vector3f()).x < 4;
	}

	/** Gira a arma em volta da mão conforme o corpo se mexe. A matriz está na mão, antes da posição da arma. */
	static void balanca(MatrixStack p, LivingEntity e, ItemStack s, boolean esquerda, boolean dentro) {
		MinecraftClient mc = MinecraftClient.getInstance();
		Mola m = MOLAS.computeIfAbsent(new Chave(e.getId(), esquerda, dentro), k -> new Mola());
		long agora = System.nanoTime();
		float dt = (agora - m.antes) / 1e9f, d = mc.getRenderTickCounter().getTickDelta(true), peso = peso(s.getItem()), yaw = dentro ? e.getYaw(d) : MathHelper.lerpAngleDegrees(d, e.prevBodyYaw, e.bodyYaw), pitch = e.getPitch(d);
		if (mc.isPaused()) dt = 0;
		if (dt > 0.25f) { // acabou de aparecer
			m.yaw = yaw;
			m.pitch = pitch;
			m.vy = e.getVelocity().y;
			dt = 0;
			java.util.Arrays.fill(m.a, 0);
			java.util.Arrays.fill(m.v, 0);
		}
		m.antes = agora;
		if (dt > 0) {
			float gy = MathHelper.clamp(MathHelper.wrapDegrees(yaw - m.yaw) / dt, -720, 720), gp = MathHelper.clamp((pitch - m.pitch) / dt, -540, 540);
			m.yaw = yaw;
			m.pitch = pitch;
			Vec3d v = e.getVelocity();
			double seno = Math.sin(Math.toRadians(yaw)), cos = Math.cos(Math.toRadians(yaw)), lado = v.x * cos + v.z * seno, frente = -v.x * seno + v.z * cos;
			float pulo = (float) MathHelper.clamp(v.y - m.vy, -0.6, 0.6);
			m.vy = v.y;
			boolean bate = e.handSwinging && e.handSwingTicks <= 1;
			if (bate && !m.batia) {
				m.v[0] -= 70 * peso;
				m.v[2] += (esquerda ? -1 : 1) * 45 * peso;
			}
			m.batia = bate;
			if (m.tranco > 0) { // bateu em algo duro: a lâmina volta e treme
				m.v[0] += 230 * m.tranco;
				m.v[1] += (esquerda ? -1 : 1) * 90 * m.tranco;
				m.tranco = 0;
			}
			m.v[0] -= pulo * 260 * peso;
			float k = 95 / peso, c = 2 * 0.36f * MathHelper.sqrt(k), forca = dentro ? 1 : 0.55f;
			float[] alvo = {MathHelper.clamp(gp * 0.055f + (float) frente * 18, -20, 20) * forca, MathHelper.clamp(gy * 0.030f, -12, 12) * forca, MathHelper.clamp(gy * 0.050f + (float) lado * 26, -20, 20) * forca};
			int partes = 1 + (int) (dt / 0.008f);
			float h = dt / partes;
			for (int n = 0; n < partes; n++)
				for (int i = 0; i < 3; i++) {
					m.v[i] += (k * (alvo[i] - m.a[i]) - c * m.v[i]) * h;
					m.a[i] = MathHelper.clamp(m.a[i] + m.v[i] * h, -32, 32);
				}
		}
		float t = (agora / 1_000_000 % 100_000) / 1000f, ar = dentro ? 0.7f : 0.3f; // a respiração de quem segura
		Malha.girar(p, m.a[0] + MathHelper.sin(t * 1.6f) * ar, m.a[1], m.a[2] + MathHelper.cos(t * 1.1f) * ar);
	}

	/** O cordão das katanas a partir do nível III. A matriz já está no modelo da arma; o mundo dela é o da câmera. */
	static void cordao(MatrixStack p, VertexConsumerProvider vcp, LivingEntity e, ItemStack s, boolean esquerda, boolean dentro, int luz) {
		if (!(s.getItem() instanceof EspadaItem i) || i.nivel < 2 || !katana(i.tipo)) return;
		MinecraftClient mc = MinecraftClient.getInstance();
		Vec3d cam = mc.gameRenderer.getCamera().getPos();
		Matrix4f x = p.peek().getPositionMatrix();
		float g = -1.5f / 16 / MathHelper.SQUARE_ROOT_OF_TWO, escala = x.getScale(new Vector3f()).x;
		Vector3f o = x.transformPosition(new Vector3f(g, g, 0.5f));
		int fios = Math.min(2, i.nivel - 1);
		Cordao[] l = CORDOES.computeIfAbsent(new Chave(e.getId(), esquerda, dentro), k -> new Cordao[]{new Cordao(), new Cordao()});
		long agora = System.nanoTime();
		VertexConsumer v = vcp.getBuffer(RenderLayer.getEntityCutoutNoCull(BRANCO));
		int fio = cor(i.par != null ? i.par : i.tipo, true), borla = cor(i.par != null ? i.par : i.tipo, false);
		for (int k = 0; k < fios; k++) {
			Cordao c = l[k];
			float passo = escala * (k == 0 ? 0.030f : 0.036f), dt = Math.min(0.05f, (agora - c.antes) / 1e9f);
			// tudo medido a partir de uma base fixa no mundo, para o cordão ficar para trás quando a mão anda
			if (c.base == null || c.base.squaredDistanceTo(cam) > 400 || (agora - c.antes) / 1e9f > 0.4f) {
				c.base = cam;
				for (int n = 0; n < NOS; n++) {
					c.p[n] = new Vector3f(o.x, o.y - passo * n, o.z);
					c.q[n] = new Vector3f(c.p[n]);
				}
				dt = 0;
			}
			c.antes = agora;
			Vector3f a = new Vector3f((float) (o.x + cam.x - c.base.x), (float) (o.y + cam.y - c.base.y), (float) (o.z + cam.z - c.base.z));
			if (a.distance(c.p[0]) > 1.2f) for (int n = 0; n < NOS; n++) { // pulou de lugar: vai junto
				c.p[n].set(a.x, a.y - passo * n, a.z);
				c.q[n].set(c.p[n]);
			}
			if (dt > 0 && !mc.isPaused()) {
				float vento = MathHelper.sin(agora / 1e9f % 1000 * 1.9f + k) * 0.35f, segura = (float) Math.pow(0.12, dt);
				for (int n = 1; n < NOS; n++) {
					Vector3f d = new Vector3f(c.p[n]).sub(c.q[n]).mul(segura);
					c.q[n].set(c.p[n]);
					c.p[n].add(d).add(vento * dt * dt * escala, -9.8f * dt * dt * 0.55f, vento * 0.6f * dt * dt * escala);
				}
			}
			c.p[0].set(a);
			for (int vez = 0; vez < 10; vez++)
				for (int n = 1; n < NOS; n++) {
					Vector3f d = new Vector3f(c.p[n]).sub(c.p[n - 1]);
					float t = d.length();
					if (t < 1e-5f) {
						d.set(0, -1, 0);
						t = 1;
					}
					float erro = (t - passo) / t;
					if (n == 1) c.p[n].sub(d.mul(erro));
					else {
						d.mul(erro * 0.5f);
						c.p[n].sub(d);
						c.p[n - 1].add(d);
					}
				}
			Vector3f fora = new Vector3f((float) (c.base.x - cam.x), (float) (c.base.y - cam.y), (float) (c.base.z - cam.z));
			for (int n = 0; n + 1 < NOS; n++) barra(v, new Vector3f(c.p[n]).add(fora), new Vector3f(c.p[n + 1]).add(fora), escala * (n < NOS - 2 ? 0.0034f : 0.0095f), escala * (n < NOS - 2 ? 0.0034f : 0.0055f), n < NOS - 2 ? fio : borla, luz);
		}
	}

	static boolean katana(Elemento e) {
		return e.estilo == Elemento.Estilo.KATANA;
	}

	private static int cor(Elemento e, boolean fio) {
		return switch (e) {
			case FOGO, TERRA -> fio ? 0xFFD07A3A : 0xFFFF7A1C;
			case RAIO, LUZ -> fio ? 0xFFC8922A : 0xFFB8A0FF;
			case AGUA, GELO -> fio ? 0xFFC8922A : 0xFF6CC8FF;
			case VENTO -> fio ? 0xFF3AA894 : 0xFFD8FFF4;
			case VENENO -> fio ? 0xFF3C8A20 : 0xFFA8F048;
			default -> fio ? 0xFF8A3444 : 0xFFE02C40;
		};
	}

	/** Um prisma fino entre dois pontos, com quatro lados. */
	private static void barra(VertexConsumer v, Vector3f a, Vector3f b, float r0, float r1, int cor, int luz) {
		Vector3f d = new Vector3f(b).sub(a);
		if (d.lengthSquared() < 1e-12f) return;
		d.normalize();
		Vector3f n = Math.abs(d.y) < 0.95f ? new Vector3f(0, 1, 0).cross(d).normalize() : new Vector3f(1, 0, 0).cross(d).normalize(), m = new Vector3f(d).cross(n);
		Vector3f[] w = {n, m, new Vector3f(n).negate(), new Vector3f(m).negate()};
		for (int k = 0; k < 4; k++) {
			Vector3f p = w[k], q = w[(k + 1) % 4], h = new Vector3f(p).add(q).normalize();
			for (int c = 0; c < 4; c++) {
				Vector3f e = c == 0 || c == 1 ? a : b, f = c == 0 || c == 3 ? p : q;
				float r = c < 2 ? r0 : r1;
				v.vertex(e.x + f.x * r, e.y + f.y * r, e.z + f.z * r).color(cor).texture(0.5f, 0.5f).overlay(OverlayTexture.DEFAULT_UV).light(luz).normal(h.x, h.y, h.z);
			}
		}
	}

	/** Uma vez por tick a lâmina solta uma partícula do elemento, do lugar exato em que está desenhada. */
	static void solta(MatrixStack p, LivingEntity e, ItemStack s, boolean esquerda, boolean dentro, Malha malha) {
		MinecraftClient mc = MinecraftClient.getInstance();
		if (mc.isPaused() || malha.ossos.length == 0 || e.isInvisible()) return;
		Chave k = new Chave(e.getId(), esquerda, dentro);
		Integer ja = SOLTOU.put(k, e.age);
		if (ja != null && ja == e.age) return;
		var r = e.getRandom();
		int ef = Estado.ficha.efeitos;
		boolean golpe = e.handSwinging;
		CorpoMonstro.Rastro unico = CorpoMonstro.rastro(s.getItem()); // as armas dos chefes soltam o dobro, e cada uma as suas
		if (r.nextFloat() > (golpe ? 0.9f : unico != null ? 0.34f : 0.16f) * (ef == 0 ? 1 : ef == 1 ? 0.5f : 0.2f)) return;
		Vector3f ponta = malha.lamina(0)[1], q = new Vector3f(ponta).mul(0.42f + 0.55f * r.nextFloat());
		q.z = 0.5f + (r.nextFloat() - 0.5f) * 0.04f;
		p.peek().getPositionMatrix().transformPosition(q);
		Vec3d c = mc.gameRenderer.getCamera().getPos(), v = e.getVelocity();
		Po po = Po.de(elemento(s.getItem()), dentro ? 0.42f : 0.7f);
		if (unico != null) {
			Po x = unico.po().get(r.nextInt(unico.po().size()));
			po = new Po(x.tipo(), x.cor(), dentro ? 0.46f : 0.85f);
		}
		mc.world.addParticle(po, c.x + q.x, c.y + q.y, c.z + q.z, v.x * 0.6, 0.01, v.z * 0.6);
	}

	/** Espada largada: vem rodando pelo ar, finca de ponta no chão e fica tremendo um pouco. */
	public static boolean largada(ItemEntity e, float d, MatrixStack p, VertexConsumerProvider vcp, int luz) {
		ItemStack s = e.getStack();
		if (!espada(s.getItem())) return false;
		Malha a = Arma3D.malhaDe(s.getItem());
		if (a == null || a.ossos.length == 0) return false;
		int id = e.getId();
		float t = 0.78f, ponta = (a.lamina(0)[1].length() - MathHelper.SQUARE_ROOT_OF_TWO / 2) * t, idade = e.age + d;
		boolean chao = e.isOnGround();
		Integer quando = FINCOU.get(e);
		if (chao && quando == null) {
			FINCOU.put(e, quando = e.age);
			if (e.age > 3) {
				e.getWorld().playSound(e.getX(), e.getY(), e.getZ(), com.swordmasters.Sons.no(SoundEvents.ITEM_TRIDENT_HIT_GROUND), SoundCategory.NEUTRAL, 0.55f, 1.25f + (id % 5) * 0.05f, false);
				var r = e.getWorld().random;
				for (int i = 0; i < 7; i++) e.getWorld().addParticle(i % 3 == 2 ? Po.de(elemento(s.getItem()), 0.7f) : Po.de("faisca", 0xFFD080, 0.7f), e.getX(), e.getY() + 0.06, e.getZ(), (r.nextDouble() - 0.5) * 0.24, 0.08 + r.nextDouble() * 0.12, (r.nextDouble() - 0.5) * 0.24);
			}
		} else if (!chao && quando != null) FINCOU.remove(e);
		p.push();
		if (chao) {
			float passou = idade - quando, treme = 16 * (float) Math.exp(-passou * 0.16f) * MathHelper.sin(passou * 1.25f), inclina = 9 + Math.floorMod(id * 7, 12);
			p.translate(0, -0.14f, 0);
			Malha.girar(p, 0, Math.floorMod(id * 73, 360), 0);
			Malha.girar(p, 0, 0, inclina + treme);
			p.translate(0, ponta, 0);
			Malha.girar(p, 0, 0, -135);
		} else {
			boolean agua = e.isTouchingWater();
			p.translate(0, 0.3f, 0);
			Malha.girar(p, 0, Math.floorMod(id * 73, 360), 0);
			Malha.girar(p, 0, 0, -idade * (agua ? 5 : 31));
		}
		p.scale(t, t, t);
		p.translate(-0.5f, -0.5f, -0.5f);
		Arma3D.solta(s, p, vcp, luz, OverlayTexture.DEFAULT_UV);
		p.pop();
		return true;
	}

	static void limpar() {
		MOLAS.clear();
		CORDOES.clear();
		FINCOU.clear();
		SOLTOU.clear();
	}
}
