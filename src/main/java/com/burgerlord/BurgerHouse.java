package com.burgerlord;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallTorchBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * Дом Повелителя бургеров: 9x9, красно-белый шахматный пол, горчичные стены,
 * двускатная кирпичная крыша, крыльцо, кухня, кровать, трон и сундук с едой.
 * Строится в коде (без NBT-структур), с подсыпкой фундамента на склонах.
 *
 * Координаты внутри дома: dx, dz = 0..8 (стены на 0 и 8), вход — середина северной стены (dx=4, dz=0).
 */
public class BurgerHouse {
    private static final int SIZE = 9;
    private static final int[] RADII = {16, 20, 25};

    /** @return позиция для спавна босса (центр пола) или null, если подходящего места не нашлось. */
    public static BlockPos tryBuild(ServerLevel level, BlockPos near) {
        for (int r : RADII) {
            for (int i = 0; i < 8; i++) {
                double ang = Math.toRadians(i * 45.0 + 22.5);
                int cx = near.getX() + (int) Math.round(Math.cos(ang) * r);
                int cz = near.getZ() + (int) Math.round(Math.sin(ang) * r);
                int floorY = findFloorY(level, cx, cz);
                if (floorY == Integer.MIN_VALUE) continue;
                build(level, cx - 4, floorY, cz - 4);
                return new BlockPos(cx, floorY, cz);
            }
        }
        return null;
    }

    /** Проверяет участок: загружен, ровный, природный грунт, без воды. Возвращает Y пола или MIN_VALUE. */
    private static int findFloorY(ServerLevel level, int cx, int cz) {
        int[][] samples = {{0, 0}, {-5, -5}, {5, -5}, {-5, 5}, {5, 5}, {0, -5}, {0, 5}, {-5, 0}, {5, 0}};
        int min = Integer.MAX_VALUE, max = Integer.MIN_VALUE;
        for (int[] s : samples) {
            int x = cx + s[0], z = cz + s[1];
            if (!level.hasChunk(x >> 4, z >> 4)) return Integer.MIN_VALUE;
            int h = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            BlockState ground = level.getBlockState(new BlockPos(x, h - 1, z));
            boolean natural = ground.is(BlockTags.DIRT) || ground.is(BlockTags.SAND)
                    || ground.is(BlockTags.BASE_STONE_OVERWORLD) || ground.is(Blocks.SNOW_BLOCK);
            if (!natural || !ground.getFluidState().isEmpty()) return Integer.MIN_VALUE;
            min = Math.min(min, h);
            max = Math.max(max, h);
        }
        if (max - min > 3) return Integer.MIN_VALUE;
        return max;
    }

    private static void set(ServerLevel level, int x0, int y0, int z0, int dx, int dy, int dz, BlockState s) {
        level.setBlock(new BlockPos(x0 + dx, y0 + dy, z0 + dz), s, 3);
    }

    private static void build(ServerLevel level, int x0, int y0, int z0) {
        final BlockState AIR = Blocks.AIR.defaultBlockState();
        final BlockState PLANKS = Blocks.SPRUCE_PLANKS.defaultBlockState();
        final BlockState LOG = Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState();
        final BlockState MUSTARD = Blocks.YELLOW_TERRACOTTA.defaultBlockState();
        final BlockState FLOOR_A = Blocks.RED_TERRACOTTA.defaultBlockState();
        final BlockState FLOOR_B = Blocks.WHITE_TERRACOTTA.defaultBlockState();
        final BlockState GLASS = Blocks.GLASS_PANE.defaultBlockState();
        final BlockState COBBLE = Blocks.COBBLESTONE.defaultBlockState();

        // 1. Очистка объёма (деревья, цветы и т.п.) + фундамент
        for (int dx = -1; dx <= SIZE; dx++) {
            for (int dz = -2; dz <= SIZE; dz++) {
                for (int dy = 0; dy <= 10; dy++) set(level, x0, y0, z0, dx, dy, dz, AIR);
                for (int dy = -1; dy >= -8; dy--) {
                    BlockPos p = new BlockPos(x0 + dx, y0 + dy, z0 + dz);
                    if (level.getBlockState(p).isSolid()) break;
                    level.setBlock(p, COBBLE, 3);
                }
            }
        }

        // 2. Пол (шахматный), стены, потолок
        for (int dx = 0; dx < SIZE; dx++) {
            for (int dz = 0; dz < SIZE; dz++) {
                set(level, x0, y0, z0, dx, -1, dz, ((dx + dz) % 2 == 0) ? FLOOR_A : FLOOR_B);
                boolean wall = dx == 0 || dx == SIZE - 1 || dz == 0 || dz == SIZE - 1;
                boolean corner = (dx == 0 || dx == SIZE - 1) && (dz == 0 || dz == SIZE - 1);
                for (int dy = 0; dy <= 3; dy++) {
                    if (!wall) continue;
                    BlockState s = corner ? LOG : (dy <= 1 ? PLANKS : MUSTARD);
                    set(level, x0, y0, z0, dx, dy, dz, s);
                }
                set(level, x0, y0, z0, dx, 4, dz, PLANKS); // потолок
            }
        }

        // 3. Окна (по 2 на каждую боковую и заднюю стену)
        for (int dy = 1; dy <= 2; dy++) {
            for (int z : new int[]{3, 5}) {
                set(level, x0, y0, z0, 0, dy, z, GLASS);
                set(level, x0, y0, z0, SIZE - 1, dy, z, GLASS);
            }
            for (int x : new int[]{3, 5}) set(level, x0, y0, z0, x, dy, SIZE - 1, GLASS);
        }

        // 4. Двускатная крыша (кирпич): уровни k=0..3, ридж плитой
        BlockState stairS = Blocks.BRICK_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.SOUTH);
        BlockState stairN = Blocks.BRICK_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.NORTH);
        for (int k = 0; k <= 3; k++) {
            int y = 4 + k;
            for (int dz = k; dz <= SIZE - 1 - k; dz++) {
                for (int dx = -1; dx <= SIZE; dx++) { // свесы по краям на 1 блок
                    BlockState s;
                    if (dz == k) s = stairS;
                    else if (dz == SIZE - 1 - k) s = stairN;
                    else if (k == 0) s = PLANKS;
                    else s = (dx == 0 || dx == SIZE - 1) ? PLANKS : AIR; // щипцы (фронтоны)
                    if (k == 0 && dz != k && dz != SIZE - 1 - k && (dx == -1 || dx == SIZE)) continue;
                    if (dz != k && dz != SIZE - 1 - k && (dx == -1 || dx == SIZE)) continue;
                    set(level, x0, y0, z0, dx, y, dz, s);
                }
            }
        }
        for (int dx = -1; dx <= SIZE; dx++) {
            set(level, x0, y0, z0, dx, 8, 4, Blocks.BRICK_SLAB.defaultBlockState());
        }

        // 5. Вход: дверь, ступенька, дорожка, факелы
        set(level, x0, y0, z0, 4, 0, 0, Blocks.SPRUCE_DOOR.defaultBlockState()
                .setValue(DoorBlock.FACING, Direction.NORTH).setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER));
        set(level, x0, y0, z0, 4, 1, 0, Blocks.SPRUCE_DOOR.defaultBlockState()
                .setValue(DoorBlock.FACING, Direction.NORTH).setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER));
        set(level, x0, y0, z0, 4, 0, -1, Blocks.SPRUCE_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.SOUTH));
        set(level, x0, y0, z0, 3, 0, -1, Blocks.RED_CARPET.defaultBlockState());
        set(level, x0, y0, z0, 5, 0, -1, Blocks.RED_CARPET.defaultBlockState());
        BlockState torch = Blocks.WALL_TORCH.defaultBlockState().setValue(WallTorchBlock.FACING, Direction.NORTH);
        set(level, x0, y0, z0, 2, 2, -1, torch);
        set(level, x0, y0, z0, 6, 2, -1, torch);

        // 6. Освещение: 4 подвесных фонаря
        BlockState lantern = Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true);
        for (int[] p : new int[][]{{2, 2}, {6, 2}, {2, 6}, {6, 6}}) {
            set(level, x0, y0, z0, p[0], 3, p[1], lantern);
        }

        // 7. Ковровая дорожка к трону
        for (int dz = 1; dz <= 6; dz++) {
            for (int dx = 3; dx <= 5; dx++) set(level, x0, y0, z0, dx, 0, dz, Blocks.RED_CARPET.defaultBlockState());
        }

        // 8. Трон из золота у южной стены
        set(level, x0, y0, z0, 3, 0, 7, Blocks.GOLD_BLOCK.defaultBlockState());
        set(level, x0, y0, z0, 5, 0, 7, Blocks.GOLD_BLOCK.defaultBlockState());
        set(level, x0, y0, z0, 4, 0, 7, Blocks.SPRUCE_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.SOUTH));

        // 9. Кухня у западной стены
        BlockState smoker = Blocks.SMOKER.defaultBlockState()
                .setValue(net.minecraft.world.level.block.AbstractFurnaceBlock.FACING, Direction.EAST);
        set(level, x0, y0, z0, 1, 0, 1, smoker);
        set(level, x0, y0, z0, 1, 0, 2, Blocks.CRAFTING_TABLE.defaultBlockState());
        set(level, x0, y0, z0, 1, 0, 3, Blocks.BARREL.defaultBlockState());
        set(level, x0, y0, z0, 1, 0, 4, Blocks.CAULDRON.defaultBlockState());
        set(level, x0, y0, z0, 1, 0, 5, smoker);

        // 10. Кровать у восточной стены (изголовье к югу)
        set(level, x0, y0, z0, 7, 0, 1, Blocks.RED_BED.defaultBlockState()
                .setValue(BedBlock.FACING, Direction.SOUTH).setValue(BedBlock.PART, BedPart.FOOT));
        set(level, x0, y0, z0, 7, 0, 2, Blocks.RED_BED.defaultBlockState()
                .setValue(BedBlock.FACING, Direction.SOUTH).setValue(BedBlock.PART, BedPart.HEAD));

        // 11. Стол и сундук с припасами
        set(level, x0, y0, z0, 7, 0, 5, Blocks.SPRUCE_FENCE.defaultBlockState());
        set(level, x0, y0, z0, 7, 1, 5, Blocks.SPRUCE_PRESSURE_PLATE.defaultBlockState());
        BlockPos chestPos = new BlockPos(x0 + 7, y0, z0 + 7);
        level.setBlock(chestPos, Blocks.CHEST.defaultBlockState(), 3);
        BlockEntity be = level.getBlockEntity(chestPos);
        if (be instanceof ChestBlockEntity chest) {
            chest.setItem(0, new ItemStack(Items.BREAD, 16));
            chest.setItem(1, new ItemStack(Items.COOKED_BEEF, 12));
            chest.setItem(2, new ItemStack(Items.GOLDEN_CARROT, 6));
            chest.setItem(3, new ItemStack(Items.GOLDEN_APPLE, 1));
        }
    }
}
