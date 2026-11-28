package carpet.mixins.rule.ignoreEntityWhenPlacing;

import carpet.CarpetSettings;
import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(World.class)
public abstract class WorldMixin implements WorldView {
    @Definition(id = "box", local = @Local(type = Box.class))
    @Definition(id = "EMPTY_BLOCK_SHAPE", field = "Lnet/minecraft/block/Block;EMPTY_BLOCK_SHAPE:Lnet/minecraft/util/math/Box;")
    @Expression("box != EMPTY_BLOCK_SHAPE")
    @ModifyExpressionValue(method = "canPlace", at = @At("MIXINEXTRAS:EXPRESSION"))
    private boolean ignoreEntityWhenPlacing(boolean original) {
        return !CarpetSettings.ignoreEntityWhenPlacing && original;
    }

}
