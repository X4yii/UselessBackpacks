package info.u_team.useful_backpacks.compat.bubbles;

import javax.annotation.Nonnull;

import info.u_team.useful_backpacks.slot.IBackpackSlotProvider;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/**
 * Backpack slot provider backed by Bubbles' native custom slot type ({@code usefulbackpacks:backpack})
 * rendered inside Bubbles' scrollable side panel.
 */
public class BubblesSlotProvider implements IBackpackSlotProvider {

	@Nonnull
	@Override
	public String getId() {
		return "bubbles";
	}

	@Override
	public int getPriority() {
		return 200;
	}

	@Override
	public boolean isAvailable() {
		return BubblesCompat.isAvailable();
	}

	@Override
	public void onConstruction() {
		BubblesCompatImpl.registerEvents();
	}

	@SideOnly(Side.CLIENT)
	@Override
	public void onClientInit() {
		BubblesCompatImpl.registerClientRender();
	}

	@Nonnull
	@Override
	public ItemStack getEquippedBackpack(@Nonnull EntityPlayer player) {
		return BubblesCompatImpl.getEquippedBackpack(player);
	}

	@Override
	public boolean openEquippedBackpack(@Nonnull EntityPlayerMP player) {
		return BubblesCompatImpl.openEquippedBackpack(player);
	}

}
