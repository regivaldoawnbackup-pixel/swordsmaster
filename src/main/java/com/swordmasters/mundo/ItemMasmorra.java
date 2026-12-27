package com.swordmasters.mundo;

import com.swordmasters.Combate;
import com.swordmasters.Elemento;
import com.swordmasters.Util;
import com.swordmasters.nivel.Niveis;
import com.swordmasters.rede.Simbolos;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.Rarity;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.List;

/** Itens que só a masmorra dá: materiais e três coisas de usar na hora do aperto. */
public class ItemMasmorra extends Item {
	private final String nome;

	public ItemMasmorra(String nome) {
		super(new Settings().maxCount(nome.startsWith("elixir") || nome.equals("bomba_almas") || nome.equals("pedra_retorno") ? 16 : 64)
				.rarity(nome.equals("elo_carcereiro") ? Rarity.EPIC : nome.equals("poeira_alma") ? Rarity.UNCOMMON : Rarity.RARE));
		this.nome = nome;
	}

	@Override
	public TypedActionResult<ItemStack> use(World mundo, PlayerEntity p, Hand h) {
		ItemStack s = p.getStackInHand(h);
		if (!usavel()) return TypedActionResult.pass(s);
		if (!(mundo instanceof ServerWorld m)) return TypedActionResult.success(s, true);
		Vec3d o = p.getPos();
		switch (nome) {
			case "elixir_furia" -> {
				Util.efeito(p, StatusEffects.STRENGTH, 60, 1);
				Util.efeito(p, StatusEffects.SPEED, 60, 0);
				Util.onda(m, Elemento.FOGO, o, 3);
				Util.som(m, "entity.generic.drink", o, 0.9, 1);
				Util.som(m, "entity.ravager.roar", o, 1.5, 0.5);
			}
			case "elixir_pedra" -> {
				Util.efeito(p, StatusEffects.RESISTANCE, 60, 1);
				Util.efeito(p, StatusEffects.ABSORPTION, 60, 2);
				Util.onda(m, Elemento.TERRA, o, 3);
				Util.som(m, "entity.generic.drink", o, 0.9, 1);
				Util.som(m, "block.stone.place", o, 0.6, 1);
			}
			case "bomba_almas" -> {
				Vec3d q = Util.mirar(p, 24);
				if (q == null) return TypedActionResult.fail(s);
				Simbolos.mostrar(m, q, Elemento.VAZIO, "", 4);
				m.spawnParticles(net.minecraft.particle.ParticleTypes.SOUL_FIRE_FLAME, q.x, q.y + 0.6, q.z, 70, 1.4, 0.7, 1.4, 0.08);
				m.spawnParticles(net.minecraft.particle.ParticleTypes.SOUL, q.x, q.y + 0.6, q.z, 24, 1.6, 0.6, 1.6, 0.06);
				Util.som(m, "entity.generic.explode", q, 1.3, 1);
				Util.som(m, "particle.soul_escape", q, 0.7, 2);
				double dano = 24 + Niveis.de(p).nivel * 0.6;
				for (LivingEntity e : Util.inimigos(m, q, 4.5)) {
					Combate.golpear(null, p, e, dano);
					Util.empurrarDe(e, q, 0.7, 0.35);
				}
			}
			default -> { // pedra de retorno
				if (!Masmorra.recuar(p)) {
					Util.avisar(p, "retorno_fora");
					return TypedActionResult.fail(s);
				}
			}
		}
		s.decrementUnlessCreative(1, p);
		p.getItemCooldownManager().set(this, nome.equals("bomba_almas") ? 30 : 20);
		return TypedActionResult.success(s, false);
	}

	private boolean usavel() {
		return nome.startsWith("elixir") || nome.equals("bomba_almas") || nome.equals("pedra_retorno");
	}

	@Override
	public void appendTooltip(ItemStack s, TooltipContext c, List<Text> l, TooltipType t) {
		l.add(Text.translatable("swordmasters.item." + nome).formatted(usavel() ? Formatting.GREEN : Formatting.GRAY));
		l.add(Text.translatable("swordmasters.item." + nome + ".onde").formatted(Formatting.DARK_GRAY));
	}
}
