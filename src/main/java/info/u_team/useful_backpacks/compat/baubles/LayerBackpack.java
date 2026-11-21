package info.u_team.useful_backpacks.compat.baubles;

import info.u_team.useful_backpacks.capability.BackpackSlotHandler;
import info.u_team.useful_backpacks.config.UselessBackpacksConfig;
import info.u_team.useful_backpacks.item.ItemBackPack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.client.renderer.entity.layers.LayerRenderer;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class LayerBackpack implements LayerRenderer<AbstractClientPlayer> {

	private final RenderPlayer renderPlayer;

	public LayerBackpack(RenderPlayer renderPlayer) {
		this.renderPlayer = renderPlayer;
	}

	@Override
	public void doRenderLayer(AbstractClientPlayer player, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch, float scale) {
		if (!UselessBackpacksConfig.client.renderBackpackOnBack || player.isInvisible()) {
			return;
		}

		ItemStack stack = BackpackSlotHandler.getEquippedBackpack(player);
		if (stack.isEmpty() || !(stack.getItem() instanceof ItemBackPack)) {
			final int slot = BaublesCompatImpl.findBackpackSlot(player);
			if (slot < 0) {
				return;
			}
			stack = BaublesCompatImpl.getBaubleStack(player, slot);
		}
		if (stack.isEmpty() || !(stack.getItem() instanceof ItemBackPack)) {
			return;
		}

		GlStateManager.pushMatrix();

		if (player.isSneaking()) {
			GlStateManager.translate(0.0F, 0.2F, 0.0F);
		}
		renderPlayer.getMainModel().bipedBody.postRender(0.0625F);

		final boolean hasChestplate = !player.getItemStackFromSlot(EntityEquipmentSlot.CHEST).isEmpty();
		final float zOffset = hasChestplate ? 0.22F : 0.16F;

		GlStateManager.translate(0.0F, 0.36F, zOffset);
		GlStateManager.rotate(180.0F, 0.0F, 0.0F, 1.0F);
		GlStateManager.scale(0.65F, 0.65F, 0.65F);

		Minecraft.getMinecraft().getRenderItem().renderItem(stack, ItemCameraTransforms.TransformType.FIXED);

		GlStateManager.popMatrix();
	}

	@Override
	public boolean shouldCombineTextures() {
		return false;
	}

}
