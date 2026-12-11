package com.burgerlord;

import java.util.UUID;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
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
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

/**
 * Такси «Поехали». Подъезжает к вызвавшему, ждёт, пока он сядет (ПКМ), и везёт в ближайшее королевство Артемки.
 * Водитель нарисован прямо в модели машины.
 */
public class TaxiEntity extends PathfinderMob {
    private static final int WAITING = 0, RIDING = 1, ARRIVED = 2;

    private UUID customer;
    private int state = WAITING;
    private int ticks = 0;

    public TaxiEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        this.setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 60.0)
                .add(Attributes.MOVEMENT_SPEED, 0.5)
                .add(Attributes.FOLLOW_RANGE, 80.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
    }

    public static void dispatch(ServerLevel level, ServerPlayer player) {
        TaxiEntity t = ModEntities.TAXI.get().create(level, EntitySpawnReason.EVENT);
        if (t == null) return;
        BlockPos spot = null;
        for (int i = 0; i < 8 && spot == null; i++) {
            double ang = level.getRandom().nextDouble() * Math.PI * 2.0;
            int dist = 18 + level.getRandom().nextInt(8);
            int x = player.blockPosition().getX() + (int) (Math.cos(ang) * dist);
            int z = player.blockPosition().getZ() + (int) (Math.sin(ang) * dist);
            if (!level.hasChunk(x >> 4, z >> 4)) continue;
            int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            if (!level.getBlockState(new BlockPos(x, y - 1, z)).getFluidState().isEmpty()) continue;
            spot = new BlockPos(x, y, z);
        }
        if (spot == null) spot = player.blockPosition().offset(7, 0, 0);
        t.snapTo(spot.getX() + 0.5, spot.getY(), spot.getZ() + 0.5, 0.0f, 0.0f);
        t.customer = player.getUUID();
        level.addFreshEntity(t);
        player.displayClientMessage(Component.literal("Такси выехало! Когда подъедет — нажмите ПКМ по машине."), false);
        level.playSound(null, spot, SoundEvents.VILLAGER_AMBIENT, SoundSource.NEUTRAL, 1.0f, 0.6f);
    }

    private Component say(String text) {
        return Component.literal("<")
                .append(Component.translatable("entity.burgerlord.taxi_driver").withStyle(ChatFormatting.YELLOW))
                .append(Component.literal("> "))
                .append(Component.literal(text).withStyle(ChatFormatting.WHITE));
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        ticks++;
        Player p = customer == null ? null : level.getPlayerByUUID(customer);

        if (state == WAITING) {
            if (p == null || ticks > 3600) {
                this.discard();
                return;
            }
            if (this.distanceToSqr(p) > 16.0) {
                if (ticks % 10 == 0) this.getNavigation().moveTo(p, 1.6);
            } else {
                this.getNavigation().stop();
                if (ticks % 200 == 0) {
                    p.displayClientMessage(say("Такси подано! Садитесь (ПКМ по машине)."), false);
                    this.playSound(SoundEvents.VILLAGER_YES, 1.0f, 1.0f);
                }
            }
        } else if (state == RIDING) {
            ticks++;
            // катим вперёд, пока "едем"
            if (ticks % 20 == 0) {
                Vec3 fwd = Vec3.directionFromRotation(0.0f, this.getYRot());
                this.getNavigation().moveTo(getX() + fwd.x * 12, getY(), getZ() + fwd.z * 12, 1.4);
            }
            if (p != null && ticks % 160 == 0) {
                p.displayClientMessage(say("Музыку включить? ...Хотя у меня только радио «Котлета FM»."), false);
            }
            if (ticks > 260) arrive(level, p);
        } else {
            if (ticks > 320) {
                level.sendParticles(ParticleTypes.POOF, getX(), getY() + 0.8, getZ(), 20, 0.7, 0.5, 0.7, 0.05);
                this.discard();
            }
        }
    }

    private void arrive(ServerLevel level, Player p) {
        state = ARRIVED;
        ticks = 0;
        if (!(p instanceof ServerPlayer sp)) return;
        BlockPos center = KingdomLocator.nearest(level, sp.blockPosition(), 6);
        sp.stopRiding();
        if (center == null) {
            sp.displayClientMessage(say("Хм, королевств поблизости не видно. Высаживаю вас здесь."), false);
            return;
        }
        // высаживаем в 48 блоках от ворот, на стороне игрока, чтобы замок успел построиться
        double dx = sp.getX() - center.getX();
        double dz = sp.getZ() - center.getZ();
        double len = Math.max(1.0, Math.sqrt(dx * dx + dz * dz));
        int x = center.getX() + (int) (dx / len * 48.0);
        int z = center.getZ() + (int) (dz / len * 48.0);
        level.getChunk(x >> 4, z >> 4);
        int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
        this.snapTo(x + 0.5, y, z + 0.5, this.getYRot(), 0.0f);
        sp.connection.teleport(x + 0.5, y + 0.5, z + 3.5, sp.getYRot(), 0.0f);
        sp.displayClientMessage(say("Приехали! Королевство Артемки прямо по курсу. Счётчик показывает: бесплатно, акция!"), false);
        level.playSound(null, sp.blockPosition(), SoundEvents.VILLAGER_YES, SoundSource.NEUTRAL, 1.0f, 0.8f);
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (state == WAITING && player.getUUID().equals(customer) && player.level() instanceof ServerLevel) {
            if (player.startRiding(this)) {
                state = RIDING;
                ticks = 0;
                player.displayClientMessage(say("Куда едем? А, понял — в королевство Артемки! Пристегнитесь."), false);
                return InteractionResult.SUCCESS;
            }
        }
        return InteractionResult.PASS;
    }

    @Override
    protected Vec3 getPassengerAttachmentPoint(Entity entity, EntityDimensions dimensions, float scale) {
        // правое заднее сиденье (в системе координат машины), с поворотом по yaw
        return new Vec3(-0.45, 0.35, -0.2).yRot(-this.getYRot() * ((float) Math.PI / 180f));
    }

    @Override
    public boolean isPushable() {
        return false;
    }
}
