package com.swordmasters.cliente;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityPose;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import org.joml.Matrix3f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.HashMap;
import java.util.Map;

/**
 * O corpo articulado de todos os jogadores. Os pés procuram o chão e os joelhos dobram para alcançá-lo, os cotovelos dobram
 * para as duas mãos ficarem no cabo, e o tronco responde ao andar, à corrida, ao pulo, à queda, às curvas e às pancadas.
 * É tudo conta, sem arquivo de animação. A arma vem de Postura.
 * As posições são em pixels do modelo: x para a esquerda do jogador, y para baixo (o chão é 24), z para trás; a origem é o pescoço.
 */
public final class Corpo {
	/** Um braço ou uma perna: de onde sai, para onde aponta, quanto dobra e onde a ponta ficou. */
	static final class Membro {
		final Vector3f pivo = new Vector3f(), ponta = new Vector3f();
		final Quaternionf giro = new Quaternionf();
		float dobra;
	}

	/** O que foi feito para um jogador neste quadro, e o que precisa ser lembrado até o próximo. */
	static final class Feito {
		final Membro bracoD = new Membro(), bracoE = new Membro(), pernaD = new Membro(), pernaE = new Membro();
		Quaternionf armaD, armaE;
		boolean vale, inteiro, leve;
		float quando = -1, dt, fase, anda, corre, agacha, ar, sobe, pouso, amassa, vira, rumo, frente = -1, lado, livreD = 1, livreE = 1;
		double alto;
		int chao;
		float tronco, inclina;
	}

	private static final float JOELHO = 6, COTOVELO = 4, MACIO = 1.2f, PX = 0.9375f / 16;
	private static final Map<Integer, Feito> FEITOS = new HashMap<>();
	private static final Feito NADA = new Feito();

	private Corpo() {}

	static Feito de(Entity e) {
		return FEITOS.getOrDefault(e.getId(), NADA);
	}

	/** Quanto o joelho deste jogador dobra agora, em graus; para os testes. */
	public static float joelho(Entity e, boolean esquerda) {
		Feito c = de(e);
		return c.inteiro ? (float) Math.toDegrees((esquerda ? c.pernaE : c.pernaD).dobra) : 0;
	}

	static void passo(MinecraftClient mc) {
		if (mc.world == null) FEITOS.clear();
		else FEITOS.keySet().removeIf(k -> mc.world.getEntityById(k) == null);
	}

	/** A dobra não é um corte: cresce de um pouco antes até um pouco depois da junta. */
	public static float dobraEm(float y, float junta, float angulo) {
		return dobraEm(y, junta, angulo, 1);
	}

	/** macio: 1 no tamanho do jogador, mais nos gigantes. */
	static float dobraEm(float y, float junta, float angulo, float macio) {
		return angulo * MathHelper.clamp((y - junta + MACIO * macio) / (2 * MACIO * macio), 0, 1);
	}

	private static float mais(float k, float a, float b) {
		return a + (b - a) * k;
	}

	private static float suave(float x) {
		x = MathHelper.clamp(x, 0, 1);
		return x * x * (3 - 2 * x);
	}

	private static float rad(float g) {
		return g * MathHelper.RADIANS_PER_DEGREE;
	}

	// ---------- as contas ----------

	/** Chamado antes de o modelo ser posto no lugar: aqui o quadril desce e o corpo tomba nas curvas. */
	public static void calcula(AbstractClientPlayerEntity e, MatrixStack p, float idade, float corpo, float delta) {
		Feito c = FEITOS.computeIfAbsent(e.getId(), k -> new Feito());
		c.vale = c.inteiro = c.leve = false;
		c.armaD = c.armaE = null;
		if (Estado.ficha.semCorpo || e.isSpectator() || e.isSleeping() || e.isDead() || e.isFallFlying() || e.isUsingRiptide()) return;
		boolean emPe = e.getPose() == EntityPose.STANDING || e.getPose() == EntityPose.CROUCHING;
		if (!emPe || e.hasVehicle() || e.isClimbing() || e.isTouchingWater() && !e.isOnGround()) {
			c.leve = true;
			c.quando = -1;
			return;
		}
		c.inteiro = true;
		boolean vitrine = delta == 1; // o boneco do inventário: parado, olhando para o mouse
		lembra(c, e, corpo, delta, vitrine);
		float anda = vitrine ? 0 : c.anda, corre = c.corre, ar = vitrine ? 0 : c.ar, olha = MathHelper.wrapDegrees(MathHelper.lerpAngleDegrees(delta, e.prevHeadYaw, e.headYaw) - corpo);
		boolean disparada = !vitrine && e.isSprinting() && anda > 0.5f, dupla = Pegada.segura(e.getOffHandStack().getItem());
		Postura.Pose arma = Postura.arma(e, delta, c.dt / 20, disparada && ar < 0.5f, dupla);
		boolean armado = arma != null, bate = armado && Postura.golpeando(e, delta) > 0;
		float rola = Math.min(1, RolamentoCliente.mergulho(e, delta) * 1.6f), dano = 0;
		if (e.hurtTime > 0) {
			float x = MathHelper.clamp(1 - (e.hurtTime - delta) / 10, 0, 1);
			dano = x < 0.2f ? x / 0.2f : 1 - (x - 0.2f) / 0.8f;
		}
		float s = MathHelper.sin(MathHelper.TAU * (c.fase - 0.02f)), dois = MathHelper.cos(2 * MathHelper.TAU * (c.fase - 0.12f)), respira = MathHelper.sin(idade * 0.08f) * (1 - anda), sobe = (c.sobe + 1) / 2;
		float avante = -c.frente; // 1 para a frente, -1 de costas

		// o tronco
		float inc = (armado ? arma.inclina() : 1.5f) + (bate ? 0 : mais(corre, 4, armado ? 11 : 17) * anda * (avante > 0 ? avante : avante * 0.5f)) + c.agacha * 17 + c.amassa * 16 - dano * 14 + ar * mais(sobe, -2, 6) + rola * 30;
		float tr = (armado ? arma.tronco() : 0) + anda * (bate ? 0.5f : 1) * s * mais(corre, 5, 9) * avante + olha * (armado ? 0.8f : 0.3f) + dano * 9;
		float soco = e.getHandSwingProgress(delta);
		if (!armado && soco > 0) tr += MathHelper.sin(MathHelper.sqrt(soco) * MathHelper.TAU) * 11.5f * (braco(e) == Arm.LEFT ? -1 : 1);
		tr = MathHelper.clamp(tr, -75, 75);
		c.tronco = rad(tr);
		c.inclina = rad(inc);
		Quaternionf torso = new Quaternionf().rotationYXZ(c.tronco, c.inclina, 0);

		// os pés: a base da guarda, a passada, o ar e o rolamento
		float firme = anda * (bate ? 0.45f : 1), longe = 0;
		Vector3f[] pes = new Vector3f[2];
		for (int i = 0; i < 2; i++) {
			float l = i == 0 ? -1 : 1;
			Vector3f b = armado ? new Vector3f(l * 2.5f, 0, 11 * MathHelper.sin(rad(i == 0 ? arma.direita() : arma.esquerda()))) : new Vector3f(l * 2.1f, 0, i == 0 ? 0.9f : -0.7f);
			float f = (c.fase + i * 0.5f) % 1, lado = Math.abs(c.lado), abre = mais(corre, 6.6f, 8.6f) * mais(c.agacha, 1, 0.72f) * (avante < 0 ? 0.8f : 1) * (1 - 0.45f * lado), chao = mais(corre, 0.54f, 0.40f), z, h = 0;
			if (f < chao) z = -abre + 2 * abre * f / chao;
			else {
				float t = (f - chao) / (1 - chao);
				z = abre - 2 * abre * suave(t);
				h = mais(corre, 2.6f, 6.2f) * mais(c.agacha, 1, 0.6f) * MathHelper.sin(MathHelper.PI * (float) Math.pow(t, mais(corre, 0.9f, 0.72f)));
			}
			float x = l * mais(corre, 1.9f, 1.3f) - z * c.lado;
			b.lerp(new Vector3f(l < 0 ? Math.min(x, -0.5f) : Math.max(x, 0.5f), h, -z * c.frente), firme);
			b.lerp(new Vector3f(l * 2.1f, i == 0 ? mais(sobe, 1.6f, 3.4f) : mais(sobe, 3, 6.2f), i == 0 ? mais(sobe, 4.2f, 3.6f) : mais(sobe, -3.6f, -3.4f)), ar);
			b.lerp(new Vector3f(l * 2.2f, 7.5f, -4.5f), rola);
			longe = Math.max(longe, (float) Math.hypot(b.z, b.x - l * 1.9f) * (1 - suave(b.y / 3)));
			pes[i] = b;
		}
		longe = Math.min(longe, 7.6f);
		float chao = 1 - ar, desce = (12 - MathHelper.sqrt(11.85f * 11.85f - longe * longe)) * chao + (armado ? 0.9f : 0.25f) * chao + c.agacha * 3.4f + c.amassa * 4.2f + dano * 1.2f + respira * 0.12f + 0.12f + mais(corre, 0.35f, 1) * dois * anda * chao;
		desce = Math.max(0.05f, desce);
		Vector3f quadril = torso.transform(new Vector3f(0, 12, 0));
		float tx = -quadril.x * 0.55f, tz = -quadril.z * 0.55f;

		if (e.isInSneakingPose()) p.translate(0, 0.125f, 0); // o jogo afunda quem agacha; aqui quem desce é o joelho
		if (!vitrine) p.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-c.vira));
		if (armado && arma.volta() != 0) p.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-arma.volta()));
		p.translate(-tx * PX, -desce * PX, tz * PX);

		for (int i = 0; i < 2; i++) {
			float l = i == 0 ? -1 : 1;
			Membro m = i == 0 ? c.pernaD : c.pernaE;
			Vector3f de = new Vector3f(l * 1.9f, 0, 0).rotateY(c.tronco * 0.25f).add(quadril);
			alcanca(m, de, new Vector3f(pes[i].x - tx, 24 - desce - pes[i].y, pes[i].z - tz), 6, 6, 1, new Vector3f(l * 0.28f, 0, -1), 0);
		}

		// os braços
		Vector3f ombroD = torso.transform(new Vector3f(-5, 2, 0)), ombroE = torso.transform(new Vector3f(5, 2, 0));
		if (armado) {
			Quaternionf mira = new Quaternionf().rotationY(rad(olha * 0.8f));
			Vector3f solto = new Vector3f(bate ? 0 : 0.5f * s * anda, 0.5f * dois * anda + 0.28f * respira, bate ? 0 : 0.6f * s * anda), polo = new Vector3f(-0.75f, 0.55f, 0.6f), poloE = new Vector3f(0.75f, 0.55f, 0.6f);
			alcanca(c.bracoD, ombroD, mira.transform(new Vector3f(arma.mao()).add(solto)), 4, 4.3f, -1, polo, -1);
			c.armaD = new Quaternionf(mira).mul(arma.giro());
			c.vale = true;
			boolean ocupada = !e.getOffHandStack().isEmpty();
			if (dupla) {
				Postura.Pose b = Postura.segunda(e, delta, disparada && ar < 0.5f);
				alcanca(c.bracoE, ombroE, mira.transform(new Vector3f(b.mao()).add(-solto.x, solto.y, -solto.z)), 4, 4.3f, -1, poloE, 1);
				c.armaE = new Quaternionf(mira).mul(b.giro());
			} else if (!ocupada && Postura.naBoca(e, delta)) alcanca(c.bracoE, ombroE, torso.transform(new Vector3f(5.2f, 9.6f, -3.6f)), 4, 4.6f, -1, new Vector3f(0.6f, 0.2f, 0.9f), 1);
			else if (ocupada || Postura.umaMao(e, delta, disparada)) alcanca(c.bracoE, ombroE, new Vector3f(ombroE).add(bate ? new Vector3f(2, 6, 3.6f) : new Vector3f(1.3f, 7.4f - 1.5f * Math.abs(s) * corre * anda, -1.2f - 5 * s * anda)), 4, 4.6f, -1, new Vector3f(0.3f, 0.5f, 0.8f), 1);
			else {
				net.minecraft.item.Item i = e.getMainHandStack().getItem();
				Vector3f cabo = c.armaD.transform(new Vector3f(0.7071f, 0.7071f, 0)).mul(Postura.haste(i) || Postura.foice(i) ? 8 : -3.2f).add(c.bracoD.ponta);
				alcanca(c.bracoE, ombroE, cabo, 4, 4.6f, -1, poloE, 1);
			}
		} else for (int i = 0; i < 2; i++) {
			float l = i == 0 ? -1 : 1, w = -s * l * avante; // braço contrário à perna
			boolean leva = !(i == 0 == (e.getMainArm() == Arm.RIGHT) ? e.getMainHandStack() : e.getOffHandStack()).isEmpty() && !Postura.naBainha(e, e.getMainHandStack().getItem());
			float k = corre * anda;
			Vector3f v = new Vector3f(l * mais(corre, 0.9f, 0.2f), mais(k, leva ? 7.6f : 8.45f, 5.4f) - Math.abs(w) * anda * 0.6f - 1.6f * Math.max(0, w) * k + respira * 0.12f, -mais(k, leva ? 2.8f : 0.9f, 3) - mais(corre, leva ? 2.2f : 3.8f, 5.2f) * w * anda);
			v.lerp(new Vector3f(l * 4.6f, mais(sobe, 3.4f, 6.4f), -1.5f), ar * (leva ? 0.4f : 0.8f));
			v.lerp(new Vector3f(-l * 1.4f, 6.4f, -5), rola);
			alcanca(i == 0 ? c.bracoD : c.bracoE, i == 0 ? ombroD : ombroE, v.add(i == 0 ? ombroD : ombroE), 4, 4.8f, -1, new Vector3f(l * 0.22f, 0.5f, 0.8f), 0);
		}
	}

	/** Atualiza o que tem memória: a passada, o ar, o pouso, a inclinação na curva. */
	private static void lembra(Feito c, AbstractClientPlayerEntity e, float corpo, float delta, boolean vitrine) {
		float agora = e.age + delta, dt = c.quando < 0 ? 0 : agora - c.quando;
		if (vitrine || dt < 0 && dt > -1.5f) {
			c.dt = 0;
			return;
		}
		if (c.quando < 0 || dt < 0 || dt > 20) { // acabou de aparecer
			c.chao = e.age;
			c.alto = e.getY();
			c.rumo = corpo;
			c.vira = c.pouso = c.amassa = c.ar = 0;
			dt = 0;
		}
		c.quando = agora;
		c.dt = dt;
		if (dt == 0) return;
		double vx = e.getX() - e.prevX, vz = e.getZ() - e.prevZ, vy = e.getY() - e.prevY;
		float vel = (float) Math.min(1, Math.hypot(vx, vz)), g = rad(corpo), rapido = 1 - (float) Math.exp(-dt * 0.45f);
		boolean agachado = e.isInSneakingPose();
		if (vel > 0.02f) {
			float frente = (float) (vx * MathHelper.sin(g) - vz * MathHelper.cos(g)) / vel, lado = (float) (vx * MathHelper.cos(g) + vz * MathHelper.sin(g)) / vel;
			c.frente = mais(rapido, c.frente, frente);
			c.lado = mais(rapido, c.lado, lado);
		}
		c.anda = mais(rapido, c.anda, vel < 0.01f ? 0 : Math.min(1, vel / (agachado ? 0.055f : 0.16f)));
		c.corre = mais(1 - (float) Math.exp(-dt * 0.3f), c.corre, e.isSprinting() && vel > 0.1f ? 1 : 0);
		c.fase = (c.fase + dt * Math.min(0.13f, 0.03f + vel * 0.3f)) % 1;
		c.agacha = mais(rapido, c.agacha, agachado ? 1 : 0);
		if (e.isOnGround()) {
			double caiu = c.alto - e.getY();
			if (c.ar > 0.3f && caiu > 0.5) c.pouso = Math.max(c.pouso, MathHelper.clamp((float) caiu * 0.24f, 0.25f, 1));
			c.alto = e.getY();
			c.chao = e.age;
		} else c.alto = Math.max(c.alto, e.getY());
		boolean noAr = !e.isOnGround() && (e.age - c.chao >= 3 || vy > 0.2);
		c.ar = mais(1 - (float) Math.exp(-dt * (noAr ? 0.5f : 0.9f)), c.ar, noAr ? 1 : 0);
		c.sobe = mais(rapido, c.sobe, MathHelper.clamp((float) vy * 4, -1, 1));
		c.pouso *= (float) Math.exp(-dt * 0.3f);
		c.amassa = mais(1 - (float) Math.exp(-dt * 0.9f), c.amassa, c.pouso);
		float curva = MathHelper.clamp(MathHelper.wrapDegrees(corpo - c.rumo) / Math.max(dt, 0.05f) * 0.7f, -10, 10);
		c.rumo = corpo;
		c.vira = mais(1 - (float) Math.exp(-dt * 0.25f), c.vira, curva * Math.min(1, vel / 0.2f));
	}

	/**
	 * Põe a ponta do membro no alvo com dois ossos: s 1 dobra para trás (joelho), -1 para a frente (cotovelo).
	 * O polo diz para que lado a junta aponta; fora é quanto o meio do braço fica ao lado do ombro.
	 */
	static void alcanca(Membro m, Vector3f de, Vector3f alvo, float a, float b, float s, Vector3f polo, float fora) {
		m.pivo.set(de);
		m.giro.identity();
		for (int v = 0; v < (fora == 0 ? 1 : 3); v++) {
			Vector3f meio = v == 0 ? new Vector3f() : m.giro.transform(new Vector3f(fora, 0, 0)), d = new Vector3f(alvo).sub(de).sub(meio);
			float n = d.length(), l = MathHelper.clamp(n, Math.abs(a - b) + 1.2f, a + b - 0.04f);
			if (n < 1e-3f) d.set(0, 1, 0);
			else d.div(n);
			float th = (float) Math.acos(MathHelper.clamp((l * l - a * a - b * b) / (2 * a * b), -1, 1));
			Vector3f h = new Vector3f(0, a + b * MathHelper.cos(th), s * b * MathHelper.sin(th)), hn = new Vector3f(h).normalize(), j = new Vector3f(0, a, 0).sub(new Vector3f(hn).mul(hn.y * a));
			if (j.lengthSquared() < 1e-6f) j.set(0, 0, -s);
			j.normalize();
			Vector3f q = new Vector3f(polo).sub(new Vector3f(d).mul(d.dot(polo)));
			if (q.lengthSquared() < 1e-6f) q.set(1, 0, 0).sub(new Vector3f(d).mul(d.x));
			q.normalize();
			new Matrix3f(d, q, new Vector3f(d).cross(q)).mul(new Matrix3f(hn, j, new Vector3f(hn).cross(j)).transpose()).getNormalizedRotation(m.giro);
			m.dobra = s * th;
			m.ponta.set(h).add(fora, 0, 0);
			m.giro.transform(m.ponta).add(de);
		}
	}

	private static Arm braco(AbstractClientPlayerEntity e) {
		return e.preferredHand == Hand.OFF_HAND ? e.getMainArm().getOpposite() : e.getMainArm();
	}

	// ---------- o modelo ----------

	/** Antes de o jogo posar: desfaz o que só este corpo mexe. O mesmo modelo serve a todos os jogadores. */
	public static void limpa(PlayerEntityModel<?> m) {
		for (ModelPart p : new ModelPart[]{m.rightArm, m.leftArm, m.rightLeg, m.leftLeg, m.rightSleeve, m.leftSleeve, m.rightPants, m.leftPants}) Dobravel.dobrar(p, 0, 0);
		m.rightLeg.pivotX = -1.9f;
		m.leftLeg.pivotX = 1.9f;
		m.rightArm.pivotY = m.leftArm.pivotY = 2;
	}

	/** Depois de o jogo posar. Com idade 0 é o braço da primeira pessoa, que fica reto. */
	public static void posa(AbstractClientPlayerEntity e, PlayerEntityModel<?> m, float idade) {
		Feito c = de(e);
		if (idade == 0 || !c.inteiro && !c.leve) return;
		if (c.leve) {
			boolean sentado = e.hasVehicle(), escada = e.isClimbing();
			for (ModelPart p : new ModelPart[]{m.rightLeg, m.leftLeg}) Dobravel.dobrar(p, sentado ? 1.2f : escada ? 0.25f + Math.max(0, -p.pitch) * 1.3f : 0.15f + Math.max(0, p.pitch) * 0.9f, JOELHO);
			for (ModelPart p : new ModelPart[]{m.rightArm, m.leftArm}) Dobravel.dobrar(p, escada ? -0.7f : -0.3f, COTOVELO);
		} else {
			m.head.pivotY = 0;
			m.body.pivotY = 0;
			m.body.pitch = c.inclina;
			m.body.yaw = c.tronco;
			m.body.roll = 0;
			poe(m.rightLeg, c.pernaD, JOELHO);
			poe(m.leftLeg, c.pernaE, JOELHO);
			boolean soco = m.handSwingProgress > 0;
			c.livreD = braco(m.rightArm, c.bracoD, c.livreD, c.dt, c.vale || livre(m.rightArmPose, m.leftArmPose) && !(soco && braco(e) == Arm.RIGHT), c.vale);
			c.livreE = braco(m.leftArm, c.bracoE, c.livreE, c.dt, c.vale || livre(m.leftArmPose, m.rightArmPose) && !(soco && braco(e) == Arm.LEFT), c.vale);
			c.dt = 0;
		}
		m.hat.copyTransform(m.head);
		m.jacket.copyTransform(m.body);
		m.rightSleeve.copyTransform(m.rightArm);
		m.leftSleeve.copyTransform(m.leftArm);
		m.rightPants.copyTransform(m.rightLeg);
		m.leftPants.copyTransform(m.leftLeg);
	}

	/** O braço só é nosso quando não está fazendo outra coisa: arco, escudo, luneta, comida. */
	private static boolean livre(BipedEntityModel.ArmPose este, BipedEntityModel.ArmPose outro) {
		return (este == BipedEntityModel.ArmPose.EMPTY || este == BipedEntityModel.ArmPose.ITEM) && !outro.isTwoHanded();
	}

	/** Passa do gesto do jogo para o nosso, e de volta, sem pulo. */
	private static float braco(ModelPart p, Membro b, float k, float dt, boolean nosso, boolean ja) {
		k = ja ? 1 : mais(1 - (float) Math.exp(-dt * 0.8f), k, nosso ? 1 : 0);
		Quaternionf g = new Quaternionf().rotationZYX(p.roll, p.yaw, p.pitch).slerp(b.giro, k);
		float dobra = mais(k, -0.25f, b.dobra);
		gira(p, g);
		p.setPivot(b.pivo.x, b.pivo.y, b.pivo.z);
		Dobravel.dobrar(p, dobra, COTOVELO);
		return k;
	}

	private static void poe(ModelPart p, Membro m, float junta) {
		gira(p, m.giro);
		p.setPivot(m.pivo.x, m.pivo.y, m.pivo.z);
		Dobravel.dobrar(p, m.dobra, junta);
	}

	private static void gira(ModelPart p, Quaternionf g) {
		Vector3f a = g.getEulerAnglesZYX(new Vector3f());
		p.setAngles(a.x, a.y, a.z);
	}
}
