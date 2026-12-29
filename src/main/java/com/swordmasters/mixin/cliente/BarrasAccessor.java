package com.swordmasters.mixin.cliente;

import net.minecraft.client.gui.hud.BossBarHud;
import net.minecraft.client.gui.hud.ClientBossBar;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Map;
import java.util.UUID;

/** Quantas barras de chefe estão na tela, para o cartão de missão sair de baixo delas. */
@Mixin(BossBarHud.class)
public interface BarrasAccessor {
	@Accessor("bossBars")
	Map<UUID, ClientBossBar> swordmasters$barras();
}
