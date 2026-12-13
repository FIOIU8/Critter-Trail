package io.github.crittertrail.testing;

import io.github.crittertrail.PetCompat;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.biome.Biome;

/** Version-specific queries used by the shared server tests. */
final class PetTestPlatform {
    private PetTestPlatform() {}

    static EntityType<?> eggType(ServerLevel level, SpawnEggItem egg) {
        return egg.getType(level.registryAccess(), new ItemStack(egg));
    }

    static Biome biome(ServerLevel level, ResourceKey<Biome> key) {
        return level.registryAccess().lookupOrThrow(Registries.BIOME).getOrThrow(key).value();
    }

    static boolean hasSpawn(ServerLevel level, ResourceKey<Biome> key, EntityType<?> type) {
        return biome(level, key).getMobSettings().getMobs(MobCategory.CREATURE).unwrap().stream()
                .anyMatch(spawn -> spawn.value().type() == type);
    }

    static boolean hasRecipe(ServerLevel level, String path) {
        return recipe(level, path) != null;
    }

    static Recipe<?> recipe(ServerLevel level, String path) {
        return level.getServer().getRecipeManager().byKey(ResourceKey.create(Registries.RECIPE, PetCompat.id(path))).map(holder -> holder.value()).orElse(null);
    }

    static boolean canRepair(ItemStack armor, ItemStack material) {
        return armor.isValidRepairItem(material);
    }

    static ItemStack craftingRemainder(ItemStack stack) {
        return stack.getCraftingRemainder();
    }
}
