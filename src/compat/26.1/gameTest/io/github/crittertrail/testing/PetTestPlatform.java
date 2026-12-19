package io.github.crittertrail.testing;

import io.github.crittertrail.PetCompat;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.entity.monster.skeleton.Skeleton;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.control.LookControl;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;

/** Version-specific queries used by the shared server tests. */
final class PetTestPlatform {
    private PetTestPlatform() {}

    static EntityType<?> eggType(ServerLevel level, SpawnEggItem egg) {
        return egg.getType(new ItemStack(egg));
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

    static boolean isTagged(EntityType<?> type, TagKey<EntityType<?>> tag) {
        return type.getTags().anyMatch(tag::equals);
    }

    static <T extends RecipeInput> ItemStack assemble(Recipe<T> recipe, T input, ServerLevel level) {
        return recipe.assemble(input);
    }

    static void setInvulnerable(Entity entity, boolean invulnerable) {
        entity.setInvulnerable(invulnerable);
    }

    static ItemStack brew(ServerLevel level, ItemStack ingredient, ItemStack input) {
        return level.potionBrewing().mix(ingredient, input);
    }

    static Block wool(DyeColor color) {
        return switch (color) {
            case RED -> Blocks.RED_WOOL;
            case BLUE -> Blocks.BLUE_WOOL;
            default -> throw new IllegalArgumentException("Unsupported wool color: " + color);
        };
    }

    static EntityType<Zombie> zombie() {
        return EntityType.ZOMBIE;
    }

    static EntityType<Skeleton> skeleton() {
        return EntityType.SKELETON;
    }

    static EntityType<Chicken> chicken() {
        return EntityType.CHICKEN;
    }

    static double lookX(LookControl control) { return control.getWantedX(); }

    static double lookZ(LookControl control) { return control.getWantedZ(); }

    static ItemStack craftingRemainder(ItemStack stack) {
        var remainder = stack.getCraftingRemainder();
        return remainder == null ? ItemStack.EMPTY : remainder.create();
    }
}
