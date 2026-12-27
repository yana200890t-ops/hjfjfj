package ru.bankmod;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class BankScreen extends Screen {
    private Net.State state;

    private BankScreen(Net.State state) {
        super(Component.literal("Изумрудный банк"));
        this.state = state;
    }

    public static void accept(Net.State state) {
        Minecraft mc = Minecraft.getInstance();
        if (state.open()) mc.setScreen(new BankScreen(state));
        else if (mc.screen instanceof BankScreen screen) screen.state = state;
    }

    private void button(int x, int y, int w, String text, int action, int amount) {
        addRenderableWidget(Button.builder(Component.literal(text),
                        b -> Net.toServer(action, amount, state.bank()))
                .bounds(x, y, w, 20).build());
    }

    @Override
    protected void init() {
        int x = width / 2 - 150, y = height / 2 - 110;
        button(x, y + 70, 148, "Погасить 16", Bank.REPAY, 16);
        button(x + 152, y + 70, 148, "Погасить всё", Bank.REPAY, 2304);
        if (state.bank().isEmpty()) return; // банковская карта
        if (state.owner()) {
            button(x, y + 102, 148, "В кассу 16", Bank.INVEST, 16);
            button(x + 152, y + 102, 148, "В кассу всё", Bank.INVEST, 2304);
            button(x, y + 126, 148, "Из кассы 16", Bank.COLLECT, 16);
            button(x + 152, y + 126, 148, "Из кассы всё", Bank.COLLECT, 2304);
        } else {
            int[] loans = {16, 64, 128, 256};
            for (int i = 0; i < 4; i++) button(x + i * 76, y + 102, 72, "Взять " + loans[i], Bank.LOAN, loans[i]);
        }
        button(x, y + 158, 148, "Внести 16", Bank.DEPOSIT, 16);
        button(x + 152, y + 158, 148, "Внести всё", Bank.DEPOSIT, 2304);
        button(x, y + 182, 148, "Снять 16", Bank.WITHDRAW, 16);
        button(x + 152, y + 182, 148, "Снять всё", Bank.WITHDRAW, 2304);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        renderBackground(g);
        int y = height / 2 - 110;
        String head = state.bank().isEmpty() ? "Банковская карта" : "Банк игрока " + state.ownerName();
        g.drawCenteredString(font, head, width / 2, y, 0xFFD040);
        String debt = state.debt() == 0 ? "Долгов нет"
                : "Долг: " + state.debt() + (state.left() > 0
                ? "  (осталось " + (state.left() / 60 + 1) + " мин)" : "  ПРОСРОЧЕН");
        g.drawCenteredString(font, debt, width / 2, y + 18, state.debt() > 0 ? 0xFF6060 : 0x60FF60);
        if (!state.bank().isEmpty()) {
            g.drawCenteredString(font, "Касса: " + state.treasury() + "   Ваш вклад: " + state.savings(),
                    width / 2, y + 34, 0xFFFFFF);
            g.drawCenteredString(font, "Ваш кредитный лимит: " + state.limit(), width / 2, y + 48, 0xC0C0C0);
        }
        super.render(g, mouseX, mouseY, partial);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
