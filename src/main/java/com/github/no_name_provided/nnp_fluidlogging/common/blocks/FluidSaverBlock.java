package com.github.no_name_provided.nnp_fluidlogging.common.blocks;

import com.github.no_name_provided.nnp_fluidlogging.common.attachments.FAttachments;
import com.github.no_name_provided.nnp_fluidlogging.common.attachments.FluidStates;
import com.github.no_name_provided.nnp_fluidlogging.common.block_entities.FluidSaverBlockEntity;
import com.mojang.serialization.MapCodec;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.chunk.LevelChunk;
import org.jetbrains.annotations.Nullable;

import javax.annotation.ParametersAreNonnullByDefault;

import java.util.HashMap;

import static com.github.no_name_provided.nnp_fluidlogging.common.block_entities.FBlockEntities.FLUID_SAVER;

/**
 * The block used to create a BlockEntity which buffers fluid data for structures during worldgen (when attachments
 * aren't available). It has no other purpose.
 */
@ParametersAreNonnullByDefault @MethodsReturnNonnullByDefault
public class FluidSaverBlock extends BaseEntityBlock {
    public static MapCodec<FluidSaverBlock> CODEC = simpleCodec(FluidSaverBlock::new);
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    public static final EnumProperty<Mirror> MIRROR = EnumProperty.create("mirror", Mirror.class);
    
    public FluidSaverBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(MIRROR, Mirror.NONE));
    }
    
    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING).add(MIRROR);
    }
    
    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        
        return CODEC;
    }
    
    @Override
    protected RenderShape getRenderShape(BlockState state) {
        
        return RenderShape.MODEL;
    }
    
    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        
        return new FluidSaverBlockEntity(pos, state);
    }
    
    /**
     * Cribbed from AbstractFurnaceBlock#rotate. Used to rotate blocks with their containing structures. Tracking
     * rotation at the BlockState level provides an easy way to update the relative coordinates saved in the attached
     * BlockEntity.
     */
    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }
    
    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        
        return state.setValue(MIRROR, mirror);
    }
    
    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        
        // No need to tick on the client side - everything will be synced after the server data updates
        return level.isClientSide() ? null : createTickerHelper(type, FLUID_SAVER.get(), FluidSaverBlock::serverTick);
    }
    
    /**
     * Handle ticking on the server - we use this to wait for the chunk to load, populate the chunk attachment, and
     * remove the associated block. This gives us more flexibility/reliability than scheduling a runnable task.
     * <p>
     * Implements the BlockEntityTicker functional interface method.
     * </p>
     */
    public static void serverTick(Level level, BlockPos pos, BlockState state, FluidSaverBlockEntity be) {
        if (be.getActive()) {
            if (be.newFacing == Direction.UP) {
                // We cache this value, so we won't get confused if players use mods to rotate things as they're loading
                be.newFacing = state.getValue(FACING);
                // Handle rotation of FluidStates. Does not yet handle mirroring, and should perhaps be refactored to use
                // static methods in StructureTemplate.java
                be.updateBlockPosForPlacement();
            }
            // Use a shallow copy so we can remove entries while iterating
            for (BlockPos relativePos : new HashMap<>(be.getStates()).keySet()) {
                BlockPos currentPos = relativePos.offset(be.getBlockPos());
                if (level.isLoaded(currentPos)) {
                    LevelChunk chunk = level.getChunkAt(currentPos);
                    FluidStates states = chunk.getData(FAttachments.FLUID_STATES);
                    states.put(currentPos, be.getStates().get(relativePos));
                    chunk.syncData(FAttachments.FLUID_STATES);
                    // We can only do this because we're iterating over a copy
                    be.getStates().remove(relativePos);
                }
            }
            if (be.getStates().isEmpty()) {
                be.setActive(false);
            }
        } else if (be.originalFacing == Direction.UP) {
            be.originalFacing = state.getValue(FACING);
        }
    }
}
