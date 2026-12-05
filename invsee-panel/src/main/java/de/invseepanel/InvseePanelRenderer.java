package de.invseepanel;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Zeichnet das Info-Panel rechts neben dem Container-Fenster.
 * Alles passiert in GUI-Koordinaten, daher passt sich das Panel automatisch der GUI-Skalierung an.
 * Reine Anzeige: es werden nur Slots gelesen, nichts veraendert.
 */
public final class InvseePanelRenderer {
    private static final int PAD = 4;
    private static final int ROW_H = 18;
    private static final int ICON = 16;
    private static final int TITLE_H = 12;

    private static final int COLOR_TITLE = 0xFFFFFF55;
    private static final int COLOR_TEXT = 0xFFFFFFFF;
    private static final int COLOR_TEXT_ZERO = 0xFF777777;

    /** Aufgeloeste Config-Eintraege (Item-Objekte statt Strings), lazy beim ersten Rendern gebaut. */
    private static List<Resolved> resolved;

    private record Resolved(String label, List<Item> items, ItemStack icon) {}
    private record Row(Resolved entry, int count) {}

    private InvseePanelRenderer() {}

    public static void render(GuiGraphics g, AbstractContainerScreen<?> screen, int left, int top, int imgW, int imgH) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        if (!InvseeTracker.isInvsee(screen)) return;

        if (resolved == null) resolved = resolve(InvseePanelConfig.get());
        InvseePanelConfig cfg = InvseePanelConfig.get();

        // Alle Slots zaehlen, die NICHT zu deinem eigenen Inventar gehoeren = das fremde Inventar
        // (Hauptinventar, Hotbar, Ruestung, Offhand - wie auch immer der Server sie anordnet).
        Container ownInventory = mc.player.getInventory();
        int[] counts = new int[resolved.size()];
        boolean foreignSlots = false;
        for (Slot slot : screen.getMenu().slots) {
            if (slot.container == ownInventory) continue;
            foreignSlots = true;
            ItemStack stack = slot.getItem();
            if (stack.isEmpty()) continue;
            for (int i = 0; i < resolved.size(); i++) {
                if (resolved.get(i).items().contains(stack.getItem())) {
                    counts[i] += stack.getCount();   // Stacks werden addiert
                }
            }
        }
        if (!foreignSlots) return;

        List<Row> rows = new ArrayList<>();
        for (int i = 0; i < resolved.size(); i++) {
            if (counts[i] == 0 && cfg.zeroMode == InvseePanelConfig.ZeroMode.HIDE) continue;
            rows.add(new Row(resolved.get(i), counts[i]));
        }

        Font font = mc.font;
        String title = "Inventar-Info";
        int contentW = font.width(title);
        for (Row r : rows) {
            contentW = Math.max(contentW, ICON + 4 + font.width(text(r)));
        }
        if (rows.isEmpty()) contentW = Math.max(contentW, font.width("Keine Items"));

        int w = PAD + contentW + PAD;
        int h = PAD + TITLE_H + Math.max(rows.size(), 1) * ROW_H + PAD - 2;

        // Rechts neben das Fenster; passt es nicht auf den Bildschirm, links daneben
        int x = left + imgW + cfg.panelOffsetX;
        if (x + w > screen.width) x = left - w - cfg.panelOffsetX;
        if (x < 0) x = 0;
        int y = Math.max(0, top + cfg.panelOffsetY);

        // Halbtransparenter dunkler Hintergrund + duenner Rand
        int alpha = Math.max(0, Math.min(255, cfg.backgroundAlpha));
        g.fill(x, y, x + w, y + h, (alpha << 24));
        int border = 0x40FFFFFF;
        g.fill(x, y, x + w, y + 1, border);
        g.fill(x, y + h - 1, x + w, y + h, border);
        g.fill(x, y, x + 1, y + h, border);
        g.fill(x + w - 1, y, x + w, y + h, border);

        g.drawString(font, title, x + PAD, y + PAD, COLOR_TITLE, true);

        int ry = y + PAD + TITLE_H;
        if (rows.isEmpty()) {
            g.drawString(font, "Keine Items", x + PAD, ry + 4, COLOR_TEXT_ZERO, true);
            return;
        }
        for (Row r : rows) {
            boolean zero = r.count() == 0;
            g.renderItem(r.entry().icon(), x + PAD, ry);
            g.drawString(font, text(r), x + PAD + ICON + 4, ry + 4, zero ? COLOR_TEXT_ZERO : COLOR_TEXT, true);
            ry += ROW_H;
        }
    }

    private static String text(Row r) {
        return r.entry().label() + " x" + r.count();
    }

    /** Wandelt die Item-ID-Strings der Config in Item-Objekte um (unbekannte IDs werden ignoriert). */
    private static List<Resolved> resolve(InvseePanelConfig cfg) {
        // Mapping ID-String -> Item ueber die Registry. Nutzt nur toString() der Registry-Keys,
        // damit der Code unabhaengig von Klassen-Umbenennungen (ResourceLocation/Identifier) bleibt.
        Map<String, Item> byId = new HashMap<>();
        for (Item item : BuiltInRegistries.ITEM) {
            byId.put(BuiltInRegistries.ITEM.getKey(item).toString(), item);
        }

        List<Resolved> out = new ArrayList<>();
        for (InvseePanelConfig.Entry e : cfg.entries) {
            if (e == null || e.items == null) continue;
            List<Item> items = new ArrayList<>();
            for (String id : e.items) {
                String key = id.contains(":") ? id : "minecraft:" + id;
                Item item = byId.get(key.toLowerCase(Locale.ROOT));
                if (item != null) items.add(item);
                else System.err.println("[invsee_panel] Unbekannte Item-ID in Config: " + id);
            }
            if (items.isEmpty()) continue;
            ItemStack icon = items.get(0).getDefaultInstance();
            String label = (e.label == null || e.label.isBlank()) ? icon.getHoverName().getString() : e.label;
            out.add(new Resolved(label, items, icon));
        }
        return out;
    }
}
