package com.swordmasters.mundo;

import com.swordmasters.Barra;
import com.swordmasters.Elemento;
import com.swordmasters.Po;
import com.swordmasters.SwordMasters;
import com.swordmasters.Util;
import com.swordmasters.nivel.Niveis;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.MapColor;
import net.minecraft.block.Portal;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.piston.PistonBehavior;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.BlockRotation;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.TeleportTarget;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** O rasgo que leva ao Reino Partido: moldura em pé, de 4 por 5 no mínimo, aceso com um Estilhaço de Fenda. */
public final class PortalReino extends Block implements Portal {
	public static final EnumProperty<Direction.Axis> EIXO = Properties.HORIZONTAL_AXIS;
	/** Os blocos que servem de moldura. */
	public static final TagKey<Block> MOLDURA = TagKey.of(RegistryKeys.BLOCK, SwordMasters.id("moldura_portal"));
	private static final int MAX = 21, DEMORA = 60;
	private static final VoxelShape X = createCuboidShape(0, 0, 6, 16, 16, 10), Z = createCuboidShape(6, 0, 0, 10, 16, 16);
	private static final Map<UUID, Long> AVISADO = new HashMap<>();
	public static PortalReino bloco;

	private PortalReino() {
		super(AbstractBlock.Settings.create().mapColor(MapColor.PURPLE).noCollision().strength(-1).sounds(BlockSoundGroup.GLASS).luminance(s -> 11).dropsNothing().pistonBehavior(PistonBehavior.BLOCK));
		setDefaultState(getDefaultState().with(EIXO, Direction.Axis.X));
	}

	static void registrar() {
		bloco = Registry.register(Registries.BLOCK, SwordMasters.id("portal_reino"), new PortalReino());
		UseBlockCallback.EVENT.register((p, m, h, hit) -> {
			ItemStack s = p.getStackInHand(h);
			if (p.isSpectator() || !s.isOf(estilhaco()) || !m.getBlockState(hit.getBlockPos()).isIn(MOLDURA)) return ActionResult.PASS;
			if (m.isClient) return ActionResult.SUCCESS;
			if (m.getRegistryKey() != World.OVERWORLD && m.getRegistryKey() != Reino.MUNDO) Barra.avisar(p, Text.translatable("swordmasters.reino.outro"));
			else if (acender(m, hit.getBlockPos().offset(hit.getSide()))) {
				s.decrementUnlessCreative(1, p);
				Vec3d c = hit.getBlockPos().offset(hit.getSide()).toCenterPos();
				Util.som((ServerWorld) m, "block.end_portal.spawn", c, 1.4, 0.5);
				Util.onda((ServerWorld) m, Elemento.VAZIO, c, 4);
			} else Barra.avisar(p, Text.translatable("swordmasters.reino.moldura"));
			return ActionResult.SUCCESS;
		});
	}

	private static Item estilhaco() {
		return Registries.ITEM.get(SwordMasters.id("estilhaco_fenda"));
	}

	static void limpar() {
		AVISADO.clear();
	}

	// ---------- acender ----------
	/** Preenche a moldura em volta deste ponto; false se ela não fechar. */
	public static boolean acender(World m, BlockPos dentro) {
		return encher(m, dentro, Direction.Axis.X) || encher(m, dentro, Direction.Axis.Z);
	}

	private static boolean vazio(World m, BlockPos q) {
		BlockState s = m.getBlockState(q);
		return s.isAir() || s.isOf(bloco);
	}

	private static boolean encher(World m, BlockPos q, Direction.Axis eixo) {
		if (!vazio(m, q)) return false;
		Direction lado = eixo == Direction.Axis.X ? Direction.EAST : Direction.SOUTH;
		for (int i = 0; vazio(m, q.down()); i++) {
			if (i > MAX) return false;
			q = q.down();
		}
		for (int i = 0; vazio(m, q.offset(lado, -1)); i++) {
			if (i > MAX) return false;
			q = q.offset(lado, -1);
		}
		int largo = 0, alto = 0;
		while (largo <= MAX && vazio(m, q.offset(lado, largo))) largo++;
		while (alto <= MAX && vazio(m, q.up(alto))) alto++;
		if (largo < 2 || largo > MAX || alto < 3 || alto > MAX) return false;
		for (int x = -1; x <= largo; x++) for (int y = -1; y <= alto; y++) {
			boolean fora = x < 0 || x == largo, cima = y < 0 || y == alto;
			if (fora && cima) continue; // as quinas podem ser de qualquer coisa
			BlockPos k = q.offset(lado, x).up(y);
			if (fora || cima ? !m.getBlockState(k).isIn(MOLDURA) : !vazio(m, k)) return false;
		}
		for (int x = 0; x < largo; x++) for (int y = 0; y < alto; y++) m.setBlockState(q.offset(lado, x).up(y), bloco.getDefaultState().with(EIXO, eixo), NOTIFY_LISTENERS | FORCE_STATE);
		return true;
	}

	/** Moldura pronta de 4 por 5, já acesa; q é o canto de dentro, embaixo, a oeste. */
	static void erguer(ServerWorld m, BlockPos q) {
		for (int x = -1; x <= 2; x++) for (int y = -1; y <= 3; y++) {
			boolean fora = x < 0 || x == 2, cima = y < 0 || y == 3;
			String n = fora && cima ? "rocha_entalhada" : "tijolos_partidos";
			m.setBlockState(q.add(x, y, 0), fora || cima ? Reino.BLOCOS.get(n).getDefaultState() : net.minecraft.block.Blocks.AIR.getDefaultState());
		}
		acender(m, q);
	}

	// ---------- o bloco ----------
	@Override
	protected void appendProperties(StateManager.Builder<Block, BlockState> b) {
		b.add(EIXO);
	}

	@Override
	protected VoxelShape getOutlineShape(BlockState s, BlockView m, BlockPos p, ShapeContext c) {
		return s.get(EIXO) == Direction.Axis.X ? X : Z;
	}

	@Override
	protected BlockState rotate(BlockState s, BlockRotation r) {
		return r == BlockRotation.CLOCKWISE_90 || r == BlockRotation.COUNTERCLOCKWISE_90 ? s.cycle(EIXO) : s;
	}

	/** Quebrou a moldura, o rasgo se fecha inteiro. */
	@Override
	protected BlockState getStateForNeighborUpdate(BlockState s, Direction d, BlockState n, WorldAccess m, BlockPos p, BlockPos np) {
		boolean plano = d.getAxis() == Direction.Axis.Y || d.getAxis() == s.get(EIXO);
		return plano && !n.isOf(this) && !n.isIn(MOLDURA) ? net.minecraft.block.Blocks.AIR.getDefaultState() : super.getStateForNeighborUpdate(s, d, n, m, p, np);
	}

	@Override
	public ItemStack getPickStack(net.minecraft.world.WorldView m, BlockPos p, BlockState s) {
		return ItemStack.EMPTY;
	}

	@Override
	protected void onEntityCollision(BlockState s, World m, BlockPos p, Entity e) {
		if (!(e instanceof PlayerEntity j) || !e.canUsePortals(false)) return;
		if (j instanceof ServerPlayerEntity q && m.getRegistryKey() != Reino.MUNDO && Niveis.de(q).nivel < Reino.NIVEL && !q.isCreative() && !q.hasPortalCooldown()) {
			long agora = com.swordmasters.Agenda.agora();
			if (agora - AVISADO.getOrDefault(q.getUuid(), -9999L) > 200) {
				AVISADO.put(q.getUuid(), agora);
				Barra.avisar(q, Text.translatable("swordmasters.reino.fraco.portal").formatted(Formatting.YELLOW));
			}
		}
		e.tryUsePortal(this, p);
	}

	@Override
	public int getPortalDelay(ServerWorld m, Entity e) {
		return e instanceof PlayerEntity p && p.getAbilities().invulnerable ? 1 : DEMORA;
	}

	@Override
	public TeleportTarget createTeleportTarget(ServerWorld m, Entity e, BlockPos p) {
		return e instanceof ServerPlayerEntity q ? Reino.destino(q, p) : null;
	}

	@Override
	public Portal.Effect getPortalEffect() {
		return Portal.Effect.CONFUSION;
	}

	@Override
	public void randomDisplayTick(BlockState s, World m, BlockPos p, Random r) {
		if (r.nextInt(100) == 0) m.playSound(p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5, com.swordmasters.Sons.no(SoundEvents.BLOCK_PORTAL_AMBIENT), SoundCategory.BLOCKS, 0.4f, r.nextFloat() * 0.3f + 1.2f, false);
		boolean x = s.get(EIXO) == Direction.Axis.X;
		for (int i = 0; i < 2; i++) {
			double longe = (r.nextBoolean() ? 1 : -1) * (0.3 + r.nextDouble() * 0.9), a = r.nextDouble() - 0.5, v = -longe * 0.04;
			m.addParticle(Po.de(i == 0 ? "faisca" : "runa", i == 0 ? 0xD8E0FF : 0xB070FF, 0.8f), p.getX() + 0.5 + (x ? a : longe), p.getY() + r.nextDouble(), p.getZ() + 0.5 + (x ? longe : a), x ? 0 : v, 0.01, x ? v : 0);
		}
	}
}
