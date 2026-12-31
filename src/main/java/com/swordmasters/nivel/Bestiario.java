package com.swordmasters.nivel;

import com.swordmasters.SwordMasters;
import com.swordmasters.monstro.Especie;
import com.swordmasters.monstro.Monstro;
import com.swordmasters.monstro.Monstros;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.List;

/** Cada criatura do mod que você derrotou: quantas vezes, o que já sabe dela e o prêmio de cada grau. */
public final class Bestiario {
	/** Abates para cada grau: Visto, Estudado, Caçador e Mestre. */
	private static final int[] COMUM = {1, 10, 50, 200}, CHEFE = {1, 3, 6, 12};
	/** Dano a mais, em %, contra a criatura, do grau 0 ao 4. */
	private static final int[] DANO = {0, 0, 3, 6, 10};
	private static final int[] MARCOS = {10, 20, 30};
	public static final float TROFEU = 0.1f;

	private Bestiario() {}

	/** Todas as que têm página; o Soberano conta pela forma verdadeira. */
	public static List<String> lista(boolean chefes) {
		return Monstros.ESPECIES.values().stream().filter(e -> e.chefe() == chefes && !Monstros.aliado(e.id()) && !e.id().equals("tita_parte") && !e.id().equals("soberano")).map(Especie::id).toList();
	}

	public static int abates(Ficha f, String id) {
		// quem já jogava antes do bestiário começa com o que derrotou
		return Math.max(f.abates.getInt(id), f.fez.contains(id) ? 1 : 0);
	}

	private static int[] tabela(String id) {
		Especie e = Monstros.ESPECIES.get(id);
		return e != null && e.chefe() ? CHEFE : COMUM;
	}

	public static int grau(Ficha f, String id) {
		int n = abates(f, id), g = 0;
		for (int x : tabela(id)) if (n >= x) g++;
		return g;
	}

	/** Quantos abates pede o próximo grau; 0 se já é Mestre. */
	public static int proximo(Ficha f, String id) {
		int g = grau(f, id);
		return g > 3 ? 0 : tabela(id)[g];
	}

	public static int bonus(int grau) {
		return DANO[grau];
	}

	public static int vistos(Ficha f) {
		int n = 0;
		for (boolean c : new boolean[]{false, true}) for (String id : lista(c)) if (abates(f, id) > 0) n++;
		return n;
	}

	public static int total() {
		return lista(false).size() + lista(true).size();
	}

	public static float dano(Ficha f, LivingEntity alvo) {
		return alvo instanceof Monstro m ? 1 + DANO[grau(f, m.especie.id())] / 100f : 1;
	}

	private static ItemStack item(String n, int q) {
		return new ItemStack(Registries.ITEM.get(SwordMasters.id(n)), q);
	}

	private static void dar(PlayerEntity p, String n, int q) {
		p.getInventory().offerOrDrop(item(n, q));
	}

	public static void derrotou(PlayerEntity p, Monstro m) {
		String id = m.especie.id();
		if (Monstros.aliado(id) || id.equals("soberano")) return;
		Ficha f = Niveis.de(p);
		int antes = grau(f, id), vistos = vistos(f);
		boolean novo = f.abates.getInt(id) == 0;
		f.abates.putInt(id, f.abates.getInt(id) + 1);
		if (m.elite() > 0) f.abates.putInt("elites", f.abates.getInt("elites") + 1);
		int g = grau(f, id);
		boolean chefe = m.especie.chefe();
		if (chefe) trofeu(p, f, m, novo);
		if (g > antes || g == 1 && novo) {
			p.sendMessage(Text.translatable("swordmasters.bs.subiu", m.getType().getName().copy().formatted(Formatting.WHITE), Text.translatable("swordmasters.bs.grau." + g).formatted(Formatting.YELLOW)).formatted(Formatting.GOLD), false);
			p.getWorld().playSound(null, p.getX(), p.getY(), p.getZ(), g > 2 ? com.swordmasters.Sons.no(SoundEvents.UI_TOAST_CHALLENGE_COMPLETE) : com.swordmasters.Sons.no(SoundEvents.ITEM_BOOK_PAGE_TURN), SoundCategory.PLAYERS, g > 2 ? 0.5f : 1, 1);
			if (chefe) {
				dar(p, "moeda_alma", 5 * g);
				if (g > 1) dar(p, "joia_" + (g + 1), 1);
			} else if (g > 1) {
				dar(p, "moeda_alma", 2 * g);
				dar(p, "joia_" + g, g > 3 ? 2 : 1);
			}
		}
		int agora = vistos(f);
		if (agora > vistos || novo) for (int i = 0; i <= MARCOS.length; i++) {
			int meta = i < MARCOS.length ? MARCOS[i] : total();
			if (agora < meta || !f.fez.add("bestiario_" + (i < MARCOS.length ? String.valueOf(meta) : "todos"))) continue;
			p.sendMessage(Text.translatable("swordmasters.bs.marco", meta, total()).formatted(Formatting.LIGHT_PURPLE), false);
			dar(p, "moeda_alma", 10 * (i + 1));
			if (i < MARCOS.length) dar(p, "joia_" + (i + 3), 2);
			else dar(p, "art_codice_cacador", 1);
		}
		Niveis.salvar(p);
	}

	/** O primeiro de cada chefe é certo, o do Pesadelo também; depois, um em dez. */
	private static void trofeu(PlayerEntity p, Ficha f, Monstro m, boolean novo) {
		String n = "trofeu_" + (m.especie.id().equals("soberano_2") ? "soberano" : m.especie.id());
		boolean pesadelo = m.pesadelo && (f.fez.add(n + "_pesadelo") || p.getRandom().nextFloat() < TROFEU);
		if (pesadelo) dar(p, n + "_pesadelo", 1);
		if (novo || !pesadelo && p.getRandom().nextFloat() < TROFEU) dar(p, n, 1);
	}
}
