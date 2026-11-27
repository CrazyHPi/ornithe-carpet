package carpet.mixins.command.playerCommand;

import carpet.fakes.PlayerManagerF;
import net.minecraft.client.Minecraft;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.server.integrated.IntegratedServer;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
    @Shadow
    private @Nullable IntegratedServer server;

    @Inject(
            method = "setWorld(Lnet/minecraft/client/world/ClientWorld;Ljava/lang/String;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/server/integrated/IntegratedServer;stop()V"
            )
    )
    private void saveFakePlayers(ClientWorld world, String message, CallbackInfo ci) {
        PlayerManagerF playerManager = (PlayerManagerF) this.server.getPlayerManager();

        playerManager.removeBotTeam();
        playerManager.storeFakePlayerData();
    }
}
