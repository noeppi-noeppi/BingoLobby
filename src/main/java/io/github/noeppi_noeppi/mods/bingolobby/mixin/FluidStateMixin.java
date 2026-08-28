package io.github.noeppi_noeppi.mods.bingolobby.mixin;

import io.github.noeppi_noeppi.mods.bingolobby.core.CoreRandomTick;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.FluidState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FluidState.class)
public abstract class FluidStateMixin {

    @Inject(method = "randomTick", at = @At("HEAD"), cancellable = true)
    private void bingolobby$skipRandomTick(Level level, BlockPos pos, RandomSource random, CallbackInfo callback) {
        if (CoreRandomTick.randomTick(level)) {
            callback.cancel();
        }
    }
}
