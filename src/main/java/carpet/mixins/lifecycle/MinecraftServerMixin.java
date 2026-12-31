package carpet.mixins.lifecycle;

import carpet.CarpetServer;
import carpet.helpers.profiler.CarpetProfiler;
import carpet.helpers.profiler.ProfiledPhase;
import carpet.helpers.profiler.ProfilerToken;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.gen.WorldGeneratorType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MinecraftServer.class)
public abstract class MinecraftServerMixin {
    @Inject(method = "main", at = @At("HEAD"), require = 0)
    private static void initCarpetMod(String[] args, CallbackInfo ci) {
        CarpetServer.onGameStarted();
    }

    @Inject(method = "loadWorld", at = @At("HEAD"))
    private void onServerLoaded(String saveName, String name, long seed, WorldGeneratorType generatorType, String generatorOptions, CallbackInfo ci) {
        CarpetServer.onServerLoaded((MinecraftServer) (Object) this);
    }

    @Inject(method = "loadWorld", at = @At("RETURN"))
    private void onServerLoadedWorlds(String saveName, String name, long seed, WorldGeneratorType generatorType, String generatorOptions, CallbackInfo ci) {
        CarpetServer.onServerLoadedWorlds((MinecraftServer) (Object) this);
    }

    @Inject(
            method = "tick",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/server/MinecraftServer;tickWorlds()V",
                    shift = At.Shift.BEFORE
            )
    )
    private void tick(CallbackInfo ci) {
        ProfilerToken current = CarpetProfiler.start_section(null, ProfiledPhase.CARPET, CarpetProfiler.TYPE.GENERAL);
        CarpetServer.tick((MinecraftServer) (Object) this);
        CarpetProfiler.end_current_section(current);
    }

    @Inject(method = "shutdown", at = @At("HEAD"))
    private void onServerClosed(CallbackInfo ci) {
        CarpetServer.onServerClosed((MinecraftServer) (Object) this);
    }

    @Inject(method = "shutdown", at = @At("TAIL"))
    private void onServerDoneClosing(CallbackInfo ci) {
        CarpetServer.onServerDoneClosing((MinecraftServer) (Object) this);
    }
}
