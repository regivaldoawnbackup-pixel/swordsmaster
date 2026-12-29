package com.swordmasters.cliente;

import com.swordmasters.Numeros;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.List;

/** Números de dano que sobem de quem apanhou, e a conta de golpes seguidos no canto. */
final class NumerosCliente {
	private static final int[] COR = {0xFFFFFF, 0xFFC93A, 0xC79BFF, 0x7FEBFF, 0xB8C2CC};
	private static final int DURA = 24, PAUSA = 60;

	private static final class Um {
		int quem, tipo, idade;
		float valor, vx, vz;
		Vec3d pos;
	}

	private static final List<Um> LISTA = new ArrayList<>();
	private static int golpes, calado;
	private static float soma, salto;

	private NumerosCliente() {}

	static void novo(Numeros.Numero n) {
		var mc = MinecraftClient.getInstance();
		if (mc.world == null) return;
		if (n.tipo() != Numeros.ALIADO) {
			golpes++;
			soma += n.valor();
			calado = 0;
			salto = 1;
		}
		if (Estado.ficha.semNumeros) return;
		// vários pedacinhos no mesmo instante viram um número só
		for (Um u : LISTA) if (u.quem == n.quem() && u.idade < 3 && u.tipo == n.tipo()) {
			u.valor += n.valor();
			return;
		}
		Entity e = mc.world.getEntityById(n.quem());
		if (e == null) return;
		Um u = new Um();
		u.quem = n.quem();
		u.tipo = n.tipo();
		u.valor = n.valor();
		var r = mc.world.random;
		double g = r.nextDouble() * Math.PI * 2, d = e.getWidth() * 0.35 + 0.1;
		u.pos = e.getPos().add(Math.cos(g) * d, e.getHeight() * (0.72 + r.nextDouble() * 0.25), Math.sin(g) * d);
		u.vx = (float) Math.cos(g) * 0.025f;
		u.vz = (float) Math.sin(g) * 0.025f;
		if (LISTA.size() > 60) LISTA.remove(0);
		LISTA.add(u);
	}

	static void passo() {
		LISTA.removeIf(u -> ++u.idade > DURA);
		salto *= 0.75f;
		if (golpes > 0 && ++calado > PAUSA) {
			golpes = 0;
			soma = 0;
		}
	}

	static void limpar() {
		LISTA.clear();
		golpes = 0;
		soma = 0;
	}

	private static String texto(float v) {
		return v >= 1_000_000 ? String.format(java.util.Locale.ROOT, "%.1fM", v / 1_000_000) : v >= 10_000 ? String.format(java.util.Locale.ROOT, "%.1fk", v / 1000) : v < 10 ? String.format(java.util.Locale.ROOT, "%.1f", v).replace(".0", "") : String.valueOf(Math.round(v));
	}

	static void desenhar(WorldRenderContext c) {
		if (LISTA.isEmpty() || c.matrixStack() == null || c.consumers() == null) return;
		var mc = MinecraftClient.getInstance();
		if (mc.options.hudHidden) return;
		TextRenderer f = mc.textRenderer;
		Vec3d cam = c.camera().getPos();
		float delta = c.tickCounter().getTickDelta(false);
		MatrixStack p = c.matrixStack();
		// primeiro todos os contornos, depois todas as cores: juntos, o jogo os embaralha por distância
		for (int vez = 0; vez < 2; vez++) {
		for (Um u : LISTA) {
			float t = u.idade + delta, k = t / DURA, sobe = 1 - (1 - k) * (1 - k);
			Vec3d q = u.pos.add(u.vx * t, sobe * 0.9, u.vz * t).subtract(cam);
			boolean forte = u.tipo == Numeros.CRITICO || u.tipo == Numeros.CONTRA;
			// longe, o número não encolhe tanto
			float z = 0.029f * (float) Math.max(1, Math.sqrt(q.length() / 7)) * (forte ? 1.45f : u.tipo == Numeros.ALIADO ? 0.8f : 1.05f) * (t < 4 ? 0.6f + t * 0.16f : 1.24f - Math.min(0.24f, (t - 4) * 0.08f));
			int a = (int) (255 * MathHelper.clamp((1 - k) * 3, 0, 1));
			if (a < 12) continue;
			Text s = Text.literal(texto(u.valor) + (forte ? "!" : ""));
			p.push();
			p.translate(q.x, q.y, q.z);
			p.multiply(c.camera().getRotation());
			p.scale(z, -z, z);
			float x = -f.getWidth(s) / 2f;
			int sombra = a << 24;
			var m = p.peek().getPositionMatrix();
			if (vez == 0) for (int i = 0; i < 4; i++) f.draw(s, x + (i == 0 ? -1 : i == 1 ? 1 : 0), i == 2 ? -1 : i == 3 ? 1 : 0, sombra, false, m, c.consumers(), TextRenderer.TextLayerType.SEE_THROUGH, 0, 15728880);
			else f.draw(s, x, 0, a << 24 | COR[u.tipo], false, p.peek().getPositionMatrix(), c.consumers(), TextRenderer.TextLayerType.SEE_THROUGH, 0, 15728880);
			p.pop();
		}
		if (c.consumers() instanceof net.minecraft.client.render.VertexConsumerProvider.Immediate i) i.draw();
		}
	}

	/** Conta de golpes à direita da mira, a partir do terceiro. */
	static void conta(DrawContext c, int w, int h) {
		if (golpes < 3 || Estado.ficha.semGolpes) return;
		float some = MathHelper.clamp((PAUSA - calado) / 12f, 0, 1);
		if (some < 0.06f) return;
		int cor = golpes >= 50 ? 0xFFFF5A4A : golpes >= 25 ? 0xFFFFB03A : golpes >= 10 ? 0xFFFFE27A : 0xFFFFFFFF;
		Desenho d = new Desenho(c);
		float x = w - 14, y = h / 2f - 26;
		d.direita(Text.literal(String.valueOf(golpes)), x, y - salto * 3, 2 + salto * 0.5f, Desenho.alfa(cor, some));
		d.direita(Text.translatable("swordmasters.golpes"), x, y + 19, 0.8f, Desenho.alfa(0xFFE8E0D0, some));
		d.direita(Text.translatable("swordmasters.golpes.dano", texto(soma)), x, y + 28, 0.7f, Desenho.alfa(0xFFB8AE98, some));
		d.caixa(x - 44, y + 37, 44 * (1 - (float) calado / PAUSA), 1, 0, Desenho.alfa(cor, some));
	}
}
