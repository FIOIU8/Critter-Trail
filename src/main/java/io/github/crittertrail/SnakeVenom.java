package io.github.crittertrail;

import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.Potions;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.brewing.RegisterBrewingRecipesEvent;
import net.neoforged.neoforge.event.entity.living.LivingBreatheEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class SnakeVenom {
    static final int COLLECTION_INTERVAL = 20 * 120;
    private static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, CritterTrail.ID);
    private static final DeferredRegister<Potion> POTIONS = DeferredRegister.create(Registries.POTION, CritterTrail.ID);
    private static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, CritterTrail.ID);

    public static final DeferredHolder<MobEffect, ? extends MobEffect> NEUROVENOM = EFFECTS.register("neurovenom", NeurovenomEffect::new);
    public static final DeferredHolder<Potion, Potion> POTION = POTIONS.register("neurovenom", () -> potion(18, 8));
    public static final DeferredHolder<Potion, Potion> LONG_POTION = POTIONS.register("long_neurovenom", () -> potion(36, 16));
    static final DeferredHolder<SoundEvent, SoundEvent> HISS = SOUNDS.register("snake.hiss", SoundEvent::createVariableRangeEvent);
    private static final DeferredHolder<SoundEvent, SoundEvent> WHISPER = SOUNDS.register("venom.whisper", SoundEvent::createVariableRangeEvent);

    private SnakeVenom() {}

    static void register(IEventBus bus) {
        EFFECTS.register(bus);
        POTIONS.register(bus);
        SOUNDS.register(bus);
        NeoForge.EVENT_BUS.addListener(SnakeVenom::registerBrewing);
        NeoForge.EVENT_BUS.addListener(SnakeVenom::affectBreathing);
    }

    static void envenom(LivingEntity victim, LivingEntity snake) {
        victim.addEffect(new MobEffectInstance(MobEffects.POISON, 20 * 6), snake);
        victim.addEffect(new MobEffectInstance(NEUROVENOM, 20 * 8), snake);
    }

    private static Potion potion(int neuroSeconds, int poisonSeconds) {
        return new Potion("crittertrail_neurovenom", new MobEffectInstance(NEUROVENOM, neuroSeconds * 20),
                new MobEffectInstance(MobEffects.POISON, poisonSeconds * 20));
    }

    private static void registerBrewing(RegisterBrewingRecipesEvent event) {
        event.getBuilder().addMix(Potions.AWKWARD, PetRegistry.SNAKE_VENOM.get(), POTION);
        event.getBuilder().addMix(POTION, Items.REDSTONE, LONG_POTION);
    }

    private static void affectBreathing(LivingBreatheEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity.level().isClientSide || !event.canBreathe() || !entity.getEyeInFluidType().isAir()
                || entity instanceof Player player && player.getAbilities().invulnerable || !entity.hasEffect(NEUROVENOM)) return;
        // Show breath loss on dry land, but never suffocate a victim on land solely from this effect.
        int reserve = Math.max(1, entity.getMaxAirSupply() / 5);
        int air = entity.getAirSupply();
        if (air > reserve) {
            event.setCanBreathe(false);
            event.setConsumeAirAmount(Math.min(2, air - reserve));
        } else {
            event.setRefillAirAmount(Math.min(event.getRefillAirAmount(), reserve - air));
        }
    }

    private static final class NeurovenomEffect extends MobEffect {
        NeurovenomEffect() {
            super(MobEffectCategory.HARMFUL, 0x81A83B);
            var operation = AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL;
            addAttributeModifier(Attributes.MOVEMENT_SPEED, CritterTrail.id("neurovenom_speed"), -.62, operation);
            addAttributeModifier(Attributes.JUMP_STRENGTH, CritterTrail.id("neurovenom_jump"), -.48, operation);
            addAttributeModifier(Attributes.ATTACK_DAMAGE, CritterTrail.id("neurovenom_attack"), -.36, operation);
        }

        @Override
        public void onEffectAdded(LivingEntity entity, int amplifier) {
            super.onEffectAdded(entity, amplifier);
            if (entity instanceof ServerPlayer player && !player.getAbilities().invulnerable
                    && !player.hasEffect(MobEffects.CONFUSION) && player.getRandom().nextInt(8) == 0) {
                // Vanilla nausea respects the user's Distortion Effects accessibility setting.
                player.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 20 * 5, 0, false, false, true));
                player.playNotifySound(WHISPER.get(), SoundSource.NEUTRAL, .20F, .85F);
            }
        }
    }
}
