package com.swordmasters;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.function.IntConsumer;

/** Tarefas para daqui a alguns ticks. Só roda no servidor. */
public final class Agenda {
	private record Tarefa(long quando, Runnable acao) {}

	private static final List<Tarefa> TAREFAS = new ArrayList<>();
	private static long tick;

	private Agenda() {}

	public static long agora() {
		return tick;
	}

	public static void depois(int ticks, Runnable acao) {
		TAREFAS.add(new Tarefa(tick + Math.max(1, ticks), acao));
	}

	/** Repete a ação: a primeira vez agora, as outras a cada intervalo. */
	public static void repetir(int vezes, int intervalo, IntConsumer acao) {
		for (int i = 0; i < vezes; i++) {
			int n = i;
			if (i == 0) acao.accept(0);
			else depois(i * intervalo, () -> acao.accept(n));
		}
	}

	static void passar() {
		tick++;
		List<Tarefa> prontas = new ArrayList<>();
		for (Iterator<Tarefa> it = TAREFAS.iterator(); it.hasNext(); ) {
			Tarefa t = it.next();
			if (t.quando <= tick) {
				prontas.add(t);
				it.remove();
			}
		}
		prontas.forEach(t -> t.acao.run());
	}

	static void limpar() {
		TAREFAS.clear();
	}
}
