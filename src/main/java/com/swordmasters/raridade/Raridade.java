package com.swordmasters.raridade;

import com.swordmasters.Dados;
import com.swordmasters.EspadaItem;
import com.swordmasters.Elemento;
import com.swordmasters.SwordMasters;
import com.swordmasters.classe.ReliquiaItem;
import com.swordmasters.equipamento.ArmaduraItem;
import com.swordmasters.equipamento.Bonus;
import com.swordmasters.lendario.TrindadeItem;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Rarity;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** As sete raridades do mod, de Comum a Divino, e a de cada item. */
public enum Raridade {
	COMUM(0xC8CCD4), INCOMUM(0x5BE06A), RARO(0x4FA3FF), ULTRA_RARO(0xB45CFF), LENDARIO(0xFFB92E), MITICO(0xFF3D5E), DIVINO(0xFFF2B8);

	public static final int TOPO = 7;

	/** O metal de cada raridade; o último não tem minério, é feito. */
	public static final String[] METAIS = {"cinzanio", "verdanio", "azuranio", "violanio", "douranio", "rubranio", "celestanio"};
	public static final int MINERIOS = 6;
	public static final String[] PEDRAS = {"terra", "vento", "agua", "veneno", "gelo", "fogo", "raio", "sangue", "luz", "sombra", "astral", "vazio", "caos"};
	/** Tudo que esta parte do mod cria, na ordem da aba do criativo. */
	public static final List<Item> ITENS = new ArrayList<>();
	private static final Map<String, Integer> LISTA = new HashMap<>();
	private static final Map<Item, Raridade> CACHE = new java.util.concurrent.ConcurrentHashMap<>();
	public final int cor;

	static {
		// materiais que já existiam
		String[] m = {"lua_errante_1", "lua_errante_2 graveto_divino elixir_vida elixir_mana", "lua_errante_3 poeira_alma laco_almas pergaminho_xp orbe_xp", "lua_errante_4 laminita espelho_almas primordita fragmento_wither chave_masmorra apito_almas berrante_guerra sino_mercador",
				"lua_errante_5 essencia coroa_vazia soberanita dragonita coracao_vida cristal_mana fragmento_pesadelo coracao_hidra nucleo_areia coroa_quebrada olho_devorador orbe_lunar ovo_dragonita elo_carcereiro lamina_vazio punhal_primordial cabo_mestre",
				"lua_errante_6 coracao_forja selo_forjador art_bigorna_eterna art_coroa_pesadelo", "lua_errante"};
		for (int i = 0; i < m.length; i++) for (String s : m[i].split(" ")) LISTA.put(s, i + 1);
	}

	Raridade(int cor) {
		this.cor = cor;
	}

	public static void registrar() {
		for (String l : Dados.linhas("raridades.txt")) {
			String[] c = l.split(" ");
			LISTA.put(c[0], Integer.parseInt(c[1]));
			if (c[0].startsWith("gema_")) continue; // as treze de sempre já estão registradas
			ITENS.add(Registry.register(Registries.ITEM, SwordMasters.id(c[0]), new ItemRaro(c[0], de(Integer.parseInt(c[1])))));
		}
		for (String m : List.of(METAIS).subList(0, MINERIOS)) for (String n : new String[]{"minerio_" + m, "minerio_" + m + "_profundo"}) LISTA.put(n, java.util.Arrays.asList(METAIS).indexOf(m) + 1);
	}

	/** De 1 a 7. */
	public static Raridade de(int n) {
		return values()[Math.clamp(n, 1, TOPO) - 1];
	}

	public int numero() {
		return ordinal() + 1;
	}

	public MutableText nome() {
		return Text.translatable("swordmasters.raridade." + numero()).withColor(cor);
	}

	/** Mais força para cada raridade. */
	public float vezes() {
		return new float[]{1, 1.5f, 2.2f, 3.2f, 4.5f, 6, 8.5f}[ordinal()];
	}

	/** A raridade de um item do mod, ou nulo se ele não entra no sistema (blocos comuns, ovos e itens de fora). */
	public static Raridade de(ItemStack s) {
		return s.isEmpty() ? null : CACHE.computeIfAbsent(s.getItem(), Raridade::ver);
	}

	private static Raridade ver(Item i) {
		var id = Registries.ITEM.getId(i);
		if (!id.getNamespace().equals(SwordMasters.MOD_ID)) return null;
		String n = id.getPath();
		if (LISTA.containsKey(n)) return de(LISTA.get(n));
		if (i instanceof BlockItem || n.startsWith("ovo_")) return null;
		if (i instanceof TrindadeItem) return DIVINO;
		if (i instanceof ReliquiaItem) return MITICO;
		if (i instanceof EspadaItem e) return de(e.nivel + 1 + (e.tipo == Elemento.SUPREMO ? 1 : 0));
		if (i instanceof ArmaduraItem a) return a.traje ? RARO : de(a.nivel);
		if (n.startsWith("art_")) {
			var a = Bonus.ARTEFATOS.get(n.substring(4));
			float c = a == null ? 0 : a.chance();
			return c >= 20 ? LENDARIO : c <= 0 ? ULTRA_RARO : c <= 1.2f ? LENDARIO : c <= 2.4f ? ULTRA_RARO : c <= 4.8f ? RARO : INCOMUM;
		}
		if (n.startsWith("selo_")) return LENDARIO;
		Rarity r = i.getDefaultStack().getRarity();
		int fim = n.charAt(n.length() - 1) - '0';
		boolean numero = n.length() > 2 && n.charAt(n.length() - 2) == '_' && fim > 0 && fim < 7;
		if (numero && fim > 2) return de(fim); // martelo_guerra_4, mochila_3, livro_magia_5...
		if (numero && fim == 2) return r == Rarity.EPIC ? ULTRA_RARO : RARO;
		return switch (r) {
			case COMMON -> COMUM;
			case UNCOMMON -> INCOMUM;
			case RARE -> RARO;
			case EPIC -> ULTRA_RARO;
		};
	}

	public static Item item(String n) {
		return Registries.ITEM.get(SwordMasters.id(n));
	}

	/** A runa de um elemento, da Comum à Divina. Por dentro o nome continua sendo o das pedras antigas, para ninguém perder o que tinha. */
	public static Item runa(String elemento, int r) {
		return item("pedra_" + elemento + "_" + Math.clamp(r, 1, TOPO));
	}

	/** O que se acha pelo mundo: a gema bruta quando é comum, e a runa pronta daí em diante. */
	public static Item pedra(String elemento, int r) {
		return item(r <= 1 ? "gema_" + elemento : "pedra_" + elemento + "_" + r);
	}

	public static Item joia(int r) {
		return item("joia_" + r);
	}

	public static Item barra(int r) {
		return item("barra_" + METAIS[r - 1]);
	}
}
