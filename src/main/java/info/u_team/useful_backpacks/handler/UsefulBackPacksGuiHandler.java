package info.u_team.useful_backpacks.handler;

import info.u_team.useful_backpacks.container.BackpackSource;
import info.u_team.useful_backpacks.container.ContainerBackPack;
import info.u_team.useful_backpacks.enums.EnumBackPacks;
import info.u_team.useful_backpacks.gui.GuiBackPack;
import info.u_team.useful_backpacks.inventory.InventoryBackPack;
import info.u_team.useful_backpacks.item.ItemBackPack;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.network.IGuiHandler;

public class UsefulBackPacksGuiHandler implements IGuiHandler {

	@Override
	public Object getServerGuiElement(int ID, EntityPlayer player, World world, int x, int y, int z) {
		final BackpackSource source = BackpackSource.byGuiId(ID);
		if (source != null) {
			final ItemStack stack = source.resolveStack(player, x);
			if (!stack.isEmpty() && stack.getItem() instanceof ItemBackPack) {
				final EnumBackPacks type = EnumBackPacks.byMetadata(stack.getMetadata());
				return new ContainerBackPack(new InventoryBackPack(false, stack, type.getCount()), player.inventory, type, source, x);
			}
		}
		return null;
	}

	@Override
	public Object getClientGuiElement(int ID, EntityPlayer player, World world, int x, int y, int z) {
		final BackpackSource source = BackpackSource.byGuiId(ID);
		if (source != null) {
			final ItemStack stack = source.resolveStack(player, x);
			if (!stack.isEmpty() && stack.getItem() instanceof ItemBackPack) {
				final EnumBackPacks type = EnumBackPacks.byMetadata(stack.getMetadata());
				final String customTitle = stack.hasDisplayName() ? stack.getDisplayName() : null;
				return new GuiBackPack(new InventoryBasic("backpack", false, type.getCount()), player.inventory, type, source, x, customTitle);
			}
		}
		return null;
	}

}
