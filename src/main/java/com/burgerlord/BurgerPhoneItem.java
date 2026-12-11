package com.burgerlord;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

/**
 * Бургерофон: ПКМ — позвонить Повелителю бургеров.
 * Он может поболтать, прислать доставку еды, натравить котлеток или примчаться лично.
 */
public class BurgerPhoneItem extends Item {
    private static final Map<UUID, Long> LAST_CALL = new HashMap<>();
    private static final long COOLDOWN_TICKS = 400; // 20 секунд

    private static final String[] BANTER = {
            "Алло? Артемка у аппарата. Вам с сыром или без?",
            "Вы позвонили в Бургерное Королевство. Ваш звонок очень важен для нас, но котлеты важнее.",
            "Говорите быстрее, у меня на гриле котлета, она не будет ждать!",
            "Если хотите заказать бургер, нажмите 1. Если хотите сразиться, просто приходите.",
            "Это не доставка! ...Ладно, это доставка.",
            "Тссс, тут проверка санэпидемстанции. Я сейчас перезвоню... нет, не перезвоню."
    };

    public BurgerPhoneItem(Properties properties) {
        super(properties);
    }

    private static Component say(String text) {
        return Component.literal("☎ <")
                .append(Component.translatable("entity.burgerlord.burger_lord").withStyle(ChatFormatting.GOLD))
                .append(Component.literal("> "))
                .append(Component.literal(text).withStyle(ChatFormatting.RED));
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!(level instanceof ServerLevel serverLevel) || !(player instanceof ServerPlayer sp)) {
            return InteractionResult.SUCCESS;
        }

        long now = serverLevel.getGameTime();
        Long last = LAST_CALL.get(sp.getUUID());
        if (last != null && now - last < COOLDOWN_TICKS) {
            sp.displayClientMessage(Component.literal("Бургерофон перезаряжается..."), true);
            return InteractionResult.FAIL;
        }
        LAST_CALL.put(sp.getUUID(), now);

        serverLevel.playSound(null, sp.blockPosition(), SoundEvents.VILLAGER_AMBIENT, SoundSource.PLAYERS, 1.0f, 1.5f);
        sp.displayClientMessage(Component.literal("☎ Гудок... гудок... гудок..."), false);

        // ищем ближайшего босса
        BurgerLordEntity boss = null;
        double best = Double.MAX_VALUE;
        for (BurgerLordEntity b : serverLevel.getEntitiesOfClass(BurgerLordEntity.class,
                sp.getBoundingBox().inflate(256.0, 128.0, 256.0), e -> e.isAlive())) {
            double d = b.distanceToSqr(sp);
            if (d < best) {
                best = d;
                boss = b;
            }
        }
        if (boss == null) {
            sp.displayClientMessage(Component.literal(
                    "☎ Абонент вне зоны действия сети. Откуда-то пахнет жареным..."), false);
            return InteractionResult.SUCCESS;
        }

        int roll = serverLevel.getRandom().nextInt(100);
        if (roll < 40) {
            // болтовня
            sp.displayClientMessage(say(BANTER[serverLevel.getRandom().nextInt(BANTER.length)]), false);
        } else if (roll < 65) {
            // доставка еды
            sp.displayClientMessage(say("Заказ принят! Курьер-котлетка уже мчится к вам."), false);
            sp.getInventory().placeItemBackInInventory(new ItemStack(Items.COOKED_BEEF, 3));
            sp.getInventory().placeItemBackInInventory(new ItemStack(Items.BREAD, 2));
        } else if (roll < 85) {
            // гнев: котлетки в бой
            sp.displayClientMessage(say("Ах, это ты! Котлетки, к бою!"), false);
            BurgerMinionEntity.spawnAround(serverLevel, sp.getX(), sp.getY(), sp.getZ(), 3, sp);
        } else if (roll < 95) {
            // примчался лично
            sp.displayClientMessage(say("Я уже бегу к тебе! Жди, булочка!"), false);
            boss.snapTo(sp.getX() + 3.0, sp.getY(), sp.getZ(), boss.getYRot(), 0.0f);
            boss.setTarget(sp);
        } else {
            sp.displayClientMessage(say("Вы ошиблись номером. Здесь только бургеры."), false);
        }
        return InteractionResult.SUCCESS;
    }
}
