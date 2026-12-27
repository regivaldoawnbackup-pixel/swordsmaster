package com.swordmasters.equipamento;

import com.google.gson.JsonObject;
import com.mojang.serialization.Codec;
import com.swordmasters.Dados;
import com.swordmasters.EspadaItem;
import com.swordmasters.SwordMasters;
import net.minecraft.component.ComponentType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ArmorMaterial;
import net.minecraft.item.AxeItem;
import net.minecraft.item.HoeItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.MiningToolItem;
import net.minecraft.item.PickaxeItem;
import net.minecraft.item.ShovelItem;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.recipe.Ingredient;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.Rarity;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Supplier;

/** Registro das armaduras, ferramentas e artefatos. */
public final class Equipamentos {
	public static final ComponentType<String> PAR = ComponentType.<String>builder().codec(Codec.STRING).packetCodec(PacketCodecs.STRING).build();
	public static final List<ArmaduraItem> ARMADURAS = new ArrayList<>();
	public static final List<Item> FERRAMENTAS = new ArrayList<>();
	public static final List<Item> ARTEFATOS = new ArrayList<>();
	/** Ferramenta -> tipo (picareta, machado, pa, enxada) e passivas. */
	public static final Map<Item, Ferramenta> PASSIVAS = new HashMap<>();

	public record Ferramenta(String qual, String elemento, Map<String, Float> passiva) {
		public float tem(String k) {
			return passiva.getOrDefault(k, 0f);
		}
	}

	private Equipamentos() {}

	private static Supplier<Ingredient> reparo(String item) {
		return () -> item.equals("-") ? Ingredient.EMPTY : Ingredient.ofItems(Registries.ITEM.get(SwordMasters.id(item)));
	}

	private static Rarity raridade(String s) {
		return Rarity.valueOf(s.toUpperCase(Locale.ROOT));
	}

	public static void registrar() {
		Registry.register(Registries.DATA_COMPONENT_TYPE, SwordMasters.id("par"), PAR);
		Map<String, EnumMap<ArmorItem.Type, Integer>> defesas = new HashMap<>();
		List<String> linhas = Dados.linhas("armaduras.txt");
		// id lugar grupo nivel traje proteção durabilidade raridade reparo malha textura
		for (String l : linhas) {
			String[] c = l.split(" ");
			defesas.computeIfAbsent(c[4] + c[2] + c[3], k -> new EnumMap<>(ArmorItem.Type.class)).put(lugar(c[1]), Integer.parseInt(c[5]) + ARMADURA * degrau(c));
		}
		Map<String, RegistryEntry<ArmorMaterial>> materiais = new HashMap<>();
		for (String l : linhas) {
			String[] c = l.split(" ");
			boolean traje = c[4].equals("1");
			var material = materiais.computeIfAbsent(c[4] + c[2] + c[3], k -> Registry.registerReference(Registries.ARMOR_MATERIAL,
					SwordMasters.id((traje ? "traje_" : "") + c[2] + "_" + c[3]), new ArmorMaterial(defesas.get(k), 20, SoundEvents.ITEM_ARMOR_EQUIP_DIAMOND,
							reparo(c[8]), List.of(new ArmorMaterial.Layer(SwordMasters.id("vazio"))), 2 + RESISTENCIA * degrau(c), 0)));
			ARMADURAS.add(Registry.register(Registries.ITEM, SwordMasters.id(c[0]), new ArmaduraItem(material, lugar(c[1]), c[2], Integer.parseInt(c[3]), traje,
					Integer.parseInt(c[6]), raridade(c[7]), c[9], c[10])));
		}
		JsonObject passivas = Dados.json("ferramentas.json");
		for (String l : Dados.linhas("ferramentas.txt")) {
			String[] c = l.split(" ");
			var m = new EspadaItem.Material(Integer.parseInt(c[4]), Float.parseFloat(c[3]), 20, reparo(c[6]), 12);
			float vel = switch (c[1]) {
				case "picareta" -> -2.8f;
				case "enxada" -> 0;
				default -> -3;
			};
			Item.Settings s = new Item.Settings().rarity(raridade(c[5])).attributeModifiers(MiningToolItem.createAttributeModifiers(m, 0, vel));
			String dica = "swordmasters.ferramenta." + c[2] + "." + c[1];
			Item i = switch (c[1]) {
				case "picareta" -> new PickaxeItem(m, s) {
					@Override
					public void appendTooltip(ItemStack p, TooltipContext x, List<Text> t, TooltipType y) {
						t.add(Text.translatable(dica).formatted(Formatting.GREEN));
					}
				};
				case "machado" -> new AxeItem(m, s) {
					@Override
					public void appendTooltip(ItemStack p, TooltipContext x, List<Text> t, TooltipType y) {
						t.add(Text.translatable(dica).formatted(Formatting.GREEN));
					}
				};
				case "pa" -> new ShovelItem(m, s) {
					@Override
					public void appendTooltip(ItemStack p, TooltipContext x, List<Text> t, TooltipType y) {
						t.add(Text.translatable(dica).formatted(Formatting.GREEN));
					}
				};
				default -> new HoeItem(m, s) {
					@Override
					public void appendTooltip(ItemStack p, TooltipContext x, List<Text> t, TooltipType y) {
						t.add(Text.translatable(dica).formatted(Formatting.GREEN));
					}
				};
			};
			FERRAMENTAS.add(Registry.register(Registries.ITEM, SwordMasters.id(c[0]), i));
			PASSIVAS.put(i, new Ferramenta(c[1], c[2], Dados.numeros(passivas.getAsJsonObject(c[2]))));
		}
		for (String nome : Dados.linhas("artefatos.txt")) {
			String k = nome.substring(4);
			ARTEFATOS.add(Registry.register(Registries.ITEM, SwordMasters.id(nome), new Item(new Item.Settings().maxCount(1).rarity(Rarity.EPIC)) {
				@Override
				public void appendTooltip(ItemStack p, TooltipContext x, List<Text> t, TooltipType y) {
					t.add(ArmaduraItem.tr("art." + k).formatted(Formatting.GRAY));
					t.add(ArmaduraItem.tr("dica.artefato").formatted(Formatting.DARK_GRAY));
				}

				@Override
				public TypedActionResult<ItemStack> use(World m, PlayerEntity p, Hand h) {
					if (!m.isClient) {
						ItemStack s = p.getStackInHand(h);
						Text n = s.getName();
						boolean foi = ArtefatosInventory.de(p).guardar(s);
						com.swordmasters.Barra.avisar(p, ArmaduraItem.tr(foi ? "aviso.art.foi" : "aviso.art.nao", n));
						if (foi) p.playSoundToPlayer(net.minecraft.sound.SoundEvents.ITEM_ARMOR_EQUIP_GOLD.value(), net.minecraft.sound.SoundCategory.PLAYERS, 1, 1.2f);
					}
					return TypedActionResult.success(p.getStackInHand(h), m.isClient);
				}
			}));
		}
	}

	/** Cada degrau da escala de força soma isto em cada peça: do nível I ao V. */
	public static final int ARMADURA = 3, RESISTENCIA = 2;

	/** Linha de armaduras.txt -> degrau; o traje de classe fica no meio da escala. */
	private static int degrau(String[] c) {
		return c[4].equals("1") ? 3 : Integer.parseInt(c[3]);
	}

	private static ArmorItem.Type lugar(String s) {
		return switch (s) {
			case "elmo" -> ArmorItem.Type.HELMET;
			case "peitoral" -> ArmorItem.Type.CHESTPLATE;
			case "calcas" -> ArmorItem.Type.LEGGINGS;
			default -> ArmorItem.Type.BOOTS;
		};
	}
}
