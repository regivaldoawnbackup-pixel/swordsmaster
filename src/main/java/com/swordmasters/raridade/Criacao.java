package com.swordmasters.raridade;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

/** O que a Bancada de Criação faz: duas barras viram núcleo, duas gemas viram duas runas comuns, e duas runas iguais viram uma da raridade seguinte. */
public final class Criacao {
	/** Dois iguais, a gema do meio e o que sai. */
	public record Receita(ItemStack igual, ItemStack gema, ItemStack saida) {}

	private Criacao() {}

	public static List<Receita> todas() {
		List<Receita> l = new ArrayList<>();
		for (int r = 1; r <= Raridade.TOPO; r++) l.add(new Receita(new ItemStack(Raridade.barra(r)), new ItemStack(gemaPara(Raridade.barra(r))), new ItemStack(Raridade.joia(r))));
		for (String e : Raridade.PEDRAS) {
			l.add(new Receita(new ItemStack(Raridade.pedra(e, 1)), new ItemStack(Raridade.joia(1)), new ItemStack(Raridade.runa(e, 1), 2)));
			for (int r = 1; r < Raridade.TOPO; r++) l.add(new Receita(new ItemStack(Raridade.runa(e, r)), new ItemStack(Raridade.joia(r + 1)), new ItemStack(Raridade.runa(e, r + 1))));
		}
		return l;
	}

	private static String id(Item i) {
		var id = Registries.ITEM.getId(i);
		return id.getNamespace().equals("swordmasters") ? id.getPath() : "";
	}

	private static int metal(Item i) {
		String n = id(i);
		for (int r = 1; r <= Raridade.TOPO; r++) if (n.equals("barra_" + Raridade.METAIS[r - 1])) return r;
		return 0;
	}

	/** Que gema vai no meio, ou nulo se este item não serve aqui. */
	private static Item gemaPara(Item i) {
		int m = metal(i);
		if (m > 0) return m == 1 ? Items.AMETHYST_SHARD : Raridade.joia(m - 1);
		if (Infusao.gema(new ItemStack(i)) != null) return Raridade.joia(1);
		Infusao.Pedra p = Infusao.pedra(new ItemStack(i));
		return p == null || p.r() >= Raridade.TOPO ? null : Raridade.joia(p.r() + 1);
	}

	public static boolean serve(ItemStack s) {
		return metal(s.getItem()) > 0 || Infusao.pedra(s) != null || Infusao.gema(s) != null;
	}

	public static boolean gema(ItemStack s) {
		return s.isOf(Items.AMETHYST_SHARD) || id(s.getItem()).startsWith("joia_");
	}

	public static ItemStack fazer(ItemStack a, ItemStack b, ItemStack g) {
		if (a.isEmpty() || !b.isOf(a.getItem())) return ItemStack.EMPTY;
		Item pede = gemaPara(a.getItem());
		if (pede == null || !g.isOf(pede)) return ItemStack.EMPTY;
		int m = metal(a.getItem());
		if (m > 0) return new ItemStack(Raridade.joia(m));
		if (Infusao.gema(a) != null) return new ItemStack(Raridade.runa(Infusao.gema(a).id(), 1), 2);
		Infusao.Pedra p = Infusao.pedra(a);
		return new ItemStack(Raridade.runa(p.elemento().id(), p.r() + 1));
	}

	/** O que falta, para a linha de baixo da tela. */
	public static MutableText dica(ItemStack a, ItemStack b, ItemStack g) {
		if (a.isEmpty() && b.isEmpty()) return Text.translatable("swordmasters.mesa.criar.vazia2");
		ItemStack um = a.isEmpty() ? b : a;
		if (!a.isEmpty() && !b.isEmpty() && !a.isOf(b.getItem())) return Text.translatable("swordmasters.mesa.nada");
		Item pede = gemaPara(um.getItem());
		if (pede == null) return Text.translatable(Infusao.pedra(um) != null ? "swordmasters.mesa.topo" : "swordmasters.mesa.nada");
		if (a.isEmpty() || b.isEmpty()) return Text.translatable("swordmasters.mesa.falta.igual");
		if (g.isOf(pede)) return Text.empty();
		return pede == Items.AMETHYST_SHARD ? Text.translatable("swordmasters.mesa.falta.ametista") : Text.translatable("swordmasters.mesa.falta.gema", pede.getName());
	}
}
