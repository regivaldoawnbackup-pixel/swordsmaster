package com.swordmasters.cliente.jei;

import com.swordmasters.SwordMasters;
import com.swordmasters.fusao.Fusao;
import com.swordmasters.guia.Serventia;
import com.swordmasters.monstro.Especie;
import com.swordmasters.monstro.Monstros;
import com.swordmasters.mundo.Lugares;
import com.swordmasters.oficina.Desmonte;
import com.swordmasters.vila.Loja;
import com.swordmasters.vila.OficioBlock;
import com.swordmasters.vila.Oficios;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.IRecipeSlotBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.Item;
import net.minecraft.item.ItemConvertible;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.recipe.Ingredient;
import net.minecraft.recipe.Recipe;
import net.minecraft.recipe.RecipeEntry;
import net.minecraft.recipe.RecipeManager;
import net.minecraft.recipe.SmithingRecipe;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** O que o JEI não tem de fábrica: o caminho de cada arma, o saque das criaturas, as trocas, o desmonte e o que se usa em blocos. */
final class Mais {
	private static final int CINZA = 0x404040, CLARO = 0x7A6A55;

	private Mais() {}

	static Text tr(String k, Object... a) {
		return Text.translatable("swordmasters." + k, a);
	}

	private static ItemStack item(String n) {
		return new ItemStack(Registries.ITEM.get(SwordMasters.id(n)));
	}

	private static TextRenderer letra() {
		return MinecraftClient.getInstance().textRenderer;
	}

	private static void escrever(DrawContext c, Text t, int x, int y, int largo, int cor) {
		if (letra().getWidth(t) <= largo) c.drawText(letra(), t, x, y, cor, false);
		else c.drawTextWrapped(letra(), t, x, y, largo, cor);
	}

	/** Título, tamanho e ícone; cada categoria só diz o que põe dentro. */
	abstract static class Categoria<T> implements IRecipeCategory<T> {
		private final RecipeType<T> tipo;
		private final IDrawable icone;
		private final Text titulo;
		private final int largo, alto;

		Categoria(IGuiHelper g, RecipeType<T> tipo, String titulo, ItemConvertible icone, int largo, int alto) {
			this.tipo = tipo;
			this.icone = g.createDrawableItemStack(new ItemStack(icone));
			this.titulo = titulo.startsWith("block.") ? Text.translatable(titulo) : tr(titulo);
			this.largo = largo;
			this.alto = alto;
		}

		@Override
		public RecipeType<T> getRecipeType() {
			return tipo;
		}

		@Override
		public Text getTitle() {
			return titulo;
		}

		@Override
		public int getWidth() {
			return largo;
		}

		@Override
		public int getHeight() {
			return alto;
		}

		@Override
		public IDrawable getIcon() {
			return icone;
		}
	}

	// ---------- O caminho da peça, do nível I ao último ----------
	record Material(List<ItemStack> opcoes) {}

	record Passo(ItemStack sai, ItemStack antes, List<Material> pede, ItemStack onde) {}

	record Caminho(List<Passo> passos) {}

	static final RecipeType<Caminho> CAMINHO = RecipeType.create(SwordMasters.MOD_ID, "caminho", Caminho.class);
	private static final Pattern NIVEL = Pattern.compile("(.+?)(?:_(\\d))(_[a-z]+)?|(.+)");

	/** A família do item e o degrau dele: o nível vale dois, e ter um segundo elemento vale um. */
	private static Object[] degrau(Item i) {
		Identifier id = Registries.ITEM.getId(i);
		if (!id.getNamespace().equals(SwordMasters.MOD_ID) || i.getMaxCount() != 1) return null;
		Matcher m = NIVEL.matcher(id.getPath());
		if (!m.matches()) return null;
		return m.group(4) != null ? new Object[]{m.group(4), 2} : new Object[]{m.group(1), Integer.parseInt(m.group(2)) * 2 + (m.group(3) == null ? 0 : 1)};
	}

	private record Feito(RecipeEntry<?> de, Item base, int baseDegrau, List<Material> pede) {}

	private static String chave(Collection<ItemStack> l) {
		StringBuilder s = new StringBuilder();
		for (ItemStack i : l) s.append(Registries.ITEM.getRawId(i.getItem())).append(',');
		return s.toString();
	}

	/** Junta os ingredientes iguais e separa a peça que está sendo melhorada. */
	private static Feito ler(RecipeEntry<?> e, List<List<ItemStack>> entra, Object[] d) {
		Map<String, List<ItemStack>> junto = new LinkedHashMap<>();
		Map<String, Integer> quantos = new HashMap<>();
		Item base = null;
		int grau = 0;
		for (List<ItemStack> l : entra) {
			if (l.isEmpty()) continue;
			Object[] b = l.size() == 1 ? degrau(l.get(0).getItem()) : null;
			if (base == null && b != null && b[0].equals(d[0]) && (int) b[1] < (int) d[1]) {
				base = l.get(0).getItem();
				grau = (int) b[1];
				continue;
			}
			String k = chave(l);
			junto.putIfAbsent(k, l);
			quantos.merge(k, 1, Integer::sum);
		}
		List<Material> m = new ArrayList<>();
		junto.forEach((k, l) -> m.add(new Material(l.stream().map(s -> s.copyWithCount(quantos.get(k))).toList())));
		return new Feito(e, base, grau, m);
	}

	/** A receita de ferraria não mostra o que leva; aqui se pergunta item por item. */
	private static List<List<ItemStack>> ferraria(SmithingRecipe r, List<ItemStack> tudo) {
		List<List<ItemStack>> l = List.of(new ArrayList<>(), new ArrayList<>(), new ArrayList<>());
		for (ItemStack s : tudo) {
			if (r.testTemplate(s)) l.get(0).add(s);
			if (r.testBase(s)) l.get(1).add(s);
			if (r.testAddition(s)) l.get(2).add(s);
		}
		return l;
	}

	static List<Caminho> caminhos(RecipeManager m, RegistryWrapper.WrapperLookup reg) {
		Map<Item, List<RecipeEntry<?>>> de = new LinkedHashMap<>();
		for (RecipeEntry<?> e : m.values().stream().sorted(Comparator.comparing(x -> x.id().toString())).toList()) {
			Recipe<?> r = e.value();
			if (!e.id().getNamespace().equals(SwordMasters.MOD_ID)) continue;
			if (r.getType() != Fusao.TIPO && r.getType() != net.minecraft.recipe.RecipeType.CRAFTING && r.getType() != net.minecraft.recipe.RecipeType.SMITHING) continue;
			Item i = r.getResult(reg).getItem();
			if (degrau(i) != null) de.computeIfAbsent(i, k -> new ArrayList<>()).add(e);
		}
		List<ItemStack> tudo = Registries.ITEM.stream().map(ItemStack::new).toList();
		Map<Item, Feito> como = new LinkedHashMap<>();
		de.forEach((i, l) -> {
			// a mesma peça sai da Bancada de Fusão e da ferraria: basta mostrar uma
			boolean comum = l.stream().anyMatch(e -> !(e.value() instanceof SmithingRecipe));
			Feito melhor = null;
			for (RecipeEntry<?> e : l) {
				if (comum && e.value() instanceof SmithingRecipe) continue;
				List<List<ItemStack>> entra = e.value() instanceof SmithingRecipe s ? ferraria(s, tudo) : e.value().getIngredients().stream().map(Ingredient::getMatchingStacks).map(Arrays::asList).toList();
				Feito f = ler(e, entra, degrau(i));
				// a melhoria de verdade parte do degrau mais baixo; as outras só trocam o par
				if (melhor == null || f.base != null && (melhor.base == null || f.baseDegrau < melhor.baseDegrau)) melhor = f;
			}
			como.put(i, melhor);
		});
		Set<Item> meio = new HashSet<>();
		como.values().forEach(f -> {
			if (f.base != null) meio.add(f.base);
		});
		List<Caminho> l = new ArrayList<>();
		como.forEach((i, f) -> {
			if (f.base == null || meio.contains(i)) return;
			List<Passo> p = new ArrayList<>();
			for (Item q = i; q != null && p.size() < 9; ) {
				Feito g = como.get(q);
				if (g == null) {
					p.add(0, new Passo(new ItemStack(q), ItemStack.EMPTY, List.of(), ItemStack.EMPTY));
					break;
				}
				Recipe<?> r = g.de.value();
				p.add(0, new Passo(new ItemStack(q), g.base == null ? ItemStack.EMPTY : new ItemStack(g.base), g.pede,
						r.getType() == Fusao.TIPO ? item("bancada_fusao") : new ItemStack(r instanceof SmithingRecipe ? Items.SMITHING_TABLE : Items.CRAFTING_TABLE)));
				q = g.base;
			}
			l.add(new Caminho(p.size() > CategoriaCaminho.LINHAS ? List.copyOf(p.subList(p.size() - CategoriaCaminho.LINHAS, p.size())) : List.copyOf(p)));
		});
		return l;
	}

	static final class CategoriaCaminho extends Categoria<Caminho> {
		static final int LINHAS = 5, A = 21;

		CategoriaCaminho(IGuiHelper g) {
			super(g, CAMINHO, "jei.caminho", item("espada_fogo_5").getItem(), 168, LINHAS * A);
		}

		@Override
		public void setRecipe(IRecipeLayoutBuilder b, Caminho t, IFocusGroup f) {
			for (int i = 0; i < t.passos.size(); i++) {
				Passo p = t.passos.get(i);
				int y = 1 + i * A, x = 41;
				b.addOutputSlot(1, y).setStandardSlotBackground().addItemStack(p.sai);
				if (!p.antes.isEmpty()) {
					b.addSlot(RecipeIngredientRole.RENDER_ONLY, x, y).setStandardSlotBackground().addItemStack(p.antes);
					x += 19;
				}
				for (Material m : p.pede) {
					b.addInputSlot(x, y).setStandardSlotBackground().addItemStacks(m.opcoes);
					x += 19;
				}
				if (!p.onde.isEmpty()) b.addSlot(RecipeIngredientRole.RENDER_ONLY, 151, y).addItemStack(p.onde);
			}
		}

		@Override
		public void draw(Caminho t, IRecipeSlotsView v, DrawContext c, double mx, double my) {
			for (int i = 0; i < t.passos.size(); i++) {
				if (i > 0) c.fill(0, i * A - 2, 168, i * A - 1, 0x28000000);
				if (!t.passos.get(i).pede.isEmpty()) c.drawText(letra(), "=", 27, i * A + 5, CINZA, false);
			}
			// sobra espaço nas peças de poucos níveis: ali cabe para que ela serve
			var s = Serventia.de(t.passos.get(t.passos.size() - 1).sai.getItem());
			int y = t.passos.size() * A + 1;
			if (s != null && t.passos.size() < 3) c.drawTextWrapped(letra(), s.serve(), 2, y + 1, 164, CLARO);
		}
	}

	// ---------- O que cada criatura solta ----------
	record Cai(List<ItemStack> opcoes, int min, int max, Text nota) {}

	record Queda(Text nome, ItemStack ovo, float vida, List<Cai> itens) {}

	static final RecipeType<Queda> QUEDAS = RecipeType.create(SwordMasters.MOD_ID, "quedas", Queda.class);

	static List<Queda> quedas() {
		List<Queda> l = new ArrayList<>();
		for (Especie e : Monstros.ESPECIES.values()) {
			Identifier ovo = SwordMasters.id("ovo_" + e.id());
			List<Cai> c = new ArrayList<>();
			for (Especie.Saque s : e.saque()) c.add(new Cai(s.itens().stream().map(n -> item(n).copyWithCount(Math.max(1, s.max()))).toList(), s.min(), s.max(), s.itens().size() > 1 ? tr("jei.um_destes") : null));
			Identifier t = SwordMasters.id("trofeu_" + e.id().replace("soberano_2", "soberano"));
			if (e.chefe() && !e.id().equals("soberano") && Registries.ITEM.containsId(t)) c.add(new Cai(List.of(new ItemStack(Registries.ITEM.get(t))), 0, 1, tr("trofeu.dica")));
			if (Registries.ITEM.containsId(ovo) && !c.isEmpty()) l.add(new Queda(Text.translatable("entity.swordmasters." + e.id()), new ItemStack(Registries.ITEM.get(ovo)), e.vida(), c));
		}
		l.add(new Queda(Text.translatable("entity.minecraft.ender_dragon"), new ItemStack(Items.ENDER_DRAGON_SPAWN_EGG), 200, List.of(new Cai(List.of(item("dragonita").copyWithCount(26)), 12, 26, null))));
		l.add(new Queda(Text.translatable("entity.minecraft.wither"), new ItemStack(Items.WITHER_SPAWN_EGG), 300, List.of(new Cai(List.of(item("fragmento_wither").copyWithCount(26)), 12, 26, null))));
		return l;
	}

	static final class CategoriaQuedas extends Categoria<Queda> {
		CategoriaQuedas(IGuiHelper g) {
			super(g, QUEDAS, "jei.quedas", item("trofeu_mestre").getItem(), 160, 46);
		}

		@Override
		public void setRecipe(IRecipeLayoutBuilder b, Queda t, IFocusGroup f) {
			b.addInputSlot(1, 1).setStandardSlotBackground().addItemStack(t.ovo);
			int x = 1;
			for (Cai c : t.itens) {
				IRecipeSlotBuilder s = b.addOutputSlot(x, 27).setStandardSlotBackground().addItemStacks(c.opcoes);
				s.addRichTooltipCallback((v, d) -> {
					if (c.nota != null) d.add(c.nota);
					if (c.max > 1) d.add(tr("jei.quantos", Math.max(c.min, 1), c.max));
					if (c.min <= 0) d.add(tr("jei.as_vezes"));
				});
				x += 20;
			}
		}

		@Override
		public void draw(Queda t, IRecipeSlotsView v, DrawContext c, double mx, double my) {
			c.drawText(letra(), t.nome, 23, 1, CINZA, false);
			c.drawText(letra(), tr("jei.vida", (int) t.vida), 23, 11, CLARO, false);
		}
	}

	// ---------- Aldeões e mercador ----------
	record Negocio(ItemStack a, ItemStack b, List<ItemStack> sai, ItemStack onde, Text quem, Text nota) {}

	static final RecipeType<Negocio> TROCAS = RecipeType.create(SwordMasters.MOD_ID, "trocas", Negocio.class);

	static List<Negocio> negocios() {
		List<Negocio> l = new ArrayList<>();
		Map<String, String> bloco = Map.of("ferreiro_elemental", "bancada_fusao", "arcanista", "mesa_arcana", "cacador", "quadro_caca", "joalheiro", "lapidadora");
		Oficios.TROCAS.forEach((quem, t) -> t.forEach(q -> l.add(new Negocio(new ItemStack(Oficios.item(q.a()), q.na()), q.b().isEmpty() ? ItemStack.EMPTY : new ItemStack(Oficios.item(q.b()), q.nb()),
				List.of(new ItemStack(Oficios.item(q.sai()), q.n())), item(bloco.get(quem)), tr("jei.nivel", Text.translatable("entity.minecraft.villager." + quem), q.nivel()), Text.empty()))));
		ItemStack sino = item("sino_mercador");
		for (int i = 0; i < Loja.OFERTAS.size(); i++) {
			Loja.Oferta o = Loja.OFERTAS.get(i);
			boolean misterio = o.item().equals("artefato");
			l.add(new Negocio(item("moeda_alma").copyWithCount(o.preco()), ItemStack.EMPTY, misterio ? Loja.sorteaveis().stream().map(k -> item("art_" + k)).toList() : List.of(o.pilha()), sino, tr("jei.mercador"),
					misterio ? tr("loja.artefato") : tr(i < Loja.FIXAS ? "jei.vende_sempre" : "jei.vende_dia", o.vezes())));
		}
		for (Loja.Venda v : Loja.VENDAS) l.add(new Negocio(item(v.gema()).copyWithCount(v.n()), ItemStack.EMPTY, List.of(item("moeda_alma").copyWithCount(v.moedas())), sino, tr("jei.mercador"), tr("jei.compra")));
		return l;
	}

	static final class CategoriaTrocas extends Categoria<Negocio> {
		CategoriaTrocas(IGuiHelper g) {
			super(g, TROCAS, "jei.trocas", item("moeda_alma").getItem(), 168, 48);
		}

		@Override
		public void setRecipe(IRecipeLayoutBuilder b, Negocio t, IFocusGroup f) {
			b.addInputSlot(1, 1).setStandardSlotBackground().addItemStack(t.a);
			if (!t.b.isEmpty()) b.addInputSlot(20, 1).setStandardSlotBackground().addItemStack(t.b);
			b.addOutputSlot(72, 1).setStandardSlotBackground().addItemStacks(t.sai);
			b.addSlot(RecipeIngredientRole.RENDER_ONLY, 151, 1).addItemStack(t.onde);
		}

		@Override
		public void createRecipeExtras(IRecipeExtrasBuilder b, Negocio t, IFocusGroup f) {
			b.addRecipeArrow().setPosition(43, 1);
		}

		@Override
		public void draw(Negocio t, IRecipeSlotsView v, DrawContext c, double mx, double my) {
			c.drawText(letra(), t.quem, 2, 23, CINZA, false);
			escrever(c, t.nota, 2, 33, 166, CLARO);
		}
	}

	// ---------- Desmonte ----------
	record Desfaz(List<ItemStack> pecas, List<ItemStack> sai) {}

	static final RecipeType<Desfaz> DESMONTE = RecipeType.create(SwordMasters.MOD_ID, "desmonte", Desfaz.class);

	/** Peças que rendem a mesma coisa ficam na mesma página. */
	static List<Desfaz> desmontes() {
		Map<String, Desfaz> l = new LinkedHashMap<>();
		for (Item i : Registries.ITEM) {
			if (!Registries.ITEM.getId(i).getNamespace().equals(SwordMasters.MOD_ID)) continue;
			ItemStack s = new ItemStack(i);
			List<ItemStack> r = Desmonte.de(s);
			if (r.isEmpty()) continue;
			StringBuilder k = new StringBuilder();
			for (ItemStack q : r) k.append(q.getCount()).append(Registries.ITEM.getId(q.getItem()));
			l.computeIfAbsent(k.toString(), x -> new Desfaz(new ArrayList<>(), r)).pecas.add(s);
		}
		return List.copyOf(l.values());
	}

	static final class CategoriaDesmonte extends Categoria<Desfaz> {
		CategoriaDesmonte(IGuiHelper g) {
			super(g, DESMONTE, "block.swordmasters.bancada_desmonte", item("bancada_desmonte").getItem(), 160, 42);
		}

		@Override
		public void setRecipe(IRecipeLayoutBuilder b, Desfaz t, IFocusGroup f) {
			b.addInputSlot(1, 1).setStandardSlotBackground().addItemStacks(t.pecas);
			for (int i = 0; i < t.sai.size(); i++) b.addOutputSlot(53 + i * 19, 1).setStandardSlotBackground().addItemStack(t.sai.get(i));
		}

		@Override
		public void createRecipeExtras(IRecipeExtrasBuilder b, Desfaz t, IFocusGroup f) {
			b.addRecipeArrow().setPosition(24, 1);
		}

		@Override
		public void draw(Desfaz t, IRecipeSlotsView v, DrawContext c, double mx, double my) {
			escrever(c, tr("jei.desmonte"), 2, 23, 156, CLARO);
		}
	}

	// ---------- O que se usa clicando num bloco ----------
	record Uso(List<ItemStack> entra, ItemStack bloco, List<ItemStack> sai, Text diz) {}

	static final RecipeType<Uso> USOS = RecipeType.create(SwordMasters.MOD_ID, "uso", Uso.class);

	static List<Uso> usos() {
		List<Uso> l = new ArrayList<>();
		for (Item p : Lugares.PEDESTAIS) {
			String k = Registries.ITEM.getId(p).getPath().substring("pedestal_".length());
			l.add(new Uso(List.of(item("selo_" + k)), new ItemStack(p), List.of(item("ovo_" + k)), tr("jei.uso.pedestal")));
		}
		for (String g : OficioBlock.GEMAS) l.add(new Uso(List.of(item("gema_" + g).copyWithCount(OficioBlock.TROCA)), item("lapidadora"),
				OficioBlock.GEMAS.stream().filter(x -> !x.equals(g)).map(x -> item("gema_" + x)).toList(), tr("jei.uso.lapidadora")));
		l.add(new Uso(List.of(item("estilhaco_fenda")), item("tijolos_aco"), List.of(), tr("jei.uso.portal")));
		l.add(new Uso(List.of(new ItemStack(Items.LAPIS_LAZULI)), item("mesa_arcana"), List.of(), tr("jei.uso.mesa_arcana")));
		return l;
	}

	static final class CategoriaUso extends Categoria<Uso> {
		CategoriaUso(IGuiHelper g) {
			super(g, USOS, "jei.uso", item("pedestal_mestre").getItem(), 160, 42);
		}

		@Override
		public void setRecipe(IRecipeLayoutBuilder b, Uso t, IFocusGroup f) {
			b.addInputSlot(1, 1).setStandardSlotBackground().addItemStacks(t.entra);
			b.addInputSlot(34, 1).setStandardSlotBackground().addItemStack(t.bloco);
			if (!t.sai.isEmpty()) b.addOutputSlot(88, 1).setStandardSlotBackground().addItemStacks(t.sai);
		}

		@Override
		public void createRecipeExtras(IRecipeExtrasBuilder b, Uso t, IFocusGroup f) {
			if (!t.sai.isEmpty()) b.addRecipeArrow().setPosition(58, 1);
		}

		@Override
		public void draw(Uso t, IRecipeSlotsView v, DrawContext c, double mx, double my) {
			c.drawText(letra(), "+", 23, 5, CINZA, false);
			escrever(c, t.diz, 2, 23, 156, CLARO);
		}
	}
}
