package io.github.crittertrail;

import java.util.function.IntSupplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.biome.Biome;

import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potions;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.brewing.RegisterBrewingRecipesEvent;
public final class PetCompat {
    static final Identifier BOND_HEALTH = id("bond_health");

    private PetCompat() {}

    public static Identifier id(String path) { return Identifier.fromNamespaceAndPath(CritterTrail.ID, path); }

    static int grassColor(Biome biome, BlockPos pos, IntSupplier fallback) {
        var effects = biome.getModifiedSpecialEffects();
        int base = effects.grassColorOverride().orElseGet(fallback::getAsInt);
        return effects.grassColorModifier().modifyColor(pos.getX(), pos.getZ(), base);
    }

    static int foliageColor(Biome biome, IntSupplier fallback) {
        return biome.getModifiedSpecialEffects().foliageColorOverride().orElseGet(fallback::getAsInt);
    }

    static void whisper(ServerPlayer player, Holder<SoundEvent> sound) {
        player.connection.send(new ClientboundSoundPacket(sound, SoundSource.NEUTRAL, player.getX(), player.getY(),
                player.getZ(), .20F, .85F, player.getRandom().nextLong()));
    }

    static void overlayMessage(Player player, Component message) {
        player.sendOverlayMessage(message);
    }

    static boolean eyeInAir(LivingEntity entity) {
        return entity.getFluidInteraction().getFirstEyeInFluid().isAir();
    }
    static SoundEvent plantedSound() { return SoundEvents.CROP_PLANTED; }
    static SoundEvent snowPlaceSound() { return SoundEvents.SNOW_PLACE; }

    static void registerBrewing() {
        NeoForge.EVENT_BUS.addListener(PetCompat::addBrewing);
    }

    private static void addBrewing(RegisterBrewingRecipesEvent event) {
        event.getBuilder().addMix(Potions.AWKWARD, PetRegistry.SNAKE_VENOM.get(), SnakeVenom.POTION);
        event.getBuilder().addMix(SnakeVenom.POTION, Items.REDSTONE, SnakeVenom.LONG_POTION);
    }
}
