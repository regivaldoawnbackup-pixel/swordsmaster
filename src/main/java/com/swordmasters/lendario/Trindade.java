package com.swordmasters.lendario;

import com.swordmasters.Agenda;
import com.swordmasters.Combate;
import com.swordmasters.Elemento;
import com.swordmasters.EspadaItem;
import com.swordmasters.Mana;
import com.swordmasters.SwordMasters;
import com.swordmasters.nivel.Niveis;
import com.swordmasters.rede.Simbolos;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static com.swordmasters.Util.*;

/** Troca de katana, órbita, voo e a Dança das Três Lâminas. */
public final class Trindade {
	public static final List<Elemento> KATANAS = List.of(Elemento.FOGO, Elemento.VENTO, Elemento.SANGUE);
	public static final List<TrindadeItem> ITENS = new ArrayList<>();
	private static final int JANELA = 300, DANO_ORBITA = 5;
	private static final double CUSTO_VOO = 3;

	/** Quem tem as katanas em volta: 0 = as três, 1 a 3 = a que está na mão some. */
	public record Orbita(int quem, int modo) implements CustomPayload {
		public static final Id<Orbita> ID = new Id<>(SwordMasters.id("orbita"));
		public static final PacketCodec<RegistryByteBuf, Orbita> CODEC = PacketCodec.ofStatic((b, v) -> {
			b.writeVarInt(v.quem);
			b.writeByte(v.modo);
		}, b -> new Orbita(b.readVarInt(), b.readByte()));

		@Override
		public Id<? extends CustomPayload> getId() {
			return ID;
		}
	}

	private static final class Dono {
		boolean tem, liberou;
		/** Nível do orbe das lâminas que ele carrega; 0 = nenhum. */
		int orbe;
		long troca = -99, avisou = -9999;
		final Map<Elemento, Long> usou = new EnumMap<>(Elemento.class);
	}

	private static final Map<UUID, Dono> DONOS = new HashMap<>();

	private Trindade() {}

	public static void registrar() {
		for (Elemento e : KATANAS) ITENS.add(Registry.register(Registries.ITEM, SwordMasters.id("trindade_" + e.id()), new TrindadeItem(e)));
		PayloadTypeRegistry.playS2C().register(Orbita.ID, Orbita.CODEC);
	}

	private static Dono de(PlayerEntity p) {
		return DONOS.computeIfAbsent(p.getUuid(), k -> new Dono());
	}

	public static void esquecer(UUID id) {
		DONOS.remove(id);
	}

	private static boolean daAsas(ItemStack s) {
		return s.getItem() instanceof TrindadeItem || s.getItem() instanceof EspadaItem e && e.tipo == Elemento.SUPREMO && e.par == Elemento.TRINDADE;
	}

	// ---------- Usar ----------
	static void trocar(PlayerEntity p, ServerWorld m, ItemStack s, TrindadeItem atual) {
		Dono d = de(p);
		if (Agenda.agora() - d.troca < 5) return;
		d.troca = Agenda.agora();
		TrindadeItem nova = ITENS.get((KATANAS.indexOf(atual.tipo) + 1) % 3);
		p.setStackInHand(Hand.MAIN_HAND, s.copyComponentsToNewStack(nova, 1));
		avisar(p, "katana." + nova.tipo.id());
		onda(m, nova.tipo, p.getPos(), 3);
		som(m, "item.trident.riptide_1", p.getPos(), 1.6, 0.7);
		som(m, "item.armor.equip_netherite", p.getPos(), 1.4, 1);
		// a katana que sai dá um corte em volta
		for (LivingEntity e : primeiros(inimigos(m, p.getPos(), 3.5), 5)) Combate.golpear(atual.tipo, p, e, 10);
	}

	/** Agachado: o poder da katana; se ele estiver voltando, o superpoder. */
	static void poder(PlayerEntity p, ServerWorld m, TrindadeItem x) {
		boolean forte = Combate.falta(p, x.tipo, false) > 0;
		if (!Combate.usar(p, m, x, forte)) return;
		Dono d = de(p);
		d.usou.put(x.tipo, Agenda.agora());
		d.usou.values().removeIf(t -> Agenda.agora() - t > JANELA);
		if (d.usou.size() < 3) return;
		d.usou.clear();
		Agenda.depois(18, () -> danca(p));
	}

	/** Usou o poder das três katanas em 15 segundos: elas caçam juntas. */
	public static void danca(PlayerEntity p) {
		if (!vale(p) || !(p.getWorld() instanceof ServerWorld m)) return;
		avisar(p, "danca");
		som(m, "block.beacon.activate", p.getPos(), 1.5, 2);
		Simbolos.lancar(p, Elemento.TRINDADE, "", 5);
		Combate.proteger(p, 4);
		double n = 26 * (1 + 0.01 * Niveis.de(p).nivel);
		for (int i = 0; i < 15; i++) {
			int k = i;
			Agenda.depois(1 + i * 3, () -> {
				if (!vale(p) || p.getWorld() != m) return;
				Elemento cor = KATANAS.get(k % 3);
				double g = k * 1.26;
				for (int r = 1; r <= 4; r++) faisca(m, cor, p.getPos().add(Math.cos(g) * r * 1.6, 1, Math.sin(g) * r * 1.6));
				List<LivingEntity> l = inimigos(m, p.getPos(), 9);
				if (l.isEmpty()) return;
				LivingEntity e = l.get(k % l.size());
				Vec3d q = e.getPos().add(0, e.getHeight() / 2, 0);
				for (double t = 0; t <= 1; t += 0.2) faisca(m, cor, p.getPos().add(0, 1.2, 0).lerp(q, t));
				som(m, "entity.player.attack.sweep", q, 1 + k * 0.05, 0.8);
				e.timeUntilRegen = 0;
				Combate.golpear(cor, p, e, n);
			});
		}
		Agenda.depois(50, () -> {
			if (!vale(p) || p.getWorld() != m) return;
			for (Elemento e : KATANAS) onda(m, e, p.getPos(), 5 + KATANAS.indexOf(e) * 1.5);
			explosao(m, p.getPos().add(0, 1, 0));
			som(m, "entity.generic.explode", p.getPos(), 0.8, 1.5);
			for (LivingEntity e : inimigos(m, p.getPos(), 8)) {
				e.timeUntilRegen = 0;
				Combate.golpear(Elemento.TRINDADE, p, e, n * 2.2);
				empurrarDe(e, p.getPos(), 1.2, 0.5);
			}
		});
	}

	// ---------- A cada tick ----------
	public static void cuidar(ServerPlayerEntity p, long tick) {
		if (tick % 8 == 0) procurar(p, tick);
		Dono d = DONOS.get(p.getUuid());
		if (d == null || !d.tem && d.orbe == 0) return;
		if (d.tem && p.isAlive() && !p.isSpectator() && tick % 20 == 0) for (LivingEntity e : primeiros(inimigos(p.getServerWorld(), p.getPos(), 3), 4)) {
			faisca(p.getServerWorld(), KATANAS.get(p.getRandom().nextInt(3)), e.getPos().add(0, 1, 0));
			Combate.golpear(null, p, e, DANO_ORBITA);
		}
		voar(p, d, tick);
	}

	private static void procurar(ServerPlayerEntity p, long tick) {
		boolean tem = false;
		for (int i = 0; i < p.getInventory().size() && !tem; i++) tem = daAsas(p.getInventory().getStack(i));
		int orbe = com.swordmasters.classe.Orbe.guardado(p);
		Dono d = tem || orbe > 0 ? de(p) : DONOS.get(p.getUuid());
		if (d == null) return;
		if ((d.tem || d.orbe > 0) && !tem && orbe == 0) tirarVoo(p, d);
		d.tem = tem;
		d.orbe = orbe;
		if (orbe > 0) com.swordmasters.classe.Orbe.mostrar(p, orbe);
		if (!tem || tick % 24 != 0) return;
		int modo = p.getMainHandStack().getItem() instanceof TrindadeItem x ? KATANAS.indexOf(x.tipo) + 1 : 0;
		if (p.isSpectator() || p.isInvisible()) return;
		Orbita o = new Orbita(p.getId(), modo);
		for (ServerPlayerEntity q : p.getServerWorld().getPlayers())
			if (q.networkHandler != null && q.squaredDistanceTo(p) < 96 * 96 && ServerPlayNetworking.canSend(q, Orbita.ID)) ServerPlayNetworking.send(q, o);
	}

	/** Voa como no criativo, gastando mana; com o orbe no último nível, de graça. */
	private static void voar(ServerPlayerEntity p, Dono d, long tick) {
		if (p.isCreative() || p.isSpectator()) {
			d.liberou = false;
			return;
		}
		var a = p.getAbilities();
		double custo = d.orbe > 0 ? com.swordmasters.classe.Orbe.CUSTO_VOO[d.orbe - 1] : CUSTO_VOO;
		if (d.tem) custo = Math.min(custo, CUSTO_VOO);
		boolean pode = custo == 0 || Mana.de(p) >= (a.flying ? 1 : 10);
		if (pode != a.allowFlying) {
			if (!pode) {
				if (a.flying) avisar(p, "sem_voo");
				tirarVoo(p, d);
				return;
			}
			a.allowFlying = true;
			d.liberou = true;
			p.sendAbilitiesUpdate();
		}
		if (!a.flying) return;
		if (custo > 0 && tick % 10 == 0) Mana.somar(p, -(custo * Niveis.de(p).fatorCusto() + Niveis.de(p).manaPorSegundo()) / 2);
		if (tick % 5 == 0) faisca(p.getServerWorld(), Elemento.VENTO, p.getPos());
		Combate.proteger(p, 3);
	}

	private static void tirarVoo(ServerPlayerEntity p, Dono d) {
		if (!d.liberou || p.isCreative() || p.isSpectator()) return;
		d.liberou = false;
		var a = p.getAbilities();
		if (a.flying) {
			Combate.proteger(p, 6);
			efeitoOculto(p, net.minecraft.entity.effect.StatusEffects.SLOW_FALLING, 3, 0);
		}
		a.allowFlying = a.flying = false;
		p.sendAbilitiesUpdate();
	}

	public static void limpar() {
		DONOS.clear();
	}
}
