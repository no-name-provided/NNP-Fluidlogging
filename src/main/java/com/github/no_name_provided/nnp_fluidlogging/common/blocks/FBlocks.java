package com.github.no_name_provided.nnp_fluidlogging.common.blocks;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import static com.github.no_name_provided.nnp_fluidlogging.NNP_Fluidlogging.MODID;

public class FBlocks {
    public static DeferredRegister<Block> BLOCKS = DeferredRegister.create(Registries.BLOCK, MODID);
    
    public static DeferredHolder<Block, Block> FLUID_SAVER = BLOCKS.register(
            "fluid_saver",
            loc -> new FluidSaverBlock(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.DIRT)
            )
    );
    
    public static void register(IEventBus modBus) {
        BLOCKS.register(modBus);
    }
}
