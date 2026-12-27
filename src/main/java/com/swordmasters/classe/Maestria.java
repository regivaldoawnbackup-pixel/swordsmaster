package com.swordmasters.classe;

import com.swordmasters.EspadaItem;
import com.swordmasters.Util;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

/** A arma aprende com quem a usa: cada inimigo derrotado com ela conta, do nível 0 ao 10. Fica gravado na própria arma. */
public final class Maestria {
	public static final int MAX = 10;
	/** Pontos para chegar a cada nível. */
	private static final int[] PEDE = {0, 15, 40, 80, 140, 220, 330, 470, 650, 880, 1200};
	private static final String CHAVE = "swordmasters_maestria";
	public static final int AFIADA = 3, SEDENTA = 6, DESPERTA = 10;

	private Maestria() {}

	public static boolean serve(ItemStack s) {
		var i = s.getItem();
		return i instanceof EspadaItem || i instanceof ArmaItem || i instanceof ArcoItem || i instanceof ReliquiaItem || i instanceof MagicoItem m && m.tipo != MagicoItem.Tipo.LIVRO;
	}

	public static int pontos(ItemStack s) {
		NbtComponent n = s.get(DataComponentTypes.CUSTOM_DATA);
		return n == null ? 0 : n.copyNbt().getInt(CHAVE);
	}

	public static int nivel(ItemStack s) {
		return serve(s) ? nivel(pontos(s)) : 0;
	}

	private static int nivel(int pontos) {
		int n = 0;
		while (n < MAX && pontos >= PEDE[n + 1]) n++;
		return n;
	}

	/** De 0 a 1 até o próximo nível. */
	public static float andou(ItemStack s) {
		int p = pontos(s), n = nivel(p);
		return n >= MAX ? 1 : (float) (p - PEDE[n]) / (PEDE[n + 1] - PEDE[n]);
	}

	public static int falta(ItemStack s) {
		int p = pontos(s), n = nivel(p);
		return n >= MAX ? 0 : PEDE[n + 1] - p;
	}

	public static float dano(PlayerEntity p) {
		return 1 + 0.03f * nivel(p.getMainHandStack());
	}

	public static boolean afiou(PlayerEntity p) {
		return nivel(p.getMainHandStack()) >= AFIADA && p.getRandom().nextFloat() < 0.05f;
	}

	/** Desperta: os poderes da arma custam 30% menos. */
	public static float custo(PlayerEntity p) {
		return nivel(p.getMainHandStack()) >= DESPERTA ? 0.7f : 1;
	}

	/** Derrotou alguém com a arma na mão. */
	public static void aprender(PlayerEntity p, int vale) {
		ItemStack s = p.getMainHandStack();
		if (!serve(s)) return;
		int antes = pontos(s), n = nivel(antes);
		if (n >= SEDENTA) p.heal(2);
		if (n >= MAX) return;
		int agora = Math.min(PEDE[MAX], antes + vale);
		NbtComponent.set(DataComponentTypes.CUSTOM_DATA, s, x -> x.putInt(CHAVE, agora));
		int novo = nivel(agora);
		if (novo == n || !(p.getWorld() instanceof ServerWorld m)) return;
		String bom = novo >= DESPERTA && n < DESPERTA ? "desperta" : novo >= SEDENTA && n < SEDENTA ? "sedenta" : novo >= AFIADA && n < AFIADA ? "afiada" : "";
		p.sendMessage(Text.translatable("swordmasters.maestria.subiu", s.getName(), novo).formatted(Formatting.GOLD), false);
		if (!bom.isEmpty()) p.sendMessage(Text.translatable("swordmasters.maestria." + bom).formatted(Formatting.AQUA), false);
		m.playSound(null, p.getX(), p.getY(), p.getZ(), com.swordmasters.Sons.de(novo >= MAX ? "vitoria" : "laminas"), SoundCategory.PLAYERS, 0.8f, 1.2f);
		m.spawnParticles(com.swordmasters.Po.de("runa", 0xFFE07A, 1.3f), p.getX(), p.getBodyY(0.7), p.getZ(), 20, 0.4, 0.5, 0.4, 0.06);
		if (novo >= MAX) Util.onda(m, com.swordmasters.Elemento.LUZ, p.getPos(), 5);
	}
}
