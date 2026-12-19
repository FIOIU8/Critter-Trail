package io.github.crittertrail.testing;

import static io.github.crittertrail.testing.PetTestRegistration.assertTrue;

import io.github.crittertrail.Bond;
import io.github.crittertrail.PetCompat;
import io.github.crittertrail.PetRegistry;
import io.github.crittertrail.PetSpecies;
import io.github.crittertrail.SnakeVenom;
import io.github.crittertrail.TrailPet;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntArrayTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.block.PowderSnowBlock;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityMobGriefingEvent;
import net.neoforged.neoforge.event.entity.living.LivingDestroyBlockEvent;
import java.util.function.Consumer;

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
                case RED_PANDA -> Biomes.BAMBOO_JUNGLE;
                case DEWBACK_SHREW -> Biomes.SWAMP;
                case KILNCREST_JERBOA -> Biomes.BADLANDS;
                case FROSTCLAW_BADGER -> Biomes.SNOWY_PLAINS;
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
        checkShapelessDropRecipe(test, "clay_rattle_from_kiln_crest_chip", new ItemStack(PetRegistry.of(PetSpecies.KILNCREST_JERBOA).toy().get()),
                PetRegistry.KILN_CREST_CHIP.get(), Items.STICK, Items.STRING);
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
            test.setBlock(support, PetTestPlatform.wool(DyeColor.RED));
        });
        test.runAfterDelay(36, () -> {
            int red = pet.camouflageTarget();
            assertTrue(test, channel(red, 16) > channel(red, 0) + 70, "Chameleon was not red on red wool: " + Integer.toHexString(red));
            test.setBlock(support, PetTestPlatform.wool(DyeColor.BLUE));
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
        PetTestPlatform.setInvulnerable(victim, true);
        assertTrue(test, !snake.attackPetTarget(victim) && !victim.hasEffect(SnakeVenom.NEUROVENOM), "A rejected hit injected venom");
        PetTestPlatform.setInvulnerable(victim, false);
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
        ItemStack ingredient = new ItemStack(PetRegistry.SNAKE_VENOM.get());
        ItemStack potion = PetTestPlatform.brew(test.getLevel(), ingredient, PotionContents.createItemStack(Items.POTION, Potions.AWKWARD));
        assertTrue(test, potion.is(Items.POTION) && potion.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY).is(SnakeVenom.POTION),
                "Awkward potion did not brew into neurovenom");
        ItemStack extended = PetTestPlatform.brew(test.getLevel(), new ItemStack(Items.REDSTONE), potion);
        assertTrue(test, extended.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY).is(SnakeVenom.LONG_POTION), "Redstone did not extend neurovenom");
        ItemStack splash = PetTestPlatform.brew(test.getLevel(), new ItemStack(Items.GUNPOWDER), extended);
        assertTrue(test, splash.is(Items.SPLASH_POTION), "Neurovenom could not be converted into a splash potion");
        ItemStack lingering = PetTestPlatform.brew(test.getLevel(), new ItemStack(Items.DRAGON_BREATH), splash);
        assertTrue(test, lingering.is(Items.LINGERING_POTION)
                && lingering.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY).is(SnakeVenom.LONG_POTION), "Lingering potion lost its venom");
        assertTrue(test, PetTestPlatform.craftingRemainder(ingredient).is(Items.GLASS_BOTTLE), "Venom vial did not retain its empty bottle");
        test.succeed();
    }

    private static int channel(int color, int shift) { return (color >>> shift) & 0xFF; }

    static void animalDeathDrops(GameTestHelper test) {
        var level = test.getLevel();
        TrailPet crab = spawn(test, PetSpecies.CRAB, 3);
        var damage = level.damageSources().generic();
        var crabLoot = level.getServer().reloadableRegistries().getLootTable(
                ResourceKey.create(Registries.LOOT_TABLE, PetCompat.id("entities/crab")));
        var params = new LootParams.Builder(level)
                .withParameter(LootContextParams.THIS_ENTITY, crab)
                .withParameter(LootContextParams.ORIGIN, crab.position())
                .withParameter(LootContextParams.DAMAGE_SOURCE, damage)
                .create(LootContextParamSets.ENTITY);
        boolean sawMeat = false;
        boolean sawShell = false;
        // Use fixed seeds so branch coverage does not depend on world RNG.
        for (int i = 1; i <= 32; i++) {
            var drops = crabLoot.getRandomItems(params, i * 0x9e3779b9L);
            assertTrue(test, drops.size() == 1, "The crab loot table must produce exactly one stack");
            var stack = drops.getFirst();
            assertCrabDrop(test, stack);
            sawMeat |= stack.is(PetRegistry.RAW_CRAB.get());
            sawShell |= stack.is(PetRegistry.CRAB_SHELL.get());
        }
        assertTrue(test, sawMeat && sawShell, "The crab must be able to drop either meat or shell");

        crab.die(damage);
        var crabDrops = level.getEntitiesOfClass(ItemEntity.class, crab.getBoundingBox().inflate(1));
        assertTrue(test, crabDrops.size() == 1, "Crab death did not spawn exactly one item stack");
        assertCrabDrop(test, crabDrops.getFirst().getItem());
        assertAnimalDrop(test, PetSpecies.HAMSTER, 5, PetRegistry.FORAGED_SEEDS.get());
        assertAnimalDrop(test, PetSpecies.SNAKE, 8, PetRegistry.SANDBAND_SCALE.get());
        checkShapelessDropRecipe(test, "seed_cluster_from_foraged_seeds",
                new ItemStack(PetRegistry.of(PetSpecies.HAMSTER).treat().get(), 2), PetRegistry.FORAGED_SEEDS.get());
        checkShapelessDropRecipe(test, "rattle_rope_from_sandband_scale",
                new ItemStack(PetRegistry.of(PetSpecies.SNAKE).toy().get()), PetRegistry.SANDBAND_SCALE.get(), Items.STRING, Items.BAMBOO);
        test.succeed();
    }

    static void protectedAnimalsNoRewards(GameTestHelper test) {
        var level = test.getLevel();
        var player = test.makeMockPlayer(GameType.SURVIVAL);
        int x = 3;
        for (var species : List.of(PetSpecies.DEER, PetSpecies.CHAMELEON, PetSpecies.RED_PANDA,
                PetSpecies.DEWBACK_SHREW, PetSpecies.FROSTCLAW_BADGER)) {
            var pet = spawn(test, species, x++);
            pet.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.STICK));
            pet.setGuaranteedDrop(EquipmentSlot.MAINHAND);
            pet.setHealth(0.1F);
            player.attack(pet);
            assertTrue(test, !pet.isAlive(), "Test player did not defeat " + species);
            var area = pet.getBoundingBox().inflate(1);
            assertTrue(test, level.getEntitiesOfClass(ItemEntity.class, area).isEmpty(), "Protected animal dropped an item: " + species);
            assertTrue(test, level.getEntitiesOfClass(ExperienceOrb.class, area).isEmpty(), "Protected animal dropped experience: " + species);
        }
        test.succeed();
    }

    static void jerboaDeathRewards(GameTestHelper test) {
        var level = test.getLevel();
        var player = test.makeMockPlayer(GameType.SURVIVAL);
        var specimen = spawn(test, PetSpecies.KILNCREST_JERBOA, 3);
        var loot = level.getServer().reloadableRegistries().getLootTable(ResourceKey.create(Registries.LOOT_TABLE,
                PetCompat.id("entities/kilncrest_jerboa")));
        var context = new LootParams.Builder(level).withParameter(LootContextParams.THIS_ENTITY, specimen)
                .withParameter(LootContextParams.ORIGIN, specimen.position())
                .withParameter(LootContextParams.DAMAGE_SOURCE, level.damageSources().playerAttack(player))
                .withParameter(LootContextParams.LAST_DAMAGE_PLAYER, player).create(LootContextParamSets.ENTITY);
        int hits = 0;
        for (int i = 1; i <= 256; i++) {
            var drops = loot.getRandomItems(context, i * 0x9e3779b9L);
            if (drops.isEmpty()) continue;
            assertTrue(test, drops.size() == 1 && drops.getFirst().is(PetRegistry.KILN_CREST_CHIP.get())
                    && drops.getFirst().getCount() == 1, "Jerboa loot should be one optional crest chip");
            hits++;
        }
        assertTrue(test, hits > 35 && hits < 95, "Jerboa crest chance was not approximately 25%: " + hits);
        for (int mode = 0; mode < 3; mode++) {
            var pet = spawn(test, PetSpecies.KILNCREST_JERBOA, 3 + mode * 2);
            if (mode == 0) pet.setAge(-1000);
            if (mode == 1) pet.tame(player);
            pet.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.STICK));
            pet.setGuaranteedDrop(EquipmentSlot.MAINHAND);
            if (mode == 2) {
                pet.setHealth(0);
                pet.die(level.damageSources().generic());
            } else {
                pet.setHealth(.1F);
                player.attack(pet);
            }
            assertTrue(test, !pet.isAlive(), "Expected ineligible jerboa in mode " + mode + " to die");
            var area = pet.getBoundingBox().inflate(1);
            assertTrue(test, level.getEntitiesOfClass(ItemEntity.class, area).isEmpty(), "Ineligible jerboa dropped loot");
            assertTrue(test, level.getEntitiesOfClass(ExperienceOrb.class, area).isEmpty(), "Jerboa dropped XP");
        }
        test.succeed();
    }

    private static void train(TrailPet pet, Player owner) {
        pet.tame(owner);
        var data = PetTestStorage.save(pet);
        data.putInt("BondXp", 15);
        PetTestStorage.load(pet, data);
        owner.setShiftKeyDown(true);
    }

    static void redPandaScout(GameTestHelper test) {
        TrailPet panda = spawn(test, PetSpecies.RED_PANDA, 3);
        TrailPet searchEmpty = spawn(test, PetSpecies.RED_PANDA, 2);
        var owner = test.makeMockPlayer(GameType.SURVIVAL);
        train(panda, owner);
        train(searchEmpty, owner);
        var compass = new ItemStack(Items.COMPASS);
        use(searchEmpty, owner, compass);
        assertTrue(test, !searchEmpty.getLookControl().isLookingAtTarget() && PetTestStorage.save(searchEmpty).contains("AbilityReady"),
                "Clear scout should succeed without looking at a target");
        var nearer = test.spawn(PetTestPlatform.zombie(), new BlockPos(5, 2, 3));
        test.setBlock(new BlockPos(4, 2, 3), Blocks.STONE);
        test.setBlock(new BlockPos(4, 3, 3), Blocks.STONE);
        test.spawn(PetTestPlatform.skeleton(), new BlockPos(7, 2, 3));
        use(panda, owner, compass);
        assertTrue(test, panda.getLookControl().isLookingAtTarget() && PetTestPlatform.lookX(panda.getLookControl()) == nearer.getX()
                && PetTestPlatform.lookZ(panda.getLookControl()) == nearer.getZ(), "Scout missed the nearer hostile mob behind a wall");
        assertTrue(test, compass.getCount() == 1 && nearer.getTarget() == null, "Scouting consumed the compass or provoked the target");
        nearer.discard();
        use(searchEmpty, owner, compass);
        assertTrue(test, !searchEmpty.getLookControl().isLookingAtTarget(), "Clear scout did not start cooldown");
        test.succeed();
    }

    static void shrewTendsCrops(GameTestHelper test) {
        var shrew = spawn(test, PetSpecies.DEWBACK_SHREW, 4);
        var owner = test.makeMockPlayer(GameType.SURVIVAL);
        train(shrew, owner);
        shrew.setOrderedToSit(true);
        var seeds = new ItemStack(Items.WHEAT_SEEDS, 3);
        use(shrew, owner, seeds);
        assertTrue(test, seeds.getCount() == 3, "Tending with no crops should not consume seeds");
        List<BlockPos> plots = List.of(new BlockPos(4, 2, 3), new BlockPos(3, 2, 3), new BlockPos(5, 2, 3),
                new BlockPos(4, 2, 2), new BlockPos(2, 2, 3));
        List<CropBlock> crops = List.of((CropBlock) Blocks.WHEAT, (CropBlock) Blocks.CARROTS, (CropBlock) Blocks.POTATOES,
                (CropBlock) Blocks.BEETROOTS, (CropBlock) Blocks.WHEAT);
        for (int i = 0; i < plots.size(); i++) {
            test.setBlock(plots.get(i).below(), Blocks.FARMLAND);
            test.setBlock(plots.get(i), crops.get(i).getStateForAge(0));
        }
        Consumer<EntityMobGriefingEvent> deny = event -> { if (event.getEntity() == shrew) event.setCanGrief(false); };
        NeoForge.EVENT_BUS.addListener(deny);
        try {
            use(shrew, owner, seeds);
            assertTrue(test, seeds.getCount() == 3 && crops.getFirst().getAge(test.getBlockState(plots.getFirst())) == 0,
                    "Tending ignored a mob-griefing denial");
        } finally {
            NeoForge.EVENT_BUS.unregister(deny);
        }
        use(shrew, owner, seeds);
        assertTrue(test, seeds.getCount() == 2, "Tending should cost one seed");
        for (int i = 0; i < plots.size(); i++) {
            assertTrue(test, crops.get(i).getAge(test.getBlockState(plots.get(i))) == (i < 4 ? 1 : 0),
                    "Tending must grow only the four closest supported crops by one stage");
        }
        use(shrew, owner, seeds);
        assertTrue(test, seeds.getCount() == 2, "Tending ignored its cooldown");
        test.succeed();
    }

    static void jerboaFiresBricks(GameTestHelper test) {
        var jerboa = spawn(test, PetSpecies.KILNCREST_JERBOA, 3);
        var restored = spawn(test, PetSpecies.KILNCREST_JERBOA, 5);
        var owner = test.makeMockPlayer(GameType.SURVIVAL);
        var stranger = test.makeMockPlayer(GameType.SURVIVAL);
        var clay = new ItemStack(Items.CLAY_BALL, 3);
        owner.setShiftKeyDown(true);
        use(jerboa, owner, clay);
        jerboa.tame(owner);
        use(jerboa, owner, clay);
        train(jerboa, owner);
        stranger.setShiftKeyDown(true);
        use(jerboa, stranger, clay);
        jerboa.setAge(-1000);
        use(jerboa, owner, clay);
        assertTrue(test, clay.getCount() == 3, "A wild pet, a low bond, a stranger, or a baby could fire bricks");
        jerboa.setAge(0);
        owner.setShiftKeyDown(false);
        use(jerboa, owner, clay);
        assertTrue(test, clay.getCount() == 3, "Firing bricks must require crouching");
        owner.setShiftKeyDown(true);
        var dropPos = test.absolutePos(new BlockPos(4, 2, 4));
        owner.setPos(dropPos.getX() + .5, dropPos.getY(), dropPos.getZ() + .5);
        for (int i = 0; i < Inventory.INVENTORY_SIZE; i++) owner.getInventory().setItem(i, new ItemStack(Items.STICK, 64));
        use(jerboa, owner, clay);
        var drops = test.getLevel().getEntitiesOfClass(ItemEntity.class, owner.getBoundingBox().inflate(2), item -> item.getItem().is(Items.BRICK));
        assertTrue(test, clay.getCount() == 2 && drops.size() == 1 && drops.getFirst().getItem().getCount() == 1,
                "Full inventory must spawn exactly one brick at the owner");
        use(jerboa, stranger, clay);
        use(jerboa, owner, clay);
        PetTestStorage.load(restored, PetTestStorage.save(jerboa));
        use(restored, owner, clay);
        assertTrue(test, clay.getCount() == 2 && test.getLevel().getEntitiesOfClass(ItemEntity.class,
                owner.getBoundingBox().inflate(2), item -> item.getItem().is(Items.BRICK)).size() == 1,
                "Repeated commands or a reload bypassed the brick cooldown");
        test.succeed();
    }

    static void badgerPacksSnow(GameTestHelper test) {
        var badger = spawn(test, PetSpecies.FROSTCLAW_BADGER, 4);
        var owner = test.makeMockPlayer(GameType.SURVIVAL);
        train(badger, owner);
        assertTrue(test, PetTestPlatform.isTagged(badger.getType(), EntityTypeTags.POWDER_SNOW_WALKABLE_MOBS)
                && PowderSnowBlock.canEntityWalkOnPowderSnow(badger) && !badger.canFreeze(), "Badger should walk on powder snow and not freeze");
        var brush = new ItemStack(Items.BRUSH);
        use(badger, owner, brush);
        assertTrue(test, brush.getDamageValue() == 0, "No-op snow packing wore out the brush");
        var floor = new BlockPos(4, 1, 3);
        for (var pos : List.of(floor, floor.north(), floor.south(), floor.east(), floor.west(), floor.north().west())) {
            test.setBlock(pos, Blocks.POWDER_SNOW);
        }
        test.setBlock(floor.north().above(), Blocks.STONE);
        var occupied = test.spawn(PetTestPlatform.chicken(), floor.south());
        var occupiedPos = test.absolutePos(floor.south());
        occupied.setPos(occupiedPos.getX() + .5, occupiedPos.getY() + .1, occupiedPos.getZ() + .5);
        Consumer<LivingDestroyBlockEvent> protect = event -> {
            if (event.getEntity() == badger && event.getPos().equals(test.absolutePos(floor.east()))) event.setCanceled(true);
        };
        NeoForge.EVENT_BUS.addListener(protect);
        try {
            use(badger, owner, brush);
        } finally {
            NeoForge.EVENT_BUS.unregister(protect);
        }
        assertTrue(test, brush.getDamageValue() == 1 && test.getBlockState(floor).is(Blocks.SNOW_BLOCK)
                && test.getBlockState(floor.west()).is(Blocks.SNOW_BLOCK), "Valid surface snow was not packed exactly once");
        for (var pos : List.of(floor.north(), floor.south(), floor.east(), floor.north().west())) {
            assertTrue(test, test.getBlockState(pos).is(Blocks.POWDER_SNOW), "Badger packed covered, occupied, protected or diagonal snow");
        }
        use(badger, owner, brush);
        assertTrue(test, brush.getDamageValue() == 1 && test.getBlockState(floor.east()).is(Blocks.POWDER_SNOW),
                "Badger packed snow again during cooldown");
        test.succeed();
    }

    private static void assertAnimalDrop(GameTestHelper test, PetSpecies species, int x, Item item) {
        var level = test.getLevel();
        var pet = spawn(test, species, x);
        pet.die(level.damageSources().generic());
        var drops = level.getEntitiesOfClass(ItemEntity.class, pet.getBoundingBox().inflate(1));
        assertTrue(test, drops.size() == 1, "Expected one item stack from " + species);
        var drop = drops.getFirst().getItem();
        assertTrue(test, drop.is(item) && drop.getCount() >= 1 && drop.getCount() <= 2, "Wrong death drop from " + species);
    }

    private static void checkShapelessDropRecipe(GameTestHelper test, String id, ItemStack result, Item... ingredients) {
        var level = test.getLevel();
        var grid = new ArrayList<ItemStack>();
        for (Item ingredient : ingredients) grid.add(new ItemStack(ingredient));
        var input = CraftingInput.of(grid.size(), 1, grid);
        assertTrue(test, PetTestPlatform.recipe(level, id) instanceof ShapelessRecipe recipe && recipe.matches(input, level)
                && ItemStack.matches(PetTestPlatform.assemble(recipe, input, level), result), "Invalid drop recipe: " + id);
    }

    private static void assertCrabDrop(GameTestHelper test, ItemStack stack) {
        assertTrue(test, (stack.is(PetRegistry.RAW_CRAB.get()) && stack.getCount() == 1)
                        || (stack.is(PetRegistry.CRAB_SHELL.get()) && stack.getCount() >= 1 && stack.getCount() <= 2),
                "Crab should drop 1 raw crab or 1-2 crab shells");
    }

    static void crabCooking(GameTestHelper test) {
        checkCooking(test, "cooked_crab", PetRegistry.RAW_CRAB.get(), PetRegistry.COOKED_CRAB.get(), 2, 5);
        test.succeed();
    }

    private static void checkCooking(GameTestHelper test, String id, Item raw, Item cooked, int rawFood, int cookedFood) {
        var level = test.getLevel();
        var rawStack = new ItemStack(raw);
        var food = rawStack.get(DataComponents.FOOD);
        var cookedProperties = new ItemStack(cooked).get(DataComponents.FOOD);
        assertTrue(test, food != null && food.nutrition() == rawFood && cookedProperties != null
                && cookedProperties.nutrition() == cookedFood, "Meat is missing the expected food components: " + id);
        var input = new SingleRecipeInput(rawStack);
        for (String suffix : new String[]{"", "_from_smoking", "_from_campfire_cooking"}) {
            var recipe = PetTestPlatform.recipe(level, id + suffix);
            assertTrue(test, recipe instanceof AbstractCookingRecipe cooking && cooking.matches(input, level)
                    && ItemStack.matches(PetTestPlatform.assemble(cooking, input, level), new ItemStack(cooked)),
                    "Cooking recipe did not turn raw meat into the correct food: " + id + suffix);
        }
    }

    static void crabArmor(GameTestHelper test) {
        checkArmor(test, "crab_helmet", PetRegistry.CRAB_HELMET.get(), EquipmentSlot.HEAD, 2, 110, "###", "# #");
        checkArmor(test, "crab_chestplate", PetRegistry.CRAB_CHESTPLATE.get(), EquipmentSlot.CHEST, 4, 160, "# #", "###", "###");
        checkArmor(test, "crab_leggings", PetRegistry.CRAB_LEGGINGS.get(), EquipmentSlot.LEGS, 3, 150, "###", "# #", "# #");
        checkArmor(test, "crab_boots", PetRegistry.CRAB_BOOTS.get(), EquipmentSlot.FEET, 1, 130, "# #", "# #");
        test.succeed();
    }

    private static void checkArmor(GameTestHelper test, String id, Item item, EquipmentSlot slot, int defense,
                                   int durability, String... pattern) {
        var level = test.getLevel();
        var shell = new ItemStack(PetRegistry.CRAB_SHELL.get());
        var grid = new ArrayList<ItemStack>();
        for (String row : pattern) {
            for (int x = 0; x < row.length(); x++) {
                grid.add(row.charAt(x) == '#' ? shell.copy() : ItemStack.EMPTY);
            }
        }
        var input = CraftingInput.of(pattern[0].length(), pattern.length, grid);
        var expected = new ItemStack(item);
        var recipe = PetTestPlatform.recipe(level, id);
        assertTrue(test, recipe instanceof ShapedRecipe shaped && shaped.matches(input, level)
                && ItemStack.matches(PetTestPlatform.assemble(shaped, input, level), expected), "Invalid armor recipe: " + id);
        var player = test.makeMockPlayer(GameType.SURVIVAL);
        assertTrue(test, player.getEquipmentSlotForItem(expected) == slot && expected.getMaxDamage() == durability,
                "Incorrect armor slot or durability: " + id);
        assertTrue(test, PetTestPlatform.canRepair(expected, shell)
                && !PetTestPlatform.canRepair(expected, new ItemStack(Items.IRON_INGOT)), "Incorrect repair material: " + id);
        double[] armor = {0};
        expected.forEachModifier(slot, (attribute, modifier) -> {
            if (attribute.equals(Attributes.ARMOR)) armor[0] += modifier.amount();
        });
        assertTrue(test, armor[0] == defense, "Incorrect armor protection: " + id);
    }

    private static TrailPet spawn(GameTestHelper test, PetSpecies species, int x) {
        return test.spawn(PetRegistry.of(species).type().get(), new BlockPos(x, 2, 3));
    }

    private static void use(TrailPet pet, Player player, ItemStack stack) {
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        pet.mobInteract(player, InteractionHand.MAIN_HAND);
    }
}
