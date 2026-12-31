package com.swordmasters.cliente;

import com.swordmasters.equipamento.Equipamentos;
import com.swordmasters.fusao.Fusao;
import com.swordmasters.monstro.Monstros;
import com.swordmasters.nivel.Ficha;
import com.swordmasters.rede.Rede;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer;
import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.minecraft.client.gui.screen.ingame.HandledScreens;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.text.Text;
import net.minecraft.resource.ResourceType;
import org.lwjgl.glfw.GLFW;

public class SwordMastersCliente implements ClientModInitializer {
	/** Aparece em Opções > Controles, onde o jogador escolhe outra tecla. */
	public static final KeyBinding PAINEL = new KeyBinding("key.swordmasters.painel", GLFW.GLFW_KEY_K, "key.categories.swordmasters");

	public static final KeyBinding HABILIDADE = new KeyBinding("key.swordmasters.habilidade", GLFW.GLFW_KEY_R, "key.categories.swordmasters");
	/** Missões: no JEI, se ele existir, ou na aba do painel. */
	public static final KeyBinding MISSOES = new KeyBinding("key.swordmasters.missoes", GLFW.GLFW_KEY_J, "key.categories.swordmasters");
	public static final KeyBinding TROCAR = new KeyBinding("key.swordmasters.trocar", GLFW.GLFW_KEY_G, "key.categories.swordmasters");

	public static final KeyBinding PODER = new KeyBinding("key.swordmasters.poder", GLFW.GLFW_KEY_V, "key.categories.swordmasters");
	public static final KeyBinding SUPER = new KeyBinding("key.swordmasters.super", GLFW.GLFW_KEY_H, "key.categories.swordmasters");
	/** Uma tecla para cada habilidade, na ordem da aba Classe: teclado numérico, de 1 a 9. */
	public static final KeyBinding[] DIRETAS = new KeyBinding[18];
	private static final int[] TECLAS = {GLFW.GLFW_KEY_KP_1, GLFW.GLFW_KEY_KP_2, GLFW.GLFW_KEY_KP_3, GLFW.GLFW_KEY_KP_4, GLFW.GLFW_KEY_KP_5, GLFW.GLFW_KEY_KP_6, GLFW.GLFW_KEY_KP_7, GLFW.GLFW_KEY_KP_8, GLFW.GLFW_KEY_KP_9,
			GLFW.GLFW_KEY_KP_0, GLFW.GLFW_KEY_KP_DECIMAL, GLFW.GLFW_KEY_KP_DIVIDE, GLFW.GLFW_KEY_KP_MULTIPLY, GLFW.GLFW_KEY_KP_SUBTRACT, GLFW.GLFW_KEY_KP_ADD, GLFW.GLFW_KEY_KP_ENTER, GLFW.GLFW_KEY_UNKNOWN, GLFW.GLFW_KEY_UNKNOWN};
	/** Cada dono tem a sua tecla: classe principal, segunda classe e monarca. */
	public static final KeyBinding SEGUNDA = new KeyBinding("key.swordmasters.segunda", GLFW.GLFW_KEY_Z, "key.categories.swordmasters");
	public static final KeyBinding MONARCA = new KeyBinding("key.swordmasters.monarca", GLFW.GLFW_KEY_Y, "key.categories.swordmasters");
	public static final KeyBinding ROLAR = new KeyBinding("key.swordmasters.rolar", GLFW.GLFW_KEY_LEFT_ALT, "key.categories.swordmasters");
	/** Segurar ergue a guarda com a arma; na hora exata, apara. */
	public static final KeyBinding APARAR = new KeyBinding("key.swordmasters.aparar", GLFW.GLFW_KEY_C, "key.categories.swordmasters");
	/** Trava a câmera no inimigo. */
	public static final KeyBinding MIRAR = new KeyBinding("key.swordmasters.mirar", GLFW.GLFW_KEY_B, "key.categories.swordmasters");
	public static final KeyBinding[] DONOS = {HABILIDADE, SEGUNDA, MONARCA};

	static {
		for (int i = 0; i < DIRETAS.length; i++) DIRETAS[i] = new KeyBinding("key.swordmasters.hab" + (i + 1), TECLAS[i], "key.categories.swordmasters");
	}

	/** O jogo mostra o 1 do teclado numérico como "1", igual ao de cima; aqui ele diz qual é. */
	static Text nome(KeyBinding k) {
		String id = k.getBoundKeyTranslationKey(), n = "key.keyboard.keypad.";
		return id.startsWith(n) && !id.endsWith("equal") ? Text.translatable("swordmasters.numerico", curta(k).substring(1)) : k.getBoundKeyLocalizedText();
	}

	/** O nome da tecla em até 3 letras, para caber no canto de um slot; vazio se não houver tecla. */
	static String curta(KeyBinding k) {
		if (k.isUnbound()) return "";
		String s = k.getBoundKeyLocalizedText().getString(), id = k.getBoundKeyTranslationKey();
		if (id.startsWith("key.keyboard.keypad.")) return "N" + switch (id.substring(20)) {
			case "decimal" -> ".";
			case "divide" -> "/";
			case "multiply" -> "*";
			case "subtract" -> "-";
			case "add" -> "+";
			case "enter" -> "Ent";
			default -> id.substring(20, 21);
		};
		if (id.startsWith("key.mouse.")) return "M" + s.replaceAll("\\D", "");
		return s.length() <= 3 ? s : s.substring(0, 3);
	}

	@Override
	public void onInitializeClient() {
		for (net.minecraft.item.Item a : com.swordmasters.classe.Arsenal.ARCOS) {
			net.minecraft.client.item.ModelPredicateProviderRegistry.register(a, net.minecraft.util.Identifier.ofVanilla("pull"), (s, m, e, n) ->
					e == null || e.getActiveItem() != s ? 0 : com.swordmasters.classe.Porte.puxar(e, s.getMaxUseTime(e) - e.getItemUseTimeLeft()) / 20f);
			net.minecraft.client.item.ModelPredicateProviderRegistry.register(a, net.minecraft.util.Identifier.ofVanilla("pulling"), (s, m, e, n) -> e != null && e.isUsingItem() && e.getActiveItem() == s ? 1 : 0);
		}
		Brilho.registrar();
		net.minecraft.client.item.ModelPredicateProviderRegistry.register(net.minecraft.item.Items.BOW, net.minecraft.util.Identifier.ofVanilla("pull"), (s, m, e, n) ->
				e == null || e.getActiveItem() != s ? 0 : com.swordmasters.classe.Porte.puxar(e, s.getMaxUseTime(e) - e.getItemUseTimeLeft()) / 20f);
		com.swordmasters.classe.Porte.noCliente = p -> p == net.minecraft.client.MinecraftClient.getInstance().player ? Estado.ficha : null;
		net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback.EVENT.register((s, x, tipo, l) -> Dano.dica(s, l));
		net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback.EVENT.register((s, x, tipo, l) -> {
			if (com.swordmasters.classe.Porte.donos(s.getItem()).isEmpty()) return;
			boolean minha = com.swordmasters.classe.Porte.pode(Estado.ficha, s.getItem());
			l.add(Math.min(1, l.size()), Text.translatable("swordmasters.dica.classes", com.swordmasters.classe.Porte.nomes(s.getItem())).formatted(minha ? net.minecraft.util.Formatting.GREEN : net.minecraft.util.Formatting.RED));
		});
		HandledScreens.register(Fusao.TELA, FusaoScreen::new);
		HandledScreens.register(com.swordmasters.raridade.MesaScreenHandler.CRIACAO, MesaScreen::new);
		HandledScreens.register(com.swordmasters.raridade.MesaScreenHandler.INFUSAO, MesaScreen::new);
		HandledScreens.register(com.swordmasters.oficina.DesmonteScreenHandler.TIPO, DesmonteScreen::new);
		HandledScreens.register(com.swordmasters.oficina.AparenciaScreenHandler.TIPO, AparenciaScreen::new);
		ArmorRenderer.register(new ArmaduraRenderer(), Equipamentos.ARMADURAS.toArray(new net.minecraft.item.Item[0]));
		var recorte = net.minecraft.client.render.RenderLayer.getCutout();
		for (String n : java.util.List.of("capim_prata", "flor_lamina", "broto_brasa", "dente_cristal")) net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap.INSTANCE.putBlock(com.swordmasters.mundo.Reino.BLOCOS.get(n), recorte);
		com.swordmasters.mundo.Construcao.BLOCOS.forEach((n, b) -> {
			String c = com.swordmasters.mundo.Construcao.CLASSE.get(n);
			if (c.equals("vidraca")) net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap.INSTANCE.putBlock(b, net.minecraft.client.render.RenderLayer.getTranslucent());
			else if (java.util.List.of("porta", "alcapao", "lampiao", "estandarte", "braseiro").contains(c)) net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap.INSTANCE.putBlock(b, recorte);
		});
		net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap.INSTANCE.putBlock(com.swordmasters.mundo.PortalReino.bloco, net.minecraft.client.render.RenderLayer.getTranslucent());
		for (String n : java.util.List.of("folhas_prata", "folhas_rubro")) net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap.INSTANCE.putBlock(com.swordmasters.mundo.Reino.BLOCOS.get(n), net.minecraft.client.render.RenderLayer.getCutoutMipped());
		net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap.INSTANCE.putBlock(com.swordmasters.mundo.Reino.BLOCOS.get("cristal_partido"), net.minecraft.client.render.RenderLayer.getTranslucent());
		var trofeu = new TrofeuRenderer();
		net.minecraft.client.render.block.entity.BlockEntityRendererFactories.register(com.swordmasters.mundo.TrofeuBlock.TIPO, c -> trofeu);
		for (var b : com.swordmasters.mundo.TrofeuBlock.TODOS) net.fabricmc.fabric.api.client.rendering.v1.BuiltinItemRendererRegistry.INSTANCE.register(b, trofeu);
		Monstros.TIPOS.forEach((id, t) -> EntityRendererRegistry.register(t, c -> new MonstroRenderer(c, Monstros.ESPECIES.get(id))));
		for (net.minecraft.item.Item o : Monstros.OVOS) ColorProviderRegistry.ITEM.register((s, camada) -> 0xFF000000 | ((net.minecraft.item.SpawnEggItem) o).getColor(camada), o);
		ResourceManagerHelper.get(ResourceType.CLIENT_RESOURCES).registerReloadListener(new SimpleSynchronousResourceReloadListener() {
			@Override
			public net.minecraft.util.Identifier getFabricId() {
				return com.swordmasters.SwordMasters.id("malhas");
			}

			@Override
			public void reload(net.minecraft.resource.ResourceManager m) {
				Malha.limpar();
				Icones.limpar();
				Animacao.limpar();
			}
		});
		for (KeyBinding k : new KeyBinding[]{PAINEL, HABILIDADE, SEGUNDA, MONARCA, TROCAR, PODER, SUPER, ROLAR, APARAR, MIRAR, MISSOES}) KeyBindingHelper.registerKeyBinding(k);
		for (KeyBinding k : DIRETAS) KeyBindingHelper.registerKeyBinding(k);
		ClientTickEvents.END_CLIENT_TICK.register(mc -> {
			while (PAINEL.wasPressed()) if (mc.player != null && mc.currentScreen == null) abrirPainel(mc);
			while (MISSOES.wasPressed()) if (mc.player != null && mc.currentScreen == null) missoes(mc);
			for (int i = 0; i < 3; i++) while (DONOS[i].wasPressed()) if (mc.player != null) pedir("usar", i, 0);
			while (PODER.wasPressed()) if (mc.player != null) pedir("poder", 0, 0);
			while (SUPER.wasPressed()) if (mc.player != null) pedir("poder", 1, 0);
			for (int i = 0; i < DIRETAS.length; i++) while (DIRETAS[i].wasPressed()) if (mc.player != null) pedir("usar_n", i, 0);
			while (TROCAR.wasPressed()) if (mc.player != null) pedir("trocar", net.minecraft.client.gui.screen.Screen.hasControlDown() ? 2 : net.minecraft.client.gui.screen.Screen.hasShiftDown() ? 1 : 0, 0);
		});
		net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents.AFTER_ENTITIES.register(Magico::desenhar);
		net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents.AFTER_ENTITIES.register(GolpesCliente::desenhar);
		ClientTickEvents.END_CLIENT_TICK.register(GolpesCliente::passo);
		ClientTickEvents.END_CLIENT_TICK.register(Trilha::passo);
		net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback.EVENT.register((s, x, tipo, l) -> {
			if (!com.swordmasters.classe.Maestria.serve(s)) return;
			int n = com.swordmasters.classe.Maestria.nivel(s), cheio = Math.round(10 * com.swordmasters.classe.Maestria.andou(s));
			if (n == 0 && com.swordmasters.classe.Maestria.pontos(s) == 0) return;
			var linha = Text.translatable("swordmasters.maestria", n == 0 ? "0" : com.swordmasters.mundo.Revanche.romano(n)).formatted(net.minecraft.util.Formatting.GOLD);
			linha.append(Text.literal("  " + "▮".repeat(cheio)).formatted(net.minecraft.util.Formatting.YELLOW)).append(Text.literal("▮".repeat(10 - cheio)).formatted(net.minecraft.util.Formatting.DARK_GRAY));
			int onde = Math.min(1, l.size());
			l.add(onde++, linha);
			if (n > 0) l.add(onde++, Text.translatable("swordmasters.maestria.dano", 3 * n).formatted(net.minecraft.util.Formatting.GRAY));
			for (String q : new String[]{"afiada", "sedenta", "desperta"})
				if (n >= (q.equals("afiada") ? com.swordmasters.classe.Maestria.AFIADA : q.equals("sedenta") ? com.swordmasters.classe.Maestria.SEDENTA : com.swordmasters.classe.Maestria.DESPERTA)) l.add(onde++, Text.translatable("swordmasters.maestria." + q).formatted(net.minecraft.util.Formatting.AQUA));
		});
		net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback.EVENT.register((s, x, tipo, l) -> {
			DicaRaridade.por(s, l);
			DicaRaridade.encantos(s, l);
		});
		ClientPlayNetworking.registerGlobalReceiver(com.swordmasters.rede.Golpes.Golpe.ID, (g, x) -> x.client().execute(() -> GolpesCliente.novo(g)));
		net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents.AFTER_ENTITIES.register(OrbitaCliente::desenhar);
		net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents.AFTER_ENTITIES.register(OrbeCliente::desenhar);
		ClientPlayNetworking.registerGlobalReceiver(com.swordmasters.classe.Orbe.Asas.ID, (o, x) -> x.client().execute(() -> OrbeCliente.asas(o)));
		ClientPlayNetworking.registerGlobalReceiver(com.swordmasters.classe.Orbe.Voo.ID, (o, x) -> x.client().execute(() -> OrbeCliente.novo(o)));
		net.fabricmc.fabric.api.event.client.player.ClientPreAttackCallback.EVENT.register((mc, p, cliques) -> {
			OrbeCliente.atacar(p);
			return Esgrima.clique(mc, p, cliques);
		});
		Centelha.registrar();
		Fisica.registrar();
		ClientTickEvents.END_CLIENT_TICK.register(Mira::passo);
		ClientTickEvents.END_CLIENT_TICK.register(Esgrima::passo);
		ClientTickEvents.END_CLIENT_TICK.register(Postura::passo);
		net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents.START.register(c -> Mira.girar(c.tickCounter().getTickDelta(true)));
		net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents.AFTER_ENTITIES.register(Mira::desenhar);
		ClientTickEvents.END_CLIENT_TICK.register(Auras::jogadores);
		EntityRendererRegistry.register(com.swordmasters.lendario.TridenteLancado.TIPO, TridenteRenderer::new);
		EntityRendererRegistry.register(com.swordmasters.monstro.Campeao.TIPO, CampeaoRenderer::new);
		net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents.AFTER_ENTITIES.register(Rastro::mundo);
		EntityRendererRegistry.register(com.swordmasters.classe.FlechaElemental.TIPO, FlechaRenderer::new);
		ClientPlayNetworking.registerGlobalReceiver(com.swordmasters.lendario.Trindade.Orbita.ID, (o, x) -> x.client().execute(() -> OrbitaCliente.nova(o)));
		ClientPlayNetworking.registerGlobalReceiver(com.swordmasters.rede.Simbolos.Selo.ID, (s, x) -> x.client().execute(() -> Magico.novo(s)));
		com.swordmasters.SwordMasters.abrirPainel = aba -> {
			PainelScreen.irPara(PainelScreen.Aba.valueOf(aba), null);
			net.minecraft.client.MinecraftClient.getInstance().setScreen(new PainelScreen());
		};
		botaoDoCriativo();
		ClientPlayNetworking.registerGlobalReceiver(com.swordmasters.classe.Vocacao.Brasao.ID, (o, x) -> x.client().execute(() -> BrasaoRenderer.QUEM.put(o.quem(), o.qual())));
		net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents.DISCONNECT.register((r, mc) -> BrasaoRenderer.QUEM.clear());
		net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback.EVENT.register((t, r, h, c) -> {
			if (r instanceof net.minecraft.client.render.entity.PlayerEntityRenderer q) {
				h.register(new BrasaoRenderer(q));
				h.register(new Postura.Cintura(q));
				h.register(new Luvas.Vestida(q));
			}
		});
		ClientPlayNetworking.registerGlobalReceiver(com.swordmasters.vila.Loja.Abrir.ID, (o, x) -> x.client().execute(() -> LojaScreen.abrir(o)));
		ClientPlayNetworking.registerGlobalReceiver(com.swordmasters.vila.Pedidos.Conversa.ID, (o, x) -> x.client().execute(() -> ConversaScreen.abrir(o)));
		ClientPlayNetworking.registerGlobalReceiver(com.swordmasters.mundo.LuaDeSangue.Ceu.ID, (o, x) -> x.client().execute(() -> Estado.lua = o.vermelho()));
		ClientPlayNetworking.registerGlobalReceiver(com.swordmasters.mundo.Coliseu.Abrir.ID, (o, x) -> x.client().execute(() -> ColiseuScreen.abrir(o)));
		ClientPlayNetworking.registerGlobalReceiver(com.swordmasters.mundo.Duelo.Abrir.ID, (o, x) -> x.client().execute(() -> DueloScreen.abrir(o)));
		ClientPlayNetworking.registerGlobalReceiver(com.swordmasters.mundo.Fortaleza.Abrir.ID, (o, x) -> x.client().execute(() -> FortalezaScreen.abrir(o.dados())));
		ClientPlayNetworking.registerGlobalReceiver(com.swordmasters.mundo.Historia.Abrir.ID, (o, x) -> x.client().execute(() -> HistoriaScreen.abrir(o.iris())));
		ClientPlayNetworking.registerGlobalReceiver(com.swordmasters.mundo.Eventos.Sol.ID, (o, x) -> x.client().execute(() -> Estado.eclipse = o.encoberto()));
		net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents.AFTER_ENTITIES.register(SolNegro::desenhar);
		ClientPlayNetworking.registerGlobalReceiver(com.swordmasters.Rolamento.Rolou.ID, (o, x) -> x.client().execute(() -> RolamentoCliente.rolou(o)));
		ClientPlayNetworking.registerGlobalReceiver(com.swordmasters.Movimento.Moveu.ID, (o, x) -> x.client().execute(() -> MovimentoCliente.moveu(o)));
		ClientPlayNetworking.registerGlobalReceiver(Rede.PassivasPayload.ID, (o, x) -> x.client().execute(() -> PassivasCliente.chegou(o.l())));
		ClientPlayNetworking.registerGlobalReceiver(com.swordmasters.Guarda.Sinal.ID, (o, x) -> x.client().execute(() -> GuardaCliente.sinal(o)));
		ClientPlayNetworking.registerGlobalReceiver(com.swordmasters.Rolamento.Folego.ID, (o, x) -> x.client().execute(() -> RolamentoCliente.folego(o)));
		ClientPlayNetworking.registerGlobalReceiver(com.swordmasters.Numeros.Numero.ID, (o, x) -> x.client().execute(() -> NumerosCliente.novo(o)));
		net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.END_CLIENT_TICK.register(mc -> {
			if (mc.isPaused()) return;
			RolamentoCliente.passo(mc);
			MovimentoCliente.passo(mc);
			GuardaCliente.passo(mc);
			NumerosCliente.passo();
		});
		net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents.AFTER_ENTITIES.register(NumerosCliente::desenhar);
		HudRenderCallback.EVENT.register((c, t) -> Hud.desenhar(c));
		ClientPlayNetworking.registerGlobalReceiver(Rede.FichaPayload.ID, (a, x) -> x.client().execute(() -> Estado.ficha(Ficha.ler(a.dados()))));
		ClientPlayNetworking.registerGlobalReceiver(Rede.BarraPayload.ID, (a, x) -> x.client().execute(() -> Estado.barra(a)));
		ClientPlayConnectionEvents.DISCONNECT.register((rede, mc) -> mc.execute(() -> {
			Estado.limpar();
			RolamentoCliente.limpar();
			MovimentoCliente.limpar();
			PassivasCliente.limpar();
			GuardaCliente.limpar();
			Rastro.limpar();
			Esgrima.limpar();
			Mira.limpar();
			NumerosCliente.limpar();
			Magico.limpar();
			OrbitaCliente.limpar();
			OrbeCliente.limpar();
			Auras.limpar();
			Fisica.limpar();
			Luvas.limpar();
			GolpesCliente.limpar();
			GuiaCliente.esquecer();
		}));
	}

	/** Sem classe ainda, o painel abre direto na escolha dela. */
	public static void abrirPainel(net.minecraft.client.MinecraftClient mc) {
		if (Estado.ficha.classe.isEmpty()) {
			PainelScreen.irPara(PainelScreen.Aba.CLASSE, null);
			PainelScreen.verClasse(0, "");
		}
		mc.setScreen(new PainelScreen());
	}

	public static void missoes(net.minecraft.client.MinecraftClient mc) {
		if (net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded("jei") && com.swordmasters.cliente.jei.Jei.abrir()) return;
		PainelScreen.irPara(PainelScreen.Aba.MISSOES, null);
		mc.setScreen(new PainelScreen());
	}

	/** Botão ao lado do criativo que leva direto para a janela do mod. */
	private static void botaoDoCriativo() {
		net.fabricmc.fabric.api.client.screen.v1.ScreenEvents.AFTER_INIT.register((mc, tela, w, h) -> {
			if (!(tela instanceof net.minecraft.client.gui.screen.ingame.CreativeInventoryScreen)) return;
			var b = new BotaoMod(w / 2 - 97 - 24, h / 2 - 68 + 4, () -> {
				var g = net.minecraft.registry.Registries.ITEM_GROUP.get(com.swordmasters.SwordMasters.JANELA);
				if (g != null) ((net.fabricmc.fabric.api.client.itemgroup.v1.FabricCreativeInventoryScreen) tela).setSelectedItemGroup(g);
			});
			net.fabricmc.fabric.api.client.screen.v1.Screens.getButtons(tela).add(b);
		});
	}

	static void pedir(String acao, String texto) {
		if (ClientPlayNetworking.canSend(Rede.TextoPayload.ID)) ClientPlayNetworking.send(new Rede.TextoPayload(acao, texto));
	}

	static void pedir(String acao, int alvo, int n) {
		if (ClientPlayNetworking.canSend(Rede.AcaoPayload.ID)) ClientPlayNetworking.send(new Rede.AcaoPayload(acao, alvo, n));
	}
}
