package com.swordmasters.classe;

import com.swordmasters.Agenda;
import com.swordmasters.Elemento;
import com.swordmasters.Mana;
import com.swordmasters.SwordMasters;
import com.swordmasters.nivel.Niveis;
import com.swordmasters.rede.Simbolos;
import net.minecraft.component.type.AttributeModifierSlot;
import net.minecraft.component.type.AttributeModifiersComponent;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.registry.Registries;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.Rarity;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static com.swordmasters.Util.*;
import static com.swordmasters.classe.Alvos.*;

/** Adagas, martelos e luvas elementais. A adaga é rápida e fere pelas costas; o martelo é lento e bate em área; as luvas batem com as duas mãos. */
public class ArmaItem extends Item {
	private static final int MANA_ADAGA = 10, MANA_MARTELO = 18, MANA_LUVA = 10;
	private static final double SEG_ADAGA = 5, SEG_MARTELO = 8, SEG_LUVA = 5;
	public final Elemento tipo;
	public final boolean martelo, luva, real;
	private final int dano;
	private final String reparo;

	public ArmaItem(String id, int dano, int durabilidade, Rarity raridade, String reparo) {
		super(ajustes(id.startsWith("martelo") ? -3.1 : id.startsWith("luva") ? -0.9 : -1.2, dano, durabilidade, raridade));
		String[] n = id.split("_");
		martelo = n[0].equals("martelo");
		luva = n[0].equals("luva");
		tipo = Elemento.de(n[1]);
		real = n.length > 2;
		this.dano = dano;
		this.reparo = reparo;
	}

	private static Settings ajustes(double velocidade, int dano, int durabilidade, Rarity raridade) {
		Settings s = new Settings().maxDamage(durabilidade).rarity(raridade);
		return s.attributeModifiers(AttributeModifiersComponent.builder()
				.add(EntityAttributes.GENERIC_ATTACK_DAMAGE, new EntityAttributeModifier(BASE_ATTACK_DAMAGE_MODIFIER_ID, dano - 1, EntityAttributeModifier.Operation.ADD_VALUE), AttributeModifierSlot.MAINHAND)
				.add(EntityAttributes.GENERIC_ATTACK_SPEED, new EntityAttributeModifier(BASE_ATTACK_SPEED_MODIFIER_ID, velocidade, EntityAttributeModifier.Operation.ADD_VALUE), AttributeModifierSlot.MAINHAND)
				.build());
	}

	public static ArmaItem naMao(PlayerEntity p) {
		return p.getMainHandStack().getItem() instanceof ArmaItem x && Porte.pode(p, p.getMainHandStack()) ? x : null;
	}

	public int dano() {
		return dano;
	}

	private String chave() {
		return "r:" + jeito();
	}

	private String jeito() {
		return martelo ? "martelo" : luva ? "luva" : "adaga";
	}

	public int falta(PlayerEntity p) {
		return Estados.falta(p, chave());
	}

	public int espera(PlayerEntity p) {
		return (int) Math.round((martelo ? SEG_MARTELO : luva ? SEG_LUVA : SEG_ADAGA) * (real ? 0.75 : 1) * (Duplo.tem(p) ? 0.65 : 1) * Niveis.de(p).fatorRecarga() * 20);
	}

	private double forca(PlayerEntity p) {
		return dano * (1 + 0.01 * Niveis.de(p).nivel);
	}

	private Elemento elemento(PlayerEntity p) {
		return tipo == Elemento.CAOS ? Magia.acaso(p) : tipo;
	}

	@Override
	public boolean postHit(ItemStack s, LivingEntity alvo, LivingEntity quem) {
		if (!(quem instanceof PlayerEntity p) || !(p.getWorld() instanceof ServerWorld m)) return true;
		faisca(m, tipo, peito(alvo));
		if (luva) Lutador.soco(p, m, alvo, tipo, forca(p));
		boolean costas = !martelo && !luva && plana(alvo).dotProduct(plana(p)) > 0.4;
		if (costas) Agenda.depois(11, () -> {
			if (!vale(p) || !vale(alvo)) return;
			ferir(p, alvo, forca(p) * 0.7);
			som(m, "entity.player.attack.crit", alvo.getPos(), 0.8, 1);
		});
		if (martelo) for (LivingEntity e : perto(m, alvo.getPos(), real ? 3 : 2.3)) if (e != alvo) {
			ferir(p, e, forca(p) * 0.35);
			empurrarDe(e, p.getPos(), 0.5, 0.2);
		}
		// o efeito do elemento vale uma vez por segundo
		if (!Estados.ligado(p, "toque")) {
			Estados.ligar(p, "toque", 1);
			Elemento k = elemento(p);
			Agenda.depois(1, () -> Arsenal.acertar(k, p, alvo, forca(p) * (martelo ? 0.6 : 0.45)));
		}
		return true;
	}

	@Override
	public void postDamageEntity(ItemStack s, LivingEntity alvo, LivingEntity quem) {
		s.damage(1, quem, EquipmentSlot.MAINHAND);
	}

	@Override
	public TypedActionResult<ItemStack> use(World mundo, PlayerEntity p, Hand h) {
		ItemStack s = p.getStackInHand(h);
		if (h != Hand.MAIN_HAND) return TypedActionResult.pass(s);
		// com escudo na outra mão, o botão direito defende
		if (p.getOffHandStack().getItem() instanceof EscudoItem && !p.isSneaking()) return TypedActionResult.pass(s);
		if (!(mundo instanceof ServerWorld m)) return TypedActionResult.success(s, true);
		if (falta(p) > 0) return TypedActionResult.fail(s);
		int custo = p.isCreative() ? 0 : (int) Math.ceil((martelo ? MANA_MARTELO : luva ? MANA_LUVA : MANA_ADAGA) * Maestria.custo(p) * Niveis.de(p).fatorCusto());
		if (Mana.de(p) < custo) {
			avisar(p, "mana", custo);
			return TypedActionResult.fail(s);
		}
		Mana.somar(p, -custo);
		Estados.ligar(p, chave(), espera(p) / 20.0);
		if (!p.isCreative()) s.damage(2, p, EquipmentSlot.MAINHAND);
		if (martelo) pancada(p, m);
		else if (luva) Lutador.avanco(p, m, tipo, forca(p));
		else investida(p, m);
		return TypedActionResult.success(s);
	}

	/** Avança cortando quem estiver no caminho. */
	private void investida(PlayerEntity p, ServerWorld m) {
		Vec3d d = plana(p);
		p.setVelocity(d.x * 1.7, 0.18, d.z * 1.7);
		p.velocityModified = true;
		efeitoOculto(p, net.minecraft.entity.effect.StatusEffects.RESISTANCE, 0.5, 2);
		som(m, "entity.player.attack.sweep", p.getPos(), 1.5, 1);
		Set<LivingEntity> ja = new HashSet<>();
		Elemento k = elemento(p);
		Agenda.repetir(8, 1, i -> {
			if (!aqui(p, m)) return;
			faisca(m, tipo, p.getPos().add(0, 0.9, 0));
			for (LivingEntity e : perto(m, p.getPos(), 2)) if (ja.add(e)) {
				ferir(p, e, forca(p) * (real ? 1.5 : 1.2));
				Arsenal.acertar(k, p, e, forca(p) * 0.4);
			}
		});
	}

	/** Bate no chão e levanta quem estiver em volta. */
	private void pancada(PlayerEntity p, ServerWorld m) {
		double raio = real ? 6 : 4.5;
		Vec3d o = p.getPos().add(plana(p).multiply(1.5));
		Elemento k = elemento(p);
		Simbolos.lancar(p, tipo, "", (float) (raio * 0.6));
		som(m, "item.mace.smash_ground_heavy", o, 0.8, 1.2);
		onda(m, tipo, o, raio);
		int n = 0;
		for (LivingEntity e : perto(m, o, raio)) {
			ferir(p, e, forca(p) * (real ? 1.35 : 1.1));
			empurrarDe(e, o, 0.5, 0.65);
			if (n++ < 3) Arsenal.acertar(k, p, e, forca(p) * 0.4);
		}
	}

	@Override
	public int getEnchantability() {
		return 18;
	}

	@Override
	public boolean canRepair(ItemStack s, ItemStack gema) {
		return gema.isOf(Registries.ITEM.get(SwordMasters.id(reparo)));
	}

	@Override
	public void appendTooltip(ItemStack s, TooltipContext c, List<Text> l, TooltipType t) {
		String q = jeito();
		l.add(Classes.tr("dica." + q + ".golpe").formatted(Formatting.GRAY));
		l.add(Classes.tr("dica." + q + ".poder").formatted(Formatting.GOLD));
		l.add(Classes.tr("dica.toque", Classes.tr("cajado." + tipo.id() + ".flecha")).formatted(Formatting.AQUA));
	}
}
