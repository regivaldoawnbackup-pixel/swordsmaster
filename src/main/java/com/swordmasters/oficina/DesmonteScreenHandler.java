package com.swordmasters.oficina;

import com.swordmasters.Po;
import com.swordmasters.SwordMasters;
import com.swordmasters.nivel.Missoes;
import com.swordmasters.raridade.Raridade;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.resource.featuretoggle.FeatureFlags;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.ScreenHandlerContext;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.screen.slot.Slot;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;

import java.util.ArrayList;
import java.util.List;

/** Nove peças de um lado, o que elas viram do outro. Nada some sem apertar o botão. */
public class DesmonteScreenHandler extends ScreenHandler {
	public static final ScreenHandlerType<DesmonteScreenHandler> TIPO = new ScreenHandlerType<>((id, inv) -> new DesmonteScreenHandler(id, inv, ScreenHandlerContext.EMPTY), FeatureFlags.VANILLA_FEATURES);
	public static final int N = 9;
	private final SimpleInventory entra = new SimpleInventory(N), sai = new SimpleInventory(N);
	private final ScreenHandlerContext contexto;

	public DesmonteScreenHandler(int id, PlayerInventory inv, ScreenHandlerContext contexto) {
		super(TIPO, id);
		this.contexto = contexto;
		for (int i = 0; i < N; i++) addSlot(new Slot(entra, i, 11 + i % 3 * 18, 21 + i / 3 * 18) {
			@Override
			public boolean canInsert(ItemStack s) {
				return Desmonte.serve(s);
			}
		});
		for (int i = 0; i < N; i++) addSlot(new Slot(sai, i, 113 + i % 3 * 18, 21 + i / 3 * 18) {
			@Override
			public boolean canInsert(ItemStack s) {
				return false;
			}
		});
		for (int l = 0; l < 3; l++) for (int c = 0; c < 9; c++) addSlot(new Slot(inv, c + l * 9 + 9, 8 + c * 18, 84 + l * 18));
		for (int c = 0; c < 9; c++) addSlot(new Slot(inv, c, 8 + c * 18, 142));
	}

	/** Tudo o que sairia das peças colocadas, já empilhado. */
	public List<ItemStack> previa() {
		List<ItemStack> l = new ArrayList<>();
		for (int i = 0; i < N; i++) for (ItemStack s : Desmonte.de(slots.get(i).getStack())) juntar(l, s);
		return l;
	}

	private static void juntar(List<ItemStack> l, ItemStack s) {
		for (ItemStack x : l) if (ItemStack.areItemsAndComponentsEqual(x, s) && x.getCount() + s.getCount() <= x.getMaxCount()) {
			x.increment(s.getCount());
			return;
		}
		l.add(s.copy());
	}

	public boolean saidaVazia() {
		for (int i = N; i < N * 2; i++) if (slots.get(i).hasStack()) return false;
		return true;
	}

	/** Uma peça só some se tudo o que ela dá couber na saída. */
	@Override
	public boolean onButtonClick(PlayerEntity p, int qual) {
		if (qual != 0) return false;
		int feitas = 0, melhor = 1;
		for (int i = 0; i < N; i++) {
			ItemStack s = entra.getStack(i);
			List<ItemStack> da = Desmonte.de(s);
			if (da.isEmpty()) continue;
			SimpleInventory teste = new SimpleInventory(N);
			for (int k = 0; k < N; k++) teste.setStack(k, sai.getStack(k).copy());
			boolean cabe = true;
			for (ItemStack x : da) cabe &= teste.addStack(x.copy()).isEmpty();
			if (!cabe) break;
			for (int k = 0; k < N; k++) sai.setStack(k, teste.getStack(k));
			Raridade r = Raridade.de(s);
			if (r != null) melhor = Math.max(melhor, r.numero());
			entra.setStack(i, ItemStack.EMPTY);
			feitas++;
		}
		if (feitas == 0) return false;
		if (p.getWorld() instanceof ServerWorld) Missoes.anotar(p, "desmonte");
		int forte = melhor, quantas = feitas;
		contexto.run((m, pos) -> {
			if (!(m instanceof ServerWorld w)) return;
			int cor = Raridade.de(forte).cor;
			w.playSound(null, pos, com.swordmasters.Sons.no(SoundEvents.BLOCK_GRINDSTONE_USE), SoundCategory.BLOCKS, 0.9f, 0.9f);
			w.playSound(null, pos, com.swordmasters.Sons.no(SoundEvents.ENTITY_ITEM_BREAK), SoundCategory.BLOCKS, 0.7f, 0.8f);
			w.playSound(null, pos, com.swordmasters.Sons.no(SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME), SoundCategory.BLOCKS, 1.2f, 0.7f + forte * 0.12f);
			w.spawnParticles(Po.de("faisca", cor, 1.1f), pos.getX() + 0.5, pos.getY() + 1.05, pos.getZ() + 0.5, 8 + quantas * 4, 0.25, 0.12, 0.25, 0.12);
			w.spawnParticles(Po.de("brasa", 0xFF9A3C, 1), pos.getX() + 0.5, pos.getY() + 1.05, pos.getZ() + 0.5, 10, 0.25, 0.1, 0.25, 0.06);
		});
		sendContentUpdates();
		return true;
	}

	@Override
	public ItemStack quickMove(PlayerEntity p, int i) {
		Slot slot = slots.get(i);
		if (!slot.hasStack()) return ItemStack.EMPTY;
		ItemStack s = slot.getStack(), antes = s.copy();
		if (i < N * 2) {
			if (!insertItem(s, N * 2, slots.size(), true)) return ItemStack.EMPTY;
		} else if (!Desmonte.serve(s) || !insertItem(s, 0, N, false)) return ItemStack.EMPTY;
		if (s.isEmpty()) slot.setStack(ItemStack.EMPTY);
		else slot.markDirty();
		if (s.getCount() == antes.getCount()) return ItemStack.EMPTY;
		slot.onTakeItem(p, s);
		return antes;
	}

	@Override
	public void onClosed(PlayerEntity p) {
		super.onClosed(p);
		contexto.run((m, pos) -> {
			dropInventory(p, entra);
			dropInventory(p, sai);
		});
	}

	@Override
	public boolean canUse(PlayerEntity p) {
		return canUse(contexto, p, Registries.BLOCK.get(SwordMasters.id("bancada_desmonte")));
	}
}
