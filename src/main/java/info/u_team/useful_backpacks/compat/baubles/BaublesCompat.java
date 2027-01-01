package info.u_team.useful_backpacks.compat.baubles;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public final class BaublesCompat {

	public static final String MODID = "baubles";

	public static boolean isLoaded() {
		return Loader.isModLoaded(MODID);
	}

	public static int findBackpackSlot(EntityPlayer player) {
		if (!isLoaded() || player == null) {
			return -1;
		}
		return BaublesCompatImpl.findBackpackSlot(player);
	}

	public static ItemStack getBaubleStack(EntityPlayer player, int slot) {
		if (!isLoaded() || player == null || slot < 0) {
			return ItemStack.EMPTY;
		}
		return BaublesCompatImpl.getBaubleStack(player, slot);
	}

	@Nullable
	public static ItemStack equipBodyBackpack(EntityPlayerMP player, @Nonnull ItemStack stack) {
		if (!isLoaded() || player == null) {
			return null;
		}
		return BaublesCompatImpl.equipBodyBackpack(player, stack);
	}

	@SideOnly(Side.CLIENT)
	public static void initLegacyClient() {
		if (isLoaded()) {
			BaublesCompatImpl.registerRenderLayer();
			BaublesCompatImpl.registerLegacyOverlay();
		}
	}

	@SideOnly(Side.CLIENT)
	public static void initRenderLayerOnly() {
		if (isLoaded()) {
			BaublesCompatImpl.registerRenderLayer();
		}
	}

	private BaublesCompat() {
	}

}
