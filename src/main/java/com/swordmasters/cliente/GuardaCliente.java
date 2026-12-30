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
		boolean erguida;
		int desde = -1000, evento = -1000, que;
	}

	private static final Map<Integer, Vista> VISTAS = new HashMap<>();
	private static boolean pediu;
	private static float firmeza = 100;
	private static int golpe = -1000, quebrada = -1000, brilho;

	private GuardaCliente() {}

	static void limpar() {
		VISTAS.clear();
		pediu = false;
		firmeza = 100;
		golpe = quebrada = -1000;
		brilho = 0;
	}

	private static boolean pode(ClientPlayerEntity p) {
		return p.isAlive() && !p.isSpectator() && !p.hasVehicle() && !p.isUsingItem() && !p.isFallFlying() && !com.swordmasters.Atordoar.tonto(p) && Guarda.arma(p.getMainHandStack().getItem()) && !RolamentoCliente.rola(p) && !Esgrima.batendo();
	}

	static void passo(MinecraftClient mc) {
		ClientPlayerEntity p = mc.player;
		if (p == null || mc.world == null) return;
		VISTAS.keySet().removeIf(k -> mc.world.getEntityById(k) == null);
		if (brilho > 0) brilho--;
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
			if (s.que() >= Guarda.SEGUROU) golpe = e.age;
			if (s.que() == Guarda.QUEBROU) {
				quebrada = e.age;
				pediu = false;
			}
			if (s.que() == Guarda.APAROU) brilho = 14;
			if (s.que() <= Guarda.ERGUEU) return; // o desenho dele já mudou quando a tecla foi apertada
		}
		ver(e, s.que());
	}

	public static void ver(Entity e, int que) {
		Vista v = VISTAS.computeIfAbsent(e.getId(), k -> new Vista());
		boolean antes = v.erguida;
		v.erguida = que != Guarda.BAIXOU && que != Guarda.QUEBROU;
		if (antes != v.erguida) v.desde = e.age;
		if (que >= Guarda.SEGUROU) {
			v.evento = e.age;
			v.que = que;
			if (e instanceof net.minecraft.entity.LivingEntity l) Fisica.tranco(l, false, que == Guarda.SEGUROU ? 0.5f : 0.25f);
		}
	}

	public static boolean erguida(Entity e) {
		Vista v = VISTAS.get(e.getId());
		return v != null && v.erguida;
	}

	/** De 0 (solta) a 1 (arma cruzada na frente). */
	static float quanto(Entity e, float delta) {
		Vista v = e == null ? null : VISTAS.get(e.getId());
		if (v == null) return 0;
		float k = MathHelper.clamp((e.age + delta - v.desde) / (v.erguida ? 2.6f : 4), 0, 1);
		k = k * k * (3 - 2 * k);
		return v.erguida ? k : 1 - k;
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
		ClientPlayerEntity p = MinecraftClient.getInstance().player;
		if (p == null || firmeza >= 100 && !pediu) return;
		boolean ruim = p.age <= quebrada + Guarda.QUEBRADA;
		int x = w / 2 - 14, y = h / 2 + 17;
		c.fill(x, y, x + 28, y + 3, 0x90000000);
		float k = ruim ? (p.age - quebrada) / (float) Guarda.QUEBRADA : firmeza / 100;
		c.fill(x + 1, y + 1, x + 1 + Math.round(26 * MathHelper.clamp(k, 0, 1)), y + 2, ruim ? 0xFF8A8A8A : firmeza < 35 ? 0xFFFF6A4A : 0xFFFFD890);
	}
}
