package io.github.crittertrail;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.FastColor;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;

final class PetPlatform {
    private PetPlatform() {}

    static EntityType<TrailPet> buildType(ResourceLocation id, EntityType.Builder<TrailPet> builder) {
        return builder.build(id.toString());
    }

    static TrailPet createOffspring(EntityType<TrailPet> type, ServerLevel level) {
        return type.create(level);
    }

    static AttributeSupplier.Builder temptation(AttributeSupplier.Builder attributes) {
        return attributes;
    }

    static int lerpColor(float progress, int from, int to) {
        return FastColor.ARGB32.lerp(progress, from, to);
    }
}
