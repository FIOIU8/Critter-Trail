package io.github.crittertrail;

import java.util.EnumMap;
import java.util.Map;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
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

    public static final DeferredItem<Item> SNAKE_VENOM = ITEMS.registerSimpleItem("snake_venom",
            new Item.Properties().stacksTo(16).craftRemainder(Items.GLASS_BOTTLE));

    static {
        for (PetSpecies species : PetSpecies.values()) {
            var type = ENTITIES.register(species.id, id -> PetPlatform.buildType(id, EntityType.Builder
                    .<TrailPet>of((self, level) -> new TrailPet(self, level, species), MobCategory.CREATURE)
                    .sized(species.width, species.height).eyeHeight(species.eyeHeight).clientTrackingRange(8)));
            var treat = ITEMS.registerItem(species.treat, properties -> new CareItem(species, CareItem.Kind.TREAT, properties));
            var meal = ITEMS.registerItem(species.meal, properties -> new CareItem(species, CareItem.Kind.MEAL, properties),
                    new Item.Properties().stacksTo(16));
            var toy = ITEMS.registerItem(species.toy, properties -> new CareItem(species, CareItem.Kind.TOY, properties),
                    new Item.Properties().durability(48));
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
                }).build());
    }

    private PetRegistry() {}

    public static Entry of(PetSpecies species) { return PETS.get(species); }

    static void register(IEventBus bus) {
        ENTITIES.register(bus);
        ITEMS.register(bus);
        TABS.register(bus);
    }

    public record Entry(DeferredHolder<EntityType<?>, EntityType<TrailPet>> type,
                        DeferredItem<CareItem> treat, DeferredItem<CareItem> meal, DeferredItem<CareItem> toy,
                        DeferredItem<SpawnEggItem> egg) {}
}
