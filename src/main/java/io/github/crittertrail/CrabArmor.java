package io.github.crittertrail;

import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

enum CrabArmor {
    HELMET(2), CHESTPLATE(5), LEGGINGS(4), BOOTS(1);

    static final String MATERIAL = "crab_shell";
    static final int DURABILITY = 12;
    static final int ENCHANTABILITY = 12;
    static final TagKey<Item> REPAIR_ITEMS = TagKey.create(Registries.ITEM, PetCompat.id("repairs_crab_armor"));

    final String id = "crab_" + name().toLowerCase(Locale.ROOT);
    final int defense;

    CrabArmor(int defense) {
        this.defense = defense;
    }

    static <T> Map<T, Integer> defense(Function<String, T> equipmentType) {
        return Stream.of(values()).collect(Collectors.toUnmodifiableMap(piece -> equipmentType.apply(piece.name()), piece -> piece.defense));
    }
}
