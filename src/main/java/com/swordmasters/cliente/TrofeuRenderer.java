package com.swordmasters.cliente;

import com.swordmasters.SwordMasters;
import com.swordmasters.monstro.Monstros;
import com.swordmasters.mundo.TrofeuBlock;
import net.fabricmc.fabric.api.client.rendering.v1.BuiltinItemRendererRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;

/** Desenha o próprio modelo do chefe, em miniatura e parado, em cima da base. */
class TrofeuRenderer implements BlockEntityRenderer<TrofeuBlock.Estatua>, BuiltinItemRendererRegistry.DynamicItemRenderer {
	/** Altura da estátua em blocos, já contando chifres e armas que passam da caixa do chefe. */
	private static final float ALTO = 0.88f;

	@Override
	public void render(TrofeuBlock.Estatua e, float delta, MatrixStack p, VertexConsumerProvider v, int luz, int sobre) {
		if (e.getCachedState().getBlock() instanceof TrofeuBlock b) estatua(b, p, v, luz, e.getCachedState().get(TrofeuBlock.GIRO) * 22.5f);
	}

	@Override
	public void render(ItemStack s, ModelTransformationMode modo, MatrixStack p, VertexConsumerProvider v, int luz, int sobre) {
		if (!(s.getItem() instanceof BlockItem i && i.getBlock() instanceof TrofeuBlock b)) return;
		MinecraftClient.getInstance().getBlockRenderManager().renderBlockAsEntity(b.getDefaultState(), p, v, luz, sobre);
		estatua(b, p, v, luz, 180);
	}

	private static void estatua(TrofeuBlock b, MatrixStack p, VertexConsumerProvider v, int luz, float giro) {
		var especie = Monstros.ESPECIES.get(b.chefe);
		Malha m = Malha.de("monstro/" + b.chefe);
		m.parar();
		Animacao.Cena cena = new Animacao.Cena();
		cena.tempo = 1;
		for (String n : especie.animacoes()) Animacao.aplicar(n, m, cena);
		float t = ALTO / Math.max(especie.altura(), especie.largura() * 1.6f) * especie.escala();
		p.push();
		p.translate(0.5, 0.315, 0.5);
		p.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180 - giro));
		p.scale(-t, -t, t);
		p.translate(0, -1.501f, 0);
		Identifier foto = SwordMasters.id("textures/entity/" + b.chefe + ".png"), aceso = SwordMasters.id("textures/entity/brilho/" + b.chefe + ".png");
		m.desenhar(p, v.getBuffer(RenderLayer.getEntityCutoutNoCull(foto)), luz, OverlayTexture.DEFAULT_UV, b.pesadelo ? 0xFFB27CFF : -1);
		if (MinecraftClient.getInstance().getResourceManager().getResource(aceso).isPresent())
			m.comoEm(Malha.de("brilho/" + b.chefe)).desenhar(p, v.getBuffer(RenderLayer.getEntityCutoutNoCull(aceso)), 15728880, OverlayTexture.DEFAULT_UV, b.pesadelo ? 0xFFE0B0FF : -1);
		p.pop();
	}
}
