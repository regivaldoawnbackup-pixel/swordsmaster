package com.swordmasters.cliente;

import com.swordmasters.EspadaItem;
import com.swordmasters.Elemento;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityPose;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.HashMap;
import java.util.Map;

/**
 * O corpo de quem luta: guarda com as duas mãos, corrida com a lâmina para trás e uma sequência de golpes em que o tronco,
 * as pernas e os braços trabalham juntos. As katanas ficam na bainha, na cintura: o primeiro golpe já é o saque,
 * e depois de alguns segundos sem lutar elas voltam. Tudo aqui é desenho; quem manda no dano continua sendo o servidor.
 * Aqui ficam as poses da arma; quem dobra joelho e cotovelo e anda é Corpo.
 * As posições são em pixels do modelo do jogador: x para a esquerda dele, y para baixo, z para trás.
 */
public final class Postura {
	/** Onde está o punho direito, para onde vão a ponta e o fio, quanto o tronco gira e inclina e onde estão as pernas (em graus). */
	record Pose(float t, Vector3f mao, Quaternionf giro, float tronco, float inclina, float direita, float esquerda, float volta) {}

	private static final class Luta {
		Item item;
		boolean batia, vale;
		int antes, vez = -1;
		float inicio = -1000, usou = -1000, visto = -2000, travou = -1, caiu = -3000;
		Pose agora, de, agoraE, deE;
		float vistoE = -2000;
	}

	/** Quanto dura um golpe e quantos tiques sem lutar até guardar a katana. */
	private static final float DURA = 10, GUARDA_EM = 120, GUARDANDO = 14;
	/** Como a espada fica na cintura: a boca da bainha, a ponta para trás e o fio para cima. */
	private static final Vector3f CINTURA = new Vector3f(5.7f, 10.4f, -3.0f), PONTA = new Vector3f(0.10f, 0.40f, 0.91f), FIO = new Vector3f(0, -0.91f, 0.40f);
	private static final Pose BAINHA = new Pose(0, new Vector3f(5.0f, 8.6f, -6.6f), Pegada.giro(PONTA, FIO), -24, 6, 10, -16, 0);
	private static final Pose GUARDA = q(0, -1.6f, 8.6f, -8, 0.16f, -0.60f, -0.78f, 0, 0.78f, -0.60f, 14, 4, 20, -20);
	private static final Pose PESADA = q(0, -4.5f, 10, -5, -0.30f, 0.42f, -0.86f, 0.1f, 0.86f, 0.42f, 18, 7, 22, -22);
	private static final Pose HASTE = q(0, -5.4f, 11, -2, 0.36f, -0.20f, -0.91f, 0, 0.91f, -0.20f, 30, 5, 22, -22);
	private static final Pose CORRIDA = q(0, -8, 10.6f, 2.5f, -0.30f, 0.20f, 0.93f, 0, 0.93f, -0.20f, 16, 14, 0, 0);
	/** Uma lâmina em cada mão. */
	private static final Pose DUPLA = q(0, -6.2f, 8.4f, -6.4f, 0.34f, -0.58f, -0.74f, 0, 0.78f, -0.62f, 8, 6, 22, -22);
	/** A guarda erguida: a lâmina cruza na frente do corpo, com os joelhos dobrados. No aparo ela varre para fora. */
	private static final Pose CRUZADA = q(0, -4.6f, 6.6f, -8.6f, 0.86f, -0.46f, -0.18f, 0.18f, -0.06f, -0.98f, 10, 9, 26, -26);
	private static final Pose VARRIDA = q(0, -9, 3.4f, -7.4f, -0.34f, -0.66f, -0.66f, -0.86f, -0.10f, -0.50f, 36, 3, 24, -30);
	private static final Pose CRUZADA_HASTE = q(0, -5.4f, 7.4f, -7.6f, 0.80f, -0.58f, -0.14f, 0.12f, -0.06f, -0.99f, 12, 9, 26, -26);
	/** Juntando força: o corpo torce para trás com a lâmina por cima do ombro; soltando, ele dá a volta inteira com ela. */
	private static final Pose CARREGADA = q(0, -7.4f, 1.6f, 2.2f, 0.16f, -0.44f, 0.88f, -0.30f, -0.86f, -0.40f, 58, 10, 32, -30);
	private static final Pose[] PESADO = {
			w(0.10f, -7.6f, 1.2f, 2.8f, 0.10f, -0.36f, 0.93f, -0.30f, -0.88f, -0.36f, 62, 12, 34, -30, 0),
			w(0.30f, -4, 4.6f, -9, -0.30f, -0.06f, -0.95f, 0.95f, 0.02f, -0.30f, 6, 18, -36, 34, 200),
			w(0.48f, 5, 8.6f, -7.2f, 0.88f, 0.36f, -0.30f, 0.30f, 0.05f, 0.95f, -46, 24, -50, 42, 360),
			w(0.80f, 5.4f, 9, -6.4f, 0.90f, 0.40f, -0.14f, 0.16f, 0.05f, 0.98f, -48, 24, -48, 40, 360)};
	/** Sem equilíbrio: a ponta cai no chão e a arma segura o corpo. */
	private static final Pose CAIDA = q(0, -4.6f, 12.4f, -6.4f, -0.10f, 0.94f, -0.32f, 0, -0.32f, -0.94f, 8, 30, 26, -20);
	/** Cajado: em pé ao lado do corpo; a magia sai na pancada para a frente. */
	private static final Pose CAJADO = q(0, -7.2f, 8.4f, -4.4f, 0.03f, -0.99f, -0.10f, 0, 0.10f, -0.99f, 10, 2, 8, -10);
	private static final Pose[] CONJURO = {
			q(0.20f, -6.4f, 2.6f, -1, 0.10f, -0.92f, 0.38f, 0, -0.38f, -0.92f, 24, -7, 20, -12),
			q(0.40f, -4, 3.6f, -9.6f, -0.02f, -0.72f, -0.69f, 0, 0.69f, -0.72f, -6, 13, -26, 24),
			q(0.72f, -4.2f, 4, -9.2f, -0.02f, -0.76f, -0.65f, 0, 0.65f, -0.76f, -4, 12, -24, 22)};
	/** Adaga sozinha: a mão da frente baixa e adiantada, o corpo de lado. */
	private static final Pose CURTA = q(0, -4.4f, 8.6f, -7.8f, 0.26f, -0.36f, -0.89f, 0, 0.92f, -0.38f, 24, 9, 24, -26);
	private static final Pose[] SAQUE = {
			q(0.10f, 4.6f, 8.8f, -6.8f, 0.10f, 0.40f, 0.91f, 0, -0.91f, 0.40f, -36, 10, 14, -26),
			q(0.24f, 1, 7.4f, -8.4f, 0.80f, 0.10f, 0.45f, 0, -0.35f, -0.90f, -30, 12, -24, 24),
			q(0.40f, -5, 4.6f, -9, -0.20f, -0.10f, -0.97f, -0.97f, -0.10f, 0.2f, 14, 10, -34, 30),
			q(0.54f, -10, 3.4f, -5, -0.92f, -0.22f, 0.30f, -0.30f, 0, -0.95f, 42, 6, -34, 30),
			q(0.78f, -10, 3, -4, -0.86f, -0.30f, 0.40f, -0.40f, 0, -0.90f, 40, 6, -30, 26)};
	private static final Pose[][] CORTES = {
			{ // de cima da direita, atravessando até embaixo da esquerda
					q(0.22f, -6, -4.6f, -3, -0.20f, -0.62f, 0.75f, 0, -0.75f, -0.62f, 34, -4, 26, -18),
					q(0.40f, -2, 3, -9.6f, 0.10f, -0.30f, -0.95f, 0.35f, 0.92f, -0.25f, 2, 12, -30, 28),
					q(0.54f, 4, 9.6f, -7, 0.72f, 0.58f, -0.38f, 0.50f, 0.20f, 0.84f, -34, 18, -34, 32),
					q(0.76f, 4.4f, 10, -6, 0.78f, 0.60f, -0.18f, 0.40f, 0.10f, 0.90f, -36, 18, -32, 30)},
			{ // a volta, subindo da esquerda para a direita
					q(0.18f, 5, 10, -5, 0.80f, 0.52f, 0.28f, -0.20f, -0.20f, -0.95f, -42, 14, -24, 26),
					q(0.38f, -3, 4, -9.4f, -0.12f, -0.16f, -0.98f, -0.95f, -0.28f, 0.16f, 6, 8, 26, -30),
					q(0.54f, -10, -1, -5, -0.80f, -0.52f, 0.28f, -0.34f, -0.10f, -0.93f, 42, 2, 30, -34),
					q(0.76f, -10, -1.4f, -4.4f, -0.76f, -0.54f, 0.36f, -0.40f, -0.10f, -0.90f, 42, 2, 28, -32)},
			{ // de cima para baixo, com o corpo todo
					q(0.26f, -1, -7.4f, -1.5f, 0, -0.42f, 0.90f, 0, -0.90f, -0.42f, 8, -10, 18, -10),
					q(0.42f, -1, 1.6f, -10, 0, -0.35f, -0.94f, 0, 0.94f, -0.35f, 2, 14, -40, 34),
					q(0.54f, -0.6f, 9.4f, -8, 0, 0.46f, -0.89f, 0, 0.89f, 0.46f, 0, 26, -46, 38),
					q(0.80f, -0.6f, 9.8f, -7.6f, 0, 0.50f, -0.86f, 0, 0.86f, 0.50f, 0, 26, -44, 36)}};
	/** Batendo no meio da corrida: um passo fundo e a lâmina rente, da esquerda para a direita. */
	private static final Pose[] INVESTIDA = {
			q(0.17f, 5.2f, 9, -3.6f, 0.62f, 0.34f, 0.70f, -0.30f, -0.20f, -0.93f, -48, 24, 34, -34),
			q(0.36f, -2, 6.6f, -10, -0.12f, 0.02f, -0.99f, -0.97f, -0.10f, 0.12f, 4, 28, -46, 38),
			q(0.52f, -10, 4.2f, -5.4f, -0.93f, -0.20f, 0.30f, -0.32f, 0, -0.95f, 46, 20, -50, 42),
			q(0.80f, -10.2f, 3.8f, -4.6f, -0.88f, -0.26f, 0.40f, -0.40f, 0, -0.91f, 46, 18, -46, 38)};
	private static final Pose[] INVESTIDA_HASTE = {
			q(0.18f, -7.4f, 8.6f, 3.4f, 0.10f, 0.02f, -0.99f, 0, 0.99f, 0.02f, 50, 14, 32, -30),
			q(0.38f, -1.6f, 5.6f, -10.2f, 0.04f, 0.04f, -1, 0, 1, 0.04f, -18, 28, -50, 44),
			q(0.74f, -1.6f, 5.8f, -9.8f, 0.04f, 0.06f, -1, 0, 1, 0.06f, -16, 27, -48, 42)};
	/** Batendo no ar: a arma sobe acima da cabeça e desce com o peso do corpo. */
	private static final Pose[] MERGULHO = {
			q(0.24f, -1, -8, -0.6f, 0, -0.16f, 0.98f, 0, -0.98f, -0.16f, 6, -16, 30, -14),
			q(0.42f, -1, 1.6f, -10, 0, -0.28f, -0.96f, 0, 0.96f, -0.28f, 2, 22, -22, 34),
			q(0.56f, -0.6f, 10.6f, -7.6f, 0, 0.60f, -0.80f, 0, 0.80f, 0.60f, 0, 38, -52, 46),
			q(0.84f, -0.6f, 11, -7.2f, 0, 0.64f, -0.77f, 0, 0.77f, 0.64f, 0, 38, -50, 44)};
	/** A foice: em pé junto do corpo, com a lâmina por cima da cabeça; correndo, ela vem deitada para trás. */
	private static final Pose FOICE = q(0, -5.4f, 8.4f, -5.2f, 0.34f, -0.93f, 0.12f, 0.30f, 0, -0.95f, 22, 5, 22, -22), CORRIDA_FOICE = q(0, -7.4f, 9, 1.4f, -0.26f, -0.36f, 0.90f, 0, -0.93f, -0.37f, 18, 15, 0, 0);
	private static final Pose[][] CEIFAS = {
			{ // colhe: da direita, rente, até as costas da esquerda
					w(0.20f, -7.4f, 6.8f, 1.2f, -0.88f, -0.20f, 0.43f, -0.42f, -0.06f, -0.90f, 56, 2, 26, -20, 0),
					w(0.40f, -1.6f, 6.6f, -9, -0.02f, 0.10f, -0.99f, 0.99f, 0.06f, 0, 2, 15, -30, 28, 0),
					w(0.56f, 4.6f, 8.2f, -5.6f, 0.95f, 0.16f, 0.06f, -0.06f, 0, 1, -46, 17, -36, 32, 0),
					w(0.80f, 4.9f, 8.2f, -4.6f, 0.88f, 0.12f, 0.45f, -0.45f, 0, 0.89f, -52, 16, -34, 30, 0)},
			{ // a lâmina vira na mão e volta, subindo
					w(0.17f, 4.8f, 7.6f, -4.6f, 0.88f, 0.04f, 0.46f, 0.46f, 0, -0.89f, -54, 12, -26, 26, 0),
					w(0.38f, -2.2f, 5.8f, -9.2f, -0.06f, -0.10f, -0.99f, -0.99f, -0.14f, 0.07f, 4, 10, 26, -30, 0),
					w(0.54f, -9, 3.6f, -4.6f, -0.90f, -0.40f, 0.10f, -0.12f, -0.02f, 0.99f, 48, 3, 32, -34, 0),
					w(0.80f, -9, 3.2f, -3.6f, -0.82f, -0.46f, 0.34f, -0.38f, 0, 0.92f, 52, 2, 30, -32, 0)},
			{ // o corpo inteiro roda com a foice estendida
					w(0.18f, -7.6f, 5.8f, 2.2f, -0.84f, 0.02f, 0.54f, -0.54f, 0, -0.84f, 54, 5, 26, -24, 0),
					w(0.42f, -9, 5.6f, -3, -0.96f, 0.06f, -0.26f, -0.26f, 0, -0.96f, -20, 12, -22, 26, -190),
					w(0.60f, -7.4f, 6.6f, -6, -0.66f, 0.12f, -0.74f, 0.74f, 0, -0.66f, -34, 16, -30, 30, -345),
					w(0.80f, -7.2f, 6.8f, -6.2f, -0.62f, 0.12f, -0.77f, 0.77f, 0, -0.62f, -34, 16, -30, 30, -360)}};
	/** Correndo: um passo fundo e a lâmina rente ao chão, nas pernas. */
	private static final Pose[] INVESTIDA_FOICE = {
			q(0.16f, -7.4f, 9.4f, 2.4f, -0.72f, 0.10f, 0.68f, -0.68f, 0, -0.72f, 58, 20, 34, -34),
			q(0.36f, -1.4f, 9, -9.6f, 0, 0.30f, -0.95f, 1, 0, 0, 0, 30, -48, 40),
			q(0.52f, 5.2f, 9.6f, -5, 0.93f, 0.26f, 0.22f, -0.22f, 0, 0.97f, -50, 26, -52, 44),
			q(0.80f, 5.4f, 9.4f, -4.2f, 0.86f, 0.24f, 0.44f, -0.45f, 0, 0.89f, -54, 24, -48, 40)};
	/** Carregado: duas voltas inteiras. */
	private static final Pose[] CICLONE = {
			w(0.10f, -7.8f, 5.6f, 2.6f, -0.80f, 0, 0.60f, -0.60f, 0, -0.80f, 60, 8, 32, -28, 0),
			w(0.34f, -9, 5.4f, -3, -0.96f, 0.06f, -0.26f, -0.26f, 0, -0.96f, -20, 16, -26, 30, -330),
			w(0.58f, -8.4f, 6, -4.6f, -0.84f, 0.10f, -0.54f, 0.54f, 0, -0.84f, -30, 20, -34, 34, -680),
			w(0.82f, -7.2f, 6.8f, -6.2f, -0.62f, 0.12f, -0.77f, 0.77f, 0, -0.62f, -36, 20, -36, 34, -720)};
	private static final Pose[][] ESTOCADAS = {
			{
					q(0.24f, -7, 8, 3, 0.10f, -0.05f, -0.99f, 0, 0.99f, -0.05f, 46, -4, 28, -18),
					q(0.42f, -2, 5.4f, -10, 0.04f, 0, -1, 0, 1, 0, -14, 16, -42, 36),
					q(0.66f, -2, 5.4f, -9.6f, 0.04f, 0.02f, -1, 0, 1, 0, -12, 16, -40, 34)},
			{
					q(0.22f, 3, 8, -7, 0.93f, 0.10f, -0.34f, -0.34f, 0, -0.93f, -40, 6, -20, 22),
					q(0.40f, -3, 6, -9, 0, 0, -1, -1, 0, 0, 0, 10, -30, 28),
					q(0.56f, -8, 6, -5, -0.94f, 0, -0.30f, -0.30f, 0, 0.94f, 40, 8, -32, 30),
					q(0.76f, -8, 6, -4.4f, -0.96f, 0, -0.20f, -0.20f, 0, 0.96f, 40, 8, -30, 28)}};
	// ---------- os punhos: a mão direita e a esquerda têm cada uma o seu caminho ----------
	private static final Pose PUNHO = s(0, -2.4f, 2.8f, -6.2f, 20, 8, 22, -22), PUNHO_E = s(0, 2.6f, 1.8f, -8.2f, 0, 0, 0, 0), PUNHO_CORRE = s(0, -5, 7, -3.6f, 6, 15, 0, 0), PUNHO_CORRE_E = s(0, 5, 7, -3.6f, 0, 0, 0, 0);
	private static final Pose PUNHO_DEFESA = s(0, -1.6f, 0.4f, -6.6f, 4, 12, 24, -24), PUNHO_DEFESA_E = s(0, 1.6f, 0.2f, -6.8f, 0, 0, 0, 0), PUNHO_VARRE = s(0, -7.4f, 1.2f, -7, 30, 4, 24, -30), PUNHO_VARRE_E = s(0, 4.4f, 1.4f, -8, 0, 0, 0, 0);
	private static final Pose PUNHO_CARGA = s(0, -7.6f, 4.4f, 4.2f, 56, 12, 32, -30), PUNHO_CARGA_E = s(0, 1.2f, 2, -9.6f, 0, 0, 0, 0);
	/** Na ordem da sequência: direto de esquerda, direto de direita, gancho; depois a investida, o golpe do alto e o carregado. */
	private static final Pose[][] SOCOS = {
			{s(0.20f, -2.6f, 3, -5.8f, 10, 8, 20, -20), s(0.40f, -3.2f, 3.2f, -4.6f, 42, 13, 28, -36), s(0.60f, -3.2f, 3.2f, -4.8f, 40, 13, 28, -34)},
			{s(0.20f, -5.6f, 3.6f, -2.8f, 38, 8, 26, -20), s(0.42f, -0.2f, 0.8f, -12.8f, -40, 17, -34, 30), s(0.60f, -0.2f, 1, -12.4f, -38, 17, -32, 28)},
			{s(0.22f, -4.8f, 9.8f, -3, 44, 26, 34, -26), s(0.42f, -0.8f, 1, -9.6f, -18, 6, -20, 22), s(0.56f, 0.2f, -5.8f, -7.4f, -36, -8, -30, 26), s(0.78f, 0.2f, -5.4f, -7, -34, -7, -28, 24)},
			{s(0.16f, -6.6f, 3.2f, 2.8f, 54, 22, 34, -34), s(0.38f, -0.4f, 1.6f, -13, -44, 30, -50, 42), s(0.74f, -0.4f, 1.8f, -12.4f, -42, 28, -46, 40)},
			{s(0.24f, -1.8f, -7.8f, -1.6f, 6, -16, 30, -14), s(0.44f, -0.8f, 3, -10.4f, 2, 26, -24, 34), s(0.58f, -0.6f, 10.6f, -7.8f, 0, 40, -52, 46), s(0.84f, -0.6f, 10.8f, -7.4f, 0, 40, -50, 44)},
			{s(0.12f, -7.4f, 4, 4.8f, 62, 14, 36, -32), s(0.34f, 0, 1, -13.4f, -50, 24, -54, 46), s(0.62f, 0, 1.2f, -13, -48, 24, -52, 44)}};
	private static final Pose[][] SOCOS_E = {
			{s(0.20f, 3.8f, 2.6f, -5.8f, 0, 0, 0, 0), s(0.40f, 0.2f, 0.8f, -13, 0, 0, 0, 0), s(0.60f, 0.2f, 1, -12.6f, 0, 0, 0, 0)},
			{s(0.20f, 2.4f, 1.8f, -7.8f, 0, 0, 0, 0), s(0.42f, 3.4f, 3.4f, -4, 0, 0, 0, 0), s(0.60f, 3.4f, 3.4f, -4.2f, 0, 0, 0, 0)},
			{s(0.22f, 2.4f, 2.2f, -7, 0, 0, 0, 0), s(0.42f, 3.6f, 3.6f, -4.6f, 0, 0, 0, 0), s(0.78f, 4, 4.6f, -4, 0, 0, 0, 0)},
			{s(0.16f, 2, 2, -8, 0, 0, 0, 0), s(0.38f, 4.2f, 4.4f, -2.6f, 0, 0, 0, 0), s(0.74f, 4.2f, 4.4f, -3, 0, 0, 0, 0)},
			{s(0.24f, 1.8f, -7.8f, -1.6f, 0, 0, 0, 0), s(0.44f, 0.8f, 3, -10.4f, 0, 0, 0, 0), s(0.58f, 0.6f, 10.6f, -7.8f, 0, 0, 0, 0), s(0.84f, 0.6f, 10.8f, -7.4f, 0, 0, 0, 0)},
			{s(0.12f, 1.4f, 2, -9, 0, 0, 0, 0), s(0.34f, 4.6f, 4.8f, -1.6f, 0, 0, 0, 0), s(0.62f, 4.6f, 4.8f, -2, 0, 0, 0, 0)}};
	private static final Map<Integer, Luta> LUTAS = new HashMap<>();

	private Postura() {}

	private static Pose q(float t, float x, float y, float z, float px, float py, float pz, float fx, float fy, float fz, float tronco, float inclina, float d, float e) {
		return new Pose(t, new Vector3f(x, y, z), Pegada.giro(new Vector3f(px, py, pz), new Vector3f(fx, fy, fz)), tronco, inclina, d, e, 0);
	}

	/** Só o punho: para onde a arma aponta não importa. */
	private static Pose s(float t, float x, float y, float z, float tronco, float inclina, float d, float e) {
		return q(t, x, y, z, 0, 0, -1, 1, 0, 0, tronco, inclina, d, e);
	}

	private static Pose w(float t, float x, float y, float z, float px, float py, float pz, float fx, float fy, float fz, float tronco, float inclina, float d, float e, float volta) {
		Pose p = q(t, x, y, z, px, py, pz, fx, fy, fz, tronco, inclina, d, e);
		return new Pose(p.t, p.mao, p.giro, p.tronco, p.inclina, p.direita, p.esquerda, volta);
	}

	private static Pose entre(Pose a, Pose b, float k) {
		return new Pose(0, new Vector3f(a.mao).lerp(b.mao, k), new Quaternionf(a.giro).slerp(b.giro, k), MathHelper.lerp(k, a.tronco, b.tronco), MathHelper.lerp(k, a.inclina, b.inclina), MathHelper.lerp(k, a.direita, b.direita), MathHelper.lerp(k, a.esquerda, b.esquerda), MathHelper.lerp(k, a.volta, b.volta));
	}

	// ---------- curvas ----------

	private static float hermite(float a, float b, float ma, float mb, float x) {
		float x2 = x * x, x3 = x2 * x;
		return (2 * x3 - 3 * x2 + 1) * a + (x3 - 2 * x2 + x) * ma + (3 * x2 - 2 * x3) * b + (x3 - x2) * mb;
	}

	/** O ritmo de um ponto da curva: a inclinação entre o vizinho de trás e o da frente. Nas pontas, parado. */
	private static float ritmo(float antes, float depois, float tempo, float trecho) {
		return tempo <= 0 ? 0 : (depois - antes) / tempo * trecho * 0.88f;
	}

	/**
	 * Um movimento só, em vez de retas emendadas: a mão passa pelos pontos b e c numa curva, sem parar em cada um.
	 * a e d são os vizinhos (nulos nas pontas) e t os quatro tempos.
	 */
	static Vector3f curva(Vector3f a, Vector3f b, Vector3f c, Vector3f d, float[] t, float x) {
		float l = t[2] - t[1];
		float[] r = new float[3];
		for (int i = 0; i < 3; i++) r[i] = hermite(b.get(i), c.get(i), a == null ? 0 : ritmo(a.get(i), c.get(i), t[2] - t[0], l), d == null ? 0 : ritmo(b.get(i), d.get(i), t[3] - t[1], l), x);
		return new Vector3f(r[0], r[1], r[2]);
	}

	static Quaternionf curva(Quaternionf a, Quaternionf b, Quaternionf c, Quaternionf d, float[] t, float x) {
		Quaternionf q = perto(c, b), p = a == null ? null : perto(a, b), s = d == null ? null : perto(d, q);
		float l = t[2] - t[1];
		float[] vb = {b.x, b.y, b.z, b.w}, vq = {q.x, q.y, q.z, q.w}, r = new float[4];
		float[] vp = p == null ? null : new float[]{p.x, p.y, p.z, p.w}, vs = s == null ? null : new float[]{s.x, s.y, s.z, s.w};
		for (int i = 0; i < 4; i++) r[i] = hermite(vb[i], vq[i], vp == null ? 0 : ritmo(vp[i], vq[i], t[2] - t[0], l), vs == null ? 0 : ritmo(vb[i], vs[i], t[3] - t[1], l), x);
		Quaternionf o = new Quaternionf(r[0], r[1], r[2], r[3]);
		return o.lengthSquared() < 1e-4f ? new Quaternionf(b).slerp(c, x) : o.normalize();
	}

	/** O mesmo giro, com o sinal que dá o caminho mais curto. */
	private static Quaternionf perto(Quaternionf q, Quaternionf de) {
		return q.dot(de) < 0 ? new Quaternionf(-q.x, -q.y, -q.z, -q.w) : new Quaternionf(q);
	}

	private static float curva(float a, float b, float c, float d, boolean ini, boolean fim, float[] t, float x) {
		float l = t[2] - t[1];
		return hermite(b, c, ini ? 0 : ritmo(a, c, t[2] - t[0], l), fim ? 0 : ritmo(b, d, t[3] - t[1], l), x);
	}

	/** O tempo do golpe com a parada do acerto: quase congela quando a lâmina entra e depois recupera o atraso. */
	static float tempo(float x, float travou) {
		if (travou < 0 || x <= travou) return x;
		float y = x - travou, dura = 2.4f, anda = 0.10f;
		if (y < dura) return travou + y * anda;
		float r = MathHelper.clamp((y - dura) / 4, 0, 1);
		return x - dura * (1 - anda) * (1 - r * r * (3 - 2 * r));
	}

	/** A lâmina acertou alguém agora. */
	static void acertou(Entity e) {
		Luta l = LUTAS.get(e.getId());
		if (l != null && l.travou < 0 && e.age - l.inicio < DURA) l.travou = e.age - l.inicio;
		Pegada.acertou(e);
	}

	/** O golpe de agora: 0 saque, 1 a 3 a sequência, 4 investida, 5 do alto; -1 nenhum. */
	static int vez(Entity e) {
		Luta l = LUTAS.get(e.getId());
		return l == null || e.age - l.inicio > DURA ? -1 : l.vez;
	}

	static boolean katana(Item i) {
		return i instanceof EspadaItem e && switch (e.tipo) {
			case FOGO, RAIO, AGUA, VENTO, SANGUE -> true;
			default -> false;
		};
	}

	private static Elemento.Estilo estilo(Item i) {
		if (Pegada.curta(i)) return Elemento.Estilo.ADAGA;
		if (com.swordmasters.Foice.eh(i)) return Elemento.Estilo.FOICE;
		if (i instanceof EspadaItem e) return e.tipo.estilo;
		return Elemento.Estilo.MONTANTE;
	}

	// ---------- a cada tique: quem bateu, quem guardou ----------

	static void passo(MinecraftClient mc) {
		CampeaoRenderer.passo(mc);
		Corpo.passo(mc);
		if (mc.world == null) {
			LUTAS.clear();
			return;
		}
		if (mc.isPaused()) return;
		LUTAS.keySet().removeIf(k -> mc.world.getEntityById(k) == null);
		for (AbstractClientPlayerEntity p : CampeaoRenderer.todos(mc.world)) {
			Item i = p.getMainHandStack().getItem();
			Luta l = LUTAS.computeIfAbsent(p.getId(), k -> new Luta());
			if (l.item != i) {
				l.item = i;
				l.inicio = l.usou = -1000;
				l.vez = -1;
				l.agora = l.agoraE = null;
			}
			boolean bate = p.handSwinging && p.preferredHand != Hand.OFF_HAND, novo = bate && (!l.batia || p.handSwingTicks < l.antes);
			l.batia = bate;
			if (l.vez == 5 && l.inicio != l.caiu && p.isOnGround() && p.age - l.inicio < DURA + 4) { // o golpe do alto chegou ao chão
				l.caiu = l.inicio;
				Corpo.poeira(p, 16, 0.24);
				p.getWorld().playSound(p.getX(), p.getY(), p.getZ(), p.getSteppingBlockState().getSoundGroup().getBreakSound(), SoundCategory.PLAYERS, 0.7f, 0.65f, false);
			}
			l.antes = p.handSwingTicks;
			if (!Pegada.segura(i)) continue;
			if (novo && p.age - l.inicio > DURA * 0.55f) {
				boolean saca = katana(i) && guardada(p, 0) > 0.4f;
				boolean alto = !p.isOnGround() && !p.isTouchingWater() && !p.isFallFlying() && !p.isClimbing() && !p.getAbilities().flying && p.getY() - p.prevY < 0.12;
				l.vez = GuardaCliente.soltou(p) ? 6 : saca ? 0 : alto ? 5 : p.isSprinting() && p.isOnGround() ? 4 : p.age - l.inicio > 32 || l.vez < 0 ? 1 : l.vez % 3 + 1;
				l.inicio = p.age;
				String som = com.swordmasters.Sons.tipo(i);
				if (!som.isEmpty()) p.getWorld().playSound(p.getX(), p.getY() + 1, p.getZ(), com.swordmasters.Sons.noAr(som), SoundCategory.PLAYERS, 0.55f, 0.94f + p.getRandom().nextFloat() * 0.12f + (l.vez == 3 ? -0.08f : 0), false);
				l.travou = -1;
				if (saca) som(p, 1.75f);
			}
			if (novo || p.isUsingItem()) l.usou = p.age;
			if (katana(i) && p.age - l.usou == GUARDA_EM + GUARDANDO - 2) som(p, 1.1f);
		}
	}

	private static void som(AbstractClientPlayerEntity p, float tom) {
		p.getWorld().playSound(p.getX(), p.getY() + 1, p.getZ(), com.swordmasters.Sons.no(SoundEvents.ITEM_ARMOR_EQUIP_CHAIN.value()), SoundCategory.PLAYERS, 0.8f, tom, false);
	}

	/** De 0 (na mão) a 1 (na bainha). Só as katanas têm bainha. */
	static float guardada(Entity e, float delta) {
		if (!(e instanceof AbstractClientPlayerEntity p) || !katana(p.getMainHandStack().getItem())) return 0;
		Luta l = LUTAS.get(e.getId());
		return l == null ? 1 : MathHelper.clamp((e.age + delta - l.usou - GUARDA_EM) / GUARDANDO, 0, 1);
	}

	/** Acabou de sair da bainha: o golpe de agora é o saque. */
	static boolean sacando(Entity e) {
		Luta l = LUTAS.get(e.getId());
		return l != null && l.vez == 0 && e.age - l.inicio < 3;
	}

	/** Na bainha de vez: a mão fica vazia e a cintura mostra a espada inteira. */
	static boolean naBainha(Entity e, Item i) {
		return katana(i) && guardada(e, 0) >= 1;
	}

	// ---------- o corpo ----------

	private static boolean pode(AbstractClientPlayerEntity e) {
		return e.getMainArm() == Arm.RIGHT && Pegada.segura(e.getMainHandStack().getItem()) && (e.getPose() == EntityPose.STANDING || e.getPose() == EntityPose.CROUCHING)
				&& !e.isUsingItem() && !e.hasVehicle() && !e.isClimbing() && !e.isSpectator() && !RolamentoCliente.rola(e);
	}

	/** O que a arma pede do corpo neste quadro; null se não há guarda (outra arma, usando item, katana guardada). */
	static Pose arma(AbstractClientPlayerEntity e, float delta, float dt, boolean corre, boolean dupla) {
		Luta l = LUTAS.get(e.getId());
		if (l == null) return null;
		l.vale = false;
		if (!pode(e)) return null;
		Item i = e.getMainHandStack().getItem();
		float g = guardada(e, delta), u = tempo(e.age + delta - l.inicio, l.travou) / DURA;
		if (g >= 1) {
			l.agora = BAINHA;
			return null;
		}
		boolean haste = haste(i), foice = foice(i);
		Pose[] dela = foice ? null : CorpoMonstro.daArma(i, "luta");
		boolean cajado = Pegada.cajado(i), punhos = Luvas.eh(i);
		Pose parada = punhos ? corre ? PUNHO_CORRE : PUNHO : g > 0 ? BAINHA : corre ? foice ? CORRIDA_FOICE : CORRIDA : foice && !dupla ? FOICE : cajado ? CAJADO : dela != null && dela.length > 0 && !dupla ? dela[0] : haste ? HASTE : dupla ? DUPLA : pesada(i) ? PESADA : Pegada.curta(i) ? CURTA : GUARDA;
		float guarda = GuardaCliente.quanto(e, delta);
		if (guarda > 0) parada = entre(parada, punhos ? entre(PUNHO_DEFESA, PUNHO_VARRE, GuardaCliente.varre(e, delta)) : defesa(e, delta, haste || foice), guarda);
		float junta = GuardaCliente.carga(e, delta), tonto = GuardaCliente.tonto(e, delta);
		if (junta >= 0) {
			float treme = Math.min(1, junta / com.swordmasters.Carga.CHEIA) * 0.16f, x = e.age + delta;
			Pose c = punhos ? PUNHO_CARGA : CARREGADA;
			parada = new Pose(0, new Vector3f(c.mao).add(treme * MathHelper.sin(x * 5), treme * MathHelper.cos(x * 6.1f), 0), c.giro, c.tronco + Math.min(8, junta * 0.35f), c.inclina + Math.min(6, junta * 0.25f), c.direita, c.esquerda, 0);
			guarda = Math.max(guarda, 0.25f);
		}
		if (tonto > 0) parada = entre(parada, CAIDA, tonto);
		if (l.agora == null) l.agora = parada;
		if (u >= 0 && u < 1) {
			if (l.visto != l.inicio) {
				l.visto = l.inicio;
				l.de = l.agora;
			}
			Pose[] unico = punhos ? SOCOS[Math.max(0, l.vez - 1)] : foice ? l.vez == 6 ? CICLONE : l.vez == 4 ? INVESTIDA_FOICE : l.vez == 5 ? MERGULHO : CEIFAS[(l.vez + 2) % 3] : l.vez > 0 && l.vez < 4 ? CorpoMonstro.daArma(i, new String[]{"A", "B", "C"}[(l.vez - 1) % 3]) : null;
			l.agora = golpe(unico != null && unico.length > 0 ? unico : l.vez == 0 ? SAQUE : l.vez == 6 ? PESADO : cajado ? CONJURO : l.vez == 4 ? haste ? INVESTIDA_HASTE : INVESTIDA : l.vez == 5 ? MERGULHO : haste ? ESTOCADAS[(l.vez - 1) % 2] : CORTES[Pegada.batedor(i) ? new int[]{2, 1, 0}[(l.vez - 1) % 3] : (l.vez - 1) % 3], l.de, parada, u);
		} else {
			if (l.agora.volta != 0) l.agora = new Pose(0, l.agora.mao, l.agora.giro, l.agora.tronco, l.agora.inclina, l.agora.direita, l.agora.esquerda, 0); // completou a volta
			l.agora = entre(l.agora, parada, 1 - (float) Math.exp(-dt * mais(guarda, 13, 60)));
		}
		l.vale = true;
		return l.agora;
	}

	private static float mais(float k, float a, float b) {
		return a + (b - a) * k;
	}

	private static Pose defesa(Entity e, float delta, boolean longa) {
		Pose p = entre(longa ? CRUZADA_HASTE : CRUZADA, VARRIDA, GuardaCliente.varre(e, delta));
		float t = GuardaCliente.tranco(e, delta);
		return t <= 0 ? p : new Pose(0, new Vector3f(p.mao).add(0.4f * t, 0.6f * t, 2.8f * t), p.giro, p.tronco, p.inclina - 13 * t, p.direita + 8 * t, p.esquerda, 0);
	}

	private static Pose golpe(Pose[] k, Pose de, Pose fim, float u) {
		int n = 0;
		while (n < k.length && k[n].t <= u) n++;
		Pose a = n == 0 ? de : k[n - 1], b = n == k.length ? fim : k[n], z = n == 0 ? null : n == 1 ? de : k[n - 2], y = n == k.length ? null : n + 1 == k.length ? fim : k[n + 1];
		if (n == k.length && a.volta != 0) a = new Pose(a.t, a.mao, a.giro, a.tronco, a.inclina, a.direita, a.esquerda, 0);
		float ta = n == 0 ? 0 : a.t, tb = n == k.length ? 1 : b.t, x = MathHelper.clamp((u - ta) / (tb - ta), 0, 1);
		float[] t = {n <= 1 ? 0 : k[n - 2].t, ta, tb, n + 1 >= k.length ? 1 : k[n + 1].t};
		boolean ini = z == null, acaba = y == null;
		Pose p = ini ? a : z, q = acaba ? b : y;
		return new Pose(0, curva(ini ? null : z.mao, a.mao, b.mao, acaba ? null : y.mao, t, x), curva(ini ? null : z.giro, a.giro, b.giro, acaba ? null : y.giro, t, x), curva(p.tronco, a.tronco, b.tronco, q.tronco, ini, acaba, t, x), curva(p.inclina, a.inclina, b.inclina, q.inclina, ini, acaba, t, x),
				curva(p.direita, a.direita, b.direita, q.direita, ini, acaba, t, x), curva(p.esquerda, a.esquerda, b.esquerda, q.esquerda, ini, acaba, t, x), MathHelper.lerp(x, a.volta, b.volta));
	}

	/** O punho esquerdo, no mesmo tempo do direito. */
	private static Pose esquerdo(AbstractClientPlayerEntity e, float delta, float dt, boolean corre) {
		Luta l = LUTAS.computeIfAbsent(e.getId(), k -> new Luta());
		Pose base = corre ? PUNHO_CORRE_E : PUNHO_E;
		float guarda = GuardaCliente.quanto(e, delta), u = tempo(e.age + delta - l.inicio, l.travou) / DURA, solta = e.preferredHand == Hand.OFF_HAND ? e.getHandSwingProgress(delta) : 0;
		if (guarda > 0) base = entre(base, entre(PUNHO_DEFESA_E, PUNHO_VARRE_E, GuardaCliente.varre(e, delta)), guarda);
		if (GuardaCliente.carga(e, delta) >= 0) base = PUNHO_CARGA_E;
		if (l.agoraE == null) l.agoraE = base;
		if (u >= 0 && u < 1 && l.vez > 0) {
			if (l.vistoE != l.inicio) {
				l.vistoE = l.inicio;
				l.deE = l.agoraE;
			}
			l.agoraE = golpe(SOCOS_E[l.vez - 1], l.deE, base, u);
		} else if (solta > 0) l.agoraE = golpe(SOCOS_E[0], base, base, solta);
		else l.agoraE = entre(l.agoraE, base, 1 - (float) Math.exp(-dt * mais(guarda, 13, 60)));
		return l.agoraE;
	}

	/** A segunda arma: em guarda do outro lado, ou no corte dela, tudo espelhado. */
	static Pose segunda(AbstractClientPlayerEntity e, float delta, float dt, boolean corre) {
		if (Luvas.veste(e)) return esquerdo(e, delta, dt, corre);
		float s = e.preferredHand == Hand.OFF_HAND ? e.getHandSwingProgress(delta) : 0;
		Pose p = s > 0 ? golpe(CORTES[0], DUPLA, DUPLA, s) : corre ? CORRIDA : DUPLA;
		float guarda = GuardaCliente.quanto(e, delta);
		if (guarda > 0) p = entre(p, defesa(e, delta, false), guarda);
		return new Pose(0, new Vector3f(-p.mao.x, p.mao.y, p.mao.z), Pegada.espelhado(p.giro, true), -p.tronco, p.inclina, p.direita, p.esquerda, 0);
	}

	/** 0 parado; de 0 a 1 durante o golpe. */
	static float golpeando(Entity e, float delta) {
		Luta l = LUTAS.get(e.getId());
		float u = l == null ? 0 : tempo(e.age + delta - l.inicio, l.travou) / DURA;
		return u > 0 && u < 1 ? u : 0;
	}

	static boolean haste(Item i) {
		Elemento.Estilo s = estilo(i);
		return s == Elemento.Estilo.LANCA || s == Elemento.Estilo.TRIDENTE;
	}

	static boolean foice(Item i) {
		return estilo(i) == Elemento.Estilo.FOICE;
	}

	static boolean pesada(Item i) {
		return estilo(i) == Elemento.Estilo.MONTANTE || foice(i);
	}

	/** Uma mão só: a outra fica livre para o equilíbrio. */
	static boolean umaMao(AbstractClientPlayerEntity e, float delta, boolean corre) {
		Luta l = LUTAS.get(e.getId());
		boolean ataca = golpeando(e, delta) > 0;
		return l != null && l.vez == 0 && ataca || estilo(e.getMainHandStack().getItem()) == Elemento.Estilo.ADAGA || Pegada.cajado(e.getMainHandStack().getItem()) || corre && !ataca;
	}

	/** Durante o saque, a mão esquerda ainda segura a bainha. */
	static boolean naBoca(AbstractClientPlayerEntity e, float delta) {
		Luta l = LUTAS.get(e.getId());
		float u = golpeando(e, delta);
		return guardada(e, delta) > 0 || l != null && l.vez == 0 && u > 0 && u < 0.5f;
	}

	/** Este jogador está posado agora? Então a arma também segue a pose. */
	static boolean vale(Entity e, boolean esquerda) {
		Corpo.Feito c = e == null ? null : Corpo.de(e);
		return c != null && c.vale && (esquerda ? c.armaE : c.armaD) != null;
	}

	/** A matriz vem do punho; desfaz o giro do braço, já com o cotovelo, e põe a arma no rumo da pose. */
	static void mao(MatrixStack p, Entity e, boolean esquerda) {
		p.translate(0, -0.115f, 0.1125f);
		Corpo.Feito c = Corpo.de(e);
		Quaternionf r = new Quaternionf(esquerda ? c.bracoE.giro : c.bracoD.giro).rotateX((esquerda ? c.bracoE.dobra : c.bracoD.dobra) - MathHelper.HALF_PI).rotateY(MathHelper.PI);
		p.multiply(r.conjugate().mul(esquerda ? c.armaE : c.armaD));
	}

	// ---------- a bainha na cintura ----------

	static final class Cintura extends FeatureRenderer<AbstractClientPlayerEntity, PlayerEntityModel<AbstractClientPlayerEntity>> {
		Cintura(FeatureRendererContext<AbstractClientPlayerEntity, PlayerEntityModel<AbstractClientPlayerEntity>> c) {
			super(c);
		}

		@Override
		public void render(MatrixStack p, VertexConsumerProvider vcp, int luz, AbstractClientPlayerEntity e, float andou, float passo, float delta, float idade, float y, float x) {
			if (e.isInvisible() || e.isSleeping()) return;
			ItemStack a = e.getMainHandStack(), b = e.getOffHandStack();
			if (!katana(a.getItem())) return;
			boolean dentro = guardada(e, 0) >= 1;
			por(p, vcp, luz, a, dentro, passo, idade, 0);
			if (katana(b.getItem())) por(p, vcp, luz, b, dentro, passo, idade, 1);
		}

		private void por(MatrixStack p, VertexConsumerProvider vcp, int luz, ItemStack s, boolean dentro, float passo, float idade, int n) {
			p.push();
			getContextModel().body.rotate(p);
			p.translate((CINTURA.x + n * 0.5f) / 16, (CINTURA.y - n * 1.7f) / 16, CINTURA.z / 16);
			p.multiply(new Quaternionf().rotationX(MathHelper.sin(idade * 0.6f) * passo * 0.05f - n * 0.16f).mul(Pegada.giro(PONTA, FIO)));
			Arma3D.naCintura(s, dentro, p, vcp, luz);
			p.pop();
		}
	}
}
