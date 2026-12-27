package carpet.mixins.tick.phase;

import carpet.utils.TickPhase;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(World.class)
public abstract class WorldMixin {
    @Inject(
            method = "tick",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/World;tickWeather()V"
            )
    )
    private void weatherUpdate(CallbackInfo ci) {
        TickPhase.WEATHER_UPDATE.swap();
    }

    @Inject(
            method = "tickEntities",
            at = @At(
                    value = "INVOKE_STRING",
                    target = "Lnet/minecraft/util/profiler/Profiler;push(Ljava/lang/String;)V",
                    args = "ldc=global"
            )
    )
    private void globalEntity(CallbackInfo ci) {
        TickPhase.GLOBAL_ENTITY.swap();
    }

    @Inject(
            method = "tickEntities",
            at = @At(
                    value = "INVOKE_STRING",
                    target = "Lnet/minecraft/util/profiler/Profiler;swap(Ljava/lang/String;)V",
                    args = "ldc=remove"
            )
    )
    private void entityUnload(CallbackInfo ci) {
        TickPhase.ENTITY_UNLOAD.swap();
    }

    @Inject(
            method = "tickEntities",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/World;tickPlayers()V"
            )
    )
    private void playerEntity(CallbackInfo ci) {
        TickPhase.PLAYER_ENTITY.swap();
    }

    @Inject(
            method = "tickEntities",
            at = @At(
                    value = "INVOKE_STRING",
                    target = "Lnet/minecraft/util/profiler/Profiler;swap(Ljava/lang/String;)V",
                    args = "ldc=regular"
            )
    )
    private void entityTick(CallbackInfo ci) {
        TickPhase.ENTITY_TICK.swap();
    }

    @Inject(
            method = "tickEntities",
            at = @At(
                    value = "INVOKE_STRING",
                    target = "Lnet/minecraft/util/profiler/Profiler;swap(Ljava/lang/String;)V",
                    args = "ldc=blockEntities"
            )
    )
    private void blockEntity(CallbackInfo ci) {
        TickPhase.BLOCK_ENTITY.swap();
    }
}
