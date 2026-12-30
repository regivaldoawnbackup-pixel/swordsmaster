package com.swordmasters.raridade;

import com.swordmasters.Elemento;
import com.swordmasters.SwordMasters;
import com.swordmasters.classe.EscudoItem;
import com.swordmasters.classe.Maestria;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.AxeItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.MaceItem;
import net.minecraft.item.RangedWeaponItem;
import net.minecraft.item.ShieldItem;
import net.minecraft.item.SwordItem;
import net.minecraft.item.TridentItem;
import net.minecraft.registry.Registries;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Pedras dentro de armas e armaduras. Ficam gravadas na própria peça e seguem com ela quando evolui. */
public final class Infusao {
	public record Pedra(Elemento elemento, int r) {
		public Item item() {
			return Raridade.runa(elemento.id(), r);
		}
	}

	/** Quantas barras cada infusão gasta. */
	public static final int BARRAS = 3;
	private static final String CHAVE = "swordmasters_infusao";

	private Infusao() {}

	/** A gema bruta de um elemento, que ainda precisa ser entalhada; nulo se não é uma. */
	public static Elemento gema(ItemStack s) {
		var id = Registries.ITEM.getId(s.getItem());
		return id.getNamespace().equals(SwordMasters.MOD_ID) && id.getPath().startsWith("gema_") && List.of(Raridade.PEDRAS).contains(id.getPath().substring(5)) ? Elemento.de(id.getPath().substring(5)) : null;
	}

	/** A runa que este item é, ou nulo. */
	public static Pedra pedra(ItemStack s) {
		var id = Registries.ITEM.getId(s.getItem());
		if (!id.getNamespace().equals(SwordMasters.MOD_ID)) return null;
		String n = id.getPath();
		if (!n.startsWith("pedra_") || n.length() < 9 || n.charAt(n.length() - 2) != '_') return null;
		return n.equals("pedra_retorno") ? null : new Pedra(Elemento.de(n.substring(6, n.length() - 2)), n.charAt(n.length() - 1) - '0');
	}

	public static boolean armadura(ItemStack s) {
		return s.getItem() instanceof ArmorItem;
	}

	public static boolean serve(ItemStack s) {
		Item i = s.getItem();
		return s.getMaxCount() == 1 && (armadura(s) || Maestria.serve(s) || i instanceof EscudoItem || i instanceof ShieldItem || i instanceof SwordItem || i instanceof AxeItem || i instanceof RangedWeaponItem || i instanceof TridentItem || i instanceof MaceItem);
	}

	/** Peças mais raras aceitam mais pedras: 1, 1, 2, 2, 3, 3 e 4. */
	public static int espacos(ItemStack s) {
		if (!serve(s)) return 0;
		Raridade r = Raridade.de(s);
		if (r != null) return (r.numero() + 1) / 2;
		String n = Registries.ITEM.getId(s.getItem()).getPath();
		return n.startsWith("netherite_") || n.equals("mace") || n.equals("trident") ? 2 : 1;
	}

	public static List<Pedra> de(ItemStack s) {
		NbtComponent n = s.get(DataComponentTypes.CUSTOM_DATA);
		if (n == null || !n.contains(CHAVE)) return List.of();
		List<Pedra> l = new ArrayList<>();
		for (String x : n.copyNbt().getString(CHAVE).split(",")) {
			String[] c = x.split(":");
			if (c.length == 2) l.add(new Pedra(Elemento.de(c[0]), Integer.parseInt(c[1])));
		}
		return l;
	}

	/** Qual pedra sai para esta entrar: a do mesmo elemento ou, sem espaço, a mais fraca. Nulo se cabe sem tirar nenhuma. */
	private static Pedra sai(ItemStack s, Pedra p) {
		List<Pedra> l = de(s);
		for (Pedra x : l) if (x.elemento == p.elemento) return x;
		if (l.size() < espacos(s)) return null;
		return l.stream().min(java.util.Comparator.comparingInt(Pedra::r)).orElse(null);
	}

	/** Vazio quando está tudo certo; senão, o que falta. */
	public static MutableText dica(ItemStack s, ItemStack pedra, ItemStack gema, ItemStack barras) {
		if (!serve(s)) return Text.translatable("swordmasters.mesa.inf.item");
		Pedra p = pedra(pedra);
		if (p == null) return Text.translatable("swordmasters.mesa.inf.pedra");
		Pedra sai = sai(s, p);
		if (sai != null && sai.r >= p.r) return Text.translatable(sai.elemento == p.elemento ? "swordmasters.mesa.inf.igual" : "swordmasters.mesa.inf.cheio");
		if (!gema.isOf(Raridade.joia(p.r))) return Text.translatable("swordmasters.mesa.inf.gema", Raridade.joia(p.r).getName());
		if (!barras.isOf(Raridade.barra(p.r)) || barras.getCount() < BARRAS) return Text.translatable("swordmasters.mesa.inf.barra", BARRAS, Raridade.barra(p.r).getName());
		return Text.empty();
	}

	/** Só avisa: a pedra que vai se perder na troca. */
	public static Pedra troca(ItemStack s, ItemStack pedra) {
		Pedra p = pedra(pedra);
		return p == null ? null : sai(s, p);
	}

	public static ItemStack fazer(ItemStack s, ItemStack pedra, ItemStack gema, ItemStack barras) {
		return dica(s, pedra, gema, barras).getString().isEmpty() ? por(s, pedra(pedra)) : ItemStack.EMPTY;
	}

	public static ItemStack por(ItemStack s, Pedra p) {
		List<Pedra> l = new ArrayList<>(de(s));
		Pedra sai = sai(s, p);
		if (sai == null) l.add(p);
		else l.set(l.indexOf(sai), p);
		ItemStack r = s.copy();
		String t = String.join(",", l.stream().map(x -> x.elemento.id() + ":" + x.r).toList());
		NbtComponent.set(DataComponentTypes.CUSTOM_DATA, r, n -> n.putString(CHAVE, t));
		return r;
	}

	// ---------- bônus ----------
	private static void ja(Map<String, Float> b, Pedra p, String k, float cada) {
		int casas = cada < 0.3f ? 100 : 10; // os números pequenos precisam de mais uma casa para crescer sempre
		b.merge(k, Math.round(cada * Raridade.de(p.r).vezes() * casas) / (float) casas, Float::sum);
	}

	/** O que a pedra dá. Da Ultra Rara em diante, as de arma também agem no golpe. */
	public static Map<String, Float> bonus(Pedra p, boolean armadura) {
		Map<String, Float> b = new LinkedHashMap<>();
		float seg = p.r >= 4 ? p.r - 2 : 0;
		if (armadura) switch (p.elemento) {
			case FOGO -> {
				ja(b, p, "espinhos", 2);
				if (p.r >= 6) b.put("semfogo", 1f);
			}
			case GELO -> ja(b, p, "projetil", 2.5f);
			case RAIO -> ja(b, p, "critico", 0.6f);
			case AGUA -> ja(b, p, "mana", 6);
			case VENTO -> {
				ja(b, p, "desvio", 0.4f);
				ja(b, p, "queda", 5);
			}
			case TERRA -> ja(b, p, "defesa", 1);
			case VENENO -> {
				ja(b, p, "espinhos", 1.4f);
				if (p.r >= 3) b.put("semveneno", 1f);
			}
			case SANGUE -> ja(b, p, "vida", 0.5f);
			case LUZ -> ja(b, p, "regen", 0.1f);
			case SOMBRA -> ja(b, p, "desvio", 0.6f);
			case ASTRAL -> ja(b, p, "magia", 1);
			case VAZIO -> ja(b, p, "recarga", 0.6f);
			default -> ja(b, p, "dano", 0.8f);
		}
		else switch (p.elemento) {
			case FOGO -> {
				ja(b, p, "dano", 2);
				if (seg > 0) b.put("fogo", seg);
			}
			case GELO -> {
				ja(b, p, "danoChefe", 2.5f);
				if (seg > 0) b.put("lento", seg);
			}
			case RAIO -> ja(b, p, "critico", 1.2f);
			case AGUA -> ja(b, p, "mana", 8);
			case VENTO -> ja(b, p, "recarga", 1);
			case TERRA -> ja(b, p, "defesa", 0.8f);
			case VENENO -> {
				ja(b, p, "dano", 1.4f);
				if (seg > 0) b.put("veneno", seg);
			}
			case SANGUE -> ja(b, p, "roubo", 0.15f);
			case LUZ -> ja(b, p, "danoMorto", 4);
			case SOMBRA -> ja(b, p, "danoNoite", 2.5f);
			case ASTRAL -> ja(b, p, "magia", 1.6f);
			case VAZIO -> ja(b, p, "custo", 1);
			default -> {
				ja(b, p, "dano", 1);
				ja(b, p, "critico", 0.6f);
				if (seg > 0) b.put("wither", seg);
			}
		}
		return b;
	}

	private static String numero(float v) {
		return new java.math.BigDecimal(String.format(Locale.ROOT, "%.2f", v)).stripTrailingZeros().toPlainString();
	}

	/** Os bônus escritos por extenso, separados por ponto e vírgula. */
	public static MutableText texto(Pedra p, boolean armadura) {
		MutableText t = Text.empty();
		boolean[] tem = {false};
		bonus(p, armadura).forEach((k, v) -> {
			if (tem[0]) t.append("; ");
			tem[0] = true;
			t.append(Text.translatable("swordmasters.inf.b." + k, numero(v)));
		});
		return t;
	}

	/** Soma o que está na mão e no corpo. A segunda mão vale metade. */
	public static void contar(PlayerEntity p, Map<String, Float> soma) {
		ItemStack a = p.getMainHandStack(), b = p.getOffHandStack();
		if (!armadura(a)) for (Pedra x : de(a)) bonus(x, false).forEach((k, v) -> soma.merge(k, v, Float::sum));
		if (!armadura(b)) for (Pedra x : de(b)) bonus(x, false).forEach((k, v) -> soma.merge(k, v / 2, Float::sum));
		for (ItemStack s : p.getArmorItems()) for (Pedra x : de(s)) bonus(x, true).forEach((k, v) -> soma.merge(k, v, Float::sum));
	}
}
