package com.github.no_name_provided.nnp_fluidlogging.mixins.update_shape_fixes;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.AbstractChestBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import javax.annotation.ParametersAreNonnullByDefault;
import java.util.function.Supplier;

import static com.github.no_name_provided.nnp_fluidlogging.common.helpers.MiscHelpers.fixScheduledFluidTick;

@Mixin(ChestBlock.class)
abstract class FFluidlogging_ChestBlock extends AbstractChestBlock<ChestBlockEntity> {
    
    protected FFluidlogging_ChestBlock(Properties properties, Supplier<BlockEntityType<? extends ChestBlockEntity>> blockEntityType) {
        super(properties, blockEntityType);
    }
    
    /**
     * Inject a non-avoidable call to #scheduleTick with the correct fluid.
     */
    @Inject(method = "updateShape(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/Direction;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/LevelAccessor;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;",
            at = @At(value = "HEAD"))
    private void nnp_f_fluidlogging_updateShape_fix_property_check(BlockState state, Direction facing, BlockState facingState, LevelAccessor level, BlockPos currentPos, BlockPos facingPos, CallbackInfoReturnable<BlockState> cir) {
        fixScheduledFluidTick(level, currentPos);
    }
    
    /**
     * We inject a corected tick in the head of this method. This is just to no-op on the vanilla #scheduleTick, if the
     * block's WATERLOGGED property happens to be true.
     *
     * @param level     The level the block is in.
     * @param pos       The position the block is in.
     * @param fluid     The fluid that should be ticked (usually the fluid contents of the block).
     * @param tickDelay The tick delay (usually fully specified by the fluid).
     */
    @Redirect(method = "updateShape(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/Direction;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/LevelAccessor;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/LevelAccessor;scheduleTick(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/material/Fluid;I)V"))
    private void nnp_f_fluidlogging_updateShape_suppress_vanilla_tick(LevelAccessor level, BlockPos pos, Fluid fluid, int tickDelay) {
    
    }
    
    /**
     * Inspired by LiquidBlock#neighborShanged. Since we're standardizing on NOT using WATERLOGGED = true for anything
     * other than vanilla waterlogged blocks, we need something other than a BlockState update to trigger another tick.
     * <p>
     * It's not obvious how Level#setBlock is doing it, so instead we're adding an override to #neigborChanged and using
     * Level#updateNeighborsAt to trigger the fluid update.
     * </p>
     */
    @Override @ParametersAreNonnullByDefault
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {
        Fluid trueFluid = level.getFluidState(pos).getType();
        level.scheduleTick(pos, trueFluid, trueFluid.getTickDelay(level));
    }
}
