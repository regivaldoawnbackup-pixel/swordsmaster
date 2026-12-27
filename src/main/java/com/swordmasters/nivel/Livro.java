package com.swordmasters.nivel;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.swordmasters.Dados;
import com.swordmasters.Titulo;
import com.swordmasters.Agenda;
import com.swordmasters.Util;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.LoreComponent;
import net.minecraft.component.type.WrittenBookContentComponent;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.MutableText;
import net.minecraft.text.RawFilteredPair;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Unit;

import java.util.ArrayList;
import java.util.List;

/** O guia em um livro do jogo. Cada jogador ganha um, uma única vez, na primeira entrada no mundo. */
public final class Livro {
	private static List<RawFilteredPair<Text>> paginas;

	private Livro() {}

	private static MutableText tr(String k) {
		return Text.translatable("swordmasters." + k);
	}

	/** Uma página: o texto e, quando houver, linhas que levam a outra página ou mostram uma tecla. */
	private static Text pagina(JsonObject o) {
		MutableText t = Text.empty().append(tr(o.get("texto").getAsString()));
		if (o.has("vai")) for (JsonElement e : o.getAsJsonArray("vai")) {
			JsonArray a = e.getAsJsonArray();
			String n = a.get(1).getAsString();
			t.append("\n").append(Text.literal("» ").formatted(Formatting.GOLD)).append(tr(a.get(0).getAsString()).styled(s -> s.withColor(0x5A2D82).withClickEvent(new ClickEvent(ClickEvent.Action.CHANGE_PAGE, n))));
		}
		if (o.has("teclas")) for (JsonElement e : o.getAsJsonArray("teclas")) {
			JsonArray a = e.getAsJsonArray();
			t.append("\n").append(tr(a.get(0).getAsString())).append(": ").append(Text.keybind(a.get(1).getAsString()).formatted(Formatting.DARK_PURPLE, Formatting.BOLD));
		}
		return t;
	}

	public static ItemStack pilha() {
		if (paginas == null) {
			List<RawFilteredPair<Text>> l = new ArrayList<>();
			for (JsonElement e : Dados.json("livro.json").getAsJsonArray("paginas")) l.add(RawFilteredPair.of(pagina(e.getAsJsonObject())));
			paginas = List.copyOf(l);
		}
		ItemStack s = new ItemStack(Items.WRITTEN_BOOK);
		// geração 2: não dá para copiar, cada um tem o seu
		s.set(DataComponentTypes.WRITTEN_BOOK_CONTENT, new WrittenBookContentComponent(RawFilteredPair.of("SwordMasters"), "SwordMasters", 2, paginas, true));
		s.set(DataComponentTypes.HIDE_ADDITIONAL_TOOLTIP, Unit.INSTANCE);
		s.set(DataComponentTypes.ITEM_NAME, tr("livro.nome").formatted(Formatting.GOLD));
		s.set(DataComponentTypes.LORE, new LoreComponent(List.of(tr("livro.diz").styled(x -> x.withColor(Formatting.GRAY).withItalic(false)))));
		return s;
	}

	/** Devolve true se este é o primeiro e único livro do jogador. */
	public static boolean entregar(PlayerEntity p) {
		Ficha f = Niveis.de(p);
		if (f.livro) return false;
		f.livro = true;
		p.getInventory().offerOrDrop(pilha());
		Niveis.salvar(p);
		return true;
	}

	/** Entrou no mundo: ganha o livro e, sem classe ainda, ouve qual tecla apertar. */
	public static void aoEntrar(ServerPlayerEntity p) {
		if (entregar(p)) p.sendMessage(tr("aviso.livro").formatted(Formatting.GOLD), false);
		if (!Niveis.de(p).classe.isEmpty()) return;
		Text tecla = Text.keybind("key.swordmasters.painel").formatted(Formatting.YELLOW, Formatting.BOLD);
		p.sendMessage(Text.translatable("swordmasters.aviso.sem_classe", tecla).formatted(Formatting.AQUA), false);
		Agenda.depois(50, () -> {
			if (Util.vale(p) && Niveis.de(p).classe.isEmpty()) Titulo.mostrar(p, tr("ola.titulo").formatted(Formatting.GOLD), Text.translatable("swordmasters.ola.sub", tecla), 5);
		});
	}
}
