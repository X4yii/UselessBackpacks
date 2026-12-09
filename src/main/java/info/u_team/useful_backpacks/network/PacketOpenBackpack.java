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

	@Override
	public void fromBytes(ByteBuf buf) {
		// No payload required
	}

	@Override
	public void toBytes(ByteBuf buf) {
		// No payload required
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

			// 1. Active backpack slot provider (Bubbles / Legacy Baubles dedicated slot + BODY fallback)
			if (BackpackSlotManager.openEquippedBackpack(player)) {
				return;
			}

			// 2. Main hand
			if (player.getHeldItemMainhand().getItem() instanceof ItemBackPack) {
				player.openGui(UsefulBackpacksMod.getInstance(), BackpackSource.MAIN_HAND.getGuiId(), player.world, 0, 0, 0);
				return;
			}

			// 3. Offhand
			if (player.getHeldItemOffhand().getItem() instanceof ItemBackPack) {
				player.openGui(UsefulBackpacksMod.getInstance(), BackpackSource.OFF_HAND.getGuiId(), player.world, 0, 0, 0);
				return;
			}

			// 4. Hotbar (slots 0..8)
			for (int i = 0; i < 9; i++) {
				final ItemStack stack = player.inventory.getStackInSlot(i);
				if (!stack.isEmpty() && stack.getItem() instanceof ItemBackPack) {
					player.openGui(UsefulBackpacksMod.getInstance(), BackpackSource.INVENTORY.getGuiId(), player.world, i, 0, 0);
					return;
				}
			}

			// 5. Main inventory (slots 9..35)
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
