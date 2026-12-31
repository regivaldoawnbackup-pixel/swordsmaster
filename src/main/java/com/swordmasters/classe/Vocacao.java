package com.swordmasters.classe;

import com.swordmasters.Agenda;
import com.swordmasters.Combate;
import com.swordmasters.Elemento;
import com.swordmasters.SwordMasters;
import com.swordmasters.nivel.Ficha;
import com.swordmasters.nivel.Niveis;
import net.fabricmc.fabric.api.networking.v1.EntityTrackingEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static com.swordmasters.Elemento.*;
import static com.swordmasters.Util.*;
import static com.swordmasters.classe.Alvos.*;
import static com.swordmasters.classe.Estados.*;

/** No nível 100, a classe principal escolhe um de dois caminhos: atributos, uma passiva, uma habilidade e um brasão nas costas. */
public final class Vocacao {
	public record Tipo(String id, String classe, Elemento cor, Classes.Gasto gasto, Map<String, Float> bonus) {
		public Text nome() {
			return Classes.tr("voc." + id);
		}

		public Text passiva() {
			return Classes.tr("voc." + id + ".p");
		}

		public Text diz() {
			return Classes.tr("voc." + id + ".p.diz");
		}

		public int qual() {
			return LISTA.indexOf(this) % 2;
		}
	}

	public static final int NIVEL = 100, HABILIDADE = 6;
	/** Duas por classe, na ordem da lista de classes. */
	public static final List<Tipo> LISTA = List.of(
			new Tipo("berserker", "guerreiro", FOGO, new Classes.Gasto(55, 60), Map.of("dano", 12f, "roubo", 1f, "vida", 4f)),
			new Tipo("cavaleiro", "guerreiro", LUZ, new Classes.Gasto(50, 45), Map.of("defesa", 10f, "vida", 10f, "dano", 4f)),
			new Tipo("ceifador", "assassino", SOMBRA, new Classes.Gasto(55, 50), Map.of("critico", 8f, "dano", 8f)),
			new Tipo("duelista", "assassino", RAIO, new Classes.Gasto(45, 35), Map.of("desvio", 8f, "critico", 5f, "dano", 4f)),
			new Tipo("elementalista", "arcano", GELO, new Classes.Gasto(75, 45), Map.of("magia", 15f, "mana", 60f)),
			new Tipo("cronomante", "arcano", ASTRAL, new Classes.Gasto(80, 75), Map.of("recarga", 10f, "mana", 40f, "regenMana", 1f)),
			new Tipo("paladino", "guardiao", LUZ, new Classes.Gasto(60, 45), Map.of("vida", 12f, "dano", 6f)),
			new Tipo("bastiao", "guardiao", TERRA, new Classes.Gasto(55, 60), Map.of("defesa", 12f, "espinhos", 10f, "vida", 6f)),
			new Tipo("vampiro", "sanguinario", SANGUE, new Classes.Gasto(50, 45), Map.of("roubo", 2f, "vida", 6f, "danoNoite", 8f)),
			new Tipo("hemomante", "sanguinario", CAOS, new Classes.Gasto(30, 40), Map.of("magia", 10f, "dano", 8f)),
			new Tipo("comandante", "invocador", VAZIO, new Classes.Gasto(70, 70), Map.of("vida", 6f, "defesa", 5f, "recarga", 5f)),
			new Tipo("armeiro", "invocador", ASTRAL, new Classes.Gasto(65, 45), Map.of("dano", 6f, "magia", 10f)),
			new Tipo("atiradora", "arqueira", LUZ, new Classes.Gasto(60, 40), Map.of("critico", 10f, "flecha", 15f, "dano", 4f)),
			new Tipo("cacadora", "arqueira", TERRA, new Classes.Gasto(60, 50), Map.of("desvio", 6f, "vida", 4f, "flecha", 8f, "dano", 5f)),
			new Tipo("monge", "lutador", LUZ, new Classes.Gasto(55, 45), Map.of("vida", 6f, "regenMana", 1f, "defesa", 6f)),
			new Tipo("pugilista", "lutador", FOGO, new Classes.Gasto(50, 40), Map.of("critico", 8f, "dano", 10f)));

	/** Servidor -> quem está vendo: o brasão que aparece nas costas; vazio tira. */
	public record Brasao(int quem, String qual) implements CustomPayload {
		public static final Id<Brasao> ID = new Id<>(SwordMasters.id("brasao"));
		public static final PacketCodec<RegistryByteBuf, Brasao> CODEC = PacketCodec.ofStatic((b, v) -> {
			b.writeVarInt(v.quem);
			b.writeString(v.qual);
		}, b -> new Brasao(b.readVarInt(), b.readString()));

		@Override
		public Id<? extends CustomPayload> getId() {
			return ID;
		}
	}

	private record Seguida(UUID alvo, int n, long ate) {}

	private static final Map<UUID, String> VISTO = new HashMap<>();
	private static final Map<UUID, Seguida> SEGUIDAS = new HashMap<>();

	private Vocacao() {}

	// ---------- escolher ----------
	public static List<Tipo> da(String classe) {
		return LISTA.stream().filter(t -> t.classe.equals(classe)).toList();
	}

	public static boolean pode(Ficha f) {
		return !f.classe.isEmpty() && f.nivel >= NIVEL && atual(f) == null;
	}

	/** A vocação do jogador, ou null. Dorme se ele recomeçar do nível 1. */
	public static Tipo atual(Ficha f) {
		if (f.vocacao.isEmpty() || f.nivel < NIVEL) return null;
		for (Tipo t : LISTA) if (t.id.equals(f.vocacao) && t.classe.equals(f.classe)) return t;
		return null;
	}

	public static boolean e(Ficha f, String id) {
		return f.vocacao.equals(id) && atual(f) != null;
	}

	public static void escolher(PlayerEntity p, int qual) {
		Ficha f = Niveis.de(p);
		List<Tipo> l = da(f.classe);
		if (!pode(f) || qual < 0 || qual >= l.size()) return;
		Tipo t = l.get(qual);
		f.vocacao = t.id;
		com.swordmasters.Titulo.mostrar(p, t.nome(), Classes.tr("voc." + t.id + ".resumo"), 3.5);
		if (p.getWorld() instanceof ServerWorld m) {
			Vec3d o = p.getPos();
			com.swordmasters.rede.Simbolos.lancar(p, t.cor, "voc_" + t.id, 5);
			Agenda.repetir(12, 3, i -> {
				if (aqui(p, m)) for (int k = 0; k < 2; k++) roda(m, t.cor, p.getPos(), 2.4 - i * 0.15, 8, i * 0.4 + k * Math.PI, 0.3 + i * 0.25);
			});
			onda(m, t.cor, o, 9);
			som(m, "ui.toast.challenge_complete", o, 0.9, 1);
			som(m, "block.beacon.power_select", o, 0.8, 2);
		}
		Niveis.salvar(p);
		mostrar(p);
	}

	// ---------- o brasão ----------
	public static void registrar() {
		PayloadTypeRegistry.playS2C().register(Brasao.ID, Brasao.CODEC);
		EntityTrackingEvents.START_TRACKING.register((e, p) -> {
			if (e instanceof PlayerEntity q && !VISTO.getOrDefault(q.getUuid(), "").isEmpty()) enviar(p, q, VISTO.get(q.getUuid()));
		});
	}

	/** A cada segundo: quem mudou de brasão avisa os outros. */
	public static void mostrar(PlayerEntity p) {
		if (!(p instanceof ServerPlayerEntity s)) return;
		Ficha f = Niveis.de(p);
		Tipo t = f.semBrasao || p.isInvisible() || p.isSpectator() ? null : atual(f);
		String q = t == null ? "" : t.id, antes = VISTO.put(p.getUuid(), q);
		if (q.equals(antes == null ? "" : antes)) return;
		enviar(s, p, q);
		for (ServerPlayerEntity x : PlayerLookup.tracking(p)) enviar(x, p, q);
	}

	private static void enviar(ServerPlayerEntity para, PlayerEntity quem, String q) {
		if (para.networkHandler != null && ServerPlayNetworking.canSend(para, Brasao.ID)) ServerPlayNetworking.send(para, new Brasao(quem.getId(), q));
	}

	/** Também ao renascer: a entidade nova tem outro número. */
	public static void esquecer(UUID id) {
		VISTO.remove(id);
		SEGUIDAS.remove(id);
	}

	// ---------- passivas ----------
	static float danoCausado(PlayerEntity p, Ficha f, LivingEntity alvo, float n) {
		Tipo t = atual(f);
		if (t == null) return n;
		switch (t.id) {
			case "berserker" -> {
				if (p.getHealth() < p.getMaxHealth() / 2) n *= 1.35f;
				if (ligado(p, "titan")) n *= 1.5f;
			}
			case "ceifador" -> {
				if (alvo.getHealth() < alvo.getMaxHealth() * 0.3f) n *= 1.6f;
			}
			case "duelista" -> {
				Seguida s = SEGUIDAS.get(p.getUuid());
				if (s != null && s.ate > Agenda.agora() && s.alvo.equals(alvo.getUuid())) n *= 1 + 0.05f * s.n;
			}
			case "elementalista" -> {
				if (Alvos.habilidade) n *= 1.25f;
			}
			case "paladino" -> {
				if (mortoVivo(alvo)) n *= 1.3f;
			}
			case "vampiro" -> {
				if (alvo.timeUntilRegen <= 10) p.heal(Math.min(5, n * 0.05f));
			}
			case "hemomante" -> n *= 1 + 0.3f * (1 - p.getHealth() / p.getMaxHealth()) * (Alvos.habilidade ? 1.5f : 1);
			default -> {}
		}
		return n;
	}

	static void acertar(PlayerEntity p, Ficha f, LivingEntity e) {
		if (!e(f, "duelista")) return;
		Seguida s = SEGUIDAS.get(p.getUuid());
		boolean mesmo = s != null && s.alvo.equals(e.getUuid()) && s.ate > Agenda.agora();
		SEGUIDAS.put(p.getUuid(), new Seguida(e.getUuid(), mesmo ? Math.min(8, s.n + 1) : 0, Agenda.agora() + 80));
	}

	static float danoRecebido(PlayerEntity p, Ficha f, float n) {
		if (e(f, "cavaleiro")) n *= p.isBlocking() || p.isSneaking() ? 0.7f : 0.85f;
		if (e(f, "bastiao") && p.getHealth() < p.getMaxHealth() / 2) n *= 0.7f;
		return n;
	}

	/** O Bastião apara um golpe em cada cinco. */
	static boolean apara(PlayerEntity p, Ficha f) {
		if (!e(f, "bastiao") || p.getRandom().nextFloat() >= 0.2f) return false;
		if (p.getWorld() instanceof ServerWorld m) {
			som(m, "item.shield.block", p.getPos(), 0.8, 1);
			roda(m, TERRA, p.getPos(), 0.9, 8, 0, 1);
		}
		return true;
	}

	static void aoDerrotar(PlayerEntity p, Ficha f) {
		Arqueira.aoDerrotar(p, f);
		if (e(f, "ceifador")) adiantar(p, 60);
		if (e(f, "vampiro")) efeito(p, StatusEffects.ABSORPTION, 12, 1);
		if (e(f, "berserker")) p.heal(p.getMaxHealth() * 0.08f);
	}

	static void cuidar(PlayerEntity p, Ficha f, ServerWorld m, long tick) {
		if (atual(f) == null || p.isSpectator()) return;
		if (tick % 100 == 0 && e(f, "paladino")) for (PlayerEntity q : aliados(p, 10)) if (q.getHealth() < q.getMaxHealth()) {
			q.heal(q.getMaxHealth() * 0.04f);
			faisca(m, LUZ, q.getPos().add(0, 2.2, 0));
		}
		if (tick % 300 == 0 && e(f, "comandante") && !monstros(p, 16).isEmpty()) Monarcas.erguer(p, m, 1, null);
	}

	/** Quanto as recargas e os custos encolhem. */
	static float recarga(Ficha f) {
		return e(f, "cronomante") ? 0.85f : 1;
	}

	public static float custo(Ficha f) {
		return e(f, "hemomante") ? 0.6f : 1;
	}

	static float laminas(Ficha f) {
		return e(f, "armeiro") ? 1.8f : 1;
	}

	// ---------- habilidades ----------
	static boolean usar(Tipo t, PlayerEntity p, ServerWorld m, double d) {
		Vec3d pos = p.getPos(), f = plana(p);
		switch (t.id) {
			case "atiradora" -> {
				return Arqueira.celeste(p, m, d);
			}
			case "monge" -> {
				return Lutador.palmas(p, m, d);
			}
			case "pugilista" -> {
				return Lutador.absoluto(p, m, d);
			}
			case "cacadora" -> {
				return Arqueira.revoada(p, m, d);
			}
			// oito segundos de fúria: bate mais e queima quem chegar perto
			case "berserker" -> {
				ligar(p, "titan", 8);
				efeito(p, StatusEffects.SPEED, 8, 1);
				efeito(p, StatusEffects.HASTE, 8, 1);
				som(m, "entity.ravager.roar", pos, 0.8, 2);
				onda(m, FOGO, pos, 7);
				Agenda.repetir(16, 10, i -> {
					if (!aqui(p, m)) return;
					Vec3d q = p.getPos();
					roda(m, FOGO, q, 2.6, 8, i * 0.5, 0.6);
					for (LivingEntity e : perto(p, 4)) {
						ferir(p, e, d * 0.6);
						queimar(e, 3);
					}
				});
			}
			// cinco lanças de luz avançam lado a lado e protegem os aliados
			case "cavaleiro" -> {
				som(m, "entity.horse.gallop", pos, 0.8, 2);
				som(m, "event.raid.horn", pos, 1.4, 2);
				for (PlayerEntity q : aliados(p, 12)) efeito(q, StatusEffects.ABSORPTION, 12, 2);
				Set<LivingEntity> ja = new HashSet<>();
				Vec3d lado = new Vec3d(-f.z, 0, f.x);
				Agenda.repetir(14, 1, i -> {
					if (!aqui(p, m)) return;
					for (int k = -2; k <= 2; k++) {
						Vec3d q = pos.add(f.multiply(1.5 + i * 1.3 - Math.abs(k) * 0.8)).add(lado.multiply(k * 1.7)).add(0, 1, 0);
						risco(m, LUZ, q.subtract(f.multiply(1.8)), q, 0.45);
						for (LivingEntity e : perto(m, q.add(0, -1, 0), 2.2)) if (ja.add(e)) {
							ferir(p, e, d * 3.2);
							empurrar(e, f.x * 1.4, f.z * 1.4, 0.4);
						}
					}
				});
			}
			// marca até oito inimigos e, um instante depois, corta todos de uma vez
			case "ceifador" -> {
				List<LivingEntity> l = primeiros(preferir(perto(p, 14)), 8);
				if (l.isEmpty()) return semAlvo(p);
				som(m, "entity.wither.ambient", pos, 1.4, 1.5);
				for (LivingEntity e : l) {
					efeito(e, StatusEffects.GLOWING, 3, 0);
					efeito(e, StatusEffects.SLOWNESS, 3, 3);
				}
				Agenda.repetir(5, 8, i -> l.forEach(e -> {
					if (vale(e)) roda(m, SOMBRA, e.getPos(), 1.4 - i * 0.2, 8, i, 1);
				}));
				Agenda.depois(42, () -> {
					if (!aqui(p, m)) return;
					for (LivingEntity e : l) if (vale(e) && e.getWorld() == m) {
						Habilidades.corte(m, SOMBRA, peito(e), 0.8, 3);
						Habilidades.corte(m, SANGUE, peito(e), 2.4, 2.4);
						ferir(p, e, d * (e.getHealth() < e.getMaxHealth() * 0.35f ? 7 : 3.5));
					}
					som(m, "entity.player.attack.sweep", p.getPos(), 0.5, 2);
				});
			}
			// dezesseis estocadas num alvo só, e uma última que atravessa
			case "duelista" -> {
				LivingEntity e = alvo(p, 14, 0.8);
				if (e == null) return semAlvo(p);
				if (e.distanceTo(p) > 3.5 && !atras(p, m, e, "sem_espaco")) return false;
				ligar(p, "intocavel", 2.2);
				Agenda.repetir(16, 2, i -> {
					if (!aqui(p, m) || !vale(e)) return;
					Vec3d c = peito(e), o = p.getEyePos().add(0, -0.4, 0);
					double g = p.getRandom().nextDouble() - 0.5, h = p.getRandom().nextDouble() - 0.5;
					risco(m, RAIO, o, c.add(g, h, -g), 0.4);
					som(m, "entity.player.attack.strong", c, 1.6 + i * 0.03, 0.8);
					e.timeUntilRegen = 0;
					ferir(p, e, d * 0.4);
				});
				Agenda.depois(35, () -> {
					if (!aqui(p, m) || !vale(e)) return;
					e.timeUntilRegen = 0;
					Habilidades.corte(m, RAIO, peito(e), 1.2, 4);
					som(m, "item.trident.thunder", e.getPos(), 1.5, 0.8);
					ferir(p, e, d * 4);
				});
			}
			// quatro elementos caem no mesmo ponto, um depois do outro
			case "elementalista" -> {
				Vec3d c = ponto(p, 28);
				Elemento[] l = {FOGO, GELO, RAIO, TERRA};
				som(m, "entity.evoker.prepare_attack", pos, 1.2, 2);
				for (int k = 0; k < 4; k++) {
					Elemento x = l[k];
					Agenda.depois(k * 11, () -> {
						if (aqui(p, m)) cair(p, m, x, c, 6.5, d * 1.6, e -> {
							switch (x) {
								case FOGO -> queimar(e, 6);
								case GELO -> efeito(e, StatusEffects.SLOWNESS, 5, 4);
								case RAIO -> efeito(e, StatusEffects.WEAKNESS, 6, 1);
								default -> empurrar(e, 0, 0, 0.8);
							}
						});
					});
				}
			}
			// prende tudo em volta; o que passou nesse tempo volta como dano
			case "cronomante" -> {
				List<LivingEntity> l = perto(p, 13);
				if (l.isEmpty()) return semAlvo(p);
				som(m, "block.bell.resonate", pos, 0.6, 3);
				onda(m, ASTRAL, pos, 13);
				adiantar(p, 100);
				for (LivingEntity e : l) {
					boolean chefe = e instanceof com.swordmasters.monstro.Monstro x && x.especie.chefe();
					efeito(e, StatusEffects.SLOWNESS, chefe ? 2.5 : 5, chefe ? 3 : 9);
					efeito(e, StatusEffects.WEAKNESS, chefe ? 2.5 : 5, chefe ? 1 : 9);
					if (!chefe) e.setVelocity(Vec3d.ZERO);
				}
				Agenda.repetir(10, 10, i -> l.forEach(e -> {
					if (vale(e) && e.getWorld() == m) roda(m, ASTRAL, e.getPos(), 0.9, 6, i * 0.52, 2);
				}));
				Agenda.depois(100, () -> {
					if (!aqui(p, m)) return;
					som(m, "block.glass.break", p.getPos(), 0.5, 2);
					for (LivingEntity e : l) if (vale(e) && e.getWorld() == m) {
						onda(m, ASTRAL, e.getPos(), 2);
						ferir(p, e, d * 4);
					}
				});
			}
			// um martelo de luz cai onde ele mira
			case "paladino" -> {
				Vec3d c = ponto(p, 24);
				com.swordmasters.rede.Simbolos.mostrar(m, c, LUZ, "", 6);
				som(m, "block.beacon.activate", c, 1, 2);
				Agenda.repetir(14, 1, i -> {
					Vec3d q = c.add(0, (14 - i) * 0.9, 0);
					risco(m, LUZ, q, q.add(0, 4, 0), 0.4);
					risco(m, LUZ, q.add(-1.4, 0, 0), q.add(1.4, 0, 0), 0.4);
				});
				Agenda.depois(15, () -> {
					if (!aqui(p, m)) return;
					explosao(m, c);
					som(m, "block.anvil.land", c, 0.5, 2);
					estouro(p, m, LUZ, c, 7, d * 5, e -> empurrarDe(e, c, 0.6, 0.6));
					for (PlayerEntity q : aliados(p, 24)) q.heal(q.getMaxHealth() * 0.3f);
				});
			}
			// chama a atenção de todos, aguenta e devolve num terremoto
			case "bastiao" -> {
				som(m, "block.anvil.use", pos, 0.6, 2);
				ligar(p, "escudo", 8);
				onda(m, TERRA, pos, 12);
				for (LivingEntity e : perto(p, 14)) if (e instanceof MobEntity b) b.setTarget(p);
				Agenda.repetir(8, 20, i -> {
					if (!aqui(p, m)) return;
					roda(m, TERRA, p.getPos(), 1.3, 10, i * 0.3, 1);
					for (LivingEntity e : perto(p, 5)) ferir(p, e, d * 0.7);
				});
				Agenda.depois(160, () -> {
					if (!aqui(p, m)) return;
					Vec3d q = p.getPos();
					explosao(m, q);
					som(m, "entity.generic.explode", q, 0.6, 2);
					estouro(p, m, TERRA, q, 9, d * 3.5, e -> empurrarDe(e, q, 1, 0.7));
				});
			}
			// morcegos de sangue rodam por seis segundos, mordendo e trazendo vida
			case "vampiro" -> {
				som(m, "entity.bat.takeoff", pos, 0.6, 2);
				Agenda.repetir(24, 5, i -> {
					if (!aqui(p, m)) return;
					Vec3d q = p.getPos();
					for (int k = 0; k < 6; k++) {
						double g = i * 0.5 + k * 1.05, r = 2 + Math.sin(i * 0.7 + k) * 1.6;
						faisca(m, SANGUE, q.add(Math.cos(g) * r, 1.2 + Math.sin(g * 2) * 0.6, Math.sin(g) * r));
					}
					List<LivingEntity> l = preferir(perto(p, 9));
					for (LivingEntity e : primeiros(l, 3)) {
						risco(m, SANGUE, q.add(0, 1.4, 0), peito(e), 0.7);
						ferir(p, e, d * 0.55);
						p.heal(Math.max(1, p.getMaxHealth() * 0.012f));
					}
					if (i % 4 == 0) som(m, "entity.bat.loop", q, 1.2, 0.6);
				});
			}
			// troca um quinto da vida por uma explosão
			case "hemomante" -> {
				if (!p.isCreative()) p.setHealth(Math.max(1, p.getHealth() - p.getMaxHealth() * 0.2f));
				som(m, "entity.warden.heartbeat", pos, 0.8, 3);
				Agenda.repetir(6, 2, i -> roda(m, SANGUE, p.getPos(), 5 - i * 0.8, 14, i * 0.3, 1));
				Agenda.depois(13, () -> {
					if (!aqui(p, m)) return;
					Vec3d q = p.getPos();
					explosao(m, q);
					som(m, "entity.warden.sonic_boom", q, 1.3, 1);
					estouro(p, m, SANGUE, q, 9, d * 5.5, e -> {
						efeito(e, StatusEffects.WITHER, 6, 2);
						empurrarDe(e, q, 0.8, 0.4);
					});
				});
			}
			// ergue um estandarte: soldados lutam ao lado e todos ficam mais fortes
			case "comandante" -> {
				som(m, "event.raid.horn", pos, 0.9, 3);
				ligar(p, "eterno", 12);
				Monarcas.erguer(p, m, 4, null);
				Vec3d c = pos;
				Agenda.repetir(12, 20, i -> {
					if (!aqui(p, m)) return;
					risco(m, VAZIO, c, c.add(0, 4, 0), 0.5);
					roda(m, VAZIO, c, 6, 20, i * 0.15, 0.4);
					for (PlayerEntity q : aliados(p, 24)) if (q.getPos().distanceTo(c) < 7) ligar(q, "grito", 1.6);
					for (LivingEntity e : perto(m, c, 6.5)) ferir(p, e, d * 0.5);
				});
			}
			// trinta lâminas caem sobre a área
			default -> {
				Vec3d c = ponto(p, 28);
				com.swordmasters.rede.Simbolos.mostrar(m, c, VAZIO, "", 7);
				som(m, "entity.evoker.prepare_summon", pos, 1.3, 2);
				Agenda.depois(8, () -> Agenda.repetir(15, 4, i -> {
					if (!aqui(p, m)) return;
					for (int k = 0; k < 2; k++) {
						double g = p.getRandom().nextDouble() * 6.28, r = Math.sqrt(p.getRandom().nextDouble()) * 6.5;
						Vec3d q = c.add(Math.cos(g) * r, 0, Math.sin(g) * r);
						risco(m, k == 0 ? VAZIO : ASTRAL, q.add(0.6, 8, 0.6), q, 0.6);
					}
					som(m, "item.trident.hit_ground", c, 1.3 + i % 3 * 0.15, 1);
					for (LivingEntity e : perto(m, c, 7)) {
						e.timeUntilRegen = 0;
						ferir(p, e, d * 0.45);
					}
				}));
			}
		}
		return true;
	}

	public static void limpar() {
		VISTO.clear();
		SEGUIDAS.clear();
		Arqueira.limpar();
		Lutador.limpar();
	}
}
