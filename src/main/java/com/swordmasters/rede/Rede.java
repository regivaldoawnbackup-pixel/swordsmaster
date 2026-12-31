package com.swordmasters.rede;

import com.swordmasters.Combate;
import com.swordmasters.Efeitos;
import com.swordmasters.EspadaItem;
import com.swordmasters.Mana;
import com.swordmasters.SwordMasters;
import com.swordmasters.classe.Classes;
import com.swordmasters.classe.Companheiros;
import com.swordmasters.classe.Estados;
import com.swordmasters.classe.Habilidades;
import com.swordmasters.classe.Magia;
import com.swordmasters.classe.MagicoItem;
import com.swordmasters.classe.Monarcas;
import com.swordmasters.mundo.Masmorra;
import com.swordmasters.nivel.Ficha;
import com.swordmasters.nivel.Hab;
import com.swordmasters.nivel.Niveis;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Conversa entre o servidor e o painel. */
public final class Rede {
	/** Servidor -> painel: a ficha inteira. */
	public record FichaPayload(NbtCompound dados) implements CustomPayload {
		public static final Id<FichaPayload> ID = new Id<>(SwordMasters.id("ficha"));
		public static final PacketCodec<RegistryByteBuf, FichaPayload> CODEC =
				PacketCodecs.NBT_COMPOUND.<RegistryByteBuf>cast().xmap(FichaPayload::new, FichaPayload::dados);

		@Override
		public Id<? extends CustomPayload> getId() {
			return ID;
		}
	}

	/** Servidor -> tela do jogo: mana e recargas, em ticks. */
	public record BarraPayload(int mana, int poder, int poderTotal, int superp, int superTotal, java.util.List<Integer> hab) implements CustomPayload {
		public static final Id<BarraPayload> ID = new Id<>(SwordMasters.id("barra"));
		public static final PacketCodec<RegistryByteBuf, BarraPayload> CODEC = PacketCodec.ofStatic((b, v) -> {
			for (int n : new int[]{v.mana, v.poder, v.poderTotal, v.superp, v.superTotal}) b.writeVarInt(n);
			for (int i = 0; i < 6; i++) b.writeVarInt(v.hab.get(i));
		}, b -> new BarraPayload(b.readVarInt(), b.readVarInt(), b.readVarInt(), b.readVarInt(), b.readVarInt(), java.util.List.of(b.readVarInt(), b.readVarInt(), b.readVarInt(), b.readVarInt(), b.readVarInt(), b.readVarInt())));

		@Override
		public Id<? extends CustomPayload> getId() {
			return ID;
		}
	}

	/** Painel -> servidor: um botão foi apertado. */
	public record AcaoPayload(String acao, int alvo, int n) implements CustomPayload {
		public static final Id<AcaoPayload> ID = new Id<>(SwordMasters.id("acao"));
		public static final PacketCodec<RegistryByteBuf, AcaoPayload> CODEC = PacketCodec.tuple(
				PacketCodecs.string(32), AcaoPayload::acao, PacketCodecs.VAR_INT, AcaoPayload::alvo, PacketCodecs.VAR_INT, AcaoPayload::n, AcaoPayload::new);

		@Override
		public Id<? extends CustomPayload> getId() {
			return ID;
		}
	}

	/** Painel -> servidor: pedido com texto, dos clãs. */
	public record TextoPayload(String acao, String texto) implements CustomPayload {
		public static final Id<TextoPayload> ID = new Id<>(SwordMasters.id("texto"));
		public static final PacketCodec<RegistryByteBuf, TextoPayload> CODEC = PacketCodec.tuple(PacketCodecs.string(32), TextoPayload::acao, PacketCodecs.string(64), TextoPayload::texto, TextoPayload::new);

		@Override
		public Id<? extends CustomPayload> getId() {
			return ID;
		}
	}

	private static final Map<UUID, BarraPayload> ULTIMA = new HashMap<>();

	/** Uma passiva valendo: o desenho, quantas vezes acumulou, ticks que faltam e o total (0 se não tem hora); espera 1 é recarga. */
	public record Passiva(String nome, int vezes, int falta, int total, int espera) {}

	/** Servidor -> o dono: as passivas que estão valendo agora. */
	public record PassivasPayload(java.util.List<Passiva> l) implements CustomPayload {
		public static final Id<PassivasPayload> ID = new Id<>(SwordMasters.id("passivas"));
		public static final PacketCodec<RegistryByteBuf, PassivasPayload> CODEC = PacketCodec.ofStatic((b, v) -> {
			b.writeVarInt(v.l.size());
			for (Passiva p : v.l) {
				b.writeString(p.nome);
				b.writeVarInt(p.vezes);
				b.writeVarInt(p.falta);
				b.writeVarInt(p.total);
				b.writeVarInt(p.espera);
			}
		}, b -> {
			java.util.List<Passiva> l = new java.util.ArrayList<>();
			for (int n = b.readVarInt(); n > 0; n--) l.add(new Passiva(b.readString(), b.readVarInt(), b.readVarInt(), b.readVarInt(), b.readVarInt()));
			return new PassivasPayload(l);
		});

		@Override
		public Id<? extends CustomPayload> getId() {
			return ID;
		}
	}

	private static final Map<UUID, java.util.List<Passiva>> PASSIVAS = new HashMap<>();

	/** Só manda quando muda: entrou, saiu, acumulou ou renovou o tempo. */
	private static void passivas(ServerPlayerEntity p) {
		if (p.age % 3 != 0 || !ServerPlayNetworking.canSend(p, PassivasPayload.ID)) return;
		java.util.List<Passiva> l = com.swordmasters.classe.Passivas.ativas(p), a = PASSIVAS.getOrDefault(p.getUuid(), java.util.List.of());
		boolean igual = l.size() == a.size();
		for (int i = 0; igual && i < l.size(); i++) {
			Passiva x = l.get(i), y = a.get(i);
			igual = x.nome.equals(y.nome) && x.vezes == y.vezes && x.espera == y.espera && x.total == y.total && x.falta <= y.falta;
		}
		PASSIVAS.put(p.getUuid(), l);
		if (!igual) ServerPlayNetworking.send(p, new PassivasPayload(l));
	}

	private Rede() {}

	public static void registrar() {
		PayloadTypeRegistry.playS2C().register(FichaPayload.ID, FichaPayload.CODEC);
		PayloadTypeRegistry.playS2C().register(BarraPayload.ID, BarraPayload.CODEC);
		PayloadTypeRegistry.playS2C().register(PassivasPayload.ID, PassivasPayload.CODEC);
		Simbolos.registrar();
		Golpes.registrar();
		PayloadTypeRegistry.playC2S().register(AcaoPayload.ID, AcaoPayload.CODEC);
		PayloadTypeRegistry.playC2S().register(TextoPayload.ID, TextoPayload.CODEC);
		ServerPlayNetworking.registerGlobalReceiver(TextoPayload.ID, (a, c) -> {
			if (a.acao.startsWith("coliseu:")) com.swordmasters.mundo.Coliseu.agir(c.player(), a.acao.substring(8), a.texto);
			else if (a.acao.startsWith("duelo:")) com.swordmasters.mundo.Duelo.agir(c.player(), a.acao.substring(6), a.texto);
			else com.swordmasters.vila.Clas.agir(c.player(), a.acao, a.texto);
		});
		ServerPlayNetworking.registerGlobalReceiver(AcaoPayload.ID, (a, c) -> agir(c.player(), a));
	}

	/** O servidor confere tudo de novo: o painel só pede. */
	public static void agir(PlayerEntity p, AcaoPayload a) {
		if (com.swordmasters.Atordoar.tonto(p) && (a.acao.startsWith("usar") || a.acao.equals("poder"))) return;
		Ficha f = Niveis.de(p);
		switch (a.acao) {
			case "melhorar" -> {
				if (a.alvo < 0 || a.alvo >= Hab.values().length || !f.melhorar(Hab.values()[a.alvo], a.n)) return;
				p.getWorld().playSound(null, p.getX(), p.getY(), p.getZ(), com.swordmasters.Sons.no(SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP), SoundCategory.PLAYERS, 0.6f, 1.4f);
			}
			case "usar" -> {
				Habilidades.usar(p, a.alvo);
				return;
			}
			case "usar_n" -> {
				Habilidades.usarNa(p, a.alvo);
				return;
			}
			case "poder" -> {
				poder(p, a.alvo == 1);
				return;
			}
			case "trocar" -> Habilidades.proxima(p, a.alvo);
			case "escolher" -> Habilidades.escolher(p, a.alvo);
			case "classe" -> Monarcas.escolherClasse(p, a.alvo, a.n == 1);
			case "evoluir" -> {
				com.swordmasters.classe.Caminhos.provar(p, a.alvo);
				return;
			}
			case "trocar_classe" -> {
				com.swordmasters.classe.Caminhos.trocar(p);
				return;
			}
			case "coroa" -> {
				Monarcas.tentar(p);
				return;
			}
			case "vocacao" -> com.swordmasters.classe.Vocacao.escolher(p, a.alvo);
			case "brasao" -> f.semBrasao = !f.semBrasao;
			case "item" -> {
				Monarcas.pedirItem(p, a.alvo == 1);
				return;
			}
			case "masmorra" -> {
				if (a.n == 0) Masmorra.entrar(p, a.alvo);
				else if (a.n == 1) Masmorra.subir(p);
				else Masmorra.sair(p, "ms_saiu");
				return;
			}
			case "pet" -> {
				Companheiros.pedir(p, a.alvo, a.n == 1);
				return;
			}
			case "vender" -> {
				com.swordmasters.vila.Loja.vender(p, a.alvo, a.n);
				return;
			}
			case "comprar" -> {
				com.swordmasters.vila.Loja.comprar(p, a.alvo);
				return;
			}
			case "pedido" -> {
				com.swordmasters.vila.Pedidos.agir(p, a.alvo, a.n);
				return;
			}
			case "golpe" -> { // o golpe começou (0) ou passou no vazio (1); o dano vem depois, no pacote de ataque do jogo
				if (a.alvo == 0) {
					com.swordmasters.Guarda.pedir(p, false);
					p.swingHand(net.minecraft.util.Hand.MAIN_HAND, false);
				}
				else p.resetLastAttackedTicks();
				return;
			}
			case "carga" -> {
				com.swordmasters.Carga.pedir(p, a.alvo);
				return;
			}
			case "guarda" -> {
				com.swordmasters.Guarda.pedir(p, a.alvo == 1);
				return;
			}
			case "mover" -> {
				com.swordmasters.Movimento.mover(p, a.alvo, a.n);
				return;
			}
			case "rolar" -> {
				com.swordmasters.Rolamento.rolar(p, a.alvo);
				return;
			}
			case "forte" -> {
				com.swordmasters.mundo.Fortaleza.agir(p, a.alvo, a.n);
				return;
			}
			case "historia" -> {
				com.swordmasters.mundo.Historia.agir(p, a.alvo);
				return;
			}
			case "talento" -> com.swordmasters.classe.Talentos.aprender(p, a.alvo);
			case "talento_zera" -> com.swordmasters.classe.Talentos.zerar(p);
			case "esgrima" -> f.semEsgrima = !f.semEsgrima;
			case "movimento" -> f.semMovimento = !f.semMovimento;
			case "corpo" -> f.semCorpo = !f.semCorpo;
			case "numeros" -> f.semNumeros = !f.semNumeros;
			case "golpes" -> f.semGolpes = !f.semGolpes;
			case "guia" -> f.semGuia = !f.semGuia;
			case "dif" -> f.dif = (f.dif + 1) % com.swordmasters.nivel.Dificuldade.MODOS;
			case "lua" -> {
				if (p.getServer() == null || !p.getServer().isSingleplayer() && !p.hasPermissionLevel(2)) return;
				com.swordmasters.mundo.LuaDeSangue.trocar(p.getServer());
				p.getServer().getPlayerManager().getPlayerList().forEach(q -> enviarFicha(q, Niveis.de(q)));
				return;
			}
			case "laminas" -> {
				com.swordmasters.classe.Orbe.atacar(p);
				return;
			}
			case "fenda" -> f.fenda = null;
			case "redistribuir" -> f.redistribuir();
			case "recomecar" -> f.recomecar();
			case "barra" -> f.barra = !f.barra;
			case "efeitos" -> {
				if (p.getServer() == null || !p.getServer().isSingleplayer() && !p.hasPermissionLevel(2)) return;
				Efeitos.trocar(p.getServer());
				p.getServer().getPlayerManager().getPlayerList().forEach(q -> enviarFicha(q, Niveis.de(q)));
				return;
			}
			default -> {
				return;
			}
		}
		Niveis.aplicarCorpo(p);
		Niveis.salvar(p);
	}

	/** O poder da arma na mão pela tecla, sem precisar agachar para o superpoder. */
	private static void poder(PlayerEntity p, boolean forte) {
		if (com.swordmasters.lendario.TridenteLancado.chamar(p)) return; // chama de volta o que ainda está no ar
		var s = p.getMainHandStack();
		var i = s.getItem();
		if (!p.isAlive() || p.isSpectator() || !(i instanceof EspadaItem || i instanceof MagicoItem || i instanceof com.swordmasters.classe.ArmaItem || i instanceof com.swordmasters.classe.ReliquiaItem || i instanceof com.swordmasters.lendario.TrindadeItem)) return;
		if (!com.swordmasters.classe.Porte.pode(p, s)) {
			com.swordmasters.classe.Porte.avisar(p, s);
			return;
		}
		if (i instanceof EspadaItem e && e.tridente()) {
			e.poder(p.getWorld(), p, forte);
			p.swingHand(net.minecraft.util.Hand.MAIN_HAND, true);
			return;
		}
		if (!forte && i instanceof MagicoItem x && x.arco()) {
			if (p.getWorld() instanceof net.minecraft.server.world.ServerWorld w) com.swordmasters.classe.Arqueira.rapido(p, w, s, x);
			p.swingHand(net.minecraft.util.Hand.MAIN_HAND, true);
			return;
		}
		boolean antes = p.isSneaking();
		p.setSneaking(forte);
		try {
			var r = s.use(p.getWorld(), p, net.minecraft.util.Hand.MAIN_HAND);
			if (r.getResult().isAccepted()) {
				p.setStackInHand(net.minecraft.util.Hand.MAIN_HAND, r.getValue());
				p.swingHand(net.minecraft.util.Hand.MAIN_HAND, true);
			}
		} finally {
			p.setSneaking(antes);
		}
	}

	public static void enviarFicha(PlayerEntity p, Ficha f) {
		if (!(p instanceof ServerPlayerEntity s) || s.networkHandler == null || !ServerPlayNetworking.canSend(s, FichaPayload.ID)) return;
		f.efeitos = Efeitos.nivel();
		f.masmorra = Masmorra.estado(p);
		f.cla = com.swordmasters.vila.Clas.resumo(p);
		f.recordes = com.swordmasters.mundo.Recordes.resumo(p.getServer());
		f.semLua = p.getServer() != null && com.swordmasters.mundo.LuaDeSangue.desligada(p.getServer());
		ServerPlayNetworking.send(s, new FichaPayload(f.gravar()));
	}

	public static void enviarBarra(ServerPlayerEntity p) {
		EspadaItem e = EspadaItem.naMao(p);
		MagicoItem x = MagicoItem.naMao(p);
		com.swordmasters.classe.ArmaItem w = com.swordmasters.classe.ArmaItem.naMao(p);
		Ficha f = Niveis.de(p);
		int[] v = new int[4];
		for (int i = 0; i < 2; i++) {
			boolean forte = i == 1;
			v[i * 2] = e != null ? (int) Combate.falta(p, e.tipo, forte) : x != null ? Magia.falta(p, x, forte) : 0;
			v[i * 2 + 1] = e != null ? Combate.espera(p, e, forte) : x != null ? Magia.espera(f, x, forte) : 0;
		}
		if (w != null) {
			v[0] = w.falta(p);
			v[1] = w.espera(p);
		}
		var chefe = com.swordmasters.classe.ReliquiaItem.naMao(p);
		if (chefe != null) {
			v[0] = chefe.falta(p);
			v[1] = (int) (com.swordmasters.classe.ReliquiaItem.ESPERA * 20 * f.fatorRecarga());
		}
		// recarga e espera da habilidade de cada dono: classe principal, segunda e monarca
		var h = new java.util.ArrayList<Integer>();
		for (int d = 0; d < 3; d++) {
			Classes.Ativa a = Classes.escolhida(f, d);
			h.add(a == null ? 0 : Estados.falta(p, "r:" + a.chave()));
			h.add(a == null ? 0 : Habilidades.espera(f, a));
		}
		BarraPayload b = new BarraPayload(Mana.de(p), v[0], v[1], v[2], v[3], java.util.List.copyOf(h));
		passivas(p);
		if (b.equals(ULTIMA.get(p.getUuid())) || !ServerPlayNetworking.canSend(p, BarraPayload.ID)) return;
		ULTIMA.put(p.getUuid(), b);
		ServerPlayNetworking.send(p, b);
	}

	public static void esquecer(UUID id) {
		ULTIMA.remove(id);
		PASSIVAS.remove(id);
	}
}
