package carpet.mixins.command.profileCommand;

import carpet.helpers.profiler.CarpetProfiler;
import carpet.helpers.profiler.ProfiledPhase;
import carpet.helpers.profiler.ProfilerToken;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MinecraftServer.class)
public abstract class MinecraftServerMixin {
    @Inject(
            method = "tickWorlds",
            at = @At(
                    value = "INVOKE_STRING",
                    target = "Lnet/minecraft/util/profiler/Profiler;push(Ljava/lang/String;)V",
                    args = "ldc=jobs"
            )
    )
    private void startAsyncTask(CallbackInfo ci, @Share("current") LocalRef<ProfilerToken> currentSection) {
        currentSection.set(CarpetProfiler.start_section(null, ProfiledPhase.ASYNC_TASKS, CarpetProfiler.TYPE.GENERAL));
    }

    @Inject(
            method = "tickWorlds",
            at = @At(
                    value = "INVOKE_STRING",
                    target = "Lnet/minecraft/util/profiler/Profiler;swap(Ljava/lang/String;)V",
                    args = "ldc=levels"
            )
    )
    private void endAsyncTask(CallbackInfo ci, @Share("current") LocalRef<ProfilerToken> currentSection) {
        CarpetProfiler.end_current_section(currentSection.get());
    }

    @Inject(
            method = "tickWorlds",
            at = @At(
                    value = "INVOKE_STRING",
                    target = "Lnet/minecraft/util/profiler/Profiler;swap(Ljava/lang/String;)V",
                    args = "ldc=connection"
            )
    )
    private void startNetworking(CallbackInfo ci, @Share("current") LocalRef<ProfilerToken> currentSection) {
        currentSection.set(CarpetProfiler.start_section(null, ProfiledPhase.NETWORKING, CarpetProfiler.TYPE.GENERAL));
    }

    @Inject(
            method = "tickWorlds",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/server/PlayerManager;tick()V",
                    shift = At.Shift.AFTER
            )
    )
    private void endNetworking(CallbackInfo ci, @Share("current") LocalRef<ProfilerToken> currentSection) {
        CarpetProfiler.end_current_section(currentSection.get());
    }

    @Inject(
            method = "tick",
            at = @At(
                    value = "INVOKE_STRING",
                    target = "Lnet/minecraft/util/profiler/Profiler;push(Ljava/lang/String;)V",
                    args = "ldc=save"
            )
    )
    private void startAutosave(CallbackInfo ci, @Share("current") LocalRef<ProfilerToken> currentSection) {
        currentSection.set(CarpetProfiler.start_section(null, ProfiledPhase.AUTO_SAVE, CarpetProfiler.TYPE.GENERAL));
    }

    @Inject(
            method = "tick",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/server/MinecraftServer;saveWorlds(Z)V",
                    shift = At.Shift.AFTER
            )
    )
    private void endAutosave(CallbackInfo ci, @Share("current") LocalRef<ProfilerToken> currentSection) {
        CarpetProfiler.end_current_section(currentSection.get());
    }

    @Inject(method = "tick", at = @At("HEAD"))
    private void startCurrentTickProfile(CallbackInfo ci) {
        if (CarpetProfiler.tick_health_requested != 0L) {
            CarpetProfiler.start_tick_profiling();
        }
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void endCurrentTickProfile(CallbackInfo ci) {
        if (CarpetProfiler.tick_health_requested != 0L) {
            CarpetProfiler.end_tick_profiling((MinecraftServer) (Object) this);
        }
    }
}
