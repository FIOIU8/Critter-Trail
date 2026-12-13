package io.github.crittertrail.testing;

import io.github.crittertrail.TrailPet;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;

final class PetTestStorage {
    private PetTestStorage() {}

    static CompoundTag save(TrailPet pet) {
        var output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, pet.level().registryAccess());
        pet.addAdditionalSaveData(output);
        return output.buildResult();
    }

    static void load(TrailPet pet, CompoundTag tag) {
        pet.readAdditionalSaveData(TagValueInput.create(ProblemReporter.DISCARDING, pet.level().registryAccess(), tag));
    }
}
