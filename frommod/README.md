# FROM Mod - Minecraft 1.20.1 Forge Mod

A Minecraft mod inspired by the TV series **FROM**.
Face terrifying creatures of the night, survive, and uncover the dark mystery.

---

## 🧟 Creatures

| Entity | Health | Damage | Special |
|--------|--------|--------|---------|
| **The Creature** | 40 HP | 6 dmg | Screams (Slowness + Darkness), flees light, enrages at low HP |
| **The Watcher** | 25 HP | 5 dmg | Stares at players, causes Nausea, attacks after 5s of staring |
| **Wraith** | 30 HP | 8 dmg | Dashes at players, turns invisible when hurt |
| **Mimic** | 35 HP | 7 dmg | Disguises as villager, reveals when you get close or attack it |
| **The Abomination** | 300 HP | 14 dmg | Boss with boss bar, 3 phases, spawns minions, ground smash |
| **Colony Survivor** | 20 HP | — | Friendly NPC with cryptic dialogue |

## ⚔️ Items

| Item | Description |
|------|-------------|
| **Boyd's Axe** | Heavy dark iron axe, high damage |
| **Colony Machete** | Fast sword for quick combat |
| **Talisman Staff** | Right-click to repel and damage nearby monsters |
| **Colony Rifle** | Powerful ranged weapon using arrows |
| **Colony Crossbow** | Standard crossbow variant |
| **Talismanic Ward** | Right-click to blast away all nearby creatures |
| **Colony Radio** | Receive cryptic colony broadcasts |
| **Dark Iron Armor** | Full armor set, strong protection |
| **Survivor Vest** | Lighter chest armor |

---

## 🔧 How to Build and Install

### Prerequisites
- **Java JDK 17** — [Download here](https://adoptium.net/)
- **Minecraft Forge 1.20.1** MDK — [Download here](https://files.minecraftforge.net/)

### Steps

1. **Download Forge MDK** for 1.20.1 and extract it somewhere
2. **Copy this mod's files** into the MDK folder (replace the existing `src/` folder and `build.gradle`)
3. **Open a terminal** in the MDK folder
4. **Run:** `./gradlew build` (Mac/Linux) or `gradlew.bat build` (Windows)
5. **Wait** — this downloads Minecraft and compiles. Takes 5-15 minutes the first time.
6. **Find the compiled mod** at: `build/libs/frommod-1.0.0.jar`
7. **Copy the `.jar`** into your Minecraft `mods/` folder
8. **Launch Minecraft** with Forge 1.20.1 profile

### Quick test in dev environment
`./gradlew runClient` — launches Minecraft with the mod already loaded

---

## 📁 Project Structure

```
frommod/
├── build.gradle
├── settings.gradle
├── gradle.properties
└── src/main/
    ├── java/com/frommod/frommod/
    │   ├── FROMmod.java              ← Main mod class
    │   ├── entity/
    │   │   ├── CreatureEntity.java
    │   │   ├── WatcherEntity.java
    │   │   ├── WraithEntity.java
    │   │   ├── MimicEntity.java
    │   │   ├── AbominationEntity.java
    │   │   └── SurvivorNPCEntity.java
    │   ├── init/
    │   │   ├── ModEntityTypes.java
    │   │   ├── ModItems.java
    │   │   ├── ModBlocks.java
    │   │   ├── ModSounds.java
    │   │   ├── ModToolTiers.java
    │   │   └── ModArmorMaterials.java
    │   ├── item/
    │   │   ├── TalismanStaffItem.java
    │   │   ├── ColonyRifleItem.java
    │   │   ├── TalismanicWardItem.java
    │   │   └── ColonyRadioItem.java
    │   └── event/
    │       ├── ModEvents.java        ← Attribute + spawn registration
    │       └── ClientSetup.java     ← Renderer registration
    └── resources/
        ├── META-INF/mods.toml
        ├── pack.mcmeta
        └── assets/frommod/
            ├── lang/en_us.json
            └── sounds.json
```

---

## ⚠️ Notes

- Entities currently use **zombie/villager models** as placeholders. To add custom models, create `.json` model files in `assets/frommod/models/entity/` and write custom `EntityRenderer` classes.
- The Abomination is summoned via `/summon frommod:abomination` — it does not spawn naturally yet.
- Custom sounds (`creature_scream`, `wraith_dash`) are registered but have no audio files yet — add `.ogg` files to `assets/frommod/sounds/`.
