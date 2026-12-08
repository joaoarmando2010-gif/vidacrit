package br.smp.vidacritica;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/** Configuração salva em config/vidacritica.json. */
public final class Config {

    public boolean ligado = true;
    /** Cor das bordas da tela, em RRGGBB. */
    public String corBorda = "FF0000";
    /** Cor da mira, em RRGGBB. */
    public String corMira = "FF0000";
    /** Em quantos corações o efeito começa (3 = 6 de vida). */
    public double coracoes = 3.0;
    /** Força das bordas, de 0.1 a 1.0. */
    public double forca = 0.85;
    /** Pulsar junto com a vida. */
    public boolean pulso = true;

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static Config atual = new Config();

    public static final Map<String, String> NOMES = new LinkedHashMap<>();

    static {
        NOMES.put("vermelho", "FF0000");
        NOMES.put("azul", "1E90FF");
        NOMES.put("verde", "00E050");
        NOMES.put("amarelo", "FFE000");
        NOMES.put("laranja", "FF8000");
        NOMES.put("roxo", "A020F0");
        NOMES.put("rosa", "FF69B4");
        NOMES.put("ciano", "00E5FF");
        NOMES.put("branco", "FFFFFF");
        NOMES.put("preto", "000000");
    }

    public static Config get() {
        return atual;
    }

    private static Path arquivo() {
        return FabricLoader.getInstance().getConfigDir().resolve("vidacritica.json");
    }

    public static void carregar() {
        try {
            Path p = arquivo();
            if (Files.exists(p)) {
                Config c = GSON.fromJson(Files.readString(p), Config.class);
                if (c != null) atual = c;
            } else {
                salvar();
            }
        } catch (IOException | RuntimeException e) {
            atual = new Config();
        }
    }

    public static void salvar() {
        try {
            Files.writeString(arquivo(), GSON.toJson(atual));
        } catch (IOException ignored) {
        }
    }

    /** Aceita nomes (vermelho, azul...) ou hexadecimal (FF0000 ou #FF0000). Devolve null se inválido. */
    public static String lerCor(String s) {
        if (s == null) return null;
        String t = s.trim().toLowerCase(Locale.ROOT);
        if (NOMES.containsKey(t)) return NOMES.get(t);
        if (t.startsWith("#")) t = t.substring(1);
        if (t.matches("[0-9a-f]{6}")) return t.toUpperCase(Locale.ROOT);
        return null;
    }

    public static int rgb(String hex) {
        try {
            return Integer.parseInt(hex, 16) & 0xFFFFFF;
        } catch (NumberFormatException e) {
            return 0xFF0000;
        }
    }
}
