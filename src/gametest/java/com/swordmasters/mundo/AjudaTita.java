package com.swordmasters.mundo;

import com.swordmasters.Agenda;
import com.swordmasters.monstro.Tita;
import com.swordmasters.nivel.Niveis;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.Arrays;

/** Uma luta inteira com o Titã, do berrante à volta para casa. */
public final class AjudaTita {
	private AjudaTita() {}

	private static void certo(String o, boolean v, Object... n) {
		System.out.println("CENA tita " + (v ? "certo " : "ERRADO ") + o + " " + Arrays.toString(n));
	}

	public static void jogar(ServerPlayerEntity p) {
		p.getServer().getTickManager().setTickRate(20);
		var antes = p.getPos();
		certo("entrou", Despertar.entrar(p) && Despertar.dentro(p));
		int[] poses = {0, 0};
		Agenda.repetir(330, 5, i -> {
			Tita t = Despertar.tita(p);
			if (t == null) return;
			poses[0] |= 1 << t.pose();
			poses[1] = Math.max(poses[1], t.ciclo());
			if (i % 20 == 0) System.out.println("CENA tita passo " + i + " pose " + t.pose() + " vida " + t.getHealth() + " ciclo " + t.ciclo() + " " + p.getHealth());
			if (i < 90) return; // primeiro, deixa ele atacar
			for (int k = -1; k <= 1; k += 2) if (!t.quebrado(k) && t.parte(k) != null && i % 12 == (k < 0 ? 0 : 6)) {
				t.parte(k).timeUntilRegen = 0;
				t.parte(k).damage(p.getDamageSources().playerAttack(p), 90000);
			}
			if (t.exposto()) {
				t.timeUntilRegen = 0;
				t.damage(p.getDamageSources().playerAttack(p), 6000);
			}
		});
		Agenda.depois(1960, () -> {
			certo("viu os ataques e o núcleo", (poses[0] & 1 << Tita.CAIDO) != 0 && Integer.bitCount(poses[0]) >= 4, Integer.toBinaryString(poses[0]), poses[1]);
			certo("venceu", Niveis.de(p).fez.contains("tita_eras"), p.getInventory().count(com.swordmasters.vila.Loja.item("coracao_eras")));
			certo("voltou", p.getServerWorld() == p.getServer().getOverworld() && p.getPos().distanceTo(antes) < 6, p.getPos());
			p.setInvulnerable(false);
		});
	}
}
