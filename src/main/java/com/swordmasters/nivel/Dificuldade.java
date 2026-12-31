package com.swordmasters.nivel;

import com.swordmasters.equipamento.Bonus;
import com.swordmasters.mundo.LuaDeSangue;
import com.swordmasters.monstro.Monstro;
import com.swordmasters.monstro.Soldado;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.player.PlayerEntity;

/** Cada jogador escolhe a sua: os monstros crescem com o nível de quem luta. */
public final class Dificuldade {
	public static final int MODOS = 3;
	private static final int COMECA = 10;
	private static final float[] ESCALA = {0, 1, 1}, VIDA = {1, 1, 1.5f}, DANO = {1, 1, 1.3f}, XP = {1, 1, 1.5f};

	private Dificuldade() {}

	/** 0 até o nível 10, 1 no nível 100; depois disso continua subindo devagar. */
	private static float quanto(Ficha f) {
		return quanto(f.nivel);
	}

	private static float quanto(int nivel) {
		return Math.max(0, (nivel - COMECA) / 90f);
	}

	private static boolean monstro(Entity e) {
		return e instanceof Monster && !(e instanceof Soldado);
	}

	/** Os chefes acompanham quem tem muito mais vida do que o esperado para o nível. */
	private static float corpo(PlayerEntity p, Ficha f) {
		return f.dif == 0 ? 1 : 1 + 0.6f * Math.max(0, p.getMaxHealth() / (40 + 2f * f.nivel) - 1);
	}

	/** Quantos jogadores estão na luta, além do primeiro. */
	private static int grupo(Entity e) {
		return Math.max(0, e.getWorld().getEntitiesByClass(PlayerEntity.class, e.getBoundingBox().expand(48), q -> q.isAlive() && !q.isCreative() && !q.isSpectator()).size() - 1);
	}

	// ---------- os chefes do mod ----------
	/** Nível em que cada chefe costuma ser enfrentado; acima dele, a luta vai ficando mais fácil. */
	private static final java.util.Map<String, Integer> FEITO_PARA = java.util.Map.ofEntries(java.util.Map.entry("arauto", 20), java.util.Map.entry("carcereiro", 30), java.util.Map.entry("conde", 30), java.util.Map.entry("hidra", 40),
			java.util.Map.entry("mestre_dojo", 35), java.util.Map.entry("mestre", 50), java.util.Map.entry("tita_areia", 55), java.util.Map.entry("colosso", 70), java.util.Map.entry("senhor_brasas", 80), java.util.Map.entry("soberano", 100), java.util.Map.entry("ferrugem", 110), java.util.Map.entry("tita_eras", 140), java.util.Map.entry("devorador", 110), java.util.Map.entry("soberano_2", 120), java.util.Map.entry("forjador", 150), java.util.Map.entry("rei_partido", 170));
	/** Quanto cresce o dano de quem joga: medido no TesteEquilibrio com o equipamento de cada nível. */
	/** 7.5: as armas batem 50% mais; os chefes aguentam só uma parte disso, e a luta fica mais curta. */
	private static final double ARMAS = 1.2;
	private static final double[][] FORCA = {{1, 1}, {10, 1.35}, {30, 3.9}, {50, 8}, {100, 26}, {200, 56}};

	/** Até aqui a força dos chefes vem da tabela medida; daqui em diante, dos pontos que cada nível dá. */
	private static final int MEDIDO = 200;

	/** A Força que se espera de quem está neste nível. */
	private static float esperada(double nivel) {
		return (float) (Math.min(nivel, 100) * 0.42 + Math.max(0, nivel - 100) * 0.3);
	}

	/** Do 200 em diante não há mais arma nova, só pontos: os chefes crescem um pouco menos do que quem joga. */
	private static double alem(double nivel) {
		// os pontos que sobram também enchem crítico, execução e velocidade, até o teto de cada um
		return nivel <= MEDIDO ? 1 : (1 + 1.65 * Math.min(1, (nivel - MEDIDO) / 300)) * Math.pow(Hab.forca(esperada(nivel) * Hab.FOCO) / Hab.forca(esperada(MEDIDO) * Hab.FOCO), 0.9);
	}

	public static int feitoPara(String chefe) {
		return FEITO_PARA.getOrDefault(chefe, 45);
	}

	/** Até o nível do chefe ele acompanha você por inteiro; daí em diante, só 40%. */
	private static double nivelDaLuta(Ficha f, Monstro c) {
		int feito = feitoPara(c.especie.id()), nivel = Math.min(f.nivel, MEDIDO);
		return nivel <= feito ? nivel : feito + (nivel - feito) * 0.4;
	}

	public static double forca(double nivel) {
		if (nivel > MEDIDO) return FORCA[FORCA.length - 1][1] * alem(nivel);
		for (int i = 1; i < FORCA.length; i++) {
			if (nivel > FORCA[i][0] && i < FORCA.length - 1) continue;
			double k = (nivel - FORCA[i - 1][0]) / (FORCA[i][0] - FORCA[i - 1][0]);
			return FORCA[i - 1][1] * Math.pow(FORCA[i][1] / FORCA[i - 1][1], k);
		}
		return 1;
	}

	/** A Força deste jogador comparada com a que se espera no nível dele. */
	public static float empenho(PlayerEntity p) {
		Ficha f = Niveis.de(p);
		float certo = esperada(f.nivel);
		if (!f.classe.isEmpty()) certo *= Hab.FOCO; // toda classe tem um atributo principal que rende mais
		return (float) Math.max(0.84, 0.92 * Math.pow(f.poder(true) / Hab.forca(certo), 0.4));
	}

	/** Quanto o chefe aguenta a mais por causa da força que se espera deste nível. */
	public static double couraca(PlayerEntity p, Monstro c) {
		Ficha f = Niveis.de(p);
		double n = forca(nivelDaLuta(f, c));
		n *= 1 + (ARMAS - 1) * Math.min(1, (f.nivel - 1) / 9.0);
		if (f.dif == 0) n = Math.pow(n, 0.7);
		if (c instanceof com.swordmasters.monstro.Tita) return Math.pow(n, 0.65) * 1.7; // só apanha quando está caído
		return c.getWorld().getRegistryKey() == com.swordmasters.mundo.Masmorra.MUNDO ? Math.sqrt(n) : n; // lá quem cresce é o andar
	}

	/** O golpe do chefe antes das defesas, e a parte que escudo e habilidades seguraram. */
	private static float bruto, fora = 1;

	public static void anotarGolpe(float dano, float segurou) {
		bruto = dano;
		fora = segurou;
	}

	/** Por melhor que seja a armadura, golpe de chefe sempre tira uma parte da vida. Escudo e habilidades de defesa continuam valendo por inteiro. */
	public static float piso(PlayerEntity p, Monstro c, float passou) {
		Ficha f = Niveis.de(p);
		if (bruto <= 0 || fora <= 0) return passou;
		double resta = Math.max(0.0005, Math.min(1, passou / (bruto * fora)));
		double parte = com.swordmasters.mundo.Revanche.dano(c.revanche) * bruto * 0.008 * Math.pow(resta, 0.2) * fora * new double[]{0.5, 1, 1.3}[f.dif] * Math.sqrt(nivelDaLuta(f, c) / Math.min(f.nivel, MEDIDO));
		if (f.nivel > MEDIDO) { // já é uma parte da vida, que cresce junto: acompanha só o suficiente para o golpe ainda ser sentido
			double cresceu = (1 + quanto(f) * ESCALA[f.dif] * 0.6) / (1 + quanto(MEDIDO) * ESCALA[f.dif] * 0.6);
			parte *= Math.min(2.3, Math.pow(cresceu, 0.6)) / cresceu;
		}
		parte *= switch (p.getWorld().getDifficulty()) {
			case EASY -> 0.7;
			case HARD -> 1.2;
			default -> 1;
		};
		return Math.max(passou, p.getMaxHealth() * (float) Math.min(0.45, parte * com.swordmasters.Config.de("chefes_dano")));
	}

	/** Quanto o monstro aguenta a mais contra este jogador. */
	public static float vida(PlayerEntity p, LivingEntity e) {
		if (!monstro(e)) return 1;
		return vidaBase(p, e) * opcao(e, "vida");
	}

	/** O que o dono do mundo escolheu no arquivo de configuração. */
	private static float opcao(Entity e, String qual) {
		return e instanceof Monstro c ? com.swordmasters.Config.de((c.especie.chefe() ? "chefes_" : "monstros_") + qual) : 1;
	}

	private static float vidaBase(PlayerEntity p, LivingEntity e) {
		Ficha f = Niveis.de(p);
		if (e instanceof Monstro c && c.especie.chefe()) return (float) ((1 + quanto(Math.min(f.nivel, MEDIDO)) * ESCALA[f.dif] * 1.5f) * VIDA[f.dif] * VIDA[f.dif] * LuaDeSangue.vida(e) * (1 + 0.7f * grupo(e)) * couraca(p, c) * Math.pow(alem(f.nivel), f.dif == 0 ? 0.7 : 1));
		return (1 + quanto(f) * ESCALA[f.dif] * (Bonus.chefe(e) ? 1.5f : 1)) * VIDA[f.dif] * LuaDeSangue.vida(e) * (Bonus.chefe(e) ? 1 + 0.7f * grupo(e) : 1);
	}

	/** Quanto ele bate a mais. */
	public static float dano(PlayerEntity p, Entity e) {
		if (!monstro(e)) return 1;
		Ficha f = Niveis.de(p);
		float n = (1 + quanto(f) * ESCALA[f.dif] * 0.6f) * DANO[f.dif] * LuaDeSangue.dano(e) * opcao(e, "dano");
		if (e instanceof Monstro c) n *= com.swordmasters.mundo.Revanche.dano(c.revanche);
		return e instanceof LivingEntity v && Bonus.chefe(v) ? n * corpo(p, f) * Math.min(1.5f, 1 + 0.1f * grupo(e)) : n;
	}

	public static float xp(PlayerEntity p) {
		return XP[Niveis.de(p).dif];
	}
}
