package com.swordmasters;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.LightningEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SwordItem;
import net.minecraft.item.ToolMaterials;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.tag.EntityTypeTags;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.Comparator;
import java.util.List;

public class EspadaElemental extends SwordItem {
	private final Elemento elemento;

	public EspadaElemental(Elemento elemento, Item.Settings config) {
		super(ToolMaterials.DIAMOND, config);
		this.elemento = elemento;
	}

	/** Efeito ao acertar um golpe. */
	@Override
	public boolean postHit(ItemStack stack, LivingEntity alvo, LivingEntity atacante) {
		if (atacante.getWorld() instanceof ServerWorld mundo) {
			switch (elemento) {
				case FOGO -> {
					alvo.setOnFireForTicks(100);
					particulas(mundo, ParticleTypes.FLAME, alvo, 12, 0.3);
				}
				case GELO -> {
					alvo.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 80, 1), atacante);
					particulas(mundo, ParticleTypes.SNOWFLAKE, alvo, 12, 0.3);
				}
				case RAIO -> {
					if (mundo.getRandom().nextFloat() < 0.25f) {
						raio(mundo, alvo);
						alvo.setOnFireForTicks(40);
						alvo.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 30, 3), atacante);
					}
					particulas(mundo, ParticleTypes.ELECTRIC_SPARK, alvo, 12, 0.3);
				}
				case AGUA -> {
					atacante.heal(1.0f);
					particulas(mundo, ParticleTypes.SPLASH, alvo, 20, 0.3);
				}
				case VENTO -> {
					empurrar(alvo, new Vec3d(0, 0.5, 0));
					particulas(mundo, ParticleTypes.CLOUD, alvo, 8, 0.3);
				}
				case TERRA -> {
					alvo.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, 100, 0), atacante);
					particulas(mundo, ParticleTypes.CRIT, alvo, 12, 0.3);
				}
				case LUZ -> {
					if (alvo.getType().isIn(EntityTypeTags.UNDEAD) && atacante instanceof PlayerEntity jogador) {
						ferir(jogador, alvo, 4);
					}
					particulas(mundo, ParticleTypes.END_ROD, alvo, 10, 0.3);
				}
				case SOMBRA -> {
					alvo.addStatusEffect(new StatusEffectInstance(StatusEffects.WITHER, 80, 0), atacante);
					particulas(mundo, ParticleTypes.SMOKE, alvo, 15, 0.3);
				}
			}
		}
		return super.postHit(stack, alvo, atacante);
	}

	/** Habilidade especial no botão direito. */
	@Override
	public TypedActionResult<ItemStack> use(World world, PlayerEntity jogador, Hand mao) {
		ItemStack stack = jogador.getStackInHand(mao);
		if (world instanceof ServerWorld mundo) {
			switch (elemento) {
				case FOGO -> {
					for (LivingEntity alvo : monstros(mundo, jogador, 5)) {
						ferir(jogador, alvo, 6);
						alvo.setOnFireForTicks(160);
					}
					particulas(mundo, ParticleTypes.FLAME, jogador, 120, 2.5);
					som(mundo, jogador, SoundEvents.ENTITY_BLAZE_SHOOT);
				}
				case GELO -> {
					for (LivingEntity alvo : monstros(mundo, jogador, 6)) {
						ferir(jogador, alvo, 3);
						alvo.setFrozenTicks(300);
						alvo.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 100, 5), jogador);
					}
					particulas(mundo, ParticleTypes.SNOWFLAKE, jogador, 150, 3);
					som(mundo, jogador, SoundEvents.BLOCK_GLASS_BREAK);
				}
				case RAIO -> {
					monstros(mundo, jogador, 10).stream()
							.sorted(Comparator.comparingDouble(jogador::squaredDistanceTo))
							.limit(3)
							.forEach(alvo -> {
								raio(mundo, alvo);
								ferir(jogador, alvo, 8);
							});
					particulas(mundo, ParticleTypes.ELECTRIC_SPARK, jogador, 60, 1.5);
				}
				case AGUA -> {
					jogador.heal(6.0f);
					jogador.extinguish();
					jogador.addStatusEffect(new StatusEffectInstance(StatusEffects.WATER_BREATHING, 600, 0));
					particulas(mundo, ParticleTypes.SPLASH, jogador, 100, 1);
					som(mundo, jogador, SoundEvents.ENTITY_PLAYER_SPLASH_HIGH_SPEED);
				}
				case VENTO -> {
					Vec3d impulso = jogador.getRotationVector().multiply(1.6).add(0, 0.3, 0);
					empurrar(jogador, impulso);
					jogador.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOW_FALLING, 60, 0));
					particulas(mundo, ParticleTypes.CLOUD, jogador, 40, 0.6);
					som(mundo, jogador, SoundEvents.ENTITY_PHANTOM_FLAP);
				}
				case TERRA -> {
					for (LivingEntity alvo : monstros(mundo, jogador, 5)) {
						ferir(jogador, alvo, 4);
						alvo.takeKnockback(1.8, jogador.getX() - alvo.getX(), jogador.getZ() - alvo.getZ());
					}
					jogador.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 120, 1));
					particulas(mundo, ParticleTypes.CRIT, jogador, 120, 2.5);
					som(mundo, jogador, SoundEvents.BLOCK_STONE_BREAK);
				}
				case LUZ -> {
					for (LivingEntity alvo : monstros(mundo, jogador, 8)) {
						ferir(jogador, alvo, alvo.getType().isIn(EntityTypeTags.UNDEAD) ? 10 : 4);
						alvo.addStatusEffect(new StatusEffectInstance(StatusEffects.GLOWING, 160, 0), jogador);
					}
					jogador.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 100, 1));
					particulas(mundo, ParticleTypes.END_ROD, jogador, 120, 2.5);
					som(mundo, jogador, SoundEvents.BLOCK_BEACON_ACTIVATE);
				}
				case SOMBRA -> {
					jogador.addStatusEffect(new StatusEffectInstance(StatusEffects.INVISIBILITY, 160, 0));
					jogador.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 160, 1));
					particulas(mundo, ParticleTypes.LARGE_SMOKE, jogador, 60, 0.6);
					som(mundo, jogador, SoundEvents.ENTITY_ENDERMAN_TELEPORT);
				}
			}
			jogador.getItemCooldownManager().set(this, elemento.recargaTicks);
			stack.damage(2, jogador, LivingEntity.getSlotForHand(mao));
		}
		return TypedActionResult.success(stack, world.isClient());
	}

	@Override
	public void appendTooltip(ItemStack stack, Item.TooltipContext contexto, List<Text> linhas, TooltipType tipo) {
		String chave = "tooltip.swordmasters." + elemento.id;
		linhas.add(Text.translatable(chave + ".golpe").formatted(Formatting.GRAY));
		linhas.add(Text.translatable(chave + ".habilidade").formatted(Formatting.GOLD));
	}

	/** Só monstros: as habilidades em área nunca atingem pets, aldeões ou outros jogadores. */
	private static List<LivingEntity> monstros(ServerWorld mundo, PlayerEntity jogador, double raio) {
		return mundo.getEntitiesByClass(LivingEntity.class, jogador.getBoundingBox().expand(raio),
				e -> e instanceof Monster && e.isAlive());
	}

	private static void ferir(PlayerEntity jogador, LivingEntity alvo, float dano) {
		alvo.timeUntilRegen = 0; // ignora a invulnerabilidade do golpe anterior
		alvo.damage(jogador.getDamageSources().indirectMagic(jogador, jogador), dano);
	}

	/** Raio apenas visual: não põe fogo no cenário nem fere quem está perto. */
	private static void raio(ServerWorld mundo, LivingEntity alvo) {
		LightningEntity raio = EntityType.LIGHTNING_BOLT.create(mundo);
		if (raio != null) {
			raio.refreshPositionAfterTeleport(alvo.getPos());
			raio.setCosmetic(true);
			mundo.spawnEntity(raio);
		}
	}

	private static void empurrar(LivingEntity alvo, Vec3d impulso) {
		alvo.addVelocity(impulso.x, impulso.y, impulso.z);
		alvo.velocityModified = true;
	}

	private static void particulas(ServerWorld mundo, ParticleEffect tipo, LivingEntity onde, int qtd, double area) {
		mundo.spawnParticles(tipo, onde.getX(), onde.getBodyY(0.5), onde.getZ(), qtd, area, 0.4, area, 0.05);
	}

	private static void som(ServerWorld mundo, PlayerEntity onde, SoundEvent som) {
		mundo.playSound(null, onde.getX(), onde.getY(), onde.getZ(), som, SoundCategory.PLAYERS, 1.0f, 1.0f);
	}
}
