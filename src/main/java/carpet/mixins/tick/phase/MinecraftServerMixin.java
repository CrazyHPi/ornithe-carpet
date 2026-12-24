package carpet.mixins.tick.phase;

import carpet.utils.TickPhase;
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
    private void asyncTask(CallbackInfo ci) {
        TickPhase.ASYNC_TASKS.swap();
    }

    @Inject(
            method = "tickWorlds",
            at = @At(
                    value = "INVOKE_STRING",
                    target = "Lnet/minecraft/util/profiler/Profiler;swap(Ljava/lang/String;)V",
                    args = "ldc=connection"
            )
    )
    private void connection(CallbackInfo ci) {
        TickPhase.CONNECTION.swap();
    }

    @Inject(
            method = "tickWorlds",
            at = @At(
                    value = "INVOKE_STRING",
                    target = "Lnet/minecraft/util/profiler/Profiler;swap(Ljava/lang/String;)V",
                    args = "ldc=players"
            )
    )
    private void playerList(CallbackInfo ci) {
        TickPhase.PLAYER_LIST.swap();
    }

    @Inject(
            method = "tickWorlds",
            at = @At(
                    value = "INVOKE_STRING",
                    target = "Lnet/minecraft/util/profiler/Profiler;swap(Ljava/lang/String;)V",
                    args = "ldc=commandFunctions"
            )
    )
    private void commandFunction(CallbackInfo ci) {
        TickPhase.COMMAND_FUNCTION.swap();
    }

    @Inject(
            method = "tick",
            at = @At(
                    value = "INVOKE_STRING",
                    target = "Lnet/minecraft/util/profiler/Profiler;push(Ljava/lang/String;)V",
                    args = "ldc=save"
            )
    )
    private void autoSave(CallbackInfo ci) {
        TickPhase.AUTO_SAVE.swap();
    }


}
