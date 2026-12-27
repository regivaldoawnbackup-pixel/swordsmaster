package com.swordmasters;

import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.SoundEvent;

import java.util.List;

/** Sons próprios do mod; em Util.som, use "+" na frente do nome. */
public final class Sons {
	public static final List<String> TODOS = Dados.linhas("sons.txt");

	private Sons() {}

	public static void registrar() {
		for (String n : TODOS) Registry.register(Registries.SOUND_EVENT, SwordMasters.id(n), SoundEvent.of(SwordMasters.id(n)));
	}

	public static SoundEvent de(String n) {
		return Registries.SOUND_EVENT.get(SwordMasters.id(n));
	}
}
