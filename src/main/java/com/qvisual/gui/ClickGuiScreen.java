package com.qvisual.gui;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Q Visual's settings menu. Gray liquid-glass panels, a left-hand category
 * rail, and toggle rows on the right. This first version only builds the
 * menu shell + persistence; the modules listed are placeholders for the
 * effects planned next (hit particles, crosshair, HUD, etc.).
 */
public final class ClickGuiScreen extends Screen {

    private static final int PANEL_W = 540;
    private static final int PANEL_H = 360;
    private static final int SIDEBAR_W = 150;
    private static final int TITLE_H = 44;
    private static final int ROW_H = 44;
    private static final int CARD_H = 42;
    private static final int CARD_GAP = 8;

    private final Map<String, List<Module>> categories = new LinkedHashMap<>();
    private String selected;

    public ClickGuiScreen() {
        super(Text.literal("Q Visual"));

        categories.put("Visuals", List.of(
                new Module("Visuals", "Hit Particles", "Particles on a successful hit", true),
                new Module("Visuals", "Crit Particles", "Extra burst on critical hits", true),
                new Module("Visuals", "Kill Effect", "Particle burst on a kill", false)
        ));
        categories.put("HUD", List.of(
                new Module("HUD", "FPS / CPS / Ping", "Top-left stat readout", true),
                new Module("HUD", "Target HUD", "Shows the entity you're looking at", true),
                new Module("HUD", "Keystrokes", "WASD + mouse button display", false),
                new Module("HUD", "Armor HUD", "Armor durability row", true),
                new Module("HUD", "Watermark", "\"Q Visual\" corner watermark", true)
        ));
        categories.put("Crosshair", List.of(
                new Module("Crosshair", "Custom Crosshair", "Replaces the vanilla crosshair", false),
                new Module("Crosshair", "Hitmarker", "Flashes the crosshair on hit", true)
        ));
        categories.put("Misc", List.of(
                new Module("Misc", "Combo Counter", "Tracks consecutive hits", false)
        ));
        selected = "Visuals";
    }

    private int originX() { return (width - PANEL_W) / 2; }
    private int originY() { return (height - PANEL_H) / 2; }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, width, height, Theme.SCRIM);

        int px = originX(), py = originY();
        Theme.panel(context, px, py, PANEL_W, PANEL_H);

        // Title bar + separator
        context.drawText(textRenderer, Text.literal("Q VISUAL").formatted(net.minecraft.util.Formatting.BOLD),
                px + 20, py + (TITLE_H - 8) / 2, Theme.TEXT, false);
        Text hint = Text.literal("натисни 0, щоб закрити");
        context.drawText(textRenderer, hint,
                px + PANEL_W - 20 - textRenderer.getWidth(hint), py + (TITLE_H - 8) / 2, Theme.TEXT_MUTED, false);
        context.fill(px, py + TITLE_H, px + PANEL_W, py + TITLE_H + 1, Theme.SIDEBAR_BORDER);

        // Sidebar
        int sbX = px, sbY = py + TITLE_H, sbH = PANEL_H - TITLE_H;
        context.fill(sbX, sbY, sbX + SIDEBAR_W, sbY + sbH, Theme.SIDEBAR_FILL);
        context.fill(sbX + SIDEBAR_W, sbY, sbX + SIDEBAR_W + 1, sbY + sbH, Theme.SIDEBAR_BORDER);
        int cy = sbY + 8;
        for (String cat : categories.keySet()) {
            boolean active = cat.equals(selected);
            boolean hovered = mouseX >= sbX && mouseX < sbX + SIDEBAR_W && mouseY >= cy && mouseY < cy + 34;
            if (active) {
                Theme.roundedFill(context, sbX + 6, cy, SIDEBAR_W - 12, 34, Theme.ROW_SELECTED, 5);
                context.fill(sbX + 6, cy, sbX + 9, cy + 34, Theme.ACCENT);
            } else if (hovered) {
                Theme.roundedFill(context, sbX + 6, cy, SIDEBAR_W - 12, 34, Theme.ROW_FILL, 5);
            }
            context.drawText(textRenderer, Text.literal(cat), sbX + 20, cy + 13,
                    active ? Theme.TEXT : Theme.TEXT_MUTED, false);
            cy += 37;
        }

        // Module list for the selected category — individual gapped cards
        int listX = sbX + SIDEBAR_W, listY = sbY;
        int listW = PANEL_W - SIDEBAR_W;
        int cardW = listW - 24;
        int ry = listY + 12;
        for (Module m : categories.get(selected)) {
            boolean hovered = mouseX >= listX + 12 && mouseX < listX + 12 + cardW && mouseY >= ry && mouseY < ry + CARD_H;
            Theme.moduleCard(context, listX + 12, ry, cardW, CARD_H, hovered);
            context.drawText(textRenderer, Text.literal(m.name), listX + 24, ry + 7, Theme.TEXT, false);
            context.drawText(textRenderer, Text.literal(m.description), listX + 24, ry + 19, Theme.TEXT_MUTED, false);
            Theme.toggle(context, listX + 12 + cardW - Theme.toggleWidth() - 12,
                    ry + (CARD_H - Theme.toggleHeight()) / 2, m.isEnabled());
            ry += CARD_H + CARD_GAP;
        }

        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (click.button() != 0) return super.mouseClicked(click, doubled);
        double mouseX = click.x();
        double mouseY = click.y();

        int px = originX(), py = originY();
        int sbX = px, sbY = py + TITLE_H;

        // Category rail
        int cy = sbY + 8;
        for (String cat : categories.keySet()) {
            if (mouseX >= sbX && mouseX < sbX + SIDEBAR_W && mouseY >= cy && mouseY < cy + 34) {
                selected = cat;
                return true;
            }
            cy += 37;
        }

        // Module toggles
        int listX = sbX + SIDEBAR_W;
        int listW = PANEL_W - SIDEBAR_W;
        int cardW = listW - 24;
        int ry = sbY + 12;
        for (Module m : categories.get(selected)) {
            int toggleX = listX + 12 + cardW - Theme.toggleWidth() - 12;
            int toggleY = ry + (CARD_H - Theme.toggleHeight()) / 2;
            if (mouseX >= toggleX - 4 && mouseX < toggleX + Theme.toggleWidth() + 4
                    && mouseY >= toggleY - 4 && mouseY < toggleY + Theme.toggleHeight() + 4) {
                m.toggle();
                return true;
            }
            ry += CARD_H + CARD_GAP;
        }

        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
