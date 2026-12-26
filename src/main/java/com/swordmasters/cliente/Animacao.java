package com.swordmasters.cliente;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.swordmasters.SwordMasters;
import net.minecraft.client.MinecraftClient;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Lê as animações originais do addon, com as contas em Molang, e aplica nos ossos. */
final class Animacao {
	/** Valores que as contas podem usar. */
	static final class Cena {
		float tempo, andou, passo, golpe, olharX, olharY;
	}

	private interface Conta { float valor(Cena c); }

	private record Canal(String osso, boolean gira, Conta[] eixos, float[] quando, float[][] quadros) {}

	private static Map<String, List<Canal>> todas;

	private Animacao() {}

	static void limpar() {
		todas = null;
	}

	private static Map<String, List<Canal>> todas() {
		if (todas != null) return todas;
		Map<String, List<Canal>> m = new HashMap<>();
		try (var r = MinecraftClient.getInstance().getResourceManager().openAsReader(SwordMasters.id("animacoes.json"))) {
			for (var a : JsonParser.parseReader(r).getAsJsonObject().entrySet()) {
				List<Canal> l = new ArrayList<>();
				for (var o : a.getValue().getAsJsonObject().entrySet())
					for (String q : new String[]{"rotation", "position"}) {
						JsonElement e = o.getValue().getAsJsonObject().get(q);
						if (e != null) l.add(canal(o.getKey(), q.equals("rotation"), e));
					}
				m.put(a.getKey(), l);
			}
		} catch (IOException e) {
			System.err.println("SwordMasters: animações ausentes");
		}
		return todas = m;
	}

	private static Canal canal(String osso, boolean gira, JsonElement e) {
		if (e instanceof JsonArray a) return new Canal(osso, gira, new Conta[]{conta(a.get(0)), conta(a.get(1)), conta(a.get(2))}, null, null);
		if (!(e instanceof JsonObject o)) {
			Conta c = conta(e);
			return new Canal(osso, gira, new Conta[]{c, c, c}, null, null);
		}
		float[] t = new float[o.size()];
		float[][] v = new float[o.size()][3];
		int i = 0;
		for (var q : o.entrySet()) {
			t[i] = Float.parseFloat(q.getKey());
			for (int k = 0; k < 3; k++) v[i][k] = q.getValue().getAsJsonArray().get(k).getAsFloat();
			i++;
		}
		return new Canal(osso, gira, null, t, v);
	}

	static void aplicar(String nome, Malha m, Cena c) {
		for (Canal q : todas().getOrDefault(nome, List.of())) {
			Malha.Osso o = m.osso(q.osso);
			if (o == null) continue;
			float x, y, z;
			if (q.eixos != null) {
				x = q.eixos[0].valor(c);
				y = q.eixos[1].valor(c);
				z = q.eixos[2].valor(c);
			} else {
				int i = 0;
				while (i < q.quando.length - 1 && q.quando[i + 1] <= c.tempo) i++;
				int j = Math.min(i + 1, q.quando.length - 1);
				float d = q.quando[j] - q.quando[i], f = d <= 0 ? 0 : Math.max(0, Math.min(1, (c.tempo - q.quando[i]) / d));
				x = q.quadros[i][0] + (q.quadros[j][0] - q.quadros[i][0]) * f;
				y = q.quadros[i][1] + (q.quadros[j][1] - q.quadros[i][1]) * f;
				z = q.quadros[i][2] + (q.quadros[j][2] - q.quadros[i][2]) * f;
			}
			if (q.gira) {
				o.ax += x;
				o.ay += y;
				o.az += z;
			} else {
				o.mx += x;
				o.my -= y; // no Java, para baixo é positivo
				o.mz += z;
			}
		}
	}

	// ---------- Contas ----------
	private static Conta conta(JsonElement e) {
		if (e.getAsJsonPrimitive().isNumber()) {
			float v = e.getAsFloat();
			return c -> v;
		}
		return new Leitor(e.getAsString()).tudo();
	}

	private static final class Leitor {
		private final String s;
		private int i;

		private Leitor(String s) {
			this.s = s.replace(" ", "");
		}

		private Conta tudo() {
			Conta c = soma();
			if (i < s.length()) throw new IllegalStateException("conta inválida: " + s);
			return c;
		}

		private boolean come(char q) {
			if (i < s.length() && s.charAt(i) == q) {
				i++;
				return true;
			}
			return false;
		}

		private Conta soma() {
			Conta a = produto();
			while (true) {
				Conta x = a;
				if (come('+')) {
					Conta b = produto();
					a = c -> x.valor(c) + b.valor(c);
				} else if (come('-')) {
					Conta b = produto();
					a = c -> x.valor(c) - b.valor(c);
				} else return a;
			}
		}

		private Conta produto() {
			Conta a = termo();
			while (true) {
				Conta x = a;
				if (come('*')) {
					Conta b = termo();
					a = c -> x.valor(c) * b.valor(c);
				} else if (come('/')) {
					Conta b = termo();
					a = c -> x.valor(c) / b.valor(c);
				} else return a;
			}
		}

		private Conta termo() {
			if (come('-')) {
				Conta a = termo();
				return c -> -a.valor(c);
			}
			if (come('(')) {
				Conta a = soma();
				come(')');
				return a;
			}
			int de = i;
			while (i < s.length() && (Character.isLetterOrDigit(s.charAt(i)) || s.charAt(i) == '.' || s.charAt(i) == '_')) i++;
			String n = s.substring(de, i);
			if (!n.isEmpty() && Character.isDigit(n.charAt(0))) {
				float v = Float.parseFloat(n);
				return c -> v;
			}
			if (come('(')) {
				Conta a = soma(), b = come(',') ? soma() : null;
				come(')');
				return switch (n) {
					case "math.sin" -> c -> (float) Math.sin(Math.toRadians(a.valor(c)));
					case "math.cos" -> c -> (float) Math.cos(Math.toRadians(a.valor(c)));
					case "math.abs" -> c -> Math.abs(a.valor(c));
					case "math.min" -> c -> Math.min(a.valor(c), b.valor(c));
					case "math.max" -> c -> Math.max(a.valor(c), b.valor(c));
					default -> throw new IllegalStateException("função " + n);
				};
			}
			return switch (n) {
				case "query.anim_time", "query.life_time" -> c -> c.tempo;
				case "query.modified_distance_moved" -> c -> c.andou;
				case "query.modified_move_speed" -> c -> c.passo;
				case "variable.attack_time" -> c -> c.golpe;
				case "query.target_x_rotation" -> c -> c.olharX;
				case "query.target_y_rotation" -> c -> c.olharY;
				default -> throw new IllegalStateException("valor " + n);
			};
		}
	}
}
