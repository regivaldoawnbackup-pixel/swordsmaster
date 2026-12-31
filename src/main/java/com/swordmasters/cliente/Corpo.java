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
		boolean vale, inteiro, leve, levantou;
		float quando = -1, dt, fase, anda, corre, agacha, ar, sobe, pouso, amassa, vira, rumo, frente = -1, lado, livreD = 1, livreE = 1;
		/** Inclinação de quem arranca e freia, e a velocidade dela; quanto tempo parado; quedas, água, voo e escada. */
		float pende, vpende, tomba, vtomba, antes, antesLado, ocio, queda, tres, boia, paira, degrau;
		/** Para onde os pés ficaram virados, onde estavam no quadro anterior e quanto estão erguidos ao trocar de base. */
		float plantado, gira;
		final float[] peZ = {99, 99}, ergue = new float[2];
		double alto;
		int chao;
		float tronco, inclina, rola;
		/** A velocidade alisada e a passada que ela pede. */
		float vel;
		Passada passada = Passada.de(0, 1);
	}

	private static final float JOELHO = 6, COTOVELO = 4, MACIO = 1.2f, PX = 0.9375f / 16;
	private static final Map<Integer, Feito> FEITOS = new HashMap<>();
	private static final Feito NADA = new Feito();

	private Corpo() {}

	static Feito de(Entity e) {
		return FEITOS.getOrDefault(e.getId(), NADA);
	}

	/** Onde está a sola de cada pé, em pixels ao longo do corpo (negativo é para a frente) e acima do chão; para os testes. */
	public static float[] pes(Entity e) {
		Feito c = de(e);
		float b = c.passada.chao();
		return new float[]{c.fase, b, c.pernaD.ponta.z, c.pernaE.ponta.z, c.vel, c.passada.ritmo()};
	}

	/** Quanto o joelho deste jogador dobra agora, em graus; para os testes. */
	public static float joelho(Entity e, boolean esquerda) {
		Feito c = de(e);
		return c.inteiro ? (float) Math.toDegrees((esquerda ? c.pernaE : c.pernaD).dobra) : 0;
	}

	/** O que o corpo está fazendo, para os testes: joelho dobrado do pouso, ar, passada e inclinação. */
	public static float[] estado(Entity e) {
		Feito c = de(e);
		return new float[]{c.tres, c.ar, c.anda, (float) Math.toDegrees(c.inclina), c.amassa};
	}

	static void passo(MinecraftClient mc) {
		if (mc.world == null) FEITOS.clear();
		else {
			FEITOS.keySet().removeIf(k -> mc.world.getEntityById(k) == null);
			if (mc.isPaused()) return;
			for (AbstractClientPlayerEntity p : CampeaoRenderer.todos(mc.world)) {
				Feito c = FEITOS.get(p.getId());
				if (c == null || !p.isOnGround()) continue;
				if (c.pende < -5.5f && c.corre > 0.12f) poeira(p, 2, 0.06); // freando: o pé raspa no chão
				if (c.tres > 0.55f && !c.levantou) poeira(p, 14, 0.2);
				c.levantou = c.tres > 0.55f;
			}
		}
	}

	/** O chão que voa em volta dos pés. */
	static void poeira(AbstractClientPlayerEntity p, int quantas, double forca) {
		var chao = p.getSteppingBlockState();
		if (chao.isAir() || Estado.ficha.efeitos > 1) return;
		var r = p.getRandom();
		var po = new net.minecraft.particle.BlockStateParticleEffect(net.minecraft.particle.ParticleTypes.BLOCK, chao);
		for (int i = 0; i < quantas; i++) {
			double a = r.nextDouble() * MathHelper.TAU, x = Math.cos(a), z = Math.sin(a), d = 0.2 + r.nextDouble() * 0.35;
			p.getWorld().addParticle(po, p.getX() + x * d, p.getY() + 0.08, p.getZ() + z * d, x * forca, 0.06 + r.nextDouble() * forca * 0.7, z * forca);
		}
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
		if (Estado.ficha.semCorpo || e.isSpectator() || e.isSleeping() || e.isDead() || e.isUsingRiptide()) return;
		if (e.isFallFlying()) {
			voa(c, e, idade, corpo, delta);
			return;
		}
		boolean emPe = e.getPose() == EntityPose.STANDING || e.getPose() == EntityPose.CROUCHING;
		if (emPe && e.isClimbing() && !e.isOnGround() && !e.hasVehicle()) {
			escala(c, e, idade, delta);
			return;
		}
		if (!emPe || e.hasVehicle()) {
			c.leve = true;
			c.quando = -1;
			return;
		}
		c.inteiro = true;
		boolean vitrine = delta == 1; // o boneco do inventário: parado, olhando para o mouse
		lembra(c, e, corpo, delta, vitrine);
		float anda = vitrine ? 0 : c.anda, corre = c.corre, ar = vitrine ? 0 : c.ar, olha = MathHelper.wrapDegrees(MathHelper.lerpAngleDegrees(delta, e.prevHeadYaw, e.headYaw) - corpo);
		boolean disparada = !vitrine && e.isSprinting() && anda > 0.5f, punhos = Luvas.veste(e), dupla = punhos || Pegada.segura(e.getOffHandStack().getItem());
		Postura.Pose arma = Postura.arma(e, delta, c.dt / 20, disparada && ar < 0.5f, dupla);
		boolean armado = arma != null, bate = armado && Postura.golpeando(e, delta) > 0;
		float rola = Math.min(1, RolamentoCliente.mergulho(e, delta) * 1.6f), dano = 0;
		if (e.hurtTime > 0) {
			float x = MathHelper.clamp(1 - (e.hurtTime - delta) / 10, 0, 1);
			dano = x < 0.2f ? x / 0.2f : 1 - (x - 0.2f) / 0.8f;
		}
		Passada passo = c.passada;
		// g: 1 com o pé direito lá na frente. O braço e o ombro direitos vão ao contrário dele; s é o balanço do braço direito
		float g = passo.frente(c.fase), s = -g, dois = passo.baixo(c.fase), respira = MathHelper.sin(idade * 0.08f) * (1 - anda), sobe = (c.sobe + 1) / 2;
		// parado há um tempo, o peso passa de uma perna para a outra; caindo de muito alto, o corpo se debate
		float peso = vitrine ? 0 : MathHelper.sin(idade * 0.031f) * c.ocio, cai = vitrine ? 0 : c.queda, boia = vitrine ? 0 : c.boia, paira = vitrine ? 0 : c.paira, tonto = vitrine ? 0 : GuardaCliente.tonto(e, delta), tensa = !vitrine && e.isUsingItem() && e.getActiveItem().getUseAction() == net.minecraft.util.UseAction.BOW ? 1 - 0.7f * anda : 0, tres = vitrine || bate ? 0 : c.tres * (1 - 0.6f * anda), rema = MathHelper.sin(idade * 0.16f), desliza = vitrine ? 0 : MovimentoCliente.desliza(e, delta), agarra = vitrine ? 0 : MovimentoCliente.agarra(e, delta);
		if (agarra > 0.3f) armado = false; // as duas mãos vão para a beirada
		float avante = -c.frente; // 1 para a frente, -1 de costas

		// o tronco
		float inc = (armado ? arma.inclina() : 1.5f) + (bate ? 0 : mais(corre, 4, armado ? 11 : 17) * anda * (avante > 0 ? avante : avante * 0.5f)) + c.agacha * 17 + c.amassa * 16 - dano * 14 + ar * (1 - boia) * (1 - paira) * mais(sobe, -2, 6) + rola * 30 + (vitrine ? 0 : c.pende * (bate ? 0.4f : 1)) + tres * 44 + cai * 14 + boia * (6 + 16 * anda * avante) + paira * 24 * anda * avante + tonto * (armado ? 4 + 3 * MathHelper.sin(idade * 0.22f) : 30 + 4 * MathHelper.sin(idade * 0.22f)) - tensa * 3 + MathHelper.sin(idade * 0.08f + 0.9f) * 0.7f * (1 - anda);
		float tr = (armado ? arma.tronco() : 0) + anda * (bate ? 0.4f : 1) * g * mais(corre, 5, 9) * avante + olha * (armado ? 0.8f : 0.3f) + dano * 9 + peso * 3.4f + tres * 16 + tonto * 5 * MathHelper.sin(idade * 0.13f) + tensa * 30 * (e.getActiveHand() == Hand.OFF_HAND == (e.getMainArm() == Arm.RIGHT) ? -1 : 1);
		inc = mais(desliza, inc, armado ? -24 : -34) + agarra * 8;
		tr = mais(desliza, tr, armado ? tr * 0.6f + 8 : 16);
		float soco = e.getHandSwingProgress(delta);
		if (!armado && soco > 0) tr += MathHelper.sin(MathHelper.sqrt(soco) * MathHelper.TAU) * 11.5f * (braco(e) == Arm.LEFT ? -1 : 1);
		tr = MathHelper.clamp(tr, -75, 75);
		c.tronco = rad(tr);
		c.inclina = rad(inc);
		Quaternionf torso = new Quaternionf().rotationYXZ(c.tronco, c.inclina, rad(peso * 1.6f));
		c.rola = rad(peso * 1.6f);

		// os pés: a base da guarda, a passada, o ar e o rolamento
		float firme = anda * (bate ? 0.75f : 1), longe = 0, preso = vitrine ? 0 : MathHelper.clamp(MathHelper.wrapDegrees(corpo - c.plantado), -40, 40) * (1 - anda) * (1 - ar);
		Vector3f[] pes = new Vector3f[2];
		for (int i = 0; i < 2; i++) {
			float l = i == 0 ? -1 : 1;
			Vector3f b = armado ? new Vector3f(l * 2.5f, 0, 11 * MathHelper.sin(rad(i == 0 ? arma.direita() : arma.esquerda()))) : new Vector3f(l * 2.1f, 0, i == 0 ? 0.9f : -0.7f);
			if (!vitrine) { // trocar de base é dar um passo: o pé que muda de lugar sai do chão
				float v = c.dt <= 0 || c.peZ[i] > 90 ? 0 : Math.abs(b.z - c.peZ[i]) / c.dt;
				if (c.dt > 0) {
					c.ergue[i] = mais(1 - (float) Math.exp(-c.dt * 0.9f), c.ergue[i], MathHelper.clamp(v * 0.75f - 0.15f, 0, 2.6f));
					c.peZ[i] = b.z;
				}
				b.y += c.ergue[i];
				// virar parado também: os pés ficam onde estavam e acompanham um de cada vez
				b.rotateY(-rad(preso)).add(0, Math.max(0, MathHelper.sin(idade * 0.62f + i * MathHelper.PI)) * c.gira * 1.9f * (1 - anda), 0);
				b.lerp(new Vector3f(l * 2.8f, 0, i == 0 ? 6.4f : -4.2f), tres);
				b.lerp(new Vector3f(l * 2.6f, 0, i == 0 ? 4.8f : -4.8f), tensa);
			}
			float f = (c.fase + i * 0.5f) % 1, z = passo.z(f), h = passo.sobe(f) * mais(corre, 2.9f, 6.2f) * mais(c.agacha, 1, 0.6f);
			float x = l * mais(corre, 1.9f, 1.3f) - z * c.lado;
			b.lerp(new Vector3f(l < 0 ? Math.min(x, -0.5f) : Math.max(x, 0.5f), h, -z * c.frente), firme);
			b.lerp(new Vector3f(l * 2.1f, i == 0 ? mais(sobe, 1.6f, 3.4f) : mais(sobe, 3, 6.2f), i == 0 ? mais(sobe, 4.2f, 3.6f) : mais(sobe, -3.6f, -3.4f)), ar);
			float bate2 = MathHelper.sin(idade * 0.9f + i * MathHelper.PI);
			b.add(0, cai * bate2 * 1.4f, cai * bate2 * 2.6f);
			b.lerp(new Vector3f(l * 2.3f, 2 + 1.3f * rema * l, 1.2f + 3.2f * rema * l + 2.4f * anda * avante), boia);
			b.lerp(new Vector3f(l * 1.9f, (i == 0 ? 0.5f : 2.2f) + 0.3f * rema, (i == 0 ? 1.4f : 3.4f) + 3 * anda * avante), paira);
			b.lerp(new Vector3f(l * 2.2f, 7.5f, -4.5f), rola);
			b.lerp(i == 0 ? new Vector3f(-1.5f, 0.7f, -9.6f) : new Vector3f(2.7f, 0.4f, 1.2f), desliza); // sentado no próprio calcanhar, a outra perna na frente
			b.lerp(new Vector3f(l * 2.1f, i == 0 ? 7.2f : 1.4f, i == 0 ? -3.8f : 1.6f), agarra);
			longe = Math.max(longe, (float) Math.hypot(b.z, b.x - l * 1.9f) * (1 - suave(b.y / 3)));
			pes[i] = b;
		}
		longe = Math.min(longe, 8.2f);
		float chao = 1 - ar, desce = (12 - MathHelper.sqrt(11.85f * 11.85f - longe * longe)) * chao + (armado ? 0.9f : 0.25f) * chao + c.agacha * 3.4f + c.amassa * 4.2f + dano * 1.2f + respira * 0.12f + 0.12f + mais(corre, 0.45f, 1.05f) * dois * anda * chao + tres * 6.4f * chao + GuardaCliente.quanto(e, delta) * 1.1f * chao + tonto * 2.2f * chao + Math.abs(peso) * 0.35f + boia * 0.7f * rema;
		desce = Math.max(0.05f, mais(desliza, desce, 8.2f));
		Vector3f quadril = torso.transform(new Vector3f(0, 12, 0));
		float tx = -quadril.x * 0.55f, tz = -quadril.z * 0.55f;

		if (e.isInSneakingPose()) p.translate(0, 0.125f, 0); // o jogo afunda quem agacha; aqui quem desce é o joelho
		if (!vitrine) p.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-c.vira - c.tomba));
		if (armado && arma.volta() != 0) p.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-arma.volta()));
		tx += peso * 0.9f - mais(corre, 0.7f, 0.35f) * passo.peso(c.fase) * anda * chao; // o peso passa por cima do pé que apoia
		p.translate(-tx * PX, -desce * PX, tz * PX);

		for (int i = 0; i < 2; i++) {
			float l = i == 0 ? -1 : 1;
			Membro m = i == 0 ? c.pernaD : c.pernaE;
			Vector3f de = new Vector3f(l * 1.9f, 0, 0).rotateY(c.tronco * 0.25f - rad(mais(corre, 5, 8)) * g * anda * avante).add(quadril); // o quadril gira com a perna, contra os ombros
			alcanca(m, de, new Vector3f(pes[i].x - tx, 24 - desce - pes[i].y, pes[i].z - tz), 6, 6, 1, new Vector3f(l * 0.28f, 0, -1), 0);
		}

		// os braços
		Vector3f ombroD = torso.transform(new Vector3f(-5, 2, 0)), ombroE = torso.transform(new Vector3f(5, 2, 0));
		if (armado) {
			Quaternionf mira = new Quaternionf().rotationY(rad(olha * 0.8f));
			float leveza = bate ? 0 : c.ocio; // parado, a ponta desenha um oito bem devagar
			Vector3f solto = new Vector3f((bate ? 0 : 0.5f * s * anda) + leveza * 0.5f * MathHelper.sin(idade * 0.045f), 0.5f * dois * anda + 0.28f * respira + leveza * 0.35f * MathHelper.sin(idade * 0.09f) - (bate ? 0 : 1.6f * cai) + c.amassa * 0.9f - ar * (1 - sobe) * (bate ? 0 : 1.2f), bate ? 0 : (punhos ? mais(corre, 1.2f, 4.4f) : 0.8f) * g * anda * avante), polo = new Vector3f(-0.75f, 0.55f, 0.6f), poloE = new Vector3f(0.75f, 0.55f, 0.6f);
			alcanca(c.bracoD, ombroD, mira.transform(new Vector3f(arma.mao()).add(solto)), 4, 4.3f, -1, polo, -1);
			c.armaD = new Quaternionf(mira).rotateX(leveza * 0.05f * MathHelper.sin(idade * 0.045f + 1)).rotateY(leveza * 0.05f * MathHelper.cos(idade * 0.045f)).mul(arma.giro());
			c.vale = true;
			boolean ocupada = !e.getOffHandStack().isEmpty();
			if (dupla) {
				Postura.Pose b = Postura.segunda(e, delta, c.dt / 20, disparada && ar < 0.5f);
				alcanca(c.bracoE, ombroE, mira.transform(new Vector3f(b.mao()).add(-solto.x, solto.y, -solto.z)), 4, 4.3f, -1, poloE, 1);
				c.armaE = new Quaternionf(mira).mul(b.giro());
			} else if (!ocupada && Postura.naBoca(e, delta)) alcanca(c.bracoE, ombroE, torso.transform(new Vector3f(5.2f, 9.6f, -3.6f)), 4, 4.6f, -1, new Vector3f(0.6f, 0.2f, 0.9f), 1);
			else if (ocupada || Postura.umaMao(e, delta, disparada)) alcanca(c.bracoE, ombroE, new Vector3f(ombroE).add(bate ? new Vector3f(2, 6, 3.6f) : new Vector3f(1.3f, 7.4f - 1.5f * Math.abs(s) * corre * anda, -1.2f - 5 * g * anda * avante)), 4, 4.6f, -1, new Vector3f(0.3f, 0.5f, 0.8f), 1);
			else {
				net.minecraft.item.Item i = e.getMainHandStack().getItem();
				float vao = 8;
				if (Postura.foice(i)) { // a mão corre pelo cabo comprido, para o lado que o ombro alcança
					Vector3f eixo = c.armaD.transform(new Vector3f(0.7071f, 0.7071f, 0));
					float frente = new Vector3f(eixo).mul(8).add(c.bracoD.ponta).distance(ombroE), tras = new Vector3f(eixo).mul(-7).add(c.bracoD.ponta).distance(ombroE);
					vao = -7 + 15 * suave((tras - frente) / 7 + 0.5f);
				}
				Vector3f cabo = c.armaD.transform(new Vector3f(0.7071f, 0.7071f, 0)).mul(Postura.haste(i) || Postura.foice(i) ? vao : Pegada.batedor(i) ? 5 : -3.2f).add(c.bracoD.ponta).add(0.45f, 0.2f, -0.35f); // um dedo ao lado, para as luvas não se atravessarem
				alcanca(c.bracoE, ombroE, cabo, 4, 4.6f, -1, poloE, 1);
			}
		} else for (int i = 0; i < 2; i++) {
			boolean lendo = e.getMainArm() == Arm.RIGHT && e.getMainHandStack().getItem() instanceof com.swordmasters.classe.MagicoItem mq && mq.tipo == com.swordmasters.classe.MagicoItem.Tipo.LIVRO;
			float l = i == 0 ? -1 : 1, w = -s * l * avante; // braço contrário à perna
			boolean livro = i == 0 && e.getMainHandStack().getItem() instanceof com.swordmasters.classe.MagicoItem mg && mg.tipo == com.swordmasters.classe.MagicoItem.Tipo.LIVRO;
			boolean leva = !(i == 0 == (e.getMainArm() == Arm.RIGHT) ? e.getMainHandStack() : e.getOffHandStack()).isEmpty() && !Postura.naBainha(e, e.getMainHandStack().getItem());
			float k = corre * anda;
			Vector3f v = new Vector3f(l * mais(corre, 0.9f, 0.2f), mais(k, leva ? 7.6f : 8.45f, 5.4f) - Math.abs(w) * anda * 0.6f - 1.6f * Math.max(0, w) * k + respira * 0.12f, -mais(k, leva ? 2.8f : 0.9f, 3) - mais(corre, leva ? 2.2f : 3.8f, 5.2f) * w * anda);
			v.lerp(new Vector3f(l * 4.6f, mais(sobe, 3.4f, 6.4f), -1.5f), ar * (leva ? 0.4f : 0.8f));
			if (lendo) { // o livro aberto na altura do peito; a outra mão lança a magia
				float solta = MathHelper.sin(MathHelper.sqrt(soco) * MathHelper.PI);
				if (livro) v.lerp(new Vector3f(1.8f, 5.2f - 0.6f * solta, -5.6f), 1 - 0.6f * k);
				else v.lerp(new Vector3f(-1.6f, 5.6f - 5.2f * solta, -3.4f - 4.6f * solta), Math.max(0.55f * (1 - k), solta));
			}
			v.add(l * cai * 1.2f, cai * 2.2f * MathHelper.sin(idade * 1.1f + i * 2.2f), cai * 2.4f * MathHelper.cos(idade * 1.1f + i * 2.2f));
			v.lerp(new Vector3f(l * (4.6f + 1.6f * rema), 4.6f, -3.6f + 2.2f * MathHelper.cos(idade * 0.16f)), boia * (leva ? 0.5f : 1));
			v.lerp(new Vector3f(l * 3, 7.2f, 2.4f * anda * avante), paira * (leva ? 0.4f : 0.9f));
			v.lerp(i == 1 ? new Vector3f(1.2f, 8.6f, -0.6f) : new Vector3f(-5.6f, 5.4f, 3.6f), tres); // uma mão no chão, a outra para trás
			float ergue = com.swordmasters.Guarda.comum(e.getMainHandStack()) ? GuardaCliente.quanto(e, delta) : 0;
			if (ergue > 0) { // arma do jogo na guarda: o antebraço atravessa o peito e a outra mão ampara
				float varre = GuardaCliente.varre(e, delta), tranco = GuardaCliente.tranco(e, delta);
				v.lerp(i == 0 == (e.getMainArm() == Arm.RIGHT) ? new Vector3f(-l * (3.6f - 7 * varre), 3.4f - 1.6f * varre, -6.4f + 2.2f * tranco) : new Vector3f(-l * 1.8f, 5, -5.8f + 2.2f * tranco), ergue);
			}
			v.lerp(new Vector3f(-l * 1.4f, 6.4f, -5), rola);
			v.lerp(i == 0 ? new Vector3f(-3.2f, 6.2f, 4.6f) : new Vector3f(3.4f, 4.4f, -4.4f), desliza);
			v.lerp(new Vector3f(-l * 1.2f, -5.4f + 9 * (1 - agarra), -5.4f), agarra);
			alcanca(i == 0 ? c.bracoD : c.bracoE, i == 0 ? ombroD : ombroE, v.add(i == 0 ? ombroD : ombroE), 4, 4.8f, -1, new Vector3f(l * 0.22f, 0.5f, 0.8f), 0);
		}
	}

	/** De asas abertas: as pernas vão juntas para trás, balançando com o vento, e a arma acompanha o corpo. */
	private static void voa(Feito c, AbstractClientPlayerEntity e, float idade, float corpo, float delta) {
		float agora = e.age + delta, dt = c.quando < 0 ? 0 : MathHelper.clamp(agora - c.quando, 0, 5);
		if (c.quando < 0) c.rumo = corpo;
		c.quando = agora;
		c.dt = dt;
		if (dt > 0) {
			c.vira = mais(1 - (float) Math.exp(-dt * 0.2f), c.vira, MathHelper.clamp(MathHelper.wrapDegrees(corpo - c.rumo) / dt * 1.6f, -14, 14));
			c.sobe = mais(1 - (float) Math.exp(-dt * 0.2f), c.sobe, MathHelper.clamp((float) (e.getY() - e.prevY) * 2, -1, 1));
			c.rumo = corpo;
			c.ar = 1;
			c.alto = e.getY();
			c.chao = e.age - 4;
			c.anda = c.corre = c.pouso = c.amassa = c.ocio = c.tres = c.queda = c.boia = c.paira = 0;
		}
		c.inteiro = true;
		c.tronco = c.rola = 0;
		c.inclina = rad(-5 * c.sobe);
		float vento = MathHelper.sin(idade * 0.55f), lento = MathHelper.sin(idade * 0.13f), mergulha = Math.max(0, -c.sobe);
		Quaternionf torso = new Quaternionf().rotationX(c.inclina);
		Vector3f quadril = torso.transform(new Vector3f(0, 12, 0));
		boolean arma = Pegada.segura(e.getMainHandStack().getItem()) && e.getMainArm() == Arm.RIGHT && !e.isUsingItem() && !Postura.naBainha(e, e.getMainHandStack().getItem()), dupla = arma && (Luvas.veste(e) || Pegada.segura(e.getOffHandStack().getItem()));
		c.vale = arma;
		for (int i = 0; i < 2; i++) {
			float l = i == 0 ? -1 : 1, treme = MathHelper.sin(idade * 0.55f + i * 2.1f) * 0.25f;
			Vector3f de = new Vector3f(l * 1.9f, 0, 0).add(quadril);
			alcanca(i == 0 ? c.pernaD : c.pernaE, de, new Vector3f(l * (1.7f - 0.4f * mergulha) - c.vira * 0.16f, 23.75f - (i == 0 ? 0 : 0.8f) * (1 - mergulha), 0.9f + (i == 0 ? 0 : 1.1f) * (1 - mergulha) + treme + 0.3f * lento), 6, 6, 1, new Vector3f(l * 0.2f, 0, -1), 0);
			Vector3f ombro = torso.transform(new Vector3f(l * 5, 2, 0));
			boolean dela = i == 0 ? arma : dupla;
			Vector3f v = dela ? new Vector3f(l * 2.6f, 7.4f, 1.6f + 0.3f * lento) : new Vector3f(l * mais(mergulha, 3.4f, 1.2f), 7.2f + treme, mais(mergulha, 1.6f, 2.4f) + treme);
			alcanca(i == 0 ? c.bracoD : c.bracoE, ombro, v.add(ombro), 4, 4.6f, -1, new Vector3f(l * 0.4f, 0.3f, 0.8f), dela ? l : 0);
			if (dela) {
				Quaternionf g = Pegada.giro(new Vector3f(-0.16f, 0.95f, 0.26f + 0.03f * vento), new Vector3f(0, 0.26f, -0.95f));
				if (i == 0) c.armaD = g;
				else c.armaE = Pegada.espelhado(g, true);
			}
		}
	}

	/** Na escada ou na trepadeira: mão e pé contrários sobem juntos, degrau por degrau. */
	private static void escala(Feito c, AbstractClientPlayerEntity e, float idade, float delta) {
		float agora = e.age + delta, dt = c.quando < 0 ? 0 : MathHelper.clamp(agora - c.quando, 0, 5);
		c.quando = agora;
		c.dt = dt;
		c.degrau += (float) (e.getY() - e.prevY) * dt * 0.62f;
		c.alto = e.getY();
		c.chao = e.age;
		c.anda = c.corre = c.ar = c.pouso = c.amassa = c.ocio = c.tres = c.queda = c.vira = c.boia = c.paira = 0;
		c.inteiro = true;
		float volta = MathHelper.sin(c.degrau * MathHelper.TAU);
		c.tronco = rad(6 * volta);
		c.inclina = rad(4);
		c.rola = 0;
		Quaternionf torso = new Quaternionf().rotationYXZ(c.tronco, c.inclina, 0);
		Vector3f quadril = torso.transform(new Vector3f(0, 12, 0));
		for (int i = 0; i < 2; i++) {
			float l = i == 0 ? -1 : 1, f = MathHelper.floorMod(c.degrau + i * 0.5f, 1), g = MathHelper.floorMod(c.degrau + 0.5f + i * 0.5f, 1);
			// três quartos do tempo puxando para baixo; no resto, a mão solta e vai buscar o degrau de cima
			float puxa = f < 0.7f ? f / 0.7f : 1 - suave((f - 0.7f) / 0.3f), solta = f < 0.7f ? 0 : MathHelper.sin((f - 0.7f) / 0.3f * MathHelper.PI);
			float pisa = g < 0.7f ? g / 0.7f : 1 - suave((g - 0.7f) / 0.3f), ergue = g < 0.7f ? 0 : MathHelper.sin((g - 0.7f) / 0.3f * MathHelper.PI);
			alcanca(i == 0 ? c.bracoD : c.bracoE, torso.transform(new Vector3f(l * 5, 2, 0)), new Vector3f(l * 3.8f, mais(puxa, -3.4f, 4.2f), -6.4f + 1.8f * solta), 4, 4.8f, -1, new Vector3f(l * 0.9f, 0.6f, 0.2f), 0);
			alcanca(i == 0 ? c.pernaD : c.pernaE, new Vector3f(l * 1.9f, 0, 0).add(quadril), new Vector3f(l * 2.5f, mais(pisa, 16.8f, 22.6f), -3.6f + 1.9f * ergue), 6, 6, 1, new Vector3f(l * 0.7f, 0, -1), 0);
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
			c.vira = c.pouso = c.amassa = c.ar = c.pende = c.vpende = c.tomba = c.vtomba = c.antes = c.antesLado = c.ocio = c.queda = c.tres = c.boia = c.paira = c.gira = 0;
			c.plantado = corpo;
			c.peZ[0] = c.peZ[1] = 99;
			dt = 0;
		}
		c.quando = agora;
		c.dt = dt;
		if (dt == 0) return;
		double vx = e.getX() - e.prevX, vz = e.getZ() - e.prevZ, vy = e.getY() - e.prevY;
		float vel = (float) Math.min(1, Math.hypot(vx, vz)), g = rad(corpo), rapido = 1 - (float) Math.exp(-dt * 0.45f);
		boolean agachado = e.isInSneakingPose();
		// arrancar joga o corpo para a frente, frear joga para trás, e uma mola devolve o equilíbrio
		float vf = (float) (-vx * MathHelper.sin(g) + vz * MathHelper.cos(g)), vl = (float) (vx * MathHelper.cos(g) + vz * MathHelper.sin(g));
		if (vel > 0.9f) vf = vl = 0;
		boolean solo = e.isOnGround();
		float alvo = solo ? MathHelper.clamp((vf - c.antes) * 95, -16, 13) : 0, alvoL = solo ? MathHelper.clamp((vl - c.antesLado) * 60, -9, 9) + MathHelper.clamp(vl * 14, -3, 3) : 0, h = Math.min(dt, 4) / 4;
		for (int n = 0; n < 4; n++) {
			c.antes = mais(1 - (float) Math.exp(-h * 0.35f), c.antes, vf);
			c.antesLado = mais(1 - (float) Math.exp(-h * 0.35f), c.antesLado, vl);
			c.vpende += ((alvo - c.pende) * 0.30f - c.vpende * 0.62f) * h;
			c.pende += c.vpende * h;
			c.vtomba += ((alvoL - c.tomba) * 0.30f - c.vtomba * 0.62f) * h;
			c.tomba += c.vtomba * h;
		}
		if (vel > 0.02f) {
			float frente = (float) (vx * MathHelper.sin(g) - vz * MathHelper.cos(g)) / vel, lado = (float) (vx * MathHelper.cos(g) + vz * MathHelper.sin(g)) / vel;
			c.frente = mais(rapido, c.frente, frente);
			c.lado = mais(rapido, c.lado, lado);
		}
		c.anda = mais(rapido, c.anda, vel < 0.01f ? 0 : Math.min(1, vel / 0.05f));
		c.vel = mais(rapido, c.vel, vel);
		c.passada = Passada.de(c.vel, (1 - 0.45f * Math.abs(c.lado)) * (c.frente > 0 ? 0.85f : 1) * (agachado ? 0.85f : 1));
		c.corre = mais(1 - (float) Math.exp(-dt * 0.3f), c.corre, e.isSprinting() && vel > 0.1f ? 1 : 0);
		// o ritmo é o que faz o pé acompanhar o chão; andando de lado, a perna abre menos e pisa mais vezes
		c.fase = (c.fase + dt * c.passada.ritmo()) % 1;
		c.agacha = mais(rapido, c.agacha, agachado ? 1 : 0);
		if (e.isOnGround()) {
			double caiu = c.alto - e.getY();
			if (c.ar > 0.3f && caiu > 4.5 && c.boia < 0.2f) c.tres = MathHelper.clamp((float) caiu * 0.13f, 0.8f, 1);
			if (c.ar > 0.3f && caiu > 0.5) c.pouso = Math.max(c.pouso, MathHelper.clamp((float) caiu * 0.24f, 0.25f, 1));
			c.alto = e.getY();
			c.chao = e.age;
		} else c.alto = Math.max(c.alto, e.getY());
		boolean noAr = !e.isOnGround() && (e.age - c.chao >= 3 || vy > 0.2);
		c.ar = mais(1 - (float) Math.exp(-dt * (noAr ? 0.5f : 0.9f)), c.ar, noAr ? 1 : 0);
		c.sobe = mais(rapido, c.sobe, MathHelper.clamp((float) vy * 4, -1, 1));
		boolean agua = e.isTouchingWater() && !e.isOnGround();
		c.boia = mais(1 - (float) Math.exp(-dt * 0.25f), c.boia, agua ? 1 : 0);
		c.paira = mais(1 - (float) Math.exp(-dt * 0.22f), c.paira, noAr && !agua && e.age - c.chao > 12 && Math.abs(vy) < 0.06 ? 1 : 0);
		c.queda = mais(1 - (float) Math.exp(-dt * 0.2f), c.queda, noAr && !agua && vy < -0.75 ? 1 : 0);
		c.tres = c.tres < 0.02f ? 0 : c.tres * (float) Math.exp(-dt * (c.tres > 0.6f ? 0.05f : 0.24f));
		c.ocio = mais(1 - (float) Math.exp(-dt * (vel < 0.01f && e.isOnGround() && !agachado ? 0.03f : 0.4f)), c.ocio, vel < 0.01f && e.isOnGround() && !agachado ? 1 : 0);
		float preso = Math.abs(MathHelper.wrapDegrees(corpo - c.plantado));
		c.gira = mais(rapido, c.gira, vel < 0.05f && preso > 6 ? Math.min(1, preso / 22) : 0);
		c.plantado += MathHelper.wrapDegrees(corpo - c.plantado) * (1 - (float) Math.exp(-dt * (vel > 0.05f ? 0.8f : 0.16f)));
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
		m.head.roll = m.hat.roll = 0;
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
			float cai = GuardaCliente.tonto(e, MinecraftClient.getInstance().getRenderTickCounter().getTickDelta(true));
			if (cai > 0) {
				m.head.pitch = mais(cai, m.head.pitch, 0.62f + 0.10f * MathHelper.sin(idade * 0.22f));
				m.head.roll = cai * 0.16f * MathHelper.sin(idade * 0.17f);
			}
			m.body.pivotY = 0;
			m.body.pitch = c.inclina;
			m.body.yaw = c.tronco;
			m.body.roll = c.rola;
			poe(m.rightLeg, c.pernaD, JOELHO);
			poe(m.leftLeg, c.pernaE, JOELHO);
			boolean soco = m.handSwingProgress > 0 && !(e.getMainHandStack().getItem() instanceof com.swordmasters.classe.MagicoItem g && g.tipo == com.swordmasters.classe.MagicoItem.Tipo.LIVRO);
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
		Vector3f a = com.swordmasters.Giros.angulos(g);
		p.setAngles(a.x, a.y, a.z);
	}
}
