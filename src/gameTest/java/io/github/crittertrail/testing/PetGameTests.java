package io.github.crittertrail.testing;

import static io.github.crittertrail.testing.PetTestRegistration.assertTrue;

import io.github.crittertrail.Bond;
import io.github.crittertrail.PetRegistry;
import io.github.crittertrail.PetSpecies;
import io.github.crittertrail.SnakeVenom;
import io.github.crittertrail.TrailPet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntArrayTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;

final class PetGameTests {
    static void careAndOwnership(GameTestHelper test) {
        Player owner = test.makeMockPlayer(GameType.SURVIVAL);
        Player visitor = test.makeMockPlayer(GameType.SURVIVAL);
        for (PetSpecies species : PetSpecies.values()) {
            TrailPet pet = spawn(test, species, 2 + species.ordinal());
            var kit = PetRegistry.of(species);
            var otherKit = PetRegistry.of(PetSpecies.values()[(species.ordinal() + 1) % PetSpecies.values().length]);
            ItemStack wrong = new ItemStack(otherKit.treat().get());
            use(pet, owner, wrong);
            assertTrue(test, wrong.getCount() == 1 && !pet.isTame(), "Wrong species item was accepted");
            ItemStack treats = new ItemStack(kit.treat().get(), 6);
            use(pet, owner, treats);
            use(pet, owner, treats);
            assertTrue(test, !pet.isTame(), "Tamed in less than three feeds");
            use(pet, owner, treats);
            assertTrue(test, owner.getUUID().equals(pet.keeperId()) && treats.getCount() == 3, "Taming failed for " + species);

            use(pet, visitor, treats);
            use(pet, visitor, ItemStack.EMPTY);
            assertTrue(test, treats.getCount() == 3 && pet.bondXp() == 0 && !pet.isOrderedToSit(), "Visitor changed pet state");
            use(pet, owner, ItemStack.EMPTY);
            assertTrue(test, pet.isOrderedToSit(), "Owner could not order stay");
            use(pet, owner, ItemStack.EMPTY);
            assertTrue(test, !pet.isOrderedToSit(), "Owner could not resume follow");

            pet.setHealth(pet.getMaxHealth() - 4);
            use(pet, owner, treats);
            use(pet, owner, treats);
            var toy = new ItemStack(kit.toy().get());
            use(pet, owner, toy);
            use(pet, owner, toy);
            assertTrue(test, pet.bondXp() == 13 && treats.getCount() == 2 && toy.getDamageValue() == 1, "Cooldown or XP mismatch");
            assertTrue(test, pet.getHealth() == pet.getMaxHealth() - 1, "Treat failed to heal");
        }
        test.succeed();
    }

    static void saveAndBreed(GameTestHelper test) {
        Player owner = test.makeMockPlayer(GameType.SURVIVAL);
        Player visitor = test.makeMockPlayer(GameType.SURVIVAL);
        TrailPet first = spawn(test, PetSpecies.DEER, 3);
        TrailPet second = spawn(test, PetSpecies.DEER, 4);
        TrailPet other = spawn(test, PetSpecies.DEER, 6);
        first.tame(owner);
        first.setOrderedToSit(true);
        CompoundTag data = PetTestStorage.save(first);
        data.putInt("BondXp", Bond.MAX_XP);
        data.putFloat("Health", 24F);
        data.putLong("TreatReady", test.getLevel().getGameTime() + Bond.TREAT_INTERVAL);
        PetTestStorage.load(first, data);
        assertTrue(test, first.bondLevel() == 5 && first.getMaxHealth() == 26F && first.getHealth() == 24F, "Rank or health not loaded");
        assertTrue(test, owner.getUUID().equals(first.keeperId()) && first.isOrderedToSit(), "Owner or stay not loaded");
        var kit = PetRegistry.of(PetSpecies.DEER);
        ItemStack treat = new ItemStack(kit.treat().get());
        use(first, owner, treat);
        assertTrue(test, treat.getCount() == 1, "Cooldown did not survive load");

        var meal = new ItemStack(kit.meal().get(), 4);
        use(first, owner, meal);
        second.tame(owner);
        use(second, owner, meal);
        assertTrue(test, meal.getCount() == 4, "Meal accepted without the required age, stance and bond");
        data.putInt("BondXp", 15);
        data.putBoolean("Sitting", false);
        PetTestStorage.load(first, data);
        PetTestStorage.load(second, data);
        PetTestStorage.load(other, data);
        other.tame(visitor);
        use(first, owner, meal);
        use(second, owner, meal);
        use(other, visitor, meal);
        assertTrue(test, meal.getCount() == 1 && first.canMate(second) && !first.canMate(other), "Breeding eligibility mismatch");
        test.succeedWhen(() -> {
            var babies = test.getLevel().getEntitiesOfClass(TrailPet.class, first.getBoundingBox().inflate(8),
                    pet -> pet.species() == PetSpecies.DEER && pet.isBaby());
            assertTrue(test, babies.size() == 1, "Expected one deer offspring; age=" + first.getAge() + "/" + second.getAge()
                    + ", ticks=" + first.tickCount + "/" + second.tickCount + ", distance=" + first.distanceTo(second)
                    + ", love=" + first.isInLove() + "/" + second.isInLove() + ", y=" + first.getY()
                    + ", sitting=" + first.isInSittingPose() + ", babies=" + babies.size());
            TrailPet child = babies.getFirst();
            assertTrue(test, owner.getUUID().equals(child.keeperId()) && child.bondLevel() == 1, "Incorrect offspring ownership or starting bond");
        });
    }

    static void loadLegacyTrust(GameTestHelper test) {
        Player keeper = test.makeMockPlayer(GameType.SURVIVAL);
        TrailPet pet = spawn(test, PetSpecies.HAMSTER, 3);
        var saved = new CompoundTag();
        var oldUuidTag = new IntArrayTag(UUIDUtil.uuidToIntArray(keeper.getUUID()));
        saved.put("TrustCandidate", oldUuidTag);
        saved.putInt("Trust", Bond.TRUST_REQUIRED - 1);
        PetTestStorage.load(pet, saved);

        var resaved = PetTestStorage.save(pet);
        assertTrue(test, oldUuidTag.equals(resaved.get("TrustCandidate")), "Legacy trust UUID encoding changed");
        use(pet, keeper, new ItemStack(PetRegistry.of(PetSpecies.HAMSTER).treat().get()));
        assertTrue(test, pet.isTame() && keeper.getUUID().equals(pet.keeperId()),
                "A pet with legacy trust data did not tame after its final treat");
        test.succeed();
    }

    static void recipesAndHabitats(GameTestHelper test) {
        for (PetSpecies species : PetSpecies.values()) {
            var habitat = switch (species) {
                case CRAB -> Biomes.BEACH;
                case DEER -> Biomes.FOREST;
                case HAMSTER -> Biomes.PLAINS;
                case CHAMELEON -> Biomes.JUNGLE;
                case SNAKE -> Biomes.SAVANNA;
            };
            var entry = PetRegistry.of(species);
            var type = entry.type().get();
            var egg = entry.egg().get();
            assertTrue(test, PetTestPlatform.eggType(test.getLevel(), egg) == type, "Wrong spawn egg entity: " + species);
            assertTrue(test, PetTestPlatform.hasSpawn(test.getLevel(), habitat, type),
                    "Missing natural spawning: " + species);
            for (String item : new String[]{species.treat, species.meal, species.toy}) {
                assertTrue(test, PetTestPlatform.hasRecipe(test.getLevel(), item),
                        "Missing recipe: " + item);
            }
        }
        test.succeed();
    }

    static void chameleonMatchesSurface(GameTestHelper test) {
        var support = new BlockPos(3, 1, 3);
        test.setBlock(support, Blocks.GRASS_BLOCK);
        TrailPet pet = spawn(test, PetSpecies.CHAMELEON, 3);
        pet.removeFreeWill();
        int defaultColor = pet.camouflageTarget();
        TrailPet hamster = spawn(test, PetSpecies.HAMSTER, 5);
        int hamsterColor = hamster.camouflageTarget();
        test.runAfterDelay(18, () -> {
            int grass = pet.camouflageTarget();
            assertTrue(test, grass != defaultColor && channel(grass, 8) > channel(grass, 16) && channel(grass, 8) > channel(grass, 0),
                    "Chameleon was not green on grass: " + Integer.toHexString(grass));
            test.setBlock(support, Blocks.RED_WOOL);
        });
        test.runAfterDelay(36, () -> {
            int red = pet.camouflageTarget();
            assertTrue(test, channel(red, 16) > channel(red, 0) + 70, "Chameleon was not red on red wool: " + Integer.toHexString(red));
            test.setBlock(support, Blocks.BLUE_WOOL);
        });
        test.runAfterDelay(54, () -> {
            int blue = pet.camouflageTarget();
            assertTrue(test, channel(blue, 0) > channel(blue, 16) + 70 && channel(blue, 24) == 255,
                    "Chameleon was not opaque blue on blue wool: " + Integer.toHexString(blue));
            CompoundTag data = PetTestStorage.save(pet);
            TrailPet loaded = spawn(test, PetSpecies.CHAMELEON, 7);
            PetTestStorage.load(loaded, data);
            assertTrue(test, loaded.camouflageTarget() == blue, "Chameleon color did not survive load");
            assertTrue(test, hamster.camouflageTarget() == hamsterColor, "Camouflage changed a hamster's color");
            test.succeed();
        });
    }

    static void chameleonDistinguishesLeaves(GameTestHelper test) {
        var support = new BlockPos(3, 1, 3);
        test.setBlock(support, Blocks.SPRUCE_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true));
        TrailPet pet = spawn(test, PetSpecies.CHAMELEON, 3);
        pet.removeFreeWill();
        int[] colors = new int[3];
        test.runAfterDelay(18, () -> {
            colors[0] = pet.camouflageTarget();
            test.setBlock(support, Blocks.BIRCH_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true));
        });
        test.runAfterDelay(36, () -> {
            colors[1] = pet.camouflageTarget();
            test.setBlock(support, Blocks.MANGROVE_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true));
        });
        test.runAfterDelay(54, () -> {
            colors[2] = pet.camouflageTarget();
            assertTrue(test, channel(colors[0], 8) < channel(colors[1], 8) && channel(colors[1], 8) < channel(colors[2], 8),
                    "Expected progressively brighter greens on spruce, birch, and mangrove leaves: %08x, %08x, %08x"
                            .formatted(colors[0], colors[1], colors[2]));
            test.succeed();
        });
    }

    static void collectVenomAndSaveCooldown(GameTestHelper test) {
        TrailPet snake = spawn(test, PetSpecies.SNAKE, 3);
        Player owner = test.makeMockPlayer(GameType.SURVIVAL);
        Player visitor = test.makeMockPlayer(GameType.SURVIVAL);
        owner.setShiftKeyDown(true);
        visitor.setShiftKeyDown(true);
        use(snake, owner, new ItemStack(Items.GLASS_BOTTLE));
        assertTrue(test, owner.getMainHandItem().is(Items.GLASS_BOTTLE), "Collected from a wild snake");
        snake.tame(owner);
        use(snake, visitor, new ItemStack(Items.GLASS_BOTTLE));
        assertTrue(test, visitor.getMainHandItem().is(Items.GLASS_BOTTLE), "A visitor collected the owner's venom");
        snake.setAge(-1200);
        use(snake, owner, new ItemStack(Items.GLASS_BOTTLE));
        assertTrue(test, owner.getMainHandItem().is(Items.GLASS_BOTTLE), "Collected from a juvenile snake");
        snake.setAge(0);
        owner.setShiftKeyDown(false);
        use(snake, owner, new ItemStack(Items.GLASS_BOTTLE));
        assertTrue(test, owner.getMainHandItem().is(Items.GLASS_BOTTLE), "Collected without sneaking");
        owner.setShiftKeyDown(true);
        owner.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        owner.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.GLASS_BOTTLE));
        assertTrue(test, !snake.mobInteract(owner, InteractionHand.MAIN_HAND).consumesAction(), "Empty hand blocked the bottle in the offhand");
        snake.mobInteract(owner, InteractionHand.OFF_HAND);
        assertTrue(test, owner.getOffhandItem().is(PetRegistry.SNAKE_VENOM.get()), "Bottle was not exchanged for a venom vial");
        CompoundTag data = PetTestStorage.save(snake);
        TrailPet loaded = spawn(test, PetSpecies.SNAKE, 5);
        PetTestStorage.load(loaded, data);
        use(loaded, owner, new ItemStack(Items.GLASS_BOTTLE));
        assertTrue(test, owner.getMainHandItem().is(Items.GLASS_BOTTLE), "Venom cooldown was lost on reload");
        data.putLong("VenomReady", test.getLevel().getGameTime());
        PetTestStorage.load(loaded, data);
        use(loaded, owner, new ItemStack(Items.GLASS_BOTTLE, 2));
        assertTrue(test, owner.getMainHandItem().is(Items.GLASS_BOTTLE) && owner.getMainHandItem().getCount() == 1
                && owner.getInventory().contains(new ItemStack(PetRegistry.SNAKE_VENOM.get())), "Expired cooldown or stacked-bottle exchange failed");
        TrailPet creativeSnake = spawn(test, PetSpecies.SNAKE, 7);
        Player creativeOwner = test.makeMockPlayer(GameType.CREATIVE);
        GameType.CREATIVE.updatePlayerAbilities(creativeOwner.getAbilities());
        creativeSnake.tame(creativeOwner);
        creativeOwner.setShiftKeyDown(true);
        use(creativeSnake, creativeOwner, new ItemStack(Items.GLASS_BOTTLE));
        assertTrue(test, creativeOwner.getMainHandItem().is(Items.GLASS_BOTTLE)
                && creativeOwner.getInventory().contains(new ItemStack(PetRegistry.SNAKE_VENOM.get())),
                "Creative collection must preserve the glass bottle and add a venom vial to the inventory");
        test.succeed();
    }

    static void snakeBiteAndBreathing(GameTestHelper test) {
        TrailPet snake = spawn(test, PetSpecies.SNAKE, 3);
        TrailPet victim = spawn(test, PetSpecies.DEER, 4);
        snake.removeFreeWill();
        victim.removeFreeWill();
        double initialSpeed = victim.getAttributeValue(Attributes.MOVEMENT_SPEED);
        victim.setInvulnerable(true);
        assertTrue(test, !snake.attackPetTarget(victim) && !victim.hasEffect(SnakeVenom.NEUROVENOM), "A rejected hit injected venom");
        victim.setInvulnerable(false);
        assertTrue(test, snake.attackPetTarget(victim) && victim.getHealth() < victim.getMaxHealth(), "Snake bite did not deal damage");
        assertTrue(test, victim.hasEffect(MobEffects.POISON) && victim.hasEffect(SnakeVenom.NEUROVENOM), "Bite did not apply both effects");
        assertTrue(test, victim.getAttributeValue(Attributes.MOVEMENT_SPEED) < initialSpeed * .5, "Neurovenom did not impede movement");
        test.runAfterDelay(133, () -> {
            assertTrue(test, victim.getAirSupply() == victim.getMaxAirSupply() / 5,
                    "Venom did not reduce air to the safe land reserve: " + victim.getAirSupply());
            new ItemStack(Items.MILK_BUCKET).finishUsingItem(test.getLevel(), victim);
            assertTrue(test, !victim.hasEffect(SnakeVenom.NEUROVENOM) && !victim.hasEffect(MobEffects.POISON), "Milk did not cure the venom");
            assertTrue(test, victim.getAttributeValue(Attributes.MOVEMENT_SPEED) == initialSpeed, "Speed did not recover");
        });
        test.runAfterDelay(202, () -> {
            assertTrue(test, victim.getAirSupply() == victim.getMaxAirSupply(), "Air did not recover");
            test.succeed();
        });
    }

    static void brewSnakeVenom(GameTestHelper test) {
        var brewing = test.getLevel().potionBrewing();
        ItemStack ingredient = new ItemStack(PetRegistry.SNAKE_VENOM.get());
        ItemStack potion = brewing.mix(ingredient, PotionContents.createItemStack(Items.POTION, Potions.AWKWARD));
        assertTrue(test, potion.is(Items.POTION) && potion.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY).is(SnakeVenom.POTION),
                "Awkward potion did not brew into neurovenom");
        ItemStack extended = brewing.mix(new ItemStack(Items.REDSTONE), potion);
        assertTrue(test, extended.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY).is(SnakeVenom.LONG_POTION), "Redstone did not extend neurovenom");
        ItemStack splash = brewing.mix(new ItemStack(Items.GUNPOWDER), extended);
        assertTrue(test, splash.is(Items.SPLASH_POTION), "Neurovenom could not be converted into a splash potion");
        ItemStack lingering = brewing.mix(new ItemStack(Items.DRAGON_BREATH), splash);
        assertTrue(test, lingering.is(Items.LINGERING_POTION)
                && lingering.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY).is(SnakeVenom.LONG_POTION), "Lingering potion lost its venom");
        assertTrue(test, PetTestPlatform.craftingRemainder(ingredient).is(Items.GLASS_BOTTLE), "Venom vial did not retain its empty bottle");
        test.succeed();
    }

    private static int channel(int color, int shift) { return (color >>> shift) & 0xFF; }

    private static TrailPet spawn(GameTestHelper test, PetSpecies species, int x) {
        return test.spawn(PetRegistry.of(species).type().get(), new BlockPos(x, 2, 3));
    }

    private static void use(TrailPet pet, Player player, ItemStack stack) {
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        pet.mobInteract(player, InteractionHand.MAIN_HAND);
    }
}
