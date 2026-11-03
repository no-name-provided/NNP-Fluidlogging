package com.github.no_name_provided.nnp_fluidlogging.common.items;

import com.github.no_name_provided.nnp_fluidlogging.common.blocks.FBlocks;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import static com.github.no_name_provided.nnp_fluidlogging.NNP_Fluidlogging.MODID;

public class FItems {
    public static DeferredRegister.Items ITEMS = DeferredRegister.createItems(MODID);
    
    public static DeferredHolder<Item, BlockItem> FLUID_SAVER = ITEMS.registerSimpleBlockItem(FBlocks.FLUID_SAVER);
    
    public static void register(IEventBus modBus) {
        ITEMS.register(modBus);
    }
}
