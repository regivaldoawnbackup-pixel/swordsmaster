package com.swordmasters.classe;

import com.swordmasters.nivel.Niveis;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;

/** Faz a sequência de duas habilidades sem soltar as próprias, só o combo. */
public final class AjudaCombo {
	private static Classes.Ativa de(PlayerEntity p, String chave) {
		return Classes.ativas(Niveis.de(p)).stream().filter(a -> a.chave().equals(chave)).findFirst().orElseThrow();
	}

	public static String fazer(PlayerEntity p, ServerWorld m, String um, String dois) {
		Combos.esquecer(p.getUuid());
		double d = Classes.dano(Niveis.de(p));
		Combos.depois(p, m, de(p, um), d);
		return Combos.depois(p, m, de(p, dois), d);
	}
}
