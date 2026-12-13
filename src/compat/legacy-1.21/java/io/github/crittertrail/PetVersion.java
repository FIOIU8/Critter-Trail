package io.github.crittertrail;

import java.util.UUID;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;

final class PetVersion {
    static final Holder<MobEffect> NAUSEA = MobEffects.CONFUSION;

    private PetVersion() {}

    static UUID ownerId(TrailPet pet) { return pet.getOwnerUUID(); }

    static void setOwnerId(TrailPet pet, UUID id) { pet.setOwnerUUID(id); }

    static int intOr(CompoundTag tag, String key, int fallback) {
        return tag.contains(key, Tag.TAG_INT) ? tag.getInt(key) : fallback;
    }

    static long longOrZero(CompoundTag tag, String key) { return tag.getLong(key); }

    static void putUuid(CompoundTag tag, String key, UUID id) { tag.putUUID(key, id); }

    static UUID uuidOrNull(CompoundTag tag, String key) { return tag.hasUUID(key) ? tag.getUUID(key) : null; }
}
