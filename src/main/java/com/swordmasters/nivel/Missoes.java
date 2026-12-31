package com.swordmasters.nivel;

import com.swordmasters.EspadaItem;
import com.swordmasters.Elemento;
import com.swordmasters.SwordMasters;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.List;

/** Missões do painel. As marcadas como não prontas dependem de partes que ainda vão chegar. */
public final class Missoes {
	public record Premio(String item, int n) {
		public ItemStack pilha() {
			Identifier id = item.contains(":") ? Identifier.of(item) : SwordMasters.id(item);
			Item i = Registries.ITEM.get(id);
			return new ItemStack(i, n);
		}
	}

	public record Missao(int capitulo, String id, boolean pronta, List<Premio> premios) {
		public Text nome() {
			return Text.translatable("swordmasters.missao." + id);
		}

		public Text como() {
			return Text.translatable("swordmasters.missao." + id + ".como");
		}
	}

	public static final List<Missao> TODAS = new ArrayList<>();
	public static final int CAPITULOS = 7;

	private Missoes() {}

	public static void carregar(List<String> linhas) {
		for (String l : linhas) {
			String[] c = l.split(" ");
			List<Premio> da = new ArrayList<>();
			for (int i = 3; i < c.length; i++) {
				String[] q = c[i].split("\\*");
				da.add(new Premio(q[0], Integer.parseInt(q[1])));
			}
			TODAS.add(new Missao(Integer.parseInt(c[0]), c[1], c[2].equals("1"), da));
		}
	}

	public static Missao proxima(Ficha f) {
		for (Missao m : TODAS) if (m.pronta && !m.id.startsWith("pacto") && !f.feitas.contains(m.id)) return m; // as de dupla não travam quem joga só
		return null;
	}

	public static void anotar(PlayerEntity p, String oque) {
		if (Niveis.de(p).fez.add(oque)) Niveis.salvar(p);
	}

	private static boolean cumpriu(PlayerEntity p, Ficha f, String id) {
		int arma = 0;
		boolean gema = false, suprema = false;
		for (int i = 0; i < p.getInventory().size(); i++) {
			ItemStack s = p.getInventory().getStack(i);
			if (s.isEmpty()) continue;
			if (s.getItem() instanceof EspadaItem e) {
				if (e.tipo == Elemento.SUPREMO) suprema = true;
				else arma = Math.max(arma, e.nivel + 1);
			} else {
				Identifier nome = Registries.ITEM.getId(s.getItem());
				gema |= nome.getNamespace().equals(SwordMasters.MOD_ID) && (nome.getPath().startsWith("gema_") || nome.getPath().equals("dragonita") || nome.getPath().equals("fragmento_wither"));
			}
		}
		return switch (id) {
			case "gema" -> gema;
			case "arma" -> arma >= 1;
			case "arma2" -> arma >= 2;
			case "arma3" -> arma >= 3;
			case "arma5" -> arma >= 5;
			case "vazio" -> suprema;
			case "pacto10" -> com.swordmasters.mundo.Pacto.feitas(f) >= 10;
			case "pacto30" -> com.swordmasters.mundo.Pacto.feitas(f) >= 30;
			case "nivel5" -> f.nivel >= 5;
			case "nivel50" -> f.nivel >= 50;
			case "nivel100" -> f.nivel >= 100;
			case "fruto" -> f.frutoVida + f.frutoMana > 0;
			case "classe" -> !f.classe.isEmpty();
			case "segunda" -> !f.segunda.isEmpty();
			case "graal" -> com.swordmasters.classe.Classes.graal(f);
			case "monarca" -> com.swordmasters.classe.Classes.venceu(f) && f.nivel >= com.swordmasters.classe.Classes.MONARCA;
			case "mitica" -> p.getInventory().containsAny(s -> com.swordmasters.raridade.Infusao.pedra(s) instanceof com.swordmasters.raridade.Infusao.Pedra x && x.r() == 6);
			case "infusao", "desmonte", "aparencia", "elite", "campeao", "fenda", "historia", "historia_fim", "fortaleza", "cidadela", "cerco", "evento", "montaria", "esquiva", "talento", "bancada", "wither", "magia", "arma_classe", "arma_classe2", "traje", "arauto", "perfeito", "pet", "pet10", "pet50", "montou", "andar1", "andar5", "andar10", "comprou", "lua", "conde" -> f.fez.contains(id);
			case "ferramenta" -> p.getInventory().containsAny(s -> com.swordmasters.equipamento.Equipamentos.PASSIVAS.containsKey(s.getItem()));
			case "peca" -> pecas(p) > 0;
			case "conjunto" -> f.conjunto >= 1;
			case "conjunto5" -> f.conjunto >= 5;
			case "artefato" -> !f.artefatos.isEmpty();
			case "colecao" -> f.artefatos.size() >= 8;
			case "mimico", "mestre", "colosso", "hidra", "tita_areia", "senhor_brasas", "devorador", "forjador", "rei_partido", "tita_eras", "reino", "mestre_dojo", "pacto" -> f.fez.contains(id);
			case "soberano" -> f.fez.contains("soberano_2");
			case "cinco" -> tipos(f) >= 5;
			case "quinze" -> tipos(f) >= 15;
			case "reinita" -> p.getInventory().count(com.swordmasters.raridade.Raridade.item("reinita")) > 0;
			case "criaturas" -> com.swordmasters.mundo.Reino.MONSTROS.stream().allMatch(f.fez::contains);
			case "paginas" -> com.swordmasters.mundo.Reino.lidas(f) == com.swordmasters.mundo.Reino.PAGINAS;
			case "bestiario" -> Bestiario.vistos(f) >= 20;
			case "caderno" -> Bestiario.vistos(f) >= Bestiario.total();
			case "dragao" -> f.fez.contains("ender_dragon");
			default -> false;
		};
	}

	private static int pecas(PlayerEntity p) {
		int n = 0;
		for (ItemStack s : p.getArmorItems()) if (s.getItem() instanceof com.swordmasters.equipamento.ArmaduraItem a && !a.traje) n++;
		return n;
	}

	/** Quantos tipos de monstros do SwordMasters o jogador já derrotou. */
	private static int tipos(Ficha f) {
		return (int) f.fez.stream().filter(com.swordmasters.monstro.Monstros.ESPECIES::containsKey).count();
	}

	/** Entrega no máximo uma por vez, para os avisos não se atropelarem. */
	public static void conferir(PlayerEntity p) {
		Ficha f = Niveis.de(p);
		for (Missao m : TODAS) {
			if (!m.pronta || f.feitas.contains(m.id) || !cumpriu(p, f, m.id)) continue;
			f.feitas.add(m.id);
			Niveis.salvar(p);
			for (Premio q : m.premios) p.getInventory().offerOrDrop(q.pilha());
			p.sendMessage(Text.translatable("swordmasters.mis.cumprida", m.nome().copy().formatted(Formatting.WHITE)).formatted(Formatting.GOLD), false);
			p.getWorld().playSound(null, p.getX(), p.getY(), p.getZ(), com.swordmasters.Sons.de("missao"), SoundCategory.PLAYERS, 0.8f, 1);
			return;
		}
	}
}
