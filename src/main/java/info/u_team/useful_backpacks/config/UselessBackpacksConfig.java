package info.u_team.useful_backpacks.config;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import info.u_team.useful_backpacks.UsefulBackPacksConstants;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.config.Config;

@Config(modid = UsefulBackPacksConstants.MODID, name = "uselessbackpacks")
public final class UselessBackpacksConfig {

	@Config.Name("Common")
	@Config.LangKey("config.uselessbackpacks.common")
	@Config.Comment("Gameplay and crafting settings shared by client and server.")
	public static final Common common = new Common();

	@Config.Name("Client")
	@Config.LangKey("config.uselessbackpacks.client")
	@Config.Comment("Client-side rendering, GUI, and tooltip settings.")
	public static final Client client = new Client();

	@Config.Name("Server")
	@Config.LangKey("config.uselessbackpacks.server")
	@Config.Comment("Server-side networking and NBT synchronization settings.")
	public static final Server server = new Server();

	public enum TooltipMode {
		VISUAL,
		TEXT,
		NONE
	}

	public static class Common {

		@Config.Comment({
				"Controls whether backpacks can be placed inside other backpacks.",
				"If true, backpacks can be nested up to maxNestingDepth.",
				"If false, backpacks cannot be placed inside other backpacks."
		})
		@Config.Name("allowStackingBackpacks")
		public boolean allowStackingBackpacks = true;

		@Config.Comment({
				"Maximum allowed nesting depth when allowStackingBackpacks is true.",
				"Set to 0 for unlimited nesting (not recommended on multiplayer due to 2MB NBT packet limits)."
		})
		@Config.Name("maxNestingDepth")
		@Config.RangeInt(min = 0, max = 16)
		public int maxNestingDepth = 3;

		@Config.Comment({
				"List of item registry names that cannot be placed inside backpacks.",
				"Format: 'modid:itemname' or 'modid:itemname@meta'."
		})
		@Config.Name("itemBlacklist")
		public String[] itemBlacklist = new String[0];

		@Config.Comment("Allows the open-backpack keybind to also search the main inventory (slots 9-35) if no backpack is in the dedicated slot, hands, or hotbar.")
		@Config.Name("allowOpenFromInventory")
		public boolean allowOpenFromInventory = true;

		@Config.Comment("If true, enables the dedicated backpack slot (in Bubbles' side scroll or next to Offhand in legacy Baubles). Set to false to disable it completely.")
		@Config.Name("enableDedicatedSlot")
		public boolean enableDedicatedSlot = true;

		@Config.Comment("If true and enableDedicatedSlot is false, backpacks can be equipped in Baubles' standard BODY slot.")
		@Config.Name("allowBaublesBodySlot")
		public boolean allowBaublesBodySlot = false;

		@Config.Comment("When Bubbles is installed, automatically grants players 1 dedicated 'usefulbackpacks:backpack' slot in Bubbles' side scroll if they have 0.")
		@Config.Name("autoGrantBubblesSlot")
		public boolean autoGrantBubblesSlot = true;

		@Config.Comment({
				"If true, Shift-right-clicking (use) a backpack in your main hand equips it into the dedicated backpack slot,",
				"or the Baubles BODY slot when enableDedicatedSlot is false and allowBaublesBodySlot is true.",
				"If a backpack is already equipped there, it is swapped into your main hand (like armor swapping)."
		})
		@Config.Name("shiftClickEquipBackpack")
		public boolean shiftClickEquipBackpack = true;

		@Config.Comment({
				"If true, right-clicking a backpack in the player inventory with an empty cursor opens it directly.",
				"Also allows switching to another inventory backpack while one is already open.",
				"Backpacks nested inside another backpack's inventory cannot be opened this way."
		})
		@Config.Name("allowRightClickOpenFromInventory")
		public boolean allowRightClickOpenFromInventory = true;
	}

	public static class Client {

		@Config.Comment({
				"How backpack contents are shown in item tooltips.",
				"VISUAL: renders an inventory grid with item icons and counts.",
				"TEXT: lists item names and counts as text lines.",
				"NONE: disables inventory tooltips."
		})
		@Config.Name("tooltipMode")
		public TooltipMode tooltipMode = TooltipMode.VISUAL;

		@Config.Comment("If true, the backpack inventory tooltip is only shown while holding Shift.")
		@Config.Name("tooltipRequireShift")
		public boolean tooltipRequireShift = true;

		@Config.Comment("If true, visual tooltips show a compact grid of occupied slots instead of empty slots.")
		@Config.Name("tooltipCompactMode")
		public boolean tooltipCompactMode = true;

		@Config.Comment("Maximum number of item lines displayed when tooltipMode is set to TEXT.")
		@Config.Name("tooltipMaxTextLines")
		@Config.RangeInt(min = 1, max = 32)
		public int tooltipMaxTextLines = 8;

		@Config.Comment("If true and Baubles is installed, renders the equipped backpack on the player's back.")
		@Config.Name("renderBackpackOnBack")
		public boolean renderBackpackOnBack = true;

		@Config.Comment("Horizontal pixel offset for the dedicated backpack slot in the Baubles GUI.")
		@Config.Name("baublesSlotOffsetX")
		@Config.RangeInt(min = -200, max = 200)
		public int baublesSlotOffsetX = 0;

		@Config.Comment("Vertical pixel offset for the dedicated backpack slot in the Baubles GUI.")
		@Config.Name("baublesSlotOffsetY")
		@Config.RangeInt(min = -200, max = 200)
		public int baublesSlotOffsetY = 0;
	}

	public static class Server {

		@Config.Comment({
				"Controls NBT synchronization between the server and the client on a dedicated server.",
				"If set to true, all inventory data is synced to the client (enables item tooltips).",
				"If set to false, inventory NBT is stripped from sync packets to avoid >2MB packet kicks (do not switch to creative mode when false)."
		})
		@Config.Name("shareAllNBTData")
		public boolean shareAllNBTData = true;
	}

	private static Set<String> cachedBlacklist;

	public static void invalidateCaches() {
		cachedBlacklist = null;
	}

	public static boolean isItemBlacklisted(ItemStack stack) {
		if (stack.isEmpty() || common.itemBlacklist == null || common.itemBlacklist.length == 0) {
			return false;
		}
		final ResourceLocation regName = stack.getItem().getRegistryName();
		if (regName == null) {
			return false;
		}
		if (cachedBlacklist == null) {
			final Set<String> set = new HashSet<>(common.itemBlacklist.length);
			for (final String entry : common.itemBlacklist) {
				if (entry != null && !entry.trim().isEmpty()) {
					set.add(entry.trim());
				}
			}
			cachedBlacklist = Collections.unmodifiableSet(set);
		}
		final String id = regName.toString();
		return cachedBlacklist.contains(id) || cachedBlacklist.contains(id + "@" + stack.getMetadata());
	}

	private UselessBackpacksConfig() {
	}

}
