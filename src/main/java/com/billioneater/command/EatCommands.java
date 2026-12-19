package com.billioneater.command;

import com.billioneater.BillionEater;
import com.billioneater.data.EatData;
import com.billioneater.data.PlayerStats;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;

import java.text.NumberFormat;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

public final class EatCommands {
    private EatCommands() { }

    public static void register() {
        RegisterCommandsEvent.BUS.addListener(EatCommands::onRegisterCommands);
    }

    private static void onRegisterCommands(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();
        registerRoot(dispatcher, "billioneater");
        registerRoot(dispatcher, "be");
        registerRoot(dispatcher, "eat");
        BillionEater.LOGGER.info("Registered Billion Eater commands: /billioneater, /be and /eat");
    }

    private static void registerRoot(CommandDispatcher<CommandSourceStack> dispatcher, String rootName) {
        dispatcher.register(Commands.literal(rootName)
            .requires(source -> true)
            .executes(context -> {
                context.getSource().sendSuccess(
                    () -> Component.literal("§6Billion Eater §8— §fкоманды: /" + rootName
                        + " start §7| §c/" + rootName + " stop §7| §f/" + rootName
                        + " status §7| §f/" + rootName + " balance §7| §f/" + rootName + " top"),
                    false
                );
                return 1;
            })
            .then(Commands.literal("start")
                .requires(source -> true)
                .executes(context -> {
                    EatData.setRunning(context.getSource().getServer(), true);
                    context.getSource().sendSuccess(
                        () -> Component.literal("§aРежим «Съедаешь миллиард блоков» включён!"),
                        true
                    );
                    return 1;
                }))
            .then(Commands.literal("stop")
                .requires(source -> true)
                .executes(context -> {
                    EatData.setRunning(context.getSource().getServer(), false);
                    context.getSource().sendSuccess(
                        () -> Component.literal("§cРежим «Съедаешь миллиард блоков» выключен."),
                        true
                    );
                    return 1;
                }))
            .then(Commands.literal("status")
                .requires(source -> true)
                .executes(context -> {
                    String status = EatData.isRunning() ? "§aвключён" : "§cвыключен";
                    context.getSource().sendSuccess(
                        () -> Component.literal("Режим сейчас " + status + "§r."),
                        false
                    );
                    return 1;
                }))
            .then(Commands.literal("balance")
                .requires(source -> true)
                .executes(context -> {
                    if (!(context.getSource().getEntity() instanceof ServerPlayer player)) {
                        context.getSource().sendFailure(
                            Component.literal("Эта команда доступна игроку.")
                        );
                        return 0;
                    }

                    PlayerStats stats = EatData.getStats(player.getUUID());
                    context.getSource().sendSuccess(
                        () -> Component.literal("§6Баланс: $" + format(stats.getBalance())
                            + " §8| §fБлоков съедено: " + format(stats.getBlocksEaten())),
                        false
                    );
                    return 1;
                }))
            .then(Commands.literal("top")
                .requires(source -> true)
                .executes(context -> {
                    var source = context.getSource();
                    source.sendSuccess(
                        () -> Component.literal("§6§lBillion Eater — таблица лидеров"),
                        false
                    );

                    int place = 1;
                    for (Map.Entry<UUID, PlayerStats> entry : EatData.leaderboard(10)) {
                        PlayerStats stats = entry.getValue();
                        String line = "§e" + place + ". §f" + stats.getPlayerName()
                            + " §8— §6$" + format(stats.getBalance());
                        source.sendSuccess(() -> Component.literal(line), false);
                        place++;
                    }

                    if (place == 1) {
                        source.sendSuccess(
                            () -> Component.literal("§7Пока нет результатов."),
                            false
                        );
                    }
                    return 1;
                }))
        );
    }

    private static String format(long value) {
        return NumberFormat.getIntegerInstance(Locale.US).format(value);
    }
}
