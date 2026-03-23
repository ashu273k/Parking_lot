public class ParkingSlot {
    private final String slotId;
    private final int floorNumber;
    private final int slotNumber;
    private final SlotType slotType;
    private boolean occupied;

    public ParkingSlot(String slotId, int floorNumber, int slotNumber, SlotType slotType) {
        this.slotId = slotId;
        this.floorNumber = floorNumber;
        this.slotNumber = slotNumber;
        this.slotType = slotType;
        this.occupied = false;
    }

    public String getSlotId() {
        return slotId;
    }

    public int getFloorNumber() {
        return floorNumber;
    }

    public int getSlotNumber() {
        return slotNumber;
    }

    public SlotType getSlotType() {
        return slotType;
    }

    public boolean isOccupied() {
        return occupied;
    }

    public void occupy() {
        if (occupied) {
            throw new IllegalStateException("Slot already occupied: " + slotId);
        }
        occupied = true;
    }

    public void vacate() {
        if (!occupied) {
            throw new IllegalStateException("Slot already free: " + slotId);
        }
        occupied = false;
    }
}
