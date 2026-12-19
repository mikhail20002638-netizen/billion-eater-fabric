package com.billioneater;

import com.billioneater.command.EatCommands;
import com.billioneater.config.BillionEaterConfig;
import com.billioneater.data.EatData;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.fml.LogicalSide;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.bus.EventBus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(BillionEater.MOD_ID)
public final class BillionEater {
    public static final String MOD_ID = "billion_eater";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public BillionEater() {
        BillionEaterConfig.load();
        EatCommands.register();

        PlayerInteractEvent.LeftClickBlock.BUS.addListener(BillionEater::onLeftClickBlock);
        PlayerEvent.PlayerLoggedInEvent.BUS.addListener(event -> {
            if (event.getEntity() instanceof ServerPlayer player) {
                EatData.ensurePlayer(player);
            }
        });
        LivingDeathEvent.BUS.addListener(event -> {
            if (event.getEntity() instanceof ServerPlayer player) {
                EatData.handleDeath(player);
            }
        });
        TickEvent.ServerTickEvent.Post.BUS.addListener(event -> EatData.tick(event.server()));
        ServerStartedEvent.BUS.addListener(event -> EatData.load(event.getServer()));
        ServerStoppingEvent.BUS.addListener(event -> EatData.save(event.getServer()));

        LOGGER.info("Billion Eater Forge initialized for Minecraft 26.2 / Forge 65.1.10.");
    }

    /*
     * Forge 26.2 uses EventBus 7 cancellable-event predicates.
     * Returning true cancels vanilla's block-mining handling after our server-side
     * block removal, so the block is eaten without drops.
     */
    private static boolean onLeftClickBlock(PlayerInteractEvent.LeftClickBlock event) {
        if (event.getSide() != LogicalSide.SERVER
            || event.getAction() != PlayerInteractEvent.LeftClickBlock.Action.START) {
            return false;
        }

        if (!(event.getEntity() instanceof ServerPlayer player)
            || !EatData.isRunning()
            || player.isSpectator()) {
            return false;
        }

        if (!(event.getLevel() instanceof ServerLevel level)) {
            return false;
        }

        BlockPos pos = event.getPos();
        BlockState state = level.getBlockState(pos);
        if (state.isAir() || level.getBlockEntity(pos) != null) {
            return false;
        }
        if (state.getDestroySpeed(level, pos) < 0.0F) {
            return false;
        }
        if (!level.destroyBlock(pos, false, player)) {
            return false;
        }

        EatData.awardBlock(player);
        level.playSound(
            null, pos, SoundEvents.PLAYER_BURP, SoundSource.PLAYERS,
            0.55F, 0.85F + player.getRandom().nextFloat() * 0.3F
        );
        level.sendParticles(
            ParticleTypes.HAPPY_VILLAGER,
            pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
            7, 0.22, 0.22, 0.22, 0.02
        );
        return true;
    }
}
