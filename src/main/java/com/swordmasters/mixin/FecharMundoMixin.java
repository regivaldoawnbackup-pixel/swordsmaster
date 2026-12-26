package com.swordmasters.mixin;

import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import java.util.function.BooleanSupplier;

/**
 * Ao fechar o mundo, o Minecraft 1.21.1 pode girar para sempre tentando descarregar um chunk que ainda espera
 * uma tarefa da própria thread. Com um prazo por volta, o laço de fora roda essas tarefas e o mundo termina de salvar.
 */
@Mixin(MinecraftServer.class)
public class FecharMundoMixin {
	@ModifyArg(method = "shutdown", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/world/ServerChunkManager;tick(Ljava/util/function/BooleanSupplier;Z)V"), index = 0, require = 0)
	private BooleanSupplier swordmasters$prazo(BooleanSupplier sempre) {
		long fim = System.nanoTime() + 50_000_000L;
		return () -> System.nanoTime() < fim && sempre.getAsBoolean();
	}
}
