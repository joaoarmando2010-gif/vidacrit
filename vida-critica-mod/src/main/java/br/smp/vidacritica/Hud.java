package br.smp.vidacritica;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;

/** Desenha as bordas coloridas e a mira colorida quando a vida está baixa. */
public final class Hud {

    private Hud() {
    }

    /** Até quando (ms) o modo de teste fica ligado. */
    public static long testeAte = 0;

    /** 0 = nada; 0.3 a 1 = força do efeito conforme a vida. */
    public static float intensidade() {
        Config c = Config.get();
        if (!c.ligado) return 0f;
        if (System.currentTimeMillis() < testeAte) return 1f;
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        if (p == null || p.isSpectator() || !p.isAlive()) return 0f;
        float limite = (float) (c.coracoes * 2.0);
        float vida = p.getHealth();
        if (vida > limite) return 0f;
        float minimo = Math.min(2f, limite - 0.1f);
        float t = (limite - vida) / Math.max(0.1f, limite - minimo);
        return Math.max(0.3f, Math.min(1f, 0.3f + 0.7f * t));
    }

    public static void bordas(GuiGraphics g, DeltaTracker delta) {
        float forca = intensidade();
        if (forca <= 0f) return;
        Config c = Config.get();
        int w = g.guiWidth();
        int h = g.guiHeight();
        int rgb = Config.rgb(c.corBorda);

        double pulso = 1.0;
        if (c.pulso) {
            double vel = 3.0 + 4.0 * forca;
            pulso = 0.78 + 0.22 * Math.sin(System.currentTimeMillis() / 1000.0 * vel);
        }
        int espessura = (int) (Math.min(w, h) * (0.14 + 0.08 * forca));
        double base = forca * c.forca * pulso;

        for (int k = 0; k < espessura; k += 2) {
            double f = 1.0 - (double) k / espessura;
            int a = (int) Math.max(0, Math.min(255, 255 * base * f * f));
            if (a <= 0) continue;
            int cor = (a << 24) | rgb;
            g.fill(0, k, w, k + 2, cor);
            g.fill(0, h - k - 2, w, h - k, cor);
            g.fill(k, 0, k + 2, h, cor);
            g.fill(w - k - 2, 0, w - k, h, cor);
        }
    }

    /** Mira colorida (substitui a mira normal só enquanto a vida está baixa). */
    public static void miraColorida(GuiGraphics g) {
        int cx = g.guiWidth() / 2;
        int cy = g.guiHeight() / 2;
        int cor = 0xFF000000 | Config.rgb(Config.get().corMira);
        int preto = 0xFF000000;
        // contorno preto para enxergar em qualquer fundo
        g.fill(cx - 6, cy - 1, cx + 7, cy + 2, preto);
        g.fill(cx - 1, cy - 6, cx + 2, cy + 7, preto);
        // mira colorida
        g.fill(cx - 5, cy, cx + 6, cy + 1, cor);
        g.fill(cx, cy - 5, cx + 1, cy + 6, cor);
    }
}
