package com.artof.minecraftmoney.government;

import com.artof.minecraftmoney.network.GovernmentActionPacket;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

public class GovernmentAdminScreen extends AbstractContainerScreen<GovernmentAdminMenu> {
    private EditBox treasury, playerName, propertyValue, weeklyRate;
    private EditBox jobTitle, jobDescription, jobPayout, reviewTitle;

    public GovernmentAdminScreen(GovernmentAdminMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 360, 260);
    }

    @Override protected void init() {
        super.init();
        int x=(width-imageWidth)/2, y=(height-imageHeight)/2;
        int left=x+12, right=x+190, col=158;

        treasury=field(left,y+43,col,"Deposit amount (coins)");
        addRenderableWidget(Button.builder(Component.literal("Deposit funds"),
            b->send("treasury_deposit","",treasury.getValue(),"",""))
            .bounds(left,y+66,col,20).build());

        playerName=field(left,y+111,col,"Minecraft username");
        propertyValue=field(left,y+135,76,"Property value");
        weeklyRate=field(left+82,y+135,76,"Rate % (0.00–1.00)");
        addRenderableWidget(Button.builder(Component.literal("Save tax assessment"),
            b->send("assess",playerName.getValue(),propertyValue.getValue(),weeklyRate.getValue(),""))
            .bounds(left,y+159,col,20).build());

        jobTitle=field(right,y+43,col,"Job title");
        jobDescription=field(right,y+67,col,"Short work description");
        jobPayout=field(right,y+91,col,"Payout (coins)");
        addRenderableWidget(Button.builder(Component.literal("Publish job"),
            b->send("publish","",jobTitle.getValue(),jobDescription.getValue(),jobPayout.getValue()))
            .bounds(right,y+115,col,20).build());

        reviewTitle=field(x+12,y+211,236,"Submitted job title (exact)");
        addRenderableWidget(Button.builder(Component.literal("Approve"),
            b->send("approve",reviewTitle.getValue(),"","",""))
            .bounds(x+256,y+211,86,20).build());
        addRenderableWidget(Button.builder(Component.literal("Reject"),
            b->send("reject",reviewTitle.getValue(),"","",""))
            .bounds(x+256,y+235,86,20).build());
    }

    private EditBox field(int x,int y,int w,String hint) {
        EditBox f=new EditBox(font,x,y,w,18,Component.literal(hint));
        f.setHint(Component.literal(hint));
        f.setMaxLength(256);
        addRenderableWidget(f);
        return f;
    }

    private void send(String action,String id,String a,String b,String c) {
        ClientPacketDistributor.sendToServer((CustomPacketPayload)
            new GovernmentActionPacket(menu.getPos(),action,id,a,b,c),new CustomPacketPayload[0]);
    }

    @Override public void extractContents(GuiGraphicsExtractor g,int mx,int my,float tick) {
        int x=(width-imageWidth)/2,y=(height-imageHeight)/2;
        g.fill(x,y,x+imageWidth,y+imageHeight,0xFF101820);
        g.fill(x+2,y+2,x+imageWidth-2,y+imageHeight-2,0xFF202D38);
        g.fill(x,y,x+imageWidth,y+4,0xFFC49A52);
        g.fill(x+8,y+32,x+176,y+191,0xFF293744);
        g.fill(x+184,y+32,x+352,y+145,0xFF293744);
        g.fill(x+8,y+198,x+352,y+254,0xFF293744);
        super.extractContents(g,mx,my,tick);
    }

    @Override protected void extractLabels(GuiGraphicsExtractor g,int mx,int my) {
        g.centeredText(font,Component.literal("GOVERNMENT ADMINISTRATION"),imageWidth/2,10,0xFFFFD27A);
        g.text(font,Component.literal("TREASURY — AVAILABLE BALANCE"),12,23,0xFF8DE0D2);
        g.text(font,Component.literal("PROPERTY & WEEKLY TAX"),12,91,0xFF8DE0D2);
        g.text(font,Component.literal("PUBLIC WORKS — NEW CONTRACT"),190,23,0xFF8DE0D2);
        g.text(font,Component.literal("CONTRACT REVIEW"),12,180,0xFF8DE0D2);
        g.text(font,Component.literal("Weekly rate: 0.00% to 1.00%"),12,242,0xFFB9C9DD);
    }
    @Override
    public boolean keyPressed(KeyEvent event) {
        // Keep the inventory key (E by default) from closing this GUI; Escape still closes normally.
        if (minecraft != null && minecraft.options.keyInventory.matches(event)) return true;
        return super.keyPressed(event);
    }
}
