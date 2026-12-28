package com.anthonyahellman.gluttony.client;
import com.anthonyahellman.gluttony.network.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.nbt.*;
import net.minecraft.world.phys.EntityHitResult;
import java.util.UUID;
import org.lwjgl.glfw.GLFW;
import com.mojang.blaze3d.platform.InputConstants;

public final class LustClient {
    static CompoundTag view=new CompoundTag();
    private static boolean wheel;
    private static int ticks,target=-1;
    static final String[] ORDERS={"DEFEND","ATTACK","ATTACK ALL","PASSIVE","VESSEL"};
    private LustClient(){}
    public static void update(CompoundTag tag){view=tag;}
    static CompoundTag row(int slot){
        ListTag list=view.getList("Roster",Tag.TAG_COMPOUND);
        for(int i=0;i<list.size();i++){var e=list.getCompound(i);if(e.getInt("Slot")==slot)return e;}
        return null;
    }
    static int target(Minecraft mc){return mc.hitResult instanceof EntityHitResult hit?hit.getEntity().getId():-1;}
    static void send(int op,int slot,UUID id,int arg){ModNetwork.CHANNEL.sendToServer(new LustActionPacket(op,slot,id,arg));}
    static void tick(Minecraft mc,boolean down){
        if(AbilityHudOverlay.sinId()!=6||mc.screen!=null||mc.player==null){
            if(wheel){wheel=false;ticks=0;if(mc.screen==null)mc.mouseHandler.grabMouse();}
            return;
        }
        if(wheel && ClientModEvents.SIN_ABILITY.getKey().getType()==InputConstants.Type.KEYSYM)
            down=InputConstants.isKeyDown(mc.getWindow().getWindow(),ClientModEvents.SIN_ABILITY.getKey().getValue());
        if(down&&!wheel){
            wheel=true;ticks=0;target=target(mc);
            mc.mouseHandler.releaseMouse();
            GLFW.glfwSetCursorPos(mc.getWindow().getWindow(),mc.getWindow().getScreenWidth()/2.0,mc.getWindow().getScreenHeight()/2.0);
        }
        if(wheel&&down){ticks++;return;}
        if(wheel){
            int selected=selection(mc);wheel=false;mc.mouseHandler.grabMouse();
            if(ticks>=4){if(selected==4)send(2,0,LustActionPacket.NONE,0);else send(1,target,LustActionPacket.NONE,selected);}
            ticks=0;
        }
    }
    private static int selection(Minecraft mc){
        double x=(mc.mouseHandler.xpos()/mc.getWindow().getScreenWidth()-.5)*mc.getWindow().getGuiScaledWidth();
        double y=(mc.mouseHandler.ypos()/mc.getWindow().getScreenHeight()-.5)*mc.getWindow().getGuiScaledHeight();
        if(Math.hypot(x,y)<24)return 4;
        if(Math.abs(x)>Math.abs(y))return x>0?1:3;
        return y>0?2:0;
    }
    static void render(GuiGraphics g,Minecraft mc){
        int cap=Math.max(1,view.getInt("Capacity"));
        g.drawString(mc.font,"Lust  "+view.getList("Roster",Tag.TAG_COMPOUND).size()+"/"+cap+"  |  "+ORDERS[Math.max(0,Math.min(3,view.getInt("Order")))],8,8,0xFFA7C5FF,true);
        if(!wheel||ticks<4)return;
        int x=g.guiWidth()/2,y=g.guiHeight()/2,selected=selection(mc);
        int[][] pos={{0,-48},{70,0},{0,48},{-70,0},{0,0}};
        for(int i=0;i<5;i++){
            int cx=x+pos[i][0],cy=y+pos[i][1],w=i==4?50:68;
            g.fill(cx-w/2,cy-14,cx+w/2,cy+14,i==selected?0xEE426AA3:0xDC18243D);
            g.renderOutline(cx-w/2,cy-14,w,28,0xFF8AB0E4);
            g.drawCenteredString(mc.font,ORDERS[i],cx,cy-4,0xFFF4F7FF);
        }
        g.drawCenteredString(mc.font,"Release G to command",x,y+69,0xFFC3D7FB);
    }
}
