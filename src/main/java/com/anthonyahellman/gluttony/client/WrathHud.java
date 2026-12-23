package com.anthonyahellman.gluttony.client;

import com.anthonyahellman.gluttony.network.WrathStatePacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import java.util.Locale;

public final class WrathHud {
    private static WrathStatePacket state = new WrathStatePacket(0,0,0,false,0,0,new int[4],new double[5]);
    private WrathHud() {}
    public static void update(WrathStatePacket packet) { state = packet; }
    public static boolean slash() { return state.slash(); }
    static String reserveText() { return String.format(Locale.ROOT,"Blood: %.1f / %.1f mB", state.blood(),state.capacity()); }
    static String bonusText() { return String.format(Locale.ROOT,"Permanent hearts: %.1f | Slash: %s",state.permanentHP()/2,state.slash()?"ON":"OFF"); }
    static String frenzyText() { return state.frenzyTicks()>0 ? "Frenzy ACTIVE" : state.cooldownTicks()>0 ?
            "Frenzy cooldown: "+(state.cooldownTicks()+19)/20+"s" : "Frenzy ready"; }
    static boolean capped(int id) { return id>0 && state.levels()[id-1]>=new int[]{4,8,29,8}[id-1]; }
    static boolean affordable(int id) { return !capped(id) && state.costs()[id]>0 && state.blood()>=state.costs()[id]; }
    static String upgrade(int id) {
        int[] level=state.levels();
        String value=switch(id) {
            case 0 -> "+1 permanent heart";
            case 1 -> "Extraction: "+(5-level[0])+"s → "+Math.max(1,4-level[0])+"s";
            case 2 -> "Frenzy DR: "+(10+10*level[1])+"%";
            case 3 -> "Frenzy lifesteal: "+(5+5*level[2])+"%";
            case 4 -> "Frenzy cooldown: "+(300-30*level[3])+"s";
            default -> "";
        };
        return value+" | "+(capped(id)?"MAX":String.format(Locale.ROOT,"%.0f mB",state.costs()[id]));
    }
    static void render(GuiGraphics graphics, Minecraft minecraft) {
        int width=Math.min(160,graphics.guiWidth()-8), x=(graphics.guiWidth()-width)/2, y=6;
        double fraction=state.capacity()>0?Math.max(0,Math.min(1,state.blood()/state.capacity())):0;
        graphics.fill(x,y,x+width,y+8,0xD0201115);
        graphics.fill(x+1,y+1,x+1+(int)((width-2)*fraction),y+7,0xFFBD263B);
        graphics.drawCenteredString(minecraft.font,reserveText(),graphics.guiWidth()/2,y+10,0xFFF0C9CB);
        graphics.drawCenteredString(minecraft.font,(state.slash()?"Slash ON | ":"Slash OFF | ")+frenzyText(),graphics.guiWidth()/2,y+21,0xFFF0C9CB);
    }
}
