package io.github.crittertrail;

import java.util.Comparator;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.event.EventHooks;
import org.jetbrains.annotations.Nullable;

enum PetAbility {
    SCOUT(Items.COMPASS, 15, ParticleTypes.NOTE, SoundEvents.FOX_SNIFF),
    TEND(Items.WHEAT_SEEDS, 30, ParticleTypes.HAPPY_VILLAGER, PetCompat.plantedSound()),
    FIRE_BRICK(Items.CLAY_BALL, 60, ParticleTypes.SMOKE, SoundEvents.FURNACE_FIRE_CRACKLE),
    PACK_SNOW(Items.BRUSH, 30, ParticleTypes.SNOWFLAKE, PetCompat.snowPlaceSound());

    private static final String[] BEARINGS = {"n", "ne", "e", "se", "s", "sw", "w", "nw"};
    private static final int SCOUT_RANGE = 12;
    final Item tool;
    final int cooldown;
    final ParticleOptions particle;
    final SoundEvent sound;

    PetAbility(Item tool, int seconds, ParticleOptions particle, SoundEvent sound) {
        this.tool = tool;
        this.cooldown = seconds * 20;
        this.particle = particle;
        this.sound = sound;
    }

    @Nullable
    static PetAbility of(PetSpecies species) {
        return switch (species) {
            case RED_PANDA -> SCOUT;
            case DEWBACK_SHREW -> TEND;
            case KILNCREST_JERBOA -> FIRE_BRICK;
            case FROSTCLAW_BADGER -> PACK_SNOW;
            default -> null;
        };
    }

    boolean use(ServerLevel level, TrailPet pet, Player player, ItemStack toolStack) {
        return switch (this) {
            case SCOUT -> scout(level, pet, player);
            case TEND -> tend(level, pet, player, toolStack);
            case FIRE_BRICK -> fireBrick(level, player, toolStack);
            case PACK_SNOW -> packSnow(level, pet, player, toolStack);
        };
    }

    private static boolean fireBrick(ServerLevel level, Player player, ItemStack clay) {
        var brick = new ItemStack(Items.BRICK);
        clay.consume(1, player);
        if (clay.isEmpty()) {
            player.setItemInHand(InteractionHand.MAIN_HAND, brick);
        } else if (!player.getInventory().add(brick) && !brick.isEmpty()) {
            var drop = new ItemEntity(level, player.getX(), player.getY(), player.getZ(), brick);
            drop.setDefaultPickUpDelay();
            level.addFreshEntity(drop);
        }
        TrailPet.tell(player, "ability.brick");
        return true;
    }

    private static boolean scout(ServerLevel level, TrailPet pet, Player player) {
        var target = level.getEntitiesOfClass(Mob.class, pet.getBoundingBox().inflate(SCOUT_RANGE),
                mob -> mob instanceof Enemy && mob.isAlive() && mob.distanceToSqr(pet) <= SCOUT_RANGE * SCOUT_RANGE)
                .stream().min(Comparator.comparingDouble(pet::distanceToSqr)).orElse(null);
        if (target == null) {
            TrailPet.tell(player, "ability.scout_clear");
        } else {
            pet.getLookControl().setLookAt(target.getX(), target.getEyeY(), target.getZ());
            double dx = target.getX() - pet.getX(), dz = target.getZ() - pet.getZ();
            String bearing = Math.hypot(dx, dz) < .5 ? (target.getY() >= pet.getY() ? "up" : "down")
                    : BEARINGS[Math.floorMod(Math.round(Math.atan2(dx, -dz) / (Math.PI / 4)), BEARINGS.length)];
            TrailPet.tell(player, "ability.scout_found", Component.translatable("pet.crittertrail.ability.direction." + bearing),
                    Math.round(Math.sqrt(target.distanceToSqr(pet))));
        }
        return true;
    }

    private static boolean tend(ServerLevel level, TrailPet pet, Player player, ItemStack seeds) {
        if (!EventHooks.canEntityGrief(level, pet)) {
            TrailPet.tell(player, "ability.protected");
            return false;
        }
        // Farmland sits slightly below a full block; round the feet up to the crop layer.
        BlockPos center = BlockPos.containing(pet.getX(), pet.getY() + .125, pet.getZ());
        var positions = BlockPos.betweenClosedStream(center.offset(-2, 0, -2), center.offset(2, 0, 2))
                .map(BlockPos::immutable).sorted(Comparator.comparingDouble(pos -> pos.distToCenterSqr(pet.position())))
                .toList();
        int changed = 0;
        for (BlockPos pos : positions) {
            if (!mayEdit(level, player, pos, seeds)) continue;
            BlockState state = level.getBlockState(pos);
            if ((state.is(Blocks.WHEAT) || state.is(Blocks.CARROTS) || state.is(Blocks.POTATOES) || state.is(Blocks.BEETROOTS))
                    && state.getBlock() instanceof CropBlock crop && !crop.isMaxAge(state)
                    && EventHooks.onEntityDestroyBlock(pet, pos, state)
                    && level.setBlockAndUpdate(pos, crop.getStateForAge(crop.getAge(state) + 1)) && ++changed == 4) break;
        }
        if (changed == 0) {
            TrailPet.tell(player, "ability.no_crops");
            return false;
        }
        seeds.consume(1, player);
        TrailPet.tell(player, "ability.crops", changed);
        return true;
    }

    private static boolean packSnow(ServerLevel level, TrailPet pet, Player player, ItemStack brush) {
        if (!EventHooks.canEntityGrief(level, pet)) {
            TrailPet.tell(player, "ability.protected");
            return false;
        }
        BlockPos center = BlockPos.containing(pet.getX(), pet.getY() - .01, pet.getZ());
        int changed = 0;
        for (BlockPos pos : new BlockPos[]{center, center.north(), center.east(), center.south(), center.west()}) {
            if (!mayEdit(level, player, pos, brush)) continue;
            BlockState state = level.getBlockState(pos);
            if (state.is(Blocks.POWDER_SNOW) && level.getBlockState(pos.above()).isAir()
                    && level.getEntitiesOfClass(Entity.class, new AABB(pos), entity -> !entity.isSpectator()).isEmpty()
                    && EventHooks.onEntityDestroyBlock(pet, pos, state)
                    && level.setBlockAndUpdate(pos, Blocks.SNOW_BLOCK.defaultBlockState())) changed++;
        }
        if (changed == 0) {
            TrailPet.tell(player, "ability.no_snow");
            return false;
        }
        brush.hurtAndBreak(1, player, EquipmentSlot.MAINHAND);
        TrailPet.tell(player, "ability.snow", changed);
        return true;
    }

    private static boolean mayEdit(ServerLevel level, Player player, BlockPos pos, ItemStack toolStack) {
        return level.hasChunkAt(pos) && level.isInWorldBounds(pos) && level.mayInteract(player, pos)
                && player.mayUseItemAt(pos, Direction.UP, toolStack);
    }
}
