package ru.bankmod;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class CallScreen extends Screen {
    private final String text;

    private CallScreen(String text) {
        super(Component.literal("Входящий звонок: Коллектор"));
        this.text = text;
    }

    public static void open(String text) {
        Minecraft.getInstance().setScreen(new CallScreen(text));
    }

    @Override
    protected void init() {
        int y = height / 2 + 30;
        addRenderableWidget(Button.builder(Component.literal("Ответить"), b -> {
            Net.toServer(Bank.ANSWER, 0, "");
            onClose();
        }).bounds(width / 2 - 105, y, 100, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Бросить трубку"), b -> onClose())
                .bounds(width / 2 + 5, y, 100, 20).build());
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        renderBackground(g);
        int y = height / 2 - 50;
        g.drawCenteredString(font, title, width / 2, y, 0xFF5050);
        y += 20;
        for (var line : font.split(Component.literal(text), 260)) {
            g.drawCenteredString(font, line, width / 2, y, 0xFFFFFF);
            y += 11;
        }
        super.render(g, mouseX, mouseY, partial);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
