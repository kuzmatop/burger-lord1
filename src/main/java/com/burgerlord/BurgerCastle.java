package com.burgerlord;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * Королевство Артемки: крепость 47x47 с зубчатыми стенами, четырьмя башнями с красными крышами,
 * воротами и мостом, внутренним двором (фонтан, рынок, казармы, кухня), главным замком с тронным залом
 * и гигантским бургером на крыше.
 *
 * Координаты внутри: x, z — смещение от центра (ворота на юге, z = +20), y — от уровня двора (пол = y -1).
 */
public class BurgerCastle {
    private static final BlockState AIR = Blocks.AIR.defaultBlockState();
    private static final int FLAGS = Block.UPDATE_CLIENTS; // без каскадных обновлений соседей — быстрее и без лагов

    private final ServerLevel level;
    private final int cx, cz, fy;
    private final RandomSource rand;

    private BurgerCastle(ServerLevel level, int cx, int cz, int fy) {
        this.level = level;
        this.cx = cx;
        this.cz = cz;
        this.fy = fy;
        this.rand = level.getRandom();
    }

    // ------------------------------------------------------------ публичное

    /** Стоит ли тут уже замок (маркер: плачущий обсидиан в основании центра). */
    public static boolean hasMarker(ServerLevel level, int cx, int cz) {
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos(cx, 0, cz);
        for (int y = 319; y >= -64; y--) {
            p.setY(y);
            if (level.getBlockState(p).is(Blocks.CRYING_OBSIDIAN)) return true;
        }
        return false;
    }

    public static boolean chunksLoaded(ServerLevel level, int cx, int cz) {
        for (int x = cx - 26; x <= cx + 26; x += 16) {
            for (int z = cz - 26; z <= cz + 26; z += 16) {
                if (!level.hasChunk(x >> 4, z >> 4)) return false;
            }
        }
        return level.hasChunk((cx + 26) >> 4, (cz + 26) >> 4);
    }

    /** Строит замок; возвращает позицию трона (где появится Артемка). */
    public static BlockPos build(ServerLevel level, int cx, int cz) {
        int sum = 0, n = 0;
        for (int dx = -20; dx <= 20; dx += 10) {
            for (int dz = -20; dz <= 20; dz += 10) {
                sum += level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, cx + dx, cz + dz);
                n++;
            }
        }
        int fy = Math.max(-50, sum / n);
        BurgerCastle c = new BurgerCastle(level, cx, cz, fy);
        c.run();
        return new BlockPos(cx, fy, cz - 3);
    }

    // ------------------------------------------------------------ утилиты

    private void set(int dx, int dy, int dz, BlockState s) {
        level.setBlock(new BlockPos(cx + dx, fy + dy, cz + dz), s, FLAGS);
    }

    private void fill(int x1, int y1, int z1, int x2, int y2, int z2, BlockState s) {
        for (int x = Math.min(x1, x2); x <= Math.max(x1, x2); x++)
            for (int y = Math.min(y1, y2); y <= Math.max(y1, y2); y++)
                for (int z = Math.min(z1, z2); z <= Math.max(z1, z2); z++)
                    set(x, y, z, s);
    }

    private BlockState brick() {
        int r = rand.nextInt(100);
        if (r < 70) return Blocks.STONE_BRICKS.defaultBlockState();
        if (r < 85) return Blocks.CRACKED_STONE_BRICKS.defaultBlockState();
        return Blocks.MOSSY_STONE_BRICKS.defaultBlockState();
    }

    private void fillBricks(int x1, int y1, int z1, int x2, int y2, int z2) {
        for (int x = Math.min(x1, x2); x <= Math.max(x1, x2); x++)
            for (int y = Math.min(y1, y2); y <= Math.max(y1, y2); y++)
                for (int z = Math.min(z1, z2); z <= Math.max(z1, z2); z++)
                    set(x, y, z, brick());
    }

    private BlockState stairs(Block b, Direction facing) {
        return b.defaultBlockState().setValue(StairBlock.FACING, facing);
    }

    // ------------------------------------------------------------ строительство

    private void run() {
        clearAndFoundation();
        courtyard();
        outerWall();
        gate();
        for (int sx : new int[]{-1, 1}) for (int sz : new int[]{-1, 1}) tower(sx * 19, sz * 19);
        keep();
        innerBuildings();
        decorations();
        // маркер, по которому мы знаем, что замок уже построен
        set(0, -4, 0, Blocks.CRYING_OBSIDIAN.defaultBlockState());
    }

    private void clearAndFoundation() {
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        BlockState cobble = Blocks.COBBLESTONE.defaultBlockState();
        for (int dx = -24; dx <= 24; dx++) {
            for (int dz = -24; dz <= 28 + 4; dz++) {
                // подсыпка фундамента до твёрдой земли
                for (int dy = -1; dy >= -40; dy--) {
                    p.set(cx + dx, fy + dy, cz + dz);
                    if (level.getBlockState(p).isSolid()) break;
                    level.setBlock(p, cobble, FLAGS);
                }
                // очистка: деревья, холмы
                for (int dy = 0; dy <= 36; dy++) {
                    p.set(cx + dx, fy + dy, cz + dz);
                    if (!level.getBlockState(p).isAir()) level.setBlock(p, AIR, FLAGS);
                }
            }
        }
    }

    private void courtyard() {
        BlockState a = Blocks.YELLOW_TERRACOTTA.defaultBlockState();
        BlockState b = Blocks.WHITE_TERRACOTTA.defaultBlockState();
        for (int x = -17; x <= 17; x++)
            for (int z = -17; z <= 17; z++) set(x, -1, z, ((x + z) & 1) == 0 ? a : b);
        // красная дорожка от ворот к замку
        for (int z = 8; z <= 28; z++) for (int x = -1; x <= 1; x++) set(x, -1, z, Blocks.RED_CONCRETE.defaultBlockState());
    }

    private void outerWall() {
        for (int x = -20; x <= 20; x++) {
            for (int z = -20; z <= 20; z++) {
                int m = Math.max(Math.abs(x), Math.abs(z));
                if (m < 18 || m > 20) continue;
                set(x, -1, z, brick());
                fillBricks(x, 0, z, x, 7, z);
                if (m == 20) {
                    set(x, 8, z, brick());
                    if (((x + z) & 1) == 0) set(x, 9, z, Blocks.STONE_BRICK_WALL.defaultBlockState());
                } else if (m == 18) {
                    set(x, 8, z, Blocks.STONE_BRICK_SLAB.defaultBlockState());
                } else {
                    set(x, 8, z, brick());
                }
            }
        }
        // бойницы и факелы на внешней стене
        for (int i = -16; i <= 16; i += 4) {
            if (Math.abs(i) <= 3) continue;
            set(i, 4, 20, Blocks.IRON_BARS.defaultBlockState());
            set(i, 4, -20, Blocks.IRON_BARS.defaultBlockState());
            set(20, 4, i, Blocks.IRON_BARS.defaultBlockState());
            set(-20, 4, i, Blocks.IRON_BARS.defaultBlockState());
        }
    }

    private void gate() {
        // проход
        fill(-2, 0, 18, 2, 5, 20, AIR);
        // арка из лестниц и перемычка
        for (int z = 18; z <= 20; z++) {
            set(-3, 5, z, stairs(Blocks.STONE_BRICK_STAIRS, Direction.EAST));
            set(3, 5, z, stairs(Blocks.STONE_BRICK_STAIRS, Direction.WEST));
            fill(-2, 6, z, 2, 6, z, Blocks.CHISELED_STONE_BRICKS.defaultBlockState());
        }
        // решётка (поднятая) и ворота-створки
        fill(-2, 5, 19, 2, 5, 19, Blocks.IRON_BARS.defaultBlockState());
        // мост через "ров" из досок с перилами
        for (int z = 21; z <= 29; z++) {
            for (int x = -2; x <= 2; x++) {
                set(x, -1, z, Blocks.SPRUCE_PLANKS.defaultBlockState());
                if (level.getBlockState(new BlockPos(cx + x, fy - 2, cz + z)).isAir())
                    set(x, -2, z, Blocks.COBBLESTONE.defaultBlockState());
            }
            set(-3, 0, z, Blocks.SPRUCE_FENCE.defaultBlockState());
            set(3, 0, z, Blocks.SPRUCE_FENCE.defaultBlockState());
        }
        // знамёна по бокам ворот (красная ткань, жёлтая кайма)
        for (int s : new int[]{-1, 1}) {
            fill(s * 5, 2, 21, s * 5, 7, 21, Blocks.RED_WOOL.defaultBlockState());
            fill(s * 5, 1, 21, s * 5, 1, 21, Blocks.YELLOW_WOOL.defaultBlockState());
            set(s * 5, 8, 21, Blocks.YELLOW_WOOL.defaultBlockState());
        }
        // фонари у ворот
        BlockState lantern = Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, false);
        set(-3, 1, 22, Blocks.SPRUCE_FENCE.defaultBlockState());
        set(-3, 2, 22, lantern);
        set(3, 1, 22, Blocks.SPRUCE_FENCE.defaultBlockState());
        set(3, 2, 22, lantern);
    }

    /** Угловая башня 9x9, высота 20, пирамидальная крыша, флаг. Центр (tx, tz). */
    private void tower(int tx, int tz) {
        BlockState glass = Blocks.GLASS_PANE.defaultBlockState();
        for (int x = -4; x <= 4; x++) {
            for (int z = -4; z <= 4; z++) {
                int m = Math.max(Math.abs(x), Math.abs(z));
                int ax = tx + x, az = tz + z;
                set(ax, -1, az, brick());
                if (m == 4) {
                    fillBricks(ax, 0, az, ax, 19, az);
                } else {
                    // этажи башни
                    for (int dy = 0; dy <= 19; dy++) set(ax, dy, az, AIR);
                    set(ax, 6, az, Blocks.SPRUCE_PLANKS.defaultBlockState());
                    set(ax, 13, az, Blocks.SPRUCE_PLANKS.defaultBlockState());
                    set(ax, 19, az, Blocks.SPRUCE_PLANKS.defaultBlockState());
                }
                if (m == 4 && ((x + z) & 1) == 0) set(ax, 20, az, Blocks.STONE_BRICK_WALL.defaultBlockState());
            }
        }
        // окна по сторонам
        for (int dy : new int[]{3, 9, 10, 16}) {
            for (int o : new int[]{-1, 0, 1}) {
                set(tx + o, dy, tz - 4, glass);
                set(tx + o, dy, tz + 4, glass);
                set(tx - 4, dy, tz + o, glass);
                set(tx + 4, dy, tz + o, glass);
            }
        }
        // пирамидальная красная крыша
        for (int k = 0; k <= 5; k++) {
            int half = 4 - k;
            int y = 20 + k;
            if (half < 0) break;
            for (int x = -half; x <= half; x++) {
                for (int z = -half; z <= half; z++) {
                    int m = Math.max(Math.abs(x), Math.abs(z));
                    if (m != half && half > 0) { set(tx + x, y, tz + z, AIR); continue; }
                    BlockState s;
                    if (half == 0) s = Blocks.NETHER_BRICKS.defaultBlockState();
                    else if (Math.abs(x) == half && Math.abs(z) == half) s = Blocks.NETHER_BRICKS.defaultBlockState();
                    else if (Math.abs(x) == half) s = stairs(Blocks.NETHER_BRICK_STAIRS, x > 0 ? Direction.WEST : Direction.EAST);
                    else s = stairs(Blocks.NETHER_BRICK_STAIRS, z > 0 ? Direction.NORTH : Direction.SOUTH);
                    set(tx + x, y, tz + z, s);
                }
            }
        }
        // флагшток и флаг
        fill(tx, 25, tz, tx, 29, tz, Blocks.SPRUCE_FENCE.defaultBlockState());
        fill(tx + 1, 28, tz, tx + 2, 29, tz, Blocks.RED_WOOL.defaultBlockState());
        set(tx + 3, 28, tz, Blocks.YELLOW_WOOL.defaultBlockState());
        // дверь во внутренний двор
        int dx = tx > 0 ? -4 : 4, dz = 0;
        fill(tx + dx, 0, tz + dz, tx + dx, 2, tz + dz, AIR);
        // факелы внутри
        set(tx, 3, tz, Blocks.GLOWSTONE.defaultBlockState());
        set(tx, 10, tz, Blocks.GLOWSTONE.defaultBlockState());
        set(tx, 16, tz, Blocks.GLOWSTONE.defaultBlockState());
    }

    /** Главный замок 17x17, три уровня, тронный зал, гигантский бургер на крыше. */
    private void keep() {
        BlockState glass = Blocks.GLASS_PANE.defaultBlockState();
        for (int x = -8; x <= 8; x++) {
            for (int z = -8; z <= 8; z++) {
                int m = Math.max(Math.abs(x), Math.abs(z));
                set(x, -1, z, brick());
                if (m == 8) {
                    fillBricks(x, 0, z, x, 20, z);
                } else {
                    for (int dy = 0; dy <= 20; dy++) set(x, dy, z, AIR);
                    set(x, 8, z, Blocks.SPRUCE_PLANKS.defaultBlockState());
                    set(x, 15, z, Blocks.SPRUCE_PLANKS.defaultBlockState());
                    set(x, 21, z, Blocks.STONE_BRICKS.defaultBlockState());
                }
                // зубцы на крыше
                if (m == 8 && ((x + z) & 1) == 0) set(x, 21, z, Blocks.STONE_BRICK_WALL.defaultBlockState());
                if (m == 8 && ((x + z) & 1) != 0) set(x, 21, z, brick());
                // контрфорсы по углам
                if (Math.abs(x) >= 7 && Math.abs(z) >= 7) {
                    set(x, 21, z, Blocks.CHISELED_STONE_BRICKS.defaultBlockState());
                }
            }
        }
        // колонны вдоль тронного зала
        for (int z = -6; z <= 6; z += 4) {
            for (int sx : new int[]{-4, 4}) {
                fill(sx, 0, z, sx, 6, z, Blocks.QUARTZ_PILLAR.defaultBlockState());
                set(sx, 7, z, Blocks.CHISELED_QUARTZ_BLOCK.defaultBlockState());
            }
        }
        // высокие окна
        for (int dy : new int[]{3, 4, 5, 11, 12, 18, 19}) {
            for (int o : new int[]{-5, -3, 3, 5, 0}) {
                if (o == 0 && dy < 8) continue;
                set(o, dy, -8, glass);
                set(-8, dy, o, glass);
                set(8, dy, o, glass);
                if (o != 0 || dy > 8) set(o, dy, 8, glass);
            }
        }
        // вход: арка на юге
        fill(-2, 0, 8, 2, 4, 8, AIR);
        for (int o : new int[]{-3, 3}) fill(o, 0, 8, o, 4, 8, Blocks.CHISELED_STONE_BRICKS.defaultBlockState());
        fill(-2, 5, 8, 2, 5, 8, Blocks.CHISELED_STONE_BRICKS.defaultBlockState());
        // красная ковровая дорожка и трон
        for (int z = -5; z <= 7; z++) for (int x = -1; x <= 1; x++) set(x, 0, z, Blocks.RED_CARPET.defaultBlockState());
        fill(-3, 0, -7, 3, 0, -7, Blocks.GOLD_BLOCK.defaultBlockState());
        fill(-2, 1, -7, 2, 1, -7, Blocks.GOLD_BLOCK.defaultBlockState());
        set(0, 1, -6, stairs(Blocks.QUARTZ_STAIRS, Direction.SOUTH));
        set(0, 2, -7, Blocks.GOLD_BLOCK.defaultBlockState());
        fill(0, 3, -7, 0, 5, -7, Blocks.GOLD_BLOCK.defaultBlockState());
        set(-1, 4, -7, Blocks.GOLD_BLOCK.defaultBlockState());
        set(1, 4, -7, Blocks.GOLD_BLOCK.defaultBlockState());
        // подвесные люстры
        BlockState hang = Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true);
        for (int[] p : new int[][]{{-4, -4}, {4, -4}, {-4, 4}, {4, 4}, {0, 0}}) {
            fill(p[0], 6, p[1], p[0], 7, p[1], Blocks.IRON_BARS.defaultBlockState());
            set(p[0], 5, p[1], hang);
        }
        // лестница на 2 этаж (спираль вдоль стены): простая лестница вдоль западной стены
        for (int i = 0; i < 9; i++) {
            set(-7, i, i - 4, stairs(Blocks.SPRUCE_STAIRS, Direction.SOUTH));
            set(-7, i - 1, i - 4, Blocks.SPRUCE_PLANKS.defaultBlockState());
        }
        fill(-7, 8, -4, -7, 8, 3, AIR);
        set(-7, 8, 4, stairs(Blocks.SPRUCE_STAIRS, Direction.SOUTH));
        // сундук с наградой за троном
        BlockPos chestPos = new BlockPos(cx + 0, fy + 0, cz - 5);
        level.setBlock(chestPos, Blocks.CHEST.defaultBlockState(), FLAGS);
        BlockEntity be = level.getBlockEntity(chestPos);
        if (be instanceof ChestBlockEntity chest) {
            chest.setItem(0, new ItemStack(Items.GOLDEN_APPLE, 3));
            chest.setItem(1, new ItemStack(Items.EMERALD, 12));
            chest.setItem(2, new ItemStack(ModItems.HAPPY_SET.get(), 2));
            chest.setItem(3, new ItemStack(ModItems.NUGGETS.get(), 6));
            chest.setItem(4, new ItemStack(ModItems.FRIES.get(), 8));
            chest.setItem(5, new ItemStack(ModItems.BURGER_PHONE.get(), 1));
        }
        giantBurger();
    }

    /** Гигантский бургер-скульптура на крыше замка. */
    private void giantBurger() {
        int y = 22;
        BlockState bun = Blocks.ORANGE_TERRACOTTA.defaultBlockState();
        BlockState bunDark = Blocks.TERRACOTTA.defaultBlockState();
        BlockState patty = Blocks.BROWN_CONCRETE.defaultBlockState();
        BlockState cheese = Blocks.YELLOW_CONCRETE.defaultBlockState();
        BlockState lettuce = Blocks.LIME_CONCRETE.defaultBlockState();
        BlockState tomato = Blocks.RED_CONCRETE.defaultBlockState();
        disc(y, 5, bunDark); y++;           // нижняя булка
        disc(y, 5, bun); y++;
        disc(y, 5, patty); y++;             // котлета
        disc(y, 6, cheese); y++;            // сыр свисает
        for (int x = -6; x <= 6; x++) for (int z = -6; z <= 6; z++) {
            int r2 = x * x + z * z;
            if (r2 <= 42 && ((x + z) & 1) == 0 || r2 <= 25) set(x, y, z, lettuce);
        }
        y++;                                 // салат
        disc(y, 5, tomato); y++;            // помидор
        disc(y, 5, patty); y++;             // вторая котлета
        disc(y, 5, bun); y++;               // верхняя булка (купол)
        disc(y, 4, bun); y++;
        disc(y, 3, bun); y++;
        disc(y, 1, bun);
        // кунжут
        for (int i = 0; i < 18; i++) {
            int x = rand.nextInt(7) - 3, z = rand.nextInt(7) - 3;
            if (x * x + z * z <= 8) set(x, y - 1 - rand.nextInt(2), z, Blocks.SMOOTH_SANDSTONE.defaultBlockState());
        }
    }

    private void disc(int y, int r, BlockState s) {
        for (int x = -r; x <= r; x++) for (int z = -r; z <= r; z++) if (x * x + z * z <= r * r + r) set(x, y, z, s);
    }

    private void innerBuildings() {
        // ---- казарма котлеток (запад) ----
        for (int x = -16; x <= -11; x++) {
            for (int z = -2; z <= 8; z++) {
                boolean edge = x == -16 || x == -11 || z == -2 || z == 8;
                for (int dy = 0; dy <= 3; dy++) set(x, dy, z, edge ? Blocks.SPRUCE_PLANKS.defaultBlockState() : AIR);
                set(x, 4, z, Blocks.OAK_SLAB.defaultBlockState());
            }
        }
        fill(-11, 0, 3, -11, 1, 3, AIR); // вход
        for (int z = 0; z <= 6; z += 3) {
            set(-15, 0, z, Blocks.RED_BED.defaultBlockState().setValue(BedBlock.FACING, Direction.SOUTH).setValue(BedBlock.PART, BedPart.FOOT));
            set(-15, 0, z + 1, Blocks.RED_BED.defaultBlockState().setValue(BedBlock.FACING, Direction.SOUTH).setValue(BedBlock.PART, BedPart.HEAD));
        }
        set(-13, 3, 3, Blocks.GLOWSTONE.defaultBlockState());

        // ---- кухня и гриль (восток) ----
        for (int x = 11; x <= 16; x++) {
            for (int z = -2; z <= 8; z++) {
                boolean edge = x == 11 || x == 16 || z == -2 || z == 8;
                for (int dy = 0; dy <= 3; dy++) set(x, dy, z, edge ? Blocks.SPRUCE_PLANKS.defaultBlockState() : AIR);
                set(x, 4, z, Blocks.OAK_SLAB.defaultBlockState());
            }
        }
        fill(11, 0, 3, 11, 1, 3, AIR);
        BlockState smoker = Blocks.SMOKER.defaultBlockState();
        for (int z = 0; z <= 6; z += 2) set(15, 0, z, smoker);
        set(13, 0, 6, Blocks.CRAFTING_TABLE.defaultBlockState());
        set(14, 0, 6, Blocks.BARREL.defaultBlockState());
        set(13, 0, 0, Blocks.CAULDRON.defaultBlockState());
        fill(15, 4, 3, 15, 8, 3, Blocks.BRICKS.defaultBlockState()); // дымоход
        set(13, 3, 3, Blocks.GLOWSTONE.defaultBlockState());

        // ---- фонтан (юго-запад двора) ----
        for (int x = -10; x <= -6; x++) {
            for (int z = 10; z <= 14; z++) {
                boolean rim = x == -10 || x == -6 || z == 10 || z == 14;
                set(x, 0, z, rim ? Blocks.STONE_BRICKS.defaultBlockState() : Blocks.WATER.defaultBlockState());
            }
        }
        fill(-8, 0, 12, -8, 2, 12, Blocks.QUARTZ_PILLAR.defaultBlockState());
        set(-8, 3, 12, Blocks.WATER.defaultBlockState());

        // ---- рынок: палатки (юго-восток) ----
        BlockState[] awning = {Blocks.RED_WOOL.defaultBlockState(), Blocks.WHITE_WOOL.defaultBlockState()};
        for (int i = 0; i < 3; i++) {
            int bx = 6 + i * 4;
            for (int x = bx; x <= bx + 2; x++) for (int z = 11; z <= 13; z++) set(x, 3, z, awning[(x + z) & 1]);
            for (int[] c : new int[][]{{bx, 11}, {bx + 2, 11}, {bx, 13}, {bx + 2, 13}})
                fill(c[0], 0, c[1], c[0], 2, c[1], Blocks.SPRUCE_FENCE.defaultBlockState());
            set(bx + 1, 0, 12, Blocks.BARREL.defaultBlockState());
        }
    }

    private void decorations() {
        // фонари вдоль дорожки
        BlockState lantern = Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, false);
        for (int z = 10; z <= 26; z += 4) {
            for (int s : new int[]{-3, 3}) {
                set(s, 0, z, Blocks.SPRUCE_FENCE.defaultBlockState());
                set(s, 1, z, Blocks.SPRUCE_FENCE.defaultBlockState());
                set(s, 2, z, lantern);
            }
        }
        // кусты по углам двора
        for (int sx : new int[]{-1, 1}) for (int sz : new int[]{-1, 1}) {
            set(sx * 15, 0, sz * 15, Blocks.OAK_LEAVES.defaultBlockState().setValue(net.minecraft.world.level.block.LeavesBlock.PERSISTENT, true));
            set(sx * 15, 1, sz * 15, Blocks.OAK_LEAVES.defaultBlockState().setValue(net.minecraft.world.level.block.LeavesBlock.PERSISTENT, true));
        }
        // дверь замка: двустворчатая створка не нужна — арка открыта. Боковые факелы:
        set(-3, 3, 9, Blocks.TORCH.defaultBlockState());
        set(3, 3, 9, Blocks.TORCH.defaultBlockState());
    }
}
