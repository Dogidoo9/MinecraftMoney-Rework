package com.artof.minecraftmoney.government;

import com.artof.minecraftmoney.network.GovernmentDonationPacket;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

public class GovernmentDonationScreen extends AbstractContainerScreen<GovernmentDonationMenu> {
    private EditBox amount;

    public GovernmentDonationScreen(GovernmentDonationMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 260, 150);
    }

    @Override protected void init() {
        super.init();
        int x=(width-imageWidth)/2, y=(height-imageHeight)/2;
        amount = new EditBox(font, x+20, y+62, 220, 20, Component.literal("Amount in coins"));
        amount.setHint(Component.literal("Enter donation amount"));
        amount.setMaxLength(18);
        addRenderableWidget(amount);
        addRenderableWidget(Button.builder(Component.literal("Donate to government"),
            b -> donate()).bounds(x+20,y+94,220,24).build());
    }

    private void donate() {
        ClientPacketDistributor.sendToServer((CustomPacketPayload)
            new GovernmentDonationPacket(menu.getPos(), amount.getValue()), new CustomPacketPayload[0]);
    }

    @Override public void extractContents(GuiGraphicsExtractor g,int mx,int my,float tick) {
        int x=(width-imageWidth)/2,y=(height-imageHeight)/2;
        g.fill(x,y,x+imageWidth,y+imageHeight,0xFF101820);
        g.fill(x+2,y+2,x+imageWidth-2,y+imageHeight-2,0xFF202D38);
        g.fill(x,y,x+imageWidth,y+4,0xFF4FA7A0);
        g.fill(x+12,y+34,x+imageWidth-12,y+126,0xFF293744);
        super.extractContents(g,mx,my,tick);
    }

    @Override protected void extractLabels(GuiGraphicsExtractor g,int mx,int my) {
        g.centeredText(font,Component.literal("GOVERNMENT DONATION"),imageWidth/2,12,0xFFFFD27A);
        g.centeredText(font,Component.literal("Your donation goes directly into the public treasury."),imageWidth/2,39,0xFFEAF2F5);
        g.centeredText(font,Component.literal("Donations are taken from your wallet."),imageWidth/2,124,0xFFB9C9DD);
    }
    @Override
    public boolean keyPressed(KeyEvent event) {
        // Keep the inventory key (E by default) from closing this GUI; Escape still closes normally.
        if (minecraft != null && minecraft.options.keyInventory.matches(event)) return true;
        return super.keyPressed(event);
    }
}
