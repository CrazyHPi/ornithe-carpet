package carpet.mixins.command.profileCommand;

import carpet.helpers.profiler.CarpetProfiler;
import carpet.helpers.profiler.CarpetProfiler.TYPE;
import carpet.helpers.profiler.ProfiledPhase;
import carpet.helpers.profiler.ProfilerToken;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.NaturalSpawner;
import net.minecraft.world.chunk.ChunkSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerWorld.class)
public abstract class ServerWorldMixin {
    @WrapOperation(
            method = "tick",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/NaturalSpawner;tick(Lnet/minecraft/server/world/ServerWorld;ZZZ)I"
            )
    )
    private int profileSpawning(NaturalSpawner instance, ServerWorld world, boolean spawnMonsters, boolean spawnAnimals, boolean spawnRareMobs, Operation<Integer> original) {
        ProfilerToken currentSection = CarpetProfiler.start_section((ServerWorld) (Object) this, ProfiledPhase.SPAWNING, TYPE.GENERAL);
        int result = original.call(instance, world, spawnMonsters, spawnAnimals, spawnRareMobs);
        CarpetProfiler.end_current_section(currentSection);
        return result;
    }

    @WrapOperation(
            method = "tick",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/chunk/ChunkSource;tick()Z"
            )
    )
    private boolean profileChunkUnload(ChunkSource instance, Operation<Boolean> original) {
        ProfilerToken currentSection = CarpetProfiler.start_section((ServerWorld) (Object) this, ProfiledPhase.CHUNK_UNLOAD, TYPE.GENERAL);
        boolean result = original.call(instance);
        CarpetProfiler.end_current_section(currentSection);
        return result;
    }

    @WrapOperation(
            method = "tick",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/server/world/ServerWorld;doScheduledTicks(Z)Z"
            )
    )
    private boolean profileTileTick(ServerWorld instance, boolean flush, Operation<Boolean> original) {
        ProfilerToken currentSection = CarpetProfiler.start_section((ServerWorld) (Object) this, ProfiledPhase.SCHEDULE_TICK, TYPE.GENERAL);
        boolean result = original.call(instance, flush);
        CarpetProfiler.end_current_section(currentSection);
        return result;
    }

    @Inject(
            method = "tick",
            at = @At(
                    value = "INVOKE_STRING",
                    target = "Lnet/minecraft/util/profiler/Profiler;swap(Ljava/lang/String;)V",
                    args = "ldc=tickBlocks"
            )
    )
    private void startChunkUpdate(CallbackInfo ci, @Share("current") LocalRef<ProfilerToken> currentSection) {
        currentSection.set(CarpetProfiler.start_section((ServerWorld) (Object) this, ProfiledPhase.CHUNK_UPDATE, TYPE.GENERAL));
    }

    @Inject(
            method = "tick",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/server/ChunkMap;tick()V",
                    shift = At.Shift.AFTER
            )
    )
    private void endChunkUpdate(CallbackInfo ci, @Share("current") LocalRef<ProfilerToken> currentSection) {
        CarpetProfiler.end_current_section(currentSection.get());
    }

    @Inject(
            method = "tick",
            at = @At(
                    value = "INVOKE_STRING",
                    target = "Lnet/minecraft/util/profiler/Profiler;swap(Ljava/lang/String;)V",
                    args = "ldc=village"
            )
    )
    private void startVillage(CallbackInfo ci, @Share("current") LocalRef<ProfilerToken> currentSection) {
        currentSection.set(CarpetProfiler.start_section((ServerWorld) (Object) this, ProfiledPhase.VILLAGE, TYPE.GENERAL));
    }

    @Inject(
            method = "tick",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/village/VillageSiege;tick()V",
                    shift = At.Shift.AFTER
            )
    )
    private void endVillage(CallbackInfo ci, @Share("current") LocalRef<ProfilerToken> currentSection) {
        CarpetProfiler.end_current_section(currentSection.get());
    }

    @Inject(
            method = "tick",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/server/world/ServerWorld;doBlockEvents()V"
            )
    )
    private void startBlockEvent(CallbackInfo ci, @Share("current") LocalRef<ProfilerToken> currentSection) {
        currentSection.set(CarpetProfiler.start_section((ServerWorld) (Object) this, ProfiledPhase.BLOCK_EVENT, TYPE.GENERAL));
    }

    @Inject(
            method = "tick",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/server/world/ServerWorld;doBlockEvents()V",
                    shift = At.Shift.AFTER
            )
    )
    private void endBlockEvent(CallbackInfo ci, @Share("current") LocalRef<ProfilerToken> currentSection) {
        CarpetProfiler.end_current_section(currentSection.get());
    }
}
