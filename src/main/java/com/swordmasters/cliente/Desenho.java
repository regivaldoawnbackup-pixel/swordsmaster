package com.swordmasters.cliente;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/** Peças de tela feitas de pixels inteiros e de texturas do próprio jogo. */
final class Desenho {
	private final DrawContext c;
	Desenho(DrawContext c) {
		this.c = c;
	}

	static int alfa(int cor, float a) {
		return Math.round((cor >>> 24) * Math.max(0, Math.min(1, a))) << 24 | cor & 0xFFFFFF;
	}

	static int mistura(int a, int b, float t) {
		int r = 0;
		for (int s = 0; s < 32; s += 8) r |= Math.round((a >>> s & 255) + ((b >>> s & 255) - (a >>> s & 255)) * t) << s;
		return r;
	}

	private static int i(float v) {
		return Math.round(v);
	}

	/** Retângulo com os cantos cortados em um pixel, como os botões do jogo. */
	void caixa(float x, float y, float w, float h, float r, int cor) {
		int x0 = i(x), y0 = i(y), x1 = i(x + w), y1 = i(y + h);
		if (x1 <= x0 || y1 <= y0) return;
		if (r < 2 || x1 - x0 < 5 || y1 - y0 < 5) {
			c.fill(x0, y0, x1, y1, cor);
			return;
		}
		c.fill(x0 + 1, y0, x1 - 1, y0 + 1, cor);
		c.fill(x0, y0 + 1, x1, y1 - 1, cor);
		c.fill(x0 + 1, y1 - 1, x1 - 1, y1, cor);
	}

	/** Moldura de um pixel, clara em cima e escura embaixo. */
	void relevo(float x, float y, float w, float h, int claro, int escuro) {
		int x0 = i(x), y0 = i(y), x1 = i(x + w), y1 = i(y + h);
		c.fill(x0, y0, x1 - 1, y0 + 1, claro);
		c.fill(x0, y0 + 1, x0 + 1, y1 - 1, claro);
		c.fill(x0 + 1, y1 - 1, x1, y1, escuro);
		c.fill(x1 - 1, y0 + 1, x1, y1 - 1, escuro);
	}

	void contorno(float x, float y, float w, float h, int cor) {
		c.drawBorder(i(x), i(y), i(x + w) - i(x), i(y + h) - i(y), cor);
	}

	/** Parede de blocos do jogo, escurecida. */
	void blocos(String bloco, float x, float y, float w, float h, float luz) {
		c.draw();
		c.setShaderColor(luz, luz, luz, 1);
		c.drawTexture(Identifier.ofVanilla("textures/block/" + bloco + ".png"), i(x), i(y), 0, i(x) - i(x) / 16 * 16, i(y) - i(y) / 16 * 16, i(x + w) - i(x), i(y + h) - i(y), 16, 16);
		c.setShaderColor(1, 1, 1, 1);
	}

	/** Desenho do próprio Minecraft, como botões e molduras de conquista. */
	void jogo(String nome, float x, float y, float w, float h) {
		com.mojang.blaze3d.systems.RenderSystem.enableBlend();
		c.drawGuiTexture(Identifier.ofVanilla(nome), i(x), i(y), i(x + w) - i(x), i(y + h) - i(y));
	}

	/** Um slot de inventário do tamanho pedido. */
	void slot(float x, float y, float t) {
		int x0 = i(x), y0 = i(y), x1 = i(x + t), y1 = i(y + t);
		c.fill(x0, y0, x1, y1, 0xFF8B8B8B);
		c.fill(x0, y0, x1 - 1, y0 + 1, 0xFF373737);
		c.fill(x0, y0, x0 + 1, y1 - 1, 0xFF373737);
		c.fill(x0 + 1, y1 - 1, x1, y1, 0xFFFFFFFF);
		c.fill(x1 - 1, y0 + 1, x1, y1, 0xFFFFFFFF);
	}

	/** Linha reta, na horizontal ou na vertical, com contorno preto. */
	void fio(float x1, float y1, float x2, float y2, int cor) {
		int a = i(Math.min(x1, x2)), b = i(Math.min(y1, y2)), d = i(Math.max(x1, x2)), e = i(Math.max(y1, y2));
		c.fill(a - 1, b - 1, d + 3, e + 3, 0xFF000000);
		c.fill(a, b, d + 2, e + 2, cor);
	}

	/** Barra em gomos, como a de experiência. */
	void barra(float x, float y, float w, float h, float cheio, int cima, int baixo) {
		int x0 = i(x), y0 = i(y), n = i(w), t = Math.max(4, i(h));
		c.fill(x0, y0, x0 + n, y0 + t, 0xFF000000);
		c.fill(x0 + 1, y0 + 1, x0 + n - 1, y0 + t - 1, 0xFF3A3A3A);
		int q = i(Math.max(0, Math.min(1, cheio)) * (n - 2));
		if (q > 0) {
			c.fill(x0 + 1, y0 + 1, x0 + 1 + q, y0 + t - 1, baixo);
			c.fill(x0 + 1, y0 + 1, x0 + 1 + q, y0 + 1 + (t - 2 + 1) / 2, cima);
		}
		for (int k = 9; k < n - 1; k += 9) c.fill(x0 + k, y0 + 1, x0 + k + 1, y0 + t - 1, 0x70000000);
	}

	/** Pontos em quadradinhos: cheios até n. */
	void gomos(float x, float y, float t, int n, int max, int cor) {
		for (int k = 0; k < max; k++) {
			int a = i(x + k * (t + 1)), b = i(y), z = i(t);
			c.fill(a, b, a + z, b + z, 0xFF000000);
			c.fill(a + 1, b + 1, a + z - 1, b + z - 1, k < n ? cor : 0xFF3A3A3A);
			if (k < n) c.fill(a + 1, b + 1, a + z - 1, b + 2, mistura(cor, 0xFFFFFFFF, 0.5f));
		}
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

	/** Tinta no papel: sem a sombra das letras. */
	void sem(Text t, float x, float y, float escala, int cor) {
		var pilha = c.getMatrices();
		pilha.push();
		pilha.translate(x, y, 0);
		pilha.scale(escala, escala, 1);
		c.drawText(fonte(), t, 0, 0, cor, false);
		pilha.pop();
	}

	float paragrafoSem(Text t, float x, float y, float w, float escala, int cor) {
		float h = 0;
		var pilha = c.getMatrices();
		for (var l : fonte().wrapLines(t, Math.max(20, (int) (w / escala)))) {
			pilha.push();
			pilha.translate(x, y + h, 0);
			pilha.scale(escala, escala, 1);
			c.drawText(fonte(), l, 0, 0, cor, false);
			pilha.pop();
			h += 10 * escala;
		}
		return h;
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

	/** Habilidade dentro de um slot; brilho abaixo de 1 fica apagada. */
	void simbolo(String nome, float x, float y, float tamanho, float brilho) {
		x = i(x);
		y = i(y);
		slot(x, y, tamanho);
		habilidade(nome, x + tamanho / 18, y + tamanho / 18, tamanho * 16 / 18);
		if (brilho >= 1) return;
		c.draw();
		c.getMatrices().push();
		c.getMatrices().translate(0, 0, 200);
		c.fill(i(x) + 1, i(y) + 1, i(x + tamanho) - 1, i(y + tamanho) - 1, 0xB0202020);
		c.getMatrices().pop();
	}

	/** O ícone próprio da habilidade; sem ele, o item que a representa. */
	void habilidade(String nome, float x, float y, float tamanho) {
		var t = Icones.textura(nome);
		if (t == null) {
			item(Icones.de(nome), x, y, tamanho);
			return;
		}
		var pilha = c.getMatrices();
		pilha.push();
		pilha.translate(x, y, 0);
		pilha.scale(tamanho / 16, tamanho / 16, 1);
		c.drawTexture(t, 0, 0, 0, 0, 16, 16, 16, 16);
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
