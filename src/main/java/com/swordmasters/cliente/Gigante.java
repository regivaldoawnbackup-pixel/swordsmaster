package com.swordmasters.cliente;

import com.swordmasters.monstro.Tita;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** Dobra os braços do Titã para o punho chegar aonde a luta diz que ele está. */
final class Gigante {
	private Gigante() {}

	static void posar(Tita t, Malha a, float idade, float escala) {
		float delta = Math.max(0, Math.min(1, idade - t.age));
		Malha.Osso corpo = a.osso("corpo"), cabeca = a.osso("cabeca"), nucleo = a.osso("nucleo");
		if (corpo == null || cabeca == null) return;
		float s = (float) Math.sin(idade * 0.045);
		corpo.ax += t.debruca(delta) + s * 0.8f;
		// a cabeça procura quem está na arena, mesmo debruçada
		cabeca.ax += -t.debruca(delta) * 0.55f + (t.pose() == Tita.OLHAR ? 14 : 4) + s;
		cabeca.ay += (float) Math.sin(idade * 0.021) * 9;
		if (nucleo != null) {
			float bate = (float) Math.abs(Math.sin(idade * (t.exposto() ? 0.35f : 0.08f)));
			nucleo.mz -= t.exposto() ? 6 + bate * 3 : bate;
			nucleo.az += idade * (t.exposto() ? 6 : 1.2f) % 360;
		}
		Matrix4f base = new Matrix4f();
		for (int i = 0; i < 2; i++) {
			int lado = i == 0 ? -1 : 1;
			String n = i == 0 ? "direito" : "esquerdo";
			Malha.Osso b = a.osso("braco_" + n), e = a.osso("antebraco_" + n);
			int ponta = a.indice("ponta_" + n);
			if (b == null || e == null || ponta < 0) continue;
			if (t.quebrado(lado)) { // só o toco do ombro, caído
				e.fora = true;
				b.ax = -18 + s * 3;
				b.az = -lado * 10;
				continue;
			}
			Vec3d q = t.punho(lado, delta);
			// do mundo para o modelo: ele olha sempre para o sul
			Vector3f alvo = new Vector3f((float) q.x / escala, 1.501f - (float) q.y / escala, (float) -q.z / escala);
			resolver(a, b, e, ponta, base, t.braco[i], alvo);
		}
	}

	/** Procura os três ângulos aos poucos, partindo dos do quadro anterior. */
	private static void resolver(Malha a, Malha.Osso b, Malha.Osso e, int ponta, Matrix4f base, float[] p, Vector3f alvo) {
		Vector3f aqui = new Vector3f(), v = new Vector3f();
		float[][] j = new float[3][3];
		for (int volta = 0; volta < 10; volta++) {
			onde(a, b, e, ponta, base, p, aqui);
			float dx = alvo.x - aqui.x, dy = alvo.y - aqui.y, dz = alvo.z - aqui.z;
			if (dx * dx + dy * dy + dz * dz < 0.0004f) break;
			for (int k = 0; k < 3; k++) {
				float guarda = p[k];
				p[k] += 1;
				onde(a, b, e, ponta, base, p, v);
				p[k] = guarda;
				j[k][0] = v.x - aqui.x;
				j[k][1] = v.y - aqui.y;
				j[k][2] = v.z - aqui.z;
			}
			// mínimos quadrados amortecidos: (JJt + l) dp = J e
			float[][] m = new float[3][4];
			for (int r = 0; r < 3; r++) {
				for (int c = 0; c < 3; c++) m[r][c] = j[r][0] * j[c][0] + j[r][1] * j[c][1] + j[r][2] * j[c][2] + (r == c ? 0.0006f : 0);
				m[r][3] = j[r][0] * dx + j[r][1] * dy + j[r][2] * dz;
			}
			for (int c = 0; c < 3; c++) {
				float d = m[c][c];
				if (Math.abs(d) < 1e-9f) return;
				for (int k = c; k < 4; k++) m[c][k] /= d;
				for (int r = 0; r < 3; r++) if (r != c) {
					float f = m[r][c];
					for (int k = c; k < 4; k++) m[r][k] -= f * m[c][k];
				}
			}
			for (int k = 0; k < 3; k++) p[k] += Math.max(-24, Math.min(24, m[k][3]));
			p[0] = Math.max(-190, Math.min(60, p[0]));
			p[1] = Math.max(-100, Math.min(100, p[1]));
			p[2] = Math.max(-150, Math.min(-3, p[2])); // o cotovelo só dobra para a frente
		}
		onde(a, b, e, ponta, base, p, aqui);
	}

	private static void onde(Malha a, Malha.Osso b, Malha.Osso e, int ponta, Matrix4f base, float[] p, Vector3f r) {
		b.ax = p[0];
		b.az = p[1];
		e.ax = p[2];
		Malha.Osso o = a.ossos[ponta];
		a.matriz(ponta, base).transformPosition(o.px / 16, o.py / 16, o.pz / 16, r);
	}
}
