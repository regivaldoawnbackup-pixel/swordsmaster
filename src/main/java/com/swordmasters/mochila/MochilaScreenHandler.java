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
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.server.world.ServerWorld;

/** Cada mudança é gravada na hora dentro do item. */
public class MochilaScreenHandler extends ScreenHandler {
	private final ItemStack mochila;
	private final int vaga, tamanho;
	private final SimpleInventory dentro;
	public final int nivel;
	/** Só a tela usa: qual aba está à vista. Para o servidor, todos os espaços valem sempre. */
	public int aba;

	/** No cliente: só os espaços; o conteúdo chega do servidor. */
	MochilaScreenHandler(int id, PlayerInventory inv, int nivel) {
		this(id, inv, new ItemStack(Mochilas.ITENS.get(nivel - 1)), -1);
	}

	MochilaScreenHandler(int id, PlayerInventory inv, ItemStack s, int vaga) {
		super(Mochilas.TELAS.get(((MochilaItem) s.getItem()).nivel - 1), id);
		mochila = s;
		nivel = ((MochilaItem) s.getItem()).nivel;
		this.vaga = vaga;
		tamanho = ((MochilaItem) s.getItem()).tamanho();
		dentro = new SimpleInventory(tamanho);
		MochilaItem.dentro(s).copyTo(dentro.getHeldStacks());
		dentro.addListener(this::gravar);
		for (int i = 0; i < tamanho; i++) addSlot(new Slot(dentro, i, 8 + i % 9 * 18, 18 + i % Mochilas.ABA / 9 * 18) {
			@Override
			public boolean isEnabled() {
				return getIndex() / Mochilas.ABA == aba;
			}

			@Override
			public boolean canInsert(ItemStack q) {
				return !Mochilas.eh(q) && q.getItem().canBeNested();
			}
		});
		int y = 139;
		for (int i = 9; i < 36; i++) addSlot(preso(inv, i, 8 + i % 9 * 18, y + (i / 9 - 1) * 18));
		for (int i = 0; i < 9; i++) addSlot(preso(inv, i, 8 + i * 18, y + 58));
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

	public int abas() {
		return (tamanho + Mochilas.ABA - 1) / Mochilas.ABA;
	}

	/** Quantos espaços de uma aba estão ocupados. */
	public int ocupados(int qual) {
		int n = 0;
		for (int i = qual * Mochilas.ABA; i < Math.min(tamanho, (qual + 1) * Mochilas.ABA); i++) if (!dentro.getStack(i).isEmpty()) n++;
		return n;
	}

	public int espacos(int qual) {
		return Math.min(tamanho - qual * Mochilas.ABA, Mochilas.ABA);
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
