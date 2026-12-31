package carpet.mixins.command.profileCommand;

import carpet.helpers.profiler.CarpetProfiler;
import carpet.helpers.profiler.CarpetProfiler.TYPE;
import carpet.helpers.profiler.ProfiledPhase;
import carpet.helpers.profiler.ProfilerToken;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.Entity;
import net.minecraft.world.World;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(World.class)
public abstract class WorldMixin {
    @Inject(
            method = "tickEntities",
            at = @At(
                    value = "INVOKE_STRING",
                    target = "Lnet/minecraft/util/profiler/Profiler;push(Ljava/lang/String;)V",
                    args = "ldc=global"
            )
    )
    private void startEntities(CallbackInfo ci, @Share("current") LocalRef<ProfilerToken> currentSection) {
        currentSection.set(CarpetProfiler.start_section((World) (Object) this, ProfiledPhase.ENTITY, TYPE.GENERAL));
    }

    @Inject(
            method = "tickEntities",
            at = @At(
                    value = "INVOKE_STRING",
                    target = "Lnet/minecraft/util/profiler/Profiler;swap(Ljava/lang/String;)V",
                    args = "ldc=blockEntities"
            )
    )
    private void swapBlockEntity(CallbackInfo ci, @Share("current") LocalRef<ProfilerToken> currentSection) {
        CarpetProfiler.end_current_section(currentSection.get());
        currentSection.set(CarpetProfiler.start_section((World) (Object) this, ProfiledPhase.BLOCK_ENTITY, TYPE.GENERAL));
    }

    @Inject(
            method = "tickEntities",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/util/profiler/Profiler;pop()V",
                    ordinal = 3
            )
    )
    private void endBlockEntity(CallbackInfo ci, @Share("current") LocalRef<ProfilerToken> currentSection) {
        CarpetProfiler.end_current_section(currentSection.get());
    }

    @Inject(
            method = "tickEntities",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/entity/Entity;getMount()Lnet/minecraft/entity/Entity;"
            )
    )
    private void startEntity(CallbackInfo ci, @Local Entity entity, @Share("entity") LocalRef<ProfilerToken> current) {
        current.set(CarpetProfiler.start_entity_section((World) (Object) this, entity, TYPE.ENTITY));
    }

    // targeting GOTO at the end of the loop
    @Inject(
            method = "tickEntities",
            slice = @Slice(
                    from = @At(
                            value = "INVOKE_STRING",
                            target = "Lnet/minecraft/util/profiler/Profiler;push(Ljava/lang/String;)V",
                            args = "ldc=remove"
                    ),
                    to = @At(
                            value = "CONSTANT",
                            args = "stringValue=blockEntities"
                    )
            ),
            at = @At(
                    value = "JUMP",
                    opcode = Opcodes.GOTO
            ),
            require = 1,
            allow = 1
    )
    private void stopEntity(CallbackInfo ci, @Share("entity") LocalRef<ProfilerToken> current) {
        CarpetProfiler.end_current_entity_section(current.get());
    }

    @Inject(
            method = "tickEntities",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/block/entity/BlockEntity;isRemoved()Z",
                    ordinal = 0
            )
    )
    private void startBlockEntity(CallbackInfo ci, @Local BlockEntity blockEntity, @Share("BlockEntity") LocalRef<ProfilerToken> current) {
        current.set(CarpetProfiler.start_block_entity_section((World) (Object) this, blockEntity, TYPE.TILEENTITY));
    }

    // targeting GOTO at the end of the loop
    @Inject(
            method = "tickEntities",
            slice = @Slice(
                    from = @At(
                            value = "INVOKE",
                            target = "Lnet/minecraft/world/chunk/WorldChunk;removeBlockEntity(Lnet/minecraft/util/math/BlockPos;)V"
                    ),
                    to = @At(
                            value = "CONSTANT",
                            args = "stringValue=pendingBlockEntities"
                    )
            ),
            at = @At(
                    value = "JUMP",
                    opcode = Opcodes.GOTO
            ),
            require = 1,
            allow = 1
    )
    private void stopBlockEntity(CallbackInfo ci, @Share("BlockEntity") LocalRef<ProfilerToken> current) {
        CarpetProfiler.end_current_entity_section(current.get());
    }
}
