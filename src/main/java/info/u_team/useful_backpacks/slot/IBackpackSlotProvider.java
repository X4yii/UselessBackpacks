package info.u_team.useful_backpacks.slot;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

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

	
	@Nonnull
	ItemStack getEquippedBackpack(@Nonnull EntityPlayer player);

	
	boolean openEquippedBackpack(@Nonnull EntityPlayerMP player);

	
	@Nullable
	default ItemStack equipBackpack(@Nonnull EntityPlayerMP player, @Nonnull ItemStack stack) {
		return null;
	}

}
