package com.swordmasters.oficina;


import com.swordmasters.equipamento.ArmaduraItem;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;

/** Uma armadura com o visual de outra: só o desenho muda, a força continua a da peça. */
public final class Aparencia {
	private static final String CHAVE = "swordmasters_aparencia";

	private Aparencia() {}

	public static boolean serve(ItemStack s) {
		return s.getItem() instanceof ArmaduraItem;
	}

	/** Que peça desenhar no lugar desta; ela mesma se não mudou. */
	public static ArmaduraItem de(ItemStack s) {
		if (!(s.getItem() instanceof ArmaduraItem a)) return null;
		NbtComponent n = s.get(DataComponentTypes.CUSTOM_DATA);
		if (n == null || !n.contains(CHAVE)) return a;
		Identifier id = Identifier.tryParse(n.copyNbt().getString(CHAVE));
		Item i = id == null ? null : Registries.ITEM.get(id);
		return i instanceof ArmaduraItem b && b.getSlotType() == a.getSlotType() ? b : a;
	}

	public static boolean mudou(ItemStack s) {
		return serve(s) && de(s) != s.getItem();
	}

	/** Sem modelo, a peça volta ao visual dela. Vazio quando não há o que fazer. */
	public static ItemStack fazer(ItemStack s, ItemStack modelo) {
		if (!serve(s)) return ItemStack.EMPTY;
		ItemStack r = s.copy();
		if (modelo.isEmpty()) {
			if (!mudou(s)) return ItemStack.EMPTY;
			NbtComponent.set(DataComponentTypes.CUSTOM_DATA, r, n -> n.remove(CHAVE));
			return r;
		}
		ArmaduraItem visual = de(modelo);
		if (visual == null || visual.getSlotType() != ((ArmaduraItem) s.getItem()).getSlotType() || visual == de(s)) return ItemStack.EMPTY;
		if (visual == s.getItem()) NbtComponent.set(DataComponentTypes.CUSTOM_DATA, r, n -> n.remove(CHAVE));
		else NbtComponent.set(DataComponentTypes.CUSTOM_DATA, r, n -> n.putString(CHAVE, Registries.ITEM.getId(visual).toString()));
		return r;
	}

	/** O que falta, para a linha de baixo da tela. */
	public static String dica(ItemStack s, ItemStack modelo) {
		if (s.isEmpty()) return "ap.peca";
		if (!fazer(s, modelo).isEmpty()) return modelo.isEmpty() ? "ap.volta" : "ap.pronto";
		if (modelo.isEmpty()) return "ap.modelo";
		return modelo.getItem() instanceof ArmaduraItem m && m.getSlotType() != ((ArmaduraItem) s.getItem()).getSlotType() ? "ap.lugar" : "ap.igual";
	}

}
