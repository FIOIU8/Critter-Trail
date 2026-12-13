package io.github.crittertrail;

import java.util.UUID;
import net.minecraft.core.Holder;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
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
        pet.setOwnerReference(id == null ? null : new EntityReference<>(id));
    }

    static int intOr(CompoundTag tag, String key, int fallback) { return tag.getIntOr(key, fallback); }

    static long longOrZero(CompoundTag tag, String key) { return tag.getLongOr(key, 0L); }

    // UUIDUtil.CODEC uses the existing four-integer UUID format.
    static void putUuid(CompoundTag tag, String key, UUID id) { tag.store(key, UUIDUtil.CODEC, id); }

    static UUID uuidOrNull(CompoundTag tag, String key) { return tag.read(key, UUIDUtil.CODEC).orElse(null); }
}
