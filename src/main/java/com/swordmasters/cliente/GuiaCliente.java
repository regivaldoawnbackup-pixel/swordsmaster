package com.swordmasters.cliente;

import com.swordmasters.nivel.Ficha;
import com.swordmasters.nivel.Passos;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/** O cartão dos primeiros passos. Abre inteiro quando muda e depois encolhe para uma linha, para não atrapalhar. */
final class GuiaCliente {
	private static final int CLARO = 0xFFFFFFFF, CINZA = 0xFFC8C8C8, OURO = 0xFFFFD75A, VERDE = 0xFF7BE06A;
	private static final float L = 166;
	private static final String[] RECEITA = {"swordmasters:gema_terra", "minecraft:coal", "swordmasters:gema_terra", "swordmasters:gema_terra", "minecraft:coal", "swordmasters:gema_terra", "", "swordmasters:graveto_divino", ""}, GRAVETO = {"", "minecraft:gold_ingot", "", "", "minecraft:iron_ingot", "", "", "minecraft:gold_ingot", ""};
	/** Quanto tempo fica aberto e quanto dura o "Feito!", em milissegundos. */
	private static final long ABERTO = Long.getLong("swordmasters.guia", 45_000), FEITO = 1_600;
	private static int passo = -1, tinha;
	private static long mudou;
	private static float altura = 60;

	private GuiaCliente() {}

	static void esquecer() {
		passo = capitulo = -1;
	}

	private static float desce = 4;

	/** Com a interface grande, o cartão desce para não ficar em cima da barra de vida do chefe. */
	private static float topo(DrawContext c) {
		int n = ((com.swordmasters.mixin.cliente.BarrasAccessor) MinecraftClient.getInstance().inGameHud.getBossBarHud()).swordmasters$barras().size();
		float alvo = n == 0 || c.getScaledWindowWidth() / 2f - 96 > 4 + L ? 4 : 6 + Math.min(19 * n, c.getScaledWindowHeight() / 3);
		desce += (alvo - desce) * 0.25f;
		if (Math.abs(alvo - desce) < 0.6f) desce = alvo;
		return desce;
	}

	private static ItemStack item(String id) {
		return id.isEmpty() ? ItemStack.EMPTY : new ItemStack(Registries.ITEM.get(Identifier.of(id)));
	}

	private static Text como(Ficha f, PlayerEntity p, String id) {
		String k = "swordmasters.passo." + id + ".como";
		return switch (id) {
			case "poder" -> Text.translatable(k, MinecraftClient.getInstance().options.useKey.getBoundKeyLocalizedText(), SwordMastersCliente.nome(SwordMastersCliente.PODER));
			case "ponto", "classe" -> Text.translatable(k, SwordMastersCliente.nome(SwordMastersCliente.PAINEL));
			case "habilidade" -> Text.translatable(k, SwordMastersCliente.nome(SwordMastersCliente.HABILIDADE));
			case "chefe" -> Text.translatable(k, com.swordmasters.classe.Classes.PROVA);
			default -> Text.translatable(k);
		};
	}

	private static int capitulo = -1;
	private static long virou;
	private static float alta = 19;

	/** Depois dos primeiros passos, o cartão acompanha a campanha: abre quando ela anda e encolhe para uma linha. */
	private static void historia(DrawContext c, PlayerEntity p, Ficha f, long agora) {
		var k = com.swordmasters.mundo.Historia.atual(f);
		if (k == null || f.histEtapa == 0 && f.nivel < k.nivel()) return;
		int marca = f.historia * 4 + f.histEtapa;
		if (capitulo != marca) {
			capitulo = marca;
			virou = agora;
		}
		long t = agora - virou;
		boolean aberto = t < ABERTO / 2;
		int n = com.swordmasters.mundo.Historia.feito(f), cor = f.histEtapa == 2 ? VERDE : OURO;
		Text como = f.histEtapa == 1 ? com.swordmasters.mundo.Historia.tr(k.id() + ".como") : com.swordmasters.mundo.Historia.tr(f.histEtapa == 2 ? "fale" : "abra");
		boolean conta = k.meta() > 1 && f.histEtapa == 1;
		float alvo = aberto ? 31 + Desenho.altura(como, L - 34, 0.75f) + (conta ? 9 : 0) : 19;
		alta += (alvo - alta) * 0.25f;
		if (Math.abs(alvo - alta) < 0.6f) alta = alvo;
		float entra = 1 - (float) Math.pow(1 - Math.min(1, t / 260f), 2), x0 = 4 - (L + 10) * (1 - entra), y0 = topo(c);
		Desenho d = new Desenho(c);
		ItemStack s = item(k.icone());
		Text titulo = com.swordmasters.mundo.Historia.tr(k.id());
		c.getMatrices().push();
		c.getMatrices().translate(0, 0, 30);
		d.caixa(x0, y0, L, alta, 2, 0xD0181420);
		d.relevo(x0 + 1, y0 + 1, L - 2, alta - 2, 0x40FFFFFF, 0x60000000);
		c.fill(Math.round(x0), Math.round(y0) + 1, Math.round(x0) + 2, Math.round(y0 + alta) - 1, cor);
		Text conto = Text.literal(conta ? n + "/" + k.meta() : (f.historia + 1) + "/" + com.swordmasters.mundo.Historia.CAPS.size());
		if (!aberto) {
			d.item(s, x0 + 5, y0 + 3.5f, 12);
			d.texto(titulo, x0 + 21, y0 + 6, 0.85f, CLARO);
			d.direita(conto, x0 + L - 6, y0 + 6, 0.85f, conta ? VERDE : CINZA);
			c.getMatrices().pop();
			return;
		}
		c.enableScissor(0, 0, Math.round(x0 + L), Math.round(y0 + alta));
		d.slot(x0 + 6, y0 + 8, 20);
		d.item(s, x0 + 8, y0 + 10, 16);
		d.texto(com.swordmasters.mundo.Historia.tr("cartao"), x0 + 31, y0 + 6, 0.65f, cor);
		d.direita(Text.literal((f.historia + 1) + "/" + com.swordmasters.mundo.Historia.CAPS.size()), x0 + L - 6, y0 + 6, 0.65f, CINZA);
		d.texto(titulo, x0 + 31, y0 + 14, 1, CLARO);
		float y = y0 + 26;
		y += d.paragrafo(como, x0 + 31, y, L - 34, 0.75f, CINZA) + 1;
		if (conta) {
			d.barra(x0 + 31, y, L - 66, 5, (float) n / k.meta(), 0xFFB6F59A, 0xFF4FB53A);
			d.direita(conto, x0 + L - 6, y - 0.5f, 0.75f, VERDE);
		}
		c.disableScissor();
		c.getMatrices().pop();
	}

	static void desenhar(DrawContext c, PlayerEntity p) {
		var mc = MinecraftClient.getInstance();
		Ficha f = Estado.ficha;
		if (f.semGuia || p.getWorld().getRegistryKey() == com.swordmasters.mundo.Masmorra.MUNDO || mc.getDebugHud().shouldShowDebugHud() || mc.interactionManager == null || !mc.interactionManager.hasStatusBars()) return;
		long agora = Estado.agora();
		if (passo != f.passo) {
			boolean avancou = passo >= 0 && f.passo == passo + 1;
			tinha = avancou ? passo : -1;
			passo = f.passo;
			mudou = agora;
		}
		long t = agora - mudou;
		boolean feito = tinha >= 0 && t < FEITO;
		if (!feito && passo >= Passos.TODOS.size()) {
			historia(c, p, f, agora);
			return;
		}
		Passos.Passo x = Passos.TODOS.get(feito ? tinha : passo);
		int n = feito ? x.meta() : Passos.feito(p, f, x);
		if (!feito && tinha >= 0) t -= FEITO;
		// entra pela esquerda, sai do mesmo jeito
		float entra = feito ? t > FEITO - 250 ? (FEITO - t) / 250f : 1 : Math.min(1, t / 260f);
		entra = 1 - (1 - entra) * (1 - entra);
		boolean monta = x.id().equals("espada") || x.id().equals("graveto"), aberto = feito || t < ABERTO || monta && mc.currentScreen != null;
		Text titulo = Text.translatable("swordmasters.passo." + x.id()), como = como(f, p, x.id());
		boolean receita = monta && aberto && !feito;
		float alvo = !aberto ? 19 : 31 + Desenho.altura(como, L - 34, 0.75f) + (x.meta() > 1 && !feito ? 9 : 0) + (receita ? 42 : 0) + (x.id().equals("pedra") && !feito ? 9 : 0);
		altura += (alvo - altura) * 0.25f;
		if (Math.abs(alvo - altura) < 0.6f) altura = alvo;
		float x0 = 4 - (L + 10) * (1 - entra), y0 = topo(c);
		int cor = feito ? VERDE : OURO;
		Desenho d = new Desenho(c);
		c.getMatrices().push();
		c.getMatrices().translate(0, 0, 30);
		d.caixa(x0, y0, L, altura, 2, 0xD0181420);
		d.relevo(x0 + 1, y0 + 1, L - 2, altura - 2, 0x40FFFFFF, 0x60000000);
		c.fill(Math.round(x0), Math.round(y0) + 1, Math.round(x0) + 2, Math.round(y0 + altura) - 1, cor);
		if (!aberto) {
			d.item(item(x.icone()), x0 + 5, y0 + 3.5f, 12);
			d.texto(titulo, x0 + 21, y0 + 6, 0.85f, CLARO);
			d.direita(Text.literal(x.meta() > 1 ? n + "/" + x.meta() : (passo + 1) + "/" + Passos.TODOS.size()), x0 + L - 6, y0 + 6, 0.85f, x.meta() > 1 ? VERDE : CINZA);
			c.getMatrices().pop();
			return;
		}
		c.enableScissor(0, 0, Math.round(x0 + L), Math.round(y0 + altura));
		d.slot(x0 + 6, y0 + 8, 20);
		d.item(item(x.icone()), x0 + 8, y0 + 10, 16);
		d.texto(feito ? Text.translatable("swordmasters.passo.feito") : Text.translatable("swordmasters.passo.topo"), x0 + 31, y0 + 6, 0.65f, cor);
		d.direita(Text.literal((feito ? tinha + 1 : passo + 1) + "/" + Passos.TODOS.size()), x0 + L - 6, y0 + 6, 0.65f, CINZA);
		d.texto(titulo, x0 + 31, y0 + 14, 1, CLARO);
		float y = y0 + 26;
		y += d.paragrafo(como, x0 + 31, y, L - 34, 0.75f, CINZA) + 1;
		if (!feito && x.id().equals("pedra")) {
			int camada = p.getBlockY();
			boolean bom = camada >= -20 && camada <= 56;
			d.texto(Text.translatable("swordmasters.passo.camada" + (bom ? ".boa" : camada > 56 ? ".alta" : ".baixa"), camada), x0 + 31, y, 0.75f, bom ? VERDE : 0xFFFF9A5A);
			y += 9;
		}
		if (receita) {
			for (int k = 0; k < 9; k++) {
				float a = x0 + 34 + k % 3 * 12.5f, b = y + 1 + k / 3 * 12.5f;
				d.slot(a, b, 12);
				String q = (x.id().equals("espada") ? RECEITA : GRAVETO)[k];
				if (!q.isEmpty()) d.item(item(q), a + 1.5f, b + 1.5f, 9);
			}
			d.texto(Text.literal("→"), x0 + 77, y + 14, 1.2f, CINZA);
			d.slot(x0 + 92, y + 9, 20);
			d.item(item(x.icone()), x0 + 94, y + 11, 16);
			y += 42;
		}
		if (!feito && x.meta() > 1) {
			d.barra(x0 + 31, y, L - 66, 5, (float) n / x.meta(), 0xFFB6F59A, 0xFF4FB53A);
			d.direita(Text.literal(n + "/" + x.meta()), x0 + L - 6, y - 0.5f, 0.75f, VERDE);
		}
		c.disableScissor();
		c.getMatrices().pop();
	}
}
