package com.swordmasters.vila;

import com.swordmasters.SwordMasters;
import com.swordmasters.Util;
import com.swordmasters.equipamento.Encantos;
import com.swordmasters.monstro.Especie;
import com.swordmasters.monstro.Monstro;
import com.swordmasters.monstro.Soldado;
import com.swordmasters.mundo.Eventos;
import com.swordmasters.mundo.PratoItem;
import net.minecraft.enchantment.EnchantmentLevelEntry;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.EnchantedBookItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.random.Random;
import net.minecraft.village.Merchant;
import net.minecraft.village.TradeOffer;
import net.minecraft.village.TradeOfferList;
import net.minecraft.village.TradedItem;
import net.minecraft.world.World;

import java.util.List;
import java.util.Optional;

/** O chefe da caravana: vende o que ninguém mais tem, na mesma janela de troca dos aldeões. */
public class Caravaneiro extends Soldado implements Merchant {
	private TradeOfferList ofertas;
	private PlayerEntity fregues;
	/** Quem ajudou a caravana paga menos. */
	public boolean grato;

	public Caravaneiro(EntityType<? extends Monstro> tipo, World mundo, Especie e) {
		super(tipo, mundo, e);
	}

	@Override
	protected boolean livre() {
		return true;
	}

	@Override
	protected void initGoals() {
		goalSelector.add(0, new SwimGoal(this));
		goalSelector.add(7, new LookAtEntityGoal(this, PlayerEntity.class, 12, 1));
		goalSelector.add(8, new LookAroundGoal(this));
	}

	@Override
	public boolean damage(DamageSource f, float dano) {
		return f.isIn(DamageTypeTags.BYPASSES_INVULNERABILITY) && aplicarDano(f, dano);
	}

	@Override
	public boolean canTarget(LivingEntity e) {
		return false;
	}

	@Override
	public boolean isPushable() {
		return false;
	}

	@Override
	protected ActionResult interactMob(PlayerEntity p, Hand h) {
		if (h != Hand.MAIN_HAND) return ActionResult.PASS;
		if (!(getWorld() instanceof ServerWorld m)) return ActionResult.SUCCESS;
		if (Eventos.emPerigo()) {
			Util.avisar(p, "caravana.perigo");
			return ActionResult.CONSUME;
		}
		if (fregues != null && fregues != p && fregues.isAlive() && fregues.squaredDistanceTo(this) < 100) {
			Util.avisar(p, "caravana.ocupado");
			return ActionResult.CONSUME;
		}
		Util.som(m, "entity.wandering_trader.ambient", getPos(), 0.8, 1);
		setCustomer(p);
		sendOffers(p, getDisplayName(), 1);
		return ActionResult.CONSUME;
	}

	// ---------- as ofertas ----------
	private static ItemStack coisa(String n, int q) {
		Item i = Registries.ITEM.get(n.contains(":") ? Identifier.of(n) : SwordMasters.id(n));
		return new ItemStack(i, q);
	}

	private ItemStack livro(String id, int nivel) {
		var e = getWorld().getRegistryManager().get(RegistryKeys.ENCHANTMENT).getEntry(Identifier.of(id)).orElseThrow();
		return EnchantedBookItem.forEnchantment(new EnchantmentLevelEntry(e, nivel == 0 ? e.value().getMaxLevel() : nivel));
	}

	private void vende(ItemStack oque, int moedas, int esmeraldas, int vezes) {
		float k = grato ? 0.7f : 1;
		TradedItem a = moedas > 0 ? new TradedItem(coisa("moeda_alma", 1).getItem(), Math.clamp(Math.round(moedas * k), 1, 64)) : new TradedItem(Items.EMERALD, Math.clamp(Math.round(esmeraldas * k), 1, 64));
		Optional<TradedItem> b = moedas > 0 && esmeraldas > 0 ? Optional.of(new TradedItem(Items.EMERALD, Math.clamp(Math.round(esmeraldas * k), 1, 64))) : Optional.empty();
		ofertas.add(new TradeOffer(a, b, oque, vezes, 4, 0));
	}

	@Override
	public TradeOfferList getOffers() {
		if (ofertas == null) {
			ofertas = new TradeOfferList();
			if (getWorld().isClient) return ofertas;
			Random r = random;
			vende(coisa("ferro_celeste", 1), 8, 0, 6);
			List<String> e = new java.util.ArrayList<>(Encantos.TODOS);
			java.util.Collections.shuffle(e, new java.util.Random(r.nextLong()));
			vende(livro("swordmasters:" + e.get(0), 0), 18, 12, 1);
			vende(livro("swordmasters:" + e.get(1), 0), 18, 12, 1);
			vende(livro(r.nextBoolean() ? "minecraft:fortune" : "minecraft:looting", 4), 30, 24, 1);
			int q = r.nextInt(PratoItem.TODOS.size() - 1);
			vende(new ItemStack(PratoItem.TODOS.get(q), 3), 0, 6, 4);
			vende(new ItemStack(PratoItem.TODOS.get((q + 3) % (PratoItem.TODOS.size() - 1)), 3), 0, 6, 4);
			vende(coisa("elixir_" + List.of("foco", "sombras", "escamas", "pureza").get(r.nextInt(4)), 2), 0, 8, 4);
			vende(coisa("ampulheta_celeste", 1), 20, 0, 2);
			vende(coisa("estilhaco_fenda", 1), 6, 0, 4);
			vende(coisa(List.of("redeas_lobo", "art_estrela_cadente", "coracao_vida").get(r.nextInt(3)), 1), 64, 40, 1);
			// e compra o que os monstros deixam
			ofertas.add(new TradeOffer(new TradedItem(coisa("po_lunar", 1).getItem(), 6), coisa("moeda_alma", 2), 8, 4, 0));
			ofertas.add(new TradeOffer(new TradedItem(coisa("presa_runica", 1).getItem(), 6), coisa("moeda_alma", 2), 8, 4, 0));
		}
		return ofertas;
	}

	/** A tropa salva a caravana: refaz os preços. */
	public void agradecer() {
		grato = true;
		ofertas = null;
	}

	@Override
	public void setOffersFromServer(TradeOfferList l) {
		ofertas = l;
	}

	@Override
	public void trade(TradeOffer o) {
		o.use();
		if (getWorld() instanceof ServerWorld m) Util.som(m, "entity.wandering_trader.yes", getPos(), 0.8, 1);
	}

	@Override
	public void onSellingItem(ItemStack s) {}

	@Override
	public int getExperience() {
		return 0;
	}

	@Override
	public void setExperienceFromServer(int n) {}

	@Override
	public boolean isLeveledMerchant() {
		return false;
	}

	@Override
	public SoundEvent getYesSound() {
		return SoundEvents.ENTITY_WANDERING_TRADER_YES;
	}

	@Override
	public boolean isClient() {
		return getWorld().isClient;
	}

	@Override
	public void setCustomer(PlayerEntity p) {
		fregues = p;
	}

	@Override
	public PlayerEntity getCustomer() {
		return fregues;
	}
}
