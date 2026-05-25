# Project AlbuferaX
## Problembeschreibung
Bei der aktiven Geldanlage muss das Risiko einer Position begrenzt werden. Diese Berechnung übernimmt aktuell eine selbst gestaltete Excel-Datei für mich. Für das schnelle Trading unterwegs ist dies sehr unkomfortabel, da Excel auf dem Smartphone sehr nervig ist. Daher benötige ich eine Android App für mein Smartphone, die diese Berechnung übernimmt. 

## Kontext
Kaufabsicht einer Position (workflow):

Bei aktuellem Kurs wird vor Kauf ein Stop definiert. z.B. aktueller Kurs 50 -> individueller Stop: 40.

Es wird eine Depotgröße festgelegt z.B. 10000€
 
Es wird ein einzugehendes Depotrisiko in Prozent festgelegt z.B. 1% d.h. das risiko = 100€ bei depotgröße von 10000€

Aus aktuellem Kurs und individuellem Stop ergibt sich ein Delta, z.B. 50€ - 40€ = 10€.

Aus einzugehendem Depotrisiko und Delta ergit sich wieviele Anteile gekauft werden müssen, z.B. 100€ / 10€ = 10 Anteile.
 
## Scope

### Funktionale Anforderungen

Implementiere eine Android App, die diese Berechnung übernimmt. Es soll eine Eingabemöglichkeit für aktuellem Aktienkurs, individuellem Stop, Depotgröße und Depotrisiko geben. Als Ergebnis der Berechnung, soll die Anzahl der empfohlenen Anteile ausgegeben werden. 

Außerdem soll die Berechnung unter einem individuellen Namen abgespeichert werden können in eine Art Liste der bereits berechneten Anlagesituationen.

Getätigte und gespeicherte Berechnungen sollen mit Freunden geteilt werden können über die standardmäßige Android "teilen mit" funktion (z.B. WhatsApp, Mail, etc)

### Nicht-Funktionale Anforderungen

Die App soll architektonisch so aufgebaut sein, dass spätere Erweiterungen um andere Berechnungsmethoden einfach und menschenmöglich implementiert werden können.

Ich habe Android Studio auf meinem Rechner installiert. Ich möchte die App mit Android Studio testen und dann auch letztendlich auf mein Smartphone installieren. Ein Software-Projekt besteht bisher noch nicht. Erstelle das Projekt hier im AlbuferaX Ordner.

## Out-of-Scope


