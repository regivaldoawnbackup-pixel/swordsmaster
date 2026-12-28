package com.swordmasters.classe;

import com.swordmasters.Elemento;
import com.swordmasters.SwordMasters;
import com.swordmasters.Util;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.BlockStateParticleEffect;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.world.World;

/** A flecha que sai dos arcos do mod: tem a cor e o rastro do elemento e solta o poder onde bater. */
public class FlechaElemental extends PersistentProjectileEntity {
	public static final EntityType<FlechaElemental> TIPO = EntityType.Builder.<FlechaElemental>create(FlechaElemental::new, SpawnGroup.MISC)
			.dimensions(0.5f, 0.5f).eyeHeight(0.13f).maxTrackingRange(4).trackingTickInterval(20).build();
	private static final TrackedData<Byte> COR = DataTracker.registerData(FlechaElemental.class, TrackedDataHandlerRegistry.BYTE);
	private static final Elemento[] TODOS = Elemento.values();
	private boolean soltou;
	/** Só para enfeitar: não fere, não acende nada e some em pouco tempo. */
	private int vida = -1;

	void enfeite(PlayerEntity p, Elemento e, int ticks) {
		setOwner(p);
		dataTracker.set(COR, (byte) e.ordinal());
		pickupType = PickupPermission.DISALLOWED;
		vida = ticks;
		soltou = true;
		setNoGravity(true);
		setSilent(true);
	}

	@Override
	protected boolean canHit(net.minecraft.entity.Entity e) {
		return vida < 0 && super.canHit(e);
	}

	@Override
	public boolean shouldSave() {
		return vida < 0 && super.shouldSave();
	}

	public FlechaElemental(EntityType<? extends FlechaElemental> t, World m) {
		super(t, m);
	}

	FlechaElemental(World m, LivingEntity quem, ItemStack flecha, ItemStack arco, Elemento e) {
		super(TIPO, quem, m, flecha, arco);
		dataTracker.set(COR, (byte) e.ordinal());
		if (e == Elemento.FOGO || e == Elemento.DRAGAO) setOnFireForTicks(200); // chama de verdade: acende fogueiras e velas
	}

	public static void registrar() {
		Registry.register(Registries.ENTITY_TYPE, SwordMasters.id("flecha_elemental"), TIPO);
	}

	public Elemento elemento() {
		return TODOS[Math.floorMod(dataTracker.get(COR), TODOS.length)];
	}

	@Override
	protected void initDataTracker(DataTracker.Builder b) {
		super.initDataTracker(b);
		b.add(COR, (byte) 0);
	}

	private ParticleEffect rastro(Elemento e) {
		return switch (e) {
			case FOGO -> ParticleTypes.FLAME;
			case GELO -> ParticleTypes.SNOWFLAKE;
			case RAIO -> ParticleTypes.ELECTRIC_SPARK;
			case AGUA -> ParticleTypes.SPLASH;
			case VENTO -> Util.po(e, 0.6f);
			case VENENO -> ParticleTypes.ITEM_SLIME;
			case TERRA -> new BlockStateParticleEffect(ParticleTypes.BLOCK, net.minecraft.block.Blocks.DIRT.getDefaultState());
			case SOMBRA -> ParticleTypes.LARGE_SMOKE;
			case LUZ, ASTRAL -> ParticleTypes.END_ROD;
			case VAZIO, CAOS -> ParticleTypes.REVERSE_PORTAL;
			case WITHER -> ParticleTypes.SOUL;
			case DRAGAO -> ParticleTypes.DRAGON_BREATH;
			case SUPREMO -> ParticleTypes.SOUL_FIRE_FLAME;
			default -> Util.po(e, 1);
		};
	}

	@Override
	public void tick() {
		super.tick();
		if (vida >= 0 && !getWorld().isClient && age > vida + (inGround ? 12 : 0)) {
			discard();
			return;
		}
		if (!getWorld().isClient || inGround) return;
		Elemento e = elemento();
		var v = getVelocity();
		if (age < 2) return; // não tapa a visão de quem atirou
		for (int i = 0; i < 3; i++) {
			double f = i / 3.0;
			getWorld().addParticle(i == 0 ? Util.po(e, 1.1f) : rastro(e), getX() - v.x * f, getY() - v.y * f, getZ() - v.z * f, v.x * 0.05, v.y * 0.05, v.z * 0.05);
		}
	}

	/** Errou o alvo: o poder sai no chão ou na parede e pega quem estiver perto. */
	@Override
	protected void onBlockHit(BlockHitResult h) {
		super.onBlockHit(h);
		if (soltou || !(getWorld() instanceof ServerWorld m) || !(getOwner() instanceof PlayerEntity p)) return;
		soltou = true;
		extinguish();
		Arsenal.impacto(elemento(), p, m, h.getPos(), getDamage() * getVelocity().length());
	}

	@Override
	protected ItemStack getDefaultItemStack() {
		return new ItemStack(Items.ARROW);
	}

	@Override
	public void writeCustomDataToNbt(NbtCompound n) {
		super.writeCustomDataToNbt(n);
		n.putByte("cor", dataTracker.get(COR));
		n.putBoolean("soltou", soltou);
	}

	@Override
	public void readCustomDataFromNbt(NbtCompound n) {
		super.readCustomDataFromNbt(n);
		dataTracker.set(COR, n.getByte("cor"));
		soltou = n.getBoolean("soltou");
	}
}
