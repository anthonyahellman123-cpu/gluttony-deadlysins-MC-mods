package com.anthonyahellman.gluttony.client;

import com.anthonyahellman.gluttony.network.*;
import com.anthonyahellman.gluttony.data.GluttonyData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import java.util.Locale;

public final class EnvyScreen extends Screen {
    static CompoundTag view=new CompoundTag();
    public static void update(CompoundTag tag){view=tag;}
    static boolean has(int bit){return (view.getInt("Mask")&(1<<bit))!=0;}
    static double scale(){return view.getDouble("Effectiveness")*.5;}
    private Button heart,roster,shop;
    private int left,top,w;private final int recruitTarget;
    public EnvyScreen(){super(Component.literal("Invidia — Inherited Sins"));recruitTarget=LustClient.target(Minecraft.getInstance());}
    @Override public boolean isPauseScreen(){return false;}
    @Override protected void init(){
        w=Math.min(width-8,420);left=(width-w)/2;top=Math.max(4,(height-226)/2);
        int bw=(w-16)/3;
        heart=addRenderableWidget(Button.builder(Component.literal("Buy heart: 250 mB"),b->ModNetwork.CHANNEL.sendToServer(new EnvyActionPacket(0))).bounds(left+4,top+203,bw,20).build());
        roster=addRenderableWidget(Button.builder(Component.literal("Companion"),b->{Minecraft mc=Minecraft.getInstance();mc.setScreen(new LustScreen(recruitTarget));}).bounds(left+8+bw,top+203,bw,20).build());
        shop=addRenderableWidget(Button.builder(Component.literal("Mammon shop"),b->{onClose();ModNetwork.CHANNEL.sendToServer(new SinAbilityPacket(SinAbilityPacket.PRESS,0));}).bounds(left+12+2*bw,top+203,bw,20).build());
    }
    private String f(double n){return String.format(Locale.ROOT,"%.2f",n);}
    private void row(GuiGraphics g,int bit,int y,String name,String detail){
        g.fill(left+4,y,left+w-4,y+25,has(bit)?0xAA244E3D:0xAA26332D);
        g.drawString(font,name+(has(bit)?"":"  [Locked]"),left+8,y+3,has(bit)?0xFFB8F0A7:0xFF8C9B90,false);
        if(has(bit))g.drawString(font,detail,left+8,y+14,0xFFE1EDDF,false);
    }
    @Override public void render(GuiGraphics g,int mx,int my,float dt){
        renderBackground(g);g.fill(left,top,left+w,top+226,0xEC101F19);g.renderOutline(left,top,w,226,0xFF6FAE68);
        g.drawCenteredString(font,"INVIDIA — "+Integer.bitCount(view.getInt("Mask"))+"/6  |  "+Math.round(view.getDouble("Effectiveness")*100)+"% effectiveness",width/2,top+5,0xFF9DE58D);
        int level=Math.max(1,view.getInt("Level"));double souls=view.getDouble("Souls");double lo=GluttonyData.soulsRequiredForLevel(level),hi=GluttonyData.soulsRequiredForLevel(Math.min(100,level+1));
        row(g,0,top+20,"Gluttony"+(view.getBoolean("GluttonyPending")?" — awakening":""),"Lvl "+level+"  +"+f(view.getDouble("GluttonyHP"))+" HP  +"+f(view.getDouble("GluttonyAD"))+" AD");
        if(has(0)){int bar=(int)((w-16)*(level==100?1:Math.max(0,Math.min(1,(souls-lo)/Math.max(1,hi-lo)))));g.fill(left+8,top+45,left+w-8,top+48,0xFF35483B);g.fill(left+8,top+45,left+8+bar,top+48,0xFF80D96F);}
        row(g,1,top+50,"Pride",view.getLong("Conquests")+" kills  +"+f(view.getDouble("PrideHP"))+" HP  +"+f(view.getDouble("PrideAD"))+" AD  +"+f(view.getDouble("BossBonus")*100)+"% boss");
        row(g,2,top+77,"Greed",f(view.getDouble("Avarice"))+" Ava  +"+f(view.getDouble("GreedHP"))+" HP  +"+f(view.getDouble("GreedAD"))+" AD  +"+f(view.getDouble("GreedArmor"))+" armor");
        row(g,3,top+104,"Wrath"+(view.getBoolean("WrathTrial")?" — healing sealed":""),f(view.getDouble("Blood"))+" mB  +"+f(view.getDouble("WrathHP"))+" HP  +"+f(view.getDouble("WrathAD"))+" AD  "+f(view.getDouble("Leech")*100)+"% leech");
        row(g,4,top+131,"Sloth",view.getLong("SlothKills")+" indirect kills  +"+f(view.getDouble("SlothHP"))+" HP  "+f(view.getDouble("Reflect")*100)+"% retaliation");
        row(g,5,top+158,"Lust","One defensive companion — open roster to manage");
        g.drawCenteredString(font,"Inheritance is permanent. No original active abilities.",width/2,top+190,0xFFADC2AF);
        heart.active=has(3)&&view.getDouble("Blood")>=250;roster.active=has(5);shop.active=has(2);
        super.render(g,mx,my,dt);
    }
}
