package com.swordmasters.classe;

import com.swordmasters.Agenda;
import com.swordmasters.Dados;
import com.swordmasters.Mana;
import com.swordmasters.Numeros;
import com.swordmasters.monstro.Companheiro;
import com.swordmasters.nivel.Ficha;
import com.swordmasters.nivel.Niveis;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageTypes;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static com.swordmasters.Elemento.*;
import static com.swordmasters.Util.*;
import static com.swordmasters.classe.Alvos.*;
import static com.swordmasters.classe.Estados.*;

/** Árvore de talentos da classe principal: três ramos de cinco andares; o terceiro e o quinto mudam o jeito de lutar. */
public final class Talentos {
	/** Um nó da árvore. Os de atributo têm três pontos; os que têm efeito próprio, um. */
	public record No(String id, String classe, int ramo, int andar, int max, Map<String, Float> bonus) {
		public int i() {
			return ramo * ANDARES + andar;
		}

		public boolean chave() {
			return max == 1;
		}

		public Text nome() {
			return chave() ? Classes.tr("tl." + id) : Classes.tr("bn." + primeiro());
		}

		public Text diz() {
			return Classes.tr("tl." + id + ".diz");
		}

		public String primeiro() {
			return bonus.keySet().iterator().next();
		}

		public String icone() {
			return chave() ? "tl_" + id : ICONES.getOrDefault(primeiro(), "hab_forca");
		}
	}

	public static final int RAMOS = 3, ANDARES = 5, COMECO = 10, PRECO = 10;
	/** Pontos já gastos no ramo para abrir cada andar. */
	public static final int[] ABRE = {0, 2, 5, 6, 9};
	private static final int CADA = 8;
	private static final Map<String, List<No>> ARVORES = new HashMap<>();
	private static final Map<String, String> ICONES = Map.ofEntries(Map.entry("dano", "hab_forca"), Map.entry("critico", "hab_critico"), Map.entry("danoChefe", "hab_execucao"), Map.entry("vida", "hab_vida"), Map.entry("defesa", "hab_defesa"),
			Map.entry("espinhos", "pa_guardiao_1"), Map.entry("mana", "hab_mana"), Map.entry("regenMana", "hab_regen"), Map.entry("recarga", "hab_recarga"), Map.entry("custo", "hab_economia"), Map.entry("desvio", "hab_agil"),
			Map.entry("roubo", "hab_roubo"), Map.entry("magia", "pa_arcano_2"), Map.entry("flecha", "pa_arqueira_0"), Map.entry("folegoRolo", "tl_rolo"), Map.entry("contra", "tl_contra"), Map.entry("matarCura", "pa_sanguinario_2"));
	private static final Map<UUID, Map<String, Integer>> CONTAS = new HashMap<>();
	private static boolean encadeando;

	private Talentos() {}

	public static void carregar() {
		for (String l : Dados.linhas("talentos.txt")) {
			String[] c = l.split(" ");
			Map<String, Float> b = new java.util.LinkedHashMap<>();
			if (!c[5].equals("-")) for (String x : c[5].split(",")) b.put(x.split("=")[0], Float.parseFloat(x.split("=")[1]));
			ARVORES.computeIfAbsent(c[0], k -> new ArrayList<>()).add(new No(c[3], c[0], Integer.parseInt(c[1]), Integer.parseInt(c[2]), Integer.parseInt(c[4]), b));
		}
	}

	// ---------- pontos ----------
	public static List<No> da(String classe) {
		return ARVORES.getOrDefault(classe, List.of());
	}

	/** A árvore inteira: nove nós de três pontos e seis de um. Quem chega lá não ganha mais pontos de talento. */
	public static final int TUDO = 33;

	public static int ganhos(Ficha f) {
		return Math.min(TUDO, (f.nivel < COMECO ? 0 : (f.nivel - COMECO) / CADA + 1) + f.talentoExtra);
	}

	public static int gastos(Ficha f) {
		int s = 0;
		for (int n : f.talentos) s += n;
		return s;
	}

	public static int noRamo(Ficha f, int ramo) {
		int s = 0;
		for (int i = 0; i < ANDARES; i++) s += f.talentos[ramo * ANDARES + i];
		return s;
	}

	/** O nível em que vem o próximo ponto. */
	public static int proximo(Ficha f) {
		return f.nivel < COMECO ? COMECO : COMECO + ((f.nivel - COMECO) / CADA + 1) * CADA;
	}

	public static boolean aberto(Ficha f, No n) {
		int antes = 0;
		for (int i = 0; i < n.andar; i++) antes += f.talentos[n.ramo * ANDARES + i];
		return antes >= ABRE[n.andar];
	}

	public static boolean pode(Ficha f, No n) {
		return n.classe.equals(f.classe) && f.talentos[n.i()] < n.max && gastos(f) < ganhos(f) && aberto(f, n);
	}

	public static void aprender(PlayerEntity p, int i) {
		Ficha f = Niveis.de(p);
		for (No n : da(f.classe)) if (n.i() == i && pode(f, n)) {
			f.talentos[i]++;
			if (n.chave() && p.getWorld() instanceof ServerWorld m) {
				com.swordmasters.rede.Simbolos.lancar(p, Classes.cor(f.classe), n.icone(), 3);
				som(m, "block.enchantment_table.use", p.getPos(), 1.2, 1);
				com.swordmasters.Titulo.mostrar(p, Text.empty(), n.nome().copy().withColor(Classes.cor(f.classe).cor), 1.6);
			}
			com.swordmasters.nivel.Missoes.anotar(p, "talento");
			com.swordmasters.equipamento.Bonus.contar(p);
			return;
		}
	}

	/** Devolve todos os pontos, por dez Moedas das Almas. */
	public static void zerar(PlayerEntity p) {
		Ficha f = Niveis.de(p);
		var moeda = com.swordmasters.vila.Loja.item("moeda_alma");
		if (gastos(f) == 0) return;
		if (!p.isCreative()) {
			if (p.getInventory().count(moeda) < PRECO) {
				avisar(p, "tl_moedas", PRECO);
				return;
			}
			p.getInventory().remove(s -> s.isOf(moeda), PRECO, p.playerScreenHandler.getCraftingInput());
		}
		java.util.Arrays.fill(f.talentos, 0);
		CONTAS.remove(p.getUuid());
		com.swordmasters.equipamento.Bonus.contar(p);
	}

	public static Map<String, Float> bonus(Ficha f) {
		Map<String, Float> b = new HashMap<>();
		for (No n : da(f.classe)) if (f.talentos[n.i()] > 0) n.bonus.forEach((k, v) -> b.merge(k, v * f.talentos[n.i()], Float::sum));
		return b;
	}

	public static boolean tem(Ficha f, String id) {
		if (f.classe.isEmpty()) return false;
		for (No n : da(f.classe)) if (n.id.equals(id)) return f.talentos[n.i()] > 0;
		return false;
	}

	// ---------- contas ----------
	private static int conta(PlayerEntity p, String k) {
		return CONTAS.computeIfAbsent(p.getUuid(), u -> new HashMap<>()).getOrDefault(k, 0);
	}

	/** Soma um; a cada "de" golpes devolve true e recomeça. */
	private static boolean cada(PlayerEntity p, String k, int de) {
		int n = conta(p, k) + 1;
		CONTAS.get(p.getUuid()).put(k, n % de);
		return n >= de;
	}

	public static void esquecer(UUID id) {
		CONTAS.remove(id);
	}

	public static void limpar() {
		CONTAS.clear();
	}

	private static float parte(PlayerEntity p) {
		return p.getHealth() / p.getMaxHealth();
	}

	// ---------- na luta ----------
	static float danoCausado(PlayerEntity p, Ficha f, LivingEntity alvo, DamageSource fonte, float n) {
		if (gastos(f) == 0 || encadeando) return n;
		boolean flecha = fonte.getSource() instanceof PersistentProjectileEntity;
		switch (f.classe) {
			case "guerreiro" -> {
				if (ligado(p, "t_revide")) {
					n *= 2;
					desligar(p, "t_revide");
				}
				if (ligado(p, "t_carga")) n *= 1.15f;
				if (ligado(p, "t_executor")) n *= 1.2f;
			}
			case "assassino" -> {
				if (ligado(p, "t_rastro")) {
					n *= 1.8f;
					desligar(p, "t_rastro");
					p.removeStatusEffect(StatusEffects.INVISIBILITY);
				}
			}
			case "arcano" -> {
				if (Alvos.habilidade && ligado(p, "t_sobre")) n *= 1.6f;
				if (tem(f, "mente") && Mana.de(p) >= f.manaMax() * 0.8f) n *= 1.2f;
			}
			case "guardiao" -> {
				if (parte(p) < 0.4f && tem(f, "fe")) n *= 1.3f;
			}
			case "sanguinario" -> {
				if (tem(f, "frenesi")) n *= 1 + 0.25f * (1 - parte(p));
				if (Alvos.habilidade && tem(f, "pacto")) n *= 1.25f;
				if (ligado(p, "t_colheita")) n *= 1 + 0.03f * conta(p, "colheita");
			}
			case "arqueira" -> {
				if (flecha && tem(f, "carregado")) {
					if (!ligado(p, "t_tiro")) n *= 1.8f;
					ligar(p, "t_tiro", 3);
				}
				if (tem(f, "marca") && (Arqueira.marcado(p, alvo) || alvo.hasStatusEffect(StatusEffects.SLOWNESS))) n *= 1.15f;
				if (flecha && ligado(p, "t_matilha")) n *= 1.25f;
			}
			case "lutador" -> {
				if (!Alvos.habilidade && ligado(p, "t_fluxo")) n *= 1.5f;
			}
			default -> {}
		}
		return n;
	}

	/** Depois de o golpe estar decidido; "n" já traz tudo e "tipo" diz se foi crítico. */
	public static void acertou(PlayerEntity p, LivingEntity e, DamageSource fonte, float n) {
		Ficha f = Niveis.de(p);
		if (encadeando || gastos(f) == 0 || !(p.getWorld() instanceof ServerWorld m) || e.timeUntilRegen > 10) return;
		boolean magia = Alvos.habilidade, critico = Numeros.tipo == Numeros.CRITICO, flecha = fonte.getSource() instanceof PersistentProjectileEntity;
		double d = Classes.dano(f);
		switch (f.classe) {
			case "guerreiro" -> {
				if (!magia && tem(f, "devastar") && cada(p, "devastar", 8)) Agenda.depois(1, () -> {
					onda(m, FOGO, e.getPos(), 4.5);
					som(m, "entity.generic.explode", e.getPos(), 1.3, 0.8);
					for (LivingEntity q : perto(m, e.getPos(), 4.5)) seco(p, q, d);
				});
			}
			case "assassino" -> {
				if (critico && tem(f, "toxina")) efeito(e, StatusEffects.POISON, 5, 1);
				if (critico && tem(f, "milcortes")) adiantar(p, 10);
				if (!magia && tem(f, "gemeos") && p.getRandom().nextFloat() < 0.15f) Agenda.depois(4, () -> {
					if (!vale(e)) return;
					Habilidades.corte(m, SOMBRA, peito(e), 0.8, 2);
					seco(p, e, n * 0.6);
				});
			}
			case "arcano" -> {
				if (magia && tem(f, "centelha")) for (LivingEntity q : perto(m, e.getPos(), 6)) if (q != e) {
					Agenda.depois(2, () -> {
						if (!vale(q)) return;
						risco(m, RAIO, peito(e), peito(q), 0.8);
						seco(p, q, n * 0.4);
					});
					break;
				}
			}
			case "guardiao" -> {
				if (!magia && tem(f, "julgamento") && cada(p, "julgamento", 6)) for (PlayerEntity q : aliados(p, 8)) {
					q.heal(q.getMaxHealth() * 0.06f);
					faisca(m, LUZ, q.getPos().add(0, 2.1, 0));
				}
			}
			case "sanguinario" -> {
				if (!magia && tem(f, "hemorragia") && !ligado(p, "t_hem" + e.getId())) {
					ligar(p, "t_hem" + e.getId(), 3);
					Agenda.repetir(3, 18, i -> {
						if (!vale(e) || !vale(p)) return;
						faisca(m, SANGUE, peito(e));
						seco(p, e, n * 0.15);
					});
				}
			}
			case "invocador" -> {
				if (!magia && tem(f, "chuva") && cada(p, "chuva", 8)) for (int i = 0; i < 3; i++) Agenda.depois(2 + i * 4, () -> {
					if (vale(e) && vale(p)) Habilidades.lamina(p, m, e, d * 0.7, peito(e).add(0, 6, 0));
				});
			}
			case "arqueira" -> {
				if (flecha && tem(f, "explosiva") && cada(p, "explosiva", 5)) Agenda.depois(1, () -> {
					explosao(m, peito(e));
					for (LivingEntity q : perto(m, e.getPos(), 4)) seco(p, q, d);
				});
			}
			case "lutador" -> {
				if (!magia && tem(f, "impacto") && cada(p, "impacto", 6)) Agenda.depois(1, () -> {
					onda(m, RAIO, e.getPos(), 4.5);
					som(m, "item.mace.smash_ground", e.getPos(), 1, 1);
					for (LivingEntity q : perto(m, e.getPos(), 4.5)) seco(p, q, d * 0.9);
				});
				if (!magia && tem(f, "ritmo") && cada(p, "ritmo", 5)) adiantar(p, 20);
			}
			default -> {}
		}
	}

	/** Dano que não chama os talentos de novo. */
	private static void seco(PlayerEntity p, LivingEntity e, double n) {
		if (!vale(e) || !vale(p)) return;
		boolean antes = encadeando;
		encadeando = true;
		try {
			e.timeUntilRegen = 0;
			ferir(p, e, n);
		} finally {
			encadeando = antes;
		}
	}

	/** Cura que passa da vida cheia. */
	static void sobrou(PlayerEntity p, Ficha f) {
		if (p.getHealth() >= p.getMaxHealth() && tem(f, "negro") && !p.hasStatusEffect(StatusEffects.ABSORPTION)) efeito(p, StatusEffects.ABSORPTION, 10, 1);
	}

	static float danoRecebido(PlayerEntity p, Ficha f, DamageSource fonte, float n) {
		for (PlayerEntity q : aliados(p, 8)) if ((q.isBlocking() || q.isSneaking()) && tem(Niveis.de(q), "baluarte")) {
			n *= 0.85f;
			break;
		}
		if (gastos(f) == 0) return n;
		if (parte(p) < 0.5f && tem(f, "ferro")) n *= 0.8f;
		if (tem(f, "corpo_aco")) n *= 1 - 0.05f * Math.min(4, monstros(p, 5).size());
		if (tem(f, "elo") && (!Monarcas.tropa(p).isEmpty() || Companheiros.fora(p) != null)) n *= 0.88f;
		if (tem(f, "inquebravel")) n = Math.min(n, p.getMaxHealth() * 0.35f);
		return n;
	}

	static void aoSerFerido(PlayerEntity p, LivingEntity a, float base) {
		Ficha f = Niveis.de(p);
		if (gastos(f) == 0 || !(p.getWorld() instanceof ServerWorld m)) return;
		double d = Classes.dano(f);
		if (base >= p.getMaxHealth() * 0.12f && tem(f, "revide")) {
			ligar(p, "t_revide", 5);
			faisca(m, FOGO, p.getPos().add(0, 2.2, 0));
		}
		if (tem(f, "vingadora") && p.getRandom().nextFloat() < 0.25f) Agenda.depois(1, () -> {
			if (!vale(p)) return;
			onda(m, LUZ, p.getPos(), 4.5);
			for (LivingEntity q : perto(p, 4.5)) seco(p, q, d * 0.8);
		});
		if (parte(p) < 0.3f && tem(f, "nova") && !ligado(p, "t_nova")) {
			ligar(p, "t_nova", 60);
			p.heal(p.getMaxHealth() * 0.2f);
			onda(m, GELO, p.getPos(), 7);
			som(m, "block.glass.break", p.getPos(), 0.7, 1.5);
			for (LivingEntity q : perto(p, 7)) {
				empurrarDe(q, p.getPos(), 1.6, 0.5);
				efeito(q, StatusEffects.SLOWNESS, 4, 3);
			}
			avisar(p, "tl_nova");
		}
		if (parte(p) < 0.4f && tem(f, "chamado") && !ligado(p, "t_chamado")) {
			ligar(p, "t_chamado", 45);
			Monarcas.erguer(p, m, 2, null);
			avisar(p, "tl_chamado");
		}
	}

	/** Renascido: false impede a morte. */
	static boolean podeMorrer(PlayerEntity p, DamageSource fonte) {
		Ficha f = Niveis.de(p);
		if (tem(f, "nao_cai") && !ligado(p, "t_naocai") && !fonte.isIn(DamageTypeTags.BYPASSES_INVULNERABILITY) && p.getWorld() instanceof ServerWorld w) {
			ligar(p, "t_naocai", 120);
			ligar(p, "intocavel", 2.5);
			p.setHealth(Math.max(1, p.getMaxHealth() * 0.1f));
			onda(w, RAIO, p.getPos(), 6);
			som(w, "item.totem.use", p.getPos(), 1.3, 1);
			avisar(p, "tl_naocai");
			return false;
		}
		if (!tem(f, "renascido") || ligado(p, "t_renascido") || fonte.isIn(DamageTypeTags.BYPASSES_INVULNERABILITY) || !(p.getWorld() instanceof ServerWorld m)) return true;
		ligar(p, "t_renascido", 180);
		p.setHealth(p.getMaxHealth() * 0.35f);
		onda(m, SANGUE, p.getPos(), 7);
		som(m, "entity.wither.hurt", p.getPos(), 0.7, 1.2);
		double d = Classes.dano(f);
		for (LivingEntity q : perto(p, 7)) seco(p, q, d * 1.5);
		avisar(p, "tl_renascido");
		return false;
	}

	static void aoDerrotar(PlayerEntity p, Ficha f, LivingEntity morto, ServerWorld m) {
		if (gastos(f) == 0) return;
		if (tem(f, "executor")) {
			adiantar(p, 100);
			ligar(p, "t_executor", 6);
		}
		Vec3d q = morto.getPos();
		if (tem(f, "praga") && morto.hasStatusEffect(StatusEffects.POISON)) Agenda.depois(3, () -> {
			onda(m, VENENO, q, 4);
			for (LivingEntity e : perto(m, q, 4)) {
				seco(p, e, Classes.dano(f) * 0.8);
				efeito(e, StatusEffects.POISON, 5, 1);
			}
		});
		if (tem(f, "colheita")) {
			int n = ligado(p, "t_colheita") ? conta(p, "colheita") : 0;
			conta(p, "colheita");
			CONTAS.get(p.getUuid()).put("colheita", Math.min(10, n + 1));
			ligar(p, "t_colheita", 12);
			p.heal(p.getMaxHealth() * 0.06f);
		}
		if (tem(f, "exercito") && p.getRandom().nextFloat() < 0.2f) Agenda.depois(10, () -> {
			if (aqui(p, m)) Monarcas.erguer(p, m, 1, q.add(0, 0.2, 0));
		});
		if (tem(f, "matilha")) {
			ligar(p, "t_matilha", 6);
			efeito(p, StatusEffects.SPEED, 6, 1);
		}
	}

	// ---------- habilidades ----------
	/** Antes de soltar: a quarta seguida do Arcano sai de graça e mais forte. */
	static boolean deGraca(PlayerEntity p, Ficha f) {
		return tem(f, "sobrecarga") && conta(p, "sobrecarga") == 3;
	}

	static void preparar(PlayerEntity p, Ficha f) {
		if (deGraca(p, f)) ligar(p, "t_sobre", 2);
	}

	/** Depois de soltar. Devolve por quanto a recarga se multiplica. */
	static double usou(PlayerEntity p, Ficha f) {
		if (gastos(f) == 0) return 1;
		if (tem(f, "carga")) {
			ligar(p, "t_carga", 4);
			efeito(p, StatusEffects.SPEED, 4, 1);
		}
		if (tem(f, "fluxo")) ligar(p, "t_fluxo", 3);
		if (tem(f, "sobrecarga")) cada(p, "sobrecarga", 4);
		if (tem(f, "pacto")) p.setHealth(Math.max(1, p.getHealth() - p.getMaxHealth() * 0.03f));
		if (tem(f, "eco") && p.getRandom().nextFloat() < 0.2f) {
			avisar(p, "tl_eco");
			return 0.4;
		}
		return 1;
	}

	/** Esquiva perfeita. */
	public static void esquivou(PlayerEntity p) {
		Ficha f = Niveis.de(p);
		if (gastos(f) == 0 || !(p.getWorld() instanceof ServerWorld m)) return;
		if (tem(f, "rastro")) {
			ligar(p, "t_rastro", 3);
			efeito(p, StatusEffects.INVISIBILITY, 2, 0);
		}
		if (tem(f, "falcao")) Arqueira.rajada(p, m, Classes.dano(f));
	}

	/** Uma vez por segundo. */
	static void cuidar(PlayerEntity p, Ficha f, ServerWorld m, long tick) {
		if (gastos(f) == 0 || p.isSpectator()) return;
		if (tick % 200 == 0 && tem(f, "manto") && Mana.de(p) >= f.manaMax() * 0.9f) efeito(p, StatusEffects.ABSORPTION, 11, 1);
		if (tem(f, "comunhao")) for (PlayerEntity q : aliados(p, 10)) if (q.getHealth() < q.getMaxHealth()) q.heal(q.getMaxHealth() * 0.012f);
	}
}
