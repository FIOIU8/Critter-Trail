package io.github.crittertrail;

import java.util.EnumSet;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;

/** Wild snakes strike at close range after giving the player time to move away. */
final class SnakeDefenseGoal extends Goal {
    static final int WARNING_TICKS = 12;
    static final int STRIKE_TICKS = 8;
    static final byte WARN_CUE = 80, STRIKE_CUE = 81;
    private static final double REACH = 1.8;
    private static final int PAUSE_TICKS = 42;
    private final TrailPet snake;
    private @Nullable Player threat;
    private int windup;
    private int ready;

    SnakeDefenseGoal(TrailPet snake) {
        this.snake = snake;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (!defensive() || snake.tickCount < ready) return false;
        threat = snake.level().getNearestPlayer(snake.getX(), snake.getY(), snake.getZ(), REACH,
                entity -> entity instanceof Player player && threatens(player));
        return threat != null;
    }

    @Override
    public boolean canContinueToUse() {
        return windup > 0 && defensive() && threat != null && threatens(threat);
    }

    private boolean defensive() {
        return !snake.isTame() && !snake.isBaby() && snake.level().getDifficulty() != Difficulty.PEACEFUL;
    }

    private boolean threatens(Player player) {
        var treat = PetRegistry.of(PetSpecies.SNAKE).treat().get();
        return player.isAlive() && !player.isSpectator() && !player.isCreative() && !player.isShiftKeyDown()
                && !player.getMainHandItem().is(treat) && !player.getOffhandItem().is(treat)
                && snake.distanceToSqr(player) <= REACH * REACH && snake.hasLineOfSight(player);
    }

    @Override
    public void start() {
        windup = WARNING_TICKS;
        snake.getNavigation().stop();
        snake.level().broadcastEntityEvent(snake, WARN_CUE);
        snake.playSound(SnakeVenom.HISS.get(), .95F, .96F + snake.getRandom().nextFloat() * .12F);
    }

    @Override
    public boolean requiresUpdateEveryTick() { return true; }

    @Override
    public void tick() {
        if (threat == null) return;
        snake.getLookControl().setLookAt(threat, 40F, 25F);
        if (windup > 0 && --windup == 0 && defensive() && threatens(threat)) {
            snake.level().broadcastEntityEvent(snake, STRIKE_CUE);
            snake.attackPetTarget(threat);
        }
    }

    @Override
    public void stop() {
        threat = null;
        ready = snake.tickCount + PAUSE_TICKS;
    }
}
