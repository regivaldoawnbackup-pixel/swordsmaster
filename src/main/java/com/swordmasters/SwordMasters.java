package com.swordmasters;

import com.swordmasters.equipamento.Bonus;
import com.swordmasters.equipamento.Equipamentos;
import com.swordmasters.equipamento.Mineracao;
import com.swordmasters.fusao.BancadaFusaoBlock;
import com.swordmasters.fusao.Fusao;
import com.swordmasters.monstro.Monstros;
import com.swordmasters.classe.Arsenal;
import com.swordmasters.classe.Classes;
import com.swordmasters.classe.Companheiros;
import com.swordmasters.classe.Estados;
import com.swordmasters.classe.Magia;
import com.swordmasters.classe.Monarcas;
import com.swordmasters.classe.Passivas;
import com.swordmasters.lendario.Trindade;
import com.swordmasters.mundo.LuaDeSangue;
import com.swordmasters.mundo.Lugares;
import com.swordmasters.vila.Clas;
import com.swordmasters.vila.Loja;
import com.swordmasters.mundo.Masmorra;
import com.swordmasters.nivel.ConsumivelItem;
import com.swordmasters.nivel.Missoes;
import com.swordmasters.nivel.Niveis;
import com.swordmasters.rede.Rede;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.MapColor;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.boss.WitherEntity;
import net.minecraft.entity.boss.dragon.EnderDragonEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemConvertible;
import net.minecraft.item.ItemStack;
import net.minecraft.recipe.Ingredient;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
import net.minecraft.util.Rarity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.intprovider.UniformIntProvider;
import net.minecraft.world.gen.GenerationStep;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

public class SwordMasters implements ModInitializer {
	public static final String MOD_ID = "swordmasters";
	/** O cliente troca por algo que abre o painel na aba pedida. */
	public static java.util.function.Consumer<String> abrirPainel = aba -> {};
	public static final List<EspadaItem> ESPADAS = new ArrayList<>();
	private static final List<EspadaItem> PRINCIPAIS = new ArrayList<>();
	private static final List<ItemConvertible> MATERIAIS = new ArrayList<>();
	/** Elemento -> nível mínimo da picareta, que também define a experiência. */
	private static final Map<String, Integer> MINERIOS = new java.util.LinkedHashMap<>();
	private static final List<ItemConvertible> RARIDADES = new ArrayList<>();
	private static final List<String> SEM_ARDOSIA = List.of("astral", "vazio", "caos");

	static {
		String[] tipos = {"terra", "vento", "agua", "veneno", "gelo", "fogo", "raio", "sangue", "luz", "sombra", "astral", "vazio", "caos"};
		int[] niveis = {0, 1, 1, 2, 2, 2, 2, 2, 3, 3, 3, 3, 3};
		for (int i = 0; i < tipos.length; i++) MINERIOS.put(tipos[i], niveis[i]);
	}

	@Override
	public void onInitialize() {
		Config.ler();
		Config.registrar();
		Po.registrar();
		if (net.minecraft.entity.attribute.EntityAttributes.GENERIC_MAX_HEALTH.value() instanceof com.swordmasters.mixin.LimiteAccessor vida) vida.swordmasters$maximo(1e9);
		// o jogo corta a armadura em 30 e a resistência em 20
		for (var a : List.of(net.minecraft.entity.attribute.EntityAttributes.GENERIC_ARMOR, net.minecraft.entity.attribute.EntityAttributes.GENERIC_ARMOR_TOUGHNESS))
			if (a.value() instanceof com.swordmasters.mixin.LimiteAccessor x) x.swordmasters$maximo(1024);
		Sons.registrar();
		com.swordmasters.classe.Porte.registrar();
		blocos();
		raridades();
		oficina();
		com.swordmasters.mochila.Mochilas.registrar();
		for (String nome : Dados.linhas("materiais.txt")) MATERIAIS.add(Registry.register(Registries.ITEM, id(nome), new Item(new Item.Settings())));
		for (String nome : List.of("elixir_vida", "elixir_mana", "pergaminho_xp", "coracao_vida", "cristal_mana"))
			MATERIAIS.add(Registry.register(Registries.ITEM, id(nome), new ConsumivelItem(nome)));
		Missoes.carregar(Dados.linhas("missoes.txt"));
		espadas();
		Classes.carregar();
		com.swordmasters.classe.Talentos.carregar();
		Bonus.carregar();
		Magia.registrar();
		Arsenal.registrar();
		com.swordmasters.classe.FlechaElemental.registrar();
		com.swordmasters.classe.ReliquiaItem.registrar();
		Trindade.registrar();
		com.swordmasters.classe.Prova.registrar();
		com.swordmasters.classe.Vocacao.registrar();
		com.swordmasters.lendario.TridenteLancado.registrar();
		LuaDeSangue.registrar();
		Loja.registrar();
		MATERIAIS.add(LuaDeSangue.orbe);
		MATERIAIS.add(Loja.sino);
		com.swordmasters.vila.Ataque.registrar();
		MATERIAIS.add(com.swordmasters.vila.Ataque.berrante);
		com.swordmasters.raridade.Raridade.registrar();
		com.swordmasters.raridade.MesaScreenHandler.registrar();
		com.swordmasters.oficina.AparenciaScreenHandler.registrar();
		MATERIAIS.addAll(com.swordmasters.raridade.Raridade.ITENS);
		com.swordmasters.mundo.Reino.registrar();
		com.swordmasters.mundo.Construcao.registrar();
		com.swordmasters.mundo.Minerios.registrar();
		MATERIAIS.addAll(com.swordmasters.mundo.Minerios.ITENS);
		MATERIAIS.addAll(com.swordmasters.mundo.Reino.ITENS);
		Lugares.registrar();
		Masmorra.registrar();
		MATERIAIS.add(Masmorra.chave);
		com.swordmasters.mundo.Tesouro.registrar();
		MATERIAIS.addAll(com.swordmasters.mundo.Tesouro.ITENS);
		com.swordmasters.mundo.ItemMundo.registrar();
		MATERIAIS.addAll(com.swordmasters.mundo.ItemMundo.MATERIAIS);
		MATERIAIS.addAll(com.swordmasters.mundo.ItemMundo.COMIDAS);
		com.swordmasters.mundo.PratoItem.registrar();
		MATERIAIS.addAll(com.swordmasters.mundo.PratoItem.TODOS);
		com.swordmasters.mundo.Eventos.registrar(MATERIAIS);
		Rolamento.registrar();
		Movimento.registrar();
		Guarda.registrar();
		com.swordmasters.monstro.Campeao.registrar();
		com.swordmasters.mundo.Coliseu.registrar();
		Numeros.registrar();
		com.swordmasters.mundo.Duelo.registrar();
		MATERIAIS.add(com.swordmasters.mundo.Duelo.luva);
		com.swordmasters.mundo.Pacto.registrar();
		MATERIAIS.add(com.swordmasters.mundo.Pacto.item);
		com.swordmasters.mundo.Historia.registrar();
		MATERIAIS.add(com.swordmasters.mundo.Historia.diario);
		com.swordmasters.mundo.Despertar.registrar();
		MATERIAIS.add(com.swordmasters.mundo.Despertar.berrante);
		com.swordmasters.mundo.RedeasItem.registrar();
		MATERIAIS.addAll(com.swordmasters.mundo.RedeasItem.TODAS);
		for (String nome : List.of("laco_almas", "apito_almas", "ovo_dragonita")) MATERIAIS.add(Registry.register(Registries.ITEM, id(nome), new com.swordmasters.classe.AliadoItem(nome)));
		Equipamentos.registrar();
		Monstros.registrar();
		com.swordmasters.mundo.TrofeuBlock.registrar();
		Mineracao.registrar();
		Fusao.registrar();
		com.swordmasters.mundo.Baus.registrar();
		Niveis.registrar();
		Efeitos.nivel();
		Atordoar.registrar(); // antes dos outros: quem está tonto não faz nada
		Rede.registrar();
		com.swordmasters.vila.Pedidos.registrar();
		abas();
		geracao();
		com.swordmasters.mundo.Minerios.geracao();
		eventos();
	}

	private static void blocos() {
		Block bancada = new BancadaFusaoBlock(AbstractBlock.Settings.create().mapColor(MapColor.PURPLE).strength(2.5f, 1200)
				.requiresTool().sounds(BlockSoundGroup.STONE).luminance(s -> 8));
		bloco("bancada_fusao", bancada);
		var mesa = new com.swordmasters.vila.OficioBlock("mesa_arcana", AbstractBlock.Settings.create().mapColor(MapColor.PURPLE).strength(2.5f).sounds(BlockSoundGroup.WOOD).burnable());
		var lapidadora = new com.swordmasters.vila.OficioBlock("lapidadora", AbstractBlock.Settings.create().mapColor(MapColor.STONE_GRAY).strength(2.5f, 6).requiresTool().sounds(BlockSoundGroup.STONE));
		var quadro = new com.swordmasters.vila.OficioBlock("quadro_caca", AbstractBlock.Settings.create().mapColor(MapColor.OAK_TAN).strength(2.5f).sounds(BlockSoundGroup.WOOD).burnable());
		bloco("mesa_arcana", mesa);
		bloco("lapidadora", lapidadora);
		bloco("quadro_caca", quadro);
		com.swordmasters.vila.Oficios.registrar(bancada, mesa, lapidadora, quadro);
		bloco("barril_xp", new com.swordmasters.nivel.BarrilXpBlock(AbstractBlock.Settings.create().mapColor(MapColor.OAK_TAN).strength(1, 1200).sounds(BlockSoundGroup.WOOD).luminance(s -> 10)));
		for (int n = 4; n < 6; n++) Registry.register(Registries.ITEM, id("runa_saque_" + n), new com.swordmasters.equipamento.RunaSaqueItem(n));
		MINERIOS.forEach((tipo, nivel) -> {
			boolean longe = SEM_ARDOSIA.contains(tipo);
			var xp = UniformIntProvider.create(nivel, nivel * 2 + 1);
			AbstractBlock.Settings s = AbstractBlock.Settings.create().mapColor(MapColor.STONE_GRAY).strength(3, 1200).requiresTool();
			if (longe) s.luminance(x -> 6);
			bloco("minerio_" + tipo, new com.swordmasters.mundo.Minerios.Veio(tipo, xp, s));
			if (!longe) bloco("minerio_" + tipo + "_profundo", new com.swordmasters.mundo.Minerios.Veio(tipo, xp, AbstractBlock.Settings.create()
					.mapColor(MapColor.DEEPSLATE_GRAY).strength(4.5f, 1200).requiresTool().sounds(BlockSoundGroup.DEEPSLATE)));
		});
	}

	/** Os seis minérios das raridades e as duas bancadas. */
	private static void raridades() {
		String[] m = com.swordmasters.raridade.Raridade.METAIS;
		for (int i = 0; i < com.swordmasters.raridade.Raridade.MINERIOS; i++) {
			int brilho = i < 3 ? 0 : i + 2;
			AbstractBlock.Settings s = AbstractBlock.Settings.create().mapColor(i < 3 ? MapColor.STONE_GRAY : i == 3 ? MapColor.DARK_RED : MapColor.PALE_YELLOW).strength(3 + i * 0.5f, 1200).requiresTool().luminance(x -> brilho);
			if (i == 3) s.sounds(BlockSoundGroup.NETHER_ORE);
			RARIDADES.add(bloco("minerio_" + m[i], new Block(s)));
			if (i < 3) RARIDADES.add(bloco("minerio_" + m[i] + "_profundo", new Block(AbstractBlock.Settings.create().mapColor(MapColor.DEEPSLATE_GRAY).strength(4.5f + i * 0.5f, 1200).requiresTool().sounds(BlockSoundGroup.DEEPSLATE))));
		}
		RARIDADES.add(bloco("bancada_criacao", new com.swordmasters.raridade.MesaBlock(false, AbstractBlock.Settings.create().mapColor(MapColor.OAK_TAN).strength(2.5f, 1200).requiresTool().sounds(BlockSoundGroup.STONE).nonOpaque().luminance(x -> 8))));
		RARIDADES.add(bloco("bancada_infusao", new com.swordmasters.raridade.MesaBlock(true, AbstractBlock.Settings.create().mapColor(MapColor.PURPLE).strength(2.5f, 1200).requiresTool().sounds(BlockSoundGroup.STONE).nonOpaque().luminance(x -> 10))));
	}

	/** Desmonte e aparência, da 3.3. */
	private static void oficina() {
		RARIDADES.add(bloco("bancada_desmonte", new com.swordmasters.oficina.OficinaBlock(false, AbstractBlock.Settings.create().mapColor(MapColor.OAK_TAN).strength(2.5f, 1200).requiresTool().sounds(BlockSoundGroup.STONE).luminance(s -> 6).nonOpaque())));
		RARIDADES.add(bloco("espelho_aparencias", new com.swordmasters.oficina.OficinaBlock(true, AbstractBlock.Settings.create().mapColor(MapColor.PURPLE).strength(2f, 6).sounds(BlockSoundGroup.GLASS).luminance(s -> 8).nonOpaque())));
		Block coracao = new com.swordmasters.mundo.CoracaoBlock(AbstractBlock.Settings.create().mapColor(MapColor.DIAMOND_BLUE).strength(6, 3_600_000).requiresTool().sounds(BlockSoundGroup.AMETHYST_BLOCK).luminance(s -> 13).nonOpaque().pistonBehavior(net.minecraft.block.piston.PistonBehavior.BLOCK));
		RARIDADES.add(bloco("coracao_fortaleza", coracao));
		com.swordmasters.mundo.Fortaleza.registrar(coracao);
	}

	private static Item bloco(String nome, Block b) {
		Registry.register(Registries.BLOCK, id(nome), b);
		Item i = Registry.register(Registries.ITEM, id(nome), new BlockItem(b, new Item.Settings()));
		MATERIAIS.add(i);
		return i;
	}

	private static void espadas() {
		for (String linha : Dados.linhas("espadas.txt")) {
			// id dano durabilidade encantamento reparo raridade brilho principal
			String[] c = linha.split(" ");
			String[] n = c[0].split("_");
			Elemento tipo = Elemento.de(n[1]);
			int nivel = n.length > 2 ? Integer.parseInt(n[2]) - 1 : 0;
			Elemento par = n.length > 3 ? Elemento.de(n[3]) : tipo.parceiro();
			String reparo = c[4];
			var material = new EspadaItem.Material(Integer.parseInt(c[2]), Integer.parseInt(c[1]), Integer.parseInt(c[3]),
					() -> reparo.equals("-") ? Ingredient.EMPTY : Ingredient.ofItems(Registries.ITEM.get(id(reparo))), 9);
			EspadaItem e = Registry.register(Registries.ITEM, id(c[0]), new EspadaItem(tipo, nivel, par, material,
					Rarity.valueOf(c[5].toUpperCase(Locale.ROOT))));
			ESPADAS.add(e);
			if (c[7].equals("1")) PRINCIPAIS.add(e);
		}
	}

	/** A janela do mod no criativo: tudo num lugar só, menos as fusões, que têm a própria aba. */
	public static final net.minecraft.registry.RegistryKey<net.minecraft.item.ItemGroup> JANELA = RegistryKey.of(RegistryKeys.ITEM_GROUP, id("swordmasters"));

	private static void abas() {
		List<ItemConvertible> tudo = new ArrayList<>(PRINCIPAIS);
		tudo.addAll(0, Trindade.ITENS);
		tudo.addAll(com.swordmasters.classe.ReliquiaItem.ITENS);
		tudo.addAll(Arsenal.ITENS);
		tudo.addAll(Magia.ITENS);
		tudo.addAll(Equipamentos.ARMADURAS);
		tudo.addAll(Equipamentos.FERRAMENTAS);
		tudo.addAll(Equipamentos.ARTEFATOS);
		tudo.addAll(MATERIAIS);
		tudo.addAll(Monstros.SELOS);
		tudo.addAll(Lugares.PEDESTAIS);
		tudo.addAll(Monstros.OVOS);
		aba("swordmasters", "espada_supremo", tudo);
		List<ItemConvertible> espadas = new ArrayList<>(Trindade.ITENS);
		espadas.addAll(PRINCIPAIS);
		aba("espadas", "espada_fogo", espadas);
		aba("fusoes", "espada_fogo_5_agua", ESPADAS.stream().filter(e -> !PRINCIPAIS.contains(e)).toList());
		aba("armaduras", "peitoral_dragao", Equipamentos.ARMADURAS);
		aba("ferramentas", "picareta_raio", Equipamentos.FERRAMENTAS);
		aba("artefatos", "art_pena_fenix", Equipamentos.ARTEFATOS);
		List<ItemConvertible> resto = new ArrayList<>(MATERIAIS);
		resto.addAll(Monstros.SELOS);
		resto.addAll(Lugares.PEDESTAIS);
		List<ItemConvertible> armas = new ArrayList<>(com.swordmasters.classe.ReliquiaItem.ITENS);
		armas.addAll(Arsenal.ITENS);
		aba("arsenal", "arco_fogo", armas);
		aba("classes", "cajado_fogo", Magia.ITENS);
		aba("materiais", "bancada_fusao", resto);
		aba("monstros", "ovo_escorpiao", Monstros.OVOS);
		// cada pedra ao lado das suas raridades
		List<ItemConvertible> pedras = new ArrayList<>(RARIDADES);
		pedras.addAll(com.swordmasters.raridade.Raridade.ITENS.stream().filter(i -> !Registries.ITEM.getId(i).getPath().startsWith("pedra_")).toList());
		for (String e : com.swordmasters.raridade.Raridade.PEDRAS) {
			pedras.add(com.swordmasters.raridade.Raridade.pedra(e, 1));
			for (int r = 1; r <= com.swordmasters.raridade.Raridade.TOPO; r++) pedras.add(com.swordmasters.raridade.Raridade.runa(e, r));
		}
		aba("pedras", "pedra_fogo_7", pedras);
		List<ItemConvertible> reino = new ArrayList<>(com.swordmasters.mundo.Reino.ITENS);
		reino.addAll(com.swordmasters.mundo.TrofeuBlock.TODOS);
		aba("reino", "ancora_fenda", reino);
		aba("construcao", "entalhado_aco", com.swordmasters.mundo.Construcao.ITENS);
		List<ItemConvertible> minas = new ArrayList<>(Registries.BLOCK.stream().filter(b -> Registries.BLOCK.getId(b).getNamespace().equals(MOD_ID) && Registries.BLOCK.getId(b).getPath().startsWith("minerio_")).toList());
		minas.addAll(com.swordmasters.mundo.Minerios.ITENS);
		aba("minerios", "cristal_fogo", minas);
	}

	private static void aba(String nome, String icone, List<? extends ItemConvertible> itens) {
		Registry.register(Registries.ITEM_GROUP, id(nome), FabricItemGroup.builder()
				.icon(() -> new ItemStack(Registries.ITEM.get(id(icone))))
				.displayName(Text.translatable("swordmasters.aba." + nome))
				.entries((contexto, lista) -> itens.forEach(lista::add)).build());
	}

	private static void geracao() {
		for (String tipo : MINERIOS.keySet()) {
			var onde = switch (tipo) {
				case "caos" -> BiomeSelectors.foundInTheNether();
				case "astral", "vazio" -> BiomeSelectors.foundInTheEnd();
				default -> BiomeSelectors.foundInOverworld();
			};
			BiomeModifications.addFeature(onde, GenerationStep.Feature.UNDERGROUND_ORES,
					RegistryKey.of(RegistryKeys.PLACED_FEATURE, id("veio_" + tipo)));
		}
		String[] m = com.swordmasters.raridade.Raridade.METAIS;
		for (int i = 0; i < com.swordmasters.raridade.Raridade.MINERIOS; i++) BiomeModifications.addFeature(i < 3 ? BiomeSelectors.foundInOverworld() : i == 3 ? BiomeSelectors.foundInTheNether() : BiomeSelectors.foundInTheEnd(), GenerationStep.Feature.UNDERGROUND_ORES,
				RegistryKey.of(RegistryKeys.PLACED_FEATURE, id("veio_" + m[i])));
	}

	private static void eventos() {
		ServerTickEvents.END_SERVER_TICK.register(servidor -> {
			Agenda.passar();
			com.swordmasters.lendario.TridenteLancado.passar();
			for (var p : servidor.getPlayerManager().getPlayerList()) {
				Combate.cuidar(p, Agenda.agora());
				Rolamento.cuidar(p);
				Guarda.cuidar(p);
				Foice.cuidar(p);
				Carga.cuidar(p);
				Passivas.cuidar(p, Agenda.agora());
				if (Agenda.agora() % 60 == 0) Lugares.cuidar(p);
				Arsenal.cuidar(p);
				Trindade.cuidar(p, Agenda.agora());
				if (Agenda.agora() % 20 == 0) {
					com.swordmasters.mochila.Mochilas.cuidar(p);
					com.swordmasters.equipamento.RunaSaqueItem.cuidar(p);
					com.swordmasters.classe.Vocacao.mostrar(p);
					com.swordmasters.classe.Caminhos.cuidar(p);
					Monarcas.cuidar(p);
					Companheiros.cuidar(p);
				}
				if (Agenda.agora() % 10 == 0) {
					Mineracao.cuidar(p);
					com.swordmasters.classe.Duplo.cuidar(p);
				}
				if (Agenda.agora() % 20 == 0 && p.isAlive()) Bonus.cuidar(p);
				if (Agenda.agora() % 50 == 0 && p.isAlive()) Missoes.conferir(p);
				if (Agenda.agora() % 20 == 7 && p.isAlive()) com.swordmasters.nivel.Passos.conferir(p);
			}
			Arsenal.passar(Agenda.agora());
			com.swordmasters.mundo.Dia.passar(servidor.getOverworld(), Agenda.agora());
			if (Agenda.agora() % 40 == 0) LuaDeSangue.passar(servidor, Agenda.agora());
			if (Agenda.agora() % 20 == 0) com.swordmasters.mundo.Eventos.passar(servidor);
			if (Agenda.agora() % 100 == 0) Loja.passar(servidor);
			if (Agenda.agora() % 20 == 3) com.swordmasters.mundo.Pacto.passar(servidor);
			if (Agenda.agora() % 10 == 0) Masmorra.passar();
			if (Agenda.agora() % 10 == 0) com.swordmasters.mundo.Duelo.passar();
			if (Agenda.agora() % 5 == 0) com.swordmasters.mundo.Coliseu.passar();
			if (Agenda.agora() % 10 == 0) com.swordmasters.mundo.Historia.passar(servidor);
			com.swordmasters.mundo.Fortaleza.passar(servidor);
			if (Agenda.agora() % 10 == 0) com.swordmasters.mundo.Despertar.passar();
			if (Agenda.agora() % 10 == 0) com.swordmasters.vila.Ataque.passar(servidor);
			if (Agenda.agora() % 40 == 0) servidor.getPlayerManager().getPlayerList().forEach(com.swordmasters.vila.Pedidos::cuidar);
			if (Agenda.agora() % 10 == 0) com.swordmasters.mundo.Fenda.passar(servidor);
			if (Agenda.agora() % 5 == 0) com.swordmasters.mundo.Reino.passar(servidor);
			Niveis.passar(servidor, Agenda.agora());
		});
		ServerLivingEntityEvents.ALLOW_DAMAGE.register((vitima, fonte, dano) -> com.swordmasters.classe.Prova.podeFerir(vitima, fonte));
		ServerLivingEntityEvents.ALLOW_DAMAGE.register(Combate::podeFerir);
		ServerLivingEntityEvents.ALLOW_DEATH.register((vitima, fonte, dano) -> !(vitima instanceof PlayerEntity p) || Passivas.podeMorrer(p, fonte) && Combate.podeMorrer(vitima, fonte) && Bonus.podeMorrer(p, fonte) && Masmorra.podeMorrer(p));
		ServerLivingEntityEvents.AFTER_DAMAGE.register((vitima, fonte, base, dano, bloqueado) -> {
			Combate.aoSerFerido(vitima, fonte);
			Passivas.aoSerFerido(vitima, fonte, base);
			if (vitima instanceof PlayerEntity p && dano >= 5 && fonte.getAttacker() instanceof com.swordmasters.monstro.Monstro c && c.especie.chefe()) com.swordmasters.monstro.Montaria.derrubar(p);
			Niveis.anotarGolpe(vitima, fonte);
		});
		ServerLivingEntityEvents.AFTER_DEATH.register((morto, fonte) -> {
			Combate.aoMorrer(morto, fonte);
			Niveis.anotarGolpe(morto, fonte);
			Niveis.aoMorrer(morto, fonte);
			com.swordmasters.classe.Prova.morreu(morto);
			com.swordmasters.mundo.Coliseu.morreu(morto);
			com.swordmasters.mundo.Historia.matou(morto, fonte);
			com.swordmasters.mundo.Pacto.morreu(morto, fonte);
			saqueDeChefe(morto, fonte);
			if (morto instanceof PlayerEntity) Mana.esquecer(morto.getUuid());
		});
		ServerPlayConnectionEvents.DISCONNECT.register((rede, servidor) -> {
			UUID quem = rede.player.getUuid();
			com.swordmasters.lendario.TridenteLancado.recolher(rede.player);
			com.swordmasters.mundo.Duelo.esquecer(rede.player);
			com.swordmasters.mundo.Pacto.esquecer(quem);
			com.swordmasters.mundo.Coliseu.esquecer(rede.player);
			com.swordmasters.mundo.Historia.esquecer(rede.player);
			com.swordmasters.mundo.Despertar.esquecer(rede.player);
			com.swordmasters.mundo.Fortaleza.esquecer(quem);
			Masmorra.esquecer(rede.player);
			Lugares.esquecer(quem);
			Trindade.esquecer(quem);
			Companheiros.esquecer(quem);
			Arsenal.esquecer(quem);
			Combate.esquecer(quem);
			Rolamento.esquecer(quem);
			Movimento.esquecer(quem);
			Guarda.esquecer(quem);
			Carga.esquecer(quem);
			Mana.esquecer(quem);
			Niveis.esquecer(quem);
			Bonus.esquecer(quem);
			Estados.esquecer(quem);
			com.swordmasters.classe.Prova.esquecer(quem);
			com.swordmasters.classe.Combos.esquecer(quem);
			com.swordmasters.classe.Vocacao.esquecer(quem);
			Passivas.esquecer(quem);
			com.swordmasters.classe.Duplo.esquecer(quem);
			Magia.esquecer(quem);
			Monarcas.esquecer(quem);
			Rede.esquecer(quem);
			com.swordmasters.mundo.Reino.esquecer(quem);
		});
		ServerLifecycleEvents.SERVER_STOPPED.register(servidor -> {
			Agenda.limpar();
			Combate.limpar();
			Rolamento.limpar();
			Movimento.limpar();
			Guarda.limpar();
			Carga.limpar();
			com.swordmasters.mundo.Coliseu.limpar();
			Niveis.limpar();
			Estados.limpar();
			Monarcas.limpar();
			Companheiros.limpar();
			com.swordmasters.classe.Prova.limpar();
			com.swordmasters.classe.Vocacao.limpar();
			Arsenal.limpar();
			com.swordmasters.classe.Talentos.limpar();
			Lugares.limpar();
			Trindade.limpar();
			com.swordmasters.lendario.TridenteLancado.limpar();
			LuaDeSangue.limpar();
			com.swordmasters.mundo.Eventos.limpar();
			Loja.limpar();
			Clas.limpar();
			Masmorra.limpar();
			com.swordmasters.mundo.Duelo.limpar();
			com.swordmasters.mundo.Pacto.limpar();
			com.swordmasters.mundo.Historia.limpar();
			com.swordmasters.mundo.Despertar.limpar();
			com.swordmasters.mundo.Fortaleza.limpar();
			com.swordmasters.vila.Ataque.limpar();
			com.swordmasters.mundo.Fenda.limpar();
			com.swordmasters.mundo.Reino.limpar();
		});
		ServerLifecycleEvents.SERVER_STARTED.register(Efeitos::ler);
		ServerPlayConnectionEvents.JOIN.register((rede, envio, servidor) -> {
			Rede.esquecer(rede.player.getUuid());
			Niveis.aplicarCorpo(rede.player);
			Masmorra.aoEntrar(rede.player);
			com.swordmasters.mundo.Duelo.aoEntrar(rede.player);
			if (com.swordmasters.equipamento.ArtefatosInventory.de(rede.player).devolver(rede.player) > 0) rede.player.sendMessage(Text.translatable("swordmasters.aviso.art.sobra").formatted(net.minecraft.util.Formatting.GOLD), false);
			com.swordmasters.nivel.Livro.aoEntrar(rede.player);
			Rede.enviarFicha(rede.player, Niveis.de(rede.player));
		});
		// o que não caiu na morte (keepInventory ou volta do End) segue com o jogador
		ServerPlayerEvents.COPY_FROM.register((velho, novo, vivo) -> {
			var a = com.swordmasters.equipamento.ArtefatosInventory.de(velho);
			for (int i = 0; i < a.size(); i++) com.swordmasters.equipamento.ArtefatosInventory.de(novo).setStack(i, a.getStack(i));
		});
		ServerPlayerEvents.AFTER_RESPAWN.register((velho, novo, vivo) -> {
			com.swordmasters.classe.Vocacao.esquecer(novo.getUuid());
			Niveis.aplicarCorpo(novo);
			if (!vivo) novo.setHealth(novo.getMaxHealth());
			Niveis.salvar(novo);
		});
		net.fabricmc.fabric.api.event.player.UseItemCallback.EVENT.register((p, mundo, mao) -> {
			ItemStack s = p.getStackInHand(mao);
			if (!s.isOf(Registries.ITEM.get(id(Monarcas.COROA)))) return net.minecraft.util.TypedActionResult.pass(s);
			if (!mundo.isClient) Monarcas.tentar(p);
			return net.minecraft.util.TypedActionResult.success(s);
		});
		AttackEntityCallback.EVENT.register((p, mundo, mao, alvo, hit) -> {
			if (!mundo.isClient && !p.isSpectator() && alvo instanceof LivingEntity e && e.isAlive()) {
				Niveis.roubarVida(p);
				Bonus.aoAcertar(p, e);
				Passivas.acertar(p, e);
				com.swordmasters.classe.Runas.acertar(p, e);
				com.swordmasters.equipamento.Encantos.acertar(p, e);
				com.swordmasters.classe.Duplo.acertar(p, e);
			}
			return ActionResult.PASS;
		});
	}

	/** Dragão e Wither soltam de 12 a 26 materiais; o do dragão cai junto do jogador. */
	private static void saqueDeChefe(LivingEntity morto, DamageSource fonte) {
		boolean dragao = morto instanceof EnderDragonEntity;
		if (!dragao && !(morto instanceof WitherEntity) || !(morto.getWorld() instanceof ServerWorld m)) return;
		Vec3d pos = morto.getPos();
		if (dragao) {
			PlayerEntity p = fonte.getAttacker() instanceof PlayerEntity a ? a : m.getClosestPlayer(morto, 256);
			if (p != null && p.getWorld() == m) pos = p.getPos();
		}
		Item item = Registries.ITEM.get(id(dragao ? "dragonita" : "fragmento_wither"));
		m.spawnEntity(new ItemEntity(m, pos.x, pos.y + 0.5, pos.z, new ItemStack(item, 12 + m.getRandom().nextInt(15))));
	}

	public static Identifier id(String caminho) {
		return Identifier.of(MOD_ID, caminho);
	}
}
