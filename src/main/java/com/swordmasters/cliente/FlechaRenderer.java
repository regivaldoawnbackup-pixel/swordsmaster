package com.swordmasters.cliente;

import com.swordmasters.Elemento;
import com.swordmasters.SwordMasters;
import com.swordmasters.classe.FlechaElemental;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.ProjectileEntityRenderer;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;

final class FlechaRenderer extends ProjectileEntityRenderer<FlechaElemental> {
	FlechaRenderer(EntityRendererFactory.Context c) {
		super(c);
	}

	@Override
	public Identifier getTexture(FlechaElemental f) {
		Elemento e = f.elemento();
		return SwordMasters.id("textures/entity/flecha/" + (e == Elemento.TRINDADE ? "fogo" : e.id()) + ".png");
	}

	/** Brilha no escuro. */
	@Override
	protected int getBlockLight(FlechaElemental f, BlockPos q) {
		return 15;
	}
}
