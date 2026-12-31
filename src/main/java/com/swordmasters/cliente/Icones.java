package com.swordmasters.cliente;

import com.swordmasters.SwordMasters;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;

import java.util.HashMap;
import java.util.Map;

/** Cada habilidade é representada por um item do jogo ou do mod, na ordem em que aparecem no painel. */
final class Icones {
	private static final Map<String, ItemStack> PRONTOS = new HashMap<>();
	private static final Map<String, String> NOMES = new HashMap<>();

	private static void lista(String prefixo, String itens) {
		String[] l = itens.trim().split("\\s+");
		for (int i = 0; i < l.length; i++) NOMES.put(prefixo + i, l[i]);
	}

	static {
		// ":" na frente = item do Minecraft
		lista("hc_guerreiro_", ":iron_sword :mace :goat_horn espada_luz_5 espada_fogo_3 espada_vento_5");
		lista("hc_assassino_", ":ender_pearl :black_dye adaga_sombra adaga_sombra_2 adaga_sangue_2 kunai_sombria_3");
		lista("hc_arcano_", ":amethyst_shard :snowball gema_astral :nether_star gema_raio :spyglass");
		lista("hc_guardiao_", ":shield escudo_luz :bricks escudo_luz_2 martelo_luz_2 :beacon");
		lista("hc_sanguinario_", ":redstone gema_sangue :clock calice_graal adaga_sangue :red_dye");
		lista("hc_invocador_", "lamina_vazio orbe_laminas espada_vazio_3 orbe_laminas_4 adaga_vazio :wither_skeleton_skull");
		lista("hc_crepusculo_", ":skeleton_skull martelo_sombra :ink_sac :wither_skeleton_skull");
		lista("hc_inverno_", ":pointed_dripstone :ice :powder_snow_bucket :blue_ice");
		lista("hc_cinzas_", ":blaze_powder :fire_charge :magma_block :lava_bucket");
		lista("hc_tempestade_", ":lightning_rod gema_raio :copper_block :trident");
		lista("hc_podridao_", ":slime_ball :rotten_flesh :spider_eye :poisonous_potato");
		lista("hc_lua_", ":bone :lead :rabbit_foot :end_stone");
		lista("pa_guerreiro_", "elixir_vida :diamond_axe martelo_fogo espada_raio");
		lista("pa_assassino_", "kunai_sombria :feather :target adaga_vento");
		lista("pa_arcano_", ":enchanted_book cristal_mana :experience_bottle");
		lista("pa_guardiao_", ":iron_chestplate :cactus :obsidian");
		lista("pa_sanguinario_", "elixir_vida :beetroot_soup coracao_vida");
		lista("pa_invocador_", "orbe_laminas_2 :clock lamina_vazio");
		lista("pa_crepusculo_", ":bone :phantom_membrane :soul_lantern");
		lista("pa_inverno_", "gema_gelo coracao_vida :packed_ice");
		lista("pa_cinzas_", ":blaze_rod :netherite_chestplate :flint_and_steel");
		lista("pa_tempestade_", ":chain gema_raio :sugar");
		lista("pa_podridao_", "adaga_veneno :fermented_spider_eye :brown_mushroom");
		lista("pa_lua_", ":wolf_armor :beef coracao_vida");
		lista("hc_martelo_guerra_", "martelo_guerra martelo_terra_2");
		lista("hc_kunai_sombria_", "kunai_sombria kunai_sombria_4");
		lista("hc_maca_sagrada_", "maca_sagrada maca_sagrada_4");
		lista("hc_ceifa_rubra_", "ceifa_rubra ceifa_rubra_4");
		lista("hc_orbe_laminas_", "orbe_laminas orbe_laminas_3");
		lista("hc_punhos_tigre_", "punhos_tigre punhos_tigre_4");
		lista("hc_lutador_", "luva_raio :mace :blaze_powder punhos_tigre_4 luva_vento :lead");
		lista("pa_lutador_", "luva_fogo :iron_chestplate :bell coracao_vida luva_raio_2");
		lista("hc_magia_", ":firework_star :glistering_melon_slice :shield :ender_eye :chain :vine :beacon :fire_charge :clock");
		lista("pet_lobo_", ":bone :wolf_armor :goat_horn");
		lista("pet_fenix_", ":blaze_powder :golden_apple :fire_charge");
		lista("pet_golem_", ":iron_ingot :cobbled_deepslate :iron_block");
		lista("pet_dragao_", "dragonita :dragon_breath :mace :elytra");
		for (String e : new String[]{"terra", "agua", "vento", "veneno", "gelo", "fogo", "raio", "sangue", "luz", "sombra", "astral", "vazio", "caos", "wither", "dragao", "supremo"}) {
			NOMES.put("cajado_" + e, "cajado_" + e + "_2");
			NOMES.put("el_" + e, switch (e) {
				case "wither" -> "fragmento_wither";
				case "dragao" -> "dragonita";
				case "supremo" -> "soberanita";
				default -> "gema_" + e;
			});
		}
		NOMES.put("el_trindade", "trindade_fogo");
	}

	private Icones() {}

	private static final Map<String, java.util.Optional<Identifier>> TEXTURAS = new HashMap<>();

	static void limpar() {
		TEXTURAS.clear();
	}

	/** O desenho próprio da habilidade, ou null se ela usa um item. */
	static Identifier textura(String nome) {
		return TEXTURAS.computeIfAbsent(nome, k -> {
			Identifier t = SwordMasters.id("textures/habilidade/" + k + ".png");
			return net.minecraft.client.MinecraftClient.getInstance().getResourceManager().getResource(t).isPresent() ? java.util.Optional.of(t) : java.util.Optional.empty();
		}).orElse(null);
	}

	static ItemStack de(String nome) {
		return PRONTOS.computeIfAbsent(nome, k -> {
			String n = NOMES.getOrDefault(k, k);
			var item = Registries.ITEM.get(n.startsWith(":") ? Identifier.ofVanilla(n.substring(1)) : SwordMasters.id(n));
			if (item == Items.AIR) {
				System.err.println("SwordMasters: ícone ausente " + k);
				return new ItemStack(Items.BARRIER);
			}
			return new ItemStack(item);
		});
	}

	static java.util.Set<String> todos() {
		return NOMES.keySet();
	}
}
