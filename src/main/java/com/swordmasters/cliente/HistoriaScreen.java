package com.swordmasters.cliente;

import com.swordmasters.monstro.Monstros;
import com.swordmasters.mundo.Historia;
import com.swordmasters.nivel.Ficha;
import com.swordmasters.nivel.Missoes;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.List;

/** O Diário de Íris: os capítulos de um lado, a conversa com ela do outro. */
public class HistoriaScreen extends Screen {
	private record Zona(float x, float y, float w, float h, Runnable acao) {}

	private static final int TINTA = 0xFF3B2A1C, FRACA = 0xFF8A7358, OURO = 0xFFFFD76A, BRANCO = 0xFFFFFFFF, VERDE = 0xFF6FE05A, VERMELHO = 0xFFB03A2A;
	private static final int L = 372, A = 206, LISTA = 118;
	private final List<Zona> zonas = new ArrayList<>();
	private final int quem;
	private LivingEntity retrato;
	private int vista, visto = -1, etapa = -1;
	private long abriu = System.currentTimeMillis();

	HistoriaScreen(int iris) {
		super(Historia.tr("titulo"));
		quem = iris;
		vista = Math.min(Estado.ficha.historia, Historia.CAPS.size() - 1);
	}

	static void abrir(int iris) {
		MinecraftClient.getInstance().setScreen(new HistoriaScreen(iris));
	}

	/** Para as fotos. */
	public void ver(int i) {
		vista = i;
	}

	@Override
	public boolean shouldPause() {
		return false;
	}

	private void pedir(int o, boolean fecha) {
		SwordMastersCliente.pedir("historia", o, 0);
		if (fecha) close();
	}

	private void botao(Desenho d, float x, float y, float w, Text t, int cor, boolean pode, int mx, int my, Runnable r) {
		boolean em = pode && mx >= x && my >= y && mx < x + w && my < y + 18;
		d.caixa(x, y, w, 18, 1, 0xFF000000);
		d.blocos("dark_oak_planks", x + 1, y + 1, w - 2, 16, em ? 0.9f : pode ? 0.66f : 0.36f);
		d.relevo(x + 1, y + 1, w - 2, 16, em ? cor : pode ? 0xFF8A6540 : 0xFF4A3826, 0xFF24160C);
		d.centro(t, x + w / 2, y + 5, Math.min(1, (w - 8) / Desenho.largura(t, 1)), pode ? cor : 0xFF907F6C);
		if (pode) zonas.add(new Zona(x, y, w, 18, r));
	}

	@Override
	public void render(DrawContext c, int mx, int my, float delta) {
		renderBackground(c, mx, my, delta);
		zonas.clear();
		Desenho d = new Desenho(c);
		Ficha f = Estado.ficha;
		float x0 = (width - L) / 2, y0 = Math.max(2, (height - A) / 2);
		// capa de couro azul, cantos de latão
		d.caixa(x0 - 1, y0 - 1, L + 2, A + 2, 2, 0xFF000000);
		d.blocos("blue_terracotta", x0, y0, L, A, 0.8f);
		d.relevo(x0, y0, L, A, 0xFF6E7AA8, 0xFF1C2238);
		for (int i = 0; i < 4; i++) {
			float a = i % 2 == 0 ? x0 + 1 : x0 + L - 9, b = i < 2 ? y0 + 1 : y0 + A - 9;
			d.caixa(a, b, 8, 8, 2, 0xFFC8963C);
			d.caixa(a + 2, b + 2, 4, 4, 1, 0xFFFFE08A);
		}
		folha(d, x0 + 7, y0 + 7, LISTA, A - 14, false);
		folha(d, x0 + 9 + LISTA, y0 + 7, L - LISTA - 16, A - 14, true);
		lista(c, d, f, x0 + 7, y0 + 7, mx, my);
		pagina(c, d, f, x0 + 9 + LISTA, y0 + 7, L - LISTA - 16, A - 14, mx, my);
		float fx = x0 + L - 15, fy = y0 + 3;
		boolean em = mx >= fx && my >= fy && mx < fx + 11 && my < fy + 11;
		d.caixa(fx, fy, 11, 11, 1, 0xFF000000);
		d.caixa(fx + 1, fy + 1, 9, 9, 1, em ? 0xFFD0523C : 0xFF8A3A2A);
		d.centro(Text.literal("×"), fx + 6, fy + 2, 1, BRANCO);
		zonas.add(new Zona(fx, fy, 11, 11, this::close));
	}

	/** Papel envelhecido, com a dobra do lado do meio. */
	private static void folha(Desenho d, float x, float y, float w, float h, boolean direita) {
		d.caixa(x, y, w, h, 1, 0xFF6B4E30);
		d.caixa(x + 1, y + 1, w - 2, h - 2, 1, 0xFFEBDDBB);
		for (int i = 0; i < 7; i++) d.caixa(direita ? x + 1 + i : x + w - 2 - i, y + 1, 1, h - 2, 0, (0x38 - i * 8) << 24 | 0x6B4E30);
		for (int i = 0; i < 26; i++) { // manchas, sempre nos mesmos lugares
			int k = i * 7919 + (direita ? 31 : 0);
			d.caixa(x + 4 + k % (int) (w - 10), y + 4 + k / 13 % (int) (h - 10), 1 + k % 3, 1, 0, 0x22A07A48);
		}
	}

	private void lista(DrawContext c, Desenho d, Ficha f, float x, float y, int mx, int my) {
		d.sem(title, x + 8, y + 6, 1, TINTA);
		d.caixa(x + 8, y + 17, LISTA - 20, 1, 0, 0xFFC8A878);
		for (int i = 0; i < Historia.CAPS.size(); i++) {
			Historia.Cap k = Historia.CAPS.get(i);
			float yy = y + 21 + i * 23.5f;
			boolean feito = i < f.historia, atual = i == f.historia, em = mx >= x + 4 && mx < x + LISTA - 6 && my >= yy && my < yy + 22, pode = feito || atual;
			if (vista == i) {
				d.caixa(x + 4, yy, LISTA - 10, 22, 1, 0xFFB98A4A);
				d.caixa(x + 5, yy + 1, LISTA - 12, 20, 1, 0xFFF7ECCF);
			} else if (em && pode) d.caixa(x + 4, yy, LISTA - 10, 22, 1, 0x40B98A4A);
			d.slot(x + 7, yy + 2, 18);
			if (pode) d.item(icone(k), x + 8, yy + 3, 16);
			else d.centro(Text.literal("?"), x + 16, yy + 7, 1, 0xFF6A5A48);
			Text nome = pode ? Historia.tr(k.id()) : Text.literal("? ? ?");
			d.sem(nome, x + 29, yy + 4, Math.min(0.8f, (LISTA - 40) / Desenho.largura(nome, 1)), pode ? TINTA : FRACA);
			Text sub = feito ? Text.literal("✔ ").append(Historia.tr("feito")) : Historia.tr("nivel", k.nivel());
			d.sem(sub, x + 29, yy + 13, 0.65f, feito ? 0xFF3E8A3A : f.nivel < k.nivel() ? VERMELHO : FRACA);
			int q = i;
			if (pode) zonas.add(new Zona(x + 4, yy, LISTA - 10, 22, () -> vista = q));
		}
	}

	private static ItemStack icone(Historia.Cap k) {
		return new ItemStack(Registries.ITEM.get(Identifier.of(k.icone())));
	}

	private void pagina(DrawContext c, Desenho d, Ficha f, float x, float y, float w, float h, int mx, int my) {
		Historia.Cap k = Historia.CAPS.get(vista);
		boolean feito = vista < f.historia, ultimo = vista == Historia.CAPS.size() - 1;
		int e = feito ? 3 : f.histEtapa;
		if (visto != vista || etapa != e) {
			visto = vista;
			etapa = e;
			abriu = System.currentTimeMillis();
		}
		d.sem(Historia.tr("cap", vista + 1), x + 12, y + 7, 0.7f, FRACA);
		d.sem(Historia.tr(k.id()), x + 12, y + 15, 1.2f, TINTA);
		// Íris na moldura
		float rx = x + 12, ry = y + 30, rw = 54, rh = 74;
		d.caixa(rx, ry, rw, rh, 1, 0xFF6B4E30);
		d.blocos("light_blue_terracotta", rx + 1, ry + 1, rw - 2, rh - 2, 0.7f);
		if (client != null && client.world != null) {
			if (retrato == null && client.world.getEntityById(quem) instanceof LivingEntity v) retrato = v;
			if (retrato == null) retrato = Monstros.TIPOS.get("iris").create(client.world);
			if (retrato != null) {
				retrato.age = client.player == null ? 0 : client.player.age;
				InventoryScreen.drawEntity(c, (int) rx + 1, (int) ry + 1, (int) (rx + rw) - 1, (int) (ry + rh) - 1, 32, 0.0625f, mx, my, retrato);
			}
			c.draw();
		}
		float tx = rx + rw + 8, tw = x + w - 12 - tx;
		String fala = "hi." + k.id() + (e >= 2 ? ".fim" : ".fala");
		if (feito && ultimo) fala = "hi.final" + Math.max(1, f.histFim);
		fala(d, Text.translatable("swordmasters." + fala), tx, ry + 2, tw, rh + 8);
		float yy = y + 118;
		d.caixa(x + 12, yy - 4, w - 24, 1, 0, 0xFFC8A878);
		float by = y + h - 25;
		if (feito) {
			botao(d, x + 12, by, 78, Historia.tr("chamar"), OURO, true, mx, my, () -> pedir(Historia.CHAMAR, true));
			if (ultimo) botao(d, x + w - 140, by, 128, Historia.tr("denovo"), VERDE, true, mx, my, () -> pedir(Historia.DENOVO, true));
			premios(c, d, k, x + 12, yy + 2, w);
			return;
		}
		if (e == 2 && ultimo) { // o final é uma escolha
			float m = (w - 30) / 2;
			botao(d, x + 12, by - 12, m, Historia.tr("guardar"), OURO, true, mx, my, () -> pedir(Historia.GUARDAR, false));
			botao(d, x + 18 + m, by - 12, m, Historia.tr("quebrar"), 0xFF8FE8FF, true, mx, my, () -> pedir(Historia.QUEBRAR, false));
			d.item(new ItemStack(Registries.ITEM.get(com.swordmasters.SwordMasters.id("oitava_lamina"))), x + 12 + m / 2 - 12, by - 40, 24);
			d.item(new ItemStack(Registries.ITEM.get(com.swordmasters.SwordMasters.id("art_bussola_iris"))), x + 18 + m * 1.5f - 12, by - 40, 24);
			for (int i = 0; i < 2; i++) {
				Text t = Historia.tr(i == 0 ? "guardar.dica" : "quebrar.dica");
				float s = Math.min(0.7f, m / Desenho.largura(t, 1));
				d.sem(t, x + 12 + i * (m + 6) + (m - Desenho.largura(t, s)) / 2, by + 9, s, FRACA);
			}
			return;
		}
		if (e == 1) {
			d.sem(Historia.tr("objetivo"), x + 12, yy, 0.75f, VERMELHO);
			yy += 9 + d.paragrafoSem(Historia.tr(k.id() + ".como"), x + 12, yy + 9, w - 24, 0.78f, TINTA);
			if (k.meta() > 1) {
				int n = Historia.feito(f);
				d.barra(x + 12, yy + 1, w - 60, 5, (float) n / k.meta(), 0xFFF0B45A, 0xFFB8641E);
				Text t = Text.literal(n + "/" + k.meta());
				d.sem(t, x + w - 42, yy, 0.8f, TINTA);
			}
		} else premios(c, d, k, x + 12, yy + 2, w);
		boolean nivel = f.nivel >= k.nivel();
		if (f.historia > 0 || e > 0) botao(d, x + 12, by, 78, Historia.tr("chamar"), OURO, true, mx, my, () -> pedir(Historia.CHAMAR, true));
		if (e == 2) {
			boolean ferro = !k.id().equals("nomes") || client != null && client.player != null && client.player.getInventory().count(Items.IRON_INGOT) >= Historia.FERRO;
			botao(d, x + w - 112, by, 100, Historia.tr(k.id().equals("nomes") ? "entregar" : "receber"), VERDE, ferro, mx, my, () -> pedir(Historia.RECEBER, false));
		} else if (e == 0 && !nivel) botao(d, x + w - 136, by, 124, Historia.tr("falta", k.nivel()), 0xFFFF9A7A, false, mx, my, () -> {});
		else if (e == 0 || !k.lugar().isEmpty() || k.id().equals("estrada")) {
			boolean entra = !k.lugar().isEmpty();
			botao(d, x + w - 112, by, 100, Historia.tr(entra ? "entrar" : "comecar"), VERDE, true, mx, my, () -> pedir(Historia.COMECAR, entra || k.id().equals("estrada")));
		}
	}

	private void premios(DrawContext c, Desenho d, Historia.Cap k, float x, float y, float w) {
		d.sem(Historia.tr("premio"), x, y + 5, 0.75f, FRACA);
		float px = x + 6 + Desenho.largura(Historia.tr("premio"), 0.75f);
		for (Missoes.Premio q : k.premios()) {
			ItemStack s = q.pilha();
			d.slot(px, y, 18);
			c.drawItem(s, (int) px + 1, (int) y + 1);
			c.drawItemInSlot(textRenderer, s, (int) px + 1, (int) y + 1);
			px += 20;
		}
		if (k.talento()) d.sem(Historia.tr("talento"), px + 4, y + 6, 0.75f, 0xFF9A5A1E);
	}

	/** As letras vão sendo escritas no papel. Encolhe se o texto for comprido. */
	private void fala(Desenho d, Text t, float x, float y, float w, float h) {
		float e = 0.85f;
		while (e > 0.6f && Desenho.altura(t, w, e) > h) e -= 0.05f;
		String s = t.getString();
		int n = (int) Math.min(s.length(), (System.currentTimeMillis() - abriu) / 12);
		// as linhas já nascem no lugar: o que falta escrever é medido junto
		d.paragrafoSem(Text.literal(s.substring(0, n)), x, y, w, e, TINTA);
	}

	@Override
	public boolean mouseClicked(double x, double y, int b) {
		for (Zona z : zonas) if (x >= z.x && y >= z.y && x < z.x + z.w && y < z.y + z.h) {
			if (client != null && client.player != null) client.player.playSound(com.swordmasters.Sons.no(SoundEvents.ITEM_BOOK_PAGE_TURN), 0.6f, 1);
			z.acao.run();
			return true;
		}
		abriu = 0; // um clique no papel mostra o resto da fala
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
