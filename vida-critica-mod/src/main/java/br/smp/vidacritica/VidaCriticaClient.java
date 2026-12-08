package br.smp.vidacritica;

import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import com.mojang.brigadier.context.CommandContext;

public class VidaCriticaClient implements ClientModInitializer {

    public static final String MOD_ID = "vidacritica";

    @Override
    public void onInitializeClient() {
        Config.carregar();

        // bordas da tela (desenhadas antes do chat, por cima do resto do HUD)
        HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT,
                Identifier.fromNamespaceAndPath(MOD_ID, "bordas"), Hud::bordas);

        // mira: troca a mira normal por uma colorida só com a vida baixa
        HudElementRegistry.replaceElement(VanillaHudElements.CROSSHAIR, original -> (graphics, delta) -> {
            Minecraft mc = Minecraft.getInstance();
            if (Hud.intensidade() > 0f && mc.options.getCameraType().isFirstPerson()) {
                Hud.miraColorida(graphics);
            } else {
                original.render(graphics, delta);
            }
        });

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
                dispatcher.register(ClientCommandManager.literal("vidacritica")
                        .executes(ctx -> ajuda(ctx))
                        .then(ClientCommandManager.literal("borda")
                                .then(ClientCommandManager.argument("cor", StringArgumentType.word())
                                        .suggests((c, b) -> {
                                            Config.NOMES.keySet().forEach(b::suggest);
                                            return b.buildFuture();
                                        })
                                        .executes(ctx -> definirCor(ctx, true))))
                        .then(ClientCommandManager.literal("mira")
                                .then(ClientCommandManager.argument("cor", StringArgumentType.word())
                                        .suggests((c, b) -> {
                                            Config.NOMES.keySet().forEach(b::suggest);
                                            return b.buildFuture();
                                        })
                                        .executes(ctx -> definirCor(ctx, false))))
                        .then(ClientCommandManager.literal("coracoes")
                                .then(ClientCommandManager.argument("n", DoubleArgumentType.doubleArg(0.5, 9.5))
                                        .executes(ctx -> {
                                            Config.get().coracoes = DoubleArgumentType.getDouble(ctx, "n");
                                            Config.salvar();
                                            msg(ctx, "O efeito começa com " + Config.get().coracoes + " coração(ões).");
                                            return 1;
                                        })))
                        .then(ClientCommandManager.literal("forca")
                                .then(ClientCommandManager.argument("n", DoubleArgumentType.doubleArg(0.1, 1.0))
                                        .executes(ctx -> {
                                            Config.get().forca = DoubleArgumentType.getDouble(ctx, "n");
                                            Config.salvar();
                                            msg(ctx, "Força das bordas: " + Config.get().forca);
                                            return 1;
                                        })))
                        .then(ClientCommandManager.literal("pulso")
                                .executes(ctx -> {
                                    Config.get().pulso = !Config.get().pulso;
                                    Config.salvar();
                                    msg(ctx, "Pulsar: " + (Config.get().pulso ? "ligado" : "desligado"));
                                    return 1;
                                }))
                        .then(ClientCommandManager.literal("ligar")
                                .executes(ctx -> {
                                    Config.get().ligado = true;
                                    Config.salvar();
                                    msg(ctx, "Efeito ligado.");
                                    return 1;
                                }))
                        .then(ClientCommandManager.literal("desligar")
                                .executes(ctx -> {
                                    Config.get().ligado = false;
                                    Config.salvar();
                                    msg(ctx, "Efeito desligado.");
                                    return 1;
                                }))
                        .then(ClientCommandManager.literal("testar")
                                .executes(ctx -> {
                                    Hud.testeAte = System.currentTimeMillis() + 6000;
                                    msg(ctx, "Teste por 6 segundos (mesmo com vida cheia).");
                                    return 1;
                                }))
                        .then(ClientCommandManager.literal("resetar")
                                .executes(ctx -> {
                                    Config padrao = new Config();
                                    Config c = Config.get();
                                    c.ligado = padrao.ligado;
                                    c.corBorda = padrao.corBorda;
                                    c.corMira = padrao.corMira;
                                    c.coracoes = padrao.coracoes;
                                    c.forca = padrao.forca;
                                    c.pulso = padrao.pulso;
                                    Config.salvar();
                                    msg(ctx, "Configurações voltaram ao padrão (vermelho).");
                                    return 1;
                                }))));
    }

    private static void msg(CommandContext<FabricClientCommandSource> ctx, String texto) {
        ctx.getSource().sendFeedback(Component.literal(texto));
    }

    private static int definirCor(CommandContext<FabricClientCommandSource> ctx, boolean borda) {
        String entrada = StringArgumentType.getString(ctx, "cor");
        String hex = Config.lerCor(entrada);
        if (hex == null) {
            ctx.getSource().sendError(Component.literal("Cor inválida: " + entrada
                    + ". Use um nome (vermelho, azul, verde...) ou hexadecimal (FF0000)."));
            return 0;
        }
        if (borda) Config.get().corBorda = hex;
        else Config.get().corMira = hex;
        Config.salvar();
        Hud.testeAte = System.currentTimeMillis() + 3000;
        msg(ctx, (borda ? "Cor da borda" : "Cor da mira") + ": #" + hex);
        return 1;
    }

    private static int ajuda(CommandContext<FabricClientCommandSource> ctx) {
        Config c = Config.get();
        msg(ctx, "Vida Crítica (" + (c.ligado ? "ligado" : "desligado") + ") borda #" + c.corBorda + ", mira #" + c.corMira
                + ", começa com " + c.coracoes + " coração(ões).");
        msg(ctx, "/vidacritica borda <cor>   /vidacritica mira <cor>   (nome ou hexadecimal)");
        msg(ctx, "/vidacritica coracoes <n>   /vidacritica forca <0.1-1>   /vidacritica pulso");
        msg(ctx, "/vidacritica testar   /vidacritica ligar|desligar   /vidacritica resetar");
        return 1;
    }
}
