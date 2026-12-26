package com.anthonyahellman.gluttony.client;

import com.anthonyahellman.gluttony.network.SlothStatePacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import java.util.Locale;

public final class SlothHud {
    private static SlothStatePacket state = new SlothStatePacket(0, 0, 0, 0, 1, 0, 0);
    private SlothHud() {}
    public static void update(SlothStatePacket value) { state = value; }
    static SlothStatePacket state() { return state; }
    static void render(GuiGraphics g, Minecraft mc) {
        if (mc.player == null) return;
        int width = Math.min(156, g.guiWidth() - 14), x = 7, y = Math.max(7, g.guiHeight() / 2 - 22);
        float health = mc.player.getHealth(), maximum = Math.max(1, mc.player.getMaxHealth());
        int current = pixels(width - 2, health / maximum);
        int safe = pixels(width - 2, (health - state.pending()) / maximum);
        g.fill(x, y, x + width, y + 43, 0xB018181A);
        g.drawString(mc.font, "SLOTH", x + 4, y + 3, 0xFFE4D9C1, false);
        g.fill(x + 1, y + 14, x + width - 1, y + 22, 0xFF30262A);
        g.fill(x + 1, y + 14, x + 1 + current, y + 22, 0xFF808087);
        g.fill(x + 1, y + 14, x + 1 + safe, y + 22, 0xFFBB474C);
        g.drawString(mc.font, String.format(Locale.ROOT,"HP %.1f/%.1f", health, maximum), x + 4, y + 25, 0xFFF0E1E1, false);
        g.drawString(mc.font, String.format(Locale.ROOT,"Debt %.1f | %.1f HP/s", Math.max(0,state.pending()),
                state.damagePerSecond()), x + 4, y + 34, 0xFFBFC0CC, false);
    }
    private static int pixels(int width, double value) { return (int)Math.round(width * Math.max(0, Math.min(1, value))); }
}
