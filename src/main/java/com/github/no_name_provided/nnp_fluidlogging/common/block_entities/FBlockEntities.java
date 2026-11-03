package com.github.no_name_provided.nnp_fluidlogging.common.block_entities;

import com.github.no_name_provided.nnp_fluidlogging.common.blocks.FBlocks;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

import static com.github.no_name_provided.nnp_fluidlogging.NNP_Fluidlogging.MODID;

public class FBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, MODID);
    
    @SuppressWarnings("DataFlowIssue")
    public static final Supplier<BlockEntityType<FluidSaverBlockEntity>> FLUID_SAVER = BLOCK_ENTITY_TYPES.register(
            "fluid_saver",
            // BE type supplier
            () -> BlockEntityType.Builder.of(
                            // BE supplier
                            FluidSaverBlockEntity::new,
                            // Valid blocks
                            FBlocks.FLUID_SAVER.get()
                    )
                    // Passing null to bypass datafixer code
                    .build(null)
    );
    
    public static void register(IEventBus modBus) {
        BLOCK_ENTITY_TYPES.register(modBus);
    }
}
