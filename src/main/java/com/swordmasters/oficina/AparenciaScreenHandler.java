package com.swordmasters.oficina;

import com.swordmasters.Po;
import com.swordmasters.SwordMasters;
import com.swordmasters.nivel.Missoes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.resource.featuretoggle.FeatureFlags;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.ScreenHandlerContext;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.screen.slot.Slot;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;

/** A peça, a que empresta o visual e o resultado. O modelo não é gasto. */
public class AparenciaScreenHandler extends ScreenHandler {
	public static final ScreenHandlerType<AparenciaScreenHandler> TIPO = new ScreenHandlerType<>((id, inv) -> new AparenciaScreenHandler(id, inv, ScreenHandlerContext.EMPTY), FeatureFlags.VANILLA_FEATURES);
	private final ScreenHandlerContext contexto;
	private final SimpleInventory saida = new SimpleInventory(1);
	private final SimpleInventory entra = new SimpleInventory(2) {
		@Override
		public void markDirty() {
			super.markDirty();
			onContentChanged(this);
		}
	};

	public AparenciaScreenHandler(int id, PlayerInventory inv, ScreenHandlerContext contexto) {
		super(TIPO, id);
		this.contexto = contexto;
		addSlot(new Slot(saida, 0, 84, 36) {
			@Override
			public boolean canInsert(ItemStack s) {
				return false;
			}

			@Override
			public void onTakeItem(PlayerEntity p, ItemStack s) {
				pronto(p);
				super.onTakeItem(p, s);
			}
		});
		for (int i = 0; i < 2; i++) addSlot(new Slot(entra, i, 22, 24 + i * 26) {
			@Override
			public boolean canInsert(ItemStack s) {
				return Aparencia.serve(s);
			}
		});
		for (int l = 0; l < 3; l++) for (int c = 0; c < 9; c++) addSlot(new Slot(inv, c + l * 9 + 9, 8 + c * 18, 84 + l * 18));
		for (int c = 0; c < 9; c++) addSlot(new Slot(inv, c, 8 + c * 18, 142));
	}

	public static void registrar() {
		Registry.register(Registries.SCREEN_HANDLER, SwordMasters.id("desmonte"), DesmonteScreenHandler.TIPO);
		Registry.register(Registries.SCREEN_HANDLER, SwordMasters.id("aparencia"), TIPO);
	}

	public ItemStack em(int i) {
		return slots.get(i).getStack();
	}

	@Override
	public void onContentChanged(Inventory qual) {
		contexto.run((m, pos) -> {
			if (m.isClient) return;
			saida.setStack(0, Aparencia.fazer(entra.getStack(0), entra.getStack(1)));
			sendContentUpdates();
		});
	}

	private void pronto(PlayerEntity p) {
		if (p.getWorld().isClient) return;
		Missoes.anotar(p, "aparencia");
		contexto.run((m, pos) -> {
			if (!(m instanceof ServerWorld w)) return;
			w.playSound(null, pos, com.swordmasters.Sons.no(SoundEvents.ITEM_ARMOR_EQUIP_GOLD.value()), SoundCategory.BLOCKS, 1, 0.9f);
			w.playSound(null, pos, com.swordmasters.Sons.no(SoundEvents.BLOCK_AMETHYST_BLOCK_RESONATE), SoundCategory.BLOCKS, 1.2f, 1.2f);
			w.spawnParticles(Po.de("faisca", 0xBFE8FF, 1), pos.getX() + 0.5, pos.getY() + 0.9, pos.getZ() + 0.5, 22, 0.3, 0.4, 0.3, 0.05);
		});
		entra.setStack(0, ItemStack.EMPTY);
	}

	@Override
	public ItemStack quickMove(PlayerEntity p, int i) {
		Slot slot = slots.get(i);
		if (!slot.hasStack()) return ItemStack.EMPTY;
		ItemStack s = slot.getStack(), antes = s.copy();
		if (i == 0) {
			if (!insertItem(s, 3, slots.size(), true)) return ItemStack.EMPTY;
			slot.onQuickTransfer(s, antes);
		} else if (i < 3) {
			if (!insertItem(s, 3, slots.size(), false)) return ItemStack.EMPTY;
		} else if (!Aparencia.serve(s) || !insertItem(s, 1, 3, false)) return ItemStack.EMPTY;
		if (s.isEmpty()) slot.setStack(ItemStack.EMPTY);
		else slot.markDirty();
		if (s.getCount() == antes.getCount()) return ItemStack.EMPTY;
		slot.onTakeItem(p, antes);
		return antes;
	}

	@Override
	public boolean canInsertIntoSlot(ItemStack s, Slot slot) {
		return slot.inventory != saida && super.canInsertIntoSlot(s, slot);
	}

	@Override
	public void onClosed(PlayerEntity p) {
		super.onClosed(p);
		contexto.run((m, pos) -> dropInventory(p, entra));
	}

	@Override
	public boolean canUse(PlayerEntity p) {
		return canUse(contexto, p, Registries.BLOCK.get(SwordMasters.id("espelho_aparencias")));
	}
}
