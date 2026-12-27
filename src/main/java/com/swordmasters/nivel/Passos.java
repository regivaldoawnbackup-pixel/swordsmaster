package com.swordmasters.nivel;

import com.swordmasters.EspadaItem;
import com.swordmasters.SwordMasters;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.Registries;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.List;

/** Primeiros passos: uma coisa de cada vez, da primeira pedra ao primeiro chefe. Aparece num cartão no canto da tela. */
public final class Passos {
	public record Passo(String id, String icone, int meta) {}

	public static final List<Passo> TODOS = List.of(new Passo("pedra", "swordmasters:gema_terra", 4), new Passo("graveto", "swordmasters:graveto_divino", 1), new Passo("espada", "swordmasters:espada_terra", 1), new Passo("poder", "minecraft:blaze_powder", 1),
			new Passo("ponto", "minecraft:experience_bottle", 1), new Passo("classe", "minecraft:iron_chestplate", 1), new Passo("habilidade", "minecraft:nether_star", 1), new Passo("nivel", "minecraft:golden_sword", 10),
			new Passo("bancada", "swordmasters:bancada_fusao", 1), new Passo("chefe", "swordmasters:calice_graal", 1));
	private static final String[] PEDRAS = {"terra", "agua", "vento", "veneno", "gelo", "fogo", "raio", "sangue", "luz", "sombra", "astral"};

	private Passos() {}

	public static Passo atual(Ficha f) {
		return f.semGuia || f.passo >= TODOS.size() ? null : TODOS.get(f.passo);
	}

	/** Quanto já fez deste passo. Roda nos dois lados: o cartão conta as pedras na hora. */
	public static int feito(PlayerEntity p, Ficha f, Passo x) {
		return switch (x.id) {
			case "pedra" -> {
				int maior = tem(p, f) ? x.meta : 0;
				for (String e : PEDRAS) maior = Math.max(maior, p.getInventory().count(Registries.ITEM.get(SwordMasters.id("gema_" + e))));
				yield Math.min(x.meta, maior);
			}
			case "graveto" -> tem(p, f) || p.getInventory().count(Registries.ITEM.get(SwordMasters.id("graveto_divino"))) > 0 ? 1 : 0;
			case "espada" -> tem(p, f) ? 1 : 0;
			case "poder" -> f.fez.contains("poder") ? 1 : 0;
			case "ponto" -> f.gastos() > 0 ? 1 : 0;
			case "classe" -> f.classe.isEmpty() ? 0 : 1;
			case "habilidade" -> f.fez.contains("habilidade") ? 1 : 0;
			case "nivel" -> Math.min(x.meta, f.nivel);
			case "bancada" -> f.fez.contains("bancada") ? 1 : 0;
			default -> f.fez.contains("arauto") || f.fez.contains("mestre") ? 1 : 0;
		};
	}

	private static boolean tem(PlayerEntity p, Ficha f) {
		return f.feitas.contains("arma") || p.getInventory().containsAny(s -> s.getItem() instanceof EspadaItem);
	}

	/** Uma vez por segundo, no servidor. O que já estava feito passa direto. */
	public static void conferir(PlayerEntity p) {
		Ficha f = Niveis.de(p);
		Passo x = atual(f);
		if (x == null || feito(p, f, x) < x.meta) return;
		f.passo++;
		boolean fim = f.passo >= TODOS.size();
		if (p.getWorld() instanceof ServerWorld m) {
			m.playSound(null, p.getX(), p.getY(), p.getZ(), com.swordmasters.Sons.de(fim ? "vitoria" : "missao"), SoundCategory.PLAYERS, 0.7f, fim ? 1 : 1.2f);
			m.spawnParticles(ParticleTypes.HAPPY_VILLAGER, p.getX(), p.getBodyY(0.6), p.getZ(), 12, 0.5, 0.5, 0.5, 0);
		}
		if (fim) {
			p.getInventory().offerOrDrop(new ItemStack(Registries.ITEM.get(SwordMasters.id("essencia")), 2));
			p.getInventory().offerOrDrop(new ItemStack(Registries.ITEM.get(SwordMasters.id("moeda_alma")), 20));
			p.sendMessage(Text.translatable("swordmasters.passo.fim").formatted(Formatting.GOLD), false);
		}
		Niveis.salvar(p);
	}
}
