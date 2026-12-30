# uselessbackpack

A standalone, unofficial fork of **Useful Backpacks** for **Minecraft Forge 1.12.2**, with no `u_team_core` dependency.

Drop-in compatible with the original mod: same mod ID (`usefulbackpacks`), item IDs, metadata, and NBT format. Forked from [MC-U-Team/Useful-Backpacks](https://github.com/MC-U-Team/Useful-Backpacks) under the Apache License 2.0; not affiliated with U-Team / HyCraftHD.

## Features

- Three backpack sizes (5x3, 9x6, 13x9) in 16 dye colors.
- Dedicated backpack slot when **Baubles** or **Bubbles** is installed: inside Bubbles' side panel, or next to the offhand in Baubles. Optional back rendering.
- **Shift + right-click** a backpack in main hand to equip it, swapping with the currently equipped backpack.
- **Right-click** a backpack in your inventory to open it directly, even while another backpack is open.
- **F4** (configurable) opens the first available backpack.
- Hover tooltips preview backpack contents (visual grid or text list, Shift by default).
- Configurable nesting depth and item blacklist, dirty-flag NBT saving, `keepInventory` and grave-mod safe drops.
- Optional integrations: JEI, Inventory Bogo Sorter, Inventory Tweaks.

## Configuration

`config/uselessbackpacks.cfg` (editable in-game via Mod Options):

- **Common:** `allowStackingBackpacks`, `maxNestingDepth`, `itemBlacklist`, `allowOpenFromInventory`, `enableDedicatedSlot`, `allowBaublesBodySlot`, `autoGrantBubblesSlot`, `shiftClickEquipBackpack`, `allowRightClickOpenFromInventory`
- **Client:** `tooltipMode` (`VISUAL`, `TEXT`, `NONE`), `tooltipRequireShift`, `tooltipCompactMode`, `tooltipMaxTextLines`, `renderBackpackOnBack`, `baublesSlotOffsetX`, `baublesSlotOffsetY`
- **Server:** `shareAllNBTData`

`allowBaublesBodySlot` only applies when `enableDedicatedSlot` is `false`.

## Building

JDK 21 is required to run Gradle 8.12.1; the mod compiles targeting Java 8 via Gradle's toolchain. Builds use a single worker and `runClient` is limited to 2 GB heap.

```bash
./gradlew build
./gradlew runClient
```

## License

Apache-2.0 (see [LICENSE](LICENSE) and [NOTICE](NOTICE)). Original textures from Useful Backpacks are retained under Apache-2.0.
