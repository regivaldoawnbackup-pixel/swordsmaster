package com.swordmasters.cliente;

import com.swordmasters.Dados;
import com.swordmasters.Po;
import com.swordmasters.monstro.Especie;
import com.swordmasters.monstro.Monstro;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;
import org.joml.Matrix3f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * O corpo articulado dos monstros que andam em pé e dos que flutuam com uma arma: joelhos que procuram o chão, cotovelos,
 * um jeito próprio de segurar a arma parado e lutando, e a sequência de golpes que só cada chefe sabe (posturas.txt).
 * As posturas estão na medida do jogador e crescem com o braço de cada um.
 */
final class CorpoMonstro {
	/** t em tiques; volta é o corpo inteiro rodando, em graus; modo da mão esquerda: c cabo, h haste, s solta, e espelha a direita, p num ponto. */
	private record Quadro(float t, Vector3f mao, Quaternionf giro, float tronco, float inclina, float direita, float esquerda, float volta, char modo, Vector3f onde) {}

	private record Impacto(int t, char tipo, List<Po> po) {}

	/** O que uma arma de chefe risca no ar na mão de quem joga. */
	record Rastro(int cor, int outra, int arcos, List<Po> po) {}

	private static final Map<String, Rastro> RASTROS = new HashMap<>();

	private static String nome(net.minecraft.item.Item i) {
		return net.minecraft.registry.Registries.ITEM.getId(i).getPath();
	}

	static Rastro rastro(net.minecraft.item.Item i) {
		if (!(i instanceof com.swordmasters.classe.ReliquiaItem)) return null;
		de("_");
		return RASTROS.get(nome(i));
	}

	private static final Map<String, Postura.Pose[]> DAS_ARMAS = new HashMap<>();

	/** A guarda ("luta") ou um dos três golpes (A, B, C) de uma arma de chefe; null para as outras armas. */
	static Postura.Pose[] daArma(net.minecraft.item.Item i, String modo) {
		if (!(i instanceof com.swordmasters.classe.ReliquiaItem)) return null;
		return DAS_ARMAS.computeIfAbsent(nome(i) + modo, k -> {
			var j = de(nome(i));
			if (j == null || j.get(modo) == null) return new Postura.Pose[0];
			return j.get(modo).stream().map(q -> new Postura.Pose(q.t, q.mao, q.giro, q.tronco, q.inclina, q.direita, q.esquerda, q.volta)).toArray(Postura.Pose[]::new);
		});
	}

	private static final class Vida {
		float quando = -1, fase, anda, corre, frente = -1, lado, luta, peso = 1, golpe = -100, pega = 99, dt, vel, gira;
		Passada passada = Passada.de(0, 1);
		int vez;
		boolean batia;
		Quadro agora;
	}

	private static final float RAIZ = MathHelper.SQUARE_ROOT_OF_TWO / 2;
	private static Map<String, Map<String, List<Quadro>>> posturas;
	private static final Map<String, List<Impacto>> IMPACTOS = new HashMap<>();
	private static final Map<Monstro, Vida> VIDAS = new WeakHashMap<>();

	private CorpoMonstro() {}

	static void limpar() {
		posturas = null;
		IMPACTOS.clear();
		RASTROS.clear();
		DAS_ARMAS.clear();
		VIDAS.clear();
	}

	private static Map<String, List<Quadro>> de(String id) {
		if (posturas == null) {
			Map<String, Map<String, List<Quadro>>> m = new HashMap<>();
			for (String l : Dados.linhas("posturas.txt")) {
				String[] c = l.split(" ");
				if (c[1].equals("rastro")) {
					List<Po> po = new ArrayList<>();
					for (String s : c[5].split(",")) po.add(Po.ler(s, 0.9f));
					RASTROS.put(c[0], new Rastro(Integer.parseInt(c[2], 16), Integer.parseInt(c[3], 16), Integer.parseInt(c[4]), po));
					continue;
				}
				if (c[1].equals("impacto")) {
					List<Po> po = new ArrayList<>();
					for (String s : c[4].split(",")) po.add(Po.ler(s, 1.2f));
					IMPACTOS.computeIfAbsent(c[0], k -> new ArrayList<>()).add(new Impacto(Integer.parseInt(c[2]), c[3].charAt(0), po));
					continue;
				}
				float[] v = new float[15];
				for (int i = 0; i < 15; i++) v[i] = Float.parseFloat(c[i + 2]);
				Vector3f onde = null;
				if (c[17].contains(",")) {
					String[] q = c[17].split(",");
					onde = new Vector3f(Float.parseFloat(q[0]), Float.parseFloat(q[1]), Float.parseFloat(q[2]));
				}
				m.computeIfAbsent(c[0], k -> new HashMap<>()).computeIfAbsent(c[1], k -> new ArrayList<>()).add(new Quadro(v[0], new Vector3f(v[1], v[2], v[3]), Pegada.giro(new Vector3f(v[4], v[5], v[6]), new Vector3f(v[7], v[8], v[9])), v[10], v[11], v[12], v[13], v[14], onde != null ? 'p' : c[17].charAt(0), onde));
			}
			posturas = m;
		}
		return posturas.get(id);
	}

	private static Map<String, List<Quadro>> jeito(String id) {
		Map<String, List<Quadro>> j = de(id);
		return j != null ? j : de(switch (id) {
			case "necromante", "espectro", "farao", "espantalho", "carrasco" -> "_haste";
			default -> "_";
		});
	}

	private static boolean emPe(Malha a) {
		Malha.Osso b = a.osso("braco_direito"), p = a.osso("perna_direita");
		return b != null && p != null && a.osso("corpo") != null && b.pz == 0 && p.pz == 0 && b.py < p.py;
	}

	/** Este monstro segura a arma e anda por estas contas; as animações antigas de andar e de golpe não valem para ele. */
	static boolean serve(Especie e, Malha a) {
		if (Estado.ficha.semCorpo || a.osso("arma") == null || a.osso("braco_direito") == null || a.osso("braco_esquerdo") == null || a.osso("corpo") == null) return false;
		return emPe(a) && e.animacoes().contains("humano_andar") || e.animacoes().contains("flutuar");
	}

	private static float mais(float k, float a, float b) {
		return a + (b - a) * k;
	}

	private static Quadro entre(Quadro a, Quadro b, float k) {
		Quadro m = k > 0.5f ? b : a;
		return new Quadro(0, new Vector3f(a.mao).lerp(b.mao, k), new Quaternionf(a.giro).slerp(b.giro, k), mais(k, a.tronco, b.tronco), mais(k, a.inclina, b.inclina), mais(k, a.direita, b.direita), mais(k, a.esquerda, b.esquerda), mais(k, a.volta, b.volta), a.onde != null && b.onde != null ? 'p' : m.modo,
				a.onde != null && b.onde != null ? new Vector3f(a.onde).lerp(b.onde, k) : m.onde);
	}

	private static Quadro sequencia(List<Quadro> l, Quadro de, Quadro fim, float t, float acaba) {
		int n = 0;
		while (n < l.size() && l.get(n).t <= t) n++;
		Quadro a = n == 0 ? de : l.get(n - 1), b = n == l.size() ? fim : l.get(n);
		float ta = n == 0 ? 0 : a.t, tb = n == l.size() ? acaba : b.t, x = tb <= ta ? 1 : MathHelper.clamp((t - ta) / (tb - ta), 0, 1);
		return entre(a, b, n == 0 || n == l.size() ? x * x * (3 - 2 * x) : x);
	}

	private static float fim(List<Quadro> l) {
		return l.get(l.size() - 1).t;
	}

	// ---------- quem não segura arma: bichos de quatro patas, de muitas patas, e os de duas pernas ----------

	/** As animações antigas de andar que este corpo não usa mais. */
	static final java.util.Set<String> SEM = java.util.Set.of("humano_andar", "golem_andar", "pata_andar");

	private static boolean quadrupede(Malha a) {
		Malha.Osso b = a.osso("braco_direito"), p = a.osso("perna_direita");
		return b != null && p != null && Math.abs(b.pz) > 2 && Math.abs(p.pz) > 2;
	}

	static boolean anda(Malha a) {
		return !Estado.ficha.semCorpo && (quadrupede(a) || emPe(a) || a.osso("pata0") != null);
	}

	/** Chamado depois das animações: as pernas passam a pisar de verdade. */
	static void bicho(Monstro m, Malha a, float idade, boolean antiga) {
		Vida v = VIDAS.computeIfAbsent(m, k -> new Vida());
		float dt = v.quando < 0 || idade < v.quando || idade - v.quando > 20 ? 0 : idade - v.quando;
		v.quando = idade;
		v.dt = dt;
		lembra(m, v, dt);
		v.peso = mais(1 - (float) Math.exp(-dt * 0.45f), v.peso, antiga ? 0 : 1);
		float h = m.getHandSwingProgress(net.minecraft.client.MinecraftClient.getInstance().getRenderTickCounter().getTickDelta(true)), bate = m.handSwingProgress > 0 || h > 0 ? MathHelper.sin(MathHelper.PI * (float) Math.sqrt(h)) : 0;
		if (a.osso("pata0") != null) patas(m, a, v, idade, bate);
		else if (quadrupede(a)) quatro(m, a, v, idade, bate);
		else duas(m, a, v, idade);
	}

	/** Leva a pata até um ponto do modelo, seja qual for o movimento de quem a segura. */
	private static void pisa(Malha a, String osso, Vector3f alvo, float s, Vector3f polo, float w) {
		int n = a.indice(osso);
		if (n < 0) return;
		Malha.Osso o = a.ossos[n];
		if (o.pai >= 0) {
			org.joml.Matrix4f x = a.matriz(o.pai, new org.joml.Matrix4f()).invert();
			alvo = x.transformPosition(new Vector3f(alvo).div(16)).mul(16);
		}
		float alto = 24 - o.py;
		Corpo.Membro p = new Corpo.Membro();
		Corpo.alcanca(p, pivo(o), alvo, alto / 2, alto / 2, s, polo, 0);
		gira(o, p.giro, w);
		dobra(o, p.dobra * w, alto / 2, alto / 14);
	}

	private static float suave(float x) {
		x = MathHelper.clamp(x, 0, 1);
		return x * x * (3 - 2 * x);
	}

	/** Passo, trote e galope, conforme a velocidade: muda a ordem em que as quatro patas tocam o chão. */
	private static void quatro(Monstro m, Malha a, Vida v, float idade, float bate) {
		Malha.Osso pd = a.osso("perna_direita"), corpo = a.osso("corpo"), raiz = a.osso("raiz"), cabeca = a.osso("cabeca");
		float alto = 24 - pd.py, k = alto / 12, w = v.peso;
		String id = m.especie.id();
		boolean rasteiro = id.equals("salamandra") || id.equals("rastejante_cristal") || id.equals("hidra");
		marcha(m, v, k, true);
		Passada p = v.passada;
		float ve = v.vel * Passada.PX / (0.0625f * m.especie.escala() * k), trota = suave((ve - 0.10f) / 0.08f), galopa = rasteiro ? 0 : suave((ve - 0.26f) / 0.09f), f = v.fase;
		float[] ordem = {0, mais(galopa, mais(trota, 0.25f, 0.5f), 0.52f), mais(galopa, 0.5f, 0.12f), mais(galopa, mais(trota, 0.75f, 1), 0.64f)};
		String[] nome = {"perna_direita", "braco_direito", "perna_esquerda", "braco_esquerdo"};
		float respira = MathHelper.sin(idade * 0.075f), balanca = MathHelper.sin(MathHelper.TAU * (f - 0.10f)), abre = p.abre() * k;
		// o tronco: sobe e desce a cada apoio; no galope empina e mergulha
		float desce = alto - MathHelper.sqrt(Math.max(1, 0.985f * 0.985f * alto * alto - Math.min(abre * v.anda, 0.6f * alto) * Math.min(abre * v.anda, 0.6f * alto))) + 0.10f * k * respira;
		desce = desce * 0.8f + 0.035f * alto; // na ponta do passo a pata já está saindo do chão
		desce += v.anda * k * mais(galopa, 0.35f * p.baixo(f), 1.3f * balanca);
		float empina = v.anda * galopa * 7 * MathHelper.cos(MathHelper.TAU * (f - 0.12f)), ondula = v.anda * (rasteiro ? 9 : 2.2f) * MathHelper.sin(MathHelper.TAU * f);
		if (raiz != null) {
			raiz.my += w * Math.max(0, desce);
			raiz.mz -= w * 3.4f * k * bate;
			raiz.mx += w * 0.35f * MathHelper.sin(idade * 0.031f) * (1 - v.anda);
		}
		if (corpo != null) {
			corpo.ax += w * (empina - 7 * bate);
			corpo.ay += w * ondula;
			corpo.az += w * v.anda * (1 - galopa) * 1.6f * MathHelper.sin(MathHelper.TAU * f);
		}
		if (cabeca != null) { // a cabeça compensa o corpo e acena no passo
			cabeca.ax += w * (-empina * 0.8f + v.anda * (1 - galopa) * 3 * p.baixo(f) + 7 * bate);
			cabeca.ay -= w * ondula * 0.9f;
		}
		for (String c : new String[]{"rabo", "cauda", "cauda0", "cauda1", "cauda2", "cauda3"}) {
			Malha.Osso o = a.osso(c);
			if (o == null) continue;
			int n = Character.isDigit(c.charAt(c.length() - 1)) ? c.charAt(c.length() - 1) - '0' : 0;
			o.ay += w * (mais(v.anda, 5, rasteiro ? 0 : 9) * MathHelper.sin(idade * mais(v.anda, 0.09f, 0.28f) - n * 0.8f) - (rasteiro ? 1.6f * ondula * MathHelper.cos(n * 0.9f) : 0));
		}
		for (int i = 0; i < 4; i++) {
			Malha.Osso o = a.osso(nome[i]);
			if (o == null) continue;
			boolean atras = i % 2 == 0;
			float q = f + ordem[i], z = p.z(q) * k * v.anda, h = p.sobe(q) * k * (mais(galopa, mais(trota, 1.7f, 2.9f), 4.2f) * v.anda + 1.8f * v.gira), l = i < 2 ? -1 : 1;
			Vector3f alvo = new Vector3f(o.px - z * v.lado * 0.6f - l * 0.3f * k * v.anda * galopa, 24 - h, o.pz + (atras ? 0.6f : -0.4f) * k - z * v.frente);
			if (i == 1) alvo.add(0, -5.5f * k * bate, -6 * k * bate); // a pata que dá o bote
			pisa(a, nome[i], alvo, atras ? -1 : 1, new Vector3f(l * 0.12f, 0, atras ? 1 : -1), w);
		}
	}

	/** Aranhas, caranguejos e escorpiões: metade das patas firme enquanto a outra metade avança. */
	private static void patas(Monstro m, Malha a, Vida v, float idade, float bate) {
		float k = 0.62f, w = v.peso;
		marcha(m, v, k, true);
		Passada p = v.passada;
		Malha.Osso corpo = a.osso("corpo");
		if (corpo != null) {
			corpo.my += w * (0.35f * v.anda * MathHelper.sin(2 * MathHelper.TAU * v.fase) - 1.4f * bate);
			corpo.ay += w * v.anda * 2.4f * MathHelper.sin(MathHelper.TAU * v.fase);
		}
		int total = 0;
		while (a.osso("pata" + total) != null) total++;
		for (int i = 0; i < total; i++) {
			Malha.Osso o = a.osso("pata" + i);
			boolean direita = o.px < 0;
			int n = i % Math.max(1, total / 2);
			float r = 11.5f, f = v.fase + (n + (direita ? 0 : 1)) % 2 * 0.5f + n * 0.05f, z = p.z(f) * k * v.anda * -v.frente, h = p.sobe(f) * (2.6f * v.anda + 1.6f * v.gira), x = (float) Math.toDegrees(Math.asin(MathHelper.clamp(z / r, -0.8f, 0.8f))), y = (float) Math.toDegrees(Math.asin(MathHelper.clamp(h / r, 0, 0.7f)));
			float treme = 1.2f * MathHelper.sin(idade * 0.09f + i * 1.7f) * (1 - v.anda);
			o.ax = mais(w, o.ax, 0);
			o.ay = mais(w, o.ay, (direita ? x : -x) + treme);
			o.az = mais(w, o.az, direita ? y : -y);
		}
	}

	/** De pé e sem arma: gente da caravana, cogumelos, e os golens, que jogam o peso todo de um lado para o outro. */
	private static void duas(Monstro m, Malha a, Vida v, float idade) {
		Malha.Osso pd = a.osso("perna_direita"), corpo = a.osso("corpo"), raiz = a.osso("raiz"), cabeca = a.osso("cabeca");
		float alto = 24 - pd.py, k = alto / 12, w = v.peso, pesado = m.especie.animacoes().contains("golem_andar") ? 1 : 0;
		marcha(m, v, k, false);
		Passada p = v.passada;
		float g = p.frente(v.fase), lado = p.peso(v.fase), avante = -v.frente, x = Math.abs(pd.px), longe = Math.min(p.abre() * k * v.anda, 0.62f * alto);
		float desce = alto - MathHelper.sqrt(0.97f * alto * alto - longe * longe) + 0.05f * alto * (1 - v.anda) + mais(pesado, 0.5f, 1.1f) * k * p.baixo(v.fase) * v.anda + 0.12f * k * MathHelper.sin(idade * 0.06f), vai = mais(pesado, 0.6f, 1.5f) * k * lado * v.anda;
		if (raiz != null) {
			raiz.my += w * Math.max(0, desce);
			raiz.mx -= w * vai;
		}
		if (corpo != null) {
			corpo.ay += w * g * v.anda * avante * mais(pesado, 6, 9);
			corpo.ax += w * v.anda * mais(v.corre, 3, 10) * avante;
			corpo.az -= w * lado * v.anda * mais(pesado, 1.2f, 4);
		}
		if (cabeca != null) {
			cabeca.ay -= w * g * v.anda * avante * mais(pesado, 5, 7);
			cabeca.ax -= w * v.anda * mais(v.corre, 2, 8) * avante;
			cabeca.az += w * lado * v.anda * mais(pesado, 0.8f, 2.6f);
		}
		for (int i = 0; i < 2; i++) {
			float l = i == 0 ? -1 : 1, f = v.fase + i * 0.5f, z = p.z(f) * k * v.anda;
			pisa(a, i == 0 ? "perna_direita" : "perna_esquerda", new Vector3f(l * x - z * v.lado, 24 - p.sobe(f) * k * (mais(v.corre, 2.6f, 5) * v.anda + 1.8f * v.gira), -z * v.frente), 1, new Vector3f(l * 0.28f, 0, -1), w);
			Malha.Osso b = a.osso(i == 0 ? "braco_direito" : "braco_esquerdo");
			if (b == null) continue;
			float balanco = -l * g * v.anda * avante;
			b.ax += w * balanco * mais(v.corre, mais(pesado, 26, 20), mais(pesado, 40, 30));
			float comp = b.alcance() - 1;
			dobra(b, -(0.18f + v.anda * (0.12f + 0.55f * v.corre) + 0.22f * Math.max(0, -balanco)), comp * 0.45f, comp / 10);
		}
	}

	/** Os joelhos e cotovelos de quem segue as animações antigas: dobram conforme a perna e o braço vão. */
	static void solto(Malha a, boolean luta) {
		if (Estado.ficha.semCorpo || !emPe(a)) return;
		for (String n : new String[]{"perna_direita", "perna_esquerda"}) {
			Malha.Osso o = a.osso(n);
			float alto = 24 - o.py;
			dobra(o, 0.12f + 0.75f * (float) Math.toRadians(Math.abs(o.ax)), alto / 2, alto / 12);
		}
		for (String n : new String[]{"braco_direito", "braco_esquerdo"}) {
			Malha.Osso o = a.osso(n);
			if (o == null) continue;
			float alto = o.alcance() - 1;
			dobra(o, -(luta ? 0.6f : 0.25f) - 0.2f * (float) Math.toRadians(Math.abs(o.ax)), alto * 0.45f, alto / 10);
		}
	}

	private static void dobra(Malha.Osso o, float g, float onde, float macio) {
		o.dobra = g;
		o.junta = onde;
		o.macio = macio;
	}

	/** Chamado depois das outras animações do quadro. idade em tiques; antiga diz que uma animação especial das antigas está valendo. */
	static void posa(Monstro m, Malha a, float idade, boolean antiga) {
		Vida v = VIDAS.computeIfAbsent(m, k -> new Vida());
		var j = jeito(m.especie.id());
		float dt = v.quando < 0 || idade < v.quando || idade - v.quando > 20 ? 0 : idade - v.quando;
		v.quando = idade;
		v.dt = dt;
		lembra(m, v, dt);
		v.peso = mais(1 - (float) Math.exp(-dt * 0.45f), v.peso, antiga ? 0 : 1);
		v.luta = mais(1 - (float) Math.exp(-dt * 0.22f), v.luta, m.isAttacking() || m.getTarget() != null || m.handSwingProgress > 0 || !m.especial.isEmpty() && idade - m.especialDesde < 90 ? 1 : 0);
		Quadro parada = entre(j.get("parado").get(0), j.get("luta").get(0), v.luta * v.luta * (3 - 2 * v.luta)), q = parada;

		// golpe comum: três cortes que se revezam; a sequência própria vale mais do que ele
		boolean bate = m.handSwingProgress > 0;
		if (bate && !v.batia && idade - v.golpe > 6) {
			v.golpe = idade;
			v.vez++;
		}
		v.batia = bate;
		float t = idade - m.especialDesde;
		List<Quadro> unica = j.get("golpe");
		if (m.especial.equals("prepara") && t >= 0 && t <= Monstro.aviso(m.especie) + 1 && idade - v.golpe > 12) {
			float k = Math.min(1, t / (Monstro.aviso(m.especie) - 1.5f));
			q = entre(parada, de("_").get(new String[]{"A", "B", "C"}[Math.floorMod(v.vez + 1, 3)]).get(0), k * k * (3 - 2 * k));
		} else if (m.especial.equals("arma") && unica != null && t >= 0 && t < fim(unica)) q = sequencia(unica, parada, parada, t, fim(unica));
		else if (idade - v.golpe < 13) q = sequencia(de("_").get(new String[]{"A", "B", "C"}[Math.floorMod(v.vez, 3)]), parada, parada, idade - v.golpe, 13);
		if (v.agora != null && Math.abs(v.agora.volta - q.volta) < 200) q = entre(v.agora, q, dt <= 0 ? 0 : 1 - (float) Math.exp(-dt * 1.4f));
		v.agora = q;
		monta(m, a, v, q, idade);
		solto(a, v, m);
	}

	/** O aviso do golpe de perto: recua, ergue os braços ou abre a boca, e solta o peso para a frente na hora de bater. */
	static void prepara(Monstro m, Malha a, float idade, boolean armado) {
		if (!m.especial.equals("prepara")) return;
		float n = Monstro.aviso(m.especie), t = idade - m.especialDesde;
		if (t < 0 || t > n + 8) return;
		float k = t < n ? MathHelper.clamp(t / (n - 2), 0, 1) : Math.max(0, 1 - (t - n) / 1.6f), bate = t < n ? 0 : MathHelper.sin((t - n) / 8 * MathHelper.PI);
		k = k * k * (3 - 2 * k);
		boolean quatro = !emPe(a) && a.osso("braco_direito") != null && Math.abs(a.osso("braco_direito").pz) > 2;
		gira(a, "corpo", armado ? 0 : -9 * k + 12 * bate, 0);
		gira(a, "cabeca", armado ? -8 * k + 8 * bate : -16 * k + 20 * bate, 0);
		gira(a, "queixo", 24 * k - 10 * bate, 0);
		gira(a, "tampa", -20 * k + 16 * bate, 0);
		for (String s : new String[]{"garra_d", "garra_e"}) gira(a, s, -30 * k + 18 * bate, 0);
		if (!armado) for (int i = -1; i < 2; i += 2) gira(a, i < 0 ? "braco_direito" : "braco_esquerdo", (quatro ? -16 : -78) * k - (quatro ? 0 : 20) * bate, quatro ? 0 : i * -14 * k);
		for (int i = -1; i < 2; i += 2) gira(a, i < 0 ? "asa_d" : "asa_e", 0, i * -26 * k + i * 18 * bate);
		Malha.Osso o = a.osso("raiz");
		if (o != null) o.mz += (1.9f * k - (armado ? 1.5f : 4) * bate) * (armado ? 0.6f : 1);
	}

	private static void gira(Malha a, String osso, float x, float z) {
		Malha.Osso o = a.osso(osso);
		if (o == null) return;
		o.ax += x;
		o.az += z;
	}

	/** Enquanto uma animação antiga vale, os joelhos e cotovelos dela aparecem aos poucos. */
	private static void solto(Malha a, Vida v, Monstro m) {
		if (v.peso > 0.99f) return;
		for (String n : new String[]{"perna_direita", "perna_esquerda", "braco_direito", "braco_esquerdo"}) {
			Malha.Osso o = a.osso(n);
			if (o == null) continue;
			boolean perna = n.startsWith("perna");
			float g = perna ? 0.12f + 0.5f * (float) Math.toRadians(Math.abs(o.ax)) : -0.3f;
			o.dobra = mais(v.peso, g, o.dobra);
		}
	}

	private static void lembra(Monstro m, Vida v, float dt) {
		if (dt <= 0) return;
		double vx = m.getX() - m.prevX, vz = m.getZ() - m.prevZ;
		float vel = (float) Math.min(1, Math.hypot(vx, vz)), g = m.bodyYaw * MathHelper.RADIANS_PER_DEGREE, k = 1 - (float) Math.exp(-dt * 0.35f);
		if (vel > 0.015f) {
			v.frente = mais(k, v.frente, (float) (vx * MathHelper.sin(g) - vz * MathHelper.cos(g)) / vel);
			v.lado = mais(k, v.lado, (float) (vx * MathHelper.cos(g) + vz * MathHelper.sin(g)) / vel);
		}
		// virar parado é pisar no lugar
		v.gira = mais(k, v.gira, vel > 0.03f ? 0 : MathHelper.clamp((Math.abs(MathHelper.wrapDegrees(m.bodyYaw - m.prevBodyYaw)) - 1.5f) / 8, 0, 1));
		v.anda = mais(k, v.anda, vel < 0.01f ? 0 : Math.min(1, vel / 0.04f));
		v.vel = mais(k, v.vel, vel);
	}

	/** Avança a fase com o ritmo que não deixa o pé escorregar. k é o tamanho da perna em relação à do jogador. */
	private static void marcha(Monstro m, Vida v, float k, boolean quatro) {
		float ve = v.vel * Passada.PX / (0.0625f * m.especie.escala() * k);
		v.passada = quatro ? Passada.quatro(ve) : Passada.de(ve, (1 - 0.45f * Math.abs(v.lado)) * (v.frente > 0 ? 0.85f : 1));
		v.corre = mais(1 - (float) Math.exp(-v.dt * 0.35f), v.corre, MathHelper.clamp((ve - 0.22f) / 0.1f, 0, 1));
		v.fase = (v.fase + v.dt * Math.max(v.passada.ritmo(), 0.07f * v.gira)) % 1;
	}

	/** Fase, apoio e velocidade deste monstro; para os testes. */
	static float[] estado(Monstro m) {
		Vida v = VIDAS.get(m);
		return v == null ? null : new float[]{v.fase, v.passada.chao(), v.vel, v.anda, v.passada.ritmo()};
	}

	private static Vector3f pivo(Malha.Osso o) {
		return new Vector3f(o.px, o.py, o.pz);
	}

	private static void monta(Monstro m, Malha a, Vida v, Quadro q, float idade) {
		float w = v.peso;
		Malha.Osso corpo = a.osso("corpo"), bd = a.osso("braco_direito"), be = a.osso("braco_esquerdo"), arma = a.osso("arma"), raiz = a.osso("raiz"), cabeca = a.osso("cabeca");
		Malha.Osso pd = a.osso("perna_direita"), pe = a.osso("perna_esquerda");
		if (pd != null) marcha(m, v, (24 - pd.py) / 12, false);
		Passada passo = v.passada;
		float respira = MathHelper.sin(idade * 0.07f), s = passo.frente(v.fase), tr = q.tronco * MathHelper.RADIANS_PER_DEGREE + s * v.anda * -v.frente * 0.10f, inc = (q.inclina + v.anda * mais(v.corre, 3, 9) + respira * 0.8f) * MathHelper.RADIANS_PER_DEGREE;
		Vector3f c = pivo(corpo);
		Quaternionf torso = new Quaternionf().rotationYXZ(tr, inc, 0), desfaz = new Quaternionf(torso).conjugate();
		corpo.ax += w * (inc * MathHelper.DEGREES_PER_RADIAN - corpo.rx);
		corpo.ay += w * tr * MathHelper.DEGREES_PER_RADIAN;
		if (cabeca != null) { // o olhar fica no alvo, por mais que o tronco gire
			cabeca.ay -= w * tr * MathHelper.DEGREES_PER_RADIAN * 0.9f;
			cabeca.ax -= w * (inc * MathHelper.DEGREES_PER_RADIAN - corpo.rx) * 0.7f;
		}
		Malha.Osso capa = a.osso("capa");
		if (capa != null) capa.ax -= w * (Math.max(0, inc * MathHelper.DEGREES_PER_RADIAN) * 0.8f + v.anda * 15); // o pano cai, não acompanha o tronco inclinado
		if (raiz != null) raiz.ay += w * q.volta;
		if (pd != null && pe != null && raiz != null) {
			float alto = 24 - pd.py, k = alto / 12, x = Math.abs(pd.px), longe = 0;
			Vector3f sai = torso.transform(new Vector3f(0, pd.py, 0).sub(c)).add(c).sub(0, pd.py, 0);
			Vector3f[] pes = new Vector3f[2];
			for (int i = 0; i < 2; i++) {
				float l = i == 0 ? -1 : 1, f = (v.fase + i * 0.5f) % 1, z = passo.z(f), h = mais(v.corre, 2.8f, 5.6f) * passo.sobe(f);
				Vector3f b = new Vector3f(l * (x + 0.6f * k), 0, 11 * k * MathHelper.sin((i == 0 ? q.direita : q.esquerda) * MathHelper.RADIANS_PER_DEGREE));
				float px = l * x - z * v.lado * k;
				b.lerp(new Vector3f(l < 0 ? Math.min(px, -0.3f * x) : Math.max(px, 0.3f * x), h * k, -z * v.frente * k), v.anda);
				b.y += v.gira * 1.8f * k * passo.sobe(f);
				float perto = MathHelper.clamp(b.y / (3 * k), 0, 1);
				longe = Math.max(longe, (float) Math.hypot(b.z, b.x - l * x) * (1 - perto));
				pes[i] = b;
			}
			longe = Math.min(longe, 0.63f * alto);
			float desce = alto - MathHelper.sqrt(0.97f * alto * alto - longe * longe) + 0.06f * alto * (1 - v.anda) + 0.1f * k * (1 + respira * 0.5f) + 0.5f * k * passo.baixo(v.fase) * v.anda;
			desce = Math.max(0, desce);
			raiz.mx -= w * (sai.x * 0.55f + 0.6f * k * passo.peso(v.fase) * v.anda);
			raiz.my += w * desce;
			raiz.mz -= w * sai.z * 0.55f;
			for (int i = 0; i < 2; i++) {
				float l = i == 0 ? -1 : 1;
				Malha.Osso o = i == 0 ? pd : pe;
				Corpo.Membro p = new Corpo.Membro();
				Vector3f de = new Vector3f(l * x + sai.x, pd.py, sai.z);
				Corpo.alcanca(p, de, new Vector3f(pes[i].x + sai.x * 0.55f + 0.6f * k * passo.peso(v.fase) * v.anda, 24 - desce - pes[i].y, pes[i].z + sai.z * 0.55f), alto / 2, alto / 2, 1, new Vector3f(l * 0.28f, 0, -1), 0);
				gira(o, p.giro, w);
				o.mx += w * (de.x - o.px);
				o.my += w * (de.y - o.py);
				o.mz += w * (de.z - o.pz);
				dobra(o, p.dobra, alto / 2, k);
			}
		}

		// os braços, já no espaço do tronco
		float lon = arma.py - bd.py, u = lon / 10, bal = v.anda * 0.5f;
		// os esqueletos têm a mão num osso à parte, com os dedos em volta do cabo, e as juntas secas
		Malha.Osso maoD = a.osso("mao_d"), maoE = a.osso("mao_e");
		float macio = maoD != null ? 0.3f : u;
		Quaternionf alvoArma = new Quaternionf(desfaz).mul(aponta(q.giro));
		Vector3f balanco = new Vector3f(bal * s, 0.4f * respira + bal * MathHelper.cos(2 * MathHelper.TAU * v.fase), bal * s);
		Corpo.Membro d = new Corpo.Membro();
		Vector3f cabo = desfaz.transform(q.giro.transform(new Vector3f(RAIZ, RAIZ, 0))), vai = dentro(ponto(bd, new Vector3f(q.mao).add(balanco), -1, u), c, desfaz);
		boolean duas = maoE != null && (q.modo == 'c' || q.modo == 'h');
		for (int i = 0; i < 4; i++) {
			Corpo.alcanca(d, pivo(bd), vai, lon * 0.42f, lon * 0.58f, -1, new Vector3f(-0.75f, 0.55f, 0.6f), arma.px - bd.px);
			if (!duas) break;
			if (i == 0) { // a mão escorrega pelo cabo, não pula
				float s0 = pega(cabo, d.ponta, pivo(be), lon, q.modo == 'c' ? -7.5f : 8);
				v.pega = v.pega == 99 ? s0 : mais(1 - (float) Math.exp(-v.dt * 0.6f), v.pega, s0);
			}
			// se a outra mão não chega ao cabo, esta traz a arma para mais perto
			Vector3f falta = pivo(be).sub(new Vector3f(cabo).mul(v.pega).add(d.ponta));
			float longe = falta.length() - lon * 0.98f;
			if (longe <= 0.05f) break;
			vai = new Vector3f(d.ponta).add(falta.normalize(longe * 1.15f));
		}
		gira(bd, d.giro, w);
		dobra(bd, d.dobra, lon * 0.42f, macio);
		gira(arma, new Quaternionf(d.giro).rotateX(d.dobra).conjugate().mul(alvoArma), w);
		fecha(maoD, d, cabo, lon * 0.42f, w);
		Corpo.Membro e = new Corpo.Membro();
		Malha.Osso outra = a.osso("arma_e");
		Vector3f alvo;
		switch (q.modo) {
			case 'c', 'h' -> alvo = new Vector3f(cabo).mul(maoE != null ? v.pega : (q.modo == 'c' ? -3.4f : 9) * u).add(d.ponta);
			case 'e' -> alvo = dentro(ponto(be, new Vector3f(-q.mao.x, q.mao.y, q.mao.z).add(-balanco.x, balanco.y, -balanco.z), 1, u), c, desfaz);
			case 'p' -> alvo = dentro(ponto(be, new Vector3f(q.onde).add(0, 0.3f * respira, 0), 1, u), c, desfaz);
			default -> alvo = new Vector3f(1.6f, 8.2f - Math.abs(s) * v.anda, -1.4f + 4 * s * v.anda * v.frente).mul(u).add(pivo(be));
		}
		Corpo.alcanca(e, pivo(be), alvo, lon * 0.42f, lon * 0.58f, -1, new Vector3f(0.75f, 0.55f, 0.6f), -(arma.px - bd.px));
		gira(be, e.giro, w);
		dobra(be, e.dobra, lon * 0.42f, macio);
		fecha(maoE, e, cabo, lon * 0.42f, w);
		if (outra != null && q.modo == 'e') gira(outra, new Quaternionf(e.giro).rotateX(e.dobra).conjugate().mul(new Quaternionf(desfaz).mul(aponta(Pegada.espelhado(q.giro, true)))), w);
	}

	/** Vira a mão para o cabo: o eixo dela é o do cabo, e o pulso aponta para o cotovelo. */
	private static void fecha(Malha.Osso mao, Corpo.Membro braco, Vector3f cabo, float cotovelo, float w) {
		if (mao == null) return;
		Vector3f y = new Vector3f(cabo).negate(), z = braco.giro.transform(new Vector3f(0, cotovelo, 0)).add(braco.pivo).sub(braco.ponta);
		z.sub(new Vector3f(y).mul(z.dot(y)));
		if (z.lengthSquared() < 1e-4f) return;
		z.normalize();
		Quaternionf g = new Matrix3f(new Vector3f(y).cross(z), y, z).getNormalizedRotation(new Quaternionf());
		gira(mao, new Quaternionf(braco.giro).rotateX(braco.dobra).conjugate().mul(g), w);
	}

	/** Em que altura do cabo a outra mão segura: a mais perto da preferida que o braço alcança, sem bater na primeira. */
	private static float pega(Vector3f cabo, Vector3f mao, Vector3f ombro, float braco, float prefere) {
		float k = Math.max(1, braco / 14), melhor = prefere * k, nota = Float.MAX_VALUE; // cabos maiores nos braços maiores
		for (float s = -15 * k; s <= 13 * k; s += 0.5f) {
			float longe = new Vector3f(cabo).mul(s).add(mao).distance(ombro), n = Math.max(0, longe - braco * 0.97f) * 20 + Math.max(0, 3 - longe) * 8 + Math.abs(s - prefere * k) * 0.5f + (Math.abs(s) < 4.5f * k ? 50 : 0);
			if (n < nota) {
				nota = n;
				melhor = s;
			}
		}
		return melhor;
	}

	/** Das medidas do jogador para as deste monstro, a partir do ombro. */
	private static Vector3f ponto(Malha.Osso braco, Vector3f p, float lado, float u) {
		return p.sub(lado * 5, 2, 0).mul(u * 1.18f).add(braco.px, braco.py, braco.pz);
	}

	private static Vector3f dentro(Vector3f p, Vector3f c, Quaternionf desfaz) {
		return desfaz.transform(p.sub(c)).add(c);
	}

	/** A arma dos monstros é modelada com a ponta para cima e o fio para a frente; a do jogador, na diagonal. */
	private static Quaternionf aponta(Quaternionf g) {
		Vector3f p = g.transform(new Vector3f(RAIZ, RAIZ, 0)), f = g.transform(new Vector3f(RAIZ, -RAIZ, 0));
		return new Matrix3f(new Vector3f(p).cross(f), new Vector3f(p).negate(), new Vector3f(f).negate()).getNormalizedRotation(new Quaternionf());
	}

	/** Leva o osso até este giro; com peso menor, fica entre ele e a animação antiga. */
	private static void gira(Malha.Osso o, Quaternionf g, float w) {
		if (w < 0.995f) g = new Quaternionf().rotationZYX((o.rz + o.az) * MathHelper.RADIANS_PER_DEGREE, (o.ry + o.ay) * MathHelper.RADIANS_PER_DEGREE, (o.rx + o.ax) * MathHelper.RADIANS_PER_DEGREE).slerp(g, w);
		Vector3f a = com.swordmasters.Giros.angulos(g).mul(MathHelper.DEGREES_PER_RADIAN);
		o.ax = a.x - o.rx;
		o.ay = a.y - o.ry;
		o.az = a.z - o.rz;
	}

	// ---------- os efeitos de cada impacto ----------

	/** Está no meio da sequência própria. */
	static boolean golpeando(Monstro m) {
		if (!m.especial.equals("arma")) return false;
		var j = de(m.especie.id());
		return j != null && j.get("golpe") != null && m.age - m.especialDesde < fim(j.get("golpe"));
	}

	/** Uma vez por tique: quando a lâmina chega, o arco e as partículas que só ela tem. A matriz é a do corpo, em relação à câmera. */
	static void impacto(Monstro m, Malha a, org.joml.Matrix4f base, net.minecraft.util.math.Vec3d cam, float quantas) {
		if (!golpeando(m)) return;
		int t = m.age - m.especialDesde;
		for (Impacto i : IMPACTOS.getOrDefault(m.especie.id(), List.of())) {
			if (t != i.t - 1 && t != i.t) continue;
			if (t == i.t && "ABCSU".indexOf(i.tipo) >= 0) GolpesCliente.corteDe(m, "arma", Auras.cor(m.especie.id()));
			for (String nome : new String[]{"arma", "arma_e"}) {
				int o = a.indice(nome);
				if (o < 0) continue;
				Vector3f[] l = a.lamina(o);
				org.joml.Matrix4f x = a.matriz(o, base);
				var r = m.getRandom();
				Vector3f meio = x.transformPosition(new Vector3f(l[0])), ponta = x.transformPosition(new Vector3f(l[1])), eixo = new Vector3f(ponta).sub(meio);
				if (eixo.lengthSquared() > 1e-4f) eixo.normalize();
				for (int n = Math.round(22 * quantas); n > 0; n--) {
					Vector3f p = new Vector3f(meio).lerp(ponta, r.nextFloat());
					Po po = i.po.get(r.nextInt(i.po.size()));
					float f = i.tipo == 'D' ? 0.25f : 0.05f;
					MinecraftClient.getInstance().world.addParticle(po, cam.x + p.x, cam.y + p.y, cam.z + p.z, eixo.x * f + (r.nextFloat() - 0.5f) * 0.22f, 0.04f + eixo.y * f + r.nextFloat() * 0.12f, eixo.z * f + (r.nextFloat() - 0.5f) * 0.22f);
				}
			}
		}
	}
}
