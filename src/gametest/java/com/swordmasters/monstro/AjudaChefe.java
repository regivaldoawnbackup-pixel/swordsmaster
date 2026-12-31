package com.swordmasters.monstro;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;

import java.util.List;

/** Abre os ataques dos chefes para os testes. */
public final class AjudaChefe {
	public static void quebrar(Tita t, int lado) {
		t.quebrarParte(lado);
	}

	public static int ataques(Monstro m) {
		return Ataques.quantos(m.especie.id());
	}

	public static int ataques(String id) {
		return Ataques.quantos(id);
	}

	public static boolean armado(String id) {
		return Ataques.ARMADOS.contains(id);
	}

	public static void soltar(Monstro m, PlayerEntity p, boolean furia, int qual) {
		Ataques.soltar(m, (ServerWorld) m.getWorld(), List.of(p), furia, qual);
	}

	public static void pesadelo(Monstro m, int qual) {
		Ataques.pesadelo(m, (ServerWorld) m.getWorld(), qual);
	}

	public static boolean querPesadelo(Monstro m, PlayerEntity p) {
		return Ataques.querPesadelo(m, (ServerWorld) m.getWorld(), p);
	}

	public static void enfurecer(Monstro m) {
		Ataques.enfurecer(m, (ServerWorld) m.getWorld());
	}

	public static void arena(Monstro m, PlayerEntity p) {
		Ataques.arena(m, (ServerWorld) m.getWorld(), List.of(p));
	}

	/** Pose de golpe ou de invocação, para as fotos. */
	public static void pose(Monstro m, boolean invocar) {
		m.animar(invocar ? "invocar" : "golpe");
	}

	public static void animar(Monstro m, String pose) {
		m.animar(pose);
	}

	public static void especial(Monstro m, net.minecraft.entity.LivingEntity t) {
		Ataques.especial(m, (ServerWorld) m.getWorld(), t);
	}

	/** O segundo golpe especial. */
	public static void segundo(Monstro m, net.minecraft.entity.LivingEntity t) {
		Proprios.segundo(m, (ServerWorld) m.getWorld(), t);
	}

	public static double alcance(String id) {
		return Ataques.alcance(id);
	}
}
