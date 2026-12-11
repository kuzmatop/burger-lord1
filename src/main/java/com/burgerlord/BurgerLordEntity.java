package com.burgerlord;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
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
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * Повелитель бургеров.
 *
 * Стадия 1: булочный громила в бумажном колпаке. Ближний бой + "Кетчуповый топот".
 * Стадия 2: настоящий бургер. Быстрее и сильнее + "Горчичное облако".
 */
public class BurgerLordEntity extends Monster {
    private static final EntityDataAccessor<Integer> STAGE =
            SynchedEntityData.defineId(BurgerLordEntity.class, EntityDataSerializers.INT);

    private final ServerBossEvent bossEvent = new ServerBossEvent(
            Component.translatable("entity.burgerlord.burger_lord"),
            BossEvent.BossBarColor.YELLOW, BossEvent.BossBarOverlay.NOTCHED_10);

    // ---- состояние (сохраняется только то, что важно) ----
    private int hitCount = 0;
    private boolean greeted = false;
    private boolean lowHpSaid = false;
    private boolean halfSummoned = false;
    private int tauntCooldown = 400;

    private static final String[] TAUNTS = {
            "Ты называешь это ударом? Моя бабушка бьёт сильнее, а она — булочка.",
            "Без кетчупа ты не воин!",
            "Я видел котлеты и посильнее тебя... Они были с луком.",
            "Хочешь добавки? У меня на всех хватит!",
            "Бегай-бегай, всё равно подрумянишься.",
            "Сыр на тебя, герой!",
            "В моём королевстве даже огурцы сильнее тебя."
    };

    // ---- служебные таймеры (не сохраняются) ----
    private int rebirthTicks = 0;
    private int stompCooldown = 100;
    private int stompWindup = 0;
    private int mustardCooldown = 200;

    public BurgerLordEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 500;
        this.setPersistenceRequired();
        this.bossEvent.setDarkenScreen(false);
        this.bossEvent.setCreateWorldFog(false);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, BossConstants.MAX_HEALTH_ATTRIBUTE)
                .add(Attributes.MOVEMENT_SPEED, BossConstants.STAGE1_SPEED)
                .add(Attributes.ATTACK_DAMAGE, BossConstants.STAGE1_ATTACK_DAMAGE)
                .add(Attributes.FOLLOW_RANGE, 48.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.8)
                .add(Attributes.ARMOR, 6.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(STAGE, 1);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.25, true));
        this.goalSelector.addGoal(2, new WaterAvoidingRandomStrollGoal(this, 0.6));
        this.goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 16.0f));
        this.goalSelector.addGoal(4, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    // ------------------------------------------------------------------ стадии

    public int getStage() {
        return this.entityData.get(STAGE);
    }

    private void applyStageStats() {
        boolean second = getStage() >= 2;
        getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(
                second ? BossConstants.STAGE2_ATTACK_DAMAGE : BossConstants.STAGE1_ATTACK_DAMAGE);
        getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(
                second ? BossConstants.STAGE2_SPEED : BossConstants.STAGE1_SPEED);
        bossEvent.setColor(second ? BossEvent.BossBarColor.RED : BossEvent.BossBarColor.YELLOW);
        MutableComponent name = Component.translatable("entity.burgerlord.burger_lord");
        if (second) name = name.append(Component.literal(" — II"));
        bossEvent.setName(name);
    }

    private void startStageTwo(ServerLevel level) {
        this.entityData.set(STAGE, 2);
        applyStageStats();
        this.setHealth(this.getMaxHealth());
        this.rebirthTicks = BossConstants.REBIRTH_TICKS;
        this.stompWindup = 0;
        this.stompCooldown = 80;
        this.mustardCooldown = 160;
        this.invulnerableTime = 40;

        level.broadcastEntityEvent(this, (byte) 35); // эффект сломавшегося тотема
        this.playSound(SoundEvents.RAVAGER_ROAR, 2.0f, 0.6f);
        level.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, getX(), getY() + 1.2, getZ(), 80, 0.6, 1.2, 0.6, 0.5);
        broadcast(level, "Ты думал, это конец? Теперь я — настоящий бургер!");
    }

    // ------------------------------------------------------------------ чат

    private MutableComponent say(String text) {
        return Component.literal("<")
                .append(Component.translatable("entity.burgerlord.burger_lord").withStyle(ChatFormatting.GOLD))
                .append(Component.literal("> "))
                .append(Component.literal(text).withStyle(ChatFormatting.RED));
    }

    private void broadcast(ServerLevel level, String text) {
        level.getServer().getPlayerList().broadcastSystemMessage(say(text), false);
    }

    // ------------------------------------------------------------------ бой

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (rebirthTicks > 0) return false; // во время перерождения неуязвим

        boolean bypass = source.is(DamageTypeTags.BYPASSES_INVULNERABILITY); // /kill и void
        if (!bypass) amount /= BossConstants.DAMAGE_DIVISOR;

        if (getStage() == 1 && !bypass && getHealth() - amount <= 0.0f) {
            startStageTwo(level);
            return false;
        }
        return super.hurtServer(level, source, amount);
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        boolean hit = super.doHurtTarget(level, target);
        if (hit && target instanceof Player) {
            hitCount++;
            if (hitCount % BossConstants.HIT_MESSAGE_EVERY == 0) {
                broadcast(level, "gg ez!");
            }
        }
        return hit;
    }

    @Override
    public void setTarget(LivingEntity target) {
        super.setTarget(target);
        if (target instanceof Player && !greeted && this.level() instanceof ServerLevel level) {
            greeted = true;
            this.playSound(SoundEvents.RAVAGER_ROAR, 1.5f, 0.8f);
            broadcast(level, "Кто посмел вторгнуться в мой дом?! Ты станешь начинкой!");
        }
    }

    /**
     * Таймер перерождения должен идти здесь, а не в customServerAiStep():
     * пока босс "immobile", ванильный ИИ (и customServerAiStep) вообще не вызывается,
     * из-за чего раньше он навсегда застревал неподвижным и неуязвимым.
     */
    @Override
    public void aiStep() {
        if (rebirthTicks > 0 && this.level() instanceof ServerLevel level) {
            rebirthTicks--;
            if (tickCount % 3 == 0) {
                level.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, getX(), getY() + 1.3, getZ(), 10, 0.5, 1.0, 0.5, 0.35);
            }
            if (rebirthTicks == 0) {
                this.playSound(SoundEvents.RAVAGER_ROAR, 1.5f, 0.7f);
                broadcast(level, "Котлетки, в атаку! Покажем им, что такое настоящий бургер!");
                BurgerMinionEntity.spawnAround(level, getX(), getY(), getZ(), 4, getTarget());
            }
        }
        super.aiStep();
    }

    @Override
    protected boolean isImmobile() {
        return super.isImmobile() || rebirthTicks > 0;
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        bossEvent.setProgress(Math.max(0.0f, this.getHealth() / this.getMaxHealth()));

        // во время перерождения (rebirthTicks) ничего не делаем; таймер идёт в aiStep()
        if (rebirthTicks > 0) return;

        // --- реплика при низком здоровье ---
        if (getStage() >= 2 && !lowHpSaid && getHealth() < getMaxHealth() * 0.25f) {
            lowHpSaid = true;
            broadcast(level, "Нет-нет-нет! Только не растопленный сыр! Котлетки, на помощь!");
            BurgerMinionEntity.spawnAround(level, getX(), getY(), getZ(), 2, getTarget());
        }

        // --- половина здоровья на первой стадии: зовём свиту ---
        if (getStage() == 1 && !halfSummoned && getHealth() < getMaxHealth() * 0.5f) {
            halfSummoned = true;
            broadcast(level, "Котлетки, ко мне! Королевство в опасности!");
            BurgerMinionEntity.spawnAround(level, getX(), getY(), getZ(), 3, getTarget());
        }

        LivingEntity target = getTarget();
        if (target == null || !target.isAlive()) return;
        double distSqr = this.distanceToSqr(target);

        // --- насмешки ---
        if (tauntCooldown > 0) {
            tauntCooldown--;
        } else {
            broadcast(level, TAUNTS[this.random.nextInt(TAUNTS.length)]);
            tauntCooldown = 500 + this.random.nextInt(400);
        }

        // --- топот (обе стадии) ---
        if (stompWindup > 0) {
            stompWindup--;
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.RED_CONCRETE.defaultBlockState()),
                    getX(), getY() + 0.1, getZ(), 6, 1.2, 0.1, 1.2, 0.05);
            if (stompWindup == 0) stomp(level);
        } else if (stompCooldown > 0) {
            stompCooldown--;
        } else if (distSqr < 7.0 * 7.0) {
            stompWindup = BossConstants.STOMP_WINDUP_TICKS;
            this.playSound(SoundEvents.IRON_GOLEM_ATTACK, 1.5f, 0.5f);
        }

        // --- горчичное облако (только стадия 2) ---
        if (getStage() >= 2) {
            if (mustardCooldown > 0) {
                mustardCooldown--;
            } else if (distSqr < 10.0 * 10.0) {
                mustardCloud(level);
                mustardCooldown = BossConstants.MUSTARD_COOLDOWN;
            }
        }
    }

    /** Кетчуповый топот: урон и отбрасывание всех игроков вокруг. */
    private void stomp(ServerLevel level) {
        boolean second = getStage() >= 2;
        float damage = second ? BossConstants.STOMP_DAMAGE_STAGE2 : BossConstants.STOMP_DAMAGE_STAGE1;
        double radius = BossConstants.STOMP_RADIUS;

        for (Player p : level.getEntitiesOfClass(Player.class, getBoundingBox().inflate(radius, 2.0, radius),
                e -> e.isAlive() && !e.isSpectator())) {
            double dx = p.getX() - getX();
            double dz = p.getZ() - getZ();
            double len = Math.sqrt(dx * dx + dz * dz);
            if (len > radius) continue;
            len = Math.max(len, 0.1);
            p.hurtServer(level, this.damageSources().mobAttack(this), damage);
            p.push(dx / len * 1.4, 0.7, dz / len * 1.4);
            p.hurtMarked = true;
        }

        BlockState ketchup = Blocks.RED_CONCRETE.defaultBlockState();
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, ketchup),
                getX(), getY() + 0.2, getZ(), 120, radius * 0.4, 0.2, radius * 0.4, 0.3);
        level.sendParticles(ParticleTypes.POOF, getX(), getY() + 0.2, getZ(), 40, radius * 0.4, 0.1, radius * 0.4, 0.05);
        this.playSound(SoundEvents.ANVIL_LAND, 2.0f, 0.5f);
        stompCooldown = second ? BossConstants.STOMP_COOLDOWN_STAGE2 : BossConstants.STOMP_COOLDOWN_STAGE1;
    }

    /** Горчичное облако: Голод + Отравление (не смертельное) всем игрокам рядом. */
    private void mustardCloud(ServerLevel level) {
        double r = BossConstants.MUSTARD_RADIUS;
        for (Player p : level.getEntitiesOfClass(Player.class, getBoundingBox().inflate(r, 3.0, r),
                e -> e.isAlive() && !e.isSpectator())) {
            p.addEffect(new MobEffectInstance(MobEffects.HUNGER, 200, 1));
            p.addEffect(new MobEffectInstance(MobEffects.POISON, 100, 0));
        }
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.YELLOW_CONCRETE_POWDER.defaultBlockState()),
                getX(), getY() + 1.0, getZ(), 200, r * 0.35, 1.0, r * 0.35, 0.05);
        this.playSound(SoundEvents.SLIME_SQUISH, 2.0f, 0.5f);
    }

    // ------------------------------------------------------------------ смерть и лут

    @Override
    public void die(DamageSource source) {
        super.die(source);
        bossEvent.removeAllPlayers();
        if (this.level() instanceof ServerLevel level) {
            broadcast(level, "Я был самым сильным бургером, но теперь это ты.");
        }
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, source, recentlyHit);
        ItemEntity drop = this.spawnAtLocation(level, new ItemStack(ModItems.BURGER.get()));
        if (drop != null) {
            drop.setGlowingTag(true);
            drop.setUnlimitedLifetime();
            drop.setInvulnerable(true);
        }
    }

    // ------------------------------------------------------------------ боссбар

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        bossEvent.addPlayer(player);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        bossEvent.removePlayer(player);
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    // ------------------------------------------------------------------ звуки

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.ZOMBIE_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.IRON_GOLEM_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.IRON_GOLEM_DEATH;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(SoundEvents.IRON_GOLEM_STEP, 1.0f, 0.8f);
    }

    // ------------------------------------------------------------------ сохранение

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("BurgerStage", getStage());
        output.putInt("BurgerHits", hitCount);
        output.putBoolean("BurgerGreeted", greeted);
        output.putBoolean("BurgerLowHpSaid", lowHpSaid);
        output.putBoolean("BurgerHalfSummoned", halfSummoned);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.entityData.set(STAGE, input.getIntOr("BurgerStage", 1));
        this.hitCount = input.getIntOr("BurgerHits", 0);
        this.greeted = input.getBooleanOr("BurgerGreeted", false);
        this.lowHpSaid = input.getBooleanOr("BurgerLowHpSaid", false);
        this.halfSummoned = input.getBooleanOr("BurgerHalfSummoned", false);
        applyStageStats();
    }
}
