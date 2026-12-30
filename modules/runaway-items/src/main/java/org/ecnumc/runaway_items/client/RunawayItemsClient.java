package org.ecnumc.runaway_items.client;

import org.ecnumc.runaway_items.RunawayItems;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@Mod(value = RunawayItems.MODID, dist = Dist.CLIENT)
public final class RunawayItemsClient {
    public RunawayItemsClient(IEventBus modEventBus) {
        modEventBus.addListener(RunawayItemsClient::registerRenderers);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(RunawayItems.LOCKER_BLOCK_ENTITY.get(), LockerRenderer::new);
    }
}
