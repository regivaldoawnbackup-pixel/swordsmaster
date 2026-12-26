package com.swordmasters.teste;

import java.util.LinkedHashMap;
import java.util.Map;

public class Pedidos {
	public static final Map<String, String[]> L = new LinkedHashMap<>();

	public static synchronized void anotar(String p, String onde) {
		String[] v = L.computeIfAbsent(p, k -> new String[]{"0", "", ""});
		v[0] = String.valueOf(Integer.parseInt(v[0]) + 1);
		if (v[1].length() < 60) v[1] += onde + " ";
		v[2] = java.time.LocalTime.now().toString();
	}

	public static synchronized void mostrar() {
		L.entrySet().stream().sorted((a, b) -> b.getValue()[2].compareTo(a.getValue()[2])).limit(30).forEach(e -> System.out.println("PRESO pedido " + String.join(" ", e.getValue()) + e.getKey()));
	}
}
