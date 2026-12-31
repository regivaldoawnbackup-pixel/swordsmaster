package com.swordmasters;

import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.SoundEvent;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Sons próprios do mod; em Util.som, use "+" na frente do nome. */
public final class Sons {
	public static final List<String> TODOS = Dados.linhas("sons.txt");

	/** Som do jogo que o mod usava -> som próprio que entra no lugar. */
	private static final Map<String, String> TROCA = new HashMap<>();

	static {
		for (String l : Dados.linhas("sons_troca.txt")) TROCA.put(l.substring(0, l.indexOf('=')), l.substring(l.indexOf('=') + 1));
	}

	private Sons() {}

	public static void registrar() {
		for (String n : TODOS) Registry.register(Registries.SOUND_EVENT, SwordMasters.id(n), SoundEvent.of(SwordMasters.id(n)));
	}

	/** O som pelo nome: "+nome" é do mod; o nome de um som do jogo vira o próprio, quando houver. */
	public static SoundEvent acha(String id) {
		if (id.startsWith("+")) return de(id.substring(1));
		String n = TROCA.get(id);
		SoundEvent s = n == null ? null : de(n);
		return s != null ? s : Registries.SOUND_EVENT.get(net.minecraft.util.Identifier.ofVanilla(id));
	}

	/** O som próprio que substitui este, ou ele mesmo. */
	public static SoundEvent no(SoundEvent s) {
		if (!s.getId().getNamespace().equals("minecraft")) return s;
		SoundEvent n = acha(s.getId().getPath());
		return n == null ? s : n;
	}

	/** O jeito de cada arma soar no ar e no corpo: lamina, pesado, adaga, lanca, foice, soco, cajado ou nada. */
	public static String tipo(net.minecraft.item.Item i) {
		var id = Registries.ITEM.getId(i);
		if (!id.getNamespace().equals(SwordMasters.MOD_ID)) return "";
		if (com.swordmasters.classe.Lutador.luva(i)) return "soco";
		String n = id.getPath(), b = n.contains("_") ? n.substring(0, n.indexOf('_')) : n;
		if (n.startsWith("espada_")) {
			String e = n.split("_")[1];
			return switch (e) {
				case "astral", "wither" -> "lanca";
				case "vazio" -> "foice";
				case "dragao" -> "pesado";
				case "sombra", "veneno" -> "adaga";
				default -> "lamina";
			};
		}
		return switch (b) {
			case "machado", "martelo", "quebra", "punho" -> "pesado";
			case "adaga", "presa" -> "adaga";
			case "foice", "lua" -> "foice";
			case "lanca", "tridente", "trindade" -> "lanca";
			case "cajado", "livro" -> "cajado";
			case "arco", "vendaval" -> "";
			default -> i instanceof EspadaItem || i instanceof com.swordmasters.classe.ReliquiaItem || i instanceof com.swordmasters.classe.ArmaItem ? "lamina" : "";
		};
	}

	public static SoundEvent noAr(String tipo) {
		return de(tipo.equals("soco") ? "soco_ar" : tipo.equals("cajado") ? "cajado_ar" : tipo.equals("lamina") ? "corte_ar" : "corte_" + tipo);
	}

	/** Troca os sons que o jogo toca quando um jogador acerta com uma arma do mod. */
	public static SoundEvent golpe(net.minecraft.item.Item i, SoundEvent s) {
		String t = tipo(i);
		if (t.isEmpty()) return s;
		return switch (s.getId().getPath()) {
			case "entity.player.attack.crit" -> de("bate_critico");
			case "entity.player.attack.weak", "entity.player.attack.nodamage" -> de("bate_fraco");
			case "entity.player.attack.strong", "entity.player.attack.sweep", "entity.player.attack.knockback" -> de(t.equals("soco") ? "bate_soco" : t.equals("pesado") || t.equals("cajado") ? "bate_pesado" : "bate_lamina");
			default -> s;
		};
	}

	public static SoundEvent de(String n) {
		return Registries.SOUND_EVENT.get(SwordMasters.id(n));
	}
}
