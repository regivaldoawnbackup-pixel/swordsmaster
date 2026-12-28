package com.swordmasters.mochila;

import com.swordmasters.SwordMasters;
import com.swordmasters.Util;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ContainerComponent;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

import java.util.ArrayList;
import java.util.List;

/** As mochilas saíram do mod na 4.5. Os quatro itens continuam registrados só para devolver o que os jogadores tinham guardado. */
public final class Mochilas {
	public static final List<MochilaItem> ITENS = new ArrayList<>();

	private Mochilas() {}

	public static void registrar() {
		for (int n = 1; n <= 4; n++) ITENS.add(Registry.register(Registries.ITEM, SwordMasters.id("mochila_" + n), new MochilaItem(n)));
	}

	/** A cada segundo: passa para o inventário o que couber; vazia, a mochila some. */
	public static void cuidar(PlayerEntity p) {
		if (!p.isAlive() || p.isSpectator()) return;
		var inv = p.getInventory();
		for (int i = 0; i < inv.size(); i++) {
			ItemStack s = inv.getStack(i);
			if (!(s.getItem() instanceof MochilaItem)) continue;
			List<ItemStack> fica = new ArrayList<>();
			boolean mudou = false;
			for (ItemStack q : MochilaItem.dentro(s).iterateNonEmptyCopy()) {
				int antes = q.getCount();
				// no criativo, o jogo apaga o que não cabe: só entra se houver uma vaga inteira
				if (inv.getEmptySlot() >= 0 || !p.isCreative()) inv.insertStack(q);
				mudou |= q.getCount() < antes;
				if (!q.isEmpty()) fica.add(q);
			}
			if (fica.isEmpty()) {
				inv.setStack(i, ItemStack.EMPTY);
				Util.avisar(p, "mochila.saiu");
			} else if (mudou) {
				s.set(DataComponentTypes.CONTAINER, ContainerComponent.fromStacks(fica));
				Util.avisar(p, "mochila.espaco");
			}
		}
	}

	/** Botão direito: solta no chão o que ainda não coube. */
	static void soltar(PlayerEntity p, ItemStack s) {
		List<ItemStack> l = new ArrayList<>();
		MochilaItem.dentro(s).iterateNonEmptyCopy().forEach(l::add);
		s.setCount(0);
		for (ItemStack q : l) p.getInventory().offerOrDrop(q);
	}
}
