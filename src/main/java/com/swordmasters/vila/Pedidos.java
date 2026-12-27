package com.swordmasters.vila;

import com.swordmasters.Dados;
import com.swordmasters.SwordMasters;
import com.swordmasters.Titulo;
import com.swordmasters.Util;
import com.swordmasters.nivel.Ficha;
import com.swordmasters.nivel.Missoes;
import com.swordmasters.nivel.Niveis;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.Registries;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** A história da vila: cada ofício tem cinco pedidos, e quem termina os vinte recebe o Medalhão das Lâminas. */
public final class Pedidos {
	/** tipo: traz (entrega itens), mata (derrota depois de aceitar) ou fez (algo que o jogador já conseguiu). */
	public record Pedido(String tipo, String alvo, int n, List<Missoes.Premio> premios) {
		/** O que falta fazer, em uma linha. */
		public Text como() {
			return switch (tipo) {
				case "traz" -> tr("ped.traz", n, Oficios.item(alvo).getName());
				case "mata" -> tr("ped.mata", n, Registries.ENTITY_TYPE.get(alvo.startsWith(":") ? Identifier.ofVanilla(alvo.substring(1)) : SwordMasters.id(alvo)).getName());
				case "andar" -> tr("ped.andar", n);
				default -> tr("ped.fez." + alvo);
			};
		}
	}

	public static final int NOVO = 0, ANDANDO = 1, PRONTO = 2, FIM = 3;
	public static final List<String> QUEM = List.of("ferreiro_elemental", "arcanista", "cacador", "joalheiro");
	public static final Map<String, List<Pedido>> TODOS = new LinkedHashMap<>();
	private static final double ALCANCE = 64;

	/** Servidor -> tela: abre a conversa. */
	public record Conversa(int quem, int oficio) implements CustomPayload {
		public static final Id<Conversa> ID = new Id<>(SwordMasters.id("conversa"));
		public static final PacketCodec<RegistryByteBuf, Conversa> CODEC = PacketCodec.ofStatic((b, v) -> {
			b.writeVarInt(v.quem);
			b.writeVarInt(v.oficio);
		}, b -> new Conversa(b.readVarInt(), b.readVarInt()));

		@Override
		public Id<? extends CustomPayload> getId() {
			return ID;
		}
	}

	private Pedidos() {}

	private static Text tr(String k, Object... a) {
		return Text.translatable("swordmasters." + k, a);
	}

	public static void registrar() {
		for (String l : Dados.linhas("pedidos.txt")) {
			String[] c = l.split(" ");
			List<Missoes.Premio> da = new ArrayList<>();
			for (int i = 4; i < c.length; i++) {
				String[] q = c[i].split("\\*");
				da.add(new Missoes.Premio(q[0], Integer.parseInt(q[1])));
			}
			TODOS.computeIfAbsent(c[0], k -> new ArrayList<>()).add(new Pedido(c[1], c[2], Integer.parseInt(c[3]), da));
		}
		PayloadTypeRegistry.playS2C().register(Conversa.ID, Conversa.CODEC);
		UseEntityCallback.EVENT.register((p, m, h, e, hit) -> {
			int i = h == Hand.MAIN_HAND && !p.isSpectator() ? oficio(e) : -1;
			if (i < 0 || !e.isAlive()) return ActionResult.PASS;
			if (!p.isSneaking()) {
				if (!m.isClient && estado(Niveis.de(p), QUEM.get(i)) != FIM) Util.avisar(p, "ped.agache");
				return ActionResult.PASS;
			}
			if (p instanceof ServerPlayerEntity s) conversar(s, e, i);
			return ActionResult.SUCCESS;
		});
	}

	private static int oficio(Entity e) {
		if (!(e instanceof VillagerEntity v) || v.isBaby()) return -1;
		for (int i = 0; i < QUEM.size(); i++) if (v.getVillagerData().getProfession() == Oficios.TODOS.get(QUEM.get(i))) return i;
		return -1;
	}

	private static void conversar(ServerPlayerEntity p, Entity e, int i) {
		Niveis.salvar(p); // a tela lê o andamento da ficha
		if (ServerPlayNetworking.canSend(p, Conversa.ID)) ServerPlayNetworking.send(p, new Conversa(e.getId(), i));
		Util.som(p.getServerWorld(), "entity.villager.ambient", e.getPos(), 1, 1);
	}

	// ---------- Andamento ----------
	public static int etapa(Ficha f, String quem) {
		return f.pedidos.getInt("e_" + quem);
	}

	public static Pedido atual(Ficha f, String quem) {
		List<Pedido> l = TODOS.get(quem);
		int i = etapa(f, quem);
		return i < l.size() ? l.get(i) : null;
	}

	public static boolean aceito(Ficha f, String quem) {
		return f.pedidos.getBoolean("on_" + quem);
	}

	/** Quanto já foi feito; os itens só o próprio jogador sabe quantos tem. */
	public static int feito(Ficha f, String quem, java.util.function.ToIntFunction<Item> tem) {
		Pedido q = atual(f, quem);
		if (q == null) return 0;
		return Math.min(q.n, switch (q.tipo) {
			case "traz" -> tem.applyAsInt(Oficios.item(q.alvo));
			case "mata" -> f.pedidos.getInt("n_" + quem);
			case "andar" -> f.andar;
			default -> f.fez.contains(q.alvo) ? q.n : 0;
		});
	}

	public static int estado(Ficha f, String quem) {
		return atual(f, quem) == null ? FIM : aceito(f, quem) ? ANDANDO : NOVO;
	}

	public static int total(Ficha f) {
		return QUEM.stream().mapToInt(q -> etapa(f, q)).sum();
	}

	/** Botão da conversa: 0 aceita, 1 entrega. */
	public static void agir(PlayerEntity p, int i, int n) {
		if (i < 0 || i >= QUEM.size() || !(p.getWorld() instanceof ServerWorld m)) return;
		if (m.getEntitiesByClass(VillagerEntity.class, p.getBoundingBox().expand(8), v -> v.isAlive() && oficio(v) == i && v.squaredDistanceTo(p) < ALCANCE).isEmpty()) return;
		Ficha f = Niveis.de(p);
		String quem = QUEM.get(i);
		Pedido q = atual(f, quem);
		if (q == null) return;
		if (n == 0) {
			if (aceito(f, quem)) return;
			f.pedidos.putBoolean("on_" + quem, true);
			f.pedidos.putInt("n_" + quem, 0);
			Util.som(m, "item.book.page_turn", p.getPos(), 1, 1);
		} else {
			if (!aceito(f, quem) || feito(f, quem, p.getInventory()::count) < q.n) return;
			if (q.tipo.equals("traz")) p.getInventory().remove(s -> s.isOf(Oficios.item(q.alvo)), q.n, p.playerScreenHandler.getCraftingInput());
			f.pedidos.putBoolean("on_" + quem, false);
			f.pedidos.putInt("e_" + quem, etapa(f, quem) + 1);
			for (Missoes.Premio x : q.premios) p.getInventory().offerOrDrop(x.pilha());
			Niveis.darXp(p, 100 + etapa(f, quem) * 60 + f.nivel * 10);
			Util.som(m, "entity.villager.yes", p.getPos(), 1, 1);
			Util.som(m, "ui.toast.challenge_complete", p.getPos(), 1.3, 0.5);
			if (total(f) == TODOS.values().stream().mapToInt(List::size).sum()) {
				p.getInventory().offerOrDrop(new ItemStack(Loja.item("art_medalhao_laminas")));
				f.fez.add("historia");
				Titulo.mostrar(p, tr("ped.lenda").copy().formatted(Formatting.GOLD), tr("ped.lenda.sub").copy().formatted(Formatting.YELLOW), 4);
			}
		}
		Niveis.salvar(p);
	}

	public static void derrotou(PlayerEntity p, LivingEntity morto) {
		Ficha f = Niveis.de(p);
		Identifier id = Registries.ENTITY_TYPE.getId(morto.getType());
		for (String quem : QUEM) {
			Pedido q = atual(f, quem);
			if (q == null || !aceito(f, quem) || !q.tipo.equals("mata")) continue;
			Identifier alvo = q.alvo.startsWith(":") ? Identifier.ofVanilla(q.alvo.substring(1)) : SwordMasters.id(q.alvo);
			int n = f.pedidos.getInt("n_" + quem);
			if (!alvo.equals(id) || n >= q.n) continue;
			f.pedidos.putInt("n_" + quem, n + 1);
			Niveis.salvar(p);
			Util.avisar(p, n + 1 < q.n ? "ped.falta" : "ped.pronto", tr("ped." + quem + "." + etapa(f, quem)), n + 1, q.n);
		}
	}

	/** A cada 2 segundos: brilho verde em quem tem algo a dizer. */
	public static void cuidar(ServerPlayerEntity p) {
		Ficha f = Niveis.de(p);
		for (VillagerEntity v : p.getServerWorld().getEntitiesByClass(VillagerEntity.class, p.getBoundingBox().expand(16), LivingEntity::isAlive)) {
			int i = oficio(v);
			if (i < 0) continue;
			String quem = QUEM.get(i);
			Pedido q = atual(f, quem);
			if (q == null || aceito(f, quem) && feito(f, quem, p.getInventory()::count) < q.n) continue;
			p.getServerWorld().spawnParticles(p, ParticleTypes.HAPPY_VILLAGER, false, v.getX(), v.getY() + 2.3, v.getZ(), 4, 0.2, 0.15, 0.2, 0);
		}
	}
}
