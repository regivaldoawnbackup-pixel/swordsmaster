package com.swordmasters;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Texto acima da barra de itens: recargas, mana e avisos curtos. */
final class Barra {
	private static final Map<UUID, Long> AVISO_ATE = new HashMap<>();

	private Barra() {}

	static void avisar(PlayerEntity p, Text texto) {
		AVISO_ATE.put(p.getUuid(), Agenda.agora() + 30);
		p.sendMessage(texto.copy().formatted(Formatting.YELLOW), true);
	}

	static void mostrar(PlayerEntity p, EspadaItem e) {
		if (AVISO_ATE.getOrDefault(p.getUuid(), 0L) > Agenda.agora()) return;
		p.sendMessage(Text.translatable("swordmasters.barra", medidor(p, e, false), medidor(p, e, true),
				Text.literal(Mana.de(p) + "/" + Mana.MAXIMA).formatted(Formatting.AQUA)), true);
	}

	private static MutableText medidor(PlayerEntity p, EspadaItem e, boolean ehSuper) {
		long falta = Combate.falta(p, e.tipo, ehSuper);
		if (falta <= 0) return Text.translatable("swordmasters.barra.pronto").formatted(Formatting.GREEN);
		int cheio = Math.max(0, Math.min(5, (int) ((1 - (double) falta / Combate.espera(e, ehSuper)) * 5)));
		return Text.literal("|".repeat(cheio)).formatted(Formatting.GREEN)
				.append(Text.literal("|".repeat(5 - cheio)).formatted(Formatting.DARK_GRAY))
				.append(Text.literal(" " + (falta + 19) / 20 + "s").formatted(Formatting.GRAY));
	}

	static void esquecer(UUID id) {
		AVISO_ATE.remove(id);
	}
}
