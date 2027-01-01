package info.u_team.useful_backpacks.slot;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import info.u_team.useful_backpacks.UsefulBackPacksConstants;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;


public final class BackpackSlotManager {

	private static final List<IBackpackSlotProvider> PROVIDERS = new ArrayList<>();
	private static IBackpackSlotProvider activeProvider;

	private BackpackSlotManager() {
	}

	public static void registerProvider(@Nonnull IBackpackSlotProvider provider) {
		for (final IBackpackSlotProvider existing : PROVIDERS) {
			if (existing.getId().equals(provider.getId())) {
				return;
			}
		}
		PROVIDERS.add(provider);
		PROVIDERS.sort(Comparator.comparingInt(IBackpackSlotProvider::getPriority).reversed());
	}

	public static void clearForTests() {
		PROVIDERS.clear();
		activeProvider = null;
	}

	@Nullable
	public static IBackpackSlotProvider resolveActiveProvider() {
		if (activeProvider != null) {
			return activeProvider;
		}
		for (final IBackpackSlotProvider provider : PROVIDERS) {
			if (provider.isAvailable()) {
				activeProvider = provider;
				UsefulBackPacksConstants.LOGGER.info("Selected backpack slot provider: {}", provider.getId());
				return activeProvider;
			}
		}
		return null;
	}

	@Nullable
	public static IBackpackSlotProvider getActiveProvider() {
		return activeProvider != null ? activeProvider : resolveActiveProvider();
	}

	public static void onConstruction() {
		final IBackpackSlotProvider provider = resolveActiveProvider();
		if (provider != null) {
			provider.onConstruction();
		}
	}

	public static void onPreInit() {
		final IBackpackSlotProvider provider = getActiveProvider();
		if (provider != null) {
			provider.onPreInit();
		}
	}

	public static void onInit() {
		final IBackpackSlotProvider provider = getActiveProvider();
		if (provider != null) {
			provider.onInit();
		}
	}

	@SideOnly(Side.CLIENT)
	public static void onClientInit() {
		final IBackpackSlotProvider provider = getActiveProvider();
		if (provider != null) {
			provider.onClientInit();
		}
	}

	@Nonnull
	public static ItemStack getEquippedBackpack(@Nullable EntityPlayer player) {
		if (player == null) {
			return ItemStack.EMPTY;
		}
		final IBackpackSlotProvider provider = getActiveProvider();
		return provider != null ? provider.getEquippedBackpack(player) : ItemStack.EMPTY;
	}

	public static boolean openEquippedBackpack(@Nullable EntityPlayerMP player) {
		if (player == null || !player.isEntityAlive()) {
			return false;
		}
		final IBackpackSlotProvider provider = getActiveProvider();
		return provider != null && provider.openEquippedBackpack(player);
	}

	@Nullable
	public static ItemStack equipBackpack(@Nullable EntityPlayerMP player, @Nonnull ItemStack stack) {
		if (player == null || !player.isEntityAlive() || stack.isEmpty()) {
			return null;
		}
		final IBackpackSlotProvider provider = getActiveProvider();
		return provider != null ? provider.equipBackpack(player, stack) : null;
	}

}
