package com.swordmasters;

import net.minecraft.block.Block;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.UnbreakableComponent;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SwordItem;
import net.minecraft.item.ToolMaterial;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.recipe.Ingredient;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.Rarity;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;

public class EspadaItem extends SwordItem {
	public final Elemento tipo;
	/** De 0 (I) a 4 (V). */
	public final int nivel;
	public final Elemento par;

	public EspadaItem(Elemento tipo, int nivel, Elemento par, Material material, Rarity raridade) {
		super(material, config(material, raridade));
		this.tipo = tipo;
		this.nivel = nivel;
		this.par = par;
	}

	private static Item.Settings config(Material m, Rarity raridade) {
		Item.Settings s = new Item.Settings().rarity(raridade)
				.attributeModifiers(SwordItem.createAttributeModifiers(m, 0, -2.4f));
		if (m.inquebravel()) s.component(DataComponentTypes.UNBREAKABLE, new UnbreakableComponent(false)).fireproof();
		return s;
	}

	public static EspadaItem de(ItemStack stack) {
		return stack.getItem() instanceof EspadaItem e ? e : null;
	}

	public static EspadaItem naMao(PlayerEntity p) {
		return de(p.getMainHandStack());
	}

	/** Passivas ativas: a do elemento e, na Espada do Vazio, várias de uma vez. */
	public Set<Elemento> passivas() {
		if (tipo != Elemento.SUPREMO) return EnumSet.of(tipo);
		Set<Elemento> p = EnumSet.of(Elemento.VAZIO, Elemento.TERRA, Elemento.RAIO);
		if (par == Elemento.TRINDADE) p.addAll(EnumSet.of(Elemento.FOGO, Elemento.VENTO, Elemento.SANGUE));
		return p;
	}

	@Override
	public boolean postHit(ItemStack stack, LivingEntity alvo, LivingEntity atacante) {
		if (atacante instanceof PlayerEntity p && p.getWorld() instanceof ServerWorld) Combate.aoAcertar(p, alvo, this);
		return super.postHit(stack, alvo, atacante);
	}

	@Override
	public TypedActionResult<ItemStack> use(World mundo, PlayerEntity p, Hand mao) {
		ItemStack stack = p.getStackInHand(mao);
		if (mao != Hand.MAIN_HAND) return TypedActionResult.pass(stack);
		if (mundo instanceof ServerWorld m) {
			// com duas espadas, a da outra mão solta o poder dela enquanto esta recarrega
			EspadaItem outra = de(p.getOffHandStack());
			boolean s = p.isSneaking();
			if (outra != null && outra.tipo != tipo && Combate.falta(p, tipo, s) > 0 && Combate.falta(p, outra.tipo, s) == 0 && com.swordmasters.classe.Duplo.tem(p)) {
				if (Combate.usar(p, m, outra, s)) p.swingHand(Hand.OFF_HAND, true);
			} else Combate.usar(p, m, this, s);
		}
		return TypedActionResult.success(stack, mundo.isClient());
	}

	@Override
	public void appendTooltip(ItemStack stack, Item.TooltipContext contexto, List<Text> linhas, TooltipType t) {
		String chave = "espada.swordmasters." + tipo.id() + ".";
		linhas.add(Text.translatable("swordmasters.dica.golpe", Text.translatable(chave + "golpe")).formatted(Formatting.GRAY));
		linhas.add(Text.translatable("swordmasters.dica.poder", Text.translatable(chave + "poder")).formatted(Formatting.GOLD));
		linhas.add(Text.translatable("swordmasters.dica.super", Text.translatable(chave + "super")).formatted(Formatting.LIGHT_PURPLE));
		linhas.add(Text.translatable("swordmasters.dica.passiva", Text.translatable(chave + "passiva")).formatted(Formatting.AQUA));
	}

	public record Material(int durabilidade, float dano, int encantamento, Supplier<Ingredient> reparo, float velocidade) implements ToolMaterial {
		boolean inquebravel() {
			return durabilidade == 0;
		}

		@Override
		public int getDurability() {
			return inquebravel() ? 1_000_000 : durabilidade;
		}

		@Override
		public float getMiningSpeedMultiplier() {
			return velocidade;
		}

		@Override
		public float getAttackDamage() {
			return dano;
		}

		@Override
		public TagKey<Block> getInverseTag() {
			return BlockTags.INCORRECT_FOR_NETHERITE_TOOL;
		}

		@Override
		public int getEnchantability() {
			return encantamento;
		}

		@Override
		public Ingredient getRepairIngredient() {
			return reparo.get();
		}
	}
}
