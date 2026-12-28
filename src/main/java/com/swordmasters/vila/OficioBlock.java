package com.swordmasters.vila;

import com.swordmasters.Elemento;
import com.swordmasters.Mana;
import com.swordmasters.SwordMasters;
import com.swordmasters.Util;
import com.swordmasters.monstro.Monstros;
import com.swordmasters.nivel.Ficha;
import com.swordmasters.nivel.Niveis;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.ItemActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;

/** Mesa Arcana, Lapidadora e Quadro de Caça: blocos de trabalho que também servem ao jogador. */
public class OficioBlock extends Block {
	private static final int MANA_LAPIS = 40;
	public static final int TROCA = 3;
	public static final List<String> GEMAS = List.of("terra", "vento", "agua", "veneno", "gelo", "fogo", "raio", "sangue", "luz", "sombra");
	/** Presas do Quadro de Caça e quantas pede. */
	private static final String[][] CACAS = {{"minecraft:zombie", "12"}, {"minecraft:skeleton", "10"}, {"minecraft:spider", "10"}, {"minecraft:creeper", "8"}, {"minecraft:enderman", "4"}, {"minecraft:witch", "2"},
			{"swordmasters:corvo", "4"}, {"swordmasters:samurai", "3"}, {"swordmasters:cavaleiro_fogo", "3"}, {"swordmasters:mimico", "3"}};
	private final String qual;

	public OficioBlock(String qual, Settings s) {
		super(s);
		this.qual = qual;
	}

	@Override
	protected ItemActionResult onUseWithItem(ItemStack s, BlockState e, World mundo, BlockPos pos, PlayerEntity p, Hand h, BlockHitResult hit) {
		if (h != Hand.MAIN_HAND) return ItemActionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
		if (qual.equals("mesa_arcana") && s.isOf(Items.LAPIS_LAZULI)) {
			if (mundo instanceof ServerWorld m) concentrar(p, m, pos, s);
			return ItemActionResult.success(mundo.isClient);
		}
		if (qual.equals("lapidadora") && gema(s) != null && s.getCount() >= TROCA) {
			if (mundo instanceof ServerWorld m) lapidar(p, m, pos, s);
			return ItemActionResult.success(mundo.isClient);
		}
		return ItemActionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
	}

	@Override
	protected ActionResult onUse(BlockState e, World mundo, BlockPos pos, PlayerEntity p, BlockHitResult hit) {
		if (!(mundo instanceof ServerWorld m)) return ActionResult.SUCCESS;
		switch (qual) {
			case "mesa_arcana" -> Util.avisar(p, "mesa.sem");
			case "lapidadora" -> Util.avisar(p, "lapida.sem");
			default -> cacar(p, m, pos);
		}
		return ActionResult.CONSUME;
	}

	private static void concentrar(PlayerEntity p, ServerWorld m, BlockPos pos, ItemStack s) {
		if (Mana.de(p) >= Niveis.de(p).manaMax()) {
			Util.avisar(p, "mesa.cheia");
			return;
		}
		s.decrementUnlessCreative(1, p);
		Mana.somar(p, MANA_LAPIS);
		Util.avisar(p, "mesa.foi", MANA_LAPIS);
		Util.circulo(m, Elemento.ASTRAL, Vec3d.ofBottomCenter(pos).add(0, 1.1, 0), 0.6, 8, 0);
		Util.som(m, "block.enchantment_table.use", Vec3d.ofCenter(pos), 1.2, 1);
	}

	private static String gema(ItemStack s) {
		Identifier i = Registries.ITEM.getId(s.getItem());
		String n = i.getPath();
		return i.getNamespace().equals(SwordMasters.MOD_ID) && n.startsWith("gema_") && GEMAS.contains(n.substring(5)) ? n.substring(5) : null;
	}

	private static void lapidar(PlayerEntity p, ServerWorld m, BlockPos pos, ItemStack s) {
		List<String> l = new ArrayList<>(GEMAS);
		String era = gema(s);
		l.remove(era);
		String vira = l.get(p.getRandom().nextInt(l.size()));
		s.decrementUnlessCreative(TROCA, p);
		ItemStack nova = new ItemStack(Registries.ITEM.get(SwordMasters.id("gema_" + vira)));
		Util.avisar(p, "lapida.foi", nova.getName());
		p.getInventory().offerOrDrop(nova);
		Util.faisca(m, Elemento.de(vira), Vec3d.ofBottomCenter(pos).add(0, 1.2, 0));
		Util.som(m, "block.grindstone.use", Vec3d.ofCenter(pos), 1.3, 1);
	}

	// ---------- Caça do dia ----------
	private static long dia(ServerWorld m) {
		return m.getServer().getOverworld().getTimeOfDay() / 24000;
	}

	private static net.minecraft.text.Text presa(String id) {
		return Registries.ENTITY_TYPE.get(Identifier.of(id)).getName();
	}

	private static void cacar(PlayerEntity p, ServerWorld m, BlockPos pos) {
		Ficha f = Niveis.de(p);
		if (!f.caca.isEmpty() && f.cacaFalta <= 0) {
			int moedas = 5 + f.nivel / 20, xp = 60 + f.nivel * 8;
			f.caca = "";
			p.getInventory().offerOrDrop(new ItemStack(Loja.item("moeda_alma"), moedas));
			Niveis.darXp(p, xp);
			Niveis.salvar(p);
			Util.avisar(p, "caca.paga", moedas, xp);
			Util.som(m, "ui.toast.challenge_complete", Vec3d.ofCenter(pos), 1.2, 0.6);
			return;
		}
		if (!f.caca.isEmpty()) {
			Util.avisar(p, "caca.falta", presa(f.caca), f.cacaFalta);
			return;
		}
		if (f.cacaDia == dia(m)) {
			Util.avisar(p, "caca.amanha");
			return;
		}
		String[] c = CACAS[p.getRandom().nextInt(CACAS.length)];
		f.caca = c[0];
		f.cacaFalta = Integer.parseInt(c[1]);
		f.cacaDia = dia(m);
		Niveis.salvar(p);
		Util.avisar(p, "caca.nova", presa(f.caca), f.cacaFalta);
		Util.som(m, "item.book.page_turn", Vec3d.ofCenter(pos), 1, 1);
	}

	/** Conta a presa de quem derrotou. */
	public static void derrotou(PlayerEntity p, LivingEntity morto) {
		Ficha f = Niveis.de(p);
		if (f.caca.isEmpty() || f.cacaFalta <= 0 || !Registries.ENTITY_TYPE.getId(morto.getType()).toString().equals(f.caca)) return;
		f.cacaFalta--;
		Niveis.salvar(p);
		if (f.cacaFalta > 0) Util.avisar(p, "caca.falta", presa(f.caca), f.cacaFalta);
		else Util.avisar(p, "caca.pronta");
	}
}
