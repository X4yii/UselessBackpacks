package info.u_team.useful_backpacks.capability;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import info.u_team.useful_backpacks.UsefulBackPacksConstants;
import info.u_team.useful_backpacks.network.PacketHandler;
import info.u_team.useful_backpacks.network.PacketSyncBackpackSlot;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.entity.player.PlayerDropsEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent.PlayerChangedDimensionEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent.PlayerLoggedInEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent.PlayerRespawnEvent;

@Mod.EventBusSubscriber(modid = UsefulBackPacksConstants.MODID)
public final class BackpackSlotHandler {

	public static final ResourceLocation CAPABILITY_ID = new ResourceLocation(UsefulBackPacksConstants.MODID, "backpack_slot");

	public static void register() {
		CapabilityManager.INSTANCE.register(IBackpackSlot.class, new BackpackSlotProvider.Storage(), BackpackSlotImpl::new);
	}

	@Nullable
	public static IBackpackSlot getCapability(EntityPlayer player) {
		if (player == null || BackpackSlotProvider.BACKPACK_SLOT_CAP == null) {
			return null;
		}
		return player.getCapability(BackpackSlotProvider.BACKPACK_SLOT_CAP, null);
	}

	@Nonnull
	public static ItemStack getEquippedBackpack(EntityPlayer player) {
		final IBackpackSlot cap = getCapability(player);
		return cap != null ? cap.getBackpack() : ItemStack.EMPTY;
	}

	public static void setEquippedBackpack(EntityPlayer player, @Nonnull ItemStack stack) {
		final IBackpackSlot cap = getCapability(player);
		if (cap != null) {
			cap.setBackpack(stack);
			if (player instanceof EntityPlayerMP) {
				syncToSelfAndTracking((EntityPlayerMP) player);
			}
		}
	}

	public static void syncToSelfAndTracking(EntityPlayerMP player) {
		final PacketSyncBackpackSlot packet = new PacketSyncBackpackSlot(player.getEntityId(), getEquippedBackpack(player));
		PacketHandler.INSTANCE.sendTo(packet, player);
		PacketHandler.INSTANCE.sendToAllTracking(packet, player);
	}

	@SubscribeEvent
	public static void onAttachCapabilities(AttachCapabilitiesEvent<Entity> event) {
		if (event.getObject() instanceof EntityPlayer) {
			event.addCapability(CAPABILITY_ID, new BackpackSlotProvider());
		}
	}

	@SubscribeEvent
	public static void onPlayerClone(PlayerEvent.Clone event) {
		final EntityPlayer original = event.getOriginal();
		final EntityPlayer clone = event.getEntityPlayer();
		if (!event.isWasDeath() || clone.world.getGameRules().getBoolean("keepInventory")) {
			final IBackpackSlot oldCap = getCapability(original);
			final IBackpackSlot newCap = getCapability(clone);
			if (oldCap != null && newCap != null) {
				newCap.copyFrom(oldCap);
			}
		}
	}

	@SubscribeEvent
	public static void onPlayerDrops(PlayerDropsEvent event) {
		final EntityPlayer player = event.getEntityPlayer();
		if (player.world.isRemote || player.world.getGameRules().getBoolean("keepInventory")) {
			return;
		}
		final IBackpackSlot cap = getCapability(player);
		if (cap != null && !cap.getBackpack().isEmpty()) {
			final ItemStack dropped = cap.getBackpack().copy();
			cap.setBackpack(ItemStack.EMPTY);
			final EntityItem entityItem = player.dropItem(dropped, true, false);
			if (entityItem != null) {
				event.getDrops().add(entityItem);
			}
		}
	}

	@SubscribeEvent
	public static void onPlayerLoggedIn(PlayerLoggedInEvent event) {
		if (event.player instanceof EntityPlayerMP) {
			syncToSelfAndTracking((EntityPlayerMP) event.player);
		}
	}

	@SubscribeEvent
	public static void onPlayerRespawn(PlayerRespawnEvent event) {
		if (event.player instanceof EntityPlayerMP) {
			syncToSelfAndTracking((EntityPlayerMP) event.player);
		}
	}

	@SubscribeEvent
	public static void onPlayerChangedDimension(PlayerChangedDimensionEvent event) {
		if (event.player instanceof EntityPlayerMP) {
			syncToSelfAndTracking((EntityPlayerMP) event.player);
		}
	}

	@SubscribeEvent
	public static void onStartTracking(PlayerEvent.StartTracking event) {
		if (event.getTarget() instanceof EntityPlayer && event.getEntityPlayer() instanceof EntityPlayerMP) {
			final EntityPlayer target = (EntityPlayer) event.getTarget();
			final PacketSyncBackpackSlot packet = new PacketSyncBackpackSlot(target.getEntityId(), getEquippedBackpack(target));
			PacketHandler.INSTANCE.sendTo(packet, (EntityPlayerMP) event.getEntityPlayer());
		}
	}

	private BackpackSlotHandler() {
	}

}
