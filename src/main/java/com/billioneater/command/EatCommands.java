package com.billioneater.command;

import com.billioneater.data.EatData;
import com.billioneater.data.PlayerStats;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.text.NumberFormat;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

public final class EatCommands {
    private EatCommands() { }

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, buildContext, selection) ->
            dispatcher.register(Commands.literal("eat")
                .executes(context -> {
                    context.getSource().sendSuccess(
                        () -> Component.literal("§6Billion Eater §8— §fкоманды: §a/eat start §7| §c/eat stop §7| §f/eat status"),
                        false
                    );
                    return 1;
                })
                .then(Commands.literal("start")
                    .executes(context -> {
                        EatData.setRunning(context.getSource().getServer(), true);
                        context.getSource().sendSuccess(
                            () -> Component.literal("§aРежим «Съедаешь миллиард блоков» включён!"), true);
                        return 1;
                    }))
                .then(Commands.literal("stop")
                    .executes(context -> {
                        EatData.setRunning(context.getSource().getServer(), false);
                        context.getSource().sendSuccess(
                            () -> Component.literal("§cРежим «Съедаешь миллиард блоков» выключен."), true);
                        return 1;
                    }))
                .then(Commands.literal("status")
                    .executes(context -> {
                        String status = EatData.isRunning() ? "§aвключён" : "§cвыключен";
                        context.getSource().sendSuccess(
                            () -> Component.literal("Режим сейчас " + status + "§r."), false);
                        return 1;
                    }))
                .then(Commands.literal("balance")
                    .executes(context -> {
                        if (!(context.getSource().getEntity() instanceof ServerPlayer player)) {
                            context.getSource().sendFailure(Component.literal("Эта команда доступна игроку."));
                            return 0;
                        }
                        PlayerStats stats = EatData.getStats(player.getUUID());
                        context.getSource().sendSuccess(
                            () -> Component.literal("§6Баланс: $" + format(stats.getBalance())
                                + " §8| §fБлоков съедено: " + format(stats.getBlocksEaten())), false);
                        return 1;
                    }))
                .then(Commands.literal("top")
                    .executes(context -> {
                        var source = context.getSource();
                        source.sendSuccess(
                            () -> Component.literal("§6§lBillion Eater — таблица лидеров"), false);

                        int place = 1;
                        for (Map.Entry<UUID, PlayerStats> entry : EatData.leaderboard(10)) {
                            PlayerStats stats = entry.getValue();
                            String line = "§e" + place + ". §f" + stats.getPlayerName()
                                + " §8— §6$" + format(stats.getBalance());
                            source.sendSuccess(() -> Component.literal(line), false);
                            place++;
                        }

                        if (place == 1) {
                            source.sendSuccess(() -> Component.literal("§7Пока нет результатов."), false);
                        }
                        return 1;
                    }))
            )
        );
    }

    private static String format(long value) {
        return NumberFormat.getIntegerInstance(Locale.US).format(value);
    }
}
