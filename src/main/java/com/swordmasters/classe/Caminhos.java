package com.swordmasters.classe;

import com.swordmasters.SwordMasters;
import com.swordmasters.Util;
import com.swordmasters.nivel.Ficha;
import com.swordmasters.nivel.Hab;
import com.swordmasters.nivel.Niveis;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Formatting;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static com.swordmasters.nivel.Hab.*;

/** As quatro classes base, as duas especializações de cada uma (o Guerreiro e o Lutador também podem seguir como estão) e os atributos que cada classe pode melhorar. */
public final class Caminhos {
	public static final List<String> BASES = List.of("guerreiro", "lutador", "especialista", "conjurador");
	private static final Map<String, List<String>> RAMOS = Map.of("guerreiro", List.of("guardiao", "sanguinario"), "especialista", List.of("assassino", "arqueira"), "conjurador", List.of("arcano", "invocador"));
	/** Nível da prova, e quantas habilidades da base seguem com o jogador. */
	public static final int NIVEL = 10, HERANCA = 2;
	public static final String ESPELHO = "espelho_almas";
	/** Todos podem estes cinco; os outros mudam com a classe. */
	private static final List<Hab> COMUNS = List.of(FORCA, VIDA, MANA, RECARGA, CACADOR);
	/** O primeiro é o atributo principal; os dois seguintes completam o foco. */
	private static final Map<String, List<Hab>> FOCO = Map.of("guerreiro", List.of(FORCA, VELOCIDADE, FURIA), "guardiao", List.of(VIDA, DEFESA, ESPINHOS), "sanguinario", List.of(FORCA, ROUBO, FURIA), "lutador", List.of(FORCA, VELOCIDADE, AGIL),
			"especialista", List.of(FORCA, CRITICO, AGIL), "assassino", List.of(FORCA, CRITICO, SOMBRA), "arqueira", List.of(FORCA, VELOCIDADE, FLECHA),
			"conjurador", List.of(Hab.MANA, MAGIA, REGEN), "arcano", List.of(Hab.MANA, MAGIA, ECONOMIA), "invocador", List.of(Hab.MANA, COMANDO, REGEN));
	private static final Map<String, List<Hab>> OUTROS = Map.of("guerreiro", List.of(CRITICO, EXECUCAO, DEFESA, AGIL), "guardiao", List.of(VELOCIDADE, CURA, REGEN, AGIL), "sanguinario", List.of(CRITICO, VELOCIDADE, DEFESA, AGIL), "lutador", List.of(CRITICO, EXECUCAO, DEFESA, FURIA),
			"especialista", List.of(VELOCIDADE, EXECUCAO, REGEN), "assassino", List.of(VELOCIDADE, EXECUCAO, AGIL, REGEN), "arqueira", List.of(CRITICO, EXECUCAO, AGIL, REGEN),
			"conjurador", List.of(ECONOMIA, DEFESA, AGIL), "arcano", List.of(REGEN, CRITICO, DEFESA, AGIL), "invocador", List.of(MAGIA, ECONOMIA, DEFESA, AGIL));

	private Caminhos() {}

	// ---------- Quem é o quê ----------
	public static boolean ehBase(String c) {
		return BASES.contains(c);
	}

	/** A classe base de que esta veio; a própria, se já é base, e vazio para quem não tem. */
	public static String base(String c) {
		if (ehBase(c)) return c;
		for (var e : RAMOS.entrySet()) if (e.getValue().contains(c)) return e.getKey();
		return "";
	}

	public static List<String> ramos(String base) {
		return RAMOS.getOrDefault(base, List.of());
	}

	/** A outra especialização da mesma base. */
	public static String irma(String c) {
		for (String x : ramos(base(c))) if (!ehBase(c) && !x.equals(c)) return x;
		return "";
	}

	/** Para onde o Espelho das Almas leva: a outra especialização da mesma base, e entre Guerreiro e Lutador, que não têm irmã. */
	public static String troca(String c) {
		return c.equals("guerreiro") ? "lutador" : c.equals("lutador") ? "guerreiro" : irma(c);
	}

	/** Já virou especialização e ainda carrega parte da base. */
	public static boolean herda(Ficha f, String g) {
		return ehBase(g) && !ehBase(f.classe) && base(f.classe).equals(g);
	}

	public static boolean pode(Ficha f) {
		return ehBase(f.classe) && f.nivel >= NIVEL && !ramos(f.classe).isEmpty();
	}

	// ---------- Atributos ----------
	/** Os atributos que este jogador pode melhorar. A segunda classe abre o foco dela. */
	public static List<Hab> atributos(Ficha f) {
		if (!FOCO.containsKey(f.classe)) return Hab.ANTIGOS;
		List<Hab> l = new ArrayList<>(COMUNS);
		for (Hab h : FOCO.get(f.classe)) if (!l.contains(h)) l.add(h);
		for (Hab h : OUTROS.get(f.classe)) if (!l.contains(h)) l.add(h);
		for (Hab h : FOCO.getOrDefault(f.segunda, List.of())) if (!l.contains(h)) l.add(h);
		return l;
	}

	/** Atributo em que a classe é melhor: cada ponto rende 25% a mais. */
	public static boolean foco(Ficha f, Hab h) {
		return FOCO.getOrDefault(f.classe, List.of()).contains(h);
	}

	public static List<Hab> focos(String classe) {
		return FOCO.getOrDefault(classe, List.of());
	}

	/** Classes de magia: a Mana Máxima também fortalece habilidades e magias. */
	public static boolean mago(Ficha f) {
		return base(f.classe).equals("conjurador");
	}

	// ---------- Evoluir e trocar ----------
	/** Pelo painel: começa a prova da especialização escolhida. */
	public static void provar(PlayerEntity p, int qual) {
		Ficha f = Niveis.de(p);
		List<String> l = ramos(f.classe);
		if (!pode(f) || qual < 0 || qual >= l.size()) return;
		Prova.comecar(p, l.get(qual));
	}

	/** Venceu o Eco. */
	public static void evoluir(PlayerEntity p, String nova) {
		Ficha f = Niveis.de(p);
		if (!ehBase(f.classe) || !ramos(f.classe).contains(nova)) return;
		f.fez.add("evoluiu");
		virar(p, f, nova);
	}

	/** Troca de classe pelo espelho; gasta um Espelho das Almas. */
	public static void trocar(PlayerEntity p) {
		Ficha f = Niveis.de(p);
		String nova = troca(f.classe);
		if (nova.isEmpty()) return;
		Item i = Registries.ITEM.get(SwordMasters.id(ESPELHO));
		if (!p.isCreative() && p.getInventory().count(i) < 1) {
			Util.avisar(p, "sem_espelho");
			return;
		}
		if (!p.isCreative()) p.getInventory().remove(s -> s.isOf(i), 1, p.playerScreenHandler.getCraftingInput());
		virar(p, f, nova);
	}

	private static void virar(PlayerEntity p, Ficha f, String nova) {
		if (f.segunda.equals(nova)) f.segunda = ""; // já provou: escolhe outra na hora
		f.classe = nova;
		f.vocacao = "";
		java.util.Arrays.fill(f.talentos, 0);
		f.ativa[0] = 0;
		f.ajustar();
		Monarcas.titulo(p, Classes.nome(nova), Classes.tr("classe." + nova + ".resumo"), nova);
		if (p.getWorld() instanceof ServerWorld m) {
			com.swordmasters.rede.Simbolos.lancar(p, Classes.cor(nova), "hc_" + nova + "_3", 5);
			Util.onda(m, Classes.cor(nova), p.getPos(), 9);
			Util.som(m, "ui.toast.challenge_complete", p.getPos(), 1, 1);
		}
		Monarcas.presente(p, f, nova);
		com.swordmasters.equipamento.Bonus.contar(p);
		Niveis.aplicarCorpo(p);
		Niveis.salvar(p);
		Vocacao.mostrar(p);
		if (f.nivel >= NIVEL) p.sendMessage(Classes.tr("aviso.evoluiu", Classes.nome(nova)).formatted(Formatting.GOLD), false);
	}

	/** O que a classe base recebe para começar. */
	static void presente(PlayerEntity p, String c) {
		if (!c.equals("especialista")) return;
		p.getInventory().offerOrDrop(new ItemStack(Items.BOW));
		p.getInventory().offerOrDrop(new ItemStack(Items.ARROW, 32));
	}

	/** A cada segundo: avisa quem recebeu pontos de volta porque os atributos mudaram. */
	public static void cuidar(PlayerEntity p) {
		Ficha f = Niveis.de(p);
		if (f.devolvidos <= 0) return;
		p.sendMessage(Classes.tr("aviso.devolvidos", f.devolvidos, net.minecraft.text.Text.keybind("key.swordmasters.painel")).formatted(Formatting.YELLOW), false);
		f.devolvidos = 0;
		Niveis.salvar(p);
	}
}
