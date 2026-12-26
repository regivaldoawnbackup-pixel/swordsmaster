package com.swordmasters;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Lê as tabelas geradas a partir do addon. */
public final class Dados {
	private Dados() {}

	public static List<String> linhas(String arquivo) {
		try (var r = new java.io.BufferedReader(leitor(arquivo))) {
			return r.lines().filter(l -> !l.isBlank()).toList();
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
	}

	public static JsonObject json(String arquivo) {
		try (var r = leitor(arquivo)) {
			return JsonParser.parseReader(r).getAsJsonObject();
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
	}

	private static InputStreamReader leitor(String arquivo) {
		return new InputStreamReader(Dados.class.getResourceAsStream("/" + arquivo), StandardCharsets.UTF_8);
	}

	public static Map<String, Float> numeros(JsonObject o) {
		Map<String, Float> m = new HashMap<>();
		o.entrySet().forEach(e -> m.put(e.getKey(), e.getValue().getAsFloat()));
		return m;
	}
}
