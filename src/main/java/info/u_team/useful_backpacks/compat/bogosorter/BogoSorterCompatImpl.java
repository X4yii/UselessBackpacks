package info.u_team.useful_backpacks.compat.bogosorter;

import com.cleanroommc.bogosorter.api.IBogoSortAPI;

import info.u_team.useful_backpacks.container.ContainerBackPack;

final class BogoSorterCompatImpl {

	static void register() {
		IBogoSortAPI.getInstance().addCompat(ContainerBackPack.class, (container, builder) -> {
			builder.addSlotGroup(0, container.getBackpackType().getCount(), container.getBackpackType().getSizeX());
		});
	}

	private BogoSorterCompatImpl() {
	}

}
