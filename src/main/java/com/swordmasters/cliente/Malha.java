package com.swordmasters.cliente;

import com.swordmasters.SwordMasters;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.RotationAxis;
import org.joml.Quaternionf;

import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/** Modelo 3D próprio, lido de assets/swordmasters/malhas. Carregado só quando aparece pela primeira vez. */
public final class Malha {
	/** Quatro vértices (x, y, z, u, v) e a normal. */
	private static final int TAM = 23;
	private static final Map<String, Malha> PRONTAS = new HashMap<>();

	public static final class Osso {
		public final String nome;
		public final int pai;
		public final float px, py, pz, rx, ry, rz;
		private final float[] dados;
		/** Quantos quadriláteros acendem no escuro: são sempre os primeiros. */
		private final int acesos;
		/** Movimento deste quadro: rotação em graus e posição em pixels. */
		public float ax, ay, az, mx, my, mz;
		/** Joelho ou cotovelo: quanto dobra (radianos), a que distância do começo do osso e quão macia é a curva. O que está preso no osso vai junto. */
		float dobra, junta, macio = 1;
		private float alcance = -1, alto = -1, baixo = 1;
		/** Quebrado: nem ele nem o que está preso nele aparece. */
		public boolean fora;
		private org.joml.Vector3f meio, ponta;

		private Osso(float[] dados, int acesos) {
			nome = "t";
			pai = -1;
			px = py = pz = rx = ry = rz = 0;
			this.dados = dados;
			this.acesos = acesos * TAM;
		}

		/** Do começo do osso até a parte mais baixa dele. */
		float alcance() {
			if (alcance < 0) {
				alcance = 1;
				for (int i = 0; i < dados.length; i += TAM) for (int k = 0; k < 4; k++) alcance = Math.max(alcance, dados[i + k * 5 + 1] - py);
			}
			return alcance;
		}

		/** Até onde a arma vai na diagonal, em x + y. */
		float alto() {
			if (alto < 0) {
				alto = 1;
				for (int i = 0; i < dados.length; i += TAM) for (int k = 0; k < 4; k++) alto = Math.max(alto, dados[i + k * 5] + dados[i + k * 5 + 1]);
			}
			return alto;
		}

		/** Onde o cabo termina, na mesma diagonal. */
		float baixo() {
			if (baixo > 0) {
				baixo = 0;
				for (int i = 0; i < dados.length; i += TAM) for (int k = 0; k < 4; k++) baixo = Math.min(baixo, dados[i + k * 5] + dados[i + k * 5 + 1]);
			}
			return baixo;
		}

		/** Armaduras e luvas: um osso solto, com os quadriláteros em números inteiros. */
		private Osso(DataInputStream d, boolean curto) throws IOException {
			nome = nome(d);
			pai = -1;
			px = d.readFloat();
			py = d.readFloat();
			pz = d.readFloat();
			rx = ry = rz = 0;
			acesos = d.readInt() * TAM;
			dados = inteiros(d);
		}

		private static String nome(DataInputStream d) throws IOException {
			byte[] n = new byte[d.readShort()];
			d.readFully(n);
			return new String(n, java.nio.charset.StandardCharsets.UTF_8);
		}

		private Osso(DataInputStream d) throws IOException {
			nome = nome(d);
			pai = d.readShort();
			px = d.readFloat();
			py = d.readFloat();
			pz = d.readFloat();
			rx = d.readFloat();
			ry = d.readFloat();
			rz = d.readFloat();
			acesos = 0;
			dados = new float[d.readInt() * TAM];
			for (int i = 0; i < dados.length; i++) dados[i] = d.readFloat();
		}
	}

	public final Osso[] ossos;

	/** Formato curto das armas: um osso só, tudo em números inteiros. */
	private static Osso curto(DataInputStream d) throws IOException {
		float[] q = inteiros(d);
		return new Osso(q, d.available() >= 4 ? d.readInt() : 0);
	}

	private static float[] inteiros(DataInputStream d) throws IOException {
		float[] q = new float[d.readInt() * TAM];
		for (int i = 0; i < q.length; i += TAM) {
			for (int k = 0; k < 20; k++) q[i + k] = d.readShort() / (k % 5 < 3 ? 800f : 8192f);
			for (int k = 20; k < 23; k++) q[i + k] = d.readByte() / 127f;
		}
		return q;
	}

	private Malha(Osso[] ossos) {
		this.ossos = ossos;
	}

	public static Malha de(String nome) {
		return PRONTAS.computeIfAbsent(nome, k -> {
			try (var d = new DataInputStream(new BufferedInputStream(MinecraftClient.getInstance().getResourceManager().open(SwordMasters.id("malhas/" + k + ".bin"))))) {
				int n = d.readInt();
				if (n == -2) {
					Osso[] o = new Osso[d.readInt()];
					for (int i = 0; i < o.length; i++) o[i] = new Osso(d, true);
					return new Malha(o);
				}
				if (n < 0) return new Malha(new Osso[]{curto(d)});
				Osso[] o = new Osso[n];
				for (int i = 0; i < o.length; i++) o[i] = new Osso(d);
				return new Malha(o);
			} catch (IOException e) {
				System.err.println("SwordMasters: malha ausente " + k);
				return new Malha(new Osso[0]);
			}
		});
	}

	public static void limpar() {
		PRONTAS.clear();
	}

	public Osso osso(String nome) {
		for (Osso o : ossos) if (o.nome.equals(nome)) return o;
		return null;
	}

	/** Desenha os quadriláteros do osso onde a matriz estiver. Coordenadas em pixels. */
	public static void desenhar(Osso o, MatrixStack.Entry m, VertexConsumer v, int luz, int sobre, int cor) {
		float[] q = o.dados;
		for (int i = 0; i < q.length; i += TAM) {
			int l = i < o.acesos ? net.minecraft.client.render.LightmapTextureManager.MAX_LIGHT_COORDINATE : luz;
			for (int k = 0; k < 4; k++) {
				int j = i + k * 5;
				v.vertex(m, q[j] / 16, q[j + 1] / 16, q[j + 2] / 16).color(cor).texture(q[j + 3], q[j + 4]).overlay(sobre).light(l).normal(m, q[i + 20], q[i + 21], q[i + 22]);
			}
		}
	}

	/** Uma arma na mão: o que acende pulsa da guarda para a ponta, como se a força corresse pela lâmina. */
	static void viva(Osso o, MatrixStack.Entry m, VertexConsumer v, int luz, int sobre, float forca) {
		float[] q = o.dados;
		float t = System.currentTimeMillis() % 6_283_185 / 1000f;
		org.joml.Vector3f n = new org.joml.Vector3f();
		for (int i = 0; i < q.length; i += TAM) {
			boolean aceso = i < o.acesos;
			m.transformNormal(q[i + 20], q[i + 21], q[i + 22], n);
			n.add(0, aceso ? 2 : 0.6f, 0).normalize(); // o aço nunca fica no breu da própria sombra
			for (int k = 0; k < 4; k++) {
				int j = i + k * 5, cor = -1;
				if (aceso) {
					int c = (int) (255 * Math.min(1, 0.80f + 0.20f * (float) Math.sin(t * 3 - (q[j] + q[j + 1]) * 0.42f) + forca * 0.3f));
					cor = 0xFF000000 | c << 16 | c << 8 | c;
				}
				v.vertex(m, q[j] / 16, q[j + 1] / 16, q[j + 2] / 16).color(cor).texture(q[j + 3], q[j + 4]).overlay(sobre).light(aceso ? net.minecraft.client.render.LightmapTextureManager.MAX_LIGHT_COORDINATE : luz).normal(n.x, n.y, n.z);
			}
		}
	}

	/**
	 * O reflexo do aço: uma faixa de luz que escorrega pela lâmina conforme ela gira. Vai numa camada que soma luz, por cima do desenho.
	 * As armas são feitas na diagonal: a guarda perto de (0,0) e a ponta para (1,1).
	 */
	static void reflexo(Osso o, MatrixStack.Entry m, VertexConsumer v, float guarda, float forca, int cor) {
		float[] q = o.dados;
		float longe = o.alto();
		var pos = m.getPositionMatrix();
		org.joml.Vector3f meio = pos.transformPosition(new org.joml.Vector3f(0.5f, 0.5f, 0.5f)), h = new org.joml.Vector3f(meio).negate().normalize().add(new org.joml.Vector3f(0.32f, 0.86f, 0.40f)).normalize();
		org.joml.Vector3f eixo = pos.transformDirection(new org.joml.Vector3f(1, 1, 0)).normalize(), n = new org.joml.Vector3f();
		float onde = 0.62f - 1.5f * eixo.dot(h);
		int cr = cor >> 16 & 255, cg = cor >> 8 & 255, cb = cor & 255;
		for (int i = o.acesos; i < q.length; i += TAM) {
			if (Math.abs(q[i + 22]) < 0.45f || q[i] + q[i + 1] < guarda) continue;
			m.transformNormal(q[i + 20], q[i + 21], q[i + 22], n);
			float a = n.dot(h);
			if (a < 0.12f) continue;
			a = Math.min(1, (a - 0.12f) * 1.7f) * forca;
			float maior = 0;
			float[] b = new float[4];
			for (int k = 0; k < 4; k++) {
				int j = i + k * 5;
				float t = (q[j] + q[j + 1] + (q[j] - q[j + 1]) * 0.5f) / longe, d = (t - onde) / 0.085f, d2 = (t - onde - 0.17f) / 0.03f;
				b[k] = a * ((float) Math.exp(-d * d) + 0.5f * (float) Math.exp(-d2 * d2));
				maior = Math.max(maior, b[k]);
			}
			if (maior < 0.02f) continue;
			for (int k = 0; k < 4; k++) {
				int j = i + k * 5;
				v.vertex(m, q[j] / 16, q[j + 1] / 16, q[j + 2] / 16).color((int) (cr * b[k]), (int) (cg * b[k]), (int) (cb * b[k]), 255).texture(0.5f, 0.5f).overlay(net.minecraft.client.render.OverlayTexture.DEFAULT_UV)
						.light(net.minecraft.client.render.LightmapTextureManager.MAX_LIGHT_COORDINATE).normal(m, q[i + 20], q[i + 21], q[i + 22]);
			}
		}
	}

	/** O mesmo, com a peça dobrada no joelho ou no cotovelo: cada ponto gira conforme a altura dele. */
	static void dobrado(Osso o, MatrixStack.Entry m, VertexConsumer v, int luz, int sobre, float dobra, float junta) {
		dobrado(o, m, v, luz, sobre, -1, dobra, junta, 1);
	}

	private static void dobrado(Osso o, MatrixStack.Entry m, VertexConsumer v, int luz, int sobre, int cor, float dobra, float junta, float macio) {
		float[] q = o.dados;
		for (int i = 0; i < q.length; i += TAM) {
			int l = i < o.acesos ? net.minecraft.client.render.LightmapTextureManager.MAX_LIGHT_COORDINATE : luz;
			float a = q[i + 1], b = q[i + 6], c = q[i + 11], d = q[i + 16], menor = Math.min(Math.min(a, b), Math.min(c, d)) - o.py - junta, maior = Math.max(Math.max(a, b), Math.max(c, d)) - o.py - junta;
			boolean cruza = menor < 1.2f * macio && maior > -1.2f * macio;
			int nu = cruza ? tiras(Math.max(Math.abs(a - b), Math.abs(c - d)) / macio) : 1, nw = cruza ? tiras(Math.max(Math.abs(a - d), Math.abs(b - c)) / macio) : 1;
			for (int x = 0; x < nu; x++) for (int y = 0; y < nw; y++) {
				float u0 = (float) x / nu, u1 = (float) (x + 1) / nu, w0 = (float) y / nw, w1 = (float) (y + 1) / nw;
				canto(o, i, u0, w0, m, v, l, sobre, cor, dobra, junta, macio);
				canto(o, i, u1, w0, m, v, l, sobre, cor, dobra, junta, macio);
				canto(o, i, u1, w1, m, v, l, sobre, cor, dobra, junta, macio);
				canto(o, i, u0, w1, m, v, l, sobre, cor, dobra, junta, macio);
			}
		}
	}

	private static int tiras(float alto) {
		return Math.max(1, Math.min(8, (int) Math.ceil(alto / 0.9f)));
	}

	private static void canto(Osso o, int i, float u, float w, MatrixStack.Entry m, VertexConsumer v, int luz, int sobre, int cor, float dobra, float junta, float macio) {
		float[] q = o.dados, r = new float[5];
		for (int k = 0; k < 5; k++) r[k] = (q[i + k] * (1 - u) + q[i + 5 + k] * u) * (1 - w) + (q[i + 15 + k] * (1 - u) + q[i + 10 + k] * u) * w;
		float y = r[1] - o.py, z = r[2] - o.pz, g = Corpo.dobraEm(y, junta, dobra, macio), s = (float) Math.sin(g), c = (float) Math.cos(g), h = y - junta, ny = q[i + 21], nz = q[i + 22];
		v.vertex(m, r[0] / 16, (o.py + junta + h * c - z * s) / 16, (o.pz + h * s + z * c) / 16).color(cor).texture(r[3], r[4]).overlay(sobre).light(luz).normal(m, q[i + 20], ny * c - nz * s, ny * s + nz * c);
	}

	/** Desenha tudo com a hierarquia e o movimento dos ossos. */
	public void desenhar(MatrixStack p, VertexConsumer v, int luz, int sobre, int cor) {
		for (int i = 0; i < ossos.length; i++) if (ossos[i].pai < 0) ramo(i, p, v, luz, sobre, cor);
	}

	private void ramo(int n, MatrixStack p, VertexConsumer v, int luz, int sobre, int cor) {
		Osso o = ossos[n];
		if (o.fora) return;
		p.push();
		p.translate((o.px + o.mx) / 16, (o.py + o.my) / 16, (o.pz + o.mz) / 16);
		float x = o.rx + o.ax, y = o.ry + o.ay, z = o.rz + o.az;
		if (x != 0 || y != 0 || z != 0) p.multiply(new Quaternionf().rotationZYX((float) Math.toRadians(z), (float) Math.toRadians(y), (float) Math.toRadians(x)));
		p.translate(-o.px / 16, -o.py / 16, -o.pz / 16);
		if (o.dobra == 0) desenhar(o, p.peek(), v, luz, sobre, cor);
		else {
			dobrado(o, p.peek(), v, luz, sobre, cor, o.dobra, o.junta, o.macio);
			p.translate(o.px / 16, (o.py + o.junta) / 16, o.pz / 16);
			p.multiply(RotationAxis.POSITIVE_X.rotation(o.dobra));
			p.translate(-o.px / 16, -(o.py + o.junta) / 16, -o.pz / 16);
		}
		for (int i = 0; i < ossos.length; i++) if (ossos[i].pai == n) ramo(i, p, v, luz, sobre, cor);
		p.pop();
	}

	/** Passa a pose deste modelo para outro com os mesmos ossos. */
	Malha comoEm(Malha b) {
		for (int i = 0; i < ossos.length && i < b.ossos.length; i++) {
			Osso o = ossos[i], q = b.ossos[i];
			q.ax = o.ax;
			q.ay = o.ay;
			q.az = o.az;
			q.mx = o.mx;
			q.my = o.my;
			q.mz = o.mz;
			q.fora = o.fora;
			q.dobra = o.dobra;
			q.junta = o.junta;
			q.macio = o.macio;
		}
		return b;
	}

	int indice(String nome) {
		for (int i = 0; i < ossos.length; i++) if (ossos[i].nome.equals(nome)) return i;
		return -1;
	}

	/** Um osso qualquer que tenha desenho; -1 se nenhum. */
	int sorteado(net.minecraft.util.math.random.Random r) {
		for (int k = 0; k < 12 && ossos.length > 0; k++) {
			int i = r.nextInt(ossos.length);
			if (ossos[i].dados.length > 0) return i;
		}
		return -1;
	}

	/** Um ponto da superfície do osso, em blocos. */
	org.joml.Vector3f ponto(int n, net.minecraft.util.math.random.Random r) {
		float[] q = ossos[n].dados;
		if (q.length == 0) return null;
		int i = r.nextInt(q.length / TAM) * TAM;
		return new org.joml.Vector3f((q[i] + q[i + 10]) / 32, (q[i + 1] + q[i + 11]) / 32, (q[i + 2] + q[i + 12]) / 32);
	}

	/** Meio e ponta da arma presa neste osso: a ponta é o vértice mais longe do eixo. */
	org.joml.Vector3f[] lamina(int n) {
		Osso o = ossos[n];
		if (o.ponta == null) {
			o.ponta = new org.joml.Vector3f(o.px / 16, o.py / 16, o.pz / 16);
			org.joml.Vector3f eixo = new org.joml.Vector3f(o.ponta), v = new org.joml.Vector3f();
			for (int i = 0; i < o.dados.length; i += TAM) if (v.set(o.dados[i] / 16, o.dados[i + 1] / 16, o.dados[i + 2] / 16).distanceSquared(eixo) > o.ponta.distanceSquared(eixo)) o.ponta.set(v);
			o.meio = new org.joml.Vector3f(eixo).lerp(o.ponta, 0.4f);
		}
		return new org.joml.Vector3f[]{o.meio, o.ponta};
	}

	/** Matriz do osso com o movimento deste quadro. */
	org.joml.Matrix4f matriz(int n, org.joml.Matrix4f base) {
		Osso o = ossos[n];
		org.joml.Matrix4f m = o.pai < 0 ? new org.joml.Matrix4f(base) : matriz(o.pai, base);
		if (o.pai >= 0 && ossos[o.pai].dobra != 0) {
			Osso q = ossos[o.pai];
			m.translate(q.px / 16, (q.py + q.junta) / 16, q.pz / 16).rotateX(q.dobra).translate(-q.px / 16, -(q.py + q.junta) / 16, -q.pz / 16);
		}
		return m.translate((o.px + o.mx) / 16, (o.py + o.my) / 16, (o.pz + o.mz) / 16)
				.rotate(new Quaternionf().rotationZYX((float) Math.toRadians(o.rz + o.az), (float) Math.toRadians(o.ry + o.ay), (float) Math.toRadians(o.rx + o.ax))).translate(-o.px / 16, -o.py / 16, -o.pz / 16);
	}

	void parar() {
		for (Osso o : ossos) {
			o.ax = o.ay = o.az = o.mx = o.my = o.mz = o.dobra = 0;
			o.fora = false;
		}
	}

	static void girar(MatrixStack p, float x, float y, float z) {
		p.multiply(RotationAxis.POSITIVE_X.rotationDegrees(x));
		p.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(y));
		p.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(z));
	}
}
