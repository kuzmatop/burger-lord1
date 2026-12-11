package com.burgerlord;

/** Все числа баланса в одном месте. */
public final class BossConstants {
    private BossConstants() {}

    // ---- Здоровье ----
    /** Атрибут MAX_HEALTH ограничен 1024, поэтому HP = 1000, а урон делится на DAMAGE_DIVISOR (эффективно 2000 HP = 1000 сердец). */
    public static final double MAX_HEALTH_ATTRIBUTE = 1000.0;
    public static final float DAMAGE_DIVISOR = 2.0f;

    // ---- Стадии ----
    public static final int VILLAGE_STAGES = 2;
    public static final int KINGDOM_STAGES = 5;
    /** Урон / скорость / размер модели по стадиям 1..5. */
    public static final double[] STAGE_ATTACK = {12.0, 20.0, 26.0, 32.0, 40.0};
    public static final double[] STAGE_SPEED = {0.34, 0.42, 0.44, 0.46, 0.48};
    public static final float[] STAGE_SCALE = {1.25f, 1.35f, 1.45f, 1.55f, 1.7f};

    public static final int HIT_MESSAGE_EVERY = 5;

    // ---- Способности ----
    public static final int STOMP_WINDUP_TICKS = 20;
    public static final int STOMP_COOLDOWN_STAGE1 = 200;
    public static final int STOMP_COOLDOWN_LATER = 140;
    public static final float STOMP_DAMAGE_STAGE1 = 10.0f;
    public static final float STOMP_DAMAGE_LATER = 16.0f;
    public static final double STOMP_RADIUS = 6.5;

    public static final int MUSTARD_COOLDOWN = 360;
    public static final double MUSTARD_RADIUS = 9.0;

    /** Котлетопад (стадия 3+): метеорит из котлеты в точку, где стоял игрок. */
    public static final int RAIN_COOLDOWN = 260;
    public static final int RAIN_WARNING_TICKS = 30;
    public static final double RAIN_RADIUS = 3.5;

    /** Вызов свиты (стадия 4+). */
    public static final int SUMMON_COOLDOWN = 400;

    public static final int REBIRTH_TICKS = 60;

    /** Сколько котлеток появляется, когда у финальной стадии остаётся 25% HP. */
    public static final int LAST_STAND_MINIONS = 20;
    public static final int MINION_CAP_NORMAL = 10;
    public static final int MINION_CAP_LAST_STAND = 40;

    // ---- Спавн ----
    public static final int VILLAGE_CELL_SIZE = 128;
    /** Королевства в мире: ячейка KINGDOM_CELL x KINGDOM_CELL блоков, в процентах ячеек есть королевство. */
    public static final int KINGDOM_CELL = 480;
    public static final int KINGDOM_CHANCE_PERCENT = 60;

    // ---- Бургер ----
    public static final int BURGER_HEALTH_BOOST_AMPLIFIER = 244;
    public static final int BURGER_STRENGTH_AMPLIFIER = 1;
    public static final int KINGDOM_BURGER_DROPS = 5;
}
