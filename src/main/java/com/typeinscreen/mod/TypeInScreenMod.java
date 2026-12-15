package com.typeinscreen.mod;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.command.CommandSource;
import net.minecraft.network.packet.s2c.play.TitleFadeS2CPacket;
import net.minecraft.network.packet.s2c.play.TitleS2CPacket;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.Map;

public class TypeInScreenMod implements ModInitializer {

    private static final Map<String, Formatting> COLOR_MAP = Map.ofEntries(
            Map.entry("red", Formatting.RED),
            Map.entry("blue", Formatting.BLUE),
            Map.entry("purple", Formatting.DARK_PURPLE),
            Map.entry("pink", Formatting.LIGHT_PURPLE),
            Map.entry("yellow", Formatting.YELLOW),
            Map.entry("orange", Formatting.GOLD),
            Map.entry("green", Formatting.GREEN),
            Map.entry("cyan", Formatting.AQUA),
            Map.entry("black", Formatting.BLACK),
            Map.entry("white", Formatting.WHITE),
            Map.entry("gray", Formatting.GRAY)
    );

    private static final SuggestionProvider<ServerCommandSource> COLOR_SUGGESTIONS =
            (context, builder) -> CommandSource.suggestMatching(COLOR_MAP.keySet(), builder);

    @Override
    public void onInitialize() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                dispatcher.register(CommandManager.literal("type")
                        .requires(source -> source.hasPermissionLevel(2))
                        .then(CommandManager.argument("color", StringArgumentType.word())
                                .suggests(COLOR_SUGGESTIONS)
                                .then(CommandManager.argument("message", StringArgumentType.greedyString())
                                        .executes(context -> {
                                            String colorName = StringArgumentType.getString(context, "color").toLowerCase();
                                            String message = StringArgumentType.getString(context, "message");

                                            Formatting formatting = COLOR_MAP.get(colorName);
                                            if (formatting == null) {
                                                context.getSource().sendError(Text.literal("لون غلط! اختار لون من القائمة."));
                                                return 0;
                                            }

                                            MutableText titleText = Text.literal(message).formatted(formatting, Formatting.BOLD);

                                            for (ServerPlayerEntity player : context.getSource().getServer().getPlayerManager().getPlayerList()) {
                                                player.networkHandler.sendPacket(new TitleFadeS2CPacket(3, 24, 3));
                                                player.networkHandler.sendPacket(new TitleS2CPacket(titleText));
                                            }
                                            return 1;
                                        })))
        );
    }
}
