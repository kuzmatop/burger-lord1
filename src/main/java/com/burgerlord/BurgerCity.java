package com.burgerlord;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * Бургер-Сити (105x105): сетка улиц, отель-небоскрёб с пентхаусом Артемки, банк с сейфом, казино,
 * Бургер-Палас, парк, полиция, офисная башня, заправка и ломбард-библиотека.
 * Стройка идёт по одному шагу за тик, чтобы сервер не лагал.
 */
public class BurgerCity {
    public static final int HALF = 52;
    public static final int VAULT_DX = 0;
    public static final int VAULT_DZ = -37;
    private static final Deque<Runnable> QUEUE = new ArrayDeque<>();
    private static final Set<Long> SKIP = new HashSet<>();
    private static final int[] BANDS = {-52, -20, 12, 44};

    private static final BlockState AIR = Blocks.AIR.defaultBlockState();
    private final ServerLevel level;
    private final int cx, cz, fy;
    private final RandomSource rand;
    private int ox = 0, oz = 0;

    private BurgerCity(ServerLevel level, int cx, int cz, int fy) {
        this.level = level;
        this.cx = cx;
        this.cz = cz;
        this.fy = fy;
        this.rand = level.getRandom();
    }

    // ------------------------------------------------------------------ служебное
    public static void runQueueStep() {
        Runnable r = QUEUE.poll();
        if (r != null) {
            try {
                r.run();
            } catch (Throwable t) {
                t.printStackTrace();
            }
        }
    }

    public static boolean isKnown(ServerLevel level, int cx, int cz) {
        long key = BlockPos.asLong(cx, 0, cz);
        if (SKIP.contains(key)) return true;
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos(cx, 0, cz);
        for (int y = 319; y >= -64; --y) {
            p.setY(y);
            if (level.getBlockState(p).is(Blocks.LODESTONE)) {
                SKIP.add(key);
                return true;
            }
        }
        return false;
    }

    public static boolean chunksLoaded(ServerLevel level, int cx, int cz) {
        for (int x = cx - 58; x <= cx + 58; x += 16) {
            for (int z = cz - 58; z <= cz + 58; z += 16) {
                if (!level.hasChunk(x >> 4, z >> 4)) return false;
            }
        }
        return level.hasChunk(cx + 58 >> 4, cz + 58 >> 4) && level.hasChunk(cx - 58 >> 4, cz - 58 >> 4);
    }

    /** Запускает строительство. false — место не подошло (вода, горы). */
    public static boolean start(ServerLevel level, int cx, int cz) {
        long key = BlockPos.asLong(cx, 0, cz);
        int min = 9999, max = -9999, sum = 0, n = 0, wet = 0;
        for (int dx = -48; dx <= 48; dx += 12) {
            for (int dz = -48; dz <= 48; dz += 12) {
                int h = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, cx + dx, cz + dz);
                if (!level.getBlockState(new BlockPos(cx + dx, h - 1, cz + dz)).getFluidState().isEmpty()) ++wet;
                min = Math.min(min, h);
                max = Math.max(max, h);
                sum += h;
                ++n;
            }
        }
        int fy = sum / n;
        if (wet > 8 || max - min > 28 || fy > 170 || fy < 40) {
            SKIP.add(key);
            return false;
        }
        SKIP.add(key);
        new BurgerCity(level, cx, cz, fy).plan();
        return true;
    }

    private void task(Runnable r) {
        QUEUE.add(r);
    }

    private void at(int x, int z, Runnable r) {
        QUEUE.add(() -> {
            this.ox = x;
            this.oz = z;
            r.run();
            this.ox = 0;
            this.oz = 0;
        });
    }

    private void plan() {
        for (int x = -HALF; x <= HALF; x += 7) {
            final int x0 = x;
            task(() -> flatten(x0, Math.min(HALF, x0 + 6)));
        }
        task(this::streetFurniture);
        at(0, 0, this::hotelLobby);
        for (int n = 0; n < 16; n++) {
            final int base = 6 + 4 * n;
            at(0, 0, () -> hotelFloor(base));
        }
        at(0, 0, this::hotelRoofAndPenthouse);
        at(0, -32, this::bank);
        at(32, 0, this::casino);
        at(-32, 0, this::burgerPalace);
        at(0, 32, this::park);
        at(-32, -32, this::police);
        at(32, -32, this::tower);
        at(-32, 32, this::gasStation);
        at(32, 32, this::library);
        task(this::populate);
    }

    // ------------------------------------------------------------------ блоки
    private static BlockState b(Block x) { return x.defaultBlockState(); }

    private void set(int x, int y, int z, BlockState s) {
        this.level.setBlock(new BlockPos(this.cx + this.ox + x, this.fy + y, this.cz + this.oz + z), s, 2);
    }

    private void fill(int x1, int y1, int z1, int x2, int y2, int z2, BlockState s) {
        for (int x = Math.min(x1, x2); x <= Math.max(x1, x2); ++x)
            for (int y = Math.min(y1, y2); y <= Math.max(y1, y2); ++y)
                for (int z = Math.min(z1, z2); z <= Math.max(z1, z2); ++z)
                    set(x, y, z, s);
    }

    /** Стены по периметру и воздух внутри (без пола и крыши). */
    private void shell(int x1, int y1, int z1, int x2, int y2, int z2, BlockState wall) {
        for (int x = x1; x <= x2; ++x)
            for (int y = y1; y <= y2; ++y)
                for (int z = z1; z <= z2; ++z)
                    set(x, y, z, (x == x1 || x == x2 || z == z1 || z == z2) ? wall : AIR);
    }

    private void chest(int x, int y, int z, Direction face, int tier) {
        BlockPos p = new BlockPos(this.cx + this.ox + x, this.fy + y, this.cz + this.oz + z);
        this.level.setBlock(p, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, face), 2);
        BlockEntity be = this.level.getBlockEntity(p);
        if (be instanceof Container) CityLoot.fill((Container) be, tier, this.rand);
    }

    private void barrel(int x, int y, int z, int tier) {
        BlockPos p = new BlockPos(this.cx + this.ox + x, this.fy + y, this.cz + this.oz + z);
        this.level.setBlock(p, Blocks.BARREL.defaultBlockState(), 2);
        BlockEntity be = this.level.getBlockEntity(p);
        if (be instanceof Container) CityLoot.fill((Container) be, tier, this.rand);
    }

    private void bed(int fx, int y, int fz, Direction toHead, Block bed) {
        BlockState foot = bed.defaultBlockState().setValue(BedBlock.FACING, toHead).setValue(BedBlock.PART, BedPart.FOOT);
        BlockState head = bed.defaultBlockState().setValue(BedBlock.FACING, toHead).setValue(BedBlock.PART, BedPart.HEAD);
        set(fx, y, fz, foot);
        set(fx + toHead.getStepX(), y, fz + toHead.getStepZ(), head);
    }

    private void ladder(int x, int y1, int y2, int z, Direction facing) {
        for (int y = y1; y <= y2; ++y) set(x, y, z, b(Blocks.LADDER).setValue(LadderBlock.FACING, facing));
    }

    private void cylinder(int cxl, int czl, int y1, int y2, double rOuter, double rInner, BlockState s) {
        int R = (int) Math.ceil(rOuter);
        for (int x = -R; x <= R; ++x)
            for (int z = -R; z <= R; ++z) {
                double d = Math.sqrt((double) (x * x + z * z));
                if (d > rOuter || d < rInner) continue;
                for (int y = y1; y <= y2; ++y) set(cxl + x, y, czl + z, s);
            }
    }

    private void tree(int x, int z) {
        for (int y = 0; y < 4; ++y) set(x, y, z, b(Blocks.OAK_LOG));
        BlockState leaf = b(Blocks.OAK_LEAVES).setValue(LeavesBlock.PERSISTENT, true);
        for (int dx = -2; dx <= 2; ++dx)
            for (int dz = -2; dz <= 2; ++dz)
                for (int dy = 3; dy <= 6; ++dy) {
                    int d = Math.abs(dx) + Math.abs(dz) + (dy - 4 > 0 ? (dy - 4) * 2 : 0);
                    if (d <= 3 && !(dx == 0 && dz == 0 && dy < 4)) set(x + dx, dy, z + dz, leaf);
                }
    }

    private void car(int x, int z, boolean alongZ, Block color) {
        int w = alongZ ? 2 : 4;
        int l = alongZ ? 4 : 2;
        fill(x, 0, z, x + w - 1, 0, z + l - 1, b(color));
        if (alongZ) {
            fill(x, 1, z + 1, x + 1, 1, z + 2, b(Blocks.LIGHT_BLUE_STAINED_GLASS));
            fill(x, 2, z + 1, x + 1, 2, z + 2, b(color));
            fill(x, 1, z, x + 1, 1, z, b(color));
            set(x, 1, z + 3, b(Blocks.RED_CONCRETE));
            set(x + 1, 1, z + 3, b(Blocks.RED_CONCRETE));
        } else {
            fill(x + 1, 1, z, x + 2, 1, z + 1, b(Blocks.LIGHT_BLUE_STAINED_GLASS));
            fill(x + 1, 2, z, x + 2, 2, z + 1, b(color));
            fill(x, 1, z, x, 1, z + 1, b(color));
            set(x + 3, 1, z, b(Blocks.RED_CONCRETE));
            set(x + 3, 1, z + 1, b(Blocks.RED_CONCRETE));
        }
    }

    // ------------------------------------------------------------------ земля и улицы
    private BlockState ground(int x, int z) {
        int ox = Math.floorMod(x + HALF, 32), oz = Math.floorMod(z + HALF, 32);
        boolean sx = ox < 9, sz = oz < 9;
        if (sx || sz) {
            if (sx && sz) {
                boolean road = (ox >= 2 && ox <= 6) || (oz >= 2 && oz <= 6);
                return road ? b(Blocks.BLACK_CONCRETE) : b(Blocks.LIGHT_GRAY_CONCRETE);
            }
            if (sx) {
                if (ox < 2 || ox > 6) return b(Blocks.LIGHT_GRAY_CONCRETE);
                return (ox == 4 && Math.floorMod(z, 4) < 2) ? b(Blocks.YELLOW_CONCRETE) : b(Blocks.BLACK_CONCRETE);
            }
            if (oz < 2 || oz > 6) return b(Blocks.LIGHT_GRAY_CONCRETE);
            return (oz == 4 && Math.floorMod(x, 4) < 2) ? b(Blocks.YELLOW_CONCRETE) : b(Blocks.BLACK_CONCRETE);
        }
        int px = Math.floorDiv(x + HALF, 32) - 1, pz = Math.floorDiv(z + HALF, 32) - 1;
        if (px == 0 && pz == 1) return b(Blocks.GRASS_BLOCK);
        if (px == -1 && pz == 1) return b(Blocks.GRAY_CONCRETE);
        return b(Blocks.POLISHED_ANDESITE);
    }

    private void flatten(int x0, int x1) {
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        BlockState stone = b(Blocks.STONE);
        for (int x = x0; x <= x1; ++x) {
            for (int z = -HALF; z <= HALF; ++z) {
                for (int dy = -2; dy >= -30; --dy) {
                    p.set(this.cx + x, this.fy + dy, this.cz + z);
                    if (this.level.getBlockState(p).isSolid()) break;
                    this.level.setBlock(p, stone, 2);
                }
                this.level.setBlock(new BlockPos(this.cx + x, this.fy - 1, this.cz + z), ground(x, z), 2);
                for (int dy = 0; dy <= 46; ++dy) {
                    p.set(this.cx + x, this.fy + dy, this.cz + z);
                    if (!this.level.getBlockState(p).isAir()) this.level.setBlock(p, AIR, 2);
                }
            }
        }
    }

    private void streetFurniture() {
        for (int x = -HALF; x <= HALF; ++x) {
            for (int z = -HALF; z <= HALF; ++z) {
                int ox = Math.floorMod(x + HALF, 32), oz = Math.floorMod(z + HALF, 32);
                boolean sx = ox < 9, sz = oz < 9;
                if (sx && !sz && (ox == 1 || ox == 7) && Math.floorMod(z + HALF, 12) == 0
                        || sz && !sx && (oz == 1 || oz == 7) && Math.floorMod(x + HALF, 12) == 0) {
                    fill(x, 0, z, x, 3, z, b(Blocks.STONE_BRICK_WALL));
                    set(x, 4, z, b(Blocks.SEA_LANTERN));
                }
            }
        }
        Block[] colors = {Blocks.RED_CONCRETE, Blocks.BLUE_CONCRETE, Blocks.WHITE_CONCRETE, Blocks.YELLOW_CONCRETE,
            Blocks.LIME_CONCRETE, Blocks.ORANGE_CONCRETE, Blocks.GRAY_CONCRETE, Blocks.CYAN_CONCRETE};
        for (int bs : BANDS) {
            for (int z = -HALF + 4; z <= HALF - 8; z += 20) {
                int zz = z + this.rand.nextInt(6);
                if (Math.floorMod(zz + HALF, 32) >= 9 && Math.floorMod(zz + 3 + HALF, 32) >= 9)
                    car(bs + (this.rand.nextBoolean() ? 2 : 5), zz, true, colors[this.rand.nextInt(colors.length)]);
            }
            for (int x = -HALF + 4; x <= HALF - 8; x += 22) {
                int xx = x + this.rand.nextInt(6);
                if (Math.floorMod(xx + HALF, 32) >= 9 && Math.floorMod(xx + 3 + HALF, 32) >= 9)
                    car(xx, bs + (this.rand.nextBoolean() ? 2 : 5), false, colors[this.rand.nextInt(colors.length)]);
            }
        }
    }

    // ------------------------------------------------------------------ ОТЕЛЬ
    private void hotelLobby() {
        for (int x = -11; x <= 11; ++x)
            for (int z = -11; z <= 11; ++z)
                set(x, -1, z, ((x + z) & 1) == 0 ? b(Blocks.QUARTZ_BLOCK) : b(Blocks.SMOOTH_QUARTZ));
        shell(-11, 0, -11, 11, 5, 11, b(Blocks.WHITE_CONCRETE));
        // стеклянный фасад на юг и окна
        for (int x = -10; x <= 10; ++x) {
            if (Math.abs(x) >= 3) fill(x, 1, 11, x, 4, 11, b(Blocks.LIGHT_BLUE_STAINED_GLASS));
        }
        fill(-2, 0, 11, 2, 3, 11, AIR);
        fill(-3, 0, 11, -3, 5, 11, b(Blocks.QUARTZ_PILLAR));
        fill(3, 0, 11, 3, 5, 11, b(Blocks.QUARTZ_PILLAR));
        for (int z = -9; z <= 9; ++z) {
            if (Math.floorMod(z, 3) != 0) {
                fill(-11, 2, z, -11, 4, z, b(Blocks.LIGHT_BLUE_STAINED_GLASS));
                fill(11, 2, z, 11, 4, z, b(Blocks.LIGHT_BLUE_STAINED_GLASS));
            }
        }
        fill(-11, 6, -11, 11, 6, 11, b(Blocks.QUARTZ_BLOCK));
        // сердцевина (лифтовой холл)
        shell(-3, 0, -3, 3, 5, 3, b(Blocks.WHITE_CONCRETE));
        fill(-1, 0, 3, 1, 2, 3, AIR);
        // стойка ресепшена
        fill(-6, 0, 6, 6, 0, 6, b(Blocks.QUARTZ_BLOCK));
        fill(-6, 1, 6, 6, 1, 6, b(Blocks.QUARTZ_SLAB));
        chest(0, 0, 8, Direction.SOUTH, 0);
        // диваны и ковры
        for (int x : new int[]{-8, 8}) {
            fill(x - 1, -1, 7, x + 1, -1, 9, b(Blocks.RED_CARPET));
            set(x - 1, 0, 9, b(Blocks.RED_WOOL));
            set(x, 0, 9, b(Blocks.RED_WOOL));
            set(x + 1, 0, 9, b(Blocks.RED_WOOL));
        }
        for (int x : new int[]{-8, 8}) for (int z : new int[]{-8, 8}) {
            fill(x, 0, z, x, 3, z, b(Blocks.QUARTZ_PILLAR));
        }
        for (int x : new int[]{-9, -5, 5, 9}) set(x, 5, 0, b(Blocks.SEA_LANTERN));
        for (int x : new int[]{-8, 8}) set(x, 5, 8, b(Blocks.SEA_LANTERN));
        set(-9, 5, -9, b(Blocks.SEA_LANTERN));
        set(9, 5, -9, b(Blocks.SEA_LANTERN));
        set(0, 5, 8, b(Blocks.SEA_LANTERN));
        fill(-1, 6, -1, 1, 6, 1, b(Blocks.SEA_LANTERN));
        ladder(0, 0, 5, -2, Direction.SOUTH);
        fill(0, 0, -3, 0, 5, -3, b(Blocks.WHITE_CONCRETE));
        // крыльцо и вывеска
        fill(-5, -1, 12, 5, -1, 13, b(Blocks.QUARTZ_BLOCK));
        fill(-5, 5, 11, 5, 5, 11, b(Blocks.GOLD_BLOCK));
    }

    private static final int[][] ROOMS = {
        {-10, -1, -10, -4}, {1, 10, -10, -4}, {-10, -1, 4, 10}, {1, 10, 4, 10}, {-10, -4, -2, 2}, {4, 10, -2, 2}};

    private void hotelFloor(int base) {
        BlockState conc = b(Blocks.WHITE_CONCRETE);
        BlockState glass = b(Blocks.LIGHT_BLUE_STAINED_GLASS);
        fill(-11, base, -11, 11, base, 11, b(Blocks.SMOOTH_QUARTZ));
        // внешние стены с окнами
        for (int x = -11; x <= 11; ++x)
            for (int z = -11; z <= 11; ++z) {
                if (!(x == -11 || x == 11 || z == -11 || z == 11)) {
                    fill(x, base + 1, z, x, base + 3, z, AIR);
                    continue;
                }
                int along = (x == -11 || x == 11) ? z : x;
                boolean win = Math.floorMod(along, 3) != 0 && Math.abs(along) < 11;
                set(x, base + 1, z, conc);
                set(x, base + 2, z, win ? glass : conc);
                set(x, base + 3, z, win ? glass : conc);
            }
        // перегородки
        fill(-10, base + 1, -3, 10, base + 3, -3, conc);
        fill(-10, base + 1, 3, 10, base + 3, 3, conc);
        fill(-3, base + 1, -2, -3, base + 3, 2, conc);
        fill(3, base + 1, -2, 3, base + 3, 2, conc);
        fill(0, base + 1, -10, 0, base + 3, -4, conc);
        fill(0, base + 1, 4, 0, base + 3, 10, conc);
        // двери
        for (int d : new int[]{-2, 2}) {
            fill(d, base + 1, -3, d, base + 2, -3, AIR);
            fill(d, base + 1, 3, d, base + 2, 3, AIR);
        }
        fill(-3, base + 1, 0, -3, base + 2, 0, AIR);
        fill(3, base + 1, 0, 3, base + 2, 0, AIR);
        // лестница-лифт
        ladder(0, base, base + 3, -2, Direction.SOUTH);
        fill(0, base + 1, -3, 0, base + 3, -3, conc);
        set(0, base, -2, b(Blocks.LADDER).setValue(LadderBlock.FACING, Direction.SOUTH));
        set(0, base + 3, 0, b(Blocks.SEA_LANTERN));
        // номера
        Block[] beds = {Blocks.RED_BED, Blocks.BLUE_BED, Blocks.WHITE_BED, Blocks.GREEN_BED, Blocks.YELLOW_BED, Blocks.PURPLE_BED};
        for (int i = 0; i < ROOMS.length; i++) {
            int[] r = ROOMS[i];
            int xc = (r[0] + r[1]) / 2, zc = (r[2] + r[3]) / 2;
            Block bedBlock = beds[this.rand.nextInt(beds.length)];
            fill(xc - 1, base + 1, zc - 1, xc + 1, base + 1, zc + 1, i % 2 == 0 ? b(Blocks.RED_CARPET) : b(Blocks.CYAN_CARPET));
            if (i < 2) { bed(xc, base + 1, -8, Direction.NORTH, bedBlock); set(xc + 1, base + 1, -9, b(Blocks.BARREL)); }
            else if (i < 4) { bed(xc, base + 1, 8, Direction.SOUTH, bedBlock); set(xc + 1, base + 1, 9, b(Blocks.BARREL)); }
            else if (i == 4) { bed(-8, base + 1, 0, Direction.WEST, bedBlock); set(-9, base + 1, 1, b(Blocks.BARREL)); }
            else { bed(8, base + 1, 0, Direction.EAST, bedBlock); set(9, base + 1, 1, b(Blocks.BARREL)); }
            set(xc, base + 3, zc, b(Blocks.SEA_LANTERN));
        }
        // минибар-сейф на этаже
        if (this.rand.nextInt(3) == 0) barrel(-9, base + 1, -9, 1);
    }

    private void hotelRoofAndPenthouse() {
        fill(-11, 70, -11, 11, 70, 11, b(Blocks.QUARTZ_BLOCK));
        // ограждение террасы
        for (int x = -11; x <= 11; ++x)
            for (int z = -11; z <= 11; ++z)
                if (x == -11 || x == 11 || z == -11 || z == 11) {
                    set(x, 71, z, b(Blocks.WHITE_CONCRETE));
                    set(x, 72, z, b(Blocks.LIGHT_BLUE_STAINED_GLASS));
                }
        // бассейн
        for (int x = -10; x <= -4; ++x)
            for (int z = 3; z <= 9; ++z) {
                boolean edge = x == -10 || x == -4 || z == 3 || z == 9;
                set(x, 71, z, edge ? b(Blocks.QUARTZ_BLOCK) : b(Blocks.LIGHT_BLUE_CONCRETE));
                set(x, 72, z, edge ? b(Blocks.QUARTZ_SLAB) : b(Blocks.WATER));
            }
        for (int x = 5; x <= 9; x += 2) set(x, 71, 8, b(Blocks.WHITE_WOOL));
        // пентхаус 15x15
        for (int x = -7; x <= 7; ++x)
            for (int z = -7; z <= 7; ++z) {
                boolean edge = x == -7 || x == 7 || z == -7 || z == 7;
                set(x, 70, z, ((x + z) & 1) == 0 ? b(Blocks.POLISHED_BLACKSTONE) : b(Blocks.SMOOTH_QUARTZ));
                for (int y = 71; y <= 77; ++y) {
                    if (!edge) { set(x, y, z, AIR); continue; }
                    boolean pillar = Math.floorMod(x, 4) == 0 && Math.floorMod(z, 4) == 0 || (Math.abs(x) == 7 && Math.abs(z) == 7);
                    set(x, y, z, pillar || y == 71 ? b(Blocks.BLACK_CONCRETE) : b(Blocks.TINTED_GLASS));
                }
                set(x, 78, z, b(Blocks.BLACK_CONCRETE));
            }
        fill(-1, 71, 7, 1, 74, 7, AIR);   // выход на террасу
        fill(-5, 71, -5, 5, 71, 5, b(Blocks.RED_CARPET));
        // лестница из лифтового холла в пентхаус
        set(0, 70, -2, b(Blocks.LADDER).setValue(LadderBlock.FACING, Direction.SOUTH));
        ladder(0, 71, 72, -2, Direction.SOUTH);
        fill(-1, 71, -3, 1, 77, -3, b(Blocks.BLACK_CONCRETE));
        // трон и золото
        fill(-2, 71, -6, 2, 71, -6, b(Blocks.GOLD_BLOCK));
        fill(-1, 72, -6, 1, 72, -6, b(Blocks.GOLD_BLOCK));
        set(0, 73, -6, b(Blocks.GOLD_BLOCK));
        for (int x : new int[]{-6, 6}) for (int z : new int[]{-6, 6}) {
            fill(x, 71, z, x, 73, z, b(Blocks.GOLD_BLOCK));
            set(x, 74, z, b(Blocks.SEA_LANTERN));
        }
        // бар
        fill(3, 71, 2, 6, 71, 2, b(Blocks.QUARTZ_BLOCK));
        for (int x = 3; x <= 6; ++x) set(x, 72, 2, b(Blocks.QUARTZ_SLAB));
        barrel(6, 71, 3, 1);
        // сейфы пентхауса
        chest(-6, 71, 1, Direction.EAST, 2);
        chest(-6, 71, 3, Direction.EAST, 2);
        chest(6, 71, -4, Direction.WEST, 2);
        fill(-1, 77, -1, 1, 77, 1, b(Blocks.SEA_LANTERN));
        for (int x : new int[]{-4, 4}) for (int z : new int[]{-4, 4}) set(x, 77, z, b(Blocks.SEA_LANTERN));
        // вертолётная площадка на кровле пентхауса — декоративный шпиль
        fill(0, 79, 0, 0, 86, 0, b(Blocks.IRON_BARS));
        set(0, 87, 0, b(Blocks.SEA_LANTERN));
        fill(-1, 79, -1, 1, 79, 1, b(Blocks.GOLD_BLOCK));
    }

    // ------------------------------------------------------------------ БАНК
    private void bank() {
        fill(-9, -1, -9, 9, -1, 9, b(Blocks.POLISHED_ANDESITE));
        fill(-8, -1, -8, 8, -1, 8, b(Blocks.QUARTZ_BLOCK));
        shell(-8, 0, -8, 8, 8, 8, b(Blocks.STONE_BRICKS));
        fill(-8, 9, -8, 8, 9, 8, b(Blocks.SMOOTH_STONE));
        fill(-9, 9, 9, 9, 9, 9, b(Blocks.QUARTZ_BLOCK));
        for (int x : new int[]{-7, -4, 4, 7}) fill(x, 0, 9, x, 8, 9, b(Blocks.QUARTZ_PILLAR));
        fill(-9, 10, 9, 9, 10, 9, b(Blocks.GOLD_BLOCK));
        fill(-2, 0, 8, 2, 3, 8, AIR);
        for (int x : new int[]{-6, -5, 5, 6}) fill(x, 1, 8, x, 4, 8, b(Blocks.LIGHT_BLUE_STAINED_GLASS));
        for (int z : new int[]{-4, 0, 4}) {
            fill(-8, 2, z, -8, 4, z, b(Blocks.LIGHT_BLUE_STAINED_GLASS));
            fill(8, 2, z, 8, 4, z, b(Blocks.LIGHT_BLUE_STAINED_GLASS));
        }
        // операционный зал
        fill(-6, 0, 1, 6, 0, 1, b(Blocks.QUARTZ_BLOCK));
        fill(-6, 1, 1, 6, 2, 1, b(Blocks.IRON_BARS));
        fill(-1, 0, 1, 1, 2, 1, AIR);
        fill(-3, 0, 5, 3, 0, 5, b(Blocks.RED_CARPET));
        for (int x : new int[]{-5, 0, 5}) set(x, 7, 4, b(Blocks.SEA_LANTERN));
        for (int x : new int[]{-5, 0, 5}) set(x, 7, -1, b(Blocks.SEA_LANTERN));
        // банкоматы
        for (int x : new int[]{-7, 7}) {
            fill(x, 0, 6, x, 1, 6, b(Blocks.IRON_BLOCK));
            set(x, 2, 6, b(Blocks.GREEN_STAINED_GLASS));
        }
        // хранилище
        shell(-4, 0, -8, 4, 5, -3, b(Blocks.DEEPSLATE_BRICKS));
        fill(-3, 6, -8, 3, 6, -3, b(Blocks.DEEPSLATE_BRICKS));
        fill(-1, 0, -3, 1, 2, -3, AIR);
        set(-2, 1, -3, b(Blocks.IRON_BARS));
        set(2, 1, -3, b(Blocks.IRON_BARS));
        fill(-1, -1, -6, 1, -1, -4, b(Blocks.GOLD_BLOCK));
        set(0, 0, -5, b(Blocks.RESPAWN_ANCHOR));        // сейф-терминал: тут идёт взлом
        for (int z = -7; z <= -4; ++z) { barrel(-3, 0, z, 1); barrel(3, 0, z, 1); }
        set(0, 4, -5, b(Blocks.SEA_LANTERN));
        set(0, 4, -7, b(Blocks.SEA_LANTERN));
    }

    // ------------------------------------------------------------------ КАЗИНО
    private void casino() {
        for (int x = -10; x <= 10; ++x)
            for (int z = -10; z <= 10; ++z)
                set(x, -1, z, ((x + z) & 1) == 0 ? b(Blocks.RED_CONCRETE) : b(Blocks.BLACK_CONCRETE));
        shell(-9, 0, -9, 9, 8, 9, b(Blocks.PURPLE_CONCRETE));
        fill(-9, 9, -9, 9, 9, 9, b(Blocks.BLACK_CONCRETE));
        for (int i = -9; i <= 9; ++i) {
            set(i, 6, -9, b(Blocks.SHROOMLIGHT)); set(i, 6, 9, b(Blocks.SHROOMLIGHT));
            set(-9, 6, i, b(Blocks.SHROOMLIGHT)); set(9, 6, i, b(Blocks.SHROOMLIGHT));
        }
        fill(-9, 0, -2, -9, 4, 2, AIR);                       // вход со стороны отеля
        for (int z : new int[]{-6, 6}) fill(-9, 1, z, -9, 4, z, b(Blocks.PURPLE_STAINED_GLASS));
        for (int x = -7; x <= 7; x += 2) {                    // игровые автоматы
            set(x, 0, -8, b(Blocks.BLACK_CONCRETE));
            set(x, 1, -8, b(Blocks.SHROOMLIGHT));
            set(x, 2, -8, b(Blocks.RED_CONCRETE));
        }
        for (int[] t : new int[][]{{-3, -2}, {3, -2}, {-3, 4}, {3, 4}}) {  // столы
            fill(t[0] - 1, 0, t[1], t[0] + 1, 0, t[1] + 1, b(Blocks.GREEN_WOOL));
            fill(t[0] - 1, 1, t[1] - 1, t[0] + 1, 1, t[1] - 1, b(Blocks.RED_CARPET));
        }
        fill(5, 0, 7, 8, 0, 7, b(Blocks.SPRUCE_PLANKS));       // бар
        barrel(8, 0, 8, 1);
        chest(7, 0, -7, Direction.SOUTH, 1);
        chest(-7, 0, 7, Direction.NORTH, 1);
        // VIP-сейф казино
        chest(8, 0, -8, Direction.WEST, 2);
        for (int x : new int[]{-6, 0, 6}) for (int z : new int[]{-5, 3}) set(x, 8, z, b(Blocks.SEA_LANTERN));
        fill(-9, 10, -9, 9, 10, -9, b(Blocks.SHROOMLIGHT));
    }

    // ------------------------------------------------------------------ БУРГЕР-ПАЛАС
    private void burgerPalace() {
        cylinder(0, 0, -1, -1, 11, 0, b(Blocks.WHITE_CONCRETE));
        for (int x = -10; x <= 10; ++x) for (int z = -10; z <= 10; ++z)
            if (x * x + z * z <= 64) set(x, -1, z, ((x + z) & 1) == 0 ? b(Blocks.RED_CONCRETE) : b(Blocks.WHITE_CONCRETE));
        cylinder(0, 0, 0, 2, 10.5, 8, b(Blocks.ORANGE_TERRACOTTA));       // нижняя булка
        cylinder(0, 0, 3, 4, 11.5, 8, b(Blocks.BROWN_CONCRETE));          // котлета
        cylinder(0, 0, 5, 5, 11.5, 8, b(Blocks.YELLOW_CONCRETE));         // сыр
        cylinder(0, 0, 6, 6, 12.5, 8, b(Blocks.LIME_CONCRETE));           // салат
        cylinder(0, 0, 7, 7, 11.5, 8, b(Blocks.RED_CONCRETE));            // помидор
        cylinder(0, 0, 8, 9, 11.5, 8, b(Blocks.BROWN_CONCRETE));          // вторая котлета
        for (int y = 0; y <= 8; ++y) {                                     // верхняя булка — купол
            double r = 11.5 * Math.sqrt(1.0 - (double) (y * y) / 81.0);
            cylinder(0, 0, 10 + y, 10 + y, r, Math.max(0.0, r - 1.6), b(Blocks.ORANGE_TERRACOTTA));
            if (y < 8) cylinder(0, 0, 10 + y, 10 + y, r - 1.6 + 0.01, 0.0, AIR);
        }
        for (int i = 0; i < 40; ++i) {                                     // кунжут
            double a = this.rand.nextDouble() * Math.PI * 2.0;
            int y = this.rand.nextInt(6);
            double r = 11.5 * Math.sqrt(1.0 - (double) (y * y) / 81.0);
            set((int) Math.round(Math.cos(a) * r), 10 + y, (int) Math.round(Math.sin(a) * r), b(Blocks.WHITE_CONCRETE));
        }
        fill(-2, 0, 6, 2, 3, 13, AIR);                                     // вход (юг)
        fill(-3, 0, 10, 3, 0, 14, b(Blocks.GRAY_CONCRETE));
        for (int[] l : new int[][]{{8, 0}, {-8, 0}, {0, 8}, {0, -8}, {6, 6}, {-6, 6}, {6, -6}, {-6, -6}})
            set(l[0], 4, l[1], b(Blocks.SEA_LANTERN));
        for (int y = 10; y <= 15; y += 2) set(0, y, 0, b(Blocks.SEA_LANTERN));
        for (int y = 10; y <= 14; ++y) if (y % 2 == 1) set(0, y, 0, b(Blocks.IRON_BARS));
        // стойка и кухня
        fill(-5, 0, -3, 5, 0, -3, b(Blocks.QUARTZ_BLOCK));
        fill(-5, 1, -3, 5, 1, -3, b(Blocks.QUARTZ_SLAB));
        set(-4, 0, -5, b(Blocks.SMOKER));
        set(-2, 0, -5, b(Blocks.SMOKER));
        set(0, 0, -5, b(Blocks.FURNACE));
        chest(2, 0, -6, Direction.SOUTH, 0);
        chest(4, 0, -6, Direction.SOUTH, 0);
        barrel(-5, 0, -6, 0);
        // столики
        for (int[] t : new int[][]{{-6, 3}, {6, 3}, {-3, 6}, {3, 6}, {-7, -1}, {7, -1}}) {
            set(t[0], 0, t[1], b(Blocks.OAK_FENCE));
            set(t[0], 1, t[1], b(Blocks.OAK_PRESSURE_PLATE));
        }
    }

    // ------------------------------------------------------------------ ПАРК
    private void park() {
        for (int x = -11; x <= 11; ++x) for (int z = -11; z <= 11; ++z)
            if (Math.abs(x) <= 1 || Math.abs(z) <= 1) set(x, -1, z, b(Blocks.DIRT_PATH));
        // фонтан
        for (int x = -4; x <= 4; ++x) for (int z = -4; z <= 4; ++z) {
            double d = Math.sqrt((double) (x * x + z * z));
            if (d > 4.2) continue;
            set(x, -1, z, b(Blocks.QUARTZ_BLOCK));
            if (d >= 3.2) set(x, 0, z, b(Blocks.SMOOTH_QUARTZ));
            else set(x, 0, z, b(Blocks.WATER));
        }
        fill(0, 0, 0, 0, 1, 0, b(Blocks.QUARTZ_PILLAR));
        set(0, 2, 0, b(Blocks.ORANGE_TERRACOTTA));
        set(0, 3, 0, b(Blocks.BROWN_CONCRETE));
        set(0, 4, 0, b(Blocks.LIME_CONCRETE));
        set(0, 5, 0, b(Blocks.YELLOW_CONCRETE));
        set(0, 6, 0, b(Blocks.ORANGE_TERRACOTTA));
        set(0, 7, 0, b(Blocks.SEA_LANTERN));
        int[][] trees = {{-8, -8}, {8, -8}, {-8, 8}, {8, 8}, {-7, -3}, {7, 3}, {-3, 8}, {3, -8}};
        for (int[] t : trees) tree(t[0], t[1]);
        // цветы
        BlockState[] fl = {b(Blocks.POPPY), b(Blocks.DANDELION), b(Blocks.AZURE_BLUET), b(Blocks.OXEYE_DAISY)};
        for (int i = 0; i < 40; ++i) {
            int x = this.rand.nextInt(21) - 10, z = this.rand.nextInt(21) - 10;
            if (Math.abs(x) <= 1 || Math.abs(z) <= 1 || x * x + z * z < 25) continue;
            set(x, 0, z, fl[this.rand.nextInt(fl.length)]);
        }
        // скамейки
        for (int[] bch : new int[][]{{-6, 2}, {6, -2}, {2, 6}, {-2, -6}}) {
            set(bch[0], 0, bch[1], b(Blocks.SPRUCE_SLAB));
            set(bch[0], 0, bch[1] + 1, b(Blocks.SPRUCE_SLAB));
        }
        // ларёк с хот-догами
        fill(-10, 0, 9, -8, 0, 9, b(Blocks.RED_TERRACOTTA));
        fill(-10, 3, 8, -8, 3, 10, b(Blocks.RED_WOOL));
        for (int x : new int[]{-10, -8}) { set(x, 1, 8, b(Blocks.OAK_FENCE)); set(x, 2, 8, b(Blocks.OAK_FENCE)); }
        chest(-9, 0, 10, Direction.NORTH, 0);
        // фонари
        for (int[] l : new int[][]{{-5, -5}, {5, 5}, {-5, 5}, {5, -5}}) {
            fill(l[0], 0, l[1], l[0], 3, l[1], b(Blocks.STONE_BRICK_WALL));
            set(l[0], 4, l[1], b(Blocks.SEA_LANTERN));
        }
    }

    // ------------------------------------------------------------------ ПОЛИЦИЯ
    private void police() {
        fill(-8, -1, -8, 8, -1, 8, b(Blocks.POLISHED_ANDESITE));
        shell(-7, 0, -7, 7, 3, 7, b(Blocks.BLUE_CONCRETE));
        shell(-7, 4, -7, 7, 7, 7, b(Blocks.WHITE_CONCRETE));
        fill(-7, 8, -7, 7, 8, 7, b(Blocks.BLUE_CONCRETE));
        fill(-1, 0, 7, 1, 2, 7, AIR);                 // вход (юг)
        for (int x : new int[]{-5, -4, 4, 5}) { fill(x, 1, 7, x, 2, 7, b(Blocks.LIGHT_BLUE_STAINED_GLASS)); fill(x, 5, 7, x, 6, 7, b(Blocks.LIGHT_BLUE_STAINED_GLASS)); }
        for (int z : new int[]{-4, 0, 4}) { fill(-7, 5, z, -7, 6, z, b(Blocks.LIGHT_BLUE_STAINED_GLASS)); fill(7, 5, z, 7, 6, z, b(Blocks.LIGHT_BLUE_STAINED_GLASS)); }
        fill(-7, 4, -7, 7, 4, -7, b(Blocks.WHITE_CONCRETE));
        fill(-7, 3, -7, 7, 3, 7, b(Blocks.BLUE_CONCRETE));
        // камеры (клетки)
        for (int x : new int[]{2, 5}) {
            fill(x, 0, -6, x, 2, -2, b(Blocks.IRON_BARS));
            fill(x + 1, 0, -6, x + 1, 2, -6, b(Blocks.IRON_BARS));
        }
        // оружейная
        chest(-6, 0, -6, Direction.EAST, 1);
        chest(-6, 0, -5, Direction.EAST, 1);
        barrel(-6, 0, -4, 1);
        fill(-3, 0, 2, 3, 0, 2, b(Blocks.SPRUCE_PLANKS));  // стойка
        set(0, 3, 0, b(Blocks.SEA_LANTERN));
        for (int x : new int[]{-4, 4}) set(x, 3, 4, b(Blocks.SEA_LANTERN));
        // сирены на крыше
        set(-5, 9, -5, b(Blocks.RED_CONCRETE)); set(-4, 9, -5, b(Blocks.BLUE_CONCRETE));
        set(5, 9, 5, b(Blocks.BLUE_CONCRETE)); set(4, 9, 5, b(Blocks.RED_CONCRETE));
        set(0, 9, 0, b(Blocks.SEA_LANTERN));
        car(-5, 9, false, Blocks.WHITE_CONCRETE);
    }

    // ------------------------------------------------------------------ БАШНЯ
    private void tower() {
        fill(-8, -1, -8, 8, -1, 8, b(Blocks.POLISHED_ANDESITE));
        BlockState glass = b(Blocks.CYAN_STAINED_GLASS);
        BlockState conc = b(Blocks.GRAY_CONCRETE);
        for (int x = -7; x <= 7; ++x) for (int z = -7; z <= 7; ++z) {
            boolean edge = x == -7 || x == 7 || z == -7 || z == 7;
            boolean corner = Math.abs(x) >= 6 && Math.abs(z) >= 6;
            for (int y = 0; y <= 44; ++y) {
                if (!edge) set(x, y, z, AIR);
                else set(x, y, z, (corner || (x == -7 && z == 0)) ? conc : glass);
            }
        }
        for (int f = 0; f <= 11; ++f) {
            int y = f * 4;
            if (f == 0) continue;
            fill(-6, y, -6, 6, y, 6, conc);
            ladder(-6, y, y, 0, Direction.EAST);
            if (f < 11) {
                set(0, y + 3, 0, b(Blocks.SEA_LANTERN));
                set(-3, y + 1, -3, b(Blocks.LECTERN));
                set(3, y + 1, 3, b(Blocks.CRAFTING_TABLE));
                if (f % 3 == 0) chest(5, y + 1, -5, Direction.WEST, 1);
            }
        }
        ladder(-6, 0, 43, 0, Direction.EAST);
        for (int y = 0; y <= 44; ++y) set(-7, y, 0, conc);
        fill(-1, 0, 7, 1, 3, 7, AIR);
        fill(-7, 44, -7, 7, 44, 7, b(Blocks.BLACK_CONCRETE));
        fill(-2, 44, -2, 2, 44, 2, b(Blocks.YELLOW_CONCRETE));
        fill(-1, 44, -1, 1, 44, 1, b(Blocks.BLACK_CONCRETE));
        fill(0, 45, 0, 0, 52, 0, b(Blocks.IRON_BARS));
        set(0, 53, 0, b(Blocks.SEA_LANTERN));
        chest(6, 45, 6, Direction.NORTH, 2);
        fill(-7, 45, -7, 7, 45, -7, b(Blocks.GLASS));
    }

    // ------------------------------------------------------------------ ЗАПРАВКА
    private void gasStation() {
        for (int x : new int[]{-6, 6}) for (int z : new int[]{-3, 3}) fill(x, 0, z, x, 4, z, b(Blocks.WHITE_CONCRETE));
        fill(-8, 5, -5, 8, 5, 5, b(Blocks.RED_CONCRETE));
        fill(-8, 6, -5, 8, 6, -5, b(Blocks.WHITE_CONCRETE));
        fill(-8, 6, 5, 8, 6, 5, b(Blocks.WHITE_CONCRETE));
        for (int x : new int[]{-3, 3}) { set(x, 4, 0, b(Blocks.SEA_LANTERN)); }
        for (int x : new int[]{-3, 3}) {
            fill(x, 0, 0, x, 1, 0, b(Blocks.RED_CONCRETE));
            set(x, 2, 0, b(Blocks.BLACK_CONCRETE));
            set(x, 1, 1, b(Blocks.GLASS_PANE));
        }
        // магазин
        shell(-6, 0, 7, 6, 4, 11, b(Blocks.WHITE_CONCRETE));
        fill(-6, 5, 7, 6, 5, 11, b(Blocks.RED_CONCRETE));
        for (int x = -5; x <= 5; ++x) if (x != 0) fill(x, 1, 7, x, 3, 7, b(Blocks.LIGHT_BLUE_STAINED_GLASS));
        fill(-1, 0, 7, 1, 2, 7, AIR);
        fill(-4, 0, 9, 4, 0, 9, b(Blocks.QUARTZ_BLOCK));
        chest(5, 0, 10, Direction.NORTH, 1);
        chest(-5, 0, 10, Direction.NORTH, 1);
        barrel(0, 0, 11 - 1, 1);
        set(0, 3, 9, b(Blocks.SEA_LANTERN));
        for (int y = 0; y < 3; ++y) set(8, y, 8, b(Blocks.BLACK_CONCRETE));      // шины
        for (int y = 0; y < 2; ++y) set(8, y, 9, b(Blocks.BLACK_CONCRETE));
        car(-3, -8, false, Blocks.ORANGE_CONCRETE);
    }

    // ------------------------------------------------------------------ ЛОМБАРД-БИБЛИОТЕКА
    private void library() {
        fill(-8, -1, -7, 8, -1, 7, b(Blocks.SPRUCE_PLANKS));
        shell(-7, 0, -6, 7, 6, 6, b(Blocks.BRICKS));
        fill(-7, 7, -6, 7, 7, 6, b(Blocks.STONE_BRICKS));
        fill(-1, 0, -6, 1, 2, -6, AIR);             // вход (север — к отелю)
        for (int x : new int[]{-5, -4, 4, 5}) fill(x, 2, -6, x, 4, -6, b(Blocks.GLASS));
        for (int z : new int[]{-3, 0, 3}) { fill(-7, 2, z, -7, 4, z, b(Blocks.GLASS)); fill(7, 2, z, 7, 4, z, b(Blocks.GLASS)); }
        for (int x = -6; x <= 6; ++x) { if (Math.abs(x) > 1) { fill(x, 0, 5, x, 2, 5, b(Blocks.BOOKSHELF)); } }
        for (int z = -4; z <= 4; ++z) { if (z != 0) { fill(-6, 0, z, -6, 2, z, b(Blocks.BOOKSHELF)); fill(6, 0, z, 6, 2, z, b(Blocks.BOOKSHELF)); } }
        set(0, 0, 1, b(Blocks.ENCHANTING_TABLE));
        for (int[] s : new int[][]{{-2, 1}, {2, 1}, {-2, -1}, {2, -1}}) set(s[0], 0, s[1], b(Blocks.BOOKSHELF));
        set(-4, 0, -4, b(Blocks.BREWING_STAND));
        set(-5, 0, -4, b(Blocks.CAULDRON));
        set(4, 0, -4, b(Blocks.ANVIL));
        set(5, 0, -4, b(Blocks.GRINDSTONE));
        // ломбард
        fill(2, 0, 3, 5, 0, 3, b(Blocks.SPRUCE_PLANKS));
        chest(5, 0, 4, Direction.NORTH, 2);
        chest(3, 0, 4, Direction.NORTH, 1);
        set(0, 5, 0, b(Blocks.SEA_LANTERN));
        for (int x : new int[]{-4, 4}) set(x, 5, 2, b(Blocks.SEA_LANTERN));
        for (int x : new int[]{-4, 4}) set(x, 5, -3, b(Blocks.SEA_LANTERN));
    }

    // ------------------------------------------------------------------ ЖИТЕЛИ
    private <T extends Entity> T make(EntityType<T> type, double dx, int dy, double dz) {
        T e = type.create(this.level, EntitySpawnReason.EVENT);
        if (e == null) return null;
        e.snapTo((double) this.cx + dx, (double) (this.fy + dy), (double) this.cz + dz, this.rand.nextFloat() * 360.0f, 0.0f);
        if (e instanceof Mob) ((Mob) e).setPersistenceRequired();
        this.level.addFreshEntity(e);
        return e;
    }

    private void populate() {
        set(0, -3, 0, b(Blocks.LODESTONE));       // метка: город построен
        EntityType<BurgerLordEntity> boss = ModEntities.BURGER_LORD.get();
        make(boss, 0.5, 71, 3.5);
        EntityType<ArtemCloneEntity> cl = ModEntities.ARTEM_CLONE.get();
        make(cl, -5.5, 0, 6.5);
        make(cl, 5.5, 0, 28.5);
        make(cl, -6.5, 0, 36.5);
        for (int i = 0; i < 12; ++i) {
            int bs = BANDS[this.rand.nextInt(BANDS.length)];
            double x = this.rand.nextBoolean() ? bs + 1.5 : bs + 7.5;
            double z = this.rand.nextInt(80) - 40;
            if (this.rand.nextBoolean()) { double t = x; x = z; z = t; }
            make(EntityType.VILLAGER, x + 0.5, 0, z + 0.5);
        }
        for (int i = 0; i < 4; ++i) make(EntityType.VILLAGER, -3 + i * 2.0, 0, 9.5);   // в лобби отеля
    }
}
