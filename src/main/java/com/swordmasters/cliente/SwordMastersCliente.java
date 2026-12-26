package com.swordmasters.cliente;

import com.swordmasters.fusao.Fusao;
import com.swordmasters.nivel.Ficha;
import com.swordmasters.rede.Rede;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.gui.screen.ingame.HandledScreens;
import net.minecraft.client.option.KeyBinding;
import org.lwjgl.glfw.GLFW;

public class SwordMastersCliente implements ClientModInitializer {
	/** Aparece em Opções > Controles, onde o jogador escolhe outra tecla. */
	public static final KeyBinding PAINEL = new KeyBinding("key.swordmasters.painel", GLFW.GLFW_KEY_K, "key.categories.swordmasters");

	@Override
	public void onInitializeClient() {
		HandledScreens.register(Fusao.TELA, FusaoScreen::new);
		KeyBindingHelper.registerKeyBinding(PAINEL);
		ClientTickEvents.END_CLIENT_TICK.register(mc -> {
			while (PAINEL.wasPressed()) if (mc.player != null && mc.currentScreen == null) mc.setScreen(new PainelScreen());
		});
		HudRenderCallback.EVENT.register((c, t) -> Hud.desenhar(c));
		ClientPlayNetworking.registerGlobalReceiver(Rede.FichaPayload.ID, (a, x) -> x.client().execute(() -> Estado.ficha(Ficha.ler(a.dados()))));
		ClientPlayNetworking.registerGlobalReceiver(Rede.BarraPayload.ID, (a, x) -> x.client().execute(() -> Estado.barra(a)));
		ClientPlayConnectionEvents.DISCONNECT.register((rede, mc) -> mc.execute(Estado::limpar));
	}

	static void pedir(String acao, int alvo, int n) {
		if (ClientPlayNetworking.canSend(Rede.AcaoPayload.ID)) ClientPlayNetworking.send(new Rede.AcaoPayload(acao, alvo, n));
	}
}
