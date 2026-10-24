package info.u_team.useful_backpacks.enums;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class EnumBackPacksTest {

	@Test
	public void testSlotCounts() {
		assertEquals(15, EnumBackPacks.SMALL.getCount());
		assertEquals(54, EnumBackPacks.MEDIUM.getCount());
		assertEquals(117, EnumBackPacks.LARGE.getCount());
	}

	@Test
	public void testMetadataLookupAndFallback() {
		assertEquals(EnumBackPacks.SMALL, EnumBackPacks.byMetadata(0));
		assertEquals(EnumBackPacks.MEDIUM, EnumBackPacks.byMetadata(1));
		assertEquals(EnumBackPacks.LARGE, EnumBackPacks.byMetadata(2));
		assertEquals(EnumBackPacks.SMALL, EnumBackPacks.byMetadata(-1));
		assertEquals(EnumBackPacks.SMALL, EnumBackPacks.byMetadata(99));
	}

}
