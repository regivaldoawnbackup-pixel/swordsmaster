package com.swordmasters.cliente;

import com.mojang.authlib.GameProfile;
import com.swordmasters.Rolamento;
import com.swordmasters.SwordMasters;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.OtherClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** Jogadores de mentira, só no jogo de quem vê, que andam, correm, pulam e lutam para as fotos do movimento. */
public final class Figuras {
	/** Onde a figura está no tique t. */
	public interface Roteiro {
		void faz(Figura f, int t);
	}

	public static final class Figura {
		public final OtherClientPlayerEntity e;
		final Roteiro r;
		public double x, y, z;
		public float corpo, olha;
		public boolean chao = true;

		Figura(OtherClientPlayerEntity e, Roteiro r) {
			this.e = e;
			this.r = r;
		}

		public void agacha(boolean s) {
			e.setSneaking(s);
			e.setPose(s ? EntityPose.CROUCHING : EntityPose.STANDING);
		}

		public void bate(boolean outra) {
			e.swingHand(outra ? Hand.OFF_HAND : Hand.MAIN_HAND);
		}

		/** A lâmina pegou em alguém. */
		public void acertou() {
			Postura.acertou(e);
		}

		public void rola(int giro) {
			RolamentoCliente.rolou(new Rolamento.Rolou(e.getId(), giro));
		}

		public float joelho() {
			return Math.max(Corpo.joelho(e, false), Corpo.joelho(e, true));
		}
	}

	private static final List<Figura> TODAS = new ArrayList<>();
	private static int t;
	private static boolean anda, ligado;

	private Figuras() {}

	private static ItemStack item(String n) {
		return n == null ? ItemStack.EMPTY : new ItemStack(Registries.ITEM.get(n.contains(":") ? Identifier.of(n) : SwordMasters.id(n)));
	}

	/** Um ataque desenhado sem ninguém atacando. */
	public static void golpe(String tipo, String forma, com.swordmasters.Elemento e, net.minecraft.util.math.Vec3d onde, net.minecraft.util.math.Vec3d d, float raio, int espera, int dura, int quem) {
		GolpesCliente.novo(new com.swordmasters.rede.Golpes.Golpe(tipo, forma, e, onde, d, raio, espera, dura, quem, -1));
	}

	public static void limpa() {
		for (Figura f : TODAS) f.e.discard();
		TODAS.clear();
		anda = false;
	}

	public static void nova(String traje, String mao, String outra, double x, double y, double z, float yaw, Roteiro r) {
		MinecraftClient mc = MinecraftClient.getInstance();
		if (!ligado) {
			ligado = true;
			ClientTickEvents.END_CLIENT_TICK.register(c -> passo());
		}
		int n = TODAS.size();
		OtherClientPlayerEntity e = new OtherClientPlayerEntity(mc.world, new GameProfile(new UUID(77, n * 5L), "Figura" + n));
		e.setId(-5000 - n);
		if (traje != null) {
			String[] peca = {"botas", "calcas", "peitoral", "elmo"};
			EquipmentSlot[] slot = {EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD};
			for (int k = 0; k < 4; k++) e.equipStack(slot[k], item(traje.startsWith("minecraft:") ? traje + new String[]{"_boots", "_leggings", "_chestplate", "_helmet"}[k] : Character.isDigit(traje.charAt(traje.length() - 1)) ? peca[k] + "_" + traje : "traje_" + peca[k] + "_" + traje));
		}
		e.equipStack(EquipmentSlot.MAINHAND, item(mao));
		e.equipStack(EquipmentSlot.OFFHAND, item(outra));
		e.refreshPositionAndAngles(x, y, z, yaw, 0);
		e.bodyYaw = e.prevBodyYaw = e.headYaw = e.prevHeadYaw = yaw;
		e.setOnGround(true);
		Figura f = new Figura(e, r);
		f.x = x;
		f.y = y;
		f.z = z;
		f.corpo = f.olha = yaw;
		TODAS.add(f);
		mc.world.addEntity(e);
	}

	public static void comeca() {
		t = 0;
		anda = true;
	}

	public static Figura ver(int k) {
		return TODAS.get(k);
	}

	private static void passo() {
		MinecraftClient mc = MinecraftClient.getInstance();
		if (mc.world == null || TODAS.isEmpty() || mc.isPaused()) return;
		for (Figura f : TODAS) {
			if (anda) f.r.faz(f, t);
			f.e.updateTrackedPositionAndAngles(f.x, f.y, f.z, f.olha, 0, 1);
			f.e.updateTrackedHeadRotation(f.olha, 1);
			f.e.setOnGround(f.chao);
		}
		if (anda) t++;
	}
}
