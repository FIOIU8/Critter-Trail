package io.github.crittertrail;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

abstract class CareItemBase extends Item {
    CareItemBase(Properties properties) { super(properties); }

    abstract Component careTooltip();

    @Override
    public final void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flags) {
        lines.add(careTooltip());
    }
}
