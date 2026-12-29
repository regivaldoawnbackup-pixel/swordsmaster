package com.swordmasters.vila;

import com.swordmasters.mundo.Masmorra;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;

/** De quem é o poder em andamento: assim ele também alcança jogadores de clãs rivais. */
public final class Guerra {
	public static PlayerEntity autor;

	private Guerra() {}

	/** Roda a ação como sendo do jogador. */
	public static void como(PlayerEntity p, Runnable acao) {
		PlayerEntity antes = autor;
		autor = p;
		try {
			acao.run();
		} finally {
			autor = antes;
		}
	}

	/** Os dois têm clã, em clãs diferentes, e ninguém está na masmorra. */
	public static boolean outroCla(PlayerEntity a, PlayerEntity b) {
		if (com.swordmasters.mundo.Duelo.inimigos(a, b)) return true;
		if (a == b || a.getWorld().getRegistryKey() == Masmorra.MUNDO) return false;
		var x = Clas.de(a);
		var y = Clas.de(b);
		return x != null && y != null && x != y;
	}

	public static boolean rival(Entity e) {
		return autor != null && e instanceof PlayerEntity q && !q.isCreative() && !q.isSpectator() && q.getServer() != null && (q.getServer().isPvpEnabled() || com.swordmasters.mundo.Duelo.inimigos(autor, q)) && outroCla(autor, q);
	}
}
