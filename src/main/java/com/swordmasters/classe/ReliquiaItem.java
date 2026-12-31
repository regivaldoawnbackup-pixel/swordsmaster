package com.swordmasters.classe;

import com.swordmasters.Agenda;
import com.swordmasters.Combate;
import com.swordmasters.Elemento;
import com.swordmasters.EspadaItem;
import com.swordmasters.Mana;
import com.swordmasters.SwordMasters;
import com.swordmasters.nivel.Niveis;
import com.swordmasters.rede.Simbolos;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.UnbreakableComponent;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.SwordItem;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.recipe.Ingredient;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.Rarity;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;

import static com.swordmasters.Util.*;
import static com.swordmasters.classe.Alvos.*;

/** As armas dos chefes da 2.1 e do Forjador: o golpe tem efeito próprio e o botão direito solta o ataque do dono dela. */
public class ReliquiaItem extends SwordItem {
	public static final List<ReliquiaItem> ITENS = new ArrayList<>();
	private static final java.util.Map<java.util.UUID, Integer> GOLPES = new java.util.HashMap<>(), JURAS = new java.util.HashMap<>();
	private static final int MANA = 40;
	public static final double ESPERA = 12;
	/** O machado que volta sozinho para a mão. */
	public static final String LUA = "lua_errante";
	private static final int[] FORCA_LUA = {45, 75, 120, 190, 300, 470, 780}, ATRAVESSA = {1, 2, 3, 5, 8, 99, 99};
	private static final int[] COR_LUA = {0xC8CCD4, 0x5BE06A, 0x4F8CFF, 0xB45CFF, 0xFFB92E, 0xFF2844, 0xFFF2B8};
	private final String nome;
	/** O nome sem a fase: as sete luas lutam do mesmo jeito. */
	public final String jeito;
	/** De 1 (Comum) a 7 (Divina); 0 nas outras armas. */
	public final int fase;
	public final Elemento tipo;
	private final int dano;

	private ReliquiaItem(String nome, Elemento tipo, int dano, float velocidade, EspadaItem.Material m) {
		super(m, new Item.Settings().rarity(Rarity.EPIC).fireproof().component(DataComponentTypes.UNBREAKABLE, new UnbreakableComponent(false))
				.attributeModifiers(SwordItem.createAttributeModifiers(m, 0, velocidade)));
		this.nome = nome;
		fase = !nome.startsWith(LUA) ? 0 : nome.equals(LUA) ? 7 : nome.charAt(nome.length() - 1) - '0';
		jeito = fase > 0 ? LUA : nome;
		this.tipo = tipo;
		this.dano = dano;
	}

	public static void registrar() {
		por("presa_hidra", Elemento.VENENO, 136, -1.7f);
		por("punho_tita", Elemento.TERRA, 370, -3.1f);
		por("lamina_brasas", Elemento.FOGO, 312, -2.6f);
		por("foice_estelar", Elemento.ASTRAL, 332, -2.7f);
		por("lamina_primordial", Elemento.SUPREMO, 488, -2.5f);
		por("lamina_partida", Elemento.VAZIO, 585, -2.5f);
		por("oitava_lamina", Elemento.LUZ, 624, -2.4f);
		por("quebra_eras", Elemento.TERRA, 819, -3f);
		por("punhos_mestre", Elemento.RAIO, 98, -0.9f);
		por("manoplas_primordiais", Elemento.SUPREMO, 240, -0.9f);
		por("juramento", Elemento.LUZ, 760, -2.5f);
		for (int k = 1; k <= 7; k++) por(k == 7 ? LUA : LUA + "_" + k, Elemento.ASTRAL, FORCA_LUA[k - 1], -2.8f);
	}

	private static void por(String nome, Elemento e, int dano, float v) {
		var m = new EspadaItem.Material(1_000_000, dano, 22, () -> Ingredient.ofItems(Items.NETHERITE_INGOT), 9);
		ITENS.add(Registry.register(Registries.ITEM, SwordMasters.id(nome), new ReliquiaItem(nome, e, dano, v, m)));
	}

	/** Quantos inimigos a lua atravessa antes de voltar. */
	public int atravessa() {
		return ATRAVESSA[Math.max(1, fase) - 1];
	}

	/** Quantos ticks ela voa antes de voltar. */
	public int alcance() {
		return 9 + fase;
	}

	/** Faísca da cor da raridade. */
	public void brilho(ServerWorld m, Vec3d q, int n) {
		m.spawnParticles(com.swordmasters.Po.de("faisca", COR_LUA[Math.max(1, fase) - 1], 1.1f), q.x, q.y, q.z, n, 0.2, 0.2, 0.2, 0.03);
	}

	/** Vestem os dois punhos do Lutador. */
	public boolean luva() {
		return nome.equals("punhos_mestre") || nome.equals("manoplas_primordiais");
	}

	public String nome() {
		return nome;
	}

	private double forca(PlayerEntity p) {
		return dano * (1 + 0.01 * Niveis.de(p).nivel);
	}

	@Override
	public boolean postHit(ItemStack s, LivingEntity alvo, LivingEntity quem) {
		if (!(quem instanceof PlayerEntity p) || !(p.getWorld() instanceof ServerWorld m)) return true;
		faisca(m, tipo, peito(alvo));
		if (Estados.ligado(p, "reliquia")) return true;
		Estados.ligar(p, "reliquia", 0.4);
		double n = forca(p);
		Vec3d o = alvo.getPos();
		if (!nome.equals("oitava_lamina") && GOLPES.merge(p.getUuid(), 1, Integer::sum) % 4 == 0) Agenda.depois(3, () -> {
			if (aqui(p, m)) arremate(p, m, o, n);
		});
		switch (jeito) {
			case "punhos_mestre" -> Lutador.soco(p, m, alvo, Elemento.RAIO, n);
			case "manoplas_primordiais" -> { // fogo, vento ou raio em cada soco
				Elemento e = new Elemento[]{Elemento.FOGO, Elemento.VENTO, Elemento.RAIO}[p.getRandom().nextInt(3)];
				Lutador.soco(p, m, alvo, e, n);
				Agenda.depois(1, () -> Combate.golpear(e, p, alvo));
				for (LivingEntity x : perto(m, o, 2.6)) if (x != alvo) ferir(p, x, n * 0.35);
			}
			case "presa_hidra" -> {
				for (int i = 1; i <= 2; i++) Agenda.depois(i * 4, () -> morder(p, m, alvo, n * 0.4));
				Agenda.depois(1, () -> Combate.golpear(Elemento.VENENO, p, alvo));
			}
			case "punho_tita" -> {
				Agenda.depois(1, () -> Combate.golpear(Elemento.TERRA, p, alvo));
				efeito(alvo, StatusEffects.SLOWNESS, 1.5, 6);
				som(m, "item.mace.smash_ground", o, 0.8, 1);
				for (LivingEntity e : perto(m, o, 3.2)) if (e != alvo) {
					ferir(p, e, n * 0.5);
					empurrarDe(e, o, 0.6, 0.35);
				}
			}
			case "lamina_brasas" -> {
				incendiar(m, alvo, 8);
				for (LivingEntity e : perto(m, o, 3)) if (e != alvo) {
					ferir(p, e, n * 0.35);
					incendiar(m, e, 5);
				}
			}
			case "lamina_partida" -> { // o mesmo corte, outra vez, do lado de dentro
				roda(m, Elemento.VAZIO, p.getPos(), 3, 14, 0, 1);
				Agenda.depois(6, () -> {
					if (!vale(p)) return;
					roda(m, Elemento.LUZ, o, 2.6, 14, 0.6, 1);
					som(m, "entity.player.attack.sweep", o, 0.6, 1);
					for (LivingEntity x : perto(m, o, 3.4)) {
						x.timeUntilRegen = 0;
						ferir(p, x, n * 0.55);
					}
				});
			}
			case "quebra_eras" -> { // peso de titã: o chão racha embaixo do alvo e leva quem estiver perto
				Agenda.depois(1, () -> Combate.golpear(Elemento.TERRA, p, alvo));
				som(m, "item.mace.smash_ground_heavy", o, 0.6, 1);
				onda(m, Elemento.TERRA, o, 4);
				efeito(alvo, StatusEffects.SLOWNESS, 2, 3);
				for (LivingEntity x : perto(m, o, 4.2)) if (x != alvo) {
					ferir(p, x, n * 0.6);
					empurrarDe(x, o, 0.5, 0.4);
				}
			}
			case "juramento" -> { // cada golpe leva a cor de um dos campeões; o sétimo chama todos
				List<String> l = com.swordmasters.classe.Classes.LISTA.stream().filter(k -> !k.equals("especialista") && !k.equals("conjurador")).toList();
				int qual = JURAS.merge(p.getUuid(), 1, Integer::sum) % l.size();
				Elemento e = Classes.cor(l.get(qual));
				Habilidades.corte(m, e, peito(alvo), qual * 0.8, 1.7);
				ferir(p, alvo, n * 0.35);
				if (qual != 0) break;
				som(m, "block.bell.resonate", o, 1.2, 1);
				for (int i = 0; i < l.size(); i++) {
					double g = i * Math.PI * 2 / l.size();
					Vec3d de = o.add(Math.cos(g) * 4, 1.2, Math.sin(g) * 4);
					Elemento c = Classes.cor(l.get(i));
					Agenda.depois(2 + i * 2, () -> {
						if (!aqui(p, m)) return;
						risco(m, c, de, o.add(0, 1, 0), 0.4);
						for (LivingEntity x : perto(m, o, 3.4)) {
							x.timeUntilRegen = 0;
							ferir(p, x, n * 0.32);
						}
					});
				}
			}
			case "oitava_lamina" -> { // cada golpe é uma memória; na quarta, todas voltam
				int qual = GOLPES.merge(p.getUuid(), 1, Integer::sum);
				Agenda.depois(1, () -> Combate.golpear(Elemento.LUZ, p, alvo));
				if (qual % 4 != 0) {
					som(m, "block.amethyst_block.hit", o, 0.8 + qual % 4 * 0.2, 1);
					break;
				}
				som(m, "item.trident.thunder", o, 1.6, 0.6);
				for (int i = 0; i < 8; i++) {
					double g = i * Math.PI / 4;
					Vec3d x = o.add(Math.cos(g) * 2.6, 0, Math.sin(g) * 2.6);
					com.swordmasters.rede.Golpes.zona(m, "espada", i % 2 == 0 ? Elemento.LUZ : Elemento.AGUA, x, 1.1, 6, x);
				}
				Agenda.depois(7, () -> {
					if (!vale(p)) return;
					onda(m, Elemento.LUZ, o, 4);
					for (LivingEntity x : perto(m, o, 4.4)) {
						x.timeUntilRegen = 0;
						ferir(p, x, n * 1.1);
					}
				});
			}
			case LUA -> { // o corte da lua grande pega quem está em volta; logo depois de voltar para a mão, bate dobrado
				boolean volta = Estados.ligado(p, "lua_volta");
				Estados.desligar(p, "lua_volta");
				Agenda.depois(1, () -> Combate.golpear(Elemento.ASTRAL, p, alvo));
				roda(m, Elemento.ASTRAL, p.getPos(), 3, 14, 0, 1.1);
				som(m, "entity.player.attack.sweep", o, 0.6, 1);
				if (volta) {
					onda(m, Elemento.ASTRAL, o, 4);
					som(m, "item.mace.smash_ground", o, 0.8, 1);
				}
				Agenda.depois(3, () -> {
					if (aqui(p, m)) for (LivingEntity x : perto(m, o, volta ? 4 : 3)) if (volta || x != alvo) {
						x.timeUntilRegen = 0;
						ferir(p, x, n * (volta ? 1 : 0.45));
					}
				});
			}
			case "lamina_primordial" -> { // um dos três elementos da Trindade por golpe
				Elemento e = new Elemento[]{Elemento.FOGO, Elemento.VENTO, Elemento.SANGUE}[p.getRandom().nextInt(3)];
				Agenda.depois(1, () -> Combate.golpear(e, p, alvo));
				roda(m, e, p.getPos(), 3, 14, 0, 1);
				som(m, "block.anvil.land", o, 1.6, 0.4);
				for (LivingEntity x : perto(m, o, 3.4)) if (x != alvo) ferir(p, x, n * 0.45);
			}
			default -> {
				Agenda.depois(1, () -> Combate.golpear(Elemento.ASTRAL, p, alvo));
				som(m, "entity.player.attack.sweep", p.getPos(), 0.8, 1);
				roda(m, Elemento.ASTRAL, p.getPos(), 3, 16, 0, 1);
				for (LivingEntity e : perto(m, p.getPos(), 3.8)) if (e != alvo) ferir(p, e, n * 0.5);
			}
		}
		return true;
	}

	/** O quarto golpe seguido solta o que restou do dono da arma. */
	private void arremate(PlayerEntity p, ServerWorld m, Vec3d o, double n) {
		Vec3d v = plana(p), eu = p.getPos();
		switch (jeito) {
			case "punhos_mestre" -> { // a palma atravessa quem estiver em linha
				som(m, "entity.warden.sonic_boom", eu, 1.6, 0.8);
				for (int i = 1; i <= 5; i++) fecho(p, m, "pilar", Elemento.RAIO, eu.add(v.multiply(i * 1.8)), 1.4, 1 + i, n * 0.9, y -> empurrarDe(y, eu, 0.7, 0.2));
			}
			case "manoplas_primordiais" -> {
				som(m, "item.mace.smash_ground_heavy", o, 0.8, 1.3);
				fecho(p, m, "rachadura", Elemento.SUPREMO, o, 4, 4, n * 1.4, y -> empurrarDe(y, o, 0.2, 0.6));
			}
			case "presa_hidra" -> { // três cabeças mordem do chão
				som(m, "entity.evoker_fangs.attack", o, 0.7, 1.4);
				for (int i = 0; i < 3; i++) {
					double g = i * 2.094;
					Vec3d x = o.add(Math.cos(g) * 1.3, 0, Math.sin(g) * 1.3);
					fecho(p, m, "espinhos", Elemento.VENENO, x, 1.8, 3 + i * 3, n * 0.35, y -> efeito(y, StatusEffects.POISON, 5, 1));
				}
			}
			case "punho_tita" -> { // o chão salta e leva todos para cima
				som(m, "item.mace.smash_ground_heavy", o, 0.8, 1.2);
				fecho(p, m, "rachadura", Elemento.TERRA, o, 3.6, 4, n * 0.7, y -> empurrarDe(y, o, 0.1, 0.75));
			}
			case "lamina_brasas" -> { // o corte continua em fogo pela frente
				som(m, "item.firecharge.use", o, 0.7, 1.2);
				for (int i = 1; i <= 5; i++) fecho(p, m, "pilar", Elemento.FOGO, eu.add(v.multiply(1 + i * 1.9)), 1.6, 2 + i * 2, n * 0.7, y -> incendiar(m, y, 5));
			}
			case "lamina_partida" -> { // as duas metades cortam em X
				som(m, "item.trident.thunder", o, 1.8, 0.7);
				for (int l = -1; l <= 1; l += 2) for (int i = -2; i <= 2; i++) {
					double g = Math.atan2(v.z, v.x) + l * Math.PI / 4;
					fecho(p, m, i % 2 == 0 ? "pilar" : "espinhos", l < 0 ? Elemento.LUZ : Elemento.VAZIO, o.add(Math.cos(g) * i * 1.7, 0, Math.sin(g) * i * 1.7), 1.2, 4 + Math.abs(i), n * 0.45, y -> efeito(y, StatusEffects.WEAKNESS, 3, 1));
				}
			}
			case "quebra_eras" -> { // uma era inteira cai em cima do alvo
				som(m, "item.mace.smash_ground_heavy", o, 0.5, 1.6);
				com.swordmasters.rede.Golpes.zona(m, "queda", Elemento.TERRA, o, 3.4, 9, o);
				fecho(p, m, "rachadura", Elemento.TERRA, o, 4.4, 9, n * 0.9, y -> efeito(y, StatusEffects.SLOWNESS, 2, 5));
			}
			case LUA -> { // as duas luas se cruzam em cima do alvo
				som(m, "block.amethyst_block.resonate", o, 0.7, 1.6);
				fecho(p, m, "giro", Elemento.ASTRAL, o, 3.8, 5, n * 0.5, y -> efeito(y, StatusEffects.SLOWNESS, 2, 2));
				fecho(p, m, "cupula", Elemento.SUPREMO, o, 3, 11, n * 0.5, y -> {});
			}
			case "lamina_primordial" -> { // as três lâminas da Trindade caem em volta
				som(m, "block.anvil.land", o, 1.3, 0.6);
				Elemento[] e = {Elemento.FOGO, Elemento.VENTO, Elemento.SANGUE};
				for (int i = 0; i < 3; i++) {
					double g = i * 2.094 + 0.5;
					fecho(p, m, "espada", e[i], o.add(Math.cos(g) * 1.6, 0, Math.sin(g) * 1.6), 2, 5 + i * 3, n * 0.35, y -> {});
				}
			}
			default -> { // a estrela puxa todos para o meio e estoura
				som(m, "block.respawn_anchor.deplete", o, 1.2, 0.8);
				for (LivingEntity y : perto(m, o, 6)) if (!com.swordmasters.equipamento.Bonus.chefe(y)) empurrarDe(y, o, -0.7, 0.15);
				fecho(p, m, "cupula", Elemento.ASTRAL, o, 3.4, 9, n * 0.8, y -> efeito(y, StatusEffects.GLOWING, 4, 0));
			}
		}
	}

	private static void fecho(PlayerEntity p, ServerWorld m, String forma, Elemento e, Vec3d x, double r, int espera, double dano, java.util.function.Consumer<LivingEntity> extra) {
		com.swordmasters.rede.Golpes.zona(m, forma, e, x, r, espera, x);
		Agenda.depois(espera, () -> {
			if (aqui(p, m)) for (LivingEntity y : perto(m, x, r)) {
				y.timeUntilRegen = 0;
				ferir(p, y, dano);
				extra.accept(y);
			}
		});
	}

	private static void morder(PlayerEntity p, ServerWorld m, LivingEntity e, double n) {
		if (!vale(p) || !vale(e)) return;
		e.timeUntilRegen = 0;
		ferir(p, e, n);
		faisca(m, Elemento.VENENO, peito(e));
		som(m, "entity.evoker_fangs.attack", e.getPos(), 1.5, 0.7);
	}

	public static ReliquiaItem naMao(PlayerEntity p) {
		return p.getMainHandStack().getItem() instanceof ReliquiaItem r && Porte.pode(p, p.getMainHandStack()) ? r : null;
	}

	public int falta(PlayerEntity p) {
		return Estados.falta(p, "r:" + nome);
	}

	@Override
	public TypedActionResult<ItemStack> use(World mundo, PlayerEntity p, Hand h) {
		ItemStack s = p.getStackInHand(h);
		if (h != Hand.MAIN_HAND) return TypedActionResult.pass(s);
		if (fase > 0 && !p.isSneaking()) { // lança: não gasta mana e não tem recarga, só o tempo de ir e voltar
			if (mundo instanceof ServerWorld m) com.swordmasters.lendario.TridenteLancado.lancar(p, m, s);
			return TypedActionResult.success(mundo.isClient ? s : p.getStackInHand(h), mundo.isClient);
		}
		if (!(mundo instanceof ServerWorld m)) return TypedActionResult.success(s, true);
		if (falta(p) > 0) return TypedActionResult.fail(s);
		int custo = p.isCreative() ? 0 : (int) Math.ceil(MANA * Niveis.de(p).fatorCusto() * Maestria.custo(p));
		if (Mana.de(p) < custo) {
			avisar(p, "mana", custo);
			return TypedActionResult.fail(s);
		}
		if (!poder(p, m)) return TypedActionResult.fail(s);
		Mana.somar(p, -custo);
		double seg = ESPERA * Niveis.de(p).fatorRecarga();
		Estados.ligar(p, "r:" + nome, seg);
		p.getItemCooldownManager().set(this, (int) (seg * 20));
		Simbolos.lancar(p, tipo, "", 3);
		return TypedActionResult.success(s);
	}

	private boolean poder(PlayerEntity p, ServerWorld m) {
		double n = forca(p);
		Vec3d o = p.getPos();
		switch (jeito) {
			case "presa_hidra" -> {
				List<LivingEntity> l = naFrente(p, 24, 0.4);
				if (l.isEmpty()) return semAlvo(p);
				som(m, "entity.ender_dragon.growl", o, 1.7, 1);
				for (int i = 0; i < 3; i++) {
					LivingEntity e = l.get(i % l.size());
					int k = i;
					Agenda.depois(1 + i * 5, () -> {
						if (aqui(p, m)) perseguir(p, m, e, Elemento.VENENO, p.getEyePos().add((k - 1) * 1.2, 0.6, 0), (x, q) -> estouro(p, m, Elemento.VENENO, q, 3, n * 1.1, y -> efeito(y, StatusEffects.POISON, 6, 2)));
					});
				}
			}
			case "punhos_mestre" -> { // mil socos
				Vec3d v = plana(p);
				Agenda.repetir(12, 2, i -> {
					if (!aqui(p, m)) return;
					p.swingHand(net.minecraft.util.Hand.MAIN_HAND, true);
					Vec3d q = p.getPos().add(plana(p).multiply(2));
					som(m, "+bate_soco", q, 1 + i * 0.03, 0.7);
					Habilidades.corte(m, i % 2 == 0 ? Elemento.RAIO : Elemento.LUZ, q.add(0, 1.1, 0), i * 1.3, 0.9);
					for (LivingEntity y : perto(m, q, 2.8)) {
						y.timeUntilRegen = 0;
						ferir(p, y, n * (i == 11 ? 2.4 : 0.55));
						if (i == 11) empurrarDe(y, p.getPos(), 1.3, 0.45);
					}
					if (i == 11) {
						onda(m, Elemento.RAIO, q, 3.4);
						som(m, "entity.generic.explode", q, 1.4, 0.8);
					}
				});
			}
			case "manoplas_primordiais" -> {
				Vec3d q = ponto(p, 26);
				som(m, "block.beacon.power_select", o, 0.8, 1.5);
				com.swordmasters.rede.Golpes.zona(m, "queda", Elemento.SUPREMO, q, 5.5, 18, q);
				Agenda.depois(18, () -> {
					if (!aqui(p, m)) return;
					som(m, "item.mace.smash_ground_heavy", q, 0.6, 2);
					estouro(p, m, Elemento.SUPREMO, q, 5.5, n * 6, y -> empurrarDe(y, q, 0.5, 0.8));
				});
				for (int k = 0; k < 3; k++) {
					Elemento e = new Elemento[]{Elemento.FOGO, Elemento.VENTO, Elemento.RAIO}[k];
					double r = 3 + k * 2.2;
					Agenda.depois(24 + k * 6, () -> {
						if (!aqui(p, m)) return;
						onda(m, e, q, r);
						for (LivingEntity y : perto(m, q, r)) {
							y.timeUntilRegen = 0;
							ferir(p, y, n * 1.2);
						}
					});
				}
			}
			case "punho_tita" -> {
				som(m, "item.mace.smash_ground_heavy", o, 0.7, 1.5);
				Agenda.repetir(4, 7, i -> {
					if (!aqui(p, m)) return;
					double r = (i + 1) * 2.6;
					onda(m, Elemento.TERRA, o, r);
					som(m, "block.stone.break", o, 0.6, 1.5);
					for (LivingEntity e : perto(m, o, r)) if (e.getPos().distanceTo(o) > r - 2.8) {
						ferir(p, e, n * 0.8);
						empurrarDe(e, o, 0.3, 0.7);
						efeito(e, StatusEffects.SLOWNESS, 2, 4);
					}
				});
			}
			case "lamina_brasas" -> {
				Vec3d q = ponto(p, 28);
				som(m, "entity.blaze.shoot", o, 0.6, 1.5);
				Agenda.repetir(8, 5, i -> {
					double g = i * 2.4, r = i == 0 ? 0 : 1.5 + i * 0.35;
					if (vale(p)) cair(p, m, Elemento.FOGO, q.add(Math.cos(g) * r, 0, Math.sin(g) * r), 3.5, n * 0.55, e -> incendiar(m, e, 6));
				});
			}
			case "lamina_partida" -> {
				Vec3d v = plana(p);
				som(m, "entity.warden.sonic_boom", o, 1.5, 1.5);
				for (int k = -1; k <= 1; k++) {
					double a = k * 0.32;
					Vec3d d = new Vec3d(v.x * Math.cos(a) - v.z * Math.sin(a), 0, v.x * Math.sin(a) + v.z * Math.cos(a)).multiply(2.4);
					Elemento e = k == 0 ? Elemento.SUPREMO : k < 0 ? Elemento.LUZ : Elemento.VAZIO;
					com.swordmasters.rede.Golpes.linha(m, "pilar", e, o.add(d), d, 1.6, 4, 1, 9);
					for (int i = 1; i <= 9; i++) {
						Vec3d x = o.add(d.multiply(i));
						Agenda.depois(4 + i, () -> {
							if (aqui(p, m)) estouro(p, m, e, x, 2.1, n * 0.95, y -> efeito(y, StatusEffects.WEAKNESS, 4, 1));
						});
					}
				}
			}
			case "quebra_eras" -> { // o punho do Titã cai onde você mira, e a rachadura corre em cruz
				Vec3d q = ponto(p, 26);
				som(m, "entity.warden.attack_impact", o, 0.5, 1.5);
				com.swordmasters.rede.Golpes.zona(m, "queda", Elemento.TERRA, q, 5, 18, q);
				Agenda.depois(18, () -> {
					if (!aqui(p, m)) return;
					som(m, "item.mace.smash_ground_heavy", q, 0.5, 2);
					estouro(p, m, Elemento.TERRA, q, 5, n * 2, y -> {
						efeito(y, StatusEffects.SLOWNESS, 3, 4);
						empurrarDe(y, q, 0.4, 0.8);
					});
					for (int k = 0; k < 4; k++) {
						double g = k * Math.PI / 2;
						Vec3d d = new Vec3d(Math.cos(g) * 2.4, 0, Math.sin(g) * 2.4);
						com.swordmasters.rede.Golpes.linha(m, "espinhos", Elemento.TERRA, q.add(d.multiply(2)), d, 1.6, 3, 2, 5);
						for (int i = 0; i < 5; i++) {
							Vec3d x = q.add(d.multiply(2 + i));
							Agenda.depois(4 + i * 2, () -> {
								if (aqui(p, m)) for (LivingEntity y : perto(m, x, 1.9)) ferir(p, y, n * 0.6);
							});
						}
					}
				});
			}
			case "juramento" -> { // o círculo dos campeões: oito lâminas em volta, que se abrem e varrem tudo
				som(m, "block.bell.use", o, 0.6, 1.6);
				List<String> l = com.swordmasters.classe.Classes.LISTA.stream().filter(k -> !k.equals("especialista") && !k.equals("conjurador")).toList();
				for (int i = 0; i < 8; i++) {
					double g = i * Math.PI / 4;
					Elemento e = i == 7 ? Elemento.LUZ : Classes.cor(l.get(i % l.size()));
					Vec3d x = o.add(Math.cos(g) * 3.2, 0, Math.sin(g) * 3.2);
					Agenda.depois(1 + i * 2, () -> com.swordmasters.rede.Golpes.zona(m, "espada", e, x, 1.6, 10, x));
				}
				for (int k = 0; k < 3; k++) {
					double r = 4.5 + k * 3.5;
					Agenda.depois(18 + k * 6, () -> {
						if (!aqui(p, m)) return;
						onda(m, Elemento.LUZ, o, r);
						for (LivingEntity y : perto(m, o, r)) {
							y.timeUntilRegen = 0;
							ferir(p, y, n * 0.8);
							empurrarDe(y, o, 0.7, 0.3);
						}
					});
				}
			}
			case "oitava_lamina" -> {
				Vec3d q = ponto(p, 28);
				som(m, "block.beacon.power_select", o, 1.4, 1.5);
				for (int i = 0; i < 9; i++) {
					boolean ultima = i == 8;
					double g = i * Math.PI / 4;
					Vec3d x = ultima ? q : q.add(Math.cos(g) * 4.5, 0, Math.sin(g) * 4.5);
					Elemento e = ultima ? Elemento.LUZ : i % 2 == 0 ? Elemento.AGUA : Elemento.LUZ;
					double r = ultima ? 5.5 : 2.6;
					Agenda.depois(1 + i * 3, () -> com.swordmasters.rede.Golpes.zona(m, "espada", e, x, r, 12, x));
					Agenda.depois(13 + i * 3, () -> {
						if (aqui(p, m)) estouro(p, m, e, x, r, n * (ultima ? 1.8 : 0.45), y -> efeito(y, StatusEffects.GLOWING, 4, 0));
					});
				}
			}
			case LUA -> { // uma lua a mais para cada raridade, de duas a oito: saem em volta, abrem e voltam para a mão
				som(m, "item.trident.riptide_2", o, 0.7, 1.5);
				java.util.Set<LivingEntity> ida = new java.util.HashSet<>(), volta = new java.util.HashSet<>();
				Agenda.repetir(26, 1, i -> {
					if (!aqui(p, m)) return;
					boolean vai = i < 13;
					double r = 1 + (vai ? i : 25 - i) * 0.95;
					Vec3d eu = p.getPos();
					for (int k = 0; k <= fase; k++) {
						double g = k * Math.PI * 2 / (fase + 1) + i * 0.13;
						Vec3d q = eu.add(Math.cos(g) * r, 1, Math.sin(g) * r);
						if (i % 2 == 0) Habilidades.corte(m, Elemento.ASTRAL, q, i * 0.9 + k, 0.8);
						else brilho(m, q, 3);
						for (LivingEntity e : perto(m, q.add(0, -1, 0), 1.9)) if ((vai ? ida : volta).add(e)) {
							e.timeUntilRegen = 0;
							ferir(p, e, n * (vai ? 0.9 : 1.2));
							if (!vai && !com.swordmasters.equipamento.Bonus.chefe(e)) empurrarDe(e, eu, -0.6, 0.15);
						}
					}
					if (i == 13) som(m, "item.trident.return", eu, 0.8, 2);
				});
			}
			case "lamina_primordial" -> {
				Vec3d q = ponto(p, 28);
				som(m, "block.smithing_table.use", o, 0.5, 1.5);
				for (int i = 0; i < 7; i++) {
					boolean ultima = i == 6;
					double g = i * 1.047;
					Vec3d x = ultima ? q : q.add(Math.cos(g) * 4, 0, Math.sin(g) * 4);
					Elemento e = ultima ? Elemento.SUPREMO : new Elemento[]{Elemento.FOGO, Elemento.VENTO, Elemento.SANGUE}[i % 3];
					double r = ultima ? 5 : 3;
					Agenda.depois(1 + i * 4, () -> com.swordmasters.rede.Golpes.zona(m, "espada", e, x, r, 14, x));
					Agenda.depois(15 + i * 4, () -> {
						if (aqui(p, m)) estouro(p, m, e, x, r, n * (ultima ? 1.4 : 0.55), y -> efeito(y, StatusEffects.SLOWNESS, 2, 2));
					});
				}
			}
			default -> {
				Vec3d q = ponto(p, 24);
				som(m, "block.respawn_anchor.deplete", q, 0.6, 1.5);
				Agenda.repetir(10, 4, i -> {
					roda(m, Elemento.VAZIO, q, 6 - i * 0.5, 18, i * 0.4, 1);
					for (LivingEntity e : perto(m, q, 8)) if (!com.swordmasters.equipamento.Bonus.chefe(e)) empurrarDe(e, q, -0.75, 0.12);
				});
				Agenda.depois(42, () -> {
					if (!vale(p)) return;
					explosao(m, q);
					estouro(p, m, Elemento.ASTRAL, q, 6, n * 1.7, e -> efeito(e, StatusEffects.GLOWING, 5, 0));
				});
			}
		}
		return true;
	}

	@Override
	public void appendTooltip(ItemStack s, Item.TooltipContext c, List<Text> l, TooltipType t) {
		l.add((fase == 0 ? Classes.tr("dica.reliquia") : fase > 5 ? Classes.tr("dica.lua.todos") : Classes.tr("dica.lua", atravessa())).formatted(Formatting.GOLD));
		l.add(Text.translatable("swordmasters.dica.golpe", Classes.tr("reliquia." + jeito + ".golpe")).formatted(Formatting.GRAY));
		l.add(Text.translatable("swordmasters.dica.poder", Classes.tr("reliquia." + jeito + ".poder", fase + 1)).formatted(Formatting.LIGHT_PURPLE));
	}
}
