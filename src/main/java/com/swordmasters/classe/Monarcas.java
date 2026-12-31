package com.swordmasters.classe;

import com.swordmasters.Agenda;
import com.swordmasters.Combate;
import com.swordmasters.Elemento;
import com.swordmasters.Poderes;
import com.swordmasters.SwordMasters;
import com.swordmasters.monstro.Monstros;
import com.swordmasters.monstro.Soldado;
import com.swordmasters.nivel.Ficha;
import com.swordmasters.nivel.Niveis;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.s2c.play.SubtitleS2CPacket;
import net.minecraft.network.packet.s2c.play.TitleFadeS2CPacket;
import net.minecraft.network.packet.s2c.play.TitleS2CPacket;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.Registries;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Difficulty;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static com.swordmasters.classe.Alvos.*;
import static com.swordmasters.classe.Estados.*;
import static com.swordmasters.Elemento.*;
import static com.swordmasters.Util.*;

/** Escolha de classe, sorteio pago do monarca, provação, fenda e as habilidades dos monarcas. */
public final class Monarcas {
	private static final int VIDA_SOLDADO = 60;
	private static final Map<UUID, List<Soldado>> TROPAS = new HashMap<>();

	private Monarcas() {}

	// ---------- Classe ----------
	/** O jogador escolheu no painel: primeiro uma das quatro bases; a segunda classe exige a provação e pode ser qualquer uma das 8. */
	public static void escolherClasse(PlayerEntity p, int i, boolean segunda) {
		Ficha f = Niveis.de(p);
		if (segunda ? !f.segunda.isEmpty() : !f.classe.isEmpty()) {
			com.swordmasters.Util.avisar(p, "classe_fixa");
			return;
		}
		if (i == -1) { // o destino escolhe
			if (!segunda) i = Classes.TODAS.indexOf(Caminhos.BASES.get(p.getRandom().nextInt(Caminhos.BASES.size())));
			else do i = p.getRandom().nextInt(Classes.LISTA.size()); while (Classes.LISTA.get(i).equals(f.classe));
		}
		if (i < 0 || i >= (segunda ? Classes.LISTA : Classes.TODAS).size()) return;
		String c = Classes.TODAS.get(i);
		if (!segunda && !Caminhos.ehBase(c)) return;
		if (segunda && (!Classes.provou(f) || c.equals(f.classe))) return;
		if (segunda) f.segunda = c;
		else {
			f.classe = c;
			if (f.segunda.equals(c)) f.segunda = "";
		}
		f.ativa[segunda ? 1 : 0] = 0;
		f.ajustar();
		titulo(p, Classes.nome(c), Classes.tr("classe." + c + ".resumo"), c);
		if (p.getWorld() instanceof ServerWorld m) {
			onda(m, Classes.cor(c), p.getPos(), 6);
			som(m, "entity.player.levelup", p.getPos(), 0.8, 1);
		}
		presente(p, f, c);
		itens(p, f);
	}

	/** Cada classe entrega a arma dela uma vez. */
	static void presente(PlayerEntity p, Ficha f, String c) {
		if (!f.fez.add("kit_" + c)) return;
		p.getInventory().offerOrDrop(pilha(Magia.arma(c)));
		Caminhos.presente(p, c);
	}

	static ItemStack pilha(String id) {
		return new ItemStack(Registries.ITEM.get(SwordMasters.id(id)));
	}

	private static void dar(PlayerEntity p, String id, String aviso) {
		Item i = Registries.ITEM.get(SwordMasters.id(id));
		if (p.getInventory().containsAny(s -> s.isOf(i))) return;
		p.getInventory().offerOrDrop(new ItemStack(i));
		if (aviso != null) p.sendMessage(Classes.tr("aviso." + aviso).formatted(Formatting.LIGHT_PURPLE), false);
	}

	/** Entrega o Cálice e a Chave a quem já pode usar. */
	private static void itens(PlayerEntity p, Ficha f) {
		if (!f.classe.isEmpty() && f.nivel >= Classes.PROVA && !f.fez.contains("arauto") && f.fez.add("deu_calice")) dar(p, "calice_graal", "calice");
		if (!f.monarca.isEmpty() && f.nivel >= Classes.CHAVE && !Classes.venceu(f) && f.fez.add("deu_chave_" + f.monarca)) dar(p, "chave_monarca", "chave");
	}

	/** Botão do painel, para quem perdeu o item. */
	public static void pedirItem(PlayerEntity p, boolean chave) {
		Ficha f = Niveis.de(p);
		if (chave && !f.monarca.isEmpty() && f.nivel >= Classes.CHAVE && !Classes.venceu(f)) dar(p, "chave_monarca", "chave");
		if (!chave && !f.classe.isEmpty() && f.nivel >= Classes.PROVA && !f.fez.contains("arauto")) dar(p, "calice_graal", "calice");
	}

	// ---------- Sorteio ----------
	/** O item que paga a tentativa. */
	public static final String COROA = "coroa_vazia";
	private static final int SORTE = 25, SOBE = 10, TETO = 75;

	/** Chance da próxima Coroa Vazia, em %: cada tentativa que falha deixa a seguinte melhor, mas nunca certa. */
	public static int chance(Ficha f) {
		int n = 0;
		while (f.fez.contains("coroa_" + (n + 1))) n++;
		return Math.min(TETO, SORTE + SOBE * n);
	}

	/** Gasta uma Coroa Vazia e sorteia se algum monarca aceita o jogador. */
	public static boolean tentar(PlayerEntity p) {
		Ficha f = Niveis.de(p);
		if (!(p.getWorld() instanceof ServerWorld m) || !vale(p) || p.isSpectator() || ligado(p, "coroa")) return false;
		if (!f.monarca.isEmpty() || f.classe.isEmpty() || f.nivel < Classes.CHAVE) {
			avisar(p, !f.monarca.isEmpty() ? "coroa_tem" : f.classe.isEmpty() ? "coroa_classe" : "coroa_nivel");
			return false;
		}
		Item i = Registries.ITEM.get(SwordMasters.id(COROA));
		if (!p.isCreative() && p.getInventory().remove(s -> s.isOf(i), 1, p.playerScreenHandler.getCraftingInput()) < 1) {
			avisar(p, "sem_coroa");
			return false;
		}
		int chance = chance(f);
		boolean veio = p.getRandom().nextInt(100) < chance;
		String k = Classes.MONARCAS.get(p.getRandom().nextInt(Classes.MONARCAS.size()));
		// o resultado já vale agora: sair no meio da animação não muda a sorte nem devolve a coroa
		if (veio) {
			f.monarca = k;
			f.dom = false;
			f.fenda = null;
		} else {
			int n = 1;
			while (!f.fez.add("coroa_" + n)) n++;
		}
		Niveis.salvar(p);
		ligar(p, "coroa", 4);
		avisar(p, "coroa_gira");
		som(m, "block.beacon.activate", p.getPos(), 0.6, 2);
		int de = p.getRandom().nextInt(10);
		// os dez tronos giram em volta, cada vez mais devagar
		int[] quando = {1, 4, 7, 10, 14, 18, 23, 28, 34, 41, 49};
		for (int j = 0; j < quando.length; j++) {
			int n = j;
			Agenda.depois(quando[j], () -> {
				if (!aqui(p, m)) return;
				String t = Classes.MONARCAS.get((de + n) % 10);
				roda(m, Classes.cor(t), p.getPos(), 1.6, 14, n, 0.2 + n * 0.18);
				double g = n * 0.6283;
				risco(m, Classes.cor(t), p.getPos().add(Math.cos(g) * 3, 0.1, Math.sin(g) * 3), p.getPos().add(Math.cos(g) * 3, 3, Math.sin(g) * 3), 0.4);
				som(m, "block.note_block.bell", p.getPos(), 0.6 + n * 0.1, 1);
			});
		}
		Agenda.depois(62, () -> {
			if (!vale(p) || !(p.getWorld() instanceof ServerWorld w)) return;
			if (veio) {
				itens(p, f);
				Niveis.salvar(p);
				chegou(p, w, k);
				return;
			}
			titulo(p, Classes.tr("aviso.coroa_nao"), Classes.tr("aviso.coroa_nao.sub", chance(f)), "assassino");
			som(w, "block.beacon.deactivate", p.getPos(), 0.7, 2);
			onda(w, SOMBRA, p.getPos(), 4);
		});
		return true;
	}

	public static void virar(PlayerEntity p, Ficha f, boolean dom) {
		String k = Classes.MONARCAS.get(p.getRandom().nextInt(Classes.MONARCAS.size()));
		f.monarca = k;
		f.dom = dom;
		f.fenda = null;
		itens(p, f);
		if (p.getWorld() instanceof ServerWorld m) chegou(p, m, k);
	}

	private static void chegou(PlayerEntity p, ServerWorld m, String k) {
		titulo(p, Classes.nome(k), Classes.tr("aviso.monarca.sub"), k);
		som(m, "item.totem.use", p.getPos(), 0.7, 1);
		onda(m, Classes.cor(k), p.getPos(), 12);
		Agenda.repetir(16, 3, i -> {
			if (aqui(p, m)) roda(m, Classes.cor(k), p.getPos(), 1.4, 4, i * 0.4, i * 0.15);
		});
		if (p.getServer() != null) p.getServer().getPlayerManager().broadcast(Classes.tr("aviso.monarca", p.getName(), Classes.nome(k)).formatted(Formatting.LIGHT_PURPLE), false);
	}

	public static void subiu(PlayerEntity p, Ficha f, int antes) {
		itens(p, f);
		if (antes < Classes.MONARCA && f.nivel >= Classes.MONARCA && Classes.venceu(f)) Agenda.depois(65, () -> titulo(p, Classes.nome(f.monarca), Classes.tr("aviso.poderes"), f.monarca));
		Niveis.salvar(p);
	}

	/** Chefe derrotado: conta para a provação e para o monarca. */
	public static void derrotou(PlayerEntity p, String chefe) {
		Ficha f = Niveis.de(p);
		if (chefe.equals("arauto") && f.nivel >= Classes.PROVA && !f.classe.isEmpty()) {
			tirar(p, "calice_graal");
			if (f.segunda.isEmpty()) {
				titulo(p, Classes.tr("aviso.prova_titulo"), Classes.tr("aviso.prova_sub"), "guardiao");
				p.sendMessage(Classes.tr("aviso.prova_vencida", Text.keybind("key.swordmasters.painel")).formatted(Formatting.GOLD), false);
			}
		}
		if (!f.monarca.isEmpty() && chefe.equals("guarda_" + f.monarca)) {
			tirar(p, "chave_monarca");
			f.fenda = null;
			titulo(p, Classes.nome(f.monarca), Classes.tr(f.nivel >= Classes.MONARCA ? "aviso.poderes" : "aviso.despertou"), f.monarca);
		}
		Niveis.salvar(p);
	}

	private static void tirar(PlayerEntity p, String id) {
		Item i = Registries.ITEM.get(SwordMasters.id(id));
		p.getInventory().remove(s -> s.isOf(i), -1, p.playerScreenHandler.getCraftingInput());
	}

	static void titulo(PlayerEntity p, Text t, Text sub, String cor) {
		if (!(p instanceof ServerPlayerEntity s) || s.networkHandler == null) return;
		s.networkHandler.sendPacket(new TitleFadeS2CPacket(5, 50, 12));
		s.networkHandler.sendPacket(new SubtitleS2CPacket(sub.copy().formatted(Formatting.YELLOW)));
		s.networkHandler.sendPacket(new TitleS2CPacket(t.copy().withColor(Classes.cor(cor).cor)));
	}

	// ---------- Provação e fenda ----------
	/** Usar o Cálice da Provação. */
	static boolean provar(PlayerEntity p, ServerWorld m) {
		Ficha f = Niveis.de(p);
		if (f.nivel < Classes.PROVA || f.classe.isEmpty()) avisar(p, "prova_nivel");
		else if (f.fez.contains("arauto")) avisar(p, "prova_feita");
		else if (m.getDifficulty() == Difficulty.PEACEFUL || Monstros.temPerto(m, "arauto", p.getBlockPos())) avisar(p, "selo.agora_nao");
		else {
			Vec3d v = plana(p).multiply(9);
			BlockPos onde = p.getBlockPos().add((int) v.x, 0, (int) v.z);
			if (m.getRegistryKey() != World.NETHER) onde = topo(m, onde);
			if (Math.abs(onde.getY() - p.getY()) > 8) onde = p.getBlockPos();
			Monstros.chamar(m, "arauto", onde, p.getYaw() + 180);
			onda(m, LUZ, Vec3d.ofBottomCenter(onde), 8);
			avisar(p, "prova");
			return true;
		}
		return false;
	}

	private static BlockPos topo(ServerWorld m, BlockPos q) {
		return m.getTopPosition(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, q);
	}

	/** Usar a Chave da Fenda: mostra o caminho; perto da fenda, chama o guardião. */
	static boolean chave(PlayerEntity p, ServerWorld m) {
		Ficha f = Niveis.de(p);
		if (f.monarca.isEmpty()) avisar(p, "sem_monarca");
		else if (Classes.venceu(f)) avisar(p, "despertou");
		else if (m.getRegistryKey() != World.OVERWORLD) avisar(p, "fenda_mundo");
		else {
			if (f.fenda == null) {
				double g = p.getRandom().nextDouble() * Math.PI * 2, d = 250 + p.getRandom().nextInt(201);
				f.fenda = new int[]{(int) (p.getX() + Math.cos(g) * d), (int) (p.getZ() + Math.sin(g) * d)};
				Niveis.salvar(p);
			}
			if (longe(p, f) > 20) {
				caminho(p, f);
				return true;
			}
			String guarda = "guarda_" + f.monarca;
			if (m.getDifficulty() == Difficulty.PEACEFUL || Monstros.temPerto(m, guarda, p.getBlockPos())) {
				avisar(p, "selo.agora_nao");
				return false;
			}
			BlockPos onde = topo(m, new BlockPos(f.fenda[0], 0, f.fenda[1]));
			Monstros.chamar(m, guarda, onde, p.getYaw() + 180);
			explosao(m, Vec3d.ofBottomCenter(onde));
			onda(m, Classes.cor(f.monarca), Vec3d.ofBottomCenter(onde), 12);
			avisar(p, "fenda_abre");
			return true;
		}
		return false;
	}

	private static double longe(PlayerEntity p, Ficha f) {
		return Math.hypot(f.fenda[0] + 0.5 - p.getX(), f.fenda[1] + 0.5 - p.getZ());
	}

	private static void caminho(PlayerEntity p, Ficha f) {
		Vec3d v = plana(p), q = new Vec3d(f.fenda[0] + 0.5 - p.getX(), 0, f.fenda[1] + 0.5 - p.getZ()).normalize();
		double a = Math.toDegrees(Math.atan2(v.x * q.z - v.z * q.x, v.dotProduct(q)));
		int lado = Math.abs(a) < 35 ? 0 : Math.abs(a) > 145 ? 2 : a > 0 ? 1 : 3;
		avisar(p, "fenda", (int) longe(p, f), Classes.tr("lado." + lado));
	}

	/** Uma vez por segundo: a chave na mão guia, e a fenda aparece de perto. */
	public static void cuidar(PlayerEntity p) {
		Ficha f = Niveis.de(p);
		if (f.fenda == null || !(p.getWorld() instanceof ServerWorld m) || m.getRegistryKey() != World.OVERWORLD) return;
		double d = longe(p, f);
		if (d > 20 && p.getMainHandStack().isOf(Registries.ITEM.get(SwordMasters.id("chave_monarca")))) caminho(p, f);
		if (d > 90 || !m.isChunkLoaded(f.fenda[0] >> 4, f.fenda[1] >> 4)) return;
		BlockPos q = topo(m, new BlockPos(f.fenda[0], 0, f.fenda[1]));
		var po = po(Classes.cor(f.monarca), 2.5f);
		if (p instanceof ServerPlayerEntity s) {
			m.spawnParticles(s, po, true, q.getX() + 0.5, q.getY() + 4, q.getZ() + 0.5, 60, 0.5, 3, 0.5, 0);
			m.spawnParticles(s, ParticleTypes.PORTAL, true, q.getX() + 0.5, q.getY() + 2, q.getZ() + 0.5, 30, 0.6, 1.2, 0.6, 0.6);
		}
	}

	// ---------- Soldados ----------
	static List<Soldado> tropa(PlayerEntity p) {
		List<Soldado> l = TROPAS.computeIfAbsent(p.getUuid(), k -> new ArrayList<>());
		l.removeIf(s -> !vale(s) || s.getWorld() != p.getWorld());
		return l;
	}

	public static int soldados(PlayerEntity p) {
		return tropa(p).size();
	}

	static void erguer(PlayerEntity p, ServerWorld m, int n, Vec3d pos) {
		List<Soldado> l = tropa(p);
		int max = ligado(p, "eterno") || Classes.passiva(Niveis.de(p), "crepusculo", 2) ? 6 : 3, feitos = 0;
		for (; feitos < n && l.size() < max; feitos++) {
			double g = p.getRandom().nextDouble() * 6.28;
			Vec3d q = pos != null ? pos : p.getPos().add(Math.cos(g) * 2, 0.2, Math.sin(g) * 2);
			if (!(Monstros.TIPOS.get("soldado").create(m) instanceof Soldado s)) break;
			if (pos == null && !m.isSpaceEmpty(s, s.getDimensions(s.getPose()).getBoxAt(q))) q = p.getPos();
			s.dono = p;
			s.ate = Agenda.agora() + VIDA_SOLDADO * (Talentos.tem(Niveis.de(p), "vanguarda") ? 30 : 20);
			s.setCustomName(Classes.tr("soldado", p.getName()));
			s.refreshPositionAndAngles(q.x, q.y, q.z, p.getYaw(), 0);
			m.spawnEntity(s);
			l.add(s);
			roda(m, SOMBRA, q, 0.8, 6, 0, 1);
		}
		// já está cheio: renova o tempo dos que existem
		if (feitos == 0) for (Soldado s : l) s.ate = Agenda.agora() + VIDA_SOLDADO * 20;
	}

	public static float danoDoSoldado(Soldado s) {
		if (s instanceof com.swordmasters.monstro.Companheiro c) return Companheiros.dano(c);
		if (s instanceof com.swordmasters.monstro.Guarda) return com.swordmasters.monstro.Guarda.DANO;
		if (s.dono == null) return 8;
		Ficha f = Niveis.de(s.dono);
		return (float) (Classes.dano(f) * 0.5 * (Classes.passiva(f, "crepusculo", 2) ? 2 : 1) * (ligado(s.dono, "eterno") ? 1.5 : 1) * (Talentos.tem(f, "vanguarda") ? 1.4 : 1) * Passivas.comando(f));
	}

	/** Exército sem Fim: quem cai explode em sombra e se levanta mais uma vez. */
	public static void caiu(Soldado s) {
		if (s.getClass() != Soldado.class || s.voltou || !(s.getWorld() instanceof ServerWorld m)) return;
		PlayerEntity p = s.dono;
		if (p == null || !aqui(p, m)) return;
		Ficha f = Niveis.de(p);
		if (!Classes.passiva(f, "crepusculo", 3)) return;
		Vec3d q = s.getPos();
		long ate = s.ate;
		estouro(p, m, SOMBRA, q, 3.5, Classes.dano(f) * 0.8, e -> {});
		Agenda.depois(24, () -> {
			if (!aqui(p, m) || Agenda.agora() > ate) return;
			int antes = tropa(p).size();
			erguer(p, m, 1, q);
			List<Soldado> l = tropa(p);
			if (l.size() > antes) {
				l.get(l.size() - 1).voltou = true;
				l.get(l.size() - 1).ate = ate;
			}
		});
	}

	public static void sumir(Soldado s) {
		if (s.getWorld() instanceof ServerWorld m) faisca(m, SOMBRA, s.getPos().add(0, 1, 0));
		s.discard();
	}

	public static void esquecer(UUID id) {
		List<Soldado> l = TROPAS.remove(id);
		if (l != null) l.forEach(Soldado::discard);
	}

	public static void limpar() {
		TROPAS.clear();
	}

	// ---------- Habilidades ----------
	private interface Acertar {
		void em(LivingEntity e);
	}

	/** Fere em volta do jogador durante alguns segundos. */
	private static void aura(PlayerEntity p, ServerWorld m, int seg, double raio, double d, Elemento c, Acertar extra) {
		Agenda.repetir(seg * 2, 10, i -> {
			if (!aqui(p, m)) return;
			roda(m, c, p.getPos(), raio * (0.4 + i % 3 * 0.3), 8, i * 0.5, 0.6);
			if (i % 4 == 0) onda(m, c, p.getPos(), raio);
			for (LivingEntity e : preferir(perto(p, raio))) {
				ferir(p, e, d);
				extra.em(e);
			}
		});
	}

	static void congelar(LivingEntity e, double seg) {
		efeito(e, StatusEffects.SLOWNESS, seg, 6);
		efeito(e, StatusEffects.WEAKNESS, seg, 1);
	}

	private static void apodrecer(PlayerEntity p, ServerWorld m, List<LivingEntity> l, int vezes, double d) {
		Agenda.repetir(vezes, 10, i -> {
			if (!aqui(p, m)) return;
			for (LivingEntity e : l) {
				if (!vale(e)) continue;
				faisca(m, VENENO, e.getPos().add(0, 1.2, 0));
				ferir(p, e, d);
			}
		});
	}

	private static void meteoro(PlayerEntity p, ServerWorld m, Vec3d pos, double d, double raio) {
		Combate.proteger(p, 5);
		cair(p, m, FOGO, pos, raio, d, e -> queimar(e, 6));
	}

	/** Raio só de luz: não põe fogo nas construções. */
	static void raio(PlayerEntity p, ServerWorld m, LivingEntity e, double d) {
		if (!vale(e)) return;
		Vec3d c = e.getPos(), q = c.add(p.getRandom().nextDouble() * 2 - 1, 5, p.getRandom().nextDouble() * 2 - 1);
		risco(m, RAIO, q.add(p.getRandom().nextDouble() * 2 - 1, 5, 0), q, 1);
		risco(m, RAIO, q, c.add(0, 0.5, 0), 1);
		onda(m, RAIO, c, 2.5);
		som(m, "entity.lightning_bolt.impact", c, 1.3, 1);
		ferir(p, e, d);
	}

	static boolean usar(String qual, PlayerEntity p, ServerWorld m, double d) {
		if (Tronos.DELES.contains(qual.substring(0, qual.length() - 1))) return Tronos.usar(qual, p, m, d);
		Vec3d pos = p.getPos(), f = plana(p);
		switch (qual) {
			// Crepúsculo
			case "crepusculo0" -> {
				onda(m, SOMBRA, pos, 7);
				som(m, "entity.evoker.prepare_summon", pos, 0.6, 2);
				erguer(p, m, 3, null);
			}
			case "crepusculo1" -> {
				Vec3d v = p.getRotationVector(), o = p.getEyePos();
				risco(m, SOMBRA, o.add(v).add(0, -0.3, 0), o.add(v.multiply(22)).add(0, -0.3, 0), 0.6);
				som(m, "item.trident.throw", pos, 0.6, 2);
				for (LivingEntity e : perto(p, 24)) {
					Vec3d q = peito(e).subtract(o);
					double r = q.dotProduct(v);
					if (r > 0 && r < 23 && q.subtract(v.multiply(r)).length() < 2) ferir(p, e, d * 2.2);
				}
			}
			case "crepusculo2" -> {
				som(m, "entity.warden.sonic_boom", pos, 0.5, 1.5);
				aura(p, m, 8, 9, d * 0.4, SOMBRA, e -> {
					efeito(e, StatusEffects.SLOWNESS, 2, 3);
					efeito(e, StatusEffects.BLINDNESS, 2, 0);
				});
			}
			case "crepusculo3" -> {
				ligar(p, "eterno", 20);
				onda(m, SOMBRA, pos, 16);
				som(m, "entity.ender_dragon.growl", pos, 0.5, 2);
				erguer(p, m, 6, null);
				Agenda.repetir(20, 20, i -> {
					if (aqui(p, m)) roda(m, SOMBRA, p.getPos(), 1.4, 6, i * 0.5, 1);
				});
			}
			// Inverno
			case "inverno0" -> {
				Agenda.repetir(9, 1, i -> {
					double r = (i + 1) * 1.2;
					for (int s = -1; s <= 1; s++) faisca(m, GELO, pos.add(f.x * r - f.z * s * i * 0.35, 0.6, f.z * r + f.x * s * i * 0.35));
				});
				som(m, "block.glass.break", pos, 1.2, 2);
				for (LivingEntity e : naFrente(p, 12, 0.65)) {
					ferir(p, e, d * 1.6);
					congelar(e, 2);
				}
			}
			case "inverno1" -> {
				LivingEntity a = alvo(p, 24, 0.85);
				if (a == null) return semAlvo(p);
				Vec3d c = a.getPos();
				onda(m, GELO, c, 5);
				Agenda.repetir(6, 2, i -> roda(m, GELO, c, 1.6, 8, i * 0.3, i * 0.5));
				som(m, "block.glass.break", c, 0.5, 2);
				for (LivingEntity e : perto(m, c, 4.5)) {
					congelar(e, 6);
					ferir(p, e, d * 1.6);
				}
			}
			case "inverno2" -> {
				som(m, "item.trident.riptide_1", pos, 0.7, 2);
				aura(p, m, 8, 9, d * 0.4, GELO, e -> congelar(e, 1.5));
			}
			case "inverno3" -> {
				Agenda.repetir(10, 2, i -> {
					onda(m, GELO, pos, 2 + i * 2);
					roda(m, GELO, pos, 2 + i * 2, 10 + i, 0, 0.6);
				});
				som(m, "block.glass.break", pos, 0.4, 3);
				for (LivingEntity e : perto(m, pos, 20)) congelar(e, 6);
				Agenda.depois(40, () -> {
					som(m, "block.glass.break", pos, 0.8, 3);
					for (LivingEntity e : perto(m, pos, 22)) {
						roda(m, GELO, e.getPos(), 0.8, 5, 0, 1);
						ferir(p, e, d * 8);
					}
				});
			}
			// Cinzas
			case "cinzas0" -> {
				Agenda.repetir(10, 1, i -> {
					Vec3d q = plana(p), o = p.getPos();
					double r = i + 1;
					for (double s : new double[]{-1, -0.4, 0.4, 1}) faisca(m, FOGO, o.add(q.x * r - q.z * s * r * 0.45, 1.1, q.z * r + q.x * s * r * 0.45));
				});
				som(m, "entity.ender_dragon.growl", pos, 1.6, 1);
				for (LivingEntity e : naFrente(p, 11, 0.6)) {
					ferir(p, e, d * 1.6);
					queimar(e, 8);
				}
			}
			case "cinzas1" -> {
				Vec3d c = ponto(p, 28);
				roda(m, FOGO, c, 4, 12, 0, 0.3);
				meteoro(p, m, c, d * 3, 6);
			}
			case "cinzas2" -> {
				Combate.proteger(p, 5);
				Agenda.repetir(6, 5, i -> {
					Vec3d c = pos.add(f.multiply(3 + i * 3));
					explosao(m, c);
					for (int h = 0; h < 5; h++) faisca(m, FOGO, c.add(0, h, 0));
					som(m, "entity.generic.explode", c, 1.1, 1.2);
					for (LivingEntity e : perto(m, c, 3.2)) {
						ferir(p, e, d * 2.4);
						queimar(e, 6);
						empurrarDe(e, c.add(0.1, 0, 0), 0.2, 0.8);
					}
				});
			}
			case "cinzas3" -> {
				if (perto(p, 24).isEmpty()) return semAlvo(p);
				som(m, "entity.wither.spawn", pos, 0.5, 2);
				Agenda.repetir(15, 7, i -> {
					if (!aqui(p, m)) return;
					List<LivingEntity> l = preferir(perto(p, 24));
					if (!l.isEmpty()) meteoro(p, m, l.get(i % l.size()).getPos(), d * 1.6, 4.5);
				});
			}
			// Tempestade
			case "tempestade0" -> {
				LivingEntity e = alvo(p, 32, 0.85);
				if (e == null) return semAlvo(p);
				raio(p, m, e, d * 2);
			}
			case "tempestade1" -> {
				Vec3d fim = avancar(p, m, 12);
				if (fim == null) return false;
				Combate.proteger(p, 4);
				risco(m, RAIO, pos.add(0, 1, 0), fim.add(0, 1, 0), 0.6);
				som(m, "entity.lightning_bolt.impact", fim, 1.6, 1);
				for (LivingEntity e : perto(m, pos.lerp(fim, 0.5), 10)) {
					double x = e.getX() - pos.x, z = e.getZ() - pos.z, r = x * f.x + z * f.z;
					if (r > -1 && r < pos.distanceTo(fim) + 2 && Math.abs(x * f.z - z * f.x) < 2.4) ferir(p, e, d * 1.8);
				}
			}
			case "tempestade2" -> {
				som(m, "block.respawn_anchor.charge", pos, 1.6, 2);
				aura(p, m, 8, 7, d * 0.45, RAIO, e -> risco(m, RAIO, p.getPos().add(0, 1, 0), peito(e), 1.4));
			}
			case "tempestade3" -> {
				if (perto(p, 24).isEmpty()) return semAlvo(p);
				som(m, "entity.lightning_bolt.thunder", pos, 0.8, 3);
				Agenda.repetir(12, 10, i -> {
					if (!aqui(p, m)) return;
					List<LivingEntity> l = preferir(perto(p, 24));
					for (int k = 0; k < Math.min(2, l.size()); k++) raio(p, m, l.get((i * 2 + k) % l.size()), d * 1.5);
				});
			}
			// Podridão
			case "podridao0" -> {
				Vec3d c = ponto(p, 28);
				som(m, "entity.evoker.cast_spell", c, 0.6, 1.5);
				Agenda.repetir(12, 10, i -> {
					roda(m, VENENO, c, 1.2 + i % 3 * 1.2, 7, i, 0.5);
					if (vale(p)) for (LivingEntity e : perto(m, c, 4.5)) ferir(p, e, d * 0.4);
				});
			}
			case "podridao1" -> {
				LivingEntity e = alvo(p, 14, 0.85);
				if (e == null) return semAlvo(p);
				risco(m, VENENO, pos.add(0, 1.2, 0), peito(e), 0.6);
				som(m, "entity.wither.shoot", e.getPos(), 0.7, 1);
				efeito(e, StatusEffects.WEAKNESS, 8, 2);
				ferir(p, e, d * 3.2);
			}
			case "podridao2" -> {
				List<LivingEntity> l = primeiros(preferir(perto(p, 13)), 8);
				if (l.isEmpty()) return semAlvo(p);
				onda(m, VENENO, pos, 13);
				som(m, "entity.vex.ambient", pos, 0.5, 2);
				apodrecer(p, m, l, 12, d * 0.5);
			}
			case "podridao3" -> {
				List<LivingEntity> l = preferir(perto(p, 20));
				if (l.isEmpty()) return semAlvo(p);
				Agenda.repetir(5, 4, i -> onda(m, VENENO, p.getPos(), 4 + i * 4));
				som(m, "entity.wither.spawn", pos, 0.7, 2);
				for (LivingEntity e : l) efeito(e, StatusEffects.WEAKNESS, 8, 2);
				apodrecer(p, m, l, 16, d * 0.8);
			}
			// Lua Negra
			case "lua0" -> {
				LivingEntity e = alvo(p, 18, 0.85);
				if (e == null) return semAlvo(p);
				if (!atras(p, m, e, "sem_espaco")) return false;
				Combate.proteger(p, 3);
				risco(m, ASTRAL, pos.add(0, 1, 0), peito(e), 0.9);
				som(m, "entity.ravager.roar", e.getPos(), 1.6, 1);
				ferir(p, e, d * 2.2);
			}
			case "lua1" -> {
				onda(m, ASTRAL, pos, 13);
				som(m, "entity.wolf.growl", pos, 0.5, 3);
				for (PlayerEntity q : aliados(p, 13)) {
					ligar(q, "uivo", 10);
					if (q != p) avisar(q, "uivo");
				}
				for (LivingEntity e : monstros(p, 9)) empurrarDe(e, pos, 1.5, 0.4);
			}
			case "lua2" -> {
				if (naFrente(p, 7, 0.3).isEmpty()) return semAlvo(p);
				Agenda.repetir(8, 10, i -> {
					if (!aqui(p, m)) return;
					for (LivingEntity e : primeiros(naFrente(p, 7, 0.3), 5)) {
						Vec3d c = peito(e);
						for (double s = -0.5; s <= 0.5; s += 0.5) risco(m, ASTRAL, c.add(s - 0.7, 0.9, s), c.add(s + 0.7, -0.6, s), 0.5);
						ferir(p, e, d * 0.8);
					}
					som(m, "entity.player.attack.strong", p.getPos(), 1.3 + i % 2 * 0.3, 1);
				});
			}
			case "lua3" -> {
				ligar(p, "cheia", 15);
				efeito(p, StatusEffects.SPEED, 15, 2);
				efeito(p, StatusEffects.JUMP_BOOST, 15, 2);
				onda(m, ASTRAL, pos, 14);
				som(m, "entity.ender_dragon.growl", pos, 1.3, 2);
				Agenda.repetir(15, 20, i -> {
					if (aqui(p, m)) roda(m, ASTRAL, p.getPos(), 1.1, 8, i * 0.4, 1);
				});
			}
			default -> {
				return false;
			}
		}
		return true;
	}

	/** Leva o jogador à frente sem atravessar paredes; null se não houver espaço. */
	private static Vec3d avancar(PlayerEntity p, ServerWorld m, double max) {
		Vec3d o = p.getPos(), f = plana(p);
		for (double r = Math.min(max, livre(p, o.add(0, 1.2, 0), f, max) - 0.4); r >= 3; r -= 1.5)
			for (double h : new double[]{0.1, 1.1, 2.1}) {
				Vec3d q = o.add(f.x * r, h, f.z * r);
				if (Poderes.irPara(p, m, q)) return q;
			}
		avisar(p, "sem_espaco");
		return null;
	}
}
