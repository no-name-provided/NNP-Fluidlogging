package com.github.no_name_provided.nnp_fluidlogging.datagen.providers;

import com.github.no_name_provided.nnp_fluidlogging.common.blocks.FBlocks;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

import static com.github.no_name_provided.nnp_fluidlogging.NNP_Fluidlogging.MODID;

public class FItemModelProvider extends ItemModelProvider {
    public FItemModelProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, MODID, existingFileHelper);
    }
    
    @Override
    protected void registerModels() {
        this.simpleBlockItem(FBlocks.FLUID_SAVER.get());
    }
}
