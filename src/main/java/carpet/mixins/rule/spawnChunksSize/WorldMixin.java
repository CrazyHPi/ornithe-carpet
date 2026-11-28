package carpet.mixins.rule.spawnChunksSize;

import carpet.CarpetSettings;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(World.class)
public abstract class WorldMixin {
    @ModifyConstant(
            method = "isSpawnChunk",
            constant = @Constant(intValue = 128)
    )
    private int spawnChunkSizePositive(int constant) {
        return CarpetSettings.spawnChunksSize * 16;
    }

    @ModifyConstant(
            method = "isSpawnChunk",
            constant = @Constant(intValue = -128)
    )
    private int spawnChunkSizeNegative(int constant) {
        return -CarpetSettings.spawnChunksSize * 16;
    }
}
