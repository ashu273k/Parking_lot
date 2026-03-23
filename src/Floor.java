import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public class Floor {
	private final int floorNumber;
	private final Map<String, ParkingSlot> slotsById;

	public Floor(int floorNumber, Map<Integer, SlotType> slotLayoutByNumber) {
		this.floorNumber = floorNumber;
		this.slotsById = new LinkedHashMap<>();

		for (Map.Entry<Integer, SlotType> entry : slotLayoutByNumber.entrySet()) {
			int slotNumber = entry.getKey();
			SlotType slotType = entry.getValue();
			String slotId = buildSlotId(floorNumber, slotNumber);
			slotsById.put(slotId, new ParkingSlot(slotId, floorNumber, slotNumber, slotType));
		}
	}

	public int getFloorNumber() {
		return floorNumber;
	}

	public Collection<ParkingSlot> getAllSlots() {
		return Collections.unmodifiableCollection(slotsById.values());
	}

	private static String buildSlotId(int floorNumber, int slotNumber) {
		return "F" + floorNumber + "-S" + slotNumber;
	}
}
