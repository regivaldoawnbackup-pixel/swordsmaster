package com.swordmasters.cliente;

import com.swordmasters.rede.Rede;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** As passivas que estão valendo agora, em quadros iguais aos dos efeitos do jogo: o desenho, quantas vezes acumulou e quanto falta para acabar. */
final class PassivasCliente {
	private static List<Rede.Passiva> agora = List.of();
	private static long quando;
	private static final Map<String, Long> SUBIU = new HashMap<>();
	private static final Map<String, Integer> ANTES = new HashMap<>();

	private PassivasCliente() {}

	static void limpar() {
		agora = List.of();
		SUBIU.clear();
		ANTES.clear();
	}

	static void chegou(List<Rede.Passiva> l) {
		quando = Estado.agora();
		for (var p : l) if (p.espera() == 0 && (!ANTES.containsKey(p.nome()) || p.vezes() > ANTES.get(p.nome()))) SUBIU.put(p.nome(), quando);
		ANTES.clear();
		for (var p : l) if (p.espera() == 0) ANTES.put(p.nome(), p.vezes());
		agora = l;
	}

	/** Uma coluna na beirada esquerda, no meio da tela. */
	static void desenhar(DrawContext c, int h) {
		if (agora.isEmpty()) return;
		Desenho d = new Desenho(c);
		float passou = (Estado.agora() - quando) / 50f;
		int n = Math.min(6, agora.size()), y = h / 2 - n * 13;
		for (int i = 0; i < n; i++, y += 26) {
			var p = agora.get(i);
			float falta = p.falta() - passou;
			boolean espera = p.espera() == 1;
			if (p.total() > 0 && falta <= 0) continue;
			float pulo = Math.max(0, 1 - (Estado.agora() - SUBIU.getOrDefault(p.nome(), 0L)) / 300f);
			d.jogo("hud/effect_background", 2, y, 24, 24);
			c.getMatrices().push();
			if (pulo > 0) {
				float g = 1 + pulo;
				c.getMatrices().translate(14, y + 17, 0);
				c.getMatrices().scale(1 / g, (g + 1) / 2, 1);
				c.getMatrices().translate(-14, -y - 17, 0);
			}
			d.habilidade(p.nome(), 6, y + 4, 16);
			c.getMatrices().pop();
			c.draw();
			c.getMatrices().push();
			c.getMatrices().translate(0, 0, 200);
			if (espera) c.fill(5, y + 3 + Math.round(18 * (1 - falta / p.total())), 23, y + 21, 0xA0101010);
			else if (p.total() > 0) { // a barra de durabilidade do jogo
				float k = Math.max(0, Math.min(1, falta / p.total()));
				c.fill(5, y + 20, 22, y + 22, 0xFF000000);
				c.fill(5, y + 20, 5 + Math.round(16 * k), y + 21, 0xFF000000 | net.minecraft.util.math.MathHelper.hsvToRgb(k / 3, 1, 1));
			}
			if (p.vezes() > 1) d.direita(Text.literal(String.valueOf(p.vezes())), 24, y + 12, 1, 0xFFFFFFFF);
			c.getMatrices().pop();
		}
	}
}
