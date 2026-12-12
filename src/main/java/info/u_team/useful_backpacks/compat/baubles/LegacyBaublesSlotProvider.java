package info.u_team.useful_backpacks.compat.baubles;

import javax.annotation.Nonnull;

import info.u_team.useful_backpacks.UsefulBackpacksMod;
import info.u_team.useful_backpacks.capability.BackpackSlotHandler;
import info.u_team.useful_backpacks.compat.bubbles.BubblesCompat;
import info.u_team.useful_backpacks.config.UselessBackpacksConfig;
import info.u_team.useful_backpacks.container.BackpackSource;
import info.u_team.useful_backpacks.item.ItemBackPack;
import info.u_team.useful_backpacks.slot.IBackpackSlotProvider;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/**
 * Backpack slot provider for legacy Baubles (1.5.2 / Baubles-LTS).
 * Uses the {@link BackpackSlotHandler} Forge capability and renders the dedicated slot next to Offhand
 * in {@code GuiPlayerExpanded}, with legacy fallback support for Baubles' BODY slot.
 */
public class LegacyBaublesSlotProvider implements IBackpackSlotProvider {

	@Nonnull
	@Override
	public String getId() {
		return "baubles_legacy";
	}

	@Override
	public int getPriority() {
		return 100;
	}

	@Override
	public boolean isAvailable() {
		return BaublesCompat.isLoaded() && !BubblesCompat.isAvailable();
	}

	@SideOnly(Side.CLIENT)
	@Override
	public void onClientInit() {
		BaublesCompat.initLegacyClient();
	}

	@Nonnull
	@Override
	public ItemStack getEquippedBackpack(@Nonnull EntityPlayer player) {
		if (UselessBackpacksConfig.common.enableDedicatedSlot) {
			final ItemStack dedicated = BackpackSlotHandler.getEquippedBackpack(player);
			if (!dedicated.isEmpty() && dedicated.getItem() instanceof ItemBackPack) {
				return dedicated;
			}
		}
		final int baubleSlot = BaublesCompat.findBackpackSlot(player);
		if (baubleSlot >= 0) {
			return BaublesCompat.getBaubleStack(player, baubleSlot);
		}
		return ItemStack.EMPTY;
	}

	@Override
	public boolean openEquippedBackpack(@Nonnull EntityPlayerMP player) {
		if (UselessBackpacksConfig.common.enableDedicatedSlot) {
			final ItemStack dedicated = BackpackSlotHandler.getEquippedBackpack(player);
			if (!dedicated.isEmpty() && dedicated.getItem() instanceof ItemBackPack) {
				player.openGui(UsefulBackpacksMod.getInstance(), BackpackSource.DEDICATED_SLOT.getGuiId(), player.world, 0, 0, 0);
				return true;
			}
		}
		final int baubleSlot = BaublesCompat.findBackpackSlot(player);
		if (baubleSlot >= 0) {
			player.openGui(UsefulBackpacksMod.getInstance(), BackpackSource.BAUBLE.getGuiId(), player.world, baubleSlot, 0, 0);
			return true;
		}
		return false;
	}

}
