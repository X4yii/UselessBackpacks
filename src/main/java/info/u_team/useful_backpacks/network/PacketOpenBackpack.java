package info.u_team.useful_backpacks.network;

import info.u_team.useful_backpacks.UsefulBackpacksMod;
import info.u_team.useful_backpacks.capability.BackpackSlotHandler;
import info.u_team.useful_backpacks.compat.baubles.BaublesCompat;
import info.u_team.useful_backpacks.config.UselessBackpacksConfig;
import info.u_team.useful_backpacks.container.BackpackSource;
import info.u_team.useful_backpacks.item.ItemBackPack;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public class PacketOpenBackpack implements IMessage {

	@Override
	public void fromBytes(ByteBuf buf) {
	}

	@Override
	public void toBytes(ByteBuf buf) {
	}

	public static class Handler implements IMessageHandler<PacketOpenBackpack, IMessage> {

		@Override
		public IMessage onMessage(PacketOpenBackpack message, MessageContext ctx) {
			final EntityPlayerMP player = ctx.getServerHandler().player;
			player.getServerWorld().addScheduledTask(() -> openFirstAvailableBackpack(player));
			return null;
		}

		private static void openFirstAvailableBackpack(EntityPlayerMP player) {
			if (player == null || !player.isEntityAlive()) {
				return;
			}

			final ItemStack dedicated = BackpackSlotHandler.getEquippedBackpack(player);
			if (!dedicated.isEmpty() && dedicated.getItem() instanceof ItemBackPack) {
				player.openGui(UsefulBackpacksMod.getInstance(), BackpackSource.DEDICATED_SLOT.getGuiId(), player.world, 0, 0, 0);
				return;
			}

			final int baubleSlot = BaublesCompat.findBackpackSlot(player);
			if (baubleSlot >= 0) {
				player.openGui(UsefulBackpacksMod.getInstance(), BackpackSource.BAUBLE.getGuiId(), player.world, baubleSlot, 0, 0);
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
