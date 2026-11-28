package carpet.mixins.rule.dimensionLoading;

import carpet.CarpetSettings;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.server.world.ServerWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ServerWorld.class)
public abstract class ServerWorldMixin {
    @ModifyExpressionValue(
            method = "tickEntities",
            at = @At(
                    value = "INVOKE",
                    target = "Ljava/util/List;isEmpty()Z"
            )
    )
    private boolean dimensionLoading(boolean original) {
        return !CarpetSettings.dimensionLoading && original;
    }
}
