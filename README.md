# UselessBackpacks (`uselessbackpack`)

An unofficial, standalone fork of **Useful Backpacks** for **Minecraft Forge 1.12.2**.

> **Fork Notice:** This project is an independent, unofficial fork of [MC-U-Team/Useful-Backpacks](https://github.com/MC-U-Team/Useful-Backpacks) (`1.12.2` branch), licensed under the **Apache License 2.0**. It is not affiliated with or endorsed by U-Team / HyCraftHD. It keeps the original `usefulbackpacks` mod ID, item registry name (`usefulbackpacks:backpack`), metadata, and NBT format so it works as a drop-in replacement for existing 1.12.2 worlds and modpacks.

- **Source Code & Releases:** [GitHub (X4yii/UselessBackpacks)](https://github.com/X4yii/UselessBackpacks)

---

## Features & Improvements

- **Standalone (No U Team Core):** Completely removes the `u_team_core` dependency using native Forge 1.12.2 APIs.
- **Decoupled Backpack Slot (Bubbles & Legacy Baubles):**
  - **Bubbles (modern Curios-like fork):** Registers a native `usefulbackpacks:backpack` slot type with its own icon directly inside Bubbles' scrollable side panel (`autoGrantBubblesSlot = true` grants 1 slot automatically).
  - **Legacy Baubles (1.5.2 / Baubles-LTS):** Adds a dedicated backpack slot directly to the right of the Offhand slot inside `GuiPlayerExpanded` backed by a Forge player capability — without occupying the `BODY` slot.
  - Supports left-click equip/swap, Shift-click unequip, right-click open, hover tooltip preview, `keepInventory` / grave-mod safe death drops (compatible with OpenBlocks Graves), multiplayer sync, and optional rendering on the player's back.
  - Extensible `IBackpackSlotProvider` / `BackpackSlotManager` architecture for future accessory mods.
- **Open Backpack Keybind:**
  - Configurable keybind (default: `F4`, avoiding conflict with Baubles/Bubbles' `B` key) with priority search: `Dedicated Slot (Bubbles / Legacy Baubles) -> Main Hand -> Offhand -> Hotbar -> Main Inventory`.
- **Inventory Tooltip Preview:**
  - Visual grid tooltip (compact or full backpack layout) and text-list modes, requiring **Shift** by default (`tooltipRequireShift = true`), with safe handling when server NBT sync is disabled (`shareAllNBTData = false`).
- **Bug Fixes & Performance:**
  - **Dirty-flag NBT persistence:** Only writes backpack contents to NBT when modified instead of serializing every tick (20x/sec).
  - **Anti-dupe & slot locking:** Locks the exact source slot (`MAIN_HAND`, `OFF_HAND`, `INVENTORY`, `BAUBLE`, `DEDICATED_SLOT`) and enforces `isItemValid` on Shift-Click (`transferStackInSlot`).
  - **Nesting depth & item blacklist:** Configurable `maxNestingDepth` (default `3`) and `itemBlacklist` (`modid:item` or `modid:item@meta`).
  - **Cauldron dye washing:** Right-click a filled cauldron to wash dye off a backpack.
  - **GUI & Recipe fixes:** Displays custom anvil names in the GUI, resets OpenGL color/alpha/blend state, fixes dye recipe edge cases (no `parallelStream`, no black-dye division by zero, rejects >1 backpack in dye grid), supports OreDictionary wool/leather/string, and registers recipes via `RegistryEvent.Register<IRecipe>`.
- **Mod Integrations (All Optional):**
  - **Baubles:** Dedicated backpack slot + back renderer.
  - **JEI / HEI:** Per-color subtype interpreter (`meta:color`), explicit wool-colored & dye recipes for all 16 colors and 3 sizes, and `IAdvancedGuiHandler`.
  - **Inventory Bogo Sorter:** Registered slot group with exact backpack row widths (5, 9, 13).
  - **Inventory Tweaks:** Fixed off-by-one hotbar section bug (`size - 9`).
  - **CraftTweaker / GroovyScript:** Standard `RegistryEvent.Register<IRecipe>` registration with stable registry names.

---

## Configuration

Configs are generated under `config/uselessbackpacks.cfg` and support live in-game updates via Mod Options:

- **Common:** `allowStackingBackpacks`, `maxNestingDepth`, `itemBlacklist`, `allowOpenFromInventory`, `allowCauldronWashing`, `enableDedicatedSlot`, `allowBaublesBodySlot`, `autoGrantBubblesSlot`
- **Client:** `tooltipMode` (`VISUAL`, `TEXT`, `NONE`), `tooltipRequireShift`, `tooltipCompactMode`, `tooltipMaxTextLines`, `respectOtherTooltipMods`, `renderBackpackOnBack`, `baublesSlotOffsetX`, `baublesSlotOffsetY`
- **Server:** `shareAllNBTData`



## License

Licensed under the **Apache License 2.0** (see [LICENSE](LICENSE) and [NOTICE](NOTICE)). Original item and GUI textures from Useful Backpacks are retained under Apache License 2.0.
