package com.github.no_name_provided.nnp_fluidlogging.mixins.fluid_saver;

import com.github.no_name_provided.nnp_fluidlogging.common.attachments.FAttachments;
import com.github.no_name_provided.nnp_fluidlogging.common.attachments.FluidStates;
import com.github.no_name_provided.nnp_fluidlogging.common.block_entities.FluidSaverBlockEntity;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.logging.LogUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.material.FluidState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.HashMap;

@SuppressWarnings("SpellCheckingInspection")
@Mixin(StructureTemplate.class) // vanilla names have poor syntax
abstract class FFluidlogging_StructureTemplate {
    @Unique
    private HashMap<ChunkPos, FluidStates> nnp_f_fluidlogging$chunkMap = new HashMap<>();
    
    @Unique
    private boolean nnp_f_fluidlogging$alreadyContainsFluidSaver = false;
    
    @Inject(method = "fillFromWorld(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/Vec3i;ZLnet/minecraft/world/level/block/Block;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/entity/BlockEntity;saveWithId(Lnet/minecraft/core/HolderLookup$Provider;)Lnet/minecraft/nbt/CompoundTag;"))
    private void nnp_f_fluidlogging_fillFromWorld(Level level, BlockPos pos, Vec3i size, boolean withEntities, Block toIgnore, CallbackInfo ci, @Local(name = "blockpos1") BlockPos blockpos1, @Local(name = "blockpos2") BlockPos blockpos2, @Local(name = "blockentity") BlockEntity blockentity) {
        // Special case our blocks
//        if (!nnp_f_fluidlogging$alreadyContainsFluidSaver && blockentity instanceof FluidSaverBlockEntity be) {
        // For some reason, the flag was getting set elsewhere... is this not instanced per structure?
        if (blockentity instanceof FluidSaverBlockEntity be) {
            // Cache our data if it doesn't already exist
            for (BlockPos currentPos : BlockPos.betweenClosed(blockpos1, blockpos2)) {
                ChunkPos chunkPos = new ChunkPos(currentPos.immutable());
                if (!nnp_f_fluidlogging$chunkMap.containsKey(chunkPos)) {
                    LevelChunk chunk = level.getChunkAt(currentPos.immutable());
                    if (chunk.getPersistedStatus() == ChunkStatus.FULL) {
                        nnp_f_fluidlogging$chunkMap.put(chunkPos, chunk.getData(FAttachments.FLUID_STATES));
                    } else {
                        LogUtils.getLogger().error("Unable to save FluidState for chunk {} because it isn't loaded.", chunkPos);
                        // Fabricate empty data, so nothing downstream needs to check for existence
                        nnp_f_fluidlogging$chunkMap.put(chunkPos, new FluidStates(new HashMap<>(), new HashMap<>()));
                    }
                }
                // Store that data in our block entity and activate it *before* that entity is saved
                FluidState toStore = nnp_f_fluidlogging$chunkMap.get(new ChunkPos(currentPos.immutable())).get(currentPos.immutable());
                if (toStore != null) {
                    be.addState(currentPos.immutable(), toStore);
                }
            }
            nnp_f_fluidlogging$alreadyContainsFluidSaver = true;
            nnp_f_fluidlogging$chunkMap.clear();
            // Tell the BE to restore fluid states and remove itself next time it's loaded (when the structure generates)
            be.setActive(true);
        }
    }
}
