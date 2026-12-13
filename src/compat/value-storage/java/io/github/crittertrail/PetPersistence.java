package io.github.crittertrail;

import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

abstract class PetPersistence extends TamableAnimal {
    PetPersistence(EntityType<? extends TrailPet> type, Level level) { super(type, level); }

    abstract void writePetData(PetData.Output data);
    abstract void readPetData(PetData.Input data);
    abstract void setBondXp(int xp);

    @Override
    public final void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        writePetData(new PetData.Output() {
            public void putInt(String key, int value) { output.putInt(key, value); }
            public void putLong(String key, long value) { output.putLong(key, value); }
            public void putUuid(String key, UUID value) { output.store(key, UUIDUtil.CODEC, value); }
        });
    }

    @Override
    public final void readAdditionalSaveData(ValueInput input) {
        // Vanilla clamps saved health during loading; install the bond modifier first.
        setBondXp(input.getIntOr("BondXp", 0));
        super.readAdditionalSaveData(input);
        readPetData(new PetData.Input() {
            public int intOr(String key, int fallback) { return input.getIntOr(key, fallback); }
            public long longOrZero(String key) { return input.getLongOr(key, 0L); }
            public UUID uuidOrNull(String key) { return input.read(key, UUIDUtil.CODEC).orElse(null); }
        });
    }
}
