package com.swordmasters.cliente;

import com.swordmasters.EspadaItem;
import com.swordmasters.classe.ArmaItem;
import com.swordmasters.classe.ReliquiaItem;
import com.swordmasters.nivel.Ficha;
import com.swordmasters.nivel.Hab;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.AttributeModifiersComponent;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.List;

/** O dano que a arma faz na mão deste jogador, com a Força e os bônus dele: o número do jogo mostra só o da arma. */
final class Dano {
	private Dano() {}

	static int comForca(ItemStack s) {
		double n = 1;
		for (var m : s.getOrDefault(DataComponentTypes.ATTRIBUTE_MODIFIERS, AttributeModifiersComponent.DEFAULT).modifiers()) if (m.attribute().equals(EntityAttributes.GENERIC_ATTACK_DAMAGE)) n += m.modifier().value();
		Ficha f = Estado.ficha;
		return (int) Math.round(n * f.poder(false) * (1 + f.bonus("dano") / 100));
	}

	/** Uma linha na dica da arma. */
	static void dica(ItemStack s, List<Text> l) {
		Item i = s.getItem();
		if (i instanceof EspadaItem || i instanceof ArmaItem || i instanceof ReliquiaItem) l.add(Text.translatable("swordmasters.dica.com_forca", comForca(s), Estado.ficha.hab(Hab.FORCA)).formatted(Formatting.GOLD));
		var p = net.minecraft.client.MinecraftClient.getInstance().player;
		if (p != null && s == p.getMainHandStack() && com.swordmasters.classe.Duplo.adagas(p) && com.swordmasters.classe.Duplo.tem(p)) l.add(Text.translatable("swordmasters.dica.soma", comForca(s) + comForca(p.getOffHandStack())).formatted(Formatting.YELLOW));
	}
}
