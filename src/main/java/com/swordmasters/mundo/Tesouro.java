package com.swordmasters.mundo;

import com.swordmasters.SwordMasters;
import net.minecraft.block.Blocks;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.random.Random;

import java.util.ArrayList;
import java.util.List;

/** O que a masmorra esconde: itens que caem dos monstros e os baús de cada andar. */
public final class Tesouro {
	/** Item, de quantos a quantos, chance em um baú grande e a partir de qual andar. */
	private record Achado(String item, int de, int ate, float chance, int andar) {}

	private static final List<Achado> BAU = List.of(
			new Achado("poeira_alma", 3, 8, 1, 1), new Achado("fragmento_chave", 1, 2, 0.6f, 1), new Achado("elixir_furia", 1, 2, 0.45f, 1), new Achado("elixir_pedra", 1, 2, 0.45f, 1),
			new Achado("elixir_foco", 1, 2, 0.3f, 2), new Achado("elixir_sombras", 1, 1, 0.25f, 2), new Achado("elixir_escamas", 1, 1, 0.25f, 1), new Achado("elixir_pureza", 1, 2, 0.35f, 1),
			new Achado("bomba_almas", 1, 3, 0.5f, 1), new Achado("pedra_retorno", 1, 1, 0.3f, 2), new Achado("moeda_alma", 1, 4, 0.7f, 1), new Achado("elo_carcereiro", 1, 1, 0.25f, 4),
			new Achado("art_lampiao_perdido", 1, 1, 0.04f, 5), new Achado("essencia", 1, 1, 0.12f, 6), new Achado("minecraft:golden_apple", 1, 2, 0.4f, 1), new Achado("minecraft:diamond", 1, 3, 0.35f, 3),
			new Achado("minecraft:iron_ingot", 3, 8, 0.6f, 1), new Achado("minecraft:arrow", 8, 24, 0.5f, 1), new Achado("minecraft:cooked_beef", 2, 6, 0.6f, 1), new Achado("minecraft:enchanted_golden_apple", 1, 1, 0.05f, 10));

	public static final List<Item> ITENS = new ArrayList<>();

	private Tesouro() {}

	public static void registrar() {
		for (String n : List.of("poeira_alma", "fragmento_chave", "elo_carcereiro", "elixir_furia", "elixir_pedra", "elixir_foco", "elixir_sombras", "elixir_escamas", "elixir_pureza", "bomba_almas", "pedra_retorno"))
			ITENS.add(Registry.register(Registries.ITEM, SwordMasters.id(n), new ItemMasmorra(n)));
	}

	static Item item(String n) {
		return Registries.ITEM.get(n.contains(":") ? Identifier.of(n) : SwordMasters.id(n));
	}

	/** Monstro derrotado lá dentro; os chefes sempre deixam o elo da corrente. */
	static void cair(ServerWorld m, Vec3d o, int andar, boolean chefe) {
		Random r = m.random;
		if (chefe) soltar(m, o, "elo_carcereiro", 1 + (andar >= 10 ? 1 : 0));
		if (r.nextFloat() < 0.35f) soltar(m, o, "poeira_alma", 1 + r.nextInt(2));
		if (r.nextFloat() < 0.07f) soltar(m, o, "fragmento_chave", 1);
		if (r.nextFloat() < 0.04f) soltar(m, o, List.of("elixir_furia", "elixir_pedra", "elixir_foco", "elixir_pureza", "bomba_almas").get(r.nextInt(5)), 1);
	}

	private static void soltar(ServerWorld m, Vec3d o, String n, int q) {
		ItemEntity e = new ItemEntity(m, o.x, o.y + 0.4, o.z, new ItemStack(item(n), q));
		e.setToDefaultPickupDelay();
		m.spawnEntity(e);
	}

	/** Um baú em um canto livre perto do centro; null se não houver lugar. */
	static BlockPos por(ServerWorld m, BlockPos c, int andar, boolean grande) {
		Random r = m.random;
		for (int i = 0; i < 80; i++) {
			BlockPos q = c.add(r.nextInt(17) - 8, 1, r.nextInt(17) - 8);
			if (q.getX() == c.getX() && q.getZ() == c.getZ() || !m.isAir(q) || !m.isAir(q.up()) || !m.getBlockState(q.down()).isSideSolidFullSquare(m, q.down(), Direction.UP)) continue;
			m.setBlockState(q, Blocks.CHEST.getDefaultState().with(ChestBlock.FACING, Direction.fromHorizontal(r.nextInt(4))), 3);
			if (!(m.getBlockEntity(q) instanceof ChestBlockEntity b)) return null;
			for (Achado a : BAU) {
				if (andar < a.andar || r.nextFloat() >= a.chance * (grande ? 1 : 0.5f)) continue;
				int n = a.de + r.nextInt(a.ate - a.de + 1);
				for (int k = 0; k < 20; k++) {
					int v = r.nextInt(b.size());
					if (!b.getStack(v).isEmpty()) continue;
					b.setStack(v, new ItemStack(item(a.item), grande ? n : Math.max(1, n / 2)));
					break;
				}
			}
			m.spawnParticles(net.minecraft.particle.ParticleTypes.SOUL, q.getX() + 0.5, q.getY() + 0.6, q.getZ() + 0.5, 20, 0.4, 0.4, 0.4, 0.04);
			com.swordmasters.Util.som(m, "block.chest.open", Vec3d.ofCenter(q), 0.8, 1.5);
			return q;
		}
		return null;
	}

	/** Esvazia e tira o baú; o que sobrou volta para quem chamou. */
	static List<ItemStack> tirar(ServerWorld m, BlockPos q) {
		List<ItemStack> l = new ArrayList<>();
		if (m.getBlockEntity(q) instanceof ChestBlockEntity b) {
			for (int i = 0; i < b.size(); i++) if (!b.getStack(i).isEmpty()) l.add(b.removeStack(i));
			m.setBlockState(q, Blocks.AIR.getDefaultState(), 3);
		}
		return l;
	}
}
