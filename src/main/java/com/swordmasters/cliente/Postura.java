package com.swordmasters.cliente;

import com.swordmasters.EspadaItem;
import com.swordmasters.Elemento;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.model.ModelPart;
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
 * As posições são em pixels do modelo do jogador: x para a esquerda dele, y para baixo, z para trás.
 */
public final class Postura {
	/** Onde está o punho direito, para onde vão a ponta e o fio, quanto o tronco gira e inclina e onde estão as pernas (em graus). */
	private record Pose(float t, Vector3f mao, Quaternionf giro, float tronco, float inclina, float direita, float esquerda) {}

	private static final class Luta {
		Item item;
		boolean batia, vale;
		int antes, vez = -1;
		float inicio = -1000, usou = -1000, visto = -2000;
		long quando;
		Pose agora, de;
		final Quaternionf braco = new Quaternionf();
	}

	/** Quanto dura um golpe e quantos tiques sem lutar até guardar a katana. */
	private static final float DURA = 10, GUARDA_EM = 120, GUARDANDO = 14;
	/** Como a espada fica na cintura: a boca da bainha, a ponta para trás e o fio para cima. */
	private static final Vector3f CINTURA = new Vector3f(5.7f, 10.4f, -3.0f), PONTA = new Vector3f(0.10f, 0.40f, 0.91f), FIO = new Vector3f(0, -0.91f, 0.40f);
	private static final Pose BAINHA = new Pose(0, new Vector3f(5.0f, 8.6f, -6.6f), Pegada.giro(PONTA, FIO), -24, 6, 10, -16);
	private static final Pose GUARDA = q(0, -1.6f, 8.6f, -8, 0.16f, -0.60f, -0.78f, 0, 0.78f, -0.60f, 14, 4, 20, -20);
	private static final Pose PESADA = q(0, -4.5f, 10, -5, -0.30f, 0.42f, -0.86f, 0.1f, 0.86f, 0.42f, 18, 7, 22, -22);
	private static final Pose HASTE = q(0, -5.4f, 11, -2, 0.36f, -0.20f, -0.91f, 0, 0.91f, -0.20f, 30, 5, 22, -22);
	private static final Pose CORRIDA = q(0, -8, 10.6f, 2.5f, -0.30f, 0.20f, 0.93f, 0, 0.93f, -0.20f, 16, 14, 0, 0);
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
	private static final Map<Integer, Luta> LUTAS = new HashMap<>();

	private Postura() {}

	private static Pose q(float t, float x, float y, float z, float px, float py, float pz, float fx, float fy, float fz, float tronco, float inclina, float d, float e) {
		return new Pose(t, new Vector3f(x, y, z), Pegada.giro(new Vector3f(px, py, pz), new Vector3f(fx, fy, fz)), tronco, inclina, d, e);
	}

	private static Pose entre(Pose a, Pose b, float k) {
		return new Pose(0, new Vector3f(a.mao).lerp(b.mao, k), new Quaternionf(a.giro).slerp(b.giro, k), MathHelper.lerp(k, a.tronco, b.tronco), MathHelper.lerp(k, a.inclina, b.inclina), MathHelper.lerp(k, a.direita, b.direita), MathHelper.lerp(k, a.esquerda, b.esquerda));
	}

	static boolean katana(Item i) {
		return i instanceof EspadaItem e && switch (e.tipo) {
			case FOGO, RAIO, AGUA, VENTO, SANGUE -> true;
			default -> false;
		};
	}

	private static Elemento.Estilo estilo(Item i) {
		if (i instanceof EspadaItem e) return e.tipo.estilo;
		return i == null || !net.minecraft.registry.Registries.ITEM.getId(i).getPath().equals("foice_estelar") ? Elemento.Estilo.MONTANTE : Elemento.Estilo.FOICE;
	}

	// ---------- a cada tique: quem bateu, quem guardou ----------

	static void passo(MinecraftClient mc) {
		if (mc.world == null) {
			LUTAS.clear();
			return;
		}
		if (mc.isPaused()) return;
		LUTAS.keySet().removeIf(k -> mc.world.getEntityById(k) == null);
		for (AbstractClientPlayerEntity p : mc.world.getPlayers()) {
			Item i = p.getMainHandStack().getItem();
			Luta l = LUTAS.computeIfAbsent(p.getId(), k -> new Luta());
			if (l.item != i) {
				l.item = i;
				l.inicio = l.usou = -1000;
				l.vez = -1;
				l.agora = null;
			}
			boolean bate = p.handSwinging && p.preferredHand != Hand.OFF_HAND, novo = bate && (!l.batia || p.handSwingTicks < l.antes);
			l.batia = bate;
			l.antes = p.handSwingTicks;
			if (!Pegada.segura(i)) continue;
			if (novo && p.age - l.inicio > DURA * 0.55f) {
				boolean saca = katana(i) && guardada(p, 0) > 0.4f;
				l.vez = saca ? 0 : p.age - l.inicio > 32 || l.vez < 0 ? 1 : l.vez % 3 + 1;
				l.inicio = p.age;
				if (saca) som(p, 1.75f);
			}
			if (novo || p.isUsingItem()) l.usou = p.age;
			if (katana(i) && p.age - l.usou == GUARDA_EM + GUARDANDO - 2) som(p, 1.1f);
		}
	}

	private static void som(AbstractClientPlayerEntity p, float tom) {
		p.getWorld().playSound(p.getX(), p.getY() + 1, p.getZ(), SoundEvents.ITEM_ARMOR_EQUIP_CHAIN.value(), SoundCategory.PLAYERS, 0.8f, tom, false);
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

	/** Chamado depois que o jogo já posou o modelo. "idade" é zero quando ele desenha só o braço, em primeira pessoa. */
	public static void posa(AbstractClientPlayerEntity e, PlayerEntityModel<?> m, float anda, float idade) {
		Luta l = LUTAS.get(e.getId());
		if (l == null) return;
		l.vale = false;
		if (idade == 0 || !pode(e)) return;
		Item i = e.getMainHandStack().getItem();
		float delta = MathHelper.clamp(idade - e.age, 0, 1), agora = e.age + delta, g = guardada(e, delta), u = (agora - l.inicio) / DURA, baixo = e.isInSneakingPose() ? 3.2f : 0;
		boolean livre = e.getOffHandStack().isEmpty();
		if (g >= 1) { // na bainha: anda normal, com a mão esquerda descansando na boca dela
			l.agora = BAINHA;
			if (livre) aponta(m.leftArm, new Vector3f(7.0f, 12 + baixo, -1.2f), 0.9f);
			copia(m);
			return;
		}
		Elemento.Estilo s = estilo(i);
		boolean haste = s == Elemento.Estilo.LANCA || s == Elemento.Estilo.TRIDENTE;
		Pose parada = g > 0 ? BAINHA : e.isSprinting() && anda > 0.4f ? CORRIDA : haste ? HASTE : s == Elemento.Estilo.MONTANTE || s == Elemento.Estilo.FOICE ? PESADA : GUARDA;
		long t = System.nanoTime();
		float dt = Math.min(0.1f, (t - l.quando) / 1e9f);
		l.quando = t;
		if (l.agora == null) l.agora = parada;
		boolean ataca = u >= 0 && u < 1;
		if (ataca) {
			if (l.visto != l.inicio) {
				l.visto = l.inicio;
				l.de = l.agora;
			}
			Pose[] k = l.vez == 0 ? SAQUE : haste ? ESTOCADAS[(l.vez - 1) % 2] : CORTES[(l.vez - 1) % 3];
			int n = 0;
			while (n < k.length && k[n].t <= u) n++;
			Pose a = n == 0 ? l.de : k[n - 1], b = n == k.length ? parada : k[n];
			float ta = n == 0 ? 0 : a.t, tb = n == k.length ? 1 : b.t, x = MathHelper.clamp((u - ta) / (tb - ta), 0, 1);
			if (n == 0 || n == k.length) x = x * x * (3 - 2 * x);
			l.agora = entre(a, b, x);
		} else l.agora = entre(l.agora, parada, 1 - (float) Math.exp(-dt * 13));
		Pose p = l.agora;
		float r = MathHelper.RADIANS_PER_DEGREE, giro = p.tronco * r, cai = p.inclina * r, cs = MathHelper.cos(giro) * 5, sn = MathHelper.sin(giro) * 5, quieto = ataca ? Math.max(0.55f, 1 - anda) : 1 - Math.min(1, anda * 2.5f);
		m.body.yaw = giro;
		m.rightArm.pivotX = -cs;
		m.rightArm.pivotZ = sn;
		m.leftArm.pivotX = cs;
		m.leftArm.pivotZ = -sn;
		if (baixo == 0) { // o quadril recua quando o tronco se inclina
			m.body.pitch = cai;
			m.rightLeg.pivotZ = m.leftLeg.pivotZ = 12 * MathHelper.sin(cai);
			m.rightLeg.pivotY = m.leftLeg.pivotY = 12 * MathHelper.cos(cai);
		}
		m.rightLeg.pitch = MathHelper.lerp(quieto, m.rightLeg.pitch, p.direita * r);
		m.leftLeg.pitch = MathHelper.lerp(quieto, m.leftLeg.pitch, p.esquerda * r);
		Vector3f mao = new Vector3f(p.mao).add(0, baixo + (ataca ? 0 : MathHelper.sin(idade * 0.08f) * 0.28f), 0);
		Vector3f punho = aponta(m.rightArm, mao, 1);
		if (livre) { // a outra mão segue o cabo: abaixo da direita nas espadas, à frente nas hastes
			float raiz = MathHelper.SQUARE_ROOT_OF_TWO / 2;
			Vector3f ponta = p.giro.transform(new Vector3f(raiz, raiz, 0));
			boolean uma = l.vez == 0 && ataca || s == Elemento.Estilo.ADAGA || parada == CORRIDA && !ataca;
			if (g > 0 || l.vez == 0 && ataca && u < 0.5f) aponta(m.leftArm, new Vector3f(6.8f, 11.8f + baixo, -2.4f), 1);
			else if (uma) aponta(m.leftArm, new Vector3f(7.4f, 10 + baixo, ataca ? 5 : -1), 0.8f);
			else aponta(m.leftArm, new Vector3f(punho).add(ponta.mul(haste || s == Elemento.Estilo.FOICE ? 8 : -2.8f)), 1);
		}
		copia(m);
		l.braco.rotationZYX(m.rightArm.roll, m.rightArm.yaw, m.rightArm.pitch);
		l.vale = true;
	}

	/** Vira o braço para o alvo e devolve onde a mão ficou. */
	private static Vector3f aponta(ModelPart b, Vector3f alvo, float k) {
		Vector3f d = new Vector3f(alvo).sub(b.pivotX, b.pivotY, b.pivotZ).normalize();
		float cai = -(float) Math.acos(MathHelper.clamp(d.y, -1, 1)), vira = (float) MathHelper.atan2(-d.x, -d.z);
		if (d.z > 0) { // para trás: o braço recua, em vez de dar a volta
			cai = -cai;
			vira = (float) MathHelper.atan2(d.x, d.z);
		}
		if (k >= 1) {
			b.pitch = cai;
			b.yaw = vira;
			b.roll = 0;
		} else {
			Quaternionf q = new Quaternionf().rotationZYX(b.roll, b.yaw, b.pitch).slerp(new Quaternionf().rotationZYX(0, vira, cai), k);
			Vector3f a = q.getEulerAnglesZYX(new Vector3f());
			b.pitch = a.x;
			b.yaw = a.y;
			b.roll = a.z;
		}
		return d.mul(10).add(b.pivotX, b.pivotY, b.pivotZ);
	}

	/** As mangas e a jaqueta acompanham. */
	private static void copia(PlayerEntityModel<?> m) {
		m.leftPants.copyTransform(m.leftLeg);
		m.rightPants.copyTransform(m.rightLeg);
		m.leftSleeve.copyTransform(m.leftArm);
		m.rightSleeve.copyTransform(m.rightArm);
		m.jacket.copyTransform(m.body);
	}

	/** Este jogador está posado agora? Então a arma também segue a pose. */
	static boolean vale(Entity e) {
		Luta l = e == null ? null : LUTAS.get(e.getId());
		return l != null && l.vale && l.agora != null;
	}

	/** A matriz vem do punho; desfaz o giro do braço e põe a arma no rumo da pose. */
	static void mao(MatrixStack p, Entity e) {
		Luta l = LUTAS.get(e.getId());
		p.translate(0, -0.115f, 0.1125f);
		Quaternionf r = new Quaternionf(l.braco).rotateX(-MathHelper.HALF_PI).rotateY(MathHelper.PI);
		p.multiply(r.conjugate().mul(l.agora.giro));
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
