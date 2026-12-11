package com.burgerlord;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

/**
 * Котлетка — маленький прислужник Повелителя. Живёт в его королевстве (рядом с домом),
 * сам не лезет, пока босс спокоен, но как только босс начинает драться — набрасывается на ту же цель.
 */
public class BurgerMinionEntity extends Monster {

    public BurgerMinionEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 5;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 30.0)
                .add(Attributes.MOVEMENT_SPEED, 0.38)
                .add(Attributes.ATTACK_DAMAGE, 6.0)
                .add(Attributes.FOLLOW_RANGE, 40.0)
                .add(Attributes.ARMOR, 2.0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.3, true));
        this.goalSelector.addGoal(2, new WaterAvoidingRandomStrollGoal(this, 0.8));
        this.goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 10.0f));
        this.goalSelector.addGoal(4, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    /** Если рядом дерётся босс — присоединяемся к его цели. */
    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        if (this.getTarget() == null && this.tickCount % 10 == 0) {
            Player lurer = BurgerPeace.findLurer(this, 12.0);
            if (lurer != null && this.distanceToSqr(lurer) > 6.0) this.getNavigation().moveTo(lurer, 1.0);
        }
        if (this.getTarget() == null && this.tickCount % 20 == 0) {
            for (BurgerLordEntity boss : level.getEntitiesOfClass(BurgerLordEntity.class,
                    this.getBoundingBox().inflate(48.0), e -> e.isAlive())) {
                LivingEntity bossTarget = boss.getTarget();
                if (bossTarget instanceof Player) {
                    this.setTarget(bossTarget);
                    break;
                }
            }
        }
    }

    /** Перемирие: еда Артемки успокаивает и котлеток. */
    @Override
    public void setTarget(LivingEntity target) {
        if (target instanceof Player p && BurgerPeace.isAppeased(p)) target = null;
        super.setTarget(target);
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (source.getEntity() instanceof Player p) BurgerPeace.clear(p);
        return super.hurtServer(level, source, amount);
    }

    /** Баг-фикс: не бьёт сквозь блоки. */
    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        if (!this.hasLineOfSight(target)) return false;
        return super.doHurtTarget(level, target);
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, source, recentlyHit);
        this.spawnAtLocation(level, new ItemStack(Items.COOKED_BEEF, 1 + this.random.nextInt(2)));
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.SLIME_SQUISH;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.SLIME_SQUISH;
    }

    /** Вызывает котлеток вокруг точки (не больше 10 штук поблизости). */
    public static void spawnAround(ServerLevel level, double x, double y, double z, int count, LivingEntity target, int cap) {
        int existing = level.getEntitiesOfClass(BurgerMinionEntity.class,
                new AABB(x - 40, y - 20, z - 40, x + 40, y + 20, z + 40)).size();
        if (existing >= cap) return;
        for (int i = 0; i < count && existing + i < cap; i++) {
            BurgerMinionEntity m = ModEntities.BURGER_MINION.get().create(level, EntitySpawnReason.EVENT);
            if (m == null) continue;
            double ang = level.getRandom().nextDouble() * Math.PI * 2.0;
            double r = 1.5 + level.getRandom().nextDouble() * (count > 8 ? 5.0 : 1.5);
            m.snapTo(x + Math.cos(ang) * r, y, z + Math.sin(ang) * r,
                    (float) (level.getRandom().nextDouble() * 360.0), 0.0f);
            if (target != null) m.setTarget(target);
            level.addFreshEntity(m);
            level.sendParticles(ParticleTypes.POOF, m.getX(), m.getY() + 0.5, m.getZ(), 8, 0.3, 0.3, 0.3, 0.02);
        }
    }
}
