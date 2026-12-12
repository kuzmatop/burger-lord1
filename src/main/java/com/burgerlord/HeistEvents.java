package com.burgerlord;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Ограбление банка (кооп!): встаньте на сейф-терминал в хранилище. Чем больше игроков на площадке,
 * тем быстрее взлом. Полиция приезжает волнами. Награда — монеты и добыча каждому участнику.
 */
@Mod.EventBusSubscriber(modid = "burgerlord", bus = Mod.EventBusSubscriber.Bus.BOTH)
public class HeistEvents {
    private static final int NEED = 60;
    private static final long COOLDOWN = 36000L;
    private static final Map<Long, Integer> PROGRESS = new HashMap<>();
    private static final Map<Long, Long> DONE_AT = new HashMap<>();

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent.Post event) {
        Player player = event.player();
        if (!(player instanceof ServerPlayer)) return;
        ServerPlayer sp = (ServerPlayer) player;
        if (sp.tickCount % 20 != 9) return;
        ServerLevel level = sp.level();
        if (!(level instanceof ServerLevel)) return;
        if (level.dimension() != Level.OVERWORLD) return;
        BlockPos city = CityLocator.nearest(level, sp.blockPosition(), 1);
        if (city == null) return;
        int vx = city.getX() + BurgerCity.VAULT_DX;
        int vz = city.getZ() + BurgerCity.VAULT_DZ;
        double ddx = vx + 0.5 - sp.getX();
        double ddz = vz + 0.5 - sp.getZ();
        if (ddx * ddx + ddz * ddz > 9.0) return;           // игрок должен стоять в радиусе 3 блоков
        // ищем терминал в колонне
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos(vx, 0, vz);
        BlockPos terminal = null;
        for (int y = sp.getBlockY() + 3; y >= sp.getBlockY() - 4; --y) {
            p.setY(y);
            if (level.getBlockState(p).is(Blocks.RESPAWN_ANCHOR)) { terminal = p.immutable(); break; }
        }
        if (terminal == null) return;
        long key = terminal.asLong();
        long now = level.getGameTime();
        Long done = DONE_AT.get(key);
        if (done != null && now - done < COOLDOWN) {
            sp.displayClientMessage(Component.literal("Сейф уже вскрыт. Возвращайтесь через "
                    + ((COOLDOWN - (now - done)) / 1200L + 1L) + " мин."), true);
            return;
        }
        List<Player> crew = level.getEntitiesOfClass(Player.class, new net.minecraft.world.phys.AABB(terminal).inflate(3.5, 3.0, 3.5), e -> e.isAlive() && !e.isSpectator());
        int n = crew.size();
        if (n == 0) return;
        int prog = PROGRESS.getOrDefault(key, 0);
        if (prog == 0) {
            for (Player c : crew) {
                WantedSystem.crime(c, 3, now);
                c.displayClientMessage(Component.literal("Взлом сейфа начат! Полиция уже в пути. Розыск: " + WantedSystem.starsText(WantedSystem.get(c))), false);
            }
        }
        prog += n;
        PROGRESS.put(key, prog);
        int pct = Math.min(100, prog * 100 / NEED);
        for (Player c : crew) c.displayClientMessage(Component.literal("Взлом сейфа: " + pct + "%  (бойцов: " + n + ")"), true);
        level.playSound(null, terminal, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.BLOCKS, 0.6f, 0.5f + pct / 120.0f);
        // волны полиции
        int wave = (prog - n) * 4 / NEED;
        int waveNow = prog * 4 / NEED;
        if (waveNow > wave && waveNow < 4) {
            for (Player c : crew) {
                BurgerMinionEntity.spawnAround(level, c.getX(), c.getY(), c.getZ(), 3 + n, c, 6 + n * 4);
                c.displayClientMessage(Component.literal("Волна полиции " + waveNow + "/3!"), false);
            }
        }
        if (prog >= NEED) {
            PROGRESS.remove(key);
            DONE_AT.put(key, now);
            for (Player c : crew) {
                Coins.give(c, 40 + level.getRandom().nextInt(25));
                c.getInventory().placeItemBackInInventory(new ItemStack(Items.DIAMOND, 2 + level.getRandom().nextInt(2)));
                c.getInventory().placeItemBackInInventory(new ItemStack(Items.GOLD_INGOT, 8));
                c.getInventory().placeItemBackInInventory(new ItemStack(Items.ENDER_PEARL, 2));
                c.displayClientMessage(Component.literal("СЕЙФ ВСКРЫТ! Добыча поделена на всех. Уходите, пока полиция не окружила!"), false);
            }
            level.playSound(null, terminal, SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 1.0f, 1.0f);
        }
    }
}
