package com.swordmasters.fusao;

import com.swordmasters.SwordMasters;
import net.minecraft.recipe.RecipeSerializer;
import net.minecraft.recipe.RecipeType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.resource.featuretoggle.FeatureFlags;
import net.minecraft.screen.ScreenHandlerType;

/** Registros da Bancada de Fusão. */
public final class Fusao {
	public static final RecipeType<FusaoRecipe> TIPO = new RecipeType<>() {
		@Override
		public String toString() {
			return "swordmasters:fusao";
		}
	};
	public static final RecipeSerializer<FusaoRecipe> LEITOR = new FusaoRecipe.Leitor();
	public static final ScreenHandlerType<FusaoScreenHandler> TELA =
			new ScreenHandlerType<>(FusaoScreenHandler::new, FeatureFlags.VANILLA_FEATURES);

	private Fusao() {}

	public static void registrar() {
		Registry.register(Registries.RECIPE_TYPE, SwordMasters.id("fusao"), TIPO);
		Registry.register(Registries.RECIPE_SERIALIZER, SwordMasters.id("fusao"), LEITOR);
		Registry.register(Registries.SCREEN_HANDLER, SwordMasters.id("fusao"), TELA);
	}
}
