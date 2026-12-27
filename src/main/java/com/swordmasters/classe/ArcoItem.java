package com.swordmasters.classe;

import com.swordmasters.Elemento;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.item.BowItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.registry.Registries;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

import java.util.List;

/** Arco elemental: a flecha leva o poder; agachado, saem três. */
public class ArcoItem extends BowItem {
	public final Elemento tipo;
	final Arsenal.Dado dado;

	public ArcoItem(Elemento tipo, Arsenal.Dado d) {
		super(new Settings().maxCount(1).maxDamage(d.arco()).rarity(d.raridade()));
		this.tipo = tipo;
		dado = d;
	}

	@Override
	protected ProjectileEntity createArrowEntity(World m, LivingEntity quem, ItemStack arma, ItemStack flecha, boolean critica) {
		// a flecha comum vira a do elemento; as de poção e a espectral guardam o próprio efeito e levam o poder junto
		ProjectileEntity e;
		if (flecha.isOf(Items.ARROW)) {
			FlechaElemental f = new FlechaElemental(m, quem, flecha.copyWithCount(1), arma, tipo);
			f.setCritical(critica);
			e = f;
		} else e = super.createArrowEntity(m, quem, arma, flecha, critica);
		Arsenal.lancar(e, this);
		return e;
	}

	@Override
	protected void shootAll(ServerWorld m, LivingEntity quem, Hand mao, ItemStack arma, List<ItemStack> flechas, float forca, float desvio, boolean critica, LivingEntity alvo) {
		float v = tipo == Elemento.VENTO ? forca * 1.5f : forca;
		super.shootAll(m, quem, mao, arma, flechas, v, desvio, critica, alvo);
		if (!(quem instanceof PlayerEntity p) || !p.isSneaking() || forca < 1.5f || flechas.isEmpty() || !Arsenal.pagarRajada(p)) return;
		for (int lado : new int[]{-8, 8}) {
			ProjectileEntity e = createArrowEntity(m, quem, arma, new ItemStack(Items.ARROW), critica);
			if (e instanceof PersistentProjectileEntity a) a.pickupType = PersistentProjectileEntity.PickupPermission.CREATIVE_ONLY; // não viram flecha de graça
			e.setVelocity(quem, quem.getPitch(), quem.getYaw() + lado, 0, v, desvio);
			m.spawnEntity(e);
		}
	}

	@Override
	public int getEnchantability() {
		return 20;
	}

	@Override
	public boolean canRepair(ItemStack s, ItemStack gema) {
		return gema.isOf(Registries.ITEM.get(com.swordmasters.SwordMasters.id(dado.reparo())));
	}

	@Override
	public void appendTooltip(ItemStack s, TooltipContext c, List<Text> l, TooltipType t) {
		l.add(Classes.tr("dica.flecha", Classes.tr("cajado." + tipo.id() + ".flecha")).formatted(Formatting.AQUA));
		l.add(Classes.tr("dica.arco", Math.round(dado.forca() * 100 - 100)).formatted(Formatting.GRAY));
	}
}
