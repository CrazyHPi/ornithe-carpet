package carpet.mixins.rule.spawnChunksSize;

import carpet.CarpetSettings;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.server.world.chunk.ServerChunkCache;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ServerChunkCache.class)
public abstract class ServerChunkCacheMixin {
    @ModifyExpressionValue(
            method = "unloadChunk",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/dimension/Dimension;canChunkUnload(II)Z"
            )
    )
    private boolean disableSpawnChunk(boolean original) {
        if (CarpetSettings.spawnChunksSize == 0) {
            return true;
        }

        return original;
    }
}
