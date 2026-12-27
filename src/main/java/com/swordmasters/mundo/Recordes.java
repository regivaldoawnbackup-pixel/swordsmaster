package com.swordmasters.mundo;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.PersistentState;

import java.util.HashMap;
import java.util.Map;

/** O andar mais fundo que cada jogador do mundo já venceu na masmorra. */
public final class Recordes {
	private static final int MOSTRA = 5;

	private static final class Dados extends PersistentState {
		final Map<String, Integer> andares = new HashMap<>();

		static Dados ler(NbtCompound n, RegistryWrapper.WrapperLookup r) {
			Dados d = new Dados();
			for (String k : n.getKeys()) d.andares.put(k, n.getInt(k));
			return d;
		}

		@Override
		public NbtCompound writeNbt(NbtCompound n, RegistryWrapper.WrapperLookup r) {
			andares.forEach(n::putInt);
			return n;
		}
	}

	private static final PersistentState.Type<Dados> TIPO = new PersistentState.Type<>(Dados::new, Dados::ler, null);

	private Recordes() {}

	private static Dados dados(MinecraftServer s) {
		return s.getOverworld().getPersistentStateManager().getOrCreate(TIPO, "swordmasters_recordes");
	}

	public static void anotar(PlayerEntity p, int andar) {
		if (p.getServer() == null) return;
		Dados d = dados(p.getServer());
		String nome = p.getNameForScoreboard();
		if (d.andares.getOrDefault(nome, 0) >= andar) return;
		d.andares.put(nome, andar);
		d.markDirty();
	}

	/** Os cinco primeiros, na ordem: "0" = nome, "n0" = andar. */
	public static NbtCompound resumo(MinecraftServer s) {
		NbtCompound n = new NbtCompound();
		if (s == null) return n;
		int[] i = {0};
		dados(s).andares.entrySet().stream().sorted((a, b) -> b.getValue() - a.getValue()).limit(MOSTRA).forEach(e -> {
			n.putString(String.valueOf(i[0]), e.getKey());
			n.putInt("n" + i[0]++, e.getValue());
		});
		return n;
	}
}
