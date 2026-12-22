package com.anthonyahellman.gluttony.client;

import com.anthonyahellman.gluttony.network.WrathStatePacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import java.util.Locale;

/** Basic server-synchronized reserve bar; no new assets or VFX. */
public final class WrathHud {
    private static WrathStatePacket state = new WrathStatePacket(0, 0, 0, 0);
    private WrathHud() {}
    public static void update(WrathStatePacket packet) { state = packet; }
    static String reserveText() {
        return String.format(Locale.ROOT, "Blood: %.1f / %.1f", state.blood(), state.capacity());
    }
    static String bonusText() {
        return String.format(Locale.ROOT, "Invested HP: %.0f | Blood/HP: %.1f", state.permanentHP(), state.investCost());
    }
    static void render(GuiGraphics graphics, Minecraft minecraft) {
        int width = Math.min(160, graphics.guiWidth() - 8);
        int x = (graphics.guiWidth() - width) / 2, y = 6;
        double fraction = state.capacity() > 0 ? Math.max(0, Math.min(1, state.blood() / state.capacity())) : 0;
        graphics.fill(x, y, x + width, y + 8, 0xD0201115);
        graphics.fill(x + 1, y + 1, x + 1 + (int)((width - 2) * fraction), y + 7, 0xFFBD263B);
        graphics.drawCenteredString(minecraft.font, reserveText(), graphics.guiWidth() / 2, y + 10, 0xFFF0C9CB);
    }
}
