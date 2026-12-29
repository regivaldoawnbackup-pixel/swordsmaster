package com.swordmasters.teste;

import com.swordmasters.Elemento;
import com.swordmasters.Mana;
import com.swordmasters.SwordMasters;
import com.swordmasters.classe.ArcoItem;
import com.swordmasters.classe.Arsenal;
import com.swordmasters.classe.Companheiros;
import com.swordmasters.monstro.Companheiro;
import com.swordmasters.monstro.DragaoAlado;
import com.swordmasters.monstro.Monstros;
import com.swordmasters.nivel.Ficha;
import com.swordmasters.nivel.Niveis;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.GameMode;

/** Arcos, escudos e companheiros. */
public class TesteAliados implements FabricGameTest {
	private static Item item(String nome) {
		if (!Registries.ITEM.containsId(SwordMasters.id(nome))) throw new IllegalStateException("item ausente: " + nome);
		return Registries.ITEM.get(SwordMasters.id(nome));
	}

	private static PlayerEntity jogador(TestContext c) {
		PlayerEntity p = c.createMockPlayer(GameMode.SURVIVAL);
		p.setPosition(c.getAbsolutePos(new BlockPos(2, 1, 4)).toBottomCenterPos());
		p.setYaw(-90);
		p.setPitch(5);
		p.setOnGround(true);
		return p;
	}

	private static LivingEntity alvo(TestContext c) {
		LivingEntity e = c.spawnEntity(EntityType.HUSK, new BlockPos(5, 1, 4));
		e.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(1000);
		e.getAttributeInstance(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE).setBaseValue(1);
		e.setHealth(1000);
		((MobEntity) e).setAiDisabled(true);
		return e;
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "arcos", tickLimit = 2700)
	public void arcos(TestContext c) {
		PlayerEntity p = jogador(c);
		c.assertTrue(Arsenal.ARCOS.size() == 32 && Arsenal.ITENS.size() == 128, "arsenal: " + Arsenal.ITENS.size());
		for (int k = 0; k < 32; k++) {
			ArcoItem x = (ArcoItem) Arsenal.ARCOS.get(k);
			boolean fim = k == 31;
			LivingEntity[] e = {null};
			com.swordmasters.teste.Passo.em(c, 2 + k * 80, () -> {
				e[0] = alvo(c);
				Mana.somar(p, 999);
				p.getInventory().clear();
				ItemStack s = new ItemStack(x);
				p.setStackInHand(Hand.MAIN_HAND, s);
				p.getInventory().setStack(5, new ItemStack(Items.ARROW, 10));
				boolean rajada = x.tipo == Elemento.FOGO;
				p.setSneaking(rajada);
				int mana = Mana.de(p);
				x.onStoppedUsing(s, c.getWorld(), p, x.getMaxUseTime(s, p) - 25);
				int n = c.getWorld().getEntitiesByType(com.swordmasters.classe.FlechaElemental.TIPO, p.getBoundingBox().expand(8), a -> true).size();
				c.assertTrue(n >= (rajada ? 3 : 1), "flechas: " + n);
				c.assertTrue(Mana.de(p) == mana - (rajada ? 15 : 0), "mana da rajada");
			});
			com.swordmasters.teste.Passo.em(c, 75 + k * 80, () -> {
				float dano = 1000 - e[0].getHealth();
				c.assertTrue(dano > 8, "arco " + x.tipo + " causou " + dano);
				e[0].discard();
				c.getWorld().getEntitiesByType(com.swordmasters.classe.FlechaElemental.TIPO, p.getBoundingBox().expand(12), a -> true).forEach(net.minecraft.entity.Entity::discard);
				if (fim) c.complete();
			});
		}
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "escudos", tickLimit = 200)
	public void escudos(TestContext c) {
		PlayerEntity p = jogador(c);
		LivingEntity e = alvo(c);
		p.setStackInHand(Hand.OFF_HAND, new ItemStack(item("escudo_sombra")));
		p.setSneaking(true);
		Arsenal.cuidar(p);
		p.damage(e.getDamageSources().mobAttack(e), 10);
		c.assertTrue(p.getHealth() == 20, "bloqueio perfeito: " + p.getHealth());
		com.swordmasters.teste.Passo.em(c, 30, () -> {
			c.assertTrue(Niveis.de(p).fez.contains("perfeito"), "missão do bloqueio");
			c.assertTrue(p.getOffHandStack().getDamage() > 0, "o escudo não gastou");
			p.damage(e.getDamageSources().mobAttack(e), 10);
			float tirou = 20 - p.getHealth();
			c.assertTrue(tirou > 2 && tirou < 4.5f, "escudo de Sombra bloqueia 72%, tirou " + tirou);
		});
		com.swordmasters.teste.Passo.em(c, 60, () -> {
			p.setHealth(20);
			p.setYaw(90); // de costas
			p.damage(e.getDamageSources().mobAttack(e), 10);
			c.assertTrue(20 - p.getHealth() > 7, "bloqueou de costas: " + p.getHealth());
			c.complete();
		});
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "domar", tickLimit = 200)
	public void domar(TestContext c) {
		PlayerEntity p = jogador(c);
		var lobo = c.spawnEntity(Monstros.TIPOS.get("lobo_gelo"), new BlockPos(5, 1, 4));
		lobo.setAiDisabled(true);
		ItemStack s = new ItemStack(item("laco_almas"), 16);
		p.setStackInHand(Hand.MAIN_HAND, s);
		s.use(c.getWorld(), p, Hand.MAIN_HAND);
		c.assertTrue(s.getCount() == 16 && !lobo.isRemoved(), "laçou com a vida cheia");
		lobo.setHealth(1);
		for (int i = 0; i < 12 && !lobo.isRemoved(); i++) s.use(c.getWorld(), p, Hand.MAIN_HAND);
		Ficha f = Niveis.de(p);
		c.assertTrue(lobo.isRemoved() && f.pets.containsKey("lobo") && f.petAtivo.equals("lobo"), "não domou");
		c.assertTrue(p.getInventory().containsAny(java.util.Set.of(item("apito_almas"))), "sem apito");
		Companheiro e = (Companheiro) Companheiros.fora(p);
		c.assertTrue(e != null && Companheiros.bonus(p).get("critico") > 3, "companheiro ou bônus");
		c.assertTrue(!e.damage(p.getDamageSources().playerAttack(p), 5), "o dono feriu o companheiro");
		LivingEntity h = alvo(c);
		e.tryAttack(h);
		c.assertTrue(Math.abs(1000 - h.getHealth() - 11) < 2, "golpe do lobo: " + (1000 - h.getHealth()));
		Companheiros.ganharJunto(p, 5000);
		c.assertTrue(f.pets.get("lobo").nivel > 10 && f.fez.contains("pet10"), "nível: " + f.pets.get("lobo").nivel);
		Ficha copia = Ficha.ler(f.gravar());
		c.assertTrue(copia.pets.get("lobo").nivel == f.pets.get("lobo").nivel && copia.petAtivo.equals("lobo"), "não salvou");
		Companheiros.guardar(p, true);
		c.assertTrue(e.isRemoved() && Companheiros.fora(p) == null, "não guardou");
		c.complete();
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = "aliados", tickLimit = 700)
	public void habilidadesDosCompanheiros(TestContext c) {
		Passo.acordado(c, () -> habilidadesDosCompanheirosAcordado(c));
	}

	private void habilidadesDosCompanheirosAcordado(TestContext c) {
		PlayerEntity p = jogador(c);
		Ficha f = Niveis.de(p);
		for (int k = 0; k < 4; k++) {
			String id = Companheiros.LISTA.get(k).id();
			int de = 14 + k * 130;
			LivingEntity[] h = {null};
			com.swordmasters.teste.Passo.em(c, de, () -> {
				h[0] = alvo(c);
				Ficha.Amigo a = new Ficha.Amigo();
				a.nivel = 50;
				f.pets.put(id, a);
				Companheiros.chamar(p, id);
				((MobEntity) Companheiros.fora(p)).setAiDisabled(true);
				p.setHealth(5);
				Companheiros.cuidar(p);
				if (id.equals("fenix")) c.assertTrue(p.getHealth() > 20 - 1 || p.getHealth() > 5, "a Fênix não curou");
			});
			com.swordmasters.teste.Passo.em(c, de + 20, () -> Companheiros.cuidar(p));
			com.swordmasters.teste.Passo.em(c, de + 110, () -> {
				c.assertTrue(h[0].getHealth() < 960, id + " não usou a habilidade: " + h[0].getHealth());
				h[0].discard();
				Companheiros.guardar(p, false);
			});
		}
		com.swordmasters.teste.Passo.em(c, 530, () -> Companheiros.montar(p));
		com.swordmasters.teste.Passo.em(c, 540, () -> {
			c.assertTrue(p.getVehicle() instanceof DragaoAlado, "não montou: " + p.getVehicle());
			c.assertTrue(!p.getVehicle().damage(p.getDamageSources().generic(), 50), "a montaria se feriu");
			p.stopRiding();
		});
		com.swordmasters.teste.Passo.em(c, 580, () -> {
			Companheiros.cuidar(p);
			c.assertTrue(Companheiros.fora(p) == null, "o dragão não foi embora");
			Companheiros.cuidar(p);
			c.assertTrue(Companheiros.fora(p) instanceof Companheiro, "o filhote não voltou");
			Companheiros.guardar(p, false);
			c.complete();
		});
	}
}
