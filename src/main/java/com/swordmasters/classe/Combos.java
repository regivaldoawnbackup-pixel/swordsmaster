package com.swordmasters.classe;

import com.swordmasters.Agenda;
import com.swordmasters.Elemento;
import com.swordmasters.Titulo;
import com.swordmasters.nivel.Ficha;
import com.swordmasters.nivel.Niveis;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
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

/** Duas habilidades em sequência, na ordem certa, soltam um golpe a mais. */
public final class Combos {
	/** Quem usa a segunda até 5 segundos depois da primeira. */
	public static final int SEG = 5;
	private static final int ESPERA_UNIAO = 12;

	public record Combo(String grupo, int de, int para, String id) {}

	public static final List<Combo> LISTA = List.of(
			new Combo("guerreiro", 1, 0, "terremoto"), new Combo("guerreiro", 2, 1, "carga"),
			new Combo("assassino", 1, 0, "silencio"), new Combo("assassino", 0, 2, "rastro"),
			new Combo("arcano", 1, 0, "estilhaco"), new Combo("arcano", 4, 2, "tempestade"),
			new Combo("guardiao", 0, 1, "contra"), new Combo("guardiao", 1, 4, "julgamento"),
			new Combo("sanguinario", 0, 4, "hemorragia"), new Combo("sanguinario", 4, 1, "banquete"),
			new Combo("invocador", 0, 1, "tornado"), new Combo("invocador", 1, 4, "fim"),
			new Combo("arqueira", 2, 0, "alvo_perfeito"), new Combo("arqueira", 1, 4, "ventania"),
			new Combo("lutador", 4, 0, "aereo"), new Combo("lutador", 2, 1, "vulcao"));

	private record Ultima(String grupo, int i, long quando) {}

	private static final Map<UUID, Ultima> ULTIMAS = new HashMap<>();

	private Combos() {}

	public static List<Combo> de(String grupo) {
		return LISTA.stream().filter(c -> c.grupo.equals(grupo)).toList();
	}

	/** Chamado depois que a habilidade saiu. Devolve o combo feito, ou null. */
	static String depois(PlayerEntity p, ServerWorld m, Classes.Ativa a, double d) {
		Ultima u = ULTIMAS.put(p.getUuid(), new Ultima(a.grupo(), a.i(), Agenda.agora()));
		String feito = null;
		if (u != null && Agenda.agora() - u.quando <= SEG * 20) {
			for (Combo c : LISTA) if (c.grupo.equals(a.grupo()) && u.grupo.equals(a.grupo()) && c.de == u.i && c.para == a.i()) feito = c.id;
			if (feito == null && !u.grupo.equals(a.grupo()) && !ligado(p, "uniao")) {
				feito = "uniao";
				ligar(p, "uniao", ESPERA_UNIAO);
			}
		}
		if (feito != null) {
			String id = feito;
			ULTIMAS.remove(p.getUuid());
			Elemento outra = Classes.cor(u.grupo);
			Titulo.mostrar(p, Text.literal(" "), Classes.tr("combo", Classes.tr("combo." + id)).formatted(net.minecraft.util.Formatting.GOLD, net.minecraft.util.Formatting.BOLD), 1);
			som(m, "+combo", p.getPos(), 1, 0.9);
			Agenda.depois(14, () -> com.swordmasters.vila.Guerra.como(p, () -> soltar(id, p, m, d, outra, Classes.cor(a.grupo()))));
			return id;
		}
		// começou um combo: conta qual vem agora
		Ficha f = Niveis.de(p);
		for (Combo c : LISTA) if (c.grupo.equals(a.grupo()) && c.de == a.i()) for (Classes.Ativa x : Classes.ativas(f))
			if (x.grupo().equals(c.grupo) && x.i() == c.para && f.nivel >= x.nivel() && falta(p, "r:" + x.chave()) == 0) avisar(p, "combo", a.nome(), x.nome());
		return null;
	}

	private static List<LivingEntity> uma(PlayerEntity p, ServerWorld m, Elemento cor, double raio, double dano, double cima) {
		Vec3d o = p.getPos();
		onda(m, cor, o, raio);
		onda(m, cor, o, raio * 0.6);
		com.swordmasters.rede.Simbolos.mostrar(m, o, cor, "", raio * 0.6);
		List<LivingEntity> l = perto(p, raio);
		for (LivingEntity e : l) {
			e.timeUntilRegen = 0;
			ferir(p, e, dano);
			empurrarDe(e, o, 0.7, cima);
		}
		return l;
	}

	/** Um golpe do céu em cada inimigo; com poucos, repete. */
	private static List<LivingEntity> chuva(PlayerEntity p, ServerWorld m, Elemento cor, int max, double dano) {
		List<LivingEntity> l = primeiros(preferir(perto(p, 14)), max);
		int vezes = l.size() < 4 ? 2 : 1;
		for (int v = 0; v < vezes; v++) for (int i = 0; i < l.size(); i++) {
			LivingEntity e = l.get(i);
			Agenda.depois(1 + v * 12 + i * 2, () -> {
				if (!aqui(p, m) || !vale(e)) return;
				Vec3d q = e.getPos();
				risco(m, cor, q.add(1.5, 8, 1), q, 0.7);
				onda(m, cor, q, 2);
				e.timeUntilRegen = 0;
				ferir(p, e, dano);
			});
		}
		som(m, "entity.firework_rocket.large_blast", p.getPos(), 0.8, 2);
		return l;
	}

	static void soltar(String id, PlayerEntity p, ServerWorld m, double d, Elemento a, Elemento b) {
		if (!aqui(p, m)) return;
		Vec3d o = p.getPos();
		switch (id) {
			case "terremoto" -> {
				som(m, "item.mace.smash_ground_heavy", o, 0.6, 2);
				uma(p, m, TERRA, 9, d * 2, 0.9).forEach(e -> efeito(e, StatusEffects.SLOWNESS, 3, 2));
			}
			case "aereo" -> {
				som(m, "entity.player.attack.crit", o, 0.6, 2);
				Lutador.aereo(p, m, d);
			}
			case "vulcao" -> {
				som(m, "entity.generic.explode", o, 0.5, 2);
				com.swordmasters.Util.explosao(m, o);
				uma(p, m, FOGO, 8, d * 2.4, 1).forEach(e -> queimar(e, 5));
			}
			case "carga" -> chuva(p, m, FOGO, 8, d * 1.4).forEach(e -> queimar(e, 5));
			case "silencio" -> {
				LivingEntity e = alvo(p, 8, -1);
				if (e == null) return;
				for (int i = 0; i < 3; i++) risco(m, SOMBRA, peito(e).add(Math.cos(i * 2.1) * 2, 1.2, Math.sin(i * 2.1) * 2), peito(e).add(-Math.cos(i * 2.1) * 2, -0.6, -Math.sin(i * 2.1) * 2), 0.4);
				som(m, "entity.player.attack.crit", e.getPos(), 0.6, 2);
				e.timeUntilRegen = 0;
				ferir(p, e, d * 4);
			}
			case "rastro" -> {
				chuva(p, m, SOMBRA, 8, d);
				adiantar(p, 80);
			}
			case "estilhaco" -> {
				som(m, "block.glass.break", o, 0.5, 2);
				uma(p, m, GELO, 10, d * 2, 0.2).forEach(e -> efeito(e, StatusEffects.SLOWNESS, 4, 4));
			}
			case "tempestade" -> chuva(p, m, ASTRAL, 10, d * 1.6);
			case "contra" -> {
				som(m, "item.shield.block", o, 0.5, 2);
				uma(p, m, LUZ, 8, d * 1.8, 0.5);
				for (PlayerEntity q : aliados(p, 12)) q.heal(q.getMaxHealth() * 0.2f);
			}
			case "julgamento" -> chuva(p, m, LUZ, 10, d * 1.6).forEach(e -> efeito(e, StatusEffects.WEAKNESS, 6, 1));
			case "hemorragia" -> {
				List<LivingEntity> l = chuva(p, m, SANGUE, 8, d * 1.1);
				l.forEach(e -> efeito(e, StatusEffects.WITHER, 6, 2));
				p.heal(p.getMaxHealth() * Math.min(0.2f, 0.05f * l.size()));
			}
			case "banquete" -> {
				if (!uma(p, m, SANGUE, 8, d * 1.5, 0.3).isEmpty()) p.heal(p.getMaxHealth() * 0.25f);
			}
			case "tornado" -> chuva(p, m, VAZIO, 12, d * 1.3);
			case "fim" -> {
				for (LivingEntity e : perto(p, 13)) empurrarDe(e, o, -1.1, 0.25);
				Agenda.depois(10, () -> {
					if (aqui(p, m)) uma(p, m, VAZIO, 9, d * 2.2, 0.6);
				});
			}
			case "alvo_perfeito" -> Arqueira.combo(true, p, m, d);
			case "ventania" -> Arqueira.combo(false, p, m, d);
			// duas classes juntas: as duas cores numa onda só
			default -> {
				uma(p, m, a, 8, d, 0.3);
				Agenda.depois(6, () -> {
					if (aqui(p, m)) uma(p, m, b, 10, d, 0.5);
				});
				adiantar(p, 40);
			}
		}
	}

	public static void esquecer(UUID id) {
		ULTIMAS.remove(id);
	}
}
