package com.github.no_name_provided.nnp_fluidlogging.common.block_entities;

import com.github.no_name_provided.nnp_fluidlogging.common.blocks.FluidSaverBlock;
import com.mojang.serialization.Codec;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.material.FluidState;

import javax.annotation.ParametersAreNonnullByDefault;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

@ParametersAreNonnullByDefault @MethodsReturnNonnullByDefault
public class FluidSaverBlockEntity extends BlockEntity {
    
    private boolean active;
    private HashMap<BlockPos, FluidState> states = new HashMap<>();
    // Use invalid direction as placeholder
    public Direction originalFacing = Direction.UP;
    public Direction newFacing = Direction.UP;
    
    public static Map<Integer, Rotation> ROTATION_FROM_ANGLE = Map.of(
            0, Rotation.NONE,
            // TODO: make sure the following two keys aren't swapped
            90, Rotation.CLOCKWISE_90,
            -90, Rotation.COUNTERCLOCKWISE_90,
            180, Rotation.CLOCKWISE_180
    );
    
    public static Codec<HashMap<BlockPos, FluidState>> FLUIDSTATE_HASHMAP_CODEC = Codec.unboundedMap(
            // Unbound map keys must begin with strings (or things built on them)
            Codec.STRING
                    .xmap(Long::parseLong, String::valueOf)
                    .xmap(BlockPos::of, BlockPos::asLong),
            FluidState.CODEC
            // Workaround for overzealous type validation; should probably find a more efficient solution
    ).xmap(HashMap::new, HashMap::new);
    
    public FluidSaverBlockEntity(BlockPos pos, BlockState blockState) {
        super(FBlockEntities.FLUID_SAVER.get(), pos, blockState);
    }
    
    public void addState(BlockPos pos, FluidState fluidState) {
        // We use relative coordinates here, since this structure can be placed elsewhere, rotated, etc.
        states.put(pos.offset(getBlockPos().immutable().multiply(-1)), fluidState);
    }
    
    /**
     * Apply the structures' rotation and mirroring to the BlockPositions of its FluidState map. This allows logging
     * information to move with the structure as it's placed.
     */
    public void updateBlockPosForPlacement() {
        // We buffer these settings in the BlockState, since passing the actual settings object through at structure
        // placement is problematic and trying to edit the BlockEntity before its properly loaded seems unwise
        StructurePlaceSettings relevantSettings = new StructurePlaceSettings()
                .setMirror(getBlockState().getValue(FluidSaverBlock.MIRROR))
                .setRotation(
                        // TODO: test this rotation logic
                        ROTATION_FROM_ANGLE.getOrDefault(
                                Math.round(newFacing.toYRot() - originalFacing.toYRot()),
                                Rotation.NONE
                        )
                        // We "lie" about the pivot, since we're rotating around our Fluid Saver
                        // rather than the structure center
                        // TODO account for mirroring about the "wrong" pivot
                ).setRotationPivot(getBlockPos());
        HashMap<BlockPos, FluidState> rotatedStates = new HashMap<>();
        for (Map.Entry<BlockPos, FluidState> entry : states.entrySet()) {
            rotatedStates.put(
                    StructureTemplate.calculateRelativePosition(relevantSettings, entry.getKey()),
                    entry.getValue());
        }
        states = rotatedStates;
    }
    
    /**
     * Make saved FluidStates rotate in the same manner as structure.
     */
    public void rotateStatesLegacy() {
        HashMap<BlockPos, FluidState> rotatedStates = new HashMap<>();
        for (Map.Entry<BlockPos, FluidState> entry : states.entrySet()) {
            
            // TODO: test this rotation logic
            rotatedStates.put(
                    entry.getKey().rotate(
                            ROTATION_FROM_ANGLE.getOrDefault(
                                    Math.round(newFacing.toYRot() - originalFacing.toYRot()),
                                    Rotation.NONE
                            )
                    ),
                    entry.getValue()
            );
        }
        states = rotatedStates;
    }
    
    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        setActive(tag.getBoolean("active"));
        states = FLUIDSTATE_HASHMAP_CODEC.decode(NbtOps.INSTANCE, tag.get("states")).getOrThrow().getFirst();
        originalFacing = Direction.CODEC.decode(NbtOps.INSTANCE, Objects.requireNonNull(tag.get("originalFacing"))).getOrThrow().getFirst();
        newFacing = Direction.CODEC.decode(NbtOps.INSTANCE, Objects.requireNonNull(tag.get("newFacing"))).getOrThrow().getFirst();
    }
    
    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putBoolean("active", active);
        tag.put("states", FLUIDSTATE_HASHMAP_CODEC.encodeStart(NbtOps.INSTANCE, new HashMap<>(states)).getOrThrow());
        tag.put("originalFacing", Direction.CODEC.encodeStart(NbtOps.INSTANCE, originalFacing).getOrThrow());
        tag.put("newFacing", Direction.CODEC.encodeStart(NbtOps.INSTANCE, newFacing).getOrThrow());
    }
    
    @Override public void onChunkUnloaded() {
        super.onChunkUnloaded();
    }
    
    @Override public void onLoad() {
        super.onLoad();
    }
    
    public boolean getActive() {
        
        return this.active;
    }
    
    public void setActive(boolean active) {
        this.active = active;
    }
    
    public HashMap<BlockPos, FluidState> getStates() {
        
        return states;
    }
    
    public void setStates(HashMap<BlockPos, FluidState> states) {
        this.states = states;
    }
    
}
