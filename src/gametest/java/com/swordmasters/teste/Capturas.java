package com.swordmasters.teste;

import com.swordmasters.SwordMasters;
import com.swordmasters.cliente.PainelScreen;
import com.swordmasters.nivel.Ficha;
import com.swordmasters.nivel.Hab;
import com.swordmasters.nivel.Niveis;
import com.swordmasters.rede.Rede;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.util.ScreenshotRecorder;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.resource.DataConfiguration;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.world.Difficulty;
import net.minecraft.world.GameMode;
import net.minecraft.world.GameRules;
import net.minecraft.world.gen.GeneratorOptions;
import net.minecraft.world.gen.WorldPresets;
import net.minecraft.world.level.LevelInfo;

import java.util.function.Consumer;

/** Abre um mundo, passa por todas as abas e guarda uma foto de cada. */
public class Capturas implements ClientModInitializer {
	private int t = -1;
	private boolean criou;

	private static void servidor(MinecraftClient mc, Consumer<ServerPlayerEntity> acao) {
		var s = mc.getServer();
		s.execute(() -> acao.accept(s.getPlayerManager().getPlayerList().get(0)));
	}

	private static void foto(MinecraftClient mc, String nome) {
		ScreenshotRecorder.saveScreenshot(mc.runDirectory, nome + ".png", mc.getFramebuffer(), x -> System.out.println("FOTO " + nome));
	}

	private static void aba(MinecraftClient mc, PainelScreen.Aba a, Hab h) {
		PainelScreen.irPara(a, h);
		mc.setScreen(new PainelScreen());
	}

	private static void exige(boolean ok, String o) {
		System.out.println((ok ? "CERTO " : "PAINEL_ERRO ") + o);
	}

	@Override
	public void onInitializeClient() {
		if (!Boolean.getBoolean("swordmasters.capturas")) return;
		ClientTickEvents.END_CLIENT_TICK.register(mc -> {
			if (!criou && mc.currentScreen instanceof TitleScreen && mc.getOverlay() == null) {
				criou = true;
				mc.options.pauseOnLostFocus = false;
				mc.getTutorialManager().setStep(net.minecraft.client.tutorial.TutorialStep.NONE);
				mc.createIntegratedServerLoader().createAndStart("capturas", new LevelInfo("capturas", GameMode.SURVIVAL, false, Difficulty.PEACEFUL, true, new GameRules(), DataConfiguration.SAFE_MODE),
						new GeneratorOptions(7, false, false), WorldPresets::createDemoOptions, mc.currentScreen);
			}
			if (mc.player == null || mc.world == null || mc.getServer() == null) return;
			t++;
			mc.getToastManager().clear();
			mc.inGameHud.getChatHud().clear(false);
			if (t == 40) servidor(mc, p -> {
				p.setStackInHand(net.minecraft.util.Hand.MAIN_HAND, new ItemStack(Registries.ITEM.get(SwordMasters.id("espada_fogo_5"))));
				Ficha f = Niveis.de(p);
				f.nivel = 20;
				f.xp = 156;
				f.melhorar(Hab.FORCA, 6);
				f.melhorar(Hab.CRITICO, 2);
				f.melhorar(Hab.MANA, 4);
				f.melhorar(Hab.REGEN, 1);
				f.melhorar(Hab.VIDA, 3);
				f.melhorar(Hab.AGIL, 2);
				Niveis.aplicarCorpo(p);
				Niveis.salvar(p);
				p.setHealth(23);
				com.swordmasters.Mana.somar(p, -70);
			});
			if (t == 60) mc.options.useKey.setPressed(true);
			if (t == 62) mc.options.useKey.setPressed(false);
			if (t == 90) servidor(mc, p -> Niveis.darXp(p, 15));
			if (t == 100) foto(mc, "1-tela");
			if (t == 104) aba(mc, PainelScreen.Aba.STATUS, null);
			if (t == 140) foto(mc, "2-status");
			if (t == 142) aba(mc, PainelScreen.Aba.HABILIDADES, Hab.FORCA);
			if (t == 150) ClientPlayNetworking.send(new Rede.AcaoPayload("melhorar", Hab.FORCA.ordinal(), 2));
			if (t == 152) ClientPlayNetworking.send(new Rede.AcaoPayload("melhorar", Hab.FORCA.ordinal(), 9));
			if (t == 180) {
				servidor(mc, p -> {
					exige(Niveis.hab(p, Hab.FORCA) == 8, "comprar habilidade: " + Niveis.hab(p, Hab.FORCA));
					exige(p.getMaxHealth() == 32, "corações extras: " + p.getMaxHealth());
				});
				foto(mc, "3-habilidades");
			}
			if (t == 182) aba(mc, PainelScreen.Aba.MISSOES, null);
			if (t == 215) foto(mc, "4-missoes");
			if (t == 217) aba(mc, PainelScreen.Aba.GUIA, null);
			if (t == 250) foto(mc, "5-guia");
			if (t == 252) aba(mc, PainelScreen.Aba.OPCOES, null);
			if (t == 285) foto(mc, "6-opcoes");
			if (t == 287) aba(mc, PainelScreen.Aba.BREVE, null);
			if (t == 320) foto(mc, "7-breve");
			if (t == 340) mc.scheduleStop();
		});
	}
}
