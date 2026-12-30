package com.swordmasters.equipamento;

import com.swordmasters.Agenda;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.CropBlock;
import net.minecraft.block.NetherWartBlock;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Passivas das ferramentas: área 3x3, veio inteiro, fundir, ímã, cura e sorte. Agachado, quebra um bloco só. */
public final class Mineracao {
	private static final Map<Item, Item> DERRETE = Map.ofEntries(Map.entry(Items.RAW_IRON, Items.IRON_INGOT), Map.entry(Items.RAW_GOLD, Items.GOLD_INGOT), Map.entry(Items.RAW_COPPER, Items.COPPER_INGOT),
			Map.entry(Items.ANCIENT_DEBRIS, Items.NETHERITE_SCRAP), Map.entry(Items.COBBLESTONE, Items.STONE), Map.entry(Items.COBBLED_DEEPSLATE, Items.DEEPSLATE), Map.entry(Items.NETHERRACK, Items.NETHER_BRICK),
			Map.entry(Items.SAND, Items.GLASS), Map.entry(Items.RED_SAND, Items.GLASS), Map.entry(Items.CLAY_BALL, Items.BRICK), Map.entry(Items.POTATO, Items.BAKED_POTATO));
	private static final Item[] TESOUROS = {Items.EMERALD, Items.DIAMOND, Items.GOLD_INGOT, Items.IRON_INGOT, Items.LAPIS_LAZULI, Items.ENDER_PEARL};
	private static boolean quebrando;

	private Mineracao() {}

	public static void registrar() {
		PlayerBlockBreakEvents.AFTER.register((m, p, pos, estado, be) -> {
			if (m instanceof ServerWorld s && !quebrando) aoQuebrar(s, p, pos, estado);
		});
		UseBlockCallback.EVENT.register((p, m, mao, hit) -> {
			ItemStack s = p.getStackInHand(mao);
			var f = Equipamentos.PASSIVAS.get(s.getItem());
			if (f == null || !f.qual().equals("enxada") || p.isSpectator()) return ActionResult.PASS;
			if (!madura(m.getBlockState(hit.getBlockPos()))) return ActionResult.PASS;
			if (m instanceof ServerWorld w) colher(w, p, s, f, hit.getBlockPos());
			return ActionResult.success(m.isClient);
		});
	}

	private static TagKey<Block> tag(String qual) {
		return switch (qual) {
			case "picareta" -> BlockTags.PICKAXE_MINEABLE;
			case "machado" -> BlockTags.AXE_MINEABLE;
			case "pa" -> BlockTags.SHOVEL_MINEABLE;
			default -> BlockTags.HOE_MINEABLE;
		};
	}

	private static String grupo(BlockState e) {
		return Registries.BLOCK.getId(e.getBlock()).getPath().replace("deepslate_", "").replace("_profundo", "");
	}

	private static boolean veio(String qual, BlockState e) {
		String n = grupo(e);
		return switch (qual) {
			case "picareta" -> n.endsWith("_ore") || n.equals("ancient_debris") || n.startsWith("minerio_");
			case "machado" -> e.isIn(BlockTags.LOGS);
			case "pa" -> List.of("clay", "gravel", "sand", "red_sand", "soul_sand", "soul_soil", "mud", "snow").contains(n);
			default -> false;
		};
	}

	private static void aoQuebrar(ServerWorld m, PlayerEntity p, BlockPos pos, BlockState estado) {
		ItemStack s = p.getMainHandStack();
		var f = Equipamentos.PASSIVAS.get(s.getItem());
		if (f == null || p.isCreative() || !estado.isIn(tag(f.qual()))) return;
		if (f.tem("poupa") > 0 && s.getDamage() > 0 && p.getRandom().nextFloat() < f.tem("poupa")) s.setDamage(s.getDamage() - 1);
		if (f.tem("cura") > 0 && p.getRandom().nextFloat() < 0.3f) p.heal(1);
		if (f.tem("dobro") > 0) {
			if (f.qual().equals("picareta") && veio("picareta", estado) && p.getRandom().nextFloat() < f.tem("dobro"))
				for (ItemStack d : Block.getDroppedStacks(estado, m, pos, null, p, s)) if (d.getItem() != estado.getBlock().asItem()) soltar(m, p, f, pos, d);
			if (!f.qual().equals("picareta") && p.getRandom().nextFloat() < 0.03f) Block.dropStack(m, pos, new ItemStack(TESOUROS[p.getRandom().nextInt(TESOUROS.length)]));
		}
		if (f.tem("ima") > 0 || f.tem("derrete") > 0) Agenda.depois(1, () -> recolher(m, p, f, pos));
		if (p.isSneaking()) return;
		List<BlockPos> mais = new ArrayList<>();
		int max = f.tem("veio") > 0 ? (int) f.tem("veio") : f.tem("area") > 0 && f.qual().equals("machado") ? 64 : 0;
		if (max > 0 && veio(f.qual(), estado)) mais = vizinhos(m, pos, estado, max);
		else if (f.tem("area") > 0 && !f.qual().equals("machado")) mais = area(m, p, pos, f.qual());
		quebrando = true;
		try {
			for (BlockPos q : mais) {
				if (s.isEmpty() || s.getDamage() >= s.getMaxDamage() - 2) break; // nunca quebra a ferramenta no meio do veio
				BlockState e = m.getBlockState(q);
				if (!m.canPlayerModifyAt(p, q) || !PlayerBlockBreakEvents.BEFORE.invoker().beforeBlockBreak(m, p, q, e, m.getBlockEntity(q))) continue;
				List<ItemStack> caiu = p.canHarvest(e) ? Block.getDroppedStacks(e, m, q, null, p, s) : List.of();
				m.breakBlock(q, false, p);
				for (ItemStack d : caiu) soltar(m, p, f, q, d);
				e.onStacksDropped(m, q, s, true);
				if (p.getRandom().nextFloat() >= f.tem("poupa")) s.damage(1, p, EquipmentSlot.MAINHAND);
			}
		} finally {
			quebrando = false;
		}
	}

	private static List<BlockPos> area(ServerWorld m, PlayerEntity p, BlockPos c, String qual) {
		Vec3d v = p.getRotationVector();
		double x = Math.abs(v.x), y = Math.abs(v.y), z = Math.abs(v.z);
		List<BlockPos> l = new ArrayList<>();
		for (int a = -1; a <= 1; a++)
			for (int b = -1; b <= 1; b++) {
				if (a == 0 && b == 0) continue;
				BlockPos q = y > 0.7 ? c.add(a, 0, b) : x > z ? c.add(0, a, b) : c.add(a, b, 0);
				BlockState e = m.getBlockState(q);
				float dureza = e.getHardness(m, q);
				if (e.isIn(tag(qual)) && dureza >= 0 && dureza < 30 && m.getBlockEntity(q) == null) l.add(q);
			}
		return l;
	}

	private static List<BlockPos> vizinhos(ServerWorld m, BlockPos c, BlockState estado, int max) {
		String alvo = grupo(estado);
		Set<BlockPos> vistos = new HashSet<>(Set.of(c));
		ArrayDeque<BlockPos> fila = new ArrayDeque<>(List.of(c));
		List<BlockPos> l = new ArrayList<>();
		while (!fila.isEmpty() && l.size() < max)
			for (BlockPos q : BlockPos.iterateOutwards(fila.poll(), 1, 1, 1)) {
				BlockPos i = q.toImmutable();
				if (l.size() >= max || !vistos.add(i) || !grupo(m.getBlockState(i)).equals(alvo)) continue;
				l.add(i);
				fila.add(i);
			}
		return l;
	}

	private static ItemStack transformar(PlayerEntity p, Equipamentos.Ferramenta f, ItemStack s) {
		if (f.tem("derrete") <= 0) return s;
		if (f.qual().equals("machado")) return p.isSneaking() && Block.getBlockFromItem(s.getItem()).getDefaultState().isIn(BlockTags.LOGS) ? new ItemStack(Items.CHARCOAL, s.getCount()) : s;
		Item i = DERRETE.get(s.getItem());
		return i == null ? s : new ItemStack(i, s.getCount());
	}

	private static void soltar(ServerWorld m, PlayerEntity p, Equipamentos.Ferramenta f, BlockPos pos, ItemStack s) {
		Vec3d v = f.tem("ima") > 0 ? p.getPos().add(0, 0.4, 0) : Vec3d.ofCenter(pos);
		ItemEntity e = new ItemEntity(m, v.x, v.y, v.z, transformar(p, f, s));
		if (f.tem("ima") <= 0) e.setToDefaultPickupDelay();
		m.spawnEntity(e);
	}

	private static void recolher(ServerWorld m, PlayerEntity p, Equipamentos.Ferramenta f, BlockPos pos) {
		for (ItemEntity e : m.getEntitiesByClass(ItemEntity.class, new Box(pos).expand(0.7), e -> e.isAlive() && e.age < 10)) {
			e.setStack(transformar(p, f, e.getStack()));
			if (f.tem("ima") > 0) {
				e.setPosition(p.getX(), p.getY() + 0.4, p.getZ());
				e.setPickupDelay(0);
			}
		}
	}

	private static boolean madura(BlockState e) {
		return e.getBlock() instanceof CropBlock c && c.isMature(e) || e.getBlock() instanceof NetherWartBlock && e.get(NetherWartBlock.AGE) == 3;
	}

	/** Colhe em volta e já deixa replantado. */
	private static void colher(ServerWorld m, PlayerEntity p, ItemStack s, Equipamentos.Ferramenta f, BlockPos c) {
		int r = p.isSneaking() ? 0 : f.tem("area") > 0 || f.tem("veio") > 0 ? 2 : 1;
		for (BlockPos q : BlockPos.iterate(c.add(-r, 0, -r), c.add(r, 0, r))) {
			BlockState e = m.getBlockState(q);
			if (!madura(e)) continue;
			List<ItemStack> l = new ArrayList<>(Block.getDroppedStacks(e, m, q, null, p, s));
			Item semente = e.getBlock().getPickStack(m, q, e).getItem();
			for (ItemStack d : l) if (d.isOf(semente)) {
				d.decrement(1);
				break;
			}
			m.setBlockState(q, e.getBlock().getDefaultState());
			int vezes = p.getRandom().nextFloat() < f.tem("dobro") ? 2 : 1;
			for (ItemStack d : l) if (!d.isEmpty()) for (int i = 0; i < vezes; i++) soltar(m, p, f, q, d.copy());
			if (f.tem("cura") > 0) p.heal(0.5f);
			s.damage(1, p, EquipmentSlot.MAINHAND);
		}
		m.playSound(null, c, net.minecraft.sound.SoundEvents.BLOCK_CROP_BREAK, net.minecraft.sound.SoundCategory.BLOCKS, 1, 1);
	}

	/** Efeitos enquanto a ferramenta está na mão. */
	public static void cuidar(PlayerEntity p) {
		var f = Equipamentos.PASSIVAS.get(p.getMainHandStack().getItem());
		if (f == null) return;
		if (f.tem("pressa") > 0) efeito(p, StatusEffects.HASTE, 30, (int) f.tem("pressa") - 1);
		if (f.tem("visao") > 0) efeito(p, StatusEffects.NIGHT_VISION, 300, 0);
		if (f.tem("agua") > 0 && p.isTouchingWater()) efeito(p, StatusEffects.CONDUIT_POWER, 40, 1);
	}

	private static void efeito(LivingEntity p, net.minecraft.registry.entry.RegistryEntry<net.minecraft.entity.effect.StatusEffect> id, int t, int n) {
		p.addStatusEffect(new StatusEffectInstance(id, t, n, true, false, true));
	}
}
