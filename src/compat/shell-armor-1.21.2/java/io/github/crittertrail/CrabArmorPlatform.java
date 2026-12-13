package io.github.crittertrail;

import net.minecraft.core.component.DataComponents;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.Equippable;
import net.neoforged.bus.api.IEventBus;

final class CrabArmorPlatform {
    static Item create(CrabArmor piece, Item.Properties properties) {
        var type = ArmorType.valueOf(piece.name());
        var slot = type.getSlot();
        // 1.21.2 freezes item tags before custom repair tags have been bound.
        return new Item(properties.durability(type.getDurability(CrabArmor.DURABILITY))
                .enchantable(CrabArmor.ENCHANTABILITY)
                .repairable(PetRegistry.CRAB_SHELL.get())
                .attributes(ItemAttributeModifiers.builder().add(Attributes.ARMOR,
                        new AttributeModifier(PetCompat.id(piece.id), piece.defense, AttributeModifier.Operation.ADD_VALUE),
                        EquipmentSlotGroup.bySlot(slot)).build())
                .component(DataComponents.EQUIPPABLE, Equippable.builder(slot)
                        .setEquipSound(SoundEvents.ARMOR_EQUIP_TURTLE).setModel(PetCompat.id(CrabArmor.MATERIAL)).build()));
    }

    static void register(IEventBus bus) {}

    private CrabArmorPlatform() {}
}
