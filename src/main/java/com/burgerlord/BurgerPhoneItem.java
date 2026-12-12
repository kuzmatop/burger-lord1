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
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

public class BurgerPhoneItem extends Item {
    private static final Map<UUID, Long> LAST_CALL = new HashMap<UUID, Long>();
    private static final long CALL_COOLDOWN_TICKS = 400L;
    private static final String[] BANTER = new String[]{
        "Алло? Артемка у аппарата. Вам с сыром или без?",
        "Вы позвонили в Бургерное Королевство. Ваш звонок очень важен для нас, но котлеты важнее.",
        "Говорите быстрее, у меня на гриле котлета, она не будет ждать!",
        "Если хотите заказать бургер, нажмите 1. Если хотите сразиться, просто приходите.",
        "Это не доставка! ...Ладно, это доставка.",
        "Тссс, тут проверка санэпидемстанции. Я сейчас перезвоню... нет, не перезвоню.",
        "У меня голова болит, говорите тише. Кстати, клон вообще не отвечает.",
        "Хотите экскурсию по Бургер-Сити? Только без разгромов, полиция уже устала."};

    public BurgerPhoneItem(Item.Properties properties) {
        super(properties);
    }

    private static Component say(String text) {
        return Component.literal("\u260e <").append(Component.translatable("entity.burgerlord.burger_lord").withStyle(ChatFormatting.GOLD)).append(Component.literal("> ")).append(Component.literal(text).withStyle(ChatFormatting.RED));
    }

    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (level instanceof ServerLevel && player instanceof ServerPlayer) {
            ServerPlayer sp = (ServerPlayer) player;
            sp.level().playSound(null, sp.blockPosition(), SoundEvents.VILLAGER_AMBIENT, SoundSource.PLAYERS, 0.8f, 1.6f);
            PhoneMenu.open(sp, PhoneMenu.Screen.HOME, null);
        }
        return InteractionResult.SUCCESS;
    }

    public static void callBoss(ServerPlayer sp, ServerLevel level) {
        long now = level.getGameTime();
        Long last = LAST_CALL.get(sp.getUUID());
        if (last != null && now - last < CALL_COOLDOWN_TICKS) {
            sp.displayClientMessage(Component.literal("Линия занята, перезвоните позже..."), true);
            return;
        }
        LAST_CALL.put(sp.getUUID(), now);
        sp.displayClientMessage(Component.literal("\u260e Гудок... гудок... гудок..."), false);
        BurgerLordEntity boss = null;
        double best = Double.MAX_VALUE;
        for (BurgerLordEntity b : level.getEntitiesOfClass(BurgerLordEntity.class, sp.getBoundingBox().inflate(256.0, 128.0, 256.0), e -> e.isAlive())) {
            double d = b.distanceToSqr((Entity) sp);
            if (!(d < best)) continue;
            best = d;
            boss = b;
        }
        if (boss == null) {
            sp.displayClientMessage(Component.literal("\u260e Абонент вне зоны действия сети. Откуда-то пахнет жареным..."), false);
            return;
        }
        int roll = level.getRandom().nextInt(100);
        if (roll < 40) {
            sp.displayClientMessage(say(BANTER[level.getRandom().nextInt(BANTER.length)]), false);
        } else if (roll < 65) {
            sp.displayClientMessage(say("Заказ принят! Курьер-котлетка уже мчится к вам."), false);
            sp.getInventory().placeItemBackInInventory(new ItemStack(Items.COOKED_BEEF, 3));
            sp.getInventory().placeItemBackInInventory(new ItemStack(Items.BREAD, 2));
        } else if (roll < 85) {
            sp.displayClientMessage(say("Ах, это ты! Котлетки, к бою!"), false);
            BurgerMinionEntity.spawnAround(level, sp.getX(), sp.getY(), sp.getZ(), 3, (LivingEntity) sp, 10);
        } else if (roll < 95) {
            sp.displayClientMessage(say("Я уже бегу к тебе! Жди, булочка!"), false);
            boss.snapTo(sp.getX() + 3.0, sp.getY(), sp.getZ(), boss.getYRot(), 0.0f);
            boss.setTarget((LivingEntity) sp);
        } else {
            sp.displayClientMessage(say("Вы ошиблись номером. Здесь только бургеры."), false);
        }
    }
}
