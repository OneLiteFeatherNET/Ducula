# Region Visualisierungs-Protokoll
## Minestom Server ↔ Fabric Mod

---

## Übersicht

Der Server sendet Regionsdaten **einmalig** an Clients mit installierter Mod.
Der Client berechnet die Linien-Geometrie **einmalig beim Empfang** und cached sie.
Bei jedem Frame-Render wird nur der fertige Vertex-Buffer gezeichnet — **kein Recalculation, kein Tick-Overhead**.

```
Minestom Server                     Fabric Client
      │                                   │
      │  ←── HELLO (C→S) ─────────────── │  (nach Login)
      │  ──── HELLO_ACK (S→C) ─────────→ │  (Mod bestätigt)
      │                                   │
      │  ──── REGION_BATCH (S→C) ───────→ │  (Raum + alle Subregionen)
      │                                   │
      │  ──── REGION_ADD (S→C) ─────────→ │  (einzelne Subregion hinzugefügt)
      │  ──── REGION_UPDATE (S→C) ──────→ │  (Region geändert)
      │  ──── REGION_REMOVE (S→C) ──────→ │  (Region entfernt)
      │  ──── REGIONS_CLEAR (S→C) ──────→ │  (Raum-Wechsel)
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

> [!IMPORTANT]
> Die Channel-Namen müssen auf **beiden** Seiten identisch sein.
> Minecraft verwaltet Plugin-Message-Channels intern über `minecraft:register`.

---

## Handshake — Mod-Erkennung

Da nicht jeder Spieler die Mod installiert hat, **muss** der Server wissen
ob ein Client die Mod besitzt. Dafür gibt es einen bidirektionalen Handshake.

### Ablauf

```
Client JOIN
    │
    ├─ Hat Mod? ──JA──→ C→S: HELLO { version, capabilities }
    │                        S→C: HELLO_ACK { status, serverVersion }
    │                        Server markiert Spieler als "mod_present"
    │
    └─ Hat Mod? ──NEIN─→ (nichts, Timeout nach 2s)
                          Server markiert Spieler als "vanilla"
                          Kein weiteres Protokoll wird genutzt
```

> [!NOTE]
> Der Server wartet nach dem Login **maximal 2 Sekunden** auf ein `HELLO`.
> Kommt keins, gilt der Spieler als Vanilla-Client. Dies verhindert,
> dass der Server Region-Daten in den Void schickt.

### HELLO `(Client → Server)`

| Feld | Typ | Beschreibung |
|---|---|---|
| `packetType` | `byte` | Immer `0x00` |
| `protocolVersion` | `varint` | Mod-Protokollversion (z.B. `1`) |
| `modVersion` | `string` | Lesbare Mod-Version (`"1.0.3"`) |
| `capabilities` | `varint` | Bitmask (siehe unten) |

**Capability-Bits:**

| Bit | Name | Bedeutung |
|---|---|---|
| `0x01` | `LINES` | Client rendert Linien via WorldRenderer (einzige unterstützte Methode) |

### HELLO_ACK `(Server → Client)`

| Feld | Typ | Beschreibung |
|---|---|---|
| `packetType` | `byte` | Immer `0x01` |
| `status` | `byte` | `0x00` = OK, `0x01` = Version veraltet, `0x02` = abgelehnt |
| `serverProtocolVersion` | `varint` | Server-Protokollversion |
| `acceptedCapabilities` | `varint` | Immer `0x01` (LINES) |
| `message` | `string` | Optionale Nachricht (z.B. Warnung bei veralteter Version) |

> [!WARNING]
> Bei `status = 0x02` (abgelehnt) sendet der Server **keine** Regionsdaten.
> Der Client sollte in diesem Fall eine Warnung anzeigen.

---

## Paket-Typen

| Byte | Name | Richtung | Beschreibung |
|---|---|---|---|
| `0x00` | `HELLO` | C → S | Mod-Handshake |
| `0x01` | `HELLO_ACK` | S → C | Server-Antwort |
| `0x10` | `REGION_ADD` | S → C | Region hinzufügen oder ersetzen |
| `0x11` | `REGION_REMOVE` | S → C | Region entfernen |
| `0x12` | `REGION_UPDATE_META` | S → C | Reserviert, wird aktuell weder gesendet noch empfangen |
| `0x13` | `REGIONS_CLEAR` | S → C | Alle Regionen löschen |
| `0x14` | `REGION_BATCH` | S → C | Mehrere Regionen auf einmal |

---

## Regions-Hierarchie

Der Spieler befindet sich immer in genau **einem Raum** (`parentId = null`).
Innerhalb dieses Raums gibt es beliebig viele **Subregionen** (`parentId = Raum-UUID`).

```
Raum A  (UUID: aaaa, parentId: null)
├── Subregion 1  (UUID: bbbb, parentId: aaaa)
├── Subregion 2  (UUID: cccc, parentId: aaaa)
└── Subregion 3  (UUID: dddd, parentId: aaaa)

Raum B  (UUID: eeee, parentId: null)
└── Subregion 1  (UUID: ffff, parentId: eeee)
```

> [!NOTE]
> Der Client kennt zu jedem Zeitpunkt nur den **aktuellen Raum** und dessen
> Subregionen. Bei einem Raum-Wechsel sendet der Server `REGIONS_CLEAR`
> gefolgt von einem `REGION_BATCH` mit dem neuen Raum und seinen Subregionen.

---

## Shape-Typen

| Byte | Name | Punkte | Beschreibung | Linien-Output |
|---|---|---|---|---|
| `0x01` | `AABB` | 2 | min + max Punkt | 12 Kanten einer Box |
| `0x02` | `POLYGON` | N | Grundfläche (XZ), Y-extrudiert | Untere + obere Kontur + Vertikale |
| `0x03` | `CYLINDER` | 1 + Meta | Center, Radius + Höhe im Meta | Approximierter Kreis oben + unten |
| `0x04` | `SPHERE` | 1 + Meta | Center, Radius im Meta | 3 Kreisringe (X/Y/Z-Achse) |
| `0x05` | `POINT` | 1 | Einzelner Punkt | Kleines Kreuz / Marker |
| `0x06` | `CUSTOM` | N | Freie Punkte | Sequenziell verbunden |

> [!TIP]
> Der Client berechnet die Linien-Vertices **einmalig** beim `REGION_ADD`-Empfang
> und speichert sie in einem `VertexBuffer`. Der WorldRenderer zeichnet diesen
> Buffer jeden Frame — **O(1) pro Frame, unabhängig von der Region-Komplexität**.

---

## Paket-Struktur: `REGION_ADD` (`0x10`)

```
┌─────────────────────────────────────────────────────────┐
│ packetType     │ byte     │ 0x10                        │
│ regionId       │ UUID     │ 16 bytes                    │
│ hasParent      │ byte     │ 0x00 = Raum, 0x01 = Subregion│
│ parentId       │ UUID     │ 16 bytes — nur wenn hasParent = 0x01 │
│ shapeType      │ byte     │ siehe Shape-Typen           │
│ flags          │ byte     │ Bitmask (s.u.)              │
│ color          │ int      │ ARGB (0xFFRRGGBB)           │
│ pointCount     │ varint   │ Anzahl Punkte               │
│ points[]       │ float[]  │ pointCount × (x,y,z)       │
│ metaLength     │ varint   │ 0 wenn kein Metadata        │
│ metadata       │ bytes    │ metaLength bytes            │
└─────────────────────────────────────────────────────────┘
```

**Flags-Bits:**

| Bit | Bedeutung |
|---|---|
| `0x01` | Region wird hervorgehoben, z. B. der Raum, in dem der Spieler steht |
| `0x02` | Region ist temporär (Setup-Modus) |
| `0x04` | Region hat Label (Name im Metadata) |
| `0x08` | Region ist deaktiviert (grau darstellen) |
| `0x10` | Nur Kanten und leichte Seitenwände, ohne Boden- und Deckelfläche |

---

## VertexBuffer-Strategie

Es gibt zwei Ansätze — beide werden offen gehalten:

### Strategie A — Ein Buffer pro Region

```
RegionStore
├── aaaa → VertexBuffer (Raum A Linien)
├── bbbb → VertexBuffer (Subregion 1 Linien)
└── cccc → VertexBuffer (Subregion 2 Linien)
```

| Vorteil | Nachteil |
|---|---|
| Einzelne Regionen ein-/ausblendbar | Mehr Draw-Calls |
| Nur geänderte Region neu bauen | Mehr GPU-State-Wechsel |
| Subregion highlighten ohne Neubau | — |

### Strategie B — Ein Buffer pro Raum

```
RegionStore
└── aaaa (Raum) → VertexBuffer (Raum + alle Subregionen zusammen)
```

| Vorteil | Nachteil |
|---|---|
| Nur 1 Draw-Call pro Raum | Einzelne Subregion highlighten → ganzen Buffer neu bauen |
| Minimaler GPU-Overhead | — |

> [!TIP]
> **Empfehlung zum Ausprobieren**: Start mit Strategie A (einfacher zu implementieren).
> Wenn viele Subregionen zu spürbaren Frame-Drops führen, zu Strategie B wechseln.
> Da `parentId` im Protokoll vorhanden ist, kann der Client die Strategie
> **ohne Protokolländerung** intern umschalten.

---

## Paket-Struktur: `REGION_BATCH` (`0x14`)

Wird beim **initialen Laden** genutzt um alle Regionen in einem Paket zu senden.

```
┌──────────────────────────────────────────────┐
│ packetType   │ byte    │ 0x14               │
│ regionCount  │ varint  │ Anzahl Regionen    │
│ regions[]    │         │ N × REGION_ADD     │
│              │         │ (ohne packetType)  │
└──────────────────────────────────────────────┘
```

> [!NOTE]
> Jeder Eintrag in `regions[]` entspricht der `REGION_ADD`-Struktur,
> **ohne** das führende `packetType`-Byte.

---

## Paket-Struktur: `REGION_REMOVE` (`0x11`)

```
┌──────────────────────────────────┐
│ packetType │ byte │ 0x11        │
│ regionId   │ UUID │ 16 bytes    │
└──────────────────────────────────┘
```

---

## Paket-Struktur: `REGIONS_CLEAR` (`0x13`)

```
┌───────────────────────────────────────────────┐
│ packetType │ byte   │ 0x13                   │
│ scope      │ byte   │ 0x00 = alles löschen   │
│            │        │ 0x01 = nur Dimension   │
│ dimension  │ string │ immer vorhanden, leer bei scope=0x00 │
└───────────────────────────────────────────────┘
```

> [!NOTE]
> `dimension` wird immer als String geschrieben, ohne vorangestelltes Präsenz-Byte.
> Bei `scope=0x00` ist der String leer.

---

## Wann werden Daten gesendet?

| Event | Aktion |
|---|---|
| Spieler-Login → HELLO empfangen | `REGION_BATCH` mit allen Regionen der aktuellen Dimension |
| Spieler wechselt Dimension | `REGIONS_CLEAR` (scope=Dimension), dann neues `REGION_BATCH` |
| Region wird hinzugefügt | `REGION_ADD` an alle Spieler mit Mod in dieser Dimension |
| Region wird geändert | `REGION_ADD` (gleiche UUID = Update/Replace) |
| Region wird gelöscht | `REGION_REMOVE` |
| Spieler ohne Mod | **Nichts** — kein einziges Paket |

---

## Server-seitige Verwaltung (Minestom)

```java
public class ModClientRegistry {

    // Spieler die die Mod haben
    private final Set<UUID> modPlayers = ConcurrentHashMap.newKeySet();

    // Capabilities pro Spieler
    private final Map<UUID, Integer> capabilities = new ConcurrentHashMap<>();

    public void onHelloReceived(Player player, int version, int caps) {
        if (version < MIN_PROTOCOL_VERSION) {
            sendHelloAck(player, (byte) 0x01, "Mod veraltet, bitte updaten");
            return;
        }
        modPlayers.add(player.getUuid());
        capabilities.put(player.getUuid(), caps);
        sendHelloAck(player, (byte) 0x00, "");
        sendInitialRegions(player); // Alle Regionen schicken
    }

    public void onPlayerLeave(Player player) {
        modPlayers.remove(player.getUuid());
        capabilities.remove(player.getUuid());
    }

    public boolean hasMod(Player player) {
        return modPlayers.contains(player.getUuid());
    }

    public void broadcastToModPlayers(Region region) {
        for (UUID id : modPlayers) {
            Player p = MinecraftServer.getConnectionManager().getOnlinePlayerByUuid(id);
            if (p != null) RegionPacket.sendAdd(p, region);
        }
    }
}
```

---

## Client-seitige Verwaltung (Fabric)

```java
// Bei Mod-Initialisierung: Channel registrieren
ClientPlayNetworking.registerGlobalReceiver(
    new Identifier("mygame", "regions"),
    (client, handler, buf, responseSender) -> {
        byte type = buf.readByte();
        client.execute(() -> { // Auf Main-Thread
            switch (type) {
                case 0x01 -> handleHelloAck(buf);
                case 0x10 -> RegionStore.addAndBuild(RegionPacket.readAdd(buf));  // Linien einmalig berechnen
                case 0x11 -> RegionStore.remove(buf.readUUID());
                case 0x13 -> RegionStore.clear(buf);
                case 0x14 -> RegionPacket.readBatch(buf).forEach(RegionStore::addAndBuild);
            }
        });
    }
);

// HELLO direkt nach Login senden
ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
    PacketByteBuf buf = PacketByteBufs.create();
    buf.writeByte(0x00);                    // HELLO
    buf.writeVarInt(PROTOCOL_VERSION);      // z.B. 1
    buf.writeString(MOD_VERSION);           // z.B. "1.0.3"
    buf.writeVarInt(0x01);                  // nur LINES
    ClientPlayNetworking.send(new Identifier("mygame", "regions"), buf);
});
```

---

## Protokoll-Versionen

| Version | Änderung |
|---|---|
| `1` | Initiale Version — HELLO, REGION_ADD/REMOVE/CLEAR/BATCH |

> [!TIP]
> Die Protokollversion ist **unabhängig** von der Mod-Version.
> Eine neue Mod-Version kann dasselbe Protokoll sprechen.
> Nur bei Breaking Changes die Protokollversion erhöhen.

---

## Sicherheit & Edge Cases

- **Replay-Schutz**: Der Server akzeptiert `HELLO` nur **einmal** pro Session. Doppeltes HELLO wird ignoriert.
- **Vanilla-Spieler**: Erhalten **niemals** Custom-Payload-Pakete auf diesem Channel.
- **Timeout**: Server wartet max. 2 Sekunden auf HELLO nach Login-Event.
- **Reconnect**: Bei Reconnect gilt der Handshake als neu — HELLO muss erneut gesendet werden.
- **Große Welten**: Bei sehr vielen Regionen (>500) sollte `REGION_BATCH` in **mehrere Pakete** aufgeteilt werden um das Minecraft-Payload-Limit (32KB) nicht zu überschreiten.
