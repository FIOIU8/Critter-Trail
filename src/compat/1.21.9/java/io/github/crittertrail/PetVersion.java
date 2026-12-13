package io.github.crittertrail;

import java.util.UUID;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityReference;

final class PetVersion {
    static final Holder<MobEffect> NAUSEA = MobEffects.NAUSEA;

    private PetVersion() {}

    static UUID ownerId(TrailPet pet) {
        var owner = pet.getOwnerReference();
        return owner == null ? null : owner.getUUID();
    }

    static void setOwnerId(TrailPet pet, UUID id) {
        pet.setOwnerReference(id == null ? null : EntityReference.of(id));
    }
}
