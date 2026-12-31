package com.swordmasters.cliente;

import com.swordmasters.Atordoar;
import com.swordmasters.monstro.Monstro;
import com.swordmasters.monstro.Monstros;
import com.swordmasters.rede.Rede;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.item.Item;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/**
 * O golpe com peso: o clique começa o corte, o corpo avança um passo e o dano só sai quando a lâmina chega no inimigo.
 * Clicar de novo no meio guarda o próximo golpe, que sai assim que a arma estiver pronta.
 */
public final class Esgrima {
	/** Em que tique do golpe a lâmina passa pela frente: de fora, as poses do corpo inteiro demoram um pouco mais. */
	private static final int OLHO = 3, CORPO = 4, DURA = 7, ESPERA = 30;
	private static int inicio = -1000, bate, dura, fila, segura, carga = -1;
	private static boolean ativo, bateu;
	private static Item arma;
	private static Entity marcado;

	private Esgrima() {}

	static void limpar() {
		ativo = false;
		fila = segura = 0;
		carga = -1;
		marcado = null;
		arma = null;
	}

	/** Juntando força para o golpe pesado. */
	static boolean carregando() {
		return carga >= 0;
	}

	/** No meio de um golpe: a guarda espera. */
	static boolean batendo() {
		return ativo;
	}

	private static boolean pode(ClientPlayerEntity p) {
		return !Estado.ficha.semEsgrima && com.swordmasters.Guarda.arma(p.getMainHandStack().getItem()) && Pegada.segura(p.getMainHandStack().getItem()) && com.swordmasters.classe.Porte.pode(p, p.getMainHandStack()) && p.isAlive() && !p.isSpectator() && !p.hasVehicle() && !p.isUsingItem() && !Atordoar.tonto(p)
				&& ClientPlayNetworking.canSend(Rede.AcaoPayload.ID);
	}

	/** Chamado antes de o jogo tratar o botão de ataque. Verdadeiro: o golpe é daqui, e o jogo não faz nada. */
	static boolean clique(MinecraftClient mc, ClientPlayerEntity p, int cliques) {
		if (!pode(p) || mc.interactionManager == null) return false;
		if (carga >= 0) return true;
		if (cliques == 0) return ativo; // botão preso: não quebra bloco no meio do golpe
		Entity alvo = procurar(mc, p, 1.7);
		if (!ativo && alvo == null && mc.crosshairTarget != null && mc.crosshairTarget.getType() == HitResult.Type.BLOCK) return false; // sem inimigo por perto, a espada mexe no bloco
		if (ativo || RolamentoCliente.rola(p) || p.getAttackCooldownProgress(0.5f) < 0.9f) fila = ESPERA; // o próximo golpe fica guardado
		else comecar(mc, p, alvo);
		return true;
	}

	static void passo(MinecraftClient mc) {
		ClientPlayerEntity p = mc.player;
		if (p == null || mc.world == null || mc.interactionManager == null) {
			limpar();
			return;
		}
		if (mc.isPaused()) return;
		boolean preso = mc.options.attackKey.isPressed() && mc.currentScreen == null;
		if (carga >= 0) {
			carregar(mc, p, preso);
			return;
		}
		segura = preso && !ativo && fila == 0 ? segura + 1 : 0;
		if (segura >= 4 && pode(p) && !RolamentoCliente.rola(p) && (mc.crosshairTarget == null || mc.crosshairTarget.getType() != HitResult.Type.BLOCK || procurar(mc, p, 2.5) != null)) {
			segura = 0;
			carga = p.age;
			SwordMastersCliente.pedir("carga", 1, 0);
			GuardaCliente.ver(p, com.swordmasters.Guarda.CARREGOU);
			return;
		}
		if (ativo && (!pode(p) || p.getMainHandStack().getItem() != arma || p.age < inicio)) limpar();
		if (ativo) {
			int t = p.age - inicio;
			if (!bateu && t >= bate) {
				bateu = true;
				acertar(mc, p);
			}
			if (t >= dura) ativo = false;
		}
		if (fila > 0) {
			fila--;
			if (!pode(p)) fila = 0;
			else if (!ativo && !RolamentoCliente.rola(p) && p.getAttackCooldownProgress(0.5f) >= 0.9f) {
				fila = 0;
				comecar(mc, p, procurar(mc, p, 1.7));
			}
		}
	}

	/** Com o botão preso a força sobe; soltar descarrega. Rolar ou trocar de arma desperdiça. */
	private static void carregar(MinecraftClient mc, ClientPlayerEntity p, boolean preso) {
		int foi = p.age - carga, cheia = com.swordmasters.Carga.cheia(com.swordmasters.mundo.Coliseu.sabe(Estado.ficha, "arqueira"));
		if (!pode(p) || RolamentoCliente.rola(p) || foi < 0) {
			carga = -1;
			SwordMastersCliente.pedir("carga", 0, 0);
			GuardaCliente.ver(p, com.swordmasters.Guarda.BAIXOU);
			return;
		}
		if (foi == cheia) {
			p.playSound(com.swordmasters.Sons.no(net.minecraft.sound.SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME), 0.9f, 1.7f);
			p.playSound(com.swordmasters.Sons.no(net.minecraft.sound.SoundEvents.ITEM_TRIDENT_RETURN), 0.5f, 1.4f);
		}
		if (preso) return;
		carga = -1;
		boolean vale = foi >= 5;
		SwordMastersCliente.pedir("carga", vale ? 2 : 0, 0);
		GuardaCliente.ver(p, vale ? com.swordmasters.Guarda.SOLTOU : com.swordmasters.Guarda.BAIXOU);
		if (!vale) return;
		comecar(mc, p, procurar(mc, p, 2.4));
		dura = 9;
		bate = mc.options.getPerspective().isFirstPerson() ? 4 : 5;
	}

	private static void comecar(MinecraftClient mc, ClientPlayerEntity p, Entity alvo) {
		// arma rápida encurta o golpe inteiro, para a velocidade de ataque continuar valendo
		int recarga = Math.max(2, Math.round(p.getAttackCooldownProgressPerTick()));
		dura = Math.min(DURA, recarga);
		bate = Math.min(mc.options.getPerspective().isFirstPerson() ? OLHO : CORPO, dura - 1);
		inicio = p.age;
		ativo = true;
		bateu = false;
		marcado = alvo;
		arma = p.getMainHandStack().getItem();
		p.handSwinging = false;
		p.swingHand(Hand.MAIN_HAND, false); // só o desenho; o servidor avisa os outros sem gastar a recarga
		SwordMastersCliente.pedir("golpe", 0, 0);
		avancar(p, alvo);
	}

	/** Um passo na direção do inimigo; não empurra para dentro dele nem para fora de um barranco. */
	private static void avancar(ClientPlayerEntity p, Entity alvo) {
		if (!p.isOnGround() || p.isSneaking() || p.isTouchingWater() || p.isInLava() || p.getAbilities().flying || p.input.movementForward < 0) return;
		Vec3d d = alvo == null ? Vec3d.fromPolar(0, p.getYaw()) : new Vec3d(alvo.getX() - p.getX(), 0, alvo.getZ() - p.getZ());
		double longe = d.length();
		if (longe < 1e-3) return;
		d = d.multiply(1 / longe);
		double forca = 0.2;
		boolean pesado = GuardaCliente.soltou(p);
		if (p.isSprinting() || pesado) forca = 0.34; // a investida entra mais fundo
		if (alvo != null) forca = MathHelper.clamp((longe - alvo.getWidth() / 2 - 1.3) * 0.42, 0, p.isSprinting() || pesado ? 0.72 : 0.56);
		if (forca < 0.03) return;
		Box b = p.getBoundingBox().offset(d.multiply(forca * 2.2));
		if (p.getWorld().isSpaceEmpty(p, b.offset(0, -1.3, 0).union(b))) return;
		p.addVelocity(d.x * forca, 0, d.z * forca);
	}

	private static void acertar(MinecraftClient mc, ClientPlayerEntity p) {
		Entity e = null, mira = mc.crosshairTarget instanceof EntityHitResult h ? h.getEntity() : null;
		if (Mira.alvo() != null && alcanca(p, Mira.alvo(), 0.4)) e = Mira.alvo();
		else if (mira != null && mira.isAlive()) e = mira;
		else if (marcado != null && alcanca(p, marcado, 0.4) && naFrente(p, marcado, 75)) e = marcado;
		if (e == null) e = procurar(mc, p, 0.4);
		if (e == null) {
			p.resetLastAttackedTicks();
			SwordMastersCliente.pedir("golpe", 1, 0);
			return;
		}
		mc.interactionManager.attackEntity(p, e);
		Postura.acertou(p);
		estilhaca(p, e);
	}

	private static boolean outroLado;

	/** Onde a lâmina pega voa uma rajada de fagulhas no rumo do corte, na cor do elemento dela. */
	private static void estilhaca(ClientPlayerEntity p, Entity e) {
		if (Estado.ficha.efeitos > 1) return;
		var i = p.getMainHandStack().getItem();
		com.swordmasters.Elemento c = i instanceof com.swordmasters.EspadaItem x ? x.tipo : i instanceof com.swordmasters.classe.ArmaItem a ? a.tipo : i instanceof com.swordmasters.classe.ReliquiaItem q ? q.tipo : null;
		boolean forte = GuardaCliente.soltou(p);
		Vec3d d = Vec3d.fromPolar(0, p.getYaw()), l = new Vec3d(-d.z, 0, d.x).multiply(outroLado ? -1 : 1), o = new Vec3d(e.getX(), e.getBodyY(0.6), e.getZ()).subtract(d.multiply(e.getWidth() * 0.45));
		outroLado = !outroLado;
		var r = p.getRandom();
		int n = (forte ? 16 : 9) / (Estado.ficha.efeitos + 1);
		for (int k = 0; k < n; k++) {
			double abre = r.nextDouble(), forca = (forte ? 0.30 : 0.20) * (0.5 + abre);
			Vec3d v = l.multiply(forca).add(d.multiply(0.05 + r.nextDouble() * 0.08)).add(0, (r.nextDouble() - 0.35) * 0.16, 0), q = o.add(l.multiply((abre - 0.5) * 0.5)).add(0, (r.nextDouble() - 0.5) * 0.3, 0);
			boolean dele = c != null && k % 3 == 0;
			p.getWorld().addParticle(dele ? com.swordmasters.Po.de(c, 0.9f) : com.swordmasters.Po.de(k % 3 == 1 ? "faisca" : "brasa", c == null ? 0xFFF4D8 : c.cor, k % 3 == 1 ? 0.7f : 1.1f), q.x, q.y, q.z, v.x, v.y, v.z);
		}
	}

	static boolean alcanca(ClientPlayerEntity p, Entity e, double extra) {
		return e.isAlive() && e.getWorld() == p.getWorld() && p.canInteractWithEntityIn(e.getBoundingBox(), extra);
	}

	private static boolean naFrente(ClientPlayerEntity p, Entity e, float graus) {
		double x = e.getX() - p.getX(), z = e.getZ() - p.getZ();
		if (x * x + z * z < 0.6) return true;
		return Math.abs(MathHelper.wrapDegrees((float) Math.toDegrees(Math.atan2(-x, z)) - p.getYaw())) <= graus;
	}

	/** Quem o golpe pode pegar sozinho: só o que ataca. Bicho, aldeão e jogador, só com a mira em cima. */
	static boolean inimigo(Entity e) {
		if (!(e instanceof LivingEntity l) || !l.isAlive() || l.isSpectator() || l.isInvisible()) return false;
		if (e instanceof Monstro m) return !Monstros.aliado(m.especie.id());
		return e instanceof Monster || e instanceof MobEntity b && b.isAttacking();
	}

	/** O inimigo travado, o que está na mira ou o mais próximo dentro do arco da lâmina. */
	private static Entity procurar(MinecraftClient mc, ClientPlayerEntity p, double extra) {
		if (Mira.alvo() != null && alcanca(p, Mira.alvo(), extra)) return Mira.alvo();
		if (mc.crosshairTarget instanceof EntityHitResult h && h.getEntity().isAlive()) return h.getEntity();
		boolean fura = Pegada.estocada(p.getMainHandStack().getItem());
		float arco = fura ? 28 : mc.options.getPerspective().isFirstPerson() ? 48 : 65;
		Entity melhor = null;
		double nota = 1e9;
		for (Entity e : p.getWorld().getOtherEntities(p, p.getBoundingBox().expand(p.getEntityInteractionRange() + extra + 1), Esgrima::inimigo)) {
			if (!alcanca(p, e, extra) || !naFrente(p, e, arco) || !p.canSee(e)) continue;
			double d = e.squaredDistanceTo(p);
			if (d < nota) {
				nota = d;
				melhor = e;
			}
		}
		return melhor;
	}
}
