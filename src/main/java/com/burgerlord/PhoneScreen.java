package com.burgerlord;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

/** Экран смартфона: корпус, обои, статус-бар, подписи приложений. */
public class PhoneScreen extends AbstractContainerScreen<PhoneMenu> {
    private static final Identifier BG = Identifier.fromNamespaceAndPath((String) "burgerlord", (String) "textures/gui/phone.png");
    private static final String[] TITLES = {"Рабочий стол", "Еда", "Такси", "Карта", "БургерБанк", "Рация", "Розыск"};

    public PhoneScreen(PhoneMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        this.imageWidth = 176;
        this.imageHeight = 230;
    }

    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        g.blit(RenderPipelines.GUI_TEXTURED, BG, this.leftPos, this.topPos, 0.0f, 0.0f, 176, 230, 256, 256);
        // статус-бар
        long t = this.minecraft != null && this.minecraft.level != null ? this.minecraft.level.getGameTime() : 0L;
        int hour = (int) ((t / 1000L + 6L) % 24L);
        int min = (int) ((t % 1000L) * 60L / 1000L);
        String clock = String.format("%02d:%02d", hour, min);
        g.drawString(this.font, clock, this.leftPos + 18, this.topPos + 15, 0xFFFFFFFF, false);
        for (int i = 0; i < 4; i++) {
            g.fill(this.leftPos + 118 + i * 3, this.topPos + 22 - (i + 1) * 2, this.leftPos + 120 + i * 3, this.topPos + 22, 0xFFFFFFFF);
        }
        g.fill(this.leftPos + 135, this.topPos + 15, this.leftPos + 155, this.topPos + 22, 0xFFFFFFFF);
        g.fill(this.leftPos + 136, this.topPos + 16, this.leftPos + 154, this.topPos + 21, 0xFF3DDC84);
        // заголовок страницы
        int page = Math.max(0, Math.min(TITLES.length - 1, this.menu.getPage()));
        g.drawCenteredString(this.font, TITLES[page], this.leftPos + 88, this.topPos + 30, 0xFFFFFFFF);
        // подписи под иконками
        for (Slot s : this.menu.slots) {
            if (!s.hasItem()) continue;
            String name = s.getItem().getHoverName().getString();
            if (this.font.width(name) > 36) name = name.substring(0, Math.min(name.length(), 6)) + ".";
            g.drawCenteredString(this.font, name, this.leftPos + s.x + 8, this.topPos + s.y + 18, 0xFFFFFFFF);
        }
        // доп. строки
        if (page == 1) {
            g.drawCenteredString(this.font, "Итого: " + this.menu.getTotal() + " мон.   Кошелёк: " + this.menu.getWallet(), this.leftPos + 88, this.topPos + 150, 0xFFFFE066);
        } else if (page == 4) {
            g.drawCenteredString(this.font, "В кармане: " + this.menu.getWallet() + " мон.", this.leftPos + 88, this.topPos + 120, 0xFFFFE066);
        } else if (page == 6) {
            g.drawCenteredString(this.font, WantedSystem.starsText(this.menu.getStars()), this.leftPos + 88, this.topPos + 120, 0xFFFF5555);
        }
    }

    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        // заголовки рисуем сами
    }
}
