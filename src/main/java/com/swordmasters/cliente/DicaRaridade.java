package com.swordmasters.cliente;

import com.swordmasters.raridade.Infusao;
import com.swordmasters.raridade.Raridade;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Util;
import net.minecraft.util.math.ColorHelper;

import java.util.ArrayList;
import java.util.List;

/** O nome na cor da raridade, a raridade embaixo dele e as pedras infundidas. */
final class DicaRaridade {
	private DicaRaridade() {}

	/** O Mítico pulsa entre o vermelho e o dourado. */
	static int cor(Raridade r) {
		if (r != Raridade.MITICO) return r.cor;
		float t = 0.5f + 0.5f * (float) Math.sin(Util.getMeasuringTimeMs() / 380.0);
		return ColorHelper.Argb.lerp(t * 0.75f, 0xFFFF3D5E, 0xFFFFC24A) & 0xFFFFFF;
	}

	/** Nos livros encantados, o que cada encantamento do mod faz. */
	static void encantos(ItemStack s, List<Text> l) {
		var livro = s.get(net.minecraft.component.DataComponentTypes.STORED_ENCHANTMENTS);
		if (livro == null) return;
		for (String k : com.swordmasters.equipamento.Encantos.TODOS) {
			int n = com.swordmasters.equipamento.Encantos.nivel(livro, k);
			if (n > 0) l.add(Text.translatable("swordmasters.enc." + k + "." + n).formatted(Formatting.DARK_GREEN));
		}
	}

	static void por(ItemStack s, List<Text> l) {
		if (s.isEmpty() || l.isEmpty()) return;
		Raridade r = Raridade.de(s);
		List<Text> novo = new ArrayList<>();
		if (r != null) {
			// quem deu nome próprio à peça fica com ele do jeito que escreveu
			if (!s.contains(net.minecraft.component.DataComponentTypes.CUSTOM_NAME)) l.set(0, Text.literal(Formatting.strip(l.get(0).getString())).withColor(cor(r)));
			novo.add(Text.translatable("swordmasters.raridade.linha", Text.translatable("swordmasters.raridade." + r.numero())).withColor(cor(r)));
		}
		Infusao.Pedra p = Infusao.pedra(s);
		if (p != null) {
			novo.add(Text.translatable("swordmasters.inf.arma", Infusao.texto(p, false)).formatted(Formatting.AQUA));
			novo.add(Text.translatable("swordmasters.inf.armadura", Infusao.texto(p, true)).formatted(Formatting.AQUA));
		}
		if (com.swordmasters.oficina.Aparencia.mudou(s)) novo.add(Text.translatable("swordmasters.ap.linha", Text.literal(Formatting.strip(com.swordmasters.oficina.Aparencia.de(s).getName().getString()))).formatted(Formatting.LIGHT_PURPLE));
		if (Infusao.serve(s)) {
			List<Infusao.Pedra> tem = Infusao.de(s);
			if (!tem.isEmpty()) {
				novo.add(Text.translatable("swordmasters.inf.linha", tem.size(), Infusao.espacos(s)).formatted(Formatting.GRAY));
				for (Infusao.Pedra x : tem) novo.add(Text.literal(" ◆ ").append(x.item().getName()).withColor(cor(Raridade.de(x.r()))).append(Text.literal(": ").append(Infusao.texto(x, Infusao.armadura(s))).formatted(Formatting.GRAY)));
			} else if (r != null) novo.add(Text.translatable("swordmasters.inf.pode", Infusao.espacos(s)).formatted(Formatting.DARK_GRAY));
		}
		l.addAll(Math.min(1, l.size()), novo);
	}
}
