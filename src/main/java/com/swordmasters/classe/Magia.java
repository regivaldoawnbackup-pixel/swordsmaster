package com.swordmasters.classe;

import com.swordmasters.Agenda;
import com.swordmasters.Combate;
import com.swordmasters.Dados;
import com.swordmasters.Elemento;
import com.swordmasters.Mana;
import com.swordmasters.Poderes;
import com.swordmasters.SwordMasters;
import com.swordmasters.equipamento.Bonus;
import com.swordmasters.nivel.Ficha;
import com.swordmasters.nivel.Missoes;
import com.swordmasters.nivel.Niveis;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.BooleanSupplier;

import static com.swordmasters.classe.Alvos.*;
import static com.swordmasters.Elemento.*;
import static com.swordmasters.Util.*;

/** Cajados, livros de magia e armas de classe. */
public final class Magia {
	/** 7.5: as armas de classe acompanham as outras. */
	private static final float FORCA_DAS_ARMAS = 3.5f;
	public record Livro(int mana, float regenMana, int magia, int magias) {}

	private record Marca(LivingEntity e, long ate) {}

	public static final List<MagicoItem> ITENS = new ArrayList<>();
	public static final Livro[] LIVROS = {new Livro(20, 0.5f, 5, 3), new Livro(40, 1, 10, 5), new Livro(70, 1.5f, 15, 7), new Livro(100, 2, 20, 9)};
	private static final float[] NIVEL_ARMA = {1, 1.25f, 1.55f, 1.9f}, NIVEL_ESPERA = {1, 0.9f, 0.8f, 0.7f};
	/** Bônus da melhor arma no inventário, por nível; só valem para a classe dela. */
	private static final Map<String, List<Map<String, Float>>> BONUS_ARMA = Map.of(
			"martelo_guerra", List.of(Map.of("dano", 2f, "critico", 1f), Map.of("dano", 4f, "critico", 2f), Map.of("dano", 6f, "critico", 3f), Map.of("dano", 9f, "critico", 4f)),
			"kunai_sombria", List.of(Map.of("critico", 2f, "desvio", 1f), Map.of("critico", 4f, "desvio", 2f), Map.of("critico", 6f, "desvio", 3f), Map.of("critico", 9f, "desvio", 4f)),
			"maca_sagrada", List.of(Map.of("defesa", 2f, "espinhos", 4f), Map.of("defesa", 3f, "espinhos", 6f), Map.of("defesa", 5f, "espinhos", 9f), Map.of("defesa", 7f, "espinhos", 12f)),
			"ceifa_rubra", List.of(Map.of("dano", 2f, "roubo", 0.5f), Map.of("dano", 3f, "roubo", 0.5f), Map.of("dano", 4f, "roubo", 1f), Map.of("dano", 6f, "roubo", 1f)),
			"orbe_laminas", List.of(Map.of("recarga", 2f, "mana", 10f), Map.of("recarga", 4f, "mana", 20f), Map.of("recarga", 6f, "mana", 35f), Map.of("recarga", 9f, "mana", 50f)),
			"punhos_tigre", List.of(Map.of("dano", 2f, "desvio", 1f), Map.of("dano", 3f, "desvio", 2f), Map.of("dano", 5f, "desvio", 3f), Map.of("dano", 8f, "desvio", 4f)),
			"vendaval", List.of(Map.of("flecha", 4f, "critico", 1f), Map.of("flecha", 8f, "critico", 2f), Map.of("flecha", 13f, "critico", 3f), Map.of("flecha", 20f, "critico", 4f)));
	private static final Elemento[] SORTEIO = {FOGO, TERRA, RAIO, VENTO, GELO, AGUA, VENENO, SANGUE, LUZ, SOMBRA, ASTRAL, VAZIO, DRAGAO, WITHER};
	private static final Map<Elemento, Float> FORCA = new HashMap<>();
	private static final Map<UUID, Marca> MARCADOS = new HashMap<>();

	private Magia() {}

	public static void registrar() {
		Orbe.registrar();
		for (String l : Dados.linhas("habilidades.txt")) {
			String[] c = l.split(" ");
			if (c[0].startsWith("forca_")) FORCA.put(Elemento.de(c[0].substring(6)), Float.parseFloat(c[3]));
			if (!c[0].startsWith("item_")) continue;
			String id = c[0].substring(5);
			ITENS.add(Registry.register(Registries.ITEM, SwordMasters.id(id), new MagicoItem(id, Math.round(Integer.parseInt(c[1]) * (id.startsWith("cajado_") ? 1 : FORCA_DAS_ARMAS)), Integer.parseInt(c[2]))));
		}
	}

	public static String arma(String classe) {
		return switch (classe) {
			case "guerreiro" -> "martelo_guerra";
			case "assassino" -> "kunai_sombria";
			case "guardiao" -> "maca_sagrada";
			case "sanguinario" -> "ceifa_rubra";
			case "invocador" -> "orbe_laminas";
			case "arqueira" -> "vendaval";
			case "lutador" -> Lutador.ARMA;
			case "especialista" -> "adaga_vento";
			case "conjurador" -> "cajado_agua";
			default -> "livro_magia_1";
		};
	}

	static String classeDaArma(String arma) {
		for (String c : Classes.LISTA) if (arma(c).equals(arma)) return c;
		return "";
	}

	static Map<String, Float> bonusDaArma(String arma, int nivel) {
		return BONUS_ARMA.get(arma).get(nivel - 1);
	}

	/** O melhor livro vale para todos; a melhor arma, só para a classe dela. */
	public static Map<String, Float> bonus(PlayerEntity p, Ficha f) {
		Map<String, Float> o = new HashMap<>();
		Map<String, Integer> melhor = new HashMap<>();
		int livro = 0;
		for (int i = 0; i < p.getInventory().size(); i++) {
			if (!(p.getInventory().getStack(i).getItem() instanceof MagicoItem x)) continue;
			if (x.tipo == MagicoItem.Tipo.LIVRO && Porte.pode(f, x)) livro = Math.max(livro, x.nivel);
			if (x.tipo == MagicoItem.Tipo.ARMA && Classes.tem(f, classeDaArma(x.nome))) melhor.merge(x.nome, x.nivel, Math::max);
		}
		if (livro > 0) {
			Livro l = LIVROS[livro - 1];
			o.put("mana", (float) l.mana);
			o.put("regenMana", l.regenMana);
			o.put("magia", (float) l.magia);
		}
		melhor.forEach((a, n) -> bonusDaArma(a, n).forEach((k, v) -> o.merge(k, v, Float::sum)));
		if (livro > 1 || melhor.values().stream().anyMatch(n -> n > 1)) f.fez.add("arma_classe2");
		return o;
	}

	private static double magico(Ficha f) {
		return (Classes.tem(f, "arcano") ? 1.3 : Classes.tem(f, "conjurador") ? 1.1 : 1) * (1 + f.bonus("magia") / 100);
	}

	// ---------- Usar ----------
	static boolean usar(PlayerEntity p, ServerWorld m, ItemStack s, MagicoItem x) {
		Ficha f = Niveis.de(p);
		boolean forte = p.isSneaking();
		Elemento sorte = acaso(p);
		switch (x.tipo) {
			case CALICE -> {
				return Monarcas.provar(p, m);
			}
			case CHAVE -> {
				return Monarcas.chave(p, m);
			}
			case CAJADO -> {
				Elemento c = Elemento.de(x.nome);
				double base = FORCA.get(c) * (x.nivel > 1 ? 12 : 9) * (1 + 0.01 * f.nivel) * magico(f);
				boolean foi = forte ? soltar(p, f, x, true, Classes.tr("cajado." + (c == CAOS ? sorte.id() : x.nome)), () -> maior(c == CAOS ? sorte : c, p, m, base * 2)) : soltar(p, f, x, false, null, () -> {
					som(m, "entity.evoker.cast_spell", p.getPos(), 1.8, 0.5);
					voar(p, m, c, 28, (e, q) -> {
						roda(m, c, q.add(0, -1, 0), 0.7, 5, 0, 1);
						if (e == null) return;
						double n = base * 0.9 * (c == LUZ && mortoVivo(e) ? 1.6 : 1) * (c == SOMBRA && p.getRandom().nextFloat() < 0.3f ? 2 : 1);
						ferir(p, e, n);
						Arsenal.acertar(c == CAOS ? acaso(p) : c, p, e, n);
					});
					return true;
				});
				if (!foi) return false;
				if (!p.isCreative()) s.damage(forte ? 4 : 1, p, EquipmentSlot.MAINHAND);
				Missoes.anotar(p, "magia");
				return true;
			}
			case LIVRO -> {
				if (!Classes.tem(f, "arcano") && !Classes.tem(f, "conjurador")) {
					avisar(p, "so_arcano");
					return false;
				}
				if (forte) {
					f.magia = (qual(f, x) + 1) % LIVROS[x.nivel - 1].magias;
					Niveis.salvar(p);
					p.getWorld().playSound(null, p.getX(), p.getY(), p.getZ(), com.swordmasters.Sons.no(SoundEvents.ITEM_BOOK_PAGE_TURN), SoundCategory.PLAYERS, 1, 1.2f);
					avisar(p, "magia", Classes.tr("hc.magia." + f.magia));
					return true;
				}
				int i = qual(f, x);
				if (!soltar(p, f, x, false, Classes.tr("hc.magia." + i), () -> magia(i, p, m, Classes.dano(f) * magico(f)))) return false;
				Missoes.anotar(p, "arma_classe");
				return true;
			}
			default -> {
				double d = danoDaArma(f, x);
				if (!soltar(p, f, x, forte, Classes.tr("hc." + x.nome + (forte ? ".1" : ".0")), () -> arma(x, forte, p, m, d))) return false;
				Missoes.anotar(p, "arma_classe");
				return true;
			}
		}
	}

	static double danoDaArma(Ficha f, MagicoItem x) {
		return Classes.dano(f) * (Classes.tem(f, classeDaArma(x.nome)) ? 1.3 : 0.7) * NIVEL_ARMA[x.nivel - 1];
	}

	static int qual(Ficha f, MagicoItem x) {
		return Math.min(f.magia, LIVROS[x.nivel - 1].magias - 1);
	}

	private static String chave(Ficha f, MagicoItem x, boolean forte) {
		return "r:" + (x.tipo == MagicoItem.Tipo.LIVRO ? "magia" + qual(f, x) : (x.tipo == MagicoItem.Tipo.CAJADO ? forte ? x.nome : "cajado" : x.nome) + forte);
	}

	public static Classes.Gasto gasto(Ficha f, MagicoItem x, boolean forte) {
		return switch (x.tipo) {
			case CAJADO -> forte ? new Classes.Gasto(25, 8) : new Classes.Gasto(5, 0.5f);
			case LIVRO -> Classes.gasto("magia", qual(f, x));
			case ARMA -> Classes.gasto(x.nome, forte ? 1 : 0);
			default -> new Classes.Gasto(0, 1);
		};
	}

	/** Recarga total, em ticks. */
	public static int espera(Ficha f, MagicoItem x, boolean forte) {
		float seg = gasto(f, x, forte).seg();
		if (seg <= 1) return Math.max(4, Math.round(seg * 20));
		return Math.round(seg * 20 * f.fatorRecarga() * (x.tipo == MagicoItem.Tipo.ARMA ? NIVEL_ESPERA[x.nivel - 1] : 1));
	}

	public static int falta(PlayerEntity p, MagicoItem x, boolean forte) {
		return Estados.falta(p, chave(Niveis.de(p), x, forte));
	}

	/** Nome do símbolo desenhado para esta magia. */
	public static String icone(Ficha f, MagicoItem x, boolean forte) {
		return switch (x.tipo) {
			case CAJADO -> (forte ? "su_" : "po_") + x.nome;
			case LIVRO -> "hc_magia_" + qual(f, x);
			default -> "hc_" + x.nome + (forte ? "_1" : "_0");
		};
	}

	private static Elemento cor(MagicoItem x) {
		return x.tipo == MagicoItem.Tipo.CAJADO ? Elemento.de(x.nome) : x.tipo == MagicoItem.Tipo.LIVRO ? ASTRAL : Classes.cor(classeDaArma(x.nome));
	}

	private static boolean soltar(PlayerEntity p, Ficha f, MagicoItem x, boolean forte, Text nome, BooleanSupplier fn) {
		int falta = falta(p, x, forte);
		boolean longa = gasto(f, x, forte).seg() > 1;
		if (falta > 0) {
			if (longa) avisar(p, "volta", nome, (falta + 19) / 20);
			return false;
		}
		int custo = p.isCreative() ? 0 : (int) Math.ceil(gasto(f, x, forte).mana() * f.fatorCusto() * (x.tipo != MagicoItem.Tipo.ARMA && Classes.tem(f, "arcano") ? 0.75 : 1));
		if (Mana.de(p) < custo) {
			avisar(p, "mana", custo);
			return false;
		}
		if (!fn.getAsBoolean()) return false;
		Mana.somar(p, -custo);
		Estados.ligar(p, chave(f, x, forte), espera(f, x, forte) / 20.0);
		com.swordmasters.rede.Simbolos.lancar(p, cor(x), longa ? icone(f, x, forte) : "", longa ? forte ? 3 : 2.2 : 1);
		if (longa && nome != null) avisar(p, "usou", nome);
		return true;
	}

	static Elemento acaso(PlayerEntity p) {
		return SORTEIO[p.getRandom().nextInt(SORTEIO.length)];
	}

	private static void parar(LivingEntity e, double seg) {
		efeito(e, StatusEffects.SLOWNESS, seg, Bonus.chefe(e) ? 1 : 6);
	}

	// ---------- Magia maior de cada cajado ----------
	private static boolean maior(Elemento c, PlayerEntity p, ServerWorld m, double n) {
		Vec3d o = p.getPos(), f = plana(p);
		Set<LivingEntity> ja = new HashSet<>();
		switch (c) {
			case TERRA -> Agenda.repetir(7, 3, i -> {
				Vec3d q = o.add(f.multiply((i + 1) * 2));
				for (int y = 0; y < 3; y++) faisca(m, TERRA, q.add(0, y * 0.8, 0));
				onda(m, TERRA, q, 2);
				som(m, "block.stone.break", q, 0.6, 1);
				for (LivingEntity e : perto(m, q, 2.4)) {
					if (!ja.add(e)) continue;
					ferir(p, e, n);
					if (!Bonus.chefe(e)) empurrarDe(e, o, 0.2, 0.75);
				}
			});
			case AGUA -> {
				som(m, "weather.rain", o, 1.4, 2);
				Agenda.repetir(9, 2, i -> {
					double r = (i + 1) * 1.5;
					for (double s = -3; s <= 3; s += 1.5) {
						Vec3d q = o.add(f.x * r - f.z * s, 0, f.z * r + f.x * s);
						faisca(m, AGUA, q.add(0, 0.6 + i % 2 * 0.5, 0));
						for (LivingEntity e : perto(m, q, 1.6)) {
							if (!ja.add(e)) continue;
							ferir(p, e, n);
							empurrarDe(e, o, 2, 0.35);
							efeito(e, StatusEffects.SLOWNESS, 4, 1);
							if (vale(p)) p.heal(1.5f);
						}
					}
				});
			}
			case VENTO -> {
				Vec3d q = ponto(p, 28);
				som(m, "entity.breeze.shoot", q, 0.7, 2);
				Agenda.repetir(12, 5, i -> {
					for (int y = 0; y < 5; y++) roda(m, VENTO, q, 0.5 + y * 0.5, 2, i * 0.9 + y, y);
					for (LivingEntity e : perto(m, q, 6)) {
						if (!Bonus.chefe(e)) empurrarDe(e, q, -0.45, i % 3 != 0 ? 0.12 : 0.42);
						if (i % 3 == 0) ferir(p, e, n * 0.35);
					}
				});
			}
			case VENENO -> {
				Vec3d q = ponto(p, 28);
				som(m, "entity.slime.squish", q, 0.5, 2);
				Agenda.repetir(5, 20, i -> {
					onda(m, VENENO, q, 5);
					roda(m, VENENO, q, 3, 8, i, 0.3);
					for (LivingEntity e : perto(m, q, 5)) {
						ferir(p, e, n * 0.32);
						efeito(e, StatusEffects.POISON, 4, 1);
					}
				});
			}
			case GELO -> {
				Vec3d q = ponto(p, 28);
				Agenda.repetir(4, 20, i -> {
					for (int k = 0; k < 8; k++) faisca(m, GELO, q.add(m.random.nextDouble() * 9 - 4.5, 1 + m.random.nextDouble() * 4, m.random.nextDouble() * 9 - 4.5));
					onda(m, GELO, q, 5);
					som(m, "block.glass.break", q, 1.5, 0.7);
					for (LivingEntity e : perto(m, q, 5)) {
						ferir(p, e, n * 0.38);
						parar(e, 2);
					}
				});
			}
			case FOGO -> {
				cair(p, m, FOGO, ponto(p, 28), 5, n * 1.25, e -> queimar(e, 7));
				som(m, "entity.ghast.shoot", o, 0.6, 2);
			}
			case RAIO -> {
				Vec3d q = ponto(p, 28);
				if (perto(m, q, 9).isEmpty()) return semAlvo(p);
				Agenda.repetir(6, 10, i -> {
					List<LivingEntity> l = preferir(perto(m, q, 9));
					if (l.isEmpty()) return;
					LivingEntity e = l.get(i % l.size());
					risco(m, RAIO, e.getPos().add(1, 9, 0), e.getPos(), 1.2);
					som(m, "entity.lightning_bolt.impact", e.getPos(), 1.3, 0.6);
					ferir(p, e, n * 0.6);
				});
			}
			case SANGUE -> {
				List<LivingEntity> l = primeiros(preferir(perto(p, 12)), 6);
				if (l.isEmpty()) return semAlvo(p);
				som(m, "entity.vex.hurt", o, 0.5, 1.5);
				for (LivingEntity e : l) {
					risco(m, SANGUE, peito(e), peito(p), 0.9);
					ferir(p, e, n * 0.8);
					efeito(e, StatusEffects.WEAKNESS, 6, 0);
				}
				p.heal(Math.min(10, l.size() * 2));
			}
			case LUZ -> {
				Vec3d de = p.getEyePos(), v = p.getRotationVector();
				double fim = livre(p, de, v, 32);
				risco(m, LUZ, de.add(v), de.add(v.multiply(fim)), 0.7);
				som(m, "block.beacon.power_select", o, 1.6, 2);
				for (double d = 1; d <= fim; d += 1.5)
					for (LivingEntity e : perto(m, de.add(v.multiply(d)).add(0, -0.9, 0), 1.9)) {
						if (!ja.add(e)) continue;
						ferir(p, e, n * (mortoVivo(e) ? 2 : 1));
						efeito(e, StatusEffects.BLINDNESS, 3, 0);
					}
			}
			case SOMBRA -> {
				Vec3d q = ponto(p, 28);
				List<LivingEntity> l = primeiros(preferir(perto(m, q, 7)), 8);
				if (l.isEmpty()) return semAlvo(p);
				som(m, "entity.evoker.cast_spell", q, 0.6, 2);
				for (LivingEntity e : l) {
					roda(m, SOMBRA, e.getPos(), 0.7, 6, 0, 0.4);
					parar(e, 4);
					efeito(e, StatusEffects.BLINDNESS, 4, 0);
					ferir(p, e, n * 0.9);
				}
			}
			case ASTRAL -> {
				Vec3d q = ponto(p, 28);
				onda(m, ASTRAL, q, 6);
				Agenda.repetir(8, 10, i -> {
					double g = m.random.nextDouble() * 6.28, r = i % 2 == 1 ? 1 + m.random.nextDouble() * 3.5 : 0;
					Vec3d z = q.add(Math.cos(g) * r, 0, Math.sin(g) * r);
					risco(m, ASTRAL, z.add(2, 8, 1), z, 1.4);
					som(m, "entity.firework_rocket.twinkle", z, 1.4, 1);
					estouro(p, m, ASTRAL, z, 3, n * 0.4, null);
				});
			}
			case VAZIO -> {
				Vec3d q = ponto(p, 28);
				som(m, "block.portal.travel", q, 1.8, 0.4);
				Agenda.repetir(12, 5, i -> {
					roda(m, VAZIO, q, 4 - i % 4, 7, i * 0.5, 1);
					for (LivingEntity e : perto(m, q, 8)) if (!Bonus.chefe(e) && e.squaredDistanceTo(q) > 1) empurrarDe(e, q, -0.7, 0.1);
				});
				Agenda.depois(62, () -> {
					if (!vale(p)) return;
					estouro(p, m, VAZIO, q, 5, n * 1.3, null);
					som(m, "entity.generic.explode", q, 0.6, 1);
				});
			}
			case WITHER -> {
				List<LivingEntity> l = naFrente(p, 28, 0.7);
				if (l.isEmpty()) return semAlvo(p);
				Agenda.repetir(3, ritmo(l), i -> {
					if (!aqui(p, m)) return;
					som(m, "entity.wither.shoot", p.getPos(), 1.2, 0.7);
					perseguir(p, m, l.get(i % l.size()), WITHER, p.getEyePos().add(i - 1, 0.6, 0), (e, q) -> estouro(p, m, WITHER, e.getPos(), 2.6, n * 0.6, x -> efeito(x, StatusEffects.WITHER, 5, 1)));
				});
			}
			case DRAGAO -> {
				som(m, "entity.ender_dragon.growl", o, 1.3, 1);
				Agenda.repetir(8, 5, i -> {
					if (!aqui(p, m)) return;
					Vec3d de = p.getEyePos(), v = p.getRotationVector();
					for (double d = 1.5; d < 10; d += 1.5) faisca(m, DRAGAO, de.add(v.multiply(d)).add((m.random.nextDouble() - 0.5) * d * 0.35, 0, (m.random.nextDouble() - 0.5) * d * 0.35));
					if (i % 2 == 0) for (LivingEntity e : naFrente(p, 10, 0.75)) {
						ferir(p, e, n * 0.45);
						queimar(e, 5);
					}
				});
			}
			case SUPREMO -> {
				Vec3d q = ponto(p, 28);
				maior(VAZIO, p, m, n);
				Agenda.repetir(4, 14, i -> {
					double g = i * 1.57;
					if (vale(p)) cair(p, m, i % 2 == 0 ? DRAGAO : SUPREMO, q.add(Math.cos(g) * 2.5, 0, Math.sin(g) * 2.5), 4, n * 0.7, e -> efeito(e, StatusEffects.WITHER, 4, 1));
				});
			}
			default -> {
				return false;
			}
		}
		return true;
	}

	// ---------- Magias dos livros ----------
	private static boolean magia(int qual, PlayerEntity p, ServerWorld m, double d) {
		Vec3d o = p.getPos();
		switch (qual) {
			case 0 -> {
				List<LivingEntity> l = naFrente(p, 28, 0.5);
				if (l.isEmpty()) return semAlvo(p);
				Agenda.repetir(3, ritmo(l), i -> {
					if (!aqui(p, m)) return;
					som(m, "entity.firework_rocket.launch", p.getPos(), 1.7, 0.6);
					perseguir(p, m, l.get(i % l.size()), ASTRAL, p.getEyePos().add((i - 1) * 0.8, 0.4, 0), (e, q) -> ferir(p, e, d * 0.45));
				});
			}
			case 1 -> {
				if (p.getHealth() >= p.getMaxHealth()) {
					avisar(p, "vida_ja_cheia");
					return false;
				}
				p.heal(p.getMaxHealth() * 0.3f);
				roda(m, LUZ, o, 0.9, 8, 0, 1);
				som(m, "entity.player.levelup", o, 1.6, 0.6);
			}
			case 2 -> {
				efeito(p, StatusEffects.ABSORPTION, 15, 1 + Niveis.de(p).nivel / 20);
				roda(m, ASTRAL, o, 1.1, 10, 0, 1);
				som(m, "block.conduit.activate", o, 1.5, 1.5);
			}
			case 3 -> {
				Vec3d de = p.getEyePos(), v = p.getRotationVector();
				boolean foi = false;
				for (double k = livre(p, de, v, 12) - 0.8; k >= 2 && !foi; k -= 1.5) foi = Poderes.irPara(p, m, de.add(v.multiply(k)).add(0, -1.4, 0));
				if (!foi) {
					avisar(p, "sem_espaco");
					return false;
				}
				Combate.proteger(p, 3);
				roda(m, ASTRAL, o, 0.7, 8, 0, 1);
				som(m, "entity.enderman.teleport", o, 1.6, 1);
			}
			case 4 -> {
				LivingEntity primeiro = alvo(p, 20, 0.8);
				if (primeiro == null) return semAlvo(p);
				Set<LivingEntity> ja = new HashSet<>();
				LivingEntity[] e = {primeiro};
				Vec3d[] de = {p.getEyePos()};
				Agenda.repetir(6, 3, i -> {
					if (e[0] == null || !aqui(p, m)) return;
					Vec3d c = peito(e[0]);
					risco(m, RAIO, de[0], c, 0.8);
					som(m, "entity.lightning_bolt.impact", c, 1.8, 0.4);
					ja.add(e[0]);
					ferir(p, e[0], d * 0.9);
					de[0] = c;
					List<LivingEntity> l = perto(m, c.add(0, -1, 0), 8);
					l.removeAll(ja);
					l = preferir(l);
					e[0] = l.isEmpty() ? null : l.get(0);
				});
			}
			case 5 -> {
				Vec3d c = ponto(p, 22);
				onda(m, TERRA, c, 6);
				roda(m, VENENO, c, 3, 10, 0, 0.4);
				som(m, "block.roots.break", c, 0.6, 2);
				for (LivingEntity e : perto(m, c, 6)) {
					parar(e, 5);
					efeito(e, StatusEffects.WEAKNESS, 5, 0);
					ferir(p, e, d * 0.6);
				}
			}
			case 6 -> {
				som(m, "block.beacon.activate", o, 1.3, 2);
				Agenda.repetir(8, 20, i -> {
					onda(m, LUZ, o, 6);
					roda(m, LUZ, o, 5, 10, i * 0.3, 0.3);
					for (PlayerEntity q : m.getPlayers(q -> vale(q) && q.getPos().squaredDistanceTo(o) < 36 && !com.swordmasters.vila.Guerra.outroCla(p, q))) {
						q.heal(2);
						efeito(q, StatusEffects.RESISTANCE, 2, 0);
					}
				});
			}
			case 7 -> {
				Vec3d c = ponto(p, 28);
				som(m, "entity.ghast.shoot", c, 0.4, 2);
				cair(p, m, FOGO, c, 6, d * 2.6, e -> queimar(e, 6));
			}
			case 8 -> {
				onda(m, VAZIO, o, 12);
				som(m, "block.beacon.deactivate", o, 0.6, 2);
				for (LivingEntity e : perto(p, 12)) {
					parar(e, 5);
					efeito(e, StatusEffects.WEAKNESS, 5, Bonus.chefe(e) ? 0 : 6);
					roda(m, VAZIO, e.getPos(), 0.7, 5, 0, 1);
				}
			}
			default -> {
				return false;
			}
		}
		return true;
	}

	// ---------- Armas de classe ----------
	private static boolean arma(MagicoItem x, boolean forte, PlayerEntity p, ServerWorld m, double d) {
		Vec3d o = p.getPos(), f = plana(p);
		switch (x.nome + (forte ? 1 : 0)) {
			case "martelo_guerra0" -> {
				Vec3d c = o.add(f.multiply(2.5));
				som(m, "block.anvil.land", c, 0.6, 0.6);
				estouro(p, m, TERRA, c, 3.6, d * 1.1, e -> {
					if (!Bonus.chefe(e)) empurrarDe(e, o, 0.5, 0.6);
				});
			}
			case "martelo_guerra1" -> Agenda.repetir(3, 11, i -> {
				if (!vale(p)) return;
				som(m, "entity.generic.explode", o, 0.5, 1);
				estouro(p, m, TERRA, o, 3.5 + i * 2.5, d * 0.8, e -> efeito(e, StatusEffects.SLOWNESS, 3, 2));
			});
			case "kunai_sombria0" -> {
				som(m, "item.trident.throw", o, 1.7, 0.6);
				voar(p, m, SOMBRA, 28, (e, q) -> {
					if (e == null) return;
					ferir(p, e, d * 0.6);
					MARCADOS.put(p.getUuid(), new Marca(e, Agenda.agora() + 200));
					efeito(e, StatusEffects.GLOWING, 10, 0);
					roda(m, SOMBRA, e.getPos(), 0.6, 5, 0, 2.2);
				});
			}
			case "kunai_sombria1" -> {
				Marca k = MARCADOS.get(p.getUuid());
				if (k == null || !vale(k.e) || k.ate < Agenda.agora() || k.e.getWorld() != m || k.e.distanceTo(p) > 40) {
					avisar(p, "marque");
					return false;
				}
				if (!atras(p, m, k.e, "sem_espaco")) return false;
				Combate.proteger(p, 3);
				MARCADOS.remove(p.getUuid());
				roda(m, SOMBRA, k.e.getPos(), 1, 8, 0, 1);
				som(m, "entity.enderman.teleport", k.e.getPos(), 1.5, 1);
				ferir(p, k.e, d * 2);
			}
			case "maca_sagrada0" -> {
				som(m, "block.anvil.land", o, 1.4, 0.7);
				estouro(p, m, LUZ, o, 4, d * 0.9, e -> empurrarDe(e, o, 0.8, 0.3));
				efeito(p, StatusEffects.ABSORPTION, 6, 1);
			}
			case "maca_sagrada1" -> {
				onda(m, LUZ, o, 10);
				som(m, "block.beacon.activate", o, 1.1, 2);
				for (PlayerEntity q : aliados(p, 10)) {
					efeito(q, StatusEffects.RESISTANCE, 8, 1);
					efeito(q, StatusEffects.REGENERATION, 8, 1);
					roda(m, LUZ, q.getPos(), 1, 8, 0, 1);
				}
			}
			case "ceifa_rubra0" -> {
				for (int i = -4; i <= 4; i++) {
					double g = i * 0.24;
					faisca(m, SANGUE, o.add((f.x * Math.cos(g) - f.z * Math.sin(g)) * 3.4, 1, (f.z * Math.cos(g) + f.x * Math.sin(g)) * 3.4));
				}
				som(m, "entity.player.attack.strong", o, 0.8, 1);
				List<LivingEntity> l = naFrente(p, 5.5, 0.35);
				for (LivingEntity e : l) ferir(p, e, d);
				p.heal(Math.min(4, l.size()));
			}
			case "ceifa_rubra1" -> {
				List<LivingEntity> l = preferir(perto(p, 9));
				if (l.isEmpty()) return semAlvo(p);
				onda(m, SANGUE, o, 9);
				som(m, "entity.ravager.roar", o, 1.4, 1);
				for (LivingEntity e : l) if (!Bonus.chefe(e) && e.distanceTo(p) > 2.5) empurrarDe(e, o, -1.4, 0.2);
				Agenda.depois(10, () -> {
					if (!aqui(p, m)) return;
					l.removeIf(e -> !vale(e) || e.getWorld() != m || e.distanceTo(p) > 11);
					for (LivingEntity e : l) {
						risco(m, SANGUE, peito(e), peito(p), 1);
						ferir(p, e, d * 1.3);
					}
					p.heal(Math.min(10, l.size() * 2));
				});
			}
			case "punhos_tigre0" -> {
				return Lutador.garra(p, m, d);
			}
			case "punhos_tigre1" -> {
				return Lutador.bote(p, m, d);
			}
			case "vendaval1" -> {
				return Arqueira.rajada(p, m, d);
			}
			case "orbe_laminas0" -> {
				List<LivingEntity> l = naFrente(p, 24, 0.4);
				if (l.isEmpty()) return semAlvo(p);
				Orbe.lancar(p, m, l, x.nivel, d * 1.5);
			}
			case "orbe_laminas1" -> {
				som(m, "entity.evoker.prepare_summon", o, 1.3, 1.5);
				Agenda.repetir(14, 15, i -> {
					if (!aqui(p, m)) return;
					roda(m, VAZIO, p.getPos(), 1.8, 6, i * 0.5, 1);
					List<LivingEntity> l = monstros(p, 10);
					if (!l.isEmpty()) Orbe.uma(p, m, l.get(0), i % Orbe.quantas(x.nivel), d * 0.6);
				});
			}
			default -> {
				return false;
			}
		}
		return true;
	}

	public static void esquecer(UUID id) {
		MARCADOS.remove(id);
	}
}
