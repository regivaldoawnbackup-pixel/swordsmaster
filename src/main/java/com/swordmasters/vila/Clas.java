package com.swordmasters.vila;

import com.swordmasters.Agenda;
import com.swordmasters.Barra;
import com.swordmasters.mundo.Masmorra;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.Team;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.world.PersistentState;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Clãs em cima dos times do próprio jogo: nome colorido sobre a cabeça e aliados que não se ferem. */
public final class Clas {
	public static final int MAX = 10;
	private static final int CONVITE = 300 * 20;
	private static final float MAIOR_GOLPE = 0.35f;
	private static final String PREFIXO = "sm_";
	public static final List<Formatting> CORES = List.of(Formatting.RED, Formatting.GOLD, Formatting.YELLOW, Formatting.GREEN, Formatting.AQUA, Formatting.BLUE, Formatting.LIGHT_PURPLE, Formatting.DARK_PURPLE);

	private record Convite(String de, long ate) {}

	/** Jogador -> clã -> convite. */
	private static final Map<UUID, Map<String, Convite>> CONVITES = new HashMap<>();

	private static final class Lideres extends PersistentState {
		final Map<String, String> quem = new HashMap<>();

		static Lideres ler(NbtCompound n, RegistryWrapper.WrapperLookup r) {
			Lideres l = new Lideres();
			for (String k : n.getKeys()) l.quem.put(k, n.getString(k));
			return l;
		}

		@Override
		public NbtCompound writeNbt(NbtCompound n, RegistryWrapper.WrapperLookup r) {
			quem.forEach(n::putString);
			return n;
		}
	}

	private static final PersistentState.Type<Lideres> TIPO = new PersistentState.Type<>(Lideres::new, Lideres::ler, null);

	private Clas() {}

	private static Lideres lideres(MinecraftServer s) {
		return s.getOverworld().getPersistentStateManager().getOrCreate(TIPO, "swordmasters_clas");
	}

	public static Team de(PlayerEntity p) {
		Team t = p.getScoreboardTeam();
		return t != null && t.getName().startsWith(PREFIXO) ? t : null;
	}

	private static boolean lider(PlayerEntity p, Team t) {
		return t != null && p.getServer() != null && p.getNameForScoreboard().equals(lideres(p.getServer()).quem.get(t.getName()));
	}

	/** Na guerra de clãs, cada golpe tira no máximo 35% da vida. */
	public static float limitar(PlayerEntity alvo, PlayerEntity autor, float dano) {
		if (com.swordmasters.mundo.Duelo.inimigos(alvo, autor)) return com.swordmasters.mundo.Duelo.limitar(alvo, dano);
		Team a = de(alvo), b = de(autor);
		return a == null || b == null || a == b ? dano : Math.min(dano, alvo.getMaxHealth() * MAIOR_GOLPE);
	}

	/** Dentro da masmorra ninguém está em guerra. */
	public static boolean podeFerir(PlayerEntity alvo, PlayerEntity autor) {
		if (alvo == autor) return true;
		if (com.swordmasters.mundo.Duelo.inimigos(alvo, autor)) return true;
		if (alvo.getWorld().getRegistryKey() == Masmorra.MUNDO) return false;
		Team a = de(alvo);
		return a == null || a != de(autor) || a.isFriendlyFireAllowed();
	}

	private static String limpo(String s) {
		s = s.replaceAll("§.", "").replaceAll("[\\p{Cntrl}§\"\\\\]", "").replaceAll("\\s+", " ").trim();
		return s.length() > 16 ? s.substring(0, 16) : s;
	}

	private static void avisar(PlayerEntity p, String k, Object... a) {
		Barra.avisar(p, Text.translatable("swordmasters.cla." + k, a));
	}

	private static List<ServerPlayerEntity> online(MinecraftServer s, Team t) {
		return s.getPlayerManager().getPlayerList().stream().filter(p -> de(p) == t).toList();
	}

	private static void vestir(Team t, Formatting cor) {
		t.setColor(cor);
		t.setPrefix(Text.literal("[" + t.getDisplayName().getString() + "] ").formatted(cor));
	}

	/** Pedido do painel, já no servidor. */
	public static void agir(PlayerEntity p, String acao, String texto) {
		MinecraftServer s = p.getServer();
		if (s == null) return;
		Scoreboard b = s.getScoreboard();
		Team t = de(p);
		boolean manda = lider(p, t);
		switch (acao) {
			case "criar" -> {
				String nome = limpo(texto);
				if (t != null) return;
				if (nome.length() < 3) {
					avisar(p, "curto");
					return;
				}
				if (b.getTeams().stream().anyMatch(x -> x.getName().startsWith(PREFIXO) && x.getDisplayName().getString().equalsIgnoreCase(nome))) {
					avisar(p, "existe");
					return;
				}
				String id = PREFIXO + Long.toString(System.nanoTime() & 0xFFFFFFFL, 36);
				Team n = b.addTeam(id);
				n.setDisplayName(Text.literal(nome));
				n.setFriendlyFireAllowed(false);
				n.setShowFriendlyInvisibles(true);
				long usados = b.getTeams().stream().filter(x -> x.getName().startsWith(PREFIXO)).count();
				vestir(n, CORES.get((int) (usados - 1) % CORES.size()));
				b.addScoreHolderToTeam(p.getNameForScoreboard(), n);
				lideres(s).quem.put(id, p.getNameForScoreboard());
				CONVITES.remove(p.getUuid());
				avisar(p, "criou", nome);
			}
			case "convidar" -> {
				ServerPlayerEntity q = s.getPlayerManager().getPlayer(texto);
				if (t == null || q == null || de(q) != null || t.getPlayerList().size() >= MAX) return;
				CONVITES.computeIfAbsent(q.getUuid(), k -> new HashMap<>()).put(t.getName(), new Convite(p.getNameForScoreboard(), Agenda.agora() + CONVITE));
				q.sendMessage(Text.translatable("swordmasters.cla.convite", p.getName(), t.getDisplayName(), Text.keybind("key.swordmasters.painel")).formatted(Formatting.GREEN), false);
				avisar(p, "convidou", q.getName());
				com.swordmasters.rede.Rede.enviarFicha(q, com.swordmasters.nivel.Niveis.de(q));
			}
			case "entrar" -> {
				Team n = b.getTeam(texto);
				Convite c = CONVITES.getOrDefault(p.getUuid(), Map.of()).get(texto);
				if (t != null || n == null || c == null || c.ate < Agenda.agora() || n.getPlayerList().size() >= MAX) {
					avisar(p, "acabou");
					break;
				}
				b.addScoreHolderToTeam(p.getNameForScoreboard(), n);
				CONVITES.remove(p.getUuid());
				for (ServerPlayerEntity q : online(s, n)) q.sendMessage(Text.translatable("swordmasters.cla.entrou", p.getName()).formatted(Formatting.GREEN), false);
			}
			case "sair" -> tirar(s, t, p.getNameForScoreboard());
			case "expulsar" -> {
				if (manda && !texto.equals(p.getNameForScoreboard()) && t.getPlayerList().contains(texto)) tirar(s, t, texto);
			}
			case "lider" -> {
				if (!manda || !t.getPlayerList().contains(texto)) return;
				lideres(s).quem.put(t.getName(), texto);
			}
			case "cor" -> {
				if (manda) vestir(t, CORES.get((CORES.indexOf(t.getColor()) + 1) % CORES.size()));
			}
			case "fogo" -> {
				if (manda) t.setFriendlyFireAllowed(!t.isFriendlyFireAllowed());
			}
			default -> {
				return;
			}
		}
		lideres(s).markDirty();
		s.getPlayerManager().getPlayerList().forEach(q -> com.swordmasters.rede.Rede.enviarFicha(q, com.swordmasters.nivel.Niveis.de(q)));
	}

	/** Se era o líder, o próximo assume; sem ninguém, o clã acaba. */
	private static void tirar(MinecraftServer s, Team t, String quem) {
		if (t == null) return;
		s.getScoreboard().removeScoreHolderFromTeam(quem, t);
		Map<String, String> l = lideres(s).quem;
		if (t.getPlayerList().isEmpty()) {
			l.remove(t.getName());
			s.getScoreboard().removeTeam(t);
		} else if (quem.equals(l.get(t.getName()))) l.put(t.getName(), t.getPlayerList().iterator().next());
	}

	private static NbtList lista(List<String> l) {
		NbtList n = new NbtList();
		l.forEach(x -> n.add(NbtString.of(x)));
		return n;
	}

	/** O que o painel mostra. */
	public static NbtCompound resumo(PlayerEntity p) {
		NbtCompound n = new NbtCompound();
		MinecraftServer s = p.getServer();
		if (s == null) return n;
		Team t = de(p);
		List<String> livres = new ArrayList<>(), convites = new ArrayList<>(), aqui = new ArrayList<>();
		if (t != null) {
			n.putString("nome", t.getDisplayName().getString());
			n.putInt("cor", t.getColor().getColorValue() == null ? 0xFFFFFF : t.getColor().getColorValue());
			n.putString("lider", lideres(s).quem.getOrDefault(t.getName(), ""));
			n.putBoolean("fogo", t.isFriendlyFireAllowed());
			n.put("membros", lista(new ArrayList<>(t.getPlayerList())));
			online(s, t).forEach(q -> aqui.add(q.getNameForScoreboard()));
			for (ServerPlayerEntity q : s.getPlayerManager().getPlayerList()) if (de(q) == null) livres.add(q.getNameForScoreboard());
		} else CONVITES.getOrDefault(p.getUuid(), Map.of()).forEach((k, c) -> {
			Team x = s.getScoreboard().getTeam(k);
			if (x != null && c.ate > Agenda.agora()) convites.add(k + "\t" + x.getDisplayName().getString() + "\t" + c.de);
		});
		n.put("online", lista(aqui));
		n.put("livres", lista(livres));
		n.put("convites", lista(convites));
		return n;
	}

	public static List<String> lista(NbtCompound n, String k) {
		return n.getList(k, NbtElement.STRING_TYPE).stream().map(NbtElement::asString).toList();
	}

	public static void limpar() {
		CONVITES.clear();
	}
}
