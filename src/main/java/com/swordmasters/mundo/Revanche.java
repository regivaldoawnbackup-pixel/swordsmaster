package com.swordmasters.mundo;

import com.swordmasters.Barra;
import com.swordmasters.SwordMasters;
import com.swordmasters.monstro.Monstro;
import com.swordmasters.nivel.Ficha;
import com.swordmasters.nivel.Niveis;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.List;

/** Chefe vencido pode ser chamado de novo, mais forte, até a Revanche X. O tempo de cada vitória vira recorde. */
public final class Revanche {
	public static final int MAX = 10;
	/** Quem aparece na aba Chefes, na ordem em que costumam ser enfrentados. */
	public static final List<String> LISTA = List.of("arauto", "conde", "mestre_dojo", "hidra", "mestre", "tita_areia", "guarda_inverno", "guarda_tempestade", "guarda_podridao", "guarda_cinzas", "guarda_lua", "guarda_crepusculo", "guarda_mares", "guarda_aurora", "guarda_abismo", "guarda_montanhas", "colosso", "senhor_brasas", "soberano_2", "devorador", "forjador", "rei_partido");

	private Revanche() {}

	/** O Soberano só conta quando a forma verdadeira cai. */
	private static String chave(String chefe) {
		return chefe.equals("soberano") ? "soberano_2" : chefe;
	}

	/** Mão vazia no pedestal: escolhe a dificuldade da próxima luta. */
	public static void escolher(PlayerEntity p, String chefe) {
		Ficha f = Niveis.de(p);
		int venceu = f.revanche(chave(chefe));
		if (venceu < 0) {
			Barra.avisar(p, Text.translatable("swordmasters.aviso.pedestal", Text.translatable("item.swordmasters.selo_" + chefe)));
			return;
		}
		int n = (f.escolha.getInt(chefe) + 1) % (Math.min(MAX, venceu + 1) + 1);
		f.escolha.putInt(chefe, n);
		Niveis.salvar(p);
		Barra.avisar(p, n == 0 ? Text.translatable("swordmasters.revanche.normal") : Text.translatable("swordmasters.revanche.escolheu", romano(n), Math.round(100 * (vida(n) - 1)), Math.round(100 * (dano(n) - 1))));
	}

	public static int escolhida(PlayerEntity p, String chefe) {
		Ficha f = Niveis.de(p);
		return Math.min(f.escolha.getInt(chefe), Math.min(MAX, f.revanche(chave(chefe)) + 1));
	}

	public static float vida(int n) {
		return 1 + 0.15f * n;
	}

	public static float dano(int n) {
		return 1 + 0.07f * n;
	}

	public static String romano(int n) {
		return new String[]{"", "I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X"}[Math.max(0, Math.min(10, n))];
	}

	public static Text tempo(int ticks) {
		int s = ticks / 20;
		return Text.literal(s / 60 + ":" + (s % 60 < 10 ? "0" : "") + s % 60);
	}

	/** Todos os que lutaram ganham a marca, o tempo e o prêmio da revanche. */
	public static void venceu(Monstro c, ServerWorld m, List<PlayerEntity> quem, int ticks) {
		String id = c.especie.id();
		for (PlayerEntity p : quem) {
			Ficha f = Niveis.de(p);
			int antes = f.revanche(id), melhor = f.recorde(id);
			boolean recorde = ticks > 0 && (melhor == 0 || ticks < melhor);
			f.anotarChefe(id, Math.max(antes, c.revanche), recorde ? ticks : melhor);
			Niveis.salvar(p);
			if (ticks > 0) p.sendMessage(Text.translatable(recorde && melhor > 0 ? "swordmasters.revanche.recorde" : "swordmasters.revanche.tempo", c.getType().getName(), tempo(ticks), tempo(melhor)).formatted(recorde ? Formatting.GOLD : Formatting.GRAY), false);
			if (c.revanche == 0) {
				if (antes < 0 && Registries.ITEM.containsId(SwordMasters.id("selo_" + id.replace("soberano_2", "soberano")))) p.sendMessage(Text.translatable("swordmasters.revanche.abriu").formatted(Formatting.AQUA), false);
				continue;
			}
			dar(p, "moeda_alma", 5 + 4 * c.revanche);
			dar(p, "essencia", 1 + c.revanche / 2);
			if (c.revanche >= 5) dar(p, "fragmento_pesadelo", c.revanche / 5);
			if (antes < MAX && c.revanche == MAX) {
				dar(p, "coracao_vida", 3);
				dar(p, "cristal_mana", 3);
				m.getServer().getPlayerManager().broadcast(Text.translatable("swordmasters.revanche.topo", p.getName(), c.getType().getName()).formatted(Formatting.LIGHT_PURPLE), false);
			}
		}
	}

	private static void dar(PlayerEntity p, String item, int n) {
		p.getInventory().offerOrDrop(new ItemStack(Registries.ITEM.get(SwordMasters.id(item)), n));
	}
}
