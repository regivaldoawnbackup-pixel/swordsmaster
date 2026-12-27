package com.swordmasters.cliente.jei;

import com.swordmasters.SwordMasters;
import com.swordmasters.cliente.AbaArtefatos;
import com.swordmasters.cliente.Estado;
import com.swordmasters.equipamento.ArtefatoSlot;
import com.swordmasters.equipamento.Equipamentos;
import com.swordmasters.fusao.Fusao;
import com.swordmasters.fusao.FusaoRecipe;
import com.swordmasters.mundo.Tesouro;
import com.swordmasters.nivel.Ficha;
import com.swordmasters.nivel.Missoes;
import com.swordmasters.vila.Pedidos;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.handlers.IGuiContainerHandler;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.util.math.Rect2i;
import net.minecraft.entity.EntityType;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.recipe.RecipeEntry;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.List;

/** Com o JEI instalado, as missões, os pedidos da vila e as fusões aparecem nele. Só é carregada se ele existir. */
public final class Jei implements IModPlugin {
	/** Uma missão do mod ou um pedido de um ofício da vila. */
	public record Tarefa(Missoes.Missao missao, String quem, int etapa, Pedidos.Pedido pedido) {
		boolean feita(Ficha f) {
			return missao != null ? f.feitas.contains(missao.id()) : Pedidos.etapa(f, quem) > etapa;
		}

		boolean atual(Ficha f) {
			return missao != null ? missao == Missoes.proxima(f) : Pedidos.etapa(f, quem) == etapa;
		}

		Text nome() {
			return missao != null ? missao.nome() : tr("ped." + quem + "." + etapa);
		}

		Text parte() {
			return missao != null ? tr("capitulo." + missao.capitulo()) : Text.translatable("entity.minecraft.villager." + quem);
		}

		Text como() {
			return missao != null ? missao.como() : pedido.como();
		}

		List<Missoes.Premio> premios() {
			return missao != null ? missao.premios() : pedido.premios();
		}
	}

	static final RecipeType<Tarefa> MISSOES = RecipeType.create(SwordMasters.MOD_ID, "missoes", Tarefa.class);
	static final RecipeType<RecipeEntry<FusaoRecipe>> FUSAO = RecipeType.createRecipeHolderType(SwordMasters.id("fusao"));
	private static final List<Tarefa> TODAS = new ArrayList<>();
	private static IJeiRuntime jogo;
	private static CategoriaMissoes categoria;

	private static Text tr(String k, Object... a) {
		return Text.translatable("swordmasters." + k, a);
	}

	private static ItemStack item(String n) {
		return new ItemStack(Registries.ITEM.get(SwordMasters.id(n)));
	}

	/** Abre as missões no JEI, com a que falta fazer na frente. Devolve false se ele ainda não estiver pronto. */
	public static boolean abrir() {
		if (jogo == null || categoria == null) return false;
		Ficha f = Estado.ficha;
		List<Tarefa> l = new ArrayList<>(TODAS);
		l.sort(java.util.Comparator.comparingInt(t -> t.atual(f) ? t.missao != null ? 0 : 1 : t.feita(f) ? 3 : 2));
		jogo.getRecipesGui().showRecipes(categoria, l, List.of());
		return true;
	}

	@Override
	public Identifier getPluginUid() {
		return SwordMasters.id("jei");
	}

	@Override
	public void onRuntimeAvailable(IJeiRuntime j) {
		jogo = j;
	}

	@Override
	public void onRuntimeUnavailable() {
		jogo = null;
	}

	@Override
	public void registerCategories(IRecipeCategoryRegistration r) {
		IGuiHelper g = r.getJeiHelpers().getGuiHelper();
		categoria = new CategoriaMissoes(g);
		r.addRecipeCategories(categoria, new CategoriaFusao(g));
	}

	@Override
	public void registerRecipes(IRecipeRegistration r) {
		TODAS.clear();
		for (Missoes.Missao m : Missoes.TODAS) if (m.pronta()) TODAS.add(new Tarefa(m, "", 0, null));
		Pedidos.TODOS.forEach((q, l) -> {
			for (int i = 0; i < l.size(); i++) TODAS.add(new Tarefa(null, q, i, l.get(i)));
		});
		r.addRecipes(MISSOES, List.copyOf(TODAS));
		var mundo = MinecraftClient.getInstance().world;
		if (mundo != null) r.addRecipes(FUSAO, mundo.getRecipeManager().listAllOfType(Fusao.TIPO));
		// de onde vem cada artefato e cada item da masmorra
		for (Item a : Equipamentos.ARTEFATOS) {
			String k = Registries.ITEM.getId(a).getPath().substring(4);
			r.addIngredientInfo(new ItemStack(a), VanillaTypes.ITEM_STACK, tr("art." + k), Text.literal(" "), tr("arte.cai", tr("art." + k + ".onde")));
		}
		for (Item a : com.swordmasters.mundo.ItemMundo.MATERIAIS) r.addIngredientInfo(new ItemStack(a), VanillaTypes.ITEM_STACK, tr("item." + Registries.ITEM.getId(a).getPath() + ".onde"));
		for (Item a : Tesouro.ITENS) {
			String k = Registries.ITEM.getId(a).getPath();
			r.addIngredientInfo(new ItemStack(a), VanillaTypes.ITEM_STACK, tr("item." + k), Text.literal(" "), tr("item." + k + ".onde"));
		}
	}

	@Override
	public void registerRecipeCatalysts(IRecipeCatalystRegistration r) {
		r.addRecipeCatalyst(item("quadro_caca"), MISSOES);
		r.addRecipeCatalyst(item("bancada_fusao"), FUSAO);
	}

	/** A lista do JEI abre espaço para a aba de artefatos. */
	@Override
	public void registerGuiHandlers(IGuiHandlerRegistration r) {
		r.addGuiContainerHandler(InventoryScreen.class, new IGuiContainerHandler<>() {
			@Override
			public List<Rect2i> getGuiExtraAreas(InventoryScreen t) {
				int[] c = AbaArtefatos.canto();
				return ArtefatoSlot.escondido || c == null ? List.of() : List.of(new Rect2i(c[0], c[1], ArtefatoSlot.LARGURA, ArtefatoSlot.ALTURA));
			}
		});
	}

	private static final class CategoriaMissoes implements IRecipeCategory<Tarefa> {
		private static final int L = 168, A = 94;
		private final IDrawable icone;

		CategoriaMissoes(IGuiHelper g) {
			icone = g.createDrawableItemStack(item("pergaminho_xp"));
		}

		@Override
		public RecipeType<Tarefa> getRecipeType() {
			return MISSOES;
		}

		@Override
		public Text getTitle() {
			return tr("jei.missoes");
		}

		@Override
		public int getWidth() {
			return L;
		}

		@Override
		public int getHeight() {
			return A;
		}

		@Override
		public IDrawable getIcon() {
			return icone;
		}

		@Override
		public Identifier getRegistryName(Tarefa t) {
			return SwordMasters.id(t.missao != null ? "missao/" + t.missao.id() : "pedido/" + t.quem + "_" + t.etapa);
		}

		@Override
		public void setRecipe(IRecipeLayoutBuilder b, Tarefa t, IFocusGroup f) {
			if (t.pedido != null) {
				ItemStack s = ItemStack.EMPTY;
				if (t.pedido.tipo().equals("traz")) s = new ItemStack(com.swordmasters.vila.Oficios.item(t.pedido.alvo()), t.pedido.n());
				else if (t.pedido.tipo().equals("mata")) {
					String a = t.pedido.alvo();
					EntityType<?> e = Registries.ENTITY_TYPE.get(a.startsWith(":") ? Identifier.ofVanilla(a.substring(1)) : SwordMasters.id(a));
					SpawnEggItem ovo = SpawnEggItem.forEntity(e);
					if (ovo != null) s = new ItemStack(ovo, t.pedido.n());
				}
				if (!s.isEmpty()) b.addInputSlot(3, A - 19).setStandardSlotBackground().addItemStack(s);
			}
			int x = L - 19;
			for (int i = t.premios().size() - 1; i >= 0; i--, x -= 19) b.addOutputSlot(x, A - 19).setStandardSlotBackground().addItemStack(t.premios().get(i).pilha());
		}

		@Override
		public void draw(Tarefa t, IRecipeSlotsView v, DrawContext c, double mx, double my) {
			TextRenderer l = MinecraftClient.getInstance().textRenderer;
			Ficha f = Estado.ficha;
			boolean feita = t.feita(f), atual = t.atual(f);
			c.drawGuiTexture(Identifier.ofVanilla(feita ? "widget/checkbox_selected" : "widget/checkbox"), 1, 1, 12, 12);
			c.drawText(l, t.nome(), 17, 2, feita ? 0x1E6B1E : atual ? 0x9A5A00 : 0x2B2B2B, false);
			c.drawText(l, t.parte(), 17, 12, 0x7A6A55, false);
			if (atual) {
				Text a = tr("jei.agora");
				c.drawText(l, a, L - 2 - l.getWidth(a), 12, 0x9A5A00, false);
			}
			c.fill(0, 23, L, 24, 0x40000000);
			c.drawTextWrapped(l, t.como(), 2, 27, L - 4, 0x404040);
			Text p = tr("jei.premio");
			c.drawText(l, p, L - 4 - t.premios().size() * 19 - l.getWidth(p), A - 14, 0x7A6A55, false);
		}
	}

	private static final class CategoriaFusao implements IRecipeCategory<RecipeEntry<FusaoRecipe>> {
		private final IDrawable icone;

		CategoriaFusao(IGuiHelper g) {
			icone = g.createDrawableItemStack(item("bancada_fusao"));
		}

		@Override
		public RecipeType<RecipeEntry<FusaoRecipe>> getRecipeType() {
			return FUSAO;
		}

		@Override
		public Text getTitle() {
			return Text.translatable("block.swordmasters.bancada_fusao");
		}

		@Override
		public int getWidth() {
			return 116;
		}

		@Override
		public int getHeight() {
			return 54;
		}

		@Override
		public IDrawable getIcon() {
			return icone;
		}

		@Override
		public void setRecipe(IRecipeLayoutBuilder b, RecipeEntry<FusaoRecipe> e, IFocusGroup f) {
			var r = e.value();
			int w = r.formato().getWidth(), h = r.formato().getHeight();
			var l = r.getIngredients();
			for (int y = 0; y < 3; y++) for (int x = 0; x < 3; x++) {
				var s = b.addInputSlot(1 + x * 18, 1 + y * 18).setStandardSlotBackground();
				if (x < w && y < h && !l.get(x + y * w).isEmpty()) s.addIngredients(l.get(x + y * w));
			}
			b.addOutputSlot(95, 19).setOutputSlotBackground().addItemStack(r.resultado());
		}

		@Override
		public void createRecipeExtras(IRecipeExtrasBuilder b, RecipeEntry<FusaoRecipe> e, IFocusGroup f) {
			b.addRecipeArrow().setPosition(61, 19);
		}
	}
}
