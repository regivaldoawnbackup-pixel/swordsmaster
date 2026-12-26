package com.swordmasters.mixin;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.BooleanSupplier;

/**
 * Ao fechar o mundo com chunks ainda sendo gerados, o Minecraft 1.21.1 pode girar para sempre: ele tenta descarregar
 * um chunk que espera uma tarefa da própria thread, e essa tarefa nunca ganha a vez. Aqui cada volta tem prazo
 * e, antes da próxima, as tarefas dos chunks rodam.
 */
@Mixin(MinecraftServer.class)
public class FecharMundoMixin {
	@ModifyArg(method = "shutdown", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/world/ServerChunkManager;tick(Ljava/util/function/BooleanSupplier;Z)V"), index = 0, require = 0)
	private BooleanSupplier swordmasters$prazo(BooleanSupplier sempre) {
		long fim = System.nanoTime() + 20_000_000L;
		return () -> System.nanoTime() < fim && sempre.getAsBoolean();
	}

	@Inject(method = "shutdown", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/MinecraftServer;runTasksTillTickEnd()V"), require = 0)
	private void swordmasters$tarefas(CallbackInfo i) {
		for (ServerWorld m : ((MinecraftServer) (Object) this).getWorlds()) {
			long fim = System.nanoTime() + 10_000_000L;
			while (System.nanoTime() < fim && m.getChunkManager().executeQueuedTasks()) { }
		}
	}
}
