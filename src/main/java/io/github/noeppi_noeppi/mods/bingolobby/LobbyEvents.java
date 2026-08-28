package io.github.noeppi_noeppi.mods.bingolobby;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.entity.EntityMobGriefingEvent;
import net.neoforged.neoforge.event.entity.living.FinalizeSpawnEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;
import net.neoforged.neoforge.event.level.block.CropGrowEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.bus.api.ICancellableEvent;

public class LobbyEvents {

    private void onInteract(PlayerInteractEvent event, ICancellableEvent cancellableEvent) {
        if (event.getEntity().level().dimension().equals(ModDimensions.LOBBY_DIMENSION) && !event.getEntity().hasPermissions(2)) {
            cancellableEvent.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        this.onInteract(event, event);
    }

    @SubscribeEvent
    public void onEntityInteractSpecific(PlayerInteractEvent.EntityInteractSpecific event) {
        this.onInteract(event, event);
    }

    @SubscribeEvent
    public void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        this.onInteract(event, event);
    }

    @SubscribeEvent
    public void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        this.onInteract(event, event);
    }

    @SubscribeEvent
    public void onLeftClickBlock(PlayerInteractEvent.LeftClickBlock event) {
        this.onInteract(event, event);
    }
    
    @SubscribeEvent
    public void mobGrief(EntityMobGriefingEvent event) {
        try {
            //noinspection ConstantConditions
            if (event.getEntity() != null && event.getEntity().level() != null && event.getEntity().level().dimension() != null) {
                if (event.getEntity().level().dimension().equals(ModDimensions.LOBBY_DIMENSION)) {
                    event.setCanGrief(false);
                }
            }
        } catch(NullPointerException e) {
            //
        }
    }
    
    @SubscribeEvent
    public void explode(ExplosionEvent.Start event) {
        if (event.getLevel().dimension().equals(ModDimensions.LOBBY_DIMENSION)) {
            event.setCanceled(true);
        }
    }
    
    @SubscribeEvent
    public void blockBreak(BlockEvent.BreakEvent event) {
        if (event.getPlayer().level().dimension().equals(ModDimensions.LOBBY_DIMENSION) && !event.getPlayer().hasPermissions(2)) {
            event.setCanceled(true);
        }
    }
    
    @SubscribeEvent
    public void blockPlace(BlockEvent.EntityPlaceEvent event) {
        if (event.getLevel() instanceof Level && ((Level) event.getLevel()).dimension().equals(ModDimensions.LOBBY_DIMENSION)) {
            if (!(event.getEntity() instanceof Player) || !event.getEntity().hasPermissions(2)) {
                event.setCanceled(true);
            }
        }
    }
    
    @SubscribeEvent
    public void blockMultiPlace(BlockEvent.EntityMultiPlaceEvent event) {
        if (event.getLevel() instanceof Level && ((Level) event.getLevel()).dimension().equals(ModDimensions.LOBBY_DIMENSION)) {
            if (!(event.getEntity() instanceof Player) || !event.getEntity().hasPermissions(2)) {
                event.setCanceled(true);
            }
        }
    }
    
    @SubscribeEvent
    public void farmlandTrample(BlockEvent.FarmlandTrampleEvent event) {
        if (event.getEntity().level().dimension().equals(ModDimensions.LOBBY_DIMENSION)) {
            event.setCanceled(true);
        }
    }
    
    @SubscribeEvent
    public void cropGrow(CropGrowEvent.Pre event) {
        if (event.getLevel() instanceof Level && ((Level) event.getLevel()).dimension().equals(ModDimensions.LOBBY_DIMENSION)) {
            event.setResult(CropGrowEvent.Pre.Result.DO_NOT_GROW);
        }
    }
    
    @SubscribeEvent
    public void cropGrow(BlockEvent.BlockToolModificationEvent event) {
        if (event.getLevel() instanceof ServerLevel level && level.dimension().equals(ModDimensions.LOBBY_DIMENSION) && (event.getPlayer() == null || !event.getPlayer().hasPermissions(2))) {
            event.setCanceled(true);
        }
    }
    
    @SubscribeEvent(receiveCanceled = true)
    public void mobSpawnAttempt(FinalizeSpawnEvent event) {
        Level level;
        if (event.getLevel() instanceof Level) level = (Level) event.getLevel();
        else level = event.getEntity().level();
        if (level != null && level.dimension().equals(ModDimensions.LOBBY_DIMENSION)) {
            event.setCanceled(true);
            event.setSpawnCancelled(true);
        }
    }
    
    @SubscribeEvent
    public void livingHurt(LivingIncomingDamageEvent event) {
        if (!event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY) && event.getEntity().level().dimension().equals(ModDimensions.LOBBY_DIMENSION) && (event.getEntity() instanceof Player || !(event.getSource().getEntity() instanceof Player) || !event.getSource().getEntity().hasPermissions(2))) {
            event.setCanceled(true);
        }
    }
    
    @SubscribeEvent
    public void playerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (!player.level().isClientSide && !player.isDeadOrDying() && player.tickCount % 20 == 0 && player.level().dimension().equals(ModDimensions.LOBBY_DIMENSION)) {
            player.setHealth(Math.max(1, player.getMaxHealth()));
            player.getFoodData().setFoodLevel(20);
            player.setAirSupply(player.getMaxAirSupply());
            player.setRemainingFireTicks(0);
            if (player.getY() < -3 && player instanceof ServerPlayer serverPlayer) {
                ModDimensions.teleportToLobby(serverPlayer, false);
            }
        }
    }
    
    @SubscribeEvent
    public void levelTick(LevelTickEvent.Post event) {
        if (!event.getLevel().dimension().equals(ModDimensions.LOBBY_DIMENSION) && event.getLevel() instanceof ServerLevel level) {
            level.setWeatherParameters(6000, 0, false, false);
        }
    }
}
