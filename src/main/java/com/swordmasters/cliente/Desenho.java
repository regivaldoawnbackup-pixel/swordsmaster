package com.swordmasters.cliente;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import org.joml.Matrix4f;

/** Formas com borda suavizada, para o painel ficar liso em qualquer escala. */
final class Desenho {
	private final DrawContext c;
	/** Largura da suavização: um pixel de verdade da tela. */
	private final float px;

	Desenho(DrawContext c) {
		this.c = c;
		this.px = (float) (1 / MinecraftClient.getInstance().getWindow().getScaleFactor());
	}

	static int alfa(int cor, float a) {
		return Math.round((cor >>> 24) * Math.max(0, Math.min(1, a))) << 24 | cor & 0xFFFFFF;
	}

	static int mistura(int a, int b, float t) {
		int r = 0;
		for (int s = 0; s < 32; s += 8) r |= Math.round((a >>> s & 255) + ((b >>> s & 255) - (a >>> s & 255)) * t) << s;
		return r;
	}

	private BufferBuilder abrir() {
		c.draw();
		RenderSystem.enableBlend();
		RenderSystem.defaultBlendFunc();
		RenderSystem.disableCull();
		RenderSystem.setShader(GameRenderer::getPositionColorProgram);
		return Tessellator.getInstance().begin(VertexFormat.DrawMode.TRIANGLES, VertexFormats.POSITION_COLOR);
	}

	private void fechar(BufferBuilder b) {
		BufferRenderer.drawWithGlobalProgram(b.end());
		RenderSystem.enableCull();
	}

	private Matrix4f m() {
		return c.getMatrices().peek().getPositionMatrix();
	}

	private static void quad(BufferBuilder b, Matrix4f m, float x1, float y1, int c1, float x2, float y2, int c2, float x3, float y3, int c3, float x4, float y4, int c4) {
		b.vertex(m, x1, y1, 0).color(c1);
		b.vertex(m, x2, y2, 0).color(c2);
		b.vertex(m, x3, y3, 0).color(c3);
		b.vertex(m, x1, y1, 0).color(c1);
		b.vertex(m, x3, y3, 0).color(c3);
		b.vertex(m, x4, y4, 0).color(c4);
	}

	/** Polígono convexo; pontos em x,y alternados. A cor pode variar de cima para baixo. */
	void poligono(float[] p, int cima, int baixo) {
		int n = p.length / 2;
		float cx = 0, cy = 0, y0 = Float.MAX_VALUE, y1 = -Float.MAX_VALUE;
		for (int i = 0; i < n; i++) {
			cx += p[i * 2] / n;
			cy += p[i * 2 + 1] / n;
			y0 = Math.min(y0, p[i * 2 + 1]);
			y1 = Math.max(y1, p[i * 2 + 1]);
		}
		float h = Math.max(0.001f, y1 - y0);
		BufferBuilder b = abrir();
		Matrix4f m = m();
		int meio = mistura(cima, baixo, (cy - y0) / h);
		for (int i = 0; i < n; i++) {
			int j = (i + 1) % n;
			float ax = p[i * 2], ay = p[i * 2 + 1], bx = p[j * 2], by = p[j * 2 + 1];
			int ca = mistura(cima, baixo, (ay - y0) / h), cb = mistura(cima, baixo, (by - y0) / h);
			b.vertex(m, cx, cy, 0).color(meio);
			b.vertex(m, ax, ay, 0).color(ca);
			b.vertex(m, bx, by, 0).color(cb);
			float da = Math.max(0.01f, (float) Math.hypot(ax - cx, ay - cy)), db = Math.max(0.01f, (float) Math.hypot(bx - cx, by - cy));
			quad(b, m, ax, ay, ca, bx, by, cb, bx + (bx - cx) / db * px, by + (by - cy) / db * px, alfa(cb, 0), ax + (ax - cx) / da * px, ay + (ay - cy) / da * px, alfa(ca, 0));
		}
		fechar(b);
	}

	/** Triângulo sem borda suave, para formas montadas em pedaços. */
	void triangulo(float[] p, int meio, int fora) {
		BufferBuilder b = abrir();
		Matrix4f m = m();
		b.vertex(m, p[0], p[1], 0).color(meio);
		b.vertex(m, p[2], p[3], 0).color(fora);
		b.vertex(m, p[4], p[5], 0).color(fora);
		fechar(b);
	}

	private static float[] cantos(float x, float y, float w, float h, float r) {
		r = Math.min(r, Math.min(w, h) / 2);
		int k = 6;
		float[] p = new float[(k + 1) * 8];
		float[][] q = {{x + w - r, y + r, -90}, {x + w - r, y + h - r, 0}, {x + r, y + h - r, 90}, {x + r, y + r, 180}};
		int n = 0;
		for (float[] o : q)
			for (int i = 0; i <= k; i++) {
				double a = Math.toRadians(o[2] + 90.0 * i / k);
				p[n++] = o[0] + (float) Math.cos(a) * r;
				p[n++] = o[1] + (float) Math.sin(a) * r;
			}
		return p;
	}

	void caixa(float x, float y, float w, float h, float r, int cor) {
		caixa(x, y, w, h, r, cor, cor);
	}

	void caixa(float x, float y, float w, float h, float r, int cima, int baixo) {
		if (w <= 0 || h <= 0) return;
		poligono(cantos(x, y, w, h, r), cima, baixo);
	}

	void contorno(float x, float y, float w, float h, float r, float largura, int cor) {
		tracado(cantos(x, y, w, h, r), true, largura, cor);
	}

	/** Brilho difuso em volta de uma caixa. */
	void brilho(float x, float y, float w, float h, float r, float alcance, int cor) {
		float[] p = cantos(x, y, w, h, r), q = cantos(x - alcance, y - alcance, w + alcance * 2, h + alcance * 2, r + alcance);
		BufferBuilder b = abrir();
		Matrix4f m = m();
		int fora = alfa(cor, 0);
		for (int i = 0; i < p.length; i += 2) {
			int j = (i + 2) % p.length;
			quad(b, m, p[i], p[i + 1], cor, p[j], p[j + 1], cor, q[j], q[j + 1], fora, q[i], q[i + 1], fora);
		}
		fechar(b);
	}

	private void segmento(BufferBuilder b, Matrix4f m, float x1, float y1, float x2, float y2, float largura, int c1, int c2) {
		float dx = x2 - x1, dy = y2 - y1, d = (float) Math.hypot(dx, dy);
		if (d < 0.001f) return;
		float nx = -dy / d, ny = dx / d, a = largura / 2, f = a + px;
		int z1 = alfa(c1, 0), z2 = alfa(c2, 0);
		quad(b, m, x1 + nx * a, y1 + ny * a, c1, x2 + nx * a, y2 + ny * a, c2, x2 - nx * a, y2 - ny * a, c2, x1 - nx * a, y1 - ny * a, c1);
		quad(b, m, x1 + nx * a, y1 + ny * a, c1, x2 + nx * a, y2 + ny * a, c2, x2 + nx * f, y2 + ny * f, z2, x1 + nx * f, y1 + ny * f, z1);
		quad(b, m, x1 - nx * a, y1 - ny * a, c1, x2 - nx * a, y2 - ny * a, c2, x2 - nx * f, y2 - ny * f, z2, x1 - nx * f, y1 - ny * f, z1);
	}

	void linha(float x1, float y1, float x2, float y2, float largura, int c1, int c2) {
		BufferBuilder b = abrir();
		segmento(b, m(), x1, y1, x2, y2, largura, c1, c2);
		// linha de tamanho zero não gera pontos, e o desenho vazio é proibido
		b.vertex(m(), x1, y1, 0).color(0);
		b.vertex(m(), x1, y1, 0).color(0);
		b.vertex(m(), x1, y1, 0).color(0);
		fechar(b);
	}

	void tracado(float[] p, boolean fecha, float largura, int cor) {
		BufferBuilder b = abrir();
		Matrix4f m = m();
		for (int i = 0; i + (fecha ? 0 : 2) < p.length; i += 2) {
			int j = (i + 2) % p.length;
			segmento(b, m, p[i], p[i + 1], p[j], p[j + 1], largura, cor, cor);
		}
		fechar(b);
	}

	void circulo(float x, float y, float r, int cima, int baixo) {
		float[] p = new float[72];
		for (int i = 0; i < 36; i++) {
			double a = i * Math.PI / 18;
			p[i * 2] = x + (float) Math.cos(a) * r;
			p[i * 2 + 1] = y + (float) Math.sin(a) * r;
		}
		poligono(p, cima, baixo);
	}

	/** Luz redonda que some nas bordas. */
	void luz(float x, float y, float r, int cor) {
		BufferBuilder b = abrir();
		Matrix4f m = m();
		int fora = alfa(cor, 0);
		for (int i = 0; i < 32; i++) {
			double a = i * Math.PI / 16, n = (i + 1) * Math.PI / 16;
			b.vertex(m, x, y, 0).color(cor);
			b.vertex(m, x + (float) Math.cos(a) * r, y + (float) Math.sin(a) * r, 0).color(fora);
			b.vertex(m, x + (float) Math.cos(n) * r, y + (float) Math.sin(n) * r, 0).color(fora);
		}
		fechar(b);
	}

	/** Arco em graus: 0 no topo, no sentido do relógio. */
	void arco(float x, float y, float r, float de, float ate, float largura, int cor) {
		if (ate - de < 0.5f) return;
		int n = Math.max(2, (int) Math.ceil((ate - de) / 7));
		float[] p = new float[(n + 1) * 2];
		for (int i = 0; i <= n; i++) {
			double a = Math.toRadians(de + (ate - de) * i / n - 90);
			p[i * 2] = x + (float) Math.cos(a) * r;
			p[i * 2 + 1] = y + (float) Math.sin(a) * r;
		}
		tracado(p, false, largura, cor);
	}

	/** Barra arredondada com preenchimento em degradê e um fio de luz. */
	void barra(float x, float y, float w, float h, float cheio, int cima, int baixo) {
		caixa(x, y, w, h, h / 2, 0xFF0B0B10);
		float q = Math.max(0, Math.min(1, cheio)) * (w - 2);
		if (q > 0.5f) {
			caixa(x + 1, y + 1, Math.max(q, Math.min(h - 2, w - 2)), h - 2, h / 2, cima, baixo);
			if (h >= 5 && q > h) caixa(x + h / 2, y + 1.6f, q - h + 1, 0.8f, 0.4f, 0x55FFFFFF);
		}
		contorno(x, y, w, h, h / 2, 0.5f, 0x66FFFFFF);
	}

	// ---------- Texto ----------
	private static TextRenderer fonte() {
		return MinecraftClient.getInstance().textRenderer;
	}

	static float largura(Text t, float escala) {
		return fonte().getWidth(t) * escala;
	}

	void texto(Text t, float x, float y, float escala, int cor) {
		if (cor >>> 24 < 8) return;
		var pilha = c.getMatrices();
		pilha.push();
		pilha.translate(x, y, 0);
		pilha.scale(escala, escala, 1);
		c.drawText(fonte(), t, 0, 0, cor, true);
		pilha.pop();
	}

	void texto(String t, float x, float y, float escala, int cor) {
		texto(Text.literal(t), x, y, escala, cor);
	}

	void centro(Text t, float x, float y, float escala, int cor) {
		texto(t, x - largura(t, escala) / 2, y, escala, cor);
	}

	void direita(Text t, float x, float y, float escala, int cor) {
		texto(t, x - largura(t, escala), y, escala, cor);
	}

	/** Escreve com quebra de linha e devolve a altura usada. */
	float paragrafo(Text t, float x, float y, float w, float escala, int cor) {
		float h = 0;
		var pilha = c.getMatrices();
		for (var l : fonte().wrapLines(t, Math.max(20, (int) (w / escala)))) {
			pilha.push();
			pilha.translate(x, y + h, 0);
			pilha.scale(escala, escala, 1);
			c.drawText(fonte(), l, 0, 0, cor, true);
			pilha.pop();
			h += 10 * escala;
		}
		return h;
	}

	static float altura(Text t, float w, float escala) {
		return fonte().wrapLines(t, Math.max(20, (int) (w / escala))).size() * 10 * escala;
	}

	/** Símbolo de magia, de 32x32, no tamanho pedido. */
	void simbolo(String nome, float x, float y, float tamanho, float brilho) {
		var pilha = c.getMatrices();
		c.draw();
		pilha.push();
		pilha.translate(x, y, 0);
		pilha.scale(tamanho / 32, tamanho / 32, 1);
		c.setShaderColor(brilho, brilho, brilho, 1);
		com.mojang.blaze3d.systems.RenderSystem.enableBlend();
		c.drawTexture(Magico.imagem(nome), 0, 0, 0, 0, 32, 32, 32, 32);
		c.setShaderColor(1, 1, 1, 1);
		pilha.pop();
	}

	void item(ItemStack s, float x, float y, float tamanho) {
		var pilha = c.getMatrices();
		pilha.push();
		pilha.translate(x, y, 0);
		pilha.scale(tamanho / 16, tamanho / 16, 1);
		c.drawItem(s, 0, 0);
		pilha.pop();
	}

	/** Desenho em pixels: cada letra é uma cor da paleta; ponto é vazio. */
	void pixels(String[] arte, float x, float y, float tamanho, java.util.Map<Character, Integer> cores) {
		var pilha = c.getMatrices();
		pilha.push();
		pilha.translate(x, y, 0);
		pilha.scale(tamanho, tamanho, 1);
		for (int l = 0; l < arte.length; l++)
			for (int k = 0; k < arte[l].length(); k++) {
				Integer cor = cores.get(arte[l].charAt(k));
				if (cor != null) c.fill(k, l, k + 1, l + 1, cor);
			}
		pilha.pop();
	}
}
