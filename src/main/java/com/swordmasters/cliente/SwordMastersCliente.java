package com.swordmasters.cliente;

import com.swordmasters.fusao.Fusao;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.gui.screen.ingame.HandledScreens;

public class SwordMastersCliente implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		HandledScreens.register(Fusao.TELA, FusaoScreen::new);
	}
}
