package com.swordmasters.cliente;

import com.swordmasters.EspadaItem;
import com.swordmasters.classe.Classes;
import com.swordmasters.nivel.Ficha;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;

import java.util.Map;

/** Barras de vida e mana no lugar dos corações, e os relógios de recarga. */
public final class Hud {
	private static final String[] CORACAO = {
			".kk...kk.", "krrk.krrk", "krwrkrrrk", "krrrrrrrk", "krrrrrrdk", ".krrrrdk.", "..krrdk..", "...kdk...", "....k...."};
	private static final String[] FRASCO = {
			"..kkkkk..", "...kck...", "...kck...", "..kbbbk..", ".kbwbbbk.", "kbwbbbbbk", "kbbbbbbdk", "kbbbbbddk", ".kkkkkkk."};
	private static final Map<Character, Integer> VERMELHO = Map.of('k', 0xFF23060C, 'r', 0xFFE8293F, 'w', 0xFFFFB9C2, 'd', 0xFFA5122B);
	private static final Map<Character, Integer> VERDE = Map.of('k', 0xFF0B2106, 'r', 0xFF6DB52B, 'w', 0xFFE1FFB9, 'd', 0xFF3F7A17);
	private static final Map<Character, Integer> PRETO = Map.of('k', 0xFF060606, 'r', 0xFF4B4B52, 'w', 0xFFA9A9B4, 'd', 0xFF2B2B30);
	private static final Map<Character, Integer> AZUL = Map.of('k', 0xFF081433, 'c', 0xFFBFD9FF, 'b', 0xFF2F7BFF, 'w', 0xFFC4DDFF, 'd', 0xFF1A4CB8);
	private static float vida = -1, rastro, mana = -1;
	private static long antes;

	private Hud() {}

	public static boolean trocaCoracoes() {
		// com muita vida, os corações encheriam a tela
		var p = MinecraftClient.getInstance().player;
		return Estado.ficha.barra || p != null && p.getMaxHealth() > 200;
	}

	private static float tempo() {
		long t = Estado.agora();
		float dt = Math.min(0.1f, (t - antes) / 1000f);
		antes = t;
		return dt;
	}

	private static float perto(float de, float ate, float dt, float vel) {
		return de + (ate - de) * (1 - (float) Math.exp(-dt * vel));
	}

	/** Barra em estilo pixel: moldura escura, degradê em faixas e marcas. */
	private static void barraPixel(DrawContext c, int x, int y, int w, float cheio, float atras, int claro, int cor, int escuro) {
		c.fill(x + 1, y, x + w - 1, y + 7, 0xFF0A0A0E);
		c.fill(x, y + 1, x + w, y + 6, 0xFF0A0A0E);
		c.fill(x + 1, y + 1, x + w - 1, y + 6, 0xFF26262E);
		int m = Math.round((w - 2) * atras), n = Math.round((w - 2) * cheio);
		if (m > n) c.fill(x + 1 + n, y + 1, x + 1 + m, y + 6, 0xFFF6E7C1);
		if (n <= 0) return;
		c.fill(x + 1, y + 1, x + 1 + n, y + 2, claro);
		c.fill(x + 1, y + 2, x + 1 + n, y + 4, cor);
		c.fill(x + 1, y + 4, x + 1 + n, y + 6, escuro);
		for (int k = 8; k < w - 2; k += 8) c.fill(x + k, y + 4, x + k + 1, y + 6, 0x40000000);
	}

	private static void numero(DrawContext c, String s, float x, float y) {
		var f = MinecraftClient.getInstance().textRenderer;
		var p = c.getMatrices();
		p.push();
		p.translate(x, y, 0);
		p.scale(0.75f, 0.75f, 1);
		c.drawText(f, s, -f.getWidth(s) / 2, 0, 0xFFFFFFFF, true);
		p.pop();
	}

	public static void vida(DrawContext c, PlayerEntity p, int x, int y) {
		float max = Math.max(1, p.getMaxHealth()), alvo = p.getHealth() / max;
		float dt = tempo();
		if (vida < 0 || p.age < 5) vida = rastro = alvo;
		vida = perto(vida, alvo, dt, 14);
		rastro = Math.max(vida, perto(rastro, alvo, dt, 3));
		boolean veneno = p.hasStatusEffect(net.minecraft.entity.effect.StatusEffects.POISON), wither = p.hasStatusEffect(net.minecraft.entity.effect.StatusEffects.WITHER);
		int cor = wither ? 0xFF4B4B52 : veneno ? 0xFF6DB52B : 0xFFDF2540;
		if (alvo < 0.3f && !wither) cor = Desenho.mistura(cor, 0xFFFF8A5C, (float) (Math.sin(Estado.agora() / 130.0) * 0.5 + 0.5));
		barraPixel(c, x + 7, y + 1, 74, vida, rastro, Desenho.mistura(cor, 0xFFFFFFFF, 0.45f), cor, Desenho.mistura(cor, 0xFF000000, 0.3f));
		float a = p.getAbsorptionAmount();
		if (a > 0) c.fill(x + 8, y + 1, x + 8 + Math.round(72 * Math.min(1, a / max)), y + 2, 0xFFFFD43B);
		new Desenho(c).pixels(CORACAO, x, y, 1, wither ? PRETO : veneno ? VERDE : VERMELHO);
		numero(c, (int) Math.ceil(p.getHealth()) + "/" + Math.round(max) + (a > 0 ? " +" + (int) Math.ceil(a) : ""), x + 45, y + 1.8f);
	}

	static void desenhar(DrawContext c) {
		var mc = MinecraftClient.getInstance();
		PlayerEntity p = mc.player;
		if (p == null || mc.options.hudHidden || p.isSpectator()) return;
		int w = c.getScaledWindowWidth(), h = c.getScaledWindowHeight();
		if (com.swordmasters.Atordoar.tonto(p)) { // estrelas girando em cima da mira
			for (int i = 0; i < 5; i++) {
				double a = p.age * 0.25 + i * 1.2566;
				int z = 12 + (int) (Math.sin(a) * 4);
				c.drawTexture(com.swordmasters.SwordMasters.id("textures/golpe/estrela.png"), (int) (w / 2 + Math.cos(a) * 46) - z / 2, (int) (h / 2 - 40 + Math.sin(a) * 9) - z / 2, z, z, 0, 0, 16, 16, 16, 16);
			}
			var t = net.minecraft.text.Text.translatable("effect.swordmasters.atordoado");
			c.drawTextWithShadow(mc.textRenderer, t, (w - mc.textRenderer.getWidth(t)) / 2, h / 2 - 24, 0xFFFFE070);
		}
		Ficha f = Estado.ficha;
		GuiaCliente.desenhar(c, p);
		RolamentoCliente.desenhar(c, w, h);
		GuardaCliente.desenhar(c, w, h);
		NumerosCliente.conta(c, w, h);
		c.getMatrices().push();
		c.getMatrices().translate(0, 0, 60); // na frente do chat
		boolean vivo = mc.interactionManager != null && mc.interactionManager.hasStatusBars();
		if (vivo) PassivasCliente.desenhar(c, h);
		if (vivo) {
			float alvo = (float) Estado.mana / f.manaMax();
			mana = mana < 0 ? alvo : perto(mana, alvo, 0.016f, 9);
			int x = w / 2 + 10, y = h - 49;
			if (p.getAir() < p.getMaxAir() || p.isSubmergedInWater()) y -= 10;
			if (p.getVehicle() instanceof LivingEntity v && !(v instanceof com.swordmasters.monstro.DragaoAlado) && !(v instanceof com.swordmasters.monstro.Montaria)) y -= 10 * Math.max(0, (int) Math.ceil(v.getMaxHealth() / 20) - 1);
			barraPixel(c, x, y + 1, 74, mana, mana, 0xFF9CC5FF, 0xFF2F7BFF, 0xFF1D4FC0);
			new Desenho(c).pixels(FRASCO, x + 72, y, 1, AZUL);
			numero(c, Estado.mana + "/" + f.manaMax(), x + 36, y + 1.8f);
		}
		EspadaItem e = EspadaItem.naMao(p);
		var m = com.swordmasters.classe.MagicoItem.naMao(p);
		var w2 = com.swordmasters.classe.ArmaItem.naMao(p);
		var r = com.swordmasters.classe.ReliquiaItem.naMao(p);
		if (e != null || m != null || w2 != null || r != null) {
			int x = w / 2 + 91 + (mc.options.getAttackIndicator().getValue() == net.minecraft.client.option.AttackIndicator.HOTBAR ? 30 : 8);
			for (int i = 0; i < 2; i++) {
				boolean forte = i == 1;
				if (forte && (w2 != null || r != null)) break;
				if (forte && m != null && m.tipo == com.swordmasters.classe.MagicoItem.Tipo.LIVRO) break;
				String s = r != null ? "re_" + r.jeito : w2 != null ? (w2.luva ? "lu_" : w2.martelo ? "ma_" : "ad_") + w2.tipo.id() : e != null ? (forte ? "su_" : "po_") + e.tipo.id() : com.swordmasters.classe.Magia.icone(f, m, forte);
				relogio(c, i, x + 12 + i * 27, h - 13, Estado.falta(forte), Estado.total(forte), forte ? 0xFFFF55FF : 0xFFFFAA00, SwordMastersCliente.curta(forte ? SwordMastersCliente.SUPER : SwordMastersCliente.PODER), s);
			}
		}
		// um relógio para cada um: classe principal, segunda classe e monarca; quem ainda não existe não aparece
		float hx = w / 2f - 91 - (p.getOffHandStack().isEmpty() ? 18 : 47);
		int linha = 0;
		for (int dono = 0; dono < 3; dono++) {
			Classes.Ativa a = Classes.escolhida(f, dono);
			if (a == null) continue;
			boolean abriu = f.nivel >= a.nivel();
			int cor = 0xFF000000 | Classes.cor(a.grupo()).cor;
			relogio(c, 2 + dono, hx - linha * 27, h - 13, abriu ? Estado.faltaHab(dono) : 0, Estado.totalHab(dono), abriu ? cor : 0xFF77747F, SwordMastersCliente.curta(SwordMastersCliente.DONOS[dono]), "hc_" + a.grupo() + "_" + a.i());
			new Desenho(c).direita(a.nome(), hx + 12, h - 38 - linha * 8, 0.7f, cor);
			linha++;
		}
		long passou = Estado.agora() - Estado.xpQuando;
		if (Estado.xpGanho > 0 && passou < 1800) {
			float t = passou / 1800f, some = t < 0.7f ? 1 : (1 - t) / 0.3f;
			new Desenho(c).centro(Text.literal("+" + Estado.xpGanho + " XP"), w / 2f, h - 62 - 8 * (1 - (1 - t) * (1 - t)), 1, Desenho.alfa(0xFF8BF06A, some));
		}
		c.getMatrices().pop();
	}

	private static final boolean[] GASTOU = new boolean[5];
	private static final long[] VOLTOU = new long[5];

	/** Slot do jogo com o desenho; a recarga desce branca, como a da pérola do ender, e ao voltar ele pula como item recém-pego. A tecla fica em cima. */
	private static void relogio(DrawContext c, int qual, float x, float y, float falta, float total, int cor, String letra, String simbolo) {
		Desenho d = new Desenho(c);
		int x0 = Math.round(x) - 11, y0 = Math.round(y) - 10;
		boolean pronto = falta <= 0;
		d.jogo("hud/hotbar_offhand_left", x0 - 0, y0 - 1, 29, 24);
		if (pronto && GASTOU[qual]) VOLTOU[qual] = Estado.agora();
		GASTOU[qual] = !pronto;
		float pulo = Math.max(0, 1 - (Estado.agora() - VOLTOU[qual]) / 300f);
		c.getMatrices().push();
		if (pulo > 0) {
			float g = 1 + pulo;
			c.getMatrices().translate(x0 + 11, y0 + 15, 0);
			c.getMatrices().scale(1 / g, (g + 1) / 2, 1);
			c.getMatrices().translate(-x0 - 11, -y0 - 15, 0);
		}
		d.habilidade(simbolo, x0 + 3, y0 + 3, 16);
		c.getMatrices().pop();
		c.draw();
		c.getMatrices().push();
		c.getMatrices().translate(0, 0, 200);
		if (!pronto) {
			int h = Math.max(1, (int) Math.ceil(16 * Math.min(1, falta / total)));
			c.fill(x0 + 3, y0 + 19 - h, x0 + 19, y0 + 19, 0x7FFFFFFF);
			d.centro(Text.literal(falta >= 10 ? String.valueOf((int) Math.ceil(falta)) : String.format(java.util.Locale.ROOT, "%.1f", falta)), x0 + 11.5f, y0 + 7, 1, 0xFFFFFFFF);
		}
		if (!letra.isEmpty()) {
			// a tecla num botão do jogo, montado na borda de cima do slot
			float t = letra.length() > 1 ? 0.75f : 1, lw = Math.max(10, Math.round(Desenho.largura(Text.literal(letra), t)) + 5);
			d.jogo(pronto ? "widget/button" : "widget/button_disabled", x0 + 11 - lw / 2, y0 - 8, lw, 11);
			d.centro(Text.literal(letra), x0 + 11.5f, y0 - (letra.length() > 1 ? 5.5f : 6.5f), t, pronto ? 0xFFFFFFFF : 0xFFA0A0A0);
		}
		c.getMatrices().pop();
	}
}
