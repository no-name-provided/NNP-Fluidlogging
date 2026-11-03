package com.github.no_name_provided.nnp_fluidlogging.datagen;

import com.github.no_name_provided.nnp_fluidlogging.datagen.providers.FBlockModelProvider;
import com.github.no_name_provided.nnp_fluidlogging.datagen.providers.FBlockStateProvider;
import com.github.no_name_provided.nnp_fluidlogging.datagen.providers.FDataMapProvider;
import com.github.no_name_provided.nnp_fluidlogging.datagen.providers.FItemModelProvider;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.data.event.GatherDataEvent;

@EventBusSubscriber
public class Generators {
    
    @SubscribeEvent
    static void onGatherData(GatherDataEvent event) {
        event.addProvider(new FBlockModelProvider(event.getGenerator().getPackOutput(), event.getExistingFileHelper()));
        event.addProvider(new FBlockStateProvider(event.getGenerator().getPackOutput(), event.getExistingFileHelper()));
        event.addProvider(new FItemModelProvider(event.getGenerator().getPackOutput(), event.getExistingFileHelper()));
        event.createProvider(FDataMapProvider::new);
    }
}
