package carpet.mixins.tick.phase;

import carpet.utils.TickPhase;
import net.minecraft.world.dimension.TheEndDimension;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TheEndDimension.class)
public abstract class TheEndDimensionMixin {
    @Inject(
            method = "tick",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/dimension/end/DragonFight;tick()V"
            )
    )
    private void dragonFight(CallbackInfo ci) {
        TickPhase.DRAGON_FIGHT.swap();
    }
}
