package info.u_team.useful_backpacks.compat.baubles;

import java.util.Collections;
import java.util.List;

import org.lwjgl.input.Mouse;

import baubles.client.gui.GuiPlayerExpanded;
import info.u_team.useful_backpacks.UsefulBackPacksConstants;
import info.u_team.useful_backpacks.capability.BackpackSlotHandler;
import info.u_team.useful_backpacks.config.UselessBackpacksConfig;
import info.u_team.useful_backpacks.network.PacketHandler;
import info.u_team.useful_backpacks.network.PacketInteractBackpackSlot;
import info.u_team.useful_backpacks.network.PacketInteractBackpackSlot.Action;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.RenderItem;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.GuiContainerEvent;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.fml.client.config.GuiUtils;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class BaublesBackpackSlotOverlay {

	private static final ResourceLocation ICON_BACKPACK = new ResourceLocation(UsefulBackPacksConstants.MODID, "textures/items/backpack/small.png");
	private static final int SLOT_SIZE = 18;
	private static final int BASE_SLOT_X = 114;
	private static final int BASE_SLOT_Y = 61;

	private static int getLocalSlotX() {
		return BASE_SLOT_X + UselessBackpacksConfig.client.baublesSlotOffsetX;
	}

	private static int getLocalSlotY() {
		return BASE_SLOT_Y + UselessBackpacksConfig.client.baublesSlotOffsetY;
	}

	private static boolean isMouseOverSlot(GuiPlayerExpanded gui, int mouseX, int mouseY) {
		final int slotX = gui.getGuiLeft() + getLocalSlotX();
		final int slotY = gui.getGuiTop() + getLocalSlotY();
		return mouseX >= slotX && mouseX < slotX + SLOT_SIZE && mouseY >= slotY && mouseY < slotY + SLOT_SIZE;
	}

	@SubscribeEvent
	public void onDrawForeground(GuiContainerEvent.DrawForeground event) {
		if (!UselessBackpacksConfig.common.enableDedicatedSlot || !(event.getGuiContainer() instanceof GuiPlayerExpanded)) {
			return;
		}
		final Minecraft mc = Minecraft.getMinecraft();
		if (mc.player == null) {
			return;
		}

		final GuiPlayerExpanded gui = (GuiPlayerExpanded) event.getGuiContainer();
		final int slotX = getLocalSlotX();
		final int slotY = getLocalSlotY();
		final int mouseX = event.getMouseX();
		final int mouseY = event.getMouseY();

		GlStateManager.pushMatrix();
		RenderHelper.disableStandardItemLighting();
		GlStateManager.disableLighting();
		GlStateManager.disableDepth();
		GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);

		Gui.drawRect(slotX, slotY, slotX + SLOT_SIZE, slotY + SLOT_SIZE, 0xFF8B8B8B);
		Gui.drawRect(slotX, slotY, slotX + SLOT_SIZE - 1, slotY + 1, 0xFF373737);
		Gui.drawRect(slotX, slotY, slotX + 1, slotY + SLOT_SIZE - 1, 0xFF373737);
		Gui.drawRect(slotX + 1, slotY + SLOT_SIZE - 1, slotX + SLOT_SIZE, slotY + SLOT_SIZE, 0xFFFFFFFF);
		Gui.drawRect(slotX + SLOT_SIZE - 1, slotY + 1, slotX + SLOT_SIZE, slotY + SLOT_SIZE, 0xFFFFFFFF);

		final ItemStack equipped = BackpackSlotHandler.getEquippedBackpack(mc.player);

		if (equipped.isEmpty()) {
			GlStateManager.enableBlend();
			GlStateManager.color(0.45F, 0.35F, 0.28F, 0.55F);
			mc.getTextureManager().bindTexture(ICON_BACKPACK);
			Gui.drawModalRectWithCustomSizedTexture(slotX + 1, slotY + 1, 0, 0, 16, 16, 16, 16);
			GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
			GlStateManager.disableBlend();
		} else {
			final RenderItem renderItem = mc.getRenderItem();
			GlStateManager.enableDepth();
			RenderHelper.enableGUIStandardItemLighting();
			renderItem.renderItemAndEffectIntoGUI(mc.player, equipped, slotX + 1, slotY + 1);
			renderItem.renderItemOverlayIntoGUI(mc.fontRenderer, equipped, slotX + 1, slotY + 1, null);
			RenderHelper.disableStandardItemLighting();
			GlStateManager.disableLighting();
			GlStateManager.disableDepth();
		}

		if (isMouseOverSlot(gui, mouseX, mouseY)) {
			GlStateManager.colorMask(true, true, true, false);
			Gui.drawRect(slotX + 1, slotY + 1, slotX + SLOT_SIZE - 1, slotY + SLOT_SIZE - 1, 0x80FFFFFF);
			GlStateManager.colorMask(true, true, true, true);
		}

		GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
		GlStateManager.enableAlpha();
		GlStateManager.enableBlend();
		GlStateManager.tryBlendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
		GlStateManager.enableLighting();
		GlStateManager.enableDepth();
		RenderHelper.enableGUIStandardItemLighting();
		GlStateManager.popMatrix();
	}

	@SubscribeEvent
	public void onDrawScreenPost(GuiScreenEvent.DrawScreenEvent.Post event) {
		if (!UselessBackpacksConfig.common.enableDedicatedSlot || !(event.getGui() instanceof GuiPlayerExpanded)) {
			return;
		}
		final Minecraft mc = Minecraft.getMinecraft();
		if (mc.player == null || !mc.player.inventory.getItemStack().isEmpty()) {
			return;
		}

		final GuiPlayerExpanded gui = (GuiPlayerExpanded) event.getGui();
		final int mouseX = event.getMouseX();
		final int mouseY = event.getMouseY();

		if (!isMouseOverSlot(gui, mouseX, mouseY)) {
			return;
		}

		final ItemStack equipped = BackpackSlotHandler.getEquippedBackpack(mc.player);
		GlStateManager.pushMatrix();
		if (equipped.isEmpty()) {
			final String label = I18n.format("tooltip.usefulbackpacks.dedicated_slot");
			GuiUtils.drawHoveringText(Collections.singletonList(label), mouseX, mouseY, gui.width, gui.height, -1, mc.fontRenderer);
		} else {
			final ITooltipFlag flag = mc.gameSettings.advancedItemTooltips ? ITooltipFlag.TooltipFlags.ADVANCED : ITooltipFlag.TooltipFlags.NORMAL;
			final List<String> lines = equipped.getTooltip(mc.player, flag);
			GuiUtils.drawHoveringText(equipped, lines, mouseX, mouseY, gui.width, gui.height, -1, mc.fontRenderer);
		}
		RenderHelper.disableStandardItemLighting();
		GlStateManager.disableLighting();
		GlStateManager.enableAlpha();
		GlStateManager.enableBlend();
		GlStateManager.tryBlendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
		GlStateManager.enableDepth();
		GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
		GlStateManager.popMatrix();
	}

	@SubscribeEvent
	public void onMouseInputPre(GuiScreenEvent.MouseInputEvent.Pre event) {
		if (!UselessBackpacksConfig.common.enableDedicatedSlot || !(event.getGui() instanceof GuiPlayerExpanded)) {
			return;
		}
		final int button = Mouse.getEventButton();
		if (button != 0 && button != 1) {
			return;
		}

		final Minecraft mc = Minecraft.getMinecraft();
		final GuiPlayerExpanded gui = (GuiPlayerExpanded) event.getGui();
		final int mouseX = Mouse.getEventX() * gui.width / mc.displayWidth;
		final int mouseY = gui.height - Mouse.getEventY() * gui.height / mc.displayHeight - 1;

		if (isMouseOverSlot(gui, mouseX, mouseY)) {
			if (Mouse.getEventButtonState()) {
				if (button == 0) {
					final Action action = GuiScreen.isShiftKeyDown() ? Action.SHIFT_CLICK : Action.CLICK;
					PacketHandler.INSTANCE.sendToServer(new PacketInteractBackpackSlot(action));
				} else {
					PacketHandler.INSTANCE.sendToServer(new PacketInteractBackpackSlot(Action.RIGHT_CLICK));
				}
			}
			event.setCanceled(true);
		}
	}

}
