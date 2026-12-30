package com.swordmasters.monstro;

import com.swordmasters.Agenda;
import com.swordmasters.Atordoar;
import com.swordmasters.Guarda;
import com.swordmasters.Po;
import com.swordmasters.Rolamento;
import com.swordmasters.SwordMasters;
import com.swordmasters.Util;
import com.swordmasters.classe.Classes;
import com.swordmasters.classe.Prova;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * Um adversário que luta com as mesmas armas e as mesmas regras de quem joga: sequência, investida, golpe carregado, guarda, aparo e rolamento.
 * As forças são iguais para todo nível: cada golpe dele vale uma parte da vida de quem apanha, e a vida dele se mede em golpes levados.
 */
public class Campeao extends HostileEntity {
	public static EntityType<Campeao> TIPO;
	public static final float VIDA = 1000;

	private enum Faz { RONDA, CHEGA, AVISA, GOLPE, CARGA, GUARDA, ROLA, HABILIDADE, RESPIRA, TONTO }

	public PlayerEntity rival;
	public String classe = "guerreiro";
	/** De 0 (o Eco) a 4 (o último do Coliseu com três estrelas): decide a rapidez da reação e o tamanho das sequências. */
	public int dureza;
	/** Quantos golpes comuns ele aguenta, mais ou menos, e quanto da vida do rival cada golpe leve tira. */
	public float golpes = 26, forca = 0.065f;
	public boolean espera;

	private Faz faz = Faz.RONDA;
	private int t, dura = 20, faltam, intocavel, habEm = 100, cargaEm = 160, reage;
	private double lado = 1;
	private boolean erguida, acertou;
	private float firmeza = 100, equilibrio = 100, media, peso, tirou;
	private long janela;
	private Vec3d rolou = Vec3d.ZERO;

	public Campeao(EntityType<? extends HostileEntity> tipo, World m) {
		super(tipo, m);
		experiencePoints = 0;
	}

	public static void registrar() {
		TIPO = Registry.register(Registries.ENTITY_TYPE, SwordMasters.id("campeao"), EntityType.Builder.<Campeao>create(Campeao::new, SpawnGroup.MISC).dimensions(0.6f, 1.8f).eyeHeight(1.62f).maxTrackingRange(8).trackingTickInterval(1).disableSaving().build("campeao"));
		FabricDefaultAttributeRegistry.register(TIPO, HostileEntity.createHostileAttributes().add(EntityAttributes.GENERIC_MAX_HEALTH, VIDA).add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 6).add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.27).add(EntityAttributes.GENERIC_FOLLOW_RANGE, 64).add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 0.55).add(EntityAttributes.GENERIC_STEP_HEIGHT, 1));
	}

	private static ItemStack item(String id) {
		Item i = Registries.ITEM.get(SwordMasters.id(id));
		return i == Items.AIR ? ItemStack.EMPTY : new ItemStack(i);
	}

	public void vestir(String traje, String mao, String outra) {
		String[] pecas = {"elmo", "peitoral", "calcas", "botas"};
		EquipmentSlot[] lugar = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
		boolean elemental = Character.isDigit(traje.charAt(traje.length() - 1));
		for (int i = 0; i < 4; i++) equipStack(lugar[i], item(elemental ? pecas[i] + "_" + traje : "traje_" + pecas[i] + "_" + traje));
		equipStack(EquipmentSlot.MAINHAND, item(mao));
		equipStack(EquipmentSlot.OFFHAND, outra == null ? ItemStack.EMPTY : item(outra));
		for (EquipmentSlot s : EquipmentSlot.values()) setEquipmentDropChance(s, 0);
	}

	@Override
	protected boolean isDisallowedInPeaceful() {
		return false;
	}

	@Override
	public boolean cannotDespawn() {
		return true;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource d) {
		return net.minecraft.sound.SoundEvents.ENTITY_PLAYER_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return net.minecraft.sound.SoundEvents.ENTITY_PLAYER_DEATH;
	}

	@Override
	protected boolean isAffectedByDaylight() {
		return false;
	}

	private boolean deLonge() {
		return classe.equals("arqueira") || classe.equals("arcano") || classe.equals("invocador");
	}

	private double ideal() {
		return deLonge() ? 9 : 3.4;
	}

	private void sinal(int que) {
		mandar(new Guarda.Sinal(getId(), que, Math.round(firmeza)));
	}

	private void mandar(CustomPayload c) {
		for (ServerPlayerEntity p : PlayerLookup.tracking(this)) if (ServerPlayNetworking.canSend(p, c.getId())) ServerPlayNetworking.send(p, c);
	}

	private void vai(Faz f, int quanto) {
		if (erguida && f != Faz.GUARDA) {
			erguida = false;
			sinal(Guarda.BAIXOU);
		}
		if (faz == Faz.CARGA && f != Faz.GOLPE) sinal(Guarda.BAIXOU);
		faz = f;
		t = 0;
		dura = quanto;
		if (f != Faz.CHEGA && f != Faz.GOLPE) setSprinting(false);
	}

	public boolean tonto() {
		return faz == Faz.TONTO;
	}

	public boolean emGuarda() {
		return erguida;
	}

	/** Quanto da vida do rival este golpe tira; o cálculo da armadura não entra. */
	public float fere(PlayerEntity p) {
		return p.getMaxHealth() * (peso > 0 ? peso : forca * 0.9f) * Guarda.fator(p);
	}

	// ---------- a cabeça dele ----------

	@Override
	public void tick() {
		super.tick();
		if (!(getWorld() instanceof ServerWorld m)) return;
		if (rival == null || rival.isRemoved() || !rival.isAlive() || rival.getWorld() != m) {
			if (age > 20 && !isDead()) getNavigation().stop();
			return;
		}
		if (isDead() || isAiDisabled()) return;
		if (intocavel > 0) intocavel--;
		if (habEm > 0) habEm--;
		if (cargaEm > 0) cargaEm--;
		if (reage > 0) reage--;
		if (!erguida && firmeza < 100 && faz != Faz.TONTO) firmeza = Math.min(100, firmeza + 0.7f);
		equilibrio = Math.min(100, equilibrio + 0.25f);
		Vec3d ate = rival.getPos().subtract(getPos());
		double longe = ate.horizontalLength();
		if (faz != Faz.ROLA && faz != Faz.TONTO && !(faz == Faz.GOLPE && t % 12 > 3)) olhar(ate);
		if (espera) {
			getNavigation().stop();
			return;
		}
		t++;
		reagir(longe);
		switch (faz) {
			case RONDA -> {
				double d = ideal();
				getMoveControl().strafeTo(longe > d + 1 ? 0.7f : longe < d - 0.8 ? -0.7f : 0, (float) lado * 0.55f);
				if (horizontalCollision || random.nextInt(50) == 0) lado = -lado;
				if (deLonge() && longe < d - 0.8 && reage == 0 && livre(ate.multiply(-1, 0, -1).normalize()) < 1.6) {
					reage = 40;
					rolar();
				} else if (t >= dura) decidir(longe);
			}
			case CHEGA -> {
				setSprinting(longe > 4.5);
				getNavigation().startMovingTo(rival, longe > 4.5 ? 1.75 : 1.3);
				if (longe < 2.9) {
					getNavigation().stop();
					golpear();
				} else if (longe < 5.2 && isSprinting() && isOnGround() && random.nextInt(3) == 0) {
					getNavigation().stop();
					faltam = 1;
					comecar(true);
				} else if (t > dura) vai(Faz.RONDA, 10);
			}
			case AVISA -> {
				getNavigation().stop();
				if (t >= dura) comecar(false);
			}
			case GOLPE -> sequencia(longe);
			case CARGA -> {
				getNavigation().stop();
				if (t == dura - 5) {
					brilho(0xFF6A3A);
					Util.som(m, "block.note_block.bell", getPos(), 0.6, 0.9);
				}
				if (t >= dura) {
					sinal(Guarda.SOLTOU);
					faltam = 1;
					vai(Faz.GOLPE, 0);
					peso = forca * 2.9f;
					swingHand(Hand.MAIN_HAND, true);
					avancar(0.75);
				}
			}
			case GUARDA -> {
				getMoveControl().strafeTo(longe > 3.4 ? 0.25f : 0, (float) lado * 0.3f);
				if (t >= dura) {
					if (longe < 3.2) golpear();
					else vai(Faz.RONDA, 8);
				}
			}
			case ROLA -> {
				if (t <= 6) setVelocity(rolou.x, Math.min(getVelocity().y, 0.1), rolou.z);
				if (t >= Rolamento.DURA) {
					if (longe < 3.4 && random.nextFloat() < 0.4f + 0.1f * dureza) golpear();
					else vai(Faz.RONDA, 6);
				}
			}
			case HABILIDADE -> {
				getNavigation().stop();
				if (t == 1) swingHand(Hand.MAIN_HAND, true);
				if (t >= dura) vai(Faz.RONDA, 16 - 2 * dureza);
			}
			case RESPIRA -> {
				getMoveControl().strafeTo(longe < 3 ? -0.5f : 0, (float) lado * 0.3f);
				if (t >= dura) vai(Faz.RONDA, 6 + random.nextInt(14 - 2 * dureza));
			}
			case TONTO -> {
				getNavigation().stop();
				if (t % 6 == 0) m.spawnParticles(Po.de("faisca", 0xFFE080, 0.9f), getX(), getY() + 2.05, getZ(), 3, 0.28, 0.05, 0.28, 0.02);
				if (t >= dura) {
					sinal(Guarda.ACORDOU);
					equilibrio = 100;
					vai(Faz.RONDA, 6);
				}
			}
		}
	}

	private void olhar(Vec3d ate) {
		float g = (float) Math.toDegrees(Math.atan2(-ate.x, ate.z)), vira = MathHelper.clamp(MathHelper.wrapDegrees(g - getYaw()), -24, 24);
		setYaw(getYaw() + vira);
		setHeadYaw(getYaw());
		bodyYaw = getYaw();
		setPitch((float) -Math.toDegrees(Math.atan2(rival.getEyeY() - getEyeY(), Math.max(0.5, ate.horizontalLength()))));
	}

	/** Vê o golpe do rival começar e responde, se for rápido o bastante. */
	private void reagir(double longe) {
		if (reage > 0 || longe > 4.8 || faz != Faz.RONDA && faz != Faz.CHEGA && faz != Faz.RESPIRA) return;
		if (!rival.handSwinging || rival.handSwingTicks > 2) return;
		reage = 14 - 2 * dureza;
		float sorte = random.nextFloat(), chance = 0.16f + 0.10f * dureza;
		if (sorte < chance * 0.55f) rolar();
		else if (sorte < chance && firmeza > 25) erguer(16 + random.nextInt(18));
	}

	private void decidir(double longe) {
		if (deLonge()) {
			if (longe < 3.6) {
				if (random.nextFloat() < 0.5f) rolar();
				else golpear();
			} else if (habEm == 0) habilidade();
			else atirar();
			return;
		}
		if (habEm == 0 && longe < 9) habilidade();
		else if (cargaEm == 0 && dureza > 0 && longe < 6 && random.nextFloat() < 0.6f) {
			cargaEm = 170 - 20 * dureza + random.nextInt(80);
			vai(Faz.CARGA, 24 - 2 * dureza);
			sinal(Guarda.CARREGOU);
		} else if (longe > 4) vai(Faz.CHEGA, 60);
		else if (random.nextFloat() < 0.16f + 0.03f * dureza && firmeza > 40) erguer(18 + random.nextInt(20));
		else golpear();
	}

	private void golpear() {
		faltam = 1 + random.nextInt(2 + (dureza + 1) / 2);
		vai(Faz.AVISA, Math.max(3, 8 - dureza));
		brilho(0xFFF0C0);
		if (getWorld() instanceof ServerWorld m) Util.som(m, "item.armor.equip_chain", getPos(), 1.7, 0.6);
	}

	private void comecar(boolean investida) {
		vai(Faz.GOLPE, 0);
		if (investida) setSprinting(true);
		peso = investida ? forca * 1.35f : forca;
		acertou = false;
		swingHand(Hand.MAIN_HAND, true);
		avancar(investida ? 0.85 : 0.36);
	}

	private void sequencia(double longe) {
		int n = t % 12;
		if (n == 5) {
			setSprinting(false);
			acertar();
		}
		if (n != 0) return;
		if (--faltam > 0 && longe < 4.2) {
			peso = forca;
			acertou = false;
			swingHand(Hand.MAIN_HAND, true);
			avancar(0.38);
			if (!getOffHandStack().isEmpty() && !(getOffHandStack().getItem() instanceof com.swordmasters.classe.EscudoItem)) Agenda.depois(4, () -> {
				if (isAlive() && faz == Faz.GOLPE) swingHand(Hand.OFF_HAND, true);
			});
		} else vai(Faz.RESPIRA, 18 - 3 * dureza + random.nextInt(8));
	}

	private void avancar(double forte) {
		Vec3d v = rival.getPos().subtract(getPos()).multiply(1, 0, 1);
		double d = v.length();
		if (d < 1.4) return;
		v = v.multiply(Math.min(forte, (d - 1.2) * 0.42) / d);
		setVelocity(v.x, getVelocity().y, v.z);
		velocityModified = true;
	}

	private void acertar() {
		if (!(getWorld() instanceof ServerWorld m)) return;
		Util.som(m, "entity.player.attack.sweep", getPos(), peso > forca * 2 ? 0.6 : 1.1, 0.8);
		Vec3d v = rival.getPos().subtract(getPos()).multiply(1, 0, 1);
		if (acertou || v.length() > (peso > forca * 2 ? 4.2 : 3.6) || Math.abs(rival.getY() - getY()) > 2.2 || v.lengthSquared() > 0.4 && v.normalize().dotProduct(Vec3d.fromPolar(0, getYaw())) < 0.35) return;
		acertou = true;
		if (peso > forca * 2) Guarda.esmagar(rival);
		ferir(peso);
		if (peso > forca * 2) Util.empurrarDe(rival, getPos(), 0.8, 0.3);
		peso = 0;
	}

	private void ferir(float quanto) {
		peso = quanto;
		rival.timeUntilRegen = 0;
		rival.damage(getDamageSources().mobAttack(this), 6);
	}

	private void erguer(int quanto) {
		vai(Faz.GUARDA, quanto);
		erguida = true;
		sinal(Guarda.ERGUEU);
	}

	/** Quantos blocos há até a parede naquela direção, até seis. */
	private double livre(Vec3d para) {
		Vec3d de = getPos().add(0, 0.6, 0);
		return getWorld().raycast(new net.minecraft.world.RaycastContext(de, de.add(para.multiply(6)), net.minecraft.world.RaycastContext.ShapeType.COLLIDER, net.minecraft.world.RaycastContext.FluidHandling.NONE, this)).getPos().distanceTo(de);
	}

	private void rolar() {
		Vec3d v = rival.getPos().subtract(getPos()).multiply(1, 0, 1).normalize(), l = new Vec3d(-v.z, 0, v.x).multiply(random.nextBoolean() ? 1 : -1);
		Vec3d quer = (random.nextFloat() < 0.35f || deLonge() ? v.multiply(-1) : l.add(v.multiply(0.25))).normalize();
		if (livre(quer) < 3) { // encurralado: rola para onde há mais espaço, nem que seja por dentro do rival
			double melhor = -1;
			for (Vec3d q : new Vec3d[]{l, l.multiply(-1), v, v.add(l).normalize(), v.subtract(l).normalize()}) if (livre(q) > melhor + 0.5) {
				melhor = livre(q);
				quer = q;
			}
		}
		rolou = quer.multiply(0.6);
		vai(Faz.ROLA, Rolamento.DURA);
		intocavel = 9;
		float g = (float) Math.toDegrees(Math.atan2(-rolou.x, rolou.z));
		mandar(new Rolamento.Rolou(getId(), Math.floorMod(Math.round(g), 360)));
		if (getWorld() instanceof ServerWorld m) Util.som(m, "entity.phantom.flap", getPos(), 1.7, 0.4);
	}

	private void atirar() {
		if (!(getWorld() instanceof ServerWorld m)) return;
		vai(Faz.HABILIDADE, 22 - 2 * dureza);
		brilho(Classes.cor(classe).cor);
		int tiros = classe.equals("arqueira") ? 1 + dureza / 2 : 1;
		for (int i = 0; i < tiros; i++) Agenda.depois(8 + i * 6, () -> {
			if (!isAlive() || faz == Faz.TONTO || rival == null || !rival.isAlive() || rival.getWorld() != m) return;
			ArrowEntity a = new ArrowEntity(m, this, new ItemStack(Items.ARROW), new ItemStack(Items.BOW));
			Vec3d v = rival.getEyePos().subtract(0, 0.35, 0).add(rival.getVelocity().multiply(4, 0, 4)).subtract(getEyePos());
			a.setVelocity(v.x, v.y + v.horizontalLength() * 0.045, v.z, 2.1f, 1.2f);
			a.setDamage(2);
			a.pickupType = PersistentProjectileEntity.PickupPermission.DISALLOWED;
			m.spawnEntity(a);
			Agenda.depois(60, a::discard);
			Util.som(m, classe.equals("arqueira") ? "entity.arrow.shoot" : "entity.illusioner.cast_spell", getPos(), 1.2, 0.9);
		});
		peso = 0;
	}

	private void habilidade() {
		if (!(getWorld() instanceof ServerWorld m)) return;
		habEm = 190 - 20 * dureza + random.nextInt(60);
		vai(Faz.HABILIDADE, 34);
		brilho(Classes.cor(classe).cor);
		peso = 0;
		Prova.golpe(this, classe, m, rival);
	}

	private void brilho(int cor) {
		if (!(getWorld() instanceof ServerWorld m)) return;
		Vec3d f = Vec3d.fromPolar(0, getYaw()), l = new Vec3d(-f.z, 0, f.x);
		m.spawnParticles(Po.de("runa", cor, 1.2f), getX() + f.x * 0.5 - l.x * 0.5, getY() + 1.6, getZ() + f.z * 0.5 - l.z * 0.5, 2, 0.05, 0.05, 0.05, 0);
		m.spawnParticles(Po.de("faisca", cor, 1.1f), getX() + f.x * 0.5 - l.x * 0.5, getY() + 1.6, getZ() + f.z * 0.5 - l.z * 0.5, 5, 0.04, 0.04, 0.04, 0.08);
	}

	/** O rival aparou o golpe dele. */
	public void aparado() {
		equilibrio -= 38;
		if (equilibrio <= 0) derrubar(46);
		else {
			vai(Faz.RESPIRA, 24 - 2 * dureza);
			reage = 24 - 2 * dureza; // atordoado: nem defende nem rola
			if (getWorld() instanceof ServerWorld m) com.swordmasters.rede.Golpes.preso(m, "tonto", com.swordmasters.Elemento.RAIO, this, null, Vec3d.ZERO, getWidth(), 0, reage);
		}
	}

	/** Perdeu o equilíbrio: fica aberto, e o golpe carregado vira Golpe Final. */
	public void derrubar(int quanto) {
		vai(Faz.TONTO, quanto);
		erguida = false;
		firmeza = Math.max(firmeza, 60);
		sinal(Guarda.TONTEOU);
		if (getWorld() instanceof ServerWorld m) {
			Util.anel(m, 0xFFE080, getPos(), 2);
			Util.som(m, "item.shield.break", getPos(), 0.7, 1);
		}
	}

	// ---------- quando apanha ----------

	@Override
	public boolean damage(DamageSource d, float dano) {
		if (getWorld().isClient || isDead()) return false;
		if (d.isIn(DamageTypeTags.BYPASSES_INVULNERABILITY)) return super.damage(d, dano);
		if (rival == null || d.getAttacker() != rival || espera || dano <= 0 || !(getWorld() instanceof ServerWorld m)) return false;
		if (intocavel > 0) {
			m.spawnParticles(net.minecraft.particle.ParticleTypes.CLOUD, getX(), getBodyY(0.5), getZ(), 4, 0.2, 0.3, 0.2, 0.02);
			return false;
		}
		boolean perto = d.getSource() == rival, pesado = com.swordmasters.Carga.batendo(rival), frente = rival.getPos().subtract(getPos()).multiply(1, 0, 1).normalize().dotProduct(Vec3d.fromPolar(0, getYaw())) > 0.1;
		if (erguida && frente) {
			if (perto && t <= Guarda.APARO && !pesado) { // ele aparou: o rival perde a vez e leva a resposta
				sinal(Guarda.APAROU);
				Util.som(m, "item.trident.hit_ground", getPos(), 1.7, 1.1);
				m.spawnParticles(Po.de("faisca", 0xFFE6A0, 1.4f), getX(), getY() + 1.2, getZ(), 16, 0.2, 0.2, 0.2, 0.3);
				Util.empurrarDe(rival, getPos(), 0.5, 0.12);
				rival.resetLastAttackedTicks();
				faltam = 1;
				Agenda.depois(5, () -> {
					if (isAlive() && faz == Faz.GUARDA && !espera) comecar(false);
				});
				return false;
			}
			firmeza -= pesado ? 70 : perto ? 20 : 9;
			Util.som(m, "item.shield.block", getPos(), 1.3, 0.8);
			m.spawnParticles(Po.de("faisca", 0xFFC060, 1), getX(), getY() + 1.2, getZ(), 6, 0.2, 0.2, 0.2, 0.16);
			if (firmeza <= 0) {
				firmeza = 60;
				derrubar(42);
			} else {
				sinal(Guarda.SEGUROU);
				return tirar(d, medida(dano) * 0.2f);
			}
		}
		float n = medida(dano);
		if (faz == Faz.TONTO) n *= 1.5f;
		else {
			equilibrio -= pesado ? 34 : perto ? 6 : 2;
			if (equilibrio <= 0) derrubar(44);
			else if (pesado && (faz == Faz.AVISA || faz == Faz.RONDA || faz == Faz.CHEGA || faz == Faz.CARGA)) vai(Faz.RESPIRA, 14);
		}
		return tirar(d, n);
	}

	/** O dano vira fração da vida: um golpe comum de quem joga tira sempre mais ou menos o mesmo, seja qual for o nível. */
	private float medida(float dano) {
		if (media == 0) media = dano;
		float k = (float) MathHelper.clamp(Math.sqrt(dano / media), 0.35, 2.3);
		media += (dano - media) * 0.12f;
		return VIDA / golpes * k;
	}

	public void descansar() {
		tirou = 0;
		if (faz == Faz.TONTO) faz = Faz.RONDA;
		equilibrio = 100;
	}

	private boolean tirar(DamageSource d, float n) {
		// uma chuva de acertos ao mesmo tempo não derruba ninguém de uma vez
		long agora = Agenda.agora();
		if (agora - janela > 10) {
			janela = agora;
			tirou = 0;
		}
		n = Math.min(n, VIDA / golpes * 3.2f - tirou);
		if (n <= 0) return false;
		tirou += n;
		timeUntilRegen = 0;
		return super.damage(d, n);
	}

	@Override
	protected void applyDamage(DamageSource d, float n) {
		if (d.isIn(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
			super.applyDamage(d, n);
			return;
		}
		setHealth(getHealth() - n);
		getDamageTracker().onDamage(d, n);
	}

	@Override
	protected void dropLoot(DamageSource d, boolean porJogador) {}

	/** Está tonto de verdade agora, para o golpe final e para os testes. */
	public static boolean aberto(net.minecraft.entity.Entity e) {
		return e instanceof Campeao c && c.tonto() || e instanceof net.minecraft.entity.LivingEntity l && Atordoar.tonto(l);
	}
}
