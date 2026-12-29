package com.artof.minecraftmoney.government;

import com.artof.minecraftmoney.network.GovernmentActionPacket;
import com.artof.minecraftmoney.network.PublicJobsSyncPacket;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import java.util.ArrayList;
import java.util.List;

public class PublicJobsScreen extends AbstractContainerScreen<PublicJobsMenu> {
    private final List<PublicJobsSyncPacket.Job> jobs = new ArrayList<>();
    private final List<Button> jobButtons = new ArrayList<>();
    private int selected = -1, page = 0;
    private Button acceptButton, submitButton;
    private static final int PAGE_SIZE = 5;
    public PublicJobsScreen(PublicJobsMenu menu, Inventory inventory, Component title) { super(menu, inventory, title, 300, 230); }
    public void updateJobs(List<PublicJobsSyncPacket.Job> updated) { jobs.clear(); jobs.addAll(updated); if(selected>=jobs.size())selected=-1; if(page*PAGE_SIZE>=Math.max(1,visibleJobs().size()))page=0; refreshButtons(); }
    private List<PublicJobsSyncPacket.Job> visibleJobs() {
        String me=net.minecraft.client.Minecraft.getInstance().player==null?"":net.minecraft.client.Minecraft.getInstance().player.getUUID().toString();
        return jobs.stream().filter(j->j.status().equals("OPEN")||(j.workerId().equals(me)&&(j.status().equals("ACCEPTED")||j.status().equals("SUBMITTED")))).toList();
    }
    @Override protected void init() {
        super.init(); int x=(width-imageWidth)/2,y=(height-imageHeight)/2;
        for(int i=0;i<PAGE_SIZE;i++){final int row=i;jobButtons.add(addRenderableWidget(Button.builder(Component.literal(""),b->{List<PublicJobsSyncPacket.Job> list=visibleJobs();int idx=page*PAGE_SIZE+row;if(idx<list.size())selected=jobs.indexOf(list.get(idx));refreshButtons();}).bounds(x+10,y+35+i*25,132,22).build()));}
        addRenderableWidget(Button.builder(Component.literal("<"),b->{page=Math.max(0,page-1);selected=-1;refreshButtons();}).bounds(x+10,y+166,28,20).build());
        addRenderableWidget(Button.builder(Component.literal(">"),b->{int n=visibleJobs().size();if((page+1)*PAGE_SIZE<n)page++;selected=-1;refreshButtons();}).bounds(x+112,y+166,28,20).build());
        acceptButton=addRenderableWidget(Button.builder(Component.literal("Claim job"),b->sendSelected("accept")).bounds(x+155,y+166,125,22).build());
        submitButton=addRenderableWidget(Button.builder(Component.literal("Submit completed job"),b->sendSelected("submit")).bounds(x+155,y+193,125,22).build());
        refreshButtons();
        ClientPacketDistributor.sendToServer((CustomPacketPayload)new GovernmentActionPacket(menu.getPos(),"refresh","","","",""),new CustomPacketPayload[0]);
    }
    private void refreshButtons(){
        List<PublicJobsSyncPacket.Job> list=visibleJobs();int start=page*PAGE_SIZE;
        for(int i=0;i<jobButtons.size();i++){int idx=start+i;if(idx<list.size()){var j=list.get(idx);jobButtons.get(i).setMessage(Component.literal((j.status().equals("OPEN")?"[OPEN] ":"[YOUR JOB] ")+j.title()));jobButtons.get(i).active=true;}else{jobButtons.get(i).setMessage(Component.literal("— No listing —"));jobButtons.get(i).active=false;}}
        PublicJobsSyncPacket.Job j=selected>=0&&selected<jobs.size()?jobs.get(selected):null;
        acceptButton.active=j!=null&&j.status().equals("OPEN");
        String me=net.minecraft.client.Minecraft.getInstance().player==null?"":net.minecraft.client.Minecraft.getInstance().player.getUUID().toString();
        submitButton.active=j!=null&&j.status().equals("ACCEPTED")&&j.workerId().equals(me);
    }
    private void sendSelected(String action){if(selected>=0&&selected<jobs.size())ClientPacketDistributor.sendToServer((CustomPacketPayload)new GovernmentActionPacket(menu.getPos(),action,jobs.get(selected).id(),"","",""),new CustomPacketPayload[0]);}
    @Override public void extractContents(GuiGraphicsExtractor g,int mx,int my,float tick){int x=(width-imageWidth)/2,y=(height-imageHeight)/2;g.fill(x,y,x+imageWidth,y+imageHeight,0xFF101820);g.fill(x+2,y+2,x+imageWidth-2,y+imageHeight-2,0xFF202D38);g.fill(x,y,x+imageWidth,y+4,0xFF4FA7A0);super.extractContents(g,mx,my,tick);}
    @Override protected void extractLabels(GuiGraphicsExtractor g,int mx,int my){
        g.centeredText(font,Component.literal("PUBLIC WORKS — JOB BOARD"),imageWidth/2,10,0xFF8DE0D2);g.text(font,Component.literal("AVAILABLE JOBS"),10,23,0xFFEAF2F5);
        PublicJobsSyncPacket.Job j=selected>=0&&selected<jobs.size()?jobs.get(selected):null;
        if(j==null)g.text(font,Component.literal("Select a job to see its details."),155,40,0xFFB9C9DD);
        else{g.text(font,Component.literal(j.title()),155,38,0xFFFFD27A);drawWrapped(g,j.description(),155,56,130,0xFFEAF2F5);g.text(font,Component.literal("Payout: "+j.payout()+" coins"),155,130,0xFF8DE0D2);g.text(font,Component.literal("Status: "+j.status()),155,146,0xFFB9C9DD);}
        g.text(font,Component.literal("Claim a job, complete it, then submit it for review."),10,215,0xFFB9C9DD);
    }
    private void drawWrapped(GuiGraphicsExtractor g,String s,int x,int y,int w,int color){StringBuilder line=new StringBuilder();int yy=y;for(String word:s.split(" ")){String next=line.length()==0?word:line+" "+word;if(font.width(next)>w){g.text(font,Component.literal(line.toString()),x,yy,color);yy+=11;line=new StringBuilder(word);}else line=new StringBuilder(next);}if(line.length()>0)g.text(font,Component.literal(line.toString()),x,yy,color);}
    @Override
    public boolean keyPressed(KeyEvent event) {
        // Keep the inventory key (E by default) from closing this GUI; Escape still closes normally.
        if (minecraft != null && minecraft.options.keyInventory.matches(event)) return true;
        return super.keyPressed(event);
    }
}
