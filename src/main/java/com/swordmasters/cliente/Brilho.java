package com.swordmasters.cliente;

import com.swordmasters.SwordMasters;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.renderer.v1.RendererAccess;
import net.fabricmc.fabric.api.renderer.v1.material.RenderMaterial;
import net.fabricmc.fabric.api.renderer.v1.model.ForwardingBakedModel;
import net.fabricmc.fabric.api.renderer.v1.render.RenderContext;
import net.fabricmc.fabric.api.util.TriState;
import net.minecraft.block.BlockState;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.BlockRenderView;

import java.util.function.Supplier;

/** O miolo dos minérios e os cristais brilham no escuro: as faces marcadas com tintindex 7 ignoram a luz do lugar. */
final class Brilho extends ForwardingBakedModel {
	private static final int MARCA = 7;
	private static RenderMaterial aceso;

	private Brilho(BakedModel m) {
		wrapped = m;
	}

	static void registrar() {
		ModelLoadingPlugin.register(p -> p.modifyModelAfterBake().register((m, c) -> {
			var id = c.topLevelId();
			if (m == null || id == null || id.getVariant().equals("inventory") || !id.id().getNamespace().equals(SwordMasters.MOD_ID)) return m;
			String n = id.id().getPath();
			return n.startsWith("minerio_") || n.startsWith("cristal_") && com.swordmasters.mundo.Minerios.CRISTAIS.containsKey(n.substring(8)) ? new Brilho(m) : m;
		}));
	}

	@Override
	public boolean isVanillaAdapter() {
		return false;
	}

	@Override
	public void emitBlockQuads(BlockRenderView v, BlockState s, BlockPos p, Supplier<Random> r, RenderContext c) {
		if (aceso == null && RendererAccess.INSTANCE.getRenderer() != null)
			aceso = RendererAccess.INSTANCE.getRenderer().materialFinder().emissive(true).ambientOcclusion(TriState.FALSE).find();
		c.pushTransform(q -> {
			if (q.colorIndex() == MARCA) {
				q.colorIndex(-1);
				if (aceso != null) q.material(aceso);
			}
			return true;
		});
		super.emitBlockQuads(v, s, p, r, c);
		c.popTransform();
	}
}
