package com.swordmasters.cliente;

import com.swordmasters.EspadaItem;
import com.swordmasters.classe.ReliquiaItem;
import com.swordmasters.mixin.cliente.MaoAccessor;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import org.joml.Matrix3f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.HashMap;
import java.util.Map;

/**
 * Como a mão segura as espadas: o punho fecha no meio do cabo, a lâmina fica erguida para a frente
 * e, em primeira pessoa, o braço do jogador aparece e faz o golpe junto com a arma.
 * O modelo vem na diagonal do item: o cabo perto de (0,0), a ponta para (1,1) e o fio para (1,-1).
 */
public final class Pegada {
	/** Um momento do golpe: quando, onde está o punho (na câmera) e para onde a arma aponta. */
	private record Quadro(float t, Vector3f onde, Quaternionf giro) {}

	private static final class Golpe {
		Vector3f onde = new Vector3f();
		Quaternionf giro = new Quaternionf(), deGiro = new Quaternionf();
		Vector3f deOnde = new Vector3f();
		float inicio = -100, antes, trocou = -100, travou = -1, quando = -1, corre, anda, pouso, fase;
		boolean chao = true;
		int vez = -1;
		Item item;
	}

	private static final float DURA = 9, BRACO = 0.52f, RAIZ = MathHelper.SQUARE_ROOT_OF_TWO / 2;
	/** Da diagonal do item para os eixos: fio, ponta, face. */
	private static final Matrix3f DIAGONAL = new Matrix3f(new Vector3f(RAIZ, -RAIZ, 0), new Vector3f(RAIZ, RAIZ, 0), new Vector3f(0, 0, 1)).transpose();
	static final Vector3f COTOVELO = new Vector3f(0.66f, -0.86f, -0.28f);

	private static final Quadro PARADA = q(0, 0.44f, -0.36f, -0.78f, -0.16f, 0.88f, -0.44f, -0.6f, -0.1f, -0.7f), LANCA = q(0, 0.42f, -0.34f, -0.70f, -0.16f, 0.62f, -0.77f, -0.6f, -0.1f, -0.7f);
	/** Na bainha: só o cabo e a guarda aparecem no canto, com a lâmina para trás. */
	private static final Quadro GUARDADA = q(0, -0.36f, -0.44f, -0.84f, -0.22f, -0.42f, 0.88f, 0, 0.90f, 0.42f);
	/** Correndo: a arma deita atravessada na frente do corpo e balança com a passada. */
	private static final Quadro CORRIDA = q(0, 0.40f, -0.45f, -0.76f, -0.72f, 0.60f, -0.34f, -0.45f, -0.70f, -0.55f), CORRIDA_HASTE = q(0, 0.44f, -0.42f, -0.68f, -0.62f, 0.56f, -0.55f, -0.5f, -0.5f, -0.6f);
	/** A guarda: a lâmina atravessada na altura dos olhos; no aparo ela varre para fora. */
	private static final Quadro CRUZADA = q(0, 0.30f, -0.30f, -0.74f, -0.86f, 0.46f, -0.16f, -0.34f, -0.82f, -0.46f), VARRIDA = q(0, 0.56f, -0.10f, -0.86f, 0.30f, 0.72f, -0.62f, 0.72f, -0.30f, -0.60f);
	/** Juntando força: a arma recua por cima do ombro; soltando, ela atravessa a tela inteira. */
	private static final Quadro CARREGADA = q(0, 0.50f, -0.26f, -0.80f, 0.36f, 0.90f, 0.24f, 0.5f, 0.0f, -0.85f);
	private static final Quadro[] PESADA = {
			q(0.10f, 0.58f, -0.10f, -0.68f, 0.44f, 0.72f, 0.54f, 0.5f, 0.2f, -0.8f),
			q(0.30f, 0.20f, -0.14f, -0.92f, -0.20f, 0.36f, -0.91f, -0.9f, -0.35f, 0.05f),
			q(0.48f, -0.30f, -0.42f, -0.80f, -0.92f, -0.26f, -0.30f, -0.3f, -0.85f, 0.4f),
			q(0.70f, -0.30f, -0.44f, -0.78f, -0.90f, -0.22f, -0.34f, -0.3f, -0.85f, 0.4f)};
	/** O cajado em pé ao lado, e a pancada para a frente que solta a magia. */
	private static final Quadro EM_PE = q(0, 0.50f, -0.40f, -0.82f, -0.06f, 0.96f, -0.26f, -0.6f, -0.1f, -0.7f);
	private static final Quadro[] CONJURO = {
			q(0.16f, 0.54f, -0.22f, -0.66f, 0.10f, 0.96f, 0.26f, -0.6f, -0.1f, -0.7f),
			q(0.34f, 0.30f, -0.22f, -1.00f, -0.16f, 0.66f, -0.74f, -0.6f, -0.3f, -0.6f),
			q(0.58f, 0.31f, -0.24f, -0.98f, -0.16f, 0.70f, -0.70f, -0.6f, -0.3f, -0.6f)};
	private static final Quadro[][] CORTES = {
			{ // de cima da direita para baixo da esquerda
					q(0.12f, 0.58f, -0.14f, -0.70f, 0.42f, 0.88f, 0.22f, -0.7f, 0.1f, -0.7f),
					q(0.27f, 0.22f, -0.20f, -0.86f, -0.30f, 0.42f, -0.86f, -0.8f, -0.55f, 0),
					q(0.46f, -0.18f, -0.40f, -0.80f, -0.86f, -0.18f, -0.48f, -0.4f, -0.85f, 0.3f),
					q(0.60f, -0.14f, -0.42f, -0.78f, -0.80f, -0.05f, -0.55f, -0.4f, -0.8f, 0.3f)},
			{ // volta da esquerda para a direita
					q(0.13f, -0.12f, -0.26f, -0.76f, -0.90f, 0.42f, -0.10f, 0.4f, 0.8f, -0.5f),
					q(0.28f, 0.16f, -0.24f, -0.88f, -0.18f, 0.25f, -0.95f, 0.95f, 0.1f, -0.1f),
					q(0.46f, 0.58f, -0.26f, -0.74f, 0.72f, 0.30f, -0.62f, 0.6f, -0.2f, 0.7f),
					q(0.60f, 0.57f, -0.29f, -0.74f, 0.62f, 0.42f, -0.62f, 0.6f, -0.2f, 0.7f)},
			{ // de cima para baixo
					q(0.14f, 0.36f, 0.02f, -0.66f, -0.05f, 0.85f, 0.52f, -0.05f, 0.5f, -0.85f),
					q(0.28f, 0.26f, -0.10f, -0.86f, -0.22f, 0.55f, -0.80f, -0.1f, -0.8f, -0.55f),
					q(0.44f, 0.24f, -0.44f, -0.82f, -0.24f, -0.20f, -0.95f, -0.1f, -0.95f, 0.2f),
					q(0.60f, 0.25f, -0.44f, -0.82f, -0.24f, -0.10f, -0.95f, -0.1f, -0.95f, 0.2f)}};
	/** A foice em primeira pessoa: em pé ao lado, e a lâmina atravessa a tela inteira, na horizontal. */
	private static final Quadro FOICE = q(0, 0.56f, -0.50f, -0.88f, 0.04f, 0.92f, -0.38f, -0.30f, -0.08f, -0.95f), CORRIDA_FOICE = q(0, 0.58f, -0.52f, -0.80f, -0.20f, 0.86f, -0.46f, -0.42f, -0.1f, -0.90f);
	private static final Quadro[][] CEIFAS = {
			{ // colhe da direita para a esquerda
					q(0.14f, 0.66f, -0.26f, -0.62f, 0.86f, 0.34f, 0.40f, 0.42f, 0, -0.86f),
					q(0.29f, 0.18f, -0.28f, -0.96f, 0.05f, 0.14f, -0.99f, -1, 0, 0),
					q(0.46f, -0.32f, -0.36f, -0.82f, -0.92f, 0.04f, -0.38f, -0.38f, 0, 0.92f),
					q(0.66f, -0.34f, -0.38f, -0.80f, -0.90f, 0.02f, -0.44f, -0.44f, 0, 0.90f)},
			{ // vira a lâmina e volta, subindo
					q(0.15f, -0.24f, -0.38f, -0.78f, -0.92f, 0.06f, -0.36f, 0.36f, 0, -0.92f),
					q(0.30f, 0.14f, -0.30f, -0.95f, -0.04f, 0.16f, -0.98f, 1, 0.1f, 0),
					q(0.46f, 0.58f, -0.22f, -0.78f, 0.84f, 0.42f, -0.34f, 0.34f, 0, 0.84f),
					q(0.66f, 0.60f, -0.24f, -0.76f, 0.80f, 0.46f, -0.36f, 0.36f, 0, 0.80f)},
			{ // a volta inteira: recua mais e varre mais fundo
					q(0.16f, 0.70f, -0.16f, -0.56f, 0.74f, 0.46f, 0.60f, 0.62f, 0, -0.76f),
					q(0.32f, 0.16f, -0.22f, -1.00f, 0, 0.18f, -0.98f, -1, 0, 0),
					q(0.48f, -0.40f, -0.32f, -0.78f, -0.96f, 0.06f, -0.20f, -0.20f, 0, 0.96f),
					q(0.72f, -0.42f, -0.34f, -0.76f, -0.95f, 0.04f, -0.26f, -0.26f, 0, 0.95f)}};
	/** Lança e tridente furam em linha reta. */
	private static final Quadro[] ESTOCADA = {
			q(0.13f, 0.48f, -0.32f, -0.56f, -0.12f, 0.40f, -0.90f, -0.6f, -0.3f, -0.5f),
			q(0.28f, 0.20f, -0.27f, -1.00f, -0.20f, 0.33f, -0.92f, -0.6f, -0.3f, -0.2f),
			q(0.48f, 0.21f, -0.27f, -0.98f, -0.20f, 0.33f, -0.92f, -0.6f, -0.3f, -0.2f)};
	private static final Map<Long, Golpe> GOLPES = new HashMap<>();

	private Pegada() {}

	private static Quadro q(float t, float x, float y, float z, float ax, float ay, float az, float fx, float fy, float fz) {
		return new Quadro(t, new Vector3f(x, y, z), giro(new Vector3f(ax, ay, az), new Vector3f(fx, fy, fz)));
	}

	/** O giro que leva o modelo a apontar para "ponta" com o fio virado para "fio". */
	static Quaternionf giro(Vector3f ponta, Vector3f fio) {
		Vector3f a = new Vector3f(ponta).normalize(), f = new Vector3f(fio).sub(new Vector3f(a).mul(a.dot(fio))).normalize();
		return new Matrix3f(f, a, new Vector3f(f).cross(a)).mul(DIAGONAL).getNormalizedRotation(new Quaternionf());
	}

	/** Espadas e armas dos chefes; a manopla do Titã veste a mão e fica como estava. */
	static boolean segura(Item i) {
		if (cajado(i)) return true;
		return com.swordmasters.Guarda.arma(i) && !(i instanceof ReliquiaItem && Registries.ITEM.getId(i).getPath().equals("punho_tita"));
	}

	static boolean cajado(Item i) {
		return i instanceof com.swordmasters.classe.MagicoItem m && m.tipo == com.swordmasters.classe.MagicoItem.Tipo.CAJADO;
	}

	/** Lâmina de um palmo: adagas, kunai e a presa da hidra. */
	static boolean curta(Item i) {
		return i instanceof com.swordmasters.classe.ArmaItem a && !a.martelo && !a.luva || i instanceof com.swordmasters.classe.MagicoItem m && m.nome.equals("kunai_sombria");
	}

	/** Cabeça pesada na ponta de um cabo: martelos e maça. */
	static boolean batedor(Item i) {
		return i instanceof com.swordmasters.classe.ArmaItem a && a.martelo || i instanceof com.swordmasters.classe.MagicoItem m && (m.nome.equals("martelo_guerra") || m.nome.equals("maca_sagrada"));
	}

	private static boolean haste(Item i) {
		return foice(i) || estocada(i) || cajado(i);
	}

	private static boolean foice(Item i) {
		return com.swordmasters.Foice.eh(i);
	}

	static boolean estocada(Item i) {
		return i instanceof EspadaItem e && (e.tipo == com.swordmasters.Elemento.WITHER || e.tipo == com.swordmasters.Elemento.ASTRAL);
	}

	/** Em que altura do cabo a mão fecha, em pixels do modelo. De perto ela desce um pouco, para sobrar cabo até a guarda. */
	private static float altura(Item i, boolean olho) {
		if (cajado(i)) return olho ? 7.4f : 8.6f;
		if (foice(i)) return olho ? 9 : 10;
		if (haste(i)) return 9;
		if (batedor(i)) return olho ? 3.6f : 4.6f;
		if (curta(i)) return olho ? 1.3f : 2.1f;
		boolean curto = i instanceof ReliquiaItem && switch (Registries.ITEM.getId(i).getPath()) {
			case "presa_hidra", "lamina_brasas", "oitava_lamina", "quebra_eras" -> true;
			default -> false;
		};
		return (olho ? 1.7f : 3.1f) - (curto ? 1.3f : 0);
	}

	/** Põe o ponto da pegada na origem; a foice é virada, para a lâmina ir na frente. */
	static void encaixa(MatrixStack p, Item i, boolean olho) {
		float t = foice(i) ? olho ? 0.94f : 1.66f : olho ? haste(i) ? 0.66f : 0.78f : haste(i) ? 1.12f : 1.2f; // a foice é maior do que quem a carrega
		if (foice(i)) p.multiply(new Quaternionf().rotationAxis(MathHelper.PI, RAIZ, RAIZ, 0));
		p.scale(t, t, t);
		float g = altura(i, olho) * RAIZ / 16;
		p.translate(-g, -g, -0.5f);
	}

	/** Cada arma de chefe tem a própria ordem de golpes. */
	private static Quadro[] golpe(Item i, int vez) {
		if (foice(i)) return vez == 6 ? CEIFAS[2] : CEIFAS[vez];
		if (vez == 6) return PESADA;
		if (cajado(i)) return CONJURO;
		if (estocada(i)) return ESTOCADA;
		if (batedor(i)) return CORTES[new int[]{2, 0, 1}[vez]];
		if (curta(i)) return vez == 1 ? ESTOCADA : CORTES[vez == 0 ? 1 : 0];
		if (!(i instanceof ReliquiaItem)) return CORTES[vez];
		if (((ReliquiaItem) i).fase > 0) return CORTES[new int[]{0, 2, 1}[vez]];
		int[] ordem = switch (Registries.ITEM.getId(i).getPath()) { // 3 é a estocada
			case "presa_hidra" -> new int[]{3, 1, 3};
			case "lamina_brasas" -> new int[]{1, 0, 2};
			case "lamina_primordial" -> new int[]{2, 0, 1};
			case "lamina_partida" -> new int[]{0, 1, 3};
			case "quebra_eras" -> new int[]{2, 0, 2};
			default -> new int[]{0, 1, 2};
		};
		return ordem[vez] == 3 ? ESTOCADA : CORTES[ordem[vez]];
	}

	// ---------- terceira pessoa ----------

	/** A matriz vem do punho: x para fora, y para a frente e z para cima, com o braço 18 graus adiantado. */
	static void terceira(MatrixStack p, LivingEntity e, ItemStack s, boolean esquerda) {
		if (Postura.vale(e, esquerda)) {
			Postura.mao(p, e, esquerda);
			encaixa(p, s.getItem(), false);
			return;
		}
		float d = MinecraftClient.getInstance().getRenderTickCounter().getTickDelta(true), l = esquerda ? -1 : 1, golpe = 0;
		if (e != null && e.handSwinging && (e.getMainArm() == net.minecraft.util.Arm.LEFT == esquerda) == (e.preferredHand != Hand.OFF_HAND)) golpe = MathHelper.sin(MathHelper.sqrt(e.getHandSwingProgress(d)) * MathHelper.PI);
		// o pulso quebra no golpe: a lâmina desce junto com o braço
		float sobe = (float) Math.toRadians((estocada(s.getItem()) ? 26 : 38) - 52 * golpe), c = MathHelper.cos(sobe), n = MathHelper.sin(sobe);
		Vector3f frente = new Vector3f(0, 0.951f, -0.309f), cima = new Vector3f(0, 0.309f, 0.951f), ponta = new Vector3f(frente).mul(c).add(new Vector3f(cima).mul(n)).add(0.12f, 0, 0).normalize(), fio = new Vector3f(frente).mul(n).sub(new Vector3f(cima).mul(c));
		p.translate(0, -0.115f, 0.1125f);
		Quaternionf g = new Quaternionf().rotationAxis((float) Math.toRadians(22), ponta).mul(giro(ponta, fio));
		p.multiply(espelhado(g, esquerda));
		encaixa(p, s.getItem(), false);
	}

	/**
	 * O mesmo giro na outra mão. O modelo não é simétrico pela diagonal, então não basta trocar sinais:
	 * espelha ponta e fio e monta o giro de novo.
	 */
	static Quaternionf espelhado(Quaternionf g, boolean esquerda) {
		if (!esquerda) return g;
		Vector3f ponta = g.transform(new Vector3f(RAIZ, RAIZ, 0)), fio = g.transform(new Vector3f(RAIZ, -RAIZ, 0));
		ponta.x = -ponta.x;
		fio.x = -fio.x;
		return giro(ponta, fio);
	}

	// ---------- primeira pessoa ----------

	/** A mão direita está no meio de um golpe, em primeira pessoa. */
	static boolean cortando(net.minecraft.entity.Entity e) {
		Golpe g = GOLPES.get((long) e.getId() << 1);
		float u = g == null ? 9 : Postura.tempo(e.age + MinecraftClient.getInstance().getRenderTickCounter().getTickDelta(true) - g.inicio, g.travou) / DURA;
		return u > 0.08f && u < 0.66f;
	}

	static void acertou(net.minecraft.entity.Entity e) {
		Golpe g = GOLPES.get((long) e.getId() << 1);
		if (g != null && g.travou < 0 && e.age - g.inicio < DURA) g.travou = Math.max(0.1f, e.age - g.inicio);
	}

	private static float suave(float u) {
		return u * u * (3 - 2 * u);
	}

	/** Desfaz o balanço comum do jogo: a matriz volta a ser a da câmera (com a subida da mão ao trocar de item). */
	static void desfaz(MatrixStack p, AbstractClientPlayerEntity e, Hand h, float d, float l, float volta) {
		boolean usando = e.isUsingItem() && e.getItemUseTimeLeft() > 0 && e.getActiveHand() == h;
		float s = !usando && !e.isUsingRiptide() && e.preferredHand == h || !usando && !e.isUsingRiptide() && e.preferredHand == null && h == Hand.MAIN_HAND ? e.getHandSwingProgress(d) : 0;
		float r = MathHelper.sqrt(s), f = MathHelper.sin(s * s * MathHelper.PI), g = MathHelper.sin(r * MathHelper.PI);
		if (s > 0) {
			Malha.girar(p, 0, 45 * l, 0);
			Malha.girar(p, 80 * g, 0, 0);
			Malha.girar(p, 0, 0, 20 * g * l);
			Malha.girar(p, 0, -(45 - 20 * f) * l, 0);
			p.translate(0.4f * g * l, -0.2f * MathHelper.sin(r * MathHelper.TAU), 0.2f * MathHelper.sin(s * MathHelper.PI));
		}
		p.translate(-0.56f * l, 0.52f + volta, 0.72f);
	}

	/** Braço e arma em primeira pessoa. Devolve com a matriz já no modelo da arma. */
	static void primeira(MatrixStack p, VertexConsumerProvider vcp, LivingEntity quem, ItemStack s, boolean esquerda, int luz) {
		MinecraftClient mc = MinecraftClient.getInstance();
		Item i = s.getItem();
		float d = mc.getRenderTickCounter().getTickDelta(true), l = esquerda ? -1 : 1;
		Quadro base = cajado(i) ? EM_PE : foice(i) ? FOICE : estocada(i) ? LANCA : PARADA;
		float dentro = quem == null || !Postura.katana(i) ? 0 : suave(Postura.guardada(quem, d));
		if (dentro > 0) base = new Quadro(0, new Vector3f(base.onde).lerp(GUARDADA.onde, dentro), new Quaternionf(base.giro).slerp(GUARDADA.giro, dentro));
		Vector3f onde = new Vector3f(base.onde);
		Quaternionf giro = new Quaternionf(base.giro);
		if (quem instanceof AbstractClientPlayerEntity e) {
			Hand h = e.getMainArm() == net.minecraft.util.Arm.LEFT == esquerda ? Hand.MAIN_HAND : Hand.OFF_HAND;
			Golpe g = GOLPES.computeIfAbsent((long) e.getId() << 1 | (esquerda ? 1 : 0), k -> new Golpe());
			float agora = e.age + d, bate = e.preferredHand == h ? e.getHandSwingProgress(d) : 0, u = Postura.tempo(agora - g.inicio, g.travou) / DURA;
			if (agora < g.inicio || agora < g.trocou) g.inicio = g.trocou = -100;
			float dt = MathHelper.clamp(agora - g.quando, 0, 3), vel = (float) Math.hypot(e.getX() - e.prevX, e.getZ() - e.prevZ);
			g.quando = agora;
			g.corre += ((e.isSprinting() && e.isOnGround() && vel > 0.1f ? 1 : 0) - g.corre) * (1 - (float) Math.exp(-dt * 0.32f));
			g.anda += (Math.min(1, vel / 0.2f) - g.anda) * (1 - (float) Math.exp(-dt * 0.4f));
			g.fase += dt * (0.03f + vel * 0.3f) * MathHelper.TAU;
			if (e.isOnGround() && !g.chao) g.pouso = MathHelper.clamp(-(float) e.getVelocity().y * 0.9f + 0.35f, 0.3f, 1);
			g.chao = e.isOnGround();
			g.pouso *= (float) Math.exp(-dt * 0.32f);
			// a passada: o punho desenha um oito deitado, e na corrida a arma vem atravessada
			float corre = g.corre * (1 - dentro), balanco = MathHelper.sin(g.fase) * g.anda, dois = MathHelper.cos(g.fase * 2) * g.anda;
			Quadro la = foice(i) ? CORRIDA_FOICE : estocada(i) ? CORRIDA_HASTE : CORRIDA;
			base = new Quadro(0, new Vector3f(base.onde).lerp(la.onde, corre).add(balanco * (0.010f + 0.026f * corre), dois * (0.006f + 0.016f * corre) - g.pouso * 0.075f, 0.012f * balanco * corre), new Quaternionf(base.giro).slerp(la.giro, corre));
			float junta = GuardaCliente.carga(e, d);
			if (junta >= 0 && h == Hand.MAIN_HAND) {
				float k = suave(MathHelper.clamp(junta / 5, 0, 1)), treme = Math.min(1, junta / com.swordmasters.Carga.CHEIA) * 0.006f;
				base = new Quadro(0, base.onde.lerp(CARREGADA.onde, k).add(treme * MathHelper.sin(agora * 5), treme * MathHelper.cos(agora * 6.3f), 0), base.giro.slerp(CARREGADA.giro, k));
			}
			float guarda = GuardaCliente.quanto(e, d);
			if (guarda > 0) {
				float varre = GuardaCliente.varre(e, d), tranco = GuardaCliente.tranco(e, d);
				Vector3f ali = new Vector3f(CRUZADA.onde).lerp(VARRIDA.onde, varre).add(0, -0.05f * tranco, 0.13f * tranco);
				base = new Quadro(0, base.onde.lerp(ali, guarda), base.giro.slerp(new Quaternionf(CRUZADA.giro).slerp(VARRIDA.giro, varre), guarda));
			}
			onde.set(base.onde);
			giro.set(base.giro);
			if (g.item != i) {
				g.item = i;
				g.trocou = agora;
				g.inicio = -100;
				u = 99;
			}
			// um golpe novo só interrompe o anterior depois que a lâmina já passou
			if (bate > 0 && (g.antes == 0 || bate < g.antes) && u > 0.5f) {
				int corpo = Postura.vez(e);
				g.vez = foice(i) && corpo > 0 && corpo < 4 ? corpo - 1 : dentro > 0.4f || Postura.sacando(quem) || corpo == 4 ? 1 : corpo == 6 ? 6 : corpo == 5 ? 2 : agora - g.inicio > 30 ? 0 : (g.vez + 1) % CORTES.length;
				if (u >= 1) {
					g.onde.set(base.onde);
					g.giro.set(base.giro);
				}
				g.deOnde.set(g.onde);
				g.deGiro.set(g.giro);
				g.inicio = agora;
				g.travou = -1;
				u = 0;
			}
			g.antes = bate;
			if (u < 1) {
				Quadro[] k = golpe(i, Math.max(0, g.vez));
				int n = 0;
				while (n < k.length && k[n].t <= u) n++;
				Quadro a = n == 0 ? new Quadro(0, g.deOnde, g.deGiro) : k[n - 1], b = n == k.length ? new Quadro(1, base.onde, base.giro) : k[n];
				Quadro z = n == 0 ? null : n == 1 ? new Quadro(0, g.deOnde, g.deGiro) : k[n - 2], y = n == k.length ? null : n + 1 == k.length ? new Quadro(1, base.onde, base.giro) : k[n + 1];
				float x = MathHelper.clamp((u - a.t) / (b.t - a.t), 0, 1);
				float[] t = {z == null ? 0 : z.t, a.t, b.t, y == null ? 1 : y.t};
				onde = Postura.curva(z == null ? null : z.onde, a.onde, b.onde, y == null ? null : y.onde, t, x);
				giro = Postura.curva(z == null ? null : z.giro, a.giro, b.giro, y == null ? null : y.giro, t, x);
			}
			g.onde.set(onde);
			g.giro.set(giro);
			// depois de bater, o jogo abaixa a arma para mostrar a recarga; aqui ela quase não desce, para o golpe aparecer
			float volta = 0;
			if (h == Hand.MAIN_HAND && e.getMainHandStack().getItem() == i) {
				MaoAccessor m = (MaoAccessor) mc.getEntityRenderDispatcher().getHeldItemRenderer();
				volta = 0.6f * (1 - MathHelper.lerp(d, m.swordmasters$antes(), m.swordmasters$agora())) * 0.88f * suave(MathHelper.clamp((agora - g.trocou - 2) / 8, 0, 1));
			}
			desfaz(p, e, h, d, l, volta);
			if (!e.isInvisible() && dentro < 1) braco(p, vcp, e, onde, esquerda, luz);
			if (foice(i) && !e.isInvisible() && !esquerda && e.getOffHandStack().isEmpty()) { // a outra mão, mais embaixo no cabo
				Vector3f outra = giro.transform(new Vector3f(RAIZ, RAIZ, 0)).mul(-0.27f).add(onde);
				outra.x = -outra.x;
				braco(p, vcp, e, outra, true, luz);
			}
		} else p.translate(-0.56f * l, 0.52f, 0.72f);
		p.translate(onde.x * l, onde.y, onde.z);
		if (quem != null && Fisica.noMundo(p)) Fisica.balanca(p, quem, s, esquerda, true);
		p.multiply(espelhado(giro, esquerda));
		encaixa(p, i, true);
	}

	/** O braço do jogador, com a pele dele, do cotovelo fora da tela até o cabo da arma. */
	static void braco(MatrixStack p, VertexConsumerProvider vcp, AbstractClientPlayerEntity e, Vector3f punho, boolean esquerda, int luz) {
		braco(p, vcp, e, punho, esquerda, luz, 10.3f);
	}

	/** @param ponta quantos pixels do braço ficam para cá do ponto da mão; com luva, a ponta não pode passar dela */
	static void braco(MatrixStack p, VertexConsumerProvider vcp, AbstractClientPlayerEntity e, Vector3f punho, boolean esquerda, int luz, float ponta) {
		if (!(MinecraftClient.getInstance().getEntityRenderDispatcher().getRenderer(e) instanceof PlayerEntityRenderer r)) return;
		float l = esquerda ? -1 : 1;
		Vector3f d = new Vector3f(punho).sub(COTOVELO);
		float longe = d.length();
		d.normalize();
		d.x *= l;
		Vector3f x = new Vector3f(1, 0, 0).sub(new Vector3f(d).mul(d.x)).normalize();
		p.push();
		p.translate(punho.x * l, punho.y, punho.z);
		p.multiply(new Matrix3f(x, d, new Vector3f(x).cross(d)).getNormalizedRotation(new Quaternionf()));
		p.scale(BRACO, Math.max(BRACO, longe * 1.6f), BRACO);
		p.translate(6f / 16 * l, -ponta / 16, 0);
		if (esquerda) r.renderLeftArm(p, vcp, luz, e);
		else r.renderRightArm(p, vcp, luz, e);
		p.pop();
	}
}
