package de.invseepanel;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Config-Datei: .minecraft/config/invsee_panel.json
 * Wird beim Start geladen (bei Aenderungen Spiel neu starten). Fehlt sie, wird sie mit Standardwerten angelegt.
 */
public class InvseePanelConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public enum ZeroMode { DIM, HIDE }
    public enum Detection { COMMAND_OR_TITLE, ANY_CONTAINER }

    public static class Entry {
        /** Anzeigename im Panel, z. B. "Totem". Leer = Vanilla-Itemname des ersten Items. */
        public String label;
        /** Item-IDs; die Anzahlen aller Items werden addiert (z. B. Golden Apple + Enchanted). Das erste Item liefert das Icon. */
        public List<String> items;

        public Entry(String label, List<String> items) {
            this.label = label;
            this.items = items;
        }
    }

    /** DIM = Zeile mit 0 ausgegraut, HIDE = Zeile mit 0 ausblenden. */
    public ZeroMode zeroMode = ZeroMode.DIM;

    /**
     * COMMAND_OR_TITLE = nur bei /invsee (Befehl erkannt ODER Fenstertitel enthaelt einen Online-Spielernamen).
     * ANY_CONTAINER   = bei jedem Container mit fremden Slots (auch Kisten) - zum Testen.
     */
    public Detection detection = Detection.COMMAND_OR_TITLE;

    /** Befehle (ohne "/"), die als Inventar-Ansicht gelten. */
    public List<String> commandNames = new ArrayList<>(List.of("invsee", "openinv", "oi", "inv"));

    /** So lange nach dem Befehl (ms) wird ein neu geoeffneter Container als /invsee gewertet. */
    public int commandWindowMs = 5000;

    /** Abstand des Panels zum Container-Fenster und vertikaler Versatz (in GUI-Pixeln). */
    public int panelOffsetX = 4;
    public int panelOffsetY = 0;

    /** Deckkraft des dunklen Hintergrunds, 0-255. */
    public int backgroundAlpha = 160;

    public List<Entry> entries = new ArrayList<>(List.of(
            new Entry("Totem", List.of("minecraft:totem_of_undying")),
            new Entry("Crystal", List.of("minecraft:end_crystal")),
            new Entry("Mace", List.of("minecraft:mace")),
            new Entry("Gold Apple", List.of("minecraft:golden_apple", "minecraft:enchanted_golden_apple")),
            new Entry("Pearl", List.of("minecraft:ender_pearl")),
            new Entry("Elytra", List.of("minecraft:elytra")),
            new Entry("Wind Charge", List.of("minecraft:wind_charge")),
            new Entry("Firework", List.of("minecraft:firework_rocket"))
    ));

    private static InvseePanelConfig instance = new InvseePanelConfig();

    public static InvseePanelConfig get() {
        return instance;
    }

    public static void load() {
        Path path = FabricLoader.getInstance().getConfigDir().resolve("invsee_panel.json");
        if (Files.exists(path)) {
            try (Reader reader = Files.newBufferedReader(path)) {
                InvseePanelConfig loaded = GSON.fromJson(reader, InvseePanelConfig.class);
                if (loaded != null) {
                    if (loaded.entries == null) loaded.entries = new ArrayList<>();
                    if (loaded.commandNames == null) loaded.commandNames = new ArrayList<>();
                    if (loaded.zeroMode == null) loaded.zeroMode = ZeroMode.DIM;
                    if (loaded.detection == null) loaded.detection = Detection.COMMAND_OR_TITLE;
                    instance = loaded;
                    return;
                }
            } catch (Exception e) {
                System.err.println("[invsee_panel] Config konnte nicht gelesen werden, nutze Standardwerte: " + e);
            }
        }
        // Datei fehlt oder war kaputt: Standardwerte schreiben
        try {
            Files.createDirectories(path.getParent());
        } catch (IOException ignored) { }
        try (Writer writer = Files.newBufferedWriter(path)) {
            GSON.toJson(instance, writer);
        } catch (IOException e) {
            System.err.println("[invsee_panel] Config konnte nicht geschrieben werden: " + e);
        }
    }
}
