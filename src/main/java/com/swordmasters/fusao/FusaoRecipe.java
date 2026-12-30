package com.swordmasters.fusao;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.swordmasters.EspadaItem;
import com.swordmasters.SwordMasters;
import com.swordmasters.equipamento.ArmaduraItem;
import com.swordmasters.equipamento.Bonus;
import com.swordmasters.equipamento.Equipamentos;
import net.minecraft.item.ItemStack;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.recipe.Ingredient;
import net.minecraft.recipe.RawShapedRecipe;
import net.minecraft.recipe.Recipe;
import net.minecraft.recipe.RecipeSerializer;
import net.minecraft.recipe.RecipeType;
import net.minecraft.recipe.input.CraftingRecipeInput;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.world.World;

/** Receita com formato, feita só na Bancada de Fusão. */
public record FusaoRecipe(RawShapedRecipe formato, ItemStack resultado) implements Recipe<CraftingRecipeInput> {
	@Override
	public boolean matches(CraftingRecipeInput entrada, World mundo) {
		return formato.matches(entrada);
	}

	/** A espada melhorada mantém os encantamentos, o nome e o desgaste da anterior. */
	@Override
	public ItemStack craft(CraftingRecipeInput entrada, RegistryWrapper.WrapperLookup registros) {
		if (resultado.getItem() instanceof EspadaItem)
			for (ItemStack s : entrada.getStacks())
				if (s.getItem() instanceof EspadaItem) return s.copyComponentsToNewStack(resultado.getItem(), resultado.getCount());
		if (resultado.getItem() instanceof com.swordmasters.classe.ReliquiaItem)
			for (ItemStack s : entrada.getStacks())
				if (s.getItem() instanceof com.swordmasters.classe.ReliquiaItem) return s.copyComponentsToNewStack(resultado.getItem(), 1);
		if (resultado.getItem() instanceof ArmaduraItem a) return armadura(entrada, a);
		return resultado.copy();
	}

	/** A peça guarda o que tinha e passa a lembrar com que elemento foi fundida. */
	private ItemStack armadura(CraftingRecipeInput entrada, ArmaduraItem a) {
		ItemStack r = resultado.copy();
		String par = "";
		for (ItemStack s : entrada.getStacks()) {
			if (s.getItem() instanceof ArmaduraItem) r = s.copyComponentsToNewStack(a, 1);
			String q = Bonus.parDaFusao(s, a.grupo);
			if (!q.isEmpty()) par = q;
		}
		if (!par.isEmpty()) r.set(Equipamentos.PAR, par);
		return r;
	}

	@Override
	public boolean fits(int largura, int altura) {
		return largura >= formato.getWidth() && altura >= formato.getHeight();
	}

	@Override
	public ItemStack getResult(RegistryWrapper.WrapperLookup registros) {
		return resultado;
	}

	@Override
	public DefaultedList<Ingredient> getIngredients() {
		return formato.getIngredients();
	}

	@Override
	public ItemStack createIcon() {
		return new ItemStack(Registries.ITEM.get(SwordMasters.id("bancada_fusao")));
	}

	/** Fora do livro de receitas, que não conhece esta bancada. */
	@Override
	public boolean isIgnoredInRecipeBook() {
		return true;
	}

	@Override
	public RecipeSerializer<?> getSerializer() {
		return Fusao.LEITOR;
	}

	@Override
	public RecipeType<?> getType() {
		return Fusao.TIPO;
	}

	static final class Leitor implements RecipeSerializer<FusaoRecipe> {
		private static final MapCodec<FusaoRecipe> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
				RawShapedRecipe.CODEC.forGetter(FusaoRecipe::formato),
				ItemStack.VALIDATED_CODEC.fieldOf("result").forGetter(FusaoRecipe::resultado)
		).apply(i, FusaoRecipe::new));
		private static final PacketCodec<RegistryByteBuf, FusaoRecipe> REDE = PacketCodec.tuple(
				RawShapedRecipe.PACKET_CODEC, FusaoRecipe::formato, ItemStack.PACKET_CODEC, FusaoRecipe::resultado, FusaoRecipe::new);

		@Override
		public MapCodec<FusaoRecipe> codec() {
			return CODEC;
		}

		@Override
		public PacketCodec<RegistryByteBuf, FusaoRecipe> packetCodec() {
			return REDE;
		}
	}
}
