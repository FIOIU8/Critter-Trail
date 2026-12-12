package io.github.crittertrail.testing;

import io.github.crittertrail.CritterTrail;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.biome.Biome;

/** Version-specific queries used by the shared server tests. */
final class PetTestPlatform {
    private PetTestPlatform() {}

    static Biome biome(ServerLevel level, ResourceKey<Biome> key) {
        return level.registryAccess().lookupOrThrow(Registries.BIOME).getOrThrow(key).value();
    }

    static boolean hasRecipe(ServerLevel level, String path) {
        return level.getServer().getRecipeManager().byKey(ResourceKey.create(Registries.RECIPE, CritterTrail.id(path))).isPresent();
    }

    static ItemStack craftingRemainder(ItemStack stack) {
        return stack.getCraftingRemainder();
    }
}
