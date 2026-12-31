package com.swordmasters.classe;

import com.swordmasters.Agenda;
import com.swordmasters.Elemento;
import com.swordmasters.Poderes;
import com.swordmasters.Util;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;

import java.util.Comparator;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

import static com.swordmasters.Util.*;

/** Peças que as habilidades, os monarcas e as magias usam para achar alvos e desenhar. */
public final class Alvos {
	/** Verdadeiro enquanto o dano vem de uma habilidade: as passivas de golpe não contam. */
	static boolean habilidade;

	public static boolean emHabilidade() {
		return habilidade;
	}


	private Alvos() {}

	public static void ferir(PlayerEntity p, LivingEntity e, double n) {
		if (!vale(p) || !vale(e)) return;
		boolean antes = habilidade;
		habilidade = true;
		try {
			e.damage(p.getDamageSources().playerAttack(p), Math.max(1, Math.round(n)));
		} finally {
			habilidade = antes;
		}
	}

	static boolean aqui(PlayerEntity p, ServerWorld m) {
		return vale(p) && p.getWorld() == m;
	}

	static Vec3d peito(LivingEntity e) {
		return e.getPos().add(0, Math.min(1, e.getHeight() * 0.6), 0);
	}

	public static List<LivingEntity> perto(ServerWorld m, Vec3d pos, double raio) {
		List<LivingEntity> l = inimigos(m, pos, raio);
		l.sort(Comparator.comparingDouble(e -> e.squaredDistanceTo(pos)));
		return l;
	}

	static List<LivingEntity> perto(PlayerEntity p, double raio) {
		return perto((ServerWorld) p.getWorld(), p.getPos(), raio);
	}

	/** Só monstros: o que ataca sozinho não pode matar as vacas. */
	static List<LivingEntity> monstros(PlayerEntity p, double raio) {
		List<LivingEntity> l = perto(p, raio);
		l.removeIf(e -> !(e instanceof Monster));
		return l;
	}

	/** Escolhe monstros; só mira bichos se não houver nenhum. */
	static List<LivingEntity> preferir(List<LivingEntity> l) {
		List<LivingEntity> so = new java.util.ArrayList<>(l);
		so.removeIf(e -> !(e instanceof Monster || e instanceof PlayerEntity));
		return so.isEmpty() ? l : so;
	}

	static List<PlayerEntity> aliados(PlayerEntity p, double raio) {
		return p.getWorld().getEntitiesByClass(PlayerEntity.class, p.getBoundingBox().expand(raio), q -> vale(q) && !q.isSpectator() && !com.swordmasters.vila.Guerra.outroCla(p, q) && q.squaredDistanceTo(p) <= raio * raio);
	}

	/** Inimigos à frente e à vista, do mais alinhado com a mira para o menos. */
	static List<LivingEntity> naFrente(PlayerEntity p, double alcance, double abertura) {
		Vec3d v = p.getRotationVector(), o = p.getEyePos();
		java.util.Map<LivingEntity, Double> c = new java.util.HashMap<>();
		for (LivingEntity e : perto(p, alcance)) {
			Vec3d q = e.getPos().add(0, e.getHeight() / 2, 0).subtract(o);
			double d = q.length(), a = d < 1.5 ? 1 : q.dotProduct(v) / d;
			if (a >= abertura && p.canSee(e)) c.put(e, a);
		}
		List<LivingEntity> l = new java.util.ArrayList<>(c.keySet());
		l.sort(Comparator.comparingDouble(e -> -c.get(e)));
		return preferir(l);
	}

	static LivingEntity alvo(PlayerEntity p, double alcance, double abertura) {
		List<LivingEntity> l = naFrente(p, alcance, abertura);
		return l.isEmpty() ? null : l.get(0);
	}

	static boolean semAlvo(PlayerEntity p) {
		avisar(p, "sem_alvo");
		return false;
	}

	/** Distância livre naquela direção; mato e água não param a magia. */
	static double livre(PlayerEntity p, Vec3d de, Vec3d v, double max) {
		BlockHitResult b = p.getWorld().raycast(new RaycastContext(de, de.add(v.multiply(max)), RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, p));
		return b.getType() == HitResult.Type.MISS ? max : b.getPos().distanceTo(de);
	}

	/** Onde a mira bate no inimigo ou no chão. */
	static Vec3d ponto(PlayerEntity p, double alcance) {
		LivingEntity e = alvo(p, alcance, 0.92);
		if (e != null) return e.getPos();
		Vec3d o = p.getEyePos(), v = p.getRotationVector();
		Vec3d q = o.add(v.multiply(Math.max(1, livre(p, o, v, alcance) - 0.6)));
		return q.add(0, -Math.max(0, livre(p, q, new Vec3d(0, -1, 0), 12) - 0.1), 0);
	}

	static void risco(ServerWorld m, Elemento c, Vec3d de, Vec3d ate, double passo) {
		int n = Math.max(1, (int) (de.distanceTo(ate) / passo));
		for (int i = 0; i <= n; i++) faisca(m, c, de.lerp(ate, (double) i / n));
	}

	static void roda(ServerWorld m, Elemento c, Vec3d pos, double raio, int pontos, double giro, double alto) {
		circulo(m, c, pos.add(0, alto - 0.4, 0), raio, pontos, giro);
	}

	/** Aparece ao lado do inimigo, de preferência nas costas. */
	static boolean atras(PlayerEntity p, ServerWorld m, LivingEntity e, String semEspaco) {
		Vec3d v = plana(e);
		for (double[] c : new double[][]{{-1.6, 0}, {0, 1.6}, {0, -1.6}, {1.6, 0}})
			if (Poderes.irPara(p, m, e.getPos().add(v.x * c[0] - v.z * c[1], 0.1, v.z * c[0] + v.x * c[1]))) return true;
		avisar(p, semEspaco);
		return false;
	}

	/** Projétil de luz em linha reta; alvo null = bateu na parede ou acabou o alcance. */
	static void voar(PlayerEntity p, ServerWorld m, Elemento c, double alcance, BiConsumer<LivingEntity, Vec3d> chegou) {
		Vec3d o = p.getEyePos();
		LivingEntity mira = alvo(p, alcance, 0.985);
		Vec3d v = mira != null ? peito(mira).subtract(o).normalize() : p.getRotationVector();
		double fim = livre(p, o, v, alcance);
		boolean[] acabou = {false};
		Agenda.repetir((int) (alcance / 1.8) + 2, 1, i -> {
			if (acabou[0] || !aqui(p, m)) return;
			for (int k = 0; k < 2 && !acabou[0]; k++) {
				double d = 0.6 + (i * 2 + k + 1) * 0.9;
				Vec3d q = o.add(v.multiply(Math.min(d, fim)));
				faisca(m, c, q);
				List<LivingEntity> l = m.getEntitiesByClass(LivingEntity.class, new net.minecraft.util.math.Box(q, q).expand(0.7), e -> e != p && vale(e));
				l.retainAll(inimigos(m, q, 6));
				if (l.isEmpty() && d < fim) continue;
				acabou[0] = true;
				chegou.accept(l.isEmpty() ? null : l.get(0), q);
			}
		});
	}

	/** Com poucos alvos os tiros saem espaçados, para nenhum golpe se perder. */
	static int ritmo(List<LivingEntity> l) {
		return l.size() >= 3 ? 4 : 11;
	}

	/** Projétil que persegue; se o alvo cair no caminho, procura outro. */
	static void perseguir(PlayerEntity p, ServerWorld m, LivingEntity primeiro, Elemento c, Vec3d de, BiConsumer<LivingEntity, Vec3d> chegou) {
		LivingEntity[] e = {primeiro};
		Vec3d[] q = {de};
		boolean[] acabou = {false};
		Agenda.repetir(45, 1, i -> {
			if (acabou[0] || !aqui(p, m)) return;
			if (!vale(e[0])) {
				List<LivingEntity> l = preferir(perto(m, q[0], 9));
				if (l.isEmpty()) {
					acabou[0] = true;
					return;
				}
				e[0] = l.get(0);
			}
			Vec3d v = peito(e[0]).subtract(q[0]);
			double d = v.length();
			if (d > 0.01) q[0] = q[0].add(v.multiply(Math.min(1.1, d) / d));
			faisca(m, c, q[0]);
			if (d > 1.9) return;
			acabou[0] = true;
			chegou.accept(e[0], q[0]);
		});
	}

	static void estouro(PlayerEntity p, ServerWorld m, Elemento c, Vec3d pos, double raio, double n, Consumer<LivingEntity> extra) {
		onda(m, c, pos, raio);
		roda(m, c, pos, raio * 0.4, 8, 0, 0.6);
		for (LivingEntity e : perto(m, pos, raio)) {
			ferir(p, e, n);
			if (extra != null) extra.accept(e);
		}
	}

	/** Cai do céu e estoura no ponto. */
	static void cair(PlayerEntity p, ServerWorld m, Elemento c, Vec3d pos, double raio, double n, Consumer<LivingEntity> extra) {
		com.swordmasters.rede.Simbolos.mostrar(m, pos, c, "", raio * 0.8);
		Agenda.repetir(12, 1, i -> faisca(m, c, pos.add((12 - i) * 0.3, (12 - i) * 0.9 + 0.5, 0)));
		Agenda.depois(14, () -> {
			if (!aqui(p, m)) return;
			if (c == Elemento.FOGO) explosao(m, pos);
			estouro(p, m, c, pos, raio, n, extra);
			som(m, "entity.generic.explode", pos, 0.8, 1.3);
		});
	}
}
