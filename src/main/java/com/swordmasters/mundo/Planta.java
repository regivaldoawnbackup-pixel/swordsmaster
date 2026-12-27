package com.swordmasters.mundo;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.swordmasters.Dados;
import net.minecraft.block.BlockState;
import net.minecraft.command.argument.BlockArgumentParser;
import net.minecraft.registry.Registries;

import java.util.LinkedHashMap;
import java.util.Map;

/** Desenho de uma estrutura: caixas de blocos em volta do centro, vindas do addon. */
public final class Planta {
	private static Map<String, Planta> todas;

	public final String nome, tipo, bicho;
	public final int raio, altura, yMin, yMax, monstros;
	public final boolean livre;
	/** Quantos aldeões nascem com a construção. */
	public final int gente;
	/** Alicerce para não flutuar em barrancos; null se não precisa. */
	public final BlockState base;
	public final int[][] baus;
	/** Onde fica o pedestal do chefe; null nas outras. */
	public final int[] ped;
	public final BlockState[] blocos;
	/** De 7 em 7: bloco, x, y, z, X, Y, Z. */
	public final int[] ops;

	private Planta(String nome, JsonObject o) {
		this.nome = nome;
		tipo = o.get("tipo").getAsString();
		bicho = o.get("bicho").getAsString();
		raio = o.get("raio").getAsInt();
		altura = o.get("altura").getAsInt();
		yMin = o.getAsJsonArray("y").get(0).getAsInt();
		yMax = o.getAsJsonArray("y").get(1).getAsInt();
		monstros = o.get("monstros").getAsInt();
		livre = o.get("livre").getAsBoolean();
		gente = o.has("gente") ? o.get("gente").getAsInt() : 0;
		String b = o.get("base").getAsString();
		base = b.isEmpty() ? null : bloco(b);
		JsonArray l = o.getAsJsonArray("baus");
		baus = new int[l.size()][];
		for (int i = 0; i < baus.length; i++) baus[i] = numeros(l.get(i).getAsJsonArray());
		ped = o.get("ped").isJsonNull() ? null : numeros(o.getAsJsonArray("ped"));
		JsonArray q = o.getAsJsonArray("blocos");
		blocos = new BlockState[q.size()];
		for (int i = 0; i < blocos.length; i++) blocos[i] = bloco(q.get(i).getAsString());
		ops = numeros(o.getAsJsonArray("ops"));
	}

	private static int[] numeros(JsonArray a) {
		int[] n = new int[a.size()];
		for (int i = 0; i < n.length; i++) n[i] = a.get(i).getAsInt();
		return n;
	}

	private static BlockState bloco(String s) {
		try {
			return BlockArgumentParser.block(Registries.BLOCK.getReadOnlyWrapper(), s, false).blockState();
		} catch (CommandSyntaxException e) {
			throw new IllegalStateException("bloco desconhecido: " + s, e);
		}
	}

	public static synchronized Map<String, Planta> todas() {
		if (todas == null) {
			Map<String, Planta> m = new LinkedHashMap<>();
			Dados.json("plantas.json").entrySet().forEach(e -> m.put(e.getKey(), new Planta(e.getKey(), e.getValue().getAsJsonObject())));
			todas = m;
		}
		return todas;
	}

	public static Planta de(String nome) {
		Planta p = todas().get(nome);
		if (p == null) throw new IllegalArgumentException("planta desconhecida: " + nome);
		return p;
	}
}
