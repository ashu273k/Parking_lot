import java.time.LocalDateTime;
import java.util.Objects;

public class ParkingTicket {
    private final String ticketId;
    private final VehicleDetail vehicleDetail;
    private final LocalDateTime inTime;
    private final String entryGateId;
    private final String assignedSlotId;

    public ParkingTicket(
            String ticketId,
            VehicleDetail vehicleDetail,
            LocalDateTime inTime,
            String entryGateId,
            String assignedSlotId
    ) {
        this.ticketId = Objects.requireNonNull(ticketId, "ticketId cannot be null");
        this.vehicleDetail = Objects.requireNonNull(vehicleDetail, "vehicleDetail cannot be null");
        this.inTime = Objects.requireNonNull(inTime, "inTime cannot be null");
        this.entryGateId = Objects.requireNonNull(entryGateId, "entryGateId cannot be null");
        this.assignedSlotId = Objects.requireNonNull(assignedSlotId, "assignedSlotId cannot be null");
    }

    public String getTicketId() {
        return ticketId;
    }

    public VehicleDetail getVehicleDetail() {
        return vehicleDetail;
    }

    public LocalDateTime getInTime() {
        return inTime;
    }

    public String getEntryGateId() {
        return entryGateId;
    }

    public String getAssignedSlotId() {
        return assignedSlotId;
    }

    @Override
    public String toString() {
        return "ParkingTicket{" +
                "ticketId='" + ticketId + '\'' +
                ", vehicleDetail=" + vehicleDetail +
                ", inTime=" + inTime +
                ", entryGateId='" + entryGateId + '\'' +
                ", assignedSlotId='" + assignedSlotId + '\'' +
                '}';
    }
}
