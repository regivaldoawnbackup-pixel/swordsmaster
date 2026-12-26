package com.swordmasters;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.packet.s2c.play.SubtitleS2CPacket;
import net.minecraft.network.packet.s2c.play.TitleFadeS2CPacket;
import net.minecraft.network.packet.s2c.play.TitleS2CPacket;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;

/** Texto grande no meio da tela. */
public final class Titulo {
	private Titulo() {}

	public static void mostrar(PlayerEntity p, Text titulo, Text sub, double seg) {
		if (!(p instanceof ServerPlayerEntity s) || s.networkHandler == null) return;
		s.networkHandler.sendPacket(new TitleFadeS2CPacket(8, (int) (seg * 20), 12));
		s.networkHandler.sendPacket(new SubtitleS2CPacket(sub));
		s.networkHandler.sendPacket(new TitleS2CPacket(titulo));
	}

	public static void perto(ServerWorld m, Vec3d pos, double raio, Text titulo, Text sub, double seg) {
		for (ServerPlayerEntity p : m.getPlayers()) if (p.squaredDistanceTo(pos) < raio * raio) mostrar(p, titulo, sub, seg);
	}
}
