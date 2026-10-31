package info.u_team.useful_backpacks.gui;

import info.u_team.useful_backpacks.UsefulBackPacksConstants;
import info.u_team.useful_backpacks.container.BackpackSource;
import info.u_team.useful_backpacks.container.ContainerBackPack;
import info.u_team.useful_backpacks.enums.EnumBackPacks;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class GuiBackPack extends GuiContainer {

	private static final ResourceLocation TEXTURE_SMALL = new ResourceLocation(UsefulBackPacksConstants.MODID, "textures/gui/backpack/small.png");
	private static final ResourceLocation TEXTURE_MEDIUM = new ResourceLocation(UsefulBackPacksConstants.MODID, "textures/gui/backpack/medium.png");
	private static final ResourceLocation TEXTURE_LARGE = new ResourceLocation(UsefulBackPacksConstants.MODID, "textures/gui/backpack/large.png");

	private final EnumBackPacks type;
	private final String customTitle;

	public GuiBackPack(IInventory inventory, InventoryPlayer inventoryplayer, EnumBackPacks type, BackpackSource source, int sourceSlotIndex, String customTitle) {
		super(new ContainerBackPack(inventory, inventoryplayer, type, source, sourceSlotIndex));
		this.type = type;
		this.customTitle = customTitle;

		switch (type) {
		case SMALL:
			xSize = 176;
			ySize = 164;
			break;
		case MEDIUM:
			xSize = 176;
			ySize = 218;
			break;
		case LARGE:
			xSize = 248;
			ySize = 272;
			break;
		}
	}

	@Override
	public void drawScreen(int mouseX, int mouseY, float partialTicks) {
		this.drawDefaultBackground();
		super.drawScreen(mouseX, mouseY, partialTicks);
		this.renderHoveredToolTip(mouseX, mouseY);
	}

	@Override
	protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
		final String title = (customTitle != null && !customTitle.isEmpty())
				? customTitle
				: I18n.format(UsefulBackPacksConstants.MODID + ":item.backpack." + type.getName() + ".name");
		fontRenderer.drawString(title, 8, 9, 4210752);
	}

	@Override
	protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
		GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
		switch (type) {
		case SMALL:
			mc.getTextureManager().bindTexture(TEXTURE_SMALL);
			break;
		case MEDIUM:
			mc.getTextureManager().bindTexture(TEXTURE_MEDIUM);
			break;
		case LARGE:
			mc.getTextureManager().bindTexture(TEXTURE_LARGE);
			break;
		}
		final int k = (this.width - this.xSize) / 2;
		final int l = (this.height - this.ySize) / 2;
		drawModalRectWithCustomSizedTexture(k, l, 0, 0, this.xSize, this.ySize, 512, 512);
	}

}
