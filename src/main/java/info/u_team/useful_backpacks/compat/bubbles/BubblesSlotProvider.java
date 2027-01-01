package info.u_team.useful_backpacks.compat.bubbles;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import info.u_team.useful_backpacks.slot.IBackpackSlotProvider;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;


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

	@Nullable
	@Override
	public ItemStack equipBackpack(@Nonnull EntityPlayerMP player, @Nonnull ItemStack stack) {
		return BubblesCompatImpl.equipBackpack(player, stack);
	}

}
