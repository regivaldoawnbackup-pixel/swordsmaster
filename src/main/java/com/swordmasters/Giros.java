package com.swordmasters;

import org.joml.Quaternionf;
import org.joml.Vector3f;

/** Contas de giro que servem ao jogo e aos testes. */
public final class Giros {
	private Giros() {}

	/** Os ângulos (x, y, z), em radianos, que refazem este giro com rotationZYX. O getEulerAnglesZYX da biblioteca do jogo devolve outros. */
	public static Vector3f angulos(Quaternionf q) {
		float x = q.x, y = q.y, z = q.z, w = q.w;
		return new Vector3f((float) Math.atan2(2 * (y * z + w * x), 1 - 2 * (x * x + y * y)), (float) Math.asin(Math.max(-1, Math.min(1, 2 * (w * y - x * z)))), (float) Math.atan2(2 * (x * y + w * z), 1 - 2 * (y * y + z * z)));
	}
}
