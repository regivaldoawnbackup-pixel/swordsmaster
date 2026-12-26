package com.swordmasters.teste.mixin;

import net.minecraft.server.world.ServerChunkManager;
import net.minecraft.world.chunk.ChunkStatus;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerChunkManager.class)
public class PedidosMixin {
	@Inject(method = "getChunkFuture(IILnet/minecraft/world/chunk/ChunkStatus;Z)Ljava/util/concurrent/CompletableFuture;", at = @At("HEAD"))
	private void anotar(int x, int z, ChunkStatus s, boolean cria, CallbackInfoReturnable<?> i) {
		if (!cria) return;
		StringBuilder b = new StringBuilder(s.toString());
		int n = 0;
		for (var e : new Throwable().getStackTrace()) if (n++ > 2 && n < 24) b.append(" < ").append(e.getClassName().replaceAll(".*\\.", "")).append('.').append(e.getMethodName()).append(':').append(e.getLineNumber());
		com.swordmasters.teste.Pedidos.anotar(b.toString(), x + "," + z);
	}
}
