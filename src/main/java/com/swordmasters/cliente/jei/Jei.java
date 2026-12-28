package com.swordmasters.cliente.jei;

import com.swordmasters.SwordMasters;
import com.swordmasters.cliente.AbaArtefatos;
import com.swordmasters.cliente.Estado;
import com.swordmasters.equipamento.ArtefatoSlot;
import com.swordmasters.equipamento.Equipamentos;
import com.swordmasters.fusao.Fusao;
import com.swordmasters.fusao.FusaoRecipe;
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
	static final RecipeType<com.swordmasters.raridade.Criacao.Receita> CRIACAO = RecipeType.create(SwordMasters.MOD_ID, "criacao", com.swordmasters.raridade.Criacao.Receita.class);
	static final RecipeType<com.swordmasters.raridade.Infusao.Pedra> INFUSAO = RecipeType.create(SwordMasters.MOD_ID, "infusao", com.swordmasters.raridade.Infusao.Pedra.class);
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

	/** Abre as receitas de uma das bancadas novas; false se o JEI ainda não estiver pronto. */
	public static boolean abrirBancada(boolean infusao) {
		if (jogo == null) return false;
		jogo.getRecipesGui().showTypes(List.of(infusao ? INFUSAO : CRIACAO));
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
		r.addRecipeCategories(categoria, new CategoriaFusao(g), new CategoriaCriacao(g), new CategoriaInfusao(g),
				new Mais.CategoriaCaminho(g), new Mais.CategoriaQuedas(g), new Mais.CategoriaTrocas(g), new Mais.CategoriaDesmonte(g), new Mais.CategoriaUso(g));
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
		if (mundo != null) {
			r.addRecipes(FUSAO, mundo.getRecipeManager().listAllOfType(Fusao.TIPO));
			r.addRecipes(Mais.CAMINHO, Mais.caminhos(mundo.getRecipeManager(), mundo.getRegistryManager()));
		}
		r.addRecipes(Mais.QUEDAS, Mais.quedas());
		r.addRecipes(Mais.TROCAS, Mais.negocios());
		r.addRecipes(Mais.DESMONTE, Mais.desmontes());
		r.addRecipes(Mais.USOS, Mais.usos());
		r.addRecipes(CRIACAO, com.swordmasters.raridade.Criacao.todas());
		List<com.swordmasters.raridade.Infusao.Pedra> pedras = new ArrayList<>();
		for (String e : com.swordmasters.raridade.Raridade.PEDRAS) for (int k = 1; k <= 6; k++) pedras.add(new com.swordmasters.raridade.Infusao.Pedra(com.swordmasters.Elemento.de(e), k));
		r.addRecipes(INFUSAO, pedras);
		// para que serve cada coisa, e de onde vem o que não tem receita
		for (Item a : Equipamentos.ARTEFATOS) {
			String k = Registries.ITEM.getId(a).getPath().substring(4);
			r.addIngredientInfo(new ItemStack(a), VanillaTypes.ITEM_STACK, titulo("serve.titulo"), tr("art." + k), tr("dica.artefato"), Text.literal(" "), titulo("onde.titulo"), tr("arte.cai", tr("art." + k + ".onde")));
		}
		for (var g : com.swordmasters.guia.Serventia.grupos()) {
			List<Text> t = new ArrayList<>(List.of(titulo("serve.titulo"), g.serve()));
			if (g.onde()) t.addAll(List.of(Text.literal(" "), titulo("onde.titulo"), g.comoAchar()));
			r.addIngredientInfo(g.itens().stream().map(ItemStack::new).toList(), VanillaTypes.ITEM_STACK, t.toArray(Text[]::new));
		}
	}

	private static Text titulo(String k) {
		return tr(k).copy().formatted(net.minecraft.util.Formatting.BOLD);
	}

	/** Para os testes: os itens do mod que o JEI não explica, e os que se fabricam mas não mostram a receita. */
	public static List<String> conferir() {
		if (jogo == null) return List.of("o JEI não carregou");
		List<String> l = new ArrayList<>();
		var mundo = MinecraftClient.getInstance().world;
		java.util.Set<Item> feitos = new java.util.HashSet<>();
		for (RecipeEntry<?> e : mundo.getRecipeManager().values()) feitos.add(e.value().getResult(mundo.getRegistryManager()).getItem());
		var busca = jogo.getJeiHelpers().getFocusFactory();
		for (Item i : Registries.ITEM) {
			Identifier id = Registries.ITEM.getId(i);
			if (!id.getNamespace().equals(SwordMasters.MOD_ID)) continue;
			var c = jogo.getRecipeManager().createRecipeCategoryLookup().limitFocus(List.of(busca.createFocus(mezz.jei.api.recipe.RecipeIngredientRole.OUTPUT, VanillaTypes.ITEM_STACK, new ItemStack(i)))).get()
					.map(x -> x.getRecipeType().getUid().getPath()).toList();
			if (!c.contains("information")) l.add(id.getPath() + ": sem explicação");
			if (feitos.contains(i) && c.stream().noneMatch(x -> x.equals("fusao") || x.equals("crafting") || x.equals("smithing") || x.equals("stonecutting") || x.equals("furnace") || x.equals("smelting"))) l.add(id.getPath() + ": receita escondida " + c);
		}
		return l;
	}

	/** Abre as receitas de um item, ou o que se faz com ele. Com categoria, só as dela. */
	public static boolean abrirItem(String n, boolean uso, String categoria) {
		if (jogo == null) return false;
		var foco = jogo.getJeiHelpers().getFocusFactory().createFocus(uso ? mezz.jei.api.recipe.RecipeIngredientRole.INPUT : mezz.jei.api.recipe.RecipeIngredientRole.OUTPUT, VanillaTypes.ITEM_STACK, item(n));
		if (categoria.isEmpty()) jogo.getRecipesGui().show(foco);
		else return jogo.getRecipeManager().createRecipeCategoryLookup().limitFocus(List.of(foco)).get().filter(c -> c.getRecipeType().getUid().getPath().equals(categoria)).findFirst().map(c -> mostrar(c, foco)).orElse(false);
		return true;
	}

	private static <T> boolean mostrar(IRecipeCategory<T> c, mezz.jei.api.recipe.IFocus<ItemStack> foco) {
		var l = jogo.getRecipeManager().createRecipeLookup(c.getRecipeType()).limitFocus(List.of(foco)).get().toList();
		jogo.getRecipesGui().showRecipes(c, l, List.of(foco));
		return !l.isEmpty();
	}

	@Override
	public void registerRecipeCatalysts(IRecipeCatalystRegistration r) {
		r.addRecipeCatalyst(item("quadro_caca"), MISSOES, Mais.TROCAS);
		r.addRecipeCatalyst(item("mesa_arcana"), Mais.USOS, Mais.TROCAS);
		r.addRecipeCatalyst(item("lapidadora"), Mais.USOS, Mais.TROCAS);
		r.addRecipeCatalyst(item("sino_mercador"), Mais.TROCAS);
		r.addRecipeCatalyst(item("bancada_desmonte"), Mais.DESMONTE);
		r.addRecipeCatalyst(item("bancada_fusao"), FUSAO, Mais.CAMINHO, Mais.TROCAS);
		r.addRecipeCatalyst(item("bancada_criacao"), CRIACAO);
		r.addRecipeCatalyst(item("bancada_infusao"), INFUSAO);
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
		r.addGuiContainerHandler(com.swordmasters.cliente.MochilaScreen.class, new IGuiContainerHandler<>() {
			@Override
			public List<Rect2i> getGuiExtraAreas(com.swordmasters.cliente.MochilaScreen t) {
				return List.of(t.cantoDasAbas());
			}
		});
		// a seta de cada bancada abre as receitas dela
		r.addGuiContainerHandler(com.swordmasters.cliente.MesaScreen.class, new IGuiContainerHandler<>() {
			@Override
			public java.util.Collection<mezz.jei.api.gui.handlers.IGuiClickableArea> getGuiClickableAreas(com.swordmasters.cliente.MesaScreen t, double mx, double my) {
				boolean i = t.getScreenHandler().infunde;
				return List.of(mezz.jei.api.gui.handlers.IGuiClickableArea.createBasic(i ? 94 : 88, i ? 27 : 33, 22, 17, i ? INFUSAO : CRIACAO));
			}
		});
	}

	/** Duas iguais e uma gema. */
	private static final class CategoriaCriacao implements IRecipeCategory<com.swordmasters.raridade.Criacao.Receita> {
		private final IDrawable icone;

		CategoriaCriacao(IGuiHelper g) {
			icone = g.createDrawableItemStack(item("bancada_criacao"));
		}

		@Override
		public RecipeType<com.swordmasters.raridade.Criacao.Receita> getRecipeType() {
			return CRIACAO;
		}

		@Override
		public Text getTitle() {
			return Text.translatable("block.swordmasters.bancada_criacao");
		}

		@Override
		public int getWidth() {
			return 118;
		}

		@Override
		public int getHeight() {
			return 34;
		}

		@Override
		public IDrawable getIcon() {
			return icone;
		}

		@Override
		public void setRecipe(IRecipeLayoutBuilder b, com.swordmasters.raridade.Criacao.Receita t, IFocusGroup f) {
			b.addInputSlot(1, 1).setStandardSlotBackground().addItemStack(t.igual());
			b.addInputSlot(20, 1).setStandardSlotBackground().addItemStack(t.igual());
			b.addInputSlot(42, 1).setStandardSlotBackground().addItemStack(t.gema());
			b.addOutputSlot(97, 5).setOutputSlotBackground().addItemStack(t.saida());
		}

		@Override
		public void createRecipeExtras(IRecipeExtrasBuilder b, com.swordmasters.raridade.Criacao.Receita t, IFocusGroup f) {
			b.addRecipeArrow().setPosition(65, 1);
		}

		@Override
		public void draw(com.swordmasters.raridade.Criacao.Receita t, IRecipeSlotsView v, DrawContext c, double mx, double my) {
			var r = com.swordmasters.raridade.Raridade.de(t.saida());
			if (r != null) c.drawText(MinecraftClient.getInstance().textRenderer, Text.translatable("swordmasters.raridade." + r.numero()), 2, 24, escuro(r.cor), false);
		}
	}

	/** Uma pedra em qualquer arma ou armadura, com o que ela dá em cada uma. */
	private static final class CategoriaInfusao implements IRecipeCategory<com.swordmasters.raridade.Infusao.Pedra> {
		private final IDrawable icone;

		CategoriaInfusao(IGuiHelper g) {
			icone = g.createDrawableItemStack(item("bancada_infusao"));
		}

		@Override
		public RecipeType<com.swordmasters.raridade.Infusao.Pedra> getRecipeType() {
			return INFUSAO;
		}

		@Override
		public Text getTitle() {
			return Text.translatable("block.swordmasters.bancada_infusao");
		}

		@Override
		public int getWidth() {
			return 160;
		}

		@Override
		public int getHeight() {
			return 84;
		}

		@Override
		public IDrawable getIcon() {
			return icone;
		}

		private static List<ItemStack> pecas() {
			return List.of(item("espada_fogo_3"), item("peitoral_dragao_3"), item("arco_gelo"), item("elmo_luz_3"));
		}

		@Override
		public void setRecipe(IRecipeLayoutBuilder b, com.swordmasters.raridade.Infusao.Pedra t, IFocusGroup f) {
			b.addInputSlot(1, 1).setStandardSlotBackground().addItemStacks(pecas());
			b.addInputSlot(24, 1).setStandardSlotBackground().addItemStack(new ItemStack(t.item()));
			b.addInputSlot(43, 1).setStandardSlotBackground().addItemStack(new ItemStack(com.swordmasters.raridade.Raridade.joia(t.r())));
			b.addInputSlot(62, 1).setStandardSlotBackground().addItemStack(new ItemStack(com.swordmasters.raridade.Raridade.barra(t.r()), com.swordmasters.raridade.Infusao.BARRAS));
			// a saída fica fora da busca, para a espada de exemplo não listar as 78 pedras
			b.addSlot(mezz.jei.api.recipe.RecipeIngredientRole.RENDER_ONLY, 121, 1).setStandardSlotBackground().addItemStacks(pecas().stream().map(s -> com.swordmasters.raridade.Infusao.por(s, t)).toList());
		}

		@Override
		public void createRecipeExtras(IRecipeExtrasBuilder b, com.swordmasters.raridade.Infusao.Pedra t, IFocusGroup f) {
			b.addRecipeArrow().setPosition(88, 1);
		}

		@Override
		public void draw(com.swordmasters.raridade.Infusao.Pedra t, IRecipeSlotsView v, DrawContext c, double mx, double my) {
			TextRenderer l = MinecraftClient.getInstance().textRenderer;
			var r = com.swordmasters.raridade.Raridade.de(t.r());
			c.drawText(l, Text.translatable("swordmasters.raridade." + r.numero()), 2, 23, escuro(r.cor), false);
			Text a = tr("inf.arma", com.swordmasters.raridade.Infusao.texto(t, false)), b = tr("inf.armadura", com.swordmasters.raridade.Infusao.texto(t, true));
			c.drawTextWrapped(l, a, 2, 35, 157, 0x404040);
			c.drawTextWrapped(l, b, 2, 37 + l.getWrappedLinesHeight(a, 157), 157, 0x404040);
		}
	}

	/** A cor da raridade, mais escura para se ler no fundo claro. */
	static int escuro(int c) {
		int r = 0;
		for (int s = 16; s >= 0; s -= 8) r |= (int) ((c >> s & 255) * 0.6f) << s;
		return r;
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
