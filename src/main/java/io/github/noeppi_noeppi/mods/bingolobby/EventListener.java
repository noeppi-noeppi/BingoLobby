package io.github.noeppi_noeppi.mods.bingolobby;

import io.github.noeppi_noeppi.mods.bongo.Bongo;
import io.github.noeppi_noeppi.mods.bongo.data.Team;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.WoolCarpetBlock;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.storage.LevelResource;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;
import net.neoforged.bus.api.SubscribeEvent;

import java.nio.file.Path;

public class EventListener {

    @SubscribeEvent
    public void playerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (!player.level().isClientSide && player.tickCount % 2 == 1 && player.level().dimension().equals(ModDimensions.LOBBY_DIMENSION) && player instanceof ServerPlayer serverPlayer) {
            Bongo bongo = Bongo.get(player.level());
            DyeColor color = null;
            if (!player.isSpectator()) {
                Block block = player.level().getBlockState(player.blockPosition()).getBlock();
                color = block instanceof WoolCarpetBlock ? ((WoolCarpetBlock) block).getColor() : null;
                if (color == null) {
                    block = player.level().getBlockState(player.blockPosition().below()).getBlock();
                    color = block instanceof WoolCarpetBlock ? ((WoolCarpetBlock) block).getColor() : null;
                }
            }
            if (bongo.active() && !bongo.running() && !bongo.won()) {
                Team team = color == null ? null : bongo.getTeam(color);
                if (team == null || !team.hasPlayer(player)) {
                    Lobby lobby = Lobby.get(player.level());
                    MutableComponent tc = lobby.canAccess(player, team);
                    if (tc != null) {
                        player.sendSystemMessage(tc.withStyle(ChatFormatting.AQUA));
                        ModDimensions.teleportToLobby(serverPlayer, false);
                    } else {
                        if (team == null) {
                            Team currentTeam = bongo.getTeam(player);
                            if (currentTeam != null) {
                                currentTeam.removePlayer(player);
                            }
                        } else if (!team.hasPlayer(player)) {
                            team.addPlayer(player);
                        }
                    }
                }
            } else if (color != null) {
                player.sendSystemMessage(Component.translatable("bingolobby.nojoin.noactive").withStyle(ChatFormatting.AQUA));
                ModDimensions.teleportToLobby(serverPlayer, false);
            }
        }
    }

    @SubscribeEvent
    public void lobbyTick(LevelTickEvent.Pre event) {
        if (event.getLevel() instanceof ServerLevel level) {
            if (level.getServer().getTickCount() % 20 == 0 && ModDimensions.LOBBY_DIMENSION.equals(level.dimension())) {
                Lobby lobby = Lobby.get(level);
                lobby.tickCountdown();
            }
        }
    }

    @SubscribeEvent
    public void preServerStart(ServerAboutToStartEvent event) {
        Path dimensionFolder = DimensionType.getStorageFolder(
                ModDimensions.LOBBY_DIMENSION,
                event.getServer().getWorldPath(LevelResource.ROOT)
        ).normalize();
        WorldPresetManager.copyWorld(dimensionFolder);
    }
}
