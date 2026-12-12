package io.github.crittertrail;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

public final class CareItem extends Item {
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
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flags) {
        lines.add(Component.translatable("tooltip.crittertrail." + kind.key,
                Component.translatable("entity.crittertrail." + species.id)).withStyle(ChatFormatting.GRAY));
    }
}
