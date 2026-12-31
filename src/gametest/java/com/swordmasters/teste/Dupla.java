package com.swordmasters.teste;

import com.swordmasters.monstro.Tita;
import com.swordmasters.mundo.Despertar;
import com.swordmasters.Agenda;
import com.swordmasters.SwordMasters;
import com.swordmasters.monstro.Monstro;
import com.swordmasters.mundo.Duelo;
import com.swordmasters.mundo.Eventos;
import com.swordmasters.mundo.Masmorra;
import com.swordmasters.mundo.RedeasItem;
import com.swordmasters.nivel.Niveis;
import com.swordmasters.vila.Clas;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/** O roteiro de um servidor com dois jogos abertos de verdade, Ana e Bento. Só roda com -Dswordmasters.dupla=servidor. */
public class Dupla implements ModInitializer {
	private int t = -1;
	private final float[] x = new float[4];
	private Vec3d de;
	private Monstro chefe;

	@Override
	public void onInitialize() {
		if (!"servidor".equals(System.getProperty("swordmasters.dupla"))) return;
		ServerTickEvents.END_SERVER_TICK.register(s -> {
			ServerPlayerEntity a = s.getPlayerManager().getPlayer("Ana"), b = s.getPlayerManager().getPlayer("Bento");
			if (t < 0) {
				if (a == null || b == null || a.age < 200 || b.age < 200) return;
				System.out.println("DUPLA os dois entraram");
			}
			t++;
			try {
				passo(s, a, b);
			} catch (Throwable e) {
				System.out.println("DUPLA falhou no tick " + t + ": " + e);
				e.printStackTrace();
				fim(s);
			}
		});
	}

	private static void certo(String o, boolean v, Object... n) {
		System.out.println("DUPLA " + (v ? "certo " : "ERRADO ") + o + " " + java.util.Arrays.toString(n));
	}

	/** Uma ordem para um dos jogos, pela conversa. */
	private static void manda(ServerPlayerEntity p, String o) {
		if (p != null) p.sendMessage(Text.literal("DUPLA " + o), false);
	}

	private static Item item(String n) {
		return Registries.ITEM.get(SwordMasters.id(n));
	}

	private static int moedas(ServerPlayerEntity p) {
		return p.getInventory().count(item("moeda_alma"));
	}

	private static java.util.List<Monstro> reflexos(ServerPlayerEntity p) {
		return p.getServerWorld().getEntitiesByClass(Monstro.class, p.getBoundingBox().expand(40), e -> e.isAlive() && e.especie.id().equals("reflexo"));
	}

	private void fim(MinecraftServer s) {
		s.getPlayerManager().getPlayerList().forEach(p -> manda(p, "sair"));
		t = 1_000_000;
		Agenda.depois(60, () -> s.stop(false));
	}

	private net.minecraft.entity.mob.HuskEntity agressor;
	private boolean aparou;

	private void passo(MinecraftServer s, ServerPlayerEntity a, ServerPlayerEntity b) {
		ServerWorld m = s.getOverworld();
		// os slimes do mundo plano nascem antes de o teste começar
		if (t < 1290 && t % 20 == 1 && a != null) for (var e : m.getEntitiesByClass(net.minecraft.entity.mob.MobEntity.class, a.getBoundingBox().expand(90), e -> e instanceof net.minecraft.entity.mob.Monster && !(e instanceof Monstro x && com.swordmasters.monstro.Monstros.aliado(x.especie.id())))) e.discard();
		switch (t) {
			case 1 -> {
				m.setTimeOfDay(3000);
				com.swordmasters.Config.trocar("eventos", 0);
				m.getGameRules().get(net.minecraft.world.GameRules.DO_MOB_SPAWNING).set(false, s);
				m.getGameRules().get(net.minecraft.world.GameRules.DO_DAYLIGHT_CYCLE).set(false, s);
				int y = m.getTopY(net.minecraft.world.Heightmap.Type.MOTION_BLOCKING, 0, 0);
				for (ServerPlayerEntity p : new ServerPlayerEntity[]{a, b}) {
					p.changeGameMode(net.minecraft.world.GameMode.SURVIVAL);
					p.teleport(m, p == a ? 0.5 : 4.5, y, 0.5, p == a ? -90 : 90, 0);
					Niveis.de(p).nivel = 80;
					Niveis.de(p).classe = p == a ? "guerreiro" : "arqueira";
					Niveis.salvar(p);
					p.giveItemStack(new ItemStack(item("moeda_alma"), 40));
					for (var q : new Object[][]{{EquipmentSlot.HEAD, "elmo"}, {EquipmentSlot.CHEST, "peitoral"}, {EquipmentSlot.LEGS, "calcas"}, {EquipmentSlot.FEET, "botas"}})
						p.equipStack((EquipmentSlot) q[0], new ItemStack(item("traje_" + q[1] + "_" + Niveis.de(p).classe)));
					p.getInventory().selectedSlot = 0;
				}
				a.equipStack(EquipmentSlot.MAINHAND, new ItemStack(item("espada_fogo_3")));
				b.equipStack(EquipmentSlot.MAINHAND, new ItemStack(item("vendaval_3")));
			}
			case 60 -> {
				manda(a, "foto 1-ana-ve-bento");
				manda(b, "foto 1-bento-ve-ana");
			}
			// ---- clã, pelos pacotes do painel
			case 100 -> manda(a, "pede criar Dupla");
			case 120 -> manda(a, "pede convidar Bento");
			case 140 -> manda(b, "pede entrar " + (Clas.de(a) == null ? "?" : Clas.de(a).getName()));
			case 170 -> {
				certo("clã com os dois", Clas.de(a) != null && Clas.de(a) == Clas.de(b));
				x[0] = b.getHealth();
				manda(a, "ataca 1");
			}
			case 230 -> {
				manda(a, "ataca 0");
				certo("amigos de clã não se ferem", b.getHealth() >= x[0], x[0], b.getHealth());
				Duelo.abrir(a, "Bento");
			}
			case 270 -> manda(a, "foto 2-ana-tela-do-duelo");
			case 290 -> manda(a, "pede duelo:desafiar 10 Bento");
			case 310 -> {
				manda(a, "fecha");
				Duelo.abrir(b, "");
			}
			case 350 -> manda(b, "foto 2-bento-recebe-convite");
			case 370 -> {
				x[0] = moedas(a) + moedas(b);
				manda(b, "comando duelo aceitar");
			}
			case 390 -> {
				manda(b, "fecha");
				certo("o duelo começou", Duelo.fase(a) == Duelo.CONTAGEM && Duelo.fase(b) == Duelo.CONTAGEM && moedas(a) + moedas(b) <= x[0] - 10, Duelo.fase(a), x[0], moedas(a), moedas(b));
			}
			case 450 -> {
				manda(a, "foto 3-ana-na-jaula");
				manda(b, "foto 3-bento-na-jaula");
			}
			case 520 -> {
				certo("a luta abriu", Duelo.fase(a) == Duelo.LUTA, Duelo.fase(a));
				Vec3d q = b.getPos();
				a.teleport(a.getServerWorld(), q.x - 2.2, q.y, q.z, -90, 0);
				x[1] = b.getHealth();
			}
			case 540 -> manda(a, "ataca 1");
			case 600 -> {
				certo("os golpes chegam no rival", b.getHealth() < x[1] || Duelo.fase(a) != Duelo.LUTA, x[1], b.getHealth());
				Masmorra.entrar(a, 1);
				Masmorra.sair(a, null);
				certo("não dá para abrir a masmorra no meio do duelo", !Masmorra.dentro(a) && Duelo.fase(a) == Duelo.LUTA && a.getServerWorld().getRegistryKey() == Masmorra.MUNDO, Masmorra.dentro(a), Duelo.fase(a));
				manda(a, "foto 4-ana-lutando");
				manda(b, "foto 4-bento-lutando");
			}
			case 640 -> manda(b, "habilidade 0");
			case 900 -> {
				manda(a, "ataca 0");
				certo("a luta ainda corre", Duelo.fase(a) == Duelo.LUTA, a.getHealth(), b.getHealth());
				x[0] = moedas(a);
				manda(b, "comando duelo desistir");
			}
			case 920 -> {
				certo("quem desiste perde e a vencedora leva a aposta", moedas(a) - x[0] >= 20 && Duelo.nota(s, a.getUuid()).vitorias == 1 && Duelo.nota(s, b.getUuid()).derrotas == 1, x[0], moedas(a));
				manda(a, "foto 5-ana-venceu");
				manda(b, "foto 5-bento-perdeu");
			}
			case 1060 -> certo("os dois voltaram", a.getServerWorld() == m && b.getServerWorld() == m && a.isAlive() && b.isAlive() && a.distanceTo(b) < 12, a.getPos(), b.getPos());
			// ---- montaria: um anda, o outro vê
			case 1100 -> {
				de = a.getPos();
				RedeasItem.chamar(a, m, "lobo");
			}
			case 1130 -> manda(a, "anda 1");
			case 1160 -> {
				manda(a, "anda 0");
			}
			case 1190 -> {
				certo("a montaria andou", a.hasVehicle() && a.getPos().distanceTo(de) > 5, a.getPos().distanceTo(de));
				b.teleport(m, a.getX() + 5, a.getY(), a.getZ() + 3, 0, 0);
			}
			case 1220 -> {
				manda(b, "olha Ana");
				manda(b, "onde Ana " + a.getX() + " " + a.getZ());
			}
			case 1240 -> manda(b, "foto 6-bento-ve-ana-no-lobo");
			case 1270 -> a.stopRiding();
			// ---- chefe em dupla: os dois ganham XP
			case 1300 -> {
				Eventos.comecar(m, Eventos.Tipo.ECLIPSE, a);
				BlockPos q = a.getBlockPos().add(8, 0, 8);
				chefe = Eventos.sombra(m, new BlockPos(q.getX(), m.getTopY(net.minecraft.world.Heightmap.Type.MOTION_BLOCKING, q.getX(), q.getZ()), q.getZ()), "mestre");
				a.setInvulnerable(true);
				b.setInvulnerable(true);
				x[2] = Niveis.de(a).nivel * 100000f + Niveis.de(a).xp;
				x[3] = Niveis.de(b).nivel * 100000f + Niveis.de(b).xp;
			}
			case 1380 -> {
				manda(a, "olha chefe");
				manda(b, "olha chefe");
			}
			case 1400 -> {
				manda(a, "foto 7-ana-eclipse");
				manda(b, "foto 7-bento-eclipse");
			}
			case 1440 -> {
				for (ServerPlayerEntity p : new ServerPlayerEntity[]{a, b}) {
					chefe.timeUntilRegen = 0;
					chefe.damage(p.getDamageSources().playerAttack(p), p == a ? 50 : 9_000_000);
				}
			}
			case 1540 -> {
				certo("os dois ganharam XP do chefe", Niveis.de(a).nivel * 100000f + Niveis.de(a).xp > x[2] && Niveis.de(b).nivel * 100000f + Niveis.de(b).xp > x[3], chefe.isAlive());
				Eventos.acabar(m, true);
				a.setInvulnerable(false);
				b.setInvulnerable(false);
				a.setHealth(a.getMaxHealth());
				b.setHealth(b.getMaxHealth());
				a.giveItemStack(new ItemStack(Masmorra.chave));
				b.giveItemStack(new ItemStack(Masmorra.chave));
				Vec3d q = a.getPos();
				b.teleport(m, q.x + 2, q.y, q.z, 0, 0);
			}
			case 1570 -> manda(a, "acao masmorra 1 0");
			case 1660 -> {
				certo("os dois na masmorra", Masmorra.dentro(a) && Masmorra.dentro(b), Masmorra.dentro(a), Masmorra.dentro(b));
				manda(a, "foto 8-ana-masmorra");
				manda(b, "foto 8-bento-masmorra");
			}
			case 1700 -> {
				// sai com o machado ainda no ar e um prêmio no chão da arena
				int livre = a.getInventory().getEmptySlot();
				a.getInventory().setStack(livre, new ItemStack(Registries.ITEM.get(SwordMasters.id("lua_errante"))));
				com.swordmasters.lendario.TridenteLancado.lancar(a, a.getServerWorld(), a.getInventory().getStack(livre));
				var estrela = new net.minecraft.entity.ItemEntity(b.getServerWorld(), b.getX(), b.getY() + 0.2, b.getZ(), new ItemStack(net.minecraft.item.Items.NETHER_STAR));
				estrela.setPickupDelay(32767);
				b.getServerWorld().spawnEntity(estrela);
				manda(a, "acao masmorra 0 2");
				manda(b, "acao masmorra 0 2");
			}
			case 1760 -> {
				certo("saíram da masmorra", a.getServerWorld().getRegistryKey() == World.OVERWORLD && b.getServerWorld().getRegistryKey() == World.OVERWORLD);
				int luas = a.getInventory().count(Registries.ITEM.get(SwordMasters.id("lua_errante"))), estrelas = a.getInventory().count(net.minecraft.item.Items.NETHER_STAR) + b.getInventory().count(net.minecraft.item.Items.NETHER_STAR);
				certo("o machado no ar e o prêmio do chão vieram junto", luas == 1 && estrelas == 1, luas, estrelas);
				for (ServerPlayerEntity p : new ServerPlayerEntity[]{a, b}) {
					Niveis.de(p).nivel = Math.max(95, Niveis.de(p).nivel);
					Niveis.de(p).historia = 5;
					Niveis.de(p).histEtapa = 0;
					Niveis.salvar(p);
				}
				manda(a, "acao historia 0 0");
			}
			// ---- campanha em dupla: cada um com o seu reflexo
			case 1900 -> {
				certo("os dois no Espelho", com.swordmasters.mundo.Historia.dentro(a) && com.swordmasters.mundo.Historia.dentro(b) && Niveis.de(a).histEtapa == 1 && Niveis.de(b).histEtapa == 1, java.util.Arrays.toString(com.swordmasters.mundo.Historia.estado(b)));
				a.setInvulnerable(true);
				b.setInvulnerable(true);
				manda(a, "foto 9-ana-espelho");
				manda(b, "foto 9-bento-espelho");
			}
			case 1930 -> {
				var l = reflexos(a);
				certo("um reflexo para cada um", l.size() == 2, l.stream().map(e -> e.getName().getString()).toList());
				for (Monstro e : l) if (e.getName().getString().contains("Ana")) {
					float v = e.getHealth();
					e.timeUntilRegen = 0;
					e.damage(b.getDamageSources().playerAttack(b), 40);
					float d1 = v - e.getHealth();
					v = e.getHealth();
					e.timeUntilRegen = 0;
					e.damage(a.getDamageSources().playerAttack(a), 40);
					certo("só o dono fere o próprio reflexo", v - e.getHealth() > d1 * 3, d1, v - e.getHealth());
				}
			}
			case 1960, 1990 -> {
				for (Monstro e : reflexos(a)) for (ServerPlayerEntity p : new ServerPlayerEntity[]{a, b}) {
					e.timeUntilRegen = 0;
					e.damage(p.getDamageSources().playerAttack(p), 9e7f);
				}
			}
			case 2040 -> certo("os dois terminaram o capítulo", Niveis.de(a).histEtapa == 2 && Niveis.de(b).histEtapa == 2, Niveis.de(a).histEtapa, Niveis.de(b).histEtapa);
			case 2180 -> {
				manda(a, "foto 10-ana-iris");
				manda(b, "foto 10-bento-iris");
			}
			case 2220 -> {
				certo("voltaram do Espelho", a.getServerWorld() == m && b.getServerWorld() == m, a.getPos());
				a.setInvulnerable(false);
				b.setInvulnerable(false);
				manda(a, "fecha");
				manda(b, "fecha");
			}
			// ---- 6.2: a Fortaleza é do clã inteiro
			case 2230 -> {
				BlockPos c = new BlockPos(3000, 120, 3000);
				for (BlockPos q : BlockPos.iterate(c.add(-24, -1, -24), c.add(24, -1, 24))) m.setBlockState(q, net.minecraft.block.Blocks.GRASS_BLOCK.getDefaultState(), 2);
				Vec3d antes = a.getPos();
				a.changeGameMode(net.minecraft.world.GameMode.CREATIVE); // no criativo a obra não cobra
				var f = com.swordmasters.mundo.AjudaFortaleza.erguer(m, c, a, 2);
				a.changeGameMode(net.minecraft.world.GameMode.SURVIVAL);
				a.teleport(m, antes.x, antes.y, antes.z, 0, 0);
				b.teleport(m, antes.x + 2, antes.y, antes.z, 0, 0);
				certo("a Fortaleza da Ana é também do Bento", f != null && f.nivel == 2 && com.swordmasters.mundo.Fortaleza.da(b) == f);
			}
			// ---- 6.5: o Titã, com os dois na mesma luta
			case 2260 -> {
				Niveis.de(a).nivel = Niveis.de(b).nivel = 130;
				Niveis.salvar(a);
				Niveis.salvar(b);
				a.equipStack(net.minecraft.entity.EquipmentSlot.MAINHAND, new ItemStack(item("quebra_eras")));
				b.equipStack(net.minecraft.entity.EquipmentSlot.MAINHAND, new ItemStack(item("oitava_lamina")));
				a.setInvulnerable(true);
				b.setInvulnerable(true);
				certo("o berrante levou os dois", Despertar.entrar(a) && Despertar.dentro(a) && Despertar.dentro(b));
			}
			case 2350 -> manda(b, "foto 11-bento-tita-sobe");
			case 2420 -> {
				Tita x = Despertar.tita(a);
				Vec3d q = x.parte(1).getPos();
				a.teleport(a.getServerWorld(), q.x, x.getY() + Tita.CHAO, q.z + 4, 180, 0);
				manda(a, "soca");
				manda(b, "olha Punho");
			}
			case 2450 -> {
				Tita x = Despertar.tita(a);
				certo("a Ana acertou o punho clicando nele", x.parte(1).getHealth() < x.parte(1).getMaxHealth(), x.parte(1).getHealth(), x.parte(1).getMaxHealth());
				manda(a, "foto 11-ana-punho");
				manda(b, "foto 11-bento-punho");
			}
			case 2470 -> {
				Tita x = Despertar.tita(a);
				com.swordmasters.monstro.AjudaChefe.quebrar(x, -1);
				com.swordmasters.monstro.AjudaChefe.quebrar(x, 1);
				Vec3d q = x.getPos();
				a.teleport(a.getServerWorld(), q.x, q.y + Tita.CHAO, q.z + 13, 180, 0);
				b.teleport(b.getServerWorld(), q.x + 5, q.y + Tita.CHAO, q.z + 18, 165, -10);
			}
			case 2510 -> {
				manda(a, "soca");
				manda(b, "foto 12-bento-nucleo");
			}
			case 2540 -> {
				Tita x = Despertar.tita(a);
				certo("a Ana acertou o núcleo clicando nele", x.getHealth() < x.getMaxHealth(), x.getHealth(), x.getMaxHealth(), x.parte(0));
				for (ServerPlayerEntity p : new ServerPlayerEntity[]{b, a}) {
					x.timeUntilRegen = 0;
					x.damage(p.getDamageSources().playerAttack(p), 1e7f);
				}
				certo("o Titã caiu", x.isDead(), x.getHealth());
			}
			case 2600 -> {
				manda(a, "foto 13-ana-tita-cai");
				certo("os dois levaram o prêmio", Niveis.de(a).fez.contains("tita_eras") && Niveis.de(b).fez.contains("tita_eras") && b.getInventory().count(item("coracao_eras")) >= 2, a.getInventory().count(item("coracao_eras")), b.getInventory().count(item("coracao_eras")));
			}
			case 2900 -> {
				certo("os dois voltaram do abismo", a.getServerWorld() == m && b.getServerWorld() == m, a.getPos());
				a.setInvulnerable(false);
				b.setInvulnerable(false);
			}
			// ---- a guarda com a tecla: o servidor segura, o outro vê, e na hora exata nada passa
			case 2940 -> {
				var f = Niveis.de(a);
				f.classe = f.segunda = "";
				Niveis.salvar(a);
				a.setStackInHand(net.minecraft.util.Hand.MAIN_HAND, new ItemStack(item("espada_raio_3")));
				BlockPos c = a.getBlockPos().up(30);
				for (BlockPos q : BlockPos.iterate(c.add(-5, -1, -5), c.add(5, -1, 5))) m.setBlockState(q, net.minecraft.block.Blocks.STONE.getDefaultState());
				a.teleport(m, c.getX() + 0.5, c.getY(), c.getZ() + 0.5, 0, 0);
				b.teleport(m, c.getX() + 3.5, c.getY(), c.getZ() + 0.5, 90, 0);
				agressor = net.minecraft.entity.EntityType.HUSK.create(m);
				agressor.setAiDisabled(true);
				agressor.refreshPositionAndAngles(c.getX() + 0.5, c.getY(), c.getZ() + 2.5, 180, 0);
				m.spawnEntity(agressor);
			}
			case 2980 -> manda(a, "guarda 1");
			case 3000 -> {
				manda(b, "ve-guarda");
				manda(b, "foto 14-bento-ve-a-guarda");
				a.setHealth(a.getMaxHealth());
				a.timeUntilRegen = 0;
				a.damage(a.getDamageSources().mobAttack(agressor), 6);
				certo("a tecla ergue a guarda e ela segura o golpe", com.swordmasters.Guarda.erguida(a) && com.swordmasters.Guarda.firmeza(a) < 100, com.swordmasters.Guarda.firmeza(a), a.getHealth(), a.getMaxHealth());
			}
			case 3010 -> manda(a, "guarda 0");
			case 3040 -> {
				certo("soltar a tecla baixa a guarda", !com.swordmasters.Guarda.erguida(a));
				manda(a, "guarda 1");
			}
			case 3041, 3042, 3043, 3044, 3045, 3046, 3047, 3048 -> {
				if (aparou || !com.swordmasters.Guarda.erguida(a)) return;
				aparou = true;
				a.setHealth(a.getMaxHealth());
				a.timeUntilRegen = 0;
				boolean entrou = a.damage(a.getDamageSources().mobAttack(agressor), 6);
				certo("na hora exata, o aparo não deixa passar nada", !entrou && a.getHealth() == a.getMaxHealth(), entrou, a.getHealth());
				manda(a, "foto 15-ana-apara");
			}
			case 3060 -> {
				certo("o aparo aconteceu e atordoou", aparou && com.swordmasters.Atordoar.tonto(agressor), aparou);
				manda(a, "guarda 0");
				agressor.discard();
				a.setStackInHand(net.minecraft.util.Hand.MAIN_HAND, new ItemStack(net.minecraft.item.Items.IRON_AXE));
				aparou = false;
				a.teleport(m, a.getX(), a.getY(), a.getZ(), -90, 0); // de frente para o Bento
			}
			// com um machado de ferro, contra o outro jogador
			case 3085 -> manda(a, "guarda 1");
			case 3086, 3087, 3088, 3089, 3090, 3091, 3092, 3093, 3094 -> {
				if (aparou || !com.swordmasters.Guarda.erguida(a)) return;
				aparou = true;
				a.setHealth(a.getMaxHealth());
				a.timeUntilRegen = 0;
				b.removeStatusEffect(com.swordmasters.Atordoar.FIRME);
				var time = com.swordmasters.vila.Clas.de(a); // são do mesmo clã: sem isto o golpe nem chega
				if (time != null) time.setFriendlyFireAllowed(true);
				boolean entrou = a.damage(a.getDamageSources().playerAttack(b), 6);
				if (time != null) time.setFriendlyFireAllowed(false);
				certo("o machado de ferro apara o outro jogador e o atordoa", !entrou && com.swordmasters.Atordoar.tonto(b), entrou, a.getHealth());
			}
			case 3125 -> {
				certo("o aparo com machado aconteceu, e o atordoamento passou", aparou && !com.swordmasters.Atordoar.tonto(b), aparou);
				manda(a, "guarda 0");
				BlockPos c = a.getBlockPos().down(30);
				a.teleport(m, c.getX() + 0.5, c.getY(), c.getZ() + 0.5, 0, 0);
				b.teleport(m, c.getX() + 2.5, c.getY(), c.getZ() + 0.5, 90, 0);
			}
			// ---- o Pacto de Dupla: um clica no outro, os dois fazem a missão, os dois ganham
			case 3130 -> {
				b.setStackInHand(net.minecraft.util.Hand.MAIN_HAND, new ItemStack(item("espada_gelo_3")));
				com.swordmasters.mundo.Pacto.tocar(a, b);
				certo("um clique só não faz o pacto, e quem recebe ganha o item", com.swordmasters.mundo.Pacto.parceiro(a) == null && b.getInventory().count(item("pacto_dupla")) == 1);
				com.swordmasters.mundo.Pacto.tocar(b, a);
				certo("o segundo clique sela o pacto", com.swordmasters.mundo.Pacto.parceiro(a) == b && com.swordmasters.mundo.Pacto.parceiro(b) == a && com.swordmasters.mundo.Pacto.juntos(a, 24) && Niveis.de(a).fez.contains("pacto") && Niveis.de(b).fez.contains("pacto"));
				com.swordmasters.mundo.Pacto.comecar(a, b, "juntos");
				x[0] = a.getInventory().count(item("elo_ouro"));
				x[1] = b.getInventory().count(item("elo_ouro"));
				x[2] = moedas(b);
			}
			case 3140 -> {
				certo("a missão está na tela dos dois", com.swordmasters.mundo.Pacto.tipo(a).equals("juntos") && com.swordmasters.mundo.Pacto.tipo(b).equals("juntos"));
				manda(a, "foto 19-ana-missao-em-dupla");
				manda(b, "foto 19-bento-missao-em-dupla");
			}
			case 3150 -> {
				for (int k = 0; k < 7; k++) {
					var h = net.minecraft.entity.EntityType.HUSK.create(m);
					h.setAiDisabled(true);
					h.refreshPositionAndAngles(a.getX() + 1, a.getY(), a.getZ() + 2, 180, 0);
					m.spawnEntity(h);
					h.setHealth(h.getMaxHealth());
					// o primeiro cai só pela Ana: esse não pode contar
					if (k > 0) {
						h.damage(b.getDamageSources().playerAttack(b), 1);
						h.timeUntilRegen = 0;
					}
					h.damage(a.getDamageSources().playerAttack(a), 9000);
				}
				certo("só conta o monstro em que os dois bateram", com.swordmasters.mundo.Pacto.feito(a) == 6, com.swordmasters.mundo.Pacto.feito(a));
			}
			case 3175 -> {
				certo("a missão em dupla pagou os dois", com.swordmasters.mundo.Pacto.feitas(Niveis.de(a)) == 1 && com.swordmasters.mundo.Pacto.feitas(Niveis.de(b)) == 1 && a.getInventory().count(item("elo_ouro")) > x[0] && b.getInventory().count(item("elo_ouro")) > x[1] && moedas(b) >= x[2] + 4, com.swordmasters.mundo.Pacto.tipo(a), moedas(b) - x[2]);
				manda(b, "foto 20-bento-missao-cumprida");
				BlockPos q = b.getBlockPos().add(60, 0, 0);
				b.teleport(m, q.getX() + 0.5, m.getTopY(net.minecraft.world.Heightmap.Type.MOTION_BLOCKING, q.getX(), q.getZ()), q.getZ() + 0.5, 90, 0);
				a.setInvulnerable(true);
			}
			case 3180 -> {
				certo("longe um do outro, o elo não ajuda", !com.swordmasters.mundo.Pacto.juntos(a, 24));
				com.swordmasters.mundo.Pacto.chamar(a);
			}
			case 3250 -> {
				a.setInvulnerable(false);
				certo("o chamado levou a Ana até o Bento", a.distanceTo(b) < 3, a.distanceTo(b));
			}
			case 3260 -> Duelo.comecar(a, b, 5);
			// ---- quem cai da internet no meio do duelo perde, e o outro volta
			case 3380 -> manda(b, "sair");
			case 3440 -> certo("Bento saiu e a Ana venceu", b == null && Duelo.fase(a) == Duelo.FIM, Duelo.fase(a), moedas(a));
			// ---- o Coliseu: entra, luta, vence, aprende e volta; depois perde e volta inteira
			case 3500 -> {
				var f = Niveis.de(a);
				f.nivel = 30;
				f.fez.removeIf(k -> k.startsWith("col_"));
				Niveis.salvar(a);
				a.setInvulnerable(false);
				a.setStackInHand(net.minecraft.util.Hand.MAIN_HAND, new ItemStack(item("espada_raio_3")));
				com.swordmasters.mundo.Coliseu.agir(a, "lutar", "7 0");
				certo("o último campeão está fechado", !com.swordmasters.mundo.Coliseu.dentro(a));
				com.swordmasters.mundo.Coliseu.agir(a, "lutar", "0 0");
			}
			case 3540 -> {
				certo("entrou no Coliseu", com.swordmasters.mundo.Coliseu.fase(a) == 0 && a.getServerWorld().getRegistryKey() == Masmorra.MUNDO && com.swordmasters.mundo.Coliseu.campeao(a).isAlive(), com.swordmasters.mundo.Coliseu.fase(a));
				manda(a, "olha Brasa");
				manda(a, "foto 16-ana-coliseu");
			}
			case 3700 -> {
				var e = com.swordmasters.mundo.Coliseu.campeao(a);
				certo("o campeão luta de verdade", com.swordmasters.mundo.Coliseu.fase(a) != 1 || a.getHealth() < a.getMaxHealth() || e.distanceTo(a) < 6, a.getHealth(), a.getMaxHealth(), e == null ? -1 : e.distanceTo(a));
				manda(a, "foto 17-ana-luta-com-brasa");
				a.setHealth(a.getMaxHealth());
			}
			case 3730 -> {
				var e = com.swordmasters.mundo.Coliseu.campeao(a);
				x[0] = moedas(a);
				e.setHealth(1);
				for (int k = 0; k < 20 && e.isAlive(); k++) {
					com.swordmasters.mundo.Coliseu.descansar(e);
					e.damage(a.getDamageSources().playerAttack(a), 50);
				}
				certo("venceu, aprendeu a técnica e recebeu as moedas", !e.isAlive() && com.swordmasters.mundo.Coliseu.sabe(a, "guerreiro") && moedas(a) - x[0] == 12, moedas(a) - x[0]);
				manda(a, "foto 18-ana-venceu-coliseu");
			}
			case 3850 -> {
				certo("voltou para casa", a.getServerWorld() == m && !com.swordmasters.mundo.Coliseu.dentro(a) && a.isAlive(), a.getPos());
				com.swordmasters.mundo.Coliseu.agir(a, "lutar", "1 0");
			}
			case 3960 -> {
				var e = com.swordmasters.mundo.Coliseu.campeao(a);
				a.setHealth(1);
				a.timeUntilRegen = 0;
				a.damage(a.getDamageSources().mobAttack(e), 6);
				certo("quem cai perde sem morrer", com.swordmasters.mundo.Coliseu.fase(a) == 2 && a.isAlive() && !com.swordmasters.mundo.Coliseu.sabe(a, "guardiao"), com.swordmasters.mundo.Coliseu.fase(a), a.getHealth());
			}
			case 4090 -> certo("perdendo também volta, com a espada na mão", a.getServerWorld() == m && !com.swordmasters.mundo.Coliseu.dentro(a) && a.getMainHandStack().isOf(item("espada_raio_3")), a.getPos());
			case 4120 -> {
				certo("a Ana voltou para casa", a.getServerWorld() == m && Duelo.fase(a) == -1);
				System.out.println("DUPLA terminou");
				fim(s);
			}
			default -> {}
		}
	}
}
