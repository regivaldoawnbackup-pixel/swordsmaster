package com.swordmasters.teste;

import com.swordmasters.cliente.GolpesCliente;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.ScreenshotRecorder;
import net.minecraft.util.math.Vec3d;

import java.util.Locale;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;

/** Grava cenas quadro a quadro: o servidor e o jogo andam juntos, um tique por vez, e a câmera segue o caminho pedido, a 30 quadros por segundo. */
public final class Filme {
	/** De onde e para onde olhar; s em segundos, k de 0 a 1. */
	public interface Lente {
		Vec3d[] em(double s, double k);
	}

	public record Tomada(int pula, int quadros, double passo, Lente lente) {}

	private static final Semaphore PODE = new Semaphore(0), FEITO = new Semaphore(0);
	public static volatile boolean ativo;
	public static volatile Runnable tarefa;
	private static Tomada tomada;
	private static String nome;
	private static boolean grava;
	private static int feitos;
	private static double resto;

	private Filme() {}

	public static void registrar() {
		ServerTickEvents.START_SERVER_TICK.register(s -> {
			Runnable r = tarefa;
			if (ativo) espera(PODE, 20);
			if (r == null) r = tarefa;
			tarefa = null;
			if (r != null) r.run();
		});
		ServerTickEvents.END_SERVER_TICK.register(s -> {
			if (ativo) FEITO.release();
		});
	}

	private static boolean espera(Semaphore s, int seg) {
		try {
			boolean ok = s.tryAcquire(seg, TimeUnit.SECONDS);
			if (!ok) System.out.println("CENA filme esperou demais " + nome);
			return ok;
		} catch (InterruptedException e) {
			return false;
		}
	}

	public static void prepara(String n, Tomada t) {
		nome = n;
		tomada = t;
		feitos = 0;
		grava = false;
	}

	public static void comeca() {
		PODE.drainPermits();
		FEITO.drainPermits();
		resto = 0;
		ativo = true;
	}

	public static void grava() {
		grava = true;
	}

	public static boolean gravando() {
		return grava;
	}

	public static boolean acabou() {
		return feitos >= tomada.quadros;
	}

	public static void para() {
		ativo = grava = false;
		tomada = null;
		PODE.release(50);
	}

	public static double passo() {
		return grava ? tomada.passo : 1;
	}

	public static double resto() {
		return resto;
	}

	/** Quantos tiques o jogo anda antes deste quadro; o servidor anda os mesmos. */
	public static int avanca() {
		resto += passo();
		int n = (int) (resto + 1e-4);
		resto = Math.max(0, resto - n);
		for (int i = 0; i < n; i++) {
			PODE.release();
			espera(FEITO, 20);
		}
		if (n > 0) try {
			Thread.sleep(12); // os pacotes do tique chegam ao jogo
		} catch (InterruptedException ignored) {}
		return n;
	}

	public static Vec3d[] olhar() {
		if (tomada == null || tomada.lente == null) return null;
		double k = Math.min(1, feitos / (double) Math.max(1, tomada.quadros - 1));
		return tomada.lente.em(feitos / 30.0, k);
	}

	public static float tremor(float delta) {
		return ativo ? GolpesCliente.tremor(delta) : 0;
	}

	/** Um quadro ficou pronto na tela. */
	public static void quadro() {
		if (!grava || tomada == null || feitos >= tomada.quadros) return;
		MinecraftClient mc = MinecraftClient.getInstance();
		ScreenshotRecorder.saveScreenshot(mc.runDirectory, String.format(Locale.ROOT, "f_%s_%03d.png", nome, feitos), mc.getFramebuffer(), x -> {});
		if (feitos % 30 == 0) System.out.println("FOTO " + nome + " quadro " + feitos);
		feitos++;
	}
}
