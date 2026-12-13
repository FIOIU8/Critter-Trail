package io.github.crittertrail;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

public final class CareItem extends CareItemBase {
    enum Kind {
        TREAT("treat"), MEAL("meal"), TOY("toy");
        final String key;
        Kind(String key) { this.key = key; }
    }

    final PetSpecies species;
    final Kind kind;

    CareItem(PetSpecies species, Kind kind, Properties properties) {
        super(properties);
        this.species = species;
        this.kind = kind;
    }

    @Override
    Component careTooltip() {
        return Component.translatable("tooltip.crittertrail." + kind.key,
                Component.translatable("entity.crittertrail." + species.id)).withStyle(ChatFormatting.GRAY);
    }
}
