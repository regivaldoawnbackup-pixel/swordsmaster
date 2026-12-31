package com.swordmasters.oficina;

import com.swordmasters.EspadaItem;
import com.swordmasters.SwordMasters;
import com.swordmasters.classe.ReliquiaItem;
import com.swordmasters.equipamento.ArmaduraItem;
import com.swordmasters.lendario.TrindadeItem;
import com.swordmasters.raridade.Infusao;
import com.swordmasters.raridade.Raridade;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/** O que cada peça vira na Bancada de Desmonte: sempre menos do que ela custou, e as pedras infundidas voltam inteiras. */
public final class Desmonte {
	private static final Pattern PECA = Pattern.compile("(espada|adaga|martelo|luva|arco|cajado|escudo|elmo|peitoral|calcas|botas|picareta|machado|pa|enxada)_([a-z]+)(_\\d)?(_[a-z]+)?");

	private Desmonte() {}

	private static String nome(ItemStack s) {
		var id = Registries.ITEM.getId(s.getItem());
		return id.getNamespace().equals(SwordMasters.MOD_ID) ? id.getPath() : "";
	}

	/** Armas de chefe, Trindade, trajes e prêmios únicos ficam de fora, para ninguém perder um sem querer. */
	public static boolean serve(ItemStack s) {
		if (s.isEmpty() || s.getMaxCount() != 1) return false;
		Item i = s.getItem();
		if (i instanceof ReliquiaItem || i instanceof TrindadeItem || i instanceof ArmaduraItem a && a.traje) return false;
		String n = nome(s);
		if (n.startsWith("art_")) return Raridade.de(s) != null && Raridade.de(s).numero() < 6 && !n.equals("art_coroa_pesadelo");
		return PECA.matcher(n).matches() && !n.startsWith("martelo_guerra") && !n.startsWith("espada_supremo");
	}

	public static List<ItemStack> de(ItemStack s) {
		if (!serve(s)) return List.of();
		List<ItemStack> l = new ArrayList<>();
		String n = nome(s);
		int r = Raridade.de(s).numero();
		if (n.startsWith("art_")) {
			l.add(new ItemStack(Raridade.joia(r)));
			l.add(new ItemStack(Raridade.barra(r), 2));
		} else {
			boolean pedra = pedra(l, n.split("_")[1], r);
			// a espada de fusão guarda dois elementos
			if (s.getItem() instanceof EspadaItem e && e.par != null && n.split("_").length > 3) pedra |= pedra(l, e.par.id(), Math.max(1, r - 1));
			l.add(new ItemStack(pedra ? Raridade.barra(r) : Raridade.joia(r)));
		}
		for (Infusao.Pedra p : Infusao.de(s)) l.add(new ItemStack(p.item()));
		return l;
	}

	private static boolean pedra(List<ItemStack> l, String elemento, int r) {
		if (!List.of(Raridade.PEDRAS).contains(elemento)) return false;
		l.add(new ItemStack(Raridade.pedra(elemento, r)));
		return true;
	}
}
