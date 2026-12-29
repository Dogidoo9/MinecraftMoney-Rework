package com.artof.minecraftmoney.client.screen;

import com.artof.minecraftmoney.atm.ATMClientData;
import com.artof.minecraftmoney.atm.ATMMenu;
import com.artof.minecraftmoney.network.ATMActionPacket;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

public class ATMScreen extends AbstractContainerScreen<ATMMenu> {
    private EditBox amountField;

    public ATMScreen(ATMMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 220, 190);
    }

    @Override
    protected void init() {
        super.init();
        int x = (width - imageWidth) / 2;
        int y = (height - imageHeight) / 2;
        amountField = new EditBox(font, x + 60, y + 78, 100, 18, Component.literal("Amount"));
        amountField.setMaxLength(18);
        amountField.setValue("100");
        amountField.setFilter(value -> value.isEmpty() || value.matches("\\d+"));
        addRenderableWidget(amountField);

        addRenderableWidget(Button.builder(Component.literal("Deposit"), b -> send(true, amount()))
            .bounds(x + 10, y + 103, 50, 20).build());
        addRenderableWidget(Button.builder(Component.literal("All"), b -> send(true, ATMClientData.wallet()))
            .bounds(x + 62, y + 103, 30, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Withdraw"), b -> send(false, amount()))
            .bounds(x + 98, y + 103, 50, 20).build());
        addRenderableWidget(Button.builder(Component.literal("All"), b -> send(false, withdrawable()))
            .bounds(x + 150, y + 103, 30, 20).build());
    }

    private long amount() {
        try { return Long.parseLong(amountField.getValue()); }
        catch (NumberFormatException ignored) { return 0L; }
    }

    private long withdrawable() {
        double balance = ATMClientData.balance();
        return balance >= Long.MAX_VALUE ? Long.MAX_VALUE : (long)Math.floor(Math.max(0.0, balance));
    }

    private void send(boolean deposit, long amount) {
        if (amount > 0L) ClientPacketDistributor.sendToServer(
            (CustomPacketPayload)new ATMActionPacket(menu.getPos(), deposit, amount),
            new CustomPacketPayload[0]);
    }

    @Override
    public void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        int x = (width - imageWidth) / 2;
        int y = (height - imageHeight) / 2;
        graphics.fill(x, y, x + imageWidth, y + imageHeight, 0xFF171B22);
        graphics.fill(x + 2, y + 2, x + imageWidth - 2, y + imageHeight - 2, 0xFF252D38);
        graphics.fill(x, y, x + imageWidth, y + 2, 0xFFB38B45);
        super.extractContents(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        graphics.centeredText(font, Component.literal("ATM ACCOUNT"), imageWidth / 2, 9, 0xFFFFD27A);
        graphics.text(font, Component.literal(String.format(Locale.US, "Bank balance: %,.2f", ATMClientData.balance())), 10, 27, 0xFF70E090);
        graphics.text(font, Component.literal(String.format(Locale.US, "Wallet: %,d", ATMClientData.wallet())), 10, 41, 0xFFFFDF75);
        long remaining = Math.max(0L, ATMClientData.nextInterestAt() - System.currentTimeMillis());
        long hours = remaining / 3_600_000L;
        long minutes = (remaining / 60_000L) % 60L;
        graphics.text(font, Component.literal("Next 0.5% interest: " + hours + "h " + minutes + "m"), 10, 56, 0xFFB9C9DD);
        graphics.text(font, Component.literal("Amount:"), 10, 82, 0xFFE5EAF0);
        graphics.text(font, Component.literal("Recent transactions"), 10, 132, 0xFFFFD27A);
        String history = ATMClientData.history();
        if (!history.isBlank()) {
            String[] lines = history.split("\\n");
            for (int i = 0; i < Math.min(3, lines.length); i++) {
                graphics.text(font, Component.literal(lines[i]), 10, 146 + i * 11, 0xFFD1D8E0);
            }
        } else {
            graphics.text(font, Component.literal("No transactions yet"), 10, 146, 0xFF9BA7B5);
        }
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        // The inventory key (E by default) must never close an interactive GUI.
        if (minecraft != null && minecraft.options.keyInventory.matches(event)) return true;
        if (amountField != null && amountField.isFocused()) {
            if (event.isEscape()) {
                amountField.setFocused(false);
                return true;
            }
            return amountField.keyPressed(event);
        }
        return super.keyPressed(event);
    }
}
