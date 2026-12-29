package com.swordmasters.mundo;

import com.swordmasters.Agenda;
import com.swordmasters.monstro.Monstro;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

import java.util.Arrays;

/** Funda e ergue uma Fortaleza de uma vez, para os testes e as fotos. */
public final class AjudaFortaleza {
	private AjudaFortaleza() {}

	public static Fortaleza.Forte erguer(ServerWorld m, BlockPos c, PlayerEntity p, int ate) {
		Fortaleza.Forte v = Fortaleza.da(p);
		if (v != null) m.removeBlock(v.c, false);
		m.setBlockState(c, Fortaleza.coracao.getDefaultState());
		p.setPosition(c.getX() + 0.5, c.getY(), c.getZ() - 1.5);
		if (!Fortaleza.fundar(m, c, p)) return null;
		Fortaleza.Forte f = Fortaleza.em(m, c);
		for (int k = 1; k <= ate; k++) {
			f.vitorias = Math.max(f.vitorias, Fortaleza.CERCOS[k - 1]);
			Fortaleza.agir(p, Fortaleza.ERGUER, 0);
			Fortaleza.apressar(f);
		}
		return f;
	}

	public static void dias(ServerWorld m, Fortaleza.Forte f, int n) {
		f.dia = m.getTimeOfDay() / 24000 - n;
		Fortaleza.viver(m, f);
	}

	private static void certo(String o, boolean v, Object... n) {
		System.out.println("CENA forte " + (v ? "certo " : "ERRADO ") + o + " " + Arrays.toString(n));
	}

	/** Um cerco de verdade, do berrante ao prêmio. */
	public static void cerco(ServerPlayerEntity p, Fortaleza.Forte f) {
		p.getServer().getTickManager().setTickRate(20);
		int antes = f.vitorias;
		f.cerco = -9; // no dia em que nasce, a Fortaleza ainda não pode chamar um cerco
		Fortaleza.agir(p, Fortaleza.CERCAR, 0);
		certo("o cerco começou", Fortaleza.estado(f) != null);
		int[] mais = {0, 100};
		Agenda.repetir(150, 10, i -> {
			int[] e = Fortaleza.estado(f);
			if (e == null) return;
			mais[0] = Math.max(mais[0], e[2]);
			mais[1] = Math.min(mais[1], e[3]);
			if (i % 10 == 0) System.out.println("CENA forte passo " + i + " " + Arrays.toString(e));
			// deixa a primeira onda chegar até o coração, para ver se o caminho está livre
			if (e[0] == 1 ? mais[1] > 96 && i < 90 : i % 12 != 0) return;
			for (Monstro m : p.getServerWorld().getEntitiesByClass(Monstro.class, p.getBoundingBox().expand(70), m -> !com.swordmasters.monstro.Monstros.aliado(m.especie.id()))) {
				m.timeUntilRegen = 0;
				m.damage(p.getDamageSources().playerAttack(p), 9e7f);
			}
		});
		Agenda.depois(1560, () -> {
			certo("eles acharam o caminho até o coração", mais[1] < 100, mais[0], mais[1]);
			certo("a vitória contou", f.vitorias == antes + 1 && Fortaleza.estado(f) == null, f.vitorias);
		});
	}
}
