package io.github.crittertrail;

import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.neoforged.bus.api.IEventBus;

final class CrabArmorPlatform {
    private static final ArmorMaterial SHELL = new ArmorMaterial(CrabArmor.DURABILITY, CrabArmor.defense(ArmorType::valueOf),
            CrabArmor.ENCHANTABILITY, SoundEvents.ARMOR_EQUIP_TURTLE, 0, 0, CrabArmor.REPAIR_ITEMS,
            ResourceKey.create(EquipmentAssets.ROOT_ID, PetCompat.id(CrabArmor.MATERIAL)));

    static Item create(CrabArmor piece, Item.Properties properties) {
        return new ArmorItem(SHELL, ArmorType.valueOf(piece.name()), properties);
    }

    static void register(IEventBus bus) {}

    private CrabArmorPlatform() {}
}
