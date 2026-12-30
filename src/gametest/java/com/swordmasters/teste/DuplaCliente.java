package com.swordmasters.teste;

import net.minecraft.util.math.Vec3d;
import com.swordmasters.rede.Rede;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.ScreenshotRecorder;
import net.minecraft.command.argument.EntityAnchorArgumentType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.Hand;

/** Cada um dos dois jogos: obedece às ordens que o servidor manda pela conversa. */
public class DuplaCliente implements ClientModInitializer {
	private boolean ataca;
	private int t;
	private String olha = "";

	@Override
	public void onInitializeClient() {
		String quem = System.getProperty("swordmasters.dupla", "");
		if (!quem.equals("ana") && !quem.equals("bento")) return;
		ClientReceiveMessageEvents.ALLOW_GAME.register((m, barra) -> {
			String s = m.getString();
			if (!s.startsWith("DUPLA ")) return true;
			MinecraftClient mc = MinecraftClient.getInstance();
			mc.execute(() -> {
				try {
					fazer(mc, quem, s.substring(6).split(" "));
				} catch (Throwable e) {
					System.out.println("DUPLA ERRADO no jogo de " + quem + ": " + s + " " + e);
				}
			});
			return false;
		});
		ClientTickEvents.END_CLIENT_TICK.register(mc -> {
			t++;
			if (mc.player == null || mc.world == null) return;
			Entity alvo = achar(mc, ataca ? "outro" : olha);
			if (alvo != null) mc.player.lookAt(EntityAnchorArgumentType.EntityAnchor.EYES, alvo.getBoundingBox().getCenter());
			if (ataca && alvo != null && t % 14 == 0 && mc.interactionManager != null) {
				mc.interactionManager.attackEntity(mc.player, alvo);
				mc.player.swingHand(Hand.MAIN_HAND);
			}
		});
	}

	private static Entity achar(MinecraftClient mc, String q) {
		if (q.isEmpty()) return null;
		Entity perto = null;
		for (Entity e : mc.world.getEntities()) {
			if (e == mc.player || !(e instanceof LivingEntity)) continue;
			boolean serve = q.equals("outro") ? e instanceof net.minecraft.entity.player.PlayerEntity : q.equals("chefe") ? e instanceof com.swordmasters.monstro.Monstro x && x.especie.chefe() : e.getName().getString().contains(q);
			if (serve && (perto == null || e.squaredDistanceTo(mc.player) < perto.squaredDistanceTo(mc.player))) perto = e;
		}
		return perto;
	}

	private void fazer(MinecraftClient mc, String quem, String[] c) {
		System.out.println("DUPLA " + quem + " " + String.join(" ", c));
		String resto = c.length > 2 ? String.join(" ", java.util.Arrays.copyOfRange(c, 2, c.length)) : "";
		switch (c[0]) {
			case "foto" -> ScreenshotRecorder.saveScreenshot(mc.runDirectory, c[1] + ".png", mc.getFramebuffer(), x -> {});
			case "pede" -> ClientPlayNetworking.send(new Rede.TextoPayload(c[1], resto));
			case "acao" -> ClientPlayNetworking.send(new Rede.AcaoPayload(c[1], Integer.parseInt(c[2]), Integer.parseInt(c[3])));
			case "comando" -> mc.getNetworkHandler().sendChatCommand(c[1] + (resto.isEmpty() ? "" : " " + resto));
			case "habilidade" -> ClientPlayNetworking.send(new Rede.AcaoPayload("usar_n", Integer.parseInt(c[1]), 0));
			case "ataca" -> ataca = c[1].equals("1");
			case "guarda" -> com.swordmasters.cliente.SwordMastersCliente.APARAR.setPressed(c[1].equals("1"));
			case "ve-guarda" -> {
				Entity outro = achar(mc, "outro");
				System.out.println("DUPLA " + (outro != null && com.swordmasters.cliente.GuardaCliente.erguida(outro) ? "certo" : "ERRADO") + " um vê a guarda do outro []");
			}
			case "anda" -> mc.options.forwardKey.setPressed(c[1].equals("1"));
			case "olha" -> olha = c[1];
			case "soca" -> { // mira de verdade: vira para o punho ou para o núcleo e bate só se a mira do jogo achou
				com.swordmasters.monstro.Monstro v = null;
				for (Entity e : mc.world.getEntities()) if (e instanceof com.swordmasters.monstro.Tita || e instanceof com.swordmasters.monstro.ParteTita) {
					var x = (com.swordmasters.monstro.Monstro) e;
					if (v == null || x.getBoundingBox().getCenter().squaredDistanceTo(mc.player.getEyePos()) < v.getBoundingBox().getCenter().squaredDistanceTo(mc.player.getEyePos())) v = x;
				}
				if (v != null) {
					Vec3d o = mc.player.getEyePos();
					var q = v.getBoundingBox();
					mc.player.lookAt(EntityAnchorArgumentType.EntityAnchor.EYES, new Vec3d(Math.clamp(o.x, q.minX + 0.3, q.maxX - 0.3), Math.clamp(o.y, q.minY + 0.3, q.maxY - 0.3), Math.clamp(o.z, q.minZ + 0.3, q.maxZ - 0.3)));
				}
				mc.gameRenderer.updateCrosshairTarget(1);
				boolean achou = mc.crosshairTarget instanceof net.minecraft.util.hit.EntityHitResult h && h.getEntity() == v;
				System.out.println("DUPLA " + (achou ? "certo" : "ERRADO") + " a mira acha " + (v == null ? "nada" : v.especie.id() + " em " + v.getPos()) + " de " + mc.player.getPos());
				if (achou) {
					mc.interactionManager.attackEntity(mc.player, v);
					mc.player.swingHand(Hand.MAIN_HAND);
				}
			}
			case "fecha" -> mc.setScreen(null);
			case "onde" -> {
				Entity e = achar(mc, c[1]);
				double d = e == null ? -1 : Math.hypot(e.getX() - Double.parseDouble(c[2]), e.getZ() - Double.parseDouble(c[3]));
				System.out.println("DUPLA " + (e != null && d < 1 && e.hasVehicle() ? "certo" : "ERRADO") + " o outro jogo vê a montaria no lugar: diferença " + d);
			}
			case "sair" -> mc.scheduleStop();
			default -> System.out.println("DUPLA ERRADO ordem " + c[0]);
		}
	}
}
