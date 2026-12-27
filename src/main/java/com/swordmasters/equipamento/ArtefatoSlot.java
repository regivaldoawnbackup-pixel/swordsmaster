package com.swordmasters.equipamento;

import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.Slot;

/** Espaço da aba de artefatos. */
public class ArtefatoSlot extends Slot {
	/** Onde a aba fica, a partir do canto do inventário. */
	public static final int X = -74, LARGURA = 72, ALTURA = 122;
	/** Só no cliente: o livro de receitas aberto cobre a aba. */
	public static boolean escondido;
	private final ArtefatosInventory bolsa;

	public ArtefatoSlot(ArtefatosInventory b, int i) {
		super(b, i, X + 10 + i % ArtefatosInventory.COLUNAS * 18, 18 + i / ArtefatosInventory.COLUNAS * 18);
		bolsa = b;
	}

	@Override
	public boolean canInsert(ItemStack s) {
		return bolsa.cabe(s);
	}

	@Override
	public int getMaxItemCount() {
		return 1;
	}

	@Override
	public boolean isEnabled() {
		return !escondido;
	}
}
