package com.swordmasters.teste;

import com.swordmasters.Elemento;
import com.swordmasters.SwordMasters;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.entity.passive.CowEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.GameMode;

import java.util.EnumSet;
import java.util.Set;

public class TesteEspadas implements FabricGameTest {
	private static final Set<Elemento> FEREM_EM_AREA =
			EnumSet.of(Elemento.FOGO, Elemento.GELO, Elemento.RAIO, Elemento.TERRA, Elemento.LUZ);

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
	public void dadosCarregam(TestContext contexto) {
		var servidor = contexto.getWorld().getServer();
		for (Elemento e : Elemento.values()) {
			contexto.assertTrue(Registries.ITEM.containsId(SwordMasters.id(e.id)), "item ausente: " + e.id);
			contexto.assertTrue(servidor.getRecipeManager().get(SwordMasters.id(e.id)).isPresent(), "receita ausente: " + e.id);
			contexto.assertTrue(new ItemStack(espada(e)).isIn(ItemTags.SWORDS), "fora da tag de espadas: " + e.id);
		}
		for (String nome : new String[]{"primeira", "todas"}) {
			contexto.assertTrue(servidor.getAdvancementLoader().get(SwordMasters.id(nome)) != null, "conquista ausente: " + nome);
		}
		contexto.complete();
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
	public void poderesFuncionam(TestContext contexto) {
		for (Elemento e : Elemento.values()) {
			PlayerEntity jogador = contexto.createMockPlayer(GameMode.SURVIVAL);
			BlockPos centro = contexto.getAbsolutePos(new BlockPos(3, 2, 3));
			jogador.setPosition(centro.toCenterPos());
			ZombieEntity zumbi = contexto.spawnEntity(EntityType.ZOMBIE, new BlockPos(4, 2, 3));
			CowEntity vaca = contexto.spawnEntity(EntityType.COW, new BlockPos(2, 2, 3));

			ItemStack stack = new ItemStack(espada(e));
			jogador.setStackInHand(Hand.MAIN_HAND, stack);
			stack.getItem().postHit(stack, zumbi, jogador);
			if (e == Elemento.LUZ) {
				contexto.assertTrue(zumbi.getHealth() < zumbi.getMaxHealth(), "luz sem dano extra em zumbi");
			}

			zumbi.setHealth(zumbi.getMaxHealth());
			stack.use(contexto.getWorld(), jogador, Hand.MAIN_HAND);
			contexto.assertTrue(jogador.getItemCooldownManager().isCoolingDown(stack.getItem()), "sem recarga: " + e.id);
			contexto.assertTrue(stack.getDamage() == 2, "desgaste errado: " + e.id);
			contexto.assertTrue(vaca.getHealth() == vaca.getMaxHealth(), "feriu animal: " + e.id);
			contexto.assertTrue((zumbi.getHealth() < zumbi.getMaxHealth()) == FEREM_EM_AREA.contains(e), "dano em area errado: " + e.id);

			zumbi.discard();
			vaca.discard();
		}
		contexto.complete();
	}

	private static Item espada(Elemento e) {
		return Registries.ITEM.get(SwordMasters.id(e.id));
	}
}
