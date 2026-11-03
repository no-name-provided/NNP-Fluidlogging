package com.github.no_name_provided.nnp_fluidlogging.datagen.providers;

import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.client.model.generators.BlockModelBuilder;
import net.neoforged.neoforge.client.model.generators.BlockModelProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

import static com.github.no_name_provided.nnp_fluidlogging.NNP_Fluidlogging.MODID;

public class FBlockModelProvider extends BlockModelProvider {
    public FBlockModelProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, MODID, existingFileHelper);
    }
    
    @Override
    protected void registerModels() {
        BlockModelBuilder builder = withExistingParent("block/fluid_saver", mcLoc("block/dirt"));
    }
}
