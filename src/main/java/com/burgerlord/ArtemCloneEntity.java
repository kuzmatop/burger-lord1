package com.burgerlord;

import java.util.UUID;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Клон Артёма. У него болит голова, а лицо в креме. Пока голова болит — стоит, держится за неё и ворчит.
 * После приступа может чихнуть кремом (слепота и замедление рядом). Дай ему таблетку — станет союзником.
 */
public class ArtemCloneEntity extends PathfinderMob {
    private static final EntityDataAccessor<Boolean> HEADACHE = SynchedEntityData.defineId(ArtemCloneEntity.class, (EntityDataSerializer) EntityDataSerializers.BOOLEAN);
    private static final String[] MOANS = new String[]{
        "Ой, голова... кто-нибудь, дайте таблетку!",
        "Мигрень! А ещё крем в глазах...",
        "Я клон, но голова болит как у оригинала.",
        "Не кричи! Голова!",
        "Кто засунул мне лицо в торт?!",
        "Там что-то звенит... это моя голова?",
        "Таблетку... полцарства за таблетку!"};
    private static final String[] ALLY_LINES = new String[]{
        "Спасибо за таблетку! Я теперь за тебя!",
        "Голова прошла! Кого бьём?",
        "Я твой клон-телохранитель. С кремом.",
        "Ай... нет, всё хорошо. Вперёд!"};
    private int headacheTicks = 0;
    private int calmTicks = 100;
    private int sneezeWindup = 0;
    private int moanCooldown = 60;
    private UUID owner = null;
    private int allyTicks = 0;
    private int painFreeTicks = 0;

    public ArtemCloneEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        this.setPersistenceRequired();
        this.xpReward = 10;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes().add(Attributes.MAX_HEALTH, 40.0).add(Attributes.MOVEMENT_SPEED, 0.28)
                .add(Attributes.ATTACK_DAMAGE, 5.0).add(Attributes.FOLLOW_RANGE, 32.0);
    }

    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(HEADACHE, (Object) false);
    }

    protected void registerGoals() {
        this.goalSelector.addGoal(0, (Goal) new FloatGoal((Mob) this));
        this.goalSelector.addGoal(1, (Goal) new MeleeAttackGoal((PathfinderMob) this, 1.2, true));
        this.goalSelector.addGoal(2, (Goal) new WaterAvoidingRandomStrollGoal((PathfinderMob) this, 0.7));
        this.goalSelector.addGoal(3, (Goal) new LookAtPlayerGoal((Mob) this, Player.class, 8.0f));
        this.goalSelector.addGoal(4, (Goal) new RandomLookAroundGoal((Mob) this));
        this.targetSelector.addGoal(1, (Goal) new HurtByTargetGoal((PathfinderMob) this, new Class[0]));
    }

    public boolean isHeadache() {
        return (Boolean) this.entityData.get(HEADACHE);
    }

    public boolean isAlly() {
        return this.owner != null && this.allyTicks > 0;
    }

    protected boolean isImmobile() {
        return super.isImmobile() || this.isHeadache();
    }

    private void say(ServerLevel level, String text) {
        Component msg = Component.literal("<").append(Component.translatable("entity.burgerlord.artem_clone")).append(Component.literal("> " + text));
        for (Player p : level.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(14.0))) {
            p.displayClientMessage(msg, false);
        }
    }

    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        if (this.painFreeTicks > 0) --this.painFreeTicks;
        // --- союзник ---
        if (this.owner != null) {
            --this.allyTicks;
            Player p = level.getPlayerByUUID(this.owner);
            if (this.allyTicks <= 0 || p == null) {
                this.owner = null;
                this.setTarget(null);
            } else {
                if (this.tickCount % 10 == 0) {
                    double d = this.distanceToSqr((Entity) p);
                    if (d > 576.0) {
                        this.snapTo(p.getX() + 1.5, p.getY(), p.getZ(), this.getYRot(), 0.0f);
                    } else if (d > 25.0 && !this.isHeadache()) {
                        this.getNavigation().moveTo((Entity) p, 1.2);
                    }
                }
                if (this.tickCount % 15 == 0 && (this.getTarget() == null || !this.getTarget().isAlive())) {
                    LivingEntity best = null;
                    double bd = 144.0;
                    for (Monster m : level.getEntitiesOfClass(Monster.class, p.getBoundingBox().inflate(12.0), e -> e.isAlive())) {
                        double d = m.distanceToSqr((Entity) p);
                        if (d < bd) { bd = d; best = m; }
                    }
                    if (best != null) this.setTarget(best);
                }
            }
        }
        // --- мигрень ---
        if (this.isHeadache()) {
            --this.headacheTicks;
            if (this.tickCount % 8 == 0) {
                level.sendParticles(ParticleTypes.ANGRY_VILLAGER, this.getX(), this.getY() + 2.2, this.getZ(), 1, 0.3, 0.1, 0.3, 0.0);
                level.sendParticles(ParticleTypes.CRIT, this.getX(), this.getY() + 2.0, this.getZ(), 3, 0.35, 0.2, 0.35, 0.1);
            }
            if (--this.moanCooldown <= 0) {
                this.moanCooldown = 70;
                this.say(level, this.isAlly() ? "Ай... секунду, только голова..." : MOANS[this.random.nextInt(MOANS.length)]);
                this.playSound(SoundEvents.VILLAGER_NO, 1.0f, 0.7f);
            }
            if (this.headacheTicks <= 0) {
                this.entityData.set(HEADACHE, (Object) false);
                this.calmTicks = 160 + this.random.nextInt(200);
                if (!this.isAlly() && this.random.nextInt(100) < 45) this.sneezeWindup = 20;
            }
        } else {
            --this.calmTicks;
            if (this.calmTicks <= 0 && this.painFreeTicks <= 0 && this.getTarget() == null) {
                this.entityData.set(HEADACHE, (Object) true);
                this.headacheTicks = 100 + this.random.nextInt(100);
                this.getNavigation().stop();
            }
        }
        // --- кремовый чих ---
        if (this.sneezeWindup > 0) {
            --this.sneezeWindup;
            if (this.sneezeWindup == 0) {
                this.say(level, "А-А-АПЧХИ!");
                this.playSound(SoundEvents.SLIME_SQUISH, 1.5f, 0.6f);
                level.sendParticles(ParticleTypes.POOF, this.getX(), this.getY() + 1.6, this.getZ(), 40, 1.2, 0.6, 1.2, 0.1);
                for (Player p : level.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(3.5))) {
                    if (p.getUUID().equals(this.owner)) continue;
                    p.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 60, 0));
                    p.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 100, 1));
                    p.displayClientMessage(Component.literal("Вас накрыло кремом!"), true);
                }
            }
        }
    }

    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (held.is(ModItems.HEADACHE_PILL.get())) {
            if (!player.level().isClientSide() && player.level() instanceof ServerLevel) {
                ServerLevel level = (ServerLevel) player.level();
                if (!player.hasInfiniteMaterials()) held.shrink(1);
                this.owner = player.getUUID();
                this.allyTicks = 12000;
                this.painFreeTicks = 1200;
                this.entityData.set(HEADACHE, (Object) false);
                this.setTarget(null);
                this.setHealth(this.getMaxHealth());
                level.sendParticles(ParticleTypes.HAPPY_VILLAGER, this.getX(), this.getY() + 1.5, this.getZ(), 20, 0.5, 0.8, 0.5, 0.02);
                this.say(level, ALLY_LINES[this.random.nextInt(ALLY_LINES.length)]);
                player.displayClientMessage(Component.literal("Клон Артёма теперь с вами на 10 минут!"), true);
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        Entity src = source.getEntity();
        if (src instanceof Player && this.owner != null && ((Player) src).getUUID().equals(this.owner)) {
            return false;
        }
        boolean r = super.hurtServer(level, source, amount);
        if (r && this.isHeadache()) this.moanCooldown = 0;
        return r;
    }

    protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, source, recentlyHit);
        this.spawnAtLocation(level, new ItemStack(ModItems.COIN.get(), 2 + this.random.nextInt(4)));
        this.spawnAtLocation(level, new ItemStack(ModItems.CREAM_PIE.get(), 1));
        if (this.random.nextInt(100) < 25) this.spawnAtLocation(level, new ItemStack(ModItems.HEADACHE_PILL.get(), 1));
    }

    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.VILLAGER_HURT;
    }

    protected SoundEvent getDeathSound() {
        return SoundEvents.VILLAGER_DEATH;
    }
}
