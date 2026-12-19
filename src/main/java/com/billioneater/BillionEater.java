package com.billioneater;

import com.billioneater.command.EatCommands;
import com.billioneater.config.BillionEaterConfig;
import com.billioneater.data.EatData;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.block.state.BlockState;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class BillionEater implements ModInitializer {
    public static final String MOD_ID = "billion_eater";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        BillionEaterConfig.load();
        EatCommands.register();

        AttackBlockCallback.EVENT.register((player, level, hand, pos, direction) -> {
            /*
             * AttackBlockCallback is invoked on both logical sides.
             * SUCCESS on the client sends the block-attack packet to the server.
             * The authoritative world mutation and money award happen below,
             * only when that packet is handled on the server.
             */
            if (level.isClientSide()) {
                return player.isSpectator()
                    ? InteractionResult.PASS
                    : InteractionResult.SUCCESS;
            }

            if (!(player instanceof ServerPlayer serverPlayer)) {
                return InteractionResult.PASS;
            }
            if (!EatData.isRunning() || serverPlayer.isSpectator()) {
                return InteractionResult.PASS;
            }

            BlockState state = level.getBlockState(pos);
            if (state.isAir() || level.getBlockEntity(pos) != null) {
                return InteractionResult.PASS;
            }
            if (state.getDestroySpeed(level, pos) < 0.0F) {
                return InteractionResult.FAIL;
            }
            if (!level.destroyBlock(pos, false, serverPlayer)) {
                return InteractionResult.FAIL;
            }

            EatData.awardBlock(serverPlayer);
            if (level instanceof ServerLevel serverLevel) {
                serverLevel.playSound(
                    null, pos, SoundEvents.PLAYER_BURP, SoundSource.PLAYERS,
                    0.55F, 0.85F + serverPlayer.getRandom().nextFloat() * 0.3F
                );
                serverLevel.sendParticles(
                    ParticleTypes.HAPPY_VILLAGER,
                    pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
                    7, 0.22, 0.22, 0.22, 0.02
                );
            }
            return InteractionResult.SUCCESS;
        });

        ServerPlayerEvents.JOIN.register(EatData::ensurePlayer);
        ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> {
            if (!alive) {
                EatData.handleDeath(newPlayer);
            }
        });
        ServerTickEvents.END_SERVER_TICK.register(EatData::tick);
        ServerLifecycleEvents.SERVER_STARTED.register(EatData::load);
        ServerLifecycleEvents.SERVER_STOPPING.register(EatData::save);

        LOGGER.info("Billion Eater initialized for Minecraft 26.2.");
    }
}
