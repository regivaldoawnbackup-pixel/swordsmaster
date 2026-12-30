package com.swordmasters.nivel;

import com.swordmasters.Agenda;
import com.swordmasters.SwordMasters;
import com.swordmasters.equipamento.Bonus;
import com.swordmasters.classe.Arsenal;
import com.swordmasters.classe.Companheiros;
import com.swordmasters.classe.Monarcas;
import com.swordmasters.classe.Passivas;
import com.swordmasters.monstro.Monstro;
import com.swordmasters.monstro.Soldado;
import com.swordmasters.rede.Rede;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.packet.s2c.play.SubtitleS2CPacket;
import net.minecraft.network.packet.s2c.play.TitleFadeS2CPacket;
import net.minecraft.network.packet.s2c.play.TitleS2CPacket;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Fichas dos jogadores, XP e os efeitos das habilidades. Só no servidor. */
public final class Niveis {
	private static final AttachmentType<NbtCompound> SALVO = AttachmentRegistry.<NbtCompound>builder()
			.persistent(NbtCompound.CODEC).copyOnDeath().buildAndRegister(SwordMasters.id("ficha"));
	private static final Identifier GOLPE_RAPIDO = SwordMasters.id("velocidade");
	private static final Identifier VIDA_EXTRA = SwordMasters.id("vitalidade");
	private static final int CHEFE = 250;
	private static final int VALE_GOLPE = 200;
	private static final int VALE_LUTA = 6000;
	private static final Map<UUID, Ficha> FICHAS = new HashMap<>();
	/** Monstro -> jogador -> tick do último golpe. */
	private static final Map<UUID, Map<UUID, Long>> LUTARAM = new HashMap<>();
	private static final Map<UUID, Long> CURA = new HashMap<>();
	private static final Map<String, Integer> XP = new HashMap<>();
	private static final List<String> GEMAS = List.of("terra", "vento", "agua", "veneno", "gelo", "fogo");

	static {
		String tabela = """
				chicken 2 cod 2 salmon 2 tropical_fish 2 pufferfish 3 squid 3 glow_squid 3 bat 2 rabbit 3 parrot 3 tadpole 1 frog 3 axolotl 3 turtle 3 bee 4 fox 4
				cow 4 mooshroom 4 pig 4 sheep 4 goat 5 horse 5 donkey 5 mule 5 camel 5 llama 5 trader_llama 5 strider 5 armadillo 3 sniffer 6 ocelot 4 dolphin 5 panda 8 polar_bear 15 wolf 8
				skeleton_horse 8 zombie_horse 8 snow_golem 3 iron_golem 40 slime 6 magma_cube 8 silverfish 6 endermite 8 vex 12
				zombie 15 zombie_villager 15 husk 17 drowned 17 zombified_piglin 18 piglin 15 skeleton 15 stray 17 bogged 17 spider 15 cave_spider 18 creeper 18
				pillager 22 phantom 22 witch 30 vindicator 30 blaze 30 guardian 30 enderman 35 ghast 40 hoglin 38 zoglin 38 wither_skeleton 40 shulker 40 breeze 45
				piglin_brute 60 evoker 60 ravager 90 elder_guardian 300 warden 1000 wither 1200 ender_dragon 1500""";
		String[] t = tabela.trim().split("\\s+");
		for (int i = 0; i < t.length; i += 2) XP.put(t[i], Integer.parseInt(t[i + 1]));
	}

	private Niveis() {}

	/** Carrega a classe cedo, para o registro acontecer na hora certa. */
	public static void registrar() {}

	public static Ficha de(PlayerEntity p) {
		return FICHAS.computeIfAbsent(p.getUuid(), k -> Ficha.ler(p.getAttached(SALVO)));
	}

	public static int hab(PlayerEntity p, Hab h) {
		return de(p).hab(h);
	}

	/** Guarda no jogador e avisa o painel dele. */
	public static void salvar(PlayerEntity p) {
		Ficha f = de(p);
		p.setAttached(SALVO, f.gravar());
		Rede.enviarFicha(p, f);
	}

	public static void esquecer(UUID id) {
		FICHAS.remove(id);
		CURA.remove(id);
	}

	public static void limpar() {
		FICHAS.clear();
		LUTARAM.clear();
		CURA.clear();
	}

	// ---------- XP ----------
	public static void darXp(PlayerEntity p, double base) {
		Ficha f = de(p);
		if (f.nivel >= Ficha.NIVEL_MAX) return;
		f.xp += (int) Math.round(base * (1 + f.rende(Hab.CACADOR) / 100 + f.bonus("xp") / 100) * (f.minutosTurbo() > 0 ? 2 : 1) * Dificuldade.xp(p) * com.swordmasters.Config.de("xp"));
		int antes = f.nivel;
		while (f.nivel < Ficha.NIVEL_MAX && f.xp >= Ficha.custo(f.nivel)) f.xp -= Ficha.custo(f.nivel++);
		if (f.nivel >= Ficha.NIVEL_MAX) f.xp = 0;
		salvar(p);
		if (f.nivel == antes) return;
		comemorar(p, f, antes);
		Monarcas.subiu(p, f, antes);
	}

	/** Dá níveis inteiros. Devolve quantos couberam. */
	public static int darNiveis(PlayerEntity p, int n) {
		Ficha f = de(p);
		int antes = f.nivel;
		f.nivel = Math.min(Ficha.NIVEL_MAX, f.nivel + n);
		if (f.nivel >= Ficha.NIVEL_MAX) f.xp = 0;
		salvar(p);
		if (f.nivel == antes) return 0;
		comemorar(p, f, antes);
		Monarcas.subiu(p, f, antes);
		return f.nivel - antes;
	}

	private static void comemorar(PlayerEntity p, Ficha f, int antes) {
		p.getWorld().playSound(null, p.getX(), p.getY(), p.getZ(), com.swordmasters.Sons.de("nivel"), SoundCategory.PLAYERS, 0.8f, 1);
		if (p.getWorld() instanceof ServerWorld m) m.spawnParticles(ParticleTypes.END_ROD, p.getX(), p.getBodyY(0.5), p.getZ(), 30, 0.5, 0.8, 0.5, 0.05);
		if (!(p instanceof ServerPlayerEntity s) || s.networkHandler == null) return;
		boolean mudou = Ficha.faixa(antes) != Ficha.faixa(f.nivel);
		s.networkHandler.sendPacket(new TitleFadeS2CPacket(5, 45, 10));
		s.networkHandler.sendPacket(new SubtitleS2CPacket(Text.translatable("swordmasters.subiu.sub", Ficha.ganhos(f.nivel) - Ficha.ganhos(antes),
				Text.keybind("key.swordmasters.painel")).formatted(Formatting.YELLOW)));
		s.networkHandler.sendPacket(new TitleS2CPacket(mudou ? f.titulo().copy().formatted(Formatting.GOLD)
				: Text.translatable("swordmasters.subiu", f.nivel).formatted(Formatting.LIGHT_PURPLE)));
	}

	/** Anota quem bateu: vale XP mesmo se o monstro morrer depois por fogo ou queda. */
	public static void anotarGolpe(LivingEntity alvo, DamageSource fonte) {
		if (!(fonte.getAttacker() instanceof PlayerEntity p) || alvo instanceof PlayerEntity) return;
		LUTARAM.computeIfAbsent(alvo.getUuid(), k -> new HashMap<>()).put(p.getUuid(), Agenda.agora());
	}

	public static void aoMorrer(LivingEntity morto, DamageSource fonte) {
		if (!(morto.getWorld() instanceof ServerWorld m)) return;
		Map<UUID, Long> luta = LUTARAM.remove(morto.getUuid());
		Identifier id = Registries.ENTITY_TYPE.getId(morto.getType());
		int xp = id.getNamespace().equals("minecraft") ? XP.getOrDefault(id.getPath(), 0) : morto instanceof Monstro x ? x.especie.xpHabilidade() : 0;
		// o soldado matando sozinho não dá XP, mas ergue outros
		if (luta == null && fonte.getAttacker() instanceof Soldado s && s.dono != null) Passivas.aoDerrotar(s.dono, morto);
		if (morto instanceof Monstro x && x.semSaque) xp = 0;
		xp *= com.swordmasters.mundo.LuaDeSangue.xp(m) * com.swordmasters.monstro.Elite.xp(morto);
		if (luta == null || xp == 0) return;
		boolean sombra = morto instanceof Monstro s && s.sombra();
		if (sombra) xp = Math.max(1, xp * 2 / 5);
		boolean chefe = Bonus.chefe(morto) || xp >= CHEFE && !(morto instanceof Monstro x && x.elite() > 0);
		PlayerEntity ultimo = null;
		long quando = -1;
		for (var e : luta.entrySet()) {
			if (Agenda.agora() - e.getValue() > (chefe ? VALE_LUTA : VALE_GOLPE)) continue;
			PlayerEntity p = m.getServer().getPlayerManager().getPlayer(e.getKey());
			if (p == null && fonte.getAttacker() instanceof PlayerEntity a && a.getUuid().equals(e.getKey())) p = a;
			if (p == null) continue;
			if (chefe) {
				darXp(p, xp);
				Companheiros.ganharJunto(p, xp);
				if (!sombra) {
					Missoes.anotar(p, id.getPath());
					com.swordmasters.vila.Pedidos.derrotou(p, morto);
					Monarcas.derrotou(p, id.getPath());
					if (morto instanceof Monstro x) Bestiario.derrotou(p, x);
				}
			}
			if (e.getValue() > quando) {
				quando = e.getValue();
				ultimo = p;
			}
		}
		if (ultimo == null) return;
		if (!chefe) {
			darXp(ultimo, xp);
			Companheiros.ganharJunto(ultimo, xp);
		}
		if (!chefe && morto instanceof Monstro x) {
			Bestiario.derrotou(ultimo, x);
			Missoes.anotar(ultimo, id.getPath());
			if (x.elite() > 0) Missoes.anotar(ultimo, x.elite() > 1 ? "campeao" : "elite");
		}
		com.swordmasters.mundo.LuaDeSangue.aoMorrer(morto, fonte, ultimo);
		com.swordmasters.vila.OficioBlock.derrotou(ultimo, morto);
		if (!chefe) com.swordmasters.vila.Pedidos.derrotou(ultimo, morto);
		Bonus.aoDerrotar(ultimo, morto);
		Passivas.aoDerrotar(ultimo, morto);
		com.swordmasters.classe.Maestria.aprender(ultimo, chefe ? 60 : morto instanceof Monstro ? 3 : 1);
		for (float sorte = Hab.gema(hab(ultimo, Hab.CACADOR)) / 100; sorte > 0; sorte--) if (ultimo.getRandom().nextFloat() < sorte)
			morto.dropStack(new ItemStack(Registries.ITEM.get(SwordMasters.id("gema_" + GEMAS.get(ultimo.getRandom().nextInt(GEMAS.size()))))));
	}

	// ---------- Efeitos em combate ----------
	/** Força, Execução e Golpe Crítico. */
	public static float danoCausado(LivingEntity alvo, DamageSource fonte, float dano) {
		if (fonte.getAttacker() instanceof Soldado s) return Monarcas.danoDoSoldado(s) / (s.dono != null && alvo instanceof Monstro c && c.especie.chefe() ? (float) Dificuldade.couraca(s.dono, c) : 1);
		if (!(fonte.getAttacker() instanceof PlayerEntity p) || p == alvo || !(alvo.getWorld() instanceof ServerWorld m)) return dano;
		Ficha f = de(p);
		if (com.swordmasters.classe.Alvos.emHabilidade()) com.swordmasters.Numeros.tipo = com.swordmasters.Numeros.HABILIDADE;
		dano = Arsenal.flecha(p, fonte.getSource(), alvo, dano);
		dano = (com.swordmasters.classe.Arqueira.seco ? dano : Passivas.danoCausado(p, alvo, fonte, Bonus.danoCausado(p, alvo, dano))) * f.poder(com.swordmasters.classe.Alvos.emHabilidade());
		dano *= com.swordmasters.classe.Passivas.atributos(p, f, alvo);
		if (alvo.getHealth() < alvo.getMaxHealth() * 0.3f) dano *= 1 + f.rende(Hab.EXECUCAO) / 100;
		dano *= com.swordmasters.classe.Maestria.dano(p) * Bestiario.dano(f, alvo);
		if (p.getRandom().nextFloat() * 100 < f.rende(Hab.CRITICO) || com.swordmasters.classe.Maestria.afiou(p)) {
			dano *= Hab.forcaCritico(f.hab(Hab.CRITICO), com.swordmasters.classe.Caminhos.foco(f, Hab.CRITICO));
			com.swordmasters.Numeros.tipo = com.swordmasters.Numeros.CRITICO;
			m.spawnParticles(ParticleTypes.CRIT, alvo.getX(), alvo.getBodyY(0.6), alvo.getZ(), 14, 0.3, 0.3, 0.3, 0.4);
			m.playSound(null, alvo.getX(), alvo.getY(), alvo.getZ(), SoundEvents.ENTITY_PLAYER_ATTACK_CRIT, SoundCategory.PLAYERS, 1, 1.3f);
		}
		com.swordmasters.classe.Talentos.acertou(p, alvo, fonte, dano);
		dano = com.swordmasters.Carga.aplicar(p, alvo, com.swordmasters.Rolamento.contraAtaque(p, alvo, dano));
		if (alvo instanceof PlayerEntity q) return com.swordmasters.vila.Clas.limitar(q, p, dano);
		return dano / Dificuldade.vida(p, alvo);
	}

	public static void roubarVida(PlayerEntity p) {
		int n = hab(p, Hab.ROUBO);
		if (n == 0 || Agenda.agora() - CURA.getOrDefault(p.getUuid(), -99L) < 8) return;
		CURA.put(p.getUuid(), Agenda.agora());
		p.heal(de(p).rende(Hab.ROUBO));
	}

	/** Corações extras e velocidade. */
	public static void aplicarCorpo(PlayerEntity p) {
		Ficha f = de(p);
		int v = Math.round(f.rende(Hab.VIDA) / 2) + f.frutoVida + (int) f.bonus("vida");
		var vida = p.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH);
		if (vida != null) {
			var tem = vida.getModifier(VIDA_EXTRA);
			if (v == 0 && tem != null) vida.removeModifier(VIDA_EXTRA);
			else if (v > 0 && (tem == null || tem.value() != v * 4))
				vida.overwritePersistentModifier(new EntityAttributeModifier(VIDA_EXTRA, v * 4, EntityAttributeModifier.Operation.ADD_VALUE));
			if (p.getHealth() > p.getMaxHealth()) p.setHealth(p.getMaxHealth());
		}
		var golpe = p.getAttributeInstance(EntityAttributes.GENERIC_ATTACK_SPEED);
		double rapido = f.rende(Hab.VELOCIDADE) / 100;
		if (golpe != null) {
			var tem = golpe.getModifier(GOLPE_RAPIDO);
			if (rapido == 0 && tem != null) golpe.removeModifier(GOLPE_RAPIDO);
			else if (rapido > 0 && (tem == null || tem.value() != rapido))
				golpe.overwritePersistentModifier(new EntityAttributeModifier(GOLPE_RAPIDO, rapido, EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE));
		}
		int a = f.hab(Hab.AGIL);
		if (a >= 3) p.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 120, a >= 5 ? 1 : 0, true, false, true));
	}

	public static void passar(MinecraftServer servidor, long tick) {
		if (tick % 40 == 0) servidor.getPlayerManager().getPlayerList().forEach(p -> {
			if (!p.isAlive()) return;
			aplicarCorpo(p);
			com.swordmasters.classe.Porte.conferirTraje(p);
		});
		if (tick % 200 == 0) LUTARAM.values().removeIf(l -> l.values().stream().allMatch(t -> tick - t > VALE_LUTA));
	}
}
