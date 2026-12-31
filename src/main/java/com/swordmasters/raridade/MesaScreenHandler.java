package com.swordmasters.raridade;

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

/** As duas bancadas: criação tem dois iguais e uma gema; infusão tem a peça, a pedra, a gema e as barras. */
public class MesaScreenHandler extends ScreenHandler {
	public static final ScreenHandlerType<MesaScreenHandler> CRIACAO = new ScreenHandlerType<>((id, inv) -> new MesaScreenHandler(false, id, inv, ScreenHandlerContext.EMPTY), FeatureFlags.VANILLA_FEATURES);
	public static final ScreenHandlerType<MesaScreenHandler> INFUSAO = new ScreenHandlerType<>((id, inv) -> new MesaScreenHandler(true, id, inv, ScreenHandlerContext.EMPTY), FeatureFlags.VANILLA_FEATURES);
	private static final int[][] ONDE_CRIA = {{30, 23}, {30, 49}, {66, 36}}, ONDE_INF = {{22, 31}, {50, 20}, {70, 20}, {60, 42}};
	public final boolean infunde;
	private final int n;
	private final ScreenHandlerContext contexto;
	private final SimpleInventory saida = new SimpleInventory(1);
	private final SimpleInventory entra;

	public MesaScreenHandler(boolean infunde, int id, PlayerInventory inv, ScreenHandlerContext contexto) {
		super(infunde ? INFUSAO : CRIACAO, id);
		this.infunde = infunde;
		this.contexto = contexto;
		int[][] onde = infunde ? ONDE_INF : ONDE_CRIA;
		n = onde.length;
		entra = new SimpleInventory(n) {
			@Override
			public void markDirty() {
				super.markDirty();
				onContentChanged(this);
			}
		};
		addSlot(new Slot(saida, 0, 128, infunde ? 30 : 34) {
			@Override
			public boolean canInsert(ItemStack s) {
				return false;
			}

			@Override
			public void onTakeItem(PlayerEntity p, ItemStack s) {
				pronto(p, s);
				super.onTakeItem(p, s);
			}
		});
		for (int i = 0; i < n; i++) {
			int k = i;
			addSlot(new Slot(entra, i, onde[i][0], onde[i][1]) {
				@Override
				public boolean canInsert(ItemStack s) {
					return aceita(k, s);
				}
			});
		}
		for (int l = 0; l < 3; l++) for (int c = 0; c < 9; c++) addSlot(new Slot(inv, c + l * 9 + 9, 8 + c * 18, 84 + l * 18));
		for (int c = 0; c < 9; c++) addSlot(new Slot(inv, c, 8 + c * 18, 142));
	}

	public static void registrar() {
		Registry.register(Registries.SCREEN_HANDLER, SwordMasters.id("criacao"), CRIACAO);
		Registry.register(Registries.SCREEN_HANDLER, SwordMasters.id("infusao"), INFUSAO);
	}

	private boolean aceita(int i, ItemStack s) {
		if (!infunde) return i < 2 ? Criacao.serve(s) : Criacao.gema(s);
		return switch (i) {
			case 0 -> Infusao.serve(s);
			case 1 -> Infusao.pedra(s) != null;
			case 2 -> Registries.ITEM.getId(s.getItem()).getPath().startsWith("joia_");
			default -> Registries.ITEM.getId(s.getItem()).getPath().startsWith("barra_");
		};
	}

	/** O que está em cada espaço, para a tela escrever o que falta. */
	public ItemStack em(int i) {
		return slots.get(i + 1).getStack();
	}

	public ItemStack feito() {
		return slots.get(0).getStack();
	}

	private ItemStack conta() {
		return infunde ? Infusao.fazer(entra.getStack(0), entra.getStack(1), entra.getStack(2), entra.getStack(3)) : Criacao.fazer(entra.getStack(0), entra.getStack(1), entra.getStack(2));
	}

	@Override
	public void onContentChanged(Inventory qual) {
		contexto.run((m, pos) -> {
			if (m.isClient) return;
			saida.setStack(0, conta());
			sendContentUpdates();
		});
	}

	private void pronto(PlayerEntity p, ItemStack s) {
		if (p.getWorld().isClient) return;
		s.onCraftByPlayer(p.getWorld(), p, s.getCount());
		// tira tudo de uma vez, para a conta não se refazer no meio
		for (int i = 0; i < n; i++) entra.getHeldStacks().get(i).decrement(infunde && i == 3 ? Infusao.BARRAS : 1);
		if (infunde) Missoes.anotar(p, "infusao");
		contexto.run((m, pos) -> {
			if (!(m instanceof ServerWorld w)) return;
			Raridade r = infunde ? Infusao.de(s).stream().map(x -> Raridade.de(x.r())).max(java.util.Comparator.naturalOrder()).orElse(Raridade.COMUM) : Raridade.de(s);
			int cor = r == null ? 0xFFFFFF : r.cor, forte = r == null ? 1 : r.numero();
			w.playSound(null, pos, infunde ? com.swordmasters.Sons.no(SoundEvents.BLOCK_ENCHANTMENT_TABLE_USE) : com.swordmasters.Sons.no(SoundEvents.BLOCK_SMITHING_TABLE_USE), SoundCategory.BLOCKS, 1, 0.8f + forte * 0.08f);
			w.playSound(null, pos, com.swordmasters.Sons.no(SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME), SoundCategory.BLOCKS, 1.5f, 0.6f + forte * 0.15f);
			w.spawnParticles(Po.de("faisca", cor, 1.2f), pos.getX() + 0.5, pos.getY() + 1.1, pos.getZ() + 0.5, 6 + forte * 5, 0.25, 0.15, 0.25, 0.08);
			w.spawnParticles(Po.de("runa", cor, 1.1f), pos.getX() + 0.5, pos.getY() + 1.1, pos.getZ() + 0.5, 3 + forte * 3, 0.3, 0.2, 0.3, 0.04);
			if (forte >= 6) w.playSound(null, pos, com.swordmasters.Sons.de("vitoria"), SoundCategory.BLOCKS, 0.7f, 1.1f);
		});
		entra.markDirty();
	}

	@Override
	public ItemStack quickMove(PlayerEntity p, int i) {
		Slot slot = slots.get(i);
		if (!slot.hasStack()) return ItemStack.EMPTY;
		ItemStack s = slot.getStack(), antes = s.copy();
		int mochila = n + 1, fim = slots.size();
		if (i == 0) {
			if (!insertItem(s, mochila, fim, true)) return ItemStack.EMPTY;
			slot.onQuickTransfer(s, antes);
		} else if (i < mochila) {
			if (!insertItem(s, mochila, fim, false)) return ItemStack.EMPTY;
		} else if (!paraDentro(s)) return ItemStack.EMPTY;
		if (s.isEmpty()) slot.setStack(ItemStack.EMPTY);
		else slot.markDirty();
		if (s.getCount() == antes.getCount()) return ItemStack.EMPTY;
		slot.onTakeItem(p, antes);
		if (i == 0 && !s.isEmpty()) p.dropItem(s, false); // só coube uma parte do que saiu
		return antes;
	}

	/** Na criação, uma pilha se divide entre os dois lados. */
	private boolean paraDentro(ItemStack s) {
		if (!infunde && aceita(0, s) && !em(0).isEmpty() == !em(1).isEmpty() && s.getCount() > 1 && (em(0).isEmpty() || em(0).isOf(s.getItem()) && em(1).isOf(s.getItem()))) {
			ItemStack meia = s.split(s.getCount() / 2);
			insertItem(meia, 1, 2, false);
			s.increment(meia.getCount());
			return insertItem(s, 2, 3, false) || true;
		}
		for (int i = 0; i < n; i++) if (aceita(i, s) && insertItem(s, i + 1, i + 2, false)) return true;
		return false;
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
		return canUse(contexto, p, Registries.BLOCK.get(SwordMasters.id(infunde ? "bancada_infusao" : "bancada_criacao")));
	}
}
