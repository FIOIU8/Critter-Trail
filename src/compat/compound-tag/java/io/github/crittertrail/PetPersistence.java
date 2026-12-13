package io.github.crittertrail;

import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.level.Level;

abstract class PetPersistence extends TamableAnimal {
    PetPersistence(EntityType<? extends TrailPet> type, Level level) { super(type, level); }

    abstract void writePetData(PetData.Output data);
    abstract void readPetData(PetData.Input data);
    abstract void setBondXp(int xp);

    @Override
    public final void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        writePetData(new PetData.Output() {
            public void putInt(String key, int value) { tag.putInt(key, value); }
            public void putLong(String key, long value) { tag.putLong(key, value); }
            public void putUuid(String key, UUID value) { PetVersion.putUuid(tag, key, value); }
        });
    }

    @Override
    public final void readAdditionalSaveData(CompoundTag tag) {
        // Vanilla clamps saved health during loading; install the bond modifier first.
        setBondXp(PetVersion.intOr(tag, "BondXp", 0));
        super.readAdditionalSaveData(tag);
        readPetData(new PetData.Input() {
            public int intOr(String key, int fallback) { return PetVersion.intOr(tag, key, fallback); }
            public long longOrZero(String key) { return PetVersion.longOrZero(tag, key); }
            public UUID uuidOrNull(String key) { return PetVersion.uuidOrNull(tag, key); }
        });
    }
}
