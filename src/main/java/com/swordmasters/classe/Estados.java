package com.swordmasters.classe;

import com.swordmasters.Agenda;
import net.minecraft.entity.player.PlayerEntity;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Efeitos temporários e recargas de cada jogador; somem quando ele sai. */
public final class Estados {
	private static final Map<UUID, Map<String, Long>> ATE = new HashMap<>();

	private Estados() {}

	public static void ligar(PlayerEntity p, String nome, double seg) {
		ATE.computeIfAbsent(p.getUuid(), k -> new HashMap<>()).put(nome, Agenda.agora() + Math.round(seg * 20));
	}

	static void desligar(PlayerEntity p, String nome) {
		Map<String, Long> m = ATE.get(p.getUuid());
		if (m != null) m.remove(nome);
	}

	/** Ticks que faltam. */
	public static int falta(PlayerEntity p, String nome) {
		Map<String, Long> m = ATE.get(p.getUuid());
		return m == null ? 0 : (int) Math.max(0, m.getOrDefault(nome, 0L) - Agenda.agora());
	}

	static boolean ligado(PlayerEntity p, String nome) {
		return falta(p, nome) > 0;
	}

	/** Adianta as recargas das habilidades, sem mexer nos outros efeitos. */
	public static void adiantar(PlayerEntity p, int ticks) {
		Map<String, Long> m = ATE.get(p.getUuid());
		if (m != null) m.replaceAll((k, v) -> k.startsWith("r:") ? v - ticks : v);
	}

	public static void esquecer(UUID id) {
		ATE.remove(id);
	}

	public static void limpar() {
		ATE.clear();
	}
}
