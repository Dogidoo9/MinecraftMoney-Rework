package com.artof.minecraftmoney.client.screen;

import com.artof.minecraftmoney.client.ClientCurrencyData;
import com.artof.minecraftmoney.menu.BankMenu;
import com.artof.minecraftmoney.network.BankActionPacket;
import com.artof.minecraftmoney.util.CurrencyFormatter;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

public class BankScreen extends AbstractContainerScreen<BankMenu> {
    private EditBox amountField;
    private long bankBalance;
    private long walletBalance;

    public BankScreen(BankMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 220, 132);
    }

    @Override
    protected void init() {
        super.init();
        int x = (width - imageWidth) / 2;
        int y = (height - imageHeight) / 2;
        amountField = new EditBox(font, x + 60, y + 57, 100, 18, Component.literal("Amount"));
        amountField.setMaxLength(18);
        amountField.setValue("100");
        amountField.setFilter(value -> value.isEmpty() || value.matches("\\d+"));
        addRenderableWidget(amountField);

        addRenderableWidget(Button.builder(Component.literal("Deposit"), b -> send(true, amount()))
            .bounds(x + 10, y + 84, 50, 20).build());
        addRenderableWidget(Button.builder(Component.literal("All"), b -> send(true, walletBalance))
            .bounds(x + 62, y + 84, 30, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Withdraw"), b -> send(false, amount()))
            .bounds(x + 98, y + 84, 50, 20).build());
        addRenderableWidget(Button.builder(Component.literal("All"), b -> send(false, bankBalance))
            .bounds(x + 150, y + 84, 30, 20).build());
        updateBalances();
    }

    private long amount() {
        try { return Long.parseLong(amountField.getValue()); }
        catch (NumberFormatException ignored) { return 0L; }
    }

    private void send(boolean deposit, long amount) {
        if (amount > 0L && menu.getBlockEntity() != null) {
            ClientPacketDistributor.sendToServer(
                (CustomPacketPayload)new BankActionPacket(menu.getBlockEntity().getBlockPos(), deposit, amount),
                new CustomPacketPayload[0]);
        }
    }

    private void updateBalances() {
        if (minecraft != null && minecraft.player != null && menu.getBlockEntity() != null) {
            bankBalance = menu.getBlockEntity().getBalance((Player)minecraft.player);
            walletBalance = ClientCurrencyData.getClientCurrency();
        }
    }

    @Override
    public void containerTick() {
        super.containerTick();
        updateBalances();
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
        graphics.centeredText(font, Component.literal("PERSONAL BANK"), imageWidth / 2, 9, 0xFFFFD27A);
        graphics.text(font, Component.literal("Bank balance: " + CurrencyFormatter.format(bankBalance)),
            10, 27, 0xFF70E090);
        graphics.text(font, Component.literal("Wallet: " + CurrencyFormatter.format(walletBalance)),
            10, 41, 0xFFFFDF75);
        graphics.text(font, Component.literal("Amount:"), 10, 62, 0xFFE5EAF0);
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
