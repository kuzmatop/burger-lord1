package com.burgerlord;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemLore;

/**
 * Бургерфон 2.0: настоящий смартфон. Иконки приложений — предметы со своими текстурами,
 * рамку и обои рисует PhoneScreen. Сетка 4x5 ячеек.
 */
public class PhoneMenu extends AbstractContainerMenu {
    public static final int COLS = 4, ROWS = 5, CELLS = COLS * ROWS;
    public static final int GX = 22, GY = 44, DX = 34, DY = 34;

    public enum Screen { HOME, FOOD, TAXI, MAP, BANK, RADIO, WANTED }

    private record Dish(String name, Supplier<Item> item, String desc, int price) {}

    private static final List<Dish> DISHES = List.of(
        new Dish("Нагетсы", () -> ModItems.NUGGETS.get(), "Хрустящие, 6 штук", 2),
        new Dish("Фри", () -> ModItems.FRIES.get(), "Большая порция", 2),
        new Dish("Кола", () -> ModItems.COLA.get(), "Со льдом", 1),
        new Dish("Мороженое", () -> ModItems.ICE_CREAM.get(), "Ванильное", 2),
        new Dish("Чизбургер", () -> ModItems.CHEESEBURGER.get(), "С двойным сыром", 3),
        new Dish("Хэппи-сет", () -> ModItems.HAPPY_SET.get(), "С игрушкой!", 6),
        new Dish("Пирог", () -> ModItems.CREAM_PIE.get(), "Кремовый", 3),
        new Dish("Ведро", () -> ModItems.FAMILY_BUCKET.get(), "Семейное: лечит всех рядом", 12));

    private final SimpleContainer box = new SimpleContainer(CELLS);
    private final DataSlot page = DataSlot.standalone();
    private final DataSlot wallet = DataSlot.standalone();
    private final DataSlot stars = DataSlot.standalone();
    private final DataSlot total = DataSlot.standalone();
    private final int[] cart = new int[8];
    private ServerPlayer owner = null;

    /** Клиентский конструктор. */
    public PhoneMenu(int id, Inventory inv) {
        super(ModMenus.PHONE.get(), id);
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                this.addSlot(new Slot(this.box, r * COLS + c, GX + c * DX, GY + r * DY));
            }
        }
        this.addDataSlot(this.page);
        this.addDataSlot(this.wallet);
        this.addDataSlot(this.stars);
        this.addDataSlot(this.total);
    }

    /** Серверный конструктор. */
    public PhoneMenu(int id, Inventory inv, ServerPlayer owner) {
        this(id, inv);
        this.owner = owner;
        this.setScreen(Screen.HOME);
    }

    public static void open(ServerPlayer player, Screen screen, int[] ignored) {
        player.openMenu(new SimpleMenuProvider((id, inv, p) -> new PhoneMenu(id, inv, (ServerPlayer) p), Component.literal("Бургерфон")));
    }

    public int getPage() { return this.page.get(); }
    public int getWallet() { return this.wallet.get(); }
    public int getStars() { return this.stars.get(); }
    public int getTotal() { return this.total.get(); }

    public boolean stillValid(Player player) { return true; }
    public ItemStack quickMoveStack(Player player, int index) { return ItemStack.EMPTY; }

    private void setScreen(Screen s) {
        this.page.set(s.ordinal());
        this.render();
    }

    private static ItemStack icon(Item item, String name, ChatFormatting color, String... lore) {
        ItemStack s = new ItemStack(item);
        s.set(DataComponents.CUSTOM_NAME, Component.literal(name).setStyle(Style.EMPTY.withItalic(Boolean.valueOf(false)).withColor(color)));
        if (lore.length > 0) {
            ArrayList<MutableComponent> l = new ArrayList<>();
            for (String t : lore) {
                l.add(Component.literal(t).setStyle(Style.EMPTY.withItalic(Boolean.valueOf(false)).withColor(ChatFormatting.GRAY)));
            }
            s.set(DataComponents.LORE, new ItemLore((List) l));
        }
        return s;
    }

    private void put(int cell, ItemStack s) { this.box.setItem(cell, s); }

    private void render() {
        for (int i = 0; i < CELLS; i++) this.box.setItem(i, ItemStack.EMPTY);
        if (this.owner == null) return;
        this.wallet.set(Coins.count(this.owner));
        this.stars.set(WantedSystem.get(this.owner));
        Screen scr = Screen.values()[this.page.get()];
        switch (scr) {
            case HOME -> {
                put(0, icon(ModItems.APP_FOOD.get(), "Еда", ChatFormatting.GOLD, "Курочка-Экспресс и Вкусно-Бургерная", "Доставка курьером на самокате"));
                put(1, icon(ModItems.APP_TAXI.get(), "Такси", ChatFormatting.YELLOW, "Такси «Поехали»", "В город или в королевство Артемки"));
                put(2, icon(ModItems.APP_MAP.get(), "Карта", ChatFormatting.GREEN, "Где ближайший город и королевство"));
                put(3, icon(ModItems.APP_BANK.get(), "Банк", ChatFormatting.BLUE, "БургерБанк: монеты и золото"));
                put(4, icon(ModItems.APP_RADIO.get(), "Рация", ChatFormatting.LIGHT_PURPLE, "Командные функции для друзей"));
                put(5, icon(ModItems.APP_FLASH.get(), "Свет", ChatFormatting.YELLOW, "Ночное зрение на 5 минут"));
                put(6, icon(ModItems.APP_WANTED.get(), "Розыск", ChatFormatting.RED, "Твои звёзды и полиция"));
                put(16, icon(ModItems.APP_CALL.get(), "Звонок", ChatFormatting.GREEN, "Позвонить Артемке (вдруг возьмёт)"));
                put(19, icon(ModItems.APP_HOME.get(), "Выход", ChatFormatting.GRAY));
            }
            case FOOD -> {
                for (int i = 0; i < DISHES.size(); i++) {
                    Dish d = DISHES.get(i);
                    ItemStack s = icon(d.item().get(), d.name(), ChatFormatting.WHITE, d.desc(), "Цена: " + d.price() + " мон.", "В корзине: " + this.cart[i], "ЛКМ: добавить, ПКМ: убрать");
                    s.setCount(Math.max(1, this.cart[i]));
                    put(i, s);
                }
                int sum = 0;
                for (int i = 0; i < DISHES.size(); i++) sum += this.cart[i] * DISHES.get(i).price();
                this.total.set(sum);
                put(18, icon(ModItems.APP_BUY.get(), "Заказать", ChatFormatting.GREEN, "Итого: " + sum + " мон.", "Курьер приедет на электросамокате"));
                put(16, icon(ModItems.APP_BACK.get(), "Назад", ChatFormatting.GRAY));
            }
            case TAXI -> {
                put(0, icon(ModItems.APP_TAXI.get(), "В город", ChatFormatting.YELLOW, "Довезёт до ближайшего", "Бургер-Сити"));
                put(1, icon(Items.GOLDEN_HELMET, "В королевство", ChatFormatting.GOLD, "Королевство Артемки", "Осторожно: там босс"));
                put(16, icon(ModItems.APP_BACK.get(), "Назад", ChatFormatting.GRAY));
            }
            case MAP -> {
                BlockPos here = this.owner.blockPosition();
                ServerLevel lvl = this.owner.level();
                BlockPos city = CityLocator.nearest(lvl, here, 3);
                BlockPos king = KingdomLocator.nearest(lvl, here, 3);
                put(0, icon(Items.COMPASS, "Город", ChatFormatting.GREEN, describe(city, here)));
                put(1, icon(Items.GOLDEN_HELMET, "Королевство", ChatFormatting.GOLD, describe(king, here)));
                put(2, icon(ModItems.APP_MAP.get(), "Вы здесь", ChatFormatting.AQUA, "X: " + here.getX() + "  Y: " + here.getY() + "  Z: " + here.getZ()));
                put(16, icon(ModItems.APP_BACK.get(), "Назад", ChatFormatting.GRAY));
            }
            case BANK -> {
                ItemStack coin = icon(ModItems.COIN.get(), "Кошелёк", ChatFormatting.GOLD, "В кармане: " + this.wallet.get() + " мон.");
                put(0, coin);
                put(1, icon(ModItems.APP_SWAP.get(), "Золото > монеты", ChatFormatting.YELLOW, "1 слиток = 10 монет"));
                put(2, icon(ModItems.APP_SWAP.get(), "Монеты > золото", ChatFormatting.YELLOW, "10 монет = 1 слиток"));
                put(16, icon(ModItems.APP_BACK.get(), "Назад", ChatFormatting.GRAY));
            }
            case RADIO -> {
                put(0, icon(ModItems.APP_SOS.get(), "Зов", ChatFormatting.RED, "Всем игрокам придут твои координаты", "Ты засветишься на 15 секунд"));
                put(1, icon(ModItems.APP_RADIO.get(), "Тимбафф", ChatFormatting.LIGHT_PURPLE, "3 мон.: скорость и регенерация", "всем друзьям в 24 блоках", "(нужен хотя бы 1 друг рядом)"));
                put(16, icon(ModItems.APP_BACK.get(), "Назад", ChatFormatting.GRAY));
            }
            case WANTED -> {
                int st = this.stars.get();
                put(0, icon(ModItems.APP_WANTED.get(), "Розыск", ChatFormatting.RED, WantedSystem.starsText(st), st == 0 ? "Вы чисты. Пока." : "Полиция в курсе..."));
                put(1, icon(ModItems.APP_BUY.get(), "Откупиться", ChatFormatting.GREEN, "Стоит " + (st * 5) + " мон.", "Снимает все звёзды"));
                put(16, icon(ModItems.APP_BACK.get(), "Назад", ChatFormatting.GRAY));
            }
        }
        this.broadcastChanges();
    }

    private static String describe(BlockPos target, BlockPos from) {
        if (target == null) return "Не найдено поблизости";
        double dx = target.getX() - from.getX();
        double dz = target.getZ() - from.getZ();
        int dist = (int) Math.sqrt(dx * dx + dz * dz);
        String dir = Math.abs(dx) > Math.abs(dz) ? (dx > 0 ? "восток" : "запад") : (dz > 0 ? "юг" : "север");
        return "X: " + target.getX() + "  Z: " + target.getZ() + " (" + dist + " м, " + dir + ")";
    }

    public void clicked(int slotId, int button, ClickType clickType, Player player) {
        if (this.owner != null && slotId >= 0 && slotId < CELLS) {
            this.handle(slotId, button);
        }
        // предметы вынимать нельзя
    }

    private void msg(String t) { this.owner.displayClientMessage(Component.literal(t), true); }

    private void handle(int cell, int button) {
        ServerLevel level = this.owner.level();
        Screen scr = Screen.values()[this.page.get()];
        if (scr != Screen.HOME && cell == 16) { this.setScreen(Screen.HOME); return; }
        switch (scr) {
            case HOME -> {
                switch (cell) {
                    case 0 -> this.setScreen(Screen.FOOD);
                    case 1 -> this.setScreen(Screen.TAXI);
                    case 2 -> this.setScreen(Screen.MAP);
                    case 3 -> this.setScreen(Screen.BANK);
                    case 4 -> this.setScreen(Screen.RADIO);
                    case 6 -> this.setScreen(Screen.WANTED);
                    case 5 -> {
                        this.owner.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 6000, 0, false, false));
                        msg("Фонарик включён на 5 минут");
                    }
                    case 16 -> later(() -> { this.owner.closeContainer(); BurgerPhoneItem.callBoss(this.owner, level); });
                    case 19 -> later(() -> this.owner.closeContainer());
                    default -> { }
                }
            }
            case FOOD -> {
                if (cell < DISHES.size()) {
                    this.cart[cell] = Math.max(0, Math.min(8, this.cart[cell] + (button == 1 ? -1 : 1)));
                    this.render();
                } else if (cell == 18) {
                    List<ItemStack> order = new ArrayList<>();
                    int sum = 0;
                    for (int i = 0; i < DISHES.size(); i++) {
                        if (this.cart[i] <= 0) continue;
                        order.add(new ItemStack(DISHES.get(i).item().get(), this.cart[i]));
                        sum += this.cart[i] * DISHES.get(i).price();
                    }
                    if (order.isEmpty()) { msg("Корзина пуста! Выберите блюда."); return; }
                    if (!Coins.take(this.owner, sum)) { msg("Не хватает монет! Нужно: " + sum); return; }
                    final List<ItemStack> fin = order;
                    for (int i = 0; i < this.cart.length; i++) this.cart[i] = 0;
                    later(() -> { this.owner.closeContainer(); CourierEntity.dispatch(level, this.owner, fin); });
                }
            }
            case TAXI -> {
                if (cell == 0) later(() -> { this.owner.closeContainer(); TaxiEntity.dispatch(level, this.owner, 1); });
                if (cell == 1) later(() -> { this.owner.closeContainer(); TaxiEntity.dispatch(level, this.owner, 0); });
            }
            case MAP -> this.render();
            case BANK -> {
                if (cell == 1) {
                    if (takeItem(Items.GOLD_INGOT, 1)) { Coins.give(this.owner, 10); msg("Обменяно: +10 монет"); }
                    else msg("Нужен золотой слиток");
                } else if (cell == 2) {
                    if (Coins.take(this.owner, 10)) { this.owner.getInventory().placeItemBackInInventory(new ItemStack(Items.GOLD_INGOT)); msg("Обменяно: +1 слиток"); }
                    else msg("Нужно 10 монет");
                }
                this.render();
            }
            case RADIO -> {
                if (cell == 0) {
                    this.owner.addEffect(new MobEffectInstance(MobEffects.GLOWING, 300, 0, false, false));
                    Component m = Component.literal("РАЦИЯ: " + this.owner.getName().getString() + " зовёт на помощь! X: " + this.owner.getBlockX() + " Y: " + this.owner.getBlockY() + " Z: " + this.owner.getBlockZ());
                    for (ServerPlayer p : level.players()) p.displayClientMessage(m, false);
                } else if (cell == 1) {
                    List<Player> mates = level.getEntitiesOfClass(Player.class, this.owner.getBoundingBox().inflate(24.0), e -> e != this.owner && e.isAlive());
                    if (mates.isEmpty()) { msg("Рядом нет друзей"); return; }
                    if (!Coins.take(this.owner, 3)) { msg("Нужно 3 монеты"); return; }
                    List<Player> all = new ArrayList<>(mates);
                    all.add(this.owner);
                    for (Player p : all) {
                        p.addEffect(new MobEffectInstance(MobEffects.SPEED, 600, 1));
                        p.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 300, 1));
                        p.displayClientMessage(Component.literal("Тимбафф! Бургерная семья в деле!"), true);
                    }
                }
                this.render();
            }
            case WANTED -> {
                if (cell == 1) {
                    int st = WantedSystem.get(this.owner);
                    if (st == 0) msg("Вы и так чисты");
                    else if (Coins.take(this.owner, st * 5)) { WantedSystem.clear(this.owner); msg("Дело закрыто. Полиция вас не знает."); }
                    else msg("Не хватает монет: нужно " + (st * 5));
                }
                this.render();
            }
        }
    }

    private boolean takeItem(Item item, int n) {
        for (int i = 0; i < this.owner.getInventory().getContainerSize(); i++) {
            ItemStack s = this.owner.getInventory().getItem(i);
            if (s.is(item) && s.getCount() >= n) { s.shrink(n); return true; }
        }
        return false;
    }

    private void later(Runnable r) {
        this.owner.level().getServer().execute(r);
    }
}
