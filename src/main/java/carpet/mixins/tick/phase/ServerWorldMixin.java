package carpet.mixins.tick.phase;

import carpet.utils.TickPhase;
import net.minecraft.server.world.ServerWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerWorld.class)
public abstract class ServerWorldMixin {
    @Inject(
            method = "tick",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/server/world/ServerWorld;canSkipNight()Z"
            )
    )
    private void sleep(CallbackInfo ci) {
        TickPhase.SLEEPING.swap();
    }

    @Inject(
            method = "tick",
            at = @At(
                    value = "INVOKE_STRING",
                    target = "Lnet/minecraft/util/profiler/Profiler;push(Ljava/lang/String;)V",
                    args = "ldc=mobSpawner"
            )
    )
    private void spawning(CallbackInfo ci) {
        TickPhase.SPAWNING.swap();
    }

    @Inject(
            method = "tick",
            at = @At(
                    value = "INVOKE_STRING",
                    target = "Lnet/minecraft/util/profiler/Profiler;swap(Ljava/lang/String;)V",
                    args = "ldc=chunkSource"
            )
    )
    private void chunkUnload(CallbackInfo ci) {
        TickPhase.CHUNK_UNLOAD.swap();
    }

    @Inject(
            method = "tick",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/WorldData;setTime(J)V"
            )
    )
    private void worldTimeChange(CallbackInfo ci) {
        TickPhase.WORLD_TIME_CHANGE.swap();
    }

    @Inject(
            method = "tick",
            at = @At(
                    value = "INVOKE_STRING",
                    target = "Lnet/minecraft/util/profiler/Profiler;swap(Ljava/lang/String;)V",
                    args = "ldc=tickPending"
            )
    )
    private void scheduleTick(CallbackInfo ci) {
        TickPhase.SCHEDULE_TICK.swap();
    }

    @Inject(
            method = "tickChunks",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/server/world/ServerWorld;playerCheckLight()V"
            )
    )
    private void playerCheckLight(CallbackInfo ci) {
        TickPhase.PLAYER_CHECK_LIGHT.swap();
    }

    @Inject(
            method = "tickChunks",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/server/world/ServerWorld;playerCheckLight()V",
                    shift = At.Shift.AFTER
            )
    )
    private void chunkTick(CallbackInfo ci) {
        TickPhase.CHUNK_TICK.swap();
    }

    @Inject(
            method = "tick",
            at = @At(
                    value = "INVOKE_STRING",
                    target = "Lnet/minecraft/util/profiler/Profiler;swap(Ljava/lang/String;)V",
                    args = "ldc=chunkMap"
            )
    )
    private void chunkMap(CallbackInfo ci) {
        TickPhase.CHUNK_MAP.swap();
    }

    @Inject(
            method = "tick",
            at = @At(
                    value = "INVOKE_STRING",
                    target = "Lnet/minecraft/util/profiler/Profiler;swap(Ljava/lang/String;)V",
                    args = "ldc=village"
            )
    )
    private void villageTick(CallbackInfo ci) {
        TickPhase.VILLAGE_TICK.swap();
    }

    @Inject(
            method = "tick",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/village/VillageSiege;tick()V"
            )
    )
    private void villageSiege(CallbackInfo ci) {
        TickPhase.VILLAGE_SIEGE.swap();
    }

    @Inject(
            method = "tick",
            at = @At(
                    value = "INVOKE_STRING",
                    target = "Lnet/minecraft/util/profiler/Profiler;swap(Ljava/lang/String;)V",
                    args = "ldc=portalForcer"
            )
    )
    private void portalCache(CallbackInfo ci) {
        TickPhase.PORTAL_CACHE.swap();
    }

    @Inject(
            method = "tick",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/server/world/ServerWorld;doBlockEvents()V"
            )
    )
    private void blockEvent(CallbackInfo ci) {
        TickPhase.BLOCK_EVENT.swap();
    }
}
