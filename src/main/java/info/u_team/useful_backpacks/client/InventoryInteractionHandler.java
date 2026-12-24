package info.u_team.useful_backpacks.client;

import org.lwjgl.input.Mouse;

import info.u_team.useful_backpacks.UsefulBackPacksConstants;
import info.u_team.useful_backpacks.config.UselessBackpacksConfig;
import info.u_team.useful_backpacks.inventory.InventoryBackPack;
import info.u_team.useful_backpacks.item.ItemBackPack;
import info.u_team.useful_backpacks.network.PacketHandler;
import info.u_team.useful_backpacks.network.PacketOpenBackpack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
@Mod.EventBusSubscriber(modid = UsefulBackPacksConstants.MODID, value = Side.CLIENT)
public final class InventoryInteractionHandler {

	private static final int SLOT_SIZE = 18;

	@SubscribeEvent(priority = EventPriority.LOW)
	public static void onMouseInputPre(GuiScreenEvent.MouseInputEvent.Pre event) {
		if (event.isCanceled() || !(event.getGui() instanceof GuiContainer)) {
			return;
		}
		if (Mouse.getEventButton() != 1 || !Mouse.getEventButtonState() || GuiScreen.isShiftKeyDown()) {
			return;
		}
		if (!UselessBackpacksConfig.common.allowRightClickOpenFromInventory) {
			return;
		}

		final Minecraft mc = Minecraft.getMinecraft();
		final GuiContainer gui = (GuiContainer) event.getGui();
		if (mc.player == null || mc.currentScreen != gui || !mc.player.inventory.getItemStack().isEmpty()) {
			return;
		}

		final int mouseX = Mouse.getEventX() * gui.width / mc.displayWidth;
		final int mouseY = gui.height - Mouse.getEventY() * gui.height / mc.displayHeight - 1;
		final Slot slot = findPlayerInventorySlot(gui, mc.player.inventory, mouseX, mouseY);
		if (slot == null) {
			return;
		}
		final ItemStack stack = slot.getStack();
		if (stack.isEmpty() || !(stack.getItem() instanceof ItemBackPack)) {
			return;
		}

		PacketHandler.INSTANCE.sendToServer(new PacketOpenBackpack(slot.getSlotIndex()));
		event.setCanceled(true);
	}

	private static Slot findPlayerInventorySlot(GuiContainer gui, InventoryPlayer playerInventory, int mouseX, int mouseY) {
		final int guiLeft = gui.getGuiLeft();
		final int guiTop = gui.getGuiTop();
		for (final Slot slot : gui.inventorySlots.inventorySlots) {
			if (slot.inventory != playerInventory || slot.inventory instanceof InventoryBackPack || !slot.isEnabled()) {
				continue;
			}
			final int x = guiLeft + slot.xPos - 1;
			final int y = guiTop + slot.yPos - 1;
			if (mouseX >= x && mouseX < x + SLOT_SIZE && mouseY >= y && mouseY < y + SLOT_SIZE) {
				return slot;
			}
		}
		return null;
	}

	private InventoryInteractionHandler() {
	}

}
