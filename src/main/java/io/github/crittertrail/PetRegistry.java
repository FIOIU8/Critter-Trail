package io.github.crittertrail;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SpawnEggItem;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class PetRegistry {
    private static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registries.ENTITY_TYPE, CritterTrail.ID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(CritterTrail.ID);
    private static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, CritterTrail.ID);
    private static final Map<PetSpecies, Entry> PETS = new EnumMap<>(PetSpecies.class);

    public static final DeferredItem<Item> SNAKE_VENOM = ITEMS.registerItem("snake_venom",
            properties -> new Item(properties.stacksTo(16).craftRemainder(Items.GLASS_BOTTLE)));
    public static final DeferredItem<Item> RAW_CRAB = food("raw_crab", 2, 0.3F);
    public static final DeferredItem<Item> COOKED_CRAB = food("cooked_crab", 5, 0.6F);
    public static final DeferredItem<Item> CRAB_SHELL = ITEMS.registerItem(CrabArmor.MATERIAL, properties -> new Item(properties));
    public static final DeferredItem<Item> FORAGED_SEEDS = ITEMS.registerItem("foraged_seeds", properties -> new Item(properties));
    public static final DeferredItem<Item> SANDBAND_SCALE = ITEMS.registerItem("sandband_scale", properties -> new Item(properties));
    public static final DeferredItem<Item> KILN_CREST_CHIP = ITEMS.registerItem("kiln_crest_chip", properties -> new Item(properties));
    public static final DeferredItem<Item> CRAB_HELMET = armor(CrabArmor.HELMET);
    public static final DeferredItem<Item> CRAB_CHESTPLATE = armor(CrabArmor.CHESTPLATE);
    public static final DeferredItem<Item> CRAB_LEGGINGS = armor(CrabArmor.LEGGINGS);
    public static final DeferredItem<Item> CRAB_BOOTS = armor(CrabArmor.BOOTS);

    static {
        for (PetSpecies species : PetSpecies.values()) {
            var type = ENTITIES.register(species.id, id -> PetPlatform.buildType(id, EntityType.Builder
                    .<TrailPet>of((self, level) -> new TrailPet(self, level, species), MobCategory.CREATURE)
                    .sized(species.width, species.height).eyeHeight(species.eyeHeight).clientTrackingRange(8)));
            var treat = ITEMS.registerItem(species.treat, properties -> new CareItem(species, CareItem.Kind.TREAT, properties));
            var meal = ITEMS.registerItem(species.meal, properties -> new CareItem(species, CareItem.Kind.MEAL, properties.stacksTo(16)));
            var toy = ITEMS.registerItem(species.toy, properties -> new CareItem(species, CareItem.Kind.TOY, properties.durability(48)));
            var egg = ITEMS.registerItem(species.id + "_spawn_egg", properties -> PetSpawnEggs.create(
                    type, species.eggBase, species.eggSpots, properties));
            PETS.put(species, new Entry(type, treat, meal, toy, egg));
        }
        TABS.register("pets", () -> CreativeModeTab.builder()
                .title(Component.translatable("itemGroup.crittertrail.pets"))
                .icon(() -> new ItemStack(of(PetSpecies.CRAB).toy().get()))
                .displayItems((params, output) -> {
                    for (PetSpecies species : PetSpecies.values()) {
                        Entry pet = of(species);
                        output.accept(pet.treat().get());
                        output.accept(pet.meal().get());
                        output.accept(pet.toy().get());
                        output.accept(pet.egg().get());
                    }
                    output.accept(SNAKE_VENOM.get());
                    for (var item : List.of(RAW_CRAB, COOKED_CRAB, CRAB_SHELL, FORAGED_SEEDS, SANDBAND_SCALE, KILN_CREST_CHIP,
                            CRAB_HELMET, CRAB_CHESTPLATE, CRAB_LEGGINGS, CRAB_BOOTS)) {
                        output.accept(item.get());
                    }
                }).build());
    }

    private PetRegistry() {}

    private static DeferredItem<Item> food(String id, int nutrition, float saturationModifier) {
        return ITEMS.registerItem(id, properties -> new Item(properties.food(new FoodProperties.Builder()
                .nutrition(nutrition).saturationModifier(saturationModifier).build())));
    }

    private static DeferredItem<Item> armor(CrabArmor piece) {
        return ITEMS.registerItem(piece.id, properties -> CrabArmorPlatform.create(piece, properties));
    }

    public static Entry of(PetSpecies species) { return PETS.get(species); }

    static void register(IEventBus bus) {
        ENTITIES.register(bus);
        CrabArmorPlatform.register(bus);
        ITEMS.register(bus);
        TABS.register(bus);
    }

    public record Entry(DeferredHolder<EntityType<?>, EntityType<TrailPet>> type,
                        DeferredItem<CareItem> treat, DeferredItem<CareItem> meal, DeferredItem<CareItem> toy,
                        DeferredItem<SpawnEggItem> egg) {}
}
