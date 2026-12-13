package io.github.crittertrail;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;

/** Chooses an environment color on the server; clients only blend between tracked colors. */
final class Camouflage {
    static final int DEFAULT = 0xFF8FC761;
    static final int SAMPLE_TICKS = 10;
    static final int FADE_TICKS = 24;

    private Camouflage() {}

    static int sample(Level level, BlockPos position, BlockPos support, boolean inWater) {
        Biome biome = level.getBiome(position).value();
        BlockState surface = level.getBlockState(support);
        MapColor map = surface.getMapColor(level, support);
        int color;
        if (inWater || map == MapColor.WATER) color = biome.getWaterColor();
        else if (surface.is(BlockTags.LEAVES)) color = foliageColor(biome, surface);
        else if (map == MapColor.GRASS || map == MapColor.PLANT || map == MapColor.NONE) {
            color = PetCompat.grassColor(biome, position, () -> climateColor(biome));
        }
        else if (surface.is(Blocks.SNOW) || surface.is(Blocks.SNOW_BLOCK) || surface.is(Blocks.POWDER_SNOW)) color = 0xBDDCE8;
        else color = map.col;
        // Keep dark surfaces readable without changing their relative RGB channels.
        return PetPlatform.lerpColor(.21F, color | 0xFF000000, 0xFFF4F4F4);
    }

    private static int foliageColor(Biome biome, BlockState surface) {
        // Vanilla's fixed leaf tints are the same across targets, but its accessors are not.
        if (surface.is(Blocks.SPRUCE_LEAVES)) return 0xFF619961;
        if (surface.is(Blocks.BIRCH_LEAVES)) return 0xFF80A755;
        if (surface.is(Blocks.MANGROVE_LEAVES)) return 0xFF92C648;
        return PetCompat.foliageColor(biome,
                () -> PetPlatform.lerpColor(.32F, climateColor(biome), 0xFF255B24));
    }

    private static int climateColor(Biome biome) {
        // Vanilla's grass and foliage texture lookup tables are only loaded by the client.
        // Use a small palette keyed by biome climate so dedicated servers choose the same colors.
        var climate = biome.getModifiedClimateSettings();
        float warmth = Mth.clamp(climate.temperature(), 0F, 1F);
        float moisture = Mth.clamp(climate.downfall(), 0F, 1F);
        int fertile = PetPlatform.lerpColor(warmth, 0xFF83B78A, 0xFF59B33A);
        return PetPlatform.lerpColor(moisture, 0xFFC1B76A, fertile);
    }

    static int blend(float elapsedTicks, int from, int to) {
        float t = Mth.clamp(elapsedTicks / FADE_TICKS, 0F, 1F);
        return PetPlatform.lerpColor(t * t * (3F - 2F * t), from, to);
    }
}
