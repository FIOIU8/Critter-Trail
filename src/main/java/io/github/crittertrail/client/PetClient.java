package io.github.crittertrail.client;

import io.github.crittertrail.CritterTrail;
import io.github.crittertrail.PetCompat;
import io.github.crittertrail.PetRegistry;
import io.github.crittertrail.PetSpecies;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@Mod(value = CritterTrail.ID, dist = Dist.CLIENT)
public final class PetClient {
    // Subscribe explicitly: older loaders do not infer the mod event bus.
    public PetClient(IEventBus modBus) {
        modBus.addListener(PetClient::layers);
        modBus.addListener(PetClient::renderers);
    }

    static ModelLayerLocation layer(PetSpecies species) { return new ModelLayerLocation(PetCompat.id(species.id), "main"); }

    private static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        for (PetSpecies species : PetSpecies.values()) {
            event.registerLayerDefinition(layer(species), switch (species) {
                case CRAB -> PetMeshes::crab;
                case DEER -> PetMeshes::deer;
                case HAMSTER -> PetMeshes::hamster;
                case CHAMELEON -> PetMeshes::chameleon;
                case SNAKE -> PetMeshes::snake;
                case RED_PANDA -> PetMeshes::red_panda;
                case DEWBACK_SHREW -> PetMeshes::dewback_shrew;
                case KILNCREST_JERBOA -> PetMeshes::kilncrest_jerboa;
                case FROSTCLAW_BADGER -> PetMeshes::frostclaw_badger;
            });
        }
    }

    private static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        for (PetSpecies species : PetSpecies.values()) {
            event.registerEntityRenderer(PetRegistry.of(species).type().get(), context -> new PetRenderer(context, species));
        }
    }
}
