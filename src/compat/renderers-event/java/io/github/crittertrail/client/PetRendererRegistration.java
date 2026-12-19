package io.github.crittertrail.client;

import io.github.crittertrail.PetRegistry;
import io.github.crittertrail.PetSpecies;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

final class PetRendererRegistration {
    private PetRendererRegistration() {}

    static void register(IEventBus modBus) {
        modBus.addListener(PetRendererRegistration::renderers);
    }

    private static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        for (PetSpecies species : PetSpecies.values()) {
            event.registerEntityRenderer(PetRegistry.of(species).type().get(), context -> new PetRenderer(context, species));
        }
    }
}
