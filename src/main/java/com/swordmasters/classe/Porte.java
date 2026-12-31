package com.swordmasters.classe;

import com.swordmasters.Elemento;
import com.swordmasters.EspadaItem;
import com.swordmasters.Util;
import com.swordmasters.equipamento.ArmaduraItem;
import com.swordmasters.lendario.TrindadeItem;
import com.swordmasters.nivel.Ficha;
import com.swordmasters.nivel.Niveis;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.TypedActionResult;

import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * Quem pode usar cada arma. Só valem as armas das duas classes do jogador: fora delas a arma não bate, não solta poder e não defende.
 * Quem ainda não escolheu classe experimenta tudo. Armaduras elementais, ferramentas, artefatos e armas do jogo comum são de todos.
 */
public final class Porte {
	/** Cada família de arma e as classes que sabem usá-la. */
	public static final Map<String, List<String>> FAMILIAS = Map.of(
			"espada", List.of("guerreiro", "guardiao", "invocador"),
			"katana", List.of("guerreiro", "assassino", "sanguinario", "especialista"),
			"haste", List.of("guardiao", "sanguinario", "arcano", "arqueira"),
			"adaga", List.of("assassino", "sanguinario", "arqueira", "especialista"),
			"martelo", List.of("guerreiro", "guardiao"),
			"machado", List.of("guerreiro", "guardiao", "sanguinario"),
			"cajado", List.of("arcano", "invocador", "conjurador"),
			"arco", List.of("arqueira", "especialista"),
			"luva", List.of("lutador"),
			"escudo", List.of("guerreiro", "guardiao"));
	/** No jogo do próprio jogador, a ficha vem da tela; no servidor, dos dados dele. */
	public static Function<PlayerEntity, Ficha> noCliente = p -> null;

	private Porte() {}

	/** A família da arma, ou vazio se ela não tem uma. */
	private static String familia(Item i) {
		if (i instanceof TrindadeItem) return "";
		if (i instanceof EspadaItem e) return switch (e.tipo) {
			case FOGO, RAIO, AGUA, VENTO, SANGUE -> "katana";
			case VAZIO, WITHER, ASTRAL -> "haste";
			case SUPREMO -> "";
			default -> "espada";
		};
		if (i instanceof ArmaItem a) return a.martelo ? "martelo" : a.luva ? "luva" : "adaga";
		if (i instanceof ArcoItem) return "arco";
		if (i instanceof EscudoItem) return "escudo";
		if (i instanceof MagicoItem x && x.tipo == MagicoItem.Tipo.CAJADO) return "cajado";
		if (i instanceof ReliquiaItem r && r.fase > 0) return "machado";
		if (i instanceof ReliquiaItem r) return switch (r.nome()) {
			case "presa_hidra" -> "adaga";
			case "punho_tita", "quebra_eras" -> "martelo";
			case "foice_estelar" -> "haste";
			case "punhos_mestre", "manoplas_primordiais" -> "luva";
			default -> "espada";
		};
		return "";
	}

	/** As classes que usam este item; lista vazia quer dizer que é de todos. */
	public static List<String> donos(Item i) {
		if (i instanceof MagicoItem x) {
			if (x.tipo == MagicoItem.Tipo.LIVRO) return List.of("arcano", "conjurador");
			if (x.tipo == MagicoItem.Tipo.ARMA) return List.of(Magia.classeDaArma(x.nome));
		}
		if (i instanceof ArmaduraItem a) return a.traje ? List.of(a.grupo) : List.of();
		if (i instanceof ReliquiaItem r && r.nome().equals("punho_tita")) return List.of("guerreiro", "guardiao", "lutador"); // também é um punho
		return FAMILIAS.getOrDefault(familia(i), List.of());
	}

	public static boolean pode(Ficha f, Item i) {
		if (f == null || f.classe.isEmpty()) return true;
		List<String> d = donos(i);
		return d.isEmpty() || d.contains(f.classe) || d.contains(f.segunda);
	}

	/** A classe do jogador sabe usar esta família de arma? */
	public static boolean sabe(Ficha f, String familia) {
		return f.classe.isEmpty() || FAMILIAS.get(familia).contains(f.classe) || FAMILIAS.get(familia).contains(f.segunda);
	}

	public static boolean pode(PlayerEntity p, ItemStack s) {
		return s.isEmpty() || pode(p.getWorld().isClient ? noCliente.apply(p) : Niveis.de(p), s.getItem());
	}

	public static MutableText nomes(Item i) {
		MutableText t = Text.empty();
		List<String> d = donos(i);
		for (int k = 0; k < d.size(); k++) t.append(k == 0 ? "" : ", ").append(Classes.nome(d.get(k)));
		return t;
	}

	// ---------- arcos ----------
	private static Ficha ficha(net.minecraft.entity.LivingEntity e) {
		return e instanceof PlayerEntity p ? p.getWorld().isClient ? noCliente.apply(p) : Niveis.de(p) : null;
	}

	/** Por quanto a Velocidade de Ataque apressa a corda do arco. */
	public static float pressa(net.minecraft.entity.LivingEntity e) {
		Ficha f = ficha(e);
		return f == null ? 1 : 1 + f.rende(com.swordmasters.nivel.Hab.VELOCIDADE) / 100;
	}

	/** Os ticks que a corda parece ter sido puxada. */
	public static int puxar(net.minecraft.entity.LivingEntity e, int ticks) {
		return Math.round(ticks * pressa(e));
	}

	/** O quanto a flecha sai mais rápida: só para quem é da linha do Especialista. */
	public static float solta(net.minecraft.entity.LivingEntity e) {
		Ficha f = ficha(e);
		return f == null || !Caminhos.base(f.classe).equals("especialista") ? 1 : 1 + Math.min(0.5f, f.rende(com.swordmasters.nivel.Hab.VELOCIDADE) / 300);
	}

	/** Diz por que não funcionou; no cliente, só na tela de quem tentou. */
	public static void avisar(PlayerEntity p, ItemStack s) {
		if (p.getWorld().isClient) p.sendMessage(Text.translatable("swordmasters.aviso.nao_e_sua", nomes(s.getItem())), true);
		else Util.avisar(p, "nao_e_sua", nomes(s.getItem()));
	}

	/** Vem antes dos efeitos de golpe, para a arma errada não soltar nada. */
	public static void registrar() {
		AttackEntityCallback.EVENT.register((p, m, h, e, r) -> {
			if (p.isSpectator() || pode(p, p.getStackInHand(h))) return ActionResult.PASS;
			avisar(p, p.getStackInHand(h));
			return ActionResult.FAIL;
		});
		UseItemCallback.EVENT.register((p, m, h) -> {
			ItemStack s = p.getStackInHand(h);
			if (p.isSpectator() || pode(p, s)) return TypedActionResult.pass(s);
			avisar(p, s);
			return TypedActionResult.fail(s);
		});
	}

	/** Traje de outra classe volta para a mochila. */
	public static void conferirTraje(PlayerEntity p) {
		for (EquipmentSlot l : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
			ItemStack s = p.getEquippedStack(l);
			if (pode(p, s)) continue;
			p.equipStack(l, ItemStack.EMPTY);
			avisar(p, s);
			p.getInventory().offerOrDrop(s);
		}
	}
}
