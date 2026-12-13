package io.github.crittertrail.testing;

import io.github.crittertrail.TrailPet;
import net.minecraft.nbt.CompoundTag;

final class PetTestStorage {
    private PetTestStorage() {}

    static CompoundTag save(TrailPet pet) {
        var tag = new CompoundTag();
        pet.addAdditionalSaveData(tag);
        return tag;
    }

    static void load(TrailPet pet, CompoundTag tag) { pet.readAdditionalSaveData(tag); }
}
