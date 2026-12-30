package com.swordmasters.cliente;

import com.swordmasters.Guarda;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;
import java.util.HashMap;
import java.util.Map;

/** A guarda no jogo de quem vê: quem está com a arma cruzada, o tranco de cada golpe segurado e a barra de firmeza. */
public final class GuardaCliente {
	private static final class Vista {
		boolean erguida, tonto;
		int desde = -1000, evento = -1000, que, carga = -1, solta = -1000, desdeTonto = -1000;
	}

	private static final Map<Integer, Vista> VISTAS = new HashMap<>();
	private static boolean pediu;
	private static float firmeza = 100;
	private static int golpe = -1000, quebrada = -1000, brilho, brilhoFinal;

	private GuardaCliente() {}

	static void limpar() {
		VISTAS.clear();
		pediu = false;
		firmeza = 100;
		golpe = quebrada = -1000;
		brilho = 0;
	}

	private static boolean pode(ClientPlayerEntity p) {
		return p.isAlive() && !p.isSpectator() && !p.hasVehicle() && !p.isUsingItem() && !p.isFallFlying() && !com.swordmasters.Atordoar.tonto(p) && Guarda.apara(p.getMainHandStack()) && !(p.handSwinging && Guarda.comum(p.getMainHandStack())) && !RolamentoCliente.rola(p) && !Esgrima.batendo() && !Esgrima.carregando();
	}

	static void passo(MinecraftClient mc) {
		ClientPlayerEntity p = mc.player;
		if (p == null || mc.world == null) return;
		VISTAS.keySet().removeIf(k -> mc.world.getEntityById(k) == null);
		if (brilho > 0) brilho--;
		if (brilhoFinal > 0) brilhoFinal--;
		if (p.age < golpe) golpe = -1000; // renasceu ou mudou de mundo
		if (p.age < quebrada) quebrada = -1000;
		if (firmeza < 100 && p.age > golpe + Guarda.ESPERA && p.age > quebrada + Guarda.QUEBRADA) firmeza = Math.min(100, firmeza + (pediu ? Guarda.VOLTA * 0.3f : Guarda.VOLTA));
		// atacar abre a guarda; se a tecla continuar presa, ela volta depois do golpe
		boolean quer = mc.currentScreen == null && SwordMastersCliente.APARAR.isPressed() && pode(p) && p.age > quebrada + Guarda.QUEBRADA;
		if (quer != pediu) {
			pediu = quer;
			SwordMastersCliente.pedir("guarda", quer ? 1 : 0, 0);
			ver(p, quer ? Guarda.ERGUEU : Guarda.BAIXOU);
		}
		if (pediu) p.setSprinting(false);
	}

	/** O servidor contou o que aconteceu com a guarda de alguém. */
	static void sinal(Guarda.Sinal s) {
		MinecraftClient mc = MinecraftClient.getInstance();
		Entity e = mc.world == null ? null : mc.world.getEntityById(s.quem());
		if (e == null) return;
		if (e == mc.player) {
			firmeza = s.resta();
			if (s.que() >= Guarda.SEGUROU && s.que() <= Guarda.QUEBROU) golpe = e.age;
			if (s.que() == Guarda.QUEBROU) {
				quebrada = e.age;
				pediu = false;
			}
			if (s.que() == Guarda.APAROU) brilho = 14;
			if (s.que() == Guarda.FINAL) brilhoFinal = 22;
			if (s.que() <= Guarda.ERGUEU || s.que() == Guarda.CARREGOU || s.que() == Guarda.SOLTOU) return; // o desenho dele já mudou quando a tecla foi apertada
		}
		ver(e, s.que());
	}

	public static void ver(Entity e, int que) {
		Vista v = VISTAS.computeIfAbsent(e.getId(), k -> new Vista());
		boolean antes = v.erguida;
		if (que == Guarda.CARREGOU) v.carga = e.age;
		else if (que != Guarda.FINAL) v.carga = -1;
		if (que == Guarda.SOLTOU) v.solta = e.age;
		if (que == Guarda.TONTEOU || que == Guarda.ACORDOU) {
			v.tonto = que == Guarda.TONTEOU;
			v.desdeTonto = e.age;
		}
		v.erguida = que == Guarda.ERGUEU || que == Guarda.SEGUROU || que == Guarda.APAROU;
		if (antes != v.erguida) v.desde = e.age;
		if (que >= Guarda.SEGUROU && que <= Guarda.QUEBROU) {
			v.evento = e.age;
			v.que = que;
			if (e instanceof net.minecraft.entity.LivingEntity l) Fisica.tranco(l, false, que == Guarda.SEGUROU ? 0.5f : 0.25f);
		}
	}

	public static boolean erguida(Entity e) {
		Vista v = VISTAS.get(e.getId());
		return v != null && v.erguida;
	}

	/** Há quantos tiques este corpo junta força; -1 se não junta. */
	static float carga(Entity e, float delta) {
		Vista v = e == null ? null : VISTAS.get(e.getId());
		return v == null || v.carga < 0 ? -1 : Math.max(0, e.age + delta - v.carga);
	}

	/** Acabou de soltar a carga: o próximo golpe é o pesado. */
	static boolean soltou(Entity e) {
		Vista v = VISTAS.get(e.getId());
		return v != null && Math.abs(e.age - v.solta) < 5;
	}

	/** Sem equilíbrio, de 0 a 1. */
	static float tonto(Entity e, float delta) {
		Vista v = e == null ? null : VISTAS.get(e.getId());
		float k = v == null ? 0 : MathHelper.clamp((e.age + delta - v.desdeTonto) / 6, 0, 1);
		k = v == null ? 0 : v.tonto ? k : 1 - k;
		return e instanceof net.minecraft.entity.LivingEntity l && com.swordmasters.Atordoar.tonto(l) ? 1 : k * k * (3 - 2 * k);
	}

	static boolean aberto(Entity e) {
		Vista v = e == null ? null : VISTAS.get(e.getId());
		return v != null && v.tonto || e instanceof com.swordmasters.monstro.Monstro m && m.especie.chefe() && m.especial.equals("tonto") && m.age - m.especialDesde > 15 && m.age - m.especialDesde < 80;
	}

	/** De 0 (solta) a 1 (arma cruzada na frente). */
	static float quanto(Entity e, float delta) {
		Vista v = e == null ? null : VISTAS.get(e.getId());
		if (v == null) return 0;
		float k = MathHelper.clamp((e.age + delta - v.desde) / (v.erguida ? 2.6f : 4), 0, 1);
		k = k * k * (3 - 2 * k);
		return v.erguida ? k : 1 - k;
	}

	/** Primeira pessoa, com arma do jogo: a lâmina deita na frente e, no aparo, varre para fora. */
	public static void cruzar(Entity e, net.minecraft.item.ItemStack s, float delta, float l, net.minecraft.client.util.math.MatrixStack m) {
		float k = quanto(e, delta);
		if (k <= 0 || !Guarda.comum(s)) return;
		float v = varre(e, delta), t = tranco(e, delta);
		m.translate((-0.24f + 0.40f * v) * l * k, (0.24f + 0.04f * v - 0.05f * t) * k, (0.14f - 0.16f * v + 0.10f * t) * k);
		org.joml.Quaternionf q = new org.joml.Quaternionf().rotateX((float) Math.toRadians(-102)).rotateY((float) Math.toRadians(13 * l)).rotateZ((float) Math.toRadians((78 - 50 * v) * l));
		m.multiply(new org.joml.Quaternionf().slerp(q, k));
	}

	/** O empurrão do golpe segurado: 1 no instante, 0 logo depois. */
	static float tranco(Entity e, float delta) {
		Vista v = e == null ? null : VISTAS.get(e.getId());
		if (v == null || v.que == Guarda.APAROU) return 0;
		float t = e.age + delta - v.evento;
		return t < 0 || t > 9 ? 0 : (float) Math.exp(-t * 0.42f) * Math.min(1, t * 1.6f + 0.35f);
	}

	/** O aparo: a lâmina varre para fora e volta. */
	static float varre(Entity e, float delta) {
		Vista v = e == null ? null : VISTAS.get(e.getId());
		if (v == null || v.que != Guarda.APAROU) return 0;
		float t = (e.age + delta - v.evento) / 9;
		return t <= 0 || t >= 1 ? 0 : MathHelper.sin((float) Math.pow(t, 0.55f) * MathHelper.PI);
	}

	static void desenhar(DrawContext c, int w, int h) {
		if (brilho > 0) {
			float k = brilho / 14f;
			new Desenho(c).centro(net.minecraft.text.Text.translatable("swordmasters.aparo"), w / 2f, h / 2f + 22 - (1 - k) * 6, 1, Desenho.alfa(0xFFFFE6A0, Math.min(1, k * 2)));
		}
		MinecraftClient mc = MinecraftClient.getInstance();
		ClientPlayerEntity p = mc.player;
		if (p == null) return;
		if (brilhoFinal > 0) {
			float k = brilhoFinal / 22f;
			new Desenho(c).centro(net.minecraft.text.Text.translatable("swordmasters.golpe_final"), w / 2f, h / 2f - 46 - (1 - k) * 8, 1.7f, Desenho.alfa(0xFFFFC84A, Math.min(1, k * 2)));
		}
		float junta = carga(p, mc.getRenderTickCounter().getTickDelta(true));
		Entity mira = Mira.alvo() != null ? Mira.alvo() : mc.targetedEntity;
		if (aberto(mira) && mira.squaredDistanceTo(p) < 64) new Desenho(c).centro(net.minecraft.text.Text.translatable("swordmasters.golpe_final.dica"), w / 2f, h / 2f + 26, 0.9f, 0xFFFFE6A0);
		if (junta >= 0) {
			int x = w / 2 - 14, y = h / 2 + 17;
			float k = Math.min(1, junta / com.swordmasters.Carga.cheia(com.swordmasters.mundo.Coliseu.sabe(Estado.ficha, "arqueira")));
			c.fill(x, y, x + 28, y + 3, 0x90000000);
			c.fill(x + 1, y + 1, x + 1 + Math.round(26 * k), y + 2, k >= 1 ? (p.age / 2 % 2 == 0 ? 0xFFFFFFFF : 0xFFFFC84A) : 0xFFFF8A3A);
			return;
		}
		if (firmeza >= 100 && !pediu) return;
		boolean ruim = p.age <= quebrada + Guarda.QUEBRADA;
		int x = w / 2 - 14, y = h / 2 + 17;
		c.fill(x, y, x + 28, y + 3, 0x90000000);
		float k = ruim ? (p.age - quebrada) / (float) Guarda.QUEBRADA : firmeza / 100;
		c.fill(x + 1, y + 1, x + 1 + Math.round(26 * MathHelper.clamp(k, 0, 1)), y + 2, ruim ? 0xFF8A8A8A : firmeza < 35 ? 0xFFFF6A4A : 0xFFFFD890);
	}
}
