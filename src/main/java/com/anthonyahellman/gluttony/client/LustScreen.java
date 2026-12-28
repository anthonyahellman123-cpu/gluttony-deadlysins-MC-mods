package com.anthonyahellman.gluttony.client;
import com.anthonyahellman.gluttony.network.LustActionPacket;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.glfw.GLFW;
import java.util.*;

public final class LustScreen extends Screen {
    private static final String[] ROLES={"Knight","Archer","Guardian","Cleric"};
    private static final String[] STAGES={"Villager","Zombie","Skeleton"};
    private final int recruitTarget;
    private int selected=0;
    private UUID confirmation;
    private int left,top,panelW;
    private final Button[] slots=new Button[5],roles=new Button[4],gear=new Button[6],actions=new Button[7];
    public LustScreen(int target){super(Component.literal("Luxuria — Roster"));recruitTarget=target;}
    @Override public boolean isPauseScreen(){return false;}
    @Override protected void init(){
        panelW=Math.min(width-8,460);left=(width-panelW)/2;top=Math.max(4,(height-208)/2);
        int col=left+108, rw=panelW-112, half=Math.max(44,(rw-4)/2);
        for(int i=0;i<5;i++){int index=i;slots[i]=addRenderableWidget(Button.builder(Component.literal("Slot "+(i+1)),b->{selected=index;confirmation=null;}).bounds(left+4,top+31+i*30,100,26).build());}
        for(int i=0;i<4;i++){int role=i;roles[i]=addRenderableWidget(Button.builder(Component.literal(ROLES[i]),b->LustClient.send(0,recruitTarget,LustActionPacket.NONE,role)).bounds(col+(i%2)*(half+4),top+64+(i/2)*22,half,20).build());}
        String[] names={"Recall","Send home","Rest","Summon","Dismiss","Rest vessel","Cancel"};
        int[] ops={3,4,5,6,7,9,-1};
        for(int i=0;i<7;i++){int index=i;actions[i]=addRenderableWidget(Button.builder(Component.literal(names[i]),b->{
            CompoundTag e=LustClient.row(selected);if(e==null)return;
            UUID id=e.getUUID("Id");
            if(index==6){confirmation=null;return;}
            if(index==4&&!id.equals(confirmation)){confirmation=id;return;}
            LustClient.send(ops[index],selected,id,0);confirmation=null;
        }).bounds(col+(i%2)*(half+4),top+72+(i/2)*21,half,19).build());}
        String[] labels={"Main","Off","Feet","Legs","Chest","Head"};
        for(int i=0;i<6;i++){int idx=i;gear[i]=addRenderableWidget(Button.builder(Component.literal(labels[i]),b->{
            var e=LustClient.row(selected);if(e!=null)LustClient.send(8,selected,e.getUUID("Id"),idx);
        }).bounds(col+(i%3)*Math.max(30,rw/3),top+161+(i/3)*21,Math.max(28,rw/3-2),19).build());}
    }
    @Override public void render(GuiGraphics g,int mx,int my,float delta){
        renderBackground(g);g.fill(left,top,left+panelW,top+208,0xEB111B30);
        g.renderOutline(left,top,panelW,208,0xFF668ED3);
        g.drawCenteredString(font,"LUXURIA — FOLLOWER ROSTER",width/2,top+6,0xFFB9D5FF);
        g.drawString(font,String.format(Locale.ROOT,"Defeated HP %.0f  |  Global +%.2f HP / +%.2f AD",LustClient.view.getDouble("DefeatedHP"),LustClient.view.getDouble("GlobalHP"),LustClient.view.getDouble("GlobalAD")),left+5,top+18,0xFFE1E7F4,false);
        int cap=Math.max(1,LustClient.view.getInt("Capacity"));
        for(int i=0;i<5;i++){
            var r=LustClient.row(i);slots[i].active=i<cap;
            String name=i>=cap?"Locked":r==null?"Empty "+(i+1):r.getString("Name");
            if(name.length()>13)name=name.substring(0,12)+"…";
            slots[i].setMessage(Component.literal((i==selected?"> ":"")+name));
        }
        var e=LustClient.row(selected);boolean exists=e!=null;
        for(Button b:roles){b.visible=!exists&&selected<cap;b.active=recruitTarget>=0;}
        for(Button b:actions){b.visible=exists;b.active=exists;}
        for(Button b:gear){b.visible=exists;b.active=exists;}
        int col=left+108;
        if(e==null){
            g.drawString(font,selected>=cap?"Command rank locked":"Look at a trained Master",col,top+36,0xFFDBE7FF,false);
            g.drawString(font,"Open H and pick a class.",col,top+47,0xFFB3C8EF,false);
        }else{
            int stage=Math.max(0,Math.min(2,e.getInt("Stage"))),role=Math.max(0,Math.min(3,e.getInt("Role"))),state=e.getInt("State");
            g.drawString(font,ROLES[role]+" | "+STAGES[stage]+" | "+(3-stage)+" lives",col,top+34,0xFFDBE7FF,false);
            String status=state==1?"Stasis":state==2?"Resting":e.getBoolean("Loaded")?"Deployed":"Unloaded";
            g.drawString(font,String.format(Locale.ROOT,"%s  %.1f/%.1f HP",status,e.getDouble("Health"),e.getDouble("Max")),col,top+46,0xFFDBE7FF,false);
            g.drawString(font,String.format(Locale.ROOT,"Personal +%.2f HP / +%.2f AD",e.getDouble("HPBonus"),e.getDouble("ADBonus")),col,top+58,0xFFDBE7FF,false);
            boolean loaded=e.getBoolean("Loaded"),combat=e.getBoolean("Combat");
            actions[0].active=actions[1].active=actions[2].active=loaded&&!combat;
            actions[3].active=state!=0;actions[4].active=(loaded||state!=0)&&!combat;
            actions[5].visible=state==1&&AbilityHudOverlay.sinId()!=7;actions[5].active=!combat;
            actions[6].visible=confirmation!=null;actions[4].setMessage(Component.literal(confirmation!=null?"Confirm death":"Dismiss"));
            ListTag list=e.getList("Gear",Tag.TAG_COMPOUND);
            for(int i=0;i<gear.length;i++){
                ItemStack stack=i<list.size()?ItemStack.of(list.getCompound(i)):ItemStack.EMPTY;
                String label=new String[]{"Main","Off","Feet","Legs","Chest","Head"}[i];
                if(!stack.isEmpty()&&stack.isDamageableItem())label+=" "+Math.round(100f*(stack.getMaxDamage()-stack.getDamageValue())/stack.getMaxDamage())+"%";
                gear[i].setMessage(Component.literal(label));gear[i].active=loaded&&!combat;
                gear[i].setTooltip(net.minecraft.client.gui.components.Tooltip.create(Component.literal(stack.isEmpty()?"Empty — click to equip held item":stack.getHoverName().getString()+" — swap held item")));
            }
            g.drawString(font,"Gear: swap selected hotbar item",col,top+151,0xFFB3C8EF,false);
        }
        super.render(g,mx,my,delta);
    }
    @Override public boolean keyPressed(int key,int scan,int mods){if(key==GLFW.GLFW_KEY_H||key==GLFW.GLFW_KEY_ESCAPE){onClose();return true;}return super.keyPressed(key,scan,mods);}
}
