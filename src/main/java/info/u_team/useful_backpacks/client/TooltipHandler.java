package info.u_team.useful_backpacks.client;

import java.util.ArrayList;
import java.util.List;

import info.u_team.useful_backpacks.UsefulBackPacksConstants;
import info.u_team.useful_backpacks.config.UselessBackpacksConfig;
import info.u_team.useful_backpacks.config.UselessBackpacksConfig.TooltipMode;
import info.u_team.useful_backpacks.enums.EnumBackPacks;
import info.u_team.useful_backpacks.inventory.InventoryBackPack;
import info.u_team.useful_backpacks.item.ItemBackPack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.RenderItem;
import net.minecraft.client.resources.I18n;
import net.minecraft.item.ItemStack;
import net.minecraft.util.NonNullList;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.client.event.RenderTooltipEvent;
import net.minecraftforge.common.util.Constants;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
@Mod.EventBusSubscriber(modid = UsefulBackPacksConstants.MODID, value = Side.CLIENT)
public final class TooltipHandler {

	private static final int SLOT_SIZE = 18;
	private static final int PADDING = 4;
	private static final int MAX_COMPACT_COLS = 9;
	private static final int MAX_COMPACT_ROWS = 6;

	@SubscribeEvent
	public static void onItemTooltip(ItemTooltipEvent event) {
		if (UselessBackpacksConfig.client.tooltipMode == TooltipMode.NONE) {
			return;
		}
		final ItemStack stack = event.getItemStack();
		if (stack.isEmpty() || !(stack.getItem() instanceof ItemBackPack)) {
			return;
		}

		final EnumBackPacks type = EnumBackPacks.byMetadata(stack.getMetadata());
		final List<String> tooltip = event.getToolTip();

		if (!UselessBackpacksConfig.server.shareAllNBTData && (!stack.hasTagCompound() || !stack.getTagCompound().hasKey("Items", Constants.NBT.TAG_LIST))) {
			tooltip.add(TextFormatting.DARK_GRAY + "" + TextFormatting.ITALIC + I18n.format("tooltip.usefulbackpacks.no_nbt_sync"));
			return;
		}

		final NonNullList<ItemStack> items = InventoryBackPack.readItemsFromStack(stack, type.getCount());
		final List<ItemStack> nonEmpty = collectNonEmpty(items);

		if (nonEmpty.isEmpty()) {
			tooltip.add(TextFormatting.GRAY + I18n.format("tooltip.usefulbackpacks.empty"));
			return;
		}

		tooltip.add(TextFormatting.GRAY + I18n.format("tooltip.usefulbackpacks.slots", nonEmpty.size(), type.getCount()));

		if (UselessBackpacksConfig.client.tooltipRequireShift && !GuiScreen.isShiftKeyDown()) {
			tooltip.add(TextFormatting.DARK_GRAY + "" + TextFormatting.ITALIC + I18n.format("tooltip.usefulbackpacks.hold_shift"));
			return;
		}

		if (UselessBackpacksConfig.client.tooltipMode == TooltipMode.TEXT) {
			final int maxLines = Math.max(1, UselessBackpacksConfig.client.tooltipMaxTextLines);
			final int shown = Math.min(nonEmpty.size(), maxLines);
			for (int i = 0; i < shown; i++) {
				final ItemStack content = nonEmpty.get(i);
				tooltip.add(TextFormatting.GRAY + "  " + content.getCount() + "x " + TextFormatting.WHITE + content.getDisplayName());
			}
			if (nonEmpty.size() > shown) {
				tooltip.add(TextFormatting.DARK_GRAY + "" + TextFormatting.ITALIC + I18n.format("tooltip.usefulbackpacks.more", nonEmpty.size() - shown));
			}
		}
	}

	@SubscribeEvent
	public static void onRenderTooltipPostText(RenderTooltipEvent.PostText event) {
		if (UselessBackpacksConfig.client.tooltipMode != TooltipMode.VISUAL) {
			return;
		}
		if (UselessBackpacksConfig.client.tooltipRequireShift && !GuiScreen.isShiftKeyDown()) {
			return;
		}

		final ItemStack stack = event.getStack();
		if (stack.isEmpty() || !(stack.getItem() instanceof ItemBackPack)) {
			return;
		}

		final EnumBackPacks type = EnumBackPacks.byMetadata(stack.getMetadata());
		final NonNullList<ItemStack> items = InventoryBackPack.readItemsFromStack(stack, type.getCount());
		final List<ItemStack> nonEmpty = collectNonEmpty(items);
		if (nonEmpty.isEmpty()) {
			return;
		}

		final List<ItemStack> renderList;
		final int cols;
		final int rows;
		final int overflowCount;

		if (UselessBackpacksConfig.client.tooltipCompactMode) {
			final int maxDisplay = MAX_COMPACT_COLS * MAX_COMPACT_ROWS;
			final int displayCount = Math.min(nonEmpty.size(), maxDisplay);
			renderList = nonEmpty.subList(0, displayCount);
			cols = Math.min(MAX_COMPACT_COLS, Math.max(1, displayCount));
			rows = (displayCount + cols - 1) / cols;
			overflowCount = nonEmpty.size() - displayCount;
		} else {
			renderList = items;
			cols = type.getSizeX();
			rows = type.getSizeY();
			overflowCount = 0;
		}

		final FontRenderer font = event.getFontRenderer();
		final int footerHeight = overflowCount > 0 ? 12 : 0;
		final int panelWidth = cols * SLOT_SIZE + PADDING * 2;
		final int panelHeight = rows * SLOT_SIZE + PADDING * 2 + footerHeight;

		final Minecraft mc = Minecraft.getMinecraft();
		final ScaledResolution sr = new ScaledResolution(mc);
		final int screenWidth = sr.getScaledWidth();
		final int screenHeight = sr.getScaledHeight();

		int x = event.getX();
		int y = event.getY() + event.getHeight() + 6;

		if (y + panelHeight > screenHeight - 4) {
			final int aboveY = event.getY() - panelHeight - 6;
			if (aboveY >= 4) {
				y = aboveY;
			} else {
				y = Math.max(4, screenHeight - panelHeight - 4);
			}
		}
		if (x + panelWidth > screenWidth - 4) {
			x = Math.max(4, screenWidth - panelWidth - 4);
		}

		final int backpackColor = ((ItemBackPack) stack.getItem()).getColor(stack);
		final int borderColor = 0xFF000000 | backpackColor;
		final int bgColor = 0xF0100010;
		final int slotBgColor = 0x80373737;

		GlStateManager.pushMatrix();
		GlStateManager.disableRescaleNormal();
		RenderHelper.disableStandardItemLighting();
		GlStateManager.disableLighting();
		GlStateManager.disableDepth();
		GlStateManager.translate(0.0F, 0.0F, 350.0F);

		Gui.drawRect(x - 1, y - 1, x + panelWidth + 1, y + panelHeight + 1, borderColor);
		Gui.drawRect(x, y, x + panelWidth, y + panelHeight, bgColor);

		for (int row = 0; row < rows; row++) {
			for (int col = 0; col < cols; col++) {
				final int idx = row * cols + col;
				if (UselessBackpacksConfig.client.tooltipCompactMode && idx >= renderList.size()) {
					break;
				}
				final int sx = x + PADDING + col * SLOT_SIZE;
				final int sy = y + PADDING + row * SLOT_SIZE;
				Gui.drawRect(sx + 1, sy + 1, sx + SLOT_SIZE - 1, sy + SLOT_SIZE - 1, slotBgColor);
			}
		}

		final RenderItem renderItem = mc.getRenderItem();
		final float prevZ = renderItem.zLevel;
		renderItem.zLevel = 400.0F;

		GlStateManager.enableDepth();
		RenderHelper.enableGUIStandardItemLighting();
		GlStateManager.enableRescaleNormal();

		for (int idx = 0; idx < renderList.size(); idx++) {
			final ItemStack content = renderList.get(idx);
			if (content.isEmpty()) {
				continue;
			}
			final int col = idx % cols;
			final int row = idx / cols;
			final int sx = x + PADDING + col * SLOT_SIZE + 1;
			final int sy = y + PADDING + row * SLOT_SIZE + 1;

			renderItem.renderItemAndEffectIntoGUI(mc.player, content, sx, sy);
			renderItem.renderItemOverlayIntoGUI(font, content, sx, sy, null);
		}

		renderItem.zLevel = prevZ;
		RenderHelper.disableStandardItemLighting();
		GlStateManager.disableLighting();
		GlStateManager.disableDepth();

		if (overflowCount > 0) {
			final String moreText = I18n.format("tooltip.usefulbackpacks.more", overflowCount);
			font.drawStringWithShadow(moreText, x + PADDING + 2, y + PADDING + rows * SLOT_SIZE + 2, 0xAAAAAA);
		}

		GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
		GlStateManager.enableAlpha();
		GlStateManager.enableBlend();
		GlStateManager.tryBlendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
		GlStateManager.enableDepth();
		GlStateManager.popMatrix();
	}

	private static List<ItemStack> collectNonEmpty(NonNullList<ItemStack> items) {
		final List<ItemStack> nonEmpty = new ArrayList<>();
		for (final ItemStack item : items) {
			if (!item.isEmpty()) {
				nonEmpty.add(item);
			}
		}
		return nonEmpty;
	}

	private TooltipHandler() {
	}

}
