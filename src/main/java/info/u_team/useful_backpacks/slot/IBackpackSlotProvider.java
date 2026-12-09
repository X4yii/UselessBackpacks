package info.u_team.useful_backpacks.slot;

import javax.annotation.Nonnull;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/**
 * Decoupled provider interface for integrating a dedicated backpack equipment slot
 * with accessory/trinket mods (e.g. Bubbles, legacy Baubles, or future slot mods).
 */
public interface IBackpackSlotProvider {

	/**
	 * Unique identifier for this provider (e.g. "bubbles", "baubles_legacy").
	 */
	@Nonnull
	String getId();

	/**
	 * Higher priority providers are selected first when multiple are available.
	 */
	int getPriority();

	/**
	 * Returns true if the target mod / API required by this provider is present at runtime.
	 */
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
