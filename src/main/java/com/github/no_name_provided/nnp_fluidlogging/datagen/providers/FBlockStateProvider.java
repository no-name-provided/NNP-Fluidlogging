package com.github.no_name_provided.nnp_fluidlogging.datagen.providers;

import com.github.no_name_provided.nnp_fluidlogging.common.blocks.FBlocks;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

import static com.github.no_name_provided.nnp_fluidlogging.NNP_Fluidlogging.MODID;

public class FBlockStateProvider extends BlockStateProvider {
    public FBlockStateProvider(PackOutput output, ExistingFileHelper exFileHelper) {
        super(output, MODID, exFileHelper);
    }
    
    @Override
    protected void registerStatesAndModels() {
//        horizontalBlock(FBlocks.FLUID_SAVER.get(), models().getExistingFile(FBlocks.FLUID_SAVER.getId()));
        getVariantBuilder(
                FBlocks.FLUID_SAVER.get())
                .forAllStates(
                        state -> ConfiguredModel.builder()
                                .modelFile(models().getExistingFile(FBlocks.FLUID_SAVER.getId()))
                                .build()
                );
    }
}
