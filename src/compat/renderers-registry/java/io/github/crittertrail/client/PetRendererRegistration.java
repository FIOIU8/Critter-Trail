package io.github.crittertrail.client;

import io.github.crittertrail.CritterTrail;
import io.github.crittertrail.PetRegistry;
import io.github.crittertrail.PetSpecies;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.registries.DependentDeferredRegister;

final class PetRendererRegistration {
    private PetRendererRegistration() {}

    static void register(IEventBus modBus) {
        var renderers = DependentDeferredRegister.createEntityRenderers(CritterTrail.ID);
        renderers.register(modBus);
        for (PetSpecies species : PetSpecies.values()) {
            renderers.registerRenderer(PetRegistry.of(species).type(), context -> new PetRenderer(context, species));
        }
    }
}
