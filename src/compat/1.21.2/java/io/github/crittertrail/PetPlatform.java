package io.github.crittertrail;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ARGB;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;

final class PetPlatform {
    private PetPlatform() {}

    static EntityType<TrailPet> buildType(ResourceLocation id, EntityType.Builder<TrailPet> builder) {
        return builder.build(ResourceKey.create(Registries.ENTITY_TYPE, id));
    }

    static TrailPet createOffspring(EntityType<TrailPet> type, ServerLevel level) {
        return type.create(level, EntitySpawnReason.BREEDING);
    }

    static AttributeSupplier.Builder temptation(AttributeSupplier.Builder attributes) {
        // Preserve the 1.21.1 TemptGoal's 10-block range.
        return attributes.add(Attributes.TEMPT_RANGE, 10.0);
    }

    static int lerpColor(float progress, int from, int to) {
        return ARGB.lerp(progress, from, to);
    }
}
