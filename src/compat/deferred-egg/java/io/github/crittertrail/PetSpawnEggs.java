package io.github.crittertrail;

import java.util.function.Supplier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;

final class PetSpawnEggs {
    private PetSpawnEggs() {}

    static SpawnEggItem create(Supplier<EntityType<TrailPet>> type, int base, int spots, Item.Properties properties) {
        return new DeferredSpawnEggItem(type, base, spots, properties);
    }
}
