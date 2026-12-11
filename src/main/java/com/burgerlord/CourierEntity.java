package com.burgerlord;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * Курьер Ветерок на электросамокате. Мчится к заказчику, вручает заказ, ждёт чаевые (изумруд) и уезжает.
 */
public class CourierEntity extends PathfinderMob {
    private static final String[] ARRIVE = {
            "Курьер-экспресс на связи! Заказ, как обещал, быстрее ветра.",
            "Ваш заказ! Я не опаздываю — это ваши часы спешат.",
            "Горячее, хрустящее и доставленное с ветерком!",
            "Доставка прибыла! Рейтинг пять звёзд — и я подогрею вам котлетку."};

    private UUID customer;
    private final List<ItemStack> order = new ArrayList<>();
    private int life = 0;
    private int leaving = 0;
    private boolean delivered = false;
    private boolean tipped = false;

    public CourierEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        this.setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 20.0)
                .add(Attributes.MOVEMENT_SPEED, 0.6)
                .add(Attributes.FOLLOW_RANGE, 80.0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
    }

    /** Вызывает курьера к игроку: появляется в 20-30 блоках и едет с заказом. */
    public static void dispatch(ServerLevel level, ServerPlayer player, List<ItemStack> items) {
        CourierEntity c = ModEntities.COURIER.get().create(level, EntitySpawnReason.EVENT);
        if (c == null) return;
        BlockPos spot = null;
        for (int i = 0; i < 8 && spot == null; i++) {
            double ang = level.getRandom().nextDouble() * Math.PI * 2.0;
            int dist = 20 + level.getRandom().nextInt(10);
            int x = player.blockPosition().getX() + (int) (Math.cos(ang) * dist);
            int z = player.blockPosition().getZ() + (int) (Math.sin(ang) * dist);
            if (!level.hasChunk(x >> 4, z >> 4)) continue;
            int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            if (!level.getBlockState(new BlockPos(x, y - 1, z)).getFluidState().isEmpty()) continue;
            spot = new BlockPos(x, y, z);
        }
        if (spot == null) spot = player.blockPosition().offset(6, 0, 0);
        c.snapTo(spot.getX() + 0.5, spot.getY(), spot.getZ() + 0.5, 0.0f, 0.0f);
        c.customer = player.getUUID();
        c.order.addAll(items);
        level.addFreshEntity(c);
        player.displayClientMessage(Component.literal("Курьер выехал! Ожидайте, он мчится на самокате."), false);
        level.playSound(null, spot, SoundEvents.VILLAGER_YES, net.minecraft.sounds.SoundSource.NEUTRAL, 1.0f, 1.4f);
    }

    private Component say(String text) {
        return Component.literal("<")
                .append(Component.translatable("entity.burgerlord.courier").withStyle(ChatFormatting.GREEN))
                .append(Component.literal("> "))
                .append(Component.literal(text).withStyle(ChatFormatting.WHITE));
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        life++;
        Player p = customer == null ? null : level.getPlayerByUUID(customer);

        if (delivered) {
            leaving++;
            if (leaving > 200 || (tipped && leaving > 60)) {
                level.sendParticles(ParticleTypes.POOF, getX(), getY() + 0.5, getZ(), 15, 0.4, 0.5, 0.4, 0.05);
                this.discard();
            }
            return;
        }
        if (p == null || life > 2400) { // заказчик ушёл / слишком долго
            this.discard();
            return;
        }
        if (life % 10 == 0) this.getNavigation().moveTo(p, 1.8);
        if (this.distanceToSqr(p) < 6.0) {
            delivered = true;
            this.getNavigation().stop();
            for (ItemStack s : order) p.getInventory().placeItemBackInInventory(s);
            p.displayClientMessage(say(ARRIVE[this.random.nextInt(ARRIVE.length)]), false);
            p.displayClientMessage(Component.literal("(Чаевые: ПКМ по курьеру с изумрудом)"), true);
            this.playSound(SoundEvents.VILLAGER_YES, 1.0f, 1.3f);
        }
    }

    /** Чаевые: изумруд в обмен на колу в подарок. */
    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (delivered && !tipped && held.is(Items.EMERALD)) {
            if (!player.level().isClientSide()) {
                tipped = true;
                if (!player.hasInfiniteMaterials()) held.shrink(1);
                player.getInventory().placeItemBackInInventory(new ItemStack(ModItems.COLA.get(), 2));
                player.displayClientMessage(say("Спасибо за чаевые! Вот вам кола в подарок. Пользуйтесь на здоровье!"), false);
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }
}
