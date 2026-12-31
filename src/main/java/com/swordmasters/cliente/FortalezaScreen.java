package com.swordmasters.cliente;

import com.swordmasters.mundo.Fortaleza;
import com.swordmasters.mundo.Planta;
import com.swordmasters.nivel.Missoes;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.EmptyBlockView;

import java.util.ArrayList;
import java.util.List;

/** A mesa do comandante: a planta vista de cima, as obras, as melhorias e o cofre. */
public class FortalezaScreen extends Screen {
	private record Zona(float x, float y, float w, float h, Runnable acao) {}

	private static final int BRANCO = 0xFFFFFFFF, OURO = 0xFFFFD76A, CINZA = 0xFFA8B4C4, VERDE = 0xFF6FE05A, AZUL = 0xFF8FE8FF, VERMELHO = 0xFFFF7A5A;
	private static final int L = 384, A = 214, LADO = 41;
	/** Cor de cada quadrado, para cada etapa; feito uma vez. */
	private static int[][] mapas;
	private static int aba;
	private final List<Zona> zonas = new ArrayList<>();
	private NbtCompound d;
	private boolean certeza;
	private long abriu = System.currentTimeMillis();

	private FortalezaScreen(NbtCompound n) {
		super(Fortaleza.tr("titulo"));
		d = n;
	}

	static void abrir(NbtCompound n) {
		var mc = MinecraftClient.getInstance();
		if (mc.currentScreen instanceof FortalezaScreen s) s.d = n;
		else mc.setScreen(new FortalezaScreen(n));
	}

	/** Para as fotos. */
	public static void irPara(int i) {
		aba = i;
	}

	@Override
	public boolean shouldPause() {
		return false;
	}

	/** A cor do bloco mais alto de cada coluna, com sombra pela altura do vizinho, como nos mapas do jogo. */
	private static int[][] mapas() {
		if (mapas != null) return mapas;
		int[][] r = new int[Fortaleza.NIVEIS + 1][LADO * LADO], alto = new int[Fortaleza.NIVEIS + 1][LADO * LADO];
		int[] cor = new int[LADO * LADO], y = new int[LADO * LADO];
		java.util.Arrays.fill(cor, 0x6A9A48);
		r[0] = cor.clone();
		int[][][] g = new int[LADO][LADO][64];
		for (int k = 1; k <= Fortaleza.NIVEIS; k++) {
			Planta p = Planta.de("fortaleza_" + k);
			for (int i = 0; i < p.ops.length; i += 7) {
				var s = p.blocos[p.ops[i]];
				int c = s.isAir() ? 0 : s.getMapColor(EmptyBlockView.INSTANCE, BlockPos.ORIGIN).color | 1 << 24;
				for (int x = Math.max(-20, p.ops[i + 1]); x <= Math.min(20, p.ops[i + 4]); x++) for (int z = Math.max(-20, p.ops[i + 3]); z <= Math.min(20, p.ops[i + 6]); z++)
					for (int h = Math.max(0, p.ops[i + 2]); h <= Math.min(63, p.ops[i + 5]); h++) g[x + 20][z + 20][h] = c;
			}
			for (int x = 0; x < LADO; x++) for (int z = 0; z < LADO; z++) {
				int h = 63;
				while (h > 0 && (g[x][z][h] & 0xFFFFFF) == 0) h--;
				y[z * LADO + x] = h;
				cor[z * LADO + x] = g[x][z][h] & 0xFFFFFF;
			}
			alto[k] = y.clone();
			for (int x = 0; x < LADO; x++) for (int z = 0; z < LADO; z++) {
				int i = z * LADO + x, viz = z == 0 ? y[i] : y[i - LADO];
				float f = y[i] > viz ? 1.18f : y[i] < viz ? 0.72f : 0.95f;
				f *= 0.86f + Math.min(12, y[i]) * 0.014f;
				int q = 0;
				for (int b = 0; b < 24; b += 8) q |= Math.min(255, Math.round((cor[i] >> b & 255) * f)) << b;
				r[k][i] = q;
			}
		}
		return mapas = r;
	}

	private void pedir(int o, int n) {
		SwordMastersCliente.pedir("forte", o, n);
	}

	private boolean botao(Desenho e, float x, float y, float w, Text t, int cor, boolean pode, int mx, int my, Runnable r) {
		boolean em = pode && mx >= x && my >= y && mx < x + w && my < y + 18;
		e.caixa(x, y, w, 18, 1, 0xFF000000);
		e.blocos("polished_deepslate", x + 1, y + 1, w - 2, 16, em ? 1 : pode ? 0.75f : 0.4f);
		e.relevo(x + 1, y + 1, w - 2, 16, em ? cor : pode ? 0xFF8FA0B8 : 0xFF4A525E, 0xFF14181F);
		e.centro(t, x + w / 2, y + 5, Math.min(1, (w - 8) / Desenho.largura(t, 1)), pode ? cor : 0xFF7A838F);
		if (pode) zonas.add(new Zona(x, y, w, 18, r));
		return em;
	}

	@Override
	public void render(DrawContext c, int mx, int my, float delta) {
		renderBackground(c, mx, my, delta);
		zonas.clear();
		Desenho e = new Desenho(c);
		float x0 = (width - L) / 2f, y0 = Math.max(2, (height - A) / 2f);
		x0 = Math.round(x0);
		y0 = Math.round(y0);
		e.caixa(x0 - 1, y0 - 1, L + 2, A + 2, 2, 0xFF000000);
		e.blocos("deepslate_tiles", x0, y0, L, A, 0.72f);
		e.relevo(x0, y0, L, A, 0xFF9FB2CC, 0xFF10141B);
		e.caixa(x0 + 4, y0 + 4, L - 8, 18, 1, 0xB0000000);
		e.texto(Fortaleza.tr("de", d.getString("nome")), x0 + 10, y0 + 9, 1.1f, OURO);
		int nivel = d.getInt("nivel"), vit = d.getInt("vitorias"), obra = d.getInt("obra");
		if (vit > 0) e.direita(Fortaleza.tr("vitorias", vit), x0 + L - 22, y0 + 10, 0.85f, AZUL);
		float fx = x0 + L - 17, fy = y0 + 7;
		boolean emx = mx >= fx && my >= fy && mx < fx + 12 && my < fy + 12;
		e.caixa(fx, fy, 12, 12, 1, emx ? 0xFFD0523C : 0xFF7A3226);
		e.centro(Text.literal("×"), fx + 6.5f, fy + 2, 1, BRANCO);
		zonas.add(new Zona(fx, fy, 12, 12, this::close));
		// a planta
		float px = x0 + 10, py = y0 + 28;
		e.caixa(px - 2, py - 2, LADO * 3 + 4, LADO * 3 + 4, 1, 0xFF000000);
		e.relevo(px - 1, py - 1, LADO * 3 + 2, LADO * 3 + 2, 0xFFB89A5A, 0xFF5A4A2A);
		boolean previa = aba == 0 && nivel < Fortaleza.NIVEIS && obra < 0 && System.currentTimeMillis() / 900 % 2 == 0;
		int[] m = mapas()[previa ? nivel + 1 : nivel];
		for (int z = 0; z < LADO; z++) for (int x = 0; x < LADO; ) {
			int k = x;
			while (k < LADO && m[z * LADO + k] == m[z * LADO + x]) k++;
			c.fill((int) px + x * 3, (int) py + z * 3, (int) px + k * 3, (int) py + z * 3 + 3, 0xFF000000 | m[z * LADO + x]);
			x = k;
		}
		int cx = (int) px + 20 * 3, cz = (int) py + 20 * 3;
		c.fill(cx - 1, cz - 1, cx + 4, cz + 4, 0xFF000000);
		c.fill(cx, cz, cx + 3, cz + 3, AZUL);
		float ny = py + LADO * 3 + 6;
		e.centro(Fortaleza.tr("nivel", nivel), px + LADO * 1.5f, ny, 1, BRANCO);
		e.centro(nivel == 0 ? Fortaleza.tr("etapa0") : Fortaleza.tr("etapa" + nivel), px + LADO * 1.5f, ny + 11, 0.8f, CINZA);
		for (int i = 0; i < Fortaleza.NIVEIS; i++) e.caixa(px + LADO * 1.5f - 32 + i * 13, ny + 22, 11, 5, 1, i < nivel ? OURO : 0xFF2A313B);
		boolean cercada = d.getBoolean("cercada");
		if (nivel >= 2) botao(e, px, y0 + A - 24, LADO * 3, Fortaleza.tr(d.getBoolean("podeCerco") ? "chamar" : "hoje"), VERMELHO, d.getBoolean("podeCerco") && !cercada && obra < 0, mx, my, () -> {
			pedir(Fortaleza.CERCAR, 0);
			close();
		});
		// abas
		float ax = px + LADO * 3 + 12, aw = x0 + L - 10 - ax;
		String[] abas = {"obras", "melhorias", "cofre"};
		for (int i = 0; i < 3; i++) {
			float bw = (aw - 8) / 3, bx = ax + i * (bw + 4);
			boolean em = mx >= bx && my >= y0 + 27 && mx < bx + bw && my < y0 + 43;
			e.caixa(bx, y0 + 27, bw, 16, 1, 0xFF000000);
			e.caixa(bx + 1, y0 + 28, bw - 2, 14, 1, aba == i ? 0xFF3E5A82 : em ? 0xFF2C3A50 : 0xFF1E2632);
			e.centro(Fortaleza.tr(abas[i]), bx + bw / 2, y0 + 31, 0.9f, aba == i ? BRANCO : CINZA);
			int q = i;
			zonas.add(new Zona(bx, y0 + 27, bw, 16, () -> aba = q));
		}
		e.caixa(ax, y0 + 46, aw, A - 52, 1, 0xB8000000);
		float x = ax + 8, y = y0 + 53, w = aw - 16, base = y0 + A - 28;
		if (aba == 0) obras(c, e, nivel, vit, obra, cercada, x, y, w, base, mx, my);
		else if (aba == 1) melhorias(c, e, nivel, x, y, w, mx, my);
		else cofre(c, e, nivel, x, y, w, base, mx, my);
	}

	private int tem(Missoes.Premio p) {
		return client == null || client.player == null ? 0 : client.player.isCreative() ? 9999 : client.player.getInventory().count(p.pilha().getItem());
	}

	private boolean tudo(List<Missoes.Premio> l) {
		return l.stream().allMatch(p -> tem(p) >= p.n());
	}

	private void obras(DrawContext c, Desenho e, int nivel, int vit, int obra, boolean cercada, float x, float y, float w, float base, int mx, int my) {
		if (obra >= 0) {
			e.texto(Fortaleza.tr("erguendo"), x, y, 1.1f, OURO);
			y += 14 + e.paragrafo(Fortaleza.tr("etapa" + nivel + ".diz"), x, y + 14, w, 0.8f, CINZA) + 6;
			int p = (int) Math.min(99, obra + (System.currentTimeMillis() - abriu) / 130);
			e.barra(x, y, w - 34, 7, p / 100f, 0xFFA8F0FF, 0xFF3A9AD0);
			e.direita(Text.literal(p + "%"), x + w, y, 0.9f, BRANCO);
			return;
		}
		if (nivel >= Fortaleza.NIVEIS) {
			e.texto(Fortaleza.tr("completa"), x, y, 1.1f, OURO);
			e.paragrafo(Fortaleza.tr("completa.diz"), x, y + 15, w, 0.85f, CINZA);
			botao(e, x, base, w, Fortaleza.tr("consertar"), AZUL, !cercada, mx, my, () -> pedir(Fortaleza.CONSERTAR, 0));
			return;
		}
		e.texto(Fortaleza.tr("etapa" + (nivel + 1)), x, y, 1.1f, OURO);
		y += 13;
		y += e.paragrafo(Fortaleza.tr("etapa" + (nivel + 1) + ".diz"), x, y, w, 0.8f, 0xFFD4DCE6) + 4;
		var l = Fortaleza.PRECO.get(nivel);
		boolean pode = tudo(l), venceu = vit >= Fortaleza.CERCOS[nivel];
		y = Math.max(y, base - 58);
		preco(c, e, l, x, y, w);
		if (!venceu) e.texto(Fortaleza.tr("pede", Fortaleza.CERCOS[nivel], vit), x, base - 13, 0.8f, VERMELHO);
		else if (nivel == 0) e.paragrafo(Fortaleza.tr("aviso"), x, base - 15, w, 0.65f, 0xFFFFB86A);
		float bw = nivel > 0 ? w * 0.6f : w;
		boolean pergunta = nivel == 0 && certeza;
		botao(e, x, base, bw - (nivel > 0 ? 4 : 0), Fortaleza.tr(pergunta ? "certeza" : "erguer"), VERDE, pode && venceu && !cercada, mx, my, () -> {
			if (nivel == 0 && !certeza) {
				certeza = true;
				return;
			}
			certeza = false;
			abriu = System.currentTimeMillis();
			pedir(Fortaleza.ERGUER, 0);
		});
		if (nivel > 0) botao(e, x + bw, base, w - bw, Fortaleza.tr("consertar"), AZUL, !cercada, mx, my, () -> pedir(Fortaleza.CONSERTAR, 0));
	}

	private void preco(DrawContext c, Desenho e, List<Missoes.Premio> l, float x, float y, float w) {
		float p = w / l.size();
		for (int i = 0; i < l.size(); i++) {
			Missoes.Premio q = l.get(i);
			ItemStack s = q.pilha();
			float a = x + i * p + (p - 18) / 2;
			boolean ok = tem(q) >= q.n();
			e.slot(a, y, 18);
			c.drawItem(s, (int) a + 1, (int) y + 1);
			e.centro(Text.literal(String.valueOf(q.n())), a + 9, y + 21, 0.85f, ok ? VERDE : VERMELHO);
		}
	}

	private void melhorias(DrawContext c, Desenho e, int nivel, float x, float y, float w, int mx, int my) {
		int[] o = d.getIntArray("obras");
		String[] bloco = {"iron_sword", "chest", "anvil", "enchanting_table", "bookshelf"};
		for (int i = 0; i < Fortaleza.OBRAS.size(); i++) {
			String n = Fortaleza.OBRAS.get(i);
			int g = i < o.length ? o[i] : 0;
			boolean aberta = nivel >= Fortaleza.ABRE[i], cheia = g >= Fortaleza.GRAUS;
			float yy = y + i * 29.5f;
			e.caixa(x - 3, yy - 2, w + 6, 27, 1, 0x50FFFFFF & (aberta ? 0x30FFFFFF : 0x18FFFFFF));
			e.slot(x, yy + 2, 18);
			e.item(new ItemStack(net.minecraft.registry.Registries.ITEM.get(net.minecraft.util.Identifier.ofVanilla(bloco[i]))), x + 1, yy + 3, 16);
			e.texto(Fortaleza.tr("m." + n), x + 23, yy + 1, 0.85f, aberta ? BRANCO : 0xFF7A838F);
			for (int k = 0; k < Fortaleza.GRAUS; k++) e.caixa(x + 27 + Desenho.largura(Fortaleza.tr("m." + n), 0.85f) + k * 7, yy + 2, 5, 5, 1, k < g ? OURO : 0xFF3A424E);
			Text diz = aberta ? Fortaleza.tr("m." + n + ".diz", valor(i, Math.min(3, cheia ? g : g + 1))) : Fortaleza.tr("abre", Fortaleza.ABRE[i]);
			e.texto(diz, x + 23, yy + 12, Math.min(0.7f, (w - 78) / Desenho.largura(diz, 1)), aberta ? CINZA : VERMELHO);
			if (!aberta) continue;
			if (cheia) {
				e.direita(Fortaleza.tr("maximo"), x + w, yy + 8, 0.8f, OURO);
				continue;
			}
			var l = Fortaleza.MELHORA.get(g);
			int q = i;
			boolean em = botao(e, x + w - 52, yy + 3, 52, Fortaleza.tr("melhorar"), VERDE, tudo(l), mx, my, () -> pedir(Fortaleza.MELHORAR, q));
			if (em || mx >= x + w - 52 && mx < x + w && my >= yy + 3 && my < yy + 21) {
				List<Text> t = new ArrayList<>();
				for (Missoes.Premio p : l) t.add(Text.literal(p.n() + "x ").append(p.pilha().getName()).withColor(tem(p) >= p.n() ? 0x6FE05A : 0xFF7A5A));
				c.drawTooltip(textRenderer, t, mx, my);
			}
		}
	}

	private static Object valor(int i, int g) {
		return switch (i) {
			case 0 -> 2 + g;
			case 1 -> 2 * g;
			case 4 -> 6 * g;
			default -> 3 * g;
		};
	}

	private void cofre(DrawContext c, Desenho e, int nivel, float x, float y, float w, float base, int mx, int my) {
		e.paragrafo(Fortaleza.tr("cofre.diz", Fortaleza.ENCHE), x, y, w, 0.75f, CINZA);
		y += 26;
		NbtCompound k = d.getCompound("cofre");
		int i = 0;
		for (String s : k.getKeys()) {
			ItemStack t = new Missoes.Premio(s, 1).pilha();
			float a = x + i % 9 * 21, b = y + i / 9 * 21;
			e.slot(a, b, 18);
			c.drawItem(t, (int) a + 1, (int) b + 1);
			c.drawItemInSlot(textRenderer, t, (int) a + 1, (int) b + 1, String.valueOf(k.getInt(s)));
			i++;
		}
		if (i == 0) e.centro(Fortaleza.tr("vazio"), x + w / 2, y + 16, 0.9f, 0xFF7A838F);
		int dias = d.getInt("dias");
		e.texto(Fortaleza.tr("dias", dias, Fortaleza.ENCHE), x, base - 22, 0.8f, dias >= Fortaleza.ENCHE ? VERMELHO : CINZA);
		e.barra(x, base - 12, w, 5, (float) dias / Fortaleza.ENCHE, 0xFFFFE08A, 0xFFD98E1B);
		botao(e, x, base, w, Fortaleza.tr("recolher"), VERDE, i > 0, mx, my, () -> pedir(Fortaleza.RECOLHER, 0));
	}

	@Override
	public boolean mouseClicked(double x, double y, int b) {
		for (Zona z : List.copyOf(zonas)) if (x >= z.x && y >= z.y && x < z.x + z.w && y < z.y + z.h) {
			if (client != null && client.player != null) client.player.playSound(com.swordmasters.Sons.no(SoundEvents.UI_BUTTON_CLICK.value()), 0.35f, 1);
			z.acao.run();
			return true;
		}
		certeza = false;
		return super.mouseClicked(x, y, b);
	}

	@Override
	public boolean keyPressed(int t, int c, int m) {
		if (client != null && client.options.inventoryKey.matchesKey(t, c)) {
			close();
			return true;
		}
		return super.keyPressed(t, c, m);
	}
}
