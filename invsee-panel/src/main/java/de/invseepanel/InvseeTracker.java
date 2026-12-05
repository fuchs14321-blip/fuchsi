package de.invseepanel;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.multiplayer.ClientPacketListener;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Entscheidet, ob ein geoeffneter Container-Screen ein per /invsee geoeffnetes Fremdinventar ist.
 * Zwei unabhaengige Signale:
 *  1) Du hast kurz vorher /invsee (o. ae.) eingegeben und danach ging ein Container auf.
 *  2) Der Fenstertitel enthaelt den Namen eines Spielers, der gerade online ist.
 */
public final class InvseeTracker {
    private static final Pattern NAME_TOKEN = Pattern.compile("[A-Za-z0-9_]{3,16}");

    private static long lastCommandMs = 0;
    private static int trackedContainerId = -1;

    private InvseeTracker() {}

    /** Aufgerufen, bevor ein Befehl gesendet wird (ohne fuehrendes "/"). */
    public static void onCommand(String command) {
        String first = command.trim().split("\\s+")[0].toLowerCase(Locale.ROOT);
        int colon = first.indexOf(':');            // "essentials:invsee" -> "invsee"
        if (colon >= 0) first = first.substring(colon + 1);
        if (InvseePanelConfig.get().commandNames.stream().anyMatch(n -> n.equalsIgnoreCase(first))) {
            lastCommandMs = System.currentTimeMillis();
        }
    }

    /** Aufgerufen, wenn ein Screen initialisiert wird (auch bei Fenster-Resize). */
    public static void onScreenInit(Screen screen) {
        if (!(screen instanceof AbstractContainerScreen<?> acs)) return;
        int id = acs.getMenu().containerId;
        boolean withinWindow = System.currentTimeMillis() - lastCommandMs <= InvseePanelConfig.get().commandWindowMs;
        if (withinWindow) {
            trackedContainerId = id;
            lastCommandMs = 0;                     // Fenster verbrauchen: ein Befehl markiert genau einen Container
        } else if (id != trackedContainerId) {
            trackedContainerId = -1;               // anderer Container ohne Befehl -> nicht invsee
        }
    }

    public static boolean isInvsee(AbstractContainerScreen<?> screen) {
        // Eigenes Inventar und Creative-Inventar sind nie ein Fremdinventar
        if (screen instanceof InventoryScreen || screen instanceof CreativeModeInventoryScreen) return false;

        InvseePanelConfig cfg = InvseePanelConfig.get();
        if (cfg.detection == InvseePanelConfig.Detection.ANY_CONTAINER) return true;

        if (trackedContainerId != -1 && screen.getMenu().containerId == trackedContainerId) return true;
        return titleContainsOnlinePlayer(screen);
    }

    private static boolean titleContainsOnlinePlayer(Screen screen) {
        Minecraft mc = Minecraft.getInstance();
        ClientPacketListener connection = mc.getConnection();
        if (connection == null || mc.player == null) return false;

        String own = mc.player.getName().getString();
        Matcher m = NAME_TOKEN.matcher(screen.getTitle().getString());
        while (m.find()) {
            String token = m.group();
            if (!token.equalsIgnoreCase(own) && connection.getPlayerInfo(token) != null) return true;
        }
        return false;
    }
}
