package com.swordmasters.equipamento;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;

/** Os 32 espaços de artefato ao lado da armadura. Cada jogador tem o seu, salvo junto com ele. */
public class ArtefatosInventory extends SimpleInventory {
	public static final int COLUNAS = 4, LINHAS = 8, TAMANHO = COLUNAS * LINHAS;

	/** Todo jogador carrega um destes; quem põe é o PlayerEntityMixin. */
	public interface Dono {
		ArtefatosInventory swordmasters$artefatos();
	}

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

	public void soltarTudo(PlayerEntity p) {
		for (int i = 0; i < size(); i++) {
			ItemStack s = removeStack(i);
			if (!s.isEmpty()) p.dropItem(s, true, false);
		}
	}
}
