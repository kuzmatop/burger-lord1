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
import net.minecraft.world.phys.Vec3;

/**
 * Артемка — Повелитель бургеров.
 * В деревне у него 2 стадии, в собственном королевстве — 5.
 *
 * 1: кухонный громила; 2: настоящий бургер; 3: Король Бургеров (корона, плащ);
 * 4: Демон Кетчупа (рога, шипы); 5: Мега-Бургер (гигантская булка, крылья).
 */
public class BurgerLordEntity extends Monster {
    private static final EntityDataAccessor<Integer> STAGE =
            SynchedEntityData.defineId(BurgerLordEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> MAX_STAGE =
            SynchedEntityData.defineId(BurgerLordEntity.class, EntityDataSerializers.INT);

    private static final BossEvent.BossBarColor[] BAR_COLORS = {
            BossEvent.BossBarColor.YELLOW, BossEvent.BossBarColor.RED, BossEvent.BossBarColor.PURPLE,
            BossEvent.BossBarColor.PINK, BossEvent.BossBarColor.WHITE};
    private static final String[] ROMAN = {"", " — II", " — III", " — IV", " — V"};
    private static final String[] STAGE_LINES = {
            "",
            "Ты думал, это конец? Теперь я — настоящий бургер!",
            "Вторая форма была разминкой! Склонись перед Королём Бургеров!",
            "Кетчуп закипает... Узри Демона Кетчупа!",
            "Последний рубеж! Мега-Бургер, пробудись!"};
    private static final String[] TAUNTS = {
            "Ты называешь это ударом? Моя бабушка бьёт сильнее, а она — булочка.",
            "Без кетчупа ты не воин!",
            "Я видел котлеты и посильнее тебя... Они были с луком.",
            "Хочешь добавки? У меня на всех хватит!",
            "Бегай-бегай, всё равно подрумянишься.",
            "Сыр на тебя, герой!",
            "В моём королевстве даже огурцы сильнее тебя."};

    private final ServerBossEvent bossEvent = new ServerBossEvent(
            Component.translatable("entity.burgerlord.burger_lord"),
            BossEvent.BossBarColor.YELLOW, BossEvent.BossBarOverlay.NOTCHED_10);

    private int hitCount = 0;
    private boolean greeted = false;
    private boolean lastStandDone = false;
    private boolean halfSummoned = false;

    private int rebirthTicks = 0;
    private int stompCooldown = 100;
    private int stompWindup = 0;
    private int mustardCooldown = 200;
    private int rainCooldown = 200;
    private int rainTimer = 0;
    private Vec3 rainPos = null;
    private int summonCooldown = 300;
    private int tauntCooldown = 400;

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
                .add(Attributes.MOVEMENT_SPEED, BossConstants.STAGE_SPEED[0])
                .add(Attributes.ATTACK_DAMAGE, BossConstants.STAGE_ATTACK[0])
                .add(Attributes.FOLLOW_RANGE, 48.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.8)
                .add(Attributes.ARMOR, 6.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(STAGE, 1);
        builder.define(MAX_STAGE, BossConstants.VILLAGE_STAGES);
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

    public int getMaxStage() {
        return this.entityData.get(MAX_STAGE);
    }

    /** Превращает босса в хозяина королевства (5 стадий). */
    public void makeKingdomLord() {
        this.entityData.set(MAX_STAGE, BossConstants.KINGDOM_STAGES);
    }

    private int idx() {
        return Math.max(0, Math.min(getStage(), BossConstants.STAGE_ATTACK.length) - 1);
    }

    private void applyStageStats() {
        int i = idx();
        getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(BossConstants.STAGE_ATTACK[i]);
        getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(BossConstants.STAGE_SPEED[i]);
        bossEvent.setColor(BAR_COLORS[i]);
        bossEvent.setName(Component.translatable("entity.burgerlord.burger_lord").append(Component.literal(ROMAN[i])));
    }

    private void startNextStage(ServerLevel level) {
        this.entityData.set(STAGE, getStage() + 1);
        applyStageStats();
        this.setHealth(this.getMaxHealth());
        this.rebirthTicks = BossConstants.REBIRTH_TICKS;
        this.stompWindup = 0;
        this.stompCooldown = 80;
        this.mustardCooldown = 160;
        this.rainTimer = 0;
        this.invulnerableTime = 40;

        level.broadcastEntityEvent(this, (byte) 35); // эффект сломавшегося тотема
        this.playSound(SoundEvents.RAVAGER_ROAR, 2.0f, 0.6f);
        level.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, getX(), getY() + 1.2, getZ(), 80, 0.6, 1.2, 0.6, 0.5);
        say(level, STAGE_LINES[Math.min(getStage() - 1, STAGE_LINES.length - 1)]);
    }

    // ------------------------------------------------------------------ чат

    private MutableComponent line(String text) {
        return Component.literal("<")
                .append(Component.translatable("entity.burgerlord.burger_lord").withStyle(ChatFormatting.GOLD))
                .append(Component.literal("> "))
                .append(Component.literal(text).withStyle(ChatFormatting.RED));
    }

    public void say(ServerLevel level, String text) {
        level.getServer().getPlayerList().broadcastSystemMessage(line(text), false);
    }

    // ------------------------------------------------------------------ бой

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (rebirthTicks > 0) return false;
        if (source.getEntity() instanceof Player p) BurgerPeace.clear(p); // ударил — перемирие кончилось

        boolean bypass = source.is(DamageTypeTags.BYPASSES_INVULNERABILITY);
        if (!bypass) amount /= BossConstants.DAMAGE_DIVISOR;

        if (getStage() < getMaxStage() && !bypass && getHealth() - amount <= 0.0f) {
            startNextStage(level);
            return false;
        }
        return super.hurtServer(level, source, amount);
    }

    /** Баг-фикс: раньше бил сквозь блоки. Теперь удар засчитывается только при прямой видимости цели. */
    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        if (target instanceof Player p && BurgerPeace.isAppeased(p)) return false;
        if (!this.hasLineOfSight(target)) return false;
        boolean hit = super.doHurtTarget(level, target);
        if (hit && target instanceof Player) {
            hitCount++;
            if (hitCount % BossConstants.HIT_MESSAGE_EVERY == 0) {
                say(level, "gg ez!");
            }
        }
        return hit;
    }

    @Override
    public void setTarget(LivingEntity target) {
        if (target instanceof Player p && BurgerPeace.isAppeased(p)) {
            target = null;
        }
        super.setTarget(target);
        if (target instanceof Player && !greeted && this.level() instanceof ServerLevel level) {
            greeted = true;
            this.playSound(SoundEvents.RAVAGER_ROAR, 1.5f, 0.8f);
            say(level, "Кто посмел вторгнуться в моё королевство?! Ты станешь начинкой!");
        }
    }

    @Override
    protected boolean isImmobile() {
        return super.isImmobile() || rebirthTicks > 0;
    }

    /** Таймер перерождения идёт здесь: в customServerAiStep он не вызывается, пока босс "immobile". */
    @Override
    public void aiStep() {
        if (rebirthTicks > 0 && this.level() instanceof ServerLevel level) {
            rebirthTicks--;
            if (tickCount % 3 == 0) {
                level.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, getX(), getY() + 1.3, getZ(), 10, 0.5, 1.0, 0.5, 0.35);
            }
            if (rebirthTicks == 0) {
                this.playSound(SoundEvents.RAVAGER_ROAR, 1.5f, 0.7f);
                say(level, "Котлетки, в атаку!");
                BurgerMinionEntity.spawnAround(level, getX(), getY(), getZ(), 2 + getStage(), getTarget(),
                        BossConstants.MINION_CAP_NORMAL);
            }
        }
        super.aiStep();
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        bossEvent.setProgress(Math.max(0.0f, this.getHealth() / this.getMaxHealth()));
        if (rebirthTicks > 0) return;

        // --- последний рубеж: у финальной стадии осталась четверть HP -> 20 котлеток ---
        if (getStage() >= getMaxStage() && !lastStandDone && getHealth() < getMaxHealth() * 0.25f) {
            lastStandDone = true;
            say(level, "Нет-нет-нет! Только не растопленный сыр! ВСЕ КОТЛЕТКИ КО МНЕ!");
            this.playSound(SoundEvents.RAVAGER_ROAR, 2.0f, 0.5f);
            BurgerMinionEntity.spawnAround(level, getX(), getY(), getZ(), BossConstants.LAST_STAND_MINIONS,
                    getTarget(), BossConstants.MINION_CAP_LAST_STAND);
        }
        if (getStage() == 1 && !halfSummoned && getHealth() < getMaxHealth() * 0.5f) {
            halfSummoned = true;
            say(level, "Котлетки, ко мне! Королевство в опасности!");
            BurgerMinionEntity.spawnAround(level, getX(), getY(), getZ(), 3, getTarget(), BossConstants.MINION_CAP_NORMAL);
        }

        LivingEntity target = getTarget();
        if (target == null || !target.isAlive()) {
            // подманивание: игрок с едой в руке
            Player lurer = BurgerPeace.findLurer(this, 14.0);
            if (lurer != null) {
                if (this.distanceToSqr(lurer) > 9.0) this.getNavigation().moveTo(lurer, 1.0);
                else this.getNavigation().stop();
                this.getLookControl().setLookAt(lurer, 30.0f, 30.0f);
            }
            return;
        }
        double distSqr = this.distanceToSqr(target);

        // --- насмешки ---
        if (tauntCooldown > 0) {
            tauntCooldown--;
        } else {
            say(level, TAUNTS[this.random.nextInt(TAUNTS.length)]);
            tauntCooldown = 500 + this.random.nextInt(400);
        }

        // --- топот (все стадии) ---
        if (stompWindup > 0) {
            stompWindup--;
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.RED_CONCRETE.defaultBlockState()),
                    getX(), getY() + 0.1, getZ(), 6, 1.2, 0.1, 1.2, 0.05);
            if (stompWindup == 0) stomp(level);
        } else if (stompCooldown > 0) {
            stompCooldown--;
        } else if (distSqr < 7.0 * 7.0 && this.hasLineOfSight(target)) {
            stompWindup = BossConstants.STOMP_WINDUP_TICKS;
            this.playSound(SoundEvents.IRON_GOLEM_ATTACK, 1.5f, 0.5f);
        }

        // --- горчичное облако (стадия 2+) ---
        if (getStage() >= 2) {
            if (mustardCooldown > 0) {
                mustardCooldown--;
            } else if (distSqr < 10.0 * 10.0) {
                mustardCloud(level);
                mustardCooldown = BossConstants.MUSTARD_COOLDOWN;
            }
        }

        // --- котлетопад (стадия 3+): метеорит в точку, где стоит игрок ---
        if (getStage() >= 3) {
            if (rainTimer > 0) {
                rainTimer--;
                if (rainPos != null) {
                    level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.BROWN_CONCRETE.defaultBlockState()),
                            rainPos.x, rainPos.y + 0.2, rainPos.z, 14, BossConstants.RAIN_RADIUS * 0.5, 0.1,
                            BossConstants.RAIN_RADIUS * 0.5, 0.02);
                    level.sendParticles(ParticleTypes.CRIT, rainPos.x, rainPos.y + 6.0, rainPos.z, 6, 0.4, 3.0, 0.4, 0.1);
                    if (rainTimer == 0) cutletRainImpact(level);
                }
            } else if (rainCooldown > 0) {
                rainCooldown--;
            } else if (distSqr < 24.0 * 24.0) {
                rainPos = target.position();
                rainTimer = BossConstants.RAIN_WARNING_TICKS;
                rainCooldown = BossConstants.RAIN_COOLDOWN;
                say(level, "Котлетопад!");
            }
        }

        // --- вызов свиты (стадия 4+) ---
        if (getStage() >= 4) {
            if (summonCooldown > 0) {
                summonCooldown--;
            } else {
                summonCooldown = BossConstants.SUMMON_COOLDOWN;
                BurgerMinionEntity.spawnAround(level, getX(), getY(), getZ(), 3, target, BossConstants.MINION_CAP_NORMAL);
            }
        }
    }

    private float stompDamage() {
        return getStage() >= 2 ? BossConstants.STOMP_DAMAGE_LATER + (getStage() - 2) * 3.0f : BossConstants.STOMP_DAMAGE_STAGE1;
    }

    private void stomp(ServerLevel level) {
        double radius = BossConstants.STOMP_RADIUS;
        for (Player p : level.getEntitiesOfClass(Player.class, getBoundingBox().inflate(radius, 2.0, radius),
                e -> e.isAlive() && !e.isSpectator() && !BurgerPeace.isAppeased(e))) {
            if (!this.hasLineOfSight(p)) continue; // сквозь стены не бьёт
            double dx = p.getX() - getX();
            double dz = p.getZ() - getZ();
            double len = Math.sqrt(dx * dx + dz * dz);
            if (len > radius) continue;
            len = Math.max(len, 0.1);
            p.hurtServer(level, this.damageSources().mobAttack(this), stompDamage());
            p.push(dx / len * 1.4, 0.7, dz / len * 1.4);
            p.hurtMarked = true;
        }
        BlockState ketchup = Blocks.RED_CONCRETE.defaultBlockState();
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, ketchup),
                getX(), getY() + 0.2, getZ(), 120, radius * 0.4, 0.2, radius * 0.4, 0.3);
        level.sendParticles(ParticleTypes.POOF, getX(), getY() + 0.2, getZ(), 40, radius * 0.4, 0.1, radius * 0.4, 0.05);
        this.playSound(SoundEvents.ANVIL_LAND, 2.0f, 0.5f);
        stompCooldown = getStage() >= 2 ? BossConstants.STOMP_COOLDOWN_LATER : BossConstants.STOMP_COOLDOWN_STAGE1;
    }

    private void mustardCloud(ServerLevel level) {
        double r = BossConstants.MUSTARD_RADIUS;
        for (Player p : level.getEntitiesOfClass(Player.class, getBoundingBox().inflate(r, 3.0, r),
                e -> e.isAlive() && !e.isSpectator() && !BurgerPeace.isAppeased(e))) {
            p.addEffect(new MobEffectInstance(MobEffects.HUNGER, 200, 1));
            p.addEffect(new MobEffectInstance(MobEffects.POISON, 100, 0));
        }
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.YELLOW_CONCRETE_POWDER.defaultBlockState()),
                getX(), getY() + 1.0, getZ(), 200, r * 0.35, 1.0, r * 0.35, 0.05);
        this.playSound(SoundEvents.SLIME_SQUISH, 2.0f, 0.5f);
    }

    private void cutletRainImpact(ServerLevel level) {
        double r = BossConstants.RAIN_RADIUS;
        float dmg = 12.0f + getStage() * 2.0f;
        for (Player p : level.getEntitiesOfClass(Player.class,
                new net.minecraft.world.phys.AABB(rainPos.x - r, rainPos.y - 2, rainPos.z - r, rainPos.x + r, rainPos.y + 3, rainPos.z + r),
                e -> e.isAlive() && !e.isSpectator() && !BurgerPeace.isAppeased(e))) {
            p.hurtServer(level, this.damageSources().mobAttack(this), dmg);
        }
        level.sendParticles(ParticleTypes.EXPLOSION, rainPos.x, rainPos.y + 0.5, rainPos.z, 6, 1.0, 0.5, 1.0, 0.0);
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.BROWN_CONCRETE.defaultBlockState()),
                rainPos.x, rainPos.y + 0.5, rainPos.z, 100, r * 0.5, 0.6, r * 0.5, 0.3);
        this.playSound(SoundEvents.ANVIL_LAND, 2.0f, 0.4f);
        rainPos = null;
    }

    // ------------------------------------------------------------------ смерть и лут

    @Override
    public void die(DamageSource source) {
        super.die(source);
        bossEvent.removeAllPlayers();
        if (this.level() instanceof ServerLevel level) {
            say(level, "Я был самым сильным бургером, но теперь это ты.");
        }
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, source, recentlyHit);
        int count = getMaxStage() >= BossConstants.KINGDOM_STAGES ? BossConstants.KINGDOM_BURGER_DROPS : 1;
        for (int i = 0; i < count; i++) {
            ItemEntity drop = this.spawnAtLocation(level, new ItemStack(ModItems.BURGER.get()));
            if (drop != null) {
                drop.setGlowingTag(true);
                drop.setUnlimitedLifetime();
                drop.setInvulnerable(true);
            }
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
        output.putInt("BurgerMaxStage", getMaxStage());
        output.putInt("BurgerHits", hitCount);
        output.putBoolean("BurgerGreeted", greeted);
        output.putBoolean("BurgerLastStand", lastStandDone);
        output.putBoolean("BurgerHalfSummoned", halfSummoned);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.entityData.set(STAGE, input.getIntOr("BurgerStage", 1));
        this.entityData.set(MAX_STAGE, input.getIntOr("BurgerMaxStage", BossConstants.VILLAGE_STAGES));
        this.hitCount = input.getIntOr("BurgerHits", 0);
        this.greeted = input.getBooleanOr("BurgerGreeted", false);
        this.lastStandDone = input.getBooleanOr("BurgerLastStand", false);
        this.halfSummoned = input.getBooleanOr("BurgerHalfSummoned", false);
        applyStageStats();
    }
}
