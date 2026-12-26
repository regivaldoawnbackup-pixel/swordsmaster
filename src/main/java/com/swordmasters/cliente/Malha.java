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
		/** Movimento deste quadro: rotação em graus e posição em pixels. */
		public float ax, ay, az, mx, my, mz;

		private Osso(float[] dados) {
			nome = "t";
			pai = -1;
			px = py = pz = rx = ry = rz = 0;
			this.dados = dados;
		}

		private Osso(DataInputStream d) throws IOException {
			byte[] n = new byte[d.readShort()];
			d.readFully(n);
			nome = new String(n, java.nio.charset.StandardCharsets.UTF_8);
			pai = d.readShort();
			px = d.readFloat();
			py = d.readFloat();
			pz = d.readFloat();
			rx = d.readFloat();
			ry = d.readFloat();
			rz = d.readFloat();
			dados = new float[d.readInt() * TAM];
			for (int i = 0; i < dados.length; i++) dados[i] = d.readFloat();
		}
	}

	public final Osso[] ossos;

	/** Formato curto das armas: um osso só, tudo em números inteiros. */
	private static Osso curto(DataInputStream d) throws IOException {
		float[] q = new float[d.readInt() * TAM];
		for (int i = 0; i < q.length; i += TAM) {
			for (int k = 0; k < 20; k++) q[i + k] = d.readShort() / (k % 5 < 3 ? 800f : 8192f);
			for (int k = 20; k < 23; k++) q[i + k] = d.readByte() / 127f;
		}
		return new Osso(q);
	}

	private Malha(Osso[] ossos) {
		this.ossos = ossos;
	}

	public static Malha de(String nome) {
		return PRONTAS.computeIfAbsent(nome, k -> {
			try (var d = new DataInputStream(new BufferedInputStream(MinecraftClient.getInstance().getResourceManager().open(SwordMasters.id("malhas/" + k + ".bin"))))) {
				int n = d.readInt();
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
		for (int i = 0; i < q.length; i += TAM)
			for (int k = 0; k < 4; k++) {
				int j = i + k * 5;
				v.vertex(m, q[j] / 16, q[j + 1] / 16, q[j + 2] / 16).color(cor).texture(q[j + 3], q[j + 4]).overlay(sobre).light(luz).normal(m, q[i + 20], q[i + 21], q[i + 22]);
			}
	}

	/** Desenha tudo com a hierarquia e o movimento dos ossos. */
	public void desenhar(MatrixStack p, VertexConsumer v, int luz, int sobre, int cor) {
		for (int i = 0; i < ossos.length; i++) if (ossos[i].pai < 0) ramo(i, p, v, luz, sobre, cor);
	}

	private void ramo(int n, MatrixStack p, VertexConsumer v, int luz, int sobre, int cor) {
		Osso o = ossos[n];
		p.push();
		p.translate((o.px + o.mx) / 16, (o.py + o.my) / 16, (o.pz + o.mz) / 16);
		float x = o.rx + o.ax, y = o.ry + o.ay, z = o.rz + o.az;
		if (x != 0 || y != 0 || z != 0) p.multiply(new Quaternionf().rotationZYX((float) Math.toRadians(z), (float) Math.toRadians(y), (float) Math.toRadians(x)));
		p.translate(-o.px / 16, -o.py / 16, -o.pz / 16);
		desenhar(o, p.peek(), v, luz, sobre, cor);
		for (int i = 0; i < ossos.length; i++) if (ossos[i].pai == n) ramo(i, p, v, luz, sobre, cor);
		p.pop();
	}

	void parar() {
		for (Osso o : ossos) o.ax = o.ay = o.az = o.mx = o.my = o.mz = 0;
	}

	static void girar(MatrixStack p, float x, float y, float z) {
		p.multiply(RotationAxis.POSITIVE_X.rotationDegrees(x));
		p.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(y));
		p.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(z));
	}
}
