package dev.novinity.stringdupersreturn.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(FlowingFluid.class)
public abstract class FlowingFluidMixin {
    @WrapOperation(
            method = "spreadTo",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/LevelAccessor;destroyBlock(Lnet/minecraft/core/BlockPos;Z)Z"
            ),
            require = 1
    )
    private boolean restoreBreakOrder(LevelAccessor level, BlockPos pos, boolean drop, Operation<Boolean> original) {
        BlockState state = level.getBlockState(pos);
        if (state.is(Blocks.TRIPWIRE)) {
            Block.dropResources(state, level, pos, null);
            return true;
        }
        return original.call(level, pos, drop);
    }
}
