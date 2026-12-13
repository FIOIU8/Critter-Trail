package io.github.crittertrail;

import java.util.function.Consumer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

abstract class CareItemBase extends Item {
    CareItemBase(Properties properties) { super(properties); }

    abstract Component careTooltip();

    @Override
    public final void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                      Consumer<Component> lines, TooltipFlag flags) {
        lines.accept(careTooltip());
    }
}
