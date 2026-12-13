package io.github.crittertrail;

import java.util.function.BooleanSupplier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

/** Adapts the vanilla attack entry point without duplicating pet behavior. */
abstract class PetEntityBase extends PetPersistence {
    PetEntityBase(EntityType<? extends TrailPet> type, Level level) {
        super(type, level);
    }

    protected abstract boolean petAttack(Entity target, BooleanSupplier vanillaDamage);

    @Override
    public final boolean doHurtTarget(Entity target) {
        return petAttack(target, () -> super.doHurtTarget(target));
    }

    public final boolean attackPetTarget(Entity target) {
        return !level().isClientSide() && doHurtTarget(target);
    }
}
