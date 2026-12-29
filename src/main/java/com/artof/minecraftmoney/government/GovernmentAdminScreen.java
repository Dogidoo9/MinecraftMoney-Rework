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

public class GovernmentAdminScreen extends AbstractContainerScreen<GovernmentAdminMenu> {
    private EditBox playerId, value, rate, titleField, description, payout, contractId;
    public GovernmentAdminScreen(GovernmentAdminMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 260, 250);
    }
    @Override protected void init() {
        super.init();
        int x=(width-imageWidth)/2, y=(height-imageHeight)/2;
        playerId=field(x+12,y+35,236,"Minecraft player name (must be online)");
        value=field(x+12,y+58,112,"Property value (coins)");
        rate=field(x+136,y+58,112,"Weekly rate % (0.00-1.00)");
        titleField=field(x+12,y+103,236,"Contract title");
        description=field(x+12,y+126,236,"Work description");
        payout=field(x+12,y+149,112,"Payout (coins)");
        contractId=field(x+12,y+194,236,"Submitted job title (exact)");
        addRenderableWidget(Button.builder(Component.literal("Save assessment"),b->send("assess",playerId.getValue(),value.getValue(),rate.getValue(),""))
            .bounds(x+132,y+149,116,20).build());
        addRenderableWidget(Button.builder(Component.literal("Publish job"),b->send("publish","",titleField.getValue(),description.getValue(),payout.getValue()))
            .bounds(x+12,y+172,112,20).build());
        addRenderableWidget(Button.builder(Component.literal("Approve"),b->send("approve",contractId.getValue(),"","",""))
            .bounds(x+132,y+218,55,20).build());
        addRenderableWidget(Button.builder(Component.literal("Reject"),b->send("reject",contractId.getValue(),"","",""))
            .bounds(x+193,y+218,55,20).build());
    }
    private EditBox field(int x,int y,int w,String hint) {
        EditBox f=new EditBox(font,x,y,w,18,Component.literal(hint)); f.setHint(Component.literal(hint)); f.setMaxLength(256); addRenderableWidget(f); return f;
    }
    private void send(String action,String id,String a,String b,String c) {
        ClientPacketDistributor.sendToServer((CustomPacketPayload)new GovernmentActionPacket(menu.getPos(),action,id,a,b,c),new CustomPacketPayload[0]);
    }
    @Override public void extractContents(GuiGraphicsExtractor g,int mx,int my,float tick) {
        int x=(width-imageWidth)/2,y=(height-imageHeight)/2;
        g.fill(x,y,x+imageWidth,y+imageHeight,0xFF171B22);
        g.fill(x+2,y+2,x+imageWidth-2,y+imageHeight-2,0xFF252D38);
        g.fill(x,y,x+imageWidth,y+3,0xFFB38B45);
        super.extractContents(g,mx,my,tick);
    }
    @Override protected void extractLabels(GuiGraphicsExtractor g,int mx,int my) {
        g.centeredText(font,Component.literal("GOVERNMENT ADMINISTRATION"),imageWidth/2,10,0xFFFFD27A);
        g.text(font,Component.literal("PROPERTY ASSESSMENT — enter player name"),12,25,0xFFE8EDF4);
        g.text(font,Component.literal("PUBLIC WORKS CONTRACT"),12,91,0xFFE8EDF4);
        g.text(font,Component.literal("REVIEW SUBMITTED JOB"),12,182,0xFFE8EDF4);
        g.text(font,Component.literal("Enter weekly rate as a percent, e.g. 0.25 for 0.25%"),12,239,0xFFB9C9DD);
    }
}
