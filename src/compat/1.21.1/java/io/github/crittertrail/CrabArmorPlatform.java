package io.github.crittertrail;

import java.util.List;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

final class CrabArmorPlatform {
    private static final DeferredRegister<ArmorMaterial> MATERIALS = DeferredRegister.create(Registries.ARMOR_MATERIAL, CritterTrail.ID);
    private static final DeferredHolder<ArmorMaterial, ArmorMaterial> SHELL = MATERIALS.register(CrabArmor.MATERIAL,
            id -> new ArmorMaterial(CrabArmor.defense(ArmorItem.Type::valueOf), CrabArmor.ENCHANTABILITY,
                    SoundEvents.ARMOR_EQUIP_TURTLE, () -> Ingredient.of(CrabArmor.REPAIR_ITEMS),
                    List.of(new ArmorMaterial.Layer(id)), 0, 0));

    static Item create(CrabArmor piece, Item.Properties properties) {
        ArmorItem.Type type = ArmorItem.Type.valueOf(piece.name());
        return new ArmorItem(SHELL, type, properties.durability(type.getDurability(CrabArmor.DURABILITY)));
    }

    static void register(IEventBus bus) { MATERIALS.register(bus); }

    private CrabArmorPlatform() {}
}
