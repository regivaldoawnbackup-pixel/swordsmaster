package com.swordmasters.cliente;

import com.google.gson.JsonParser;
import com.swordmasters.EspadaItem;
import com.swordmasters.SwordMasters;
import com.swordmasters.classe.ArcoItem;
import com.swordmasters.classe.Arsenal;
import com.swordmasters.classe.EscudoItem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/** Armas em 3D fora do inventário: na mão, no chão e na moldura. */
public final class Arma3D {
	private record Modelo(String malha, Identifier textura) {}

	/** Onde a corda do arco passa, em pixels, e a cor dela. */
	private record Corda(float x, float baixo, float cima, int cor) {}

	private static final Modelo NENHUM = new Modelo("", null);
	private static final Identifier BRANCO = Identifier.ofVanilla("textures/misc/white.png");
	private static final Map<Item, Modelo> MODELOS = new HashMap<>();
	private static final Map<String, Corda> CORDAS = new HashMap<>();

	/** Quem está segurando o item desenhado agora; null no chão ou em quadros. */
	public static LivingEntity quem;

	private Arma3D() {}

	private static Modelo modelo(Item i) {
		return MODELOS.computeIfAbsent(i, k -> {
			String n = Registries.ITEM.getId(k).getPath();
			if (k instanceof EspadaItem e) {
				// a fusão tem um modelo para cada par; a comum, um para cada nível
				if (n.matches("espada_[a-z]+_[1-5]_[a-z]+")) n = "f_" + e.tipo.id() + "_" + (n.endsWith("trindade") ? "fogo" : e.par.id());
				else n = e.tipo.id() + "_" + (e.nivel + 1);
				return new Modelo("espada/" + n, SwordMasters.id("textures/arma/" + n + ".png"));
			}
			if (Registries.ITEM.getId(k).getNamespace().equals(SwordMasters.MOD_ID) && n.matches("(arco|escudo|cajado|adaga|martelo)_(?!guerra)[a-z]+(_2)?|(martelo_guerra|kunai_sombria|maca_sagrada|ceifa_rubra|vendaval)(_[234])?|livro_magia_[1-4]|(machado|picareta|pa|enxada)_[a-z]+"))
				return new Modelo("arma/" + n, SwordMasters.id("textures/arma/" + n + ".png"));
			if (k instanceof com.swordmasters.classe.ReliquiaItem) return new Modelo("arma/" + n, SwordMasters.id("textures/arma/" + n + ".png"));
			if (n.matches("orbe_laminas(_[234])?")) {
				n = "orbe_" + (n.length() > 12 ? n.substring(13) : "1");
				return new Modelo("arma/" + n, SwordMasters.id("textures/arma/" + n + ".png"));
			}
			return NENHUM;
		});
	}

	private static Corda corda(String nome) {
		if (CORDAS.isEmpty()) {
			try (var r = MinecraftClient.getInstance().getResourceManager().openAsReader(SwordMasters.id("cordas.json"))) {
				JsonParser.parseReader(r).getAsJsonObject().entrySet().forEach(e -> {
					var a = e.getValue().getAsJsonArray();
					CORDAS.put(e.getKey(), new Corda(a.get(0).getAsFloat(), a.get(1).getAsFloat(), a.get(2).getAsFloat(), Integer.parseInt(a.get(3).getAsString().substring(1), 16) | 0xFF000000));
				});
			} catch (IOException e) {
				System.err.println("SwordMasters: cordas.json ausente");
			}
			CORDAS.putIfAbsent("", new Corda(4, -8, 8, -1));
		}
		return CORDAS.getOrDefault(nome, CORDAS.get(""));
	}

	private static void por(MatrixStack p, boolean esquerda, float x, float y, float z, float rx, float ry, float rz, float t) {
		float l = esquerda ? -1 : 1;
		p.translate(l * x / 16, y / 16, z / 16);
		Malha.girar(p, rx, l * ry, l * rz);
		p.scale(t, t, t);
	}

	private static void malha(Modelo m, ItemStack s, MatrixStack p, VertexConsumerProvider vcp, int luz, int sobre) {
		VertexConsumer v = ItemRenderer.getDirectItemGlintConsumer(vcp, RenderLayer.getEntityCutoutNoCull(m.textura), true, s.hasGlint());
		for (Malha.Osso o : Malha.de(m.malha).ossos) Malha.desenhar(o, p.peek(), v, luz, sobre, -1);
	}

	/** Na mão de alguém: o veio pulsa e o aço reflete a luz conforme a lâmina gira. */
	private static void acesa(Modelo m, ItemStack s, MatrixStack p, VertexConsumerProvider vcp, int luz, int sobre, boolean esquerda, boolean dentro) {
		float bate = quem.handSwinging ? MathHelper.sin(quem.getHandSwingProgress(MinecraftClient.getInstance().getRenderTickCounter().getTickDelta(true)) * MathHelper.PI) : 0;
		Malha a = Malha.de(m.malha);
		VertexConsumer v = ItemRenderer.getDirectItemGlintConsumer(vcp, RenderLayer.getEntityCutoutNoCull(m.textura), true, s.hasGlint());
		for (Malha.Osso o : a.ossos) Malha.viva(o, p.peek(), v, luz, sobre, bate);
		if (p.peek().getPositionMatrix().getTranslation(new org.joml.Vector3f()).lengthSquared() > 24 * 24) return;
		// no escuro quase não há o que refletir
		float claro = Math.max(net.minecraft.client.render.LightmapTextureManager.getBlockLightCoordinates(luz), net.minecraft.client.render.LightmapTextureManager.getSkyLightCoordinates(luz)) / 15f;
		VertexConsumer r = vcp.getBuffer(RenderLayer.getEyes(BRANCO));
		for (Malha.Osso o : a.ossos) Malha.reflexo(o, p.peek(), r, o.alto() * 0.34f, (0.22f + 0.55f * claro) * (1 + 0.6f * bate), 0xFFFAF0);
		if (!Pegada.segura(s.getItem()) || a.ossos.length == 0 || !(quem instanceof net.minecraft.client.network.AbstractClientPlayerEntity e) || !Rastro.deixa(e, s.getItem())) return;
		boolean corta = esquerda ? e.handSwinging && e.preferredHand == net.minecraft.util.Hand.OFF_HAND : dentro ? Pegada.cortando(e) : Postura.golpeando(e, MinecraftClient.getInstance().getRenderTickCounter().getTickDelta(true)) > 0.12f;
		CorpoMonstro.Rastro unico = CorpoMonstro.rastro(s.getItem());
		int cor = unico != null ? unico.cor() : Auras.claro(Fisica.elemento(s.getItem())), beira = unico != null ? unico.outra() : 0xFFFFFF;
		Rastro.desenhar(p, vcp, e, esquerda, dentro, a.ossos[0], Pegada.batedor(s.getItem()) || Postura.haste(s.getItem()) || Postura.foice(s.getItem()) ? 0.62f : 0.34f, corta, unico != null ? null : Fisica.elemento(s.getItem()), cor, beira);
	}

	/** As mesmas posições do escudo do jogo, com o modelo de cada elemento. */
	private static void escudo(Modelo m, ItemStack s, ModelTransformationMode modo, boolean l, MatrixStack p, VertexConsumerProvider vcp, int luz, int sobre) {
		boolean d = quem != null && Arsenal.defendendo(quem);
		if (modo.isFirstPerson() && quem != null && (quem.getActiveItem().getItem() instanceof ArcoItem || quem.getActiveItem().getItem() instanceof com.swordmasters.classe.MagicoItem b && b.arco())) return; // sai da frente da mira
		p.push();
		switch (modo) {
			case FIRST_PERSON_RIGHT_HAND, FIRST_PERSON_LEFT_HAND -> {
				if (d) por(p, l, l ? 1 : -11, -2.5f, -11, 0, 180, -5, 0.9f);
				else por(p, l, l ? 7 : -7, l ? -2.5f : -1, -10, 0, 180, 5, 0.85f);
			}
			case THIRD_PERSON_RIGHT_HAND, THIRD_PERSON_LEFT_HAND -> {
				if (d) por(p, l, l ? 13.51f : 3.51f, l ? 3 : 11, l ? 5 : -2, 45, 135, 0, 1);
				else por(p, l, 10, 6, l ? 12 : -4, 0, 90, 0, 1);
			}
			case GROUND -> por(p, false, 0, 4, 0, 0, 0, 0, 0.4f);
			default -> por(p, false, 0, 0, -1, 0, 180, 0, 0.7f);
		}
		if (modo == ModelTransformationMode.GROUND || modo == ModelTransformationMode.FIXED || modo == ModelTransformationMode.HEAD) p.translate(0, 0, 0);
		else p.translate(-0.5f, -0.5f, -0.5f);
		p.translate(0, 0, 1.2f / 16);
		malha(m, s, p, vcp, luz, sobre);
		p.pop();
	}

	private static void tira(MatrixStack.Entry e, VertexConsumer v, float x1, float y1, float x2, float y2, float g, int cor, int luz, int sobre) {
		float dx = x2 - x1, dy = y2 - y1, t = (float) Math.hypot(dx, dy);
		if (t < 0.01f) return;
		float nx = -dy / t * g, ny = dx / t * g;
		float[][] c = {{x1 + nx, y1 + ny}, {x1 - nx, y1 - ny}, {x2 - nx, y2 - ny}, {x2 + nx, y2 + ny}};
		for (int z = -1; z <= 1; z += 2)
			for (float[] q : c) v.vertex(e, q[0] / 16, q[1] / 16, z * g / 16).color(cor).texture(0.5f, 0.5f).overlay(sobre).light(luz).normal(e, 0, 0, z);
		int escura = 0xFF000000 | (cor >> 1 & 0x7F7F7F);
		for (int k = 0; k < 4; k += 2) {
			float[] a = c[k], b = c[(k + 3) % 4];
			float n = k == 0 ? 1 : -1;
			for (float[] q : new float[][]{{a[0], a[1], -g}, {b[0], b[1], -g}, {b[0], b[1], g}, {a[0], a[1], g}})
				v.vertex(e, q[0] / 16, q[1] / 16, q[2] / 16).color(escura).texture(0.5f, 0.5f).overlay(sobre).light(luz).normal(e, nx / g * n, ny / g * n, 0);
		}
	}

	/** O arco do jogo, com corda que estica e a flecha encaixada. */
	private static void arco(Modelo m, ItemStack s, ModelTransformationMode modo, boolean l, MatrixStack p, VertexConsumerProvider vcp, int luz, int sobre) {
		p.push();
		switch (modo) {
			case FIRST_PERSON_RIGHT_HAND, FIRST_PERSON_LEFT_HAND -> por(p, l, -0.6f, 3, 0, 0, -90, 25, 0.62f);
			case THIRD_PERSON_RIGHT_HAND, THIRD_PERSON_LEFT_HAND -> por(p, l, -1, -2, 2.5f, -80, 260, -40, 0.9f);
			case GROUND -> por(p, false, 0, 4, 0, 0, 0, 0, 0.6f);
			case FIXED -> por(p, false, 0, 0, 0, 0, 180, 0, 1);
			default -> { }
		}
		p.multiply(net.minecraft.util.math.RotationAxis.POSITIVE_Z.rotationDegrees(-45));
		malha(m, s, p, vcp, luz, sobre);
		float puxa = 0;
		if (quem != null && quem.isUsingItem() && quem.getActiveItem() == s) puxa = net.minecraft.item.BowItem.getPullProgress(com.swordmasters.classe.Porte.puxar(quem, s.getMaxUseTime(quem) - quem.getItemUseTimeLeft()));
		Corda c = corda(m.malha.substring(5));
		float meio = (c.baixo + c.cima) / 2, x = c.x + puxa * 6.5f;
		VertexConsumer v = vcp.getBuffer(RenderLayer.getEntityCutoutNoCull(BRANCO));
		MatrixStack.Entry e = p.peek();
		tira(e, v, c.x, c.baixo, x, meio, 0.1f, c.cor, luz, sobre);
		tira(e, v, x, meio, c.x, c.cima, 0.1f, c.cor, luz, sobre);
		if (puxa > 0) {
			tira(e, v, x, meio, x - 14, meio, 0.24f, 0xFF8A5A33, luz, sobre);
			tira(e, v, x - 14, meio, x - 15.6f, meio, 0.6f, 0xFFD8DEE6, luz, sobre);
			tira(e, v, x - 0.4f, meio, x - 2.2f, meio, 0.3f, 0xFFF0F0F0, luz, sobre);
		}
		p.pop();
	}

	/** A bainha usa o mesmo desenho da espada: basta desenhar as duas no mesmo lugar. */
	private static void bainha(Modelo m, ItemStack s, MatrixStack p, VertexConsumerProvider vcp, int luz) {
		String n = m.malha.substring(m.malha.indexOf('/') + 1);
		malha(new Modelo("bainha/" + n, SwordMasters.id("textures/bainha/" + n + ".png")), ItemStack.EMPTY, p, vcp, luz, net.minecraft.client.render.OverlayTexture.DEFAULT_UV);
	}

	/** Na cintura do jogador, com a boca da bainha na origem. */
	static void naCintura(ItemStack s, boolean comEspada, MatrixStack p, VertexConsumerProvider vcp, int luz) {
		Modelo m = modelo(s.getItem());
		if (m == NENHUM) return;
		p.push();
		p.scale(1.2f, 1.2f, 1.2f);
		float g = 7.3f / MathHelper.SQUARE_ROOT_OF_TWO / 16;
		p.translate(-g, -g, -0.5f);
		if (comEspada) malha(m, s, p, vcp, luz, net.minecraft.client.render.OverlayTexture.DEFAULT_UV);
		bainha(m, s, p, vcp, luz);
		p.pop();
	}

	/** Só o modelo, sem a posição da mão. */
	static Malha malhaDe(Item i) {
		Modelo m = modelo(i);
		return m == NENHUM ? null : Malha.de(m.malha);
	}

	static void solta(ItemStack s, MatrixStack p, VertexConsumerProvider vcp, int luz, int sobre) {
		Modelo m = modelo(s.getItem());
		if (m != NENHUM) malha(m, s, p, vcp, luz, sobre);
	}

	/** O orbe não encosta na mão: flutua logo acima dela, girando devagar. */
	private static void orbe(Modelo m, ItemStack s, ModelTransformationMode modo, boolean l, MatrixStack p, VertexConsumerProvider vcp, int luz, int sobre) {
		float t = (System.currentTimeMillis() % 360000) / 1000f, sobe = (float) Math.sin(t * 2) * 0.5f;
		p.push();
		switch (modo) {
			case FIRST_PERSON_RIGHT_HAND, FIRST_PERSON_LEFT_HAND -> por(p, l, 0, 5 + sobe * 0.6f, -1, 0, 0, 0, 0.6f);
			case THIRD_PERSON_RIGHT_HAND, THIRD_PERSON_LEFT_HAND -> por(p, l, 0, 3, -6 - sobe, 0, 0, 0, 0.85f);
			case GROUND -> por(p, false, 0, 5, 0, 0, 0, 0, 0.7f);
			case HEAD -> por(p, false, 0, 14, 0, 0, 0, 0, 1);
			default -> { }
		}
		p.multiply(net.minecraft.util.math.RotationAxis.POSITIVE_Y.rotationDegrees(t * 40));
		malha(m, s, p, vcp, net.minecraft.client.render.LightmapTextureManager.MAX_LIGHT_COORDINATE, sobre);
		p.pop();
	}

	/** Devolve true se desenhou no lugar do jogo. */
	public static boolean desenhar(ItemStack s, ModelTransformationMode modo, boolean esquerda, MatrixStack p, VertexConsumerProvider vcp, int luz, int sobre) {
		if (modo == ModelTransformationMode.GUI || s.isEmpty()) return false;
		if (Luvas.eh(s.getItem())) return Luvas.desenhar(s, modo, esquerda, p, vcp, luz, sobre);
		Modelo m = modelo(s.getItem());
		if (m == NENHUM) return false;
		if (s.getItem() instanceof EscudoItem) {
			escudo(m, s, modo, esquerda, p, vcp, luz, sobre);
			return true;
		}
		if (s.getItem() instanceof ArcoItem || s.getItem() instanceof com.swordmasters.classe.MagicoItem x && x.arco()) {
			arco(m, s, modo, esquerda, p, vcp, luz, sobre);
			return true;
		}
		if (m.malha.startsWith("arma/orbe_")) {
			orbe(m, s, modo, esquerda, p, vcp, luz, sobre);
			return true;
		}
		p.push();
		float l = esquerda ? -1 : 1;
		// o tridente erguido para o arremesso aponta para a frente (o modelo é feito na diagonal: 45 graus a mais)
		boolean mira = quem != null && s.getItem() instanceof EspadaItem e && e.tridente() && quem.isUsingItem() && quem.getActiveItem() == s;
		boolean segura = modo.isFirstPerson() || modo == ModelTransformationMode.THIRD_PERSON_RIGHT_HAND || modo == ModelTransformationMode.THIRD_PERSON_LEFT_HAND, viva = segura && quem != null && Fisica.espada(s.getItem()) && Fisica.noMundo(p);
		if (segura && !modo.isFirstPerson() && quem != null && Postura.naBainha(quem, s.getItem())) { // está na cintura
			p.pop();
			return true;
		}
		boolean pega = segura && !mira && Pegada.segura(s.getItem());
		if (viva && !mira && !(pega && modo.isFirstPerson()) && !Postura.vale(quem, esquerda)) Fisica.balanca(p, quem, s, esquerda, modo.isFirstPerson());
		if (pega) {
			if (modo.isFirstPerson()) Pegada.primeira(p, vcp, quem, s, esquerda, luz);
			else Pegada.terceira(p, quem, s, esquerda);
		} else if (mira) switch (modo) {
			case FIRST_PERSON_RIGHT_HAND, FIRST_PERSON_LEFT_HAND -> {
				p.translate(l * -2f / 16, -2f / 16, 0);
				Malha.girar(p, 0, -90 * l, 70 * l);
				p.scale(0.8f, 0.8f, 0.8f);
			}
			case THIRD_PERSON_RIGHT_HAND, THIRD_PERSON_LEFT_HAND -> {
				p.translate(0, 2f / 16, 0);
				Malha.girar(p, 0, 90 * l, 225 * l);
				p.scale(1.2f, 1.2f, 1.2f);
			}
			default -> { }
		} else switch (modo) {
			case FIRST_PERSON_RIGHT_HAND, FIRST_PERSON_LEFT_HAND -> {
				p.translate(l * -1.6f / 16, 4.2f / 16, -1.2f / 16);
				Malha.girar(p, 0, -90 * l, 25 * l);
				p.scale(0.68f, 0.68f, 0.68f);
			}
			case THIRD_PERSON_RIGHT_HAND, THIRD_PERSON_LEFT_HAND -> {
				p.translate(0, 7.29f / 16, -0.08f / 16);
				Malha.girar(p, 0, -90 * l, 55 * l);
				p.scale(1.2f, 1.2f, 1.2f);
			}
			case GROUND -> {
				p.translate(0, 3f / 16, 0);
				p.scale(0.6f, 0.6f, 0.6f);
			}
			case HEAD -> {
				p.translate(0, 13f / 16, 7f / 16);
				Malha.girar(p, 0, 180, 0);
			}
			case FIXED -> Malha.girar(p, 0, 180, 0);
			default -> { }
		}
		if (!pega) p.translate(-0.5f, -0.5f, -0.5f);
		if (viva && Estado.ficha.efeitos < 2) acesa(m, s, p, vcp, luz, sobre, esquerda, modo.isFirstPerson());
		else malha(m, s, p, vcp, luz, sobre);
		if (modo.isFirstPerson() && Postura.naBainha(quem, s.getItem())) {
			bainha(m, s, p, vcp, luz);
			p.pop();
			return true;
		}
		if (viva) {
			Fisica.solta(p, quem, s, esquerda, modo.isFirstPerson(), Malha.de(m.malha));
			Fisica.cordao(p, vcp, quem, s, esquerda, modo.isFirstPerson(), luz);
		}
		p.pop();
		return true;
	}
}
