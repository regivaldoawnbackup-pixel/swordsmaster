package com.swordmasters;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

import java.util.LinkedHashMap;
import java.util.Map;

/** Partícula do mod: qual desenho, a cor (as dos elementos já vêm pintadas) e o tamanho. */
public record Po(ParticleType<Po> tipo, int cor, float tamanho) implements ParticleEffect {
	public static final Map<String, ParticleType<Po>> TIPOS = new LinkedHashMap<>();

	public static void registrar() {
		for (String n : Dados.linhas("particulas.txt")) TIPOS.put(n, Registry.register(Registries.PARTICLE_TYPE, SwordMasters.id(n), novo()));
	}

	private static ParticleType<Po> novo() {
		return FabricParticleTypes.complex(false, Po::codec, Po::pacote);
	}

	private static MapCodec<Po> codec(ParticleType<Po> t) {
		return RecordCodecBuilder.mapCodec(i -> i.group(Codec.INT.optionalFieldOf("cor", 0xFFFFFF).forGetter(Po::cor), Codec.FLOAT.optionalFieldOf("tamanho", 1f).forGetter(Po::tamanho)).apply(i, (c, n) -> new Po(t, c, n)));
	}

	private static PacketCodec<RegistryByteBuf, Po> pacote(ParticleType<Po> t) {
		return PacketCodec.ofStatic((b, p) -> {
			b.writeInt(p.cor);
			b.writeFloat(p.tamanho);
		}, b -> new Po(t, b.readInt(), b.readFloat()));
	}

	public static Po de(Elemento e, float tamanho) {
		return new Po(TIPOS.get(e.id()), 0xFFFFFF, tamanho);
	}

	public static Po de(String nome, int cor, float tamanho) {
		return new Po(TIPOS.get(nome), cor, tamanho);
	}

	/** "fogo" ou "runa#ff8800". */
	public static Po ler(String s, float tamanho) {
		int c = s.indexOf('#');
		return c < 0 ? de(s, 0xFFFFFF, tamanho) : de(s.substring(0, c), Integer.parseInt(s.substring(c + 1), 16), tamanho);
	}

	@Override
	public ParticleType<Po> getType() {
		return tipo;
	}
}
