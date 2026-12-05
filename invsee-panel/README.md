# Invsee Panel (Fabric, Minecraft 1.21.11)

Client-Mod: Zeigt neben einem per `/invsee <Spieler>` geoeffneten Fremdinventar ein Panel mit den Anzahlen
von Totem, End Crystal, Mace, (Enchanted) Golden Apple, Ender Pearl, Elytra, Wind Charge, Firework Rocket.

Voraussetzungen im Spiel: Fabric Loader >= 0.18.1, Fabric API (1.21.11), Java 21.

## Jar bauen
**Variante A - GitHub Actions (ohne lokale Installation):** Ordner als neues GitHub-Repo hochladen,
Tab "Actions" -> Workflow "build" -> Artifact `invsee-panel-jar` herunterladen. Darin liegt `invsee-panel-1.0.0.jar`.

**Variante B - lokal:** JDK 21 + Gradle (9.x) installieren, im Projektordner `gradle build` ausfuehren.
Die Jar liegt danach in `build/libs/invsee-panel-1.0.0.jar` (NICHT die `-sources.jar`).

Datei in `.minecraft/mods/` kopieren (zusammen mit Fabric API).

## Config
`.minecraft/config/invsee_panel.json` (wird beim ersten Start erzeugt, Aenderungen -> Spiel neu starten):
- `zeroMode`: `DIM` (ausgegraut) oder `HIDE` (ausgeblendet) bei Anzahl 0
- `detection`: `COMMAND_OR_TITLE` (Standard) oder `ANY_CONTAINER` (Panel bei jedem Container, zum Testen)
- `commandNames`: Befehle, die als Inventar-Ansicht gelten
- `entries`: Item-Liste (`label` + `items` mit IDs wie `minecraft:mace`; mehrere IDs werden addiert)
- `panelOffsetX/Y`, `backgroundAlpha`, `commandWindowMs`

## Funktionsweise
- Mixin auf `AbstractContainerScreen#render` (TAIL) zeichnet das Panel.
- Gezaehlt werden alle Slots des Menues, die nicht zu deinem eigenen Inventar gehoeren, live pro Frame.
- Erkennung: eingegebener `/invsee`-Befehl + danach geoeffneter Container, oder Spielername im Fenstertitel.
- Keine Netzwerkpakete, keine Aenderung am Spielverhalten.
