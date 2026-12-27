package com.swordmasters.mochila;

import com.swordmasters.Util;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ContainerComponent;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.server.world.ServerWorld;

/** Usa a tela de baú do jogo; cada mudança é gravada na hora dentro do item. */
public class MochilaScreenHandler extends ScreenHandler {
	private final ItemStack mochila;
	private final int vaga, tamanho;
	private final SimpleInventory dentro;

	MochilaScreenHandler(int id, PlayerInventory inv, ItemStack s, int vaga) {
		super(tipo(((MochilaItem) s.getItem()).tamanho()), id);
		mochila = s;
		this.vaga = vaga;
		tamanho = ((MochilaItem) s.getItem()).tamanho();
		dentro = new SimpleInventory(tamanho);
		MochilaItem.dentro(s).copyTo(dentro.getHeldStacks());
		dentro.addListener(this::gravar);
		int linhas = tamanho / 9;
		for (int i = 0; i < tamanho; i++) addSlot(new Slot(dentro, i, 8 + i % 9 * 18, 18 + i / 9 * 18) {
			@Override
			public boolean canInsert(ItemStack q) {
				return !Mochilas.eh(q) && q.getItem().canBeNested();
			}
		});
		int y = 103 + (linhas - 4) * 18;
		for (int i = 9; i < 36; i++) addSlot(preso(inv, i, 8 + i % 9 * 18, y + (i / 9 - 1) * 18));
		for (int i = 0; i < 9; i++) addSlot(preso(inv, i, 8 + i * 18, y + 58));
	}

	private static ScreenHandlerType<?> tipo(int n) {
		return switch (n / 9) {
			case 2 -> ScreenHandlerType.GENERIC_9X2;
			case 3 -> ScreenHandlerType.GENERIC_9X3;
			case 5 -> ScreenHandlerType.GENERIC_9X5;
			default -> ScreenHandlerType.GENERIC_9X6;
		};
	}

	/** A mochila aberta não sai do lugar. */
	private Slot preso(PlayerInventory inv, int i, int x, int y) {
		return new Slot(inv, i, x, y) {
			@Override
			public boolean canTakeItems(PlayerEntity p) {
				return getStack() != mochila;
			}
		};
	}

	private void gravar(Inventory x) {
		mochila.set(DataComponentTypes.CONTAINER, ContainerComponent.fromStacks(dentro.getHeldStacks()));
	}

	@Override
	public void onSlotClick(int slot, int botao, SlotActionType acao, PlayerEntity p) {
		if (acao == SlotActionType.SWAP && botao == vaga) return;
		super.onSlotClick(slot, botao, acao, p);
	}

	@Override
	public ItemStack quickMove(PlayerEntity p, int i) {
		Slot s = slots.get(i);
		if (!s.hasStack() || !s.canTakeItems(p)) return ItemStack.EMPTY;
		ItemStack q = s.getStack(), antes = q.copy();
		if (i < tamanho ? !insertItem(q, tamanho, slots.size(), true) : !insertItem(q, 0, tamanho, false)) return ItemStack.EMPTY;
		if (q.isEmpty()) s.setStack(ItemStack.EMPTY);
		else s.markDirty();
		return antes;
	}

	@Override
	public boolean canUse(PlayerEntity p) {
		return p.isAlive() && p.getInventory().getStack(vaga) == mochila;
	}

	@Override
	public void onClosed(PlayerEntity p) {
		super.onClosed(p);
		if (!(p.getWorld() instanceof ServerWorld m)) return;
		gravar(dentro);
		Util.som(m, "+mochila_fecha", p.getPos(), 1, 0.7);
	}
}
