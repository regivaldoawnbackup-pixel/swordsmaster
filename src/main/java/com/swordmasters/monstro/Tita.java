package com.swordmasters.monstro;

import com.swordmasters.Agenda;
import com.swordmasters.Barra;
import com.swordmasters.Elemento;
import com.swordmasters.Titulo;
import com.swordmasters.Util;
import com.swordmasters.nivel.Dificuldade;
import com.swordmasters.nivel.Niveis;
import com.swordmasters.rede.Golpes;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.joml.Vector3f;

import java.util.List;

/**
 * Titã das Eras: sai do abismo da cintura para cima e nunca anda. Os punhos dele são partes à parte; quando os dois quebram, ele cai
 * de joelhos sobre a arena e o núcleo fica exposto por alguns segundos. Fora disso, nada o fere.
 */
public class Tita extends Monstro {
	/** O chão da arena fica a esta altura dos pés dele. */
	public static final double CHAO = 13;
	/** Distância do Titã ao meio da arena, e o tamanho dela. */
	public static final double LONGE = 21, ARENA = 15;
	public static final int PARADO = 0, SOCO = 1, VARRE = 2, OLHAR = 3, CAIDO = 4, RUGE = 5, MORRE = 6;
	public static final int EXPOSTO = 340, DESCE = 34, CRAVADO = 104, FIM_SOCO = 126, FIM_VARRE = 84;
	private static final TrackedData<Integer> POSE_T = DataTracker.registerData(Tita.class, TrackedDataHandlerRegistry.INTEGER);
	/** Bit 1: punho direito quebrado; bit 2: o esquerdo. */
	private static final TrackedData<Integer> QUEBRADOS = DataTracker.registerData(Tita.class, TrackedDataHandlerRegistry.INTEGER);
	/** x: lado do braço que ataca (-1 ou 1); y e z: onde ele bate, a partir dos pés do Titã. */
	private static final TrackedData<Vector3f> MIRA = DataTracker.registerData(Tita.class, TrackedDataHandlerRegistry.VECTOR3F);
	/** Quando a pose atual começou, na idade desta cópia dele. */
	private int desde;
	private final ParteTita[] punhos = new ParteTita[2];
	/** O alvo do núcleo, na beira da arena enquanto ele está caído: o jogo não acha com a mira um bicho cujos pés estão 13 blocos abaixo. */
	private ParteTita nucleo;
	private int ferido = -1;
	/** A vida que ele tinha ao cair: depois de perder quase metade numa queda só, ele se levanta mais cedo. */
	private float aoCair;
	private int pausa = 100, ultima, ciclo, quebradosEm;
	private boolean metade, terco;
	/** Ângulos que o cliente achou no último quadro: x e z do ombro, x do cotovelo, para cada braço. */
	public final float[][] braco = {{-50, 0, -40}, {-50, 0, -40}};
	public float inclina;

	public Tita(EntityType<? extends Monstro> tipo, World mundo, Especie e) {
		super(tipo, mundo, e);
		noClip = true;
		ignoreCameraFrustum = true;
		setNoGravity(true);
	}

	@Override
	protected void initDataTracker(DataTracker.Builder b) {
		super.initDataTracker(b);
		b.add(POSE_T, 0);
		b.add(QUEBRADOS, 0);
		b.add(MIRA, new Vector3f());
	}

	@Override
	public void onTrackedDataSet(TrackedData<?> d) {
		super.onTrackedDataSet(d);
		if (POSE_T.equals(d)) desde = age;
	}

	@Override
	protected void initGoals() {}

	public int pose() {
		return dataTracker.get(POSE_T) & 15;
	}

	/** Ticks desde que a pose começou. */
	public float ha(float delta) {
		return age - desde + delta;
	}

	public boolean quebrado(int lado) {
		return (dataTracker.get(QUEBRADOS) & (lado < 0 ? 1 : 2)) != 0;
	}

	public boolean exposto() {
		return pose() == CAIDO && ha(0) > 16;
	}

	/** Muda a pose; o número junto força o aviso mesmo se repetir. */
	private void posar(int p, double lado, double x, double z) {
		dataTracker.set(MIRA, new Vector3f((float) lado, (float) x, (float) z));
		dataTracker.set(POSE_T, p | ((dataTracker.get(POSE_T) >> 4) + 1 & 0xFFFF) << 4);
		desde = age;
	}

	private static double suave(double t) {
		t = Math.clamp(t, 0, 1);
		return t * t * (3 - 2 * t);
	}

	private static Vec3d entre(Vec3d a, Vec3d b, double t) {
		return a.lerp(b, t);
	}

	/** Onde o punho está agora, a partir dos pés do Titã. O desenho e a parte que apanha usam a mesma conta. */
	public Vec3d punho(int lado, float delta) {
		double t = ha(delta), balanca = Math.sin((age + delta) * 0.05 + lado) * 0.35;
		Vec3d descansa = new Vec3d(lado * 9.5, CHAO + 1, 9.5 + balanca);
		Vector3f m = dataTracker.get(MIRA);
		boolean meu = m.x == lado;
		return switch (pose()) {
			case SOCO -> {
				if (!meu) yield descansa;
				Vec3d alvo = new Vec3d(m.y, CHAO, m.z), alto = alvo.add(lado * 1.5, 12, -3);
				if (t < 14) yield entre(descansa, alto, suave(t / 14)).add(0, Math.sin(Math.min(1, t / 14) * Math.PI) * 2, 0);
				if (t < 29) yield alto.add(0, suave((t - 14) / 15) * 1.6, 0);
				if (t < DESCE) yield entre(alto.add(0, 1.6, 0), alvo, Math.pow((t - 29) / 5, 2));
				if (t < CRAVADO) yield alvo;
				yield entre(alvo, descansa, suave((t - CRAVADO) / 22)).add(0, Math.sin(Math.clamp((t - CRAVADO) / 22, 0, 1) * Math.PI) * 3, 0);
			}
			case VARRE -> {
				if (!meu) yield descansa.add(lado * 2, 0, -2);
				Vec3d de = new Vec3d(lado * 17, CHAO + 0.6, m.z), ate = new Vec3d(-lado * 15, CHAO + 0.6, m.z);
				if (t < 16) yield entre(descansa, de, suave(t / 16)).add(0, Math.sin(Math.min(1, t / 16) * Math.PI) * 4, 0);
				if (t < 30) yield de;
				if (t < 56) yield entre(de, ate, suave((t - 30) / 26));
				yield entre(ate, descansa, suave((t - 56) / 28)).add(0, Math.sin(Math.clamp((t - 56) / 28, 0, 1) * Math.PI) * 5, 0);
			}
			case RUGE -> descansa.add(lado * 4 * suave(t / 12) * suave((60 - t) / 12), 9 * suave(t / 12) * suave((60 - t) / 12), -3);
			case CAIDO, MORRE -> new Vec3d(lado * 11, CHAO - 2, 8);
			default -> descansa;
		};
	}

	/** Quanto o tronco se debruça, em graus. */
	public float debruca(float delta) {
		float t = ha(delta);
		if (pose() == CAIDO) return (float) (48 * suave(t / 16) * suave((EXPOSTO - t) / 20));
		if (pose() == MORRE) return (float) (48 * suave(t / 20));
		if (pose() == RUGE) return (float) (-12 * suave(t / 12) * suave((60 - t) / 12));
		Vector3f m = dataTracker.get(MIRA);
		if (pose() == SOCO || pose() == VARRE) {
			double fim = pose() == SOCO ? FIM_SOCO : FIM_VARRE, longe = Math.clamp((m.z - 12) * 2.6, 0, 46);
			return (float) (longe * suave(t / 20) * suave((fim - t) / 24));
		}
		return 0;
	}

	// ---------- no servidor ----------
	@Override
	public boolean ritmada() {
		return true;
	}

	@Override
	protected boolean pensa(ServerWorld m) {
		mexer(m);
		return false;
	}

	@Override
	public void tickMovement() {
		if (getWorld().isClient) {
			super.tickMovement(); // é aqui que o jogo desliza até a posição que o servidor mandou
			return;
		}
		// não anda, não cai e não é empurrado; só pensa
		if (isAlive() && !isAiDisabled() && getWorld() instanceof ServerWorld m) {
			setVelocity(Vec3d.ZERO);
			tickPensar(m);
		}
	}

	private void mexer(ServerWorld m) {
		List<PlayerEntity> l = alvos(m);
		int p = pose();
		float t = ha(0);
		for (int i = 0; i < 2; i++) {
			int lado = i == 0 ? -1 : 1;
			if (!quebrado(lado) && p != CAIDO && (punhos[i] == null || punhos[i].isRemoved())) nascerPunho(m, i, lado, l);
		}
		if (age % 10 == 0) nomearBarra(p == CAIDO ? Text.translatable("swordmasters.tt.barra.nucleo", getType().getName(), Math.max(0, Math.round((EXPOSTO - t) / 20))) : Text.translatable("swordmasters.tt.barra", getType().getName(), inteiro(-1), inteiro(1)));
		if (!exposto() && nucleo != null) {
			nucleo.discard();
			nucleo = null;
		}
		if (p == CAIDO) {
			if (exposto() && (nucleo == null || nucleo.isRemoved())) nascerNucleo(m);
			corBarra(BossBar.Color.YELLOW);
			if (t % 8 == 0) m.spawnParticles(com.swordmasters.Po.de("brasa", 0xFFD75A, 1.8f), getX(), getY() + CHAO + 2.5, getZ() + 7, 14, 2.4, 1.6, 1.2, 0.12);
			if (t >= EXPOSTO || aoCair - getHealth() > getMaxHealth() * 0.42f) levantar(m, l);
			return;
		}
		if (p == MORRE) return;
		if (p != PARADO) {
			if (t >= (p == SOCO ? FIM_SOCO : p == VARRE ? FIM_VARRE : p == OLHAR ? 70 : 60)) posar(PARADO, 0, 0, 0);
			return;
		}
		if (l.isEmpty() || --pausa > 0) return;
		float vida = getHealth() / getMaxHealth();
		if (vida < 0.67f && !metade || vida < 0.34f && !terco) {
			if (vida < 0.34f) terco = true;
			metade = true;
			rugir(m, l);
			pausa = 40;
			return;
		}
		int n = random.nextInt(4);
		if (n == ultima) n = (n + 1) % 4;
		ultima = n;
		golpe(m, l, n, terco);
		pausa = (terco ? 16 : metade ? 28 : 42) + random.nextInt(16);
	}

	/** Quanto resta de um punho, em porcentagem. */
	private int inteiro(int lado) {
		ParteTita x = parte(lado);
		return quebrado(lado) || x == null ? 0 : Math.max(1, Math.round(100 * x.getHealth() / x.getMaxHealth()));
	}

	private List<PlayerEntity> alvos(ServerWorld m) {
		return m.getEntitiesByClass(PlayerEntity.class, getBoundingBox().expand(46, 24, 46), p -> p.isAlive() && !p.isSpectator() && !p.isCreative());
	}

	/** Um braço que ainda está inteiro, de preferência o do lado do alvo. */
	private int braco(double x) {
		int lado = x < 0 ? -1 : 1;
		return quebrado(lado) ? -lado : lado;
	}

	/** 0 soco, 1 varrida, 2 olhar, 3 chuva de pedras, 4 rugido. */
	void golpe(ServerWorld m, List<PlayerEntity> l, int n, boolean furia) {
		if (l.isEmpty()) return;
		PlayerEntity p = l.get(random.nextInt(l.size()));
		double y = getY() + CHAO;
		if (Math.abs(p.getY() - y) > 6) y = p.getY(); // fora da arena, vale o chão do alvo
		double chao = y;
		switch (n) {
			case 0 -> {
				double x = Math.clamp(p.getX() - getX(), -14, 14), z = Math.clamp(p.getZ() - getZ(), 8, 30);
				posar(SOCO, braco(x), x, z);
				Vec3d q = new Vec3d(getX() + x, chao, getZ() + z);
				Util.som(m, "entity.warden.attack_impact", q, 0.5, 2);
				zona(m, "queda", Elemento.TERRA, q, 4.3, 34, DESCE, 1.1);
				Agenda.depois(DESCE, () -> {
					if (!isAlive()) return;
					Util.som(m, "item.mace.smash_ground_heavy", q, 0.5, 3);
					Util.som(m, "entity.generic.explode", q, 0.6, 2);
					Util.onda(m, Elemento.TERRA, q, 8);
					Golpes.livre(m, "anel", Elemento.TERRA, q, Vec3d.ZERO, 8, 0, 18);
				});
				if (furia) for (int i = 0; i < 8; i++) {
					double g = i * Math.PI / 4;
					zona(m, "espinhos", Elemento.TERRA, q.add(Math.cos(g) * 7, 0, Math.sin(g) * 7), 1.7, 20, DESCE + 12, 0.4);
				}
			}
			case 1 -> {
				double z = Math.clamp(p.getZ() - getZ(), 8, 30);
				int lado = braco(random.nextBoolean() ? 1 : -1);
				posar(VARRE, lado, 0, z);
				Util.som(m, "entity.iron_golem.repair", p.getPos(), 0.5, 2);
				Vec3d de = new Vec3d(getX() + lado * 15, chao, getZ() + z);
				Golpes.linha(m, "espinhos", Elemento.TERRA, de, new Vec3d(-lado * 2.5, 0, 0), 2.6, 32, 2, 13);
				for (int i = 0; i < 13; i++) zona(m, "", Elemento.TERRA, de.add(-lado * 2.5 * i, 0, 0), 2.8, 28, 34 + i * 2, 1.4);
				Agenda.depois(30, () -> {
					if (isAlive()) Util.som(m, "entity.ender_dragon.flap", de, 0.5, 3);
				});
			}
			case 2 -> {
				posar(OLHAR, 0, p.getX() - getX(), p.getZ() - getZ());
				Util.som(m, "block.beacon.power_select", p.getPos(), 0.5, 2);
				for (PlayerEntity q : l) for (int f = 0; f < (furia ? 2 : 1); f++) {
					double x = q.getX() + (f == 0 ? 0 : (random.nextBoolean() ? 6 : -6));
					Vec3d de = new Vec3d(x, chao, getZ() + 7);
					Golpes.linha(m, "pilar", Elemento.ASTRAL, de, new Vec3d(0, 0, 2.6), 1.9, 26, 2, 11);
					for (int i = 0; i < 11; i++) zona(m, "", Elemento.ASTRAL, de.add(0, 0, i * 2.6), 1.9, 26, 26 + i * 2, 0);
				}
			}
			case 3 -> {
				Util.som(m, "entity.ravager.roar", p.getPos(), 0.5, 2);
				Util.som(m, "block.deepslate.break", p.getPos(), 0.4, 2);
				posar(RUGE, 0, 0, 0);
				for (int i = 0; i < (furia ? 26 : 16); i++) {
					PlayerEntity q = l.get(i % l.size());
					boolean nele = i % 4 == 0;
					Agenda.depois(8 + i * 4, () -> {
						if (!isAlive()) return;
						double g = random.nextDouble() * Math.PI * 2, r = Math.sqrt(random.nextDouble()) * ARENA;
						Vec3d o = nele && Util.vale(q) ? new Vec3d(q.getX(), chao, q.getZ()) : new Vec3d(getX() + Math.cos(g) * r, chao, getZ() + LONGE + Math.sin(g) * r);
						zona(m, "queda", Elemento.TERRA, o, 2.2, 22, 24, 0);
					});
				}
			}
			default -> rugir(m, l);
		}
	}

	/** Avisa no chão e fere quem ainda estiver lá. */
	private void zona(ServerWorld m, String forma, Elemento cor, Vec3d q, double raio, float dano, int espera, double empurra) {
		if (!forma.isEmpty()) Golpes.zona(m, forma, cor, q, raio, espera, q);
		Agenda.depois(espera, () -> {
			if (!isAlive() || pose() == CAIDO) return;
			for (LivingEntity e : m.getEntitiesByClass(LivingEntity.class, new net.minecraft.util.math.Box(q, q).expand(raio, 4, raio), e -> e.isAlive() && (e instanceof PlayerEntity p ? !p.isCreative() && !p.isSpectator() : e instanceof Soldado || e instanceof Companheiro))) {
				if (Math.hypot(e.getX() - q.x, e.getZ() - q.z) > raio || e.getY() - q.y > 3) continue;
				e.damage(getDamageSources().mobAttack(this), dano);
				if (empurra > 0) Util.empurrarDe(e, q, empurra, 0.45);
			}
		});
	}

	private void rugir(ServerWorld m, List<PlayerEntity> l) {
		posar(RUGE, 0, 0, 0);
		Vec3d o = getPos().add(0, CHAO, LONGE);
		Util.som(m, "entity.ender_dragon.growl", o, 0.5, 4);
		Util.som(m, "+chefe_furia", o, 0.7, 3);
		corBarra(BossBar.Color.RED);
		for (PlayerEntity p : l) Util.empurrar(p, 0, 1.1, 0.35);
		int n = Math.min(5, 2 + l.size());
		for (int i = 0; i < n; i++) {
			Monstro e = Monstros.TIPOS.get("armadura_vazia").create(m);
			if (e == null) continue;
			double g = Math.PI * 2 * i / n;
			e.refreshPositionAndAngles(o.x + Math.cos(g) * 10, o.y, o.z + Math.sin(g) * 10, 0, 0);
			int nivel = l.stream().mapToInt(p -> Niveis.de(p).nivel).max().orElse(50);
			e.resiste = (float) (0.6 * Math.pow(Dificuldade.forca(nivel), 0.7));
			e.semSaque = true;
			e.setTarget(l.get(i % l.size()));
			m.spawnEntity(e);
			Util.faisca(m, Elemento.ASTRAL, e.getPos().add(0, 1, 0));
		}
	}

	private void nascerPunho(ServerWorld m, int i, int lado, List<PlayerEntity> l) {
		if (!(Monstros.TIPOS.get("tita_parte").create(m) instanceof ParteTita x)) return;
		x.dono = this;
		x.lado = lado;
		int nivel = l.stream().mapToInt(p -> Niveis.de(p).nivel).max().orElse(100);
		x.resiste = (float) (0.25 * Math.pow(Dificuldade.forca(nivel), 0.75) * (1 + 0.6 * Math.max(0, l.size() - 1)));
		x.setCustomName(Text.translatable("swordmasters.tt.punho" + (lado < 0 ? "D" : "E")).formatted(Formatting.GOLD));
		levar(x);
		m.spawnEntity(x);
		punhos[i] = x;
	}

	private void nascerNucleo(ServerWorld m) {
		if (!(Monstros.TIPOS.get("tita_parte").create(m) instanceof ParteTita x)) return;
		x.dono = this;
		x.setCustomName(Text.translatable("swordmasters.tt.nucleo").formatted(Formatting.GOLD));
		levar(x);
		m.spawnEntity(x);
		nucleo = x;
	}

	/** Põe a parte onde o modelo mostra a mão, ou o rosto e o peito dele na beira da arena. */
	void levar(ParteTita x) {
		Vec3d q = getPos().add(x.lado == 0 ? new Vec3d(0, CHAO, 8.5) : punho(x.lado, 0));
		x.setPosition(q.x, q.y, q.z);
		x.setVelocity(Vec3d.ZERO);
	}

	public ParteTita parte(int lado) {
		return lado == 0 ? nucleo : punhos[lado < 0 ? 0 : 1];
	}

	void sentir(PlayerEntity p) {
		if (getTarget() == null) setTarget(p);
		lutou(p);
	}

	void quebrarParte(int lado) {
		if (!(getWorld() instanceof ServerWorld m) || quebrado(lado)) return;
		Vec3d q = getPos().add(punho(lado, 0)).add(0, 2, 0);
		dataTracker.set(QUEBRADOS, dataTracker.get(QUEBRADOS) | (lado < 0 ? 1 : 2));
		Util.explosao(m, q);
		Util.som(m, "entity.generic.explode", q, 0.5, 3);
		Util.som(m, "entity.warden.hurt", q, 0.5, 3);
		m.spawnParticles(new net.minecraft.particle.BlockStateParticleEffect(net.minecraft.particle.ParticleTypes.BLOCK, net.minecraft.block.Blocks.DEEPSLATE.getDefaultState()), q.x, q.y, q.z, 160, 2.4, 2, 2.4, 0.2);
		boolean dois = quebrado(-1) && quebrado(1);
		avisar(m, dois ? Text.translatable("swordmasters.tt.exposto").formatted(Formatting.GOLD) : Text.literal(" "), Text.translatable(dois ? "swordmasters.tt.exposto.sub" : "swordmasters.tt.quebrou").formatted(Formatting.YELLOW));
		quebradosEm = age;
		if (!dois) {
			if (pose() != PARADO) posar(PARADO, 0, 0, 0);
			pausa = 50;
			return;
		}
		ciclo++;
		aoCair = getHealth();
		posar(CAIDO, 0, 0, 0);
		zerarRitmo();
		Util.som(m, "block.beacon.activate", q, 0.6, 3);
	}

	/** Os braços se refazem e a luta volta ao começo, mais rápida. */
	private void levantar(ServerWorld m, List<PlayerEntity> l) {
		dataTracker.set(QUEBRADOS, 0);
		corBarra(terco ? BossBar.Color.RED : BossBar.Color.PURPLE);
		rugir(m, l);
		pausa = 40;
	}

	private void avisar(ServerWorld m, Text a, Text b) {
		for (PlayerEntity p : alvos(m)) Titulo.mostrar(p, a, b, 2);
	}

	@Override
	public boolean damage(DamageSource f, float dano) {
		if (f.isIn(DamageTypeTags.BYPASSES_INVULNERABILITY)) return super.damage(f, dano);
		if (getWorld().isClient) return false;
		if (!exposto()) {
			if (f.getAttacker() instanceof PlayerEntity p && age % 10 == 0) {
				Barra.avisar(p, Text.translatable("swordmasters.tt.pedra"));
				Util.som((ServerWorld) getWorld(), "block.anvil.land", p.getPos(), 1.6, 0.4);
			}
			return false;
		}
		// um golpe em área pega o corpo e o núcleo; vale um só
		if (ferido == age || !super.damage(f, dano)) return false;
		ferido = age;
		return true;
	}

	@Override
	public void onDeath(DamageSource f) {
		boolean vivia = !dead;
		super.onDeath(f);
		if (!vivia || getWorld().isClient) return;
		posar(MORRE, 0, 0, 0);
		for (ParteTita x : punhos) if (x != null) x.discard();
		if (nucleo != null) nucleo.discard();
	}

	@Override
	public boolean isPushable() {
		return false;
	}

	@Override
	protected void pushAway(net.minecraft.entity.Entity e) {}

	@Override
	public boolean canTarget(LivingEntity e) {
		return e instanceof PlayerEntity && super.canTarget(e);
	}

	@Override
	public void remove(RemovalReason r) {
		for (ParteTita x : punhos) if (x != null) x.discard();
		if (nucleo != null) nucleo.discard();
		super.remove(r);
	}

	/** Para os testes. */
	public int ciclo() {
		return ciclo;
	}
}
