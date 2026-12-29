package com.swordmasters.teste;

import com.swordmasters.EspadaItem;
import com.swordmasters.SwordMasters;
import com.swordmasters.lendario.TrindadeItem;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.registry.Registries;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;

import java.io.DataInputStream;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

/** Toda arma do mod tem modelo, cores e ícone, e nenhum modelo sai do tamanho da mão. */
public class TesteArmas implements FabricGameTest {
	private static boolean tem(String caminho) {
		return SwordMasters.class.getResource("/assets/swordmasters/" + caminho) != null;
	}

	/** 6.6: nenhuma cor da paleta estoura e vira preto. */
	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
	public void cores(TestContext c) {
		for (String n : new String[]{"luz_5", "gelo_5", "supremo_5", "fogo_1", "f_vento_sangue"}) try (var d = SwordMasters.class.getResourceAsStream("/assets/swordmasters/textures/arma/" + n + ".png")) {
			var i = javax.imageio.ImageIO.read(d);
			int claro = 0;
			for (int x = 0; x < i.getWidth(); x++) for (int y = 0; y < i.getHeight(); y++) if ((i.getRGB(x, y) >> 24) != 0) {
				int r = i.getRGB(x, y) >> 16 & 255, g = i.getRGB(x, y) >> 8 & 255, b = i.getRGB(x, y) & 255;
				if (r > 235 && g > 235 && b > 235) claro++;
				c.assertTrue(!(Math.min(r, Math.min(g, b)) == 0 && Math.max(r, Math.max(g, b)) > 190), n + " tem cor estourada: " + r + " " + g + " " + b);
			}
			c.assertTrue(claro > 0, n + " perdeu o brilho do fio");
		} catch (java.io.IOException e) {
			throw new java.io.UncheckedIOException(e);
		}
		c.complete();
	}

	@GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
	public void modelos(TestContext c) {
		var modelos = new HashSet<String>();
		List<String> erros = new ArrayList<>();
		int armas = 0;
		for (var i : Registries.ITEM) {
			var id = Registries.ITEM.getId(i);
			if (!id.getNamespace().equals(SwordMasters.MOD_ID)) continue;
			String n = id.getPath(), m;
			if (i instanceof EspadaItem e) m = "espada/" + (n.matches("espada_[a-z]+_[1-5]_[a-z]+") ? "f_" + e.tipo.id() + "_" + (n.endsWith("trindade") ? "fogo" : e.par.id()) : e.tipo.id() + "_" + (e.nivel + 1));
			else if (n.matches("(arco|escudo|cajado|adaga|martelo)_(?!guerra)[a-z]+(_2)?|(martelo_guerra|kunai_sombria|maca_sagrada|ceifa_rubra|vendaval)(_[234])?|livro_magia_[1-4]|(machado|picareta|pa|enxada)_[a-z]+")) m = "arma/" + n;
			else continue;
			armas++;
			modelos.add(m);
			if (!tem("malhas/" + m + ".bin") || !tem("textures/arma/" + m.substring(m.indexOf('/') + 1) + ".png") || !tem("textures/item/" + n + ".png")) erros.add(n);
		}
		for (String m : modelos) try (var d = new DataInputStream(new java.io.BufferedInputStream(SwordMasters.class.getResourceAsStream("/assets/swordmasters/malhas/" + m + ".bin")))) {
			int curto = d.readInt(), q = d.readInt();
			if (curto != -1 || q < 100 || q > 4400) erros.add(m + " faces " + q);
			float maior = 0;
			for (int f = 0; f < q; f++) {
				for (int k = 0; k < 20; k++) {
					float v = d.readShort() / 800f;
					if (k % 5 < 3) maior = Math.max(maior, Math.abs(v));
				}
				d.skipBytes(3);
			}
			if (maior > 24) erros.add(m + " tamanho " + maior);
		} catch (java.io.IOException | NullPointerException e) {
			erros.add(m + " " + e);
		}
		System.out.println("LIMITE armas: " + armas + " itens, " + modelos.size() + " modelos");
		c.assertTrue(erros.isEmpty(), "armas sem modelo: " + erros);
		c.assertTrue(modelos.size() >= 224 + 220, "modelos: " + modelos.size());
		c.complete();
	}
}
