package com.swordmasters.teste;

import com.swordmasters.SwordMasters;
import com.swordmasters.cliente.PainelScreen;
import com.swordmasters.nivel.Ficha;
import com.swordmasters.nivel.Hab;
import com.swordmasters.nivel.Niveis;
import com.swordmasters.rede.Rede;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.util.ScreenshotRecorder;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.resource.DataConfiguration;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.world.Difficulty;
import net.minecraft.world.GameMode;
import net.minecraft.world.GameRules;
import net.minecraft.world.gen.GeneratorOptions;
import net.minecraft.world.gen.WorldPresets;
import net.minecraft.world.level.LevelInfo;

import java.util.function.Consumer;

/** Abre um mundo, passa por todas as abas e guarda uma foto de cada. */
public class Capturas implements ClientModInitializer {
	private int t = -1;
	private boolean criou;

	private static final String MODO = String.valueOf(System.getenv("SM_MODO"));

	private static Object ler(Object o, String n) throws Exception {
		for (Class<?> c = o.getClass(); c != null; c = c.getSuperclass()) for (var f : c.getDeclaredFields()) if (f.getName().equals(n)) {
			f.setAccessible(true);
			return f.get(o);
		}
		return null;
	}

	private static void vigiar(net.minecraft.server.MinecraftServer s) {
		Thread v = new Thread(() -> {
			try {
				Thread.sleep(25000);
				java.util.Map<String, Integer> pilhas = new java.util.HashMap<>();
				for (int i = 0; i < 6000; i++) {
					StringBuilder b = new StringBuilder();
					for (var e : s.getThread().getStackTrace()) if (!e.getClassName().startsWith("java.")) b.append(" < ").append(e.getClassName().replaceAll(".*\\.", "")).append('.').append(e.getMethodName()).append(':').append(e.getLineNumber());
					String t = b.toString();
					if (t.contains("getChunk") || t.contains("addTicket") || t.contains("sword")) pilhas.merge(t, 1, Integer::sum);
					Thread.sleep(1);
				}
				pilhas.entrySet().stream().sorted((x, y) -> y.getValue() - x.getValue()).limit(25).forEach(e -> System.out.println("PRESO pilha " + e.getValue() + e.getKey()));
				System.out.println("PRESO bilhetes " + String.valueOf(ler(ler(ler(s.getOverworld().getChunkManager(), "chunkLoadingManager"), "ticketManager"), "ticketsByPosition")).replaceAll("(.{1500}).*", "$1"));
				for (var w : s.getWorlds()) {
					Object g = ler(w.getChunkManager(), "chunkLoadingManager");
					for (String n : new String[]{"chunksToUnload", "currentChunkHolders", "unloadedChunks", "loaders", "pendingLoaders", "chunkLoaders"}) {
						Object m = ler(g, n);
						if (m == null) continue;
						System.out.println("PRESO " + w.getRegistryKey().getValue() + " " + n + " " + (m instanceof java.util.Map<?, ?> a ? a.size() : m instanceof java.util.Collection<?> b ? b.size() : -1));
						if (!(m instanceof java.util.Map<?, ?> a)) continue;
						int i = 0;
						for (Object h : a.values()) {
							if (i++ > 12) break;
							StringBuilder b = new StringBuilder("PRESO   " + ((net.minecraft.server.world.ChunkHolder) h).getPos());
							for (Class<?> c = h.getClass(); c != Object.class; c = c.getSuperclass()) for (var f : c.getDeclaredFields()) {
								if (java.lang.reflect.Modifier.isStatic(f.getModifiers())) continue;
								f.setAccessible(true);
								Object x = f.get(h);
								String t = x instanceof java.util.concurrent.atomic.AtomicReferenceArray<?> r ? r.toString().replaceAll("java.util.concurrent.CompletableFuture@[0-9a-f]+", "") : String.valueOf(x);
								b.append(' ').append(f.getName()).append('=').append(t, 0, Math.min(700, t.length()));
							}
							System.out.println(b);
						}
					}
				}
			} catch (Throwable e) {
				System.out.println("PRESO " + e);
			}
			System.out.println("PRESO fim");
			Runtime.getRuntime().halt(0);
		});
		v.setDaemon(true);
		v.start();
	}

	private static void servidor(MinecraftClient mc, Consumer<ServerPlayerEntity> acao) {
		var s = mc.getServer();
		s.execute(() -> acao.accept(s.getPlayerManager().getPlayerList().get(0)));
	}

	private static void foto(MinecraftClient mc, String nome) {
		ScreenshotRecorder.saveScreenshot(mc.runDirectory, nome + ".png", mc.getFramebuffer(), x -> System.out.println("FOTO " + nome));
	}

	private static void aba(MinecraftClient mc, PainelScreen.Aba a, Hab h) {
		PainelScreen.irPara(a, h);
		mc.setScreen(new PainelScreen());
	}

	private static void exige(boolean ok, String o) {
		System.out.println((ok ? "CERTO " : "PAINEL_ERRO ") + o);
	}

	@Override
	public void onInitializeClient() {
		if (!Boolean.getBoolean("swordmasters.capturas")) return;
		ClientTickEvents.END_CLIENT_TICK.register(mc -> {
			if (!criou && mc.currentScreen instanceof TitleScreen && mc.getOverlay() == null) {
				criou = true;
				mc.options.pauseOnLostFocus = false;
				mc.getTutorialManager().setStep(net.minecraft.client.tutorial.TutorialStep.NONE);
				mc.createIntegratedServerLoader().createAndStart("capturas", new LevelInfo("capturas", GameMode.SURVIVAL, false, Difficulty.EASY, true, new GameRules(), DataConfiguration.SAFE_MODE),
						new GeneratorOptions(7, !MODO.startsWith("V") && !MODO.startsWith("Q"), false), WorldPresets::createDemoOptions, mc.currentScreen);
			}
			if (mc.player == null || mc.world == null || mc.getServer() == null) return;
			t++;
			if (t == 5) System.out.println("MODO " + MODO);
			char modo = MODO.charAt(0);
			if (modo == 'N' && t == 1322) t = 1898; // sem masmorra
			if ((modo == 'P' || modo == 'Q') && t == 330) t = 1898; // sem nada antes
			if (modo == 'D' && t == 1900) t = 3168; // sem viagens
			if (t == 3168) vigiar(mc.getServer());
			if ("VELM".indexOf(modo) >= 0) {
				int[][] l = {{-496, 544}, {192, 448}, {624, -560}};
				for (int k = 0; k < 3; k++) if (t == 100 + k * 400) {
					int[] q = l[k];
					if (MODO.startsWith("M")) {
						if (k == 0) servidor(mc, p -> com.swordmasters.mundo.Masmorra.entrar(p, 1));
						if (k == 1) servidor(mc, p -> com.swordmasters.mundo.Masmorra.sair(p, null));
						continue;
					}
					servidor(mc, p -> {
						var w = p.getServer().getOverworld();
						if (MODO.startsWith("L")) w.getChunkManager().getChunkGenerator().locateStructure(w, net.minecraft.registry.entry.RegistryEntryList.of(w.getRegistryManager().get(net.minecraft.registry.RegistryKeys.STRUCTURE).getEntry(SwordMasters.id("mestre")).orElseThrow()), new net.minecraft.util.math.BlockPos(0, 64, 0), 8, false);
						p.changeGameMode(GameMode.SPECTATOR);
						p.teleport(w, q[0], 100, q[1], 0, 24);
					});
				}
				if (t == 1300) {
					vigiar(mc.getServer());
					mc.scheduleStop();
				}
				return;
			}
			mc.getToastManager().clear();
			mc.inGameHud.getChatHud().clear(false);
			if (t == 40) servidor(mc, p -> {
				p.setStackInHand(net.minecraft.util.Hand.MAIN_HAND, new ItemStack(Registries.ITEM.get(SwordMasters.id("espada_fogo_5"))));
				Ficha f = Niveis.de(p);
				f.nivel = 20;
				f.xp = 156;
				f.melhorar(Hab.FORCA, 6);
				f.melhorar(Hab.CRITICO, 2);
				f.melhorar(Hab.MANA, 4);
				f.melhorar(Hab.REGEN, 1);
				f.melhorar(Hab.VIDA, 3);
				f.melhorar(Hab.AGIL, 2);
				Niveis.aplicarCorpo(p);
				Niveis.salvar(p);
				p.setHealth(23);
				com.swordmasters.Mana.somar(p, -70);
			});
			if (t == 60) mc.options.useKey.setPressed(true);
			if (t == 62) mc.options.useKey.setPressed(false);
			if (t == 90) servidor(mc, p -> Niveis.darXp(p, 15));
			if (t == 100) foto(mc, "1-tela");
			if (t == 104) aba(mc, PainelScreen.Aba.STATUS, null);
			if (t == 140) foto(mc, "2-status");
			if (t == 142) aba(mc, PainelScreen.Aba.HABILIDADES, Hab.FORCA);
			if (t == 150) ClientPlayNetworking.send(new Rede.AcaoPayload("melhorar", Hab.FORCA.ordinal(), 2));
			if (t == 152) ClientPlayNetworking.send(new Rede.AcaoPayload("melhorar", Hab.FORCA.ordinal(), 9));
			if (t == 180) {
				servidor(mc, p -> {
					exige(Niveis.hab(p, Hab.FORCA) == 8, "comprar habilidade: " + Niveis.hab(p, Hab.FORCA));
					exige(p.getMaxHealth() == 32, "corações extras: " + p.getMaxHealth());
				});
				foto(mc, "3-habilidades");
			}
			if (t == 182) aba(mc, PainelScreen.Aba.MISSOES, null);
			if (t == 215) foto(mc, "4-missoes");
			if (t == 217) aba(mc, PainelScreen.Aba.GUIA, null);
			if (t == 250) foto(mc, "5-guia");
			if (t == 252) aba(mc, PainelScreen.Aba.OPCOES, null);
			if (t == 285) foto(mc, "6-opcoes");
			if (t == 287) aba(mc, PainelScreen.Aba.MASMORRA, null);
			if (t == 320) foto(mc, "7-masmorra");
			if (t == 322) {
				mc.setScreen(null);
				servidor(mc, p -> {
					var w = p.getServerWorld();
					w.setTimeOfDay(6000);
					w.getGameRules().get(GameRules.DO_MOB_SPAWNING).set(false, w.getServer());
					for (var q : net.minecraft.util.math.BlockPos.iterate(-24, 200, -24, 24, 200, 24)) w.setBlockState(q, net.minecraft.block.Blocks.SMOOTH_STONE.getDefaultState());
					p.teleport(w, 0.5, 201, 0.5, 0, 5);
					p.setInvulnerable(true);
					String[] l = {"botas", "calcas", "peitoral", "elmo"};
					for (int k = 0; k < 4; k++) p.getInventory().armor.set(k, new ItemStack(Registries.ITEM.get(SwordMasters.id(l[k] + "_dragao_5"))));
					p.setStackInHand(net.minecraft.util.Hand.MAIN_HAND, new ItemStack(Registries.ITEM.get(SwordMasters.id("espada_luz_5"))));
					p.giveItemStack(new ItemStack(Registries.ITEM.get(SwordMasters.id("art_pena_fenix"))));
					p.giveItemStack(new ItemStack(Registries.ITEM.get(SwordMasters.id("art_teia_umbral"))));
				});
			}
			if (t == 460) {
				foto(mc, "8-espada");
				mc.options.setPerspective(net.minecraft.client.option.Perspective.THIRD_PERSON_FRONT);
				mc.player.setPitch(-5);
			}
			if (t == 490) foto(mc, "9-armadura");
			if (t == 492) {
				mc.options.setPerspective(net.minecraft.client.option.Perspective.FIRST_PERSON);
				aba(mc, PainelScreen.Aba.ARTEFATOS, null);
			}
			if (t == 530) foto(mc, "91-artefatos");
			if (t == 532) mc.setScreen(null);
			var nomes = new java.util.ArrayList<>(com.swordmasters.monstro.Monstros.TIPOS.keySet());
			for (int g = 0; g < 4; g++) {
				int de = 540 + g * 60;
				int grupo = g;
				if (modo == 'Q' && t == de) {
					int[] q = new int[][]{{-496, 544}, {192, 448}, {624, -560}}[k];
					servidor(mc, p -> {
						var w = p.getServer().getOverworld();
						p.changeGameMode(GameMode.SPECTATOR);
						w.getChunk(new net.minecraft.util.math.BlockPos(q[0], 0, q[1]));
						int y = w.getTopY(net.minecraft.world.Heightmap.Type.MOTION_BLOCKING, q[0] + 8, q[1] + 8);
						p.teleport(w, q[0] + 8, y + 9, q[1] - 22, 0, 24);
					});
				} else if (t == de) servidor(mc, p -> {
					var w = p.getServerWorld();
					var velhos = new java.util.ArrayList<net.minecraft.entity.Entity>();
					w.iterateEntities().forEach(velhos::add);
					velhos.removeIf(e -> !(e instanceof com.swordmasters.monstro.Monstro));
					velhos.forEach(net.minecraft.entity.Entity::discard);
					var l = nomes.stream().filter(n -> com.swordmasters.monstro.Monstros.ESPECIES.get(n).chefe() == (grupo > 1)).toList();
					int metade = (l.size() + 1) / 2, a = grupo % 2 * metade, b = Math.min(l.size(), a + metade);
					double passo = grupo > 1 ? 4.6 : 2.3;
					for (int k = a; k < b; k++) {
						var m = com.swordmasters.monstro.Monstros.TIPOS.get(l.get(k)).create(w);
						double x = (k - a - (b - a - 1) / 2.0) * passo;
						m.refreshPositionAndAngles(x, 201, grupo > 1 ? 17 : 10, 180, 0);
						m.setHeadYaw(180);
						m.setBodyYaw(180);
						m.setAiDisabled(true);
						w.spawnEntity(m);
					}
					p.teleport(w, 0, grupo > 1 ? 203 : 202, 0.5, 0, 4);
				});
				if (t == de + 50) foto(mc, "92-monstros" + g);
			}
			if (t == 800) aba(mc, PainelScreen.Aba.CLASSE, null);
			if (t == 835) foto(mc, "93-classes");
			if (t == 837) ClientPlayNetworking.send(new Rede.AcaoPayload("classe", 2, 0));
			if (t == 845) servidor(mc, p -> {
				Ficha f = Niveis.de(p);
				exige(f.classe.equals("arcano"), "escolher classe: " + f.classe);
				f.nivel = 42;
				f.monarca = "";
				Niveis.salvar(p);
			});
			if (t == 850) PainelScreen.verClasse(0, "");
			if (t == 885) foto(mc, "94-classe");
			if (t == 887) servidor(mc, p -> {
				Ficha f = Niveis.de(p);
				f.nivel = 100;
				f.monarca = "cinzas";
				f.fez.add("guarda_cinzas");
				Niveis.salvar(p);
			});
			if (t == 890) PainelScreen.verClasse(2, "");
			if (t == 925) foto(mc, "95-monarca");
			if (t == 927) {
				mc.setScreen(null);
				servidor(mc, p -> {
					var w = p.getServerWorld();
					var velhos = new java.util.ArrayList<net.minecraft.entity.Entity>();
					w.iterateEntities().forEach(velhos::add);
					velhos.removeIf(e -> !(e instanceof com.swordmasters.monstro.Monstro));
					velhos.forEach(net.minecraft.entity.Entity::discard);
					p.setStackInHand(net.minecraft.util.Hand.MAIN_HAND, new ItemStack(Registries.ITEM.get(SwordMasters.id("cajado_fogo"))));
					for (int k = -2; k < 3; k++) {
						var z = net.minecraft.entity.EntityType.HUSK.create(w);
						z.refreshPositionAndAngles(k * 1.6 + 0.5, 201, 10, 180, 0);
						z.setAiDisabled(true);
						w.spawnEntity(z);
					}
					p.teleport(w, 0.5, 201, 0.5, 0, 5);
				});
				ClientPlayNetworking.send(new Rede.AcaoPayload("escolher", 6, 0));
			}
			if (t == 965) ClientPlayNetworking.send(new Rede.AcaoPayload("usar", 0, 0));
			if (t == 982) foto(mc, "96-habilidade");
			if (t == 1010) servidor(mc, p -> {
				var w = p.getServerWorld();
				w.getEntitiesByType(net.minecraft.entity.EntityType.HUSK, e -> true).forEach(net.minecraft.entity.Entity::discard);
				p.setStackInHand(net.minecraft.util.Hand.MAIN_HAND, new ItemStack(Registries.ITEM.get(SwordMasters.id("arco_fogo"))));
				p.setStackInHand(net.minecraft.util.Hand.OFF_HAND, new ItemStack(Registries.ITEM.get(SwordMasters.id("escudo_dragao"))));
				p.giveItemStack(new ItemStack(net.minecraft.item.Items.ARROW, 16));
				p.teleport(w, 0.5, 201, 0.5, 0, 5);
				p.setHealth(p.getMaxHealth());
				Ficha f = Niveis.de(p);
				for (var x : com.swordmasters.classe.Companheiros.LISTA) {
					if (x.id().equals("fenix")) continue;
					Ficha.Amigo a = new Ficha.Amigo();
					a.nivel = x.id().equals("dragao") ? 50 : 27;
					a.xp = x.id().equals("dragao") ? 0 : 160;
					f.pets.put(x.id(), a);
				}
				com.swordmasters.classe.Companheiros.chamar(p, "lobo");
			});
			if (t == 1035) mc.options.useKey.setPressed(true);
			if (t == 1055) foto(mc, "97-arco");
			if (t == 1057) {
				mc.options.useKey.setPressed(false);
				mc.options.sneakKey.setPressed(true);
			}
			if (t == 1072) foto(mc, "971-defesa");
			if (t == 1073) {
				mc.options.setPerspective(net.minecraft.client.option.Perspective.THIRD_PERSON_FRONT);
				mc.options.sneakKey.setPressed(true);
			}
			if (t == 1085) foto(mc, "98-escudo");
			if (t == 1087) {
				mc.options.sneakKey.setPressed(false);
				mc.options.setPerspective(net.minecraft.client.option.Perspective.FIRST_PERSON);
				PainelScreen.verAmigo(3);
				aba(mc, PainelScreen.Aba.COMPANHEIROS, null);
			}
			if (t == 1125) foto(mc, "99-companheiros");
			if (t == 1127) {
				mc.setScreen(null);
				mc.player.setPitch(-12);
				mc.options.setPerspective(net.minecraft.client.option.Perspective.THIRD_PERSON_BACK);
				ClientPlayNetworking.send(new Rede.AcaoPayload("pet", 3, 1));
			}
			if (t == 1150) mc.options.forwardKey.setPressed(true);
			if (t == 1190) {
				servidor(mc, p -> exige(p.getVehicle() instanceof com.swordmasters.monstro.DragaoAlado && p.getY() > 204, "voar no dragão: " + p.getY() + " " + p.getVehicle()));
				foto(mc, "991-dragao");
				mc.options.forwardKey.setPressed(false);
			}
			if (t == 1200) {
				mc.options.setPerspective(net.minecraft.client.option.Perspective.THIRD_PERSON_BACK);
				servidor(mc, p -> {
					p.stopRiding();
					com.swordmasters.classe.Companheiros.guardar(p, false);
					p.teleport(p.getServerWorld(), 0.5, 201, 0.5, 0, 25);
					Ficha f = Niveis.de(p);
					f.classe = "arcano";
					f.ativa = 3;
					Niveis.salvar(p);
				});
			}
			if (t == 1240) ClientPlayNetworking.send(new Rede.AcaoPayload("usar", 0, 0));
			if (t == 1254) foto(mc, "992-circulo");
			if (t == 1256) aba(mc, PainelScreen.Aba.MUNDO, null);
			if (t == 1290) foto(mc, "993-mundo");
			if (t == 1292) {
				mc.setScreen(null);
				servidor(mc, p -> p.changeGameMode(GameMode.CREATIVE));
			}
			if (t == 1300) mc.setScreen(new net.minecraft.client.gui.screen.ingame.CreativeInventoryScreen(mc.player, mc.world.getEnabledFeatures(), false));
			if (t == 1306) for (var b : net.fabricmc.fabric.api.client.screen.v1.Screens.getButtons(mc.currentScreen)) if (b.getMessage().getString().equals("SwordMasters") && b instanceof net.minecraft.client.gui.widget.PressableWidget w) w.onPress();
			if (t == 1320) foto(mc, "994-criativo");
			if (t == 1322) {
				mc.setScreen(null);
				mc.options.setPerspective(net.minecraft.client.option.Perspective.FIRST_PERSON);
				servidor(mc, p -> com.swordmasters.mundo.Masmorra.entrar(p, 1));
			}
			if (t == 1475) {
				servidor(mc, p -> exige(p.getServerWorld().getRegistryKey() == com.swordmasters.mundo.Masmorra.MUNDO && com.swordmasters.mundo.Masmorra.estado(p)[1] == 2, "masmorra: " + p.getServerWorld().getRegistryKey().getValue()));
				foto(mc, "995-masmorra");
			}
			if (t > 1480 && t < 1850 && t % 10 == 0) servidor(mc, p -> {
				int[] s = com.swordmasters.mundo.Masmorra.estado(p);
				if (s == null || s[1] == com.swordmasters.mundo.Masmorra.FIM || s[1] == com.swordmasters.mundo.Masmorra.PAUSA) return;
				for (var e : p.getServerWorld().getEntitiesByClass(net.minecraft.entity.mob.MobEntity.class, p.getBoundingBox().expand(40), x -> x.isAlive())) {
					e.timeUntilRegen = 0;
					e.damage(p.getDamageSources().playerAttack(p), 9_000_000);
				}
			});
			if (t == 1852) aba(mc, PainelScreen.Aba.MASMORRA, null);
			if (t == 1885) {
				foto(mc, "9951-vencido");
				servidor(mc, p -> {
					int[] s = com.swordmasters.mundo.Masmorra.estado(p);
					Ficha f = Niveis.de(p);
					exige(s != null && s[1] == com.swordmasters.mundo.Masmorra.FIM && s[2] == 3 && f.andar == 1 && f.fez.contains("andar1"), "andar 1 vencido: " + java.util.Arrays.toString(s));
					exige(p.getInventory().count(com.swordmasters.mundo.Masmorra.chave) > 0, "a chave voltou");
					com.swordmasters.mundo.Masmorra.subir(p);
					exige(com.swordmasters.mundo.Masmorra.estado(p)[0] == 2, "subir de andar");
					exige(!com.swordmasters.mundo.Masmorra.podeMorrer(p), "cair na masmorra não mata");
				});
				mc.setScreen(null);
			}
			if (t == 1898) servidor(mc, p -> exige(p.getServerWorld() == p.getServer().getOverworld() && !com.swordmasters.mundo.Masmorra.dentro(p), "voltar para casa"));
			String[] lugares = {"mestre", "moinho", "gargula"};
			for (int k = 0; k < 3; k++) {
				String l = lugares[k];
				int de = 1900 + k * 420;
				if (modo == 'Q' && t == de) {
					int[] q = new int[][]{{-496, 544}, {192, 448}, {624, -560}}[k];
					servidor(mc, p -> {
						var w = p.getServer().getOverworld();
						p.changeGameMode(GameMode.SPECTATOR);
						w.getChunk(new net.minecraft.util.math.BlockPos(q[0], 0, q[1]));
						int y = w.getTopY(net.minecraft.world.Heightmap.Type.MOTION_BLOCKING, q[0] + 8, q[1] + 8);
						p.teleport(w, q[0] + 8, y + 9, q[1] - 22, 0, 24);
					});
				} else if (t == de) servidor(mc, p -> {
					var w = p.getServer().getOverworld();
					var e = w.getRegistryManager().get(net.minecraft.registry.RegistryKeys.STRUCTURE).getEntry(SwordMasters.id(l)).orElseThrow();
					var r = w.getChunkManager().getChunkGenerator().locateStructure(w, net.minecraft.registry.entry.RegistryEntryList.of(e), new net.minecraft.util.math.BlockPos(0, 64, 0), 8, false);
					long t0 = System.currentTimeMillis();
					if (!MODO.startsWith("I")) com.swordmasters.mundo.Lugares.indicar(p, w, "mestre");
					System.out.println("CERTO selo levou " + (System.currentTimeMillis() - t0) + " ms");
					exige(r != null, "estrutura " + l + ": " + (r == null ? "nenhuma" : r.getFirst()));
					if (r == null) return;
					var q = r.getFirst();
					p.changeGameMode(GameMode.SPECTATOR);
					if (!MODO.startsWith("G")) w.getChunk(q);
					int y = MODO.startsWith("G") ? 90 : w.getTopY(net.minecraft.world.Heightmap.Type.MOTION_BLOCKING, q.getX() + 8, q.getZ() + 8);
					p.teleport(w, q.getX() + 8, y + 9, q.getZ() - 22, 0, 24);
				});
				if (t == de + 400) foto(mc, "996-" + l);
			}
			if (t == 3170) mc.scheduleStop();
		});
	}
}
