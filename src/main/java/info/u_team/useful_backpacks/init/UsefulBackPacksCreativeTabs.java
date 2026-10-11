package info.u_team.useful_backpacks.init;

import info.u_team.useful_backpacks.UsefulBackPacksConstants;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public final class UsefulBackPacksCreativeTabs {

	public static final CreativeTabs TAB = new CreativeTabs(UsefulBackPacksConstants.MODID + ":tab") {
		@SideOnly(Side.CLIENT)
		@Override
		public ItemStack createIcon() {
			return new ItemStack(UsefulBackPacksItems.backpack);
		}
	};

	private UsefulBackPacksCreativeTabs() {
	}

}
