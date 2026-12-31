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
	/** Embaixo da vida: a postura, o tempo tonto ou a cura em andamento. */
	private final ServerBossBar segunda;
	private int espera = 60, ultimo = -1;
	private boolean furioso, decidiu, ultimaForca;
	/** Chefe de quem joga no Pesadelo: ataques a mais e prêmio próprio. */
	public boolean pesadelo;
	private int golpes;
	private Vec3d casa;
	/** Quantas vezes mais aguenta; cresce com o andar da masmorra. */
	public float resiste = 1;
	private PlayerEntity premiado;
	/** Revanche de 0 a 10 e quando a luta começou. */
	public int revanche;
	private long comecou;
	private final java.util.Set<java.util.UUID> lutaram = new java.util.HashSet<>();
	private int perigo = 120;
	/** 0 é um monstro comum; de 1 a 3, um elite com esse tanto de dons. */
	private int elite;
	private java.util.List<Elite.Dom> dons = java.util.List.of();
	/** A sombra que o Eclipse traz: menos vida, sem revanche nem Pesadelo, e prêmio próprio. */
	private static final net.minecraft.entity.data.TrackedData<Boolean> SOMBRA = net.minecraft.entity.data.DataTracker.registerData(Monstro.class, net.minecraft.entity.data.TrackedDataHandlerRegistry.BOOLEAN);
	/** Os pedaços do Dividido não rendem nada. */
	public boolean semSaque;
	/** Na campanha, para onde ele vai enquanto ninguém chega perto. */
	public java.util.function.Supplier<Vec3d> rumo;

	@Override
	public boolean canTarget(LivingEntity e) {
		return (rumo == null || squaredDistanceTo(e) < 16) && super.canTarget(e);
	}

	public int elite() {
		return elite;
	}

	public java.util.List<Elite.Dom> dons() {
		return dons;
	}

	@Override
	protected void initDataTracker(net.minecraft.entity.data.DataTracker.Builder b) {
		super.initDataTracker(b);
		b.add(SOMBRA, false);
	}

	public boolean sombra() {
		return dataTracker.get(SOMBRA);
	}

	public void tornarSombra() {
		decidiu = true;
		resiste *= 0.4f;
		vestirSombra();
	}

	private void vestirSombra() {
		dataTracker.set(SOMBRA, true);
		if (barra != null) barra.setName(net.minecraft.text.Text.translatable("swordmasters.ev.sombra", getType().getName()).withColor(0xB08CFF));
	}

	void vestirElite(int grau, java.util.List<Elite.Dom> l) {
		elite = grau;
		dons = java.util.List.copyOf(l);
		setCustomName(Elite.nome(this, grau, dons));
		setCustomNameVisible(true);
	}

	@Override
	public net.minecraft.entity.EntityData initialize(net.minecraft.world.ServerWorldAccess m, net.minecraft.world.LocalDifficulty d, net.minecraft.entity.SpawnReason motivo, net.minecraft.entity.EntityData dados) {
		var r = super.initialize(m, d, motivo, dados);
		if (getClass() == Monstro.class && !especie.chefe() && (motivo == net.minecraft.entity.SpawnReason.NATURAL || motivo == net.minecraft.entity.SpawnReason.STRUCTURE)) Elite.sortear(this, m.toServerWorld());
		return r;
	}

	/** Só no cliente: animação especial em andamento. */
	public String especial = "";
	public int especialDesde;

	public Monstro(EntityType<? extends Monstro> tipo, World mundo, Especie especie) {
		super(tipo, mundo);
		this.especie = especie;
		this.experiencePoints = especie.xp();
		this.barra = especie.chefe() ? new ServerBossBar(getType().getName(), BossBar.Color.PURPLE, BossBar.Style.NOTCHED_10) : null;
		this.segunda = especie.chefe() ? new ServerBossBar(net.minecraft.text.Text.translatable("swordmasters.chefe.postura"), BossBar.Color.YELLOW, BossBar.Style.PROGRESS) : null;
		if (segunda != null) segunda.setVisible(false);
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
		goalSelector.add(2, new Bote());
		goalSelector.add(6, new WanderAroundFarGoal(this, 0.8));
		goalSelector.add(7, new LookAtEntityGoal(this, PlayerEntity.class, 12));
		goalSelector.add(8, new LookAroundGoal(this));
		targetSelector.add(1, new RevengeGoal(this));
		targetSelector.add(2, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
	}

	/** Falso para quem luta do seu próprio jeito, como o Titã. */
	protected boolean pensa(ServerWorld m) {
		return true;
	}

	/** O dano dele é amaciado como o dos chefes, mesmo sem ser um. */
	public boolean ritmada() {
		return false;
	}

	protected final void tickPensar(ServerWorld m) {
		mobTick();
	}

	protected final void corBarra(BossBar.Color c) {
		if (barra != null) barra.setColor(c);
	}

	protected final void nomearBarra(net.minecraft.text.Text t) {
		if (barra != null) barra.setName(t);
	}

	/** O ritmo de dano esquece os golpes velhos. */
	protected final void acalmar() {
		if (pressao > 0) pressao *= 59 / 60f;
	}

	protected final void lutou(PlayerEntity p) {
		if (comecou == 0) comecou = getWorld().getTime();
		lutaram.add(p.getUuid());
	}

	@Override
	protected void mobTick() {
		super.mobTick();
		bote();
		if (espreita > 0) espreita--;
		if (getWorld() instanceof ServerWorld w) talvezEspecial(w);
		if (barra == null) return;
		barra.setPercent(getHealth() / getMaxHealth());
		if (!(getWorld() instanceof ServerWorld m)) return;
		if (casa == null) casa = getPos();
		if (!pensa(m)) return;
		// caiu no vazio ou foi levado longe demais: volta para a arena
		if (getY() < casa.y - 25 || getPos().subtract(casa).horizontalLength() > 70) {
			requestTeleport(casa.x, casa.y, casa.z);
			return;
		}
		if (parado()) return;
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
		if (getTarget() != null && (furioso || revanche >= 5) && --perigo <= 0) {
			perigo = 190 - 6 * revanche;
			Ataques.arena(this, m);
		}
		if (getTarget() == null || --espera > 0) return;
		if (pesadelo && ++golpes % 3 == 0) {
			Ataques.pesadelo(this, m, golpes / 3 % 3);
			espera = 95;
			return;
		}
		if (curas < 2 && Ataques.cura(especie.id()) != null && getHealth() < getMaxHealth() * (curas == 0 ? 0.6f : 0.3f)) {
			comecarCura(m);
			return;
		}
		ultimo = Ataques.atacar(this, m, furioso, ultimo);
		espera = Math.round(Ataques.pausa(especie.id(), furioso) * (1 - 0.03f * revanche));
	}

	// ---------- postura, cura e descanso dos chefes ----------
	public static final int TONTO = 80, CURA = 100, FUGA = 300;
	private float postura, ferida;
	private int quebras, tonto, folga, calma, cura, curas, sozinho;
	private long visto;

	/** Quanto dano enche a postura: a cada quebra ele fica mais firme. */
	private float limite() {
		return getMaxHealth() * 0.1f * (1 + 0.3f * quebras);
	}

	/** Dano por segundo que ele vem levando, e quanto o último golpe foi segurado. */
	private float pressao = -1, freio = 1;

	/** O ritmo de dano que dá a duração certa à luta: quase 1% da vida por segundo num chefe de 3000, menos nos maiores. */
	private float ritmoCerto() {
		return getMaxHealth() * 0.0095f * (float) Math.pow(especie.vida() / 3000, -0.6);
	}

	/** Quem bate muito acima do esperado ainda vence mais rápido, mas não em dez segundos; quem bate pouco ganha uma ajuda. */
	public float amaciar(float dano, DamageSource fonte) {
		if (dano <= 0) return dano;
		if (pressao < 0) zerarRitmo();
		float cheio = tonto > 0 ? 1.5f : 1, d = dano * (float) Math.pow(especie.vida() / 3000, 0.4);
		double x = (pressao + d * resiste / cheio / 3) / ritmoCerto();
		freio = (float) Math.max(0.12, Math.min(8, Math.pow(x, x < 1 ? -0.74 : -0.5)));
		// os pontos de Força não entram no ritmo: quem investe mais do que o esperado para o nível vence mais rápido
		if (fonte.getAttacker() instanceof PlayerEntity p) freio *= com.swordmasters.nivel.Dificuldade.empenho(p);
		return d * freio;
	}

	/** O golpe como quem bateu fez, sem o ritmo da luta nem a vida acima de mil. */
	public float medir(float v) {
		v *= resiste / especie.fatorDano();
		return especie.chefe() ? v / (freio * (float) Math.pow(especie.vida() / 3000, 0.4)) / (tonto > 0 ? 1.5f : 1) : v;
	}

	public void zerarRitmo() {
		pressao = ritmoCerto();
	}

	/** Tonto, ou acabando de se levantar: nenhum ataque dele vale. */
	public boolean parado() {
		return tonto > 0 || tropeco > 0 || folga > 175;
	}

	public boolean curando() {
		return cura > 0;
	}

	@Override
	protected boolean isImmobile() {
		return super.isImmobile() || tonto > 0 || tropeco > 0 || cura > 0;
	}

	private int tropeco, tropecou = -1000;

	/** Um golpe aparado o faz perder o passo por um instante; os chefes não tropeçam duas vezes seguidas. */
	public boolean tropecar(int quanto) {
		if (ritmada() || tonto > 0 || cura > 0 || !isAlive() || especie.chefe() && age - tropecou < 60) return false;
		tropecou = age;
		tropeco = quanto;
		getNavigation().stop();
		setVelocity(0, Math.min(0, getVelocity().y), 0);
		if (especie.chefe()) {
			espera = Math.max(espera, quanto + 6);
			animar("tonto");
		}
		return true;
	}

	private void levantar() {
		if (tropeco > 0 && --tropeco == 0 && especie.chefe() && tonto <= 0) animar("nada");
	}

	private boolean executado;

	/** O Golpe Final só vale uma vez a cada vez que a postura quebra. */
	public boolean executar() {
		if (!especie.chefe() || tonto <= 0 || executado) return false;
		return executado = true;
	}

	/** Bloqueio perfeito e golpes especiais tiram uma parte da postura de uma vez. */
	public void abalar(float parte) {
		if (especie.chefe() && isAlive()) sofrer(limite() * parte);
	}

	private void sofrer(float dano) {
		if (ritmada()) return; // o Titã não tem postura: tem punhos
		if (dano <= 0 || !(getWorld() instanceof ServerWorld m)) return;
		calma = 100;
		if (cura > 0) {
			ferida += dano;
			if (ferida < getMaxHealth() * 0.02f) return;
			cura = 0;
			espera = 40;
			postura = Math.min(limite() * 0.95f, postura + limite() * 0.4f);
			Ataques.interromper(this, m);
			return;
		}
		if (tonto > 0 || folga > 0) return;
		postura += dano;
		if (postura >= limite()) quebrar(m);
	}

	public void quebrar(ServerWorld m) {
		postura = 0;
		quebras++;
		cura = 0;
		tonto = TONTO;
		executado = false;
		folga = TONTO + 200;
		espera = Math.max(espera, 45);
		getNavigation().stop();
		setVelocity(0, Math.min(0, getVelocity().y), 0);
		Ataques.quebrar(this, m, TONTO);
	}

	public void comecarCura(ServerWorld m) {
		curas++;
		cura = CURA;
		ferida = 0;
		espera = 30;
		getNavigation().stop();
		Ataques.curar(this, m, CURA);
	}

	/** Roda também quando ele está imóvel, ao contrário do mobTick. */
	private void ritmo(ServerWorld m) {
		if (visto > 0) { // o lugar ficou descarregado: o tempo longe também conta
			long longe = m.getTime() - visto;
			visto = 0;
			if (longe > FUGA) descansar(m, (longe - FUGA) / 20 * 0.04f);
		}
		barra.setPercent(getHealth() / getMaxHealth());
		if (pressao > 0) pressao *= 59 / 60f;
		if (folga > 0) folga--;
		if (tonto > 0) tonto--;
		else if (calma > 0) calma--;
		else if (postura > 0) postura = Math.max(0, postura - limite() * 0.005f);
		if (cura > 0 && --cura % 10 == 0) {
			heal(getMaxHealth() * (pesadelo ? 0.02f : 0.015f));
			m.spawnParticles(net.minecraft.particle.ParticleTypes.HEART, getX(), getBodyY(1.05), getZ(), 3, getWidth() * 0.4, 0.2, getWidth() * 0.4, 0);
		}
		boolean gente = m.isPlayerInRange(getX(), getY(), getZ(), 50);
		sozinho = gente || getTarget() != null && getTarget().isAlive() ? 0 : sozinho + 1;
		if (sozinho > FUGA && sozinho % 20 == 0) descansar(m, 0.04f);
		mostrarSegunda();
	}

	/** Todos fugiram: ele se recupera e a luta recomeça do zero. */
	private void descansar(ServerWorld m, float parte) {
		postura = 0;
		if (parte <= 0 || getHealth() >= getMaxHealth()) return;
		heal(getMaxHealth() * Math.min(1, parte));
		if (getHealth() < getMaxHealth()) return;
		quebras = curas = 0;
		comecou = 0;
		lutaram.clear();
		zerarRitmo();
		ultimaForca = false;
		if (furioso) {
			furioso = false;
			removeStatusEffect(net.minecraft.entity.effect.StatusEffects.SPEED);
			barra.setColor(BossBar.Color.PURPLE);
		}
	}

	private String escrito = "";

	private void mostrarSegunda() {
		String t = tonto > 0 ? "tonto" : cura > 0 ? "cura" : "postura";
		boolean mostra = isAlive() && (tonto > 0 || cura > 0 || postura > 0);
		if (segunda.isVisible() != mostra) segunda.setVisible(mostra);
		if (!mostra) return;
		if (!t.equals(escrito)) {
			escrito = t;
			segunda.setName(net.minecraft.text.Text.translatable("swordmasters.chefe." + (t.equals("postura") ? "postura" : "barra." + t)));
			segunda.setColor(t.equals("tonto") ? BossBar.Color.WHITE : t.equals("cura") ? BossBar.Color.GREEN : BossBar.Color.YELLOW);
		}
		segunda.setPercent(Math.max(0, Math.min(1, tonto > 0 ? (float) tonto / TONTO : cura > 0 ? 1 - ferida / (getMaxHealth() * 0.02f) : postura / limite())));
	}

	/** Mais vida, mais dano, ataques mais juntos; o nome mostra o número. */
	public void tornarRevanche(int n) {
		revanche = n;
		if (n <= 0 || barra == null) return;
		resiste *= com.swordmasters.mundo.Revanche.vida(n);
		vestirRevanche();
	}

	private void vestirRevanche() {
		barra.setName(getType().getName().copy().append(" ✦" + com.swordmasters.mundo.Revanche.romano(revanche)).formatted(net.minecraft.util.Formatting.GOLD));
	}

	/** Quem bateu nele nesta luta e continua no mundo. */
	java.util.List<PlayerEntity> lutadores(ServerWorld m) {
		java.util.List<PlayerEntity> l = new java.util.ArrayList<>();
		for (var id : lutaram) {
			PlayerEntity p = m.getPlayerByUuid(id);
			if (p != null) l.add(p);
		}
		return l;
	}

	int durou(ServerWorld m) {
		return comecou == 0 ? 0 : (int) Math.min(20 * 3600, m.getTime() - comecou);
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
		if (alvo instanceof LivingEntity e) {
			Ataques.golpeComum(especie.id(), e);
			if (elite > 0) Elite.acertou(this, e, dons);
		}
		return true;
	}

	@Override
	public void writeCustomDataToNbt(net.minecraft.nbt.NbtCompound n) {
		super.writeCustomDataToNbt(n);
		if (casa != null) n.putLong("casa", net.minecraft.util.math.BlockPos.ofFloored(casa).asLong());
		if (resiste != 1) n.putFloat("resiste", resiste);
		if (decidiu) n.putBoolean("pesadelo", pesadelo);
		if (ultimaForca) n.putBoolean("ultimaForca", true);
		if (semSaque) n.putBoolean("semSaque", true);
		if (sombra()) n.putBoolean("sombra", true);
		if (elite > 0) {
			n.putInt("elite", elite);
			n.putString("dons", String.join(" ", dons.stream().map(Enum::name).toList()));
		}
		if (!especie.chefe()) return;
		n.putLong("visto", getWorld().getTime());
		n.putInt("quebras", quebras);
		n.putInt("curas", curas);
		n.putInt("revanche", revanche);
	}

	@Override
	public void readCustomDataFromNbt(net.minecraft.nbt.NbtCompound n) {
		super.readCustomDataFromNbt(n);
		if (n.contains("casa")) casa = Vec3d.ofBottomCenter(net.minecraft.util.math.BlockPos.fromLong(n.getLong("casa")));
		if (n.contains("resiste")) resiste = n.getFloat("resiste");
		ultimaForca = n.getBoolean("ultimaForca");
		semSaque = n.getBoolean("semSaque");
		if (n.getBoolean("sombra")) vestirSombra();
		if (n.getInt("elite") > 0) try {
			vestirElite(Math.min(3, n.getInt("elite")), java.util.Arrays.stream(n.getString("dons").split(" ")).map(Elite.Dom::valueOf).toList());
		} catch (IllegalArgumentException e) {
			elite = 0;
		}
		visto = n.getLong("visto");
		quebras = n.getInt("quebras");
		curas = n.getInt("curas");
		revanche = n.getInt("revanche");
		if (revanche > 0 && barra != null) vestirRevanche();
		if (n.contains("pesadelo")) {
			decidiu = true;
			pesadelo = n.getBoolean("pesadelo");
			if (pesadelo && barra != null) vestirPesadelo();
		}
	}

	/** Poses de ataque que o cliente conhece; vão pelo número. */
	private static final java.util.List<String> POSES = java.util.List.of("golpe", "invocar", "corte", "giro", "pisao", "investida", "feixe", "salto", "sopro", "tonto", "cura", "nada", "arma", "prepara", "soco_d", "soco_e", "gancho", "voadora", "palma", "espera", "mil_socos");
	private static final int POSE = 90;

	void animar(String pose) {
		getWorld().sendEntityStatus(this, (byte) (POSE + POSES.indexOf(pose)));
	}

	/** O Mestre do Dojo de mãos abertas: enquanto isto dura, quem bater leva de volta. */
	int espreita;
	boolean contou;

	/** Onde ele estava nos últimos ticks, para os vultos da investida. */
	public final Vec3d[] rastro = new Vec3d[6];

	/** O golpe de perto dos monstros comuns: ele ergue o braço ou recua a cabeça, e só depois bate. */
	private class Bote extends MeleeAttackGoal {
		Bote() {
			super(Monstro.this, 1.2, false);
		}

		@Override
		protected void attack(LivingEntity t) {
			if (especie.chefe()) {
				super.attack(t);
				return;
			}
			if (preparo > 0 || !canAttack(t)) return;
			resetCooldown();
			preparar(t);
		}

		@Override
		public boolean shouldContinue() {
			return preparo > 0 || super.shouldContinue();
		}

		@Override
		public void tick() {
			if (preparo <= 0) super.tick();
		}

		@Override
		public void stop() {
			super.stop();
			preparo = 0;
		}
	}

	private int preparo;
	private LivingEntity presa;

	/** Quanto dura o aviso: os grandes demoram mais. */
	public static int aviso(Especie e) {
		return e.altura() * e.escala() > 2.6 ? 13 : e.velocidade() > 0.33 ? 7 : 9;
	}

	void preparar(LivingEntity t) {
		presa = t;
		preparo = aviso(especie);
		animar("prepara");
		com.swordmasters.Util.som((ServerWorld) getWorld(), "+prepara", getPos(), especie.altura() > 2.2 ? 0.8 : 1.25, 0.45);
	}

	private void bote() {
		if (preparo <= 0 || presa == null) return;
		getNavigation().setSpeed(0.05);
		getLookControl().lookAt(presa, 40, 40);
		if (!presa.isAlive() || parado()) {
			preparo = 0;
			return;
		}
		if (--preparo > 0) return;
		swingHand(net.minecraft.util.Hand.MAIN_HAND);
		Vec3d v = presa.getPos().subtract(getPos()).multiply(1, 0, 1);
		if (v.lengthSquared() > 0.04) addVelocity(v.normalize().multiply(Math.min(0.3, especie.velocidade())));
		// quem saiu do alcance ou deu a volta escapou
		boolean perto = getBoundingBox().expand(1.1, 0.3, 1.1).intersects(presa.getBoundingBox()), frente = v.length() < getWidth() || v.normalize().dotProduct(Vec3d.fromPolar(0, headYaw)) > 0.1;
		if (perto && frente) tryAttack(presa);
		else com.swordmasters.Util.som((ServerWorld) getWorld(), "entity.player.attack.nodamage", getPos(), 0.8, 0.8);
		presa = null;
	}

	/** Os dois golpes especiais se revezam. */
	private boolean outro = random.nextBoolean();

	/** Ticks até o próximo golpe especial. */
	private int descanso = 60;

	/** Os monstros comuns também têm um golpe especial, de tempos em tempos. */
	private void talvezEspecial(ServerWorld m) {
		if (especie.chefe() || getClass() != Monstro.class) return;
		LivingEntity t = getTarget();
		if (t == null || !t.isAlive() || --descanso > 0 || preparo > 0) return;
		double longe = Ataques.alcance(especie.id());
		if (longe == 0 || distanceTo(t) > longe || Math.abs(t.getY() - getY()) > 5 || !canSee(t)) {
			descanso = 10;
			return;
		}
		descanso = 130 + random.nextInt(90);
		getLookControl().lookAt(t, 60, 60);
		getNavigation().stop();
		if (outro ^= true) Proprios.segundo(this, m, t);
		else Ataques.especial(this, m, t);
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
		if (espreita > 0 && fonte.getAttacker() instanceof LivingEntity q && getWorld() instanceof ServerWorld w) { // bateu em quem esperava o golpe
			espreita = 0;
			Ataques.contragolpe(this, w, q);
			return false;
		}
		return aplicarDano(fonte, dano * com.swordmasters.mundo.Historia.fator(this, fonte.getAttacker()));
	}

	protected final boolean aplicarDano(DamageSource fonte, float dano) {
		if (elite > 0 && !getWorld().isClient) {
			float tinha = getHealth();
			boolean pegou = super.damage(fonte, dano * especie.fatorDano() / resiste * Elite.recebe(dons));
			Elite.apanhou(this, fonte, tinha - getHealth(), dons);
			return pegou;
		}
		if (!especie.chefe() && !ritmada() || getWorld().isClient) return super.damage(fonte, dano * especie.fatorDano() / resiste);
		float antes = getHealth();
		freio = 1;
		if (fonte.getAttacker() instanceof PlayerEntity p) {
			if (comecou == 0) comecou = getWorld().getTime();
			lutaram.add(p.getUuid());
		}
		boolean foi = super.damage(fonte, dano * especie.fatorDano() / resiste * (tonto > 0 ? 1.5f : 1));
		pressao += (antes - getHealth()) * resiste / (tonto > 0 ? 1.5f : 1) / freio / 3;
		if (isAlive() && foi && fonte.getAttacker() != null) sofrer(antes - getHealth());
		return foi;
	}

	@Override
	public boolean isFireImmune() {
		return especie.semFogo() || super.isFireImmune();
	}

	@Override
	protected void dropLoot(DamageSource fonte, boolean porJogador) {
		if (!porJogador || semSaque) return;
		PlayerEntity p = fonte.getAttacker() instanceof PlayerEntity a ? a : null;
		if (sombra()) {
			premiado = p != null && p.squaredDistanceTo(this) < 6400 ? p : null;
			soltar("moeda_alma", 10 + random.nextInt(8));
			soltar("essencia", 1);
			soltar("elixir_vida", 2);
			if (random.nextInt(3) == 0) soltar("ferro_celeste", 2);
			return;
		}
		// cada nível de Pilhagem rende 25% a mais; o saque dos chefes cai perto de quem venceu
		float vezes = p == null ? 1 : 1 + 0.25f * com.swordmasters.equipamento.Bonus.pilhagem(p);
		if (pesadelo) vezes *= 2;
		vezes *= Elite.saque(this);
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
		if (especie.chefe() && isAlive() && getWorld() instanceof ServerWorld m) ritmo(m);
		if (!getWorld().isClient) levantar();
		if (elite > 0 && isAlive() && getWorld() instanceof ServerWorld m) Elite.passar(this, m, dons);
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
		boolean vivia = !isRemoved() && !dead;
		super.onDeath(fonte);
		if (vivia && elite > 0 && getWorld() instanceof ServerWorld m) Elite.morreu(this, m, fonte.getAttacker() instanceof PlayerEntity p ? p : null, dons);
		if (especie.chefe() && getWorld() instanceof ServerWorld m) Ataques.fim(this, m, fonte);
	}

	@Override
	public void onStartedTrackingBy(ServerPlayerEntity p) {
		super.onStartedTrackingBy(p);
		if (barra != null) {
			barra.addPlayer(p);
			segunda.addPlayer(p);
		}
	}

	@Override
	public void onStoppedTrackingBy(ServerPlayerEntity p) {
		super.onStoppedTrackingBy(p);
		if (barra != null) {
			barra.removePlayer(p);
			segunda.removePlayer(p);
		}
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
		return com.swordmasters.Sons.de("fere_" + switch (especie.id()) {
			case "golem", "colosso", "guarda_cinzas", "guarda_montanhas", "tita_areia", "gargula", "tita_eras", "tita_parte" -> "pedra";
			case "sentinela", "forjado", "armadura_vazia", "lamina_viva", "enferrujado", "colecionador", "ferrugem", "cavaleiro_fogo", "cavaleiro_gelo", "cavaleiro_veneno", "cavaleiro_estelar", "guarda_vila", "soldado", "samurai", "forjador", "mestre", "rei_partido", "carcereiro" -> "metal";
			case "reflexo", "golem_cristal", "guarda_aurora", "guarda_inverno" -> "cristal";
			case "lobo_gelo", "cao_infernal", "guarda_lua", "javali_runico", "cervo_lamina", "yeti", "hidra", "basilisco", "carrasco", "mestre_dojo" -> "fera";
			case "viuva", "escorpiao", "caranguejo", "rastejante_cristal" -> "inseto";
			case "mariposa", "arraia", "corvo", "fenix" -> "ave";
			case "salamandra", "brasalume", "senhor_brasas" -> "fogo";
			case "ent", "planta", "mimico", "espantalho", "cogumelao" -> "madeira";
			case "necromante", "farao", "guarda_podridao" -> "osso";
			default -> "vazio";
		});
	}

	@Override
	protected SoundEvent getDeathSound() {
		return com.swordmasters.Sons.de(especie.chefe() ? "chefe_cai" : "cai");
	}
}
