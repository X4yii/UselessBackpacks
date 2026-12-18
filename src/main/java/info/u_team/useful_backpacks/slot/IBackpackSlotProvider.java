package info.u_team.useful_backpacks.slot;

import javax.annotation.Nonnull;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;


public interface IBackpackSlotProvider {

	
	@Nonnull
	String getId();

	
	int getPriority();

	
	boolean isAvailable();

	default void onConstruction() {
	}

	default void onPreInit() {
	}

	default void onInit() {
	}

	@SideOnly(Side.CLIENT)
	default void onClientInit() {
	}

	/**
	 * Returns the backpack currently equipped in this provider's slot, or {@link ItemStack#EMPTY}.
	 */
	@Nonnull
	ItemStack getEquippedBackpack(@Nonnull EntityPlayer player);

	/**
	 * Opens the GUI for the backpack equipped in this provider's slot on the server.
	 *
	 * @return true if a backpack was found and opened
	 */
	boolean openEquippedBackpack(@Nonnull EntityPlayerMP player);

}
