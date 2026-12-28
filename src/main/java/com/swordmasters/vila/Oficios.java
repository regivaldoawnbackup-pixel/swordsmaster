package com.swordmasters.vila;

import com.google.common.collect.ImmutableSet;
import com.swordmasters.SwordMasters;
import com.swordmasters.classe.Arsenal;
import net.fabricmc.fabric.api.object.builder.v1.trade.TradeOfferHelper;
import net.fabricmc.fabric.api.object.builder.v1.world.poi.PointOfInterestHelper;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.village.TradeOffer;
import net.minecraft.village.TradedItem;
import net.minecraft.village.VillagerProfession;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Os quatro ofícios do mod e o que cada um compra e vende. */
public final class Oficios {
	/** O que entra (e um segundo item, se houver), o que sai, quantas vezes e a experiência. */
	public record Troca(int nivel, String a, int na, String b, int nb, String sai, int n, int vezes, int xp) {}

	public static final Map<String, VillagerProfession> TODOS = new LinkedHashMap<>();
	public static final Map<String, List<Troca>> TROCAS = new LinkedHashMap<>();

	private Oficios() {}

	/** Itens sem ":" são do mod; ":" na frente é do Minecraft. */
	public static Item item(String n) {
		return Registries.ITEM.get(n.startsWith(":") ? net.minecraft.util.Identifier.ofVanilla(n.substring(1)) : SwordMasters.id(n));
	}

	private static void oficio(String nome, Block bloco, SoundEvent som, String trocas) {
		var id = SwordMasters.id(nome);
		PointOfInterestHelper.register(id, 1, 1, bloco);
		var chave = RegistryKey.of(RegistryKeys.POINT_OF_INTEREST_TYPE, id);
		VillagerProfession p = Registry.register(Registries.VILLAGER_PROFESSION, id, new VillagerProfession(nome, e -> e.matchesKey(chave), e -> e.matchesKey(chave), ImmutableSet.of(), ImmutableSet.of(), som));
		TODOS.put(nome, p);
		List<Troca> l = new ArrayList<>();
		for (String s : trocas.trim().split("\n")) {
			// nível | item n [+ item n] > item n | vezes xp
			String[] c = s.trim().split("\\s*\\|\\s*"), lados = c[1].split("\\s*>\\s*"), e = lados[0].split("\\s*\\+\\s*"), a = e[0].split(" "), b = e.length > 1 ? e[1].split(" ") : null, q = lados[1].split(" "), z = c[2].split(" ");
			l.add(new Troca(Integer.parseInt(c[0]), a[0], Integer.parseInt(a[1]), b == null ? "" : b[0], b == null ? 0 : Integer.parseInt(b[1]), q[0], Integer.parseInt(q[1]), Integer.parseInt(z[0]), Integer.parseInt(z[1])));
		}
		TROCAS.put(nome, l);
		for (int nv = 1; nv <= 5; nv++) {
			int k = nv;
			TradeOfferHelper.registerVillagerOffers(p, nv, f -> l.stream().filter(t -> t.nivel == k).forEach(t -> f.add((quem, r) -> oferta(t))));
		}
	}

	public static TradeOffer oferta(Troca t) {
		return new TradeOffer(new TradedItem(item(t.a), t.na), t.b.isEmpty() ? Optional.empty() : Optional.of(new TradedItem(item(t.b), t.nb)), new ItemStack(item(t.sai), t.n), t.vezes, t.xp, 0.05f);
	}

	public static void registrar(Block bancada, Block mesa, Block lapidadora, Block quadro) {
		oficio("ferreiro_elemental", bancada, SoundEvents.ENTITY_VILLAGER_WORK_WEAPONSMITH, """
				1 | gema_terra 6 > :emerald 1 | 16 2
				1 | :emerald 7 + :iron_ingot 2 > adaga_terra 1 | 3 3
				1 | :emerald 9 + :iron_ingot 3 > espada_terra 1 | 3 3
				2 | gema_vento 6 > :emerald 1 | 16 6
				2 | :emerald 12 + gema_vento 2 > espada_vento 1 | 3 8
				2 | :emerald 12 + gema_agua 2 > martelo_agua 1 | 3 8
				3 | gema_fogo 3 > :emerald 1 | 16 12
				3 | :emerald 20 + gema_fogo 2 > espada_fogo 1 | 2 15
				3 | :emerald 18 + gema_gelo 2 > arco_gelo 1 | 2 15
				4 | :emerald 14 > fusao_fogo_gelo 1 | 3 20
				4 | :emerald 24 + gema_raio 2 > espada_raio 1 | 2 20
				4 | :emerald 10 > graveto_divino 4 | 4 20
				5 | :emerald 30 + moeda_alma 8 > nucleo_fogo_vento 1 | 2 30
				5 | :emerald 32 + moeda_alma 10 > laminita 1 | 1 30""");
		oficio("arcanista", mesa, SoundEvents.ENTITY_VILLAGER_WORK_CLERIC, """
				1 | :lapis_lazuli 10 > :emerald 1 | 16 2
				1 | :emerald 3 > elixir_mana 1 | 8 2
				1 | :amethyst_shard 8 > :emerald 1 | 12 2
				2 | gema_sombra 2 > :emerald 1 | 12 8
				2 | :emerald 12 + gema_agua 2 > cajado_agua 1 | 3 8
				2 | :emerald 4 > :experience_bottle 2 | 12 6
				3 | gema_luz 2 > :emerald 1 | 12 12
				3 | :emerald 18 + gema_gelo 2 > cajado_gelo 1 | 2 15
				3 | :emerald 10 + :book 1 > livro_magia_1 1 | 1 15
				4 | :emerald 14 > pergaminho_xp 1 | 3 20
				4 | :emerald 24 + gema_luz 2 > cajado_luz 1 | 2 20
				5 | :emerald 32 + moeda_alma 12 > cristal_mana 1 | 1 30
				5 | :emerald 20 + moeda_alma 6 > orbe_xp 1 | 3 30""");
		oficio("cacador", quadro, SoundEvents.ENTITY_VILLAGER_WORK_FLETCHER, """
				1 | :rotten_flesh 24 > :emerald 1 | 16 2
				1 | :bone 16 > :emerald 1 | 16 2
				1 | :emerald 3 > elixir_vida 1 | 8 2
				2 | :spider_eye 10 > :emerald 1 | 12 6
				2 | :gunpowder 8 > :emerald 1 | 12 6
				2 | :emerald 12 + gema_veneno 2 > adaga_veneno 1 | 3 8
				3 | :ender_pearl 3 > :emerald 2 | 12 12
				3 | :emerald 12 > laco_almas 1 | 3 15
				3 | :emerald 18 + gema_vento 3 > arco_vento 1 | 2 15
				3 | :emerald 10 + moeda_alma 2 > berrante_guerra 1 | 3 15
				4 | :emerald 24 + moeda_alma 6 > ovo_guarda_vila 1 | 2 20
				4 | :blaze_rod 4 > :emerald 3 | 12 18
				4 | moeda_alma 6 > :emerald 5 | 6 18
				4 | :emerald 18 > chave_masmorra 1 | 2 20
				5 | :emerald 32 + moeda_alma 12 > coracao_vida 1 | 1 30
				5 | :emerald 24 + moeda_alma 8 > orbe_lunar 1 | 1 30""");
		oficio("joalheiro", lapidadora, SoundEvents.ENTITY_VILLAGER_WORK_MASON, """
				1 | :gold_ingot 4 > :emerald 1 | 16 2
				1 | :emerald 2 > gema_terra 3 | 12 2
				1 | :emerald 2 > gema_vento 3 | 12 2
				2 | :emerald 3 > gema_agua 3 | 12 6
				2 | gema_gelo 3 > :emerald 1 | 16 6
				2 | :emerald 4 > gema_veneno 2 | 12 6
				3 | :emerald 5 > gema_fogo 2 | 12 10
				3 | :diamond 1 > :emerald 2 | 12 12
				3 | :emerald 7 > gema_raio 1 | 8 12
				4 | :emerald 8 > gema_sangue 1 | 8 18
				4 | :emerald 9 > gema_luz 1 | 8 18
				4 | :emerald 9 > gema_sombra 1 | 8 18
				5 | :emerald 20 + moeda_alma 4 > gema_astral 1 | 4 30
				5 | :emerald 20 + moeda_alma 4 > gema_vazio 1 | 4 30""");
	}
}
