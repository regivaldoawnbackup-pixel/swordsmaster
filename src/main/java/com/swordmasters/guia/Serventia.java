package com.swordmasters.guia;

import com.swordmasters.Dados;
import com.swordmasters.SwordMasters;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Para que serve e como conseguir cada item do mod. Os textos saem de ferramentas/serventia.py. */
public final class Serventia {
	/** Itens que dividem o mesmo texto; onde é false quando a própria receita já responde. */
	public record Grupo(String n, boolean onde, List<Item> itens) {
		public Text serve() {
			return Text.translatable("swordmasters.serve." + n);
		}

		public Text comoAchar() {
			return Text.translatable("swordmasters.onde." + n);
		}
	}

	private static final List<Grupo> GRUPOS = new ArrayList<>();
	private static final Map<Item, Grupo> DE = new HashMap<>();

	private Serventia() {}

	private static void ler() {
		if (!GRUPOS.isEmpty()) return;
		for (String l : Dados.linhas("serventia.txt")) {
			String[] c = l.split(" ");
			List<Item> i = new ArrayList<>();
			for (int k = 2; k < c.length; k++) Registries.ITEM.getOrEmpty(SwordMasters.id(c[k])).ifPresent(i::add);
			if (i.isEmpty()) continue;
			Grupo g = new Grupo(c[0], c[1].equals("1"), List.copyOf(i));
			GRUPOS.add(g);
			i.forEach(x -> DE.put(x, g));
		}
	}

	public static synchronized List<Grupo> grupos() {
		ler();
		return GRUPOS;
	}

	/** Nulo para os artefatos, que têm texto próprio, e para itens de fora do mod. */
	public static synchronized Grupo de(Item i) {
		ler();
		return DE.get(i);
	}
}
