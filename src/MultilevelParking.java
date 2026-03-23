import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

public class MultilevelParking {
	private final List<Floor> floors;
	private final List<String> entryGateIds;
	private final Map<String, Map<String, Integer>> gateToSlotDistance;
	private final Map<String, ParkingTicket> activeTickets;
	private final Map<SlotType, Integer> hourlyRates;

	public MultilevelParking(
			int numberOfFloors,
			Map<Integer, SlotType> floorSlotLayout,
			List<String> entryGateIds,
			Map<String, Map<String, Integer>> gateToSlotDistance,
			Map<SlotType, Integer> hourlyRates
	) {
		validateConstructorInput(numberOfFloors, floorSlotLayout, entryGateIds, gateToSlotDistance, hourlyRates);

		this.floors = new ArrayList<>();
		for (int floorNumber = 1; floorNumber <= numberOfFloors; floorNumber++) {
			floors.add(new Floor(floorNumber, floorSlotLayout));
		}

		this.entryGateIds = new ArrayList<>(entryGateIds);
		this.gateToSlotDistance = new HashMap<>(gateToSlotDistance);
		this.activeTickets = new HashMap<>();
		this.hourlyRates = new HashMap<>(hourlyRates);
	}

	public ParkingTicket generateParkingTicket(
			VehicleDetail vehicleDetail,
			LocalDateTime inTime,
			SlotType slotType,
			String entryGateId
	) {
		Objects.requireNonNull(vehicleDetail, "vehicleDetail cannot be null");
		Objects.requireNonNull(inTime, "inTime cannot be null");
		Objects.requireNonNull(slotType, "slotType cannot be null");
		if (!entryGateIds.contains(entryGateId)) {
			throw new IllegalArgumentException("Unknown entry gate: " + entryGateId);
		}

		ParkingSlot assignedSlot = findNearestAvailableSlot(entryGateId, slotType);
		if (assignedSlot == null) {
			throw new IllegalStateException("No available slot for type: " + slotType);
		}

		assignedSlot.occupy();
		String ticketId = UUID.randomUUID().toString();
		ParkingTicket ticket = new ParkingTicket(ticketId, vehicleDetail, inTime, entryGateId, assignedSlot.getSlotId());
		activeTickets.put(ticket.getTicketId(), ticket);
		return ticket;
	}

	public Bill generateBill(ParkingTicket ticket, LocalDateTime outTime) {
		Objects.requireNonNull(ticket, "parking ticket cannot be null");
		Objects.requireNonNull(outTime, "outTime cannot be null");

		ParkingTicket activeTicket = activeTickets.get(ticket.getTicketId());
		if (activeTicket == null) {
			throw new IllegalStateException("Ticket not active or already billed: " + ticket.getTicketId());
		}

		if (outTime.isBefore(activeTicket.getInTime())) {
			throw new IllegalArgumentException("outTime cannot be before inTime");
		}

		ParkingSlot slot = findSlotById(activeTicket.getAssignedSlotId());
		if (slot == null) {
			throw new IllegalStateException("Assigned slot not found: " + activeTicket.getAssignedSlotId());
		}

		Duration duration = Duration.between(activeTicket.getInTime(), outTime);
		long totalMinutes = duration.toMinutes();
		long billableHours = Math.max(1, (totalMinutes + 59) / 60);

		int rate = hourlyRates.getOrDefault(slot.getSlotType(), 0);
		long amount = billableHours * rate;

		slot.vacate();
		activeTickets.remove(activeTicket.getTicketId());

		return new Bill(activeTicket.getTicketId(), outTime, billableHours, rate, amount);
	}

	public String showStatus() {
		Map<SlotType, Integer> freeByType = new LinkedHashMap<>();
		Map<SlotType, Integer> occupiedByType = new LinkedHashMap<>();

		for (SlotType type : SlotType.values()) {
			freeByType.put(type, 0);
			occupiedByType.put(type, 0);
		}

		for (Floor floor : floors) {
			for (ParkingSlot slot : floor.getAllSlots()) {
				Map<SlotType, Integer> bucket = slot.isOccupied() ? occupiedByType : freeByType;
				bucket.put(slot.getSlotType(), bucket.get(slot.getSlotType()) + 1);
			}
		}

		StringBuilder sb = new StringBuilder();
		sb.append("Parking Status").append(System.lineSeparator());
		for (SlotType type : SlotType.values()) {
			sb.append(type)
					.append(" -> free: ")
					.append(freeByType.get(type))
					.append(", occupied: ")
					.append(occupiedByType.get(type))
					.append(System.lineSeparator());
		}
		sb.append("Active Tickets: ").append(activeTickets.size());
		return sb.toString();
	}

	private ParkingSlot findNearestAvailableSlot(String entryGateId, SlotType requestedType) {
		List<ParkingSlot> candidates = new ArrayList<>();

		for (Floor floor : floors) {
			for (ParkingSlot slot : floor.getAllSlots()) {
				if (!slot.isOccupied() && slot.getSlotType() == requestedType) {
					candidates.add(slot);
				}
			}
		}

		if (candidates.isEmpty()) {
			return null;
		}

		Map<String, Integer> distanceMap = gateToSlotDistance.getOrDefault(entryGateId, Collections.emptyMap());
		candidates.sort(
				Comparator.comparingInt((ParkingSlot slot) -> distanceMap.getOrDefault(slot.getSlotId(), Integer.MAX_VALUE))
						.thenComparingInt(ParkingSlot::getFloorNumber)
						.thenComparingInt(ParkingSlot::getSlotNumber)
		);
		return candidates.get(0);
	}

	private ParkingSlot findSlotById(String slotId) {
		for (Floor floor : floors) {
			for (ParkingSlot slot : floor.getAllSlots()) {
				if (slot.getSlotId().equals(slotId)) {
					return slot;
				}
			}
		}
		return null;
	}

	private static void validateConstructorInput(
			int numberOfFloors,
			Map<Integer, SlotType> floorSlotLayout,
			List<String> entryGateIds,
			Map<String, Map<String, Integer>> gateToSlotDistance,
			Map<SlotType, Integer> hourlyRates
	) {
		if (numberOfFloors <= 0) {
			throw new IllegalArgumentException("numberOfFloors must be > 0");
		}
		if (floorSlotLayout == null || floorSlotLayout.isEmpty()) {
			throw new IllegalArgumentException("floorSlotLayout must not be empty");
		}
		if (entryGateIds == null || entryGateIds.isEmpty()) {
			throw new IllegalArgumentException("entryGateIds must not be empty");
		}
		if (gateToSlotDistance == null || gateToSlotDistance.isEmpty()) {
			throw new IllegalArgumentException("gateToSlotDistance must not be empty");
		}
		if (hourlyRates == null || hourlyRates.isEmpty()) {
			throw new IllegalArgumentException("hourlyRates must not be empty");
		}
	}

	public static void main(String[] args) {
		int floors = 2;

		Map<Integer, SlotType> slotLayout = new LinkedHashMap<>();
		slotLayout.put(1, SlotType.SMALL);
		slotLayout.put(2, SlotType.SMALL);
		slotLayout.put(3, SlotType.MEDIUM);
		slotLayout.put(4, SlotType.LARGE);

		List<String> gates = List.of("G1", "G2");

		Map<String, Map<String, Integer>> distanceMap = new HashMap<>();
		for (String gate : gates) {
			distanceMap.put(gate, new HashMap<>());
		}

		distanceMap.get("G1").put("F1-S1", 2);
		distanceMap.get("G1").put("F1-S2", 4);
		distanceMap.get("G1").put("F1-S3", 6);
		distanceMap.get("G1").put("F1-S4", 8);
		distanceMap.get("G1").put("F2-S1", 10);
		distanceMap.get("G1").put("F2-S2", 12);
		distanceMap.get("G1").put("F2-S3", 14);
		distanceMap.get("G1").put("F2-S4", 16);

		distanceMap.get("G2").put("F1-S1", 16);
		distanceMap.get("G2").put("F1-S2", 14);
		distanceMap.get("G2").put("F1-S3", 12);
		distanceMap.get("G2").put("F1-S4", 10);
		distanceMap.get("G2").put("F2-S1", 8);
		distanceMap.get("G2").put("F2-S2", 6);
		distanceMap.get("G2").put("F2-S3", 4);
		distanceMap.get("G2").put("F2-S4", 2);

		Map<SlotType, Integer> hourlyRates = Map.of(
				SlotType.SMALL, 20,
				SlotType.MEDIUM, 40,
				SlotType.LARGE, 60
		);

		MultilevelParking parking = new MultilevelParking(floors, slotLayout, gates, distanceMap, hourlyRates);
		System.out.println(parking.showStatus());

		VehicleDetail bike = new VehicleDetail("MH12-AB-1234", "Ravi", "Bike");
		LocalDateTime inTime = LocalDateTime.now().minusHours(3).minusMinutes(10);

		ParkingTicket ticket = parking.generateParkingTicket(bike, inTime, SlotType.SMALL, "G1");
		System.out.println("Generated Ticket: " + ticket);
		System.out.println(parking.showStatus());

		Bill bill = parking.generateBill(ticket, LocalDateTime.now());
		System.out.println("Generated Bill: " + bill);
		System.out.println(parking.showStatus());
	}
}