package com.swordmasters.mundo;

import com.swordmasters.Agenda;
import com.swordmasters.monstro.Monstro;
import com.swordmasters.nivel.Niveis;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;

import java.util.Arrays;

/** Joga a campanha sozinho, para os testes. */
public final class AjudaHistoria {
	private AjudaHistoria() {}

	public static void contar(PlayerEntity p, String cap, int n) {
		Historia.contar(p, cap, n);
	}

	private static void certo(String o, boolean v, Object... n) {
		System.out.println("CENA historia " + (v ? "certo " : "ERRADO ") + o + " " + Arrays.toString(n));
	}

	/** Acende na ordem, mata o que aparecer e confere se o capítulo fechou e se a pessoa voltou para casa. */
	public static void jogar(ServerPlayerEntity p, int cap) {
		p.getServer().getTickManager().setTickRate(20);
		var antes = p.getPos();
		Historia.agir(p, Historia.COMECAR);
		certo("entrou no capítulo " + (cap + 1), Historia.dentro(p) && Niveis.de(p).histEtapa == 1, Arrays.toString(Historia.estado(p)));
		boolean[] errou = {false}, viu = {false};
		int fim = cap == 3 ? 220 : cap == 6 ? 100 : 78;
		Agenda.repetir(fim, 10, i -> {
			int[] e = Historia.estado(p);
			if (e == null) return;
			if (i % 20 == 0) System.out.println("CENA historia passo " + cap + " " + i + " " + Arrays.toString(e));
			if (cap == 2 && e[1] == 1 && e[6] == 0 && i % 2 == 0) {
				BlockPos q = Historia.proxima(p);
				if (!errou[0] && e[4] == 2) { // um erro de propósito
					errou[0] = true;
					for (int[] f : new int[][]{{0, -12}, {12, 0}, {0, 12}, {-12, 0}}) {
						BlockPos x = p.getBlockPos().withY(41);
						x = new BlockPos(Math.floorDiv(p.getBlockX() + 200, 400) * 400 + f[0], 41, 8000 + f[1]);
						if (!x.equals(q) && !p.getServerWorld().getBlockState(x).get(net.minecraft.block.AbstractFurnaceBlock.LIT)) {
							Historia.acender(p, x);
							break;
						}
					}
					certo("errar apaga tudo", Historia.estado(p)[6] == 1, Arrays.toString(Historia.estado(p)));
				} else if (q != null) Historia.acender(p, q);
			}
			// deixa cada onda viver um pouco, para as fotos
			int espera = cap == 3 ? 14 : cap == 6 ? 60 : 8;
			if (i % espera != espera - 1) return;
			for (Monstro m : p.getServerWorld().getEntitiesByClass(Monstro.class, p.getBoundingBox().expand(40), m -> !com.swordmasters.monstro.Monstros.aliado(m.especie.id()))) {
				viu[0] = true;
				m.timeUntilRegen = 0;
				m.damage(p.getDamageSources().playerAttack(p), 9e7f);
				m.timeUntilRegen = 0;
				m.damage(p.getDamageSources().playerAttack(p), 9e7f);
			}
		});
		Agenda.depois(fim * 10 + 20, () -> {
			certo("terminou o capítulo " + (cap + 1), viu[0] && Niveis.de(p).histEtapa == 2, Niveis.de(p).historia, Niveis.de(p).histEtapa, Arrays.toString(Historia.estado(p)));
			certo("voltou para casa", p.getServerWorld().getRegistryKey() == net.minecraft.world.World.OVERWORLD && p.getPos().distanceTo(antes) < 8, p.getPos());
			p.setInvulnerable(false);
		});
	}
}
