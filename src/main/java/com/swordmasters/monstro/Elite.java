package com.swordmasters.monstro;

import com.swordmasters.Agenda;
import com.swordmasters.Config;
import com.swordmasters.Elemento;
import com.swordmasters.Po;
import com.swordmasters.SwordMasters;
import com.swordmasters.Util;
import com.swordmasters.mundo.Baus;
import com.swordmasters.nivel.Niveis;
import com.swordmasters.rede.Golpes;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.random.Random;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Monstros comuns que nascem com nome próprio, de um a três poderes sorteados e um saque melhor. */
public final class Elite {
	public enum Dom {
		VELOZ(0x8FF0E0), BLINDADO(0xB8C4D8), VAMPIRO(0xE03050), FLAMEJANTE(0xFF8A2A), GELIDO(0x9FE4FF), TOXICO(0x7ED83A), GIGANTE(0xD8A060), ESPINHOSO(0xB07CFF), EXPLOSIVO(0xFFC030), REGENERANTE(0x60F090), DIVIDIDO(0xF07CD0);

		public final int cor;

		Dom(int cor) {
			this.cor = cor;
		}

		public String id() {
			return name().toLowerCase(java.util.Locale.ROOT);
		}
	}

	private static final float CHANCE = 0.06f;
	private static final int NIVEL = 10;
	/** Por grau: normal, Elite, Campeão e Lenda. */
	private static final float[] VIDA = {1, 2, 3.4f, 5.5f}, DANO = {1, 1.15f, 1.3f, 1.45f}, SAQUE = {1, 1.5f, 2.5f, 4}, PECA = {0, 0.35f, 0.7f, 1};
	private static final int[] XP = {1, 3, 6, 12}, COR = {0xFFFFFF, 0x6FD8FF, 0xD48CFF, 0xFFB92E};

	private Elite() {}

	public static int xp(LivingEntity e) {
		return e instanceof Monstro m ? XP[m.elite()] : 1;
	}

	public static float saque(Monstro m) {
		return SAQUE[m.elite()];
	}

	/** Só perto de quem já passou do começo, e mais na Lua de Sangue. */
	static void sortear(Monstro e, ServerWorld m) {
		float sorte = CHANCE * Config.de("elites") * (com.swordmasters.mundo.LuaDeSangue.ativa(m) ? 2 : 1);
		if (sorte <= 0 || m.random.nextFloat() >= sorte) return;
		PlayerEntity p = m.getClosestPlayer(e.getX(), e.getY(), e.getZ(), 128, q -> q.isAlive() && !q.isSpectator());
		int n = p == null ? 0 : Niveis.de(p).nivel;
		if (n < NIVEL || Niveis.de(p).dif == 0) return;
		float r = m.random.nextFloat();
		tornar(e, n >= 50 && r < 0.05f ? 3 : n >= 25 && r < 0.25f ? 2 : 1, m.random);
	}

	public static void tornar(Monstro e, int grau, Random r) {
		List<Dom> l = new ArrayList<>(List.of(Dom.values()));
		for (int i = l.size() - 1; i > 0; i--) Collections.swap(l, i, r.nextInt(i + 1));
		tornar(e, grau, l.subList(0, grau));
	}

	public static void tornar(Monstro e, int grau, List<Dom> dons) {
		e.vestirElite(grau, dons);
		boolean gigante = dons.contains(Dom.GIGANTE);
		mais(e, EntityAttributes.GENERIC_MAX_HEALTH, "elite_vida", VIDA[grau] * (gigante ? 1.4f : 1) - 1);
		mais(e, EntityAttributes.GENERIC_ATTACK_DAMAGE, "elite_dano", DANO[grau] * (gigante ? 1.15f : 1) - 1);
		mais(e, EntityAttributes.GENERIC_MOVEMENT_SPEED, "elite_passo", dons.contains(Dom.VELOZ) ? 0.35 : 0);
		mais(e, EntityAttributes.GENERIC_SCALE, "elite_tamanho", (gigante ? 0.4 : 0) + 0.06 * grau);
		e.setHealth(e.getMaxHealth());
	}

	private static void mais(Monstro e, RegistryEntry<EntityAttribute> qual, String nome, double v) {
		var a = e.getAttributeInstance(qual);
		if (a == null) return;
		var id = SwordMasters.id(nome);
		a.removeModifier(id);
		if (v > 0) a.addPersistentModifier(new EntityAttributeModifier(id, v, EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE));
	}

	/** "★ Lobo de Gelo Veloz e Vampiro", na cor do grau. */
	static MutableText nome(Monstro e, int grau, List<Dom> dons) {
		MutableText t = Text.literal("★".repeat(grau) + " ").append(e.getType().getName());
		MutableText d = Text.empty();
		for (int i = 0; i < dons.size(); i++) d.append(i == 0 ? "" : ", ").append(Text.translatable("swordmasters.dom." + dons.get(i).id()));
		return t.append(" (").append(d).append(")").withColor(COR[grau]);
	}

	/** De tempo em tempo: a aura na cor de cada dom e a cura do Regenerante. */
	static void passar(Monstro e, ServerWorld m, List<Dom> dons) {
		if (e.age % 8 == 0) {
			Dom d = dons.get(e.age / 8 % dons.size());
			m.spawnParticles(Po.de(e.elite() > 2 ? "runa" : "faisca", d.cor, 0.9f), e.getX(), e.getBodyY(0.5), e.getZ(), 1 + e.elite(), e.getWidth() * 0.4, e.getHeight() * 0.3, e.getWidth() * 0.4, 0.01);
		}
		if (e.age % 20 == 0 && dons.contains(Dom.REGENERANTE) && e.hurtTime == 0 && e.getHealth() < e.getMaxHealth()) e.heal(e.getMaxHealth() * 0.02f);
	}

	static float recebe(List<Dom> dons) {
		return dons.contains(Dom.BLINDADO) ? 0.6f : 1;
	}

	/** Depois que ele acerta alguém. */
	static void acertou(Monstro e, LivingEntity a, List<Dom> dons) {
		if (!(e.getWorld() instanceof ServerWorld m)) return;
		if (dons.contains(Dom.FLAMEJANTE)) Util.incendiar(m, a, 4);
		if (dons.contains(Dom.GELIDO)) Util.congelar(m, a, 3, 1);
		if (dons.contains(Dom.TOXICO)) Util.efeito(a, StatusEffects.POISON, 5, 1);
		if (dons.contains(Dom.VAMPIRO)) {
			e.heal(e.getMaxHealth() * 0.05f);
			m.spawnParticles(Po.de("faisca", Dom.VAMPIRO.cor, 1), a.getX(), a.getBodyY(0.5), a.getZ(), 10, 0.2, 0.3, 0.2, 0.05);
		}
	}

	/** Quem bate de perto no Espinhoso leva um pouco de volta. */
	static void apanhou(Monstro e, net.minecraft.entity.damage.DamageSource fonte, float levou, List<Dom> dons) {
		if (levou <= 0 || !dons.contains(Dom.ESPINHOSO) || !fonte.isDirect() || !(fonte.getAttacker() instanceof PlayerEntity p) || p.distanceTo(e) > 6 || fonte.isOf(net.minecraft.entity.damage.DamageTypes.THORNS)) return;
		p.damage(e.getDamageSources().thorns(e), Math.min(levou * 0.12f, p.getMaxHealth() * 0.06f));
	}

	static void morreu(Monstro e, ServerWorld m, PlayerEntity p, List<Dom> dons) {
		Vec3d q = e.getPos();
		Util.anel(m, COR[e.elite()], q, 3 + e.elite());
		m.spawnParticles(Po.de("runa", COR[e.elite()], 1.3f), q.x, e.getBodyY(0.5), q.z, 12 * e.elite(), 0.4, 0.5, 0.4, 0.1);
		if (dons.contains(Dom.EXPLOSIVO)) {
			float d = e.especie.dano() * DANO[e.elite()];
			Golpes.zona(m, "pilar", Elemento.FOGO, q, 3.5, 28, q);
			Agenda.depois(28, () -> {
				Util.explosao(m, q.add(0, 0.6, 0));
				for (PlayerEntity a : m.getEntitiesByClass(PlayerEntity.class, new net.minecraft.util.math.Box(q, q).expand(3.5, 2.5, 3.5), a -> a.isAlive() && a.getPos().distanceTo(q) < 3.8)) a.damage(m.getDamageSources().explosion(null, null), d);
			});
		}
		if (dons.contains(Dom.DIVIDIDO)) for (int i = -1; i < 2; i += 2) {
			Monstro f = Monstros.TIPOS.get(e.especie.id()).create(m);
			if (f == null) continue;
			f.refreshPositionAndAngles(q.x + i * 0.6, q.y, q.z, e.getYaw(), 0);
			mais(f, EntityAttributes.GENERIC_SCALE, "elite_tamanho", 0);
			var t = f.getAttributeInstance(EntityAttributes.GENERIC_SCALE);
			if (t != null) t.setBaseValue(0.6);
			f.setHealth(f.getMaxHealth() * 0.4f);
			f.semSaque = true;
			m.spawnEntity(f);
			if (p != null) f.setTarget(p);
		}
		if (p == null) return;
		String tema = m.getRegistryKey() == net.minecraft.world.World.NETHER ? "nether" : m.getRegistryKey() == net.minecraft.world.World.END ? "fim" : m.getRegistryKey() == com.swordmasters.mundo.Reino.MUNDO ? "reino" : "mundo";
		for (ItemStack s : Baus.premio(m, Math.min(5, e.elite() + 1 + (Niveis.de(p).nivel >= 100 ? 1 : 0)), tema, PECA[e.elite()])) e.dropStack(s, 0.4f);
	}
}
