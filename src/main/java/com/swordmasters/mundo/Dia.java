package com.swordmasters.mundo;

import com.swordmasters.monstro.Monstro;
import com.swordmasters.monstro.Monstros;
import com.swordmasters.nivel.Ficha;
import com.swordmasters.nivel.Niveis;
import net.minecraft.block.BlockState;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.Registries;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.Difficulty;
import net.minecraft.world.GameRules;
import net.minecraft.world.Heightmap;
import net.minecraft.world.LightType;

import java.util.ArrayList;
import java.util.List;

/**
 * Os monstros diurnos. De dia o jogo gasta todo o limite de monstros nas cavernas e nada nasce na superfície;
 * por isso eles têm um nascimento próprio, com poucos por jogador e do bioma onde ele está.
 */
public final class Dia {
	public static final int LIMITE = 4, NIVEL = 5;
	private static final int A_CADA = 200;
	private static final float CHANCE = 0.4f;

	private Dia() {}

	public static void passar(ServerWorld m, long tick) {
		if (tick % A_CADA != 0 || !m.isDay() || m.getDifficulty() == Difficulty.PEACEFUL || !m.getGameRules().getBoolean(GameRules.DO_MOB_SPAWNING)) return;
		for (ServerPlayerEntity p : m.getPlayers()) {
			Ficha f = Niveis.de(p);
			// quem está começando ainda tem o dia em paz
			if (p.isCreative() || p.isSpectator() || !p.isAlive() || f.nivel < NIVEL || m.random.nextFloat() >= CHANCE * com.swordmasters.Config.de("monstros")) continue;
			if (p.getY() < m.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, p.getBlockX(), p.getBlockZ()) - 4) continue; // só para quem está na superfície
			tentar(m, p);
		}
	}

	public static int perto(ServerWorld m, PlayerEntity p) {
		return m.getEntitiesByClass(Monstro.class, p.getBoundingBox().expand(80, 48, 80), e -> Monstros.DIURNOS.contains(e.especie.id())).size();
	}

	/** Um diurno do bioma, de 26 a 48 blocos do jogador. Devolve null se não couber mais ninguém ou não houver lugar. */
	public static Monstro tentar(ServerWorld m, PlayerEntity p) {
		if (perto(m, p) >= LIMITE) return null;
		Random r = m.random;
		for (int i = 0; i < 10; i++) {
			double g = r.nextDouble() * Math.PI * 2, d = 26 + r.nextDouble() * 22;
			int x = (int) Math.floor(p.getX() + Math.cos(g) * d), z = (int) Math.floor(p.getZ() + Math.sin(g) * d);
			if (!m.isChunkLoaded(x >> 4, z >> 4)) continue;
			BlockPos q = new BlockPos(x, m.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z), z);
			BlockState b = m.getBlockState(q.down());
			if (Math.abs(q.getY() - p.getY()) > 20 || !b.getFluidState().isEmpty() || !b.isSideSolidFullSquare(m, q.down(), Direction.UP)) continue;
			if (m.getLightLevel(LightType.BLOCK, q) > 0 || com.swordmasters.vila.Ataque.centro(m, q) != null) continue; // tochas e vilas afastam
			EntityType<Monstro> t = sortear(m, q, r);
			if (t == null || !m.isSpaceEmpty(t.getSpawnBox(q.getX() + 0.5, q.getY(), q.getZ() + 0.5))) continue;
			Monstro e = t.create(m);
			if (e == null) return null;
			e.refreshPositionAndAngles(q.getX() + 0.5, q.getY(), q.getZ() + 0.5, r.nextFloat() * 360, 0);
			e.initialize(m, m.getLocalDifficulty(q), SpawnReason.NATURAL, null);
			m.spawnEntity(e);
			return e;
		}
		return null;
	}

	/** Usa os mesmos pesos dos biomas da noite. */
	private static EntityType<Monstro> sortear(ServerWorld m, BlockPos q, Random r) {
		List<EntityType<Monstro>> l = new ArrayList<>();
		for (var x : m.getBiome(q).value().getSpawnSettings().getSpawnEntries(SpawnGroup.MONSTER).getEntries()) {
			var id = Registries.ENTITY_TYPE.getId(x.type);
			if (id.getNamespace().equals(com.swordmasters.SwordMasters.MOD_ID) && Monstros.DIURNOS.contains(id.getPath()))
				for (int i = 0; i < x.getWeight().getValue(); i++) l.add(Monstros.TIPOS.get(id.getPath()));
		}
		return l.isEmpty() ? null : l.get(r.nextInt(l.size()));
	}
}
