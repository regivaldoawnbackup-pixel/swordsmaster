package com.swordmasters.mochila;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.item.ItemStack;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.recipe.RawShapedRecipe;
import net.minecraft.recipe.RecipeSerializer;
import net.minecraft.recipe.ShapedRecipe;
import net.minecraft.recipe.book.CraftingRecipeCategory;
import net.minecraft.recipe.input.CraftingRecipeInput;
import net.minecraft.registry.RegistryWrapper;

/** Melhoria na bancada comum: a mochila nova já vem com tudo o que a antiga guardava. */
public class MochilaRecipe extends ShapedRecipe {
	public static final RecipeSerializer<MochilaRecipe> LEITOR = new Leitor();
	private final RawShapedRecipe formato;
	private final ItemStack resultado;

	MochilaRecipe(RawShapedRecipe formato, ItemStack resultado) {
		super("mochila", CraftingRecipeCategory.EQUIPMENT, formato, resultado, true);
		this.formato = formato;
		this.resultado = resultado;
	}

	@Override
	public ItemStack craft(CraftingRecipeInput e, RegistryWrapper.WrapperLookup r) {
		for (ItemStack s : e.getStacks()) if (Mochilas.eh(s)) return s.copyComponentsToNewStack(resultado.getItem(), 1);
		return resultado.copy();
	}

	@Override
	public RecipeSerializer<?> getSerializer() {
		return LEITOR;
	}

	private static final class Leitor implements RecipeSerializer<MochilaRecipe> {
		private static final MapCodec<MochilaRecipe> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
				RawShapedRecipe.CODEC.forGetter(q -> q.formato),
				ItemStack.VALIDATED_CODEC.fieldOf("result").forGetter(q -> q.resultado)).apply(i, MochilaRecipe::new));
		private static final PacketCodec<RegistryByteBuf, MochilaRecipe> REDE = PacketCodec.tuple(
				RawShapedRecipe.PACKET_CODEC, q -> q.formato, ItemStack.PACKET_CODEC, q -> q.resultado, MochilaRecipe::new);

		@Override
		public MapCodec<MochilaRecipe> codec() {
			return CODEC;
		}

		@Override
		public PacketCodec<RegistryByteBuf, MochilaRecipe> packetCodec() {
			return REDE;
		}
	}
}
