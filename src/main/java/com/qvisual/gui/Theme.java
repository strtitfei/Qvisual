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

    /**
     * Rounded fill via per-row quarter-circles: vanilla fill() can't draw
     * curves, so each of the top/bottom r rows gets its own 1px-tall strip,
     * inset on both sides by how far a real circle of that radius would be
     * at that row. Works correctly at any radius, including radius == h/2
     * (a full pill/circle) — the earlier two-rect "corner cut" version
     * degenerated to a flat rectangle exactly in that case.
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
            int dy = r - i;
            int dx = (int) Math.round(r - Math.sqrt(Math.max(0.0, (double) (r * r - dy * dy))));
            if (w - 2 * dx > 0) {
                ctx.fill(x + dx, y + i, x + w - dx, y + i + 1, color);
                ctx.fill(x + dx, y + h - 1 - i, x + w - dx, y + h - i, color);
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
