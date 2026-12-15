package info.u_team.useful_backpacks.capability;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import info.u_team.useful_backpacks.container.BackpackSource;
import net.minecraft.item.ItemStack;

public class BackpackSlotTest {

	@Test
	public void testDefaultSlotIsEmptyWithLegacyOwner() {
		final BackpackSlotImpl slot = new BackpackSlotImpl();
		assertTrue(slot.getBackpack().isEmpty());
		assertEquals(IBackpackSlot.DEFAULT_OWNER, slot.getOwnerProvider());
	}

	@Test
	public void testSetNullBecomesEmpty() {
		final BackpackSlotImpl slot = new BackpackSlotImpl();
		slot.setBackpack(null);
		assertTrue(slot.getBackpack().isEmpty());
	}

	@Test
	public void testOwnerProviderCopyAndFallback() {
		final BackpackSlotImpl source = new BackpackSlotImpl();
		source.setOwnerProvider("bubbles");
		assertEquals("bubbles", source.getOwnerProvider());

		final BackpackSlotImpl copy = new BackpackSlotImpl();
		copy.copyFrom(source);
		assertEquals("bubbles", copy.getOwnerProvider());

		copy.setOwnerProvider("");
		assertEquals(IBackpackSlot.DEFAULT_OWNER, copy.getOwnerProvider());

		copy.copyFrom(null);
		assertEquals(ItemStack.EMPTY, copy.getBackpack());
		assertEquals(IBackpackSlot.DEFAULT_OWNER, copy.getOwnerProvider());
	}

	@Test
	public void testDedicatedSourceGuiIdLookup() {
		assertEquals(BackpackSource.DEDICATED_SLOT, BackpackSource.byGuiId(4));
		assertNull(BackpackSource.byGuiId(99));
	}

}
