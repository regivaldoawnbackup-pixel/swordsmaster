package com.swordmasters.cliente;

import com.swordmasters.Dados;
import com.swordmasters.Elemento;
import com.swordmasters.EspadaItem;
import com.swordmasters.Po;
import com.swordmasters.classe.ArcoItem;
import com.swordmasters.classe.ArmaItem;
import com.swordmasters.classe.EscudoItem;
import com.swordmasters.classe.MagicoItem;
import com.swordmasters.classe.ReliquiaItem;
import com.swordmasters.equipamento.ArmaduraItem;
import com.swordmasters.monstro.Monstro;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.Item;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.random.Random;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/** Partículas que saem do corpo dos monstros, das armas deles e de quem joga. Só enfeite, só no cliente. */
final class Auras {
	/** De um osso ("*" = qualquer um) saem "quantas" partículas por tick; rastro só aparece no golpe. */
	private record Fonte(String osso, Po po, float quantas, boolean rastro) {}

	private static Map<String, List<Fonte>> fontes;
	/** Ponta de cada arma no tick anterior. */
	private static final Map<Monstro, Map<String, Vector3f[]>> PONTAS = new WeakHashMap<>();
	private static final Map<Monstro, Integer> TICK = new WeakHashMap<>();
	private static final Map<AbstractClientPlayerEntity, Boolean> BATENDO = new WeakHashMap<>();
	private static final Map<String, Elemento> CORES = new HashMap<>();
	private static final Map<Monstro, Boolean> BATE = new WeakHashMap<>();
	private static final float[] QUANTIDADE = {1, 0.5f, 0.2f};

	private Auras() {}

	/** auras.txt: "mestre arma:caos:0.5:1 capa:runa#ffd257:0.2 ~arma:caos:1"; o til marca o rastro. */
	private static List<Fonte> de(String id) {
		if (fontes == null) {
			fontes = new HashMap<>();
			for (String l : Dados.linhas("auras.txt")) {
				String[] c = l.split(" ");
				List<Fonte> r = new ArrayList<>();
				for (int i = 1; i < c.length; i++) {
					String[] p = c[i].split(":");
					boolean rastro = p[0].startsWith("~");
					r.add(new Fonte(rastro ? p[0].substring(1) : p[0], Po.ler(p[1], p.length > 3 ? Float.parseFloat(p[3]) : 1), Float.parseFloat(p[2]), rastro));
				}
				fontes.put(c[0], r);
			}
		}
		return fontes.getOrDefault(id, List.of());
	}

	/** O elemento das cores do monstro: o primeiro que aparece na lista dele. */
	static Elemento cor(String id) {
		return CORES.computeIfAbsent(id, k -> {
			for (Fonte f : de(k)) for (var t : Po.TIPOS.entrySet()) if (t.getValue() == f.po.tipo()) {
				Elemento e = valor(t.getKey());
				if (e != null) return e;
			}
			return switch (k) {
				case "javali_runico" -> Elemento.VAZIO;
				case "brasalume", "escorpiao" -> Elemento.FOGO;
				case "cogumelao" -> Elemento.CAOS;
				case "arraia", "mariposa", "sentinela" -> Elemento.ASTRAL;
				case "espantalho" -> Elemento.LUZ;
				default -> Elemento.SOMBRA;
			};
		});
	}

	private static String bate(String id) {
		return switch (id) {
			case "lobo_gelo", "cao_infernal", "corvo", "fenix", "gargula", "guarda_lua", "guarda_abismo", "yeti", "viuva", "arraia", "mariposa", "medusa", "vigia" -> "garra";
			case "basilisco", "mimico", "planta", "salamandra", "hidra", "devorador", "brasalume" -> "mordida";
			case "golem", "golem_cristal", "ent", "colosso", "guarda_cinzas", "guarda_montanhas", "sentinela", "tita_areia", "cogumelao", "caranguejo", "escorpiao", "javali_runico", "forjador", "forjado", "rastejante_cristal" -> "pancada";
			default -> "arma";
		};
	}

	private static float nivel() {
		return QUANTIDADE[MathHelper.clamp(Estado.ficha.efeitos, 0, 2)];
	}

	private static int sorte(float n, Random r) {
		int k = (int) n;
		return k + (r.nextFloat() < n - k ? 1 : 0);
	}

	/** Chamado ao desenhar: a matriz já está no corpo do monstro, em relação à câmera. */
	static void monstro(Monstro m, Malha a, MatrixStack p) {
		MinecraftClient mc = MinecraftClient.getInstance();
		if (mc.world == null || mc.world.getEntityById(m.getId()) != m || m.isInvisible()) return;
		fitas(m, a, p);
		if (mc.isPaused()) return;
		Integer ja = TICK.put(m, m.age);
		if (ja != null && ja == m.age) return;
		// o golpe de perto aparece quando o braço começa a descer
		boolean desce = m.handSwingProgress > 0;
		if (desce && !Boolean.TRUE.equals(BATE.put(m, true)) && !(bate(m.especie.id()).equals("arma") && Estado.ficha.efeitos < 2 && de(m.especie.id()).stream().anyMatch(Fonte::rastro))) GolpesCliente.corteDe(m, bate(m.especie.id()), cor(m.especie.id()));
		else if (!desce) BATE.put(m, false);
		List<Fonte> l = de(m.especie.id());
		Vec3d cam = mc.gameRenderer.getCamera().getPos();
		double longe = m.squaredDistanceTo(cam);
		if (l.isEmpty() || longe > 48 * 48) return;
		Random r = m.getRandom();
		float vezes = nivel() * (longe > 24 * 24 ? 0.5f : 1), t = m.especie.escala();
		boolean furia = m.especie.chefe() && m.getHealth() < m.getMaxHealth() / 2, golpe = m.handSwingProgress > 0 || !m.especial.isEmpty() && m.age - m.especialDesde < 40 || CorpoMonstro.golpeando(m);
		vezes *= m.especie.chefe() ? 2 : 3;
		if (furia) vezes *= 1.7f;
		if (m.deathTime > 0) vezes *= 3;
		Matrix4f base = p.peek().getPositionMatrix();
		Vec3d v = m.getVelocity();
		CorpoMonstro.impacto(m, a, base, cam, nivel());
		for (Fonte f : l) {
			if (f.rastro) {
				rastro(m, a, base, cam, f, golpe, vezes, t);
				continue;
			}
			for (int n = sorte(f.quantas * vezes, r); n > 0; n--) {
				int o = f.osso.equals("*") ? a.sorteado(r) : a.indice(f.osso);
				if (o < 0) continue;
				Vector3f q = a.ponto(o, r);
				if (q == null) continue;
				a.matriz(o, base).transformPosition(q);
				boolean caindo = m.deathTime > 0;
				mc.world.addParticle(tamanho(f.po, t), cam.x + q.x, cam.y + q.y, cam.z + q.z, v.x * 0.3 + (caindo ? (r.nextFloat() - 0.5) * 0.2 : 0), caindo ? 0.08 : 0, v.z * 0.3 + (caindo ? (r.nextFloat() - 0.5) * 0.2 : 0));
			}
		}
		if (furia && r.nextFloat() < 0.5f * nivel()) {
			Vector3f q = a.ponto(Math.max(0, a.sorteado(r)), r);
			if (q != null) {
				base.transformPosition(q);
				mc.world.addParticle(Po.de("faisca", 0xFF3030, 0.9f * t), cam.x + q.x, cam.y + q.y, cam.z + q.z, 0, 0.05, 0);
			}
		}
	}

	private static Po tamanho(Po p, float t) {
		return t == 1 ? p : new Po(p.tipo(), p.cor(), p.tamanho() * Math.min(1.7f, 0.5f + t * 0.5f));
	}

	/** A fita de luz da arma dos monstros, igual à de quem joga; nos chefes ela é maior e dura um pouco mais. */
	private static void fitas(Monstro m, Malha a, MatrixStack p) {
		if (Estado.ficha.efeitos > 1 || m.squaredDistanceTo(MinecraftClient.getInstance().gameRenderer.getCamera().getPos()) > 40 * 40) return;
		boolean golpe = m.handSwingProgress > 0 || CorpoMonstro.golpeando(m);
		for (Fonte f : de(m.especie.id())) {
			if (!f.rastro || !Rastro.quer(m, f.osso, golpe)) continue;
			int o = a.indice(f.osso);
			if (o < 0) continue;
			Vector3f[] l = a.lamina(o);
			Matrix4f x = a.matriz(o, p.peek().getPositionMatrix());
			Rastro.monstro(m, f.osso, x.transformPosition(new Vector3f(l[0])), x.transformPosition(new Vector3f(l[1])), golpe, cor(m.especie.id()));
		}
	}

	private static int clara(int c) {
		int n = 0;
		for (int s = 16; s >= 0; s -= 8) {
			int v = c >> s & 255;
			n |= v + (255 - v) / 4 << s;
		}
		return n;
	}

	/** Risca o ar entre a posição de antes e a de agora, ao longo da lâmina. */
	private static void rastro(Monstro m, Malha a, Matrix4f base, Vec3d cam, Fonte f, boolean golpe, float vezes, float t) {
		int o = a.indice(f.osso);
		if (o < 0) return;
		Vector3f[] lamina = a.lamina(o);
		Matrix4f x = a.matriz(o, base);
		Vector3f meio = x.transformPosition(new Vector3f(lamina[0])).add((float) cam.x, (float) cam.y, (float) cam.z), ponta = x.transformPosition(new Vector3f(lamina[1])).add((float) cam.x, (float) cam.y, (float) cam.z);
		Vector3f[] antes = PONTAS.computeIfAbsent(m, k -> new HashMap<>()).put(f.osso, new Vector3f[]{meio, ponta});
		if (antes == null || !golpe || antes[1].distanceSquared(ponta) > 64) return;
		int n = sorte(f.quantas * vezes * 0.6f * MathHelper.clamp(antes[1].distance(ponta) * 5, 1, 12), m.getRandom());
		for (int i = 0; i < n; i++) {
			float k = m.getRandom().nextFloat(), s = 0.25f + 0.75f * m.getRandom().nextFloat();
			Vector3f q = new Vector3f(antes[0]).lerp(antes[1], s).lerp(new Vector3f(meio).lerp(ponta, s), k);
			m.getWorld().addParticle(tamanho(f.po, t), q.x, q.y, q.z, 0, 0, 0);
		}
	}

	// ---------- quem joga ----------
	static Elemento elemento(Item i) {
		return i instanceof EspadaItem e ? e.tipo : i instanceof ReliquiaItem q ? q.tipo : i instanceof ArmaItem a ? a.tipo : i instanceof ArcoItem c ? c.tipo : i instanceof EscudoItem d ? d.tipo
				: i instanceof MagicoItem g && g.tipo == MagicoItem.Tipo.CAJADO ? valor(g.nome) : i instanceof MagicoItem g && g.tipo == MagicoItem.Tipo.ARMA ? daClasse(g.nome) : null;
	}

	private static Elemento valor(String n) {
		try {
			return Elemento.de(n);
		} catch (IllegalArgumentException e) {
			return null;
		}
	}

	private static Elemento daClasse(String n) {
		return switch (n) {
			case "martelo_guerra" -> Elemento.FOGO;
			case "kunai_sombria" -> Elemento.SOMBRA;
			case "maca_sagrada" -> Elemento.LUZ;
			case "vendaval" -> Elemento.VENTO;
			case "punhos_tigre" -> Elemento.RAIO;
			case "ceifa_rubra" -> Elemento.SANGUE;
			case "orbe_laminas" -> Elemento.VAZIO;
			default -> null;
		};
	}

	/** O traje completo tem a cor da classe; a armadura, a do elemento. */
	private static Elemento conjunto(AbstractClientPlayerEntity p) {
		String g = null;
		for (EquipmentSlot s : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
			if (!(p.getEquippedStack(s).getItem() instanceof ArmaduraItem a) || g != null && !g.equals(a.grupo)) return null;
			g = a.grupo;
		}
		Elemento e = valor(g);
		return e != null ? e : com.swordmasters.classe.Classes.LISTA.contains(g) ? com.swordmasters.classe.Classes.cor(g) : null;
	}

	private static float arco(Item i) {
		if (i instanceof ReliquiaItem) return 2.4f;
		if (i instanceof EspadaItem e) return switch (e.tipo.estilo) {
			case ADAGA -> 1.3f;
			case FOICE, MONTANTE -> 2.4f;
			case LANCA, TRIDENTE -> 1.6f;
			default -> 1.9f;
		};
		return i instanceof ArmaItem ? 1.6f : 1.9f;
	}

	static void jogadores(MinecraftClient mc) {
		if (mc.world == null || mc.player == null || mc.isPaused()) return;
		for (AbstractClientPlayerEntity p : CampeaoRenderer.todos(mc.world)) {
			if (p.isInvisible() || p.isSpectator() || p.squaredDistanceTo(mc.player) > 48 * 48) continue;
			boolean eu = p == mc.player && mc.options.getPerspective().isFirstPerson();
			Random r = p.getRandom();
			float vezes = nivel(), corpo = (float) Math.toRadians(p.bodyYaw);
			double sx = -Math.cos(corpo), sz = -Math.sin(corpo), fx = -Math.sin(corpo), fz = Math.cos(corpo);
			for (Hand h : Hand.values()) {
				Elemento e = elemento(p.getStackInHand(h).getItem());
				if (e == null || eu || Fisica.espada(p.getStackInHand(h).getItem()) || r.nextFloat() > 0.32f * vezes) continue;
				double lado = h == Hand.MAIN_HAND ? 0.42 : -0.42, k = 0.3 + r.nextDouble() * 0.9;
				mc.world.addParticle(Po.de(e, 0.75f), p.getX() + sx * lado + fx * k, p.getY() + 0.75 + (k - 0.3) * 0.7, p.getZ() + sz * lado + fz * k, 0, 0, 0);
			}
			boolean bate = p.handSwinging;
			if (bate && !Boolean.TRUE.equals(BATENDO.put(p, true))) {
				Item i = p.getStackInHand(p.preferredHand == null ? Hand.MAIN_HAND : p.preferredHand).getItem();
				Elemento e = elemento(i);
				if (e != null && !(i instanceof ArcoItem) && !(i instanceof EscudoItem) && !(i instanceof MagicoItem g && (g.tipo == MagicoItem.Tipo.CAJADO || g.arco()))) {
					Vec3d d = p.getRotationVec(1), q = p.getEyePos().add(d.multiply(0.55)).add(0, -0.38, 0);
					float a = arco(i);
					CorpoMonstro.Rastro unico = CorpoMonstro.rastro(i);
					boolean fita = Rastro.deixa(p, i); // a lâmina já deixa o próprio rastro
					if (unico == null && !fita) mc.world.addParticle(Po.de("corte", claro(e), a), q.x, q.y, q.z, p.getYaw(), p.getPitch(), (r.nextBoolean() ? 1 : -1) * (22 + r.nextInt(34)));
					else if (unico != null) { // cada arma de chefe risca o ar do seu jeito: três presas, dois gumes, uma lâmina enorme
						int lado = r.nextBoolean() ? 1 : -1;
						for (int k = 0; k < (fita ? 0 : unico.arcos()); k++) {
							float t = unico.arcos() == 1 ? a * 1.05f : unico.arcos() == 3 ? a * (0.62f + 0.14f * k) : a * (k == 0 ? 0.96f : 0.68f);
							mc.world.addParticle(Po.de("corte", k % 2 == 0 ? unico.cor() : unico.outra(), t), q.x, q.y, q.z, p.getYaw(), p.getPitch(), lado * (unico.arcos() == 3 ? -30 + 34 * k : 34 + (k == 0 ? 0 : 74)));
						}
						for (int n = sorte(14 * vezes, r); n > 0; n--) {
							Vec3d g = d.rotateY((r.nextFloat() - 0.5f) * 2.4f).multiply(a * (0.5 + r.nextDouble() * 0.6));
							mc.world.addParticle(unico.po().get(r.nextInt(unico.po().size())), q.x + g.x, q.y + g.y + (r.nextDouble() - 0.5) * 0.7, q.z + g.z, g.x * 0.10, 0.04 + r.nextDouble() * 0.08, g.z * 0.10);
						}
					}
					for (int n = sorte(5 * vezes, r); n > 0; n--) {
						Vec3d g = d.rotateY((r.nextFloat() - 0.5f) * 2.2f).multiply(a * (0.75 + r.nextDouble() * 0.2));
						mc.world.addParticle(Po.de(e, 0.8f), q.x + g.x, q.y + g.y, q.z + g.z, g.x * 0.09, 0.05 + g.y * 0.05, g.z * 0.09); // o golpe arremessa as partículas
					}
				}
			} else if (!bate) BATENDO.put(p, false);
			Elemento c = conjunto(p);
			if (c == null || r.nextFloat() > 0.45f * vezes) continue;
			double a = r.nextDouble() * 6.283, raio = 0.45 + r.nextDouble() * 0.25;
			mc.world.addParticle(r.nextInt(7) == 0 ? Po.de("runa", claro(c), 0.8f) : Po.de(c, 0.7f), p.getX() + Math.cos(a) * raio, p.getY() + r.nextDouble() * (eu ? 0.5 : 1.7), p.getZ() + Math.sin(a) * raio, 0, 0.02, 0);
		}
	}

	/** A cor do elemento, clareada para o arco aparecer também no escuro. */
	static int claro(Elemento e) {
		int c = 0;
		for (int s = 16; s >= 0; s -= 8) {
			int v = e.cor >> s & 255;
			c |= (v + (255 - v) / 4) << s;
		}
		return c;
	}

	static void limpar() {
		CorpoMonstro.limpar();
		fontes = null;
		PONTAS.clear();
		TICK.clear();
		BATENDO.clear();
		BATE.clear();
		CORES.clear();
	}
}
