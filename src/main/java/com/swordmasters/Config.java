package com.swordmasters;

import com.mojang.serialization.MapCodec;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.server.command.CommandManager;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.gen.feature.FeaturePlacementContext;
import net.minecraft.world.gen.placementmodifier.PlacementModifier;
import net.minecraft.world.gen.placementmodifier.PlacementModifierType;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/** config/swordmasters.properties: quanto o mod põe no mundo e quão forte. Tudo em 1 é o jogo como ele foi pensado. */
public final class Config {
	private record Opcao(double padrao, double max, String pt, String en) {}

	private static final Map<String, Opcao> OPCOES = new LinkedHashMap<>();
	private static final Map<String, Double> VALE = new LinkedHashMap<>();

	static {
		op("monstros", 1, 5, "Quantidade de monstros do mod (0 desliga). Vale depois de reiniciar", "Amount of monsters from the mod (0 turns off). Applies after a restart");
		op("monstros_vida", 1, 10, "Vida dos monstros comuns do mod", "Health of the mod's common monsters");
		op("monstros_dano", 1, 10, "Dano dos monstros comuns do mod", "Damage of the mod's common monsters");
		op("chefes_vida", 1, 10, "Vida dos chefes do mod", "Health of the mod's bosses");
		op("chefes_dano", 1, 10, "Dano dos chefes do mod", "Damage of the mod's bosses");
		op("minerios", 1, 5, "Quantidade de minerios do mod em terreno novo (0 desliga)", "Amount of ores from the mod in new terrain (0 turns off)");
		op("baus", 1, 5, "Chance de itens do mod nos baus (0 desliga)", "Chance of items from the mod in chests (0 turns off)");
		op("artefatos", 1, 10, "Chance de um monstro soltar artefato", "Chance of a monster dropping an artifact");
		op("xp", 1, 10, "Experiencia do SwordMasters ganha", "SwordMasters experience earned");
		op("elites", 1, 10, "Chance de um monstro nascer elite (0 desliga)", "Chance of a monster spawning as an elite (0 turns off)");
		op("fendas", 1, 10, "Frequencia das Fendas (0 desliga)", "How often Rifts open (0 turns off)");
		op("eventos", 1, 10, "Frequencia da Chuva de Meteoros, do Eclipse e da Caravana (0 desliga)", "How often the Meteor Shower, the Eclipse and the Caravan come (0 turns off)");
		for (String k : OPCOES.keySet()) VALE.put(k, OPCOES.get(k).padrao);
	}

	private Config() {}

	private static void op(String nome, double padrao, double max, String pt, String en) {
		OPCOES.put(nome, new Opcao(padrao, max, pt, en));
	}

	public static float de(String nome) {
		return VALE.get(nome).floatValue();
	}

	/** Só para os testes; não grava no arquivo. */
	public static void trocar(String nome, double v) {
		VALE.put(nome, v);
	}

	public static void ler() {
		ler(FabricLoader.getInstance().getConfigDir().resolve("swordmasters.properties"));
	}

	/** Lê o que houver e grava de novo com as opções que faltam. Devolve os nomes que estavam errados. */
	public static List<String> ler(Path arquivo) {
		List<String> ruins = new java.util.ArrayList<>();
		var p = new java.util.Properties();
		boolean leu = true;
		if (Files.exists(arquivo)) try (var r = Files.newBufferedReader(arquivo)) {
			p.load(r);
		} catch (IOException | IllegalArgumentException e) {
			leu = false; // não apaga um arquivo que não deu para entender
			ruins.add(arquivo.getFileName().toString());
		}
		StringBuilder t = new StringBuilder("# SwordMasters\n# 1 = normal, 2 = dobro, 0.5 = metade. /swordmasters recarregar\n# 1 = normal, 2 = double, 0.5 = half. /swordmasters reload\n");
		OPCOES.forEach((k, o) -> {
			double v = o.padrao;
			String s = p.getProperty(k);
			if (s != null) try {
				v = Double.parseDouble(s.trim().replace(',', '.'));
				if (!(v >= 0)) throw new NumberFormatException(s);
				v = Math.min(o.max, v);
			} catch (NumberFormatException e) {
				ruins.add(k);
				v = o.padrao;
			}
			VALE.put(k, v);
			t.append("\n# ").append(o.pt).append("\n# ").append(o.en).append('\n').append(k).append('=').append(v == Math.rint(v) ? String.valueOf((long) v) : String.format(Locale.ROOT, "%s", v)).append('\n');
		});
		if (leu && ruins.isEmpty()) try {
			Files.createDirectories(arquivo.getParent());
			if (!Files.exists(arquivo) || !Files.readString(arquivo).equals(t.toString())) Files.writeString(arquivo, t);
		} catch (IOException e) {
			ruins.add(arquivo.getFileName().toString());
		}
		if (!ruins.isEmpty()) org.slf4j.LoggerFactory.getLogger("SwordMasters").warn("config/swordmasters.properties: valores ignorados: {}", ruins);
		return ruins;
	}

	public static void registrar() {
		Registry.register(Registries.PLACEMENT_MODIFIER_TYPE, SwordMasters.id("quantidade"), Quantidade.TIPO);
		CommandRegistrationCallback.EVENT.register((d, r, a) -> {
			var raiz = CommandManager.literal("swordmasters").requires(s -> s.hasPermissionLevel(2));
			for (String n : new String[]{"recarregar", "reload"}) raiz.then(CommandManager.literal(n).executes(c -> {
				List<String> ruins = new java.util.ArrayList<>();
				ruins.addAll(ler(FabricLoader.getInstance().getConfigDir().resolve("swordmasters.properties")));
				c.getSource().sendFeedback(() -> ruins.isEmpty() ? Text.translatable("swordmasters.config.leu") : Text.translatable("swordmasters.config.ruim", String.join(", ", ruins)), true);
				return ruins.isEmpty() ? 1 : 0;
			}));
			raiz.then(CommandManager.literal("fenda").executes(c -> {
				var p = c.getSource().getPlayerOrThrow();
				Elemento[] l = {Elemento.FOGO, Elemento.GELO, Elemento.VENENO, Elemento.SOMBRA, Elemento.LUZ, Elemento.SANGUE};
				return com.swordmasters.mundo.Fenda.abrir(p.getServerWorld(), p, l[p.getRandom().nextInt(l.length)]) ? 1 : 0;
			}));
			for (com.swordmasters.mundo.Eventos.Tipo t : com.swordmasters.mundo.Eventos.Tipo.values()) raiz.then(CommandManager.literal(t.id()).executes(c -> {
				var p = c.getSource().getPlayerOrThrow();
				return com.swordmasters.mundo.Eventos.comecar(p.getServer().getOverworld(), t, p) ? 1 : 0;
			}));
			d.register(raiz);
		});
	}

	/** Repete ou pula cada veio conforme a opção de minérios. */
	public static final class Quantidade extends PlacementModifier {
		private static final Quantidade UNICA = new Quantidade();
		public static final PlacementModifierType<Quantidade> TIPO = () -> MapCodec.unit(UNICA);

		@Override
		public Stream<BlockPos> getPositions(FeaturePlacementContext c, Random r, BlockPos q) {
			float n = de("minerios");
			if (n == 1) return Stream.of(q);
			int k = (int) n;
			if (r.nextFloat() < n - k) k++;
			return IntStream.range(0, k).mapToObj(i -> q);
		}

		@Override
		public PlacementModifierType<?> getType() {
			return TIPO;
		}
	}
}
