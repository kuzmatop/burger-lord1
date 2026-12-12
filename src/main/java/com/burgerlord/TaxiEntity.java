/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.ChatFormatting
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.particles.ParticleOptions
 *  net.minecraft.core.particles.ParticleTypes
 *  net.minecraft.network.chat.Component
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.sounds.SoundEvents
 *  net.minecraft.sounds.SoundSource
 *  net.minecraft.world.InteractionHand
 *  net.minecraft.world.InteractionResult
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.EntityDimensions
 *  net.minecraft.world.entity.EntitySpawnReason
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.entity.Mob
 *  net.minecraft.world.entity.PathfinderMob
 *  net.minecraft.world.entity.ai.attributes.AttributeSupplier$Builder
 *  net.minecraft.world.entity.ai.attributes.Attributes
 *  net.minecraft.world.entity.ai.goal.FloatGoal
 *  net.minecraft.world.entity.ai.goal.Goal
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.levelgen.Heightmap$Types
 *  net.minecraft.world.phys.Vec3
 */
package com.burgerlord;

import com.burgerlord.KingdomLocator;
import com.burgerlord.ModEntities;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

public class TaxiEntity
extends PathfinderMob {
    private static final int WAITING = 0;
    private static final int RIDING = 1;
    private static final int ARRIVED = 2;
    private UUID customer;
    private int state = 0;
    private int ticks = 0;
    private int destination = 0;

    public TaxiEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        this.setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes().add(Attributes.MAX_HEALTH, 60.0).add(Attributes.MOVEMENT_SPEED, 0.5).add(Attributes.FOLLOW_RANGE, 80.0).add(Attributes.KNOCKBACK_RESISTANCE, 1.0);
    }

    protected void registerGoals() {
        this.goalSelector.addGoal(0, (Goal)new FloatGoal((Mob)this));
    }

    public static void dispatch(ServerLevel level, ServerPlayer player) {
        TaxiEntity.dispatch(level, player, 0);
    }

    public static void dispatch(ServerLevel level, ServerPlayer player, int dest) {
        TaxiEntity t = (TaxiEntity)((EntityType)ModEntities.TAXI.get()).create((Level)level, EntitySpawnReason.EVENT);
        if (t == null) {
            return;
        }
        BlockPos spot = null;
        for (int i = 0; i < 8 && spot == null; ++i) {
            int y;
            int z;
            double ang = level.getRandom().nextDouble() * Math.PI * 2.0;
            int dist = 18 + level.getRandom().nextInt(8);
            int x = player.blockPosition().getX() + (int)(Math.cos(ang) * (double)dist);
            if (!level.hasChunk(x >> 4, (z = player.blockPosition().getZ() + (int)(Math.sin(ang) * (double)dist)) >> 4) || !level.getBlockState(new BlockPos(x, (y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z)) - 1, z)).getFluidState().isEmpty()) continue;
            spot = new BlockPos(x, y, z);
        }
        if (spot == null) {
            spot = player.blockPosition().offset(7, 0, 0);
        }
        t.snapTo((double)spot.getX() + 0.5, spot.getY(), (double)spot.getZ() + 0.5, 0.0f, 0.0f);
        t.customer = player.getUUID();
        t.destination = dest;
        level.addFreshEntity((Entity)t);
        player.displayClientMessage((Component)Component.literal((String)"\u0422\u0430\u043a\u0441\u0438 \u0432\u044b\u0435\u0445\u0430\u043b\u043e! \u041a\u043e\u0433\u0434\u0430 \u043f\u043e\u0434\u044a\u0435\u0434\u0435\u0442 \u2014 \u043d\u0430\u0436\u043c\u0438\u0442\u0435 \u041f\u041a\u041c \u043f\u043e \u043c\u0430\u0448\u0438\u043d\u0435."), false);
        level.playSound(null, spot, SoundEvents.VILLAGER_AMBIENT, SoundSource.NEUTRAL, 1.0f, 0.6f);
    }

    private Component say(String text) {
        return Component.literal((String)"<").append((Component)Component.translatable((String)"entity.burgerlord.taxi_driver").withStyle(ChatFormatting.YELLOW)).append((Component)Component.literal((String)"> ")).append((Component)Component.literal((String)text).withStyle(ChatFormatting.WHITE));
    }

    protected void customServerAiStep(ServerLevel level) {
        Player p;
        super.customServerAiStep(level);
        ++this.ticks;
        Player player = p = this.customer == null ? null : level.getPlayerByUUID(this.customer);
        if (this.state == 0) {
            if (p == null || this.ticks > 3600) {
                this.discard();
                return;
            }
            if (this.distanceToSqr((Entity)p) > 16.0) {
                if (this.ticks % 10 == 0) {
                    this.getNavigation().moveTo((Entity)p, 1.6);
                }
            } else {
                this.getNavigation().stop();
                if (this.ticks % 200 == 0) {
                    p.displayClientMessage(this.say("\u0422\u0430\u043a\u0441\u0438 \u043f\u043e\u0434\u0430\u043d\u043e! \u0421\u0430\u0434\u0438\u0442\u0435\u0441\u044c (\u041f\u041a\u041c \u043f\u043e \u043c\u0430\u0448\u0438\u043d\u0435)."), false);
                    this.playSound(SoundEvents.VILLAGER_YES, 1.0f, 1.0f);
                }
            }
        } else if (this.state == 1) {
            ++this.ticks;
            if (this.ticks % 20 == 0) {
                Vec3 fwd = Vec3.directionFromRotation((float)0.0f, (float)this.getYRot());
                this.getNavigation().moveTo(this.getX() + fwd.x * 12.0, this.getY(), this.getZ() + fwd.z * 12.0, 1.4);
            }
            if (p != null && this.ticks % 160 == 0) {
                p.displayClientMessage(this.say("\u041c\u0443\u0437\u044b\u043a\u0443 \u0432\u043a\u043b\u044e\u0447\u0438\u0442\u044c? ...\u0425\u043e\u0442\u044f \u0443 \u043c\u0435\u043d\u044f \u0442\u043e\u043b\u044c\u043a\u043e \u0440\u0430\u0434\u0438\u043e \u00ab\u041a\u043e\u0442\u043b\u0435\u0442\u0430 FM\u00bb."), false);
            }
            if (this.ticks > 260) {
                this.arrive(level, p);
            }
        } else if (this.ticks > 320) {
            level.sendParticles((ParticleOptions)ParticleTypes.POOF, this.getX(), this.getY() + 0.8, this.getZ(), 20, 0.7, 0.5, 0.7, 0.05);
            this.discard();
        }
    }

    private void arrive(ServerLevel level, Player p) {
        this.state = 2;
        this.ticks = 0;
        if (!(p instanceof ServerPlayer)) {
            return;
        }
        ServerPlayer sp = (ServerPlayer)p;
        BlockPos center = (this.destination == 1 ? CityLocator.nearest(level, sp.blockPosition(), 3) : KingdomLocator.nearest(level, sp.blockPosition(), 6));
        sp.stopRiding();
        if (center == null) {
            sp.displayClientMessage(this.say("\u0425\u043c, \u043a\u043e\u0440\u043e\u043b\u0435\u0432\u0441\u0442\u0432 \u043f\u043e\u0431\u043b\u0438\u0437\u043e\u0441\u0442\u0438 \u043d\u0435 \u0432\u0438\u0434\u043d\u043e. \u0412\u044b\u0441\u0430\u0436\u0438\u0432\u0430\u044e \u0432\u0430\u0441 \u0437\u0434\u0435\u0441\u044c."), false);
            return;
        }
        double dx = sp.getX() - (double)center.getX();
        double dz = sp.getZ() - (double)center.getZ();
        double len = Math.max(1.0, Math.sqrt(dx * dx + dz * dz));
        int x = center.getX() + (int)(dx / len * (this.destination == 1 ? 62.0 : 48.0));
        int z = center.getZ() + (int)(dz / len * (this.destination == 1 ? 62.0 : 48.0));
        level.getChunk(x >> 4, z >> 4);
        int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
        this.snapTo((double)x + 0.5, y, (double)z + 0.5, this.getYRot(), 0.0f);
        sp.connection.teleport((double)x + 0.5, (double)y + 0.5, (double)z + 3.5, sp.getYRot(), 0.0f);
        sp.displayClientMessage(this.say("\u041f\u0440\u0438\u0435\u0445\u0430\u043b\u0438! \u041a\u043e\u0440\u043e\u043b\u0435\u0432\u0441\u0442\u0432\u043e \u0410\u0440\u0442\u0435\u043c\u043a\u0438 \u043f\u0440\u044f\u043c\u043e \u043f\u043e \u043a\u0443\u0440\u0441\u0443. \u0421\u0447\u0451\u0442\u0447\u0438\u043a \u043f\u043e\u043a\u0430\u0437\u044b\u0432\u0430\u0435\u0442: \u0431\u0435\u0441\u043f\u043b\u0430\u0442\u043d\u043e, \u0430\u043a\u0446\u0438\u044f!"), false);
        level.playSound(null, sp.blockPosition(), SoundEvents.VILLAGER_YES, SoundSource.NEUTRAL, 1.0f, 0.8f);
    }

    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (this.state == 0 && player.getUUID().equals(this.customer) && player.level() instanceof ServerLevel && player.startRiding((Entity)this)) {
            this.state = 1;
            this.ticks = 0;
            player.displayClientMessage(this.say("\u041a\u0443\u0434\u0430 \u0435\u0434\u0435\u043c? \u0410, \u043f\u043e\u043d\u044f\u043b \u2014 \u0432 \u043a\u043e\u0440\u043e\u043b\u0435\u0432\u0441\u0442\u0432\u043e \u0410\u0440\u0442\u0435\u043c\u043a\u0438! \u041f\u0440\u0438\u0441\u0442\u0435\u0433\u043d\u0438\u0442\u0435\u0441\u044c."), false);
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    protected Vec3 getPassengerAttachmentPoint(Entity entity, EntityDimensions dimensions, float scale) {
        return new Vec3(-0.45, 0.35, -0.2).yRot(-this.getYRot() * ((float)Math.PI / 180));
    }

    public boolean isPushable() {
        return false;
    }
}

