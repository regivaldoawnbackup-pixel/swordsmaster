package com.swordmasters.classe;

import com.swordmasters.Agenda;
import com.swordmasters.Barra;
import com.swordmasters.Elemento;
import com.swordmasters.Mana;
import com.swordmasters.SwordMasters;
import com.swordmasters.monstro.Companheiro;
import com.swordmasters.monstro.DragaoAlado;
import com.swordmasters.monstro.Monstro;
import com.swordmasters.monstro.Monstros;
import com.swordmasters.monstro.Soldado;
import com.swordmasters.nivel.Ficha;
import com.swordmasters.nivel.Missoes;
import com.swordmasters.nivel.Niveis;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static com.swordmasters.classe.Alvos.*;
import static com.swordmasters.Elemento.*;
import static com.swordmasters.Util.*;

/** Os quatro companheiros: domar, chamar, evoluir, lutar e montar. */
public final class Companheiros {
	/** dano = base + por * nível; dura = quantas vezes mais ele aguenta; seg = recarga de cada habilidade (0 = sempre ativa). */
	public record Pet(String id, Elemento cor, float base, float por, float dura, float duraPor, Map<String, Float> b, Map<String, Float> fixo, String som, int[] seg) {
		public float dano(int n) {
			return base + por * n;
		}

		public Text nome() {
			return Classes.tr("pet." + id);
		}

		/** Bônus para o dono: três vezes maior no nível 50. */
		public Map<String, Float> bonus(int n) {
			Map<String, Float> o = new HashMap<>(fixo);
			b.forEach((k, v) -> o.put(k, Math.round(v * (1 + n / 25f) * 10) / 10f));
			return o;
		}
	}

	private static final class Fora {
		final Soldado e;
		final String k;
		final long[] volta = new long[3];
		final long desde = Agenda.agora();
		long sopro;

		Fora(Soldado e, String k) {
			this.e = e;
			this.k = k;
		}
	}

	public static final int MAX = 50, MONTA = 50, DESCANSO = 60;
	public static final int[] ABRE = {1, 10, 25, 50};
	public static final List<Pet> LISTA = List.of(
			new Pet("lobo", GELO, 10, 1.2f, 1, 0.1f, Map.of("critico", 3f), Map.of("veloz", 1f), "entity.wolf.growl", new int[]{0, 14, 9}),
			new Pet("fenix", FOGO, 8, 1, 1, 0.08f, Map.of("regen", 0.4f), Map.of("semfogo", 1f), "entity.blaze.shoot", new int[]{0, 20, 12}),
			new Pet("golem", ASTRAL, 12, 0.9f, 2, 0.2f, Map.of("defesa", 4f, "espinhos", 5f), Map.of(), "entity.iron_golem.hurt", new int[]{0, 12, 40}),
			new Pet("dragao", DRAGAO, 14, 1.6f, 1, 0.12f, Map.of("dano", 5f, "mana", 10f), Map.of(), "entity.ender_dragon.growl", new int[]{0, 9, 16, 0}));
	private static final Map<String, String> DOMAVEIS = Map.of("lobo_gelo", "lobo", "fenix", "fenix", "golem_cristal", "golem");
	private static final Map<UUID, Fora> FORA = new HashMap<>();
	private static final Map<String, Long> CANSADOS = new HashMap<>();
	/** Dano da habilidade que está acontecendo agora; 0 = golpe comum. */
	private static float forcado;

	private Companheiros() {}

	public static Pet de(String id) {
		for (Pet x : LISTA) if (x.id.equals(id)) return x;
		return null;
	}

	/** XP para sair do nível n. */
	public static int custo(int n) {
		return 30 + 15 * n;
	}

	public static Text placa(Ficha f, String k) {
		Ficha.Amigo a = f.pets.get(k);
		return Classes.tr("pet.placa", a == null || a.nome.isEmpty() ? de(k).nome() : Text.literal(a.nome), a == null ? 1 : a.nivel).withColor(k.equals("dragao") ? 0xB07CF0 : de(k).cor.cor);
	}

	private static int nivel(PlayerEntity p, String k) {
		Ficha.Amigo a = Niveis.de(p).pets.get(k);
		return a == null ? 1 : a.nivel;
	}

	/** O companheiro que está fora, ou null. */
	public static Soldado fora(PlayerEntity p) {
		Fora f = FORA.get(p.getUuid());
		return f != null && vale(f.e) ? f.e : null;
	}

	public static Map<String, Float> bonus(PlayerEntity p) {
		Fora f = FORA.get(p.getUuid());
		return f == null || !vale(f.e) ? Map.of() : de(f.k).bonus(nivel(p, f.k));
	}

	// ---------- Chamar e guardar ----------
	private static void aparecer(PlayerEntity p, ServerWorld m, String k) {
		double g = p.getRandom().nextDouble() * 6.28;
		if (!(Monstros.TIPOS.get("pet_" + k).create(m) instanceof Companheiro e)) return;
		Vec3d q = p.getPos().add(Math.cos(g) * 1.5, 0.3, Math.sin(g) * 1.5);
		if (!m.isSpaceEmpty(e, e.getDimensions(e.getPose()).getBoxAt(q))) q = p.getPos();
		e.dono = p;
		e.ate = Long.MAX_VALUE;
		e.setCustomName(placa(Niveis.de(p), k));
		e.setCustomNameVisible(true);
		e.refreshPositionAndAngles(q.x, q.y, q.z, p.getYaw(), 0);
		m.spawnEntity(e);
		roda(m, de(k).cor, q, 1, 8, 0, 0.5);
		FORA.put(p.getUuid(), new Fora(e, k));
	}

	public static void chamar(PlayerEntity p, String k) {
		Ficha f = Niveis.de(p);
		if (!f.pets.containsKey(k) || !(p.getWorld() instanceof ServerWorld m)) return;
		long falta = CANSADOS.getOrDefault(p.getUuid() + k, 0L) - Agenda.agora();
		if (falta > 0) {
			avisar(p, "pet_descansa", de(k).nome(), (falta + 19) / 20);
			return;
		}
		guardar(p, false);
		f.petAtivo = f.petUltimo = k;
		aparecer(p, m, k);
		som(m, de(k).som, p.getPos(), 1.4, 1);
		avisar(p, "pet_veio", placa(f, k));
		Niveis.salvar(p);
	}

	public static void guardar(PlayerEntity p, boolean avisa) {
		Ficha f = Niveis.de(p);
		if (avisa && !f.petAtivo.isEmpty()) avisar(p, "pet_foi");
		f.petAtivo = "";
		sumir(p.getUuid());
		Niveis.salvar(p);
	}

	private static void sumir(UUID id) {
		Fora f = FORA.remove(id);
		if (f == null || f.e.isRemoved()) return;
		if (f.e.getWorld() instanceof ServerWorld m) roda(m, de(f.k).cor, f.e.getPos(), 0.8, 6, 0, 0.5);
		f.e.discard();
	}

	/** Botão do painel. */
	public static void pedir(PlayerEntity p, int i, boolean montar) {
		if (i < 0 || i >= LISTA.size()) return;
		String k = LISTA.get(i).id;
		if (montar) montar(p);
		else if (Niveis.de(p).petAtivo.equals(k)) guardar(p, true);
		else chamar(p, k);
	}

	static boolean apitar(PlayerEntity p, ServerWorld m) {
		Fora x = FORA.get(p.getUuid());
		if (x != null && x.e instanceof DragaoAlado && p.getVehicle() == x.e) return soprar(p, m, x);
		Ficha f = Niveis.de(p);
		if (f.pets.isEmpty()) {
			avisar(p, "pet_nenhum");
			return false;
		}
		som(m, "block.note_block.flute", p.getPos(), 1.4, 1);
		if (!f.petAtivo.isEmpty()) guardar(p, true);
		else chamar(p, f.pets.containsKey(f.petUltimo) ? f.petUltimo : f.pets.keySet().iterator().next());
		return true;
	}

	public static void batizar(PlayerEntity p, Companheiro e, String nome) {
		Ficha f = Niveis.de(p);
		Ficha.Amigo a = f.pets.get(e.qual);
		if (a == null) return;
		a.nome = nome.replaceAll("§.", "").strip();
		if (a.nome.length() > 20) a.nome = a.nome.substring(0, 20);
		e.setCustomName(placa(f, e.qual));
		Niveis.salvar(p);
	}

	// ---------- Evoluir ----------
	/** O companheiro fora ganha metade do XP de cada monstro. */
	public static void ganharJunto(PlayerEntity p, double xp) {
		Fora f = FORA.get(p.getUuid());
		if (f != null && vale(f.e)) ganhar(p, f.k, xp / 2);
	}

	private static void ganhar(PlayerEntity p, String k, double xp) {
		Ficha f = Niveis.de(p);
		Ficha.Amigo a = f.pets.get(k);
		if (a == null || a.nivel >= MAX) return;
		int antes = a.nivel;
		a.xp += (int) Math.round(xp);
		while (a.nivel < MAX && a.xp >= custo(a.nivel)) a.xp -= custo(a.nivel++);
		if (a.nivel >= MAX) a.xp = 0;
		if (a.nivel != antes) {
			Fora x = FORA.get(p.getUuid());
			if (x != null && x.k.equals(k) && vale(x.e)) {
				x.e.setCustomName(placa(f, k));
				roda((ServerWorld) x.e.getWorld(), LUZ, x.e.getPos(), 0.9, 10, 0, 0.5);
			}
			avisar(p, "pet_subiu", de(k).nome(), a.nivel);
			if (a.nivel >= 10) f.fez.add("pet10");
			if (a.nivel >= MAX) f.fez.add("pet50");
		}
		Niveis.salvar(p);
	}

	// ---------- Domar ----------
	static void receber(PlayerEntity p, String k) {
		Ficha f = Niveis.de(p);
		f.fez.add("pet");
		if (f.pets.containsKey(k)) {
			ganhar(p, k, 300);
			avisar(p, "pet_ja");
			return;
		}
		boolean primeiro = f.pets.isEmpty();
		f.pets.put(k, new Ficha.Amigo());
		if (primeiro) p.getInventory().offerOrDrop(new ItemStack(Registries.ITEM.get(SwordMasters.id("apito_almas"))));
		Monarcas.titulo(p, de(k).nome(), Classes.tr("aviso.pet_novo"), k.equals("lobo") ? "inverno" : k.equals("fenix") ? "cinzas" : k.equals("golem") ? "arcano" : "assassino");
		CANSADOS.remove(p.getUuid() + k);
		chamar(p, k);
	}

	/** Usar o Laço das Almas; true gasta o item. */
	static boolean lacar(PlayerEntity p, ServerWorld m) {
		Vec3d olho = p.getEyePos(), v = p.getRotationVector();
		List<Monstro> l = m.getEntitiesByClass(Monstro.class, p.getBoundingBox().expand(9), e -> vale(e) && DOMAVEIS.containsKey(e.especie.id()) && p.canSee(e)
				&& peito(e).subtract(olho).normalize().dotProduct(v) > 0.8);
		l.sort(Comparator.comparingDouble(e -> e.squaredDistanceTo(p)));
		if (l.isEmpty()) {
			avisar(p, "pet_mire");
			return false;
		}
		Monstro e = l.get(0);
		float parte = e.getHealth() / e.getMaxHealth();
		if (parte > 0.5f) {
			avisar(p, "pet_forte", (int) Math.ceil(parte * 100));
			return false;
		}
		double chance = 0.35 + (1 - parte / 0.5) * 0.6;
		risco(m, VAZIO, olho.add(0, -0.3, 0), peito(e), 0.8);
		if (p.getRandom().nextDouble() > chance) {
			som(m, "entity.item.break", e.getPos(), 0.8, 1);
			avisar(p, "pet_soltou", Math.round(chance * 100));
			return true;
		}
		roda(m, LUZ, e.getPos(), 1.2, 16, 0, 0.6);
		String k = DOMAVEIS.get(e.especie.id());
		e.discard();
		receber(p, k);
		return true;
	}

	// ---------- Combate ----------
	public static float dano(Companheiro e) {
		return forcado > 0 || e.dono == null ? Math.max(forcado, 1) : (float) (de(e.qual).dano(nivel(e.dono, e.qual)) * Passivas.comando(Niveis.de(e.dono)));
	}

	/** Quantas vezes mais ele aguenta que a vida que aparece. */
	public static float dura(Companheiro e) {
		Pet x = de(e.qual);
		return e.dono == null ? 1 : x.dura + x.duraPor * nivel(e.dono, e.qual);
	}

	private static void ferir(Soldado e, LivingEntity a, double n) {
		if (!vale(e) || !vale(a)) return;
		if (e instanceof Companheiro) {
			forcado = (float) n;
			a.damage(e.getDamageSources().mobAttack(e), (float) n);
			forcado = 0;
		} else if (e.dono != null) Alvos.ferir(e.dono, a, n); // o sopro montado conta como golpe do dono
	}

	public static void caiu(Companheiro e) {
		if (e.dono == null) return;
		Fora f = FORA.get(e.dono.getUuid());
		if (f == null || f.e != e) return;
		FORA.remove(e.dono.getUuid());
		CANSADOS.put(e.dono.getUuid() + e.qual, Agenda.agora() + DESCANSO * 20);
		avisar(e.dono, "pet_caiu", de(e.qual).nome(), DESCANSO);
	}

	private static List<LivingEntity> monstros(ServerWorld m, Vec3d pos, double raio) {
		List<LivingEntity> l = perto(m, pos, raio);
		l.removeIf(e -> !(e instanceof Monster));
		return l;
	}

	/** Uma habilidade; false se não era hora. */
	private static boolean usar(String qual, PlayerEntity p, Companheiro e, ServerWorld m, double d, List<LivingEntity> l) {
		Vec3d o = e.getPos();
		switch (qual) {
			case "lobo1" -> {
				if (l.isEmpty() || l.get(0).distanceTo(e) > 6) return false;
				som(m, "entity.wolf.howl", o, 1, 1.5);
				onda(m, GELO, o, 6);
				for (LivingEntity q : monstros(m, o, 6)) {
					ferir(e, q, d * 0.9);
					efeito(q, StatusEffects.SLOWNESS, 4, 3);
				}
			}
			case "lobo2" -> {
				if (l.isEmpty()) return false;
				for (int i = 0; i < Math.min(3, l.size()); i++) {
					LivingEntity q = l.get(i);
					Agenda.depois(1 + i * 8, () -> {
						if (!vale(e) || !vale(q)) return;
						e.requestTeleport(q.getX(), q.getY() + 0.1, q.getZ());
						roda(m, GELO, q.getPos(), 1, 8, 0, 0.5);
						som(m, "entity.phantom.bite", q.getPos(), 0.9, 1);
						ferir(e, q, d * 1.8);
					});
				}
			}
			case "fenix1" -> {
				if (p.getHealth() > p.getMaxHealth() / 2) return false;
				p.heal(6 + nivel(p, "fenix") * 0.4f);
				efeito(p, StatusEffects.REGENERATION, 4, 1);
				roda(m, LUZ, p.getPos(), 1, 14, 0, 0.8);
				som(m, "item.totem.use", p.getPos(), 1.8, 0.5);
				avisar(p, "pet_curou");
			}
			case "fenix2" -> {
				if (l.isEmpty()) return false;
				for (int i = 0; i < 3; i++) {
					LivingEntity q = l.get(i % l.size());
					Agenda.depois(1 + i * 10, () -> {
						if (!vale(e) || !vale(q)) return;
						Vec3d c = q.getPos();
						risco(m, FOGO, c.add(0, 5, 0), c, 1);
						explosao(m, c);
						som(m, "entity.generic.explode", c, 1.5, 0.5);
						for (LivingEntity x : monstros(m, c, 2.6)) {
							ferir(e, x, d * 1.3);
							queimar(x, 4);
						}
					});
				}
			}
			case "golem1" -> {
				if (l.isEmpty() || l.get(0).distanceTo(e) > 5) return false;
				som(m, "item.mace.smash_ground_heavy", o, 1.1, 1);
				onda(m, ASTRAL, o, 5);
				for (LivingEntity q : monstros(m, o, 5)) {
					ferir(e, q, d * 1.1);
					efeito(q, StatusEffects.SLOWNESS, 2, 6);
				}
			}
			case "golem2" -> {
				if (l.isEmpty()) return false;
				for (PlayerEntity q : aliados(p, 10)) {
					efeito(q, StatusEffects.ABSORPTION, 20, nivel(p, "golem") / 15);
					roda(m, ASTRAL, q.getPos(), 1, 12, 0, 0.8);
				}
				som(m, "block.beacon.activate", p.getPos(), 1.6, 0.6);
			}
			case "dragao1" -> {
				if (l.isEmpty() || l.get(0).distanceTo(e) > 10) return false;
				linha(e, m, o.add(0, 0.6, 0), peito(l.get(0)).subtract(o.add(0, 0.6, 0)).normalize(), 9, 1.2, 1.9, 0, d * 1.4, 1);
				som(m, "entity.ender_dragon.growl", o, 1.8, 0.7);
			}
			case "dragao2" -> {
				if (l.isEmpty()) return false;
				LivingEntity q = l.stream().max(Comparator.comparingDouble(LivingEntity::getHealth)).orElseThrow();
				som(m, "entity.ender_dragon.flap", o, 1.2, 1.5);
				efeitoOculto(e, StatusEffects.LEVITATION, 0.4, 6);
				Agenda.depois(12, () -> {
					if (!vale(e) || !vale(q)) return;
					Vec3d c = q.getPos();
					e.requestTeleport(c.x, c.y + 0.5, c.z);
					onda(m, DRAGAO, c, 4);
					explosao(m, c);
					som(m, "entity.generic.explode", c, 1.1, 0.8);
					for (LivingEntity x : monstros(m, c, 4)) {
						ferir(e, x, d * 2.2);
						empurrarDe(x, c, 0.7, 0.3);
					}
				});
			}
			default -> {
				return false;
			}
		}
		return true;
	}

	/** Fogo que avança em linha reta, ferindo cada um uma vez. */
	private static void linha(Soldado e, ServerWorld m, Vec3d o, Vec3d v, int passos, double cada, double raio, double abre, double d, int ritmo) {
		Set<LivingEntity> ja = new HashSet<>();
		for (int k = 1; k <= passos; k++) {
			int i = k;
			Agenda.depois(1 + i / ritmo, () -> {
				if (!vale(e)) return;
				Vec3d q = o.add(v.multiply(i * cada));
				roda(m, i % 2 == 0 ? FOGO : DRAGAO, q.add(0, -0.5, 0), 0.4 + i * 0.08, 4, i, 0.5);
				m.spawnParticles(net.minecraft.particle.ParticleTypes.FLAME, q.x, q.y, q.z, 3, 0.25, 0.25, 0.25, 0.02);
				for (LivingEntity x : monstros(m, q, raio + i * abre)) {
					if (!ja.add(x)) continue;
					ferir(e, x, d);
					queimar(x, 5);
				}
			});
		}
	}

	// ---------- Acompanhar ----------
	/** Uma vez por segundo. */
	public static void cuidar(PlayerEntity p) {
		Ficha f = Niveis.de(p);
		if (f.petAtivo.isEmpty() || !(p.getWorld() instanceof ServerWorld m)) return;
		Fora x = FORA.get(p.getUuid());
		if (x != null && x.e instanceof DragaoAlado) {
			if (x.e.hasPassenger(p) || Agenda.agora() - x.desde < 30) return;
			// desceu: o dragão volta a ser filhote e você cai devagar
			sumir(p.getUuid());
			if (!p.isOnGround()) efeitoOculto(p, StatusEffects.SLOW_FALLING, 15, 0);
			return;
		}
		if (x == null || !vale(x.e) || x.e.dono != p || x.e.getWorld() != m) {
			sumir(p.getUuid());
			if (p.isAlive() && !p.isSpectator() && CANSADOS.getOrDefault(p.getUuid() + f.petAtivo, 0L) <= Agenda.agora()) aparecer(p, m, f.petAtivo);
			return;
		}
		if (!(x.e instanceof Companheiro e)) return;
		List<LivingEntity> l = monstros(m, e.getPos(), 12);
		l.removeIf(q -> !e.canSee(q));
		if (l.isEmpty()) e.heal(4); // longe do perigo, se recupera
		Pet pet = de(x.k);
		int nivel = nivel(p, x.k);
		for (int i = 1; i < 3; i++) {
			if (nivel < ABRE[i] || x.volta[i] > Agenda.agora() || !usar(x.k + i, p, e, m, pet.dano(nivel), l)) continue;
			com.swordmasters.rede.Simbolos.lancar(e, pet.cor, "pet_" + x.k + "_" + i, 1.6);
			x.volta[i] = Agenda.agora() + pet.seg[i] * 20L;
			break; // uma por vez
		}
	}

	// ---------- Montar no dragão ----------
	public static boolean podeMontar(PlayerEntity p, Ficha f) {
		return f.pets.containsKey("dragao") && (f.pets.get("dragao").nivel >= MONTA || p.isCreative());
	}

	public static void montar(PlayerEntity p) {
		Ficha f = Niveis.de(p);
		if (!podeMontar(p, f) || !(p.getWorld() instanceof ServerWorld m) || p.hasVehicle()) return;
		if (!(Monstros.TIPOS.get("pet_dragao_alado").create(m) instanceof DragaoAlado e)) return;
		if (!m.isSpaceEmpty(e, e.getDimensions(e.getPose()).getBoxAt(p.getPos().add(0, 0.6, 0)).contract(0.3)) || !m.isAir(BlockPos.ofFloored(p.getPos()).up(3))) {
			avisar(p, "pet_teto");
			return;
		}
		guardar(p, false);
		f.petAtivo = f.petUltimo = "dragao";
		e.dono = p;
		e.ate = Long.MAX_VALUE;
		e.setCustomName(placa(f, "dragao"));
		e.refreshPositionAndAngles(p.getX(), p.getY() + 0.6, p.getZ(), p.getYaw(), 0);
		m.spawnEntity(e);
		FORA.put(p.getUuid(), new Fora(e, "dragao"));
		roda(m, DRAGAO, e.getPos(), 2.5, 24, 0, 0.6);
		som(m, "entity.ender_dragon.growl", e.getPos(), 1.1, 1);
		Agenda.depois(2, () -> {
			if (vale(p) && vale(e)) p.startRiding(e, true);
		});
		Barra.avisar(p, Classes.tr("aviso.pet_voo").formatted(Formatting.LIGHT_PURPLE));
		f.fez.add("montou");
		Niveis.salvar(p);
	}

	private static boolean soprar(PlayerEntity p, ServerWorld m, Fora x) {
		if (x.sopro > Agenda.agora()) return false;
		if (!p.isCreative() && Mana.de(p) < 15) {
			avisar(p, "sem_sopro");
			return false;
		}
		if (!p.isCreative()) Mana.somar(p, -15);
		x.sopro = Agenda.agora() + 50;
		Vec3d v = p.getRotationVector(), o = p.getEyePos().add(v.multiply(3)).add(0, -0.5, 0);
		som(m, "entity.ender_dragon.growl", o, 1.5, 1);
		linha(x.e, m, o, v, 22, 1, 1.6, 0.09, de("dragao").dano(nivel(p, "dragao")) * 1.6, 2);
		return true;
	}

	public static void esquecer(UUID id) {
		sumir(id);
	}

	public static void limpar() {
		FORA.clear();
		CANSADOS.clear();
	}
}
