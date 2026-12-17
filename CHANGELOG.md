# Changelog
All notable changes to this project will be documented in this file.

## [1.12.2-2.1.0] - 2026-12-16
### Fixed
 - **Grave mod duplication fix (OpenBlocks Graves, etc.):** Fixed equipped backpacks being both dropped on the ground and stored inside the grave upon death.
 - **Safe Baubles ↔ Bubbles migration:** Equipped backpacks and their contents are now preserved when switching between legacy Baubles and Bubbles (or returned to your inventory if both are removed).

### Added
 - **Native Bubbles support:** Adds a dedicated Backpack slot (with its own icon) directly inside Bubbles' scrollable side panel instead of next to the offhand.
 - **Config option to disable the dedicated slot (`enableDedicatedSlot`):** Lets you turn off the dedicated backpack slot in both Baubles and Bubbles. *(Singleplayer: if you disable it while wearing a backpack, exit and rejoin the world to recover it — no game restart needed.)*
 - **Modular slot support:** Decoupled the backpack slot system to easily support additional accessory mods in the future.

### Changed
 - **Default keybind changed from `B` to `F4`:** Avoids conflicting with Baubles/Bubbles' default `B` key. Keeps the full fallback priority (Dedicated Slot -> Hands -> Hotbar -> Inventory).

## [1.12.2-2.0.0] - 2026-12-04
### Added
 - **Standalone release:** Completely removed the `u_team_core` dependency by migrating all registries, creative tabs, colors, models, and GUI handling to native Forge 1.12.2 APIs.
 - **Dedicated Baubles backpack slot:** Added a Forge player capability (`IBackpackSlot`) rendered directly to the right of the Offhand slot inside Baubles' `GuiPlayerExpanded` (no Mixins required, works with Baubles 1.5.2 / Baubles-LTS / BaublesEX without occupying the `BODY` slot). Includes left-click equip/swap, Shift-click unequip, right-click open, hover tooltip, `keepInventory` / death drop support, multiplayer sync, and back rendering.
 - **Open backpack keybind:** Added configurable keybinding (default `B`) opening backpacks with priority `Dedicated Slot -> Baubles BODY (fallback) -> Main Hand -> Offhand -> Hotbar -> Main Inventory`.
 - **Inventory preview tooltip:** Added visual grid (compact or full) and text-list tooltip previews, requiring Shift by default (`tooltipRequireShift = true`).
 - **Cauldron dye washing:** Right-click a filled cauldron to wash dye off a backpack.
 - **Nesting depth & item blacklist:** Added `maxNestingDepth` (default `3`) and `itemBlacklist` configuration options.
 - **Mod integrations:** Added JEI per-color subtype interpreter and explicit wool-colored/dye recipes for all 16 colors & 3 sizes, plus Inventory Bogo Sorter slot group compatibility.
 - **Translations:** Added `es_es` and `es_mx` translations and relocated `ru_ru.lang` into `assets/usefulbackpacks/lang/`.
 - **Build system & tests:** Migrated to RetroFuturaGradle (`stable_39`, Java 8 target) and added JUnit tests for color math, metadata, and capability slots.

### Changed
 - **Unified configuration:** Consolidated Common, Client, and Server settings into `config/uselessbackpacks.cfg` with properly named categories and live `ConfigChangedEvent` sync.
 - **Recipe registration:** Moved recipe registration to `RegistryEvent.Register<IRecipe>` for CraftTweaker/GroovyScript compatibility and added OreDictionary support (`leather`, `string`, wool colors).

### Fixed
 - **NBT serialization lag:** Replaced every-tick NBT serialization in `ContainerBackPack` with dirty-flag persistence (`saveIfDirty()` + `onContainerClosed`).
 - **Container dupe & locking bugs:** Enforced `SlotBackpack.canInsertStack` in `transferStackInSlot` (Shift-click) and locked the exact source slot (`MAIN_HAND`, `OFF_HAND`, `INVENTORY`, `BAUBLE`, `DEDICATED_SLOT`) across clicks, `SWAP`, and drops.
 - **GUI & rendering:** Fixed custom anvil names not showing in `GuiBackPack`, reset OpenGL color/alpha/blend state in tooltips and Baubles overlay (fixing black artifact over potion effects), and fixed Z-order using `GuiContainerEvent.DrawForeground`.
 - **Inventory Tweaks:** Fixed off-by-one hotbar range (`size - 9`).
 - **Dye & color math:** Fixed off-by-1 float truncation in RGB mixing, prevented >1 backpack in dye crafting grid, guarded against black-dye division by zero, and removed `parallelStream()`.

## [1.12.2-1.5.4.85] - 2020-11-07
### Changed
 - Fix many dupe bugs
 - Add config to disable stacking in backpacks
 - Many thanks to [Focamacho](https://github.com/Focamacho) for the backport of these [bug fixes and features](https://github.com/MC-U-Team/Useful-Backpacks/pull/47)!

## [1.12.2-1.5.3.59] - 2020-02-07
### Changed
 - Refactor some code

## [1.12.2-1.5.3.56] - 2020-02-05
### Changed
 - Fixed dupe drop bug #30 (Fixes [#30](https://github.com/MC-U-Team/Useful-Backpacks/issues/30))

## [1.12.2-1.5.2.53] - 2020-02-03
### Changed
 - Updated to latest uteamcore and forge version

## [1.12.2-1.5.1.42] - 2019-10-28
### Added
 - Add russian translation (thanks fantom2010)

## [1.12.2-1.5.1.40] - 2019-10-12
### Changed
 - Config workaround for #24 (Fixes [#24](https://github.com/MC-U-Team/Useful-Backpacks/issues/24))

## [1.12.2-1.5.1.39] - 2019-10-08
### Changed
 - Fix that items don't appear instantly (Fixes [#23](https://github.com/MC-U-Team/Useful-Backpacks/issues/23))

## [1.12.2-1.5.1.37] - 2019-10-07
### Changed
 - Fixed nbt packets are too large bug (Fixes [#22](https://github.com/MC-U-Team/Useful-Backpacks/issues/22))

## [1.12.2-1.5.1.35] - 2019-08-05
### Changed
 - Fixed item dupe bug (Fixes [#15](https://github.com/MC-U-Team/Useful-Backpacks/issues/15))

### Added
 - Offhand can now open the backpack too if the mainhand does not have a right click function. If off hand and main hand contain a backpack always the main hand is opened.

## [1.12.2-1.5.1.31] - 2019-07-23
### Changed
 - Fixed inventory tweaks integration bug (Fixes [#13](https://github.com/MC-U-Team/Useful-Backpacks/issues/13))

## [1.12.2-1.5.0.23] - 2019-06-03
### Added
 - Added new non consuming recipes. Fixes [#4](https://github.com/MC-U-Team/Useful-Backpacks/issues/4)
 - Added recipes which respects the wool color. White wool in all edges is a neutral element which will not change the color

### Removed
 - Removed old medium and large crafting recipes with two backpacks of the lower tier

### Changed
 - Changed recipes and crafting behavior with wool
 - Now using the 1.13 crafting recipes

## [1.12.2-1.3.2.22] - 2019-05-31
### Changed
 - Update to newest forge and uteamcore version
