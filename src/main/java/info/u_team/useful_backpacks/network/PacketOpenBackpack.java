package info.u_team.useful_backpacks.network;

import info.u_team.useful_backpacks.UsefulBackpacksMod;
import info.u_team.useful_backpacks.config.UselessBackpacksConfig;
import info.u_team.useful_backpacks.container.BackpackSource;
import info.u_team.useful_backpacks.item.ItemBackPack;
import info.u_team.useful_backpacks.slot.BackpackSlotManager;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public class PacketOpenBackpack implements IMessage {

	public static final int NO_SPECIFIC_SLOT = -1;

	private int slotIndex = NO_SPECIFIC_SLOT;

	public PacketOpenBackpack() {
	}

	public PacketOpenBackpack(int slotIndex) {
		this.slotIndex = slotIndex;
	}

	@Override
	public void fromBytes(ByteBuf buf) {
		slotIndex = buf.readInt();
	}

	@Override
	public void toBytes(ByteBuf buf) {
		buf.writeInt(slotIndex);
	}

	public static class Handler implements IMessageHandler<PacketOpenBackpack, IMessage> {

		@Override
		public IMessage onMessage(PacketOpenBackpack message, MessageContext ctx) {
			final EntityPlayerMP player = ctx.getServerHandler().player;
			player.getServerWorld().addScheduledTask(() -> openFirstAvailableBackpack(player, message.slotIndex));
			return null;
		}

		private static void openFirstAvailableBackpack(EntityPlayerMP player, int slotIndex) {
			if (player == null || !player.isEntityAlive()) {
				return;
			}



			if (slotIndex >= 0) {
				if (!UselessBackpacksConfig.common.allowRightClickOpenFromInventory || slotIndex >= player.inventory.getSizeInventory()) {
					return;
				}
				final ItemStack stack = player.inventory.getStackInSlot(slotIndex);
				if (!stack.isEmpty() && stack.getItem() instanceof ItemBackPack) {
					player.openGui(UsefulBackpacksMod.getInstance(), BackpackSource.INVENTORY.getGuiId(), player.world, slotIndex, 0, 0);
				}
				return;
			}


			if (BackpackSlotManager.openEquippedBackpack(player)) {
				return;
			}


			if (player.getHeldItemMainhand().getItem() instanceof ItemBackPack) {
				player.openGui(UsefulBackpacksMod.getInstance(), BackpackSource.MAIN_HAND.getGuiId(), player.world, 0, 0, 0);
				return;
			}


			if (player.getHeldItemOffhand().getItem() instanceof ItemBackPack) {
				player.openGui(UsefulBackpacksMod.getInstance(), BackpackSource.OFF_HAND.getGuiId(), player.world, 0, 0, 0);
				return;
			}


			for (int i = 0; i < 9; i++) {
				final ItemStack stack = player.inventory.getStackInSlot(i);
				if (!stack.isEmpty() && stack.getItem() instanceof ItemBackPack) {
					player.openGui(UsefulBackpacksMod.getInstance(), BackpackSource.INVENTORY.getGuiId(), player.world, i, 0, 0);
					return;
				}
			}


			if (UselessBackpacksConfig.common.allowOpenFromInventory) {
				for (int i = 9; i < 36; i++) {
					final ItemStack stack = player.inventory.getStackInSlot(i);
					if (!stack.isEmpty() && stack.getItem() instanceof ItemBackPack) {
						player.openGui(UsefulBackpacksMod.getInstance(), BackpackSource.INVENTORY.getGuiId(), player.world, i, 0, 0);
						return;
					}
				}
			}
		}
	}

}
