package io.github.crittertrail;

import java.util.UUID;
import java.util.function.BooleanSupplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowOwnerGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.SitWhenOrderedToGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public final class TrailPet extends PetEntityBase {
    private static final EntityDataAccessor<Integer> BOND_XP = SynchedEntityData.defineId(TrailPet.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> PLAY_CUE = SynchedEntityData.defineId(TrailPet.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> CAMOUFLAGE = SynchedEntityData.defineId(TrailPet.class, EntityDataSerializers.INT);

    private final PetSpecies species;
    private @Nullable UUID trustCandidate;
    private int trust;
    private long treatReady;
    private long playReady;
    private long venomReady;
    private long abilityReady;
    private int lastSnakeWarning = -100;
    private int lastSnakeStrike = -100;
    private int lastPlayTick = -100;
    // Last client-side transition; the server stores only the authoritative target.
    private int camouflageFrom = Camouflage.DEFAULT;
    private int camouflageTo = Camouflage.DEFAULT;
    private int camouflageStart = -Camouflage.FADE_TICKS;

    public TrailPet(EntityType<? extends TrailPet> type, Level level, PetSpecies species) {
        super(type, level);
        this.species = species;
        // Mob invokes registerGoals during super construction, before species is assigned.
        if (species == PetSpecies.SNAKE) goalSelector.addGoal(2, new SnakeDefenseGoal(this));
        goalSelector.addGoal(5, new TemptGoal(this, 1.1, Ingredient.of(PetRegistry.of(species).treat().get()), false) {
            @Override
            public boolean canUse() { return !isTame() && super.canUse(); }
            @Override
            public boolean canContinueToUse() { return !isTame() && super.canContinueToUse(); }
        });
    }

    public PetSpecies species() { return species; }

    @Override
    public void die(DamageSource source) {
        if (!species.allowsDeathRewards()) skipDropExperience();
        super.die(source);
    }

    public int bondXp() { return entityData.get(BOND_XP); }
    public int bondLevel() { return Bond.level(bondXp()); }
    public float playProgress(float partialTick) { return Math.clamp((tickCount + partialTick - lastPlayTick) / 24F, 0F, 1F); }

    public float snakeWarningProgress(float partialTick) {
        return Math.clamp((tickCount + partialTick - lastSnakeWarning) / SnakeDefenseGoal.WARNING_TICKS, 0F, 1F);
    }

    public float snakeStrikeProgress(float partialTick) {
        return Math.clamp((tickCount + partialTick - lastSnakeStrike) / SnakeDefenseGoal.STRIKE_TICKS, 0F, 1F);
    }

    @Override
    public void handleEntityEvent(byte event) {
        if (species == PetSpecies.SNAKE && event == SnakeDefenseGoal.WARN_CUE) lastSnakeWarning = tickCount;
        else if (species == PetSpecies.SNAKE && event == SnakeDefenseGoal.STRIKE_CUE) lastSnakeStrike = tickCount;
        else super.handleEntityEvent(event);
    }

    @Override
    protected boolean petAttack(Entity target, BooleanSupplier vanillaDamage) {
        if (species != PetSpecies.SNAKE) return vanillaDamage.getAsBoolean();
        if (level().isClientSide() || isBaby() || target instanceof Player player && (isTame()
                || player.getAbilities().invulnerable || level().getDifficulty() == Difficulty.PEACEFUL)) return false;
        boolean hit = vanillaDamage.getAsBoolean();
        if (hit && target instanceof LivingEntity victim && victim.isAlive()) SnakeVenom.envenom(victim, this);
        return hit;
    }

    public int camouflageTarget() { return entityData.get(CAMOUFLAGE); }

    public int camouflageColor(float partialTick) {
        if (!level().isClientSide()) return camouflageTarget();
        return Camouflage.blend(tickCount - camouflageStart + partialTick, camouflageFrom, camouflageTo);
    }

    @Override
    public void tick() {
        super.tick();
        if (species == PetSpecies.CHAMELEON && !level().isClientSide()
                && (tickCount + getId()) % Camouflage.SAMPLE_TICKS == 0 && (onGround() || isInWater())) {
            entityData.set(CAMOUFLAGE, Camouflage.sample(level(), blockPosition(), getOnPos(), isInWater()));
        }
    }

    public static AttributeSupplier.Builder attributes(PetSpecies species) {
        var attributes = Animal.createMobAttributes().add(Attributes.MAX_HEALTH, species.health)
                .add(Attributes.MOVEMENT_SPEED, species.speed).add(Attributes.FOLLOW_RANGE, 20);
        if (species == PetSpecies.SNAKE) attributes.add(Attributes.ATTACK_DAMAGE, 2.0);
        return attributes;
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new SitWhenOrderedToGoal(this) {
            // Vanilla sits whenever the owner is absent, even if no stay order exists.
            @Override
            public boolean canUse() { return isOrderedToSit() && super.canUse(); }
        });
        goalSelector.addGoal(2, new PanicGoal(this, 1.45));
        goalSelector.addGoal(3, new BreedGoal(this, 1));
        goalSelector.addGoal(4, new FollowOwnerGoal(this, 1.15, 5F, 2F));
        goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, .88));
        goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 7F));
        goalSelector.addGoal(8, new RandomLookAroundGoal(this));
    }

    public static boolean canSpawn(PetSpecies species, LevelAccessor level, BlockPos pos) {
        var ground = level.getBlockState(pos.below());
        return level.getRawBrightness(pos, 0) > 8 && switch (species) {
            case CRAB -> ground.is(BlockTags.SAND) || ground.is(Blocks.GRAVEL) || ground.is(Blocks.GRASS_BLOCK);
            case CHAMELEON -> ground.is(BlockTags.ANIMALS_SPAWNABLE_ON) || ground.is(Blocks.MUD) || ground.is(Blocks.MOSS_BLOCK);
            case SNAKE -> ground.is(BlockTags.ANIMALS_SPAWNABLE_ON) || ground.is(BlockTags.SAND)
                    || ground.is(BlockTags.TERRACOTTA) || ground.is(Blocks.MUD);
            case RED_PANDA, FROSTCLAW_BADGER -> ground.is(Blocks.GRASS_BLOCK) || ground.is(Blocks.SNOW_BLOCK);
            case DEWBACK_SHREW -> ground.is(Blocks.GRASS_BLOCK) || ground.is(Blocks.MUD) || ground.is(Blocks.MOSS_BLOCK);
            case KILNCREST_JERBOA -> ground.is(Blocks.GRASS_BLOCK) || ground.is(BlockTags.SAND) || ground.is(BlockTags.TERRACOTTA);
            default -> ground.is(BlockTags.ANIMALS_SPAWNABLE_ON);
        };
    }

    @Override
    public float getWalkTargetValue(BlockPos pos, LevelReader level) {
        BlockState below = level.getBlockState(pos.below());
        if (species == PetSpecies.CRAB && (below.is(BlockTags.SAND) || below.is(Blocks.GRAVEL))) return 10F;
        if (species == PetSpecies.SNAKE && (below.is(BlockTags.SAND) || below.is(BlockTags.TERRACOTTA))) return 10F;
        return super.getWalkTargetValue(pos, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(BOND_XP, 0);
        builder.define(PLAY_CUE, 0);
        builder.define(CAMOUFLAGE, Camouflage.DEFAULT);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (!level().isClientSide()) return;
        if (PLAY_CUE.equals(key) && tickCount > 0) lastPlayTick = tickCount;
        if (CAMOUFLAGE.equals(key)) {
            // Start from the currently displayed tint if the surface changes mid-fade.
            // A client newly tracking this entity should see the existing color immediately.
            camouflageFrom = tickCount == 0 ? camouflageTarget() : camouflageColor(0F);
            camouflageTo = camouflageTarget();
            camouflageStart = tickCount;
        }
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(PetRegistry.of(species).meal().get());
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        var ability = PetAbility.of(species);
        if (ability != null && hand == InteractionHand.MAIN_HAND && player.isShiftKeyDown() && stack.is(ability.tool)) {
            if (level() instanceof ServerLevel server) useAbility(ability, server, player, stack);
            return level().isClientSide() ? InteractionResult.SUCCESS : InteractionResult.CONSUME;
        }
        if (species == PetSpecies.SNAKE && stack.is(Items.GLASS_BOTTLE)) {
            if (!level().isClientSide()) collectVenom(player, hand, stack);
            return level().isClientSide() ? InteractionResult.SUCCESS : InteractionResult.CONSUME;
        }
        if (stack.getItem() instanceof CareItem care) {
            if (level().isClientSide()) return InteractionResult.SUCCESS;
            if (care.species != species) {
                tell(player, "wrong_species", getType().getDescription());
            } else if (!isTame()) {
                if (care.kind == CareItem.Kind.TREAT) buildTrust(player, stack); else tell(player, "wild");
            } else if (!isKeeper(player)) {
                tell(player, "not_owner");
            } else {
                switch (care.kind) {
                    case TREAT -> feed(player, stack);
                    case MEAL -> prepareBreeding(player, stack);
                    case TOY -> play(player, hand, stack);
                }
            }
            return InteractionResult.CONSUME;
        }
        if (hand == InteractionHand.MAIN_HAND && stack.isEmpty()) {
            if (player.getOffhandItem().getItem() instanceof CareItem
                    || (species == PetSpecies.SNAKE && player.getOffhandItem().is(Items.GLASS_BOTTLE))) return InteractionResult.PASS;
            if (!level().isClientSide()) {
                if (!isTame()) tell(player, "wild");
                else if (!isKeeper(player)) tell(player, "not_owner");
                else if (player.isShiftKeyDown()) showStatus(player);
                else {
                    setOrderedToSit(!isOrderedToSit());
                    getNavigation().stop();
                    tell(player, isOrderedToSit() ? "stay" : "follow", getDisplayName());
                }
            }
            return level().isClientSide() ? InteractionResult.SUCCESS : InteractionResult.CONSUME;
        }
        return super.mobInteract(player, hand);
    }

    private void useAbility(PetAbility ability, ServerLevel level, Player player, ItemStack stack) {
        long now = level.getGameTime();
        if (!isAlive() || player.isSpectator()) return;
        if (!isTame()) tell(player, "wild");
        else if (!isKeeper(player)) tell(player, "not_owner");
        else if (isBaby()) tell(player, "too_young");
        else if (bondLevel() < 2) tell(player, "ability.bond_required");
        else if (now < abilityReady) tell(player, "ability.cooldown", secondsLeft(abilityReady, now));
        else if (ability.use(level, this, player, stack)) {
            abilityReady = now + ability.cooldown;
            entityData.set(PLAY_CUE, entityData.get(PLAY_CUE) + 1);
            particles(ability.particle, 8);
            playSound(ability.sound, .6F, 1.1F);
        }
    }

    private void collectVenom(Player player, InteractionHand hand, ItemStack bottle) {
        long now = level().getGameTime();
        if (!isTame()) tell(player, "venom_wild");
        else if (!isKeeper(player)) tell(player, "not_owner");
        else if (isBaby()) tell(player, "too_young");
        else if (!player.isShiftKeyDown()) tell(player, "venom_sneak");
        else if (now < venomReady) tell(player, "venom_cooldown", secondsLeft(venomReady, now));
        else {
            venomReady = now + SnakeVenom.COLLECTION_INTERVAL;
            player.setItemInHand(hand, ItemUtils.createFilledResult(bottle, player, new ItemStack(PetRegistry.SNAKE_VENOM.get())));
            playSound(SoundEvents.BOTTLE_FILL, .65F, 1.15F);
            tell(player, "venom_collected");
        }
    }

    public UUID keeperId() { return PetVersion.ownerId(this); }

    private boolean isKeeper(Player player) { return player.getUUID().equals(keeperId()); }

    private void buildTrust(Player player, ItemStack stack) {
        stack.consume(1, player);
        if (!player.getUUID().equals(trustCandidate)) {
            trustCandidate = player.getUUID();
            trust = 0;
        }
        if (++trust >= Bond.TRUST_REQUIRED) {
            tame(player);
            setPersistenceRequired();
            trust = 0;
            trustCandidate = null;
            heal(getMaxHealth());
            level().broadcastEntityEvent(this, (byte) 7);
            tell(player, "tamed", getDisplayName());
        } else {
            particles(ParticleTypes.HAPPY_VILLAGER, 5);
            tell(player, "trust", getDisplayName(), trust, Bond.TRUST_REQUIRED);
        }
    }

    private void feed(Player player, ItemStack stack) {
        long now = level().getGameTime();
        if (now < treatReady) {
            tell(player, "treat_cooldown", secondsLeft(treatReady, now));
        } else if (getHealth() >= getMaxHealth() && bondXp() == Bond.MAX_XP) {
            tell(player, "full");
        } else {
            stack.consume(1, player);
            treatReady = now + Bond.TREAT_INTERVAL;
            heal(3F);
            particles(ParticleTypes.HAPPY_VILLAGER, 5);
            addBond(player, 5);
        }
    }

    private void play(Player player, InteractionHand hand, ItemStack stack) {
        long now = level().getGameTime();
        if (now < playReady) {
            tell(player, "play_cooldown", secondsLeft(playReady, now));
            return;
        }
        playReady = now + Bond.PLAY_INTERVAL;
        stack.hurtAndBreak(1, player, hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
        entityData.set(PLAY_CUE, entityData.get(PLAY_CUE) + 1);
        particles(ParticleTypes.NOTE, 7);
        playSound(SoundEvents.EXPERIENCE_ORB_PICKUP, .44F, 1.35F);
        if (bondXp() < Bond.MAX_XP) addBond(player, 8);
        else tell(player, "played", getDisplayName());
    }

    private void prepareBreeding(Player player, ItemStack stack) {
        if (isBaby()) tell(player, "too_young");
        else if (bondLevel() < 2) tell(player, "bond_required");
        else if (isOrderedToSit()) tell(player, "stand_first");
        else if (getAge() != 0 || !canFallInLove()) tell(player, "breeding_cooldown");
        else {
            stack.consume(1, player);
            setInLove(player);
            tell(player, "breeding_ready", getDisplayName());
        }
    }

    @Override
    public boolean canMate(Animal other) {
        return other instanceof TrailPet mate && mate != this && mate.species == species
                && isTame() && mate.isTame() && keeperId() != null && keeperId().equals(mate.keeperId())
                && bondLevel() >= 2 && mate.bondLevel() >= 2 && !isOrderedToSit() && !mate.isOrderedToSit()
                && getAge() == 0 && mate.getAge() == 0 && isInLove() && mate.isInLove();
    }

    @Override
    @Nullable
    public TrailPet getBreedOffspring(ServerLevel level, AgeableMob other) {
        if (!(other instanceof TrailPet mate) || !canMate(mate)) return null;
        TrailPet child = PetPlatform.createOffspring(PetRegistry.of(species).type().get(), level);
        if (child != null) {
            child.setTame(true, true);
            PetVersion.setOwnerId(child, keeperId());
            child.setPersistenceRequired();
        }
        return child;
    }

    private void addBond(Player player, int amount) {
        int before = bondLevel();
        setBondXp(bondXp() + amount);
        if (bondLevel() > before) {
            heal(2F * (bondLevel() - before));
            particles(ParticleTypes.HEART, 6);
            playSound(SoundEvents.PLAYER_LEVELUP, .30F, 1.28F);
            tell(player, "level_up", getDisplayName(), bondLevel(), (int)getMaxHealth());
        } else showStatus(player);
    }

    @Override
    void setBondXp(int xp) {
        entityData.set(BOND_XP, Math.clamp(xp, 0, Bond.MAX_XP));
        var health = getAttribute(Attributes.MAX_HEALTH);
        if (health != null) {
            health.removeModifier(PetCompat.BOND_HEALTH);
            if (bondLevel() > 1) health.addTransientModifier(new AttributeModifier(PetCompat.BOND_HEALTH,
                    2.0 * (bondLevel() - 1), AttributeModifier.Operation.ADD_VALUE));
        }
    }

    private void showStatus(Player player) {
        Component progress = bondLevel() == Bond.MAX_LEVEL ? Component.translatable("pet.crittertrail.max")
                : Component.literal(bondXp() + "/" + Bond.nextThreshold(bondXp()));
        tell(player, "status", getDisplayName(), bondLevel(), progress, Mth.ceil(getHealth()), (int)getMaxHealth(),
                Component.translatable("pet.crittertrail.mode." + (isOrderedToSit() ? "stay" : "follow")));
    }

    private static long secondsLeft(long ready, long now) { return (ready - now + 19) / 20; }

    static void tell(Player player, String key, Object... args) {
        PetCompat.overlayMessage(player, Component.translatable("pet.crittertrail." + key, args));
    }

    private void particles(ParticleOptions options, int count) {
        if (level() instanceof ServerLevel server) server.sendParticles(options, getX(), getY() + getBbHeight() * .84,
                getZ(), count, getBbWidth() * .37, .20, getBbWidth() * .37, .04);
    }

    @Override
    void writePetData(PetData.Output tag) {
        tag.putInt("BondXp", bondXp());
        tag.putLong("TreatReady", treatReady);
        tag.putLong("PlayReady", playReady);
        if (species == PetSpecies.CHAMELEON) tag.putInt("Camouflage", camouflageTarget());
        if (species == PetSpecies.SNAKE) tag.putLong("VenomReady", venomReady);
        if (PetAbility.of(species) != null) tag.putLong("AbilityReady", abilityReady);
        if (trustCandidate != null && !isTame()) {
            tag.putUuid("TrustCandidate", trustCandidate);
            tag.putInt("Trust", trust);
        }
    }

    @Override
    void readPetData(PetData.Input tag) {
        if (!isTame()) setBondXp(0);
        if (species == PetSpecies.CHAMELEON) {
            entityData.set(CAMOUFLAGE, tag.intOr("Camouflage", Camouflage.DEFAULT) | 0xFF000000);
        }
        long now = level().getGameTime();
        treatReady = Math.clamp(tag.longOrZero("TreatReady"), 0, now + Bond.TREAT_INTERVAL);
        playReady = Math.clamp(tag.longOrZero("PlayReady"), 0, now + Bond.PLAY_INTERVAL);
        if (species == PetSpecies.SNAKE) venomReady = Math.clamp(tag.longOrZero("VenomReady"), 0, now + SnakeVenom.COLLECTION_INTERVAL);
        var ability = PetAbility.of(species);
        if (ability != null) abilityReady = Math.clamp(tag.longOrZero("AbilityReady"), 0, now + ability.cooldown);
        trustCandidate = isTame() ? null : tag.uuidOrNull("TrustCandidate");
        trust = trustCandidate == null ? 0 : Math.clamp(tag.intOr("Trust", 0), 0, Bond.TRUST_REQUIRED - 1);
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return switch (species) {
            case CRAB -> SoundEvents.TURTLE_HURT;
            case DEER -> SoundEvents.FOX_HURT;
            case HAMSTER -> SoundEvents.RABBIT_HURT;
            case CHAMELEON -> SoundEvents.TURTLE_HURT;
            case SNAKE -> SoundEvents.SILVERFISH_HURT;
            case RED_PANDA, FROSTCLAW_BADGER -> SoundEvents.FOX_HURT;
            case DEWBACK_SHREW, KILNCREST_JERBOA -> SoundEvents.RABBIT_HURT;
        };
    }

    @Override
    protected SoundEvent getDeathSound() {
        return switch (species) {
            case CRAB -> SoundEvents.TURTLE_DEATH;
            case DEER -> SoundEvents.FOX_DEATH;
            case HAMSTER -> SoundEvents.RABBIT_DEATH;
            case CHAMELEON -> SoundEvents.TURTLE_DEATH;
            case SNAKE -> SoundEvents.SILVERFISH_DEATH;
            case RED_PANDA, FROSTCLAW_BADGER -> SoundEvents.FOX_DEATH;
            case DEWBACK_SHREW, KILNCREST_JERBOA -> SoundEvents.RABBIT_DEATH;
        };
    }
}
