package com.swordmasters.monstro;

import com.swordmasters.Agenda;
import com.swordmasters.Barra;
import com.swordmasters.Elemento;
import com.swordmasters.Util;
import com.swordmasters.rede.Golpes;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

/** Ataques especiais dos chefes: avisam no chão e só depois ferem. */
final class Ataques {
	static final Consumer<LivingEntity> NADA = p -> {};

	private Ataques() {}

	static Consumer<LivingEntity> poe(RegistryEntry<StatusEffect> id, int seg, int n) {
		return p -> p.addStatusEffect(new StatusEffectInstance(id, seg * 20, n));
	}

	/** O chefe com a postura quebrada perde os ataques que ainda não caíram. */
	static boolean pode(Monstro c) {
		return Util.vale(c) && !c.parado();
	}

	/** Só atordoa quem levou o golpe de verdade. */
	static final Consumer<LivingEntity> ATORDOA = com.swordmasters.Atordoar::atordoar;

	private static List<PlayerEntity> alvos(Monstro c, ServerWorld m, double raio) {
		return m.getEntitiesByClass(PlayerEntity.class, c.getBoundingBox().expand(raio), p -> p.isAlive() && !p.isCreative() && !p.isSpectator());
	}

	/** Quem pode se ferir: os jogadores e, nas vilas, quem ele estiver caçando. */
	static List<LivingEntity> vitimas(Monstro c, ServerWorld m, double raio) {
		List<LivingEntity> l = new java.util.ArrayList<>(alvos(c, m, raio));
		LivingEntity t = c.getTarget();
		if (t != null && t.isAlive() && !(t instanceof PlayerEntity)) l.add(t);
		return l;
	}

	static double plano(Vec3d a, Vec3d b) {
		return Math.hypot(a.x - b.x, a.z - b.z);
	}

	static void bater(Monstro c, LivingEntity p, float dano) {
		if (pode(c) && Util.vale(p)) p.damage(c.getDamageSources().mobAttack(c), dano);
	}

	static void zona(Monstro c, ServerWorld m, Elemento cor, Vec3d pos, double raio, float dano, int espera, Consumer<LivingEntity> extra) {
		zona(c, m, Golpes.forma(cor), cor, pos, raio, dano, espera, extra);
	}

	/** Avisa no chão e fere quem ainda estiver dentro. forma vazia: outro efeito já mostra o ataque. */
	static void zona(Monstro c, ServerWorld m, String forma, Elemento cor, Vec3d pos, double raio, float dano, int espera, Consumer<LivingEntity> extra) {
		if (!pode(c)) return;
		if (!forma.isEmpty()) Golpes.zona(m, forma, cor, pos, raio, espera, c.getPos().add(0, c.getHeight() * 0.7, 0));
		Agenda.depois(espera, () -> {
			if (!pode(c)) return;
			if (!forma.isEmpty()) Util.anel(m, cor.cor, pos, raio * 1.3);
			for (LivingEntity p : vitimas(c, m, 80)) {
				if (plano(p.getPos(), pos) > raio || Math.abs(p.getY() - pos.y) > 4) continue;
				bater(c, p, dano);
				extra.accept(p);
			}
		});
	}

	static int pausa(String id, boolean furia) {
		int t = switch (id) {
			case "conde" -> 65;
			case "mestre" -> 70;
			case "colosso" -> 90;
			case "soberano", "arauto" -> 80;
			case "soberano_2", "guarda_tempestade", "guarda_lua", "guarda_abismo", "devorador" -> 60;
			case "senhor_brasas", "hidra", "forjador", "rei_partido", "ferrugem" -> 70;
			case "tita_areia" -> 85;
			default -> 75;
		};
		return Math.round(t * (furia ? 0.65f : 1)) + 30;
	}

	/** Quantos ataques cada um conhece. */
	static int quantos(String id) {
		return comuns(id) + (ARMADOS.contains(id) ? 1 : 0);
	}

	/** Estes têm uma sequência só deles com a arma na mão, sempre o último ataque da lista. */
	static final Set<String> ARMADOS = Set.of("arauto", "carcereiro", "conde", "guarda_inverno", "guarda_tempestade", "guarda_crepusculo", "guarda_podridao", "guarda_aurora", "guarda_mares", "mestre", "soberano", "soberano_2", "senhor_brasas", "forjador", "rei_partido", "ferrugem");

	private static int comuns(String id) {
		return id.equals("soberano_2") || id.equals("rei_partido") || id.equals("ferrugem") ? 6 : id.startsWith("guarda_") ? 4 : id.equals("forjador") || id.equals("tita_eras") || id.equals("mestre_dojo") ? 5 : 3;
	}

	/** Escolhe e solta um ataque, nunca o mesmo duas vezes seguidas. Devolve qual foi. */
	static int atacar(Monstro c, ServerWorld m, boolean furia, int ultimo) {
		List<PlayerEntity> l = alvos(c, m, 48);
		if (l.isEmpty()) return ultimo;
		int total = quantos(c.especie.id()), qual = c.getRandom().nextInt(total);
		if (qual == ultimo) qual = (qual + 1) % total;
		soltar(c, m, l, furia, qual);
		return qual;
	}

	static void soltar(Monstro c, ServerWorld m, List<PlayerEntity> l, boolean furia, int qual) {
		int n = qual % 3;
		if (ARMADOS.contains(c.especie.id()) && qual == comuns(c.especie.id())) {
			arma(c, m, l, furia);
			return;
		}
		switch (c.especie.id()) {
			case "mestre" -> {
				if (n == 0) chuva(c, m, l, furia, Elemento.LUZ, 16, NADA);
				else if (n == 1) explosao(c, m, furia ? 8 : 6, Elemento.SANGUE, 20, NADA);
				else investida(c, m, l, 18, Elemento.TRINDADE, NADA);
			}
			case "colosso" -> {
				if (n == 0) pisao(c, m, furia);
				else if (n == 1) meteoros(c, m, l, furia);
				else linha(c, m, l, furia, Elemento.CAOS, 18, NADA);
			}
			case "soberano", "soberano_2" -> {
				if (qual > 2) {
					if (n == 0) cruz(c, m, furia);
					else if (n == 1) eclipse(c, m, l);
					else for (int i = 0; i < 3; i++) Agenda.depois(i * 30 + 1, () -> passo(c, m, l, Elemento.SUPREMO, 24));
				} else if (n == 0) buracoNegro(c, m, furia, 26);
				else if (n == 1) passo(c, m, l, Elemento.ASTRAL, 22);
				else espiral(c, m, furia);
			}
			case "hidra" -> {
				// ácido do céu, jatos das três cabeças ou uma onda que joga longe
				if (n == 0) chuva(c, m, l, furia, Elemento.VENENO, 18, poe(StatusEffects.POISON, 5, 1));
				else if (n == 1) for (int i = 0; i < 3; i++) Agenda.depois(i * 14 + 1, () -> linha(c, m, l, furia, Elemento.VENENO, 18, poe(StatusEffects.POISON, 3, 1)));
				else explosao(c, m, furia ? 9 : 7, Elemento.AGUA, 22, poe(StatusEffects.SLOWNESS, 3, 1));
			}
			case "tita_areia" -> {
				if (n == 0) pisao(c, m, furia);
				else if (n == 1) chuva(c, m, l, furia, Elemento.TERRA, 20, poe(StatusEffects.BLINDNESS, 3, 0));
				else {
					explosao(c, m, furia ? 9 : 7, Elemento.TERRA, 26, poe(StatusEffects.SLOWNESS, 3, 3).andThen(ATORDOA));
					if (furia) Agenda.depois(34, () -> linha(c, m, l, true, Elemento.LUZ, 20, NADA));
				}
			}
			case "senhor_brasas" -> {
				if (n == 0) meteoros(c, m, l, furia);
				else if (n == 1) for (int i = 0; i < (furia ? 3 : 2); i++) Agenda.depois(i * 18 + 1, () -> linha(c, m, l, furia, Elemento.FOGO, 22, p -> p.setOnFireForTicks(100)));
				else for (int i = 0; i < (furia ? 3 : 2); i++) Agenda.depois(i * 32 + 1, () -> {
					if (pode(c)) investida(c, m, l, 26, Elemento.FOGO, NADA);
				});
			}
			case "devorador" -> {
				if (n == 0) buracoNegro(c, m, furia, 30);
				else if (n == 1) espiral(c, m, furia);
				else {
					chuva(c, m, l, furia, Elemento.ASTRAL, 22, poe(StatusEffects.LEVITATION, 1, 1));
					if (furia) Agenda.depois(50, () -> passo(c, m, l, Elemento.VAZIO, 26));
				}
			}
			case "forjador" -> {
				switch (qual) {
					case 0 -> malhadas(c, m, l, furia);
					case 1 -> laminas(c, m, l, furia);
					case 2 -> saltos(c, m, l, furia);
					case 3 -> metades(c, m, l, furia, Elemento.FOGO);
					default -> abrigos(c, m, furia);
				}
			}
			case "rei_partido" -> {
				switch (qual) {
					case 0 -> partir(c, m, l, furia);
					case 1 -> coroa(c, m, l, furia);
					case 2 -> metades(c, m, l, furia, Elemento.SUPREMO);
					case 3 -> saltos(c, m, l, furia);
					case 4 -> reflexos(c, m, l, furia);
					default -> laminas(c, m, l, furia);
				}
			}
			case "mestre_dojo" -> {
				switch (qual) {
					case 0 -> socos(c, m, l, furia);
					case 1 -> voadora(c, m, l, furia);
					case 2 -> palma(c, m, l, furia);
					case 3 -> espreitar(c, m, l);
					default -> milSocos(c, m, l, furia);
				}
			}
			case "tita_eras" -> ((Tita) c).golpe(m, l, qual, furia);
			case "ferrugem" -> {
				switch (qual) {
					case 0 -> pocas(c, m, l, furia ? 4 : 3, Elemento.TERRA);
					case 1, 4 -> lembrar(c, m, l, furia);
					case 2 -> laminas(c, m, l, furia);
					case 3 -> metades(c, m, l, furia, Elemento.TERRA);
					default -> buracoNegro(c, m, furia, 28);
				}
			}
			case "arauto" -> {
				if (n == 0) cruzDeLuz(c, m, l, furia);
				else if (n == 1) explosao(c, m, furia ? 7 : 5, Elemento.LUZ, 14, NADA);
				else investida(c, m, l, 14);
			}
			case "carcereiro" -> {
				if (n == 0) correntes(c, m, furia);
				else if (n == 1) cela(c, m, l, furia);
				else aneis(c, m, furia);
			}
			case "conde" -> {
				if (n == 0) enxame(c, m, l, furia);
				else if (n == 1) for (int i = 0; i < (furia ? 2 : 1); i++) Agenda.depois(i * 40 + 1, () -> passo(c, m, l, Elemento.SANGUE, 20, p -> c.heal(25)));
				else gotas(c, m, furia);
			}
			default -> {
				if (qual == 3) { // o ataque que só ele tem
					switch (c.especie.id()) {
						case "guarda_inverno" -> nevasca(c, m, furia);
						case "guarda_cinzas" -> vulcao(c, m, furia);
						case "guarda_tempestade" -> paraRaio(c, m, l, furia);
						case "guarda_podridao" -> pocas(c, m, l, furia ? 4 : 3);
						case "guarda_lua" -> cacada(c, m, l, furia);
						case "guarda_aurora" -> alvorada(c, m, furia);
						case "guarda_mares" -> ressaca(c, m, l, furia);
						case "guarda_montanhas" -> desabar(c, m, l, furia);
						case "guarda_abismo" -> olhar(c, m, l, furia);
						default -> metades(c, m, l, furia);
					}
					return;
				}
				Elemento cor = switch (c.especie.id()) {
					case "guarda_inverno" -> Elemento.GELO;
					case "guarda_cinzas" -> Elemento.FOGO;
					case "guarda_tempestade" -> Elemento.RAIO;
					case "guarda_podridao" -> Elemento.VENENO;
					case "guarda_lua" -> Elemento.ASTRAL;
					case "guarda_aurora" -> Elemento.LUZ;
					case "guarda_mares" -> Elemento.AGUA;
					case "guarda_montanhas" -> Elemento.TERRA;
					case "guarda_abismo" -> Elemento.VAZIO;
					default -> Elemento.SOMBRA;
				};
				Consumer<LivingEntity> e = switch (cor) {
					case GELO -> poe(StatusEffects.SLOWNESS, 3, 1);
					case FOGO -> p -> p.setOnFireForTicks(80);
					case VENENO -> poe(StatusEffects.POISON, 4, 1);
					case SOMBRA -> poe(StatusEffects.DARKNESS, 4, 0);
					default -> NADA;
				};
				if (n == 0) chuva(c, m, l, furia, cor, 13, e);
				else if (n == 1) explosao(c, m, furia ? 8 : 6, cor, 18, e);
				else if (cor == Elemento.FOGO) meteoros(c, m, l, furia);
				else if (cor == Elemento.TERRA) pisao(c, m, furia);
				else if (cor == Elemento.RAIO || cor == Elemento.ASTRAL || cor == Elemento.VAZIO) investida(c, m, l, 18, cor, NADA);
				else linha(c, m, l, furia, cor, 15, e);
			}
		}
	}

	// ---------- o Mestre do Dojo ----------
	/** Direita, esquerda, direita... cada soco mirado de novo, com um passo à frente; o último é um gancho que tira do chão. */
	private static void socos(Monstro c, ServerWorld m, List<PlayerEntity> l, boolean furia) {
		int n = furia ? 5 : 3;
		for (int i = 0; i <= n; i++) {
			int k = i, bate = 17 + i * 16;
			boolean fim = i == n;
			vez(c, l, bate, fim ? 20 : 15, (o, a) -> {
				c.animar(fim ? "gancho" : k % 2 == 0 ? "soco_d" : "soco_e");
				Vec3d v = new Vec3d(Math.cos(a), 0, Math.sin(a));
				zona(c, m, fim ? "cupula" : "giro", fim ? Elemento.LUZ : Elemento.RAIO, o.add(v.multiply(fim ? 2.2 : 2.4)), fim ? 2.8 : 1.8, fim ? 20 : 12, fim ? 20 : 15, p -> {
					if (fim) Util.empurrarDe(p, o, 0.3, 0.9);
				});
				Agenda.depois(fim ? 18 : 13, () -> {
					if (!pode(c)) return;
					c.setVelocity(v.x * 0.55, fim ? 0.3 : 0.05, v.z * 0.55);
					c.velocityModified = true;
					Util.som(m, fim ? "+bate_pesado" : "+soco_ar", c.getPos(), fim ? 0.8 : 0.9, 1.4);
				});
			});
		}
	}

	/** Atravessa o pátio de pé estendido e, onde pousa, gira a perna rente ao chão. */
	private static void voadora(Monstro c, ServerWorld m, List<PlayerEntity> l, boolean furia) {
		for (int i = 0; i < (furia ? 2 : 1); i++) Agenda.depois(1 + i * 52, () -> {
			if (!pode(c)) return;
			investida(c, m, l, 17, Elemento.VENTO, NADA);
			c.animar("voadora");
			Agenda.depois(26, () -> {
				if (!pode(c)) return;
				c.animar("giro");
				roda(c, m, Elemento.VENTO, c.getPos(), 3, 14, 20, p -> Util.efeito(p, StatusEffects.SLOWNESS, 2, 2));
				Agenda.depois(20, () -> Util.som(m, "+corte_pesado", c.getPos(), 0.7, 1.4));
			});
		});
	}

	/** Junta o ar nas duas mãos e solta uma onda reta; em fúria, três. */
	private static void palma(Monstro c, ServerWorld m, List<PlayerEntity> l, boolean furia) {
		Golpes.preso(m, "carga", Elemento.RAIO, c, null, Vec3d.ZERO, c.getWidth(), 20, 0);
		vez(c, l, 24, 22, (o, a) -> {
			c.animar("palma");
			for (int k = furia ? -1 : 0; k <= (furia ? 1 : 0); k++) reta(c, m, "pilar", Elemento.RAIO, o, a + k * 0.42, 7, 1.3, 18, 22, p -> Util.empurrarDe(p, o, 1.1, 0.35));
			Agenda.depois(22, () -> Util.som(m, "+estrondo", o, 1.3, 1.4));
		});
	}

	/** Fica de mãos abertas por dois segundos: quem bater leva de volta; quem esperar pega ele sem equilíbrio. */
	private static void espreitar(Monstro c, ServerWorld m, List<PlayerEntity> l) {
		c.animar("espera");
		c.espreita = 44;
		c.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 46, 9, false, false));
		Golpes.livre(m, "anel", Elemento.LUZ, c.getPos(), Vec3d.ZERO, 2, 44, 6);
		Util.som(m, "+sino_longe", c.getPos(), 1.2, 1.5);
		for (PlayerEntity p : l) Barra.avisar(p, Text.translatable("swordmasters.chefe.mestre_dojo.contra").formatted(net.minecraft.util.Formatting.GOLD));
		Agenda.depois(45, () -> {
			if (!pode(c) || c.espreita < 0) return;
			boolean caiu = c.contou;
			c.contou = false;
			if (caiu) return;
			c.abalar(0.12f);
			c.animar("nada");
		});
	}

	static void contragolpe(Monstro c, ServerWorld m, LivingEntity q) {
		c.contou = true;
		c.removeStatusEffect(StatusEffects.SLOWNESS);
		Golpes.livre(m, "portal", Elemento.LUZ, c.getPos(), Vec3d.ZERO, c.getHeight(), 0, 20);
		Util.som(m, "+apara", c.getPos(), 0.8, 1.6);
		Vec3d o = c.getPos(), v = q.getRotationVector().multiply(1, 0, 1);
		v = v.lengthSquared() < 0.01 ? new Vec3d(0, 0, 1) : v.normalize();
		if (q.squaredDistanceTo(c) < 24 * 24) c.teleport(q.getX() - v.x * 1.8, q.getY(), q.getZ() - v.z * 1.8, false);
		c.animar("gancho");
		Vec3d aqui = c.getPos();
		zona(c, m, "giro", Elemento.LUZ, aqui, 2.8, 20, 18, p -> Util.empurrarDe(p, aqui, 0.9, 0.6));
		Agenda.depois(18, () -> Util.som(m, "+bate_pesado", aqui, 0.8, 1.5));
	}

	/** Uma chuva de socos no lugar: um leque inteiro na frente dele, por um segundo e meio. Dê a volta. */
	private static void milSocos(Monstro c, ServerWorld m, List<PlayerEntity> l, boolean furia) {
		vez(c, l, 24, 23, (o, a) -> {
			c.animar("mil_socos");
			for (int i = 0; i < (furia ? 14 : 10); i++) {
				double g = a + (c.getRandom().nextDouble() - 0.5) * 1.1, r = 1.6 + c.getRandom().nextDouble() * 3.2;
				Vec3d q = o.add(Math.cos(g) * r, 0, Math.sin(g) * r);
				Agenda.depois(1 + i * 2, () -> zona(c, m, "cupula", Elemento.RAIO, q, 1.3, 8, 18, NADA));
				if (i % 2 == 0) Agenda.depois(19 + i * 2, () -> Util.som(m, "+bate_soco", q, 1.2, 1));
			}
			Agenda.depois(44, () -> {
				if (!pode(c)) return;
				c.animar("palma");
				leque(c, m, "pilar", Elemento.LUZ, o, a, 1.2, 6, 17, 22, p -> Util.empurrarDe(p, o, 1.3, 0.4));
				Agenda.depois(22, () -> Util.som(m, "+estrondo", o, 1.4, 1.3));
			});
		});
	}

	// ---------- a sequência que cada um faz com a própria arma ----------
	private static double rumo(Monstro c, LivingEntity p) {
		return Math.atan2(p.getZ() - c.getZ(), p.getX() - c.getX());
	}

	/** Um golpe da sequência: escolhe o rumo quando o aviso aparece, vira o corpo para lá e só então fere. */
	private static void vez(Monstro c, List<PlayerEntity> l, int impacto, int aviso, java.util.function.BiConsumer<Vec3d, Double> faz) {
		Agenda.depois(Math.max(1, impacto - aviso), () -> {
			if (!pode(c)) return;
			PlayerEntity p = l.stream().filter(Util::vale).min(java.util.Comparator.comparingDouble(c::squaredDistanceTo)).orElse(null);
			if (p == null) return;
			double a = rumo(c, p);
			float g = (float) Math.toDegrees(a) - 90;
			c.getNavigation().stop();
			c.setYaw(g);
			c.setBodyYaw(g);
			c.setHeadYaw(g);
			faz.accept(c.getPos(), a);
		});
	}

	/** A área que a lâmina varre, em leque: de um lado ao outro, até o alcance dela. */
	private static void leque(Monstro c, ServerWorld m, String forma, Elemento cor, Vec3d o, double rumo, double abre, double alcance, float dano, int espera, Consumer<LivingEntity> e) {
		for (double r = 2; r <= alcance; r += 2.3) {
			int n = Math.max(1, (int) Math.round(abre * r / 2.3));
			for (int i = 0; i < n; i++) {
				double a = rumo + (n == 1 ? 0 : ((double) i / (n - 1) - 0.5) * abre);
				zona(c, m, forma, cor, o.add(Math.cos(a) * r, 0, Math.sin(a) * r), 1.35, dano, espera, e);
			}
		}
	}

	/** Em linha reta a partir dele; cada ponto sai um tique depois do anterior. */
	static void reta(Monstro c, ServerWorld m, String forma, Elemento cor, Vec3d o, double rumo, int quantas, double raio, float dano, int espera, Consumer<LivingEntity> e) {
		Vec3d v = new Vec3d(Math.cos(rumo), 0, Math.sin(rumo)).multiply(raio * 1.7);
		Golpes.linha(m, forma, cor, o.add(v), v, raio, espera, 1, quantas);
		for (int i = 1; i <= quantas; i++) zona(c, m, "", cor, o.add(v.multiply(i)), raio, dano, espera + i, e);
	}

	static void roda(Monstro c, ServerWorld m, Elemento cor, Vec3d o, double r, float dano, int espera, Consumer<LivingEntity> e) {
		Golpes.livre(m, "anel", cor, o, Vec3d.ZERO, r, espera, 14);
		Agenda.depois(espera, () -> {
			if (pode(c)) for (LivingEntity p : vitimas(c, m, 40)) if (Math.abs(plano(p.getPos(), o) - r) < 1.5 && Math.abs(p.getY() - o.y) < 1.2) { // pular na hora certa também escapa
				bater(c, p, dano);
				e.accept(p);
			}
		});
	}

	private static void ar(Monstro c, ServerWorld m, int quando, String som, double tom) {
		Agenda.depois(quando, () -> {
			if (pode(c)) Util.som(m, som, c.getPos(), tom, 2);
		});
	}

	private static void arma(Monstro c, ServerWorld m, List<PlayerEntity> l, boolean furia) {
		String id = c.especie.id();
		c.animar("arma");
		dizer(c, m, Text.translatable("swordmasters.golpe_arma." + id).formatted(net.minecraft.util.Formatting.GOLD));
		float f = furia ? 1.15f : 1;
		switch (id) {
			case "arauto" -> { // dois cortes de luz e a sentença: uma cruz de pilares
				vez(c, l, 20, 14, (o, a) -> leque(c, m, "lamina", Elemento.LUZ, o, a, 1.9, 5, 14 * f, 14, NADA));
				vez(c, l, 34, 11, (o, a) -> leque(c, m, "lamina", Elemento.LUZ, o, a, 1.9, 5, 14 * f, 11, NADA));
				vez(c, l, 58, 20, (o, a) -> {
					for (int i = 0; i < 4; i++) reta(c, m, "pilar", Elemento.LUZ, o, a + i * Math.PI / 2, i == 0 ? 8 : 5, 1.4, 18 * f, 20, NADA);
				});
				for (int t : new int[]{20, 34, 58}) ar(c, m, t, "block.amethyst_block.chime", 0.8);
			}
			case "carcereiro" -> { // a lanterna puxa você pela corrente para dentro do giro da chave
				Agenda.depois(18, () -> {
					if (!pode(c)) return;
					Util.som(m, "block.chain.place", c.getPos(), 0.5, 3);
					for (PlayerEntity p : alvos(c, m, 20)) {
						Golpes.preso(m, "corrente", Elemento.ASTRAL, c, p, Vec3d.ZERO, 0.4, 4, 14);
						Agenda.repetir(5, 2, i -> {
							if (pode(c) && plano(p.getPos(), c.getPos()) > 3) Util.empurrarDe(p, c.getPos(), -0.62, 0.06);
						});
					}
				});
				vez(c, l, 42, 18, (o, a) -> zona(c, m, "giro", Elemento.WITHER, o, 4.6, 17 * f, 18, NADA));
				vez(c, l, 68, 20, (o, a) -> leque(c, m, "rachadura", Elemento.WITHER, o, a, 0.7, 7, 20 * f, 20, ATORDOA));
			}
			case "conde" -> { // quatro estocadas seguidas e um corte que bebe o sangue
				for (int t : new int[]{16, 25, 34, 43}) {
					vez(c, l, t, 10, (o, a) -> reta(c, m, "espinhos", Elemento.SANGUE, o, a, 6, 0.95, 11 * f, 9, NADA));
					ar(c, m, t, "entity.player.attack.sweep", 1.6);
				}
				vez(c, l, 62, 15, (o, a) -> leque(c, m, "lamina", Elemento.SANGUE, o, a, 2.6, 5.2, 18 * f, 15, p -> c.heal(40)));
				ar(c, m, 62, "entity.player.attack.sweep", 0.7);
			}
			case "guarda_inverno" -> { // dois cortes que deixam gelo e a espada fincada, que congela em volta
				for (int t : new int[]{22, 42}) vez(c, l, t, 15, (o, a) -> leque(c, m, "espinhos", Elemento.GELO, o, a, 1.8, 5, 14 * f, 15, poe(StatusEffects.SLOWNESS, 2, 1)));
				vez(c, l, 68, 22, (o, a) -> {
					roda(c, m, Elemento.GELO, o, 3, 18 * f, 22, poe(StatusEffects.SLOWNESS, 3, 3));
					roda(c, m, Elemento.GELO, o, 7, 18 * f, 30, poe(StatusEffects.SLOWNESS, 3, 3));
				});
				ar(c, m, 68, "block.glass.break", 0.6);
			}
			case "guarda_tempestade" -> { // chama o raio para a lâmina, devolve em linha e depois na sua cabeça
				Agenda.depois(18, () -> {
					if (!pode(c)) return;
					Golpes.zona(m, "relampago", Elemento.RAIO, c.getPos(), 1.4, 1, c.getPos());
					Util.som(m, "item.trident.thunder", c.getPos(), 1.4, 1.5);
				});
				vez(c, l, 40, 16, (o, a) -> {
					for (int k = -1; k <= (furia ? 1 : -1); k++) if (furia) reta(c, m, "relampago", Elemento.RAIO, o, a + k * 0.4, 8, 1.2, 18 * f, 16, NADA);
					if (!furia) reta(c, m, "relampago", Elemento.RAIO, o, a, 8, 1.2, 18, 16, NADA);
				});
				Agenda.depois(44, () -> {
					for (PlayerEntity p : l) if (Util.vale(p)) zona(c, m, "relampago", Elemento.RAIO, p.getPos(), 2.8, 22 * f, 20, ATORDOA);
				});
			}
			case "guarda_aurora" -> { // duas estocadas de luz, uma volta da lança e o amanhecer fincado no chão
				vez(c, l, 20, 14, (o, a) -> reta(c, m, "pilar", Elemento.LUZ, o, a, 8, 1, 14 * f, 14, NADA));
				vez(c, l, 34, 9, (o, a) -> reta(c, m, "pilar", Elemento.LUZ, o, a, 8, 1, 14 * f, 9, NADA));
				vez(c, l, 54, 14, (o, a) -> zona(c, m, "giro", Elemento.LUZ, o, 5.2, 17 * f, 14, NADA));
				vez(c, l, 80, 18, (o, a) -> {
					for (int i = 0; i < 6; i++) reta(c, m, "pilar", Elemento.LUZ, o, a + i * Math.PI / 3, 5, 1.3, 20 * f, 18, NADA);
				});
				for (int t : new int[]{20, 34, 54, 80}) ar(c, m, t, "block.amethyst_block.chime", 0.6 + t * 0.008);
			}
			case "guarda_mares" -> { // fura de baixo para cima, crava, varre e chama a onda
				vez(c, l, 24, 16, (o, a) -> leque(c, m, "lamina", Elemento.AGUA, o, a, 1.3, 5.4, 15 * f, 16, NADA));
				vez(c, l, 42, 12, (o, a) -> reta(c, m, "terremoto", Elemento.AGUA, o, a, 6, 1.3, 16 * f, 12, poe(StatusEffects.SLOWNESS, 2, 1)));
				vez(c, l, 62, 14, (o, a) -> zona(c, m, "giro", Elemento.AGUA, o, 5.4, 17 * f, 14, NADA));
				vez(c, l, 84, 16, (o, a) -> {
					for (int i = 0; i < 3; i++) roda(c, m, Elemento.AGUA, o, 3.4 + i * 3.2, 20 * f, 16 + i * 7, NADA);
				});
				for (int t : new int[]{24, 42, 62, 84}) ar(c, m, t, "entity.player.splash.high_speed", 0.7);
			}
			case "guarda_crepusculo" -> { // duas voltas da foice: primeiro perto, depois longe
				vez(c, l, 26, 20, (o, a) -> zona(c, m, "giro", Elemento.SOMBRA, o, 4.4, 17 * f, 20, poe(StatusEffects.DARKNESS, 3, 0)));
				vez(c, l, 52, 20, (o, a) -> {
					roda(c, m, Elemento.SOMBRA, o, 5.6, 17 * f, 20, poe(StatusEffects.DARKNESS, 3, 0));
					roda(c, m, Elemento.SOMBRA, o, 8.6, 17 * f, 24, poe(StatusEffects.DARKNESS, 3, 0));
				});
				for (int t : new int[]{26, 52}) ar(c, m, t, "entity.player.attack.sweep", 0.5);
			}
			case "guarda_podridao" -> { // cada corte semeia uma poça; o último arranca a colheita do chão
				for (int t : new int[]{24, 48}) vez(c, l, t, 17, (o, a) -> {
					leque(c, m, "lamina", Elemento.VENENO, o, a, 1.9, 5, 13 * f, 17, poe(StatusEffects.POISON, 4, 1));
					Vec3d q = o.add(Math.cos(a) * 4, 0, Math.sin(a) * 4);
					Agenda.depois(17, () -> {
						if (!pode(c)) return;
						Golpes.livre(m, "poca", Elemento.VENENO, q, Vec3d.ZERO, 2.4, 6, 70);
						for (int k = 1; k < 8; k++) Agenda.depois(k * 10, () -> {
							if (Util.vale(c)) for (LivingEntity x : vitimas(c, m, 40)) if (plano(x.getPos(), q) < 2.3 && Math.abs(x.getY() - q.y) < 1.5) bater(c, x, 4);
						});
					});
				});
				vez(c, l, 74, 18, (o, a) -> reta(c, m, "espinhos", Elemento.VENENO, o, a, 8, 1.4, 19 * f, 18, poe(StatusEffects.POISON, 5, 2)));
			}
			case "mestre" -> { // fogo, vento e sangue, um corte de cada, e os três de uma vez
				Elemento[] e = {Elemento.FOGO, Elemento.VENTO, Elemento.SANGUE};
				int[] t = {18, 31, 44};
				for (int i = 0; i < 3; i++) {
					Elemento cor = e[i];
					vez(c, l, t[i], 12, (o, a) -> leque(c, m, "lamina", cor, o, a, 2, 5, 14 * f, 12, cor == Elemento.FOGO ? p -> p.setOnFireForTicks(60) : cor == Elemento.VENTO ? p -> Util.empurrarDe(p, c.getPos(), 0.9, 0.3) : p -> c.heal(20)));
					ar(c, m, t[i], "entity.player.attack.sweep", 0.8 + i * 0.2);
				}
				vez(c, l, 70, 22, (o, a) -> {
					for (int i = 0; i < 3; i++) reta(c, m, Golpes.forma(e[i]), e[i], o, a + (i - 1) * 0.42, 8, 1.35, 20 * f, 22, NADA);
				});
			}
			case "soberano" -> { // primeiro o eclipse por fora, colado nele é seguro; depois o contrário
				vez(c, l, 30, 24, (o, a) -> {
					for (int i = 0; i < 3; i++) roda(c, m, Elemento.ASTRAL, o, 5.4 + i * 2.9, 20 * f, 24, NADA);
				});
				vez(c, l, 60, 24, (o, a) -> zona(c, m, "cupula", Elemento.VAZIO, o, 6, 22 * f, 24, ATORDOA));
				ar(c, m, 30, "entity.player.attack.sweep", 0.5);
			}
			case "soberano_2" -> { // as duas lâminas se cruzam: um X no chão, uma volta e outro X maior
				vez(c, l, 22, 16, (o, a) -> {
					for (int i = 0; i < 4; i++) reta(c, m, "espinhos", i % 2 == 0 ? Elemento.SUPREMO : Elemento.VAZIO, o, a + Math.PI / 4 + i * Math.PI / 2, 5, 1.3, 20 * f, 16, NADA);
				});
				vez(c, l, 46, 18, (o, a) -> zona(c, m, "giro", Elemento.SUPREMO, o, 5.2, 20 * f, 18, NADA));
				vez(c, l, 72, 22, (o, a) -> {
					for (int i = 0; i < 4; i++) reta(c, m, "pilar", i % 2 == 0 ? Elemento.SUPREMO : Elemento.VAZIO, o, a + i * Math.PI / 2, 9, 1.4, 24 * f, 22, NADA);
				});
			}
			case "senhor_brasas" -> { // arrasta a lâmina e o chão pega fogo; depois a parte ao meio
				vez(c, l, 26, 20, (o, a) -> reta(c, m, "pilar", Elemento.FOGO, o, a, 10, 1.35, 20 * f, 20, p -> p.setOnFireForTicks(100)));
				vez(c, l, 56, 22, (o, a) -> {
					for (int k = furia ? -2 : -1; k <= (furia ? 2 : 1); k++) reta(c, m, "pilar", Elemento.FOGO, o, a + k * 0.5, 7, 1.3, 22 * f, 22, p -> p.setOnFireForTicks(100));
				});
				ar(c, m, 26, "item.firecharge.use", 0.6);
				ar(c, m, 56, "entity.generic.explode", 0.8);
			}
			case "forjador" -> { // três marteladas no compasso, cada anel maior, e a quarta com tudo
				int[] t = {22, 40, 58};
				for (int i = 0; i < 3; i++) {
					double r = 3 + i * 3;
					vez(c, l, t[i], 18, (o, a) -> roda(c, m, Elemento.FOGO, o, r, 20 * f, 18, p -> p.setOnFireForTicks(60)));
					ar(c, m, t[i], "block.anvil.land", 0.6 + i * 0.15);
				}
				vez(c, l, 84, 26, (o, a) -> {
					leque(c, m, "rachadura", Elemento.FOGO, o, a, 1.3, 9, 26 * f, 26, ATORDOA);
				});
				ar(c, m, 84, "item.mace.smash_ground_heavy", 0.5);
			}
			case "rei_partido" -> { // a metade de luz corta perto, a de sombra corta longe, e as duas se juntam em linha
				vez(c, l, 28, 22, (o, a) -> leque(c, m, "lamina", Elemento.LUZ, o, a, 3, 6, 24 * f, 22, NADA));
				vez(c, l, 54, 22, (o, a) -> {
					roda(c, m, Elemento.VAZIO, o, 8, 24 * f, 22, poe(StatusEffects.WEAKNESS, 4, 1));
					roda(c, m, Elemento.VAZIO, o, 11, 24 * f, 25, poe(StatusEffects.WEAKNESS, 4, 1));
				});
				vez(c, l, 82, 24, (o, a) -> {
					reta(c, m, "pilar", Elemento.SUPREMO, o, a, 10, 2, 30 * f, 24, ATORDOA);
				});
				for (int t : new int[]{28, 54, 82}) ar(c, m, t, "item.trident.thunder", 1.7);
			}
			case "ferrugem" -> { // o peso racha o chão e puxa quem está perto para o corte que vem depois
				vez(c, l, 30, 24, (o, a) -> {
					Vec3d q = o.add(Math.cos(a) * 5, 0, Math.sin(a) * 5);
					zona(c, m, "rachadura", Elemento.TERRA, q, 4, 26 * f, 24, poe(StatusEffects.SLOWNESS, 3, 3));
					Agenda.depois(26, () -> Agenda.repetir(6, 2, i -> {
						if (pode(c)) for (PlayerEntity p : alvos(c, m, 14)) if (plano(p.getPos(), c.getPos()) > 3.5) Util.empurrarDe(p, c.getPos(), -0.5, 0.05);
					}));
				});
				vez(c, l, 64, 24, (o, a) -> leque(c, m, "lamina", Elemento.TERRA, o, a, 3.4, 7, 28 * f, 24, p -> Util.empurrarDe(p, c.getPos(), 1.3, 0.4)));
				ar(c, m, 30, "item.mace.smash_ground_heavy", 0.5);
				ar(c, m, 64, "entity.player.attack.sweep", 0.4);
			}
			default -> {}
		}
	}

	// ---------- Forjador Primordial ----------
	/** Bate o malho e o chão racha em raios; cada batida gira os raios: ande para o vão e volte. */
	private static void malhadas(Monstro c, ServerWorld m, List<PlayerEntity> l, boolean furia) {
		Vec3d o = c.getPos();
		double a0 = Math.atan2(l.get(0).getZ() - o.z, l.get(0).getX() - o.x);
		int raios = furia ? 8 : 6;
		for (int i = 0; i < (furia ? 4 : 3); i++) {
			double giro = a0 + i * Math.PI / raios;
			Agenda.depois(1 + i * 30, () -> {
				if (!pode(c)) return;
				c.animar("pisao");
				zona(c, m, "rachadura", Elemento.FOGO, o, 3.2, 26, 24, ATORDOA);
				Agenda.depois(24, () -> {
					Util.som(m, "block.anvil.land", o, 0.5, 2.5);
					Util.som(m, "entity.generic.explode", o, 0.8, 1.5);
				});
				for (int b = 0; b < raios; b++) {
					double a = giro + b * Math.PI * 2 / raios;
					Vec3d v = new Vec3d(Math.cos(a) * 2.5, 0, Math.sin(a) * 2.5);
					Golpes.linha(m, "pilar", Elemento.FOGO, o.add(v.multiply(0.6)), v, 1.35, 25, 1, 6);
					for (int k = 1; k <= 6; k++) zona(c, m, "", Elemento.FOGO, o.add(v.multiply(k + 0.6)), 1.35, 24, 24 + k, p -> p.setOnFireForTicks(60));
				}
			});
		}
	}

	/** Lâminas gigantes caem em fila, de um lado ao outro da arena: ache a faixa livre. */
	private static void laminas(Monstro c, ServerWorld m, List<PlayerEntity> l, boolean furia) {
		c.animar("invocar");
		Golpes.preso(m, "carga", Elemento.SUPREMO, c, null, Vec3d.ZERO, c.getWidth() * 0.7, 26, 0);
		Util.som(m, "block.smithing_table.use", c.getPos(), 0.5, 3);
		Vec3d o = new Vec3d(c.casa().x, l.get(0).getY(), c.casa().z);
		if (plano(o, c.getPos()) > 12) o = c.getPos();
		Vec3d meio = o;
		for (int volta = 0; volta < (furia ? 3 : 2); volta++) {
			boolean deitado = volta % 2 == 1;
			for (int fila = 0; fila < 5; fila++) {
				double x = (fila - 2) * 5 + (volta == 2 ? 2.5 : 0);
				int quando = 1 + volta * 40 + fila * 5;
				for (int k = -2; k <= 2; k++) {
					Vec3d q = meio.add(deitado ? k * 5 + (fila % 2) * 2.5 : x, 0, deitado ? x : k * 5 + (fila % 2) * 2.5);
					if (plano(q, meio) < 14) Agenda.depois(quando, () -> zona(c, m, "espada", Elemento.SUPREMO, q, 2, 24, 24, NADA));
				}
				Agenda.depois(quando + 24, () -> Util.som(m, "item.trident.hit_ground", meio, 0.6, 2));
			}
		}
		for (PlayerEntity p : l) for (int i = 0; i < (furia ? 3 : 2); i++) Agenda.depois(14 + i * 34, () -> {
			if (Util.vale(p)) zona(c, m, "espada", Elemento.FOGO, p.getPos(), 2.4, 24, 22, NADA);
		});
	}

	/** Pula em cima de você com o malho; a última queda solta a onda. */
	private static void saltos(Monstro c, ServerWorld m, List<PlayerEntity> l, boolean furia) {
		int n = furia ? 3 : 2;
		for (int i = 0; i < n; i++) Agenda.depois(1 + i * 38, () -> {
			PlayerEntity p = l.get(c.getRandom().nextInt(l.size()));
			if (!pode(c) || !Util.vale(p)) return;
			Golpes.zona(m, "rachadura", Elemento.FOGO, p.getPos(), 4, 26, p.getPos());
			salto(c, m, p, Elemento.TERRA, 28, ATORDOA);
		});
		Agenda.depois(1 + n * 38, () -> {
			if (pode(c)) pisao(c, m, furia);
		});
	}

	/** Três espadas caem e o resto da arena vira brasa: só ao lado delas é seguro. */
	private static void abrigos(Monstro c, ServerWorld m, boolean furia) {
		c.animar("invocar");
		Vec3d o = c.getPos();
		double a0 = c.getRandom().nextDouble() * 6.283;
		int quantas = furia ? 2 : 3;
		List<Vec3d> l = new java.util.ArrayList<>();
		Elemento[] cores = {Elemento.FOGO, Elemento.VENTO, Elemento.SANGUE};
		Util.som(m, "block.bell.resonate", o, 0.6, 3);
		for (int i = 0; i < quantas; i++) {
			double a = a0 + i * Math.PI * 2 / quantas;
			Vec3d q = o.add(Math.cos(a) * 8, 0, Math.sin(a) * 8);
			l.add(q);
			Golpes.livre(m, "abrigo", cores[i], q, Vec3d.ZERO, 3, 18, 74);
		}
		Agenda.depois(18, () -> Util.som(m, "block.anvil.land", o, 0.7, 2.5));
		for (PlayerEntity p : alvos(c, m, 24)) Barra.avisar(p, Text.translatable("swordmasters.aviso.abrigo"));
		Golpes.livre(m, "forno", Elemento.FOGO, o, Vec3d.ZERO, 23, 80, 16);
		Agenda.depois(56, () -> {
			if (pode(c)) c.animar("pisao");
		});
		Agenda.depois(80, () -> {
			if (!pode(c)) return;
			Util.onda(m, Elemento.FOGO, o, 22);
			Util.som(m, "entity.warden.sonic_boom", o, 0.5, 3);
			Util.som(m, "entity.generic.explode", o, 0.5, 3);
			for (LivingEntity p : vitimas(c, m, 40)) if (plano(p.getPos(), o) < 23 && l.stream().noneMatch(q -> plano(p.getPos(), q) < 3.3)) {
				bater(c, p, 34);
				p.setOnFireForTicks(80);
			}
		});
	}

	// ---------- Rei Partido ----------
	/** O espadão corta o chão em leque; cada corte volta pelo vão do anterior. */
	private static void partir(Monstro c, ServerWorld m, List<PlayerEntity> l, boolean furia) {
		for (int i = 0; i < (furia ? 4 : 3); i++) {
			int vez = i;
			Agenda.depois(1 + i * 24, () -> {
				PlayerEntity p = l.get(vez % l.size());
				if (!pode(c) || !Util.vale(p)) return;
				c.animar("corte");
				Vec3d o = c.getPos();
				double a0 = Math.atan2(p.getZ() - o.z, p.getX() - o.x) + (vez % 2 == 0 ? 0 : 0.24);
				Elemento cor = vez % 2 == 0 ? Elemento.LUZ : Elemento.VAZIO;
				for (int k = -2; k <= 2; k++) {
					double a = a0 + k * 0.48;
					Vec3d v = new Vec3d(Math.cos(a) * 2.6, 0, Math.sin(a) * 2.6);
					Golpes.linha(m, Golpes.forma(cor), cor, o.add(v), v, 1.45, 22, 1, 8);
					for (int q = 1; q <= 8; q++) zona(c, m, "", cor, o.add(v.multiply(q)), 1.45, 26, 22 + q, NADA);
				}
				Agenda.depois(22, () -> Util.som(m, "item.trident.thunder", o, 1.6, 1));
			});
		}
	}

	/** Um anel de espadas se fecha até ele. Há sempre uma falha, e ela gira. */
	private static void coroa(Monstro c, ServerWorld m, List<PlayerEntity> l, boolean furia) {
		c.animar("invocar");
		dizer(c, m, Text.translatable("swordmasters.chefe.rei_partido.coroa").formatted(net.minecraft.util.Formatting.LIGHT_PURPLE));
		Vec3d o = c.getPos();
		PlayerEntity p = l.get(0);
		double vao = Math.atan2(p.getZ() - o.z, p.getX() - o.x), lado = c.getRandom().nextBoolean() ? 0.42 : -0.42;
		Golpes.preso(m, "carga", Elemento.SUPREMO, c, null, Vec3d.ZERO, c.getWidth() * 0.7, 24, 0);
		int voltas = furia ? 5 : 4;
		for (int i = 0; i < voltas; i++) {
			double raio = 15 - i * (furia ? 2.5 : 3), meio = vao + lado * i;
			int quantas = (int) Math.round(raio * 1.9);
			Agenda.depois(6 + i * 17, () -> {
				if (!pode(c)) return;
				Util.som(m, "item.trident.riptide_1", o, 0.7, 1.5);
				for (int k = 0; k < quantas; k++) {
					double a = Math.PI * 2 * k / quantas, d = Math.abs(Math.atan2(Math.sin(a - meio), Math.cos(a - meio)));
					if (d * raio > 3.2) zona(c, m, "espada", k % 2 == 0 ? Elemento.LUZ : Elemento.VAZIO, o.add(Math.cos(a) * raio, 0, Math.sin(a) * raio), 1.6, 25, 26, NADA);
				}
			});
		}
		if (furia) Agenda.depois(6 + voltas * 17 + 20, () -> {
			if (pode(c)) explosao(c, m, 5, Elemento.SUPREMO, 28, NADA);
		});
	}

	/** As metades se separam: vultos dele atravessam a arena de lados opostos, e o último é o verdadeiro. */
	private static void reflexos(Monstro c, ServerWorld m, List<PlayerEntity> l, boolean furia) {
		c.animar("investida");
		int n = furia ? 5 : 3;
		for (int i = 0; i < n; i++) {
			int vez = i;
			Agenda.depois(1 + i * 15, () -> {
				PlayerEntity p = l.get(c.getRandom().nextInt(l.size()));
				if (!pode(c) || !Util.vale(p)) return;
				double a = c.getRandom().nextDouble() * Math.PI * 2;
				Vec3d v = new Vec3d(Math.cos(a), 0, Math.sin(a)), de = p.getPos().subtract(v.multiply(11));
				Elemento cor = vez % 2 == 0 ? Elemento.LUZ : Elemento.VAZIO;
				Golpes.vulto(m, cor, c, de, v.multiply(22), 20, 12);
				Golpes.linha(m, Golpes.forma(cor), cor, de.add(v.multiply(2)), v.multiply(2.6), 1.5, 22, 1, 8);
				for (int q = 0; q < 8; q++) zona(c, m, "", cor, de.add(v.multiply(2 + q * 2.6)), 1.5, 24, 22 + q, NADA);
			});
		}
		Agenda.depois(1 + n * 15 + 12, () -> {
			if (pode(c)) investida(c, m, l, 30, Elemento.SUPREMO, NADA);
		});
	}

	// ---------- o ataque próprio de cada Guardião ----------
	/** O vento empurra para um lado e o gelo nasce embaixo de quem para: ande contra ele. */
	private static void nevasca(Monstro c, ServerWorld m, boolean furia) {
		c.animar("invocar");
		double a = c.getRandom().nextDouble() * Math.PI * 2;
		Vec3d o = c.getPos(), v = new Vec3d(Math.cos(a), 0, Math.sin(a));
		Golpes.livre(m, "nevasca", Elemento.GELO, o, v, 18, 12, 96);
		Util.som(m, "item.elytra.flying", o, 0.7, 0.8);
		Agenda.repetir(20, 5, i -> {
			if (!pode(c) || i < 2) return;
			if (i % 6 == 2) Util.som(m, "entity.player.hurt_freeze", o, 0.6, 1);
			for (LivingEntity p : vitimas(c, m, 18)) {
				soprar(p, v, 0.13);
				if (i % (furia ? 3 : 4) == 2) zona(c, m, "espinhos", Elemento.GELO, p.getPos(), 1.5, 15, 16, poe(StatusEffects.SLOWNESS, 2, 1));
			}
		});
	}

	private static void soprar(LivingEntity p, Vec3d v, double f) {
		Vec3d x = p.getVelocity();
		Util.empurrar(p, x.x + v.x * f, x.z + v.z * f, x.y);
	}

	/** Feixes de luz giram devagar em volta: ande junto com eles. */
	private static void alvorada(Monstro c, ServerWorld m, boolean furia) {
		c.animar("invocar");
		Vec3d o = c.getPos();
		double a0 = c.getRandom().nextDouble() * 6, lado = (c.getRandom().nextBoolean() ? 1 : -1) * 0.21;
		int raios = furia ? 5 : 4;
		Util.som(m, "block.beacon.power_select", o, 0.7, 2.5);
		for (int k = 0; k < 11; k++) for (int b = 0; b < raios; b++) {
			double a = a0 + b * Math.PI * 2 / raios + k * lado;
			Agenda.depois(1 + k * 9, () -> {
				if (pode(c)) reta(c, m, "pilar", Elemento.LUZ, o, a, 7, 1.05, 16, 20, NADA);
			});
		}
	}

	/** Uma parede de ondas atravessa a arena com uma brecha: corra para ela. */
	private static void ressaca(Monstro c, ServerWorld m, List<PlayerEntity> l, boolean furia) {
		c.animar("invocar");
		Util.som(m, "item.trident.riptide_3", c.getPos(), 0.5, 3);
		for (int vez = 0; vez < (furia ? 3 : 2); vez++) Agenda.depois(8 + vez * 46, () -> {
			if (!pode(c)) return;
			PlayerEntity p = l.get(c.getRandom().nextInt(l.size()));
			if (!Util.vale(p)) return;
			double a = c.getRandom().nextDouble() * 6.283;
			Vec3d v = new Vec3d(Math.cos(a), 0, Math.sin(a)), t = new Vec3d(-v.z, 0, v.x), de = p.getPos().subtract(v.multiply(11));
			int livre = c.getRandom().nextInt(7) - 3;
			for (int s = -4; s <= 4; s++) {
				if (s == livre || s == livre + 1) continue;
				Vec3d q = de.add(t.multiply(s * 2.7));
				for (int i = 0; i < 9; i++) {
					Vec3d z = q.add(v.multiply(i * 2.7));
					Agenda.depois(1 + i * 4, () -> zona(c, m, "terremoto", Elemento.AGUA, z, 1.5, 19, 22, x -> Util.empurrar(x, v.x * 0.8, v.z * 0.8, 0.3)));
				}
			}
		});
	}

	/** Pedras caem em volta e abrem anéis; ficar embaixo de uma é pior do que correr. */
	private static void desabar(Monstro c, ServerWorld m, List<PlayerEntity> l, boolean furia) {
		c.animar("pisao");
		Util.som(m, "entity.warden.roar", c.getPos(), 0.5, 3);
		for (PlayerEntity p : l) for (int i = 0; i < (furia ? 5 : 4); i++) Agenda.depois(10 + i * 22, () -> {
			if (!pode(c) || !Util.vale(p)) return;
			Vec3d q = p.getPos();
			Golpes.livre(m, "meteoro", Elemento.TERRA, q, Vec3d.ZERO, 3, 24, 10);
			zona(c, m, "espinhos", Elemento.TERRA, q, 3, 22, 24, ATORDOA);
			Agenda.depois(24, () -> {
				if (!pode(c)) return;
				Util.som(m, "entity.generic.explode", q, 0.6, 2);
				roda(c, m, Elemento.TERRA, q, 6, 14, 12, NADA);
			});
		});
	}

	/** O olho abre: quem estiver olhando para ele quando o brilho acabar leva o golpe. */
	private static void olhar(Monstro c, ServerWorld m, List<PlayerEntity> l, boolean furia) {
		c.animar("feixe");
		dizer(c, m, Text.translatable("swordmasters.aviso.vire").formatted(net.minecraft.util.Formatting.AQUA));
		for (int vez = 0; vez < (furia ? 3 : 2); vez++) {
			Agenda.depois(1 + vez * 44, () -> {
				if (!pode(c)) return;
				Golpes.preso(m, "carga", Elemento.VAZIO, c, null, Vec3d.ZERO, c.getWidth() + 1.5, 34, 6);
				Util.som(m, "entity.warden.sonic_charge", c.getPos(), 1.1, 3);
			});
			Agenda.depois(36 + vez * 44, () -> {
				if (!pode(c)) return;
				Util.som(m, "entity.warden.sonic_boom", c.getPos(), 0.9, 3);
				Util.onda(m, Elemento.VAZIO, c.getPos(), 14);
				for (LivingEntity x : vitimas(c, m, 40)) {
					Vec3d v = c.getPos().add(0, c.getHeight() * 0.6, 0).subtract(x.getEyePos());
					if (!x.canSee(c) || x.getRotationVector().dotProduct(v.normalize()) < 0.45) continue;
					bater(c, x, 24);
					Util.efeito(x, StatusEffects.DARKNESS, 4, 0);
					Util.efeito(x, StatusEffects.WEAKNESS, 5, 1);
				}
			});
		}
	}

	/** Braços de fogo giram para fora: fique entre eles. */
	private static void vulcao(Monstro c, ServerWorld m, boolean furia) {
		c.animar("pisao");
		Vec3d o = c.getPos();
		double a0 = c.getRandom().nextDouble() * 6, lado = c.getRandom().nextBoolean() ? 0.3 : -0.3;
		int bracos = furia ? 4 : 3;
		Util.som(m, "entity.warden.roar", o, 0.8, 2);
		for (int k = 1; k <= 9; k++) for (int b = 0; b < bracos; b++) {
			double a = a0 + b * Math.PI * 2 / bracos + k * lado, r = 1.6 + k * 1.6;
			Agenda.depois(k * 4, () -> zona(c, m, "pilar", Elemento.FOGO, o.add(Math.cos(a) * r, 0, Math.sin(a) * r), 1.5, 18, 20, p -> p.setOnFireForTicks(80)));
		}
	}

	/** O raio segue você e cai onde você parar: leve para longe dos amigos e saia. */
	private static void paraRaio(Monstro c, ServerWorld m, List<PlayerEntity> l, boolean furia) {
		c.animar("feixe");
		for (PlayerEntity p : l) {
			Golpes.preso(m, "marcado", Elemento.RAIO, p, null, Vec3d.ZERO, 3.8, 46, 0);
			for (int i = 0; i < 4; i++) {
				int k = i;
				Agenda.depois(1 + i * 12, () -> Util.som(m, "block.note_block.bell", p.getPos(), 0.8 + k * 0.25, 1.2));
			}
			Agenda.depois(46, () -> {
				if (Util.vale(p)) zona(c, m, "relampago", Elemento.RAIO, p.getPos(), 3.8, 26, 14, ATORDOA);
			});
		}
		Vec3d o = c.getPos();
		for (int i = 0; i < (furia ? 14 : 8); i++) {
			double a = c.getRandom().nextDouble() * 6.28, r = 3 + c.getRandom().nextDouble() * 11;
			Agenda.depois(6 + i * 4, () -> zona(c, m, "relampago", Elemento.RAIO, o.add(Math.cos(a) * r, 0, Math.sin(a) * r), 1.8, 14, 18, NADA));
		}
	}

	/** Poças que ficam no chão por oito segundos: a arena vai encolhendo. */
	/** Ela usa o que comeu: um golpe de outro chefe, com o nome dele no ar. */
	private static final List<String> LEMBRANCAS = List.of("arauto", "colosso", "conde", "carcereiro", "soberano", "rei_partido", "devorador", "mestre");
	private static int lembrou = -1;

	private static void lembrar(Monstro c, ServerWorld m, List<PlayerEntity> l, boolean furia) {
		int i = c.getRandom().nextInt(LEMBRANCAS.size());
		if (i == lembrou) i = (i + 1) % LEMBRANCAS.size();
		lembrou = i;
		String quem = LEMBRANCAS.get(i);
		dizer(c, m, Text.translatable("swordmasters.chefe.ferrugem.lembra", Text.translatable("entity.swordmasters." + quem)).formatted(net.minecraft.util.Formatting.GOLD));
		m.spawnParticles(com.swordmasters.Po.de("runa", 0x8FF0E0, 1.6f), c.getX(), c.getBodyY(0.8), c.getZ(), 26, c.getWidth() * 0.6, 1, c.getWidth() * 0.6, 0.1);
		Util.som(m, "block.respawn_anchor.charge", c.getPos(), 0.6, 2);
		switch (quem) {
			case "arauto" -> cruzDeLuz(c, m, l, furia);
			case "colosso" -> meteoros(c, m, l, furia);
			case "conde" -> enxame(c, m, l, furia);
			case "carcereiro" -> correntes(c, m, furia);
			case "soberano" -> eclipse(c, m, l);
			case "rei_partido" -> partir(c, m, l, furia);
			case "devorador" -> espiral(c, m, furia);
			default -> chuva(c, m, l, furia, Elemento.LUZ, 20, NADA);
		}
	}

	private static void pocas(Monstro c, ServerWorld m, List<PlayerEntity> l, int quantas) {
		pocas(c, m, l, quantas, Elemento.VENENO);
	}

	private static void pocas(Monstro c, ServerWorld m, List<PlayerEntity> l, int quantas, Elemento cor) {
		c.animar("invocar");
		for (PlayerEntity p : l) for (int i = 0; i < quantas; i++) Agenda.depois(1 + i * 16, () -> {
			if (!pode(c) || !Util.vale(p)) return;
			Vec3d q = p.getPos();
			Golpes.livre(m, "poca", cor, q, Vec3d.ZERO, 2.7, 18, 160);
			Agenda.depois(18, () -> Util.som(m, "block.slime_block.fall", q, 0.6, 1.4));
			for (int k = 0; k < 16; k++) Agenda.depois(20 + k * 10, () -> {
				if (Util.vale(c)) for (LivingEntity x : vitimas(c, m, 60)) if (plano(x.getPos(), q) < 2.6 && Math.abs(x.getY() - q.y) < 1.5) {
					x.timeUntilRegen = 0;
					bater(c, x, 5);
					if (cor == Elemento.VENENO) Util.efeito(x, StatusEffects.POISON, 3, 1);
					else Util.efeito(x, StatusEffects.SLOWNESS, 2, 1);
				}
			});
		});
	}

	/** Vultos dele cruzam a arena de todos os lados, um depois do outro. */
	private static void cacada(Monstro c, ServerWorld m, List<PlayerEntity> l, boolean furia) {
		c.animar("invocar");
		Util.som(m, "entity.wolf.howl", c.getPos(), 0.7, 3);
		for (int i = 0; i < (furia ? 7 : 5); i++) Agenda.depois(8 + i * 13, () -> {
			if (!pode(c)) return;
			PlayerEntity p = l.get(c.getRandom().nextInt(l.size()));
			if (!Util.vale(p)) return;
			double a = c.getRandom().nextDouble() * 6.283;
			Vec3d v = new Vec3d(Math.cos(a), 0, Math.sin(a)), de = p.getPos().subtract(v.multiply(9)), ate = v.multiply(18);
			Golpes.livre(m, "trilha", Elemento.ASTRAL, de, ate, 1.1, 18, 6);
			Golpes.vulto(m, Elemento.ASTRAL, c, de, ate, 18, 9);
			Agenda.depois(18, () -> {
				if (!pode(c)) return;
				Util.som(m, "entity.player.attack.sweep", p.getPos(), 0.7, 1.4);
				for (LivingEntity x : vitimas(c, m, 60)) {
					Vec3d d = x.getPos().subtract(de);
					double k = d.dotProduct(v);
					if (k > 0 && k < 18 && Math.abs(d.y) < 3 && d.subtract(v.multiply(k)).horizontalLength() < 1.5) bater(c, x, 18);
				}
			});
		});
	}

	/** A lâmina corta metade da arena, depois a outra metade: troque de lado. */
	private static void metades(Monstro c, ServerWorld m, List<PlayerEntity> l, boolean furia) {
		metades(c, m, l, furia, Elemento.SOMBRA);
	}

	private static void metades(Monstro c, ServerWorld m, List<PlayerEntity> l, boolean furia, Elemento cor) {
		c.animar("corte");
		Vec3d o = c.getPos();
		PlayerEntity p = l.get(0);
		Vec3d v = new Vec3d(p.getX() - o.x, 0, p.getZ() - o.z);
		Vec3d d = v.lengthSquared() < 0.1 ? new Vec3d(1, 0, 0) : v.normalize();
		for (int i = 0; i < (furia ? 4 : 2); i++) {
			Vec3d lado = d.multiply(i % 2 == 0 ? 1 : -1);
			int antes = i == 0 ? 30 : 24;
			Agenda.depois(1 + i * 26, () -> {
				if (!pode(c)) return;
				Golpes.livre(m, "metade", cor, o, lado, 15, antes, 10);
				Agenda.depois(antes - 8, () -> {
					if (pode(c)) c.animar("giro");
				});
				Agenda.depois(antes, () -> {
					if (!pode(c)) return;
					Util.som(m, "entity.player.attack.sweep", o, 0.4, 3);
					Util.som(m, "entity.warden.attack_impact", o, 0.7, 2);
					for (LivingEntity x : vitimas(c, m, 18)) {
						Vec3d q = x.getPos().subtract(o);
						if (q.horizontalLength() >= 15 || q.dotProduct(lado) <= 0.2 || Math.abs(q.y) >= 4) continue;
						bater(c, x, 24);
						if (cor == Elemento.SOMBRA) Util.efeito(x, StatusEffects.DARKNESS, 3, 0);
					}
				});
			});
		}
	}

	/** O fogo fecha de fora para dentro: passe por cima do anel na hora certa. */
	private static void aneisDeFogo(Monstro c, ServerWorld m) {
		Vec3d o = c.getPos();
		for (int k = 0; k < 3; k++) {
			double r = 15 - k * 4.5;
			int t = 26 + k * 20, n = (int) Math.round(r * 2.2);
			Golpes.livre(m, "anel", Elemento.FOGO, o, Vec3d.ZERO, r, t, 14);
			for (int g = 0; g < n; g++) {
				double a = (double) g / n * Math.PI * 2;
				zona(c, m, "", Elemento.FOGO, o.add(Math.cos(a) * r, 0, Math.sin(a) * r), 1.3, 14, t, p -> p.setOnFireForTicks(60));
			}
		}
	}

	/** Em fúria, a própria arena passa a lutar junto com o chefe. */
	static void arena(Monstro c, ServerWorld m) {
		List<PlayerEntity> l = alvos(c, m, 30);
		if (!l.isEmpty()) arena(c, m, l);
	}

	static void arena(Monstro c, ServerWorld m, List<PlayerEntity> l) {
		Vec3d o = c.casa(), aqui = c.getPos();
		switch (c.especie.id()) {
			case "hidra" -> pocas(c, m, l, 2);
			case "senhor_brasas" -> aneisDeFogo(c, m);
			case "tita_areia" -> { // tempestade de areia empurra todos para um lado
				double a = c.getRandom().nextDouble() * 6.283;
				Vec3d v = new Vec3d(Math.cos(a), 0, Math.sin(a));
				Golpes.livre(m, "nevasca", Elemento.TERRA, aqui, v, 18, 10, 70);
				Util.som(m, "item.elytra.flying", aqui, 0.5, 0.8);
				Agenda.repetir(14, 5, i -> {
					if (pode(c) && i > 1) for (LivingEntity p : vitimas(c, m, 18)) soprar(p, v, 0.16);
				});
			}
			case "devorador" -> {
				Util.som(m, "block.portal.travel", aqui, 1.6, 0.4);
				Golpes.livre(m, "anel", Elemento.VAZIO, aqui, Vec3d.ZERO, 5, 30, 14);
				Agenda.repetir(6, 5, i -> {
					if (pode(c)) for (LivingEntity p : vitimas(c, m, 18)) if (plano(p.getPos(), aqui) > 2) Util.empurrarDe(p, aqui, -0.45, 0.05);
				});
				zona(c, m, "", Elemento.VAZIO, aqui, 5.6, 16, 30, NADA);
			}
			default -> {
				Elemento cor = switch (c.especie.id()) {
					case "mestre", "arauto" -> Elemento.LUZ;
					case "mestre_dojo" -> Elemento.RAIO;
					case "colosso", "forjador" -> Elemento.FOGO;
					case "soberano", "soberano_2" -> Elemento.SUPREMO;
					case "carcereiro" -> Elemento.WITHER;
					case "conde" -> Elemento.SANGUE;
					case "ferrugem" -> Elemento.TERRA;
					default -> null; // os Guardiões já têm um ataque a mais
				};
				if (cor != null) for (int i = 0; i < 6 + 2 * l.size(); i++) {
					PlayerEntity p = l.get(i % l.size());
					Vec3d q = i < l.size() ? p.getPos() : new Vec3d(o.x + acaso(c, 13), p.getY(), o.z + acaso(c, 13));
					Agenda.depois(1 + i * 5, () -> zona(c, m, cor == Elemento.FOGO ? "pilar" : "queda", cor, q, 2, 14, 24, NADA));
				}
			}
		}
	}

	private static double acaso(Monstro c, double r) {
		return (c.getRandom().nextDouble() - 0.5) * 2 * r;
	}

	private static void chuva(Monstro c, ServerWorld m, List<PlayerEntity> l, boolean furia, Elemento cor, float dano, Consumer<LivingEntity> e) {
		c.animar("invocar");
		Golpes.preso(m, "carga", cor, c, null, Vec3d.ZERO, c.getWidth() * 0.8, 26, 0);
		Util.som(m, "entity.evoker.cast_spell", c.getPos(), 0.7, 2);
		for (PlayerEntity p : l)
			for (int i = 0; i < (furia ? 7 : 5); i++) {
				double r = i % 2 == 0 ? 0 : 4;
				Agenda.depois(i * 7 + 1, () -> {
					if (Util.vale(p)) zona(c, m, cor == Elemento.LUZ || cor == Elemento.RAIO ? Golpes.forma(cor) : "queda", cor, p.getPos().add(acaso(c, r), 0, acaso(c, r)), 2.3, dano, 24, e);
				});
			}
	}

	static void explosao(Monstro c, ServerWorld m, double raio, Elemento cor, float dano, Consumer<LivingEntity> e) {
		c.animar("golpe");
		Vec3d pos = c.getPos();
		Golpes.preso(m, "carga", cor, c, null, Vec3d.ZERO, c.getWidth(), 26, 0);
		zona(c, m, "cupula", cor, pos, raio, dano, 28, p -> {
			Util.empurrarDe(p, pos, 1.5, 0.5);
			e.accept(p);
		});
		Agenda.depois(28, () -> Util.som(m, "entity.generic.explode", pos, 0.7, 2));
	}

	static void investida(Monstro c, ServerWorld m, List<? extends LivingEntity> l, float dano) {
		investida(c, m, l, dano, Elemento.LUZ, NADA);
	}

	/** Mostra o caminho, dispara deixando vultos e corta no fim. */
	static void investida(Monstro c, ServerWorld m, List<? extends LivingEntity> l, float dano, Elemento cor, Consumer<LivingEntity> e) {
		LivingEntity p = l.get(c.getRandom().nextInt(l.size()));
		c.animar("investida");
		if (c.especie.chefe()) Util.som(m, "entity.ravager.roar", c.getPos(), 1.3, 2);
		Vec3d o = c.getPos(), v = new Vec3d(p.getX() - o.x, 0, p.getZ() - o.z), dir = v.lengthSquared() < 0.01 ? new Vec3d(0, 0, 1) : v.normalize();
		double longe = Math.min(16, v.horizontalLength() + 3);
		Golpes.livre(m, "trilha", cor, o, dir.multiply(longe), Math.max(0.8, c.getWidth() * 0.6), 16, 6);
		Agenda.depois(16, () -> {
			if (!pode(c)) return;
			double f = Math.min(2.6, 0.7 + (longe - 3) * 0.13);
			c.setVelocity(dir.x * f, c.especie.chefe() ? 0.35 : 0.28, dir.z * f);
			c.velocityModified = true;
			Util.som(m, "item.trident.riptide_2", c.getPos(), 0.8, 1.2);
			Set<LivingEntity> feridos = new HashSet<>();
			Agenda.repetir(7, 2, i -> {
				if (!pode(c)) return;
				Util.faisca(m, cor, c.getPos().add(0, c.getHeight() * 0.4, 0));
				for (LivingEntity q : vitimas(c, m, c.getWidth() + 4)) if (c.getBoundingBox().expand(1.4).intersects(q.getBoundingBox()) && feridos.add(q)) {
					bater(c, q, dano);
					Util.empurrarDe(q, c.getPos(), c.especie.chefe() ? 1.8 : 0.9, 0.5);
					Golpes.preso(m, "corte", cor, c, q, dir, c.getWidth() + 1.6, 0, 8);
					e.accept(q);
				}
			});
		});
	}

	/** A onda corre pelo chão: pule para escapar. */
	private static void pisao(Monstro c, ServerWorld m, boolean furia) {
		c.animar("pisao");
		Vec3d pos = c.getPos();
		int voltas = furia ? 9 : 7;
		Golpes.zona(m, "rachadura", Elemento.TERRA, pos, 4, 24, pos);
		Golpes.livre(m, "terremoto", Elemento.TERRA, pos, Vec3d.ZERO, voltas * 2.2, 24, voltas * 3);
		Set<LivingEntity> feridos = new HashSet<>();
		Agenda.depois(24, () -> Util.som(m, "entity.generic.explode", pos, 0.5, 3));
		for (int i = 1; i <= voltas; i++) {
			double r = i * 2.2;
			Agenda.depois(24 + i * 3, () -> {
				if (!pode(c)) return;
				for (LivingEntity p : vitimas(c, m, 30)) {
					if (!p.isOnGround() || Math.abs(plano(p.getPos(), pos) - r) > 1.6 || !feridos.add(p)) continue;
					bater(c, p, 22);
					Util.empurrarDe(p, pos, 0.8, 0.9);
					ATORDOA.accept(p);
				}
			});
		}
	}

	private static void meteoros(Monstro c, ServerWorld m, List<PlayerEntity> l, boolean furia) {
		c.animar("invocar");
		Util.som(m, "entity.warden.roar", c.getPos(), 0.7, 2);
		for (PlayerEntity p : l) for (int i = 0; i < (furia ? 5 : 3); i++) Agenda.depois(i * 14 + 1, () -> meteoro(c, m, p, 3, 20));
	}

	static void meteoro(Monstro c, ServerWorld m, LivingEntity p, double raio, float dano) {
		if (!Util.vale(p) || !pode(c)) return;
		Vec3d pos = p.getPos();
		zona(c, m, "meteoro", Elemento.FOGO, pos, raio, dano, 28, q -> q.setOnFireForTicks(80));
		Agenda.depois(8, () -> Util.som(m, "entity.ghast.shoot", pos.add(0, 8, 0), 0.5, 1.5));
		Agenda.depois(28, () -> {
			Util.explosao(m, pos);
			Util.som(m, "entity.generic.explode", pos, 0.9, 1.5);
		});
	}

	static void linha(Monstro c, ServerWorld m, List<? extends LivingEntity> l, boolean furia, Elemento cor, float dano, Consumer<LivingEntity> e) {
		linha(c, m, l, furia ? 9 : 7, cor, dano, e);
	}

	static void linha(Monstro c, ServerWorld m, List<? extends LivingEntity> l, int quantas, Elemento cor, float dano, Consumer<LivingEntity> e) {
		if (!pode(c)) return;
		c.animar("corte");
		Vec3d o = c.getPos();
		for (LivingEntity p : l) {
			Vec3d v = new Vec3d(p.getX() - o.x, 0, p.getZ() - o.z).normalize().multiply(2.4), de = new Vec3d(o.x, p.getY(), o.z);
			Golpes.linha(m, Golpes.forma(cor), cor, de, v, 1.8, 23, 3, quantas);
			for (int i = 1; i <= quantas; i++) {
				Vec3d pos = de.add(v.multiply(i));
				int k = i;
				Agenda.depois(i * 3, () -> zona(c, m, "", cor, pos, 1.8, dano, 20, e));
				if (i % 2 == 1) Agenda.depois(i * 3 + 20, () -> Util.som(m, somDe(cor), pos, 0.8 + k * 0.05, 1));
			}
		}
	}

	private static String somDe(Elemento e) {
		return switch (e) {
			case FOGO -> "entity.blaze.shoot";
			case GELO, ASTRAL -> "block.glass.break";
			case RAIO -> "entity.lightning_bolt.impact";
			case AGUA -> "entity.generic.splash";
			case VENENO -> "block.slime_block.break";
			case LUZ, SUPREMO -> "block.amethyst_block.resonate";
			case TERRA -> "block.stone.break";
			default -> "entity.evoker_fangs.attack";
		};
	}

	private static void buracoNegro(Monstro c, ServerWorld m, boolean furia, float dano) {
		c.animar("feixe");
		Vec3d pos = c.getPos();
		Golpes.livre(m, "buraco", Elemento.VAZIO, pos.add(0, c.getHeight() + 2.5, 0), pos, furia ? 7 : 6, 58, 10);
		Util.som(m, "block.portal.travel", pos, 1.4, 0.6);
		Agenda.repetir(9, 5, i -> {
			for (LivingEntity p : vitimas(c, m, 18)) Util.empurrarDe(p, pos, -0.55, 0.05);
		});
		zona(c, m, "cupula", Elemento.VAZIO, pos, furia ? 7 : 6, dano, 58, NADA);
		Agenda.depois(58, () -> Util.som(m, "entity.warden.sonic_boom", pos, 0.8, 2));
	}

	static void passo(Monstro c, ServerWorld m, List<? extends LivingEntity> l, Elemento cor, float dano) {
		passo(c, m, l, cor, dano, NADA);
	}

	static void passo(Monstro c, ServerWorld m, List<? extends LivingEntity> l, Elemento cor, float dano, Consumer<LivingEntity> e) {
		if (!pode(c)) return;
		LivingEntity p = l.get(c.getRandom().nextInt(l.size()));
		Golpes.livre(m, "portal", cor, c.getPos(), Vec3d.ZERO, c.getHeight(), 0, 20);
		Util.som(m, "entity.enderman.teleport", c.getPos(), 0.6, 2);
		Agenda.depois(12, () -> {
			if (!pode(c) || !Util.vale(p)) return;
			Vec3d v = p.getRotationVector().multiply(1, 0, 1);
			v = v.lengthSquared() < 0.01 ? new Vec3d(0, 0, 1) : v.normalize();
			// atrás do alvo; se houver parede ali, tenta os lados até achar lugar
			double perto = c.especie.chefe() ? 3 : 1.9;
			boolean foi = false;
			for (int i = 0; i < 8 && !foi; i++) {
				Vec3d x = v.rotateY((i + 1) / 2 * (i % 2 == 0 ? 0.785f : -0.785f)).multiply(perto);
				foi = c.teleport(p.getX() - x.x, p.getY(), p.getZ() - x.z, false);
			}
			if (!foi && c.squaredDistanceTo(p) > 36) return;
			Vec3d pos = c.getPos();
			Util.som(m, "entity.enderman.teleport", pos, 0.8, 2);
			c.animar("giro");
			double raio = c.especie.chefe() ? 4.2 : 2.6;
			Golpes.livre(m, "portal", cor, pos, Vec3d.ZERO, c.getHeight(), 0, 20);
			zona(c, m, "giro", cor, pos, raio, dano, 24, q -> {
				Util.empurrarDe(q, pos, 1.4, 0.5);
				e.accept(q);
			});
		});
	}

	private static void espiral(Monstro c, ServerWorld m, boolean furia) {
		c.animar("giro");
		Vec3d o = c.getPos();
		Util.som(m, "block.beacon.activate", o, 0.8, 2);
		for (int i = 0; i < (furia ? 26 : 18); i++) {
			double a = i * 0.75, r = 2.5 + i * 0.6;
			Agenda.depois(i * 3 + 1, () -> zona(c, m, "queda", Elemento.ASTRAL, o.add(Math.cos(a) * r, 0, Math.sin(a) * r), 2.1, 18, 22, NADA));
		}
	}

	/** Linhas saem dele em todas as direções: fique entre elas. */
	private static void cruz(Monstro c, ServerWorld m, boolean furia) {
		c.animar("invocar");
		Vec3d o = c.getPos();
		double giro = c.getRandom().nextDouble() * Math.PI;
		int linhas = furia ? 8 : 6;
		for (int l = 0; l < linhas; l++) {
			double a = giro + (double) l / linhas * Math.PI * 2;
			Golpes.linha(m, "pilar", Elemento.SUPREMO, o, new Vec3d(Math.cos(a) * 2.6, 0, Math.sin(a) * 2.6), 1.5, 31, 1, 8);
			for (int i = 1; i <= 8; i++) zona(c, m, "", Elemento.SUPREMO, o.add(Math.cos(a) * i * 2.6, 0, Math.sin(a) * i * 2.6), 1.5, 26, 30 + i, NADA);
		}
	}

	/** Tudo explode, menos perto dele. */
	private static void eclipse(Monstro c, ServerWorld m, List<PlayerEntity> l) {
		c.animar("invocar");
		Vec3d o = c.getPos();
		Util.som(m, "block.beacon.activate", o, 0.5, 3);
		for (PlayerEntity p : l) Barra.avisar(p, Text.translatable("swordmasters.aviso.eclipse"));
		Golpes.livre(m, "eclipse", Elemento.SUPREMO, o, new Vec3d(5, c.getHeight() + 7, 0), 24, 66, 16);
		Agenda.depois(66, () -> {
			if (!pode(c)) return;
			Util.onda(m, Elemento.SUPREMO, o, 24);
			Util.som(m, "entity.warden.sonic_boom", o, 0.6, 3);
			for (LivingEntity p : vitimas(c, m, 60)) {
				double d = plano(p.getPos(), o);
				if (d > 5 && d < 24) bater(c, p, 34);
			}
		});
	}

	// ---------- Arauto, Carcereiro e Conde ----------
	/** Braços de luz saem de cada jogador: fique entre eles. */
	private static void cruzDeLuz(Monstro c, ServerWorld m, List<PlayerEntity> l, boolean furia) {
		c.animar("invocar");
		Util.som(m, "block.beacon.activate", c.getPos(), 1.8, 2);
		for (PlayerEntity p : l) {
			Vec3d o = p.getPos();
			zona(c, m, Elemento.LUZ, o, 2, 10, 24, NADA);
			for (int b = 0; b < (furia ? 8 : 4); b++) {
				double a = b * Math.PI / (furia ? 4 : 2);
				for (int r = 4; r <= 8; r += 4) {
					Vec3d q = o.add(Math.cos(a) * r, 0, Math.sin(a) * r);
					Agenda.depois(r * 2, () -> zona(c, m, Elemento.LUZ, q, 1.7, 10, 24, NADA));
				}
			}
		}
	}

	/** Puxa todos para perto e explode: corra para longe. */
	private static void correntes(Monstro c, ServerWorld m, boolean furia) {
		c.animar("invocar");
		Vec3d pos = c.getPos();
		Util.som(m, "block.chain.place", pos, 0.6, 3);
		Agenda.repetir(6, 5, i -> {
			for (PlayerEntity p : alvos(c, m, 26)) {
				if (i == 0) Golpes.preso(m, "corrente", Elemento.VAZIO, c, p, Vec3d.ZERO, 0.4, 6, 34);
				if (plano(p.getPos(), pos) > 3) Util.empurrarDe(p, pos, -0.7, 0.08);
			}
		});
		zona(c, m, "cupula", Elemento.VAZIO, pos, furia ? 7 : 5.5, 20, 62, p -> Util.empurrarDe(p, pos, 1.4, 0.4));
		Agenda.depois(62, () -> Util.som(m, "entity.generic.explode", pos, 0.8, 2));
	}

	/** Grades se fecham em volta de cada um: saia do círculo antes. */
	private static void cela(Monstro c, ServerWorld m, List<PlayerEntity> l, boolean furia) {
		c.animar("golpe");
		for (PlayerEntity p : l)
			for (int i = 0; i < (furia ? 3 : 2); i++) Agenda.depois(i * 26 + 1, () -> {
				if (!Util.vale(p) || !pode(c)) return;
				Vec3d pos = p.getPos();
				Util.som(m, "block.vault.close_shutter", pos, 0.7, 2);
				zona(c, m, "cela", Elemento.WITHER, pos, 2.8, 15, 26, poe(StatusEffects.SLOWNESS, 3, 3).andThen(ATORDOA));
			});
	}

	/** Anéis que saem dele: fique entre eles. */
	private static void aneis(Monstro c, ServerWorld m, boolean furia) {
		c.animar("golpe");
		Vec3d pos = c.getPos();
		Util.som(m, "entity.ravager.roar", pos, 0.8, 2);
		for (int k = 0; k < (furia ? 3 : 2); k++) {
			double r = 3 + k * 5;
			int t = 26 + k * (furia ? 14 : 18), n = (int) Math.round(r * 2.2);
			Golpes.livre(m, "anel", Elemento.CAOS, pos, Vec3d.ZERO, r, t, 14);
			for (int g = 0; g < n; g++) {
				double a = (double) g / n * Math.PI * 2;
				zona(c, m, "", Elemento.CAOS, pos.add(Math.cos(a) * r, 0, Math.sin(a) * r), 1.3, 15, t, NADA);
			}
		}
	}

	/** Morcegos perseguem você: não pare de correr. */
	private static void enxame(Monstro c, ServerWorld m, List<PlayerEntity> l, boolean furia) {
		c.animar("invocar");
		Util.som(m, "entity.bat.takeoff", c.getPos(), 0.7, 3);
		for (PlayerEntity p : l)
			for (int i = 0; i < (furia ? 9 : 6); i++) Agenda.depois(i * 10 + 1, () -> {
				if (!Util.vale(p) || !pode(c)) return;
				zona(c, m, "morcegos", Elemento.SANGUE, p.getPos(), 2, 13, 18, q -> c.heal(25));
				Util.som(m, "entity.bat.ambient", p.getPos(), 0.8, 1);
			});
	}

	private static void gotas(Monstro c, ServerWorld m, boolean furia) {
		c.animar("invocar");
		Vec3d o = c.getPos();
		Util.som(m, "entity.evoker.prepare_summon", o, 0.6, 3);
		for (int i = 0; i < (furia ? 24 : 16); i++) Agenda.depois(i * 3 + 1, () -> {
			double a = c.getRandom().nextDouble() * Math.PI * 2, r = Math.sqrt(c.getRandom().nextDouble()) * 13;
			zona(c, m, "queda", Elemento.SANGUE, o.add(Math.cos(a) * r, 0, Math.sin(a) * r), 2, 15, 22, NADA);
		});
	}

	// ---------- Pesadelo ----------
	/** Basta um jogador do Pesadelo na luta. */
	static boolean querPesadelo(Monstro c, ServerWorld m, PlayerEntity alvo) {
		if (com.swordmasters.nivel.Niveis.de(alvo).dif == 2) return true;
		for (PlayerEntity p : alvos(c, m, 40)) if (com.swordmasters.nivel.Niveis.de(p).dif == 2) return true;
		return false;
	}

	static void anunciarPesadelo(Monstro c, ServerWorld m) {
		Vec3d o = c.getPos();
		Util.onda(m, Elemento.CAOS, o, 10);
		Util.som(m, "entity.warden.emerge", o, 1.2, 2);
		com.swordmasters.rede.Simbolos.mostrar(m, o, Elemento.CAOS, "", 6);
		com.swordmasters.Titulo.perto(m, o, 64, Text.translatable("swordmasters.chefe.pesadelo", nome(c)).formatted(net.minecraft.util.Formatting.LIGHT_PURPLE), Text.translatable("swordmasters.chefe.pesadelo.sub").formatted(net.minecraft.util.Formatting.GRAY), 2.5);
	}

	static void ultimaForca(Monstro c, ServerWorld m) {
		c.animar("invocar");
		Util.som(m, "+chefe_furia", c.getPos(), 1.2, 3);
		com.swordmasters.Titulo.perto(m, c.getPos(), 64, Text.literal(" "), Text.translatable("swordmasters.chefe.ultima", nome(c)).formatted(net.minecraft.util.Formatting.LIGHT_PURPLE), 2);
		pesadelo(c, m, 1);
		Agenda.depois(70, () -> {
			if (pode(c)) pesadelo(c, m, 0);
		});
	}

	static void pesadelo(Monstro c, ServerWorld m, int qual) {
		switch (qual) {
			case 0 -> feixes(c, m);
			case 1 -> xadrez(c, m);
			default -> refugio(c, m);
		}
	}

	/** Quatro feixes giram em volta dele: corra junto ou pule por cima. */
	private static void feixes(Monstro c, ServerWorld m) {
		c.animar("invocar");
		Vec3d o = c.getPos();
		double comeca = c.getRandom().nextDouble() * Math.PI, lado = c.getRandom().nextBoolean() ? 1 : -1;
		Util.som(m, "block.beacon.activate", o, 0.5, 3);
		Golpes.livre(m, "feixes", Elemento.CAOS, o, new Vec3d(comeca, lado, 0), 15, 24, 84);
		java.util.Map<PlayerEntity, Integer> feridos = new java.util.HashMap<>();
		Agenda.repetir(36, 3, i -> {
			if (!pode(c)) return;
			boolean aviso = i < 8;
			double g = comeca + lado * Math.max(0, i - 8) * 0.075;
			if (aviso) return;
			if (i % 4 == 0) Util.som(m, "entity.guardian.attack", o, 1.4, 1.2);
			for (PlayerEntity p : alvos(c, m, 18)) {
				double x = p.getX() - o.x, z = p.getZ() - o.z, d = Math.hypot(x, z);
				if (d < 1.5 || d > 15 || p.getY() - o.y > 1 || p.getY() - o.y < -3 || i - feridos.getOrDefault(p, -99) < 7) continue;
				for (int b = 0; b < 4; b++) {
					double a = g + b * Math.PI / 2;
					if (x * Math.cos(a) + z * Math.sin(a) < 0 || Math.abs(x * Math.sin(a) - z * Math.cos(a)) > 1) continue;
					feridos.put(p, i);
					bater(c, p, 18);
					break;
				}
			}
		});
	}

	/** O chão explode em xadrez, primeiro umas casas e depois as outras: troque de casa. */
	private static void xadrez(Monstro c, ServerWorld m) {
		c.animar("golpe");
		Vec3d o = c.getPos();
		Util.som(m, "entity.warden.roar", o, 1.2, 2);
		for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) {
			Vec3d q = o.add(x * 5, 0, z * 5);
			boolean par = (x + z) % 2 == 0;
			Agenda.depois(par ? 1 : 34, () -> zona(c, m, "pilar", par ? Elemento.CAOS : Elemento.VAZIO, q, 2.7, 20, 32, NADA));
		}
		for (int t : new int[]{33, 66}) Agenda.depois(t, () -> Util.som(m, "entity.generic.explode", o, 1.1, 2));
	}

	/** Só um círculo de luz é seguro: chegue lá antes da explosão. */
	private static void refugio(Monstro c, ServerWorld m) {
		c.animar("invocar");
		Vec3d o = c.getPos();
		double a = c.getRandom().nextDouble() * Math.PI * 2;
		Vec3d q = o.add(Math.cos(a) * 7, 0, Math.sin(a) * 7);
		Util.som(m, "block.bell.resonate", o, 0.6, 3);
		for (PlayerEntity p : alvos(c, m, 24)) Barra.avisar(p, Text.translatable("swordmasters.aviso.refugio"));
		Golpes.livre(m, "refugio", Elemento.CAOS, o, q, 23, 74, 16);
		Agenda.depois(74, () -> {
			if (!pode(c)) return;
			Util.onda(m, Elemento.CAOS, o, 22);
			Util.som(m, "entity.warden.sonic_boom", o, 0.5, 3);
			for (PlayerEntity p : alvos(c, m, 40)) if (plano(p.getPos(), o) < 24 && plano(p.getPos(), q) > 3.9) bater(c, p, 34);
		});
	}

	// ---------- Fúria e fim ----------
	private static Text nome(Monstro c) {
		return c.getType().getName();
	}

	/** Na metade da vida: fica mais rápido e chama ajuda. */
	/** Aviso em cima da barra de itens, para não tampar a luta. */
	private static void dizer(Monstro c, ServerWorld m, Text t) {
		for (PlayerEntity p : m.getPlayers()) if (p.squaredDistanceTo(c) < 48 * 48) com.swordmasters.Barra.avisar(p, t);
	}

	/** A postura quebrou: os ataques em andamento se desfazem e ele fica tonto. */
	static void quebrar(Monstro c, ServerWorld m, int dura) {
		c.animar("tonto");
		Golpes.preso(m, "cancela", Elemento.LUZ, c, null, Vec3d.ZERO, c.getWidth() * 1.4 + 2, 0, 14);
		Golpes.preso(m, "tonto", Elemento.RAIO, c, null, Vec3d.ZERO, c.getWidth(), 0, dura);
		m.spawnParticles(com.swordmasters.Po.de("faisca", 0xFFE9A0, 1.8f), c.getX(), c.getBodyY(0.7), c.getZ(), 40, c.getWidth() * 0.4, c.getHeight() * 0.2, c.getWidth() * 0.4, 0.35);
		Util.som(m, "item.shield.break", c.getPos(), 0.6, 3);
		Util.som(m, "block.anvil.land", c.getPos(), 0.6, 1.4);
		dizer(c, m, Text.translatable("swordmasters.chefe.quebrou").formatted(net.minecraft.util.Formatting.YELLOW));
	}

	/** Quem sabe se curar no meio da luta, e com que elemento. */
	static Elemento cura(String id) {
		return switch (id) {
			case "hidra", "guarda_podridao" -> Elemento.VENENO;
			case "carcereiro" -> Elemento.WITHER;
			case "devorador" -> Elemento.ASTRAL;
			case "soberano_2", "rei_partido" -> Elemento.SUPREMO;
			case "arauto", "guarda_aurora" -> Elemento.LUZ;
			case "ferrugem" -> Elemento.VAZIO;
			default -> null;
		};
	}

	static void curar(Monstro c, ServerWorld m, int dura) {
		c.animar("cura");
		Golpes.preso(m, "cura", cura(c.especie.id()), c, null, Vec3d.ZERO, c.getWidth() + 1.6, 0, dura);
		Util.som(m, "block.beacon.activate", c.getPos(), 0.8, 2.5);
		dizer(c, m, Text.translatable("swordmasters.chefe.curando", nome(c)).formatted(net.minecraft.util.Formatting.GREEN));
	}

	static void interromper(Monstro c, ServerWorld m) {
		c.animar("nada");
		Golpes.preso(m, "cancela", cura(c.especie.id()), c, null, Vec3d.ZERO, c.getWidth() * 1.4 + 1.5, 0, 14);
		Util.som(m, "block.glass.break", c.getPos(), 0.6, 2.5);
		Util.som(m, "block.beacon.deactivate", c.getPos(), 1.2, 2);
		dizer(c, m, Text.translatable("swordmasters.chefe.interrompeu").formatted(net.minecraft.util.Formatting.YELLOW));
	}

	static void enfurecer(Monstro c, ServerWorld m) {
		c.animar("invocar");
		Golpes.zona(m, "cupula", Elemento.SANGUE, c.getPos(), 9, 12, c.getPos());
		Util.onda(m, Elemento.SANGUE, c.getPos(), 12);
		m.spawnParticles(com.swordmasters.Po.de("runa", 0xFF4040, 1.5f), c.getX(), c.getBodyY(0.5), c.getZ(), 30, c.getWidth(), c.getHeight() * 0.4, c.getWidth(), 0.08);
		m.spawnParticles(com.swordmasters.Po.de("brasa", 0xFF5030, 1.6f), c.getX(), c.getBodyY(0.4), c.getZ(), 50, c.getWidth() * 0.7, c.getHeight() * 0.4, c.getWidth() * 0.7, 0.2);
		com.swordmasters.rede.Simbolos.mostrar(m, c.getPos(), Elemento.SANGUE, "", 7);
		Util.som(m, "+chefe_furia", c.getPos(), 1, 3);
		c.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 20 * 600, 0, false, false));
		com.swordmasters.Titulo.perto(m, c.getPos(), 48, Text.literal(" "), Text.translatable("swordmasters.chefe.furia", nome(c)).formatted(net.minecraft.util.Formatting.RED), 2);
		String quem = switch (c.especie.id()) {
			case "conde" -> "corvo 4";
			case "carcereiro" -> "cavaleiro_veneno 2";
			case "mestre" -> "cavaleiro_fogo 2";
			case "colosso" -> "golem 2";
			case "soberano" -> "espectro 3";
			case "soberano_2" -> "espectro 4";
			case "hidra" -> "basilisco 2";
			case "tita_areia" -> "farao 3";
			case "senhor_brasas" -> "salamandra 3";
			case "devorador" -> "arraia 3";
			case "forjador" -> "carrasco 2";
			case "rei_partido" -> "armadura_vazia 3";
			case "ferrugem" -> "enferrujado 4";
			default -> null;
		};
		if (quem == null) return;
		String[] q = quem.split(" ");
		int n = Integer.parseInt(q[1]);
		for (int i = 0; i < n; i++) {
			Monstro a = Monstros.TIPOS.get(q[0]).create(m);
			if (a == null) continue;
			double g = (double) i / n * Math.PI * 2;
			a.refreshPositionAndAngles(c.getX() + Math.cos(g) * 4, c.getY() + 0.5, c.getZ() + Math.sin(g) * 4, 0, 0);
			a.setTarget(c.getTarget());
			m.spawnEntity(a);
			Util.faisca(m, Elemento.CAOS, a.getPos().add(0, 1, 0));
		}
	}

	static void fim(Monstro c, ServerWorld m, net.minecraft.entity.damage.DamageSource f) {
		Vec3d pos = c.getPos();
		if (c.especie.id().equals("soberano")) {
			despertar(m, c.casa(), c.revanche);
			return;
		}
		if (!c.sombra()) com.swordmasters.mundo.Revanche.venceu(c, m, c.lutadores(m), c.durou(m));
		PlayerEntity p = f.getAttacker() instanceof PlayerEntity a ? a : m.getClosestPlayer(c, 80);
		com.swordmasters.Titulo.perto(m, pos, 80, Text.translatable("swordmasters.chefe.vitoria").formatted(net.minecraft.util.Formatting.GOLD), Text.translatable("swordmasters.chefe.derrotado", nome(c)), 3);
		Util.som(m, "+vitoria", pos, 1, 3);
		Util.onda(m, Elemento.LUZ, pos, 14);
		if (p == null || c.sombra() || !c.especie.id().equals("mestre") || c.getRandom().nextFloat() >= 0.1f) return;
		c.dropStack(new net.minecraft.item.ItemStack(com.swordmasters.lendario.Trindade.ITENS.get(0)));
		m.getServer().getPlayerManager().broadcast(Text.translatable("swordmasters.chefe.trindade", p.getName()).formatted(net.minecraft.util.Formatting.GOLD), false);
		Util.som(m, "block.beacon.activate", pos, 1.4, 3);
	}

	/** O Soberano cai, o vazio se abre e ele volta na forma verdadeira. */
	private static void despertar(ServerWorld m, Vec3d pos, int revanche) {
		com.swordmasters.Titulo.perto(m, pos, 80, Text.translatable("swordmasters.chefe.ainda").formatted(net.minecraft.util.Formatting.DARK_PURPLE), Text.translatable("swordmasters.chefe.abrindo").formatted(net.minecraft.util.Formatting.GRAY), 2.5);
		Golpes.livre(m, "buraco", Elemento.SUPREMO, pos.add(0, 7, 0), pos, 9, 92, 12);
		Util.som(m, "entity.wither.break_block", pos, 0.6, 3);
		for (int i = 0; i < 18; i++) {
			int k = i;
			Agenda.depois(1 + i * 5, () -> {
				Util.circulo(m, Elemento.SUPREMO, pos, 9 - k * 0.45, 20, 0);
				Util.circulo(m, Elemento.VAZIO, pos, k * 0.4, 10, 0);
				if (k % 6 == 0) com.swordmasters.rede.Simbolos.mostrar(m, pos, Elemento.SUPREMO, "", 4 + k * 0.4);
			});
		}
		Agenda.depois(95, () -> {
			Monstro n = Monstros.chamar(m, "soberano_2", net.minecraft.util.math.BlockPos.ofFloored(pos), 0);
			if (n != null) n.tornarRevanche(revanche);
			if (n == null) return;
			Util.explosao(m, pos.add(0, 2, 0));
			Util.som(m, "entity.ender_dragon.growl", pos, 0.6, 3);
			n.animar("invocar");
			com.swordmasters.Titulo.perto(m, pos, 80, Text.translatable("swordmasters.chefe.verdadeira").formatted(net.minecraft.util.Formatting.DARK_PURPLE, net.minecraft.util.Formatting.BOLD), Text.translatable("swordmasters.chefe.despertou", nome(n)).formatted(net.minecraft.util.Formatting.GRAY), 2.5);
		});
	}

	// ---------- Monstros comuns ----------
	/** Alcance do ataque especial de cada um; 0 = não tem. */
	static double alcance(String id) {
		return switch (id) {
			case "golem", "cogumelao", "carrasco", "forjado", "mimico" -> 4.5;
			case "basilisco", "cao_infernal", "salamandra", "mariposa" -> 6.5;
			case "escorpiao", "ent", "planta", "viuva", "caranguejo" -> 9;
			case "corvo", "lobo_gelo", "samurai", "javali_runico", "arraia", "yeti", "gargula", "armadura_vazia", "cervo_lamina", "enferrujado", "reflexo" -> 11;
			case "cavaleiro_fogo", "cavaleiro_gelo", "cavaleiro_veneno", "golem_cristal", "sentinela", "espectro" -> 12;
			case "farao", "fenix", "medusa", "necromante", "vigia", "espantalho", "brasalume", "cavaleiro_estelar", "rastejante_cristal", "lamina_viva", "colecionador" -> 15;
			default -> 0;
		};
	}

	/** O golpe especial, sempre com aviso antes. Dói um pouco menos que o golpe de perto. */
	static void especial(Monstro c, ServerWorld m, LivingEntity t) {
		float d = c.especie.dano() * 0.8f;
		List<LivingEntity> l = List.of(t);
		switch (c.especie.id()) {
			case "basilisco" -> sopro(c, m, t, Elemento.VENENO, d, poe(StatusEffects.POISON, 3, 0));
			case "cao_infernal", "salamandra" -> sopro(c, m, t, Elemento.FOGO, d, e -> e.setOnFireForTicks(60));
			case "mariposa" -> sopro(c, m, t, Elemento.LUZ, d * 0.7f, poe(StatusEffects.BLINDNESS, 2, 0));
			case "golem" -> explosao(c, m, 4, Elemento.TERRA, d, NADA);
			case "mimico" -> salto(c, m, t, Elemento.VENENO, d, NADA);
			case "cogumelao" -> explosao(c, m, 3.8, Elemento.VENENO, d * 0.8f, poe(StatusEffects.NAUSEA, 5, 0));
			case "carrasco" -> {
				c.animar("giro");
				zona(c, m, "giro", Elemento.FOGO, c.getPos(), 4, d, 24, e -> e.setOnFireForTicks(60));
			}
			case "escorpiao", "planta" -> brota(c, m, t, Elemento.VENENO, d, poe(StatusEffects.POISON, 3, 0));
			case "ent" -> brota(c, m, t, Elemento.TERRA, d, poe(StatusEffects.SLOWNESS, 2, 3));
			case "viuva" -> brota(c, m, t, Elemento.SOMBRA, d, poe(StatusEffects.SLOWNESS, 3, 2));
			case "caranguejo" -> linha(c, m, l, 4, Elemento.AGUA, d, NADA);
			case "corvo" -> investida(c, m, l, d, Elemento.SOMBRA, NADA);
			case "lobo_gelo" -> investida(c, m, l, d, Elemento.GELO, poe(StatusEffects.SLOWNESS, 2, 1));
			case "samurai" -> investida(c, m, l, d * 1.2f, Elemento.SANGUE, NADA);
			case "javali_runico" -> investida(c, m, l, d * 1.1f, Elemento.TERRA, NADA);
			case "arraia" -> investida(c, m, l, d, Elemento.ASTRAL, NADA);
			case "yeti" -> salto(c, m, t, Elemento.GELO, d, poe(StatusEffects.SLOWNESS, 3, 1));
			case "gargula" -> salto(c, m, t, Elemento.TERRA, d, NADA);
			case "cavaleiro_fogo" -> linha(c, m, l, 5, Elemento.FOGO, d, e -> e.setOnFireForTicks(60));
			case "cavaleiro_gelo" -> linha(c, m, l, 5, Elemento.GELO, d, poe(StatusEffects.SLOWNESS, 2, 1));
			case "cavaleiro_veneno" -> linha(c, m, l, 5, Elemento.VENENO, d, poe(StatusEffects.POISON, 3, 0));
			case "golem_cristal" -> linha(c, m, l, 5, Elemento.RAIO, d, NADA);
			case "sentinela" -> linha(c, m, l, 5, Elemento.ASTRAL, d, NADA);
			case "enferrujado" -> investida(c, m, l, d, Elemento.TERRA, NADA);
			case "colecionador" -> varias(c, m, t, 4, 8, "espada", Elemento.TERRA, d * 0.8f, poe(StatusEffects.SLOWNESS, 2, 0));
			case "reflexo" -> {
				switch (c.getRandom().nextInt(4)) {
					case 0 -> investida(c, m, l, d * 1.1f, Elemento.GELO, NADA);
					case 1 -> passo(c, m, l, Elemento.AGUA, d);
					case 2 -> varias(c, m, t, 3, 9, "espada", Elemento.GELO, d * 0.8f, NADA);
					default -> linha(c, m, l, 5, Elemento.AGUA, d, NADA);
				}
			}
			case "armadura_vazia" -> investida(c, m, l, d * 1.1f, Elemento.VAZIO, NADA);
			case "cervo_lamina" -> investida(c, m, l, d * 1.2f, Elemento.SANGUE, NADA);
			case "rastejante_cristal" -> varias(c, m, t, 3, 9, "espinhos", Elemento.GELO, d * 0.8f, poe(StatusEffects.SLOWNESS, 2, 1));
			case "forjado" -> explosao(c, m, 4.6, Elemento.FOGO, d, e -> e.setOnFireForTicks(60));
			case "lamina_viva" -> varias(c, m, t, 3, 8, "espada", Elemento.LUZ, d * 0.7f, NADA);
			case "espectro" -> passo(c, m, l, Elemento.VAZIO, d);
			case "vigia" -> raio(c, m, t, Elemento.VAZIO, d);
			case "medusa" -> raio(c, m, t, Elemento.ASTRAL, d);
			case "farao" -> varias(c, m, t, 2, 12, "pilar", Elemento.LUZ, d, NADA);
			case "necromante" -> varias(c, m, t, 3, 9, "queda", Elemento.WITHER, d * 0.8f, poe(StatusEffects.WITHER, 2, 0));
			case "cavaleiro_estelar" -> varias(c, m, t, 3, 9, "queda", Elemento.ASTRAL, d * 0.8f, NADA);
			case "espantalho" -> varias(c, m, t, 3, 10, "morcegos", Elemento.SOMBRA, d * 0.7f, NADA);
			case "fenix", "brasalume" -> {
				c.animar("invocar");
				for (int i = 0; i < 2; i++) Agenda.depois(i * 16 + 1, () -> meteoro(c, m, t, 2.2, d));
			}
			default -> { }
		}
		Util.som(m, "entity.evoker.prepare_attack", c.getPos(), 1.3, 0.7);
	}

	static void brota(Monstro c, ServerWorld m, LivingEntity t, Elemento cor, float dano, Consumer<LivingEntity> e) {
		c.animar("golpe");
		Vec3d q = t.getPos();
		zona(c, m, "espinhos", cor, q, 2.2, dano, 24, e);
		Agenda.depois(24, () -> Util.som(m, "entity.evoker_fangs.attack", q, 0.8, 1));
	}

	static void varias(Monstro c, ServerWorld m, LivingEntity t, int n, int passo, String forma, Elemento cor, float dano, Consumer<LivingEntity> e) {
		c.animar("invocar");
		Golpes.preso(m, "carga", cor, c, null, Vec3d.ZERO, 0.6, 20, 0);
		for (int i = 0; i < n; i++) Agenda.depois(i * passo + 1, () -> {
			if (pode(c) && Util.vale(t)) zona(c, m, forma, cor, t.getPos(), 1.9, dano, 22, e);
		});
	}

	/** Leque na frente dele: saia para o lado. */
	static void sopro(Monstro c, ServerWorld m, LivingEntity t, Elemento cor, float dano, Consumer<LivingEntity> e) {
		c.animar("sopro");
		Vec3d o = c.getPos(), v = new Vec3d(t.getX() - o.x, 0, t.getZ() - o.z).normalize();
		double longe = 6;
		Golpes.preso(m, "sopro", cor, c, null, v, longe, 18, 16);
		Agenda.depois(18, () -> Util.som(m, cor == Elemento.FOGO ? "entity.blaze.shoot" : "entity.ender_dragon.flap", o, cor == Elemento.FOGO ? 0.6 : 1.4, 1.2));
		for (int k = 0; k < 2; k++) Agenda.depois(20 + k * 8, () -> {
			if (!pode(c)) return;
			for (LivingEntity p : vitimas(c, m, longe + 1)) {
				Vec3d x = new Vec3d(p.getX() - o.x, 0, p.getZ() - o.z);
				if (x.length() > longe || Math.abs(p.getY() - o.y) > 3 || x.length() > 0.8 && x.normalize().dotProduct(v) < 0.8) continue;
				bater(c, p, dano * 0.6f);
				e.accept(p);
			}
		});
	}

	/** Pula em cima de onde o alvo estava. */
	static void salto(Monstro c, ServerWorld m, LivingEntity t, Elemento cor, float dano, Consumer<LivingEntity> e) {
		c.animar("salto");
		Vec3d q = t.getPos(), v = q.subtract(c.getPos());
		zona(c, m, "rachadura", cor, q, 2.8, dano, 26, p -> {
			Util.empurrarDe(p, q, 0.6, 0.5);
			e.accept(p);
		});
		Agenda.depois(10, () -> {
			if (!pode(c)) return;
			c.setVelocity(v.x * 0.085, 0.62 + Math.max(0, v.y) * 0.06, v.z * 0.085);
			c.velocityModified = true;
		});
		Agenda.depois(26, () -> Util.som(m, "item.mace.smash_ground", q, 0.7, 1.2));
	}

	/** Mira por um instante e dispara um feixe reto: saia da linha quando ela parar de seguir você. */
	static void raio(Monstro c, ServerWorld m, LivingEntity t, Elemento cor, float dano) {
		c.animar("feixe");
		Agenda.depois(14, () -> {
			if (!pode(c) || !Util.vale(t)) return;
			Vec3d de = c.getPos().add(0, c.getHeight() * 0.75, 0), v = t.getPos().add(0, t.getHeight() * 0.5, 0).subtract(de).normalize();
			Golpes.livre(m, "raio", cor, de, v.multiply(17), 0.45, 10, 8);
			Agenda.depois(10, () -> {
				if (!pode(c)) return;
				Util.som(m, "entity.guardian.attack", de, 1.5, 1.5);
				for (LivingEntity p : vitimas(c, m, 18)) {
					Vec3d x = p.getPos().add(0, p.getHeight() * 0.5, 0).subtract(de);
					double k = x.dotProduct(v);
					if (k > 0 && k < 17 && x.subtract(v.multiply(k)).length() < 1.1) bater(c, p, dano);
				}
			});
		});
	}

	static void golpeComum(String id, LivingEntity e) {
		switch (id) {
			case "escorpiao" -> Util.efeito(e, StatusEffects.POISON, 5, 1);
			case "viuva" -> Util.efeito(e, StatusEffects.SLOWNESS, 4, 1);
			case "caranguejo" -> Util.efeito(e, StatusEffects.SLOWNESS, 2, 0);
			case "lobo_gelo", "cavaleiro_gelo" -> Util.efeito(e, StatusEffects.SLOWNESS, 3, 1);
			case "cao_infernal", "fenix", "cavaleiro_fogo" -> Util.queimar(e, 4);
			case "corvo" -> Util.efeito(e, StatusEffects.BLINDNESS, 2, 0);
			case "planta" -> Util.efeito(e, StatusEffects.POISON, 3, 0);
			case "cavaleiro_veneno" -> Util.efeito(e, StatusEffects.POISON, 4, 0);
			case "farao" -> Util.efeito(e, StatusEffects.WEAKNESS, 5, 0);
			case "necromante" -> Util.efeito(e, StatusEffects.WITHER, 4, 1);
			case "basilisco" -> Util.efeito(e, StatusEffects.POISON, 6, 1);
			case "vigia" -> Util.efeito(e, StatusEffects.LEVITATION, 1.5, 1);
			case "gargula" -> Util.efeito(e, StatusEffects.SLOWNESS, 2, 1);
			case "espectro" -> Util.efeito(e, StatusEffects.DARKNESS, 3, 0);
			case "yeti" -> {
				Util.efeito(e, StatusEffects.SLOWNESS, 3, 1);
				if (e.canFreeze()) e.setFrozenTicks(e.getMinFreezeDamageTicks() + 60);
			}
			case "espantalho" -> Util.efeito(e, StatusEffects.WEAKNESS, 5, 0);
			case "cogumelao" -> {
				Util.efeito(e, StatusEffects.POISON, 4, 0);
				Util.efeito(e, StatusEffects.NAUSEA, 5, 0);
			}
			case "mariposa" -> Util.efeito(e, StatusEffects.BLINDNESS, 2, 0);
			case "salamandra", "carrasco", "brasalume", "senhor_brasas", "forjador" -> Util.queimar(e, 5);
			case "sentinela", "arraia" -> Util.efeito(e, StatusEffects.LEVITATION, 1.2, 1);
			case "cavaleiro_estelar" -> Util.efeito(e, StatusEffects.WEAKNESS, 4, 1);
			case "hidra" -> Util.efeito(e, StatusEffects.POISON, 6, 1);
			case "tita_areia" -> Util.efeito(e, StatusEffects.SLOWNESS, 3, 2);
			case "devorador" -> Util.efeito(e, StatusEffects.WITHER, 4, 1);
			case "armadura_vazia" -> Util.efeito(e, StatusEffects.WEAKNESS, 4, 0);
			case "cervo_lamina", "lamina_viva" -> Util.efeito(e, StatusEffects.WITHER, 2, 0);
			case "rastejante_cristal" -> Util.efeito(e, StatusEffects.SLOWNESS, 3, 1);
			case "forjado" -> Util.queimar(e, 5);
			case "rei_partido", "ferrugem" -> Util.efeito(e, StatusEffects.WEAKNESS, 5, 1);
			case "enferrujado", "colecionador" -> Util.efeito(e, StatusEffects.WEAKNESS, 3, 0);
			default -> { }
		}
	}
}
