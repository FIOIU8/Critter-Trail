package io.github.crittertrail.testing;

import java.util.List;
import java.util.function.Consumer;
import net.minecraft.gametest.framework.GameTestHelper;

record PetTestCases(String id, int timeout, Consumer<GameTestHelper> run) {
    static final List<PetTestCases> ALL = List.of(
            new PetTestCases("care_and_ownership", 100, PetGameTests::careAndOwnership),
            new PetTestCases("save_and_breed", 180, PetGameTests::saveAndBreed),
            new PetTestCases("load_legacy_trust", 100, PetGameTests::loadLegacyTrust),
            new PetTestCases("recipes_and_habitats", 100, PetGameTests::recipesAndHabitats),
            new PetTestCases("animal_death_drops", 100, PetGameTests::animalDeathDrops),
            new PetTestCases("protected_animals_no_rewards", 100, PetGameTests::protectedAnimalsNoRewards),
            new PetTestCases("jerboa_death_rewards", 100, PetGameTests::jerboaDeathRewards),
            new PetTestCases("red_panda_scout", 100, PetGameTests::redPandaScout),
            new PetTestCases("shrew_tends_crops", 100, PetGameTests::shrewTendsCrops),
            new PetTestCases("jerboa_fires_bricks", 100, PetGameTests::jerboaFiresBricks),
            new PetTestCases("badger_packs_snow", 100, PetGameTests::badgerPacksSnow),
            new PetTestCases("crab_cooking", 100, PetGameTests::crabCooking),
            new PetTestCases("crab_armor", 100, PetGameTests::crabArmor),
            new PetTestCases("chameleon_matches_surface", 100, PetGameTests::chameleonMatchesSurface),
            new PetTestCases("chameleon_distinguishes_leaves", 100, PetGameTests::chameleonDistinguishesLeaves),
            new PetTestCases("collect_venom_and_save_cooldown", 100, PetGameTests::collectVenomAndSaveCooldown),
            new PetTestCases("snake_bite_and_breathing", 230, PetGameTests::snakeBiteAndBreathing),
            new PetTestCases("brew_snake_venom", 100, PetGameTests::brewSnakeVenom));
}
