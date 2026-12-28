package com.swordmasters.mundo;

import com.swordmasters.SwordMasters;
import com.swordmasters.equipamento.Bonus;
import com.swordmasters.monstro.Monstros;
import com.swordmasters.raridade.Raridade;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.loot.LootPool;
import net.minecraft.loot.LootTable;
import net.minecraft.loot.condition.RandomChanceLootCondition;
import net.minecraft.loot.entry.ItemEntry;
import net.minecraft.loot.entry.LootTableEntry;
import net.minecraft.loot.function.SetCountLootFunction;
import net.minecraft.loot.provider.number.UniformLootNumberProvider;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Os itens do mod nos baús do Minecraft. Cada baú tem uma força de 1 a 5, e é ela que diz quais raridades podem sair:
 * o que já vinha no baú continua vindo.
 */
public final class Baus {
	/** Força do baú, elementos que combinam com o lugar e os que saem mais ali. */
	public record Bau(int forca, List<String> elementos, List<String> foco) {}

	private static final List<String> MUNDO = List.of("terra", "vento", "agua", "veneno", "gelo", "fogo", "raio", "sangue", "luz", "sombra"),
			NETHER = List.of("fogo", "sangue", "veneno", "sombra", "caos"), FIM = List.of("astral", "vazio", "luz", "raio"), TODOS = List.of(Raridade.PEDRAS);
	/** Peso de cada raridade, do Comum ao Mítico, em cada força. */
	private static final int[][] MATERIAL = {{700, 270, 30, 0, 0, 0}, {400, 420, 160, 20, 0, 0}, {120, 400, 360, 110, 10, 0}, {0, 150, 450, 320, 75, 5}, {0, 0, 250, 480, 250, 20}},
			PRONTO = {{850, 150, 0, 0, 0, 0}, {550, 380, 70, 0, 0, 0}, {150, 450, 330, 70, 0, 0}, {0, 200, 480, 280, 40, 0}, {0, 0, 300, 500, 200, 0}};
	/** Chance de vir algum material, quantos no máximo, e chance de vir uma arma, armadura, ferramenta ou artefato. */
	private static final float[] CHANCE = {0.5f, 0.75f, 1, 1, 1}, CHANCE_PRONTO = {0.1f, 0.18f, 0.25f, 0.35f, 0.5f};
	private static final int[] MIN = {1, 1, 1, 1, 2}, MAX = {1, 2, 2, 3, 3};
	/** Os outros materiais: nome, mínimo e máximo. A raridade é a do próprio item. */
	private static final String[] OUTROS = {"moeda_alma 1 4", "graveto_divino 1 3", "elixir_vida 1 2", "elixir_mana 1 2", "pergaminho_xp 1 1", "orbe_xp 1 2", "poeira_alma 1 3", "laco_almas 1 1",
			"chave_masmorra 1 1", "runa_saque_4 1 1", "runa_saque_5 1 1", "coracao_vida 1 1", "cristal_mana 1 1", "essencia 1 1"};
	private static final Pattern ARMA = Pattern.compile("(espada|adaga|martelo|arco|cajado|escudo)_([a-z]+)(_\\d)?"),
			ARMADURA = Pattern.compile("(elmo|peitoral|calcas|botas)_([a-z]+)(_\\d)?"), FERRAMENTA = Pattern.compile("(picareta|machado|pa|enxada)_([a-z]+)");

	public static final Map<String, Bau> JOGO = new LinkedHashMap<>(), MOD = new LinkedHashMap<>();

	static {
		bau(1, MUNDO, "gelo", "ancient_city_ice_box");
		bau(1, MUNDO, "agua", "shipwreck_map shipwreck_supply underwater_ruin_small");
		bau(1, MUNDO, "terra", "spawn_bonus_chest trial_chambers/entrance trial_chambers/supply");
		bau(1, MUNDO, "terra vento", "village/village_armorer village/village_butcher village/village_cartographer village/village_desert_house village/village_fisher village/village_fletcher"
				+ " village/village_mason village/village_plains_house village/village_savanna_house village/village_shepherd village/village_snowy_house village/village_taiga_house"
				+ " village/village_tannery village/village_temple village/village_toolsmith village/village_weaponsmith");
		bau(2, MUNDO, "", "simple_dungeon abandoned_mineshaft pillager_outpost");
		bau(2, MUNDO, "vento raio", "trial_chambers/corridor trial_chambers/intersection_barrel");
		bau(2, MUNDO, "agua", "shipwreck_treasure underwater_ruin_big");
		bau(2, MUNDO, "gelo", "igloo_chest");
		bau(2, NETHER, "fogo", "ruined_portal");
		bau(3, MUNDO, "fogo luz", "desert_pyramid");
		bau(3, MUNDO, "veneno", "jungle_temple");
		bau(3, MUNDO, "agua", "buried_treasure");
		bau(3, MUNDO, "", "stronghold_corridor stronghold_crossing stronghold_library");
		bau(3, MUNDO, "vento raio", "trial_chambers/intersection trial_chambers/reward");
		bau(3, NETHER, "fogo", "nether_bridge");
		bau(4, MUNDO, "sombra sangue", "woodland_mansion");
		bau(4, NETHER, "caos", "bastion_bridge bastion_hoglin_stable bastion_other");
		bau(5, MUNDO, "sombra", "ancient_city");
		bau(5, MUNDO, "raio", "trial_chambers/reward_ominous");
		bau(5, NETHER, "caos", "bastion_treasure");
		bau(5, FIM, "astral vazio", "end_city_treasure");
		// os lugares do mod já dão materiais; aqui ganham a chance de uma peça pronta
		for (String s : Reino.MONSTROS) MOD.put("bau/" + s, new Bau(5, TODOS, List.of("sombra", "luz", "vazio")));
		MOD.put("bau/vila_", new Bau(1, MUNDO, List.of()));
		for (String s : "salamandra carrasco brasalume cao_infernal fenix forte".split(" ")) MOD.put("bau/" + s, new Bau(4, NETHER, List.of("fogo")));
		for (String s : "sentinela arraia cavaleiro_estelar vigia arco".split(" ")) MOD.put("bau/" + s, new Bau(4, FIM, List.of("astral", "vazio")));
		for (String s : "golem_cristal basilisco viuva necromante farao samurai yeti medusa".split(" ")) MOD.put("bau/" + s, new Bau(3, MUNDO, List.of()));
		MOD.put("bau/", new Bau(2, MUNDO, List.of()));
	}

	private Baus() {}

	private static void bau(int forca, List<String> elementos, String foco, String lugares) {
		for (String s : lugares.split(" ")) JOGO.put("chests/" + s, new Bau(forca, elementos, foco.isEmpty() ? List.of() : List.of(foco.split(" "))));
	}

	public static Bau de(Identifier id) {
		if (id.getNamespace().equals(Identifier.DEFAULT_NAMESPACE)) return JOGO.get(id.getPath());
		if (id.getNamespace().equals(SwordMasters.MOD_ID)) for (var e : MOD.entrySet()) if (id.getPath().startsWith(e.getKey())) return e.getValue();
		return null;
	}

	public static void registrar() {
		LootTableEvents.MODIFY.register((chave, tabela, fonte, registros) -> {
			// um pacote de dados que refaz o baú manda nele
			Bau b = fonte.isBuiltin() ? de(chave.getValue()) : null;
			if (b == null || com.swordmasters.Config.de("baus") == 0) return;
			int f = b.forca - 1;
			if (chave.getValue().getNamespace().equals(Identifier.DEFAULT_NAMESPACE))
				tabela.pool(sorteio(MATERIAL[f], CHANCE[f], MIN[f], MAX[f], r -> materiais(b, r)));
			tabela.pool(sorteio(PRONTO[f], CHANCE_PRONTO[f], 1, 1, r -> prontos(b, r)));
		});
	}

	private static final Map<String, LootTable> PREMIOS = new HashMap<>();

	/** O mesmo sorteio dos baús, para elites e fendas. */
	public static List<ItemStack> premio(net.minecraft.server.world.ServerWorld m, int forca, String tema, float chance) {
		int f = Math.clamp(forca, 1, 5) - 1;
		Bau b = new Bau(f + 1, tema.equals("nether") ? NETHER : tema.equals("fim") ? FIM : tema.equals("reino") ? TODOS : MUNDO, List.of());
		LootTable t = PREMIOS.computeIfAbsent(f + tema + chance, k -> LootTable.builder().pool(sorteio(MATERIAL[f], 1, MIN[f], MAX[f], r -> materiais(b, r))).pool(sorteio(PRONTO[f], chance, 1, 1, r -> prontos(b, r))).build());
		return t.generateLoot(new net.minecraft.loot.context.LootContextParameterSet.Builder(m).build(net.minecraft.loot.context.LootContextTypes.EMPTY));
	}

	private static LootPool.Builder sorteio(int[] pesos, float chance, int min, int max, java.util.function.IntFunction<LootTable> de) {
		LootPool.Builder p = LootPool.builder().rolls(UniformLootNumberProvider.create(min, max)).conditionally(RandomChanceLootCondition.builder(Math.min(1, chance * com.swordmasters.Config.de("baus"))));
		for (int r = 1; r <= 6; r++) {
			if (pesos[r - 1] == 0) continue;
			LootTable t = de.apply(r);
			if (t != null) p.with(LootTableEntry.builder(t).weight(pesos[r - 1]));
		}
		return p;
	}

	private static LootTable tabela(LootPool.Builder p) {
		return LootTable.builder().pool(p).build();
	}

	/** Pedras, gemas, barras e materiais de uma raridade. */
	private static LootTable materiais(Bau b, int r) {
		LootPool.Builder pedras = LootPool.builder(), p = LootPool.builder();
		for (String e : b.elementos) pedras.with(item(Raridade.pedra(e, r), b.foco.contains(e) ? 3 : 1, 1, r == 1 ? 4 : r == 2 ? 2 : 1));
		p.with(LootTableEntry.builder(tabela(pedras)).weight(45));
		p.with(item(Raridade.joia(r), 17, 1, r == 1 ? 2 : 1));
		p.with(item(Raridade.barra(r), 17, 1, r < 3 ? 4 : r < 5 ? 2 : 1));
		LootPool.Builder outros = LootPool.builder();
		int n = 0;
		for (String l : OUTROS) {
			String[] c = l.split(" ");
			Item i = Raridade.item(c[0]);
			if (numero(i) != r) continue;
			outros.with(item(i, 1, Integer.parseInt(c[1]), Integer.parseInt(c[2])));
			n++;
		}
		if (n > 0) p.with(LootTableEntry.builder(tabela(outros)).weight(21));
		return tabela(p);
	}

	/** Armas, armaduras, ferramentas e artefatos de uma raridade, com os elementos do lugar. */
	private static LootTable prontos(Bau b, int r) {
		LootPool.Builder p = LootPool.builder();
		boolean tem = false;
		int[] peso = {35, 35, 12, 18};
		for (int g = 0; g < 4; g++) {
			LootPool.Builder l = LootPool.builder();
			int n = 0;
			for (Item i : lista(g, r)) {
				String e = elemento(i);
				if (g < 3 && !b.elementos.contains(e)) continue;
				l.with(item(i, b.foco.contains(e) ? 3 : 1, 1, 1));
				n++;
			}
			if (n == 0) continue;
			p.with(LootTableEntry.builder(tabela(l)).weight(peso[g]));
			tem = true;
		}
		return tem ? tabela(p) : null;
	}

	private static final Map<Integer, List<Item>> LISTAS = new HashMap<>();

	private static synchronized List<Item> lista(int grupo, int r) {
		if (LISTAS.isEmpty()) for (Item i : Registries.ITEM) {
			var id = Registries.ITEM.getId(i);
			if (!id.getNamespace().equals(SwordMasters.MOD_ID)) continue;
			String n = id.getPath();
			int g = ARMA.matcher(n).matches() ? 0 : ARMADURA.matcher(n).matches() ? 1 : FERRAMENTA.matcher(n).matches() ? 2 : n.startsWith("art_") && solto(n.substring(4)) ? 3 : -1;
			if (g >= 0) LISTAS.computeIfAbsent(g * 10 + numero(i), k -> new ArrayList<>()).add(i);
		}
		return LISTAS.getOrDefault(grupo * 10 + r, List.of());
	}

	/** Só os artefatos que monstros comuns soltam: os de chefe e os fabricados continuam sendo prêmio. */
	private static boolean solto(String a) {
		var x = Bonus.ARTEFATOS.get(a);
		return x != null && x.chance() > 0 && x.chance() < 20 && x.mobs().stream().noneMatch(m -> {
			var e = Monstros.ESPECIES.get(m.substring(m.indexOf(':') + 1));
			return e != null && e.chefe() || m.equals("minecraft:ender_dragon") || m.equals("minecraft:wither");
		});
	}

	private static String elemento(Item i) {
		String[] c = Registries.ITEM.getId(i).getPath().split("_");
		return c.length > 1 ? c[1] : "";
	}

	private static int numero(Item i) {
		Raridade r = Raridade.de(new ItemStack(i));
		return r == null ? 0 : r.numero();
	}

	private static ItemEntry.Builder<?> item(Item i, int peso, int min, int max) {
		if (i == Items.AIR) throw new IllegalStateException("item ausente nos baús");
		var e = ItemEntry.builder(i).weight(peso);
		return max > 1 ? e.apply(SetCountLootFunction.builder(UniformLootNumberProvider.create(min, max))) : e;
	}
}
