package com.x29naybla.bos_core.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.EatBlockGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.predicate.BlockStatePredicate;
import org.spongepowered.asm.mixin.*;

import java.util.function.Predicate;

@Mixin(EatBlockGoal.class)
public abstract class EatBlockGoalMixin extends Goal {
    @Shadow
    private static final Predicate<BlockState> IS_TALL_GRASS = BlockStatePredicate.forBlock(Blocks.SHORT_GRASS);
    @Mutable
    @Final
    @Shadow
    private final Mob mob;
    @Mutable
    @Final
    @Shadow
    private final Level level;
    @Shadow
    private int eatAnimationTick;

    protected EatBlockGoalMixin(Mob mob) {
        this.mob = mob;
        this.level = mob.level();
    }

    /**
     * @author 29Naybla
     * @reason Making sheep consume the grass only if they use it to grow wool
     */
    @Overwrite
    @Override
    public void tick() {
        this.eatAnimationTick = Math.max(0, this.eatAnimationTick - 1);
        if (this.eatAnimationTick == this.adjustedTickDelay(4)) {
            BlockPos blockpos = this.mob.blockPosition();
            if (IS_TALL_GRASS.test(this.level.getBlockState(blockpos))) {
                if (net.neoforged.neoforge.event.EventHooks.canEntityGrief(this.level, this.mob)) {
                    if (mob instanceof Sheep sheep && sheep.isSheared()) this.level.destroyBlock(blockpos, false);
                }

                this.mob.ate();
            } else {
                BlockPos blockpos1 = blockpos.below();
                if (this.level.getBlockState(blockpos1).is(Blocks.GRASS_BLOCK)) {
                    if (net.neoforged.neoforge.event.EventHooks.canEntityGrief(this.level, this.mob)) {
                        if (mob instanceof Sheep sheep && sheep.isSheared()) {
                            this.level.levelEvent(2001, blockpos1, Block.getId(Blocks.GRASS_BLOCK.defaultBlockState()));
                            this.level.setBlock(blockpos1, Blocks.DIRT.defaultBlockState(), 2);
                        }
                    }

                    this.mob.ate();
                }
            }
        }
    }
}
