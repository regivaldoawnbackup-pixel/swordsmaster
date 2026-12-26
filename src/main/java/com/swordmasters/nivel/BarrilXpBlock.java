package com.swordmasters.nivel;

import com.swordmasters.Agenda;
import com.swordmasters.Barra;
import com.swordmasters.Elemento;
import com.swordmasters.Util;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/** Barril de XP: aberto uma vez, dá níveis de habilidade e do próprio jogo. */
public class BarrilXpBlock extends Block {
	private static final int NIVEIS = 5;

	public BarrilXpBlock(Settings s) {
		super(s);
	}

	@Override
	protected ActionResult onUse(BlockState e, World mundo, BlockPos pos, PlayerEntity p, BlockHitResult hit) {
		if (!(mundo instanceof ServerWorld m)) return ActionResult.SUCCESS;
		if (!m.removeBlock(pos, false)) return ActionResult.PASS; // some antes de dar os níveis: nunca vale duas vezes
		p.addExperienceLevels(NIVEIS);
		int n = Niveis.darNiveis(p, NIVEIS);
		Barra.avisar(p, n > 0 ? Text.translatable("swordmasters.aviso.barril", n, NIVEIS) : Text.translatable("swordmasters.aviso.barril_cheio", NIVEIS));
		Vec3d c = Vec3d.ofCenter(pos);
		Util.som(m, "block.barrel.open", c, 0.8, 1.5);
		Util.som(m, "entity.experience_orb.pickup", c, 0.7, 1);
		for (int i = 0; i < 24; i++) {
			double a = i / 24.0 * Math.PI * 6, r = 0.3 + i * 0.05, y = i * 0.09;
			Agenda.depois(1 + i, () -> Util.faisca(m, Elemento.VENENO, c.add(Math.cos(a) * r, y, Math.sin(a) * r)));
		}
		return ActionResult.CONSUME;
	}
}
