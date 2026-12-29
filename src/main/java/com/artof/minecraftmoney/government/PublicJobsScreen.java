package com.artof.minecraftmoney.government;

import com.artof.minecraftmoney.network.GovernmentActionPacket;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

public class PublicJobsScreen extends AbstractContainerScreen<PublicJobsMenu> {
    private EditBox contractId;
    public PublicJobsScreen(PublicJobsMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 240, 150);
    }
    @Override protected void init() {
        super.init();
        int x=(width-imageWidth)/2,y=(height-imageHeight)/2;
        contractId=new EditBox(font,x+12,y+54,216,20,Component.literal("Contract UUID"));
        contractId.setHint(Component.literal("Paste contract UUID shown in chat"));
        addRenderableWidget(contractId);
        addRenderableWidget(Button.builder(Component.literal("Accept job"),b->send("accept"))
            .bounds(x+12,y+88,100,22).build());
        addRenderableWidget(Button.builder(Component.literal("Submit for review"),b->send("submit"))
            .bounds(x+120,y+88,108,22).build());
    }
    private void send(String action) {
        ClientPacketDistributor.sendToServer((CustomPacketPayload)new GovernmentActionPacket(menu.getPos(),action,contractId.getValue(),"","",""),new CustomPacketPayload[0]);
    }
    @Override public void extractContents(GuiGraphicsExtractor g,int mx,int my,float tick) {
        int x=(width-imageWidth)/2,y=(height-imageHeight)/2;
        g.fill(x,y,x+imageWidth,y+imageHeight,0xFF171B22);
        g.fill(x+2,y+2,x+imageWidth-2,y+imageHeight-2,0xFF252D38);
        g.fill(x,y,x+imageWidth,y+3,0xFFB38B45);
        super.extractContents(g,mx,my,tick);
    }
    @Override protected void extractLabels(GuiGraphicsExtractor g,int mx,int my) {
        g.centeredText(font,Component.literal("PUBLIC WORKS JOB BOARD"),imageWidth/2,12,0xFFFFD27A);
        g.text(font,Component.literal("Open contracts and their IDs are listed in chat."),12,32,0xFFB9C9DD);
        g.text(font,Component.literal("Enter a contract ID below:"),12,42,0xFFE8EDF4);
    }
}
