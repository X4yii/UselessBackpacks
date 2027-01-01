package info.u_team.useful_backpacks.compat.baubles;

import java.util.Map;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import baubles.api.BaubleType;
import baubles.api.BaublesApi;
import baubles.api.cap.IBaublesItemHandler;
import info.u_team.useful_backpacks.item.ItemBackPack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

final class BaublesCompatImpl {

	private static boolean renderLayerRegistered;
	private static boolean legacyOverlayRegistered;

	static int findBackpackSlot(EntityPlayer player) {
		final IBaublesItemHandler handler = BaublesApi.getBaublesHandler(player);
		if (handler == null) {
			return -1;
		}
		for (int i = 0; i < handler.getSlots(); i++) {
			final ItemStack stack = handler.getStackInSlot(i);
			if (!stack.isEmpty() && stack.getItem() instanceof ItemBackPack) {
				return i;
			}
		}
		return -1;
	}

	static ItemStack getBaubleStack(EntityPlayer player, int slot) {
		final IBaublesItemHandler handler = BaublesApi.getBaublesHandler(player);
		if (handler == null || slot < 0 || slot >= handler.getSlots()) {
			return ItemStack.EMPTY;
		}
		return handler.getStackInSlot(slot);
	}

	@Nullable
	static ItemStack equipBodyBackpack(EntityPlayerMP player, @Nonnull ItemStack stack) {
		final IBaublesItemHandler handler = BaublesApi.getBaublesHandler(player);
		if (handler == null) {
			return null;
		}
		for (int slot = 0; slot < handler.getSlots(); slot++) {
			if (!BaubleType.BODY.hasSlot(slot) || !handler.isItemValidForSlot(slot, stack, player)) {
				continue;
			}
			final ItemStack previous = handler.getStackInSlot(slot);
			final ItemStack previousCopy = previous.isEmpty() ? ItemStack.EMPTY : previous.copy();
			handler.setStackInSlot(slot, stack.copy());
			return previousCopy;
		}
		return null;
	}

	@SideOnly(Side.CLIENT)
	static void registerRenderLayer() {
		if (renderLayerRegistered) {
			return;
		}
		renderLayerRegistered = true;
		final Map<String, RenderPlayer> skinMap = Minecraft.getMinecraft().getRenderManager().getSkinMap();
		for (final RenderPlayer renderPlayer : skinMap.values()) {
			renderPlayer.addLayer(new LayerBackpack(renderPlayer));
		}
	}

	@SideOnly(Side.CLIENT)
	static void registerLegacyOverlay() {
		if (legacyOverlayRegistered) {
			return;
		}
		legacyOverlayRegistered = true;
		MinecraftForge.EVENT_BUS.register(new BaublesBackpackSlotOverlay());
	}

	private BaublesCompatImpl() {
	}

}
