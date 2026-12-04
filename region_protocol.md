# Region Visualisierungs-Protokoll
## Minestom Server ↔ Fabric Mod

---

## Übersicht

Der Server sendet Regionsdaten nur an Clients mit installierter Mod. Der Client baut
daraus beim Empfang die Form der Region und zeichnet sie jeden Frame.

```
Minestom Server                     Fabric Client
      │                                   │
      │  ←── HELLO (C→S) ─────────────── │  (nach Login)
      │  ──── HELLO_ACK (S→C) ─────────→ │  (Mod bestätigt)
      │                                   │
      │  ──── REGION_BATCH (S→C) ───────→ │  (mehrere Regionen)
      │  ──── REGION_ADD (S→C) ─────────→ │  (Region hinzufügen oder ersetzen)
      │  ──── REGION_REMOVE (S→C) ──────→ │  (Region entfernen)
      │  ──── REGIONS_CLEAR (S→C) ──────→ │  (alle Regionen entfernen)
      │                                   │
      │  ←── REGION_SELECT (C→S) ─────── │  (Region ausgewählt)
      │                                   │
```

---

## Channels

Jeder Pakettyp hat einen eigenen Plugin-Message-Channel im Namespace `ducula`:

| Channel | Richtung | Paket |
|---|---|---|
| `ducula:handshake` | C → S | `HELLO` |
| `ducula:helloack` | S → C | `HELLO_ACK` |
| `ducula:region_add` | S → C | `REGION_ADD` |
| `ducula:region_remove` | S → C | `REGION_REMOVE` |
| `ducula:region_clear` | S → C | `REGIONS_CLEAR` |
| `ducula:region_batch` | S → C | `REGION_BATCH` |
| `ducula:region_select` | C → S | `REGION_SELECT` |

> [!IMPORTANT]
> Die Channel-Namen müssen auf **beiden** Seiten identisch sein.

Jedes Paket beginnt zusätzlich mit seinem `packetType`-Byte:

| Byte | Name | Richtung | Beschreibung |
|---|---|---|---|
| `0x00` | `HELLO` | C → S | Mod-Handshake |
| `0x01` | `HELLO_ACK` | S → C | Server-Antwort |
| `0x10` | `REGION_ADD` | S → C | Region hinzufügen oder ersetzen |
| `0x11` | `REGION_REMOVE` | S → C | Region entfernen |
| `0x12` | `REGION_UPDATE_META` | S → C | Reserviert, wird aktuell weder gesendet noch empfangen |
| `0x13` | `REGIONS_CLEAR` | S → C | Alle Regionen löschen |
| `0x14` | `REGION_BATCH` | S → C | Mehrere Regionen auf einmal |
| `0x20` | `REGION_SELECT` | C → S | Spieler hat eine Region ausgewählt |

---

## Handshake

Die Mod sendet direkt nach dem Login ein `HELLO`. Erst wenn der Server es lesen konnte
und die Version akzeptiert, gilt der Spieler als Mod-Spieler. Spieler ohne Mod senden
nichts und erhalten nie ein Paket auf diesen Channels. Einen Timeout gibt es nicht.

### HELLO `(Client → Server)`

| Feld | Typ | Beschreibung |
|---|---|---|
| `packetType` | `byte` | Immer `0x00` |
| `protocolVersion` | `varint` | Mod-Protokollversion (aktuell `1`) |
| `modVersion` | `string` | Lesbare Mod-Version (`"1.0.3"`) |
| `capabilities` | `byte` | Bitmask, aktuell nur `0x01` = `LINES` |

### HELLO_ACK `(Server → Client)`

| Feld | Typ | Beschreibung |
|---|---|---|
| `packetType` | `byte` | Immer `0x01` |
| `status` | `byte` | `0x00` = OK, `0x01` = Version veraltet, `0x02` = abgelehnt |
| `serverProtocolVersion` | `varint` | Server-Protokollversion |
| `message` | `string` | Optionale Nachricht, z. B. bei veralteter Version |

> [!NOTE]
> Nur bei `status = 0x00` sendet der Server Regionsdaten. Ein unlesbares `HELLO` wird
> ignoriert, ein danach folgendes gültiges `HELLO` wird noch akzeptiert. Nach dem ersten
> gelesenen `HELLO` ignoriert der Server alle weiteren der Session.

---

## Paket-Struktur: `REGION_ADD` (`0x10`)

Eine Region mit bereits bekannter `regionId` wird ersetzt.

```
┌──────────────────────────────────────────────────────────────┐
│ packetType │ byte    │ 0x10                                   │
│ regionId   │ UUID    │ 16 bytes                               │
│ hasParent  │ boolean │ 0x00 = keine Elternregion              │
│ parentId   │ UUID    │ 16 bytes, nur wenn hasParent = 0x01    │
│ shapeType  │ byte    │ siehe Shape-Typen                      │
│ flags      │ byte    │ Bitmask, siehe Flags                   │
│ color      │ int     │ ARGB (0xAARRGGBB)                      │
│ pointCount │ varint  │ Anzahl Punkte                          │
│ points[]   │ float[] │ pointCount × (x, y, z)                 │
│ metaLength │ varint  │ 0 wenn keine Metadaten                 │
│ metadata   │ bytes   │ metaLength bytes                       │
└──────────────────────────────────────────────────────────────┘
```

### Elternregion

Eine Region mit `parentId` ist ein Kind dieser Region:

- **Mitlöschen:** `REGION_REMOVE` entfernt die Region und alle ihre Kinder, auch deren Kinder.
  Ein `REGION_ADD` mit derselben ID ersetzt nur die Region selbst, die Kinder bleiben.
- **Hervorheben:** Ein Kind gilt als hervorgehoben, wenn es selbst `HIGHLIGHT` hat oder seine
  Elternregion hervorgehoben ist, und blendet zusammen mit ihr ein und aus.
- Ein Kind darf vor seiner Elternregion ankommen, z. B. weiter vorne im selben `REGION_BATCH`.

Der Server sendet Scares und Item-Spawns als Kinder ihres Raums. Floors, Räume, Türen und die
Positionen im Outside-Modus haben keine Elternregion, eine Tür gehört zu zwei Räumen.

### Shape-Typen

| Byte | Name | Punkte | Verwendung im Setup |
|---|---|---|---|
| `0x01` | `AABB` | 2 (min, max) | Türen, einzelne Eckpunkte der Zeichen-Vorschau |
| `0x02` | `POLYGON` | N | Floors und Räume: alle Ecken unten, dann alle Ecken oben |
| `0x03` | `CYLINDER` | – | Reserviert, die Mod zeichnet ihn als Box aus den ersten beiden Punkten |
| `0x04` | `SPHERE` | – | Reserviert, die Mod zeichnet sie als Box aus den ersten beiden Punkten |
| `0x05` | `POINT` | 1 | Scares und Item-Spawns im Room-Modus, als kleiner Würfel in der Blockmitte |
| `0x06` | `CUSTOM` | N | Linienzug der Zeichen-Vorschau, Punkte der Reihe nach verbunden |

> [!NOTE]
> Bei `AABB` ist die Obergrenze inklusiv: zwei gleiche Punkte ergeben einen Block.
> Bei `POLYGON` darf eine Ecke mehrfach im Umriss vorkommen, z. B. am Anfang einer Sackgasse wie einem Leiterschacht.
> Unbekannte Shape-Typen behandelt die Mod wie `AABB`.

### Flags

| Bit | Name | Bedeutung |
|---|---|---|
| `0x01` | `HIGHLIGHT` | Hervorgehoben, z. B. der Raum, in dem der Spieler steht, samt seinen Kindern |
| `0x02` | `TEMPORARY` | Temporär, z. B. die Zeichen-Vorschau |
| `0x04` | `LABELED` | `metadata` enthält den Namen als UTF-8 |
| `0x08` | `DISABLED` | Reserviert, wird aktuell nicht gesendet |
| `0x10` | `WALLS_ONLY` | Nur Kanten und leichte Seitenwände, ohne Boden- und Deckelfläche |
| `0x20` | `SELECTABLE` | Mit der Auswahl-Taste der Mod auswählbar, z. B. Marker und Türen |

---

## Paket-Struktur: `REGION_BATCH` (`0x14`)

```
┌──────────────────────────────────────────────┐
│ packetType   │ byte    │ 0x14               │
│ regionCount  │ varint  │ Anzahl Regionen    │
│ regions[]    │         │ N × REGION_ADD     │
│              │         │ (ohne packetType)  │
└──────────────────────────────────────────────┘
```

---

## Paket-Struktur: `REGION_REMOVE` (`0x11`)

```
┌──────────────────────────────────┐
│ packetType │ byte │ 0x11        │
│ regionId   │ UUID │ 16 bytes    │
└──────────────────────────────────┘
```

Die Mod entfernt auch alle Kinder der Region (siehe Elternregion).

---

## Paket-Struktur: `REGIONS_CLEAR` (`0x13`)

```
┌────────────────────────────────────────────────────────────┐
│ packetType │ byte   │ 0x13                                 │
│ scope      │ byte   │ 0x00 = alles löschen                 │
│            │        │ 0x01 = nur Dimension                 │
│ dimension  │ string │ immer vorhanden, leer bei scope=0x00 │
└────────────────────────────────────────────────────────────┘
```

> [!NOTE]
> Der Server sendet nur `scope = 0x00`. Die Mod löscht unabhängig vom `scope` immer alle Regionen.

---

## Paket-Struktur: `REGION_SELECT` (`0x20`)

```
┌──────────────────────────────────┐
│ packetType │ byte │ 0x20        │
│ regionId   │ UUID │ 16 bytes    │
└──────────────────────────────────┘
```

Der Spieler drückt die Auswahl-Taste der Mod (standardmäßig `Entf`, in den Steuerungsoptionen
änderbar). Die Mod sucht entlang der Blickrichtung bis 20 Blöcke weit die nächste Region mit
`SELECTABLE` und sendet ihre ID. Blöcke dazwischen werden ignoriert. Trifft der Blick keine solche
Region, sendet die Mod nichts.

Was eine Auswahl bewirkt, entscheidet der Server. Im Setup öffnet sie den Lösch-Dialog:

| Region | Ansicht | Aktion |
|---|---|---|
| Tür | Layout und Room | Lösch-Dialog der Tür |
| Scare oder Item-Spawn | Room | Lösch-Dialog des Markers |
| Marvin oder ein Gate | Outside | Lösch-Dialog der Position |

Andere IDs, Regionen außerhalb der aktuellen Ansicht und Spieler ohne akzeptierte Mod ignoriert
der Server.

---

## Wann sendet der Server Daten?

| Event | Aktion |
|---|---|
| HELLO akzeptiert | `REGION_BATCH` mit den Regionen der aktuellen Ansicht und der Zeichen-Vorschau |
| Ansicht im Setup wechselt | `REGIONS_CLEAR`, dann `REGION_BATCH` der neuen Ansicht |
| Floor, Raum oder Tür hinzugefügt / geändert | `REGION_ADD` bzw. `REGION_BATCH` (gleiche ID ersetzt) |
| Floor, Raum oder Tür gelöscht | `REGION_REMOVE`, die Mod entfernt die Scares und Item-Spawns eines Raums mit |
| Scare oder Item-Spawn platziert / gelöscht | `REGION_ADD` bzw. `REGION_REMOVE`, nur im Room-Modus |
| Marvin oder ein Gate gesetzt / gelöscht, Schlüssel eines Gates geändert | `REGION_ADD` bzw. `REGION_REMOVE`, nur im Outside-Modus |
| Spieler betritt einen anderen Raum | `REGION_BATCH` mit altem und neuem Raum (`HIGHLIGHT` gewechselt) |
| Zeichen-Vorschau ändert sich | `REGION_REMOVE` der alten Vorschau, `REGION_BATCH` der neuen |

Die Region-IDs sind stabil (aus dem Namen der Region abgeleitet), damit der Server
Regionen gezielt ersetzen und entfernen kann.

---

## Protokoll-Versionen

| Version | Änderung |
|---|---|
| `1` | Initiale Version — HELLO, REGION_ADD/REMOVE/CLEAR/BATCH |

Die Protokollversion ist unabhängig von der Mod-Version und wird nur bei Breaking Changes erhöht.

---

## Edge Cases

- **Reconnect**: Der Handshake gilt als neu, die Mod sendet `HELLO` erneut und löscht beim Trennen alle Regionen.
- **Payload-Limit**: Sehr große `REGION_BATCH`-Pakete müssten aufgeteilt werden, um das Payload-Limit von Minecraft nicht zu überschreiten. Im Setup ist das bisher nicht nötig.
