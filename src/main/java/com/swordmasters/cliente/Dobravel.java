package com.swordmasters.cliente;

import net.minecraft.client.model.ModelPart;

/** Uma parte do corpo que dobra no meio: joelho ou cotovelo. */
public interface Dobravel {
	/** Quanto dobra, em radianos, e em que altura da peça fica a junta, em pixels. */
	void swordmasters$dobrar(float angulo, float junta);

	float swordmasters$dobra();

	float swordmasters$junta();

	static void dobrar(ModelPart p, float angulo, float junta) {
		((Dobravel) (Object) p).swordmasters$dobrar(angulo, junta);
	}

	static float dobra(ModelPart p) {
		return ((Dobravel) (Object) p).swordmasters$dobra();
	}

	static float junta(ModelPart p) {
		return ((Dobravel) (Object) p).swordmasters$junta();
	}
}
