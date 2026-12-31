package carpet.mixins.rule.updateSuppressionCrashFix;

import carpet.CarpetSettings;
import carpet.helpers.ThrowableSuppression;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.block.Block;
import net.minecraft.block.ObserverBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.dimension.Dimension;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(World.class)
public abstract class WorldMixin {
    @Shadow
    @Final
    public Dimension dimension;

    @WrapOperation(
            method = "neighborChanged",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/block/state/BlockState;neighborChanged(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/Block;Lnet/minecraft/util/math/BlockPos;)V"
            )
    )
    private void wrapNeighborChange(BlockState instance, World world, BlockPos blockPos, Block block, BlockPos pos, Operation<Void> original) {
        if (CarpetSettings.updateSuppressionCrashFix) {
            try {
                original.call(instance, world, blockPos, block, pos);
            } catch (StackOverflowError e) {
                throw new ThrowableSuppression.StackOverflowSuppression(e.getMessage(), world, blockPos);
            }
        } else {
            original.call(instance, world, blockPos, block, pos);
        }
    }

    @WrapOperation(
            method = "neighborStateChanged",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/block/ObserverBlock;neighborStateChanged(Lnet/minecraft/block/state/BlockState;Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/Block;Lnet/minecraft/util/math/BlockPos;)V"
            )
    )
    private void wrapStateChange(ObserverBlock instance, BlockState state, World world, BlockPos pos, Block neighborBlock, BlockPos neighborPos, Operation<Void> original) {
        if (CarpetSettings.updateSuppressionCrashFix) {
            try {
                original.call(instance, state, world, pos, neighborBlock, neighborPos);
            } catch (StackOverflowError e) {
                throw new ThrowableSuppression.StackOverflowSuppression(e.getMessage(), world, pos);
            }
        } else {
            original.call(instance, state, world, pos, neighborBlock, neighborPos);
        }
    }
}
