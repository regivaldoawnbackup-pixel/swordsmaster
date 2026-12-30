package com.swordmasters.mundo;

import com.swordmasters.Agenda;
import com.swordmasters.Barra;
import com.swordmasters.Mana;
import com.swordmasters.SwordMasters;
import com.swordmasters.Titulo;
import com.swordmasters.Util;
import com.swordmasters.classe.Classes;
import com.swordmasters.monstro.Campeao;
import com.swordmasters.nivel.Ficha;
import com.swordmasters.nivel.Niveis;
import com.swordmasters.vila.Loja;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.entity.boss.ServerBossBar;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * O Coliseu das Lâminas: oito campeões que lutam como jogador, um de cada vez.
 * Lá dentro as forças são iguais para todos os níveis. A primeira vitória sobre cada um ensina uma técnica que vale para sempre;
 * depois, cada revanche deixa o campeão mais duro, até três estrelas.
 */
public final class Coliseu {
	public record Lutador(String id, String classe, String traje, String mao, String outra) {}

	public static final List<Lutador> TODOS = List.of(
			new Lutador("guerreiro", "guerreiro", "guerreiro", "espada_fogo_5", null),
			new Lutador("guardiao", "guardiao", "guardiao", "maca_sagrada_4", null),
			new Lutador("sanguinario", "sanguinario", "sanguinario", "ceifa_rubra_4", null),
			new Lutador("assassino", "assassino", "assassino", "adaga_vazio_2", "adaga_sombra_2"),
			new Lutador("arqueira", "arqueira", "arqueira", "vendaval_4", null),
			new Lutador("arcano", "arcano", "arcano", "cajado_raio_2", null),
			new Lutador("invocador", "invocador", "invocador", "orbe_laminas_4", null),
			new Lutador("final", "guerreiro", "caos_5", "espada_supremo_5", null));
	/** As três formas do último: a cada terço da vida ele troca de arma e de jeito. */
	private static final Lutador[] FORMAS = {TODOS.get(7), new Lutador("final", "assassino", "caos_5", "espada_raio_5", "espada_sangue_5"), new Lutador("final", "sanguinario", "caos_5", "espada_astral_5", null)};
	public static final int NIVEL = 20, ESTRELAS = 3, CONTA = 0, LUTA = 1, FIM = 2;
	private static final int VAGAS = 4, LONGE = 8000, ESPERA = 80, DESPEDE = 80, TEMPO = 20 * 300;

	/** Servidor -> tela: quem já caiu, quantas estrelas e se dá para lutar agora. */
	public record Abrir(NbtCompound dados) implements CustomPayload {
		public static final Id<Abrir> ID = new Id<>(SwordMasters.id("coliseu"));
		public static final PacketCodec<RegistryByteBuf, Abrir> CODEC = PacketCodecs.NBT_COMPOUND.xmap(Abrir::new, Abrir::dados).cast();

		@Override
		public Id<? extends CustomPayload> getId() {
			return ID;
		}
	}

	private static final class Combate {
		final int vaga, qual, estrelas;
		final ServerWorld m;
		final BlockPos c;
		final UUID quem;
		final ServerBossBar barra;
		float vida;
		Campeao ele;
		boolean nasceu;
		int fase = CONTA, forma;
		long desde = Agenda.agora();
		boolean dentro = true;

		Combate(int vaga, ServerWorld m, ServerPlayerEntity p, int qual, int estrelas) {
			this.vaga = vaga;
			this.m = m;
			this.qual = qual;
			this.estrelas = estrelas;
			quem = p.getUuid();
			vida = p.getHealth();
			c = new BlockPos(vaga * 400, Masmorra.CHAO, LONGE);
			barra = new ServerBossBar(nome(qual, estrelas), qual == 7 ? BossBar.Color.PURPLE : BossBar.Color.RED, BossBar.Style.PROGRESS);
		}

		ServerPlayerEntity p() {
			return m.getServer().getPlayerManager().getPlayer(quem);
		}
	}

	private static final Map<Integer, Combate> LUTAS = new HashMap<>();

	private Coliseu() {}

	private static MutableText tr(String k, Object... a) {
		return Text.translatable("swordmasters.col." + k, a);
	}

	public static MutableText nome(int qual, int estrelas) {
		MutableText t = tr(TODOS.get(qual).id());
		return estrelas > 0 ? t.append(Text.literal(" " + "★".repeat(estrelas)).formatted(Formatting.GOLD)) : t;
	}

	public static void registrar() {
		PayloadTypeRegistry.playS2C().register(Abrir.ID, Abrir.CODEC);
	}

	// ---------- o que cada um já conquistou ----------

	/** A técnica do campeão com este nome já foi aprendida? */
	public static boolean sabe(PlayerEntity p, String id) {
		return sabe(Niveis.de(p), id);
	}

	public static boolean sabe(Ficha f, String id) {
		return f.fez.contains("col_" + id);
	}

	/** Vitórias sobre o campeão: 0 nenhuma; de 1 a 4, a primeira e as três estrelas. */
	public static int vitorias(Ficha f, int qual) {
		String id = TODOS.get(qual).id();
		int n = sabe(f, id) ? 1 : 0;
		for (int i = 1; i <= ESTRELAS && n > 0; i++) if (f.fez.contains("col_" + id + "_" + i)) n = i + 1;
		return n;
	}

	public static boolean aberto(Ficha f, int qual) {
		if (f.nivel < NIVEL) return false;
		if (qual < 7) return true;
		for (int i = 0; i < 7; i++) if (vitorias(f, i) == 0) return false;
		return true;
	}

	/** Dentro do Coliseu a cura rende pouco: vence quem não apanha. */
	public static float cura(PlayerEntity p) {
		if (LUTAS.isEmpty()) return 1;
		Combate l = de(p);
		return l != null && l.fase == LUTA ? 0.3f : 1;
	}

	/** Zera o limite de dano por instante, para os testes contarem golpes sem esperar. */
	public static void descansar(Campeao e) {
		e.descansar();
	}

	private static Combate de(PlayerEntity p) {
		for (Combate l : LUTAS.values()) if (l.quem.equals(p.getUuid())) return l;
		return null;
	}

	public static boolean dentro(PlayerEntity p) {
		return !LUTAS.isEmpty() && de(p) != null;
	}

	/** Para os testes: -1 fora, ou a fase da luta. */
	public static int fase(PlayerEntity p) {
		Combate l = de(p);
		return l == null ? -1 : l.fase;
	}

	public static Campeao campeao(PlayerEntity p) {
		Combate l = de(p);
		return l == null ? null : l.ele;
	}

	// ---------- a entrada ----------

	private static String impede(PlayerEntity p) {
		return !p.isAlive() || p.isSpectator() || Historia.dentro(p) || Despertar.dentro(p) || dentro(p) || Duelo.fase(p) >= 0 ? "ocupado" : Masmorra.dentro(p) || p.getWorld().getRegistryKey() == Masmorra.MUNDO ? "masmorra" : null;
	}

	public static void abrir(ServerPlayerEntity p) {
		Ficha f = Niveis.de(p);
		NbtCompound n = new NbtCompound();
		int[] v = new int[TODOS.size()];
		for (int i = 0; i < v.length; i++) v[i] = aberto(f, i) ? vitorias(f, i) : -1;
		n.putIntArray("v", v);
		n.putInt("nivel", f.nivel);
		if (p.networkHandler != null && ServerPlayNetworking.canSend(p, Abrir.ID)) ServerPlayNetworking.send(p, new Abrir(n));
	}

	/** Pedido da tela: qual campeão e com quantas estrelas. */
	public static void agir(ServerPlayerEntity p, String acao, String texto) {
		if (acao.equals("abrir")) {
			abrir(p);
			return;
		}
		if (acao.equals("desistir")) {
			Combate l = de(p);
			if (l != null && l.fase != FIM) encerrar(l, false);
			return;
		}
		if (!acao.equals("lutar")) return;
		int qual, estrelas;
		try {
			String[] s = texto.split(" ");
			qual = Integer.parseInt(s[0]);
			estrelas = Integer.parseInt(s[1]);
		} catch (RuntimeException e) {
			return;
		}
		Ficha f = Niveis.de(p);
		if (qual < 0 || qual >= TODOS.size() || !aberto(f, qual) || estrelas < 0 || estrelas > Math.min(ESTRELAS, vitorias(f, qual))) return;
		String nao = impede(p);
		if (nao == null && (LUTAS.size() >= VAGAS || p.getServer().getWorld(Masmorra.MUNDO) == null)) nao = "cheia";
		if (nao != null) {
			Barra.avisar(p, tr("nao." + nao));
			return;
		}
		comecar(p, qual, estrelas);
	}

	public static void comecar(ServerPlayerEntity p, int qual, int estrelas) {
		ServerWorld m = p.getServer().getWorld(Masmorra.MUNDO);
		if (m == null) return;
		int vaga = 0;
		while (LUTAS.containsKey(vaga)) vaga++;
		Combate l = new Combate(vaga, m, p, qual, estrelas);
		LUTAS.put(vaga, l);
		m.getEntitiesByClass(Campeao.class, new net.minecraft.util.math.Box(l.c).expand(60, 40, 60), e -> true).forEach(net.minecraft.entity.Entity::discard);
		Duelo.montar(m, l.c);
		Ficha f = Niveis.de(p);
		f.volta = p.getServerWorld().getRegistryKey().getValue() + " " + p.getX() + " " + p.getY() + " " + p.getZ() + " " + p.getYaw();
		Niveis.salvar(p);
		p.closeHandledScreen();
		p.stopRiding();
		p.extinguish();
		p.fallDistance = 0;
		p.teleport(m, l.c.getX() + 0.5 - 7, l.c.getY() + 1, l.c.getZ() + 0.5, -90, 0);
		p.setHealth(p.getMaxHealth());
		Mana.somar(p, 99999);
		l.barra.addPlayer(p);
		Campeao e = new Campeao(Campeao.TIPO, m);
		l.ele = e;
		e.rival = p;
		e.espera = true;
		// o Eco é 0; o primeiro encontro no Coliseu, 1; com três estrelas, 4
		e.dureza = Math.min(4, 1 + estrelas);
		e.golpes = (qual == 7 ? 40 : 24) + 5 * estrelas;
		e.forca = (qual == 7 ? 0.075f : 0.065f) + 0.012f * estrelas;
		forma(e, TODOS.get(qual));
		e.setCustomName(nome(qual, estrelas));
		e.setCustomNameVisible(true);
		e.refreshPositionAndAngles(l.c.getX() + 0.5 + 7, l.c.getY() + 1, l.c.getZ() + 0.5, 90, 0);
		e.setHeadYaw(90);
		e.bodyYaw = 90;
		Titulo.mostrar(p, nome(qual, estrelas).formatted(Formatting.GOLD), tr(TODOS.get(qual).id() + ".fala").formatted(Formatting.GRAY, Formatting.ITALIC), 3.4);
		Util.som(m, "block.bell.resonate", p.getPos(), 0.8, 1);
	}

	private static void forma(Campeao e, Lutador q) {
		e.classe = q.classe();
		e.vestir(q.traje(), q.mao(), q.outra());
	}

	// ---------- a luta ----------

	/** A cada cinco tiques. */
	public static void passar() {
		if (LUTAS.isEmpty()) return;
		for (Combate l : List.copyOf(LUTAS.values())) {
			long foi = Agenda.agora() - l.desde;
			ServerPlayerEntity p = l.p();
			if (l.fase == FIM) {
				if (foi > DESPEDE) fechar(l);
				continue;
			}
			if (p != null && !l.nasceu && p.getServerWorld() == l.m) {
				// na primeira visita a arena ainda está carregando: o campeão só entra quando o chão dele já vive
				if (foi >= 10 && l.m.shouldTickEntity(l.ele.getBlockPos())) {
					l.nasceu = true;
					l.desde = Agenda.agora();
					l.m.spawnEntity(l.ele);
					Util.onda(l.m, Classes.cor(l.ele.classe), l.ele.getPos(), 3);
				} else if (foi > 600) encerrar(l, false);
				continue;
			}
			if (p == null || p.getServerWorld() != l.m || l.ele.isRemoved() && !l.ele.isDead() || p.squaredDistanceTo(l.c.toCenterPos()) > 45 * 45) {
				encerrar(l, false);
				continue;
			}
			l.barra.setPercent(Math.clamp(l.ele.getHealth() / Campeao.VIDA, 0, 1));
			if (l.fase == CONTA && foi > ESPERA) {
				l.fase = LUTA;
				l.desde = Agenda.agora();
				l.ele.espera = false;
				p.setHealth(p.getMaxHealth());
				Titulo.mostrar(p, tr("lute").formatted(Formatting.RED, Formatting.BOLD), Text.empty(), 1);
				Util.som(l.m, "entity.ender_dragon.growl", p.getPos(), 1.6, 0.5);
			} else if (l.fase == LUTA) {
				if (foi > TEMPO) encerrar(l, false);
				else if (l.qual == 7 && l.forma < 2 && l.ele.getHealth() < Campeao.VIDA * (2 - l.forma) / 3) {
					l.forma++;
					forma(l.ele, FORMAS[l.forma]);
					Util.onda(l.m, Classes.cor(l.ele.classe), l.ele.getPos(), 7);
					Util.som(l.m, "entity.wither.spawn", l.ele.getPos(), 1.6, 0.5);
					Titulo.mostrar(p, Text.empty(), tr("final.fala" + l.forma).formatted(Formatting.LIGHT_PURPLE, Formatting.ITALIC), 2);
				}
			}
		}
	}

	/** Quem cai lá dentro perde a luta, mas não morre. */
	public static boolean caiu(PlayerEntity p) {
		if (LUTAS.isEmpty()) return false;
		Combate l = de(p);
		if (l == null) return false;
		p.setHealth(1);
		p.extinguish();
		if (l.fase != FIM) encerrar(l, false);
		return true;
	}

	public static void morreu(LivingEntity morto) {
		if (!(morto instanceof Campeao)) return;
		for (Combate l : List.copyOf(LUTAS.values())) if (l.ele == morto && l.fase == LUTA) encerrar(l, true);
	}

	private static void encerrar(Combate l, boolean venceu) {
		l.fase = FIM;
		l.desde = Agenda.agora();
		l.ele.espera = true;
		ServerPlayerEntity p = l.p();
		if (p == null) return;
		if (!venceu) {
			Titulo.mostrar(p, tr("perdeu").formatted(Formatting.GRAY), tr("tente").formatted(Formatting.DARK_GRAY), 3);
			return;
		}
		p.setHealth(Math.max(p.getHealth(), 1));
		Ficha f = Niveis.de(p);
		String id = TODOS.get(l.qual).id();
		boolean nova = f.fez.add("col_" + id), estrela = l.estrelas > 0 && f.fez.add("col_" + id + "_" + l.estrelas);
		int moedas = nova ? 12 : estrela ? 8 + 4 * l.estrelas : 2 + l.estrelas;
		Util.dar(p, new ItemStack(Loja.item("moeda_alma"), moedas));
		if (nova && l.qual == 7) Util.dar(p, new ItemStack(Loja.item("juramento")));
		Niveis.darXp(p, (nova || estrela ? 260 : 90) * (1 + l.estrelas * 0.4));
		com.swordmasters.nivel.Missoes.anotar(p, "coliseu");
		if (l.qual == 7) com.swordmasters.nivel.Missoes.anotar(p, "coliseu_final");
		Niveis.salvar(p);
		Titulo.mostrar(p, tr("venceu").formatted(Formatting.GOLD, Formatting.BOLD), nova ? tr("aprendeu", tr("t." + id)).formatted(Formatting.AQUA) : tr("moedas", moedas).formatted(Formatting.YELLOW), 3.6);
		if (nova) p.sendMessage(tr("aprendeu", tr("t." + id).formatted(Formatting.GOLD)).append(Text.literal(" ")).append(tr("t." + id + ".diz").formatted(Formatting.GRAY)), false);
		Util.som(l.m, "+vitoria", p.getPos(), 1.2, 1);
		Util.onda(l.m, com.swordmasters.Elemento.LUZ, p.getPos(), 7);
		if (nova && l.qual == 7) p.getServer().getPlayerManager().broadcast(tr("placar", p.getName()).formatted(Formatting.GOLD), false);
	}

	private static void fechar(Combate l) {
		LUTAS.remove(l.vaga);
		l.barra.clearPlayers();
		l.ele.discard();
		ServerPlayerEntity p = l.p();
		if (p == null || !l.dentro) return;
		p.clearStatusEffects();
		p.setHealth(Math.clamp(l.vida, 1, p.getMaxHealth()));
		Masmorra.voltar(p);
		Niveis.salvar(p);
	}

	/** Saiu do jogo no meio: perde a luta e volta para casa quando entrar de novo. */
	public static void esquecer(PlayerEntity p) {
		if (LUTAS.isEmpty()) return;
		Combate l = de(p);
		if (l == null) return;
		l.dentro = false;
		l.fase = FIM;
		fechar(l);
	}

	public static void limpar() {
		LUTAS.clear();
	}
}
