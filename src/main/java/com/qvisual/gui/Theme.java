package com.qvisual.gui;

import net.minecraft.client.gui.DrawContext;

/**
 * Shared "gray liquid glass" look: translucent gray panels with a lighter
 * sheen along the top edge and a thin bright border, evoking frosted glass
 * without needing a real blur shader. A later pass could swap fillPanel's
 * body for a real kawase-blur pass (see the stvisual project) if wanted.
 */
public final class Theme {

    private Theme() {}

    public static final int SCRIM         = 0x99000000; // dims the game behind the whole menu
    public static final int PANEL_FILL    = 0x2EFFFFFF; // translucent gray glass (matches mockup ~0.08 white)
    public static final int PANEL_SHEEN   = 0x1FFFFFFF;  // top highlight band
    public static final int PANEL_BORDER  = 0x29FFFFFF;
    public static final int SIDEBAR_FILL  = 0x0A000000;
    public static final int SIDEBAR_BORDER= 0x12FFFFFF;
    public static final int ROW_FILL      = 0x0CFFFFFF;
    public static final int ROW_FILL_HOVER= 0x1AFFFFFF;
    public static final int ROW_SELECTED  = 0x1AFFFFFF;
    public static final int ACCENT        = 0xFFD8D9DD; // soft silver accent (active rail marker)
    public static final int ACCENT_DIM    = 0xFF8A8C92;
    public static final int TEXT          = 0xFFEEEEF0;
    public static final int TEXT_MUTED    = 0x73EDEDEF;
    public static final int TOGGLE_ON_BG  = 0x5990FF9A;
    public static final int TOGGLE_ON_BRD = 0x6690FF9A;
    public static final int TOGGLE_OFF_BG = 0x1FFFFFFF;
    public static final int TOGGLE_OFF_BRD= 0x24FFFFFF;
    public static final int TOGGLE_KNOB_ON  = 0xFFEAFFEF;
    public static final int TOGGLE_KNOB_OFF = 0xFFB9BABF;

    /** Flat rounded-ish glass panel: a fill plus a one-pixel sheen along the top. */
    public static void panel(DrawContext ctx, int x, int y, int w, int h) {
        ctx.fill(x, y, x + w, y + h, PANEL_FILL);
        ctx.fillGradient(x, y, x + w, y + Math.max(1, h / 4), PANEL_SHEEN, 0x00FFFFFF);
        ctx.fill(x, y, x + w, y + 1, PANEL_BORDER);
        ctx.fill(x, y, x + 1, y + h, PANEL_BORDER);
        ctx.fill(x + w - 1, y, x + w, y + h, PANEL_BORDER);
        ctx.fill(x, y + h - 1, x + w, y + h, PANEL_BORDER);
    }

    public static void row(DrawContext ctx, int x, int y, int w, int h, boolean hovered) {
        ctx.fill(x, y, x + w, y + h, hovered ? ROW_FILL_HOVER : ROW_FILL);
        ctx.fill(x, y, x + w, y + 1, 0x14FFFFFF);
    }

    /** iOS-style toggle pill, sized and tinted to match the approved mockup. */
    public static void toggle(DrawContext ctx, int x, int y, boolean on) {
        int w = 40, h = 20;
        int track = on ? TOGGLE_ON_BG : TOGGLE_OFF_BG;
        int border = on ? TOGGLE_ON_BRD : TOGGLE_OFF_BRD;
        int knob  = on ? TOGGLE_KNOB_ON : TOGGLE_KNOB_OFF;
        ctx.fill(x, y, x + w, y + h, track);
        ctx.fill(x, y, x + w, y + 1, border);
        ctx.fill(x, y + h - 1, x + w, y + h, border);
        ctx.fill(x, y, x + 1, y + h, border);
        ctx.fill(x + w - 1, y, x + w, y + h, border);
        int knobX = on ? x + w - h : x;
        ctx.fill(knobX + 2, y + 2, knobX + h - 2, y + h - 2, knob);
    }

    public static int toggleWidth() { return 40; }
    public static int toggleHeight() { return 20; }
}
