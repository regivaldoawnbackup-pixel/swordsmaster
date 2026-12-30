package com.swordmasters.cliente;

import com.swordmasters.Sons;
import com.swordmasters.monstro.Monstro;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.MovingSoundInstance;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.entity.Entity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.world.World;

/** A música das lutas: começa quando um chefe está perto, acelera na fúria e some quando ele cai. Segue o volume de Música. */
public final class Trilha extends MovingSoundInstance {
	private static final double PERTO = 40, LONGE = 60;
	private static final float VOLUME = 0.3f;
	private static Trilha atual;
	private static int relogio, mudo;
	private final String nome;
	private boolean sai, furia;

	private Trilha(String nome) {
		super(Sons.de(nome), SoundCategory.MUSIC, SoundInstance.createRandom());
		this.nome = nome;
		repeat = true;
		repeatDelay = 0;
		relative = true;
		attenuationType = AttenuationType.NONE;
		volume = 0.02f;
	}

	/** Qual está tocando, ou vazio. */
	public static String tocando() {
		return atual == null ? "" : atual.nome;
	}

	/** Se ela está mesmo saindo pela placa de som. */
	public static boolean soa(MinecraftClient mc) {
		return atual != null && mc.getSoundManager().isPlaying(atual);
	}

	static String de(Monstro c) {
		return switch (c.especie.id()) {
			case "forjador" -> "musica_forja";
			case "rei_partido" -> "musica_reino";
			case "ferrugem" -> "musica_ferrugem";
			case "tita_eras" -> "musica_tita";
			case "colosso", "senhor_brasas", "guarda_cinzas" -> "musica_brasa";
			case "soberano", "soberano_2", "devorador", "carcereiro", "guarda_crepusculo", "guarda_abismo" -> "musica_vazio";
			default -> c.getWorld().getRegistryKey() == World.NETHER ? "musica_brasa" : c.getWorld().getRegistryKey() == World.END ? "musica_vazio" : "musica_aco";
		};
	}

	static void passo(MinecraftClient mc) {
		if (mc.world == null || mc.player == null) {
			if (atual != null) atual.setDone();
			atual = null;
			return;
		}
		if (mc.isPaused() || ++relogio % 10 != 0) return;
		Monstro chefe = null;
		double d = atual == null ? PERTO * PERTO : LONGE * LONGE;
		for (Entity e : mc.world.getEntities()) if (e instanceof Monstro x && x.especie.chefe() && x.isAlive() && x.squaredDistanceTo(mc.player) < d) {
			d = x.squaredDistanceTo(mc.player);
			chefe = x;
		}
		// o jogo derruba todos os sons ao recarregar pacotes ou trocar a saída de áudio
		mudo = atual == null || soa(mc) ? 0 : mudo + 1;
		if (atual != null && (atual.isDone() || mudo > 3)) {
			atual.setDone();
			atual = null;
			mudo = 0;
		}
		if (chefe == null) {
			if (atual != null) atual.sai = true;
			return;
		}
		String n = de(chefe);
		if (atual != null && !atual.nome.equals(n)) atual.sai = true;
		else if (atual != null) {
			atual.sai = false;
			atual.furia = chefe.getHealth() < chefe.getMaxHealth() / 2;
		}
		if (atual == null || atual.sai && !atual.nome.equals(n) && atual.volume < 0.1f) {
			mc.getMusicTracker().stop();
			mc.getSoundManager().play(atual = new Trilha(n));
		}
	}

	@Override
	public void tick() {
		if (sai) {
			volume -= 0.008f;
			if (volume <= 0.005f) setDone();
		} else volume = Math.min(VOLUME, volume + 0.02f);
		pitch += ((furia ? 1.05f : 1) - pitch) * 0.05f;
	}

	@Override
	public boolean shouldAlwaysPlay() {
		return true;
	}
}
