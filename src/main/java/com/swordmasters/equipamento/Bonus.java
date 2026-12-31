package com.swordmasters.equipamento;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.swordmasters.Agenda;
import com.swordmasters.Barra;
import com.swordmasters.Dados;
import com.swordmasters.Mana;
import com.swordmasters.SwordMasters;
import com.swordmasters.classe.Classes;
import com.swordmasters.classe.Magia;
import com.swordmasters.nivel.Ficha;
import com.swordmasters.nivel.Niveis;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.boss.WitherEntity;
import net.minecraft.entity.boss.dragon.EnderDragonEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageTypes;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.WardenEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.registry.tag.EntityTypeTags;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** Soma o que artefatos e armaduras dão, com os limites do addon, e aplica em combate. */
public final class Bonus {
	public record Artefato(String id, float chance, List<String> mobs, Map<String, Float> b, String classe) {}

	private static final Map<String, Float> LIMITE = Map.ofEntries(Map.entry("dano", 90f), Map.entry("defesa", 60f), Map.entry("critico", 50f), Map.entry("desvio", 30f),
			Map.entry("projetil", 75f), Map.entry("explosao", 80f), Map.entry("queda", 100f), Map.entry("espinhos", 60f), Map.entry("recarga", 40f), Map.entry("custo", 40f), Map.entry("magia", 60f));
	public static final Map<String, Artefato> ARTEFATOS = new java.util.LinkedHashMap<>();
	private static final Map<String, List<Map<String, Float>>> NIVEIS = new HashMap<>();
	private static final Map<String, Map<String, Float>> TRAJES = new HashMap<>();
	private static final Map<String, List<String>> FUSOES = new HashMap<>();
	private static final Map<UUID, String> VESTIDO = new HashMap<>();
	private static final Map<UUID, Long> RENASCE = new HashMap<>();
	private static boolean devolvendo;

	private Bonus() {}

	public static void carregar() {
		JsonObject d = Dados.json("bonus.json");
		for (String g : new String[]{"pecas", "conjuntos"})
			for (var e : d.getAsJsonObject(g).entrySet()) {
				List<Map<String, Float>> l = new ArrayList<>();
				for (JsonElement x : e.getValue().getAsJsonArray()) l.add(Dados.numeros(x.getAsJsonObject()));
				NIVEIS.put(e.getKey(), l);
			}
		for (var e : d.getAsJsonObject("trajes").entrySet()) for (String q : new String[]{"p", "c"}) TRAJES.put(e.getKey() + q, Dados.numeros(e.getValue().getAsJsonObject().getAsJsonObject(q)));
		for (var e : d.getAsJsonObject("fusoes").entrySet()) {
			JsonArray a = e.getValue().getAsJsonArray();
			FUSOES.put(e.getKey(), List.of(a.get(0).getAsString(), a.get(1).getAsString()));
		}
		for (var e : d.getAsJsonObject("artefatos").entrySet()) {
			JsonObject o = e.getValue().getAsJsonObject();
			List<String> mobs = new ArrayList<>();
			o.getAsJsonArray("mobs").forEach(m -> mobs.add(m.getAsString()));
			ARTEFATOS.put(e.getKey(), new Artefato(e.getKey(), o.get("chance").getAsFloat(), mobs, Dados.numeros(o.getAsJsonObject("b")), o.get("classe").getAsString()));
		}
	}

	/** Com que elemento esta fusão (ou núcleo) junta o tipo dado; vazio se não serve. */
	public static String parDaFusao(ItemStack s, String tipo) {
		String n = Registries.ITEM.getId(s.getItem()).getPath();
		if (!n.startsWith("fusao_") && !n.startsWith("nucleo_")) return "";
		List<String> f = FUSOES.get(n.substring(n.indexOf('_') + 1));
		if (f == null || !f.contains(tipo)) return "";
		return f.get(0).equals(tipo) ? f.get(1) : f.get(0);
	}

	private static void juntar(Map<String, Float> soma, Map<String, Float> b, float vezes) {
		b.forEach((k, v) -> soma.merge(k, k.equals("vida") || k.equals("veloz") ? v : v * vezes, Float::sum));
	}

	/** Refaz a conta do que o jogador carrega e veste. */
	public static void contar(PlayerEntity p) {
		Ficha f = Niveis.de(p);
		Map<String, Float> soma = new HashMap<>(Classes.crescimento(f));
		juntar(soma, Magia.bonus(p, f), 1);
		juntar(soma, com.swordmasters.classe.Talentos.bonus(f), 1);
		juntar(soma, com.swordmasters.classe.Companheiros.bonus(p), 1);
		juntar(soma, com.swordmasters.mundo.Fortaleza.bonus(p), 1);
		var prato = com.swordmasters.mundo.PratoItem.de(p);
		if (prato != null) juntar(soma, prato.bonus, 1);
		Encantos.contar(p, soma);
		com.swordmasters.raridade.Infusao.contar(p, soma);
		Set<String> tem = new HashSet<>();
		ArtefatosInventory bolsa = ArtefatosInventory.de(p);
		// a aba vem primeiro; ao todo valem no máximo 15 de uma vez
		for (int i = 0; i < p.getInventory().size() + bolsa.size() && tem.size() < ArtefatosInventory.TAMANHO; i++) {
			ItemStack s = i < bolsa.size() ? bolsa.getStack(i) : p.getInventory().getStack(i - bolsa.size());
			if (s.isEmpty()) continue;
			var id = Registries.ITEM.getId(s.getItem());
			if (!id.getNamespace().equals(SwordMasters.MOD_ID) || !id.getPath().startsWith("art_")) continue;
			Artefato a = ARTEFATOS.get(id.getPath().substring(4));
			if (a != null && tem.add(a.id)) juntar(soma, a.b, a.classe.isEmpty() || !Classes.tem(f, a.classe) ? 1 : 2); // repetido não soma; o da classe certa vale o dobro
		}
		List<ArmaduraItem> pecas = new ArrayList<>(), trajes = new ArrayList<>();
		List<String> pares = new ArrayList<>();
		float cresce = 1 + f.nivel / 100f;
		for (ItemStack s : p.getArmorItems()) {
			if (!(s.getItem() instanceof ArmaduraItem a)) continue;
			if (a.traje) {
				trajes.add(a);
				juntar(soma, TRAJES.get(a.grupo + "p"), Classes.tem(f, a.grupo) ? cresce : cresce / 2);
				continue;
			}
			pecas.add(a);
			pares.add(ArmaduraItem.par(s));
			juntar(soma, NIVEIS.get(a.grupo + "_p").get(a.nivel - 1), 1);
			if (!ArmaduraItem.par(s).isEmpty()) juntar(soma, NIVEIS.get(ArmaduraItem.par(s) + "_mp").get(a.nivel - 1), 1);
		}
		String marca = "";
		Text nome = null;
		if (pecas.size() == 4 && pecas.stream().allMatch(a -> a.grupo.equals(pecas.get(0).grupo))) {
			int n = pecas.stream().mapToInt(a -> a.nivel).min().orElse(1); // vale a peça de menor nível
			String g = pecas.get(0).grupo, par = pares.get(0);
			juntar(soma, NIVEIS.get(g + "_c").get(n - 1), 1);
			marca = g + n;
			if (n >= 3 && !par.isEmpty() && pares.stream().allMatch(par::equals)) {
				juntar(soma, NIVEIS.get(par + "_mc").get(n - 1), 1);
				marca += par;
			}
			nome = Text.translatable("swordmasters.armadura." + g);
			f.conjunto = n;
		} else f.conjunto = 0;
		if (trajes.size() == 4 && trajes.stream().allMatch(a -> a.grupo.equals(trajes.get(0).grupo))) {
			juntar(soma, TRAJES.get(trajes.get(0).grupo + "c"), Classes.tem(f, trajes.get(0).grupo) ? cresce : cresce / 2);
			if (Classes.tem(f, trajes.get(0).grupo)) f.fez.add("traje");
			marca = "traje_" + trajes.get(0).grupo;
			nome = Text.translatable("swordmasters.traje." + trajes.get(0).grupo);
		}
		if (!marca.equals(VESTIDO.getOrDefault(p.getUuid(), ""))) {
			VESTIDO.put(p.getUuid(), marca);
			if (nome != null) {
				Barra.avisar(p, Text.translatable("swordmasters.aviso.conjunto", nome));
				som(p, com.swordmasters.Sons.no(SoundEvents.ITEM_ARMOR_EQUIP_NETHERITE.value()), 1.1f);
			}
		}
		LIMITE.forEach((k, m) -> soma.computeIfPresent(k, (x, v) -> Math.min(v, m)));
		if (soma.equals(f.bonus) && tem.equals(f.artefatos)) return;
		f.bonus = soma;
		f.artefatos = tem;
		Niveis.aplicarCorpo(p);
		Niveis.salvar(p);
	}

	private static float b(PlayerEntity p, String k) {
		return Niveis.de(p).bonus(k);
	}

	private static void efeito(LivingEntity e, RegistryEntry<StatusEffect> id, float seg, int n) {
		e.addStatusEffect(new StatusEffectInstance(id, Math.round(seg * 20), n, true, false, true));
	}

	/** Uma vez por segundo. */
	public static void cuidar(PlayerEntity p) {
		contar(p);
		Ficha f = Niveis.de(p);
		if (f.bonus("visao") > 0) efeito(p, StatusEffects.NIGHT_VISION, 15, 0);
		if (f.bonus("folego") > 0) efeito(p, StatusEffects.WATER_BREATHING, 4, 0);
		if (f.bonus("veloz") > 0) efeito(p, StatusEffects.SPEED, 4, 0);
		if (f.bonus("pulo") > 0) efeito(p, StatusEffects.JUMP_BOOST, 4, 0);
		if (f.bonus("semveneno") > 0) p.removeStatusEffect(StatusEffects.POISON);
		if (f.bonus("semwither") > 0) p.removeStatusEffect(StatusEffects.WITHER);
		if (f.bonus("regen") > 0) p.heal(f.bonus("regen"));
	}

	public static boolean chefe(LivingEntity e) {
		return e instanceof WitherEntity || e instanceof EnderDragonEntity || e instanceof WardenEntity || e instanceof com.swordmasters.monstro.Monstro m && m.especie.chefe();
	}

	public static float danoCausado(PlayerEntity p, LivingEntity alvo, float dano) {
		dano = com.swordmasters.mundo.Pacto.danoCausado(p, alvo, dano);
		float mais = b(p, "dano");
		long hora = p.getWorld().getTimeOfDay() % 24000;
		if (hora > 13000 && hora < 23000) mais += b(p, "danoNoite");
		if (alvo.getType().isIn(EntityTypeTags.UNDEAD)) mais += b(p, "danoMorto");
		if (chefe(alvo)) mais += b(p, "danoChefe") + 6 * Encantos.nivel(p.getMainHandStack(), "cacador_chefes");
		dano *= 1 + mais / 100;
		if (p.getRandom().nextFloat() * 100 >= b(p, "critico")) return dano;
		com.swordmasters.Numeros.tipo = com.swordmasters.Numeros.CRITICO;
		return dano * 2;
	}

	/** Devolve false para cancelar o dano. */
	public static boolean podeFerir(PlayerEntity p, DamageSource fonte) {
		if (fonte.isIn(DamageTypeTags.IS_FIRE) && b(p, "semfogo") > 0) return false;
		if (fonte.isOf(DamageTypes.WITHER) && b(p, "semwither") > 0) return false;
		if (fonte.getAttacker() != null && !fonte.isIn(DamageTypeTags.BYPASSES_INVULNERABILITY) && p.getRandom().nextFloat() * 100 < b(p, "desvio")) {
			Barra.avisar(p, Text.translatable("swordmasters.aviso.esquiva"));
			return false;
		}
		return true;
	}

	public static float danoRecebido(PlayerEntity p, DamageSource fonte, float dano) {
		float antes = dano;
		dano = com.swordmasters.mundo.Pacto.danoRecebido(p, dano);
		if (fonte.isIn(DamageTypeTags.IS_FALL)) dano *= 1 - b(p, "queda") / 100;
		if (fonte.isIn(DamageTypeTags.IS_EXPLOSION)) dano *= 1 - b(p, "explosao") / 100;
		if (fonte.isIn(DamageTypeTags.IS_PROJECTILE)) dano *= 1 - b(p, "projetil") / 100;
		dano *= 1 - b(p, "defesa") / 100;
		if (fonte.getAttacker() instanceof LivingEntity a && chefe(a)) dano *= 1 - b(p, "defesaChefe") / 100;
		float espinhos = b(p, "espinhos") + Niveis.de(p).rende(com.swordmasters.nivel.Hab.ESPINHOS);
		if (espinhos > 0 && !devolvendo && fonte.getAttacker() instanceof LivingEntity a && a != p) {
			float volta = Math.max(1, Math.round(antes * espinhos / 100));
			Agenda.depois(1, () -> {
				if (!a.isAlive() || !p.isAlive()) return;
				devolvendo = true;
				a.damage(p.getDamageSources().thorns(p), volta);
				devolvendo = false;
			});
		}
		return dano;
	}

	/** Renascimento da Pena da Fênix; false impede a morte. */
	public static boolean podeMorrer(PlayerEntity p, DamageSource fonte) {
		if (b(p, "renascer") <= 0 || fonte.isIn(DamageTypeTags.BYPASSES_INVULNERABILITY) || RENASCE.getOrDefault(p.getUuid(), 0L) > Agenda.agora()) return true;
		RENASCE.put(p.getUuid(), Agenda.agora() + 6000);
		p.setHealth(p.getMaxHealth() / 2);
		efeito(p, StatusEffects.RESISTANCE, 3, 2);
		efeito(p, StatusEffects.FIRE_RESISTANCE, 8, 0);
		som(p, com.swordmasters.Sons.no(SoundEvents.ITEM_TOTEM_USE), 1.3f);
		Barra.avisar(p, Text.translatable("swordmasters.aviso.fenix"));
		return false;
	}

	public static void aoAcertar(PlayerEntity p, LivingEntity e) {
		Ficha f = Niveis.de(p);
		if (f.bonus.isEmpty()) return;
		if (f.bonus("fogo") > 0) e.setOnFireForTicks((int) (f.bonus("fogo") * 20));
		if (f.bonus("lento") > 0) efeito(e, StatusEffects.SLOWNESS, f.bonus("lento"), 1);
		if (f.bonus("veneno") > 0) efeito(e, StatusEffects.POISON, f.bonus("veneno"), 1);
		if (f.bonus("wither") > 0) efeito(e, StatusEffects.WITHER, f.bonus("wither"), 1);
		if (f.bonus("fraco") > 0) efeito(e, StatusEffects.WEAKNESS, f.bonus("fraco"), 0);
		if (f.bonus("roubo") > 0) p.heal(f.bonus("roubo"));
	}

	/** Nível de Pilhagem da arma na mão, até V. */
	public static int pilhagem(PlayerEntity p) {
		for (var e : p.getMainHandStack().getEnchantments().getEnchantmentEntries()) if (e.getKey().matchesKey(net.minecraft.enchantment.Enchantments.LOOTING)) return e.getIntValue();
		return 0;
	}

	/** Bônus por derrotar e a chance de cair um artefato. */
	public static void aoDerrotar(PlayerEntity p, LivingEntity morto) {
		if (b(p, "matarCura") > 0) p.heal(b(p, "matarCura"));
		if (b(p, "matarMana") > 0) Mana.somar(p, b(p, "matarMana"));
		String id = Registries.ENTITY_TYPE.getId(morto.getType()).toString();
		int saque = pilhagem(p);
		for (Artefato a : ARTEFATOS.values()) {
			if (!a.mobs.contains(id) || p.getRandom().nextFloat() * 100 >= a.chance * (1 + 0.25f * saque) * com.swordmasters.Config.de("artefatos")) continue;
			ItemStack s = new ItemStack(Registries.ITEM.get(SwordMasters.id("art_" + a.id)));
			p.sendMessage(Text.translatable("swordmasters.aviso.artefato", s.getName().copy().formatted(Formatting.WHITE), Text.translatable("swordmasters.art." + a.id)).formatted(Formatting.LIGHT_PURPLE), false);
			morto.dropStack(s, 0.6f);
			som(p, com.swordmasters.Sons.no(SoundEvents.ENTITY_PLAYER_LEVELUP), 1.5f);
		}
	}

	private static void som(PlayerEntity p, net.minecraft.sound.SoundEvent s, float tom) {
		if (p.getWorld() instanceof ServerWorld m) m.playSound(null, p.getX(), p.getY(), p.getZ(), s, SoundCategory.PLAYERS, 0.8f, tom);
	}

	public static void esquecer(UUID id) {
		VESTIDO.remove(id);
		RENASCE.remove(id);
	}
}
