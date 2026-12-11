package com.burgerlord;

/**
 * Все числа баланса в одном месте. Хочешь подкрутить босса — меняй здесь.
 */
public final class BossConstants {
    private BossConstants() {}

    // ---- Здоровье ----
    /** Атрибут MAX_HEALTH в Minecraft ограничен 1024, поэтому реальное HP = 1000, а урон делится на DAMAGE_DIVISOR. */
    public static final double MAX_HEALTH_ATTRIBUTE = 1000.0;
    /** 1000 HP * 2 = 2000 HP эффективно = 1000 сердец. */
    public static final float DAMAGE_DIVISOR = 2.0f;

    // ---- Атака ----
    public static final double STAGE1_ATTACK_DAMAGE = 12.0;
    public static final double STAGE2_ATTACK_DAMAGE = 20.0;
    public static final double STAGE1_SPEED = 0.34;
    public static final double STAGE2_SPEED = 0.42;

    /** Каждый N-й удар по игроку = сообщение "gg ez!". */
    public static final int HIT_MESSAGE_EVERY = 5;

    // ---- Способности ----
    public static final int STOMP_WINDUP_TICKS = 20;
    public static final int STOMP_COOLDOWN_STAGE1 = 200;
    public static final int STOMP_COOLDOWN_STAGE2 = 140;
    public static final float STOMP_DAMAGE_STAGE1 = 10.0f;
    public static final float STOMP_DAMAGE_STAGE2 = 16.0f;
    public static final double STOMP_RADIUS = 6.5;

    public static final int MUSTARD_COOLDOWN = 360;
    public static final double MUSTARD_RADIUS = 9.0;

    /** Длительность "перерождения" (босс неуязвим и неподвижен), 20 тиков = 1 сек. */
    public static final int REBIRTH_TICKS = 60;

    // ---- Спавн в деревне ----
    /** Размер клетки (в блоках), в которой игрок "активирует" одного босса. */
    public static final int VILLAGE_CELL_SIZE = 128;

    // ---- Бургер ----
    /** База 20 HP + (amplifier+1)*4 = 1000 HP при amplifier = 244. */
    public static final int BURGER_HEALTH_BOOST_AMPLIFIER = 244;
    /** Сила II = amplifier 1. */
    public static final int BURGER_STRENGTH_AMPLIFIER = 1;
}
