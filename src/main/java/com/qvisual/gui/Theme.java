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

    public static final int SCRIM         = 0xB0000000; // dims the game behind the whole menu
    public static final int PANEL_FILL    = 0x70303035; // translucent gray glass — bumped up for contrast
    public static final int PANEL_SHEEN   = 0x33FFFFFF;  // top highlight band
    public static final int PANEL_BORDER  = 0x40FFFFFF;
    public static final int SIDEBAR_FILL  = 0x38000000;
    public static final int SIDEBAR_BORDER= 0x1EFFFFFF;
    public static final int ROW_FILL      = 0x40FFFFFF; // module cards — brighter than before
    public static final int ROW_FILL_HOVER= 0x58FFFFFF;
    public static final int ROW_BORDER    = 0x26FFFFFF;
    public static final int ROW_SELECTED  = 0x26FFFFFF;
    public static final int ACCENT        = 0xFFD8D9DD; // soft silver accent (active rail marker)
    public static final int ACCENT_DIM    = 0xFF8A8C92;
    public static final int TEXT          = 0xFFEEEEF0;
    public static final int TEXT_MUTED    = 0x95EDEDEF;
    public static final int TOGGLE_ON_BG  = 0x5990FF9A;
    public static final int TOGGLE_ON_BRD = 0x6690FF9A;
    public static final int TOGGLE_OFF_BG = 0x1FFFFFFF;
    public static final int TOGGLE_OFF_BRD= 0x24FFFFFF;
    public static final int TOGGLE_KNOB_ON  = 0xFFEAFFEF;
    public static final int TOGGLE_KNOB_OFF = 0xFFB9BABF;

    /** Scales just the alpha channel of an ARGB color, for edge anti-aliasing. */
    private static int withAlphaFactor(int argb, double factor) {
        int a = (argb >>> 24) & 0xFF;
        int newA = (int) Math.round(a * Math.max(0.0, Math.min(1.0, factor)));
        return (newA << 24) | (argb & 0x00FFFFFF);
    }

    /**
     * Rounded fill via per-row quarter-circles, anti-aliased: vanilla fill()
     * can't draw curves or blend coverage on its own, so each of the top/
     * bottom r rows is split into a solid interior plus one boundary pixel
     * column per side, drawn at partial alpha matching how much of that
     * pixel the true circle would actually cover. That softens the curve
     * from a hard staircase into something that reads as smooth at normal
     * viewing distance — true per-pixel smoothness isn't possible without a
     * shader, since the game's output is still a fixed grid of pixels.
     */
    public static void roundedFill(DrawContext ctx, int x, int y, int w, int h, int color, int radius) {
        if (w <= 0 || h <= 0) return;
        int r = Math.max(0, Math.min(radius, Math.min(w, h) / 2));
        if (r == 0) {
            ctx.fill(x, y, x + w, y + h, color);
            return;
        }
        if (h - 2 * r > 0) {
            ctx.fill(x, y + r, x + w, y + h - r, color);
        }
        for (int i = 0; i < r; i++) {
            double dy = r - (i + 0.5);
            double dxExact = r - Math.sqrt(Math.max(0.0, (double) r * r - dy * dy));
            int dxFloor = (int) Math.floor(dxExact);
            double frac = dxExact - dxFloor; // how far into the boundary pixel the curve cuts
            int topY = y + i, topY2 = topY + 1;
            int botY = y + h - 1 - i, botY2 = botY + 1;

            int innerLeft = x + dxFloor + 1, innerRight = x + w - dxFloor - 1;
            if (innerRight - innerLeft > 0) {
                ctx.fill(innerLeft, topY, innerRight, topY2, color);
                ctx.fill(innerLeft, botY, innerRight, botY2, color);
            }
            // Boundary pixels, softened by how much of the circle covers them.
            int edgeColor = withAlphaFactor(color, 1.0 - frac);
            if (dxFloor < w / 2) {
                ctx.fill(x + dxFloor, topY, x + dxFloor + 1, topY2, edgeColor);
                ctx.fill(x + w - dxFloor - 1, topY, x + w - dxFloor, topY2, edgeColor);
                ctx.fill(x + dxFloor, botY, x + dxFloor + 1, botY2, edgeColor);
                ctx.fill(x + w - dxFloor - 1, botY, x + w - dxFloor, botY2, edgeColor);
            }
        }
    }

    /** Flat rounded-ish glass panel: a fill plus a short gradient sheen along the top. */
    public static void panel(DrawContext ctx, int x, int y, int w, int h) {
        int r = 8;
        int sheenH = 22;
        roundedFill(ctx, x, y, w, h, PANEL_FILL, r);
        // Below the rounded top rows the panel is already full width, so the
        // fade can just be a plain gradient — no flat block overlapping
        // whatever sits below it.
        if (sheenH > r) {
            ctx.fillGradient(x, y + r, x + w, y + sheenH, PANEL_SHEEN, 0x00FFFFFF);
        }
        ctx.fill(x + r, y, x + w - r, y + 1, PANEL_BORDER);
        ctx.fill(x, y + r, x + 1, y + h - r, PANEL_BORDER);
        ctx.fill(x + w - 1, y + r, x + w, y + h - r, PANEL_BORDER);
        ctx.fill(x + r, y + h - 1, x + w - r, y + h, PANEL_BORDER);
    }

    /**
     * A standalone module card: its own rounded, bordered glass panel with
     * gaps on every side — matches the approved mockup instead of plain
     * divider-separated rows.
     */
    public static void moduleCard(DrawContext ctx, int x, int y, int w, int h, boolean hovered) {
        int r = 6;
        int fill = hovered ? ROW_FILL_HOVER : ROW_FILL;
        roundedFill(ctx, x, y, w, h, fill, r);
        ctx.fill(x + r, y, x + w - r, y + 1, ROW_BORDER);
        ctx.fill(x, y + r, x + 1, y + h - r, ROW_BORDER);
        ctx.fill(x + w - 1, y + r, x + w, y + h - r, ROW_BORDER);
        ctx.fill(x + r, y + h - 1, x + w - r, y + h, ROW_BORDER);
    }

    /** iOS-style toggle pill, sized and tinted to match the approved mockup. */
    public static void toggle(DrawContext ctx, int x, int y, boolean on) {
        int w = 40, h = 20;
        int track = on ? TOGGLE_ON_BG : TOGGLE_OFF_BG;
        int border = on ? TOGGLE_ON_BRD : TOGGLE_OFF_BRD;
        int knob  = on ? TOGGLE_KNOB_ON : TOGGLE_KNOB_OFF;
        roundedFill(ctx, x, y, w, h, border, h / 2);
        roundedFill(ctx, x + 1, y + 1, w - 2, h - 2, track, (h - 2) / 2);
        int knobX = on ? x + w - h : x;
        roundedFill(ctx, knobX + 2, y + 2, h - 4, h - 4, knob, (h - 4) / 2);
    }

    public static int toggleWidth() { return 40; }
    public static int toggleHeight() { return 20; }
}
