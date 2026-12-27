package com.swordmasters.monstro;

import com.swordmasters.SwordMasters;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundFarGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.entity.boss.ServerBossBar;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/** Qualquer monstro ou chefe do SwordMasters; o que muda entre eles está na espécie. */
public class Monstro extends HostileEntity {
	/** Avisos do servidor para o modelo levantar os braços. */
	public final Especie especie;
	private final ServerBossBar barra;
	private int espera = 60, ultimo = -1;
	private boolean furioso, decidiu, ultimaForca;
	/** Chefe de quem joga no Pesadelo: ataques a mais e prêmio próprio. */
	public boolean pesadelo;
	private int golpes;
	private Vec3d casa;
	/** Quantas vezes mais aguenta; cresce com o andar da masmorra. */
	public float resiste = 1;
	private PlayerEntity premiado;
	/** Só no cliente: animação especial em andamento. */
	public String especial = "";
	public int especialDesde;

	public Monstro(EntityType<? extends Monstro> tipo, World mundo, Especie especie) {
		super(tipo, mundo);
		this.especie = especie;
		this.experiencePoints = especie.xp();
		this.barra = especie.chefe() ? new ServerBossBar(getType().getName(), BossBar.Color.PURPLE, BossBar.Style.NOTCHED_10) : null;
		if (especie.chefe()) setPersistent();
	}

	static DefaultAttributeContainer.Builder atributos(Especie e) {
		return HostileEntity.createHostileAttributes().add(EntityAttributes.GENERIC_MAX_HEALTH, e.vidaNoJogo()).add(EntityAttributes.GENERIC_ATTACK_DAMAGE, e.dano())
				.add(EntityAttributes.GENERIC_MOVEMENT_SPEED, e.velocidade()).add(EntityAttributes.GENERIC_FOLLOW_RANGE, e.chefe() ? 48 : 32)
				.add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, Math.min(1, e.firmeza())).add(EntityAttributes.GENERIC_STEP_HEIGHT, e.altura() > 2.5 ? 1.1 : 0.6);
	}

	@Override
	protected void initGoals() {
		goalSelector.add(0, new SwimGoal(this));
		goalSelector.add(2, new MeleeAttackGoal(this, 1.2, false));
		goalSelector.add(6, new WanderAroundFarGoal(this, 0.8));
		goalSelector.add(7, new LookAtEntityGoal(this, PlayerEntity.class, 12));
		goalSelector.add(8, new LookAroundGoal(this));
		targetSelector.add(1, new RevengeGoal(this));
		targetSelector.add(2, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
	}

	@Override
	protected void mobTick() {
		super.mobTick();
		if (getWorld() instanceof ServerWorld w) talvezEspecial(w);
		if (barra == null) return;
		barra.setPercent(getHealth() / getMaxHealth());
		if (!(getWorld() instanceof ServerWorld m)) return;
		if (casa == null) casa = getPos();
		// caiu no vazio ou foi levado longe demais: volta para a arena
		if (getY() < casa.y - 25 || getPos().subtract(casa).horizontalLength() > 70) {
			requestTeleport(casa.x, casa.y, casa.z);
			return;
		}
		if (!decidiu && getTarget() instanceof PlayerEntity p) {
			decidiu = true;
			if (Ataques.querPesadelo(this, m, p)) tornarPesadelo(m);
		}
		if (pesadelo && !ultimaForca && getHealth() < getMaxHealth() * 0.2f) {
			ultimaForca = true;
			heal(getMaxHealth() * 0.1f);
			espera = 70;
			Ataques.ultimaForca(this, m);
			return;
		}
		if (!furioso && getHealth() < getMaxHealth() / 2) {
			furioso = true;
			espera = 50;
			barra.setColor(BossBar.Color.RED);
			Ataques.enfurecer(this, m);
			return;
		}
		if (getTarget() == null || --espera > 0) return;
		if (pesadelo && ++golpes % 3 == 0) {
			Ataques.pesadelo(this, m, golpes / 3 % 3);
			espera = 95;
			return;
		}
		ultimo = Ataques.atacar(this, m, furioso, ultimo);
		espera = Ataques.pausa(especie.id(), furioso);
	}

	public void tornarPesadelo(ServerWorld m) {
		decidiu = pesadelo = true;
		vestirPesadelo();
		Ataques.anunciarPesadelo(this, m);
	}

	private void vestirPesadelo() {
		barra.setName(net.minecraft.text.Text.translatable("swordmasters.chefe.pesadelo", getType().getName()).formatted(net.minecraft.util.Formatting.LIGHT_PURPLE));
		barra.setDarkenSky(true);
		barra.setThickenFog(true);
	}

	/** No ataque à vila, os moradores e os guardas também são alvos. */
	public void atacarVila() {
		targetSelector.add(3, new ActiveTargetGoal<>(this, net.minecraft.entity.passive.VillagerEntity.class, false));
		targetSelector.add(3, new ActiveTargetGoal<>(this, net.minecraft.entity.passive.IronGolemEntity.class, true));
		targetSelector.add(3, new ActiveTargetGoal<>(this, Guarda.class, true));
	}

	Vec3d casa() {
		return casa == null ? getPos() : casa;
	}

	/** Os diurnos não fogem da luz nem são recusados por ela na hora de nascer. */
	@Override
	public float getPathfindingFavor(net.minecraft.util.math.BlockPos q, net.minecraft.world.WorldView m) {
		return Monstros.DIURNOS.contains(especie.id()) ? 0 : super.getPathfindingFavor(q, m);
	}

	/** O que o golpe de perto de cada monstro causa. */
	@Override
	public boolean tryAttack(net.minecraft.entity.Entity alvo) {
		if (!super.tryAttack(alvo)) return false;
		if (alvo instanceof LivingEntity e) Ataques.golpeComum(especie.id(), e);
		return true;
	}

	@Override
	public void writeCustomDataToNbt(net.minecraft.nbt.NbtCompound n) {
		super.writeCustomDataToNbt(n);
		if (casa != null) n.putLong("casa", net.minecraft.util.math.BlockPos.ofFloored(casa).asLong());
		if (resiste != 1) n.putFloat("resiste", resiste);
		if (decidiu) n.putBoolean("pesadelo", pesadelo);
		if (ultimaForca) n.putBoolean("ultimaForca", true);
	}

	@Override
	public void readCustomDataFromNbt(net.minecraft.nbt.NbtCompound n) {
		super.readCustomDataFromNbt(n);
		if (n.contains("casa")) casa = Vec3d.ofBottomCenter(net.minecraft.util.math.BlockPos.fromLong(n.getLong("casa")));
		if (n.contains("resiste")) resiste = n.getFloat("resiste");
		ultimaForca = n.getBoolean("ultimaForca");
		if (n.contains("pesadelo")) {
			decidiu = true;
			pesadelo = n.getBoolean("pesadelo");
			if (pesadelo && barra != null) vestirPesadelo();
		}
	}

	/** Poses de ataque que o cliente conhece; vão pelo número. */
	private static final java.util.List<String> POSES = java.util.List.of("golpe", "invocar", "corte", "giro", "pisao", "investida", "feixe", "salto", "sopro");
	private static final int POSE = 90;

	void animar(String pose) {
		getWorld().sendEntityStatus(this, (byte) (POSE + POSES.indexOf(pose)));
	}

	/** Onde ele estava nos últimos ticks, para os vultos da investida. */
	public final Vec3d[] rastro = new Vec3d[6];

	/** Ticks até o próximo golpe especial. */
	private int descanso = 60;

	/** Os monstros comuns também têm um golpe especial, de tempos em tempos. */
	private void talvezEspecial(ServerWorld m) {
		if (especie.chefe() || getClass() != Monstro.class) return;
		LivingEntity t = getTarget();
		if (t == null || !t.isAlive() || --descanso > 0) return;
		double longe = Ataques.alcance(especie.id());
		if (longe == 0 || distanceTo(t) > longe || Math.abs(t.getY() - getY()) > 5 || !canSee(t)) {
			descanso = 10;
			return;
		}
		descanso = 130 + random.nextInt(90);
		getLookControl().lookAt(t, 60, 60);
		getNavigation().stop();
		Ataques.especial(this, m, t);
	}

	@Override
	public void handleStatus(byte s) {
		if (s < POSE || s >= POSE + POSES.size()) {
			super.handleStatus(s);
			return;
		}
		especial = POSES.get(s - POSE);
		especialDesde = age;
	}

	@Override
	public boolean damage(DamageSource fonte, float dano) {
		if (fonte.getAttacker() instanceof Monstro && !(fonte.getAttacker() instanceof Soldado)) return false; // os ataques em área não ferem os outros monstros
		return aplicarDano(fonte, dano);
	}

	protected final boolean aplicarDano(DamageSource fonte, float dano) {
		return super.damage(fonte, dano * especie.fatorDano() / resiste);
	}

	@Override
	public boolean isFireImmune() {
		return especie.semFogo() || super.isFireImmune();
	}

	@Override
	protected void dropLoot(DamageSource fonte, boolean porJogador) {
		if (!porJogador) return;
		PlayerEntity p = fonte.getAttacker() instanceof PlayerEntity a ? a : null;
		// cada nível de Pilhagem rende 25% a mais; o saque dos chefes cai perto de quem venceu
		float vezes = p == null ? 1 : 1 + 0.25f * com.swordmasters.equipamento.Bonus.pilhagem(p);
		if (pesadelo) vezes *= 2;
		premiado = especie.chefe() && p != null && p.squaredDistanceTo(this) < 6400 ? p : null;
		for (Especie.Saque s : especie.saque()) {
			int n = Math.round((s.min() + random.nextInt(s.max() - s.min() + 1)) * vezes);
			if (s.itens().size() == 1) soltar(s.itens().get(0), n);
			else for (int i = 0; i < n; i++) soltar(s.itens().get(random.nextInt(s.itens().size())), 1);
		}
		if (pesadelo && !especie.id().equals("soberano")) soltar("fragmento_pesadelo", fragmentos());
	}

	/** Quantos Fragmentos de Pesadelo o chefe vale. */
	private int fragmentos() {
		return especie.vida() >= 7500 ? 4 : especie.vida() >= 3000 ? 2 : 1;
	}

	private void soltar(String item, int n) {
		if (n <= 0) return;
		ItemStack s = new ItemStack(Registries.ITEM.get(SwordMasters.id(item)), n);
		if (premiado != null) premiado.dropStack(s, 0.5f);
		else dropStack(s);
	}

	/** Chefes caem devagar; o primeiro Soberano não, porque a forma verdadeira já está vindo. */
	public boolean lenta() {
		return especie.chefe() && !especie.id().equals("soberano");
	}

	@Override
	protected void updatePostDeath() {
		if (!lenta()) {
			super.updatePostDeath();
			return;
		}
		deathTime++;
		if (!(getWorld() instanceof ServerWorld m)) return;
		if (deathTime == 1 || deathTime == 20 || deathTime == 40) {
			com.swordmasters.Util.anel(m, 0xFFFFFF, getPos(), 3 + deathTime / 12.0);
			com.swordmasters.Util.som(m, "block.amethyst_block.break", getPos(), 0.5 + deathTime / 60.0, 2);
		}
		if (deathTime < 60 || isRemoved()) return;
		com.swordmasters.Util.anel(m, 0xFFE9A0, getPos(), 9);
		m.spawnParticles(com.swordmasters.Po.de("runa", 0xFFE9A0, 1.6f), getX(), getBodyY(0.5), getZ(), 40, getWidth() * 0.6, getHeight() * 0.35, getWidth() * 0.6, 0.12);
		m.spawnParticles(com.swordmasters.Po.de("faisca", 0xFFFFFF, 1.6f), getX(), getBodyY(0.5), getZ(), 60, getWidth() * 0.3, getHeight() * 0.25, getWidth() * 0.3, 0.35);
		com.swordmasters.Util.som(m, "entity.generic.explode", getPos(), 0.6, 2);
		remove(RemovalReason.KILLED);
	}

	/** Passo de gigante: levanta o chão e abre uma onda de poeira. */
	@Override
	public void tick() {
		super.tick();
		if (getWorld().isClient) {
			System.arraycopy(rastro, 0, rastro, 1, rastro.length - 1);
			rastro[0] = getPos();
		}
		if (!getWorld().isClient || !especie.chefe() || !isAlive() || !isOnGround() || age % 9 != 0) return;
		double dx = getX() - prevX, dz = getZ() - prevZ;
		if (dx * dx + dz * dz < 0.0009) return;
		var chao = getWorld().getBlockState(net.minecraft.util.math.BlockPos.ofFloored(getX(), getY() - 0.2, getZ()));
		if (chao.isAir()) return;
		var po = new net.minecraft.particle.BlockStateParticleEffect(net.minecraft.particle.ParticleTypes.BLOCK, chao);
		double lado = age % 18 == 0 ? 0.3 : -0.3, a = Math.toRadians(bodyYaw), x = getX() + Math.cos(a) * lado * getWidth(), z = getZ() + Math.sin(a) * lado * getWidth();
		for (int i = 0; i < 6 + getWidth() * 4; i++) getWorld().addParticle(po, x + (random.nextDouble() - 0.5) * getWidth() * 0.7, getY() + 0.1, z + (random.nextDouble() - 0.5) * getWidth() * 0.7, (random.nextDouble() - 0.5) * 0.3, 0.12, (random.nextDouble() - 0.5) * 0.3);
		getWorld().addParticle(com.swordmasters.Po.de("onda", 0xB8AFA0, 0.5f + getWidth() * 0.45f), x, getY() + 0.06, z, 0, 0, 0);
	}

	/** O Soberano volta na forma verdadeira. */
	@Override
	public void onDeath(DamageSource fonte) {
		super.onDeath(fonte);
		if (especie.chefe() && getWorld() instanceof ServerWorld m) Ataques.fim(this, m, fonte);
	}

	@Override
	public void onStartedTrackingBy(ServerPlayerEntity p) {
		super.onStartedTrackingBy(p);
		if (barra != null) barra.addPlayer(p);
	}

	@Override
	public void onStoppedTrackingBy(ServerPlayerEntity p) {
		super.onStoppedTrackingBy(p);
		if (barra != null) barra.removePlayer(p);
	}

	@Override
	public boolean canImmediatelyDespawn(double d) {
		return !especie.chefe();
	}

	@Override
	public boolean handleFallDamage(float altura, float vezes, DamageSource fonte) {
		return false;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource fonte) {
		return switch (especie.id()) {
			case "golem", "golem_cristal", "colosso", "guarda_cinzas", "sentinela", "tita_areia" -> SoundEvents.ENTITY_IRON_GOLEM_HURT;
			case "lobo_gelo", "cao_infernal", "guarda_lua" -> SoundEvents.ENTITY_WOLF_HURT;
			case "viuva", "escorpiao", "caranguejo" -> SoundEvents.ENTITY_SPIDER_HURT;
			case "javali_runico" -> SoundEvents.ENTITY_HOGLIN_HURT;
			case "yeti" -> SoundEvents.ENTITY_POLAR_BEAR_HURT;
			case "mariposa", "arraia" -> SoundEvents.ENTITY_PHANTOM_HURT;
			case "hidra" -> SoundEvents.ENTITY_ENDER_DRAGON_HURT;
			case "salamandra", "brasalume" -> SoundEvents.ENTITY_BLAZE_HURT;
			case "ent", "planta", "mimico", "espantalho", "cogumelao" -> SoundEvents.BLOCK_WOOD_HIT;
			default -> especie.chefe() ? SoundEvents.ENTITY_WITHER_HURT : SoundEvents.ENTITY_WITHER_SKELETON_HURT;
		};
	}

	@Override
	protected SoundEvent getDeathSound() {
		return especie.chefe() ? com.swordmasters.Sons.de("chefe_cai") : SoundEvents.ENTITY_WITHER_SKELETON_DEATH;
	}
}
