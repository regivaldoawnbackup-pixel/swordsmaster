package com.swordmasters.classe;

import net.minecraft.component.type.AttributeModifierSlot;
import net.minecraft.component.type.AttributeModifiersComponent;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.Rarity;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

import java.util.List;

/** Cajado, livro, arma de classe, cálice ou chave: tudo que se usa com o botão direito. */
public class MagicoItem extends Item {
	public enum Tipo { CAJADO, LIVRO, ARMA, CALICE, CHAVE }

	private static final String[] ROMANO = {"I", "II", "III", "IV"};
	public final Tipo tipo;
	/** Elemento do cajado ou nome da arma sem o nível. */
	public final String nome;
	public final int nivel;

	public MagicoItem(String id, int dano, int durabilidade) {
		super(ajustes(id, dano, durabilidade));
		char fim = id.charAt(id.length() - 1);
		nivel = Character.isDigit(fim) ? fim - '0' : 1;
		tipo = id.startsWith("cajado_") ? Tipo.CAJADO : id.startsWith("livro_") ? Tipo.LIVRO : id.equals("calice_graal") ? Tipo.CALICE : id.equals("chave_monarca") ? Tipo.CHAVE : Tipo.ARMA;
		String curto = Character.isDigit(fim) ? id.substring(0, id.length() - 2) : id;
		nome = tipo == Tipo.CAJADO ? curto.substring(7) : curto;
	}

	private static Settings ajustes(String id, int dano, int durabilidade) {
		Settings s = new Settings().maxCount(1).rarity(id.startsWith("cajado_") && !id.endsWith("_2") || id.endsWith("_1") ? Rarity.RARE : Rarity.EPIC);
		if (id.startsWith("calice") || id.startsWith("chave")) s.fireproof();
		if (durabilidade > 0) s.maxDamage(durabilidade);
		if (dano > 0) s.attributeModifiers(AttributeModifiersComponent.builder()
				.add(EntityAttributes.GENERIC_ATTACK_DAMAGE, new EntityAttributeModifier(BASE_ATTACK_DAMAGE_MODIFIER_ID, dano, EntityAttributeModifier.Operation.ADD_VALUE), AttributeModifierSlot.MAINHAND)
				.add(EntityAttributes.GENERIC_ATTACK_SPEED, new EntityAttributeModifier(BASE_ATTACK_SPEED_MODIFIER_ID, id.startsWith("kunai") ? -1.8 : id.startsWith("punhos") ? -0.9 : id.startsWith("martelo") ? -2.8 : -2.4, EntityAttributeModifier.Operation.ADD_VALUE), AttributeModifierSlot.MAINHAND)
				.build());
		return s;
	}

	public static MagicoItem naMao(PlayerEntity p) {
		return p.getMainHandStack().getItem() instanceof MagicoItem x && x.tipo.ordinal() <= Tipo.ARMA.ordinal() && Porte.pode(p, p.getMainHandStack()) ? x : null;
	}

	/** O Arco do Vendaval puxa a corda como um arco de verdade. */
	public boolean arco() {
		return nome.equals("vendaval");
	}

	@Override
	public net.minecraft.util.UseAction getUseAction(ItemStack s) {
		return arco() ? net.minecraft.util.UseAction.BOW : super.getUseAction(s);
	}

	@Override
	public int getMaxUseTime(ItemStack s, LivingEntity quem) {
		return arco() ? 72000 : super.getMaxUseTime(s, quem);
	}

	@Override
	public void onStoppedUsing(ItemStack s, World m, LivingEntity quem, int sobrou) {
		if (!arco() || !(quem instanceof PlayerEntity p)) return;
		float puxou = Arqueira.puxada(Porte.puxar(quem, getMaxUseTime(s, quem) - sobrou));
		if (puxou < 0.2f) return;
		if (m instanceof ServerWorld w) Arqueira.atirar(p, w, s, this, puxou);
		p.incrementStat(net.minecraft.stat.Stats.USED.getOrCreateStat(this));
	}

	@Override
	public TypedActionResult<ItemStack> use(World m, PlayerEntity p, Hand h) {
		ItemStack s = p.getStackInHand(h);
		if (h != Hand.MAIN_HAND) return TypedActionResult.pass(s);
		if (arco() && !p.isSneaking()) {
			p.setCurrentHand(h);
			return TypedActionResult.consume(s);
		}
		if (m instanceof ServerWorld w && !Magia.usar(p, w, s, this)) return TypedActionResult.fail(s);
		return TypedActionResult.success(s, m.isClient());
	}

	@Override
	public boolean postHit(ItemStack s, LivingEntity alvo, LivingEntity quem) {
		if (nome.equals(Lutador.ARMA) && quem instanceof PlayerEntity p && p.getWorld() instanceof ServerWorld w) Lutador.soco(p, w, alvo, com.swordmasters.Elemento.RAIO, Duplo.dano(s) * (1 + 0.01 * com.swordmasters.nivel.Niveis.de(p).nivel));
		return true;
	}

	@Override
	public boolean hasGlint(ItemStack s) {
		return tipo == Tipo.CALICE || tipo == Tipo.CHAVE || super.hasGlint(s);
	}

	private static MutableText tr(String k, Object... a) {
		return Classes.tr(k, a);
	}

	@Override
	public void appendTooltip(ItemStack s, TooltipContext c, List<Text> l, TooltipType t) {
		switch (tipo) {
			case CAJADO -> {
				l.add(tr("cajado." + nome + ".flecha").formatted(Formatting.AQUA));
				l.add(tr("dica.agachado", tr("cajado." + nome)).formatted(Formatting.LIGHT_PURPLE));
				l.add(tr("cajado." + nome + ".diz").formatted(Formatting.GRAY));
			}
			case LIVRO -> {
				Magia.Livro v = Magia.LIVROS[nivel - 1];
				l.add(tr("dica.livro", v.mana(), v.regenMana(), v.magia()).formatted(Formatting.BLUE));
				l.add(tr("dica.magias", v.magias()).formatted(Formatting.GRAY));
			}
			case ARMA -> {
				l.add(tr("dica.arma", Classes.nome(Magia.classeDaArma(nome)), ROMANO[nivel - 1]).formatted(Formatting.GOLD));
				Magia.bonusDaArma(nome, nivel).forEach((k, v) -> l.add(tr("bn." + k).append(" +" + (v % 1 == 0 ? String.valueOf(v.intValue()) : v.toString())).formatted(Formatting.GREEN)));
				l.add(tr("hc." + nome + ".0").append(": ").append(tr("hc." + nome + ".0.diz")).formatted(Formatting.GRAY));
				if (nome.equals("orbe_laminas")) l.add((Orbe.CUSTO_VOO[nivel - 1] == 0 ? tr("dica.asas.livre") : tr("dica.asas", (int) Orbe.CUSTO_VOO[nivel - 1])).formatted(Formatting.AQUA));
				l.add(tr("dica.agachado", tr("hc." + nome + ".1")).append(": ").append(tr("hc." + nome + ".1.diz")).formatted(Formatting.GRAY));
			}
			case CALICE -> l.add(tr("dica.calice").formatted(Formatting.GRAY));
			default -> l.add(tr("dica.chave").formatted(Formatting.GRAY));
		}
	}
}
