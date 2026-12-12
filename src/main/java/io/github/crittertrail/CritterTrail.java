package io.github.crittertrail;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;

@Mod(CritterTrail.ID)
public final class CritterTrail {
    public static final String ID = "crittertrail";

    public CritterTrail(IEventBus bus) {
        PetRegistry.register(bus);
        SnakeVenom.register(bus);
        bus.addListener(CritterTrail::attributes);
        bus.addListener(CritterTrail::spawnPlacements);
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(ID, path);
    }

    private static void attributes(EntityAttributeCreationEvent event) {
        for (PetSpecies species : PetSpecies.values()) {
            event.put(PetRegistry.of(species).type().get(), PetPlatform.temptation(TrailPet.attributes(species)).build());
        }
    }

    private static void spawnPlacements(RegisterSpawnPlacementsEvent event) {
        for (PetSpecies species : PetSpecies.values()) {
            event.register(PetRegistry.of(species).type().get(), SpawnPlacementTypes.ON_GROUND,
                    Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                    (type, level, reason, pos, random) -> TrailPet.canSpawn(species, level, pos),
                    RegisterSpawnPlacementsEvent.Operation.REPLACE);
        }
    }
}
