package com.swordmasters.lendario;

import com.swordmasters.Combate;
import com.swordmasters.EspadaItem;
import com.swordmasters.SwordMasters;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/** O tridente no ar: acerta, solta o efeito do elemento e volta sozinho para a mão do dono. */
public class TridenteLancado extends PersistentProjectileEntity {
	public static final EntityType<TridenteLancado> TIPO = EntityType.Builder.<TridenteLancado>create(TridenteLancado::new, SpawnGroup.MISC)
			.dimensions(0.5f, 0.5f).maxTrackingRange(8).trackingTickInterval(2).build();
	private static final TrackedData<ItemStack> ITEM = DataTracker.registerData(TridenteLancado.class, TrackedDataHandlerRegistry.ITEM_STACK);
	private static final Set<TridenteLancado> VOANDO = new HashSet<>();
	/** Tempo no ar antes de desistir e voltar. */
	private static final int LONGE = 40;

	private UUID quem;
	private int vaga = -1;
	private float dano;
	private boolean volta, copia, virou;
	private int voltando;
	/** O machado gira, atravessa quem encontra e fere de novo na volta. */
	private final Set<UUID> ida = new HashSet<>(), naVolta = new HashSet<>();
	private static final int CRAVADO = 16;

	public TridenteLancado(EntityType<? extends TridenteLancado> t, World m) {
		super(t, m);
	}

	private TridenteLancado(PlayerEntity p, World m, ItemStack s) {
		super(TIPO, p, m, s, null);
		dataTracker.set(ITEM, s.copy());
		quem = p.getUuid();
	}

	public static void registrar() {
		Registry.register(Registries.ENTITY_TYPE, SwordMasters.id("tridente_lancado"), TIPO);
	}

	/** Traz de volta na hora; falso se não há nada longe da mão. */
	public static boolean chamar(PlayerEntity p) {
		boolean tem = false;
		for (TridenteLancado t : Set.copyOf(VOANDO)) if (!t.isRemoved() && t.machado() && p.getUuid().equals(t.quem)) {
			t.volta = true;
			tem = true;
		}
		return tem;
	}

	public boolean machado() {
		return item().getItem() instanceof com.swordmasters.classe.ReliquiaItem;
	}

	private com.swordmasters.classe.ReliquiaItem lua() {
		return (com.swordmasters.classe.ReliquiaItem) item().getItem();
	}

	public boolean parado() {
		return inGround && !isNoClip();
	}

	public static TridenteLancado lancar(PlayerEntity p, ServerWorld m, ItemStack s) {
		float dano = (float) p.getAttributeValue(EntityAttributes.GENERIC_ATTACK_DAMAGE) * 1.1f;
		s.damage(1, p, EquipmentSlot.MAINHAND);
		if (s.isEmpty()) return null;
		TridenteLancado t = new TridenteLancado(p, m, s);
		t.dano = dano;
		t.copia = p.isCreative();
		t.pickupType = t.copia ? PickupPermission.CREATIVE_ONLY : PickupPermission.ALLOWED;
		t.vaga = p.getInventory().selectedSlot;
		t.setVelocity(p, p.getPitch(), p.getYaw(), 0, t.machado() ? 1.7f : 2.6f, t.machado() ? 0 : 0.4f);
		m.spawnEntity(t);
		if (!t.copia) p.getInventory().removeOne(s);
		VOANDO.add(t);
		m.playSoundFromEntity(null, t, com.swordmasters.Sons.no(SoundEvents.ITEM_TRIDENT_THROW.value()), SoundCategory.PLAYERS, 1, 1);
		return t;
	}

	/** Quem sai do mundo leva os tridentes que ainda estavam no ar. */
	public static void recolher(PlayerEntity p) {
		for (TridenteLancado t : Set.copyOf(VOANDO)) if (!t.isRemoved() && p.getUuid().equals(t.quem)) t.pegar(p);
	}

	/** No fim de cada tick: o dono mudou de mundo ou foi parar longe, então a arma volta na hora, antes que o lugar se descarregue. */
	public static void passar() {
		if (VOANDO.isEmpty()) return;
		for (TridenteLancado t : Set.copyOf(VOANDO)) if (!t.isRemoved() && t.dono() instanceof PlayerEntity p && p.isAlive() && (p.getWorld() != t.getWorld() || p.squaredDistanceTo(t) > 96 * 96)) t.pegar(p);
	}

	/** Esvazia uma arena sem levar embora o que é dos jogadores: armas no ar voltam para a mão. */
	public static void varrer(ServerWorld m, net.minecraft.util.math.Box b) {
		for (Entity e : m.getOtherEntities(null, b, e -> !(e instanceof PlayerEntity))) {
			if (e instanceof TridenteLancado t && !t.isRemoved() && t.dono() instanceof PlayerEntity p) t.pegar(p);
			else {
				if (e instanceof net.minecraft.entity.projectile.TridentEntity t && t.pickupType == PickupPermission.ALLOWED && t.getOwner() instanceof PlayerEntity p) com.swordmasters.Util.dar(p, t.getItemStack().copy());
				e.discard();
			}
		}
	}

	public static void limpar() {
		VOANDO.clear();
	}

	public ItemStack item() {
		return dataTracker.get(ITEM);
	}

	@Override
	protected void initDataTracker(DataTracker.Builder b) {
		super.initDataTracker(b);
		b.add(ITEM, ItemStack.EMPTY);
	}

	private PlayerEntity dono() {
		if (getOwner() instanceof PlayerEntity p) return p;
		return getServer() == null || quem == null ? null : getServer().getPlayerManager().getPlayer(quem);
	}

	private void pegar(PlayerEntity p) {
		if (!copia) {
			ItemStack s = getItemStack().copy();
			var i = p.getInventory();
			if (vaga >= 0 && vaga < 9 && i.getStack(vaga).isEmpty()) i.setStack(vaga, s);
			else if (!i.insertStack(s)) p.dropItem(s, false);
		}
		if (machado()) {
			com.swordmasters.classe.Estados.ligar(p, "lua_volta", 2); // o golpe logo depois de pegar vale dobrado
			p.swingHand(net.minecraft.util.Hand.MAIN_HAND, true);
			getWorld().playSound(null, p.getBlockPos(), com.swordmasters.Sons.no(SoundEvents.ITEM_MACE_SMASH_AIR), SoundCategory.PLAYERS, 0.8f, 1.3f);
		}
		getWorld().playSound(null, p.getBlockPos(), com.swordmasters.Sons.no(SoundEvents.ENTITY_ITEM_PICKUP), SoundCategory.PLAYERS, 0.6f, 0.8f);
		discard();
	}

	@Override
	public void remove(RemovalReason r) {
		VOANDO.remove(this);
		super.remove(r);
	}

	@Override
	public void tick() {
		boolean abismo = getY() < getWorld().getBottomY() - 6;
		boolean gira = machado();
		if (inGroundTime > (gira ? CRAVADO : 2) || age > (gira && !inGround ? lua().alcance() : LONGE) || abismo) volta = true;
		if (gira && getWorld() instanceof ServerWorld m && !parado()) {
			lua().brilho(m, getPos(), 3);
			if (age % 2 == 0) com.swordmasters.Util.faisca(m, com.swordmasters.Elemento.ASTRAL, getPos());
			if (age % 5 == 0) m.playSoundFromEntity(null, this, com.swordmasters.Sons.no(SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP), SoundCategory.PLAYERS, 0.7f, 0.7f);
			if (volta && dono() instanceof PlayerEntity p) for (LivingEntity e : m.getEntitiesByClass(LivingEntity.class, getBoundingBox().expand(1.1), x -> x.isAlive() && x != p && serve(x))) if (naVolta.add(e.getUuid())) bater(p, e, 0.8f);
		}
		if (volta || isNoClip()) {
			PlayerEntity p = getWorld().isClient ? (getOwner() instanceof PlayerEntity q ? q : null) : dono();
			if (p != null && !getWorld().isClient) {
				if (!p.isAlive()) { // o dono caiu: fica onde ele caiu
					if (!copia) p.dropStack(getItemStack().copy());
					discard();
					return;
				}
				if (p.getWorld() != getWorld() || p.squaredDistanceTo(this) < 3.2) {
					pegar(p);
					return;
				}
			}
			if (p != null) {
				setNoClip(true);
				Vec3d v = p.getEyePos().subtract(0, 0.5, 0).subtract(getPos());
				setVelocity(v.normalize().multiply(Math.min(v.length(), 1.2 + voltando * 0.03)));
				if (voltando++ == 0) playSound(com.swordmasters.Sons.no(SoundEvents.ITEM_TRIDENT_RETURN), 2, 1);
			} else if (abismo) setVelocity(Vec3d.ZERO);
		}
		super.tick();
		if (isNoClip()) { // volta de costas, com a ponta para onde estava indo
			Vec3d v = getVelocity();
			if (v.lengthSquared() > 1e-4) {
				boolean ja = virou;
				setYaw((float) Math.toDegrees(Math.atan2(-v.x, -v.z)));
				setPitch((float) Math.toDegrees(Math.atan2(-v.y, v.horizontalLength())));
				if (!ja) {
					prevYaw = getYaw();
					prevPitch = getPitch();
				}
				virou = true;
			}
		}
	}

	@Override
	protected double getGravity() {
		return volta || isNoClip() || machado() ? 0 : super.getGravity();
	}

	@Override
	protected EntityHitResult getEntityCollision(Vec3d a, Vec3d b) {
		return volta || isNoClip() ? null : super.getEntityCollision(a, b);
	}

	private void bater(PlayerEntity p, Entity e, float parte) {
		e.timeUntilRegen = 0;
		if (!e.damage(getDamageSources().trident(this, p), dano * parte)) return;
		if (e instanceof LivingEntity a) {
			knockback(a, getDamageSources().trident(this, p));
			getItemStack().getItem().postHit(getItemStack(), a, p);
		}
		playSound(com.swordmasters.Sons.no(SoundEvents.ITEM_TRIDENT_HIT), 1, 0.8f);
	}

	/** Só monstros e quem o dono já podia ferir; quem já levou o golpe da ida não leva de novo. */
	@Override
	protected boolean canHit(Entity e) {
		if (!machado()) return super.canHit(e);
		return super.canHit(e) && !ida.contains(e.getUuid()) && serve(e);
	}

	/** Bichos, aldeões e aliados ficam de fora. */
	private static boolean serve(Entity e) {
		return e instanceof net.minecraft.entity.mob.Monster && !(e instanceof com.swordmasters.monstro.Soldado) || e instanceof PlayerEntity || e instanceof net.minecraft.entity.boss.dragon.EnderDragonPart;
	}

	@Override
	protected void onEntityHit(EntityHitResult h) {
		if (getWorld().isClient) return;
		if (machado()) {
			if (ida.add(h.getEntity().getUuid()) && dono() instanceof PlayerEntity p) bater(p, h.getEntity(), 1);
			if (ida.size() >= lua().atravessa()) volta = true;
			return;
		}
		Entity e = h.getEntity(), d = getOwner();
		volta = true;
		if (e.damage(getDamageSources().trident(this, d == null ? this : d), dano) && e instanceof LivingEntity a && d instanceof PlayerEntity p && getItemStack().getItem() instanceof EspadaItem x) {
			knockback(a, getDamageSources().trident(this, d));
			Combate.aoAcertar(p, a, x);
		}
		setVelocity(getVelocity().multiply(-0.1));
		playSound(com.swordmasters.Sons.no(SoundEvents.ITEM_TRIDENT_HIT), 1, 1);
	}

	@Override
	public void onPlayerCollision(PlayerEntity p) {
		if (!getWorld().isClient && (inGround || isNoClip()) && p.getUuid().equals(quem)) pegar(p);
	}

	@Override
	protected ItemStack getDefaultItemStack() {
		return new ItemStack(Items.TRIDENT);
	}

	@Override
	protected SoundEvent getHitSound() {
		return com.swordmasters.Sons.no(SoundEvents.ITEM_TRIDENT_HIT_GROUND);
	}

	@Override
	protected void age() {}

	@Override
	protected float getDragInWater() {
		return 0.99f;
	}

	@Override
	public boolean shouldRender(double x, double y, double z) {
		return true;
	}

	@Override
	public void writeCustomDataToNbt(NbtCompound n) {
		super.writeCustomDataToNbt(n);
		if (quem != null) n.putUuid("quem", quem);
		n.putInt("vaga", vaga);
		n.putFloat("golpe", dano);
		n.putBoolean("copia", copia);
	}

	@Override
	public void readCustomDataFromNbt(NbtCompound n) {
		super.readCustomDataFromNbt(n);
		if (n.containsUuid("quem")) quem = n.getUuid("quem");
		vaga = n.getInt("vaga");
		dano = n.getFloat("golpe");
		copia = n.getBoolean("copia");
		volta = true;
		dataTracker.set(ITEM, getItemStack());
	}
}
