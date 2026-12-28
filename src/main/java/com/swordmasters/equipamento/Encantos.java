package com.swordmasters.equipamento;

import com.swordmasters.Agenda;
import com.swordmasters.Combate;
import com.swordmasters.Elemento;
import com.swordmasters.EspadaItem;
import com.swordmasters.Mana;
import com.swordmasters.SwordMasters;
import com.swordmasters.Util;
import com.swordmasters.monstro.Monstro;
import net.minecraft.component.type.ItemEnchantmentsComponent;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;

import java.util.List;
import java.util.Map;

/** Os nove encantamentos do mod. Os arquivos só dizem onde entram e quanto custam; o que fazem está aqui. */
public final class Encantos {
	public static final List<String> TODOS = List.of("corte_duplo", "sede_mana", "quebra_postura", "cacador_chefes", "eco", "passo_vento", "vigor", "mente_clara", "escudo_runico");
	private static final float[] CORTE = {0, 0.08f, 0.14f, 0.2f};

	private Encantos() {}

	/** Pilhagem e Fortuna do jogo, que aqui passam do III. */
	public static boolean vaiAteCinco(net.minecraft.enchantment.Enchantment e) {
		return e.description().getContent() instanceof net.minecraft.text.TranslatableTextContent t && (t.getKey().equals("enchantment.minecraft.looting") || t.getKey().equals("enchantment.minecraft.fortune"));
	}

	public static int nivel(ItemEnchantmentsComponent l, String id) {
		if (l.isEmpty()) return 0;
		Identifier q = SwordMasters.id(id);
		for (var e : l.getEnchantmentEntries()) if (e.getKey().matchesId(q)) return e.getIntValue();
		return 0;
	}

	public static int nivel(ItemStack s, String id) {
		return nivel(s.getEnchantments(), id);
	}

	/** O que as quatro peças da armadura somam ao jogador. */
	static void contar(PlayerEntity p, Map<String, Float> soma) {
		por(soma, "desvio", 3 * nivel(p.getEquippedStack(EquipmentSlot.FEET), "passo_vento"));
		por(soma, "regen", 0.25f * nivel(p.getEquippedStack(EquipmentSlot.CHEST), "vigor"));
		por(soma, "regenMana", 0.5f * nivel(p.getEquippedStack(EquipmentSlot.HEAD), "mente_clara"));
		por(soma, "defesaChefe", 5 * nivel(p.getEquippedStack(EquipmentSlot.LEGS), "escudo_runico"));
	}

	private static void por(Map<String, Float> soma, String k, float v) {
		if (v > 0) soma.merge(k, v, Float::sum);
	}

	/** A cada golpe cheio com a arma da mão. */
	public static void acertar(PlayerEntity p, LivingEntity alvo) {
		ItemStack s = p.getMainHandStack();
		if (s.getEnchantments().isEmpty() || p.getAttackCooldownProgress(0.5f) < 0.85f || !(p.getWorld() instanceof ServerWorld m)) return;
		int mana = nivel(s, "sede_mana"), quebra = nivel(s, "quebra_postura"), eco = nivel(s, "eco"), corte = nivel(s, "corte_duplo");
		if (mana > 0) Mana.somar(p, 2 * mana);
		if (quebra > 0 && alvo instanceof Monstro c) c.abalar(0.006f * quebra);
		if (eco > 0 && p.getRandom().nextInt(4) == 0) {
			Combate.adiantarTudo(p, 20 * eco);
			com.swordmasters.classe.Estados.adiantar(p, 20 * eco);
			m.spawnParticles(ParticleTypes.ENCHANT, p.getX(), p.getBodyY(0.8), p.getZ(), 14, 0.4, 0.4, 0.4, 0.6);
			Util.som(m, "block.amethyst_block.chime", p.getPos(), 1.5, 0.7);
		}
		if (corte > 0 && p.getRandom().nextFloat() < CORTE[Math.min(3, corte)]) Agenda.depois(5, () -> cortar(p, m, alvo, s));
	}

	/** O segundo corte, com metade do dano da arma. */
	public static void cortar(PlayerEntity p, ServerWorld m, LivingEntity alvo, ItemStack s) {
		if (!p.isAlive() || p.getWorld() != m || !alvo.isAlive() || p.getMainHandStack() != s || alvo.squaredDistanceTo(p) > 49) return;
		alvo.timeUntilRegen = 0;
		Elemento cor = s.getItem() instanceof EspadaItem e ? e.tipo : null;
		Combate.golpear(null, p, alvo, p.getAttributeValue(EntityAttributes.GENERIC_ATTACK_DAMAGE) * 0.5);
		m.spawnParticles(ParticleTypes.SWEEP_ATTACK, alvo.getX(), alvo.getBodyY(0.55), alvo.getZ(), 1, 0, 0, 0, 0);
		if (cor != null) Util.faisca(m, cor, alvo.getPos().add(0, alvo.getHeight() * 0.55, 0));
		Util.som(m, "entity.player.attack.sweep", alvo.getPos(), 1.6, 0.8);
	}
}
