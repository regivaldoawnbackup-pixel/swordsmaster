package com.swordmasters.fusao;

import com.swordmasters.SwordMasters;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.ScreenHandlerContext;
import net.minecraft.screen.slot.Slot;

/** Grade 3x3 que só aceita receitas de fusão. */
public class FusaoScreenHandler extends ScreenHandler {
	private static final int GRADE = 1, MOCHILA = 10, FIM = 46;
	private final CraftingInventory grade = new CraftingInventory(this, 3, 3);
	private final SimpleInventory saida = new SimpleInventory(1);
	private final ScreenHandlerContext contexto;

	public FusaoScreenHandler(int id, PlayerInventory inv) {
		this(id, inv, ScreenHandlerContext.EMPTY);
	}

	public FusaoScreenHandler(int id, PlayerInventory inv, ScreenHandlerContext contexto) {
		super(Fusao.TELA, id);
		this.contexto = contexto;
		addSlot(new Slot(saida, 0, 124, 35) {
			@Override
			public boolean canInsert(ItemStack s) {
				return false;
			}

			@Override
			public void onTakeItem(PlayerEntity p, ItemStack s) {
				s.onCraftByPlayer(p.getWorld(), p, s.getCount());
				for (int i = 0; i < grade.size(); i++) if (!grade.getStack(i).isEmpty()) grade.removeStack(i, 1);
				super.onTakeItem(p, s);
			}
		});
		for (int l = 0; l < 3; l++) for (int c = 0; c < 3; c++) addSlot(new Slot(grade, c + l * 3, 30 + c * 18, 17 + l * 18));
		for (int l = 0; l < 3; l++) for (int c = 0; c < 9; c++) addSlot(new Slot(inv, c + l * 9 + 9, 8 + c * 18, 84 + l * 18));
		for (int c = 0; c < 9; c++) addSlot(new Slot(inv, c, 8 + c * 18, 142));
	}

	@Override
	public void onContentChanged(Inventory qual) {
		contexto.run((mundo, pos) -> {
			if (mundo.isClient) return;
			var entrada = grade.createRecipeInput();
			ItemStack r = mundo.getRecipeManager().getFirstMatch(Fusao.TIPO, entrada, mundo)
					.map(e -> e.value().craft(entrada, mundo.getRegistryManager())).orElse(ItemStack.EMPTY);
			saida.setStack(0, r);
			sendContentUpdates();
		});
	}

	@Override
	public ItemStack quickMove(PlayerEntity p, int n) {
		Slot slot = slots.get(n);
		if (!slot.hasStack()) return ItemStack.EMPTY;
		ItemStack s = slot.getStack();
		ItemStack antes = s.copy();
		if (n == 0) {
			if (!insertItem(s, MOCHILA, FIM, true)) return ItemStack.EMPTY;
			slot.onQuickTransfer(s, antes);
		} else if (n >= MOCHILA) {
			if (!insertItem(s, GRADE, MOCHILA, false)) return ItemStack.EMPTY;
		} else if (!insertItem(s, MOCHILA, FIM, false)) return ItemStack.EMPTY;
		if (s.isEmpty()) slot.setStack(ItemStack.EMPTY);
		else slot.markDirty();
		if (s.getCount() == antes.getCount()) return ItemStack.EMPTY;
		slot.onTakeItem(p, antes);
		if (n == 0 && !s.isEmpty()) p.dropItem(s, false);
		return antes;
	}

	@Override
	public boolean canInsertIntoSlot(ItemStack s, Slot slot) {
		return slot.inventory != saida && super.canInsertIntoSlot(s, slot);
	}

	@Override
	public void onClosed(PlayerEntity p) {
		super.onClosed(p);
		contexto.run((mundo, pos) -> dropInventory(p, grade));
	}

	@Override
	public boolean canUse(PlayerEntity p) {
		return canUse(contexto, p, Registries.BLOCK.get(SwordMasters.id("bancada_fusao")));
	}
}
