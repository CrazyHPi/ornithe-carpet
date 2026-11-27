package carpet.mixins.command.playerCommand;

import carpet.fakes.PlayerManagerF;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.PlayerManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MinecraftServer.class)
public abstract class MinecraftServerMixin {
    @Shadow
    private PlayerManager playerManager;

    @Shadow
    public abstract boolean isDedicated();

    @Inject(
            method = "run",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/server/MinecraftServer;shutdown()V"
            )
    )
    private void savingFakePlayers(CallbackInfo ci) {
        if (this.isDedicated()) {
            ((PlayerManagerF) playerManager).removeBotTeam();
            ((PlayerManagerF) playerManager).storeFakePlayerData();
        }
    }

    @Inject(
            method = "tick",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/server/PlayerManager;saveAll()V"
            )
    )
    private void autoSaveFakePlayers(CallbackInfo ci) {
        ((PlayerManagerF) playerManager).storeFakePlayerData();
    }
}
