package com.swordmasters.equipamento;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;

/** Os 15 espaços de artefato ao lado da armadura. Cada jogador tem o seu, salvo junto com ele. */
public class ArtefatosInventory extends SimpleInventory {
	public static final int COLUNAS = 3, LINHAS = 5, TAMANHO = COLUNAS * LINHAS;

	/** Todo jogador carrega um destes; quem põe é o PlayerEntityMixin. */
	public interface Dono {
		ArtefatosInventory swordmasters$artefatos();
	}

	/** O que não coube mais quando a aba encolheu; volta para o inventário assim que der. */
	public final java.util.List<ItemStack> sobra = new java.util.ArrayList<>();

	public ArtefatosInventory() {
		super(TAMANHO);
	}

	public static ArtefatosInventory de(PlayerEntity p) {
		return ((Dono) p).swordmasters$artefatos();
	}

	public static boolean eh(ItemStack s) {
		var id = Registries.ITEM.getId(s.getItem());
		return id.getNamespace().equals(com.swordmasters.SwordMasters.MOD_ID) && id.getPath().startsWith("art_");
	}

	/** Repetido não soma, então também não ocupa espaço. */
	public boolean cabe(ItemStack s) {
		return eh(s) && count(s.getItem()) == 0;
	}

	/** Põe no primeiro espaço vazio; devolve false se não couber. */
	public boolean guardar(ItemStack s) {
		if (!cabe(s)) return false;
		for (int i = 0; i < size(); i++) if (getStack(i).isEmpty()) {
			setStack(i, s.split(1));
			return true;
		}
		return false;
	}

	/** Lê o que foi salvo, mesmo de quando a aba tinha 32 espaços. */
	public void carregar(java.util.List<ItemStack> l) {
		clear();
		sobra.clear();
		for (int i = 0; i < Math.min(size(), l.size()); i++) setStack(i, l.get(i));
		for (int i = size(); i < l.size(); i++) if (!l.get(i).isEmpty() && !guardar(l.get(i))) sobra.add(l.get(i));
	}

	/** Tudo que precisa ser salvo, com a sobra no fim. */
	public net.minecraft.util.collection.DefaultedList<ItemStack> tudo() {
		var l = net.minecraft.util.collection.DefaultedList.ofSize(64, ItemStack.EMPTY);
		for (int i = 0; i < size(); i++) l.set(i, getStack(i));
		for (int i = 0; i < Math.min(sobra.size(), 64 - size()); i++) l.set(size() + i, sobra.get(i));
		return l;
	}

	/** Devolve a sobra ao jogador e diz quantos foram. */
	public int devolver(PlayerEntity p) {
		int n = sobra.size();
		for (ItemStack s : sobra) if (!p.getInventory().insertStack(s)) p.dropItem(s, false);
		sobra.clear();
		return n;
	}

	public void soltarTudo(PlayerEntity p) {
		for (int i = 0; i < size(); i++) {
			ItemStack s = removeStack(i);
			if (!s.isEmpty()) p.dropItem(s, true, false);
		}
	}
}
