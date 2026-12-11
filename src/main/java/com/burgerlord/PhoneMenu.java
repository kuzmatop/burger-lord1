package com.burgerlord;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemLore;

/**
 * Экран Бургерфона — обычное серверное "сундучное" меню (клиенту не нужен свой код).
 * Приложения: «Курочка-Экспресс», «Вкусно-Бургерная», такси «Поехали», звонок Артемке.
 * Названия приложений — в константах ниже, их можно менять.
 */
public class PhoneMenu extends ChestMenu {
    public static final String APP_CHICKEN = "Курочка-Экспресс";
    public static final String APP_BURGERS = "Вкусно-Бургерная";
    public static final String APP_TAXI = "Такси «Поехали»";

    public enum Screen { HOME, CHICKEN, BURGERS, TAXI }

    private record Dish(String name, Supplier<Item> item, String desc) {}

    private static final List<Dish> CHICKEN_MENU = List.of(
            new Dish("Нагетсы", ModItems.NUGGETS::get, "Хрустящие, 6 штук"),
            new Dish("Картошка фри", ModItems.FRIES::get, "Большая порция"),
            new Dish("Кола", ModItems.COLA::get, "Со льдом"),
            new Dish("Мороженое", ModItems.ICE_CREAM::get, "Ванильное"));
    private static final List<Dish> BURGER_MENU = List.of(
            new Dish("Чизбургер", ModItems.CHEESEBURGER::get, "С двойным сыром"),
            new Dish("Картошка фри", ModItems.FRIES::get, "Большая порция"),
            new Dish("Кола", ModItems.COLA::get, "Со льдом"),
            new Dish("Мороженое", ModItems.ICE_CREAM::get, "Ванильное"),
            new Dish("Хэппи-сет", ModItems.HAPPY_SET::get, "С игрушкой!"));
    private static final int[] DISH_SLOTS = {10, 11, 12, 14, 15, 16};

    private final ServerPlayer owner;
    private final Screen screen;
    private final int[] cart;
    private final SimpleContainer box;

    private PhoneMenu(int id, Inventory inv, SimpleContainer box, ServerPlayer owner, Screen screen, int[] cart) {
        super(MenuType.GENERIC_9x3, id, inv, box, 3);
        this.box = box;
        this.owner = owner;
        this.screen = screen;
        this.cart = cart;
        render();
    }

    // ------------------------------------------------------------ открытие

    public static void open(ServerPlayer player, Screen screen, int[] cart) {
        String title = switch (screen) {
            case HOME -> "☎ Бургерфон";
            case CHICKEN -> APP_CHICKEN;
            case BURGERS -> APP_BURGERS;
            case TAXI -> APP_TAXI;
        };
        int[] c = cart == null ? new int[6] : cart;
        player.openMenu(new SimpleMenuProvider(
                (id, inv, p) -> new PhoneMenu(id, inv, new SimpleContainer(27), (ServerPlayer) p, screen, c),
                Component.literal(title)));
    }

    // ------------------------------------------------------------ отрисовка

    private static ItemStack icon(Item item, String name, ChatFormatting color, String... lore) {
        ItemStack s = new ItemStack(item);
        s.set(DataComponents.CUSTOM_NAME, Component.literal(name).setStyle(Style.EMPTY.withItalic(false).withColor(color)));
        if (lore.length > 0) {
            List<Component> l = new ArrayList<>();
            for (String t : lore) l.add(Component.literal(t).setStyle(Style.EMPTY.withItalic(false).withColor(ChatFormatting.GRAY)));
            s.set(DataComponents.LORE, new ItemLore(l));
        }
        return s;
    }

    private void render() {
        ItemStack bg = icon(Items.GRAY_STAINED_GLASS_PANE, " ", ChatFormatting.GRAY);
        for (int i = 0; i < 27; i++) box.setItem(i, bg.copy());
        switch (screen) {
            case HOME -> {
                box.setItem(10, icon(Items.COOKED_CHICKEN, APP_CHICKEN, ChatFormatting.GOLD, "Нагетсы, фри, кола", "Доставка курьером на самокате"));
                box.setItem(12, icon(ModItems.CHEESEBURGER.get(), APP_BURGERS, ChatFormatting.RED, "Бургеры, фри, мороженое", "Доставка курьером на самокате"));
                box.setItem(14, icon(Items.YELLOW_CONCRETE, APP_TAXI, ChatFormatting.YELLOW, "Довезёт до ближайшего", "королевства Артемки"));
                box.setItem(16, icon(Items.BELL, "Позвонить Артемке", ChatFormatting.GREEN, "Вдруг возьмёт трубку..."));
                box.setItem(22, icon(Items.BARRIER, "Закрыть", ChatFormatting.DARK_GRAY));
            }
            case CHICKEN, BURGERS -> {
                List<Dish> menu = screen == Screen.CHICKEN ? CHICKEN_MENU : BURGER_MENU;
                for (int i = 0; i < menu.size() && i < DISH_SLOTS.length; i++) {
                    Dish d = menu.get(i);
                    ItemStack s = icon(d.item().get(), d.name(), ChatFormatting.WHITE, d.desc(),
                            "В корзине: " + cart[i], "ЛКМ: добавить, ПКМ: убрать");
                    s.setCount(Math.max(1, cart[i]));
                    box.setItem(DISH_SLOTS[i], s);
                }
                box.setItem(22, icon(Items.EMERALD_BLOCK, "ЗАКАЗАТЬ", ChatFormatting.GREEN, "Курьер приедет на электросамокате"));
                box.setItem(18, icon(Items.ARROW, "Назад", ChatFormatting.GRAY));
            }
            case TAXI -> {
                box.setItem(13, icon(Items.YELLOW_CONCRETE, "Вызвать такси", ChatFormatting.YELLOW,
                        "Машина подъедет, сядете (ПКМ) —", "и вас отвезут в королевство Артемки"));
                box.setItem(18, icon(Items.ARROW, "Назад", ChatFormatting.GRAY));
            }
        }
    }

    // ------------------------------------------------------------ клики

    @Override
    public void clicked(int slotId, int button, ClickType clickType, Player player) {
        if (slotId >= 0 && slotId < 27) {
            handle(slotId, button);
            return;
        }
        if (clickType == ClickType.QUICK_MOVE || clickType == ClickType.PICKUP_ALL) return; // нельзя таскать вещи в телефон
        super.clicked(slotId, button, clickType, player);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    private void handle(int slot, int button) {
        ServerLevel level = (ServerLevel) owner.level();
        switch (screen) {
            case HOME -> {
                if (slot == 10) later(() -> open(owner, Screen.CHICKEN, new int[6]));
                else if (slot == 12) later(() -> open(owner, Screen.BURGERS, new int[6]));
                else if (slot == 14) later(() -> open(owner, Screen.TAXI, null));
                else if (slot == 16) later(() -> {
                    owner.closeContainer();
                    BurgerPhoneItem.callBoss(owner, level);
                });
                else if (slot == 22) later(owner::closeContainer);
            }
            case CHICKEN, BURGERS -> {
                List<Dish> menu = screen == Screen.CHICKEN ? CHICKEN_MENU : BURGER_MENU;
                for (int i = 0; i < menu.size() && i < DISH_SLOTS.length; i++) {
                    if (slot == DISH_SLOTS[i]) {
                        cart[i] = Math.max(0, Math.min(8, cart[i] + (button == 1 ? -1 : 1)));
                        later(() -> open(owner, screen, cart));
                        return;
                    }
                }
                if (slot == 18) later(() -> open(owner, Screen.HOME, null));
                else if (slot == 22) {
                    List<ItemStack> order = new ArrayList<>();
                    for (int i = 0; i < menu.size() && i < cart.length; i++) {
                        if (cart[i] > 0) order.add(new ItemStack(menu.get(i).item().get(), cart[i]));
                    }
                    later(() -> {
                        owner.closeContainer();
                        if (order.isEmpty()) {
                            owner.displayClientMessage(Component.literal("Корзина пуста! Выберите блюда."), true);
                        } else {
                            CourierEntity.dispatch(level, owner, order);
                        }
                    });
                }
            }
            case TAXI -> {
                if (slot == 13) later(() -> {
                    owner.closeContainer();
                    TaxiEntity.dispatch(level, owner);
                });
                else if (slot == 18) later(() -> open(owner, Screen.HOME, null));
            }
        }
    }

    private void later(Runnable r) {
        owner.level().getServer().execute(r);
    }
}
