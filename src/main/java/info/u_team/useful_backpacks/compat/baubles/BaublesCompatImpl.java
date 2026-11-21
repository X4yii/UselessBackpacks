package info.u_team.useful_backpacks.compat.baubles;

import java.util.Map;

import baubles.api.BaublesApi;
import baubles.api.cap.IBaublesItemHandler;
import info.u_team.useful_backpacks.item.ItemBackPack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

final class BaublesCompatImpl {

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

	@SideOnly(Side.CLIENT)
	static void registerRenderLayer() {
		final Map<String, RenderPlayer> skinMap = Minecraft.getMinecraft().getRenderManager().getSkinMap();
		for (final RenderPlayer renderPlayer : skinMap.values()) {
			renderPlayer.addLayer(new LayerBackpack(renderPlayer));
		}
		MinecraftForge.EVENT_BUS.register(new BaublesBackpackSlotOverlay());
	}

	private BaublesCompatImpl() {
	}

}
