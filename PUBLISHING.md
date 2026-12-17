# Publishing Guide — `uselessbackpacks` v2.1.0

## Release Artifacts
Build artifacts are located in `build/libs/`:
- **Main mod JAR (upload this to GitHub, CurseForge, Modrinth):** `build/libs/uselessbackpacks-1.12.2-2.1.0.jar`
- **Sources JAR (optional for GitHub Releases):** `build/libs/uselessbackpacks-1.12.2-2.1.0-sources.jar`

Suggested mod icon: `src/main/resources/assets/usefulbackpacks/textures/items/backpack/large.png` (or an upscaled crisp version without interpolation).

---

## GitHub Release (`v2.1.0`)
1. Push branch and tag:
   ```bash
   git push -u origin main --tags
   ```
2. Create a Release for tag `v2.1.0` titled **`uselessbackpack 1.12.2-2.1.0`**.
3. Attach `uselessbackpacks-1.12.2-2.1.0.jar` (and `uselessbackpacks-1.12.2-2.1.0-sources.jar`).
4. Paste the `[1.12.2-2.1.0]` section from `CHANGELOG.md`.

---

## CurseForge & Modrinth Metadata
- **Mod Name:** `uselessbackpack` (Project: `UselessBackpacks`)
- **Minecraft Version:** `1.12.2`
- **Mod Loader:** `Forge`
- **License:** `Apache-2.0`
- **Source / Issues URL:** `https://github.com/X4yii/UselessBackpacks`
- **Categories:** Storage, Addons (Baubles)
- **Optional Dependencies:**
  - `baubles` (or Baubles-LTS / BaublesEX)
  - `jei` (or Had Enough Items)
  - `inventory-bogosorter`
  - `inventory-tweaks`
- **Important:** Do **NOT** mark `u-team-core` as a dependency — removing it is a core goal of this fork.

---

## Storefront Description (Copy-Paste Markdown)

### Short Summary
> Standalone fork of Useful Backpacks for Forge 1.12.2 without U Team Core — adds a dedicated Baubles backpack slot, keybind, inventory tooltips, bug fixes, and mod integrations.

### Full Description
```markdown
# uselessbackpack (UselessBackpacks)

An **unofficial, standalone fork** of **Useful Backpacks** for **Minecraft Forge 1.12.2**.

> **Drop-in Compatible:** Keeps the original `usefulbackpacks` mod ID, item IDs, metadata, and NBT format so you can safely replace the original mod in existing 1.12.2 worlds and modpacks — **with zero U Team Core dependency!**

## What's New & Fixed
- **No U Team Core Required:** 100% standalone Forge 1.12.2 mod.
- **Dedicated Backpack Slot (Bubbles & Legacy Baubles):** Integrates natively into **Bubbles'** scrollable side panel (`usefulbackpacks:backpack` slot) or directly to the right of the Offhand slot in **Legacy Baubles** (without wasting your Body slot), with safe bidirectional migration, grave-mod safe drops (OpenBlocks Graves), multiplayer sync, and back rendering.
- **Open Backpack Keybind (`F4`):** Opens your backpack with priority `Dedicated Slot -> Hands -> Hotbar -> Main Inventory` (changed from `B` to avoid colliding with Baubles/Bubbles).
- **Inventory Tooltip Preview:** Hold **Shift** (configurable) to see a clean visual grid or text list of items inside any backpack.
- **Performance & Bug Fixes:**
  - Dirty-flag NBT saving (no longer serializes the entire backpack 20 times per second).
  - Fixed Shift-click & slot-locking dupe vectors, nesting depth limits (`maxNestingDepth`), and configurable `itemBlacklist`.
  - Fixed colored wool crafting & JEI subtype/recipe display for all 16 colors.
  - Cauldron dye washing, custom anvil names in GUI, and unified `config/uselessbackpacks.cfg`.
- **Optional Integrations:** Baubles, JEI / HEI, Inventory Bogo Sorter, Inventory Tweaks (fixed hotbar sorting), CraftTweaker & GroovyScript.

## Credits & License
Forked from [MC-U-Team/Useful-Backpacks](https://github.com/MC-U-Team/Useful-Backpacks) (`1.12.2` branch) by HyCraftHD / U-Team under the **Apache License 2.0**. Original item and GUI textures are retained under Apache-2.0.
```
