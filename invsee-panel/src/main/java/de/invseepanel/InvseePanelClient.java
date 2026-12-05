package de.invseepanel;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;

/** Client-Einstiegspunkt: laedt die Config und registriert die Erkennung von /invsee. */
public class InvseePanelClient implements ClientModInitializer {
    public static final String MOD_ID = "invsee_panel";

    @Override
    public void onInitializeClient() {
        InvseePanelConfig.load();

        // Merkt sich, wann du zuletzt /invsee (oder einen Alias) eingegeben hast.
        ClientSendMessageEvents.COMMAND.register(InvseeTracker::onCommand);

        // Wenn kurz nach dem Befehl ein Container-Screen aufgeht, gehoert er zu /invsee.
        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> InvseeTracker.onScreenInit(screen));
    }
}
