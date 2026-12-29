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
	private static final java.util.concurrent.atomic.AtomicInteger pendentes = new java.util.concurrent.atomic.AtomicInteger();
	private int t = -1, passo;
	private boolean criou;

	private static void servidor(MinecraftClient mc, Consumer<ServerPlayerEntity> acao) {
		var s = mc.getServer();
		pendentes.incrementAndGet();
		s.execute(() -> {
			try {
				acao.accept(s.getPlayerManager().getPlayerList().get(0));
			} finally {
				pendentes.decrementAndGet();
			}
		});
	}

	private static void foto(MinecraftClient mc, String nome) {
		ScreenshotRecorder.saveScreenshot(mc.runDirectory, nome + ".png", mc.getFramebuffer(), x -> System.out.println("FOTO " + nome));
	}

	private static void comando(MinecraftClient mc, String c) {
		var s = mc.getServer();
		s.execute(() -> s.getCommandManager().executeWithPrefix(s.getCommandSource().withSilent(), c));
	}

	private static ItemStack item(String n) {
		return new ItemStack(Registries.ITEM.get(SwordMasters.id(n)));
	}

	private static void maos(MinecraftClient mc, String a, String b) {
		servidor(mc, p -> {
			p.setStackInHand(net.minecraft.util.Hand.MAIN_HAND, item(a));
			p.setStackInHand(net.minecraft.util.Hand.OFF_HAND, b == null ? ItemStack.EMPTY : item(b));
		});
	}

	/** Só monstros parados na frente do jogador. */
	private static void chefe(MinecraftClient mc, String n, double z) {
		servidor(mc, p -> {
			var w = p.getServerWorld();
			limpar(w);
			p.teleport(w, 0.5, 201, 0.5, 0, 0);
			p.clearStatusEffects();
			p.setHealth(p.getMaxHealth());
			var m = com.swordmasters.monstro.Monstros.TIPOS.get(n).create(w);
			m.refreshPositionAndAngles(0.5, 201, z, 180, 0);
			w.spawnEntity(m);
			m.setTarget(p);
		});
	}

	private static void limpar(net.minecraft.server.world.ServerWorld w) {
		var velhos = new java.util.ArrayList<net.minecraft.entity.Entity>();
		w.iterateEntities().forEach(velhos::add);
		velhos.removeIf(e -> e instanceof net.minecraft.entity.player.PlayerEntity);
		velhos.forEach(net.minecraft.entity.Entity::discard);
	}

	private static void aba(MinecraftClient mc, PainelScreen.Aba a, Hab h) {
		PainelScreen.irPara(a, h);
		mc.setScreen(new PainelScreen());
	}

	private static void livro(MinecraftClient mc, int pagina) {
		var l = new net.minecraft.client.gui.screen.ingame.BookScreen(net.minecraft.client.gui.screen.ingame.BookScreen.Contents.create(com.swordmasters.nivel.Livro.pilha()));
		mc.setScreen(l);
		l.setPage(pagina - 1);
	}

	private static net.minecraft.util.math.Vec3d casa, firme;

	private static void exige(boolean ok, String o) {
		System.out.println((ok ? "CERTO " : "PAINEL_ERRO ") + o);
	}

	@Override
	public void onInitializeClient() {
		if (!Boolean.getBoolean("swordmasters.capturas")) return;
		// o roteiro não pode parar porque um monstro da foto alcançou o jogador; mas o registro diz quem foi
		var fontes = new java.util.HashSet<String>();
		net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents.ALLOW_DAMAGE.register((e, fonte, dano) -> {
			if (!(e instanceof net.minecraft.server.network.ServerPlayerEntity)) return true;
			String q = fonte.getName() + " de " + (fonte.getAttacker() == null ? "ninguém" : fonte.getAttacker().getType().getUntranslatedName());
			if (fontes.add(q)) System.out.println("CERTO o jogador levaria dano: " + q + " " + dano + " no passo " + t);
			return false;
		});
		ClientTickEvents.END_CLIENT_TICK.register(mc -> {
			if (!criou && mc.currentScreen instanceof TitleScreen && mc.getOverlay() == null) {
				criou = true;
				mc.options.pauseOnLostFocus = false;
				mc.getTutorialManager().setStep(net.minecraft.client.tutorial.TutorialStep.NONE);
				mc.createIntegratedServerLoader().createAndStart("capturas", new LevelInfo("capturas", GameMode.SURVIVAL, false, Difficulty.EASY, true, new GameRules(), DataConfiguration.SAFE_MODE),
						new GeneratorOptions(7, true, false), WorldPresets::createDemoOptions, mc.currentScreen);
			}
			if (mc.player == null || mc.world == null || mc.getServer() == null) return;
			// o roteiro anda no passo do servidor: a máquina dos testes desenha devagar
			int agora = mc.getServer().getTicks();
			if (t > 60 && (pendentes.get() > 0 || agora == passo && !mc.isPaused())) return;
			passo = agora;
			t++;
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
			if (t == 30) servidor(mc, p -> {
				exige(p.getInventory().count(net.minecraft.item.Items.WRITTEN_BOOK) == 1 && Niveis.de(p).livro, "ganhou um livro ao entrar");
				com.swordmasters.nivel.Livro.aoEntrar(p);
				exige(p.getInventory().count(net.minecraft.item.Items.WRITTEN_BOOK) == 1, "só um livro por jogador");
			});
			if (t == 64) com.swordmasters.cliente.SwordMastersCliente.abrirPainel(mc);
			if (t == 80) foto(mc, "01-classe");
			if (t == 81) mc.setScreen(null);
			if (t == 86) foto(mc, "00-ola");
			if (t == 88) mc.inGameHud.clearTitle();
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
			if (t == 181) {
				exige(PainelScreen.semMissoes, "com o JEI o painel perde a aba de missões");
				PainelScreen.semMissoes = false;
			}
			if (t == 182) aba(mc, PainelScreen.Aba.MISSOES, null);
			if (t == 215) foto(mc, "4-missoes");
			if (t == 217) livro(mc, 2);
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
					com.swordmasters.Config.trocar("eventos", 0);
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
			}
			if (t == 532) mc.setScreen(null);
			var nomes = new java.util.ArrayList<>(com.swordmasters.monstro.Monstros.TIPOS.keySet());
			for (int g = 0; g < 4; g++) {
				int de = 940 + g * 60;
				int grupo = g;
				if (t == de) servidor(mc, p -> {
					var w = p.getServerWorld();
					var velhos = new java.util.ArrayList<net.minecraft.entity.Entity>();
					w.iterateEntities().forEach(velhos::add);
					velhos.removeIf(e -> !(e instanceof com.swordmasters.monstro.Monstro));
					velhos.forEach(net.minecraft.entity.Entity::discard);
					var l = nomes.stream().filter(n -> com.swordmasters.monstro.Monstros.ESPECIES.get(n).chefe() == (grupo > 1) && !CHEFES21.contains(n) && !BICHOS21.contains(n)).toList();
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
			if (t == 837) ClientPlayNetworking.send(new Rede.AcaoPayload("classe", com.swordmasters.classe.Classes.TODAS.indexOf("conjurador"), 0));
			if (t == 845) servidor(mc, p -> {
				Ficha f = Niveis.de(p);
				exige(f.classe.equals("conjurador"), "escolher classe: " + f.classe);
				f.nivel = 10;
				com.swordmasters.classe.Caminhos.evoluir(p, "arcano");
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
			if (t > 1127 && t < 1190) mc.player.setPitch(-12); // a montaria pode zerar a mira ao subir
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
					f.ativa[0] = 3;
					Niveis.salvar(p);
				});
			}
			if (t == 1240) ClientPlayNetworking.send(new Rede.AcaoPayload("usar", 0, 0));
			if (t == 1254) foto(mc, "992-circulo");
			if (t == 1256) livro(mc, 88);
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
					var w = p.getServerWorld();
					net.minecraft.util.math.BlockPos bau = null;
					for (var q : net.minecraft.util.math.BlockPos.iterate(p.getBlockPos().add(-30, -6, -30), p.getBlockPos().add(30, 6, 30))) if (w.getBlockState(q).isOf(net.minecraft.block.Blocks.CHEST)) bau = q.toImmutable();
					exige(bau != null && w.getBlockEntity(bau) instanceof net.minecraft.block.entity.ChestBlockEntity b && !b.isEmpty(), "baú do andar em " + bau);
					exige(p.getInventory().containsAny(z -> com.swordmasters.mundo.Tesouro.ITENS.contains(z.getItem())), "itens da masmorra caíram");
					if (bau != null) {
						w.setBlockState(bau, net.minecraft.block.Blocks.CHEST.getDefaultState().with(net.minecraft.block.ChestBlock.FACING, net.minecraft.util.math.Direction.NORTH));
						p.teleport(w, bau.getX() + 0.5, bau.getY(), bau.getZ() - 2.2, 0, 28);
					}
				});
				mc.setScreen(null);
			}
			if (t == 1892) foto(mc, "9952-bau");
			if (t == 1893) {
				servidor(mc, p -> {
					int antes = p.getInventory().count(com.swordmasters.mundo.Tesouro.ITENS.get(0));
					com.swordmasters.mundo.Masmorra.subir(p);
					exige(com.swordmasters.mundo.Masmorra.estado(p)[0] == 2, "subir de andar");
					exige(p.getInventory().count(com.swordmasters.mundo.Tesouro.ITENS.get(0)) > antes, "o que ficou no baú veio junto");
					exige(!com.swordmasters.mundo.Masmorra.podeMorrer(p), "cair na masmorra não mata");
				});
				mc.setScreen(null);
			}
			if (t == 1898) servidor(mc, p -> exige(p.getServerWorld() == p.getServer().getOverworld() && !com.swordmasters.mundo.Masmorra.dentro(p), "voltar para casa"));
			String[] lugares = {"mestre", "moinho", "gargula"};
			for (int k = 0; k < 3; k++) {
				String l = lugares[k];
				int de = 1900 + k * 420;
				if (t == de) servidor(mc, p -> {
					var w = p.getServer().getOverworld();
					var e = w.getRegistryManager().get(net.minecraft.registry.RegistryKeys.STRUCTURE).getEntry(SwordMasters.id(l)).orElseThrow();
					var r = w.getChunkManager().getChunkGenerator().locateStructure(w, net.minecraft.registry.entry.RegistryEntryList.of(e), new net.minecraft.util.math.BlockPos(0, 64, 0), 8, false);
					long t0 = System.currentTimeMillis();
					com.swordmasters.mundo.Lugares.indicar(p, w, "mestre");
					System.out.println("CERTO selo levou " + (System.currentTimeMillis() - t0) + " ms");
					exige(r != null, "estrutura " + l + ": " + (r == null ? "nenhuma" : r.getFirst()));
					if (r == null) return;
					var q = r.getFirst();
					p.changeGameMode(GameMode.SPECTATOR);
					w.getChunk(q);
					int y = w.getTopY(net.minecraft.world.Heightmap.Type.MOTION_BLOCKING, q.getX() + 8, q.getZ() + 8);
					boolean alto = l.equals("gargula");
					p.teleport(w, q.getX() + 8, y + (alto ? 26 : 9), q.getZ() - 22, 0, alto ? 48 : 24);
				});
				if (t == de + 400) foto(mc, "996-" + l);
			}
			novidades(mc);
		});
	}

	/** Armas novas, Trindade, chefes, mercador, clã e Lua de Sangue. */
	private void novidades(MinecraftClient mc) {
		final int o = 3170;
		if (t < o) return;
		var frente = net.minecraft.client.option.Perspective.THIRD_PERSON_FRONT;
		var costas = net.minecraft.client.option.Perspective.THIRD_PERSON_BACK;
		var olhos = net.minecraft.client.option.Perspective.FIRST_PERSON;
		int k = t - o;
		if (k == 0) servidor(mc, p -> {
			var w = p.getServer().getOverworld();
			p.changeGameMode(GameMode.SURVIVAL);
			p.getInventory().clear();
			w.setTimeOfDay(6000);
			p.teleport(w, 0.5, 201, -13.5, 0, 0);
			String[] el = {"fogo", "gelo", "raio", "veneno", "vento", "terra", "agua", "sombra", "luz", "sangue", "astral", "vazio", "wither", "dragao", "caos", "supremo"}, tipo = {"adaga", "arco", "martelo", "cajado", "escudo"};
			var s = p.getServer();
			for (int i = 0; i < 16; i++) for (int j = 0; j < 5; j++) for (int v = 0; v < 2; v++)
				s.getCommandManager().executeWithPrefix(s.getCommandSource().withSilent(), String.format(java.util.Locale.ROOT, "execute in minecraft:overworld run summon item_display %.2f %.2f %.2f {item:{id:'swordmasters:%s_%s%s',count:1},item_display:'gui',brightness:{sky:15,block:15},Rotation:[0f,0f],transformation:{left_rotation:[0f,1f,0f,0f],right_rotation:[0f,0f,0f,1f],translation:[0f,0f,0f],scale:[1f,1f,1f]}}", 8.75 - i * 1.1, 206.2 - j * 1.15, v == 0 ? 60.0 : -3.0, tipo[j], el[i], v == 0 ? "" : "_2"));
		});
		if (k == 70) mc.options.hudHidden = true;
		if (k == 75) mc.player.setPitch(-10);
		if (k == 80) foto(mc, "A0-armas2");
		if (k == 82) servidor(mc, p -> p.teleport(p.getServerWorld(), 0.5, 201, -13.5 + 63, 0, -10));
		if (k == 84) servidor(mc, p -> p.getAbilities().flying = p.getAbilities().allowFlying = true);
		if (k == 85) servidor(mc, p -> {
			for (var q : net.minecraft.util.math.BlockPos.iterate(-3, 200, 45, 3, 200, 53)) p.getServerWorld().setBlockState(q, net.minecraft.block.Blocks.SMOOTH_STONE.getDefaultState());
			p.teleport(p.getServerWorld(), 0.5, 201, 49.5, 0, -10);
		});
		if (k == 125) foto(mc, "A1-armas1");
		if (k == 127) {
			mc.options.hudHidden = false;
			servidor(mc, p -> {
				limpar(p.getServerWorld());
				p.teleport(p.getServerWorld(), 0.5, 201, 0.5, 0, 5);
			});
		}
		String[][] m = {{"martelo_raio_2", null}, {"cajado_vento_2", null}, {"adaga_sangue_2", "escudo_gelo_2"}, {"espada_fogo_5_luz", "escudo_dragao_2"}};
		for (int i = 0; i < 4; i++) {
			if (k == 130 + i * 40) maos(mc, m[i][0], m[i][1]);
			if (k == 157 + i * 40) foto(mc, "B" + i + "-mao");
			if (k == 158 + i * 40) {
				mc.options.setPerspective(frente);
				mc.player.setPitch(0);
				mc.player.bodyYaw = mc.player.getYaw() + 35;
			}
			if (k == 166 + i * 40) foto(mc, "B" + i + "-corpo");
			if (k == 167 + i * 40) mc.options.setPerspective(olhos);
		}
		if (k == 292) servidor(mc, p -> {
			p.setStackInHand(net.minecraft.util.Hand.MAIN_HAND, item("arco_agua_2"));
			p.setStackInHand(net.minecraft.util.Hand.OFF_HAND, ItemStack.EMPTY);
			p.giveItemStack(new ItemStack(net.minecraft.item.Items.ARROW, 16));
		});
		if (k == 305) mc.options.useKey.setPressed(true);
		if (k == 332) {
			foto(mc, "C0-arco");
			mc.options.setPerspective(frente);
		}
		if (k == 336) foto(mc, "C1-arco");
		if (k == 338) {
			mc.options.useKey.setPressed(false);
			mc.options.setPerspective(costas);
			maos(mc, "trindade_fogo", null);
			servidor(mc, p -> {
				com.swordmasters.Mana.somar(p, 999);
				for (int i = -2; i < 3; i++) {
					var z = net.minecraft.entity.EntityType.HUSK.create(p.getServerWorld());
					z.refreshPositionAndAngles(i * 1.8 + 0.5, 201, 6, 180, 0);
					z.setAiDisabled(true);
					z.getAttributeInstance(net.minecraft.entity.attribute.EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(1024);
					z.setHealth(1024);
					p.getServerWorld().spawnEntity(z);
				}
			});
		}
		if (k == 390) foto(mc, "D0-trindade");
		if (k == 392) servidor(mc, com.swordmasters.lendario.Trindade::danca);
		if (k == 412) foto(mc, "D1-danca");
		if (k == 460) {
			mc.options.setPerspective(costas);
			servidor(mc, p -> {
				limpar(p.getServerWorld());
				p.teleport(p.getServerWorld(), 0.5, 201, 0.5, 0, 0);
				p.changeGameMode(GameMode.SURVIVAL);
			});
		}
		if (k == 462) servidor(mc, p -> {
			var w = p.getServerWorld();
			String[] of = {"ferreiro_elemental", "arcanista", "cacador", "joalheiro"}, bl = {"bancada_fusao", "mesa_arcana", "quadro_caca", "lapidadora"};
			for (int i = 0; i < 4; i++) {
				var v = net.minecraft.entity.EntityType.VILLAGER.create(w);
				v.refreshPositionAndAngles(3.5 - i * 2, 201, 4.5, 180, 0);
				v.setHeadYaw(180);
				v.setBodyYaw(180);
				v.setAiDisabled(true);
				v.setVillagerData(v.getVillagerData().withProfession(com.swordmasters.vila.Oficios.TODOS.get(of[i])));
				w.spawnEntity(v);
				w.setBlockState(new net.minecraft.util.math.BlockPos(3 - i * 2, 201, 6), Registries.BLOCK.get(SwordMasters.id(bl[i])).getDefaultState());
			}
		});
		if (k == 463) mc.options.setPerspective(olhos);
		if (k == 480) foto(mc, "K0-oficios");
		if (k == 481) {
			servidor(mc, p -> {
				limpar(p.getServerWorld());
				for (int i = 0; i < 4; i++) p.getServerWorld().setBlockState(new net.minecraft.util.math.BlockPos(3 - i * 2, 201, 6), net.minecraft.block.Blocks.AIR.getDefaultState());
				Niveis.de(p).classe = "guerreiro";
				Niveis.salvar(p);
			});
			maos(mc, "espada_fogo_5", "espada_gelo_5");
		}
		if (k == 505) foto(mc, "K1-duas");
		if (k == 506) {
			mc.options.setPerspective(frente);
			mc.player.bodyYaw = mc.player.getYaw() + 25;
		}
		if (k == 512) foto(mc, "K2-duas");
		if (k == 513) {
			mc.options.setPerspective(costas);
			servidor(mc, p -> {
				com.swordmasters.Mana.somar(p, 999);
				com.swordmasters.classe.Duplo.usar("guerreiro4", p, p.getServerWorld(), 40);
			});
		}
		if (k == 535) foto(mc, "K3-ciclone");
		if (k == 560) servidor(mc, p -> p.getInventory().clear());
		String[] ch = {"mestre", "colosso", "arauto", "soberano_2"};
		for (int i = 0; i < 4; i++) {
			if (k == 570 + i * 110) chefe(mc, ch[i], i == 1 ? 13 : 10);
			for (int q = 0; q < 2; q++) if (k == 570 + i * 110 + 62 + q * 34) foto(mc, "E" + i + q + "-" + ch[i]);
			if (k > 570 + i * 110 && k < 570 + i * 110 + 108 && k % 5 == 0) servidor(mc, p -> {
				p.setHealth(p.getMaxHealth());
				if (Math.hypot(p.getX(), p.getZ()) > 5 || p.getY() < 200) p.teleport(p.getServerWorld(), 0.5, 201, 0.5, 0, 0);
			});
		}
		if (k == 1015) servidor(mc, p -> {
			limpar(p.getServerWorld());
			p.clearStatusEffects();
			p.extinguish();
			p.teleport(p.getServerWorld(), 0.5, 201, 0.5, 0, 0);
			var e = com.swordmasters.monstro.Monstros.TIPOS.get("mercador").create(p.getServerWorld());
			e.refreshPositionAndAngles(0.5, 201, 4, 180, 0);
			p.getServerWorld().spawnEntity(e);
			p.getInventory().clear();
			var moeda = item("moeda_alma");
			moeda.setCount(40);
			p.giveItemStack(moeda);
			var gema = item("gema_fogo");
			gema.setCount(30);
			p.giveItemStack(gema);
		});
		if (k == 1012) mc.options.setPerspective(olhos);
		if (k == 1045) foto(mc, "F0-mercador");
		if (k == 1047) servidor(mc, p -> p.getServerWorld().getEntitiesByClass(com.swordmasters.vila.Mercador.class, p.getBoundingBox().expand(9), e -> true).forEach(e -> com.swordmasters.vila.Loja.abrir(p, e)));
		if (k == 1080) {
			exige(mc.currentScreen instanceof com.swordmasters.cliente.LojaScreen, "a loja abriu: " + mc.currentScreen);
			foto(mc, "F1-loja");
		}
		if (k == 1082) aba(mc, PainelScreen.Aba.CLA, null);
		if (k == 1115) foto(mc, "G0-cla");
		if (k == 1117) servidor(mc, p -> com.swordmasters.vila.Clas.agir(p, "criar", "Lobos do Norte"));
		if (k == 1150) foto(mc, "G1-cla");
		if (k == 1152) {
			mc.setScreen(null);
			servidor(mc, p -> {
				limpar(p.getServerWorld());
				p.getServerWorld().setTimeOfDay(24000 * 20 + 18000);
				com.swordmasters.mundo.LuaDeSangue.comecar(p.getServerWorld());
				p.teleport(p.getServerWorld(), 0.5, 201, 0.5, 90, -45);
			});
		}
		if (k == 1185) foto(mc, "H0-lua");
		if (k == 1187) mc.player.setPitch(-80);
		if (k == 1190) {
			servidor(mc, p -> {
				Niveis.de(p).monarca = "";
				Niveis.salvar(p);
			});
			aba(mc, PainelScreen.Aba.CLASSE, null);
		}
		if (k == 1220) foto(mc, "H3-classe");
		if (k == 1222) {
			servidor(mc, p -> {
				Ficha f = Niveis.de(p);
				f.redistribuir();
				f.melhorar(Hab.VIDA, 40);
				f.melhorar(Hab.VELOCIDADE, 12);
				f.frutoVida = 300;
				Niveis.aplicarCorpo(p);
				p.setHealth(p.getMaxHealth());
				Niveis.salvar(p);
			});
			aba(mc, PainelScreen.Aba.HABILIDADES, Hab.VELOCIDADE);
		}
		if (k == 1238) foto(mc, "H4-velocidade");
		if (k == 1239) aba(mc, PainelScreen.Aba.STATUS, null);
		if (k == 1252) foto(mc, "H5-status");
		if (k == 1253) mc.setScreen(null);
		if (k == 1260) foto(mc, "H1-lua");
		if (k == 1261) mc.options.setPerspective(costas);
		if (k == 1262) chefe(mc, "conde", 9);
		if (k == 1330) foto(mc, "H2-conde");
		if (k == 1340) servidor(mc, p -> limpar(p.getServerWorld()));
		if (k == 1342) servidor(mc, p -> {
			Niveis.de(p).dif = 2;
			p.getServerWorld().setTimeOfDay(24000 * 30 + 3000);
		});
		if (k == 1344) chefe(mc, "arauto", 9);
		if (k > 1344 && k < 1620 && k % 5 == 0) servidor(mc, p -> {
			p.setHealth(p.getMaxHealth());
			if (Math.hypot(p.getX(), p.getZ()) > 5 || p.getY() < 200) p.teleport(p.getServerWorld(), 0.5, 201, 0.5, 0, 0);
		});
		if (k == 1380) foto(mc, "L0-pesadelo");
		if (k == 1381) servidor(mc, p -> p.getServerWorld().getEntitiesByClass(com.swordmasters.monstro.Monstro.class, p.getBoundingBox().expand(40), e -> e.especie.chefe()).forEach(e -> {
			exige(e.pesadelo, "o chefe não entrou no Pesadelo");
			e.setAiDisabled(true);
			e.refreshPositionAndAngles(0.5, 201, 9.5, 180, 0);
		}));
		for (int q = 0; q < 3; q++) {
			int qual = q;
			if (k == 1382 + q * 78) servidor(mc, p -> p.getServerWorld().getEntitiesByClass(com.swordmasters.monstro.Monstro.class, p.getBoundingBox().expand(40), e -> e.especie.chefe()).forEach(e -> com.swordmasters.monstro.AjudaChefe.pesadelo(e, qual)));
			if (k == 1382 + q * 78 + (q == 1 ? 24 : 50)) foto(mc, "L" + (q + 1) + "-pesadelo");
		}
		if (k == 1620) servidor(mc, p -> {
			limpar(p.getServerWorld());
			Ficha f = Niveis.de(p);
			f.andar = 9;
			f.dif = 1;
			com.swordmasters.mundo.Recordes.anotar(p, 9);
			p.changeGameMode(GameMode.SURVIVAL);
			p.giveItemStack(item("chave_masmorra"));
			Niveis.salvar(p);
		});
		if (k == 1622) aba(mc, PainelScreen.Aba.MASMORRA, null);
		if (k == 1645) foto(mc, "L4-andares");
		if (k == 1647) {
			mc.setScreen(null);
			mc.options.setPerspective(olhos);
			servidor(mc, p -> com.swordmasters.mundo.Masmorra.entrar(p, 10));
		}
		if (k > 1700 && k < 2400 && k % 10 == 0) servidor(mc, p -> {
			p.setHealth(p.getMaxHealth());
			int[] s = com.swordmasters.mundo.Masmorra.estado(p);
			if (s == null || s[1] != com.swordmasters.mundo.Masmorra.ONDA) return;
			matar(p);
		});
		if (k == 2400) servidor(mc, p -> {
			int[] s = com.swordmasters.mundo.Masmorra.estado(p);
			exige(s != null && s[1] == com.swordmasters.mundo.Masmorra.CHEFE, "andar 10 no chefe: " + java.util.Arrays.toString(s));
			p.getServerWorld().getEntitiesByClass(com.swordmasters.monstro.Monstro.class, p.getBoundingBox().expand(40), e -> e.especie.chefe()).forEach(e -> {
				exige(e.especie.id().equals("arauto"), "chefe do andar 10: " + e.especie.id());
				p.teleport(p.getServerWorld(), e.getX(), e.getY(), e.getZ() - 6, 0, 0);
			});
		});
		if (k == 2406) foto(mc, "L5-andar10");
		if (k == 2408) servidor(mc, Capturas::matar);
		if (k == 2450) {
			foto(mc, "L6-premio");
			servidor(mc, p -> {
				int[] s = com.swordmasters.mundo.Masmorra.estado(p);
				exige(s != null && s[1] == com.swordmasters.mundo.Masmorra.FIM && Niveis.de(p).andar == 10, "andar 10 vencido: " + java.util.Arrays.toString(s));
				exige(p.getInventory().count(item("fragmento_pesadelo").getItem()) >= 2, "sem o grande prêmio");
				exige(com.swordmasters.mundo.Recordes.resumo(p.getServer()).getInt("n0") == 10, "recorde não anotado");
				com.swordmasters.mundo.Masmorra.sair(p, null);
			});
		}
		if (k == 2500) servidor(mc, p -> {
			var w = p.getServer().getOverworld();
			p.teleport(w, 0.5, 201, 0.5, 0, 0);
			limpar(w);
			p.getInventory().clear();
			w.setTimeOfDay(24000 * 30 + 6000);
			Ficha f = Niveis.de(p);
			f.classe = "arcano";
			f.segunda = "guardiao";
			f.monarca = "";
			f.ativa[0] = 4;
			Niveis.salvar(p);
			for (int i = -2; i < 3; i++) {
				var z = net.minecraft.entity.EntityType.HUSK.create(w);
				z.refreshPositionAndAngles(i * 1.8 + 0.5, 201, 8, 180, 0);
				z.setAiDisabled(true);
				z.getAttributeInstance(net.minecraft.entity.attribute.EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(1024);
				z.setHealth(1024);
				w.spawnEntity(z);
			}
		});
		if (k == 2501) PainelScreen.verClasse(0, "");
		if (k == 2502) aba(mc, PainelScreen.Aba.CLASSE, null);
		if (k == 2525) foto(mc, "M0-classe");
		if (k == 2527) {
			mc.setScreen(null);
			mc.options.setPerspective(costas);
			mc.player.setYaw(0);
			mc.player.setPitch(4);
		}
		String[] hs = {"arcano4", "arcano5", "guardiao4", "guardiao5", "sanguinario4", "invocador4"};
		int[] espera = {14, 24, 20, 40, 14, 16};
		for (int q = 0; q < 6; q++) {
			int i = q;
			if (k == 2540 + q * 60) servidor(mc, p -> {
				com.swordmasters.Mana.somar(p, 999);
				Ficha f = Niveis.de(p);
				f.segunda = "";
				f.classe = hs[i].substring(0, hs[i].length() - 1);
				com.swordmasters.classe.Habilidades.usar(p, com.swordmasters.classe.Classes.apontar(f, hs[i]));
			});
			if (k == 2540 + q * 60 + espera[q]) foto(mc, "M" + (q + 1) + "-" + hs[q]);
		}
		if (k == 2905) servidor(mc, p -> com.swordmasters.classe.AjudaCombo.fazer(p, p.getServerWorld(), "invocador1", "invocador4"));
		if (k == 2934) foto(mc, "M7-combo");
		if (k == 2936) servidor(mc, p -> {
			var w = p.getServerWorld();
			limpar(w);
			var v = net.minecraft.entity.EntityType.VILLAGER.create(w);
			v.refreshPositionAndAngles(0.5, 201, 4.5, 180, 0);
			v.setAiDisabled(true);
			v.setVillagerData(v.getVillagerData().withProfession(com.swordmasters.vila.Oficios.TODOS.get("ferreiro_elemental")));
			w.spawnEntity(v);
			for (int i = -1; i <= 1; i += 2) {
				var g = com.swordmasters.vila.Ataque.guarda(w, new net.minecraft.util.math.BlockPos(i * 2, 201, 4));
				g.setAiDisabled(true);
				g.refreshPositionAndAngles(i * 1.8 + 0.5, 201, 4.5, 180, 0);
				g.setHeadYaw(180);
				g.setBodyYaw(180);
			}
			p.teleport(w, 0.5, 201, 0.5, 0, 0);
			Niveis.salvar(p);
		});
		if (k == 2937) mc.options.setPerspective(olhos);
		if (k == 2955) foto(mc, "N0-guardas");
		if (k == 2957) servidor(mc, p -> net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.send(p, new com.swordmasters.vila.Pedidos.Conversa(p.getServerWorld().getEntitiesByClass(net.minecraft.entity.passive.VillagerEntity.class, p.getBoundingBox().expand(9), e -> true).get(0).getId(), 0)));
		if (k == 3015) foto(mc, "N1-conversa");
		if (k == 3016) servidor(mc, p -> {
			com.swordmasters.vila.Pedidos.agir(p, 0, 0);
			var s = new ItemStack(net.minecraft.item.Items.IRON_INGOT, 16);
			p.giveItemStack(s);
		});
		if (k == 3050) foto(mc, "N2-conversa");
		if (k == 3051) aba(mc, PainelScreen.Aba.MISSOES, null);
		if (k == 3075) foto(mc, "N3-missoes");
		if (k == 3077) {
			mc.setScreen(null);
			mc.options.setPerspective(costas);
			servidor(mc, p -> {
				limpar(p.getServerWorld());
				p.getInventory().clear();
			});
		}
		if (k == 3150) servidor(mc, p -> {
			p.getInventory().clear();
			for (String i : new String[]{"presa_conde", "capa_rubra", "pena_fenix", "grimorio", "coroa_pesadelo", "anel_vibora", "olho_basilisco", "ankh_esquecido", "coracao_ferro", "lagrima_palida"}) com.swordmasters.equipamento.ArtefatosInventory.de(p).guardar(item("art_" + i));
			p.giveItemStack(item("espada_fogo_5"));
			p.giveItemStack(item("art_presa_gelida"));
			com.swordmasters.Mana.somar(p, 999);
		});
		if (k == 3165) mc.setScreen(new net.minecraft.client.gui.screen.ingame.InventoryScreen(mc.player));
		if (k == 3180) {
			exige(com.swordmasters.equipamento.ArtefatosInventory.de(mc.player).getStack(0).isOf(item("art_presa_conde").getItem()), "a aba não chegou ao cliente");
			foto(mc, "Q0-aba");
		}
		if (k == 3182) {
			mc.setScreen(null);
			servidor(mc, p -> p.changeGameMode(GameMode.CREATIVE));
		}
		if (k == 3190) mc.setScreen(new net.minecraft.client.gui.screen.ingame.CreativeInventoryScreen(mc.player, mc.world.getEnabledFeatures(), false));
		if (k == 3194) {
			double tx = (mc.currentScreen.width - 195) / 2 + 180, ty = (mc.currentScreen.height - 136) / 2 + 150;
			mc.currentScreen.mouseClicked(tx, ty, 0);
			mc.currentScreen.mouseReleased(tx, ty, 0);
		}
		if (k == 3206) foto(mc, "Q1-criativo");
		if (k == 3208) aba(mc, PainelScreen.Aba.OPCOES, null);
		if (k == 3230) foto(mc, "Q2-teclas");
		if (k == 3232) {
			var telas = new net.minecraft.client.gui.screen.option.KeybindsScreen(null, mc.options);
			mc.setScreen(telas);
		}
		if (k == 3234) for (var x : mc.currentScreen.children()) if (x instanceof net.minecraft.client.gui.widget.EntryListWidget<?> l) l.setScrollAmount(l.getMaxScroll() * 0.93);
		if (k == 3245) foto(mc, "Q3-controles");
		if (k == 3247) {
			mc.setScreen(null);
			servidor(mc, p -> p.changeGameMode(GameMode.SURVIVAL));
		}
		if (k == 3258) foto(mc, "Q4-barra");
		if (k >= 3262 && k < 3262 + DOIS) dois(mc, k - 3262);
		if (k >= 3262 + DOIS && k < 3262 + DOIS + VINTE) vinte(mc, k - 3262 - DOIS);
		if (k >= 3262 + DOIS + VINTE) mundos(mc, k - 3262 - DOIS - VINTE);
	}

	private static final int DOIS = 420;
	private static float vida;

	private static void alvo(MinecraftClient mc, double z) {
		servidor(mc, p -> {
			var w = p.getServerWorld();
			limpar(w);
			p.teleport(w, 0.5, 201, 0.5, 0, 5);
			var e = net.minecraft.entity.EntityType.HUSK.create(w);
			e.refreshPositionAndAngles(0.5, 201, z, 180, 0);
			e.getAttributeInstance(net.minecraft.entity.attribute.EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(1000);
			e.setHealth(1000);
			e.setAiDisabled(true);
			w.spawnEntity(e);
		});
	}

	private static String[] guardou = {"", ""};

	/** Desde a 6.9, cada classe usa só as armas dela; estas provas são da arma, então a classe sai por um instante. */
	private static void semClasse(MinecraftClient mc, boolean tira) {
		servidor(mc, p -> {
			var f = Niveis.de(p);
			if (tira) guardou = new String[]{f.classe, f.segunda};
			f.classe = tira ? "" : guardou[0];
			f.segunda = tira ? "" : guardou[1];
			Niveis.salvar(p);
		});
	}

	private static void ferido(MinecraftClient mc, String o) {
		servidor(mc, p -> {
			float v = p.getServerWorld().getEntitiesByClass(net.minecraft.entity.mob.HuskEntity.class, p.getBoundingBox().expand(30), e -> true).get(0).getHealth();
			exige(v < 1000, o + ": vida " + v);
		});
	}

	/** Novidades da 2.0: orbe, tridente, mochilas, livro, JEI e ícones. */
	private static void dois(MinecraftClient mc, int q) {
		var costas = net.minecraft.client.option.Perspective.THIRD_PERSON_BACK;
		var frente = net.minecraft.client.option.Perspective.THIRD_PERSON_FRONT;
		var olhos = net.minecraft.client.option.Perspective.FIRST_PERSON;
		if (q == 0) {
			mc.options.setPerspective(costas);
			alvo(mc, 9.5);
			servidor(mc, p -> {
				p.getInventory().clear();
				p.clearStatusEffects();
				p.setHealth(p.getMaxHealth());
			});
			maos(mc, "orbe_laminas_4", null);
		}
		if (q == 40) foto(mc, "R0-orbe");
		if (q == 42) ClientPlayNetworking.send(new Rede.AcaoPayload("laminas", 0, 0));
		if (q == 51) foto(mc, "R1-laminas");
		if (q == 80) {
			ferido(mc, "as lâminas do orbe");
			mc.options.setPerspective(frente);
		}
		if (q == 95) foto(mc, "R2-orbe");
		if (q == 96) mc.options.setPerspective(olhos);
		if (q == 110) mc.options.attackKey.setPressed(true);
		if (q == 114) mc.options.attackKey.setPressed(false);
		if (q == 119) foto(mc, "R3-orbe");
		if (q == 140) {
			semClasse(mc, true);
			alvo(mc, 15.5);
			servidor(mc, p -> p.teleport(p.getServerWorld(), 0.5, 201, 0.5, 0, 0));
			maos(mc, "espada_wither_5", null);
		}
		if (q == 165) mc.options.useKey.setPressed(true);
		if (q == 182) foto(mc, "R4-mira");
		if (q == 184) mc.options.useKey.setPressed(false);
		if (q == 187) foto(mc, "R5-voo");
		if (q == 225) servidor(mc, p -> {
			var s = p.getMainHandStack();
			exige(com.swordmasters.EspadaItem.de(s) != null && s.hasEnchantments(), "o tridente voltou com lealdade: " + s + " " + s.getEnchantments());
		});
		if (q == 226) {
			ferido(mc, "o tridente arremessado");
			semClasse(mc, false);
		}
		if (q == 227) {
			mc.options.setPerspective(costas);
			servidor(mc, p -> p.teleport(p.getServerWorld(), 0.5, 201, 0.5, 0, 0));
		}
		if (q == 230) mc.options.useKey.setPressed(true);
		if (q == 236) mc.options.setPerspective(frente);
		if (q == 248) foto(mc, "R6-mira");
		if (q == 249) mc.options.setPerspective(costas);
		if (q == 250) mc.options.useKey.setPressed(false);
		if (q == 253) foto(mc, "R7-voo");
		if (q == 285) {
			mc.options.setPerspective(olhos);
			servidor(mc, p -> {
				p.getInventory().clear();
			});
		}
		if (q == 330) com.swordmasters.cliente.SwordMastersCliente.missoes(mc);
		if (q == 345) {
			exige(mc.currentScreen != null && mc.currentScreen.getClass().getName().contains("jei"), "missões no JEI: " + mc.currentScreen);
			foto(mc, "S0-jei");
			var falta = com.swordmasters.cliente.jei.Jei.conferir();
			exige(falta.isEmpty(), "sem página no JEI, " + falta.size() + ": " + falta.subList(0, Math.min(40, falta.size())));
		}
		if (q == 347) mc.setScreen(null);
		int[] paginas = {1, 13, 63, 2};
		for (int i = 0; i < 4; i++) {
			if (q == 348 + i * 6) livro(mc, paginas[i]);
			if (q == 352 + i * 6) foto(mc, "S" + (i + 1) + "-livro");
		}
		if (q == 374) {
			mc.setScreen(null);
			servidor(mc, p -> p.changeGameMode(GameMode.CREATIVE));
		}
		if (q == 382) mc.setScreen(new net.minecraft.client.gui.screen.ingame.CreativeInventoryScreen(mc.player, mc.world.getEnabledFeatures(), false));
		if (q == 386) ((net.fabricmc.fabric.api.client.itemgroup.v1.FabricCreativeInventoryScreen) mc.currentScreen).setSelectedItemGroup(Registries.ITEM_GROUP.get(SwordMasters.id("artefatos")));
		if (q == 398) foto(mc, "S5-artefatos");
		if (q == 400) {
			mc.setScreen(null);
			servidor(mc, p -> {
				p.getInventory().clear();
				p.changeGameMode(GameMode.SURVIVAL);
				limpar(p.getServerWorld());
			});
		}
	}

	private static void matar(net.minecraft.server.network.ServerPlayerEntity p) {
		for (var e : p.getServerWorld().getEntitiesByClass(net.minecraft.entity.mob.MobEntity.class, p.getBoundingBox().expand(40), x -> x.isAlive())) {
			e.timeUntilRegen = 0;
			e.damage(p.getDamageSources().playerAttack(p), 9_000_000);
		}
	}

	private static final int VINTE = 590;
	private static final java.util.List<String> CHEFES21 = java.util.List.of("hidra", "tita_areia", "senhor_brasas", "devorador"), BICHOS21 = java.util.List.of("javali_runico", "yeti", "espantalho", "cogumelao", "mariposa", "salamandra", "carrasco", "brasalume", "sentinela", "arraia", "cavaleiro_estelar");
	private static double alto;
	private static int manaAntes, tiqueAntes;

	/** Novidades da 2.1: asas do orbe, flechas, armas de chefe, monstros e chefes. */
	private static void vinte(MinecraftClient mc, int q) {
		var costas = net.minecraft.client.option.Perspective.THIRD_PERSON_BACK;
		var olhos = net.minecraft.client.option.Perspective.FIRST_PERSON;
		if (q == 0) {
			mc.player.closeHandledScreen(); // a janela do criativo da cena anterior ficou aberta por dentro
			mc.options.setPerspective(costas);
			servidor(mc, p -> {
				limpar(p.getServerWorld());
				p.getInventory().clear();
				p.changeGameMode(GameMode.SURVIVAL);
				p.teleport(p.getServerWorld(), 0.5, 201, 0.5, 0, 0);
				p.getInventory().setStack(20, item("orbe_laminas"));
				com.swordmasters.Mana.somar(p, 9999);
			});
		}
		if (q == 30) foto(mc, "T0-costas");
		if (q == 32) {
			exige(mc.player.getAbilities().allowFlying, "o orbe no inventário deixa voar");
			mc.player.getAbilities().flying = true;
			mc.player.sendAbilitiesUpdate();
			mc.player.setVelocity(0, 0.9, 0);
			alto = mc.player.getY();
		}
		if (q == 40) servidor(mc, p -> {
			manaAntes = com.swordmasters.Mana.de(p);
			tiqueAntes = p.getServer().getTicks();
		});
		if (q == 62) {
			foto(mc, "T1-asas");
			exige(mc.player.getY() > alto + 1, "voando: " + (mc.player.getY() - alto));
		}
		if (q == 80) servidor(mc, p -> {
			int n = p.getServer().getTicks() - tiqueAntes, d = Math.round((manaAntes - com.swordmasters.Mana.de(p)) * 40f / Math.max(1, n)); // máquina lenta não anda no mesmo passo
			exige(d >= 8 && d <= 15, "mana de 2 s de voo no nível I: " + d);
			p.getInventory().setStack(20, item("orbe_laminas_4"));
		});
		if (q == 95) servidor(mc, p -> {
			com.swordmasters.Mana.somar(p, -9999);
			com.swordmasters.Mana.somar(p, 4);
			manaAntes = com.swordmasters.Mana.de(p);
		});
		if (q == 125) servidor(mc, p -> exige(p.getAbilities().flying && com.swordmasters.Mana.de(p) >= manaAntes, "nível IV voa de graça: mana " + manaAntes + " -> " + com.swordmasters.Mana.de(p)));
		if (q == 126) mc.player.setYaw(35);
		if (q == 130) foto(mc, "T2-asas4");
		if (q == 131) servidor(mc, p -> p.getInventory().clear());
		if (q == 150) {
			exige(!mc.player.getAbilities().allowFlying, "sem o orbe não voa");
			mc.options.setPerspective(olhos);
			servidor(mc, p -> {
				var w = p.getServerWorld();
				p.clearStatusEffects();
				p.setHealth(p.getMaxHealth());
				p.teleport(w, 0.5, 201, 0.5, 0, 0);
				int i = 0;
				for (var e : com.swordmasters.Elemento.values()) {
					if (e == com.swordmasters.Elemento.TRINDADE) continue;
					var f = com.swordmasters.classe.FlechaElemental.TIPO.create(w);
					var n = new net.minecraft.nbt.NbtCompound();
					n.putByte("cor", (byte) e.ordinal());
					f.readCustomDataFromNbt(n);
					f.setNoGravity(true);
					f.refreshPositionAndAngles(2.6 - i % 4 * 1.2, 203.6 - i / 4 * 0.6, 3.4, 90, 0);
					f.setVelocity(0.02, 0, 0);
					w.spawnEntity(f);
					i++;
				}
			});
		}
		if (q == 160) foto(mc, "T3-flechas");
		if (q == 161) semClasse(mc, true);
		if (q == 162) alvo(mc, 9.5);
		if (q == 163) servidor(mc, p -> {
			p.setStackInHand(net.minecraft.util.Hand.MAIN_HAND, item("arco_raio_2"));
			p.getInventory().setStack(9, new ItemStack(net.minecraft.item.Items.ARROW, 20));
		});
		if (q == 170) mc.options.useKey.setPressed(true);
		if (q == 195) mc.options.useKey.setPressed(false);
		if (q == 198) foto(mc, "T4-tiro");
		if (q == 215) {
			ferido(mc, "flecha de raio");
			semClasse(mc, false);
		}
		String[] armas = {"presa_hidra", "punho_tita", "lamina_brasas", "foice_estelar"};
		for (int i = 0; i < 4; i++) {
			int o = 216 + i * 40;
			if (q == o) {
				alvo(mc, 6.5);
				maos(mc, armas[i], null);
				mc.options.setPerspective(olhos);
			}
			if (q == o + 14) foto(mc, "U" + i + "-mao");
			if (q == o + 15) servidor(mc, p -> {
				com.swordmasters.Mana.somar(p, 9999);
				p.getMainHandStack().use(p.getServerWorld(), p, net.minecraft.util.Hand.MAIN_HAND);
			});
			if (q == o + 17) mc.options.setPerspective(costas);
			if (q == o + 27) foto(mc, "U" + i + "-poder");
		}
		if (q == 376) mc.options.setPerspective(olhos);
		for (int g = 0; g < 2; g++) {
			int a = g * 6, b = g == 0 ? 6 : 11;
			if (q == 408 + g * 26) servidor(mc, p -> {
				var w = p.getServerWorld();
				limpar(w);
				p.getInventory().clear();
				p.teleport(w, 0.5, 201, 0.5, 0, 0);
				for (int k = a; k < b; k++) {
					var m = com.swordmasters.monstro.Monstros.TIPOS.get(BICHOS21.get(k)).create(w);
					m.setAiDisabled(true);
					m.refreshPositionAndAngles(0.5 - (k - a - (b - a - 1) / 2.0) * 2.7, 201, 9.5, 180, 0);
					m.setBodyYaw(180);
					m.setHeadYaw(180);
					w.spawnEntity(m);
				}
			});
			if (q == 432 + g * 26) foto(mc, "V" + g + "-monstros");
		}
		for (int i = 0; i < 4; i++) {
			if (q == 462 + i * 30) chefe(mc, CHEFES21.get(i), 11);
			if (q == 462 + i * 30 + 26) foto(mc, "W" + i + "-chefe");
		}
		if (q == 585) servidor(mc, p -> {
			limpar(p.getServerWorld());
			p.clearStatusEffects();
			p.setHealth(p.getMaxHealth());
		});
	}

	private static net.minecraft.util.math.BlockPos achar(net.minecraft.server.world.ServerWorld w, String l, int raio) {
		var e = w.getRegistryManager().get(net.minecraft.registry.RegistryKeys.STRUCTURE).getEntry(SwordMasters.id(l)).orElseThrow();
		var r = w.getChunkManager().getChunkGenerator().locateStructure(w, net.minecraft.registry.entry.RegistryEntryList.of(e), new net.minecraft.util.math.BlockPos(0, 64, 0), raio, false);
		return r == null ? null : r.getFirst();
	}

	private static double i4(String l, net.minecraft.util.math.BlockBox b) {
		return b.getMinY() + b.getBlockCountY() * (l.equals("colosso") ? 0.62 : 0.55);
	}

	private static net.minecraft.server.world.ServerWorld de(net.minecraft.server.MinecraftServer s, String l) {
		if (java.util.List.of("cao_infernal", "fenix", "forte", "colosso", "salamandra", "carrasco", "brasalume", "senhor_brasas", "forjador").contains(l)) return s.getWorld(net.minecraft.world.World.NETHER);
		if (java.util.List.of("vigia", "arco", "soberano", "sentinela", "arraia", "cavaleiro_estelar", "devorador").contains(l)) return s.getWorld(net.minecraft.world.World.END);
		if (l.equals("rei_partido") || com.swordmasters.mundo.Reino.MONSTROS.contains(l)) return s.getWorld(com.swordmasters.mundo.Reino.MUNDO);
		return s.getOverworld();
	}

	/** Procura todas as estruturas, confere os blocos e conta os monstros que nascem sozinhos. */
	private void mundos(MinecraftClient mc, int k) {
		var ids = mc.getServer().getRegistryManager().get(net.minecraft.registry.RegistryKeys.STRUCTURE).getIds().stream().filter(i -> i.getNamespace().equals("swordmasters")).map(net.minecraft.util.Identifier::getPath).sorted().toList();
		if (k < ids.size() * 4) {
			if (k % 4 == 0) servidor(mc, p -> {
				String l = ids.get(k / 4);
				var w = de(p.getServer(), l);
				long t0 = System.currentTimeMillis();
				var q = achar(w, l, 40);
				long t1 = System.currentTimeMillis();
				if (q == null) {
					System.out.println("PAINEL_ERRO estrutura não existe no mundo: " + l);
					return;
				}
				var e = w.getRegistryManager().get(net.minecraft.registry.RegistryKeys.STRUCTURE).get(SwordMasters.id(l));
				var c = w.getChunk(q.getX() >> 4, q.getZ() >> 4);
				var ini = c.getStructureStart(e);
				if (ini == null || !ini.hasChildren()) {
					System.out.println("PAINEL_ERRO estrutura vazia: " + l);
					return;
				}
				var b = ini.getBoundingBox();
				for (int x = b.getMinX() >> 4; x <= b.getMaxX() >> 4; x++) for (int z = b.getMinZ() >> 4; z <= b.getMaxZ() >> 4; z++) w.getChunk(x, z);
				int n = 0, baus = 0;
				for (var v : net.minecraft.util.math.BlockPos.iterate(b.getMinX(), b.getMinY(), b.getMinZ(), b.getMaxX(), b.getMaxY(), b.getMaxZ())) {
					var bs = w.getBlockState(v);
					if (!bs.isAir()) n++;
					if (bs.isOf(net.minecraft.block.Blocks.CHEST) || bs.isOf(net.minecraft.block.Blocks.BARREL)) baus++;
				}
				System.out.println("LUGAR " + l + " em " + q.getX() + "," + b.getMinY() + "," + q.getZ() + " tamanho " + b.getBlockCountX() + "x" + b.getBlockCountY() + "x" + b.getBlockCountZ() + " blocos " + n + " baus " + baus + " achou em " + (t1 - t0) + " ms");
			});
			return;
		}
		int j = k - ids.size() * 4;
		String[] fotos = {"vila_planicie", "vila_neve", "vila_deserto", "vila_savana", "vila_taiga", "vila_pantano", "vila_selva", "vila_cerejeira", "yeti", "hidra", "tita_areia"};
		for (int i = 0; i < 11; i++) {
			String l = fotos[i];
			if (j == 5 + i * 230) servidor(mc, p -> {
				var w = p.getServer().getOverworld();
				var q = achar(w, l, 60);
				w.setTimeOfDay(24000 * 40 + 3000);
				w.setWeather(999999, 0, false, false);
				p.changeGameMode(GameMode.SPECTATOR);
				p.clearStatusEffects();
				int y = w.getChunk((q.getX() + 8) >> 4, (q.getZ() + 8) >> 4).getStructureStart(w.getRegistryManager().get(net.minecraft.registry.RegistryKeys.STRUCTURE).get(SwordMasters.id(l))) == null && w.getChunk(q.getX() >> 4, q.getZ() >> 4) == null ? 0 : w.getTopY(net.minecraft.world.Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, q.getX() + 14, q.getZ() + 14);
				int longe = l.startsWith("vila") ? 40 : 30;
				w.getChunk((q.getX() + longe) >> 4, (q.getZ() + longe) >> 4);
				y = Math.max(y + 15, w.getTopY(net.minecraft.world.Heightmap.Type.MOTION_BLOCKING, q.getX() + longe, q.getZ() + longe) + 5);
				p.teleport(w, q.getX() + longe, y, q.getZ() + longe, 135, 28);
			});
			if (j == 5 + i * 230 + 60) {
				mc.options.hudHidden = true;
				mc.options.getViewDistance().setValue(8);
			}
			if (j == 5 + i * 230 + 220) foto(mc, "J" + i + "-" + l);
			if (j == 5 + i * 230 + 222) servidor(mc, p -> {
				var c = new java.util.TreeMap<String, Integer>();
				p.getServerWorld().getEntitiesByClass(net.minecraft.entity.LivingEntity.class, p.getBoundingBox().expand(90), e -> e != p).forEach(e -> c.merge(e instanceof net.minecraft.entity.passive.VillagerEntity v ? "aldeao:" + v.getVillagerData().getProfession().id() : net.minecraft.registry.Registries.ENTITY_TYPE.getId(e.getType()).getPath(), 1, Integer::sum));
				System.out.println("LUGAR moradores de " + l + ": " + c);
			});
		}
		// uma noite no mundo e um tempo no Nether: quem nasce sozinho?
		for (int i = 0; i < 3; i++) {
			int de = 2550 + i * 620;
			boolean inferno = i == 1, manha = i == 2;
			if (j == de) mc.options.hudHidden = false;
			if (j == de) servidor(mc, p -> {
				var s = p.getServer();
				var w = s.getOverworld();
				limpar(w);
				s.getOverworld().setTimeOfDay(24000 * 30 + (manha ? 1000 : 15000));
				w.getGameRules().get(GameRules.DO_MOB_SPAWNING).set(true, s);
				p.changeGameMode(manha ? GameMode.SURVIVAL : GameMode.CREATIVE);
				p.getAbilities().flying = !manha;
				p.sendAbilitiesUpdate();
				// terra firme: planície, depois floresta
				var q = w.locateBiome(b -> b.matchesKey(inferno ? net.minecraft.world.biome.BiomeKeys.FOREST : net.minecraft.world.biome.BiomeKeys.PLAINS), new net.minecraft.util.math.BlockPos(1500, 64, 1500), 6400, 32, 64).getFirst();
				w.getChunk(q.getX() >> 4, q.getZ() >> 4);
				p.teleport(w, q.getX(), w.getTopY(net.minecraft.world.Heightmap.Type.MOTION_BLOCKING, q.getX(), q.getZ()) + (manha ? 0 : 6), q.getZ(), 0, manha ? 5 : 40);
			});
			if (j > de && j < de + 600 && j % 100 == 0) servidor(mc, p -> {
				var c = new java.util.TreeMap<String, Integer>();
				p.getServerWorld().iterateEntities().forEach(e -> {
					if (e instanceof net.minecraft.entity.mob.HostileEntity) c.merge((e.getY() > 60 ? "" : "caverna ") + net.minecraft.registry.Registries.ENTITY_TYPE.getId(e.getType()).toShortTranslationKey(), 1, Integer::sum);
				});
				if (manha) {
					var w = p.getServerWorld();
					System.out.println("DIURNOS sozinhos " + com.swordmasters.mundo.Dia.perto(w, p));
					if (j == de + 500) {
						// doze sorteios seguidos, como dois minutos de jogo
						for (int v = 0; v < 12; v++) com.swordmasters.mundo.Dia.passar(w, 0);
						int n = com.swordmasters.mundo.Dia.perto(w, p);
						exige(n > 0 && n <= com.swordmasters.mundo.Dia.LIMITE, "monstros de dia: " + n);
					}
				}
				System.out.println("NASCEU " + (manha ? "de dia " : inferno ? "floresta " : "planicie ") + c);
			});
		}
		int r = j - 620 - 1610;
		if (r == 2190) servidor(mc, p -> {
			var w = p.getServer().getOverworld();
			w.getGameRules().get(GameRules.DO_MOB_SPAWNING).set(false, p.getServer());
			limpar(w);
			w.setTimeOfDay(24000 * 60 + 3000);
			w.setWeather(999999, 0, false, false);
			var q = achar(w, "vila_planicie", 40);
			p.changeGameMode(GameMode.CREATIVE);
			w.getChunk((q.getX() + 8) >> 4, (q.getZ() + 9) >> 4);
			p.teleport(w, q.getX() + 8, w.getTopY(net.minecraft.world.Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, q.getX() + 8, q.getZ() + 9) + 1, q.getZ() + 9, 135, 5);
		});
		if (r == 2290) servidor(mc, p -> {
			var c = com.swordmasters.vila.Ataque.centro(p.getServerWorld(), p.getBlockPos());
			exige(c != null, "a vila não foi reconhecida");
			int g = p.getServerWorld().getEntitiesByClass(com.swordmasters.monstro.Guarda.class, p.getBoundingBox().expand(60), e -> true).size();
			exige(g >= 2, "guardas na praça: " + g);
			exige(com.swordmasters.vila.Ataque.comecar(p.getServerWorld(), c, 10, 60), "o ataque não começou");
		});
		if (r == 2320) foto(mc, "O0-perigo");
		if (r == 2400 || r == 2520 || r == 2640) foto(mc, "O" + (r - 2280) / 120 + "-ataque");
		if (r > 2350 && r < 2640 && r % 20 == 0) servidor(mc, p -> p.getServerWorld().getEntitiesByClass(com.swordmasters.monstro.Monstro.class, p.getBoundingBox().expand(70), e -> !(e instanceof com.swordmasters.monstro.Soldado)).stream().findFirst().ifPresent(e -> {
			var v = p.getEyePos().relativize(e.getEyePos());
			p.teleport(p.getServerWorld(), p.getX(), p.getY(), p.getZ(), (float) (Math.toDegrees(Math.atan2(v.z, v.x)) - 90), 6);
		}));
		if (r == 2642) servidor(mc, p -> System.out.println("ATAQUE " + java.util.Arrays.toString(com.swordmasters.vila.Ataque.estado(p.getServerWorld(), p.getBlockPos())) + " moradores " + p.getServerWorld().getEntitiesByClass(net.minecraft.entity.passive.VillagerEntity.class, p.getBoundingBox().expand(60), e -> e.isAlive()).size() + " guardas " + p.getServerWorld().getEntitiesByClass(com.swordmasters.monstro.Guarda.class, p.getBoundingBox().expand(60), e -> e.isAlive()).size()));
		if (r == 2650) servidor(mc, p -> {
			p.changeGameMode(GameMode.SURVIVAL);
			limpar(p.getServerWorld());
			var w = p.getServerWorld();
			casa = p.getPos();
			Niveis.de(p).nivel = 100;
			p.setHealth(p.getMaxHealth());
			exige(com.swordmasters.mundo.Reino.ir(p, p.getBlockPos()), "o Reino existe");
			exige(p.getServerWorld().getRegistryKey() == com.swordmasters.mundo.Reino.MUNDO && Niveis.de(p).fez.contains("reino"), "chegou ao Reino");
		});
		if (r == 2750) {
			foto(mc, "P0-reino");
			servidor(mc, p -> {
				p.getAbilities().allowFlying = p.getAbilities().flying = false;
				p.sendAbilitiesUpdate();
				exige(p.isOnGround() && p.getY() > 40, "chão firme no Reino: " + p.getPos());
				exige(net.minecraft.util.math.BlockPos.stream(p.getBoundingBox().expand(4)).anyMatch(q -> p.getServerWorld().getBlockState(q).isOf(com.swordmasters.mundo.Reino.ancora)), "âncora de volta");
				firme = p.getPos();
				p.teleport(p.getServerWorld(), p.getX(), 2, p.getZ(), 0, 0);
			});
		}
		if (r == 2775) servidor(mc, p -> {
			exige(p.getPos().distanceTo(firme) < 3 && p.isAlive() && p.getHealth() < p.getMaxHealth() * 0.9, "voltou do vazio: " + p.getPos() + " vida " + p.getHealth());
			p.changeGameMode(GameMode.CREATIVE);
			p.getServerWorld().getGameRules().get(GameRules.DO_MOB_SPAWNING).set(true, p.getServer());
		});
		if (r > 2800 && r <= 3300 && r % 100 == 0) servidor(mc, p -> {
			var c = new java.util.TreeMap<String, Integer>();
			p.getServerWorld().iterateEntities().forEach(e -> {
				if (e instanceof net.minecraft.entity.mob.MobEntity) c.merge(net.minecraft.registry.Registries.ENTITY_TYPE.getId(e.getType()).toString(), 1, Integer::sum);
			});
			System.out.println("NASCEU reino " + p.getServerWorld().getBiome(p.getBlockPos()).getIdAsString() + " " + c);
			if (r == 3300) exige(c.size() > 0 && c.keySet().stream().allMatch(x -> x.startsWith("swordmasters:")), "monstros do Reino: " + c);
		});
		if (r == 3302) servidor(mc, p -> {
			var w = p.getServerWorld();
			w.getGameRules().get(GameRules.DO_MOB_SPAWNING).set(false, p.getServer());
			limpar(w);
			p.resetPortalCooldown();
			p.setPortalCooldown(0);
			for (var q : net.minecraft.util.math.BlockPos.iterate(p.getBlockPos().add(-6, -4, -6), p.getBlockPos().add(6, 4, 6))) if (w.getBlockState(q).isOf(com.swordmasters.mundo.Reino.ancora)) {
				w.getBlockState(q).onUse(w, p, new net.minecraft.util.hit.BlockHitResult(q.toCenterPos(), net.minecraft.util.math.Direction.UP, q.toImmutable(), false));
				break;
			}
			exige(p.getServerWorld() == p.getServer().getOverworld() && p.getPos().distanceTo(casa) < 2, "a âncora trouxe de volta: " + p.getPos());
			// agora pelo portal: entra andando nele, chega ao Reino e volta
			p.changeGameMode(GameMode.CREATIVE);
			p.getAbilities().flying = false;
			p.sendAbilitiesUpdate();
			p.setPortalCooldown(0);
			com.swordmasters.mundo.AjudaMundo.portal(w.getServer().getOverworld(), p.getBlockPos());
		});
		if (r == 3380) {
			servidor(mc, p -> {
				exige(p.getServerWorld().getRegistryKey() == com.swordmasters.mundo.Reino.MUNDO, "o portal levou ao Reino: " + p.getServerWorld().getRegistryKey().getValue() + " " + p.getPos());
				p.teleport(p.getServerWorld(), p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 4, 180, 5);
				p.getAbilities().flying = true;
				p.sendAbilitiesUpdate();
			});
		}
		if (r == 3410) {
			foto(mc, "P1-portal");
			servidor(mc, p -> {
				p.setPortalCooldown(0);
				for (var q : net.minecraft.util.math.BlockPos.iterate(p.getBlockPos().add(-8, -4, -8), p.getBlockPos().add(8, 4, 8))) if (p.getServerWorld().getBlockState(q).isOf(com.swordmasters.mundo.PortalReino.bloco)) {
					p.teleport(p.getServerWorld(), q.getX() + 0.5, q.getY(), q.getZ() + 0.5, 0, 0);
					return;
				}
				exige(false, "sem portal de volta no Reino");
			});
		}
		if (r == 3460) {
			servidor(mc, p -> exige(p.getServerWorld() == p.getServer().getOverworld() && p.getPos().distanceTo(casa) < 3, "o portal trouxe de volta: " + p.getPos()));
			mc.scheduleStop();
		}
	}
}
